package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.client.staff.StaffLayer;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.CopperMarks;
import com.coolfreeze23.headinajar.copper.LookFrames;
import com.coolfreeze23.headinajar.staff.Grades;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The statues the server has marked ({@link CopperMarks}), dressed (17 The Badge Stays On, 19 Week Dressing). The
 * supplier's statue renderer takes no layer, so this is our own world pass over its block: the statue's frame (its
 * block turned by its facing), then each pose's body or head frame ({@link LookFrames#frame}), then the look's bones.
 * <ul>
 * <li>A retiree keeps its lanyard (in its employer's colour), its card by grade with the face in that colour, the
 * RETIRED ribbon, a Team Lead's tie, and its eyes closed: two lids from the statue's own sheet for its stage.</li>
 * <li>The Mascot wears its week (the pose the Time Clock read at dawn): Crunch (running) a sweatband; Wellness
 * (sitting) a towel; Celebration (star) a party hat and a line of bunting from its raised hand (its antenna, if it
 * has been turned since) to the Clock's awning; business as usual (standing) nothing. The Clock it belongs to hangs
 * the week's card on its flank.</li>
 * </ul>
 */
final class StatueLooks {
    static final LookPiece RETIREE = new LookPiece("retiree"), MASCOT = new LookPiece("mascot");
    /** The bunting: its pennants in turn (red, yellow and blue office colours) and its line (hemp). */
    private static final int[] PENNANTS = {0xFFBD5444, 0xFFF4BD1E, 0xFF4F6087};
    private static final int LINE = 0xFFB59A5A, PENNANT_COUNT = 6;
    /** The face's place on the card (px, the looks' frame on the standing body), and its sheet's region (px of 16). */
    private static final float[] FACE_AT = {-2, 6, 0, 8}, FACE_UV = {6, 0, 8, 2};
    private static final float CARD_FRONT = -4;
    /** How far the card rides up on a sitting statue (px), clear of its knees. */
    private static final float SIT_CARD_LIFT = 2;
    /** The golem sheet's texels the closed eyes are drawn with: a light face texel for the lid, the darkest for the lash. */
    private static final float[] LID_TEXEL = {13, 11}, LASH_TEXEL = {12, 13};
    /** The eyes on the standing head's front (px): x 1..3 either side, y 12..14; the lids a hair in front of the face. */
    private static final float EYE_Y0 = 12, EYE_Y1 = 14, LID_Z = -5.04f;

    private StatueLooks() {
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, ClientLevel level, Vec3 cam, CopperMarks.Mark mark, float now) {
        BlockPos pos = mark.pos();
        BlockState state = level.getBlockState(pos);
        int p = Copper.pose(state);
        if (p < 0) return;
        int light = LevelRenderer.getLightColor(level, pos);
        pose.pushPose();
        pose.translate(pos.getX() + 0.5 - cam.x, pos.getY() - cam.y, pos.getZ() + 0.5 - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(LookFrames.yaw(Copper.facing(state))));
        if (mark.kind() == CopperMarks.RETIREE) retiree(pose, buffers, p, mark, state, light);
        // a retiree can also be its site's Mascot: one mark, the week in its bits (CopperMarks.weekOf)
        if (CopperMarks.weekOf(mark) >= 0) mascot(pose, buffers, level, cam, p, mark, state, light, now);
        pose.popPose();
    }

    /** Enters a pose's body or head frame (px) from the statue's frame (blocks), drawn in blocks again. */
    private static void enter(PoseStack pose, int p, int part) {
        pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
        pose.mulPose(LookFrames.frame(p, part));
        pose.scale(16, 16, 16);
    }

    // --- the retiree ------------------------------------------------------------------------------------------------

    private static void retiree(PoseStack pose, MultiBufferSource buffers, int p, CopperMarks.Mark mark, BlockState state, int light) {
        int overlay = OverlayTexture.NO_OVERLAY;
        int tint = 0xFF000000 | mark.colour();
        int grade = Mth.clamp(mark.bits() & CopperMarks.GRADE_MASK, Grades.INTERN, Grades.TEAM_LEAD);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(RETIREE.texture));
        pose.pushPose();
        enter(pose, p, LookFrames.BODY);
        RETIREE.draw(p == Copper.SITTING ? "cord_sit" : "cord", pose, vc, light, overlay, tint);
        if (p == Copper.SITTING) {
            // sitting, the knees come up over the chest's foot: the card rides up on its cord, out of their way
            pose.translate(0, SIT_CARD_LIFT / 16, 0);
        } else {
            RETIREE.draw("strands", pose, vc, light, overlay, tint);
        }
        RETIREE.draw("card_" + grade, pose, vc, light, overlay, -1);
        RETIREE.draw("ribbon", pose, vc, light, overlay, -1);
        if (grade == Grades.TEAM_LEAD) RETIREE.draw("tie", pose, vc, light, overlay, -1);
        // the face in the employer's colour, the worn badge's own face (a hair in front of the card, under the ribbon)
        VertexConsumer face = buffers.getBuffer(RenderType.entityCutoutNoCull(StaffLayer.artSheet ? StaffLayer.LANYARD
                : com.coolfreeze23.headinajar.client.StaffBadge.TEXTURE));
        quad(face, pose.last(), FACE_AT[0], FACE_AT[1], FACE_AT[2], FACE_AT[3], CARD_FRONT - 0.02f, FACE_UV, 16, tint, light);
        pose.popPose();
        // its eyes closed: lids from the statue's own sheet for its stage
        ResourceLocation sheet = CopperTextures.statue(Copper.statueStage(state));
        if (sheet != null) {
            VertexConsumer lids = buffers.getBuffer(RenderType.entityCutoutNoCull(sheet));
            pose.pushPose();
            enter(pose, p, LookFrames.HEAD);
            for (int side : new int[]{-1, 1}) {
                float x0 = Math.min(side, 3 * side), x1 = Math.max(side, 3 * side);
                float mid = (EYE_Y0 + EYE_Y1) / 2;
                texel(lids, pose.last(), x0, mid, x1, EYE_Y1, LID_Z, LID_TEXEL, light);
                texel(lids, pose.last(), x0, EYE_Y0, x1, mid, LID_Z, LASH_TEXEL, light);
            }
            pose.popPose();
        }
    }

    // --- the Mascot -------------------------------------------------------------------------------------------------

    private static void mascot(PoseStack pose, MultiBufferSource buffers, ClientLevel level, Vec3 cam, int p, CopperMarks.Mark mark,
                               BlockState state, int light, float now) {
        int week = CopperMarks.weekOf(mark);
        int overlay = OverlayTexture.NO_OVERLAY;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(MASCOT.texture));
        switch (week) {
            case Copper.RUNNING -> {
                pose.pushPose();
                enter(pose, p, LookFrames.HEAD);
                MASCOT.draw("sweatband", pose, vc, light, overlay, -1);
                pose.popPose();
            }
            case Copper.SITTING -> {
                pose.pushPose();
                enter(pose, p, LookFrames.BODY);
                // the towel is cut for the sitting body; turned since, only its two ends still hang on the chest
                if (p == Copper.SITTING) MASCOT.draw("towel", pose, vc, light, overlay, -1);
                MASCOT.draw("towel_ends", pose, vc, light, overlay, -1);
                pose.popPose();
            }
            case Copper.STAR -> {
                pose.pushPose();
                enter(pose, p, LookFrames.HEAD);
                MASCOT.draw("party_hat", pose, vc, light, overlay, -1);
                pose.popPose();
                Vector3f tie = p == Copper.STAR ? LookFrames.starHand() : LookFrames.place(p, LookFrames.HEAD, 0, 26, 0);
                bunting(pose, buffers, level, cam, mark, state, tie, now);
            }
            default -> {
                // standing: business as usual is undressed
            }
        }
    }

    /** The bunting from {@code tie} (px in the statue's frame) to the nearest top corner of the Clock's awning. */
    private static void bunting(PoseStack pose, MultiBufferSource buffers, ClientLevel level, Vec3 cam, CopperMarks.Mark mark,
                                BlockState state, Vector3f tie, float now) {
        BlockPos clock = mark.link();
        if (clock.equals(mark.pos()) || !(level.getBlockEntity(clock) instanceof TimeClockBlockEntity)) return;
        Vec3 from = world(mark.pos(), Copper.facing(state), tie);
        Direction clockFacing = clockFacing(level, clock);
        Vec3 to = null;
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                Vec3 corner = world(clock, clockFacing, new Vector3f(7 * sx, 16, 5 * sz));
                if (to == null || corner.distanceToSqr(from) < to.distanceToSqr(from)) to = corner;
            }
        }
        if (to == null || from.distanceToSqr(to) > 16 * 16) return;
        // in world space from here (the camera's offset), the statue's own turn undone
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-LookFrames.yaw(Copper.facing(state))));
        pose.translate(-(mark.pos().getX() + 0.5 - cam.x), -(mark.pos().getY() - cam.y), -(mark.pos().getZ() + 0.5 - cam.z));
        int light = LevelRenderer.getLightColor(level, BlockPos.containing(from.lerp(to, 0.5)));
        from = from.subtract(cam);
        to = to.subtract(cam);
        double len = from.distanceTo(to);
        double sag = 0.08 + 0.12 * len;
        VertexConsumer line = buffers.getBuffer(RenderType.entityCutoutNoCull(StaffLayer.artSheet ? StaffLayer.LANYARD
                : com.coolfreeze23.headinajar.client.StaffBadge.TEXTURE));
        int steps = 12;
        Vec3 prev = from;
        for (int i = 1; i <= steps; i++) {
            Vec3 next = along(from, to, (double) i / steps, sag);
            segment(pose, line, prev, next, light);
            prev = next;
        }
        VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(MASCOT.texture));
        float heading = (float) Math.toDegrees(Math.atan2(to.x - from.x, to.z - from.z));
        for (int i = 0; i < PENNANT_COUNT; i++) {
            double t = (i + 0.5) / PENNANT_COUNT;
            Vec3 at = along(from, to, t, sag);
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            // the pennant's width along the line's heading, hanging down from it; a breath of wind swings it a pixel
            pose.mulPose(Axis.YP.rotationDegrees(heading + 90));
            pose.mulPose(Axis.XP.rotationDegrees(14 * Mth.sin(now * 0.08f + i * 1.3f)));
            MASCOT.draw("pennant", pose, vc, light, OverlayTexture.NO_OVERLAY, PENNANTS[i % PENNANTS.length]);
            pose.popPose();
        }
        pose.popPose();
    }

    private static Vec3 along(Vec3 a, Vec3 b, double t, double sag) {
        return a.lerp(b, t).add(0, -4 * sag * t * (1 - t), 0);
    }

    /** One stretch of the line: a 1 px cord box from {@code a} to {@code b} (the worn lanyard's cord strip). */
    private static void segment(PoseStack pose, VertexConsumer v, Vec3 a, Vec3 b, int light) {
        Vec3 d = b.subtract(a);
        float len = (float) d.length() * 16;
        if (len < 1e-3) return;
        pose.pushPose();
        pose.translate(a.x, a.y, a.z);
        pose.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z)));
        pose.mulPose(Axis.XP.rotation((float) -Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z))));
        StaffLayer.box(v, pose.last(), new float[]{-0.5f, -0.5f, 0, 0.5f, 0.5f, len}, LINE, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** A point of a block's look frame (px, turned by its facing) in the world. */
    static Vec3 world(BlockPos pos, Direction facing, Vector3f px) {
        Vector3f v = new Matrix4f().rotateY((float) Math.toRadians(LookFrames.yaw(facing))).transformPosition(new Vector3f(px).div(16));
        return new Vec3(pos.getX() + 0.5 + v.x, pos.getY() + v.y, pos.getZ() + 0.5 + v.z);
    }

    static Direction clockFacing(ClientLevel level, BlockPos clock) {
        BlockState s = level.getBlockState(clock);
        return s.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? s.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
    }

    /** The week's card on the Mascot's Time Clock (the Clock's own frame). */
    static void clockCard(PoseStack pose, MultiBufferSource buffers, ClientLevel level, Vec3 cam, CopperMarks.Mark mark) {
        String card = switch (CopperMarks.weekOf(mark)) {
            case Copper.RUNNING -> "week_crunch";
            case Copper.SITTING -> "week_wellness";
            case Copper.STAR -> "week_celebration";
            default -> null;
        };
        BlockPos clock = mark.link();
        if (card == null || clock.equals(mark.pos()) || !(level.getBlockEntity(clock) instanceof TimeClockBlockEntity)) return;
        int light = LevelRenderer.getLightColor(level, clock);
        pose.pushPose();
        pose.translate(clock.getX() + 0.5 - cam.x, clock.getY() - cam.y, clock.getZ() + 0.5 - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees(LookFrames.yaw(clockFacing(level, clock))));
        MASCOT.draw(card, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(MASCOT.texture)), light, OverlayTexture.NO_OVERLAY, -1);
        pose.popPose();
    }

    // --- quads ------------------------------------------------------------------------------------------------------

    /** A quad facing -z in px (the looks' frame: y up, x the golem's right): u grows toward -x (the viewer's right). */
    private static void quad(VertexConsumer v, PoseStack.Pose m, float x0, float y0, float x1, float y1, float z, float[] uv, float sheet,
                             int argb, int light) {
        float k = 1 / 16f;
        vertex(v, m, x1 * k, y1 * k, z * k, uv[0] / sheet, uv[1] / sheet, argb, light);
        vertex(v, m, x1 * k, y0 * k, z * k, uv[0] / sheet, uv[3] / sheet, argb, light);
        vertex(v, m, x0 * k, y0 * k, z * k, uv[2] / sheet, uv[3] / sheet, argb, light);
        vertex(v, m, x0 * k, y1 * k, z * k, uv[2] / sheet, uv[1] / sheet, argb, light);
    }

    /** A quad of one texel of a 64 x 64 entity sheet (its centre, so it is one flat colour), facing -z. */
    private static void texel(VertexConsumer v, PoseStack.Pose m, float x0, float y0, float x1, float y1, float z, float[] at, int light) {
        float u = (at[0] + 0.5f) / 64, w = (at[1] + 0.5f) / 64;
        quad(v, m, x0, y0, x1, y1, z, new float[]{u * 64, w * 64, u * 64, w * 64}, 64, -1, light);
    }

    private static void vertex(VertexConsumer v, PoseStack.Pose m, float x, float y, float z, float u, float vv, int argb, int light) {
        v.addVertex(m, x, y, z).setColor(argb).setUv(u, vv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m, 0, 0, -1);
    }
}
