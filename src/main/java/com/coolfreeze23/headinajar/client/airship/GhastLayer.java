package com.coolfreeze23.headinajar.client.airship;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.airship.CargoNet;
import com.coolfreeze23.headinajar.client.staff.StaffFit;
import com.coolfreeze23.headinajar.client.staff.WorkerLines;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Set;

/**
 * The company ghast's looks, drawn on the happy ghast's own renderer (added by type in {@link GhastLooks}). The worn
 * looks are drawn in the model's {@code body} part, so they follow its harness squeeze; the renderer draws the model
 * 4x, and that is undone here, so the looks' models are in our own pixels (art/entity/ghast_looks/ghast_frame.py).
 */
public class GhastLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final StaffFit.Frame BODY = new StaffFit.Frame(new StaffFit.Bone("root", "body"), new float[3], new float[3]);
    private static final GeoPiece BAND = new GeoPiece("hivis_band"), SHADES = new GeoPiece("ghast_shades"), TIE = new GeoPiece("ghast_tie"),
            NET = new GeoPiece("cargo_net"), BOOSTER = new GeoPiece("jar_booster");
    private static final ResourceLocation BAND_TEX = tex("hivis_band"), BAND_GLOW = tex("hivis_band_glow"),
            SHADES_TEX = tex("ghast_shades"), TIE_TEX = tex("ghast_tie"), NET_TEX = tex("cargo_net"), LINE_TEX = tex("cargo_net_line"),
            BOOSTER_TEX = tex("jar_booster");
    private static final ResourceLocation[] TEARS = {tex("tear_tracks_0"), tex("tear_tracks_1"), tex("tear_tracks_2"), tex("tear_tracks_3")};
    /** The cube's bottom, 8 ghast texels under the body's pivot, in our px once the 4x is undone. */
    private static final float BOTTOM = 32;
    /** The net's eyes, and its mouth's corners (cargo_net_geo.py: EYE, MOUTH, MOUTH_Y), px. */
    private static final float EYE = 36, EYE_Y = -2, MOUTH = 26, MOUTH_Y = -44, FLOOR_Y = -68;

    public GhastLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    private static ResourceLocation tex(String name) {
        return HeadInAJar.id("textures/entity/ghast/" + name + ".png");
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T ghast, float limbSwing, float limbSwingAmount,
                       float pt, float ageInTicks, float netHeadYaw, float headPitch) {
        if (ghast.isInvisible() || !Airship.isAdultHappyGhast(ghast)) return;
        GhastLooks.State s = GhastLooks.peek(ghast);
        WorkerLines.Look look = WorkerLines.look(ghast);
        boolean staff = look != null && com.coolfreeze23.headinajar.airship.CompanyLooks.wearsBand(ghast, look.colour);
        int overlay = LivingEntityRenderer.getOverlayCoords(ghast, 0);
        if (s != null) tears(pose, buffers, light, overlay, s, pt);
        boolean shades = s != null && GhastMotion.shades(GhastLooks.since(s.jingleAt, pt), s.jingleLength) != null;
        boolean net = look != null && com.coolfreeze23.headinajar.airship.CompanyLooks.slingsNet(ghast, look.colour, look.has(WorkerNet.CARRYING));
        if (staff || shades || net) {
            pose.pushPose();
            if (StaffFit.enter(pose, getParentModel(), BODY)) {
                pose.scale(0.25f, 0.25f, 0.25f);
                pose.translate(0, BOTTOM / 16f, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(180));
                if (staff) band(pose, buffers, light, overlay, ghast, pt);
                if (staff && WorkerNet.grade(look.bits) == com.coolfreeze23.headinajar.staff.Grades.TEAM_LEAD && !look.has(WorkerNet.NOTICE)) {
                    tie(pose, buffers, light, overlay, ghast, s == null ? GhastLooks.state(ghast) : s, pt);
                }
                if (shades) shades(pose, buffers, light, s, pt);
                if (net) net(pose, buffers, light, ghast, s == null ? GhastLooks.state(ghast) : s, pt);
            }
            pose.popPose();
        }
        if (s != null && s.boardedBy >= 0) booster(pose, buffers, light, ghast, s, pt);
    }

    // --- the Tear Tracks --------------------------------------------------------------------------------------------

    private void tears(PoseStack pose, MultiBufferSource buffers, int light, int overlay, GhastLooks.State s, float pt) {
        if (s.grievanceAt == GhastLooks.NEVER) return;
        float alpha = s.grieving ? 1 : GhastMotion.tearFade(GhastLooks.since(s.settledAt, pt));
        if (alpha <= 0.01f) return;
        int stage = GhastMotion.tearStage(GhastLooks.since(s.grievanceAt, pt));
        // the parent model again, in the tracks' sheet: only the tracks' texels are drawn, on the face as it moves
        getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(TEARS[stage])), light, overlay, GeoPiece.white(alpha));
    }

    // --- the Hi-Vis Band --------------------------------------------------------------------------------------------

    private static void band(PoseStack pose, MultiBufferSource buffers, int light, int overlay, LivingEntity ghast, float pt) {
        BAND.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(BAND_TEX)), light, overlay, 0xFFFFFFFF, null, null);
        // the reflective stripes, a second time and emissive, as strong as the light around them is weak
        float glow = glow(ghast, light, pt);
        if (glow > 0.02f) {
            int c = (int) (glow * 255);
            BAND.draw(pose, buffers.getBuffer(RenderType.eyes(BAND_GLOW)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    0xFF000000 | c << 16 | c << 8 | c, null, null);
        }
    }

    /** 0 in daylight or under a lamp, 1 in the dark: how much the tape shines. */
    static float glow(Entity e, int light, float pt) {
        var level = Minecraft.getInstance().level;
        float day = level == null ? 1 : level.getSkyDarken(pt);
        float lit = Math.max(LightTexture.block(light) / 15f, LightTexture.sky(light) / 15f * day);
        return Mth.clamp((0.7f - lit) / 0.4f, 0, 1);
    }

    // --- the Team Lead's tie ----------------------------------------------------------------------------------------

    private static void tie(PoseStack pose, MultiBufferSource buffers, int light, int overlay, LivingEntity ghast, GhastLooks.State s, float pt) {
        float now = GhastLooks.now() + pt;
        float dt = Float.isNaN(s.tieAt) ? 0 : Mth.clamp(now - s.tieAt, 0, 5);
        s.tieAt = now;
        float[] travel = travel(ghast, pt);
        if (dt > 0) GhastMotion.swingTie(s.tie, dt, travel[1], -travel[0]);
        GeoPiece.Hook hook = (bone, p) -> GeoPiece.aboutPivot(bone, p, () -> p.mulPose(new Quaternionf().rotateX(s.tie[0]).rotateZ(s.tie[1])));
        TIE.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TIE_TEX)), light, overlay, 0xFFFFFFFF, null, hook);
    }

    /** The ghast's travel this tick in the looks' frame (y up, front -Z): {x, z} blocks a tick (rotY(yaw - 180) of the world's). */
    static float[] travel(LivingEntity ghast, float pt) {
        double dx = ghast.getX() - ghast.xo, dz = ghast.getZ() - ghast.zo;
        float yaw = Mth.rotLerp(pt, ghast.yBodyRotO, ghast.yBodyRot);
        float a = (yaw - 180) * Mth.DEG_TO_RAD;
        return new float[]{(float) (dx * Mth.cos(a) + dz * Mth.sin(a)), (float) (-dx * Mth.sin(a) + dz * Mth.cos(a))};
    }

    // --- the Executive Shades ---------------------------------------------------------------------------------------

    private static void shades(PoseStack pose, MultiBufferSource buffers, int light, GhastLooks.State s, float pt) {
        float[] at = GhastMotion.shades(GhastLooks.since(s.jingleAt, pt), s.jingleLength);
        if (at == null || at[1] <= 0.01f) return;
        pose.pushPose();
        pose.translate(0, at[0] / 16f, 0);
        SHADES.draw(pose, buffers.getBuffer(RenderType.entityTranslucent(SHADES_TEX)), light, OverlayTexture.NO_OVERLAY, GeoPiece.white(at[1]), null, null);
        pose.popPose();
    }

    // --- the Cargo Net ----------------------------------------------------------------------------------------------

    private static final Set<String> HOOKS = Set.of("hooks"), BAG = Set.of("bag");

    private static void net(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity ghast, GhastLooks.State s, float pt) {
        step(ghast, s, pt);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(NET_TEX));
        NET.draw(pose, vc, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF, HOOKS, null);
        Quaternionf turn = new Quaternionf().rotateX(s.swing[0]).rotateZ(s.swing[1]);
        pose.pushPose();
        pose.mulPose(turn);
        NET.draw(pose, vc, light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF, BAG, null);
        items(pose, buffers, light, ghast, s.cargo);
        pose.popPose();
        // the four lines, from each eye to its corner of the bag's mouth as the bag hangs now
        VertexConsumer line = buffers.getBuffer(RenderType.entityCutoutNoCull(LINE_TEX));
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                Vector3f a = new Vector3f(sx * EYE, EYE_Y, sz * EYE);
                Vector3f b = turn.transform(new Vector3f(sx * MOUTH, MOUTH_Y, sz * MOUTH));
                rope(pose, line, a, b, light);
            }
        }
    }

    /** Steps the bag's swing to this frame from how the ghast travels (in its own frame), once a frame. */
    private static void step(LivingEntity ghast, GhastLooks.State s, float pt) {
        float now = GhastLooks.now() + pt;
        float dt = Float.isNaN(s.swingAt) ? 0 : Mth.clamp(now - s.swingAt, 0, 5);
        s.swingAt = now;
        if (dt <= 0) return;
        float[] travel = travel(ghast, pt);
        // the bag trails behind its travel: a pitch about x carries it along z, a roll about z along x
        GhastMotion.swing(s.swing, dt, travel[1], -travel[0]);
    }

    /** Up to four things in the net, each its own item model on the bag's floor; a bigger stack shows more copies. */
    private static void items(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity ghast, List<CargoNet.Load> loads) {
        var mc = Minecraft.getInstance();
        if (loads.isEmpty()) {
            // carrying, but this game has not been told what: the company's own crate
            loads = List.of(new CargoNet.Load(net.minecraft.world.item.Items.BARREL, 0));
        }
        float[][] slots = switch (loads.size()) {
            case 1 -> new float[][]{{0, 0}};
            case 2 -> new float[][]{{-10, 0}, {10, 0}};
            case 3 -> new float[][]{{-10, -8}, {10, -8}, {0, 10}};
            default -> new float[][]{{-10, -10}, {10, -10}, {-10, 10}, {10, 10}};
        };
        for (int i = 0; i < loads.size() && i < slots.length; i++) {
            CargoNet.Load l = loads.get(i);
            ItemStack stack = new ItemStack(l.item());
            for (int copy = 0; copy <= l.bucket(); copy++) {
                pose.pushPose();
                pose.translate(slots[i][0] / 16f + copy * 0.05f, (FLOOR_Y + 6 + copy * 3) / 16f, slots[i][1] / 16f - copy * 0.04f);
                pose.mulPose(Axis.YP.rotationDegrees(i * 37 + copy * 23));
                pose.scale(0.75f, 0.75f, 0.75f);
                mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, ghast.level(),
                        ghast.getId() * 4 + i);
                pose.popPose();
            }
        }
    }

    /** A rope 2 px round from {@code a} to {@code b} (px), its twist repeating every 8 px of its length. */
    private static void rope(PoseStack pose, VertexConsumer vc, Vector3f a, Vector3f b, int light) {
        Vector3f d = new Vector3f(b).sub(a);
        float len = d.length();
        if (len < 0.01f) return;
        pose.pushPose();
        pose.translate(a.x / 16f, a.y / 16f, a.z / 16f);
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), d.normalize()));
        var m = pose.last();
        float r = 1 / 16f, l = len / 16f, v = len / 8f;
        float[][] sides = {{-r, -r, r, -r, 0, 0, -1}, {r, -r, r, r, 1, 0, 0}, {r, r, -r, r, 0, 0, 1}, {-r, r, -r, -r, -1, 0, 0}};
        for (int i = 0; i < 4; i++) {
            float[] f = sides[i];
            float u0 = (i % 2) * 0.5f, u1 = u0 + 0.5f;
            vc.addVertex(m, f[0], 0, f[1]).setColor(-1).setUv(u0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m, f[4], f[5], f[6]);
            vc.addVertex(m, f[2], 0, f[3]).setColor(-1).setUv(u1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m, f[4], f[5], f[6]);
            vc.addVertex(m, f[2], l, f[3]).setColor(-1).setUv(u1, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m, f[4], f[5], f[6]);
            vc.addVertex(m, f[0], l, f[1]).setColor(-1).setUv(u0, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m, f[4], f[5], f[6]);
        }
        pose.popPose();
    }

    // --- the Jar Booster Seat ---------------------------------------------------------------------------------------

    private static final Set<String> STRAPS = Set.of("strap_a", "strap_b");

    private static void booster(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity ghast, GhastLooks.State s, float pt) {
        Entity jar = ghast.level().getEntity(s.boardedBy);
        if (jar == null || jar.getVehicle() != ghast) return;
        // a hosted happy ghast carries its jar in its own fitting (0.8.4), not on the booster seat
        if (com.coolfreeze23.headinajar.client.hostfit.HostFit.of(ghast) != null && com.coolfreeze23.headinajar.client.body.HostFx.headHidden(ghast)) return;
        float yaw = Mth.rotLerp(pt, ghast.yBodyRotO, ghast.yBodyRot);
        pose.pushPose();
        // undo the renderer's own steps (rotY(180 - yaw), the flip, its 4x, the 1.501 drop): world axes at the ghast
        pose.translate(0, 1.501f, 0);
        pose.scale(0.25f, 0.25f, 0.25f);
        pose.scale(-1, -1, 1);
        pose.mulPose(Axis.YP.rotationDegrees(-(180 - yaw)));
        var at = jar.getPosition(pt).subtract(ghast.getPosition(pt));
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        float open = GhastMotion.strap(GhastLooks.since(s.boardedAt, pt));
        GeoPiece.Hook hook = (bone, p) -> {
            if (!STRAPS.contains(bone.getName()) || open == 0) return;
            // each half swings out about its hinge on the ring: away from the jar
            float deg = open * GhastMotion.STRAP_OPEN_DEG * -Math.signum(bone.getPivotX());
            GeoPiece.aboutPivot(bone, p, () -> p.mulPose(Axis.ZP.rotationDegrees(deg)));
        };
        BOOSTER.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(BOOSTER_TEX)), light, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF, null, hook);
        pose.popPose();
    }
}
