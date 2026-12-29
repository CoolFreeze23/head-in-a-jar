package com.coolfreeze23.headinajar.copper;

/** Registers the Copper Workforce handlers for {@link Automation}, {@link Scab} and {@link Wellness}. */
public final class Union {
    private Union() {
    }

    public static void register() {
        Automation.register();
        Scab.register();
        Wellness.register();
    }
}
