package com.coolfreeze23.headinajar.client.jars;

import com.coolfreeze23.headinajar.airship.Airship;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects loaded ghastlings once per client tick. Jarred heads can then look toward the nearest
 * visitor. The list stays empty when the optional entity is absent.
 */
public final class Visitors {
    private Visitors() {
    }

    private static final List<Entity> GHASTLINGS = new ArrayList<>();

    /** Gathers the ghastlings of {@code level} (null: forgets them). */
    static void gather(Level level) {
        GHASTLINGS.clear();
        if (level == null || Airship.happyGhastType().isEmpty()) return;
        if (level instanceof net.minecraft.client.multiplayer.ClientLevel client) {
            for (Entity e : client.entitiesForRendering()) {
                if (Airship.isGhastling(e)) GHASTLINGS.add(e);
            }
        }
    }

    /** The nearest living ghastling whose middle is within {@code radius} of a point, or null. */
    public static Entity nearest(Vec3 at, double radius) {
        Entity best = null;
        double bestD = radius * radius;
        for (Entity e : GHASTLINGS) {
            if (!e.isAlive()) continue;
            double d = e.position().add(0, e.getBbHeight() / 2, 0).distanceToSqr(at);
            if (d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }
}
