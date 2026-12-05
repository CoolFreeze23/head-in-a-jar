package com.coolfreeze23.headinajar.airship;

import net.minecraft.world.entity.Entity;

/**
 * 0.8.3: who wears which of the company ghast's looks (the client draws them; the rules are here so they are tested).
 */
public final class CompanyLooks {
    private CompanyLooks() {
    }

    /** The Hi-Vis Band: every grown happy ghast on staff ({@code colour}: its worker look's badge colour, -1 not staff). */
    public static boolean wearsBand(Entity e, int colour) {
        return colour >= 0 && Airship.isAdultHappyGhast(e);
    }

    /** The Cargo Net: a grown happy ghast on staff that is carrying something. */
    public static boolean slingsNet(Entity e, int colour, boolean carrying) {
        return carrying && wearsBand(e, colour);
    }
}
