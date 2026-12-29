package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.module.Telekinesis;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Restores a jar's form if its host disappears, ends Telekinesis outside jar form and prevents suffocation
 * when a rider's eye clips into a wall.
 */
public final class FormGuards {
    /** Keys a whole body pressed that only mean something to a head in a jar (answered by the client). */
    public static final String BODY_JAR_KEY = "body.jar_key";

    static {
        Refusals.allowFromClient(BODY_JAR_KEY, Refusals.Cue.PLAIN);
    }

    private FormGuards() {
    }

    private static JarState state(Player player) {
        return player.getData(ModRegistry.JAR_STATE);
    }

    /** Check on the server even when the player's connection skips a tick during a teleport. */
    @SubscribeEvent
    public static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.hasData(ModRegistry.JAR_STATE)) return;
        JarState state = state(player);
        Form form = state.form();
        if ((form == Form.HOSTED || form == Form.PILOT) && !onHost(player)) FormActions.leaveHost(player);
        if (state.heldEntity() >= 0 && state.form() != Form.JAR) Telekinesis.release(player, state);
    }

    private static boolean onHost(ServerPlayer player) {
        var vehicle = player.getVehicle();
        return vehicle != null && vehicle.isAlive() && !vehicle.isRemoved() && Hosts.isHost(vehicle);
    }

    /** A rider's eyes can clip through a wall at the host's neck or a ceiling above a happy ghast. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void inWall(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !player.hasData(ModRegistry.JAR_STATE)) return;
        if (!event.getSource().is(DamageTypes.IN_WALL)) return;

        Form form = state(player).form();
        boolean mounted = (form == Form.HOSTED || form == Form.PILOT) && player.getVehicle() != null;
        boolean ridingGhast = form == Form.JAR && Airship.ghastUnder(player) != null;
        if (mounted || ridingGhast) event.setCanceled(true);
    }
}
