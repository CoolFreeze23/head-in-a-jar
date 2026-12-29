package com.coolfreeze23.headinajar.staff;

import com.coolfreeze23.headinajar.Config;

/**
 * Engaged begins at 75 morale and Content at 40. Below that, staff are Disengaged until two consecutive
 * dawns under 15 open a Grievance. Form 66-G stays open until morale recovers to 40.
 * Clients receive the ordinal in the {@code Band} byte. Keep the enum order stable.
 */
public enum Band {
    NONE, ENGAGED, CONTENT, DISENGAGED, GRIEVANCE, TROPHY;

    public static final int ENGAGED_AT = 75, CONTENT_AT = 40, DISENGAGED_AT = 15;

    public String key() {
        return "staff.headinajar.band." + name().toLowerCase(java.util.Locale.ROOT);
    }

    /** The band of a morale number; {@code lowDawns} counts dawns running under 15. */
    public static Band of(int morale, int lowDawns) {
        if (morale < 0) return TROPHY;
        if (morale >= ENGAGED_AT) return ENGAGED;
        if (morale >= CONTENT_AT) return CONTENT;
        if (morale < DISENGAGED_AT && lowDawns >= 2) return GRIEVANCE;
        return DISENGAGED;
    }

    public static Band of(StaffFile file) {
        if (file == null) return NONE;
        if (!file.staff()) return TROPHY;
        if (!Config.get(Config.MORALE, true)) return CONTENT;
        // 0.7.2: Form 66-G is open until morale is back to 40, whatever the number says meanwhile
        if (file.career != null && file.career.grievance) return GRIEVANCE;
        return of(file.morale, file.lowDawns);
    }

    public static Band byId(int id) {
        Band[] all = values();
        return id >= 0 && id < all.length ? all[id] : NONE;
    }

    /** Heads that sag in their jar. */
    public boolean low() {
        return this == DISENGAGED || this == GRIEVANCE;
    }
}
