package com.coolfreeze23.headinajar.client.genes;

import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.genetics.HostileGenes;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

/** Handles Rampage effects and suppresses sneaking during a streak. */
public final class NightShiftClient {
    /** The local player's game time at which its Rampage streak ends (it cannot sneak until then). */
    private static long streakUntil = Long.MIN_VALUE;

    private NightShiftClient() {
    }

    /** Starts the no-sneak timer only for the player who triggered Rampage. */
    public static void fx(Fx fx) {
        Minecraft mc = Minecraft.getInstance();
        if (fx.kind() == HostileGenes.FX_RAMPAGE && mc.player != null && mc.level != null && fx.entityA() == mc.player.getId()) {
            streakUntil = mc.level.getGameTime() + (long) fx.arg();
        }
    }

    /** Rampage's cost: on a streak the sneak key does nothing. */
    public static void movement(MovementInputUpdateEvent event) {
        var level = event.getEntity().level();
        if (level.getGameTime() < streakUntil) event.getInput().shiftKeyDown = false;
        else if (streakUntil != Long.MIN_VALUE && level.getGameTime() > streakUntil + 200) streakUntil = Long.MIN_VALUE;
    }
}
