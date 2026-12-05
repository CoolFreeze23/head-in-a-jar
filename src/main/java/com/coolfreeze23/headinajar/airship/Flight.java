package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What 0.8.3 counts and notices while players fly, every server tick for every player:
 * <ul>
 * <li>3.1, <b>Commuter</b>: blocks flown as a jar in the front seat of a happy ghast it drives (500);</li>
 * <li>3.21, the Jar Barge: a jar in a boat that a happy ghast's lead has lifted off the ground or the water stays in it
 * (nothing tips a passenger out of a lifted boat), told so once a lift; hidden <b>Cargo Class</b> (100 blocks);</li>
 * <li>3.18, Head in the Clouds: the first time the link takes the cloud row, a memo; <b>Head in the Clouds</b> (linked,
 * your body flying in the cloud band, your head at least 48 blocks below it and out of the clouds, the link above
 * 50%); hidden <b>Headless Aviator</b> (linked, a happy ghast ridden into the cloud band);</li>
 * <li>3.19, the Flight Deck: a Kite that comes to rest on a happy ghast is told how to park, and <b>Flight Deck</b> is
 * earned when it takes off from it again.</li>
 * </ul>
 * The distances are kept with the player's data that survives death. Nothing here moves anything.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Flight {
    public static final String COMMUTED = "headinajar_commuted", BARGED = "headinajar_barged";
    public static final int COMMUTER_BLOCKS = 500, CARGO_BLOCKS = 100;
    /** How far below the body (and out of the clouds) a head must be for Head in the Clouds. */
    public static final double HEAD_BELOW = 48;
    /** A step longer than this in one tick is a teleport, not flight, and is not counted. */
    private static final double MAX_STEP = 8;
    /** A Kite parked on a happy ghast (saved on the machine, so a landing before a restart still counts). */
    public static final String ON_DECK = "headinajar_on_deck";

    /** Where each counted player's ride was last tick. Not saved. */
    private static final Map<UUID, Vec3> LAST = new ConcurrentHashMap<>();
    /** Players whose boat is lifted on a ghast's lead right now (told once a lift). Not saved. */
    private static final Map<UUID, Boolean> LIFTED = new ConcurrentHashMap<>();

    private Flight() {
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.hasData(com.coolfreeze23.headinajar.registry.ModRegistry.JAR_STATE)) return;
        JarState state = FormActions.state(player);
        Form form = state.form();
        Entity ride = player.getVehicle();
        Vec3 now = ride == null ? null : ride.position();
        Vec3 before = now == null ? LAST.remove(player.getUUID()) : LAST.put(player.getUUID(), now);
        double step = before == null || now == null ? 0 : now.distanceTo(before);
        if (step > MAX_STEP) step = 0;

        // 3.1: the Rideshare's driver
        LivingEntity ghast = Airship.ghastUnder(player);
        if (form == Form.JAR && ghast != null && ghast.getControllingPassenger() == player && step > 0) {
            if (add(player, COMMUTED, step, COMMUTER_BLOCKS)) Advance.grant(player, "commuter");
        }

        // 3.21: the Jar Barge
        boolean lifted = form == Form.JAR && ride instanceof Boat boat && liftedByGhast(boat);
        if (lifted) {
            if (LIFTED.put(player.getUUID(), true) == null) {
                player.displayClientMessage(Component.translatable("message.headinajar.barge.lifted"), true);
            }
            if (step > 0 && add(player, BARGED, step, CARGO_BLOCKS)) Advance.grant(player, "cargo_class");
        } else {
            LIFTED.remove(player.getUUID());
        }

        if (player.tickCount % 10 == 0) clouds(player, state, ghast);
        if (form == Form.PILOT && ride instanceof MechaEntity mecha && mecha.frame() == MechaFrame.KITE) deck(player, mecha);
    }

    @SubscribeEvent
    static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST.remove(event.getEntity().getUUID());
        LIFTED.remove(event.getEntity().getUUID());
    }

    /**
     * Adds to a distance kept with the player's lasting data; true the one time it reaches {@code goal} (the count stops
     * there).
     */
    static boolean add(Player player, String key, double step, int goal) {
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        double had = kept.getDouble(key);
        if (had >= goal) return false;
        double now = Math.min(goal, had + step);
        kept.putDouble(key, now);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        return now >= goal;
    }

    /**
     * A jar in a boat on a happy ghast's lead is cargo: the boat has no driver ({@code mixin/BargeMixin}), so the lead
     * lifts it. Both sides, from synced state.
     */
    public static boolean cargo(Boat boat) {
        return boat.getFirstPassenger() instanceof Player p && p.hasData(com.coolfreeze23.headinajar.registry.ModRegistry.JAR_STATE)
                && FormActions.state(p).form() == Form.JAR && boat.getLeashHolder() != null && Airship.isHappyGhast(boat.getLeashHolder());
    }

    /** A boat held on a happy ghast's lead, off the ground and out of the water. */
    public static boolean liftedByGhast(Boat boat) {
        return boat.getLeashHolder() != null && Airship.isHappyGhast(boat.getLeashHolder()) && !boat.onGround() && !boat.isInWater();
    }

    // --- 3.18 Head in the Clouds ------------------------------------------------------------------------------------

    private static void clouds(ServerPlayer player, JarState state, LivingEntity ghast) {
        Form form = state.form();
        if (!form.isDecapitated() || !Airship.inCloudBand(player)) return;
        boolean flying = Airship.flying(player);
        boolean linkedUp = form == Form.LINKED && !state.carryingHead() || form == Form.JAR && !state.collar().isEmpty();
        if (flying && linkedUp) {
            Memos.send(player, Memos.Memo.CLOUD_COVER);
        }
        if (form != Form.LINKED) return;
        if (ghast != null) Advance.grant(player, "headless_aviator");
        if (!flying || state.carryingHead() || state.quality() <= 50) return;
        HeadRegistry.Head head = HeadRegistry.get(player).head(player.getUUID());
        if (head == null || head.where() == HeadRegistry.Where.PLAYER || head.where() == HeadRegistry.Where.CARRIED) return;
        if (!head.spot().dimension().equals(player.level().dimension())) return;
        double y = head.spot().pos().y;
        if (y <= player.getY() - HEAD_BELOW && y + 1 < Airship.CLOUD_BOTTOM) Advance.grant(player, "head_in_the_clouds");
    }

    // --- 3.19 the Flight Deck ---------------------------------------------------------------------------------------

    /** The happy ghast this machine stands on (its feet on the ghast's top face, over it), or null. */
    public static LivingEntity deckUnder(Entity machine) {
        AABB feet = machine.getBoundingBox();
        AABB probe = new AABB(feet.minX, feet.minY - 0.25, feet.minZ, feet.maxX, feet.minY + 0.05, feet.maxZ);
        for (LivingEntity e : machine.level().getEntitiesOfClass(LivingEntity.class, probe.inflate(0.1), Airship::isAdultHappyGhast)) {
            if (e != machine && Math.abs(e.getBoundingBox().maxY - feet.minY) < 0.25) return e;
        }
        return null;
    }

    private static void deck(ServerPlayer pilot, MechaEntity kite) {
        CompoundTag data = kite.getPersistentData();
        boolean parked = data.getBoolean(ON_DECK);
        LivingEntity deck = kite.onGround() ? deckUnder(kite) : null;
        if (deck != null && !parked) {
            data.putBoolean(ON_DECK, true);
            pilot.displayClientMessage(Component.translatable("message.headinajar.flight_deck.landed"), true);
        } else if (parked && deck == null && !kite.onGround() && kite.level().getEntitiesOfClass(LivingEntity.class,
                kite.getBoundingBox().expandTowards(0, -1.5, 0), Airship::isAdultHappyGhast).isEmpty()) {
            data.remove(ON_DECK);
            Advance.grant(pilot, "flight_deck");
        } else if (parked && deck == null && kite.onGround()) {
            // it rolled off onto the ground instead: that is not a take-off
            data.remove(ON_DECK);
        }
    }
}
