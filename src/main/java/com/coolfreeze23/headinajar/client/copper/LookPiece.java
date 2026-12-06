package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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

/**
 * One of the statues' or the furniture's looks: a GeckoLib model (art/entity/copper_looks/, exported by the generator)
 * drawn as GeckoLib's own renderer draws its cubes, one named bone at a time, with no animatable: nothing on a statue
 * moves. The pose it is drawn in is the look's frame (px / 16: y up, the face toward -Z), as the company ghast's looks
 * are drawn (0.8.3).
 */
final class LookPiece {
    final ResourceLocation geo, texture;

    LookPiece(String name) {
        this.geo = HeadInAJar.id("geo/entity/copper_looks/" + name + ".geo.json");
        this.texture = HeadInAJar.id("textures/entity/copper_looks/" + name + ".png");
    }

    /** The baked model, or null before GeckoLib has loaded it (or under a pack that removed it). */
    BakedGeoModel model() {
        return GeckoLibCache.getBakedModels().get(geo);
    }

    /** Draws one named bone's cubes (its own pivot and rest turn applied), tinted {@code colour} (ARGB). */
    boolean draw(String bone, PoseStack pose, VertexConsumer vc, int light, int overlay, int colour) {
        BakedGeoModel model = model();
        if (model == null) return false;
        GeoBone b = model.getBone(bone).orElse(null);
        if (b == null) return false;
        pose.pushPose();
        // the bone's parents (none here: every look's bones are top level) and its own rest turn about its pivot
        RenderUtil.prepMatrixForBone(pose, b);
        for (GeoCube cube : b.getCubes()) cube(pose, cube, vc, light, overlay, colour);
        pose.popPose();
        return true;
    }

    /** One cube, as GeckoLib's own renderer draws it. */
    private static void cube(PoseStack pose, GeoCube cube, VertexConsumer vc, int light, int overlay, int colour) {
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
}
