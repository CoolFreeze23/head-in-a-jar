package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.item.CollarCamItem;
import com.coolfreeze23.headinajar.item.RelayGogglesItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The neuro-link between a headless body and its head: quality (Q, 0-100) from distance and surroundings,
 * and what happens when it fails. Server side.
 */
public final class NeuroLink {
    private static final double HOP_FACTOR = 0.97;
    public static final int QUALITY_TO_LINK = 20;
    /** Link quality across dimensions over an Entangled Pair, before surroundings. */
    public static final int ENTANGLED_ACROSS = 80;
    private static final int DEAD_LINK_GRACE = 100;
    /** The cloud band's row in {@link #environment}: flying through cloud, the link takes x0.9. */
    public static final double CLOUD_COVER = 0.9;

    /** Range of the goggles in blocks, after the Collar Cam's condition. */
    public static double range(JarState state) {
        double range = state.goggles().getItem() instanceof RelayGogglesItem goggles ? goggles.range() : 0;
        if (CollarCamItem.isCrooked(state.collar())) range *= 0.9;
        if (state.fitted(com.coolfreeze23.headinajar.module.ModuleType.HUB_ANTENNA) && state.charge() > 0) range *= 1.5;
        if (com.coolfreeze23.headinajar.item.QuantumItems.has(state.collar(), com.coolfreeze23.headinajar.item.QuantumItems.Upgrade.ANTENNA_WHIP)) range *= 1.25;
        return range;
    }

    /** Q from distance alone: full to half range, then falling to zero at the edge. */
    public static int fromDistance(double distance, double range) {
        if (range <= 0) return 0;
        if (distance <= range * 0.5) return 100;
        if (distance >= range) return 0;
        return (int) Math.round(100 * (1 - (distance - range * 0.5) / (range * 0.5)));
    }

    /** Multiplier for what surrounds the body. */
    public static double environment(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        double f = 1;
        if (player.isUnderWater() && !com.coolfreeze23.headinajar.item.QuantumItems.has(player, com.coolfreeze23.headinajar.item.QuantumItems.Upgrade.WATERPROOF_SEAL)) f *= 0.6;
        if (level.getBrightness(LightLayer.SKY, pos) == 0 && pos.getY() < level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 16) f *= 0.8;
        if (level.isThundering()) f *= 0.85;
        if (level.getPoiManager().getCountInRange(p -> p.is(PoiTypes.NETHER_PORTAL), pos, 8, PoiManager.Occupancy.ANY) > 0) f *= 0.7;
        if (player.hasEffect(MobEffects.DARKNESS)) f *= 0.5;
        // 0.8.3, Head in the Clouds: flying through the cloud band costs a tenth (standing on a peak in it costs nothing)
        if (Airship.inCloudBand(player) && Airship.flying(player)) f *= CLOUD_COVER;
        var fatigue = player.getEffect(MobEffects.DIG_SLOWDOWN);
        if (fatigue != null && fatigue.getAmplifier() >= 2) f *= 0.5;
        return f;
    }

    /** Q between this player and a spot (its head when LINKED, its body when a jar); -1 distance means another dimension. */
    public static int quality(ServerPlayer player, JarState state, HeadRegistry.Spot other) {
        if (state.carryingHead()) return 100;
        if (other == null) return 0;
        if (!other.dimension().equals(player.level().dimension())) {
            // an Entangled Pair carries the link between dimensions, with a quantum hiss
            return com.coolfreeze23.headinajar.item.QuantumItems.linked(state) ? (int) Math.round(ENTANGLED_ACROSS * environment(player) * jammers(player)) : 0;
        }
        double range = range(state);
        double best = fromDistance(player.position().distanceTo(other.pos()), range);
        if (best < 100 * HOP_FACTOR && range > 0 && player.getServer() != null) best = Math.max(best, viaMasts(player, other.pos(), range));
        // A mobile booster has only one hop. Even perfect legs cost 3%, and the legs must meet.
        double span = range + BOOSTER_RADIUS;
        if (best < 100 * HOP_FACTOR && range > 0 && player.position().distanceToSqr(other.pos()) < span * span)
            best = Math.max(best, viaBoosters(player, other.pos(), range));
        return (int) Math.round(best * environment(player) * jammers(player));
    }

    private record Hop(int index, double score) implements Comparable<Hop> {
        @Override
        public int compareTo(Hop other) {
            int order = Double.compare(other.score, score);
            return order == 0 ? Integer.compare(index, other.index) : order;
        }
    }

    /** A route must work through unloaded stations. Only notify the dish if its chunk is already available. */
    private static void show(ServerPlayer player, BlockPos pos, BlockPos next, long now) {
        var chunk = player.serverLevel().getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk != null && chunk.getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.PowerBlockEntities.Station station) {
            if (next != null) station.route(next, now);
            else station.jammed(now);
        }
    }

    /**
     * The best link through Relay Masts: the head reaches a mast within the goggles' range, masts reach each other within
     * their radius, and the last mast reaches the body. A path is as good as its weakest hop, less 3% per mast.
     */
    static double viaMasts(ServerPlayer player, net.minecraft.world.phys.Vec3 head, double range) {
        return viaMasts(player, head, range, true);
    }

    /** Read-only inquiries (the Courier's quote) must not light a route on the player's behalf. */
    static double viaMasts(ServerPlayer player, net.minecraft.world.phys.Vec3 head, double range, boolean display) {
        var network = RelayRegistry.get(player.getServer()).network(player.level().dimension());
        if (network == null || network.masts.isEmpty()) return 0;
        long now = player.level().getGameTime();
        var masts = network.graph();
        int n = masts.length;
        double[] scores = new double[n];
        int[] predecessor = new int[n];
        java.util.Arrays.fill(predecessor, -1);
        var frontier = new java.util.PriorityQueue<Hop>();
        for (int i = 0; i < n; i++) {
            if (!network.masts.get(masts[i].pos()).powered(now)) {
                scores[i] = -1;
                continue;
            }
            scores[i] = fromDistance(head.distanceTo(masts[i].at()), range) * HOP_FACTOR;
            if (scores[i] > 0) frontier.add(new Hop(i, scores[i]));
        }
        // Every additional hop reduces the score, so an extracted maximum cannot improve later.
        while (!frontier.isEmpty()) {
            Hop step = frontier.remove();
            int i = step.index();
            if (step.score() != scores[i]) continue;
            var from = masts[i];
            for (var bucket : from.nearby()) for (int j : bucket) {
                if (scores[j] < 0 || scores[j] >= scores[i] * HOP_FACTOR) continue;
                var to = masts[j];
                int hop = fromDistance(from.at().distanceTo(to.at()), Math.min(from.radius(), to.radius()));
                double candidate = Math.min(scores[i], hop) * HOP_FACTOR;
                if (candidate > scores[j]) {
                    scores[j] = candidate;
                    predecessor[j] = i;
                    frontier.add(new Hop(j, candidate));
                }
            }
        }
        double result = 0;
        int last = -1;
        for (int i = 0; i < n; i++) {
            if (scores[i] <= result) continue;
            double score = Math.min(scores[i], fromDistance(player.position().distanceTo(masts[i].at()), masts[i].radius()));
            if (score > result) {
                result = score;
                last = i;
            }
        }
        if (!display) return result;
        BlockPos next = player.blockPosition();
        for (int i = last; i >= 0; i = predecessor[i]) {
            show(player, masts[i].pos(), next, now);
            next = masts[i].pos();
        }
        return result;
    }

    /** How far a mecha's Signal Booster reaches the body, as a Relay Mast does. */
    public static final double BOOSTER_RADIUS = 96;

    /**
     * A mecha with a Signal Booster and charge is a Relay Mast that walks: the head reaches the machine within the
     * goggles' range, the machine reaches the body within a mast's radius, less 3% for the hop. Its owner's link and the
     * links of those its owner trusts.
     */
    static double viaBoosters(ServerPlayer player, net.minecraft.world.phys.Vec3 head, double range) {
        HeadRegistry heads = HeadRegistry.get(player);
        double best = 0;
        for (var m : player.serverLevel().getEntitiesOfClass(com.coolfreeze23.headinajar.entity.MechaEntity.class, player.getBoundingBox().inflate(BOOSTER_RADIUS),
                e -> e.isAlive() && e.battery() > 0 && e.has(com.coolfreeze23.headinajar.mecha.MechaModule.SIGNAL_BOOSTER))) {
            if (m.owner() != null && !m.owner().equals(player.getUUID()) && !heads.trusts(m.owner(), player)) continue;
            var at = m.position().add(0, m.getBbHeight(), 0);
            best = Math.max(best, Math.min(fromDistance(head.distanceTo(at), range), fromDistance(player.position().distanceTo(at), BOOSTER_RADIUS)) * HOP_FACTOR);
        }
        return best;
    }

    /** An enemy Signal Jammer within its radius cuts the link to 30%. Its owner and those they trust are immune. */
    static double jammers(ServerPlayer player) {
        if (player.getServer() == null) return 1;
        HeadRegistry heads = HeadRegistry.get(player);
        for (var jammer : RelayRegistry.get(player.getServer()).powered(RelayRegistry.Kind.JAMMER, player.level().dimension(), player.level().getGameTime())) {
            if (jammer.owner() != null && heads.trusts(jammer.owner(), player)) continue;
            if (player.position().distanceTo(net.minecraft.world.phys.Vec3.atCenterOf(jammer.pos())) <= jammer.radius()) {
                show(player, jammer.pos(), null, player.level().getGameTime());
                return 0.3;
            }
        }
        return 1;
    }

    /** Sample the link every ten server ticks for a decapitated player. */
    public static void tick(ServerPlayer player, JarState state) {
        if (player.tickCount % 10 != 0) return;
        HeadRegistry registry = HeadRegistry.get(player);
        if (state.form() == Form.LINKED) {
            HeadRegistry.Head head = registry.head(player.getUUID());
            if (state.carryingHead()) {
                state.setLink(100, 0);
                state.setDeadLinkTicks(0);
                return;
            }
            if (head == null || head.where() == HeadRegistry.Where.PLAYER || head.where() == HeadRegistry.Where.CARRIED) {
                // nothing to link to: a broken record; leave the player whole rather than stranded
                state.setLink(0, -1);
                state.setHeadAt(JarState.HEAD_UNKNOWN);
                return;
            }
            state.setHeadAt(head.where() == HeadRegistry.Where.CRADLE ? JarState.HEAD_DOCKED : JarState.HEAD_PLACED);
            boolean otherWorld = !head.spot().dimension().equals(player.level().dimension());
            int q = quality(player, state, head.spot());
            state.setLink(q, otherWorld ? -1 : (float) player.position().distanceTo(head.spot().pos()));
            // an Entangled Pair carries the link between dimensions; anything else loses it
            if (otherWorld && !com.coolfreeze23.headinajar.item.QuantumItems.linked(state)) {
                breakLink(player, Component.translatable("message.headinajar.link_lost.dimension", Component.translatable("item.headinajar.entangled_pair")));
                return;
            }
            // a link that was dead for two seconds or more and has come back before it broke says so
            if (q > 0 && state.deadLinkTicks() >= 40) {
                player.serverLevel().playSound(null, player.blockPosition(), com.coolfreeze23.headinajar.registry.ModSounds.LINK_RESTORED.get(),
                        net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
            }
            state.setDeadLinkTicks(q == 0 ? state.deadLinkTicks() + 10 : 0);
            if (state.deadLinkTicks() >= DEAD_LINK_GRACE) {
                breakLink(player, Component.translatable("message.headinajar.link_lost", Component.keybind("key.headinajar.jar_menu")));
            }
        } else if (state.form() == Form.JAR) {
            HeadRegistry.Body body = registry.body(player.getUUID());
            if (body == null || body.corpse() || state.collar().isEmpty()) {
                state.setLink(0, -1);
                return;
            }
            boolean otherWorld = !body.spot().dimension().equals(player.level().dimension());
            state.setLink(quality(player, state, body.spot()), otherWorld ? -1 : (float) player.position().distanceTo(body.spot().pos()));
        }
    }

    /** The link failed: the player wakes up in their head and the body stays standing. */
    public static void breakLink(ServerPlayer player, Component why) {
        if (FormActions.linkedToJar(player)) {
            player.displayClientMessage(why, true);
            com.coolfreeze23.headinajar.Advance.grant(player, "link_lost");
            player.serverLevel().playSound(null, player.blockPosition(), com.coolfreeze23.headinajar.registry.ModSounds.LINK_LOST.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
        }
    }

    public static boolean manualUnlinkAllowed() {
        return !Config.SPEC.isLoaded() || Config.ALLOW_MANUAL_UNLINK.get();
    }

    private NeuroLink() {
    }
}
