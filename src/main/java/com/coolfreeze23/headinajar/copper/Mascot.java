package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.staff.SiteState;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.work.Sites;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Mascot (4.7). At dawn a Time Clock reads the copper golem statue nearest it within {@link #REACH} blocks (any
 * statue: a retiree or one from honeycomb) by its pose's name, and the site has that week until the next dawn:
 * <ul>
 * <li>standing: business as usual;</li>
 * <li>running: Crunch Week, staff work 10% faster and lose 2 morale a dawn;</li>
 * <li>sitting: Wellness Week, +2 morale a dawn and 10% slower;</li>
 * <li>star: Celebration, no strike may start and every wage costs one more item (there is a raffle).</li>
 * </ul>
 * One Mascot a site (the nearest; any other statue there is sulking). The week is kept on the statue ({@link MascotFile})
 * so a server started again mid-week still knows it. Sneaking with the Clipboard on the Mascot dedicates it to the next
 * worker on the clock's roster in turn (Employee of the Month: +5 a dawn for the named, -1 for everyone else; strikers are
 * not eligible; after the last, the post is vacant). Pose-flicking does nothing until morning.
 */
public final class Mascot {
    public static final int REACH = 4;
    public static final float CRUNCH_PACE = 1.1f, WELLNESS_PACE = 0.9f;
    public static final int CRUNCH_MORALE = -2, WELLNESS_MORALE = 2, EMPLOYEE_MORALE = 5, PASSED_OVER_MORALE = -1;

    /** Each clock's week as read today: {day, week}. A cache of what the statue holds. */
    private static final Map<GlobalPos, long[]> WEEKS = new HashMap<>();
    /** Tests: each reading, "x y z week", newest last. */
    public static final List<String> HISTORY = new ArrayList<>();

    private Mascot() {
    }

    // --- the reading -----------------------------------------------------------------------------------------------------

    /** The box a clock reads its Mascot from. */
    public static AABB reach(BlockPos clock) {
        return new AABB(clock).inflate(REACH);
    }

    /** The clock's Mascot: the statue nearest it within reach (loaded), or null. */
    @Nullable
    public static BlockEntity find(ServerLevel level, BlockPos clock) {
        return Copper.present() ? StatueFiles.nearest(level, reach(clock)) : null;
    }

    /**
     * The clock's dawn, before anyone is paid (one call in the clock's dawn): the week is read from its Mascot's pose
     * and kept on the statue; the owner is told when the week changes; Culture Fit for a week that is not business as
     * usual; the memo the first time.
     */
    public static void dawn(TimeClockBlockEntity c, ServerLevel level) {
        dawn(c, level, find(level, c.getBlockPos()));
    }

    public static void dawn(TimeClockBlockEntity c, ServerLevel level, @Nullable BlockEntity statue) {
        if (!Copper.present()) return;
        long day = Staff.day(level);
        GlobalPos site = c.site();
        int before = weekOn(site, day - 1);
        if (statue == null) {
            WEEKS.put(site, new long[]{day, -1});
            return;
        }
        int week = Copper.pose(statue.getBlockState());
        MascotFile m = StatueFiles.mascot(statue);
        StatueFiles.setMascot(statue, (m == null ? MascotFile.NONE : m).read(week, day, c.getBlockPos()));
        WEEKS.put(site, new long[]{day, week});
        BlockPos p = statue.getBlockPos();
        HISTORY.add(p.getX() + " " + p.getY() + " " + p.getZ() + " " + week);
        if (HISTORY.size() > 256) HISTORY.remove(0);
        StatueMarks.changed(level, p);
        ServerPlayer owner = c.owner() == null ? null : level.getServer().getPlayerList().getPlayer(c.owner());
        if (owner == null) return;
        Memos.send(owner, Memos.Memo.MASCOT);
        if (week != Copper.STANDING) Advance.grant(owner, "culture_fit");
        if (week != before) owner.sendSystemMessage(Lines.of("staff.headinajar.mascot.week." + Copper.POSES.get(week), c.getBlockPos().getX(),
                c.getBlockPos().getY(), c.getBlockPos().getZ()));
    }

    /** The week a site had on {@code day} as last read, or -1 (none, or not known). */
    private static int weekOn(GlobalPos site, long day) {
        long[] w = WEEKS.get(site);
        return w != null && w[0] == day ? (int) w[1] : -1;
    }

    /** A clock's week today: the pose index its Mascot was read in at today's dawn, or -1 (no Mascot, or not yet read). */
    public static int week(TimeClockBlockEntity c) {
        if (!(c.getLevel() instanceof ServerLevel level) || !Copper.present()) return -1;
        long day = Staff.day(level);
        GlobalPos site = c.site();
        long[] w = WEEKS.get(site);
        if (w != null && w[0] == day) return (int) w[1];
        // not read in this session (the server started again since): the statue keeps what it was read as
        BlockEntity statue = find(level, c.getBlockPos());
        MascotFile m = StatueFiles.mascot(statue);
        int week = m == null ? -1 : m.weekFor(c.getBlockPos(), day);
        if (week >= 0 || c.lastDawn >= day) WEEKS.put(site, new long[]{day, week});
        return week;
    }

    @Nullable
    private static TimeClockBlockEntity clockOf(Mob mob) {
        WorkerData d = Workforce.data(mob);
        if (d == null || d.clock == null || !(mob.level() instanceof ServerLevel level)) return null;
        return Sites.clock(level, d.clock);
    }

    // --- the week's rules (one call each in the shared code) -------------------------------------------------------------

    /** A worker's pace this week: 1.1 in Crunch Week, 0.9 in Wellness Week, else 1 (Jobs' pace). */
    public static float speed(Mob mob) {
        if (!Copper.present()) return 1f;
        long[] w = mob.level() instanceof ServerLevel level ? weekCached(mob, level) : null;
        int week = w == null ? -1 : (int) w[1];
        return week == Copper.RUNNING ? CRUNCH_PACE : week == Copper.SITTING ? WELLNESS_PACE : 1f;
    }

    /** The cached week of a worker's site today (read once from the clock if not yet known), or null. */
    @Nullable
    private static long[] weekCached(Mob mob, ServerLevel level) {
        WorkerData d = Workforce.data(mob);
        if (d == null || d.clock == null) return null;
        long day = Staff.day(level);
        long[] w = WEEKS.get(d.clock);
        if (w != null && w[0] == day) return w;
        TimeClockBlockEntity c = clockOf(mob);
        if (c == null) return null;
        week(c);
        return WEEKS.get(d.clock);
    }

    /** Celebration: no strike may start at this clock today (the Strike's start test). */
    public static boolean celebrating(TimeClockBlockEntity c) {
        return week(c) == Copper.STAR;
    }

    /** Celebration: a wage costs one more item (the raffle); any other week, the wage as it is. */
    public static StaffTable.Wage raffle(TimeClockBlockEntity c, StaffTable.Wage wage) {
        if (wage.none() || week(c) != Copper.STAR) return wage;
        return new StaffTable.Wage(wage.item(), wage.tag(), wage.count() + 1);
    }

    /**
     * A worker's dawn at this clock (one call in the dawn): Crunch Week -2, Wellness Week +2; and the Employee of the
     * Month's +5, everyone else's -1 ("Bessie again.").
     */
    public static void morale(TimeClockBlockEntity c, Mob mob, StaffFile f) {
        if (c.getLevel() instanceof ServerLevel level) morale(c, mob, f, find(level, c.getBlockPos()));
    }

    public static void morale(TimeClockBlockEntity c, Mob mob, StaffFile f, @Nullable BlockEntity statue) {
        if (!(c.getLevel() instanceof ServerLevel level) || !Copper.present()) return;
        int week = week(c);
        if (week == Copper.RUNNING) StaffBlocks.adjust(f, CRUNCH_MORALE);
        else if (week == Copper.SITTING) StaffBlocks.adjust(f, WELLNESS_MORALE);
        MascotFile m = StatueFiles.mascot(statue);
        if (m == null || m.employee().isEmpty()) return;
        if (m.employee().get().equals(mob.getUUID())) {
            StaffBlocks.adjust(f, EMPLOYEE_MORALE);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + mob.getBbHeight() + 0.2, mob.getZ(), 4, 0.2, 0.1, 0.2, 0);
        } else {
            StaffBlocks.adjust(f, PASSED_OVER_MORALE);
            StaffFile named = m.employeeFile();
            if (named != null) Workforce.say(mob, "employee_again", Staff.name(named));
        }
    }

    // --- Employee of the Month -----------------------------------------------------------------------------------------

    /**
     * The Clipboard on a statue (its branch of the Clipboard's use), for a board bound to {@code site}: sneaking on the
     * site's Mascot, Employee of the Month; sneaking on another statue, a retiree's forgetting (or "not the Mascot"); not
     * sneaking, the old refusal (a statue holds nothing).
     */
    public static boolean clipboard(ServerPlayer player, ServerLevel level, BlockPos pos, GlobalPos site, Refuser here) {
        if (!player.isSecondaryUseActive()) return Refusals.deny(player, here, "clipboard.statue");
        if (!com.coolfreeze23.headinajar.item.ClipboardItem.mayChangeSite(player, level, site, pos))
            return Refusals.deny(player, here, "clipboard.not_yours");
        TimeClockBlockEntity c = site.dimension().equals(level.dimension()) ? Sites.clock(level, site) : null;
        BlockEntity mascot = c == null ? null : find(level, c.getBlockPos());
        if (mascot != null && mascot.getBlockPos().equals(pos)) return dedicate(player, level, c, mascot, here);
        return Retirement.forget(player, level, pos, here);
    }

    /**
     * The next eligible worker on the roster after the one named, or vacant after the last. Strikers are not eligible
     * (passed over); with everyone on strike, refused.
     */
    static boolean dedicate(ServerPlayer player, ServerLevel level, TimeClockBlockEntity c, BlockEntity statue, Refuser here) {
        List<Mob> eligible = new ArrayList<>();
        Mob striker = null;
        for (UUID id : c.roster()) {
            Entity e = level.getEntity(id);
            StaffFile f = e instanceof Mob m ? Staff.of(m) : null;
            if (f == null || !f.staff()) continue;
            if (SiteState.striker.test((Mob) e)) {
                if (striker == null) striker = (Mob) e;
            } else {
                eligible.add((Mob) e);
            }
        }
        if (eligible.isEmpty()) {
            return striker == null ? Refusals.deny(player, here, "mascot.nobody") : Refusals.deny(player, here, "mascot.striker", Workforce.name(striker));
        }
        MascotFile m = StatueFiles.mascot(statue);
        if (m == null) m = MascotFile.NONE;
        int at = -1;
        if (m.employee().isPresent()) {
            for (int i = 0; i < eligible.size(); i++) if (eligible.get(i).getUUID().equals(m.employee().get())) at = i;
        }
        BlockPos pos = statue.getBlockPos();
        if (at == eligible.size() - 1) {
            StatueFiles.setMascot(statue, m.undedicated());
            player.displayClientMessage(Lines.of("message.headinajar.mascot.vacant"), true);
            level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8f, 1.1f);
            return true;
        }
        Mob next = eligible.get(at + 1);
        StaffFile f = Staff.of(next);
        StatueFiles.setMascot(statue, m.dedicated(next.getUUID(), f));
        player.displayClientMessage(Lines.of("message.headinajar.mascot.employee", Workforce.name(next), Staff.species(f)), true);
        level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.6f, 1.3f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 5, 0.25, 0.2, 0.25, 0);
        return true;
    }

    /** The Employee of the Month a statue names (its card), or null. */
    @Nullable
    public static StaffFile employee(@Nullable BlockEntity statue) {
        MascotFile m = StatueFiles.mascot(statue);
        return m == null ? null : m.employeeFile();
    }

    /** Tests and the screen: forgets the session's readings (as a server started again would). */
    public static void forgetReadings() {
        WEEKS.clear();
    }

    static Component weekName(int week) {
        return Lines.of("jade.headinajar.mascot.week." + Copper.POSES.get(Math.max(0, Math.min(3, week))));
    }
}
