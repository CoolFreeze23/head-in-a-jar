package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.staff.StaffShake;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.Strikes;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.work.Picket;
import com.coolfreeze23.headinajar.staff.work.SiteIndex;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 4.5, the Scab (0.8.4). During a strike, unhired copper golems keep sorting. One that comes within {@link #REACH} of
 * the picket ring's outer slots is a scab while it stays:
 * <ul>
 * <li>{@code Fx.SCAB} in and out (the client ducks its head); it hurries (a transient +30% on its speed, off when it
 * leaves or after {@link #HURRY_TICKS}); each striker it passes within {@link #PUFF} gets an angry puff;</li>
 * <li>the standing strikers turn to glare at it ({@link #glare}), and the chant becomes "Scab! Scab!" in their own
 * noises ({@link #chant});</li>
 * <li>the strike names it (saved on the strike): the first time, Crossing the Line and DOLORES's line to the employer;</li>
 * <li>the Union Rep's demands gain "And the golem joins the union or the golem goes." and the Roster a line for each
 * golem still working on site ({@link #demand}, {@link #rosterLines}); a cake while one works is eaten and the strike
 * goes on ({@link #cakeRefused});</li>
 * <li>settled by hiring it (the Lanyard is let through the picket line for a copper golem on a striking site: it joins
 * the ring as a member, its sign FAIR WAX) or by taking it off site; waxing it settles nothing.</li>
 * </ul>
 * Hired golems strike as anyone does (their signs are the client's: RUST-PROOFING NOW, ONE NUGGET IS NOT A WAGE), and
 * chant "Tink! Tink!" ({@link #chantLine}). Without the supplier there are no golems: strikes are as in 0.7.2.
 */
public final class Scab {
    /** Blocks past the ring's widest slots in which a golem is a scab; how near a striker it passes for the puff. */
    public static final double REACH = 6, PUFF = 3;
    /** The look round for scabs (ticks); how long a scab hurries; how much faster. */
    public static final int LOOK_TICKS = 10, HURRY_TICKS = 200;
    public static final double HURRY = 0.3;
    /** How far a striker glares (it glares at the nearest scab within this). */
    public static final double GLARE = 16;
    static final ResourceLocation HURRY_ID = HeadInAJar.id("scab_hurry");
    /** The chant line a striking copper golem floats ("Tink! Tink!"), after the 0.7.2 lines 0-4. */
    public static final int GOLEM_CHANT = 5;

    /** Per clock: the scabs inside its reach now, and the game time each came in (not saved: a reload looks again). */
    private static final Map<TimeClockBlockEntity, Map<Mob, Long>> INSIDE = new WeakHashMap<>();
    /** Per scab: the strikers it has been puffed at on this pass. */
    private static final Map<Mob, Set<UUID>> PUFFED = new WeakHashMap<>();
    /** Strikers glaring at a scab last tick (they face the clock again the moment it has gone). */
    private static final Set<Mob> GLARING = java.util.Collections.newSetFromMap(new WeakHashMap<>());

    /** Tests: what happened, oldest first ("<clock> in|out|named|cake|settled <golem>"). */
    public static final List<String> HISTORY = new ArrayList<>();

    private Scab() {
    }

    private static void note(TimeClockBlockEntity c, String what) {
        HISTORY.add(c.getBlockPos().toShortString() + " " + what);
        if (HISTORY.size() > 256) HISTORY.remove(0);
    }

    /** One line in {@code Union.register}. */
    static void register() {
        NeoForge.EVENT_BUS.addListener(Scab::wax);
    }

    // --- who is a scab ------------------------------------------------------------------------------------------------

    /** The ring's reach: its widest slots plus {@link #REACH}. */
    static double reach() {
        return Picket.RADII[Picket.RADII.length - 1] + REACH;
    }

    /** Unhired copper golems, alive, in the site's box. */
    static List<Mob> golems(ServerLevel level, TimeClockBlockEntity c, AABB box) {
        if (!Copper.present()) return List.of();
        return level.getEntities(EntityTypeTest.forClass(Mob.class), box,
                m -> m.isAlive() && Copper.isGolem(m) && !Workforce.isWorker(m) && Workforce.inBox(c.getBlockPos(), m.blockPosition()));
    }

    /** The scabs a striking clock's ring sees now: unhired golems within the ring's reach of the clock (4 up or down). */
    public static List<Mob> scabs(ServerLevel level, TimeClockBlockEntity c) {
        Vec3 at = Vec3.atCenterOf(c.getBlockPos());
        double r = reach();
        List<Mob> out = new ArrayList<>();
        for (Mob m : golems(level, c, new AABB(at, at).inflate(r, 4, r))) {
            double dx = m.getX() - at.x, dz = m.getZ() - at.z;
            if (dx * dx + dz * dz <= r * r) out.add(m);
        }
        return out;
    }

    /** Unhired golems working anywhere on a striking site (holding a stack, or moved items lately). */
    public static List<Mob> working(ServerLevel level, TimeClockBlockEntity c) {
        List<Mob> out = new ArrayList<>();
        for (Mob m : golems(level, c, c.box())) if (Automation.working(level, m)) out.add(m);
        return out;
    }

    // --- each tick of a clock -----------------------------------------------------------------------------------------

    /**
     * One call at the top of {@code Strikes.tick}: while the strike runs, the look round every {@link #LOOK_TICKS} (in,
     * out, named), the hurry's end and the puffs; when it has ended, everyone inside is let go.
     */
    public static void tick(TimeClockBlockEntity c, ServerLevel level, long now) {
        Map<Mob, Long> inside = INSIDE.get(c);
        if (!c.strike.active()) {
            if (inside != null) {
                for (Mob m : inside.keySet()) out(level, m);
                INSIDE.remove(c);
            }
            return;
        }
        if (!Copper.present()) return;
        if (Math.floorMod(now + c.getBlockPos().asLong(), (long) LOOK_TICKS) == 0) {
            List<Mob> seen = scabs(level, c);
            if (inside == null && !seen.isEmpty()) {
                inside = new HashMap<>();
                INSIDE.put(c, inside);
            }
            if (inside != null) {
                for (Mob m : seen) {
                    if (inside.containsKey(m)) continue;
                    inside.put(m, now);
                    in(level, c, m);
                }
                for (Mob m : new ArrayList<>(inside.keySet())) {
                    if (seen.contains(m)) continue;
                    inside.remove(m);
                    out(level, m);
                    note(c, "out " + m.getUUID());
                }
                for (Map.Entry<Mob, Long> e : inside.entrySet()) {
                    if (now - e.getValue() >= HURRY_TICKS) hurry(e.getKey(), false);
                    puffs(level, c, e.getKey());
                }
            }
        }
    }

    /** It came within reach: the effect, the hurry, and the strike names it (the first golem of a strike is news). */
    static void in(ServerLevel level, TimeClockBlockEntity c, Mob golem) {
        Fx.send(level, Fx.of(Fx.SCAB, golem.position(), null, golem.getId(), -1, 1));
        hurry(golem, true);
        PUFFED.remove(golem);
        note(c, "in " + golem.getUUID());
        if (!c.strike.scabs().add(golem.getUUID())) return;
        c.setChanged();
        note(c, "named " + golem.getUUID());
        if (c.strike.scabs().size() > 1) return;
        ServerPlayer employer = c.owner() == null ? null : level.getServer().getPlayerList().getPlayer(c.owner());
        if (employer != null) {
            employer.sendSystemMessage(Lines.of("chat.headinajar.scab_noticed"));
            Advance.grant(employer, "crossing_the_line");
        }
    }

    /** It left (or was hired, or the strike ended): the effect off and its own pace back. */
    static void out(ServerLevel level, Mob golem) {
        Fx.send(level, Fx.of(Fx.SCAB, golem.position(), null, golem.getId(), -1, 0));
        hurry(golem, false);
        PUFFED.remove(golem);
    }

    /** The scab's hurry: a transient modifier on its movement speed, never saved. */
    static void hurry(Mob golem, boolean on) {
        AttributeInstance speed = golem.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (on) speed.addOrUpdateTransientModifier(new AttributeModifier(HURRY_ID, HURRY, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        else speed.removeModifier(HURRY_ID);
    }

    /** Tests: whether a golem is hurrying past a picket line. */
    public static boolean hurrying(Mob golem) {
        AttributeInstance speed = golem.getAttribute(Attributes.MOVEMENT_SPEED);
        return speed != null && speed.getModifier(HURRY_ID) != null;
    }

    /** An angry puff over each standing striker it passes within {@link #PUFF}, once a pass. */
    static void puffs(ServerLevel level, TimeClockBlockEntity c, Mob golem) {
        Set<UUID> done = PUFFED.computeIfAbsent(golem, k -> new HashSet<>());
        for (UUID id : c.strike.ring()) {
            if (done.contains(id) || !(level.getEntity(id) instanceof Mob striker) || !Strikes.standing(striker)) continue;
            if (striker.distanceToSqr(golem) > PUFF * PUFF) continue;
            done.add(id);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, striker.getX(), striker.getY() + striker.getBbHeight() + 0.3, striker.getZ(), 1, 0.15, 0.1, 0.15, 0);
        }
    }

    /** Tests: the scabs a clock's ring sees now (as last looked). */
    public static Set<Mob> inside(TimeClockBlockEntity c) {
        Map<Mob, Long> m = INSIDE.get(c);
        return m == null ? Set.of() : Set.copyOf(m.keySet());
    }

    // --- the ring -----------------------------------------------------------------------------------------------------

    /**
     * One call in {@code Strikes.hold} for a standing striker: it turns to glare at the nearest scab within
     * {@link #GLARE}. Returns whether it is glaring (else it faces the clock: at once when a scab has just gone).
     */
    public static boolean glare(Mob striker, TimeClockBlockEntity c) {
        Map<Mob, Long> inside = INSIDE.get(c);
        Mob best = null;
        if (inside != null) {
            double bestD = GLARE * GLARE;
            for (Mob m : inside.keySet()) {
                double d = m.distanceToSqr(striker);
                if (m.isAlive() && d < bestD) {
                    best = m;
                    bestD = d;
                }
            }
        }
        if (best == null) {
            if (GLARING.remove(striker)) Picket.face(striker, c);
            return false;
        }
        GLARING.add(striker);
        float yaw = (float) (Mth.atan2(best.getZ() - striker.getZ(), best.getX() - striker.getX()) * Mth.RAD_TO_DEG) - 90;
        striker.setYRot(yaw);
        striker.setYBodyRot(yaw);
        striker.setYHeadRot(yaw);
        return true;
    }

    /** One call in {@code Strikes.chanted}: with a scab in reach, the line is "Scab! Scab!" in the chanter's noise (else null). */
    public static Component chant(TimeClockBlockEntity c, Mob who) {
        Map<Mob, Long> inside = INSIDE.get(c);
        if (inside == null || inside.isEmpty()) return null;
        Component noise = Component.translatable(StaffTable.noise(Secondees.payType(who)));
        return Lines.of("staff.headinajar.say.scab", noise);
    }

    /** One call in {@code Strikes.chantLine}: a striking copper golem's line, "Tink! Tink!", one round in two (else -1). */
    public static int chantLine(Mob mob, int roll) {
        return Copper.isGolemType(Secondees.payType(mob)) && roll < 2 ? GOLEM_CHANT : -1;
    }

    /** A copper golem's chant voice, where it has no ambient sound of its own: a copper tink (else null). */
    public static net.minecraft.sounds.SoundEvent voice(Mob mob) {
        return Copper.isGolemType(Secondees.payType(mob)) ? net.minecraft.sounds.SoundEvents.COPPER_HIT : null;
    }

    // --- the Rep ------------------------------------------------------------------------------------------------------

    /** One call in {@code Strikes.interact}, after the demands: with a golem working on site, the Rep demands it too. */
    public static void demand(TimeClockBlockEntity c, Mob rep) {
        if (!(rep.level() instanceof ServerLevel level) || working(level, c).isEmpty()) return;
        Workforce.sayNow(rep, Lines.of("staff.headinajar.say.scab_demand"));
        note(c, "demand");
    }

    /** One call in {@code Strikes.roster}: a line for each golem working on site. */
    public static List<Component> rosterLines(TimeClockBlockEntity c) {
        if (!(c.getLevel() instanceof ServerLevel level)) return List.of();
        List<Component> out = new ArrayList<>();
        for (Mob m : working(level, c)) out.add(Lines.of("gui.headinajar.time_clock.scab", m.getDisplayName()));
        return out;
    }

    /**
     * One call in {@code Strikes.cake}, after the Rep has eaten it: with an unhired golem still working on site, the terms
     * are not agreed and the strike goes on. Returns whether it was refused.
     */
    public static boolean cakeRefused(ServerPlayer player, TimeClockBlockEntity c, Mob rep) {
        if (!(c.getLevel() instanceof ServerLevel level) || working(level, c).isEmpty()) return false;
        Refusals.deny(player, StaffShake.at(rep), "strike.golem_working");
        note(c, "cake");
        return true;
    }

    /** One call in {@code Strikes.cake}, as the strike ends by agreement: a golem that joined makes it a closed shop. */
    public static void settled(ServerPlayer player, TimeClockBlockEntity c) {
        if (c.strike.joined().isEmpty()) return;
        player.sendSystemMessage(Lines.of("chat.headinajar.closed_shop"));
        Advance.grant(player, "closed_shop");
        note(c, "settled");
    }

    // --- hiring through the picket line -------------------------------------------------------------------------------

    /** One call in {@code Workforce.refusal}: a copper golem on a striking site may be hired (the union demands it). */
    public static boolean mayCross(Mob mob) {
        return Copper.isGolem(mob);
    }

    /** One call in {@code TimeClockBlockEntity.join} (through {@code Strikes.joinPicket}): a copper golem joins a striking clock. */
    public static boolean joins(TimeClockBlockEntity c, Mob mob) {
        return c.strike.active() && Copper.isGolem(mob);
    }

    // --- wax ----------------------------------------------------------------------------------------------------------

    /** Honeycomb on an unhired golem on a striking site: it is waxed (vanilla's business), and it settles nothing. */
    static void wax(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof Mob golem)) return;
        if (!player.getItemInHand(event.getHand()).is(Items.HONEYCOMB) || !Copper.isGolem(golem) || Workforce.isWorker(golem)) return;
        if (!(golem.level() instanceof ServerLevel level)) return;
        for (SiteIndex.Site s : SiteIndex.get(level).all()) {
            BlockPos p = s.pos();
            if (!Workforce.inBox(p, golem.blockPosition()) || !level.isLoaded(p)) continue;
            if (level.getBlockEntity(p) instanceof TimeClockBlockEntity c && c.strike.active()) {
                player.displayClientMessage(Lines.of("message.headinajar.scab.wax"), true);
                return;
            }
        }
    }
}
