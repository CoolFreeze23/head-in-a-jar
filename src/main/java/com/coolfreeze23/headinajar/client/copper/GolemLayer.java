package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.CargoNet;
import com.coolfreeze23.headinajar.client.staff.WorkerLines;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/**
 * The copper golem's looks that are drawn (its poses are {@link GolemPoses}'): the eyelids (Tired Eyes), the hat's lamp,
 * what it carries in its hands (The Post, Visibly), and the Rollback Shimmer's flash and the old stage fading off. The
 * staff fit (lanyard, hat, picket card) is drawn by the staff layer from {@code staff_fit/copper_golem.json}.
 * <p>
 * Every piece here is drawn in the golem model's own part space, so it moves with the head and arms as posed; sizes are
 * in model pixels. The lids are drawn with the golem's own texture (a texel of its forehead and one of its brow), so a lid
 * is always the stage's own copper, under any resource pack that keeps the golem's sheet layout.
 */
public class GolemLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    static final ResourceLocation LAMP = HeadInAJar.id("textures/entity/copper_looks/golem_lamp.png");
    static final ResourceLocation FLASH = HeadInAJar.id("textures/entity/copper_looks/golem_flash.png");

    /** The eyes on the head's front (head-local px): x from 1 to 3 either side, y -3 down to -1 (two texels). */
    static final float EYE_IN = 1, EYE_OUT = 3, EYE_TOP = -3, EYE_H = 2;
    /** Just in front of the head's front face (-5, grown 0.015 by the model). */
    static final float FACE_Z = -5.03f;
    /** The texels the lids are cut from (the golem's own sheet, 64 x 64): the forehead, and the brow for the lash. */
    static final float[] LID_TEXEL = {12, 10}, LASH_TEXEL = {11, 11};
    static final float LASH = 0.4f;
    /** The lamp's lens on the bulb's front (head-local px; the bulb's front face is at -2, shrunk 0.015). */
    static final float LAMP_X = 1, LAMP_TOP = -12, LAMP_BOTTOM = -10, LAMP_Z = -2.02f;
    /** A hand's tip, arm-local px (the arm box: x -3..0 on the right, 0..3 on the left, 10 long down from y -1). */
    static final float HAND_IN = 0, HAND_MID = 1.5f, HAND_Y = 8.5f;
    /** What it carries, drawn this big (a block 8 px across, between hands 8 px apart), and its copies by count. */
    static final float ITEM_SCALE = 0.5f, COPY_UP = 1, COPY_TURN = 8;

    public GolemLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T golem, float limbSwing, float limbSwingAmount,
                       float pt, float ageInTicks, float netHeadYaw, float headPitch) {
        if (golem.isInvisible() || !(getParentModel() instanceof HierarchicalModel<?> h)) return;
        GolemLooks.State s = GolemLooks.peek(golem);
        WorkerLines.Look look = WorkerLines.look(golem);
        boolean hat = golem.getItemBySlot(EquipmentSlot.HEAD).is(WorkRegistry.HARD_HAT.get());
        if (s == null && look == null && !hat) return;
        if (s == null) s = GolemLooks.state(golem);
        ModelPart root = h.root();
        if (!root.hasChild("body")) return;
        ModelPart body = root.getChild("body");
        if (!body.hasChild("head") || !body.hasChild("right_arm") || !body.hasChild("left_arm")) return;
        ModelPart head = body.getChild("head"), rightArm = body.getChild("right_arm"), leftArm = body.getChild("left_arm");
        int overlay = LivingEntityRenderer.getOverlayCoords(golem, 0);

        // the texture as drawn now: a change (weathering, or the rod's strike rolling it back) fades the old one off
        ResourceLocation tex = getTextureLocation(golem);
        if (s.texNow == null) s.texNow = tex;
        else if (!tex.equals(s.texNow)) {
            s.texBefore = s.texNow;
            s.texNow = tex;
            s.texChangedAt = GolemLooks.now();
        }
        float fade = s.texBefore == null ? 0 : GolemMotion.fade(GolemLooks.since(s.texChangedAt, pt));
        if (fade > 0.01f) {
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(s.texBefore)), light, overlay, white(fade));
            // the old copper is laid over the glowing eyes too: they are given back, as strongly as they were covered
            ResourceLocation eyes = eyes(s.texNow);
            if (eyes != null) {
                getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(eyes)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        grey(fade));
            }
        }
        float sinceStruck = GolemLooks.since(s.struckAt, pt);
        float flash = GolemMotion.flash(sinceStruck);
        if (flash > 0.01f) {
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(FLASH)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    grey(flash));
        }

        pose.pushPose();
        root.translateAndRotate(pose);
        body.translateAndRotate(pose);
        // what it carries, between its hands (to its right hand as it holds it up in the shrug)
        if (look != null && look.has(WorkerNet.CARRYING) && !look.has(WorkerNet.PICKET) && !s.cargo.isEmpty()) {
            carried(pose, buffers, light, golem, s, rightArm, leftArm, pt);
        }
        pose.pushPose();
        head.translateAndRotate(pose);
        float dark = dark(light, pt);
        if (look != null) lids(pose, buffers, light, overlay, golem, s, look, tex, dark, pt);
        if (hat) lamp(pose, buffers, dark);
        pose.popPose();
        pose.popPose();
    }

    // --- 4 Tired Eyes -----------------------------------------------------------------------------------------------

    private static void lids(PoseStack pose, MultiBufferSource buffers, int light, int overlay, LivingEntity golem, GolemLooks.State s,
                             WorkerLines.Look look, ResourceLocation tex, float dark, float pt) {
        int stage = Math.max(0, Copper.stage(golem));
        boolean grievance = look.has(WorkerNet.GRIEVANCE);
        float blink = GolemMotion.blink(GolemLooks.since(s.blinkAt, pt), stage);
        float wide = GolemMotion.wide(GolemLooks.since(s.struckAt, pt));
        float lid = GolemMotion.lid(stage, grievance, wide, blink);
        // at night the eyes are half-moons (a lid at least half down), blinks and all
        lid = Math.max(lid, Mth.lerp(blink, GolemMotion.NIGHT_LID * dark, 2));
        float slant = grievance ? GolemMotion.GLARE_SLANT * (1 - blink) : 0;
        if (lid < 0.02f && slant < 0.02f) return;
        VertexConsumer v = buffers.getBuffer(RenderType.entityCutoutNoCull(tex));
        PoseStack.Pose m = pose.last();
        for (int side = -1; side <= 1; side += 2) {
            float xOut = side * EYE_OUT, xIn = side * EYE_IN;
            float dOut = Mth.clamp(lid - slant / 2, 0, EYE_H), dIn = Mth.clamp(lid + slant / 2, 0, EYE_H);
            quad(v, m, xOut, xIn, 0, 0, dOut, dIn, FACE_Z, LID_TEXEL, light, overlay);
            // the lash: the brow's dark along the lid's own edge (inside the lid, so the eye left open is all the eye)
            if (Math.max(dOut, dIn) > 0.2f) {
                quad(v, m, xOut, xIn, Math.max(0, dOut - LASH), Math.max(0, dIn - LASH), dOut, dIn, FACE_Z - 0.01f, LASH_TEXEL, light, overlay);
            }
        }
    }

    /**
     * A band across an eye in one texel's colour: from {@code tOut}/{@code tIn} down to {@code bOut}/{@code bIn} below the
     * eye's top at its outer and inner corners (head-local px; z the band's depth).
     */
    private static void quad(VertexConsumer v, PoseStack.Pose m, float xOut, float xIn, float tOut, float tIn, float bOut, float bIn,
                             float z, float[] texel, int light, int overlay) {
        float u = (texel[0] + 0.5f) / 64f, w = (texel[1] + 0.5f) / 64f, k = 1 / 16f;
        vertex(v, m, xOut * k, (EYE_TOP + tOut) * k, z * k, u, w, light, overlay);
        vertex(v, m, xOut * k, (EYE_TOP + bOut) * k, z * k, u, w, light, overlay);
        vertex(v, m, xIn * k, (EYE_TOP + bIn) * k, z * k, u, w, light, overlay);
        vertex(v, m, xIn * k, (EYE_TOP + tIn) * k, z * k, u, w, light, overlay);
    }

    private static void vertex(VertexConsumer v, PoseStack.Pose m, float x, float y, float z, float u, float w, int light, int overlay) {
        v.addVertex(m, x, y, z).setColor(0xFFFFFFFF).setUv(u, w).setOverlay(overlay).setLight(light).setNormal(m, 0, 0, -1);
    }

    // --- 1 the hat's lamp -------------------------------------------------------------------------------------------

    /** The bulb lit through the hat (a miner's lamp): a faint lens by day, full in the dark. */
    private static void lamp(PoseStack pose, MultiBufferSource buffers, float dark) {
        float glow = Math.max(GolemMotion.LAMP_DAY, dark);
        int c = (int) (glow * 255);
        int argb = 0xFF000000 | c << 16 | c << 8 | c;
        VertexConsumer v = buffers.getBuffer(RenderType.eyes(LAMP));
        PoseStack.Pose m = pose.last();
        float k = 1 / 16f, z = LAMP_Z * k;
        v.addVertex(m, -LAMP_X * k, LAMP_TOP * k, z).setColor(argb).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(m, 0, 0, -1);
        v.addVertex(m, -LAMP_X * k, LAMP_BOTTOM * k, z).setColor(argb).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(m, 0, 0, -1);
        v.addVertex(m, LAMP_X * k, LAMP_BOTTOM * k, z).setColor(argb).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(m, 0, 0, -1);
        v.addVertex(m, LAMP_X * k, LAMP_TOP * k, z).setColor(argb).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(m, 0, 0, -1);
    }

    // --- 6 The Post, Visibly ----------------------------------------------------------------------------------------

    private static void carried(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity golem, GolemLooks.State s,
                                ModelPart rightArm, ModelPart leftArm, float pt) {
        // the point between the hands' inner faces, and the right hand's middle (body-local, px)
        Vector3f right = tip(rightArm, HAND_IN), left = tip(leftArm, HAND_IN);
        Vector3f between = new Vector3f(right).add(left).mul(0.5f);
        Vector3f hand = tip(rightArm, -HAND_MID);
        float shrug = GolemMotion.shrugArm(GolemLooks.since(s.shrugAt, pt));
        Vector3f at = between.lerp(hand, shrug);
        CargoNet.Load load = s.cargo.get(0);
        ItemStack stack = new ItemStack(load.item());
        var mc = Minecraft.getInstance();
        for (int copy = 0; copy <= load.bucket(); copy++) {
            pose.pushPose();
            pose.translate(at.x, at.y - copy * COPY_UP / 16f, at.z);
            // bone space is y down: upright, its face to the golem's front
            pose.mulPose(Axis.ZP.rotationDegrees(180));
            pose.mulPose(Axis.YP.rotationDegrees(180 + copy * COPY_TURN));
            pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, golem.level(),
                    golem.getId() * 4 + copy);
            pose.popPose();
        }
    }

    /** A hand's tip on an arm as posed, in the body's space (blocks); {@code x} across the arm from its inner face. */
    private static Vector3f tip(ModelPart arm, float x) {
        PoseStack local = new PoseStack();
        arm.translateAndRotate(local);
        // the right arm (at -x) has its inner face at x 0 and its middle at -1.5; the left mirrors
        float side = arm.x < 0 ? 1 : -1;
        return local.last().pose().transformPosition(new Vector3f(side * x / 16f, HAND_Y / 16f, 0));
    }

    private static final java.util.Map<ResourceLocation, java.util.Optional<ResourceLocation>> EYES = new java.util.HashMap<>();

    /** The glowing eyes' sheet beside a golem texture (vanilla's naming: {@code <name>_eyes.png}), when the game has one. */
    private static ResourceLocation eyes(ResourceLocation tex) {
        return EYES.computeIfAbsent(tex, t -> {
            String path = t.getPath();
            if (!path.endsWith(".png")) return java.util.Optional.empty();
            ResourceLocation e = ResourceLocation.fromNamespaceAndPath(t.getNamespace(), path.substring(0, path.length() - 4) + "_eyes.png");
            return Minecraft.getInstance().getResourceManager().getResource(e).isPresent() ? java.util.Optional.of(e) : java.util.Optional.empty();
        }).orElse(null);
    }

    // --- light ------------------------------------------------------------------------------------------------------

    /** 0 in daylight or under a lamp, 1 in the dark (the house formula, as the ghast's reflective tape). */
    static float dark(int light, float pt) {
        var level = Minecraft.getInstance().level;
        float day = level == null ? 1 : level.getSkyDarken(pt);
        float lit = Math.max(LightTexture.block(light) / 15f, LightTexture.sky(light) / 15f * day);
        return Mth.clamp((0.7f - lit) / 0.4f, 0, 1);
    }

    static int white(float alpha) {
        return ((int) (Mth.clamp(alpha, 0, 1) * 255) << 24) | 0xFFFFFF;
    }

    static int grey(float k) {
        int c = (int) (Mth.clamp(k, 0, 1) * 255);
        return 0xFF000000 | c << 16 | c << 8 | c;
    }
}
