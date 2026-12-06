package com.coolfreeze23.headinajar.client.jars;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.client.fx.Comfort;
import com.coolfreeze23.headinajar.client.fx.FxColors;
import com.coolfreeze23.headinajar.client.fx.FxParticle;
import com.coolfreeze23.headinajar.fx.Fx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 0.8.3, the jars and the Cradle: the client side of the creative pass's jar looks.
 * <ul>
 *     <li>The Cure ({@link Fx#CHO_CHEER}): a snowball pops out of the Chief Happiness Officer's valve, flies on an arc to
 *     the other jar and splats on its glass; the splat fades over 5 s ({@link JarDecals}); the cured head snaps up at
 *     the moment it lands.</li>
 *     <li>Stage by Stage ({@link Fx#GHAST_HATCH}): the Cradle flings its blanket off (its dock controller) and a burst of
 *     saline flies off the ghastling as it leaves the chair.</li>
 *     <li>Visitor Hours: the ghastlings this client has loaded, gathered once a tick ({@link Visitors}).</li>
 *     <li>Labelled Tears: the Ghast Tear's {@code headinajar:donor} item property (1 when it carries a donor).</li>
 * </ul>
 * Nothing here sends anything; it draws what the server's memos and the synced state say.
 */
public final class JarsClient {
    private JarsClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(JarsClient::properties));
        NeoForge.EVENT_BUS.addListener(JarsClient::tick);
        NeoForge.EVENT_BUS.addListener(JarsClient::render);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> forget());
    }

    // --- Labelled Tears ---------------------------------------------------------------------------------------------

    private static void properties() {
        // a Ghast Tear the company made carries its donor (the component is the tears' own, looked up by id): it wears
        // a paper tag on a string (models/item/ghast_tear.json overrides on this property)
        ItemProperties.register(Items.GHAST_TEAR, HeadInAJar.id("donor"), (stack, level, entity, seed) -> TearLabel.labelled(stack) ? 1 : 0);
        // 0.8.4: a jarred head in a Reduced Jar has its own sprite
        ItemProperties.register(com.coolfreeze23.headinajar.registry.ModRegistry.JARRED_HEAD.get(), HeadInAJar.id("reduced"),
                (stack, level, entity, seed) -> com.coolfreeze23.headinajar.form.Downsizing.reduced(stack) ? 1 : 0);
        // 0.8.4: an oversize head in its Overflow Bell (1, as measured and drawn), a giant's reduced on intake (2)
        ItemProperties.register(com.coolfreeze23.headinajar.registry.ModRegistry.JARRED_HEAD.get(), HeadInAJar.id("bigness"),
                (stack, level, entity, seed) -> bigness(stack));
    }

    private static float bigness(net.minecraft.world.item.ItemStack stack) {
        var type = com.coolfreeze23.headinajar.item.JarredHeadItem.type(stack);
        if (type == null) return 0;
        var entity = com.coolfreeze23.headinajar.item.JarredHeadItem.entityTag(stack);
        if (com.coolfreeze23.headinajar.form.BigHeads.giant(type, entity)) return 2;
        return com.coolfreeze23.headinajar.client.JarredHeadRenderer.bell(type, com.coolfreeze23.headinajar.client.JarredHeadRenderer.size(entity),
                entity.contains("VillagerData") ? entity.getCompound("VillagerData") : null, com.coolfreeze23.headinajar.item.JarredHeadItem.jar(stack)) > 0 ? 1 : 0;
    }

    // --- the memos --------------------------------------------------------------------------------------------------

    /** A snowball in flight from one jar's valve to another's glass. */
    private record Flight(Vec3 from, Vec3 to, long start, int ticks, double height, BlockPos target) {
        Vec3 at(double t) {
            double u = Math.max(0, Math.min(1, t / ticks));
            // a thrown thing: steady across, a parabola up and down (it lands falling, easeIn into the contact)
            return from.lerp(to, u).add(0, 4 * height * u * (1 - u), 0);
        }
    }

    private static final List<Flight> FLIGHTS = new ArrayList<>();
    /** When each cured head's snowball landed (game time), by its plinth's position: it snaps up then. */
    private static final Map<BlockPos, Long> CURED = new HashMap<>();
    /** The cured head's slump kept until the snowball lands (game time it lands), by position. */
    private static final Map<BlockPos, Long> CURING = new HashMap<>();
    /** Cured heads that were turned to the wall by a grievance when the snowball left: they stay turned until it lands. */
    private static final java.util.Set<BlockPos> WALLED = new java.util.HashSet<>();

    /** Handles the jars' memos; returns false for a kind that is not ours. */
    public static boolean handle(Fx fx) {
        var level = Minecraft.getInstance().level;
        if (level == null) return false;
        switch (fx.kind()) {
            case Fx.CHO_CHEER -> {
                cheer(fx.a(), fx.b());
                return true;
            }
            case Fx.GHAST_HATCH -> {
                hatch(fx.a());
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /**
     * The Cure: {@code from} the Chief Happiness Officer's valve, {@code to} the target jar's glass. A pop at the valve
     * (the snowball's throw, pitched up, and crumbs of snow), then the flight: 10-20 ticks by distance, an arc a quarter of the
     * distance high (at least half a block).
     */
    public static void cheer(Vec3 from, Vec3 to) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        double d = from.distanceTo(to);
        int ticks = (int) Math.max(10, Math.min(20, Math.round(8 + d * 1.5)));
        BlockPos target = plinthNear(to);
        Flight f = new Flight(from, to, level.getGameTime(), ticks, Math.max(0.5, d * 0.25), target);
        FLIGHTS.add(f);
        if (target != null) CURING.put(target, f.start + ticks);
        // the server's new band can arrive before the snowball does: a head facing the wall keeps facing it until then
        if (target != null && level.getBlockEntity(target) instanceof JarredHeadBlockEntity h
                && h.band() == com.coolfreeze23.headinajar.staff.Band.GRIEVANCE) WALLED.add(target);
        level.playLocalSound(from.x, from.y, from.z, SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5f, 1.3f, false);
        // a few crumbs of snow pop out of the valve with it (three puffs of smoke read as a chimney in the film)
        ItemParticleOption snow = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SNOWBALL));
        for (int i = 0; i < Comfort.particles(3); i++) {
            level.addParticle(snow, from.x, from.y + 0.05, from.z, (i - 1) * 0.03, 0.12, 0);
        }
    }

    /** The jarred head's plinth nearest a point on its glass (within a block and a half), or null. */
    private static BlockPos plinthNear(Vec3 at) {
        var level = Minecraft.getInstance().level;
        BlockPos best = null;
        double bestD = 2.25;
        BlockPos c = BlockPos.containing(at);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-1, -1, -1), c.offset(1, 1, 1))) {
            if (level.getBlockEntity(p) instanceof JarredHeadBlockEntity) {
                double dd = Vec3.atBottomCenterOf(p).add(0, 0.7, 0).distanceToSqr(at);
                if (dd < bestD) {
                    bestD = dd;
                    best = p.immutable();
                }
            }
        }
        return best;
    }

    private static void land(Flight f) {
        var level = Minecraft.getInstance().level;
        Vec3 p = f.to;
        level.playLocalSound(p.x, p.y, p.z, SoundEvents.SNOW_BREAK, SoundSource.NEUTRAL, 0.6f, 1.4f, false);
        ItemParticleOption snow = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SNOWBALL));
        for (int i = 0; i < Comfort.particles(8); i++) {
            double a = i * Math.PI / 4;
            level.addParticle(snow, p.x, p.y, p.z, Math.cos(a) * 0.06, 0.08 + (i % 3) * 0.02, Math.sin(a) * 0.06);
        }
        if (f.target != null) {
            JarDecals.splat(f.target, f.from, level.getGameTime());
            CURED.put(f.target, level.getGameTime());
        }
    }

    /**
     * Stage by Stage: the ghastling leaves the chair at {@code seat}. The Cradle flings its blanket off (its dock
     * controller plays the fling from now), and saline flies off the newborn: a ring of droplets and a puff.
     */
    public static void hatch(Vec3 seat) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        BlockPos c = BlockPos.containing(seat);
        for (BlockPos p : new BlockPos[]{c, c.below(), c.above()}) {
            if (level.getBlockEntity(p) instanceof LifeSupportCradleBlockEntity cradle) {
                cradle.hatchSeen();
                break;
            }
        }
        for (int i = 0; i < Comfort.particles(10); i++) {
            double a = i * Math.PI / 5;
            FxParticle d = FxParticle.make(FxParticle.Look.DROPLET, seat.add(0, 0.5, 0), new Vec3(Math.cos(a) * 0.09, 0.12, Math.sin(a) * 0.09));
            if (d != null) d.color(FxColors.WET).size(0.06f).gravity(0.7f).life(14).add();
        }
        level.addParticle(ParticleTypes.POOF, seat.x, seat.y + 0.6, seat.z, 0, 0.03, 0);
    }

    /**
     * Extra pitch (degrees, down) for a cured head: until its snowball lands it keeps the slump it had (12 degrees down),
     * then snaps up, easeOutBack over 6 ticks (a 3-degree overshoot past level), to the pose its new band holds. Zero
     * when no cure is under way, and while the server's band change has not arrived (the head is still drawn low then).
     */
    public static float curePitch(JarredHeadBlockEntity head, double now, boolean low) {
        if (low) return 0;
        BlockPos pos = head.getBlockPos();
        Long landsAt = CURING.get(pos);
        if (landsAt != null && now < landsAt) return 12;
        Long landed = CURED.get(pos);
        if (landed == null) return 0;
        double t = (now - landed) / 6.0;
        if (t >= 1) return 0;
        // easeOutBack from 12 to 0: 1 - (1 + c3 (u-1)^3 + c1 (u-1)^2) of the way, c1 0.9 (about 3 degrees past level)
        double u = Math.max(0, t), c1 = 0.9, c3 = c1 + 1;
        double e = 1 + c3 * Math.pow(u - 1, 3) + c1 * Math.pow(u - 1, 2);
        return (float) (12 * (1 - e));
    }

    /**
     * How far a cured head that faced the wall still faces it (1 = all the way): all the way until its snowball lands,
     * then it comes round over 6 ticks (easeOutCubic), with the snap-up. Zero for any other head.
     */
    public static float cureWall(JarredHeadBlockEntity head, double now) {
        BlockPos pos = head.getBlockPos();
        if (!WALLED.contains(pos)) return 0;
        Long landsAt = CURING.get(pos);
        if (landsAt != null && now < landsAt) return 1;
        Long landed = CURED.get(pos);
        if (landed == null) return 0;
        double t = (now - landed) / 6.0;
        if (t >= 1) return 0;
        double u = Math.max(0, t);
        return (float) Math.pow(1 - u, 3);
    }

    // --- per tick and per frame ---------------------------------------------------------------------------------------

    private static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        Visitors.gather(mc.level);
        long now = mc.level.getGameTime();
        for (Iterator<Flight> it = FLIGHTS.iterator(); it.hasNext(); ) {
            Flight f = it.next();
            if (now - f.start >= f.ticks) {
                land(f);
                it.remove();
            }
        }
        CURING.values().removeIf(t -> now - t > 40);
        CURED.values().removeIf(t -> now - t > 40);
        WALLED.removeIf(p -> !CURING.containsKey(p) && !CURED.containsKey(p));
        JarDecals.tick(now);
    }

    /** The snowballs in flight, drawn as vanilla draws a thrown snowball: its item sprite facing the camera. */
    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || FLIGHTS.isEmpty()) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        double now = mc.level.getGameTime() + pt;
        PoseStack pose = event.getPoseStack() == null ? new PoseStack() : event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        ItemStack ball = new ItemStack(Items.SNOWBALL);
        for (Flight f : FLIGHTS) {
            double t = now - f.start;
            if (t < 0 || t > f.ticks) continue;
            Vec3 p = f.at(t);
            pose.pushPose();
            pose.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(p));
            mc.getItemRenderer().renderStatic(ball, ItemDisplayContext.GROUND, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                    pose, buffers, mc.level, 0);
            pose.popPose();
        }
        buffers.endBatch();
    }

    private static void forget() {
        FLIGHTS.clear();
        CURED.clear();
        WALLED.clear();
        CURING.clear();
        Visitors.gather(null);
        JarDecals.forget();
    }
}
