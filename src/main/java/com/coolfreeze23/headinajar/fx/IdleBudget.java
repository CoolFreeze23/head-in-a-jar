package com.coolfreeze23.headinajar.fx;

/**
 * Limit idle machine sounds such as socket ticks and employee sighs to {@link #PER_SECOND}
 * starts per client in each 20-tick window, regardless of how many machines are in range.
 */
public final class IdleBudget {
    public static final int PER_SECOND = 3;
    private static long second = Long.MIN_VALUE;
    private static int used;

    /** Whether an idle sound may start on this game tick (and counts it if so). */
    public static boolean take(long gameTime) {
        long s = Math.floorDiv(gameTime, 20);
        if (s != second) {
            second = s;
            used = 0;
        }
        if (used >= PER_SECOND) return false;
        used++;
        return true;
    }

    /** Forgets the count (tests). */
    public static void reset() {
        second = Long.MIN_VALUE;
        used = 0;
    }

    private IdleBudget() {
    }
}
