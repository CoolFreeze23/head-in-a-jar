package com.coolfreeze23.headinajar.fx;

import net.minecraft.util.RandomSource;

/**
 * A placed jar containing saline drips every two to six seconds from crack stage {@link #STAGE} onward. The sound
 * plays independently of the setting for visible drops.
 */
public final class JarDrip {
    /** The crack stage (0 whole to 3 a quarter or less) at which the drip starts. */
    public static final int STAGE = 3;
    public static final int MIN_GAP = 40, MAX_GAP = 120;

    public static boolean heard(int stage, boolean wet, boolean placed) {
        return stage >= STAGE && wet && placed;
    }

    /** Ticks to the next drip, 2 to 6 seconds. */
    public static int gap(RandomSource random) {
        return MIN_GAP + random.nextInt(MAX_GAP - MIN_GAP + 1);
    }

    private JarDrip() {
    }
}
