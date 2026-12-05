package com.coolfreeze23.headinajar.client.airship;

import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.airship.CargoNet;
import com.coolfreeze23.headinajar.client.fx.Comfort;
import com.coolfreeze23.headinajar.client.staff.WorkerLines;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 0.8.3, the company ghast's looks on the client: what tells a company happy ghast from a wild one across a valley.
 * Drawn by our own layer ({@link GhastLayer}) added to the happy ghast's renderer, found by its entity type's id in
 * {@code AddLayers} (no class of the supplier's is named), and by a whole-body pose ({@link GhastPoses}):
 * <ul>
 * <li>the Hi-Vis Band on every hired adult happy ghast, its stripes shining as the light falls;</li>
 * <li>the Tear Tracks while it has a grievance on file, run down its face as it is filed and faded over a minute when
 * it is settled (the plain ghast's moan, once, as it is filed);</li>
 * <li>the Executive Shades on every happy ghast on the leads of whoever plays the premium jingle ({@link Fx#JINGLE}),
 * all of them bobbing in step on the beat;</li>
 * <li>the Cargo Net under a hauling one, with what it carries ({@link CargoNet});</li>
 * <li>Payday Catch: its wage, a snowball, thrown to its face ({@link Fx#WAGE_THROW}) and caught with a squash and a
 * wobble, its coo pitched up;</li>
 * <li>the Jar Booster Seat under a jar driving it, the strap clicking shut as it boards.</li>
 * </ul>
 * The Lanyard, Ghast Size is the staff look's own (the happy ghast's staff fit). Without the supplier there is no happy
 * ghast, so none of this is ever drawn.
 */
public final class GhastLooks {
    public static final long NEVER = Long.MIN_VALUE / 4;

    /** What this client keeps per happy ghast. */
    static final class State {
        boolean seen, grieving;
        long grievanceAt = NEVER, settledAt = NEVER;
        long jingleAt = NEVER;
        float jingleLength;
        long caughtAt = NEVER;
        long boardedAt = NEVER;
        int boardedBy = -1;
        /** The net's spring (pitch, roll, their speeds, radians) and the frame it was last stepped to. */
        final float[] swing = new float[4];
        float swingAt = Float.NaN;
        /** The Team Lead's tie's spring, the same way. */
        final float[] tie = new float[4];
        float tieAt = Float.NaN;
        List<CargoNet.Load> cargo = List.of();
    }

    /** A snowball on its way to a ghast's face. */
    private record Flight(Vec3 from, int ghast, long thrownAt) {
    }

    private static final Int2ObjectMap<State> STATES = new Int2ObjectOpenHashMap<>();
    private static final List<Flight> FLIGHTS = new ArrayList<>();
    private static ClientLevel in;

    private GhastLooks() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(GhastLooks::layers);
        NeoForge.EVENT_BUS.addListener(GhastLooks::tick);
        NeoForge.EVENT_BUS.addListener(GhastLooks::render);
        NeoForge.EVENT_BUS.register(GhastPoses.class);
    }

    /** Our layer on the happy ghast's renderer, found by the type's id (absent without the supplier). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void layers(EntityRenderersEvent.AddLayers event) {
        Airship.happyGhastType().ifPresent(type -> {
            if (event.getRenderer(type) instanceof LivingEntityRenderer living) living.addLayer(new GhastLayer(living));
        });
    }

    static ClientLevel level() {
        var mc = Minecraft.getInstance();
        if (mc.level != in) {
            STATES.clear();
            FLIGHTS.clear();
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

    /** Ticks since a moment, with the partial tick (a large number for one that never happened). */
    static float since(long at, float pt) {
        return at == NEVER ? 1e6f : now() - at + pt;
    }

    // --- from the server ------------------------------------------------------------------------------------------

    /** What a hauling ghast's net shows. */
    public static void cargo(CargoNet.Cargo msg) {
        if (level() == null) return;
        State s = STATES.computeIfAbsent(msg.entity(), id -> new State());
        s.cargo = List.copyOf(msg.loads());
    }

    /** The two effect kinds the looks draw: the premium jingle and a wage thrown. */
    public static void fx(Fx fx) {
        ClientLevel level = level();
        if (level == null) return;
        if (fx.kind() == Fx.JINGLE) jingle(level, fx);
        else if (fx.kind() == Fx.WAGE_THROW) throwWage(level, fx);
    }

    /** Every happy ghast on the leads of the one playing the jingle puts its shades on, all from this tick. */
    private static void jingle(ClientLevel level, Fx fx) {
        Entity holder = level.getEntity(fx.entityA());
        if (holder == null) return;
        long now = level.getGameTime();
        float length = Math.max(GhastMotion.MIN_JINGLE, fx.arg());
        for (Entity e : level.entitiesForRendering()) {
            if (e instanceof Mob mob && Airship.isAdultHappyGhast(mob) && mob.getLeashHolder() == holder) {
                State s = state(mob);
                s.jingleAt = now;
                s.jingleLength = length;
            }
        }
    }

    private static void throwWage(ClientLevel level, Fx fx) {
        Entity ghast = level.getEntity(fx.entityB());
        if (ghast == null || !Airship.isHappyGhast(ghast)) return;
        FLIGHTS.add(new Flight(fx.a(), ghast.getId(), level.getGameTime()));
        level.playLocalSound(fx.a().x, fx.a().y, fx.a().z, SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.6f,
                0.4f / (level.random.nextFloat() * 0.4f + 0.8f), false);
    }

    /** Where a ghast's mouth is (the middle of its smile, on its face), {@code pt} into the frame. */
    static Vec3 mouth(Entity ghast, float pt) {
        float yaw = ghast instanceof LivingEntity l ? Mth.rotLerp(pt, l.yBodyRotO, l.yBodyRot) : ghast.getYRot();
        float rad = yaw * Mth.DEG_TO_RAD;
        double scale = ghast instanceof LivingEntity l ? l.getScale() : 1;
        // the face is 2 blocks in front of the middle; the smile 0.875 blocks over the cube's bottom (row 12.5 of 16)
        Vec3 forward = new Vec3(-Mth.sin(rad), 0, Mth.cos(rad));
        return ghast.getPosition(pt).add(forward.scale(2.05 * scale)).add(0, 0.875 * scale, 0);
    }

    // --- once a tick --------------------------------------------------------------------------------------------------

    private static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        ClientLevel level = level();
        if (level == null || mc.isPaused()) return;
        long now = level.getGameTime();
        // snowballs that have arrived: caught
        for (Iterator<Flight> it = FLIGHTS.iterator(); it.hasNext(); ) {
            Flight f = it.next();
            Entity ghast = level.getEntity(f.ghast());
            if (ghast == null) {
                it.remove();
                continue;
            }
            if (now - f.thrownAt() >= GhastMotion.FLIGHT) {
                it.remove();
                caught(level, ghast);
            } else if ((now - f.thrownAt()) % 2 == 0) {
                // a thin trail of snow behind it, so the throw reads at a yard's width (0.8.3 client pass)
                Vec3 at = along(f, ghast, 0);
                if (at != null) level.addParticle(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 0, -0.01, 0);
            }
        }
        // what the staff look says of each happy ghast: its grievance, its first passenger
        STATES.keySet().removeIf(id -> level.getEntity(id) == null);
        for (Entity e : level.entitiesForRendering()) {
            if (!Airship.isHappyGhast(e)) continue;
            var look = WorkerLines.look(e);
            boolean grieving = look != null && look.has(WorkerNet.GRIEVANCE);
            State s = state(e);
            if (grieving && !s.grieving) {
                // seen for the first time already grieving (a late joiner): the tracks are already down its face
                s.grievanceAt = s.seen ? now : now - GhastMotion.RUN_STEP * GhastMotion.STAGES;
                s.settledAt = NEVER;
                if (s.seen) moan(level, e);
            } else if (!grieving && s.grieving) {
                s.settledAt = now;
            }
            s.grieving = grieving;
            s.seen = true;
            if (look == null) s.cargo = List.of();
            // the booster seat: a jar first aboard; the strap clicks shut on its tick
            Entity first = e.getFirstPassenger();
            int jar = boarded(e) ? first.getId() : -1;
            if (jar != s.boardedBy) {
                s.boardedBy = jar;
                s.boardedAt = jar < 0 ? NEVER : now;
            }
            if (jar >= 0 && now - s.boardedAt == (long) GhastMotion.STRAP_SHUT) {
                Vec3 p = first.position();
                level.playLocalSound(p.x, p.y + 0.9, p.z, com.coolfreeze23.headinajar.fx.HouseSounds.JAR_KNOCK.get(), SoundSource.PLAYERS,
                        0.5f, 1.6f, false);
            }
        }
    }

    /** A player in jar form is this ghast's first passenger (its driver). */
    static boolean boarded(Entity ghast) {
        return Airship.isAdultHappyGhast(ghast) && ghast.getFirstPassenger() instanceof Player p
                && p.getData(ModRegistry.JAR_STATE).form().isJarred();
    }

    /** The plain ghast's moan, once, quietly, as a grievance is filed: it is still smiling. */
    private static void moan(ClientLevel level, Entity e) {
        level.playLocalSound(e.getX(), e.getY() + 2, e.getZ(), SoundEvents.GHAST_AMBIENT, SoundSource.NEUTRAL, 0.6f, 1.1f, false);
    }

    /** The snowball reaches the mouth: a puff of snow, the coo pitched up, and the catch. */
    private static void caught(ClientLevel level, Entity ghast) {
        state(ghast).caughtAt = level.getGameTime();
        Vec3 m = mouth(ghast, 0);
        int n = Comfort.particles(8);
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / Math.max(1, n);
            level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SNOWBALL)), m.x, m.y, m.z,
                    Math.cos(a) * 0.08, 0.06, Math.sin(a) * 0.08);
        }
        level.addParticle(ParticleTypes.SNOWFLAKE, m.x, m.y, m.z, 0, 0.02, 0);
        // the puff: white clouds the size of the catch, so it reads beside a four-block face (0.8.3 client pass)
        int puffs = Comfort.particles(5);
        for (int i = 0; i < puffs; i++) {
            double a = i * Math.PI * 2 / Math.max(1, puffs) + 0.4;
            level.addParticle(ParticleTypes.CLOUD, m.x, m.y, m.z, Math.cos(a) * 0.05, 0.03, Math.sin(a) * 0.05);
        }
        SoundEvent coo = BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.withDefaultNamespace("entity.happy_ghast.ambient"))
                .orElse(SoundEvents.GHAST_AMBIENT);
        level.playLocalSound(m.x, m.y, m.z, coo, SoundSource.NEUTRAL, 0.8f, 1.3f, false);
    }

    // --- the snowballs in the air -----------------------------------------------------------------------------------

    /** Where a snowball in the air is: a straight line from the hand to the mouth, lifted by a parabola; null if landed. */
    private static Vec3 along(Flight f, Entity ghast, float pt) {
        float u = (ghast.level().getGameTime() - f.thrownAt() + pt) / GhastMotion.FLIGHT;
        if (u < 0 || u >= 1) return null;
        Vec3 to = mouth(ghast, pt);
        double rise = Math.max(f.from().y, to.y) - Math.min(f.from().y, to.y) + GhastMotion.ARC;
        return f.from().lerp(to, u).add(0, GhastMotion.arcHeight(u, rise / 2), 0);
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || FLIGHTS.isEmpty()) return;
        var mc = Minecraft.getInstance();
        ClientLevel level = level();
        if (level == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack() == null ? new PoseStack() : event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        ItemStack ball = new ItemStack(Items.SNOWBALL);
        for (Flight f : FLIGHTS) {
            Entity ghast = level.getEntity(f.ghast());
            if (ghast == null) continue;
            Vec3 at = along(f, ghast, pt);
            if (at == null) continue;
            pose.pushPose();
            pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
            pose.mulPose(event.getCamera().rotation());
            pose.mulPose(Axis.YP.rotationDegrees(180));
            // a wage the ghast's size: four times a thrown snowball (the ghast is drawn four times up), so the throw
            // reads across the yard
            pose.scale(GhastMotion.WAGE_SIZE, GhastMotion.WAGE_SIZE, GhastMotion.WAGE_SIZE);
            int light = LightTexture.pack(level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, net.minecraft.core.BlockPos.containing(at)),
                    level.getBrightness(net.minecraft.world.level.LightLayer.SKY, net.minecraft.core.BlockPos.containing(at)));
            mc.getItemRenderer().renderStatic(ball, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers, level, 0);
            pose.popPose();
        }
        buffers.endBatch();
    }
}
