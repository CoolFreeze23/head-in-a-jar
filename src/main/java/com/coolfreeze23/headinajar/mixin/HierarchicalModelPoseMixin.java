package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.client.copper.GolemPoses;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A layer that draws an entity again through its own copy of the model, animated on its own (the copper golem's glowing
 * eyes), takes the pose the staff look set on the main model, so the eyes stay on a head that leans, shakes or bows.
 * Nothing changes for any model while no staff golem is being drawn.
 */
@Mixin(HierarchicalModel.class)
public abstract class HierarchicalModelPoseMixin {
    @Inject(method = "renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", at = @At("HEAD"))
    private void headinajar$matchPose(PoseStack pose, VertexConsumer buffer, int light, int overlay, int colour, CallbackInfo ci) {
        GolemPoses.match((HierarchicalModel<?>) (Object) this);
    }
}
