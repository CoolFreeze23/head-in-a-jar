package com.coolfreeze23.headinajar.staff.work;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.phys.AABB;

/**
 * 0.8.3, 3.22 the Tethered Post (works with or without the supplier): a worker tied to a fence knot inside its own
 * site works within {@link #REACH} blocks of the knot (vanilla's home for a tethered mob is its lead's elastic distance
 * less one: 5 for a lead's default 6). Every walk it is given is held to the box round the knot; a stop outside it is
 * skipped with "Every member of staff has a line manager. Some have a line." The lead's own pull towards the knot
 * ({@code PathfinderMob.closeRangeLeashBehaviour}) is off while it is tethered, so it walks where its work is. Off site,
 * on a detail, let go or led by a player, the lead is just a lead.
 */
public final class Tether {
    /** How far from the knot a tethered worker works (each way, on every axis). */
    public static final int REACH = 5;

    private Tether() {
    }

    /** The fence knot a worker is tied to inside its own site while it works there, or null. */
    public static BlockPos knot(Mob mob, WorkerData d) {
        if (d == null || d.clock == null || !Workforce.clockHere(mob, d)) return null;
        switch (d.state) {
            case TO_CLOCK, OFF_SHIFT, ON_JOB -> {
            }
            default -> {
                return null;
            }
        }
        if (!(mob.getLeashHolder() instanceof LeashFenceKnotEntity knot)) return null;
        BlockPos p = knot.getPos();
        return Workforce.inBox(d.clock.pos(), p) ? p : null;
    }

    /** The knot of a worker, or null (no record, or not tethered). */
    public static BlockPos knot(Mob mob) {
        return knot(mob, Workforce.data(mob));
    }

    /** The box a tethered worker keeps to: {@link #REACH} each way from the knot's centre. */
    public static AABB box(BlockPos knot) {
        return new AABB(knot).inflate(REACH);
    }

    /** {@code box} (null: anywhere) held to the knot's. */
    public static AABB clip(BlockPos knot, AABB box) {
        AABB t = box(knot);
        return box == null ? t : box.intersect(t);
    }

    /** Whether a spot is within reach of the knot. */
    public static boolean reaches(BlockPos knot, BlockPos to) {
        return Math.abs(to.getX() - knot.getX()) <= REACH && Math.abs(to.getY() - knot.getY()) <= REACH && Math.abs(to.getZ() - knot.getZ()) <= REACH;
    }
}
