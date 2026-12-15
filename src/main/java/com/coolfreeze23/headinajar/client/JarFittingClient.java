package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.Downsizing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** A private, six-second fitting on the crafting table. The chair is still the only one doing the operation. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, value = Dist.CLIENT)
public final class JarFittingClient {
    private static JarFitting shown;
    private static boolean held;

    private JarFittingClient() {
    }

    /** After the chair and form guards, before vanilla sends either a use or a swing to the server. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void use(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        JarFitting fitting = JarFitting.tryOn(mc.player, mc.hitResult);
        if (fitting == null) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (!held) shown = fitting;
        held = true;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (held && !mc.options.keyUse.isDown()) held = false;
        if (shown != null && (mc.player == null || mc.screen != null || !shown.visibleTo(mc.player))) shown = null;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        shown = null;
        held = false;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (shown == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !shown.visibleTo(mc.player)) return;
        BlockPos above = shown.table().above();
        Vec3 view = event.getCamera().getPosition().subtract(Vec3.atBottomCenterOf(above));
        // Match the chair's output, including the Relay Goggles and a previously downsized patient's smaller jar.
        var shape = Downsizing.reduced(mc.player) ? JarRenderer.REDUCED : JarRenderer.shape(shown.jar().compact());
        float center = (24 - shape.neck() + 4 * shape.head()) / 16;
        float yaw = (float) Math.toDegrees(Math.atan2(-view.x, view.z));
        float pitch = (float) Math.toDegrees(Math.atan2(center - view.y, view.horizontalDistance()));
        float age = mc.player.tickCount - shown.start() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack() == null ? new PoseStack() : event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        pose.pushPose();
        pose.translate(-view.x, -view.y, -view.z);
        // The head follows the viewer. In the Compact Jar the glass turns with it, just as in play.
        pose.mulPose(Axis.YP.rotationDegrees(180 - shown.yaw()));
        JarRenderer.draw(pose, buffers, LevelRenderer.getLightColor(mc.level, above), OverlayTexture.NO_OVERLAY,
                mc.player.getSkin().texture(), yaw - shown.yaw(), pitch, age, true, true, shape);
        pose.popPose();
        buffers.endLastBatch(); // finish the glass without flushing the level's fixed buffers
    }
}
