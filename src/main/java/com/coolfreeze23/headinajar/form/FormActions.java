package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.HeadSatchelItem;
import com.coolfreeze23.headinajar.item.LifeSupportJarItem;
import com.coolfreeze23.headinajar.menu.JarMenu;
import com.coolfreeze23.headinajar.module.Telekinesis;
import com.coolfreeze23.headinajar.network.Network;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Form changes. Server side only. */
public final class FormActions {
    /** The body keeps what it wears below the neck; a helmet stays with the head. */
    public static final EquipmentSlot[] BODY_ARMOR = {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    /** Players whose next death is a real one even while linked (their head was destroyed). */
    public static final Set<UUID> REAL_DEATH = new HashSet<>();

    public static JarState state(Player player) {
        return player.getData(ModRegistry.JAR_STATE);
    }

    private static HeadRegistry registry(ServerPlayer player) {
        return HeadRegistry.get(player);
    }

    /** Apply a confirmed loss once, or return a jar the world refused to place when its Cradle broke. */
    public static void reconcileHead(ServerPlayer player) {
        HeadRegistry registry = registry(player);
        UUID id = player.getUUID();
        Boolean heat = registry.takeHeadLoss(id);
        JarState state = state(player);
        if (state.form() != Form.LINKED || state.carryingHead()) return;
        if (heat != null) {
            REAL_DEATH.add(id);
            try {
                player.hurt(JarPeril.source(player, heat ? JarPeril.HEAD_BURNED : JarPeril.HEAD_LOST, null, null), Float.MAX_VALUE);
            } finally {
                REAL_DEATH.remove(id);
            }
            return;
        }
        HeadRegistry.Head head = registry.head(id);
        if (head != null && head.where() == HeadRegistry.Where.CARRIED) {
            state.setCarryingHead(true);
            registry.setHead(id, new HeadRegistry.Head(HeadRegistry.Where.CARRIED, HeadRegistry.Spot.of(player), null));
            Network.sync(player);
            com.coolfreeze23.headinajar.feedback.Warnings.warn(player, 20, "head.cradle_returned");
        }
    }

    // --- the Separation Chair -------------------------------------------------------------------

    /**
     * The chair's result: the player stands up as their own headless body, LINKED to a head that the chair leaves
     * on its outlet shelf, or docks straight into a nearby Cradle.
     */
    public static boolean separate(ServerPlayer player, ItemStack jar, ItemStack goggles, ItemStack collar, Vec3 outlet,
                                   LifeSupportCradleBlockEntity cradle) {
        JarState state = state(player);
        if (state.form().isDecapitated()) return false;
        boolean docked = cradle != null && cradle.free();
        boolean compact = !state.reduced() && jar.getItem() instanceof LifeSupportJarItem j && j.compact();
        // Keep the patient whole until the world accepts the head. A refused spawn must leave even the helmet alone.
        if (!docked && placeHead(player, outlet, player.getYRot(), goggles.copyWithCount(1), compact) == null) return false;
        state.setForm(Form.LINKED);
        state.setSlots(jar.getItem() instanceof LifeSupportJarItem j ? j.slots() : 3);
        state.setCompact(compact);
        // 0.8.4: a downsized head is cut into a Reduced Jar whatever jar was loaded, and stays downsized
        if (state.reduced()) {
            state.setSlots(Downsizing.SLOTS);
            state.setCompact(false);
        }
        state.setCharge(state.chargeCapacity());
        state.fillJar();
        state.setGoggles(goggles.copyWithCount(1));
        state.setCollar(collar.copyWithCount(1));
        state.setBody(null);
        state.setCarryingHead(false);
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!helmet.isEmpty()) {
            give(player, helmet.copy());
            player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }
        if (docked) dock(player, cradle);
        player.refreshDimensions();
        Network.sync(player);
        return true;
    }

    /** Puts the player's head down in the world as a Head Jar. */
    private static HeadJarEntity placeHead(ServerPlayer player, Vec3 at, float yaw, ItemStack goggles, boolean compact) {
        ServerLevel level = player.serverLevel();
        HeadJarEntity head = new HeadJarEntity(ModRegistry.HEAD_JAR.get(), level);
        head.moveTo(at.x, at.y, at.z, yaw, 0);
        head.setOwner(player.getUUID(), player.getGameProfile().getName());
        head.setGoggles(goggles);
        head.setCompact(compact);
        head.setReduced(state(player).reduced());
        if (!level.addFreshEntity(head)) {
            Refusals.deny(player, "head.no_room");
            return null;
        }
        registry(player).setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.ENTITY, HeadRegistry.Spot.of(head), head.getUUID()));
        return head;
    }

    private static void dock(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        cradle.dock(player.getUUID(), player.getGameProfile().getName(), state(player).goggles());
        cradle.setCompact(state(player).compact());
        cradle.setReduced(state(player).reduced());
        BlockPos pos = cradle.getBlockPos();
        registry(player).setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.CRADLE,
                new HeadRegistry.Spot(cradle.getLevel().dimension(), Vec3.atBottomCenterOf(pos)), null));
        // a Cradle with no power or no saline docks the head and keeps nothing topped up: say so, and what feeds it
        // (0.8.4: else a downsized head is told where its Rehydration is)
        if (!cradle.tellWhatIsMissing(player) && state(player).reduced()) {
            player.displayClientMessage(com.coolfreeze23.headinajar.supplier.Lines.of("message.headinajar.therapy.rehydrate_hint"), true);
        }
    }

    // --- swapping between body and head -------------------------------------------------------------

    /**
     * LINKED to JAR: the body is left standing and the player wakes up in their head, wherever it is.
     * Used by the Swap key and when the link breaks.
     */
    public static boolean linkedToJar(ServerPlayer player) {
        return linkedToJar(player, false);
    }

    private static boolean linkedToJar(ServerPlayer player, boolean boardingHost) {
        JarState state = state(player);
        if (state.form() != Form.LINKED) return false;
        HeadRegistry registry = registry(player);
        HeadRegistry.Head head = registry.head(player.getUUID());
        if (head == null && !state.carryingHead()) return false;
        // 0.8.3: aboard a happy ghast, the body left behind keeps its seat (it does not drop out of the sky)
        var ghast = com.coolfreeze23.headinajar.airship.Airship.ghastUnder(player);

        HeadlessBody body = leaveBody(player);
        if (body == null) return false;
        // what the body was going through stays with the body: a burning body burns on, the jar wakes up cool
        body.setRemainingFireTicks(player.getRemainingFireTicks());
        body.fallDistance = player.fallDistance;
        registry.setBody(player.getUUID(), new HeadRegistry.Body(body.getUUID(), HeadRegistry.Spot.of(body), false));
        state.setBody(body.getUUID());
        net.minecraft.server.level.ServerLevel bodyLevel = player.serverLevel();
        Vec3 collar = body.position().add(0, LINKED_COLLAR, 0);
        // Boarding goes straight onto the host. A carried head on foot needs its own patch of floor.
        Vec3 beside = state.carryingHead() && !boardingHost && !player.isPassenger()
                ? CarriedHeadLanding.beside(player, body, FormEvents.jarSize(state)) : null;
        becomeHead(player, state, head, beside);
        if (ghast != null) com.coolfreeze23.headinajar.airship.Airship.keepSeat(body, ghast);
        swapSeen(bodyLevel, collar, player.serverLevel(), player.getEyePosition(), body.getId(), player.getId(), -1);
        com.coolfreeze23.headinajar.body.BodyServer.power(body, false);
        return true;
    }

    /** Keep ownership on the player until the level accepts the new body. */
    private static HeadlessBody leaveBody(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        HeadlessBody body = new HeadlessBody(ModRegistry.HEADLESS_BODY.get(), level);
        body.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        body.setYBodyRot(player.yBodyRot);
        body.setOwner(player.getUUID(), player.getGameProfile().getName());
        body.setCollar(!state(player).collar().isEmpty());
        for (EquipmentSlot slot : BODY_ARMOR) {
            body.setItemSlot(slot, player.getItemBySlot(slot).copy());
        }
        if (!level.addFreshEntity(body)) return null;
        for (EquipmentSlot slot : BODY_ARMOR) player.setItemSlot(slot, ItemStack.EMPTY);
        moveGenes(player, body);
        if (body.hasData(ModRegistry.GENES)) Network.syncGenes(body);
        moveNausea(player, body);
        return body;
    }

    /**
     * Nausea (from the chair or the Suture Kit) is the body's: it stays with the body when the mind leaves it, and comes
     * back when the mind steps in again. A jar keeping it drew the effect's purple motes inside its own small box, at its
     * eye, as large flat shapes over the view. In tight spaces the jar can still wake inside the body, so the
     * body gives off no motes either.
     */
    public static void moveNausea(net.minecraft.world.entity.LivingEntity from, net.minecraft.world.entity.LivingEntity to) {
        MobEffectInstance nausea = from.getEffect(MobEffects.CONFUSION);
        if (nausea == null) return;
        from.removeEffect(MobEffects.CONFUSION);
        to.addEffect(new MobEffectInstance(nausea.getEffect(), nausea.getDuration(), nausea.getAmplifier(), nausea.isAmbient(),
                !(to instanceof HeadlessBody), nausea.showIcon()));
    }

    /** Genes belong to the body: they move with it between the player entity and a Headless Body. */
    public static void moveGenes(net.minecraft.world.entity.LivingEntity from, net.minecraft.world.entity.LivingEntity to) {
        var genes = from.getData(ModRegistry.GENES);
        if (genes.isEmpty()) return;
        to.getData(ModRegistry.GENES).copyFrom(genes);
        genes.clear();
        if (from instanceof ServerPlayer p) Network.syncGenes(p);
        if (to instanceof ServerPlayer p) Network.syncGenes(p);
    }

    /** A carried head without a safe landing wakes in place, as does one dropped by a dying body. */
    private static void becomeHead(ServerPlayer player, JarState state, HeadRegistry.Head head, Vec3 beside) {
        HeadRegistry registry = registry(player);
        ServerLevel headLevel = head == null ? null : player.server.getLevel(head.spot().dimension());
        Vec3 to = null;
        net.minecraft.world.entity.LivingEntity seat = null;
        if (!state.carryingHead() && head != null && head.where() != HeadRegistry.Where.CARRIED && headLevel != null) {
            Vec3 spot = head.where() == HeadRegistry.Where.CRADLE ? head.spot().pos().add(0, 0.5, 0) : head.spot().pos();
            // a record below the world is a head that is gone: never teleport anyone into the void
            if (spot.y >= headLevel.getMinBuildHeight()) to = spot;
        }
        registry.setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.PLAYER, HeadRegistry.Spot.of(player), null));
        // the player is the head now: it leaves its Cradle or the floor at once, so a swap straight back finds the
        // Cradle free and nothing is left standing in the world meanwhile
        if (head != null && headLevel != null) {
            if (head.where() == HeadRegistry.Where.CRADLE && headLevel.getBlockEntity(BlockPos.containing(head.spot().pos())) instanceof LifeSupportCradleBlockEntity cradle
                    && player.getUUID().equals(cradle.owner())) {
                cradle.clear();
            } else if (head.where() == HeadRegistry.Where.ENTITY && head.entity() != null && headLevel.getEntity(head.entity()) instanceof HeadJarEntity placed) {
                // 0.8.3: a head riding a happy ghast gives its seat to the player waking up in it
                seat = com.coolfreeze23.headinajar.airship.Airship.ghastUnder(placed);
                placed.discard();
            }
        }
        state.setCarryingHead(false);
        // a jar may pass any portal, so the form changes first and a head in another dimension is reached
        state.setForm(Form.JAR);
        state.setDeadLinkTicks(0);
        player.setSprinting(false);
        player.clearFire();
        player.fallDistance = 0;
        player.stopRiding();
        if (beside != null) player.teleportTo(beside.x, beside.y, beside.z);
        if (to != null) {
            // a head set down on a Charging Dock wakes side-on to the dock's column, never looking into it
            float yaw = player.getYRot();
            var dock = head.where() == HeadRegistry.Where.ENTITY ? com.coolfreeze23.headinajar.block.ChargingDockBlock.under(headLevel,
                    FormEvents.jarSize(state).makeBoundingBox(to)) : null;
            if (dock != null) yaw = com.coolfreeze23.headinajar.block.ChargingDockBlock.sideOn(dock.getBlockState(), yaw);
            player.teleportTo(headLevel, to.x, to.y, to.z, yaw, player.getXRot());
            player.setYHeadRot(yaw);
            if (seat != null && seat.level() == player.level()) com.coolfreeze23.headinajar.airship.Airship.keepSeat(player, seat);
        }
        if (beside != null || to != null) registry.setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.PLAYER, HeadRegistry.Spot.of(player), null));
        player.refreshDimensions();
        Network.sync(player);
        // body to head: the static wipe sweeps down (its click lands mid-wipe, 5 ticks in)
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.FxSounds.SWAP_DOWN.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    /** Where a standing body's collar is, above its feet. */
    private static final double LINKED_COLLAR = 1.3;

    /**
     * What a bystander sees of a swap: one memo near where the mind leaves (a mote from {@code from} to {@code to}, or
     * straight up and away when the other end is over 32 blocks off or in another world), and one near where it arrives
     * when that is far. {@code leftBehind} powers down, {@code entered} shakes awake; {@code dir} 1 head to body, -1 back.
     */
    private static void swapSeen(net.minecraft.server.level.ServerLevel fromLevel, Vec3 from, net.minecraft.server.level.ServerLevel toLevel, Vec3 to,
                                 int leftBehind, int entered, int dir) {
        boolean far = fromLevel != toLevel || from.distanceTo(to) > 32;
        com.coolfreeze23.headinajar.fx.Fx.send(fromLevel, com.coolfreeze23.headinajar.fx.Fx.of(com.coolfreeze23.headinajar.fx.Fx.SWAP, from, to,
                leftBehind, far ? -1 : entered, far ? 0 : dir));
        if (far) {
            com.coolfreeze23.headinajar.fx.Fx.send(toLevel, com.coolfreeze23.headinajar.fx.Fx.of(com.coolfreeze23.headinajar.fx.Fx.SWAP, to, to, -1, entered, 2));
        }
    }

    /**
     * JAR to LINKED: put the head down here (or into the Cradle under it) and wake up in the body. When it can't, the
     * player is told why and what to do instead.
     */
    public static boolean jarToLinked(ServerPlayer player) {
        JarState state = state(player);
        HeadRegistry registry = registry(player);
        HeadRegistry.Body body = registry.body(player.getUUID());
        if (state.form() != Form.JAR) return false;
        if (body == null) return Refusals.deny(player, "swap.no_body", Component.translatable("block.headinajar.body_printer"));
        // a corpse takes the head back only by hand: the Suture Kit, used on it as a jar
        if (body.corpse()) return Refusals.deny(player, "swap.corpse", Component.translatable("item.headinajar.suture_kit"));
        if (state.collar().isEmpty()) {
            return Refusals.deny(player, "swap.no_collar", Component.translatable("item.headinajar.collar_cam"), Component.translatable("item.headinajar.suture_kit"));
        }
        ServerLevel level = player.server.getLevel(body.spot().dimension());
        if (level == null || body.spot().pos().y < level.getMinBuildHeight()) {
            // the body went where no one comes back from: forget it rather than follow it
            registry.setBody(player.getUUID(), null);
            state.setBody(null);
            return Refusals.deny(player, "swap.no_body", Component.translatable("block.headinajar.body_printer"));
        }
        int quality = NeuroLink.quality(player, state, body.spot());
        if (quality <= NeuroLink.QUALITY_TO_LINK) return Refusals.deny(player, "swap.weak_signal", quality, Component.translatable("block.headinajar.relay_mast"));
        LifeSupportCradleBlockEntity cradle = LifeSupportCradleBlockEntity.under(player);
        // 0.8.3: aboard a happy ghast, the set-down head keeps the jar's seat (it rides as luggage; nobody steers)
        var ghast = com.coolfreeze23.headinajar.airship.Airship.ghastUnder(player);
        HeadJarEntity left = null;
        if (cradle != null && cradle.free()) dock(player, cradle);
        else {
            left = placeHead(player, player.position(), player.getYRot(), state.goggles(), state.compact());
            if (left == null) return false;
        }
        Telekinesis.release(player, state);

        Vec3 to = body.spot().pos();
        net.minecraft.server.level.ServerLevel fromLevel = player.serverLevel();
        Vec3 goggles = player.getEyePosition();
        // still a jar while it travels, so the link reaches a body in another dimension (an Entangled Pair)
        player.teleportTo(level, to.x, to.y, to.z, player.getYRot(), player.getXRot());
        if (left != null && ghast != null) {
            player.stopRiding();
            com.coolfreeze23.headinajar.airship.Airship.keepSeat(left, ghast);
        }
        // Older worlds could deliver a printed body while the owner was offline. Adopt the record before
        // changing form, even if its chunk has not ticked yet and the attachment still identifies the old body.
        state.setBody(body.entity());
        state.setForm(Form.LINKED);
        player.refreshDimensions();
        Network.sync(player);
        // the body entity steps into the player when it next ticks (its chunk may still be loading)
        if (level.getEntity(body.entity()) instanceof HeadlessBody entity) absorbBody(player, entity);
        // head to body: the static wipe sweeps up, heard where the head was left and where the body wakes
        fromLevel.playSound(null, goggles.x, goggles.y, goggles.z, com.coolfreeze23.headinajar.fx.FxSounds.SWAP_UP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        level.playSound(null, to.x, to.y, to.z, com.coolfreeze23.headinajar.fx.FxSounds.SWAP_UP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        swapSeen(fromLevel, goggles, level, to.add(0, LINKED_COLLAR, 0), -1, player.getId(), 1);
        com.coolfreeze23.headinajar.body.BodyServer.power(player, true);
        return true;
    }

    /** A LINKED player takes over their standing body: it disappears into them and its armour goes back on. */
    public static void absorbBody(ServerPlayer player, HeadlessBody body) {
        JarState state = state(player);
        if (body.isRemoved() || !body.getUUID().equals(state.body())) return;
        for (EquipmentSlot slot : BODY_ARMOR) {
            ItemStack worn = body.getItemBySlot(slot);
            if (worn.isEmpty()) continue;
            ItemStack current = player.getItemBySlot(slot);
            if (!current.isEmpty()) give(player, current);
            player.setItemSlot(slot, worn.copy());
            body.setItemSlot(slot, ItemStack.EMPTY);
        }
        moveGenes(body, player);
        moveNausea(body, player);
        state.setBody(null);
        registry(player).setBody(player.getUUID(), null);
        // 0.8.3: a body seated aboard a happy ghast (the Courier's In-Flight Delivery) gives its seat to the player
        var seat = com.coolfreeze23.headinajar.airship.Airship.ghastUnder(body);
        body.discard();
        if (seat != null && seat.level() == player.level() && player.getVehicle() == null) com.coolfreeze23.headinajar.airship.Airship.keepSeat(player, seat);
    }

    // --- hosts ---------------------------------------------------------------------------------------

    /**
     * A jar climbs onto a host body and takes it over. A linked body carrying its own head leaves the body standing
     * and moves into the host. Returns whether the jar is now HOSTED.
     */
    public static boolean mountHost(ServerPlayer player, net.minecraft.world.entity.Mob host) {
        JarState state = state(player);
        if (!com.coolfreeze23.headinajar.host.Hosts.isHost(host) || !host.isAlive()) return false;
        // a body with a seconded head on staff takes no jar until the head is unseated
        if (com.coolfreeze23.headinajar.staff.second.Secondees.seated(host)) {
            return Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(host), "secondment.boarding_seconded");
        }
        if (host.isVehicle() && !(host.getFirstPassenger() == null)) return false;
        boolean mecha = host instanceof com.coolfreeze23.headinajar.entity.MechaEntity;
        // someone else's mecha is refused before a linked player is put into their head for nothing
        if (host instanceof com.coolfreeze23.headinajar.entity.MechaEntity m && !m.isOwnedBy(player)) {
            return Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(m), "mecha.not_yours");
        }
        boolean swapped = false;
        if (state.form() == Form.LINKED && state.carryingHead()) {
            if (!linkedToJar(player, true)) return false;
            swapped = true;
        }
        if (state.form() != Form.JAR) return false;
        Telekinesis.release(player, state);
        if (!player.startRiding(host, true)) {
            // the head is out of the satchel by now: say where the player is, not just that the climb failed
            if (swapped) Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(host), "host.mount_failed", host.getDisplayName());
            return false;
        }
        state.setForm(mecha ? Form.PILOT : Form.HOSTED);
        // a sneak held to get here (the satchel's set-down) is not a sneak to get off: it has to be pressed again
        player.setShiftKeyDown(false);
        registry(player).setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.PLAYER, HeadRegistry.Spot.of(player), null));
        player.refreshDimensions();
        Network.sync(player);
        var data = com.coolfreeze23.headinajar.host.Hosts.data(host);
        if (!data.handshaken && !data.shell) Network.startHandshake(player, host);
        if (host instanceof com.coolfreeze23.headinajar.entity.MechaEntity boarded) {
            com.coolfreeze23.headinajar.Advance.grant(player, "boarded");
            if (boarded.frame() == com.coolfreeze23.headinajar.mecha.MechaFrame.COLOSSUS || boarded.frame() == com.coolfreeze23.headinajar.mecha.MechaFrame.EXECUTIVE) {
                com.coolfreeze23.headinajar.Advance.grant(player, "heavy_head");
            }
        } else if (data.shell) {
            // A rider can dismount before the next once-a-second Guideposts check.
            com.coolfreeze23.headinajar.Advance.grant(player, "shell");
        } else {
            com.coolfreeze23.headinajar.Advance.grant(player, "hosted");
            com.coolfreeze23.headinajar.genetics.Directory.file(player, host.getType(), com.coolfreeze23.headinajar.genetics.Directory.Stamp.RIDDEN);
            if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(host.getType()).toString().equals("brazil_legends:headless_mule")) {
                com.coolfreeze23.headinajar.Advance.grant(player, "mula");
            }
        }
        if (mecha) player.serverLevel().playSound(null, host.getX(), host.getY(), host.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_PLUG_IN.get(), SoundSource.PLAYERS, 1, 0.6f);
        else com.coolfreeze23.headinajar.body.BodyServer.seat(player, host);
        return true;
    }

    /** The jar leaves its host (sneak, or the host died): it sits where the neck was. */
    public static void leaveHost(ServerPlayer player) {
        JarState state = state(player);
        if (state.form() != Form.HOSTED && state.form() != Form.PILOT) return;
        if (player.getVehicle() != null) player.stopRiding();
        state.setForm(Form.JAR);
        player.refreshDimensions();
        Network.sync(player);
    }

    // --- carrying and docking the head ----------------------------------------------------------------

    /** A LINKED player with a Head Satchel picks up their own placed head. */
    public static boolean pickUpHead(ServerPlayer player, HeadJarEntity head) {
        JarState state = state(player);
        if (state.form() != Form.LINKED || !player.getUUID().equals(head.ownerId()) || !hasSatchel(player)) return false;
        state.setCarryingHead(true);
        registry(player).setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.CARRIED, HeadRegistry.Spot.of(player), null));
        head.discard();
        Network.sync(player);
        HeadSatchelItem.packed(player);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_BAGGED.get(), SoundSource.PLAYERS, 1, 1);
        return true;
    }

    /** A LINKED player takes their head out of a Cradle into the satchel. */
    public static boolean undock(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        JarState state = state(player);
        if (state.form() != Form.LINKED || !player.getUUID().equals(cradle.owner()) || !hasSatchel(player)) return false;
        cradle.clear();
        state.setCarryingHead(true);
        registry(player).setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.CARRIED, HeadRegistry.Spot.of(player), null));
        Network.sync(player);
        HeadSatchelItem.packed(player);
        return true;
    }

    /** A LINKED player puts their carried head into an empty Cradle. */
    public static boolean dockCarried(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        JarState state = state(player);
        if (state.form() != Form.LINKED || !state.carryingHead() || !cradle.free()) return false;
        state.setCarryingHead(false);
        dock(player, cradle);
        Network.sync(player);
        player.serverLevel().playSound(null, cradle.getBlockPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 0.8f);
        return true;
    }

    /** A LINKED player sets their carried head down on the ground in front of them. */
    public static boolean setDownHead(ServerPlayer player) {
        JarState state = state(player);
        if (state.form() != Form.LINKED || !state.carryingHead()) return false;
        // aimed at a Charging Dock within reach, the head goes onto its plate
        BlockPos aimed = com.coolfreeze23.headinajar.block.ChargingDockBlock.aimed(player);
        if (aimed != null) return setDownHeadAt(player, com.coolfreeze23.headinajar.block.ChargingDockBlock.top(aimed));
        Vec3 at = player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(0.8));
        // facing a wall, the head goes down at the feet instead of inside the wall (a dock there takes it on its plate)
        var footprint = FormEvents.jarSize(state).makeBoundingBox(at);
        if (com.coolfreeze23.headinajar.block.ChargingDockBlock.under(player.level(), footprint) == null
                && !player.level().noCollision(net.minecraft.world.phys.AABB.ofSize(at.add(0, 0.5, 0), 0.86, 0.95, 0.86))) at = player.position();
        return setDownHeadAt(player, at);
    }

    /**
     * A LINKED player sets their carried head down at this spot. A spot overlapping a Charging Dock puts the head on the
     * middle of its plate, never sunk into it.
     */
    public static boolean setDownHeadAt(ServerPlayer player, Vec3 at) {
        JarState state = state(player);
        if (state.form() != Form.LINKED || !state.carryingHead()) return false;
        var footprint = FormEvents.jarSize(state).makeBoundingBox(at);
        var dock = com.coolfreeze23.headinajar.block.ChargingDockBlock.under(player.level(), footprint);
        if (dock != null) at = com.coolfreeze23.headinajar.block.ChargingDockBlock.top(dock.getBlockPos());
        // set down facing whoever set it down; on a dock, side-on to its column (as the jar wakes there)
        float yaw = player.getYRot() + 180;
        if (dock != null) yaw = com.coolfreeze23.headinajar.block.ChargingDockBlock.sideOn(dock.getBlockState(), yaw);
        if (placeHead(player, at, yaw, state.goggles(), state.compact()) == null) return false;
        state.setCarryingHead(false);
        Network.sync(player);
        return true;
    }

    /** Fits new Relay Goggles on your own head (placed or docked); the old pair comes back. */
    public static boolean fitGoggles(ServerPlayer player, ItemStack goggles, HeadJarEntity head, LifeSupportCradleBlockEntity cradle) {
        JarState state = state(player);
        if (!state.form().isDecapitated() || !(goggles.getItem() instanceof com.coolfreeze23.headinajar.item.RelayGogglesItem)) return false;
        ItemStack old = state.goggles();
        state.setGoggles(goggles.copyWithCount(1));
        give(player, old.copy());
        if (head != null) head.setGoggles(state.goggles());
        if (cradle != null) cradle.dock(player.getUUID(), player.getGameProfile().getName(), state.goggles());
        Network.sync(player);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_GOGGLES.get(), SoundSource.PLAYERS, 1, 1.2f);
        return true;
    }

    /** Called every tick for a LINKED player. */
    public static void noteGround(ServerPlayer player) {
        if (player.onGround() && player.getY() > player.level().getMinBuildHeight()) state(player).lastGround = HeadRegistry.Spot.of(player);
    }

    public static boolean hasSatchel(Player player) {
        // any satchel counts, renamed or dyed or worn: the item, not its exact data
        return player.getInventory().hasAnyMatching(s -> s.is(ModRegistry.HEAD_SATCHEL.get()))
                || com.coolfreeze23.headinajar.compat.Compat.wearsCurio(player, ModRegistry.HEAD_SATCHEL.get());
    }

    // --- dying -----------------------------------------------------------------------------------

    /**
     * A LINKED body reached 0 health: not a death. The body becomes a corpse holding the player's things
     * (per config) and the player wakes up in their head with full health.
     */
    public static boolean bodyDied(ServerPlayer player) {
        return bodyDied(player, false);
    }

    /** As {@link #bodyDied(ServerPlayer)}; a body that fell out of the world leaves its corpse where it last stood. */
    public static boolean bodyDied(ServerPlayer player, boolean fellOut) {
        JarState state = state(player);
        if (state.form() != Form.LINKED) return false;
        HeadRegistry.Head head = registry(player).head(player.getUUID());
        if (fellOut) {
            HeadRegistry.Spot ground = state.lastGround;
            if (ground == null || !ground.dimension().equals(player.level().dimension())) ground = head != null && head.where() != HeadRegistry.Where.CARRIED ? head.spot() : null;
            ServerLevel groundLevel = ground == null ? null : player.server.getLevel(ground.dimension());
            if (groundLevel != null) player.teleportTo(groundLevel, ground.pos().x, ground.pos().y, ground.pos().z, player.getYRot(), player.getXRot());
            player.setDeltaMovement(Vec3.ZERO);
        }
        String rule = Config.get(Config.LINK_LOSS_INVENTORY, "corpse");
        HeadlessBody corpse = leaveBody(player);
        if (corpse == null) return false; // normal death retains control of the intact inventory
        switch (rule) {
            case "keep" -> {
            }
            case "vanilla" -> player.getInventory().dropAll();
            default -> corpse.takeInventory(player);
        }
        // the player is told once, below (HR's card would say the same again)
        corpse.becomeCorpse(null, false);
        registry(player).setBody(player.getUUID(), new HeadRegistry.Body(corpse.getUUID(), HeadRegistry.Spot.of(corpse), true));
        state.setBody(corpse.getUUID());
        // a carried head falls out where the body fell
        if (state.carryingHead()) head = new HeadRegistry.Head(HeadRegistry.Where.CARRIED, HeadRegistry.Spot.of(player), null);
        player.setHealth(player.getMaxHealth());
        player.removeAllEffects();
        player.clearFire();
        player.setAirSupply(player.getMaxAirSupply());
        player.fallDistance = 0;
        becomeHead(player, state, head, null);
        player.displayClientMessage(Component.translatable("message.headinajar.body_died", Component.translatable("item.headinajar.suture_kit")), false);
        return true;
    }

    /** A real death: the jar breaks. Drops modules, goggles and collar; an idle living body gives out. */
    public static void shatter(ServerPlayer player) {
        JarState state = state(player);
        if (!state.form().isDecapitated()) return;
        Telekinesis.release(player, state);
        for (int i = 0; i < JarState.MAX_SLOTS; i++) {
            ItemStack module = state.module(i);
            if (!module.isEmpty()) player.spawnAtLocation(module.copy());
            state.setModule(i, ItemStack.EMPTY);
        }
        if (!state.goggles().isEmpty()) player.spawnAtLocation(state.goggles().copy());
        if (!state.collar().isEmpty()) player.spawnAtLocation(state.collar().copy());
        state.setGoggles(ItemStack.EMPTY);
        state.setCollar(ItemStack.EMPTY);
        if (state.body() != null && player.serverLevel().getEntity(state.body()) instanceof HeadlessBody body && !body.isCorpse()) {
            body.collapse();
        }
        registry(player).clear(player.getUUID());
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_SHATTER.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    // --- putting the head back on -------------------------------------------------------------------

    /**
     * The Suture Kit: a LINKED player holding their own head, or a jar at its own body or corpse, becomes whole.
     * Goggles and collar come off a little worn.
     */
    public static boolean suture(ServerPlayer player, HeadlessBody body) {
        return suture(player, body, false);
    }

    /** Only available after inspecting one's own corpse without a kit and confirming with empty hands. */
    public static boolean emergencySuture(ServerPlayer player, HeadlessBody body) {
        return body != null && body.confirmRecovery(player) && suture(player, body, true);
    }

    private static boolean suture(ServerPlayer player, HeadlessBody body, boolean sacrificeJar) {
        JarState state = state(player);
        if (state.form() == Form.LINKED && state.carryingHead()) {
            // the body is the player already
        } else if (state.form() == Form.JAR && body != null && player.getUUID().equals(body.ownerId())) {
            Telekinesis.release(player, state);
            player.teleportTo((net.minecraft.server.level.ServerLevel) body.level(), body.getX(), body.getY(), body.getZ(), body.getYRot(), player.getXRot());
            for (EquipmentSlot slot : BODY_ARMOR) {
                ItemStack worn = body.getItemBySlot(slot);
                if (worn.isEmpty()) continue;
                ItemStack current = player.getItemBySlot(slot);
                if (!current.isEmpty()) give(player, current);
                player.setItemSlot(slot, worn.copy());
                body.setItemSlot(slot, ItemStack.EMPTY);
            }
            if (body.isCorpse()) {
                body.giveInventoryTo(player);
                player.setHealth(Math.min(player.getMaxHealth(), 6));
            }
            moveGenes(body, player);
            body.discard();
        } else {
            return false;
        }
        returnJar(player, state, sacrificeJar);
        give(player, wear(state.goggles()));
        give(player, wear(state.collar()));
        state.setGoggles(ItemStack.EMPTY);
        state.setCollar(ItemStack.EMPTY);
        state.setCarryingHead(false);
        state.setBody(null);
        state.setForm(Form.BODY);
        registry(player).clear(player.getUUID());
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600));
        player.getAbilities().flying = player.getAbilities().flying && player.isCreative();
        player.onUpdateAbilities();
        player.refreshDimensions();
        Network.sync(player);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.SUTURE.get(), SoundSource.PLAYERS, 1, 0.7f);
        com.coolfreeze23.headinajar.body.BodyServer.tool(player, null, com.coolfreeze23.headinajar.fx.Fx.TOOL_SUTURE);
        com.coolfreeze23.headinajar.Advance.grant(player, "reattached");
        return true;
    }

    private static ItemStack wear(ItemStack stack) {
        if (stack.isEmpty()) return stack;
        ItemStack worn = stack.copy();
        if (worn.isDamageableItem()) worn.setDamageValue(Math.min(worn.getMaxDamage() - 1, worn.getDamageValue() + worn.getMaxDamage() / 5));
        return worn;
    }

    /** v1 path: a jar puts its head straight back onto a body that has no Collar Cam (admin and test separations). */
    public static boolean reattach(ServerPlayer player, HeadlessBody body) {
        JarState state = state(player);
        if (state.form() != Form.JAR || !player.getUUID().equals(body.ownerId()) || body.isCorpse()) return false;
        Telekinesis.release(player, state);
        for (EquipmentSlot slot : BODY_ARMOR) {
            ItemStack worn = body.getItemBySlot(slot);
            if (worn.isEmpty()) continue;
            ItemStack current = player.getItemBySlot(slot);
            if (!current.isEmpty()) give(player, current);
            player.setItemSlot(slot, worn.copy());
            body.setItemSlot(slot, ItemStack.EMPTY);
        }
        returnJar(player, state, false);
        state.setForm(Form.BODY);
        state.setBody(null);
        registry(player).clear(player.getUUID());
        player.stopRiding();
        player.getAbilities().flying = player.getAbilities().flying && player.isCreative();
        player.onUpdateAbilities();
        player.refreshDimensions();
        player.teleportTo(player.serverLevel(), body.getX(), body.getY(), body.getZ(), body.getYRot(), player.getXRot());
        moveGenes(body, player);
        moveNausea(body, player);
        body.discard();
        Network.sync(player);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.REATTACH.get(), SoundSource.PLAYERS, 1.0f, 0.7f);
        com.coolfreeze23.headinajar.Advance.grant(player, "reattached");
        return true;
    }

    /**
     * Admin and test shortcut (v1): takes the head straight off into a jar, leaving a plain body with no Collar Cam.
     * Survival players use the Separation Chair.
     */
    public static boolean detach(ServerPlayer player, int slots) {
        JarState state = state(player);
        if (state.form().isDecapitated()) return false;
        ServerLevel level = player.serverLevel();
        HeadlessBody body = leaveBody(player);
        if (body == null) return false;
        state.setForm(Form.JAR);
        state.setSlots(slots);
        state.setCharge(state.chargeCapacity());
        state.fillJar();
        state.setBody(body.getUUID());
        registry(player).setBody(player.getUUID(), new HeadRegistry.Body(body.getUUID(), HeadRegistry.Spot.of(body), false));
        registry(player).setHead(player.getUUID(), new HeadRegistry.Head(HeadRegistry.Where.PLAYER, HeadRegistry.Spot.of(player), null));
        player.setSprinting(false);
        player.stopRiding();
        player.refreshDimensions();
        Network.sync(player);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.DETACH.get(), SoundSource.PLAYERS, 1.0f, 0.6f);
        level.sendParticles(ParticleTypes.BUBBLE_POP, player.getX(), player.getY() + 0.5, player.getZ(), 20, 0.3, 0.3, 0.3, 0.02);
        return true;
    }

    /**
     * The drive key in a jar: with a charged Wheels module, deploy or stow the wheels; without one, tip the jar on its
     * side so it can roll, very slowly (or sit it back up). Returns the message key.
     */
    public static String drive(ServerPlayer player) {
        JarState state = state(player);
        if (state.form() != Form.JAR) return null;
        if (state.has(com.coolfreeze23.headinajar.module.ModuleType.WHEELS)) {
            state.setTipped(false);
            state.setWheels(!state.wheels());
            player.serverLevel().playSound(null, player.blockPosition(), (state.wheels() ? com.coolfreeze23.headinajar.fx.HouseSounds.WHEELS_DOWN : com.coolfreeze23.headinajar.fx.HouseSounds.WHEELS_UP).get(), SoundSource.PLAYERS, 1, com.coolfreeze23.headinajar.fx.HouseSounds.pitch(player.getRandom()));
            Network.sync(player);
            return state.wheels() ? "message.headinajar.wheels_down" : "message.headinajar.wheels_up";
        }
        state.setWheels(false);
        state.setTipped(!state.tipped());
        player.serverLevel().playSound(null, player.blockPosition(), (state.tipped() ? com.coolfreeze23.headinajar.fx.HouseSounds.TIP_OVER : com.coolfreeze23.headinajar.fx.HouseSounds.SIT_UP).get(), SoundSource.PLAYERS, 1, com.coolfreeze23.headinajar.fx.HouseSounds.pitch(player.getRandom()));
        Network.sync(player);
        return state.tipped() ? "message.headinajar.tipped" : "message.headinajar.upright";
    }

    /** All modules come back. Emergency reattachment alone costs the empty jar. */
    private static void returnJar(ServerPlayer player, JarState state, boolean sacrificeJar) {
        for (int i = 0; i < JarState.MAX_SLOTS; i++) {
            ItemStack module = state.module(i);
            if (!module.isEmpty()) give(player, module.copy());
            state.setModule(i, ItemStack.EMPTY);
        }
        // a downsized head's jar is the Reduced Jar (the head stays small on its body, until it is rehydrated)
        if (!sacrificeJar) give(player, new ItemStack(state.slots() > 5 ? ModRegistry.EXECUTIVE_JAR.get() : state.slots() > 3 ? ModRegistry.REINFORCED_JAR.get()
                : state.reduced() ? ModRegistry.REDUCED_JAR.get() : state.compact() ? ModRegistry.COMPACT_JAR.get() : ModRegistry.LIFE_SUPPORT_JAR.get()));
        state.setCompact(false);
    }

    public static void give(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    /** The Jar menu's "Let go" button: the head gives up, which resets everything. */
    public static void letGo(ServerPlayer player) {
        if (!state(player).form().isJarred()) return;
        player.kill();
    }

    public static void openMenu(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new JarMenu(id, inventory), Component.translatable("container.headinajar.jar")));
    }

    private FormActions() {
    }
}
