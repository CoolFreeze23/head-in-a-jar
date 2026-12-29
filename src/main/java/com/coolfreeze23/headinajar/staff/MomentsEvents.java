package com.coolfreeze23.headinajar.staff;

/**
 * Register the promotion, strike and grievance handlers in the order their holds should run.
 */
public final class MomentsEvents {
    private MomentsEvents() {
    }

    public static void register() {
        Promotion.register();
        RosterPromotion.register();
        // A striker with an open grievance goes to the picket line before facing the wall.
        Strikes.register();
        Grievances.register();
    }
}
