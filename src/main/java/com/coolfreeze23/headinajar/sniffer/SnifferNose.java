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
 * The sniffer's nose for trouble: hostile creatures within a sphere, through walls, invisible ones included. It never
 * smells a player (whatever the server's turret rules say), a colleague (anyone's staff) or a host body (someone is in
 * it). Shared by the sniffer head at a Turret Pedestal, the sniffer on Security and the seconded sniffer head's post.
 * <p>
 * Cost: one entity search of the sphere's box per call; callers ration it (once a second at most).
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

    /** Every hostile within {@code r} of {@code at} that {@code also} allows, nearest first. */
    public static List<Mob> smell(ServerLevel level, Vec3 at, double r, Predicate<Mob> also) {
        return level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(r),
                        m -> trouble(m) && m.distanceToSqr(at) <= r * r && (also == null || also.test(m))).stream()
                .sorted(Comparator.comparingDouble(m -> m.distanceToSqr(at))).toList();
    }

    /** The nearest hostile within {@code r} of {@code at} that {@code also} allows, or null. */
    public static Mob nearest(ServerLevel level, Vec3 at, double r, Predicate<Mob> also) {
        List<Mob> all = smell(level, at, r, also);
        return all.isEmpty() ? null : all.get(0);
    }
}
