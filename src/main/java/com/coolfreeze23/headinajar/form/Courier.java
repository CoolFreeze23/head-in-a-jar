package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.network.Network;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Locale;

/**
 * Noggin & Sons rescues even an empty jar. Corpse freight and dimensional crossings take extra time.
 * The quote uses saved records even when the body and the masts along the route are unloaded.
 */
public final class Courier {
    public static final int DELIVERY_TICKS = 600;
    private static final int CORPSE_SECONDS = 30, CROSSING_SECONDS = 30, RELAY_SECONDS = 15, SHORTFALL_SECONDS = 15;
    private static final int CORPSE = 1, CROSSING = 2, RELAY = 4, SHORTFALL_SHIFT = 3;
    /** Shared by the booking and the live quote on the jar menu. */
    public static int fee(JarState state) {
        return Math.min(state.charge(), JarState.maxCharge() / 5);
    }

    public static final String KEY = "headinajar_courier";
    /** The charge the booking took, for a refund. */
    public static final String FEE = "headinajar_courier_fee";
    /** The target and dispatch terms are absent on older saves. Keep those countdowns exactly as booked. */
    private static final String TARGET = "headinajar_courier_target", TERMS = "headinajar_courier_terms";
    /**
     * How many more ticks the courier keeps looking for a body whose chunk is still loading its entities. They load
     * after the chunk, from disk, and on a busy server that has been seen to take several seconds.
     */
    private static final String SEARCH = "headinajar_courier_search";
    /** A delivery waiting for its jar to land, because every seat aboard its happy ghast is taken (told once). */
    private static final String HELD = "headinajar_courier_held";
    private static final String BLOCKED = "headinajar_courier_blocked";
    private static final int SEARCH_TICKS = 400;
    /** Closer than this, the body is right there: no courier needed. */
    public static final double NEARBY = 8;
    /** Only the last 30 seconds need a chunk ticket, even on longer runs. */
    private static final TicketType<ChunkPos> TICKET = TicketType.create("headinajar_courier", Comparator.comparingLong(ChunkPos::toLong),
            DELIVERY_TICKS + SEARCH_TICKS + 200);

    private Courier() {
    }

    public enum Status {
        PENDING("pending"), READY("quote"), BOOKED("booked_fee"), ONLY_JARS("only_jars"), NO_BODY("no_body"),
        NEARBY("already_here"), HELD("no_seat"), LOADING("loading"), BLOCKED("blocked");

        final String key;

        Status(String suffix) {
            key = "courier.headinajar." + suffix;
        }
    }

    /** One server quote drives the menu, its narrated tooltip, the command and the actual booking. */
    public record Quote(Status status, int fee, int seconds, int terms) {
        public Quote(Status status) {
            this(status, 0, 0, 0);
        }

        /** A feed or idle drain can change the price between the menu's once-a-second relay queries. */
        public Quote reprice(JarState state) {
            int paid = Courier.fee(state), full = JarState.maxCharge() / 5;
            // Keep the shortfall even for a live pickup, in case the body dies before collection.
            int shortfall = full == 0 ? 0 : Math.ceilDiv((full - paid) * SHORTFALL_SECONDS, full);
            int updated = (terms & (CORPSE | CROSSING | RELAY)) | (shortfall << SHORTFALL_SHIFT);
            return new Quote(Status.READY, paid, duration(updated), updated);
        }

        public Component describe(Locale locale) {
            if (status == Status.NO_BODY) return Component.translatable("refusal.headinajar.courier.no_body",
                    Component.translatable("block.headinajar.body_printer"));
            if (status != Status.READY && status != Status.BOOKED) return Component.translatable(status.key);
            var text = Component.translatable(status.key, String.format(locale, "%,d", fee), seconds);
            if ((terms & CORPSE) != 0) {
                text.append(" ").append(Component.translatable("courier.headinajar.freight", CORPSE_SECONDS));
                int extra = terms >>> SHORTFALL_SHIFT;
                if (extra > 0) text.append(" ").append(Component.translatable("courier.headinajar.shortfall", extra));
            }
            if ((terms & CROSSING) != 0) text.append(" ").append(Component.translatable("courier.headinajar.crossing", CROSSING_SECONDS));
            if ((terms & RELAY) != 0) text.append(" ").append(Component.translatable("courier.headinajar.relay", RELAY_SECONDS));
            return text;
        }
    }

    private static int duration(int terms) {
        int seconds = DELIVERY_TICKS / 20;
        if ((terms & CORPSE) != 0) seconds += CORPSE_SECONDS + (terms >>> SHORTFALL_SHIFT);
        if ((terms & CROSSING) != 0) seconds += CROSSING_SECONDS;
        if ((terms & RELAY) != 0) seconds -= RELAY_SECONDS;
        return seconds;
    }

    public static Quote quote(ServerPlayer player) {
        return quote(player, HeadRegistry.get(player).body(player.getUUID()));
    }

    private static Quote quote(ServerPlayer player, HeadRegistry.Body body) {
        CompoundTag data = player.getPersistentData();
        int left = data.getInt(KEY);
        if (left > 0) {
            Status status = Status.BOOKED;
            if (data.getBoolean(HELD)) status = Status.HELD;
            else if (data.getBoolean(BLOCKED)) status = Status.BLOCKED;
            else if (data.contains(SEARCH) && data.getInt(SEARCH) < SEARCH_TICKS) status = Status.LOADING;
            return new Quote(status, data.getInt(FEE), status == Status.BOOKED ? Math.ceilDiv(left, 20) : 0, data.getInt(TERMS));
        }
        JarState state = FormActions.state(player);
        if (state.form() != Form.JAR && state.form() != Form.SOCKET) return new Quote(Status.ONLY_JARS);
        if (body == null) return new Quote(Status.NO_BODY);
        boolean crossing = !body.spot().dimension().equals(player.level().dimension());
        if (!crossing && body.spot().pos().distanceTo(player.position()) < NEARBY) return new Quote(Status.NEARBY);
        int terms = body.corpse() ? CORPSE : 0;
        if (crossing) terms |= CROSSING;
        else {
            double range = NeuroLink.range(state);
            if (range > 0 && NeuroLink.viaMasts(player, body.spot().pos(), range, false) >= NeuroLink.QUALITY_TO_LINK) terms |= RELAY;
        }
        return new Quote(Status.READY, 0, 0, terms).reprice(state);
    }

    /** Books a delivery. Returns the message key explaining the outcome. */
    public static String book(ServerPlayer player) {
        if (player.getPersistentData().getInt(KEY) > 0) return "courier.headinajar.on_its_way";
        HeadRegistry.Body body = HeadRegistry.get(player).body(player.getUUID());
        Quote quote = quote(player, body);
        if (quote.status() != Status.READY) return quote.status().key;
        JarState state = FormActions.state(player);
        CompoundTag data = player.getPersistentData();
        data.putUUID(TARGET, body.entity());
        data.putInt(TERMS, quote.terms());
        data.putInt(KEY, quote.seconds() * 20);
        state.setCharge(state.charge() - quote.fee());
        data.putInt(FEE, quote.fee());
        data.putInt(SEARCH, SEARCH_TICKS);
        if (data.getInt(KEY) <= DELIVERY_TICKS) holdChunk(player, body);
        Network.sync(player);
        player.serverLevel().playSound(null, player.blockPosition(), com.coolfreeze23.headinajar.fx.HouseSounds.COURIER_BOOKED.get(), SoundSource.PLAYERS, 1, 0.8f);
        return "courier.headinajar.booked";
    }

    /** The jar menu's Courier button: a booking is confirmed over the menu, a refusal says why and what to do. */
    public static void bookFromMenu(ServerPlayer player) {
        String result = book(player);
        String reason = result.substring("courier.headinajar.".length());
        switch (reason) {
            case "booked", "on_its_way" -> Network.refused(player, booked(player));
            case "no_body" -> Refusals.deny(player, "courier.no_body", Component.translatable("block.headinajar.body_printer"));
            default -> Refusals.deny(player, "courier." + reason);
        }
    }

    /** The confirmation of a booking or the current estimate, in the reader's number format. */
    public static Component booked(ServerPlayer player) {
        return quote(player).describe(Locale.forLanguageTag(player.getLanguage().replace('_', '-')));
    }

    /** Loads the body's chunk for the delivery: its entities load a moment after the chunk does. */
    private static void holdChunk(ServerPlayer player, HeadRegistry.Body body) {
        ServerLevel from = player.server.getLevel(body.spot().dimension());
        if (from == null) return;
        ChunkPos chunk = new ChunkPos(BlockPos.containing(body.spot().pos()));
        from.getChunkSource().addRegionTicket(TICKET, chunk, 2, chunk);
    }

    /** Counts a booked delivery down (called every server tick for jarred players). */
    public static void tick(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        int left = data.getInt(KEY);
        if (left <= 0) return;
        if (left == 1) {
            deliver(player);
            return;
        }
        if (left % 20 == 0) {
            HeadRegistry.Body body = HeadRegistry.get(player).body(player.getUUID());
            if (revised(player, body)) return;
            if (body != null && left == DELIVERY_TICKS) holdChunk(player, body);
        }
        data.putInt(KEY, --left);
        if (left > 0 && left % 100 == 0) {
            player.displayClientMessage(Component.translatable("courier.headinajar.eta", left / 20), true);
        }
    }

    /** A portal or a death after dispatch cannot buy a cheaper pickup. Only add each surcharge once. */
    private static boolean revised(ServerPlayer player, HeadRegistry.Body body) {
        CompoundTag data = player.getPersistentData();
        if (!data.hasUUID(TARGET)) return false;
        // An unloaded body still has a record. A deleted record means the pickup is gone.
        if (body == null) {
            lost(player);
            return true;
        }
        if (!body.entity().equals(data.getUUID(TARGET))) {
            refund(player);
            player.displayClientMessage(Component.translatable("courier.headinajar.replaced"), false);
            return true;
        }
        int original = data.getInt(TERMS);
        int updated = original;
        if (body.corpse()) updated |= CORPSE;
        if (!body.spot().dimension().equals(player.level().dimension())) updated = (updated | CROSSING) & ~RELAY;
        if (updated == original) return false;
        data.putInt(TERMS, updated);
        data.putInt(KEY, data.getInt(KEY) + 20 * (duration(updated) - duration(original)));
        data.putInt(SEARCH, SEARCH_TICKS);
        data.remove(HELD);
        data.remove(BLOCKED);
        player.displayClientMessage(Component.translatable("courier.headinajar.revised", booked(player)), false);
        return true;
    }

    /** The player is no longer a jar (linked, sutured): a booking still open lapses and the fee comes back. */
    public static void cancel(ServerPlayer player) {
        if (player.getPersistentData().getInt(KEY) <= 0) return;
        refund(player);
        player.displayClientMessage(Component.translatable("courier.headinajar.cancelled"), false);
    }

    private static void refund(ServerPlayer player) {
        JarState state = FormActions.state(player);
        state.setCharge(state.charge() + player.getPersistentData().getInt(FEE));
        clear(player.getPersistentData());
        Network.sync(player);
    }

    private static void lost(ServerPlayer player) {
        refund(player);
        player.displayClientMessage(Component.translatable("courier.headinajar.lost",
                Component.translatable("block.headinajar.body_printer")), false);
    }

    private static void clear(CompoundTag data) {
        data.remove(KEY);
        data.remove(FEE);
        data.remove(SEARCH);
        data.remove(HELD);
        data.remove(BLOCKED);
        data.remove(TARGET);
        data.remove(TERMS);
    }

    /**
     * Fetches the body from wherever it is and sets it down beside the head. Returns whether it arrived. A body whose
     * chunk is still loading is looked for again each tick for a few seconds; one that is gone for good refunds the fee.
     */
    public static boolean deliver(ServerPlayer player) {
        HeadRegistry registry = HeadRegistry.get(player);
        HeadRegistry.Body record = registry.body(player.getUUID());
        if (revised(player, record)) return false;
        ServerLevel from = record == null ? null : player.server.getLevel(record.spot().dimension());
        var found = from == null ? null : from.getEntity(record.entity());
        if (!(found instanceof HeadlessBody body)) {
            int search = player.getPersistentData().getInt(SEARCH);
            if (record != null && from != null && search > 0) {
                // not loaded yet: keep the chunk and look again next tick
                if (search == SEARCH_TICKS || player.getPersistentData().getBoolean(HELD) || player.getPersistentData().getBoolean(BLOCKED))
                    player.displayClientMessage(Component.translatable("courier.headinajar.loading"), false);
                player.getPersistentData().remove(HELD);
                player.getPersistentData().remove(BLOCKED);
                player.getPersistentData().putInt(SEARCH, search - 1);
                player.getPersistentData().putInt(KEY, 1);
                holdChunk(player, record);
                return false;
            }
            lost(player);
            return false;
        }
        if (!body.isAlive() || !player.getUUID().equals(body.ownerId())) {
            lost(player);
            return false;
        }
        // 0.8.3, In-Flight Delivery: aboard a happy ghast with every seat taken, the Courier waits for you to land (the
        // fee stays held, never charged twice); the body's chunk is kept loaded meanwhile
        var ghast = Airship.ghastUnder(player);
        if (ghast != null && ghast.getPassengers().size() >= 4) {
            player.getPersistentData().remove(BLOCKED);
            player.getPersistentData().putInt(KEY, 1);
            player.getPersistentData().putInt(SEARCH, SEARCH_TICKS);
            if (!player.getPersistentData().getBoolean(HELD)) {
                player.getPersistentData().putBoolean(HELD, true);
                player.displayClientMessage(Component.translatable("courier.headinajar.no_seat"), false);
            }
            if (player.tickCount % 20 == 0) holdChunk(player, record);
            return false;
        }
        ServerLevel here = player.serverLevel();
        Vec3 to = ghast == null ? landing(player, body) : new Vec3(ghast.getX(), ghast.getBoundingBox().maxY, ghast.getZ());
        if (to == null || body.isVehicle()) return retry(player, record);
        if (body.isPassenger()) body.stopRiding();
        if (body.isPassenger()) return retry(player, record);

        HeadlessBody arrived = transfer(body, here, to, player.getYRot() + (ghast == null ? 180 : 0), ghast);
        if (arrived == null) return retry(player, record);
        registry.setBody(player.getUUID(), new HeadRegistry.Body(arrived.getUUID(), HeadRegistry.Spot.of(arrived), arrived.isCorpse()));
        FormActions.state(player).setBody(arrived.getUUID());
        clear(player.getPersistentData());
        if (ghast != null) return seat(player, record, arrived, ghast);
        here.sendParticles(ParticleTypes.CLOUD, to.x, player.getY() + 1, to.z, 20, 0.4, 0.8, 0.4, 0.02);
        here.playSound(null, BlockPos.containing(to), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1, 1.2f);
        // a corpse is not walked into with the Swap key: it takes the Suture Kit
        player.displayClientMessage(record.corpse()
                ? Component.translatable("courier.headinajar.delivered_corpse", Component.translatable("item.headinajar.suture_kit"))
                : Component.translatable("courier.headinajar.delivered"), false);
        return true;
    }

    private static boolean retry(ServerPlayer player, HeadRegistry.Body record) {
        int search = player.getPersistentData().getInt(SEARCH);
        if (search > 0) {
            player.getPersistentData().remove(HELD);
            if (!player.getPersistentData().getBoolean(BLOCKED)) {
                player.getPersistentData().putBoolean(BLOCKED, true);
                player.displayClientMessage(Component.translatable("courier.headinajar.blocked"), false);
            }
            player.getPersistentData().putInt(SEARCH, search - 1);
            player.getPersistentData().putInt(KEY, 1);
            holdChunk(player, record);
        } else {
            refund(player);
            player.displayClientMessage(Component.translatable("courier.headinajar.failed"), false);
        }
        return false;
    }

    private static Vec3 landing(ServerPlayer player, HeadlessBody body) {
        ServerLevel here = player.serverLevel();
        Vec3 forward = player.getLookAngle().multiply(1, 0, 1);
        if (forward.lengthSqr() < 1e-4) forward = new Vec3(1, 0, 0);
        forward = forward.normalize().scale(1.5);
        for (int i = 0; i < 8; i++) {
            Vec3 spot = player.position().add(forward.yRot((float) (i * Math.PI / 4)));
            var box = body.getBoundingBox().move(spot.subtract(body.position()));
            if (!here.getWorldBorder().isWithinBounds(box) || !here.noCollision(body, box)
                    || player.onGround() && here.noBlockCollision(body, box.move(0, -0.25, 0))) continue;
            // A clear collision box can still be on fire or full of lava. Check the floor too.
            if (here.getBlockStates(box.deflate(1.0E-6).expandTowards(0, -0.25, 0)).noneMatch(state ->
                    state.getFluidState().is(FluidTags.LAVA) || state.is(BlockTags.FIRE)
                            || state.is(Blocks.MAGMA_BLOCK) || CampfireBlock.isLitCampfire(state))) return spot;
        }
        return null;
    }

    private static HeadlessBody transfer(HeadlessBody body, ServerLevel here, Vec3 to, float yaw, LivingEntity ghast) {
        HeadlessBody arrived = body;
        if (body.level() != here) {
            // Vanilla teleport removes the source before checking the destination join.
            if (here.getEntity(body.getUUID()) != null) return null;
            arrived = com.coolfreeze23.headinajar.registry.ModRegistry.HEADLESS_BODY.get().create(here);
            if (arrived == null) return null;
            arrived.restoreFrom(body);
            arrived.moveTo(to.x, to.y, to.z, yaw, 0);
            if (!here.addFreshEntity(arrived)) return null;
        }
        if (!arrived.isAlive() || here.getEntity(body.getUUID()) != arrived) return null;
        // A mount event can reject an apparently free seat. Keep the original at pickup until boarding
        // succeeds. A rejected cross-world copy shares its UUID, so discarding it would forget the original.
        if (ghast != null && !Airship.keepSeat(arrived, ghast)) {
            if (arrived != body) arrived.setRemoved(net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION);
            return null;
        }
        if (body == arrived) body.moveTo(to.x, to.y, to.z, yaw, 0);
        else body.setRemoved(net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION);
        arrived.setYHeadRot(yaw);
        arrived.setDeltaMovement(Vec3.ZERO);
        arrived.fallDistance = 0;
        return arrived;
    }

    private static boolean seat(ServerPlayer player, HeadRegistry.Body record, HeadlessBody arrived,
                                LivingEntity ghast) {
        ServerLevel here = player.serverLevel();
        int seat = ghast.getPassengers().indexOf(arrived) + 1;
        Vec3 at = arrived.position().add(0, 1, 0);
        here.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 20, 0.4, 0.6, 0.4, 0.02);
        here.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 0.4, at.z, 16, 0.3, 0.5, 0.3, 0);
        here.sendParticles(ParticleTypes.SPLASH, at.x, at.y - 0.4, at.z, 12, 0.3, 0.1, 0.3, 0.1);
        here.playSound(null, BlockPos.containing(at), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1, 1.2f);
        player.displayClientMessage(seat <= 0
                ? (record.corpse() ? Component.translatable("courier.headinajar.delivered_corpse", Component.translatable("item.headinajar.suture_kit"))
                        : Component.translatable("courier.headinajar.delivered"))
                : record.corpse() ? Component.translatable("courier.headinajar.seated_corpse", seat, Component.translatable("item.headinajar.suture_kit"))
                        : Component.translatable("courier.headinajar.seated", seat), false);
        return true;
    }
}
