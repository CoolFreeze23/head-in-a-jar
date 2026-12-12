package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.airship.CargoNet;
import com.coolfreeze23.headinajar.client.fx.Comfort;
import com.coolfreeze23.headinajar.client.staff.WorkerLines;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.fx.Fx;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

/**
 * 0.8.4, the copper golem's looks on the client: what makes a hired copper golem read as a colleague and not a re-skinned
 * chest. Drawn by our own layer ({@link GolemLayer}) added to the golem's renderer, found by its entity type's id in
 * {@code AddLayers} (no class of the supplier's is named), and by poses set right after the golem model's own animation
 * ({@link GolemPoses}):
 * <ul>
 * <li>its staff fit (the lanyard, card, tie and rosette, the Hard Hat with the antenna through its crown, the picket card
 * held in front) is the staff look's own ({@code staff_fit/copper_golem.json}); the hat's bulb is lit by night here;</li>
 * <li>Tired Eyes: lids that come down a step each weathering stage, blinks slowed by stage, a Grievance's glare, the
 * glowing eyes cut to half-moons at night;</li>
 * <li>The Post, Visibly: what it carries ({@link CargoNet}, now sent for staff golems too) in both hands, held as a wild
 * golem holds its load;</li>
 * <li>Lean In ({@link Fx#GOLEM_LEAN}) and Nowhere to Put It ({@link Fx#GOLEM_SHRUG}), the chest moves a staff golem's own
 * brain no longer plays;</li>
 * <li>Head Down, Walking Fast ({@link Fx#SCAB}); Arms Out, or the Sit-In when it refuses ({@link Fx#WELLNESS}); the
 * Rollback Shimmer when the rod is struck ({@link Fx#WELLNESS_STRUCK});</li>
 * <li>Side-Eye: staff heads follow an unhired golem that walks past carrying something.</li>
 * </ul>
 * The stage is read from the golem's synced values ({@link Copper#stage}) and its texture from its own renderer, never by
 * file name. Without the supplier there is no copper golem, so none of this is ever drawn.
 */
public final class GolemLooks {
    public static final long NEVER = Long.MIN_VALUE / 4;

    /** What this client keeps per copper golem. */
    static final class State {
        long leanAt = NEVER, shrugAt = NEVER, scabAt = NEVER, wellAt = NEVER, struckAt = NEVER;
        Vec3 leanTo;
        boolean scab;
        /** The Wellness Point: 0 released, 1 standing, 2 refusing (sitting it out). */
        int wellness, wellnessWas;
        Vec3 rod;
        /** The texture drawn now, the one before it, and when it changed (the shimmer fades the old one off). */
        ResourceLocation texNow, texBefore;
        long texChangedAt = NEVER;
        /** The carry blend, chased each frame, and the frame it was chased to. */
        float carry, carryAt = Float.NaN;
        List<CargoNet.Load> cargo = List.of();
        /** The next blink's start (game time) and the one running. */
        long blinkAt = NEVER, nextBlink = NEVER;
    }

    /** What this client keeps per staff worker watching a golem go by (Side-Eye). */
    static final class Watch {
        int target = -1;
        float yaw;
        float at = Float.NaN;
        /** How much the watcher's head is ours this frame (1 while a golem is watched, 0 once its own look is back). */
        float weight;
    }

    private static final Int2ObjectMap<State> STATES = new Int2ObjectOpenHashMap<>();
    private static final Int2ObjectMap<Watch> WATCHES = new Int2ObjectOpenHashMap<>();
    private static ClientLevel in;

    private GolemLooks() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(GolemLooks::layers);
        NeoForge.EVENT_BUS.addListener(GolemLooks::tick);
        NeoForge.EVENT_BUS.register(GolemPoses.class);
    }

    /** Our layer on the copper golem's renderer, found by the type's id (absent without the supplier). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void layers(EntityRenderersEvent.AddLayers event) {
        Copper.golemType().ifPresent(type -> {
            if (event.getRenderer(type) instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer living) {
                living.addLayer(new GolemLayer(living));
            }
        });
    }

    static ClientLevel level() {
        var mc = Minecraft.getInstance();
        if (mc.level != in) {
            STATES.clear();
            WATCHES.clear();
            in = mc.level;
        }
        return in;
    }

    static long now() {
        ClientLevel level = level();
        return level == null ? 0 : level.getGameTime();
    }

    static State state(Entity e) {
        level();
        return STATES.computeIfAbsent(e.getId(), id -> new State());
    }

    static State peek(Entity e) {
        level();
        return STATES.get(e.getId());
    }

    static Watch watch(Entity e) {
        level();
        return WATCHES.get(e.getId());
    }

    /** Ticks since a moment, with the partial tick (a large number for one that never happened). */
    static float since(long at, float pt) {
        return at == NEVER ? 1e6f : now() - at + pt;
    }

    // --- from the server ------------------------------------------------------------------------------------------

    /** What a staff golem carries (the worker_cargo payload; a happy ghast's goes to its net). */
    public static boolean cargo(CargoNet.Cargo msg) {
        ClientLevel level = level();
        if (level == null) return false;
        Entity e = level.getEntity(msg.entity());
        if (!Copper.isGolem(e)) return false;
        state(e).cargo = List.copyOf(msg.loads());
        return true;
    }

    /** The golem's effect kinds (39-43). */
    public static void fx(Fx fx) {
        ClientLevel level = level();
        if (level == null) return;
        Entity e = level.getEntity(fx.entityA());
        if (!Copper.isGolem(e)) return;
        State s = state(e);
        long now = level.getGameTime();
        switch (fx.kind()) {
            case Fx.GOLEM_LEAN -> {
                s.leanAt = now;
                s.leanTo = fx.a();
            }
            case Fx.GOLEM_SHRUG -> {
                s.shrugAt = now;
                // the golem's own "nowhere to put it" (26.2's sound, by id: the supplier ships it)
                BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.withDefaultNamespace("entity.copper_golem.item_no_drop"))
                        .ifPresent(snd -> level.playLocalSound(e.getX(), e.getY() + 0.6, e.getZ(), snd, SoundSource.NEUTRAL, 1, 1, false));
            }
            case Fx.SCAB -> {
                boolean on = fx.arg() > 0.5f;
                if (on != s.scab) {
                    s.scab = on;
                    s.scabAt = now;
                }
            }
            case Fx.WELLNESS -> {
                int w = Math.round(fx.arg());
                if (w != s.wellness) {
                    s.wellnessWas = s.wellness;
                    s.wellness = w;
                    s.wellAt = now;
                }
                if (w != 0) s.rod = fx.a();
            }
            case Fx.WELLNESS_STRUCK -> s.struckAt = now;
            default -> {
            }
        }
    }

    // --- once a tick ----------------------------------------------------------------------------------------------------

    private static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        ClientLevel level = level();
        if (level == null || mc.isPaused() || !Copper.present()) return;
        long now = level.getGameTime();
        STATES.keySet().removeIf(id -> level.getEntity(id) == null);
        WATCHES.keySet().removeIf(id -> level.getEntity(id) == null);
        for (Entity e : level.entitiesForRendering()) {
            if (Copper.isGolem(e)) golem(level, e, now);
            else if (now % GolemMotion.SIDE_EVERY == Math.floorMod(e.getId(), GolemMotion.SIDE_EVERY) && WorkerLines.look(e) != null) {
                watcher(level, e);
            }
        }
    }

    private static void golem(ClientLevel level, Entity e, long now) {
        State s = peek(e);
        var look = WorkerLines.look(e);
        if (s == null && look == null) return;
        if (s == null) s = state(e);
        if (look == null) s.cargo = List.of();
        // the next blink, by stage (a staff golem's eyes only)
        int stage = Copper.stage(e);
        if (s.nextBlink == NEVER || now >= s.nextBlink) {
            if (s.nextBlink != NEVER) s.blinkAt = now;
            int st = Mth.clamp(stage, 0, 3);
            s.nextBlink = now + (long) GolemMotion.blinkLength(st) + GolemMotion.BLINK_GAP[st] + level.random.nextInt(GolemMotion.BLINK_SPREAD[st] + 1);
        }
        // the shimmer's afterglow: sparks off the bulb for a minute, thinning, and a wisp of smoke
        long struck = now - s.struckAt;
        if (s.struckAt != NEVER && struck > 0 && struck < GolemMotion.AFTER) {
            float left = 1 - struck / (float) GolemMotion.AFTER;
            Vec3 bulb = bulb(e);
            if (struck % GolemMotion.SPARK_EVERY == 0 && level.random.nextFloat() < left && Comfort.particles(1) > 0) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, bulb.x, bulb.y, bulb.z, (level.random.nextFloat() - 0.5) * 0.2,
                        0.05, (level.random.nextFloat() - 0.5) * 0.2);
            }
            if (struck % GolemMotion.SMOKE_EVERY == 0 && level.random.nextFloat() < left && Comfort.particles(1) > 0) {
                level.addParticle(ParticleTypes.SMOKE, bulb.x, bulb.y + 0.1, bulb.z, 0, 0.02, 0);
            }
        }
        // the struck flash's crackle, once, as it comes
        if (struck == 0) {
            Vec3 bulb = bulb(e);
            level.playLocalSound(bulb.x, bulb.y, bulb.z, net.minecraft.sounds.SoundEvents.COPPER_BULB_TURN_ON, SoundSource.NEUTRAL, 0.8f, 0.7f, false);
        }
        // rain dripping off the fingertips of a golem with its arms out
        if (s.wellness == 1 && now % GolemMotion.DRIP_EVERY == 0 && level.isRainingAt(BlockPos.containing(e.getX(), e.getY() + 1, e.getZ()))
                && e instanceof LivingEntity l) {
            float yaw = l.yBodyRot * Mth.DEG_TO_RAD;
            double lx = Mth.cos(yaw), lz = Mth.sin(yaw);
            for (int side = -1; side <= 1; side += 2) {
                double off = side * 13.3 / 16;
                level.addParticle(ParticleTypes.DRIPPING_WATER, e.getX() + lx * off, e.getY() + 7.4 / 16, e.getZ() + lz * off, 0, 0, 0);
            }
        }
    }

    /** Side-Eye: a staff worker picks the nearest unhired golem within reach that is carrying something, or none. */
    private static void watcher(ClientLevel level, Entity worker) {
        Entity best = null;
        double bestD = Double.MAX_VALUE;
        AABB box = worker.getBoundingBox().inflate(GolemMotion.SIDE_RANGE);
        for (Entity g : level.getEntities(worker, box, GolemLooks::carryingUnhired)) {
            double d = g.distanceToSqr(worker);
            if (d < bestD && d <= GolemMotion.SIDE_RANGE * GolemMotion.SIDE_RANGE) {
                best = g;
                bestD = d;
            }
        }
        if (best == null) {
            Watch w = WATCHES.get(worker.getId());
            if (w != null) w.target = -1;
            return;
        }
        WATCHES.computeIfAbsent(worker.getId(), id -> new Watch()).target = best.getId();
    }

    /** An unhired copper golem holding something (a wild golem's carry is a vanilla hand item, seen by every client). */
    static boolean carryingUnhired(Entity e) {
        return Copper.isGolem(e) && e instanceof LivingEntity l && WorkerLines.look(e) == null
                && (!l.getMainHandItem().isEmpty() || !l.getOffhandItem().isEmpty());
    }

    private static final double BULB_Y = 22 / 16.0;

    /** Top of the four-pixel antenna bulb, measured from the golem's feet in blocks. */
    public static double antennaTop(LivingEntity golem) {
        return (BULB_Y + 2 / 16.0) * golem.getScale();
    }

    /** The bulb's middle in the world (the head's yaw and nod left out: the sparks are a crackle, not a pin). */
    static Vec3 bulb(Entity e) {
        double scale = e instanceof LivingEntity l ? l.getScale() : 1;
        return e.position().add(0, BULB_Y * scale, 0);
    }

    /** A vanilla sound by id when this game has it (the supplier's golem sounds), else {@code or}. */
    static SoundEvent sound(String id, SoundEvent or) {
        return BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.withDefaultNamespace(id)).orElse(or);
    }
}
