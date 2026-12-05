package com.coolfreeze23.headinajar.client.airship;

import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.client.fx.Comfort;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

import java.util.ArrayDeque;

/**
 * The company ghast's whole-body motion, laid over its own renderer through the pose stack only (the pattern of
 * {@code client.fx.PoseFx}): the entourage's bob on the jingle's beat, and the squash, rebound and wobble of a caught
 * wage. Never while anyone rides it: moving the body would sink their feet into its top. Scaled down with everything
 * else under the reduced-motion setting.
 */
public final class GhastPoses {
    /** One entry per Pre this listener saw (true where it pushed), taken off by the matching Post. */
    private static final ArrayDeque<Boolean> PUSHED = new ArrayDeque<>();

    private GhastPoses() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void pre(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity e = event.getEntity();
        GhastLooks.State s = Airship.isAdultHappyGhast(e) && !e.isVehicle() ? GhastLooks.peek(e) : null;
        float pt = event.getPartialTick();
        float bob = s == null ? 0 : GhastMotion.bob(GhastLooks.since(s.jingleAt, pt), s.jingleLength);
        float[] caught = s == null ? null : GhastMotion.caught(GhastLooks.since(s.caughtAt, pt));
        if (bob == 0 && caught == null) {
            PUSHED.push(false);
            return;
        }
        float k = Math.max(0.35f, Comfort.motion());
        var pose = event.getPoseStack();
        pose.pushPose();
        PUSHED.push(true);
        pose.translate(0, -bob * k, 0);
        if (caught != null) {
            // about the cube's middle, its roll about the way it faces
            float h = e.getBbHeight() / 2;
            float yaw = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
            pose.translate(0, h, 0);
            pose.mulPose(Axis.of(new org.joml.Vector3f(-Mth.sin(yaw), 0, Mth.cos(yaw))).rotationDegrees(caught[2] * k));
            float sxz = 1 + (caught[1] - 1) * k, sy = 1 + (caught[0] - 1) * k;
            pose.scale(sxz, sy, sxz);
            pose.translate(0, -h, 0);
        }
    }

    @SubscribeEvent
    public static void post(RenderLivingEvent.Post<?, ?> event) {
        if (!PUSHED.isEmpty() && PUSHED.pop()) event.getPoseStack().popPose();
    }
}
