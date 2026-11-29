package com.coolfreeze23.headinajar.staff.work.jobs;

import com.coolfreeze23.headinajar.sniffer.NoseReports;
import com.coolfreeze23.headinajar.sniffer.SnifferDig;
import com.coolfreeze23.headinajar.sniffer.SnifferNose;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.work.FriendOrFoe;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerPaths;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Staff who smell for trouble (0.8.1): a sniffer on staff, or a seated sniffer head on any body. On Security, and on a
 * player's detail (the Supervisor's Whistle), every 10 seconds it sniffs ({@link SnifferNose}: 12 blocks, walls or
 * none, invisible ones included, never a player, a colleague or a host): the nearest hostile glows for 5 seconds for
 * everyone, and the nose stops and points its whole head at it for 2 seconds with vanilla's scenting (a living sniffer
 * raises its nose and huffs; a seconded head's body stops and faces it, and the jar huffs). It never fights. A hostile
 * a nose has pointed at is marked while it glows, and fighting staff on Security go for a marked hostile first
 * ({@code Security.target}). Every find is reported to {@link NoseReports}.
 * <p>
 * Cost: one sphere search a nose every 200 ticks, nothing between; the marks and the pointing live in small maps.
 */
public final class Noses {
    /** It sniffs this often (ticks). */
    public static final int SNIFF_TICKS = 200;
    /** How far it smells: a sphere, walls or none. */
    public static final double REACH = 12;
    /** The hostile glows (and is marked) this long. */
    public static final int GLOW_TICKS = 100;
    /** It holds its point this long. */
    public static final int POINT_TICKS = 40;

    private static final Map<Mob, Long> LAST = new WeakHashMap<>();
    private static final Map<Mob, Point> POINTING = new WeakHashMap<>();
    /** Hostiles a nose has pointed at, until when (game time). Pruned as it is read. */
    private static final Map<UUID, Long> MARKED = new HashMap<>();
    /** What the noses found, for tests: "gameTime nose target unseen" (newest last). */
    public static final java.util.List<String> HISTORY = new java.util.ArrayList<>();

    private record Point(UUID target, long until, boolean scenting) {
    }

    private Noses() {
    }

    /** Whether this worker smells for trouble: a sniffer (with no other head seated on it), or a seated sniffer head. */
    public static boolean nose(Mob mob) {
        if (Secondees.seated(mob)) return Secondees.headType(mob) == EntityType.SNIFFER;
        return mob instanceof Sniffer;
    }

    /** Whether a nose has pointed at this creature and it still glows for it. */
    public static boolean marked(Entity e) {
        if (e == null) return false;
        Long until = MARKED.get(e.getUUID());
        if (until == null) return false;
        if (e.level().getGameTime() < until) return true;
        MARKED.remove(e.getUUID());
        return false;
    }

    /** Forgets a nose's point (a new card, a recall): a sniffer that was scenting stands easy. */
    public static void forget(Mob mob) {
        Point p = POINTING.remove(mob);
        if (p != null) standEasy(mob, p);
        LAST.remove(mob);
    }

    /**
     * One think of a nose: while it points it holds its point (true: it does nothing else this think); every
     * {@link #SNIFF_TICKS} it sniffs, and a find starts a point (true). False: nothing to point at.
     */
    public static boolean sniff(ServerLevel level, Mob mob, WorkerData d) {
        long now = level.getGameTime();
        Point p = POINTING.get(mob);
        if (p != null) {
            Entity t = level.getEntity(p.target);
            if (now < p.until && t instanceof LivingEntity target && target.isAlive()) {
                WorkerPaths.stop(mob);
                face(mob, target);
                return true;
            }
            POINTING.remove(mob);
            standEasy(mob, p);
        }
        Long last = LAST.get(mob);
        if (last != null && now >= last && now - last < SNIFF_TICKS) return false;
        LAST.put(mob, now);
        Mob target = SnifferNose.nearest(level, mob.getEyePosition(), REACH, m -> FriendOrFoe.mayTarget(d.employer, level, m));
        if (target == null) return false;
        boolean unseen = target.isInvisible() || !mob.hasLineOfSight(target);
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW_TICKS, 0, false, false));
        if (MARKED.size() > 256) MARKED.values().removeIf(until -> until <= now);
        MARKED.put(target.getUUID(), now + GLOW_TICKS);
        WorkerPaths.stop(mob);
        face(mob, target);
        boolean scenting = mob instanceof Sniffer s && !SnifferDig.digging(s);
        if (scenting) {
            // vanilla's own scenting: the nose up, its huff ("Hfff!")
            ((Sniffer) mob).transitionTo(Sniffer.State.SCENTING);
        } else {
            level.playSound(null, mob.getX(), mob.getEyeY(), mob.getZ(), SoundEvents.SNIFFER_SCENTING, SoundSource.NEUTRAL, 1, 0.9f);
        }
        POINTING.put(mob, new Point(target.getUUID(), now + POINT_TICKS, scenting));
        HISTORY.add(now + " " + mob.getUUID() + " " + target.getUUID() + " " + unseen);
        if (HISTORY.size() > 256) HISTORY.remove(0);
        NoseReports.reported(level, d.employer, target, unseen);
        return true;
    }

    /** The whole head at it: body, head and nose turned to face it, level. */
    static void face(Mob mob, Entity target) {
        double dx = target.getX() - mob.getX(), dz = target.getZ() - mob.getZ();
        if (dx * dx + dz * dz < 1e-4) return;
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
        mob.getLookControl().setLookAt(target, 30, 30);
    }

    private static void standEasy(Mob mob, Point p) {
        if (p.scenting && mob instanceof Sniffer s && !SnifferDig.digging(s)) s.transitionTo(Sniffer.State.IDLING);
    }
}
