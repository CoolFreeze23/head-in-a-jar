package com.coolfreeze23.headinajar.mecha;

/**
 * Playback targets for a moving mecha. Speed is a fraction of the rig's design speed, power comes from
 * {@link MechaLogic#effectiveness} and wear from {@link Wear#stage}. The client eases one motor towards these targets.
 */
public final class DriveSound {
    private DriveSound() {
    }

    /** A missed beat below half hull, then a second below a quarter. Nearby engines fall out of step by entity ID. */
    public static float stumble(int wear, long tick, int id) {
        if (wear < 2) return 0;
        int phase = Math.floorMod(tick + 13L * id, 37);
        if (phase < 4) return wear == 2 ? 0.65f : 1;
        return wear == 3 && phase >= 11 && phase < 16 ? 1 : 0;
    }

    public static float pitch(float speed, float power, boolean carrying, int wear, float stumble) {
        float drive = (0.8f + 0.4f * speed) * (carrying ? 0.92f : 1);
        return drive * (1 - 0.035f * wear - 0.12f * stumble - 0.2f * (1 - power));
    }

    public static float volume(float speed, float power, float stumble) {
        return (float) Math.sqrt(speed) * power * (1 - 0.7f * stumble);
    }

    /** The dragged foot skims the ground. Leave space for its scrape and keep the supporting foot distinct. */
    public static float impact(boolean flat, boolean drag) {
        return (flat ? 0.78f : 1) * (drag ? 0.35f : 1);
    }

    /** Discrete pitches keep the clip repeat filter bounded. A limp on an empty battery drags more slowly. */
    public static float stepPitch(boolean flat, boolean carrying, boolean drag) {
        return (flat ? 0.89f : 1) * (carrying ? 0.92f : 1) * (drag ? 0.9f : 1);
    }
}
