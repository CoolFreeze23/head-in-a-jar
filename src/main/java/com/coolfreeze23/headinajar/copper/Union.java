package com.coolfreeze23.headinajar.copper;

/**
 * 0.8.4: the union's side of the Copper Workforce, registered in one line in {@code HeadInAJar}: the Headcount Question
 * ({@link Automation}), the Scab ({@link Scab}) and the Wellness Programme ({@link Wellness}).
 */
public final class Union {
    private Union() {
    }

    public static void register() {
        Automation.register();
        Scab.register();
        Wellness.register();
    }
}
