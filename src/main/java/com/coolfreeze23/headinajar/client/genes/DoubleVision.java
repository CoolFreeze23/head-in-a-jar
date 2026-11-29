package com.coolfreeze23.headinajar.client.genes;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.MirrorImage;
import com.coolfreeze23.headinajar.genetics.GeneNumbers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Mirror Image's cost (0.8.2): when the images of the body you ride go, you see double for a second, a post effect that
 * lays the picture over itself a few pixels apart. It is lifted when its second is up, and only if it is still the one
 * showing (a spectated creeper's or a resource pack's own effect is left alone).
 */
public final class DoubleVision {
    private static final ResourceLocation SHADER = HeadInAJar.id("shaders/post/double_vision.json");
    private static int left;

    private DoubleVision() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(DoubleVision::tick);
    }

    /** An image has gone from this client's world: if it was of the body this player rides (or is), the cost starts. */
    public static void imageGone(MirrorImage image) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || image.level() != mc.level) return;
        Entity source = image.source();
        if (source == null || source != mc.player && mc.player.getVehicle() != source) return;
        if (left <= 0) mc.gameRenderer.loadEffect(SHADER);
        left = GeneNumbers.MIRROR_DOUBLE_TICKS;
    }

    /** Whether the player sees double now (for tests and the HUD). */
    public static boolean seeing() {
        return left > 0;
    }

    private static void tick(ClientTickEvent.Post event) {
        if (left <= 0 || --left > 0) return;
        PostChain now = Minecraft.getInstance().gameRenderer.currentEffect();
        if (now != null && SHADER.toString().equals(now.getName())) Minecraft.getInstance().gameRenderer.shutdownEffect();
    }
}
