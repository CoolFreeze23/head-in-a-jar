package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.airship.GeoPiece;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.util.RenderUtil;

/**
 * Draws a named bone of a static statue or furniture model from {@code art/entity/copper_looks/}.
 * The caller supplies the pose in model pixels divided by 16, with Y up and the front toward -Z.
 * {@link GeoPiece#cube} applies the same transforms as the animated ghast attachments.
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
        for (GeoCube cube : b.getCubes()) GeoPiece.cube(pose, cube, vc, light, overlay, colour);
        pose.popPose();
        return true;
    }
}
