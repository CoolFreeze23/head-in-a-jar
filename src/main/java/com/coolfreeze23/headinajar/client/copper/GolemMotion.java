package com.coolfreeze23.headinajar.client.copper;

import net.minecraft.util.Mth;

/**
 * 0.8.4, the copper golem's looks: every move's numbers and curves, in one place. Its reference twin is
 * art/entity/copper_looks/golem_motion.py, which samples the same curves at 60 frames a second and checks that none
 * steps (the art's motion rule: nothing that moves snaps). Times are in ticks; angles in radians, in the golem model's
 * own part space (26.2's {@code CopperGolemModel}, the supplier's the same): +x the golem's left, y down, -z its front,
 * so a positive {@code xRot} tips a part's top forward and a positive {@code zRot} swings a right arm out.
 */
public final class GolemMotion {
    private GolemMotion() {
    }

    // --- the held arms: vanilla's own (26.2 CopperGolemModel.poseHeldItemArmsIfStill) ----------------------------------
    /** Both arms forward and a little in, as a wild golem carries: right arm (-x) values; the left mirrors y and z. */
    public static final float HELD_X = -0.87266463f, HELD_Y = -0.1134464f, HELD_Z = -0.064577185f;
    /** How much of the walk's arm swing a carrying golem keeps. */
    public static final float CARRY_SWING = 0.25f;
    /** The carry blend's chase: 1 - e^(-k t), t in seconds (the bipeds' carry uses the same). */
    public static final float CARRY_EASE_K = 12;

    // --- 7 Lean In (Fx.GOLEM_LEAN) ------------------------------------------------------------------------------------
    public static final float LEAN_TICKS = 15, LEAN_IN = 4, LEAN_OUT = 6;
    /** The body tipped in, the head further, and the turn toward the chest at most this much either way. */
    public static final float LEAN_BODY_X = 0.35f, LEAN_HEAD_X = 0.44f, LEAN_TURN = 0.8f;

    // --- 8 Nowhere to Put It (Fx.GOLEM_SHRUG) -------------------------------------------------------------------------
    public static final float SHRUG_TICKS = 24, SHRUG_IN = 7, SHRUG_OUT = 7;
    /**
     * The right hand up and in to the face (the item at its eyes: an arm held level and turned in about y), and the
     * head's two shakes.
     */
    public static final float SHRUG_ARM_X = -1.6f, SHRUG_ARM_Y = -0.5f, SHRUG_SHAKE = 0.436f;
    /** The shakes run between these ticks: two full swings either way. */
    public static final float SHAKE_FROM = 5, SHAKE_TO = 19;

    // --- 12 Head Down, Walking Fast (Fx.SCAB) -------------------------------------------------------------------------
    public static final float SCAB_EASE = 6, SCAB_HEAD_X = 0.6f, SCAB_ARM_Z = -0.15f;

    // --- 14 Arms Out and 16 the Sit-In (Fx.WELLNESS) ------------------------------------------------------------------
    public static final float WELL_EASE = 8;
    /** Arms out to the sides and a little forward, palms up; the head tipped back to look up at the rod. */
    public static final float WELL_ARM_Z = 1.2f, WELL_ARM_X = -0.2f, WELL_HEAD_X = -0.15f;
    public static final float SIT_EASE = 10;
    /** 26.2's sitting statue: the body on the ground (5 px down) and 2.3 back, the legs forward on the ground. */
    public static final float SIT_DROP = 5, SIT_BACK = 2.3f, SIT_LEG_DROP = 3, SIT_LEG_FORWARD = -1, SIT_LEG_X = -Mth.HALF_PI;
    public static final float SIT_ARM_X = -1.0f, SIT_HEAD_X = 0.2f;
    /** Rain drips off the fingertips this often while it rains on a golem with its arms out. */
    public static final int DRIP_EVERY = 15;

    // --- 15 the Rollback Shimmer (Fx.WELLNESS_STRUCK) -----------------------------------------------------------------
    public static final float FLASH = 2, FADE = 40;
    /** Sparks off the bulb every so often for a minute after (thinning), a smoke wisp at half that rate. */
    public static final int SPARK_EVERY = 10, SMOKE_EVERY = 20, AFTER = 1200;
    /** The eyes snap one lid-step wider for 3 s, then ease back over 2. */
    public static final float WIDE_HOLD = 60, WIDE_BACK = 40;

    // --- 4 Tired Eyes ---------------------------------------------------------------------------------------------------
    /**
     * How far each lid is down (texels of the 2-texel eye) by stage: unaffected, exposed, weathered, oxidized. The oxidized
     * golem keeps a little over a third of its eye open: lower than that and on film it reads as asleep, and its blinks
     * no longer show.
     */
    public static final float[] LID = {0, 0.4f, 0.8f, 1.2f};
    /** One lid-step (the struck golem's snap, a Grievance's floor). */
    public static final float LID_STEP = 0.5f;
    /** A Grievance: the lids level at half and slanted, the inner corners this much lower (a glare). */
    public static final float GLARE = 1.0f, GLARE_SLANT = 0.6f;
    /** In the dark the lids are at least half down (the glowing eyes cut to half-moons), by how dark it is. */
    public static final float NIGHT_LID = 1.0f;
    /** Blinks: the gap between them by stage (ticks, the shortest, plus up to the spread), and how long one takes. */
    public static final int[] BLINK_GAP = {80, 120, 190, 230}, BLINK_SPREAD = {40, 40, 20, 20};
    public static final float[] BLINK_CLOSE = {2, 2, 4, 4}, BLINK_HOLD = {1, 1, 3, 3}, BLINK_OPEN = {2, 3, 5, 5};

    // --- 11 Side-Eye ----------------------------------------------------------------------------------------------------
    public static final double SIDE_RANGE = 8;
    public static final int SIDE_EVERY = 10;
    /** At most 60 degrees, at 90 degrees a second. */
    public static final float SIDE_MAX = 60 * Mth.DEG_TO_RAD, SIDE_RATE = 90 * Mth.DEG_TO_RAD / 20;

    // --- the lamp -------------------------------------------------------------------------------------------------------
    /** The bulb's lens never quite goes out by day (it is a lamp), and is full in the dark. */
    public static final float LAMP_DAY = 0.15f;

    // --- curves ---------------------------------------------------------------------------------------------------------

    /** 3x^2 - 2x^3 on [0, 1], clamped. */
    public static float smooth(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    /** A move that eases in over {@code in}, holds, and eases out over its last {@code out} of {@code len} ticks. */
    public static float envelope(float t, float len, float in, float out) {
        if (t < 0 || t >= len) return 0;
        return Math.min(smooth(t / in), smooth((len - t) / out));
    }

    public static float lean(float t) {
        return envelope(t, LEAN_TICKS, LEAN_IN, LEAN_OUT);
    }

    public static float shrugArm(float t) {
        return envelope(t, SHRUG_TICKS, SHRUG_IN, SHRUG_OUT);
    }

    /** The head's turn during the shrug: two full swings, eased at both ends. */
    public static float shake(float t) {
        if (t <= SHAKE_FROM || t >= SHAKE_TO) return 0;
        float u = (t - SHAKE_FROM) / (SHAKE_TO - SHAKE_FROM);
        return SHRUG_SHAKE * Mth.sin(u * Mth.TWO_PI * 2) * Mth.sin(u * Mth.PI);
    }

    /** A state's weight {@code since} ticks after it changed, easing over {@code ease}: toward 1 when on, 0 when off. */
    public static float toggle(boolean on, float since, float ease) {
        float k = smooth(since / ease);
        return on ? k : 1 - k;
    }

    /** The struck flash's strength (1 at the strike, gone after {@link #FLASH} ticks). */
    public static float flash(float since) {
        return since < 0 || since >= FLASH ? 0 : 1 - since / FLASH;
    }

    /** The old stage's texture over the new one: 1 at the change, eased to nothing over {@link #FADE} ticks. */
    public static float fade(float since) {
        return since < 0 || since >= FADE ? 0 : 1 - smooth(since / FADE);
    }

    /** How much wider the eyes are after a strike (in lid-steps, 1 to 0). */
    public static float wide(float since) {
        if (since < 0 || since >= WIDE_HOLD + WIDE_BACK) return 0;
        return since < WIDE_HOLD ? 1 : 1 - smooth((since - WIDE_HOLD) / WIDE_BACK);
    }

    /** A blink's closing (0 open to 1 shut), {@code t} ticks into it, by stage. */
    public static float blink(float t, int stage) {
        int s = Mth.clamp(stage, 0, 3);
        float c = BLINK_CLOSE[s], h = BLINK_HOLD[s], o = BLINK_OPEN[s];
        if (t < 0 || t >= c + h + o) return 0;
        if (t < c) return smooth(t / c);
        if (t < c + h) return 1;
        return 1 - smooth((t - c - h) / o);
    }

    public static float blinkLength(int stage) {
        int s = Mth.clamp(stage, 0, 3);
        return BLINK_CLOSE[s] + BLINK_HOLD[s] + BLINK_OPEN[s];
    }

    /** The lid's depth (texels, 0 to 2) for a stage, a grievance, a strike's widening and a blink. */
    public static float lid(int stage, boolean grievance, float wide, float blink) {
        float base = LID[Mth.clamp(stage, 0, 3)];
        if (grievance) base = Math.max(base, GLARE);
        base = Math.max(0, base - LID_STEP * wide);
        return Mth.lerp(blink, base, 2);
    }

    /** A rate-limited chase of an angle toward a target, {@code dt} ticks on. */
    public static float chase(float now, float target, float dt) {
        float step = SIDE_RATE * dt;
        return now + Mth.clamp(target - now, -step, step);
    }
}
