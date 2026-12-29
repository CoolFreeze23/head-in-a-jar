package com.coolfreeze23.headinajar.fx;

/**
 * The movement handler and static loop share the same stutter timing. Static reaches full
 * volume on the exact ticks when a weak link drops the body's inputs.
 */
public final class LinkStatic {
    public enum Band { CLEAN, FAINT, STEADY, HEAVY }

    /** The level each band's loop plays at between stutters; a stutter swells it to 1. */
    public static final float BAND_LEVEL = 0.7f;

    public static Band band(int quality) {
        if (quality >= 70) return Band.CLEAN;
        if (quality >= 40) return Band.FAINT;
        if (quality >= 20) return Band.STEADY;
        return Band.HEAVY;
    }

    /** Whether the weak link drops the body's inputs on this tick: 4 ticks a second under 20, 2 ticks in 40 under 40. */
    public static boolean stutter(int quality, long gameTime) {
        if (quality < 20) return Math.floorMod(gameTime, 20) < 4;
        return quality < 40 && Math.floorMod(gameTime, 40) < 2;
    }

    /** The static's volume on this tick (0 for a clean link), before the player's static-intensity setting. */
    public static float volume(int quality, long gameTime) {
        if (band(quality) == Band.CLEAN) return 0;
        return stutter(quality, gameTime) ? 1 : BAND_LEVEL;
    }

    private LinkStatic() {
    }
}
