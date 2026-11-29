package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.entity.MirrorImage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Draws a Mirror Image as its source, live: the body's own renderer, at the image's place, in the body's pose this frame
 * (the illusioner's copies move as it moves). Nothing of its own; an image of nothing draws nothing.
 */
public class MirrorImageRenderer extends EntityRenderer<MirrorImage> {
    private boolean drawing;

    public MirrorImageRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.5f;
    }

    @Override
    public void render(MirrorImage image, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Entity source = image.source();
        if (source == null || source instanceof MirrorImage || drawing) return;
        EntityRenderer<? super Entity> renderer = entityRenderDispatcher.getRenderer(source);
        drawing = true;
        try {
            renderer.render(source, Mth.lerp(partial, source.yRotO, source.getYRot()), partial, pose, buffers, light);
        } catch (RuntimeException e) {
            // a renderer that cannot draw its creature anywhere but where it stands: the image is simply not drawn
        } finally {
            drawing = false;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(MirrorImage image) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
