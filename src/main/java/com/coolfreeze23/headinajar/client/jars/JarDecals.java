package com.coolfreeze23.headinajar.client.jars;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.8.3: marks on the outside of a jarred head's glass, drawn by the plinth's renderer after the jar, in the jar's own
 * space (its base at the origin, y up, front -Z, in blocks): each a single quad a quarter pixel off the glass, its texels the
 * jar's own (1.3 px across and 1.1 px up on the wide jar, as the glass is drawn).
 * <ul>
 *     <li>The Cure's splat: an 8x8 snowball splat on the face of the glass the snowball came from, in three frames
 *     over 5 seconds (fresh 0-1.5 s, slumping 1.5-3.25 s, a ring 3.25-5 s), the last second fading out.</li>
 *     <li>The Warm Glass: the happy ghast's breath fogging the front glass in front of its smile, swelling and fading
 *     once every 3 seconds (the Cradle's breath), the only jar that fogs from the inside.</li>
 * </ul>
 */
public final class JarDecals {
    private JarDecals() {
    }

    private static final ResourceLocation[] SPLAT = {HeadInAJar.id("textures/entity/jar_splat_0.png"),
            HeadInAJar.id("textures/entity/jar_splat_1.png"), HeadInAJar.id("textures/entity/jar_splat_2.png")};
    private static final ResourceLocation BREATH = HeadInAJar.id("textures/entity/jar_breath.png");
    /** The splat's frames end at these ticks after it lands; it fades out over the last {@link #SPLAT_FADE}. */
    private static final int[] SPLAT_ENDS = {30, 65, 100};
    private static final int SPLAT_FADE = 20;
    /** The breath: one every 60 ticks; full at 12, held to 18, gone by 48; at most this opaque. */
    private static final int BREATH_CYCLE = 60;
    private static final float BREATH_ALPHA = 0.85f;

    /**
     * How far outside the glass a mark is drawn (px): at 0.05 px the glass, drawn after it in the same depth, washed the
     * splat out to faint lines in the game; at a quarter pixel it is in front and the gap is never seen.
     */
    private static final float LIFT_OFF = 0.25f;

    private record Splat(Vec3 from, long at) {
    }

    private static final Map<BlockPos, Splat> SPLATS = new HashMap<>();

    /** A snowball thrown from {@code from} has hit the glass of the jar on the plinth at {@code pos}. */
    static void splat(BlockPos pos, Vec3 from, long at) {
        SPLATS.put(pos.immutable(), new Splat(from, at));
    }

    static void tick(long now) {
        SPLATS.values().removeIf(s -> now - s.at > SPLAT_ENDS[2]);
    }

    static void forget() {
        SPLATS.clear();
    }

    /**
     * The marks on the jar of the plinth at {@code pos}, facing {@code facing} ({@code type}: the head's creature, its
     * breath only for a happy ghast); the pose is the jar's (base at the origin, turned with the plinth).
     */
    public static void draw(BlockPos pos, Direction facing, net.minecraft.world.entity.EntityType<?> type, boolean compact,
                            PoseStack pose, MultiBufferSource buffers, int light, double now) {
        float w = compact ? 1.0f : 1.3f, t = compact ? 1.0f : 1.1f, half = compact ? 5.0f : 6.5f;
        if (warm(type)) {
            double p = Math.floorMod((long) Math.floor(now), (long) BREATH_CYCLE) + (now - Math.floor(now));
            float a = breath(p);
            // in front of the smile: centred, its middle 6 texels up the glass
            if (a > 0.01f) quad(pose, buffers.getBuffer(RenderType.entityTranslucent(BREATH)), light, 0, half, w, t, 6.0f, 8, 6, a);
        }
        Splat s = SPLATS.get(pos);
        if (s == null) return;
        double age = now - s.at;
        if (age < 0 || age >= SPLAT_ENDS[2]) return;
        int frame = age < SPLAT_ENDS[0] ? 0 : age < SPLAT_ENDS[1] ? 1 : 2;
        float a = age < SPLAT_ENDS[2] - SPLAT_FADE ? 1 : (float) ((SPLAT_ENDS[2] - age) / SPLAT_FADE);
        // the face the snowball came from, in the jar's own frame (the plinth turns the jar by its facing)
        Vec3 d = s.from.subtract(Vec3.atBottomCenterOf(pos));
        double r = Math.toRadians(facing.toYRot());
        double lx = d.x * Math.cos(r) + d.z * Math.sin(r), lz = -d.x * Math.sin(r) + d.z * Math.cos(r);
        float turn = Math.abs(lz) >= Math.abs(lx) ? (lz < 0 ? 0 : 180) : (lx > 0 ? -90 : 90);
        quad(pose, buffers.getBuffer(RenderType.entityTranslucent(SPLAT[frame])), light, turn, half, w, t, 8.0f, 8, 8, a * a);
    }

    /** The happy ghast is warm-blooded: its jar is the one that fogs up. */
    private static boolean warm(net.minecraft.world.entity.EntityType<?> type) {
        return type != null && com.coolfreeze23.headinajar.airship.Airship.HAPPY_GHAST.equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    /** The breath's opacity at tick {@code p} of its cycle: swells easeOutQuad to full by 12, holds to 18, fades easeInOutSine by 48. */
    static float breath(double p) {
        double a;
        if (p < 12) {
            double u = p / 12;
            a = 1 - (1 - u) * (1 - u);
        } else if (p < 18) {
            a = 1;
        } else if (p < 48) {
            double u = (p - 18) / 30;
            a = 1 - (-(Math.cos(Math.PI * u) - 1) / 2);
        } else {
            a = 0;
        }
        return (float) (a * BREATH_ALPHA);
    }

    /**
     * One decal quad on a face of the glass: the face turned to by {@code turn} degrees about the jar's axis (0 the
     * front, -90 the right, 90 the left, 180 the back), {@code cols} x {@code rows} texels of the jar's size, its middle
     * {@code mid} texels up from the glass's foot (1.1 px above the base), {@link #LIFT_OFF} outside the glass.
     */
    private static void quad(PoseStack pose, VertexConsumer v, int light, float turn, float half, float w, float t, float mid,
                             int cols, int rows, float alpha) {
        pose.pushPose();
        if (turn != 0) pose.mulPose(Axis.YP.rotationDegrees(turn));
        PoseStack.Pose m = pose.last();
        float hx = cols * w / 2 / 16, y0 = (1.1f + (mid - rows / 2f) * t) / 16, y1 = (1.1f + (mid + rows / 2f) * t) / 16;
        float z = -(half + LIFT_OFF) / 16;
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255)));
        // seen from the front (-Z) the texture's left edge is at +X
        vertex(v, m, hx, y1, z, 0, 0, light, a);
        vertex(v, m, hx, y0, z, 0, 1, light, a);
        vertex(v, m, -hx, y0, z, 1, 1, light, a);
        vertex(v, m, -hx, y1, z, 1, 0, light, a);
        pose.popPose();
    }

    /**
     * The normal points up whatever face the mark is on: an entity's side faces are shaded to 60% and a snow-white splat
     * on a pale side of glass came out the glass's own grey-teal in the game; lit as a top face it stays snow.
     */
    private static void vertex(VertexConsumer v, PoseStack.Pose m, float x, float y, float z, float u, float vv, int light, int a) {
        v.addVertex(m, x, y, z).setColor(255, 255, 255, a).setUv(u, vv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(m, 0, 1, 0);
    }
}
