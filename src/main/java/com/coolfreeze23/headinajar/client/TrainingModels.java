package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.fx.Beams;
import com.coolfreeze23.headinajar.client.fx.FxColors;
import com.coolfreeze23.headinajar.heritage.TrainingModelBlock;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.HashMap;
import java.util.Map;

/** One-shot, in the north-facing pixel coordinates of tools/gen_training.py. No entities or ticking desks. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, value = Dist.CLIENT)
public final class TrainingModels {
    private static final int LENGTH = 56;
    private record Show(BlockState state, long start) {}
    private static final Map<BlockPos, Show> PLAYING = new HashMap<>();
    private static final ResourceLocation PIG = ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png");
    private static final ResourceLocation HOPPER = HeadInAJar.id("textures/entity/hopper.png");
    private static final String[] SIDES = {"l", "r"};
    private static ModelPart pig, hopper;

    public static void play(Level level, BlockPos pos, BlockState state) {
        if (level != Minecraft.getInstance().level) return;
        long now = level.getGameTime();
        Show old = PLAYING.get(pos);
        // Holding Use repeats the event every few ticks. Let the whole lesson finish.
        if (old == null || old.state != state || now - old.start >= LENGTH) PLAYING.put(pos.immutable(), new Show(state, now));
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) PLAYING.clear();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || PLAYING.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        var level = mc.level;
        if (level == null || mc.player == null) return;
        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack() == null ? new PoseStack() : event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        var frame = new Beams.Frame(pose, buffers, cam, event.getFrustum(), pt, level.getGameTime() + pt);
        for (var it = PLAYING.entrySet().iterator(); it.hasNext();) {
            var entry = it.next();
            BlockPos pos = entry.getKey();
            Show show = entry.getValue();
            float t = (level.getGameTime() - show.start) + pt;
            if (t < 0 || t >= LENGTH || !level.isLoaded(pos) || level.getBlockState(pos) != show.state) {
                it.remove();
                continue;
            }
            Vec3 base = Vec3.atBottomCenterOf(pos);
            if (pos.distToCenterSqr(cam) > 16 * 16 || !frame.visible(base, base.add(0, 1.6, 0))) continue;
            Direction facing = show.state.getValue(TrainingModelBlock.FACING);
            float yaw = 180 - facing.toYRot();
            var room = show.state.getValue(TrainingModelBlock.ROOM);
            if (room == TrainingModelBlock.Room.CLINIC && t >= 12) {
                power(frame, base, facing, t);
                continue;
            }
            float size = ease(t / 5) * ease((LENGTH - t) / 6);
            if (size < .01f) continue;
            pose.pushPose();
            pose.translate(base.x - cam.x, base.y - cam.y, base.z - cam.z);
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
            pose.translate(-8, 0, -8);
            var desk = new Desk(pose, buffers, LevelRenderer.getLightColor(level, pos), yaw, t, size);
            switch (room) {
                case CLINIC -> desk.item(new ItemStack(Items.ROTTEN_FLESH), 8, 17 - 5 * sq(t / 12), 11.75f, 6 * ease((12 - t) / 4));
                case RESEARCH -> desk.spin();
                case GARAGE -> desk.assemble();
                case CANTEEN, CONTAINMENT -> desk.walk(room == TrainingModelBlock.Room.CONTAINMENT);
            }
            pose.popPose();
        }
    }

    /** From the Pile's top bridge (z=11.75) to the top of the chair back (z=6.15). */
    private static void power(Beams.Frame frame, Vec3 base, Direction facing, float t) {
        Vec3 forward = Vec3.atLowerCornerOf(facing.getNormal()).scale(1 / 16.0);
        Vec3 from = base.add(0, 12.2 / 16, 0).add(forward.scale(-3.75));
        Vec3 to = base.add(0, 7.55 / 16, 0).add(forward.scale(1.85));
        Vec3 bend = base.add(0, 1, 0).add(forward.scale(4)).add(forward.cross(new Vec3(0, 4, 0)));
        Vec3[] path = Beams.curve(from, bend, to, 10);
        float alpha = ease((t - 12) / 5) * ease((LENGTH - t) / 7);
        Beams.arc(frame, path, FxColors.POWER, FxColors.POWER_PALE, .036f, .8f * alpha);
        // A moving, brighter length of the arc stays visible even closer than the beam kit's bead cutoff.
        float pulse = (t - 12) % 14 / 14;
        Vec3[] front = {Beams.along(path, pulse - .08), Beams.along(path, pulse + .08)};
        Beams.arc(frame, front, FxColors.POWER, FxColors.POWER_PALE, .085f, alpha);
    }

    private record Desk(PoseStack pose, MultiBufferSource buffers, int light, float yaw, float t, float size) {
        void item(ItemStack stack, float x, float y, float z, float width) {
            if (size * width < .01f) return;
            Minecraft mc = Minecraft.getInstance();
            pose.pushPose();
            pose.translate(x, y, z);
            if (!stack.is(Items.BARREL)) {
                pose.mulPose(Axis.YP.rotationDegrees(-yaw));
                pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            }
            pose.scale(size * width, size * width, size * width);
            mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, mc.level, 0);
            pose.popPose();
        }

        void spin() {
            if (t < 34) {
                float angle = 4 * Mth.PI * ease((t - 6) / 28);
                item(new ItemStack(ModRegistry.BLOOD_SAMPLE.get()), 8 + 3 * Mth.sin(angle),
                        17 + 2 * ease((8 - t) / 8), 8 - 3 * Mth.cos(angle), 6 * ease((34 - t) / 4));
            } else {
                float split = ease((t - 34) / 9);
                item(new ItemStack(ModRegistry.DNA_FRACTION.get()), 8 - 4 * split, 17, 8, 6 * split);
                item(new ItemStack(ModRegistry.PLASMA_VIAL.get()), 8 + 4 * split, 17, 8, 6 * split);
            }
        }

        /** The original six-part Hopper layer. Its 22 px legs compress before launch and absorb the landing. */
        void assemble() {
            if (hopper == null) hopper = Minecraft.getInstance().getEntityModels().bakeLayer(MechaRenderer.HOPPER);
            float fit = 14 * (1 - sq(Mth.clamp((t - 5) / 8, 0, 1)));
            float spring = ease((t - 16) / 6) - ease((t - 24) / 3) + .7f * (ease((t - 39) / 3) - ease((t - 42) / 6));
            float jump = Math.max(0, 1 - sq((t - 33) / 6));
            for (String side : SIDES) {
                ModelPart leg = hopper.getChild("leg_" + side), arm = hopper.getChild("arm_" + side);
                leg.yScale = 1 - spring * .24f;
                leg.y = 24 - 22 * leg.yScale;
                arm.y = -10 - fit + spring * 5.28f;
                arm.xRot = -.7f * jump;
            }
            hopper.getChild("body").y = -fit + spring * 5.28f;
            model(hopper, HOPPER, 8, 11.88f + 5 * jump, 7, .24f * size, 0);
        }

        /** Both lessons use a private copy of the vanilla pig. Only the host walks off with a jar for a head. */
        void walk(boolean host) {
            if (pig == null) pig = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PIG);
            float walk = host ? ease((t - 30) / 18) : ease((t - 12) / 32);
            float x = host ? 6 + 4 * walk : 4 + 6 * walk, z = host ? 1.7f : 2.6f;
            float stride = .55f * Mth.sin(walk * Mth.TWO_PI * (host ? 2 : 3));
            pig.getChild("head").visible = !host;
            pig.getChild("head").xRot = .28f * (ease((t - 5) / 4) - ease((t - 9) / 5));
            pig.getChild("right_hind_leg").xRot = pig.getChild("left_front_leg").xRot = stride;
            pig.getChild("left_hind_leg").xRot = pig.getChild("right_front_leg").xRot = -stride;
            model(pig, PIG, x, 1, z, .30f * size, -90);
            if (!host) {
                item(new ItemStack(Items.BARREL), x - .45f, 1 + 5.1f * size + 3 * (1 - sq(Mth.clamp(t / 10, 0, 1))), z, 3);
                return;
            }
            float flight = Mth.clamp((t - 10) / 16, 0, 1);
            float progress = ease(flight);
            pose.translate(Mth.lerp(progress, 8, x + 1.8f * size),
                    Mth.lerp(flight, 3.4f, 1 + 3.6f * size) + 20 * flight * (1 - flight), Mth.lerp(progress, 7, z));
            pose.mulPose(Axis.YP.rotationDegrees(-65 * progress));
            pose.scale(4 * size, 4 * size, 4 * size);
            JarRenderer.drawStill(pose, buffers, light, Minecraft.getInstance().player.getSkin().texture(), t, false);
        }

        void model(ModelPart part, ResourceLocation texture, float x, float y, float z, float scale, float turn) {
            pose.pushPose();
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotationDegrees(turn));
            pose.scale(-16 * scale, -16 * scale, 16 * scale);
            pose.translate(0, -1.5, 0);
            part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    private static float sq(float x) { return x * x; }
    private static float ease(float x) { return .5f - .5f * Mth.cos(Mth.PI * Mth.clamp(x, 0, 1)); }
}
