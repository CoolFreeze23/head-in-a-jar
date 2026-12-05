package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffShake;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.QuirkState;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerPaths;
import com.coolfreeze23.headinajar.staff.work.Workforce;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.UUID;

/**
 * 0.8.3, 3.2 Air Freight: the happy ghast on staff (Logistics, title Air Freight, paid one snowball) and the snow golem's
 * jobs that make the snowballs. The ghast's rules are quirks on its staff row, so a game without the happy ghast never
 * meets them; the snow golem's work with or without the supplier.
 * <ul>
 * <li>{@code stood_on}: it stops while a player stands on it (vanilla's own test for "someone is on top", the box over
 * its back): "Please do not stand on colleagues." It is not a failed trip; it carries on when they get off.</li>
 * <li>{@code rain_break}: on the job, when rain or snow starts falling on it, it stops for a minute to stand in it,
 * once a spell of weather.</li>
 * <li>{@code never_strikes}: it never walks out and never counts for the strike test (it still files Form 66-G).</li>
 * <li>{@code slow_whistle}: on a detail it follows the Whistle at {@link #WHISTLE} of the pace.</li>
 * <li>Staff may give lifts, but may not be steered: a player cannot board a working happy ghast (vanilla gives the
 * first player passenger of a harnessed ghast the controls). A ghast someone is riding cannot be hired.</li>
 * <li>Payday: a happy ghast paid at dawn has its snowball thrown to it ({@link Fx#WAGE_THROW}), by a lanyarded snow
 * golem of the same site within {@link #THROWER} if there is one, else from the Pay Drawer.</li>
 * <li>Airmail: its employer's advancement at {@link #AIRMAIL} finished trips.</li>
 * <li>The snow golem on a Farming card drops {@link #GOLEM_SNOWBALLS} snowballs into its clock's Pay Drawer at dawn,
 * before anyone is paid from it.</li>
 * </ul>
 */
public final class AirFreight {
    /** The rain break: a minute. */
    public static final int RAIN_BREAK = 1200;
    /** The Whistle's pace for a slow follower. */
    public static final double WHISTLE = 0.4;
    /** Trips for Airmail. */
    public static final int AIRMAIL = 50;
    /** How far a snow golem throws a ghast its wage (and must be of the same site). */
    public static final double THROWER = 16;
    /** Snowballs a snow golem on a Farming card makes at dawn. */
    public static final int GOLEM_SNOWBALLS = 8;
    /** The snowball's flight on the client (ticks), sent as the memo's number. */
    public static final int THROW_TICKS = 15;

    private AirFreight() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.register(AirFreight.class);
    }

    private static boolean quirk(Mob mob, String id) {
        WorkTable.Spec spec = WorkTable.of(mob);
        return spec != null && spec.quirk(id);
    }

    // --- stood on -------------------------------------------------------------------------------------------------------

    /**
     * Whether a player stands on it: vanilla's own box over the happy ghast's back (a block out on each side, half its
     * height up), any player not a spectator whose root vehicle is not this creature.
     */
    public static boolean stoodOn(Mob mob) {
        AABB bb = mob.getBoundingBox();
        AABB top = new AABB(bb.minX - 1, bb.maxY - 1.0E-5F, bb.minZ - 1, bb.maxX + 1, bb.maxY + bb.getYsize() / 2, bb.maxZ + 1);
        for (Player p : mob.level().players()) {
            if (p.isSpectator()) continue;
            Entity root = p.getRootVehicle();
            if (root != mob && top.contains(root.position())) return true;
        }
        return false;
    }

    /**
     * Each tick of a worker, before it moves: one with {@code stood_on} that a player stands on holds still (it says so
     * once in a while). True: it holds this tick.
     */
    public static boolean holdsStill(Mob mob, WorkerData d) {
        if (d.state != WorkerData.State.ON_JOB && d.state != WorkerData.State.TO_CLOCK || !quirk(mob, "stood_on")) return false;
        if ((mob.tickCount & 3) != 0 && !STOOD.containsKey(mob)) return false;
        if (!stoodOn(mob)) {
            STOOD.remove(mob);
            return false;
        }
        STOOD.put(mob, Boolean.TRUE);
        WorkerPaths.stop(mob);
        mob.setDeltaMovement(Vec3.ZERO);
        Workforce.say(mob, "stood_on");
        // a stop it was walking to is not a failed try because someone stood on it
        d.lastPath = mob.level().getGameTime();
        d.pathFails = 0;
        return true;
    }

    private static final java.util.Map<Mob, Boolean> STOOD = new java.util.WeakHashMap<>();

    // --- the rain break --------------------------------------------------------------------------------------------------

    /**
     * The rain break ({@code rain_break}), at a think: when weather starts falling on it, it holds for {@link #RAIN_BREAK}
     * ("It is standing in the rain. This is its break."), once a spell. Returns the hold's line, or null.
     */
    public static String rainBreak(Mob mob, WorkerData d, QuirkState q, ServerLevel level, long now) {
        boolean wet = q.weatherOverride != null ? q.weatherOverride : Airship.weatherAt(level, mob.blockPosition().above((int) Math.ceil(mob.getBbHeight())));
        if (!wet) {
            q.rainHad = false;
            q.rainUntil = 0;
            return null;
        }
        if (q.rainUntil > now) {
            WorkerPaths.stop(mob);
            return "rain_break";
        }
        if (q.rainHad || d.state != WorkerData.State.ON_JOB) return null;
        q.rainHad = true;
        q.rainUntil = now + RAIN_BREAK;
        WorkerPaths.stop(mob);
        Workforce.say(mob, "rain_break");
        return "rain_break";
    }

    // --- strikes and the whistle ---------------------------------------------------------------------------------------

    /** Never walks out ({@code never_strikes}). */
    public static boolean neverStrikes(Mob mob) {
        return quirk(mob, "never_strikes");
    }

    /** The Whistle's pace for this follower: {@link #WHISTLE} for a slow one ({@code slow_whistle}), else 1. */
    public static double whistlePace(Mob mob) {
        return quirk(mob, "slow_whistle") ? WHISTLE : 1;
    }

    // --- hiring and riding ------------------------------------------------------------------------------------------------

    /** The Lanyard's refusal for a happy ghast someone is riding, or null. */
    public static String hireRefusal(Mob mob) {
        return Airship.isHappyGhast(mob) && mob.isVehicle() ? "lanyard.ridden" : null;
    }

    /** A player cannot board a working happy ghast: "Staff may give lifts. Staff may not be steered." */
    @SubscribeEvent
    public static void mount(EntityMountEvent event) {
        if (!event.isMounting() || !(event.getEntityMounting() instanceof Player p) || !(event.getEntityBeingMounted() instanceof Mob mob)) return;
        if (!Airship.isHappyGhast(mob) || !Workforce.isWorker(mob)) return;
        event.setCanceled(true);
        if (p instanceof ServerPlayer sp) Refusals.deny(sp, StaffShake.at(mob), "freight.no_steering");
    }

    // --- payday ----------------------------------------------------------------------------------------------------------

    /**
     * A happy ghast has just been paid its snowball at its clock's dawn: the throw, from a lanyarded snow golem of the same
     * site within {@link #THROWER} if there is one (it swings), else up out of the Pay Drawer. Nothing for anyone else.
     */
    public static void paid(TimeClockBlockEntity c, Mob mob, ServerLevel level) {
        if (!Airship.isAdultHappyGhast(mob)) return;
        Mob golem = thrower(c, mob, level);
        Vec3 from = golem != null ? golem.position().add(0, golem.getBbHeight() * 0.7, 0) : Vec3.atCenterOf(c.getBlockPos()).add(0, 0.6, 0);
        Vec3 look = Vec3.directionFromRotation(0, mob.getYRot());
        Vec3 face = mob.position().add(0, mob.getBbHeight() * 0.5, 0).add(look.scale(mob.getBbWidth() * 0.5));
        if (golem != null) golem.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        // the throw's sound is the client's, with the arc it draws from the effect
        Fx.send(level, Fx.of(Fx.WAGE_THROW, from, face, golem == null ? -1 : golem.getId(), mob.getId(), THROW_TICKS));
    }

    /** The lanyarded snow golem of this clock nearest the ghast within {@link #THROWER}, or null. */
    static Mob thrower(TimeClockBlockEntity c, Mob ghast, ServerLevel level) {
        Mob best = null;
        double bestD = THROWER * THROWER;
        for (UUID id : c.roster()) {
            if (!(level.getEntity(id) instanceof Mob m) || m.getType() != EntityType.SNOW_GOLEM || !m.isAlive()) continue;
            WorkerData d = Workforce.data(m);
            if (d == null || d.state == WorkerData.State.NOTICE || d.clock == null || !d.clock.equals(c.site())) continue;
            double dist = m.distanceToSqr(ghast);
            if (dist <= bestD) {
                bestD = dist;
                best = m;
            }
        }
        return best;
    }

    // --- the snow golem on a Farming card --------------------------------------------------------------------------------

    /**
     * At its clock's dawn, before the wages: each lanyarded snow golem of the clock on a Farming card (its own card, or
     * the rack posting it would take) drops {@link #GOLEM_SNOWBALLS} snowballs into the Pay Drawer, as many as there is
     * room for. Returns how many went in.
     */
    public static int golemsDawn(TimeClockBlockEntity c, ServerLevel level) {
        int in = 0;
        for (UUID id : java.util.List.copyOf(c.roster())) {
            if (!(level.getEntity(id) instanceof Mob mob) || mob.getType() != EntityType.SNOW_GOLEM || !mob.isAlive()) continue;
            WorkerData d = Workforce.data(mob);
            StaffFile f = Staff.of(mob);
            if (d == null || f == null || !f.staff() || d.state == WorkerData.State.NOTICE) continue;
            if (d.clock == null || !d.clock.equals(c.site()) || !farming(mob, d, c)) continue;
            ItemStack left = ItemHandlerHelper.insertItemStacked(c.drawer(), new ItemStack(Items.SNOWBALL, GOLEM_SNOWBALLS), false);
            int n = GOLEM_SNOWBALLS - left.getCount();
            if (n <= 0) continue;
            in += n;
            c.setChanged();
            level.sendParticles(ParticleTypes.SNOWFLAKE, mob.getX(), mob.getY() + mob.getBbHeight(), mob.getZ(), 8, 0.3, 0.3, 0.3, 0.01);
            Workforce.say(mob, "golem_snowballs", n);
        }
        return in;
    }

    /** Whether a snow golem is on a Farming card: its own, or the rack posting it would take. */
    static boolean farming(Mob mob, WorkerData d, TimeClockBlockEntity c) {
        Order.Card own = Order.card(d.card);
        if (own != null) return com.coolfreeze23.headinajar.staff.work.WorkTable.FARMING.equals(own.order().job());
        int slot = d.rackSlot >= 0 ? d.rackSlot : Shifts.pick(mob, c);
        if (slot < 0) return false;
        Order.Card card = Order.card(c.rack().getStackInSlot(slot));
        return card != null && com.coolfreeze23.headinajar.staff.work.WorkTable.FARMING.equals(card.order().job());
    }

    // --- Airmail -----------------------------------------------------------------------------------------------------------

    /** One more finished trip on a happy ghast's file: at {@link #AIRMAIL}, Airmail for its employer. */
    public static void tripDone(Mob mob, StaffFile f) {
        if (f == null || f.tasks < AIRMAIL || !Airship.isHappyGhast(mob) || !(mob.level() instanceof ServerLevel level)) return;
        WorkerData d = Workforce.data(mob);
        if (d == null) return;
        Advance.grant(level.getServer().getPlayerList().getPlayer(d.employer), "airmail");
    }

    /** The first happy ghast a player hires: the memo. */
    public static void hired(ServerPlayer player, Mob mob) {
        if (Airship.isHappyGhast(mob)) com.coolfreeze23.headinajar.clarity.Memos.send(player, com.coolfreeze23.headinajar.clarity.Memos.Memo.AIR_FREIGHT);
    }

    /**
     * A living worker's title's key ({@code title.headinajar.staff.<ns>.<path>}: Air Freight for a happy ghast); shown
     * only where the reader's language has it, so a species with none shows nothing.
     */
    public static String livingTitle(EntityType<?> type) {
        return "title.headinajar.staff." + com.coolfreeze23.headinajar.block.HeadSpeak.path(type);
    }
}
