package com.coolfreeze23.headinajar.staff;

import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Shared rules for site events and staff status. The first hold to claim a worker runs its
 * behaviour for that tick. Strike hooks remain inactive until registration. A grievance is
 * read directly from the personnel file.
 */
public final class SiteState {
    private SiteState() {
    }

    /** Whether this clock's site is on strike. */
    public static Predicate<TimeClockBlockEntity> striking = c -> false;
    /** Whether this worker is on strike (stands in the ring). */
    public static Predicate<Mob> striker = m -> false;
    /** Whether this worker is its strike's Union Rep. */
    public static Predicate<Mob> rep = m -> false;
    /** Whether this worker has a Grievance open (it faces the wall and does no work). */
    public static Predicate<Mob> grievance = m -> {
        StaffFile f = Staff.of(m);
        return f != null && f.career.grievance;
    };
    /** A striking site's demands as the Roster shows them, one line a striker (the strikes fill it). */
    public static Function<TimeClockBlockEntity, List<Component>> demands = c -> List.of();
    /**
     * 0.8.4: lines the Roster shows under its staff whether or not the site is on strike (the Headcount Question's
     * automation line). Sent with the strike's demands; an older client shows them only during a strike.
     */
    public static final List<Function<TimeClockBlockEntity, List<Component>>> ROSTER_NOTES = new ArrayList<>();

    /** The Roster's notes for a clock, after {@code first} (the strike's demands, or nothing). */
    public static List<Component> withNotes(TimeClockBlockEntity clock, List<Component> first) {
        if (ROSTER_NOTES.isEmpty()) return first;
        List<Component> out = new ArrayList<>(first);
        for (var f : ROSTER_NOTES) out.addAll(f.apply(clock));
        return out;
    }

    /** Run the strike test after every worker on the roster has completed its dawn update. */
    public static final List<Consumer<TimeClockBlockEntity>> AFTER_DAWN = new ArrayList<>();

    /** A hold on a worker's brain: true when it has run the worker this tick, in place of its work. */
    public interface Hold {
        boolean hold(Mob mob, WorkerData d);
    }

    /** The holds, in order (the first that holds wins). */
    public static final List<Hold> HOLDS = new ArrayList<>();

    /** Whether a part holds this worker this tick (and has run it). */
    public static boolean held(Mob mob, WorkerData d) {
        for (Hold h : HOLDS) if (h.hold(mob, d)) return true;
        return false;
    }

    public static void afterDawn(TimeClockBlockEntity clock) {
        for (Consumer<TimeClockBlockEntity> c : AFTER_DAWN) c.accept(clock);
    }
}
