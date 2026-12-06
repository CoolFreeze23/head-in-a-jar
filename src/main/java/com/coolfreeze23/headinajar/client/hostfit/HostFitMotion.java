package com.coolfreeze23.headinajar.client.hostfit;

import com.coolfreeze23.headinajar.client.airship.GeoPiece;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.8.4: a fitting's own motion, for a fitting that is a mechanism rather than a strap (the ghasts' Lookout Neck): its
 * joints turned in code as the host floats and flies, as the ghast looks' tie swings. A piece's {@code motion} names
 * its joints (GeckoLib bones of the piece) and how each takes:
 * <ul>
 * <li>the float's slow nod ({@code bob}: degrees and period in ticks, about the joint's x) and roll ({@code sway});</li>
 * <li>a spring ({@code spring}: stiffness and damping a tick) that leans the joints against the host's travel
 * ({@code lean}: degrees per block a tick, back as it flies forward, aside as it slides) and its turn ({@code turn}:
 * degrees per degree a tick of the body's yaw), so the neck lags and settles;</li>
 * <li>per joint, {@code [pitch, roll, float, phase]}: its share of the spring's pitch and roll, of the float, and how
 * many ticks behind the float it is (the nod runs up the neck). A negative share keeps a cradle level.</li>
 * </ul>
 * The seat may ride one of the piece's bones ({@code seat.piece} and {@code seat.geo_bone}): its pivot as drawn, after
 * the motion, is caught for the jar. Client only; nothing synced.
 */
public final class HostFitMotion {
    public record Joint(float pitch, float roll, float bob, float phase) {
    }

    public record Spec(float lean, float turn, float stiffness, float damping, float max, float bob, float bobPeriod,
                       float sway, float swayPeriod, Map<String, Joint> joints) {
    }

    /** One host's spring: pitch, roll (degrees), their speeds, when it was last stepped and the body's yaw then. */
    private static final class State {
        final float[] s = new float[4];
        float at = Float.NaN, yaw;
    }

    private static final Int2ObjectMap<State> STATES = new Int2ObjectOpenHashMap<>();
    /** Small steps for the spring, in ticks, whatever the frame rate. */
    private static final float MAX_STEP = 0.5f;
    private static final Matrix4f CAUGHT = new Matrix4f();
    private static boolean caught;

    private HostFitMotion() {
    }

    static Spec parse(JsonObject o) {
        float[] spring = pair(o, "spring", 0.025f, 0.125f), bob = pair(o, "bob", 0, 80), sway = pair(o, "sway", 0, 120);
        Map<String, Joint> joints = new HashMap<>();
        if (o.get("joints") instanceof JsonObject j) {
            for (Map.Entry<String, JsonElement> e : j.entrySet()) {
                JsonArray a = e.getValue().getAsJsonArray();
                joints.put(e.getKey(), new Joint(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), a.get(3).getAsFloat()));
            }
        }
        return new Spec(get(o, "lean", 0), get(o, "turn", 0), spring[0], spring[1], get(o, "max", 15), bob[0], Math.max(1, bob[1]),
                sway[0], Math.max(1, sway[1]), Map.copyOf(joints));
    }

    private static float get(JsonObject o, String key, float otherwise) {
        return o.has(key) ? o.get(key).getAsFloat() : otherwise;
    }

    private static float[] pair(JsonObject o, String key, float a, float b) {
        return o.get(key) instanceof JsonArray v ? new float[]{v.get(0).getAsFloat(), v.get(1).getAsFloat()} : new float[]{a, b};
    }

    /**
     * The hook a piece is drawn with: its joints turned (when it has a motion) and the bone {@code seatBone} caught
     * (when not null). Null when there is nothing to do.
     */
    static GeoPiece.Hook hook(Spec spec, LivingEntity host, float pt, String seatBone) {
        caught = false;
        if (spec == null && seatBone == null) return null;
        float[] spring = spec == null ? null : step(spec, host, pt);
        float age = host.tickCount + pt;
        return (bone, pose) -> {
            Joint j = spec == null ? null : spec.joints().get(bone.getName());
            if (j != null) {
                float nod = spec.bob() * Mth.sin((age - j.phase()) * Mth.TWO_PI / spec.bobPeriod());
                float roll = spec.sway() * Mth.sin((age - j.phase()) * Mth.TWO_PI / spec.swayPeriod());
                float x = Mth.clamp(j.pitch() * spring[0] + j.bob() * nod, -spec.max(), spec.max());
                float z = Mth.clamp(j.roll() * spring[1] + j.bob() * roll, -spec.max(), spec.max());
                pivot(pose, bone.getPivotX(), bone.getPivotY(), bone.getPivotZ(), x * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD);
            }
            if (bone.getName().equals(seatBone)) {
                CAUGHT.set(pose.last().pose()).translate(bone.getPivotX() / 16f, bone.getPivotY() / 16f, bone.getPivotZ() / 16f);
                caught = true;
            }
        };
    }

    private static void pivot(PoseStack pose, float px, float py, float pz, float x, float z) {
        pose.translate(px / 16f, py / 16f, pz / 16f);
        pose.mulPose(new org.joml.Quaternionf().rotationXYZ(x, 0, z));
        pose.translate(-px / 16f, -py / 16f, -pz / 16f);
    }

    /** Whether the last piece drawn caught its seat bone. */
    static boolean caught() {
        return caught;
    }

    /** Sets {@code pose} to the caught seat as the model's own space has it (y down, mirrored), for the seat's settling. */
    static void toCaught(PoseStack pose) {
        pose.last().pose().set(CAUGHT).scale(-1, -1, 1);
    }

    /** Steps this host's spring to now and gives its {pitch, roll} in degrees. */
    private static float[] step(Spec spec, LivingEntity host, float pt) {
        if (STATES.size() > 256) STATES.clear();
        State st = STATES.computeIfAbsent(host.getId(), id -> new State());
        float now = host.tickCount + pt;
        float yaw = Mth.rotLerp(pt, host.yBodyRotO, host.yBodyRot);
        float dt = Float.isNaN(st.at) ? 0 : Mth.clamp(now - st.at, 0, 5);
        float turning = dt > 0 ? Mth.wrapDegrees(yaw - st.yaw) / dt : 0;
        st.at = now;
        st.yaw = yaw;
        // the host's travel this tick in the fitting's frame (y up, front -Z): forward and to its right, blocks a tick
        double dx = host.getX() - host.xo, dz = host.getZ() - host.zo;
        float a = yaw * Mth.DEG_TO_RAD;
        float forward = (float) (-dx * Mth.sin(a) + dz * Mth.cos(a)), right = (float) (-dx * Mth.cos(a) - dz * Mth.sin(a));
        float tp = Mth.clamp(spec.lean() * forward, -spec.max(), spec.max());
        float tr = Mth.clamp(spec.lean() * right + spec.turn() * turning, -spec.max(), spec.max());
        float[] s = st.s;
        for (float left = dt; left > 1e-6f; left -= MAX_STEP) {
            float h = Math.min(MAX_STEP, left);
            s[2] += (spec.stiffness() * (tp - s[0]) - spec.damping() * s[2]) * h;
            s[3] += (spec.stiffness() * (tr - s[1]) - spec.damping() * s[3]) * h;
            s[0] = Mth.clamp(s[0] + s[2] * h, -spec.max(), spec.max());
            s[1] = Mth.clamp(s[1] + s[3] * h, -spec.max(), spec.max());
        }
        return new float[]{s[0], s[1]};
    }

    /** Forgets every spring (leaving a world). */
    static void forget() {
        STATES.clear();
    }
}
