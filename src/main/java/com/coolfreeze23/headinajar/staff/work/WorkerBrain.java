package com.coolfreeze23.headinajar.staff.work;

import net.minecraft.world.entity.Mob;

/**
 * {@code Workforce.tick} staggers worker updates by entity id. Escort duty and a dry collar
 * take priority over ordinary work. Otherwise dispatch to the job, detail or shift handler.
 * The staff list and benchmark read the timing counters.
 */
public final class WorkerBrain {
    /** Set while a worker thinks (a test counts chunk loads that happen while it is set). */
    public static final ThreadLocal<Boolean> THINKING = ThreadLocal.withInitial(() -> false);

    /** Update count and elapsed processing time since the last reading. */
    private static long thinks, thinkNanos;
    private static long since = System.nanoTime();

    private WorkerBrain() {
    }

    public static void think(Mob mob, WorkerData d) {
        long t0 = System.nanoTime();
        THINKING.set(true);
        try {
            if (LetGo.escorting(mob)) return;
            if (!d.card.isEmpty()) Workforce.reconcileCard(mob, d);
            if (com.coolfreeze23.headinajar.staff.second.Broth.holds(mob, d)) return; // a dry secondee stands by or walks home for broth (0.7.1)
            Quirks.think(mob, d);
            switch (d.state) {
                case ON_JOB -> {
                    if (Shifts.stillOn(mob, d)) com.coolfreeze23.headinajar.staff.work.jobs.Jobs.think(mob, d);
                }
                case DETAIL -> {
                    if (!Quirks.holds(mob, d)) Detail.think(mob, d);
                }
                case NOTICE, SHUTTLE -> {
                }
                default -> {
                    if (!Quirks.holds(mob, d)) Shifts.think(mob, d);
                }
            }
        } finally {
            THINKING.set(false);
            thinks++;
            thinkNanos += System.nanoTime() - t0;
        }
    }

    /** Return updates per second and milliseconds per tick at 20 TPS, then reset the counters. */
    public static double[] readCounters() {
        double secs = Math.max(1e-9, (System.nanoTime() - since) / 1e9);
        double[] out = {thinks / secs, thinkNanos / 1e6 / (secs * 20)};
        thinks = 0;
        thinkNanos = 0;
        since = System.nanoTime();
        return out;
    }
}
