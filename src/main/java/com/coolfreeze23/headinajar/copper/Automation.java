package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.staff.SiteState;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffRegister;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.SiteIndex;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 4.5, the Headcount Question (0.8.4). An unhired copper golem doing vanilla's own sorting inside a Time Clock's site is
 * not staff, but the site counts it:
 * <ul>
 * <li>"moved items" is the golem's held stack changing ({@link LivingEquipmentChangeEvent} on its main hand: a stack
 * taken up, or a stack put down, whose count is the items moved), never the supplier's golem state; a golem off every
 * site is nobody's business, and a hired one is a colleague;</li>
 * <li>the site's owner gets the {@code AUTOMATION} memo the first time;</li>
 * <li>at dawn, living staff and plinth heads within {@link #REACH} of a golem that moved items since the last dawn lose
 * {@link #LOSS} morale a golem, at most {@link #CAP} ({@link #dawn}; {@code staff.automationMorale} turns this off and
 * keeps the rest);</li>
 * <li>the Roster says how many ({@link #rosterNotes});</li>
 * <li>every {@link #STUDY_DAWNS} loaded dawns of its clock, a site where golems moved anything gets DOLORES's Time and
 * Motion Study from the real counts (golems' items put down against staff's items delivered by Hauling and Sorting),
 * and Efficiency Savings when the golems are ahead;</li>
 * <li>a worker let go while a golem put things down by one of its card's Drop-Offs since the last dawn leaves with
 * "position automated" ({@link #letGoReason}).</li>
 * </ul>
 * Kept per level ({@code headinajar_automation}): each golem's last move (where, which day) and each site's tally. All
 * of it needs vanilla's copper golem: without the supplier nothing is counted and no file is written.
 */
public final class Automation {
    /** Morale lost at dawn a golem within reach, at most this much, within this many blocks. */
    public static final int LOSS = 2, CAP = 4, REACH = 8;
    /** Dawns between Time and Motion Studies. */
    public static final int STUDY_DAWNS = 7;
    /** A golem that moved items this recently (or holds a stack) is working. */
    public static final long WORKING_TICKS = 2400;
    /** How near a Drop-Off a golem put something down for the job to count as automated. */
    public static final double DROP_OFF_REACH = 3;
    /** Puts kept a site, for the Let Go check. */
    static final int PUTS = 64;
    /** A golem just loaded holds what it held when saved: its first ticks are not a move. */
    static final int SETTLE_TICKS = 5;
    public static final String AUTOMATED = "staff.headinajar.reason.automated";

    /** Tests: what was counted, oldest first ("move <items> <x> <y> <z>", "study <x> <y> <z> <golems> <staff>"). */
    public static final List<String> HISTORY = new ArrayList<>();

    private Automation() {
    }

    private static void note(String what) {
        HISTORY.add(what);
        if (HISTORY.size() > 256) HISTORY.remove(0);
    }

    /** One line in {@code Union.register}. */
    static void register() {
        NeoForge.EVENT_BUS.addListener(Automation::equipment);
        SiteState.AFTER_DAWN.add(Automation::afterDawn);
        SiteState.ROSTER_NOTES.add(Automation::rosterNotes);
    }

    // --- the store ----------------------------------------------------------------------------------------------------

    /** A golem's last move: where it stood, the day and the game time. */
    record Move(BlockPos pos, long day, long tick) {
    }

    /** A site's tally since its last study: items put down by golems and by staff, its dawns, and where golems put things. */
    static final class Tally {
        int golems, staff, dawns;
        final ArrayDeque<long[]> puts = new ArrayDeque<>();

        void put(BlockPos pos, long day) {
            puts.addLast(new long[]{pos.asLong(), day});
            while (puts.size() > PUTS) puts.removeFirst();
        }
    }

    public static final class Data extends SavedData {
        private static final String NAME = "headinajar_automation";
        final Map<UUID, Move> golems = new HashMap<>();
        final Map<Long, Tally> sites = new HashMap<>();

        public static Data get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load, null), NAME);
        }

        Tally tally(BlockPos clock) {
            return sites.computeIfAbsent(clock.asLong(), k -> new Tally());
        }

        /** Tests: a site's tally {golems, staff, dawns}, or null. */
        public int[] tallyOf(BlockPos clock) {
            Tally t = sites.get(clock.asLong());
            return t == null ? null : new int[]{t.golems, t.staff, t.dawns};
        }

        /** Tests: forgets a golem's last move. */
        public void forget(UUID golem) {
            if (golems.remove(golem) != null) setDirty();
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            for (Map.Entry<UUID, Move> e : golems.entrySet()) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Id", e.getKey());
                t.putLong("Pos", e.getValue().pos.asLong());
                t.putLong("Day", e.getValue().day);
                t.putLong("Tick", e.getValue().tick);
                list.add(t);
            }
            tag.put("Golems", list);
            ListTag sites = new ListTag();
            for (Map.Entry<Long, Tally> e : this.sites.entrySet()) {
                CompoundTag t = new CompoundTag();
                t.putLong("Clock", e.getKey());
                t.putInt("Golems", e.getValue().golems);
                t.putInt("Staff", e.getValue().staff);
                t.putInt("Dawns", e.getValue().dawns);
                long[] flat = new long[e.getValue().puts.size() * 2];
                int i = 0;
                for (long[] p : e.getValue().puts) {
                    flat[i++] = p[0];
                    flat[i++] = p[1];
                }
                t.putLongArray("Puts", flat);
                sites.add(t);
            }
            tag.put("Sites", sites);
            return tag;
        }

        private static Data load(CompoundTag tag, HolderLookup.Provider registries) {
            Data d = new Data();
            for (Tag e : tag.getList("Golems", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) e;
                if (t.hasUUID("Id")) d.golems.put(t.getUUID("Id"), new Move(BlockPos.of(t.getLong("Pos")), t.getLong("Day"), t.getLong("Tick")));
            }
            for (Tag e : tag.getList("Sites", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) e;
                Tally s = new Tally();
                s.golems = t.getInt("Golems");
                s.staff = t.getInt("Staff");
                s.dawns = t.getInt("Dawns");
                long[] flat = t.getLongArray("Puts");
                for (int i = 0; i + 1 < flat.length; i += 2) s.puts.addLast(new long[]{flat[i], flat[i + 1]});
                d.sites.put(t.getLong("Clock"), s);
            }
            return d;
        }
    }

    // --- moving items -------------------------------------------------------------------------------------------------

    /** An unhired copper golem's held stack changed: a stack taken up, or (some of) one put down. */
    static void equipment(LivingEquipmentChangeEvent event) {
        if (event.getSlot() != EquipmentSlot.MAINHAND) return;
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level) || !(e instanceof Mob mob) || !Copper.isGolem(mob) || Workforce.isWorker(mob)) return;
        if (mob.tickCount < SETTLE_TICKS) return;
        ItemStack from = event.getFrom(), to = event.getTo();
        int put = 0;
        if (!from.isEmpty() && (to.isEmpty() || !ItemStack.isSameItemSameComponents(from, to))) put = from.getCount();
        else if (!from.isEmpty() && to.getCount() < from.getCount()) put = from.getCount() - to.getCount();
        if (put > 0 || from.isEmpty() && !to.isEmpty()) moved(level, mob, put);
    }

    /** A golem moved items here ({@code put}: how many it put down, 0 for a pick-up): counted on every site it stands in. */
    public static void moved(ServerLevel level, Mob golem, int put) {
        if (!Copper.present()) return;
        long day = Staff.day(level);
        BlockPos at = golem.blockPosition();
        Data data = Data.get(level);
        boolean onSite = false;
        for (SiteIndex.Site s : SiteIndex.get(level).all()) {
            if (!Workforce.inBox(s.pos(), at)) continue;
            onSite = true;
            Tally t = data.tally(s.pos());
            if (put > 0) {
                t.golems += put;
                t.put(at, day);
            }
            ServerPlayer owner = s.owner() == null ? null : level.getServer().getPlayerList().getPlayer(s.owner());
            if (owner != null) Memos.send(owner, Memos.Memo.AUTOMATION);
        }
        if (!onSite) return;
        data.golems.put(golem.getUUID(), new Move(at.immutable(), day, level.getGameTime()));
        data.setDirty();
        note("move " + put + " " + at.getX() + " " + at.getY() + " " + at.getZ());
    }

    /** One call in {@code Hauling.deliver}: a worker delivered {@code items} (counted for its site's next study). */
    public static void staffMoved(Mob worker, int items) {
        if (items <= 0 || !Copper.present() || !(worker.level() instanceof ServerLevel level)) return;
        WorkerData d = Workforce.data(worker);
        if (d == null || d.clock == null || !d.clock.dimension().equals(level.dimension())) return;
        Data data = Data.get(level);
        data.tally(d.clock.pos()).staff += items;
        data.setDirty();
    }

    /** Whether this unhired golem is working now: it holds a stack, or it moved items within {@link #WORKING_TICKS}. */
    public static boolean working(ServerLevel level, Mob golem) {
        if (!Copper.isGolem(golem) || Workforce.isWorker(golem)) return false;
        if (!golem.getMainHandItem().isEmpty()) return true;
        Move m = Data.get(level).golems.get(golem.getUUID());
        return m != null && level.getGameTime() - m.tick() <= WORKING_TICKS && level.getGameTime() >= m.tick();
    }

    /** Whether a golem's last move counts for a dawn on {@code day}: it moved on that day or the one before. */
    private static boolean recent(Move m, long day) {
        return m.day() >= day - 1 && m.day() <= day;
    }

    /** Unhired golems (not hired since) that moved items for the dawn of {@code day}, within {@code reach} of {@code at}. */
    static int near(ServerLevel level, Vec3 at, long day, double reach) {
        int n = 0;
        for (Map.Entry<UUID, Move> e : Data.get(level).golems.entrySet()) {
            Move m = e.getValue();
            if (!recent(m, day) || Vec3.atCenterOf(m.pos()).distanceToSqr(at) > reach * reach) continue;
            if (level.getEntity(e.getKey()) instanceof Mob golem && Workforce.isWorker(golem)) continue;
            n++;
        }
        return n;
    }

    // --- the dawn -----------------------------------------------------------------------------------------------------

    /**
     * One call at a worker's dawn ({@code Shifts.dawn}) and a plinth head's ({@code DeskJobs.dawn}): -2 morale a golem
     * that moved items within 8 since the last dawn, at most -4.
     */
    public static void dawn(Level level, Vec3 at, StaffFile f) {
        if (f == null || !f.staff() || !(level instanceof ServerLevel server) || !Copper.present()) return;
        if (!Config.get(Config.AUTOMATION_MORALE, true)) return;
        int n = near(server, at, Staff.day(server), REACH);
        if (n > 0) StaffBlocks.adjust(f, -Math.min(CAP, LOSS * n));
    }

    /** After a clock's dawn: one more dawn on its tally; the seventh posts the study and starts the next. Old moves go. */
    static void afterDawn(TimeClockBlockEntity c) {
        if (!Copper.present() || !(c.getLevel() instanceof ServerLevel level)) return;
        Data data = Data.get(level);
        long day = Staff.day(level);
        if (data.golems.values().removeIf(m -> m.day() < day - 2)) data.setDirty();
        Tally t = data.sites.get(c.getBlockPos().asLong());
        if (t == null) return;
        t.puts.removeIf(p -> p[1] < day - 2);
        t.dawns++;
        data.setDirty();
        if (t.dawns < STUDY_DAWNS) return;
        if (t.golems > 0 && !c.roster().isEmpty()) study(level, c, t.golems, t.staff);
        t.golems = 0;
        t.staff = 0;
        t.dawns = 0;
    }

    /** DOLORES's Time and Motion Study: to the site's owner (held for them when away) and anyone within 32 of the clock. */
    static void study(ServerLevel level, TimeClockBlockEntity c, int golems, int staff) {
        BlockPos at = c.getBlockPos();
        boolean ahead = golems > staff;
        Component line = Lines.of(ahead ? "chat.headinajar.time_and_motion" : "chat.headinajar.time_and_motion_staff",
                at.getX(), at.getY(), at.getZ(), golems, staff);
        ServerPlayer owner = c.owner() == null ? null : level.getServer().getPlayerList().getPlayer(c.owner());
        List<ServerPlayer> told = new ArrayList<>();
        if (owner != null) {
            owner.sendSystemMessage(line);
            told.add(owner);
            if (ahead) Advance.grant(owner, "efficiency_savings");
        } else if (c.owner() != null) {
            StaffRegister.get(level.getServer()).hold(c.owner(), Component.Serializer.toJson(line, level.registryAccess()));
        }
        for (ServerPlayer p : level.getPlayers(p -> p.distanceToSqr(Vec3.atCenterOf(at)) <= 32 * 32)) if (!told.contains(p)) p.sendSystemMessage(line);
        note("study " + at.getX() + " " + at.getY() + " " + at.getZ() + " " + golems + " " + staff);
    }

    // --- the Roster ---------------------------------------------------------------------------------------------------

    /** How many unhired golems moved items on this site since the last dawn (by where they last moved). */
    public static int count(TimeClockBlockEntity c) {
        if (!Copper.present() || !(c.getLevel() instanceof ServerLevel level)) return 0;
        long day = Staff.day(level);
        int n = 0;
        for (Map.Entry<UUID, Move> e : Data.get(level).golems.entrySet()) {
            if (!recent(e.getValue(), day) || !Workforce.inBox(c.getBlockPos(), e.getValue().pos())) continue;
            if (level.getEntity(e.getKey()) instanceof Mob golem && Workforce.isWorker(golem)) continue;
            n++;
        }
        return n;
    }

    /** The Roster's line under the staff: "Automation: 3 copper golems (unpaid, not on file)." */
    static List<Component> rosterNotes(TimeClockBlockEntity c) {
        int n = count(c);
        if (n <= 0) return List.of();
        return List.of(Lines.of(n == 1 ? "gui.headinajar.time_clock.automation_one" : "gui.headinajar.time_clock.automation", n));
    }

    // --- Let Go -------------------------------------------------------------------------------------------------------

    /**
     * Why a worker being let go leaves: "position automated" when an unhired golem put something down by one of its
     * card's Drop-Offs since the last dawn, else {@code otherwise}.
     */
    public static String letGoReason(ServerLevel level, WorkerData d, String otherwise) {
        if (!Copper.present() || d == null || d.clock == null) return otherwise;
        Order.Card card = Order.working(level, d);
        Tally t = Data.get(level).sites.get(d.clock.pos().asLong());
        if (card == null || t == null || t.puts.isEmpty()) return otherwise;
        long day = Staff.day(level);
        for (Order.Stop s : card.order().stops()) {
            if (!s.dropOff()) continue;
            Vec3 stop = Vec3.atCenterOf(s.pos());
            for (long[] p : t.puts) {
                if (p[1] >= day - 1 && Vec3.atCenterOf(BlockPos.of(p[0])).distanceToSqr(stop) <= DROP_OFF_REACH * DROP_OFF_REACH) return AUTOMATED;
            }
        }
        return otherwise;
    }
}
