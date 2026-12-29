package com.coolfreeze23.headinajar.airship;

import net.minecraft.world.entity.Entity;

/** Shared rules for choosing a company ghast's appearance. */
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
