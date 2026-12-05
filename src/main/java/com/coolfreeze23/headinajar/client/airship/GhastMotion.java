package com.coolfreeze23.headinajar.client.airship;

import net.minecraft.util.Mth;

/**
 * How the company ghast's looks move. Every time is in ticks of client render time (game time plus the partial tick),
 * so nothing steps at 20 a second; each move is a curve of the time since its moment, eased by kind (style guide 2.3):
 * a fall into a contact eases in, a lift eases in and away, a rebound eases out, a sway is a damped spring.
 */
public final class GhastMotion {
    // --- the Executive Shades and the entourage's bob, from the jingle's start --------------------------------------
    /** The jingle's beat (the chord lands 333 ms after the first note: C5 E5 G5 110 ms apart, then C6). */
    public static final float BEAT = 20 * 0.333f;
    /** The shades fall from a block above (16 px) onto the face in 6 ticks, landing before the first beat. */
    public static final float DROP = 6, DROP_FROM = 16, LIFT = 7, BOB = 0.25f, SETTLE = 2;
    /** A jingle shorter than this still gets the whole drop, three bobs and the lift. */
    public static final float MIN_JINGLE = 30;

    private GhastMotion() {
    }

    static float easeInQuad(float u) {
        u = Mth.clamp(u, 0, 1);
        return u * u;
    }

    static float easeInCubic(float u) {
        u = Mth.clamp(u, 0, 1);
        return u * u * u;
    }

    static float easeOutQuad(float u) {
        u = 1 - Mth.clamp(u, 0, 1);
        return 1 - u * u;
    }

    static float easeOutCubic(float u) {
        u = 1 - Mth.clamp(u, 0, 1);
        return 1 - u * u * u;
    }

    static float easeInOutSine(float u) {
        return 0.5f - 0.5f * Mth.cos((float) Math.PI * Mth.clamp(u, 0, 1));
    }

    /**
     * The shades at {@code t} ticks into a jingle of {@code length}: {px above their seat on the face, alpha}, or null
     * when they are not drawn. They fall in (easeInQuad, fading in over the first 3 ticks), land with a 1 px dip and
     * come back up (the settle), sit through the bobs, and on the last note lift away (easeInCubic) and fade.
     */
    public static float[] shades(float t, float length) {
        if (t < 0 || t >= length) return null;
        float liftAt = length - LIFT;
        if (t < DROP) return new float[]{DROP_FROM * (1 - easeInQuad(t / DROP)), Mth.clamp(t / 3f, 0, 1)};
        if (t < DROP + SETTLE) return new float[]{-Mth.sin((float) Math.PI * (t - DROP) / SETTLE), 1};
        if (t < liftAt) return new float[]{0, 1};
        float u = (t - liftAt) / LIFT;
        return new float[]{DROP_FROM * easeInCubic(u), 1 - easeInQuad(Mth.clamp((u - 0.4f) / 0.6f, 0, 1))};
    }

    /**
     * How far (blocks, down) an entourage ghast is bobbed at {@code t} ticks into a jingle: on every beat from the first
     * one after the shades land until the lift, a dip that eases into its low point on the beat (easeInQuad, the beat is
     * the contact) and rises away (easeOutQuad). Every ghast reads the same jingle start, so they bob in step.
     */
    public static float bob(float t, float length) {
        float last = length - LIFT;
        float dip = BEAT * 0.45f;
        if (t < BEAT - dip || t > last + BEAT * 0.55f) return 0;
        // the beat at or after t, and the one before it
        int next = (int) Math.ceil(t / BEAT);
        float before = (next - 1) * BEAT;
        float atNext = next * BEAT;
        float f;
        if (atNext - t <= dip && atNext <= last) f = easeInQuad(1 - (atNext - t) / dip);
        else if (next - 1 >= 1 && before <= last) f = 1 - easeOutQuad((t - before) / (BEAT - dip));
        else f = 0;
        return BOB * Mth.clamp(f, 0, 1);
    }

    // --- Payday Catch -----------------------------------------------------------------------------------------------
    /** The snowball's flight (ticks) and its arc's rise over the higher end (blocks). */
    public static final float FLIGHT = 15, ARC = 2.2f;
    /** The wage's size against a ground item: four times a thrown snowball, the ghast's own scale (0.8.3 client pass). */
    public static final float WAGE_SIZE = 2.0f;

    /**
     * The ghast's catch at {@code t} ticks after the snowball arrives: {y scale, x and z scale, roll degrees}, or null
     * when it is over. A squash of a tenth in 4 ticks (easeOutCubic: the hit), a happy overshoot taller and thinner (to
     * tick 8), back to rest (to tick 12, easeInOutSine), and a wobble of 6 degrees either way, twice, dying away by tick
     * 26. (0.8.3 client pass: twice the first squash and overshoot, which did not read on a four-block cube.)
     */
    public static float[] caught(float t) {
        if (t < 0 || t >= 26) return null;
        float sy, sxz;
        if (t < 4) {
            float e = easeOutCubic(t / 4);
            sy = 1 - 0.10f * e;
            sxz = 1 + 0.05f * e;
        } else if (t < 8) {
            float e = easeInOutSine((t - 4) / 4);
            sy = Mth.lerp(e, 0.90f, 1.07f);
            sxz = Mth.lerp(e, 1.05f, 0.965f);
        } else if (t < 12) {
            float e = easeInOutSine((t - 8) / 4);
            sy = Mth.lerp(e, 1.07f, 1);
            sxz = Mth.lerp(e, 0.965f, 1);
        } else {
            sy = 1;
            sxz = 1;
        }
        float roll = 0;
        if (t >= 6) {
            float u = (t - 6) / 20;
            roll = 6 * Mth.sin(u * 2 * (float) Math.PI * 2) * (1 - easeInQuad(u));
        }
        return new float[]{sy, sxz, roll};
    }

    /** Where the snowball is, 0..1 of the way, and how high over the straight line (blocks) for an arc of {@code rise}. */
    public static double arcHeight(float u, double rise) {
        u = Mth.clamp(u, 0, 1);
        return 4 * rise * u * (1 - u);
    }

    // --- the Jar Booster Seat's strap --------------------------------------------------------------------------------
    /** The strap: open until the jar has settled, then it swings shut (easeInQuad into the buckle) and clicks on tick 12. */
    public static final float STRAP_WAIT = 4, STRAP_SHUT = 12, STRAP_OPEN_DEG = 110;

    /** 1 open .. 0 shut, {@code t} ticks after boarding; a 6 degree bounce off the buckle after the click. */
    public static float strap(float t) {
        if (t < STRAP_WAIT) return 1;
        if (t < STRAP_SHUT) return 1 - easeInQuad((t - STRAP_WAIT) / (STRAP_SHUT - STRAP_WAIT));
        if (t < STRAP_SHUT + 4) return (6 / STRAP_OPEN_DEG) * Mth.sin((float) Math.PI * (t - STRAP_SHUT) / 4);
        return 0;
    }

    // --- the Cargo Net's swing ---------------------------------------------------------------------------------------
    /**
     * The bag hangs about 3.5 blocks under the cube's bottom: a pendulum of that length under the game's gravity (0.08
     * a tick squared) swings in about 41 ticks, so the spring is K = (2 pi / 41)^2; damped so it settles in two swings.
     * It trails behind the ghast's travel (LEAN radians per block a tick) and out on turns, inside the clearances
     * cargo_net_geo.py checks (0.25 rad fore and aft, 0.1 side to side).
     */
    static final float K = 0.0235f, C = 0.09f, LEAN = 2.5f, PITCH_MAX = 0.25f, ROLL_MAX = 0.1f, MAX_STEP = 0.5f;

    /** Steps the bag's spring ({@code s}: pitch, roll and their speeds, radians) by {@code dt} ticks toward the travel's lean. */
    static void swing(float[] s, float dt, float forward, float sideways) {
        float tp = Mth.clamp(LEAN * forward, -PITCH_MAX, PITCH_MAX);
        float tr = Mth.clamp(LEAN * sideways, -ROLL_MAX, ROLL_MAX);
        float left = dt;
        while (left > 1e-6f) {
            float h = Math.min(MAX_STEP, left);
            s[2] += (K * (tp - s[0]) - C * s[2]) * h;
            s[3] += (K * (tr - s[1]) - C * s[3]) * h;
            s[0] = Mth.clamp(s[0] + s[2] * h, -PITCH_MAX, PITCH_MAX);
            s[1] = Mth.clamp(s[1] + s[3] * h, -ROLL_MAX, ROLL_MAX);
            left -= h;
        }
    }

    /**
     * The Team Lead's tie: 2.25 blocks from knot to point, so a quicker pendulum (about 33 ticks), damped a little more.
     * It may swing back no further than 0.35 rad (its point stays well clear of the middle row of tentacles).
     */
    static final float TIE_K = 0.036f, TIE_C = 0.12f, TIE_LEAN = 3f, TIE_PITCH = 0.35f, TIE_ROLL = 0.2f;

    /** Steps the tie's spring ({@code s}: pitch, roll, their speeds, radians) by {@code dt} ticks, as {@link #swing}. */
    static void swingTie(float[] s, float dt, float forward, float sideways) {
        float tp = Mth.clamp(TIE_LEAN * forward, -TIE_PITCH, TIE_PITCH);
        float tr = Mth.clamp(TIE_LEAN * sideways, -TIE_ROLL, TIE_ROLL);
        float left = dt;
        while (left > 1e-6f) {
            float h = Math.min(MAX_STEP, left);
            s[2] += (TIE_K * (tp - s[0]) - TIE_C * s[2]) * h;
            s[3] += (TIE_K * (tr - s[1]) - TIE_C * s[3]) * h;
            s[0] = Mth.clamp(s[0] + s[2] * h, -TIE_PITCH, TIE_PITCH);
            s[1] = Mth.clamp(s[1] + s[3] * h, -TIE_ROLL, TIE_ROLL);
            left -= h;
        }
    }

    // --- the Tear Tracks ---------------------------------------------------------------------------------------------
    /** The tear runs in four lengths, 8 ticks each; the tracks fade over a minute once the grievance is settled. */
    public static final int RUN_STEP = 8, STAGES = 4, FADE = 1200;

    /** The track's length (0..3) {@code t} ticks after the grievance was filed. */
    public static int tearStage(float t) {
        return Mth.clamp((int) (t / RUN_STEP), 0, STAGES - 1);
    }

    /** The tracks' alpha {@code t} ticks after the grievance was settled (easeInOutSine to nothing over a minute). */
    public static float tearFade(float t) {
        return 1 - easeInOutSine(t / FADE);
    }
}
