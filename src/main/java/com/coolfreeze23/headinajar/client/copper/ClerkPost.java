package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.fx.Fx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 23 Internal Post ({@link Fx#CLERK_POST}): when a Records Clerk moves its stack, the item flies on a short arc from
 * the copper chest to the container it goes in, over the plinth, with a pneumatic thup as it leaves (the dispenser's
 * launch, high and quiet) and a soft landing tap. "Logged: 212 cobblestone. Moved: 1. The clerk would like it noted
 * that it moved it."
 * <p>
 * The arc: 12 ticks, steady across and a parabola up and down (it lands falling), 0.6 blocks over the straight line
 * at its middle; the item turns over once on the way. Drawn as the item lies on the ground.
 */
final class ClerkPost {
    static final int TICKS = 12;
    static final double APEX = 0.6;

    private record Flight(Vec3 from, Vec3 to, ItemStack stack, long start) {
        Vec3 at(double t) {
            double u = Mth.clamp(t / TICKS, 0, 1);
            return from.lerp(to, u).add(0, 4 * APEX * u * (1 - u), 0);
        }
    }

    private static final List<Flight> FLIGHTS = new ArrayList<>();

    private ClerkPost() {
    }

    static void forget() {
        FLIGHTS.clear();
    }

    /** a = the container it took from, b = the one it put in (their centres), arg = the item's id in the item registry. */
    static void handle(Fx fx) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || fx.a() == null || fx.b() == null) return;
        Item item = BuiltInRegistries.ITEM.byId((int) fx.arg());
        if (item == null || item == Items.AIR) return;
        // from the top of the chest's lid to the top of the destination, so it leaves and lands in sight
        Vec3 from = fx.a().add(0, 0.45, 0), to = fx.b().add(0, 0.45, 0);
        FLIGHTS.add(new Flight(from, to, new ItemStack(item), level.getGameTime()));
        level.playLocalSound(from.x, from.y, from.z, SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 0.4f, 1.6f, false);
    }

    static void tick(ClientLevel level) {
        long now = level.getGameTime();
        for (Iterator<Flight> it = FLIGHTS.iterator(); it.hasNext(); ) {
            Flight f = it.next();
            if (now - f.start >= TICKS) {
                it.remove();
                level.playLocalSound(f.to.x, f.to.y, f.to.z, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.3f, 1.4f, false);
                level.addParticle(ParticleTypes.POOF, f.to.x, f.to.y - 0.05, f.to.z, 0, 0.01, 0);
            }
        }
    }

    static void render(PoseStack pose, MultiBufferSource buffers, ClientLevel level, Vec3 cam, float partial) {
        if (FLIGHTS.isEmpty()) return;
        long now = level.getGameTime();
        for (Flight f : FLIGHTS) {
            double t = now - f.start + partial;
            Vec3 at = f.at(t);
            int light = LevelRenderer.getLightColor(level, BlockPos.containing(at));
            pose.pushPose();
            pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
            // it faces along its way and turns over once in flight
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(f.to.x - f.from.x, f.to.z - f.from.z)));
            pose.mulPose(Axis.XP.rotationDegrees((float) (360 * Mth.clamp(t / TICKS, 0, 1))));
            Minecraft.getInstance().getItemRenderer().renderStatic(f.stack, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose,
                    buffers, level, 0);
            pose.popPose();
        }
    }
}
