package com.coolfreeze23.headinajar.client.airship;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.util.RenderUtil;

import java.util.List;
import java.util.Set;

/**
 * One of the company ghast's looks: a GeckoLib model (art/entity/ghast_looks/, exported by the generator) drawn as
 * GeckoLib's own renderer draws it, with no animatable and no controller: the look's motion is code, applied through
 * a hook on the pose by bone (as the Golden Parachute is drawn, {@code client.Parachute}). The pose it is drawn in is
 * y up with the look's front toward -Z, 16 px to a block.
 */
public final class GeoPiece {
    /** Extra transforms by bone, applied after the bone's own (in its parent's frame, about the bone's pivot). */
    public interface Hook {
        void apply(GeoBone bone, PoseStack pose);
    }

    final ResourceLocation geo;

    GeoPiece(String name) {
        this(HeadInAJar.id("geo/entity/ghast/" + name + ".geo.json"));
    }

    /** Any of our GeckoLib models by its geometry file (0.8.4: the host fittings use it too). */
    public GeoPiece(ResourceLocation geo) {
        this.geo = geo;
    }

    /** The baked model, or null before GeckoLib has loaded it (or under a pack that removed it). */
    public BakedGeoModel model() {
        return GeckoLibCache.getBakedModels().get(geo);
    }

    /** Draws the bones named in {@code only} (null: every bone) and their children. */
    public void draw(PoseStack pose, VertexConsumer vc, int light, int overlay, int colour, Set<String> only, Hook hook) {
        BakedGeoModel model = model();
        if (model == null) return;
        for (GeoBone top : model.topLevelBones()) walk(pose, top, vc, light, overlay, colour, only, hook, only == null);
    }

    private static void walk(PoseStack pose, GeoBone bone, VertexConsumer vc, int light, int overlay, int colour, Set<String> only,
                             Hook hook, boolean inside) {
        pose.pushPose();
        RenderUtil.prepMatrixForBone(pose, bone);
        if (hook != null) hook.apply(bone, pose);
        boolean drawn = inside || only.contains(bone.getName());
        if (drawn && !bone.isHidden()) {
            List<GeoCube> cubes = bone.getCubes();
            for (GeoCube cube : cubes) cube(pose, cube, vc, light, overlay, colour);
        }
        if (!bone.isHidingChildren()) for (GeoBone child : bone.getChildBones()) walk(pose, child, vc, light, overlay, colour, only, hook, drawn);
        pose.popPose();
    }

    /** One cube, as GeckoLib's own renderer draws it. */
    static void cube(PoseStack pose, GeoCube cube, VertexConsumer vc, int light, int overlay, int colour) {
        pose.pushPose();
        RenderUtil.translateToPivotPoint(pose, cube);
        RenderUtil.rotateMatrixAroundCube(pose, cube);
        RenderUtil.translateAwayFromPivotPoint(pose, cube);
        Matrix3f normalPose = pose.last().normal();
        Matrix4f posePose = new Matrix4f(pose.last().pose());
        for (GeoQuad quad : cube.quads()) {
            if (quad == null) continue;
            Vector3f normal = normalPose.transform(new Vector3f(quad.normal()));
            RenderUtil.fixInvertedFlatCube(cube, normal);
            for (GeoVertex vertex : quad.vertices()) {
                Vector4f p = posePose.transform(new Vector4f(vertex.position().x(), vertex.position().y(), vertex.position().z(), 1));
                vc.addVertex(p.x(), p.y(), p.z(), colour, vertex.texU(), vertex.texV(), overlay, light, normal.x(), normal.y(), normal.z());
            }
        }
        pose.popPose();
    }

    /** About a bone's own pivot (GeckoLib's frame, blocks): {@code turn} applied there. */
    static void aboutPivot(GeoBone bone, PoseStack pose, Runnable turn) {
        float px = bone.getPivotX() / 16f, py = bone.getPivotY() / 16f, pz = bone.getPivotZ() / 16f;
        pose.translate(px, py, pz);
        turn.run();
        pose.translate(-px, -py, -pz);
    }

    static int white(float alpha) {
        return ((int) (Math.max(0, Math.min(1, alpha)) * 255) << 24) | 0xFFFFFF;
    }

    static final int NO_OVERLAY = OverlayTexture.NO_OVERLAY;
}
