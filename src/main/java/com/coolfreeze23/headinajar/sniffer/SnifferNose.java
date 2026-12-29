package com.coolfreeze23.headinajar.sniffer;

import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * Find hostile mobs within a sphere, including invisible targets and those behind walls.
 * Exclude workers and hosts regardless of employer. Players are outside the mob query.
 * The Turret Pedestal, Security and seconded heads share the same filter.
 */
public final class SnifferNose {
    /** How far the nose reaches, walls or no walls (blocks; a sphere, so a floor below counts). */
    public static final double REACH = 12;

    private SnifferNose() {
    }

    /** Whether the nose counts this creature as trouble. */
    public static boolean trouble(Mob m) {
        return m instanceof Enemy && m.isAlive() && !Workforce.isWorker(m) && !Hosts.isHost(m);
    }

    private static List<Mob> candidates(ServerLevel level, Vec3 at, double radius, Predicate<Mob> also) {
        double radiusSqr = radius * radius;
        return level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(radius),
                m -> trouble(m) && m.distanceToSqr(at) <= radiusSqr && (also == null || also.test(m)));
    }

    /** Every hostile within {@code r} of {@code at} that {@code also} allows, nearest first. */
    public static List<Mob> smell(ServerLevel level, Vec3 at, double r, Predicate<Mob> also) {
        return candidates(level, at, r, also).stream().sorted(Comparator.comparingDouble(m -> m.distanceToSqr(at))).toList();
    }

    /** The nearest hostile within {@code r} of {@code at} that {@code also} allows, or null. */
    public static Mob nearest(ServerLevel level, Vec3 at, double r, Predicate<Mob> also) {
        return candidates(level, at, r, also).stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(at))).orElse(null);
    }
}
