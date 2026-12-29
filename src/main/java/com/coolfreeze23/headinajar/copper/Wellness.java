package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.SiteState;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.work.Picket;
import com.coolfreeze23.headinajar.staff.work.SiteIndex;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 4.8, the Wellness Programme (0.8.4). The Clipboard, bound to a site, marks a lightning rod inside it (any of them) as
 * a Wellness Point ({@link #mark}; up to {@link #MAX_POINTS} a site, kept per level as {@code headinajar_wellness}; a
 * broken rod's mark goes). In a thunderstorm at the rod, the site's staff copper golems that are Exposed or worse stop
 * work, walk to a cell within {@link #RING} of the rod and stand there facing it, very still ({@link #hold}, the first of
 * the worker holds but the strike's, which it lets be), for one storm or at most {@value #SESSION_TICKS} ticks:
 * <ul>
 * <li>{@code Fx.WELLNESS} 1 when one is standing, 0 when it is let go;</li>
 * <li>a golem with a Grievance refuses ("I am not standing in the rain for this company.", {@code Fx.WELLNESS} 2) and
 * sits it out where its Grievance has it;</li>
 * <li>one under half health is not sent ("Not well enough for wellness."); one the bolt has left under half stays
 * for its paperwork all the same.</li>
 * </ul>
 * When the rod is struck, vanilla's bolt does the rest (everything in +-3 and 6 up is struck; a struck golem goes back a
 * stage, 26.2 {@code CopperGolem.thunderHit}). The mod writes the paperwork for each staff golem that went back a stage
 * by a Wellness Point ({@link #struck}): {@code Fx.WELLNESS_STRUCK}, the line to its employer and over it, a line in its
 * file, Act of God; another employer's golem gets "Your staff were near someone else's wellness programme."; a golem
 * that dies of it leaves for "Incident 0031: wellness." ({@link #reason}). Without the supplier a rod is just a rod.
 */
public final class Wellness {
    /**
     * Points a site; how far from the rod a golem stands (blocks, on the level); how long it stands at most (ticks: a
     * storm's first bolt on a rod comes a minute or two in, so a session waits for it); how long it stays once the rod
     * is struck (the flash and the paperwork), then it goes back to work for the rest of the storm.
     */
    public static final int MAX_POINTS = 4, RING = 2, SESSION_TICKS = 6000, AFTER_BOLT_TICKS = 60;
    /** A golem that has not reached its cell in this long stands where it is. */
    public static final int WALK_TICKS = 600;
    /** How near a bolt lands to a Wellness Point's rod to be its programme (vanilla's bolt lands one over the rod). */
    public static final double BOLT_REACH = 2.5;
    /** A golem that dies this soon after a wellness bolt died of wellness. */
    public static final int INCIDENT_TICKS = 200;
    public static final String INCIDENT = "staff.headinajar.reason.wellness";

    /** Tests: rods (by position) where it is storming whatever the weather says. */
    public static final Set<Long> TEST_STORM = java.util.Collections.synchronizedSet(new HashSet<>());
    /** Tests: what happened, oldest first ("<golem> stand|refused|unwell|released|younger|elsewhere"). */
    public static final List<String> HISTORY = new ArrayList<>();

    private Wellness() {
    }

    private static void note(Entity golem, String what) {
        HISTORY.add(golem.getUUID() + " " + what);
        if (HISTORY.size() > 256) HISTORY.remove(0);
    }

    /** One line in {@code Union.register}: the hold goes first (it lets a striker and a Grievance through to theirs). */
    static void register() {
        SiteState.HOLDS.add(0, Wellness::hold);
        NeoForge.EVENT_BUS.addListener(Wellness::struckEvent);
        NeoForge.EVENT_BUS.addListener(Wellness::levelTick);
    }

    // --- the store ----------------------------------------------------------------------------------------------------

    public static final class Data extends SavedData {
        private static final String NAME = "headinajar_wellness";
        /** Clock (as a long) -> its Wellness Points' rods. */
        final Map<Long, List<BlockPos>> sites = new HashMap<>();

        public void clearSite(BlockPos pos) {
            if (sites.remove(pos.asLong()) != null) setDirty();
        }

        public static Data get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load, null), NAME);
        }

        /** A site's points (live list). */
        public List<BlockPos> points(BlockPos clock) {
            return sites.computeIfAbsent(clock.asLong(), k -> new ArrayList<>());
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            for (Map.Entry<Long, List<BlockPos>> e : sites.entrySet()) {
                if (e.getValue().isEmpty()) continue;
                CompoundTag t = new CompoundTag();
                t.putLong("Clock", e.getKey());
                t.putLongArray("Rods", e.getValue().stream().mapToLong(BlockPos::asLong).toArray());
                list.add(t);
            }
            tag.put("Sites", list);
            return tag;
        }

        private static Data load(CompoundTag tag, HolderLookup.Provider registries) {
            Data d = new Data();
            for (Tag e : tag.getList("Sites", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) e;
                List<BlockPos> rods = new ArrayList<>();
                for (long l : t.getLongArray("Rods")) rods.add(BlockPos.of(l));
                d.sites.put(t.getLong("Clock"), rods);
            }
            return d;
        }
    }

    /** Whether a block is a rod the Clipboard marks (only where the game has vanilla's copper golem). */
    public static boolean isRod(ServerLevel level, BlockPos pos) {
        return Copper.present() && Copper.isLightningRod(level.getBlockState(pos));
    }

    /** A site's Wellness Points that are still rods (a loaded one that is not a rod any more loses its mark). */
    public static List<BlockPos> points(ServerLevel level, BlockPos clock) {
        Data data = Data.get(level);
        List<BlockPos> l = data.sites.get(clock.asLong());
        if (l == null || l.isEmpty()) return List.of();
        if (l.removeIf(p -> level.isLoaded(p) && !Copper.isLightningRod(level.getBlockState(p)))) data.setDirty();
        return List.copyOf(l);
    }

    // --- the Clipboard ------------------------------------------------------------------------------------------------

    /**
     * One call in {@code ClipboardItem.mark}, for a lightning rod with the Clipboard bound to {@code site}: marks it a
     * Wellness Point, or unmarks it; refused off the site ("Not our problem."), on a claim, or past {@link #MAX_POINTS}.
     * Returns whether anything changed.
     */
    public static boolean mark(ServerPlayer player, ServerLevel level, BlockPos pos, GlobalPos site, Refuser here) {
        if (!site.dimension().equals(level.dimension()) || !Workforce.inBox(site.pos(), pos)) return Refusals.deny(player, here, "wellness.off_site");
        if (!com.coolfreeze23.headinajar.item.ClipboardItem.mayChangeSite(player, level, site, pos))
            return Refusals.deny(player, here, "clipboard.not_yours");
        Data data = Data.get(level);
        List<BlockPos> l = data.points(site.pos());
        if (l.remove(pos)) {
            data.setDirty();
            player.displayClientMessage(Lines.of("message.headinajar.wellness.closed"), true);
            level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.6f, 1.3f);
            return true;
        }
        l.removeIf(p -> level.isLoaded(p) && !Copper.isLightningRod(level.getBlockState(p)));
        if (l.size() >= MAX_POINTS) return Refusals.deny(player, here, "wellness.full", MAX_POINTS);
        l.add(pos.immutable());
        data.setDirty();
        player.displayClientMessage(Lines.of("message.headinajar.wellness.marked"), true);
        level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.6f, 1.3f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 12, 0.15, 0.3, 0.15, 0.05);
        Memos.send(player, Memos.Memo.WELLNESS);
        return true;
    }

    // --- the storm ----------------------------------------------------------------------------------------------------

    /** Whether it is storming at a rod: thunder, and rain falling on the block over it (or a test says so). */
    public static boolean storm(ServerLevel level, BlockPos rod) {
        return TEST_STORM.contains(rod.asLong()) || level.isThundering() && level.isRainingAt(rod.above());
    }

    /** One golem's turn at a point this storm. */
    static final class Session {
        static final int WALKING = 0, STANDING = 1, REFUSED = 2, UNWELL = 3, DONE = 4;
        final BlockPos rod;
        final long since;
        int state = WALKING;
        BlockPos slot;
        boolean shown;

        Session(BlockPos rod, long since) {
            this.rod = rod;
            this.since = since;
        }
    }

    private static final Map<Mob, Session> SESSIONS = new WeakHashMap<>();

    /** Tests: whether a golem is standing at a Wellness Point now. */
    public static boolean standing(Mob golem) {
        Session s = SESSIONS.get(golem);
        return s != null && s.state == Session.STANDING;
    }

    /** Tests: the rod a golem is at or on its way to this storm, or null. */
    public static BlockPos rodOf(Mob golem) {
        Session s = SESSIONS.get(golem);
        return s == null || s.state == Session.DONE ? null : s.rod;
    }

    /** The point a staff golem of this site goes to now: the nearest of its site's points where it storms, or null. */
    static BlockPos point(ServerLevel level, Mob mob, WorkerData d) {
        if (d.clock == null || !d.clock.dimension().equals(level.dimension()) || !level.isLoaded(d.clock.pos())) return null;
        BlockPos best = null;
        for (BlockPos p : points(level, d.clock.pos())) {
            if (!level.isLoaded(p) || !storm(level, p)) continue;
            if (best == null || p.distSqr(mob.blockPosition()) < best.distSqr(mob.blockPosition())) best = p;
        }
        return best;
    }

    /**
     * The hold, first of the worker holds: a staff copper golem, Exposed or worse, of a site with a Wellness Point where
     * it storms, walks to its cell by the rod and stands there facing it. A striker, a golem on notice, a detail or a
     * shuttle, a seated secondee and a golem with a Grievance are let through (the last says no once a storm).
     */
    static boolean hold(Mob mob, WorkerData d) {
        if (!Copper.isGolem(mob) || !(mob.level() instanceof ServerLevel level)) return false;
        Session s = SESSIONS.get(mob);
        boolean may = d.state != WorkerData.State.NOTICE && d.state != WorkerData.State.DETAIL && d.state != WorkerData.State.SHUTTLE
                && d.state != WorkerData.State.OFF_SITE && !SiteState.striker.test(mob) && !Secondees.seated(mob);
        BlockPos rod = may ? point(level, mob, d) : null;
        if (rod == null || Copper.stage(mob) < 1) {
            release(level, mob, s);
            return false;
        }
        long now = level.getGameTime();
        if (s == null || !s.rod.equals(rod)) {
            release(level, mob, s);
            s = new Session(rod, now);
            SESSIONS.put(mob, s);
        }
        if (s.state == Session.DONE) return false;
        Long struck = rodStruck(level, rod);
        if (now - s.since > SESSION_TICKS || struck != null && struck >= s.since && now - struck > AFTER_BOLT_TICKS) {
            show(level, mob, s, 0);
            s.state = Session.DONE;
            note(mob, "released");
            return false;
        }
        StaffFile f = Staff.of(mob);
        if (f != null && f.career.grievance) {
            if (s.state != Session.REFUSED) {
                s.state = Session.REFUSED;
                s.slot = null;
                Workforce.sayNow(mob, Lines.of("staff.headinajar.say.wellness.grievance"));
                show(level, mob, s, 2);
                note(mob, "refused");
            }
            return false;
        }
        // under half health it is not sent; once its own bolt has struck it stays for the paperwork, burnt or not, so its
        // "one stage younger" line is not taken back by "not well enough"
        boolean bolted = struck != null && struck >= s.since && s.state != Session.UNWELL;
        if (!bolted && mob.getHealth() < mob.getMaxHealth() / 2) {
            if (s.state != Session.UNWELL) {
                s.state = Session.UNWELL;
                s.slot = null;
                show(level, mob, s, 0);
                Workforce.sayNow(mob, Lines.of("staff.headinajar.say.wellness.unwell"));
                note(mob, "unwell");
            }
            return false;
        }
        if (s.state == Session.REFUSED || s.state == Session.UNWELL) {
            // the Grievance is over, or it is well again: it goes after all
            show(level, mob, s, 0);
            s.state = Session.WALKING;
        }
        if (s.state == Session.WALKING) {
            if (s.slot == null) s.slot = slot(level, rod, mob, d);
            boolean there = s.slot == null || Picket.toSlot(mob, d, s.slot, Workforce.box(d.clock.pos())) || now - s.since > WALK_TICKS;
            d.status = "staff.headinajar.status.wellness_walk";
            if (!there) return true;
            s.state = Session.STANDING;
            show(level, mob, s, 1);
            note(mob, "stand");
        }
        Picket.stand(mob);
        face(mob, rod);
        d.status = "staff.headinajar.status.wellness";
        return true;
    }

    /** Its session ends (the storm is over, it moved on, it is not a golem of the programme any more). */
    static void release(ServerLevel level, Mob mob, Session s) {
        if (s == null) return;
        show(level, mob, s, 0);
        SESSIONS.remove(mob);
    }

    /** The effect: 1 standing, 2 refusing, 0 off (sent only when it changes what the client shows). */
    static void show(ServerLevel level, Mob mob, Session s, int arg) {
        if (arg == 0 && !s.shown) return;
        s.shown = arg != 0;
        Fx.send(level, Fx.of(Fx.WELLNESS, Vec3.atBottomCenterOf(s.rod), null, mob.getId(), -1, arg));
    }

    /** It looks at the rod, standing still. */
    static void face(Mob mob, BlockPos rod) {
        Vec3 at = Vec3.atCenterOf(rod);
        float yaw = (float) (Mth.atan2(at.z - mob.getZ(), at.x - mob.getX()) * Mth.RAD_TO_DEG) - 90;
        mob.setYRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);
        mob.yRotO = yaw;
    }

    /**
     * A free cell for it by the rod: standable, within {@link #RING} on the level (never the rod's own column), from one
     * over the rod to two under it (vanilla's bolt reaches 3 under where it lands, one over the rod), in the site, nearest
     * first, not another golem's. Null: none (it stands where it stops).
     */
    static BlockPos slot(ServerLevel level, BlockPos rod, Mob mob, WorkerData d) {
        Set<BlockPos> taken = new HashSet<>();
        for (Map.Entry<Mob, Session> e : SESSIONS.entrySet()) {
            if (e.getKey() != mob && e.getKey().isAlive() && e.getValue().slot != null && e.getValue().rod.equals(rod)) taken.add(e.getValue().slot);
        }
        List<BlockPos> cells = cells(level, rod);
        for (BlockPos c : cells) if (!taken.contains(c) && Workforce.inBox(d.clock.pos(), c)) return c;
        return null;
    }

    /** The cells round a rod a golem may stand in, nearest first. */
    public static List<BlockPos> cells(ServerLevel level, BlockPos rod) {
        List<BlockPos> out = new ArrayList<>();
        for (int dx = -RING; dx <= RING; dx++) {
            for (int dz = -RING; dz <= RING; dz++) {
                if (dx == 0 && dz == 0) continue;
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos p = rod.offset(dx, dy, dz);
                    if (Picket.standable(level, p)) {
                        out.add(p.immutable());
                        break;
                    }
                }
            }
        }
        out.sort(Comparator.comparingDouble((BlockPos p) -> Math.hypot(p.getX() - rod.getX(), p.getZ() - rod.getZ()))
                .thenComparingInt(p -> Math.abs(p.getY() - rod.getY())));
        return out;
    }

    // --- the bolt -----------------------------------------------------------------------------------------------------

    /** A staff golem struck: its stage before, the bolt's place and id (the stage is compared at the end of the tick). */
    record Pending(Mob golem, int before, BlockPos bolt, UUID boltId) {
    }

    private static final List<Pending> PENDING = new ArrayList<>();
    /** Per golem: the bolt already written up (a bolt strikes for several ticks; the golem steps back once). */
    private static final Map<Mob, UUID> WRITTEN = new WeakHashMap<>();
    /** Per golem: the game time it was struck by a Wellness Point (for the Incident). */
    private static final Map<Mob, Long> STRUCK_AT = new WeakHashMap<>();
    /** Per level, per Wellness Point's rod: the game time a bolt last struck one of its golems. */
    private static final Map<ServerLevel, Map<Long, Long>> ROD_STRUCK = new WeakHashMap<>();

    /** When a bolt last struck a golem at this rod's programme, or null. */
    static Long rodStruck(ServerLevel level, BlockPos rod) {
        Map<Long, Long> m = ROD_STRUCK.get(level);
        return m == null ? null : m.get(rod.asLong());
    }

    static void struckEvent(EntityStruckByLightningEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) return;
        if (!Copper.isGolem(mob) || !Workforce.isWorker(mob)) return;
        UUID bolt = event.getLightning().getUUID();
        if (bolt.equals(WRITTEN.get(mob))) return;
        BlockPos at = event.getLightning().blockPosition();
        Programme pr = programme(level, at);
        if (pr == null) return;
        // Record the incident before damage so a fatal strike gets the correct cause.
        long now = level.getGameTime();
        STRUCK_AT.put(mob, now);
        ROD_STRUCK.computeIfAbsent(level, l -> new HashMap<>()).put(pr.rod().asLong(), now);
        for (Pending p : PENDING) if (p.golem == mob && p.boltId.equals(bolt)) return;
        PENDING.add(new Pending(mob, Copper.stage(mob), at, bolt));
    }

    static void levelTick(LevelTickEvent.Post event) {
        if (PENDING.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        List<Pending> mine = new ArrayList<>();
        PENDING.removeIf(p -> {
            if (p.golem.level() != level) return false;
            mine.add(p);
            return true;
        });
        for (Pending p : mine) struck(level, p.golem, p.before, p.bolt, p.boltId);
    }

    /** The site whose Wellness Point a bolt landed by: its clock and owner, or null. */
    record Programme(BlockPos clock, UUID owner, BlockPos rod) {
    }

    static Programme programme(ServerLevel level, BlockPos bolt) {
        Data data = Data.get(level);
        Vec3 center = Vec3.atCenterOf(bolt);
        for (SiteIndex.Site s : SiteIndex.get(level).all()) {
            List<BlockPos> rods = data.sites.get(s.pos().asLong());
            if (rods == null) continue;
            for (BlockPos rod : rods) {
                if (Vec3.atCenterOf(rod).distanceToSqr(center) <= BOLT_REACH * BOLT_REACH) return new Programme(s.pos(), s.owner(), rod);
            }
        }
        return null;
    }

    /** After the bolt's tick: a staff golem that went back a stage by a Wellness Point gets its paperwork. */
    static void struck(ServerLevel level, Mob golem, int before, BlockPos bolt, UUID boltId) {
        Programme pr = programme(level, bolt);
        if (pr == null) return;
        int now = Copper.stage(golem);
        if (!golem.isAlive() || now >= before || boltId.equals(WRITTEN.get(golem))) return;
        WRITTEN.put(golem, boltId);
        WorkerData d = Workforce.data(golem);
        UUID employer = d == null ? null : d.employer;
        ServerPlayer boss = employer == null ? null : level.getServer().getPlayerList().getPlayer(employer);
        Fx.send(level, Fx.of(Fx.WELLNESS_STRUCK, golem.position(), Vec3.atBottomCenterOf(pr.rod), golem.getId(), -1, before));
        StaffFile f = Staff.of(golem);
        if (f != null) {
            f.note("wellness", Staff.day(level), "");
            golem.setData(ModRegistry.STAFF, f);
        }
        if (employer != null && !employer.equals(pr.owner)) {
            if (boss != null) boss.sendSystemMessage(Lines.of("message.headinajar.wellness.someone_elses"));
            note(golem, "elsewhere");
            return;
        }
        Component line = Lines.of("message.headinajar.wellness.younger", Workforce.name(golem));
        Workforce.sayNow(golem, line);
        if (boss != null) {
            boss.sendSystemMessage(line);
            Advance.grant(boss, "act_of_god");
        }
        note(golem, "younger " + before + ">" + now);
    }

    /** One call in {@code StaffEvents.reason}: a staff golem that dies soon after a wellness bolt died of wellness (else null). */
    public static String reason(LivingEntity dead) {
        if (!(dead instanceof Mob mob)) return null;
        Long at = STRUCK_AT.get(mob);
        return at != null && dead.level().getGameTime() - at <= INCIDENT_TICKS ? INCIDENT : null;
    }

    /** Tests: the box a bolt landing at {@code bolt} strikes (vanilla's, 26.2 {@code LightningBolt}). */
    public static AABB boltBox(Vec3 bolt) {
        return new AABB(bolt.x - 3.0, bolt.y - 3.0, bolt.z - 3.0, bolt.x + 3.0, bolt.y + 6.0 + 3.0, bolt.z + 3.0);
    }
}
