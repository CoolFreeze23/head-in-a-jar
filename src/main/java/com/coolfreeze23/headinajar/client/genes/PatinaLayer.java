package com.coolfreeze23.headinajar.client.genes;

import com.coolfreeze23.headinajar.genetics.CopperGenes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * Patina's cost, "You turn green.": the carrier's own model drawn again over itself in its own texture, multiplied by
 * verdigris and see-through, deeper a shade for every level of Patina (none at level 0). On both player skins and on every
 * creature's renderer (a host may be any of them, and the plain mecha frames are drawn by one); the animated frames have
 * their own pass ({@code HopperRenderer}). The level is the client's copy of the carrier's genes, sent at each change.
 */
public class PatinaLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    /** Verdigris, the green of oxidised copper (a little light, as it multiplies the skin beneath). */
    public static final int VERDIGRIS = 0x5FD3A8;
    /** How opaque the green is at each level (0-4). */
    static final int[] ALPHA = {0, 56, 92, 128, 164};

    public PatinaLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    /** The colour (ARGB) Patina tints its carrier at this level, or 0 for none. */
    public static int tint(int level) {
        return level <= 0 ? 0 : ALPHA[Math.min(level, ALPHA.length - 1)] << 24 | VERDIGRIS;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        int colour = tint(CopperGenes.level(entity));
        if (colour == 0) return;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
        getParentModel().renderToBuffer(pose, vc, light, LivingEntityRenderer.getOverlayCoords(entity, 0), colour);
    }
}
