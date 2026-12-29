package com.coolfreeze23.headinajar.client.staff;

import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.client.MachineRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;

/**
 * Draws the Time Clock's moving parts and strike indicators. The chunk already contains the static
 * housing. Keep the renderer active because the hands never stop. During a strike, show the card and let
 * {@code StrikeClient} draw the lamp overlay once.
 */
public class TimeClockRenderer extends MachineRenderers.Base<TimeClockBlockEntity> {
    public TimeClockRenderer() {
        // the bell stands 4 px over the block and the time card comes 3 px out of a flank: a block up and to each side
        super("time_clock", -16, 0, -16, 16, 32, 16);
    }

    @Override
    protected boolean awake(TimeClockBlockEntity clock, double now) {
        return true;
    }

    @Override
    protected void pose(TimeClockBlockEntity clock, MachineRenderers.Model<TimeClockBlockEntity> model, float partial) {
        model.getBone("strike_card").ifPresent(b -> b.setHidden(!clock.strikeShown()));
    }

    @Override
    public void postRender(PoseStack pose, TimeClockBlockEntity clock, BakedGeoModel model, MultiBufferSource buffers, @Nullable VertexConsumer buffer,
                           boolean isReRender, float partialTick, int light, int overlay, int colour) {
        super.postRender(pose, clock, model, buffers, buffer, isReRender, partialTick, light, overlay, colour);
        // on strike: the red pulse over the lens, in the model's space (drawn at any distance the clock is)
        if (!isReRender && buffers != null && clock.strikeShown()) {
            com.coolfreeze23.headinajar.client.StrikeClient.lens(pose, buffers, clock.getLevel(), partialTick);
        }
    }
}
