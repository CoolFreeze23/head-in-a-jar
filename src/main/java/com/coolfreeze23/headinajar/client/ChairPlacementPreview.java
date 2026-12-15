package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.SeparationChairBlock;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.entity.SeatEntity;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

/** Chalk on the proposed site, drawn with the ordinary block outline and gone the moment the player looks away. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, value = Dist.CLIENT)
public final class ChairPlacementPreview {
    private static final int SEAT = 0xBFFBF1D6, TRAY = 0xFF64F2EA, PILE = 0xFFFFC452, CONTACT = 0xFFA5FF91, BLOCKED = 0xFFFF5E48;

    private ChairPlacementPreview() {}

    @SubscribeEvent
    public static void highlight(RenderHighlightEvent.Block event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        var level = mc.level;
        if (level == null || player == null || mc.screen != null || mc.options.hideGui || player.isSpectator()
                || player.getVehicle() instanceof SeatEntity || event.getCamera().getEntity() != player) return;
        var hit = event.getTarget();
        var hand = ChairPlacementIntent.hand(player, hit);
        if (hand == null) return;
        var site = ModRegistry.SEPARATION_CHAIR.get().preview(new BlockPlaceContext(player, hand, player.getItemInHand(hand), hit));
        var chalk = new Chalk(event.getPoseStack(), event.getMultiBufferSource().getBuffer(RenderType.lines()), event.getCamera().getPosition());
        if (!site.fits()) {
            chalk.cross(site.pos(), site.pos().getY());
            return;
        }

        BlockPos seat = site.pos();
        Direction front = site.facing();
        Vec3 origin = Vec3.atLowerCornerOf(seat).add(0, 0.01, 0);
        site.state().getShape(level, seat).forAllEdges((x, y, z, u, v, w) ->
                chalk.line(origin.add(x, y, z), origin.add(u, v, w), SEAT));
        chalk.contact(site, level.getBlockState(site.pileContact()).is(ModRegistry.GALVANIC_PILE.get()));
        var tray = SeparationChairBlockEntity.traySpace(seat, front);
        Vec3 end = SeparationChairBlockEntity.outlet(seat, front);
        Vec3 tail = end.relative(front.getClockWise(), 0.23);
        chalk.line(Vec3.atBottomCenterOf(seat).add(0, end.y - seat.getY(), 0), end, TRAY);
        chalk.line(end, tail.relative(front, 0.16), TRAY);
        chalk.line(end, tail.relative(front, -0.16), TRAY);

        for (BlockPos cell : SeparationChairBlockEntity.workSpace(seat, front)) {
            if (SeparationChairBlockEntity.obstructed(level, cell)) chalk.cross(cell, seat.getY());
            else if (tray.contains(cell)) chalk.box(cell, 0.35f, 0.94f, 0.91f, 0.38f);
            else chalk.box(cell, 0.96f, 0.92f, 0.81f, 0.18f);
        }
    }

    private record Chalk(PoseStack pose, VertexConsumer lines, Vec3 camera) {
        /** A bolt on the back plane, joined by a check when the Pile base is touching. No fuel claim. */
        void contact(SeparationChairBlock.Placement site, boolean touching) {
            Direction right = site.facing().getClockWise();
            Vec3 center = Vec3.atCenterOf(site.pileContact()).relative(site.facing(), 0.515);
            Vec3 a = center.relative(right, -0.14), b = center.relative(right, 0.14);
            line(center.relative(right, 0.06).add(0, 0.32, 0), a, PILE);
            line(a, b, PILE);
            line(b, center.relative(right, -0.06).add(0, -0.32, 0), PILE);
            if (touching) {
                Vec3 tick = center.relative(right, 0.31).add(0, -0.20, 0);
                line(tick.relative(right, -0.08).add(0, 0.08, 0), tick, CONTACT);
                line(tick, tick.relative(right, 0.13).add(0, 0.20, 0), CONTACT);
            } else {
                LevelRenderer.renderLineBox(pose, lines, new AABB(site.pileContact()).deflate(0.045).move(camera.scale(-1)),
                        1, 0.77f, 0.32f, 0.35f);
            }
        }

        void box(BlockPos cell, float r, float g, float b, float alpha) {
            LevelRenderer.renderLineBox(pose, lines, new AABB(cell).inflate(0.012).move(camera.scale(-1)), r, g, b, alpha);
        }

        /** Mark exposed faces, including the underside of a low ceiling. Drop a pointer into view when aiming down. */
        void cross(BlockPos cell, int floor) {
            box(cell, 1, 0.37f, 0.28f, 0.88f);
            Vec3 center = Vec3.atCenterOf(cell);
            for (Direction face : Direction.values()) {
                Vec3 c = center.relative(face, 0.518);
                if (camera.subtract(c).dot(Vec3.atLowerCornerOf(face.getNormal())) <= 0) continue;
                boolean vertical = face.getAxis().isVertical();
                Direction across = vertical ? Direction.EAST : face.getClockWise();
                Direction up = vertical ? Direction.NORTH : Direction.UP;
                Vec3 a = c.relative(across, 0.26), b = c.relative(across, -0.26);
                line(a.relative(up, 0.26), b.relative(up, -0.26), BLOCKED);
                line(a.relative(up, -0.26), b.relative(up, 0.26), BLOCKED);
            }
            if (cell.getY() > floor) {
                Vec3 foot = center.with(Direction.Axis.Y, floor + 0.06);
                line(foot, Vec3.atBottomCenterOf(cell), BLOCKED);
                line(foot.add(-0.15, 0, -0.15), foot.add(0.15, 0, 0.15), BLOCKED);
                line(foot.add(-0.15, 0, 0.15), foot.add(0.15, 0, -0.15), BLOCKED);
            }
        }

        void line(Vec3 from, Vec3 to, int color) {
            var normal = to.subtract(from).normalize().toVector3f();
            var last = pose.last();
            lines.addVertex(last, from.subtract(camera).toVector3f()).setColor(color).setNormal(last, normal.x, normal.y, normal.z);
            lines.addVertex(last, to.subtract(camera).toVector3f()).setColor(color).setNormal(last, normal.x, normal.y, normal.z);
        }
    }
}
