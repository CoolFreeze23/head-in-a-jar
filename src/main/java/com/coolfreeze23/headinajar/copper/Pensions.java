package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.Strikes;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * At dawn, a retiree's statue claims one copper nugget from its former employer's Pay Drawer if it stands within
 * that clock's site. A statue loaded later can claim today's pension, with no back pay for earlier days.
 * <p>An unpaid statue displays a reminder and carries an overdue mark. Two consecutive unpaid dawns count toward a
 * strike. A later deposit can settle today's pension.
 */
public final class Pensions {
    /** How often a clock looks for a retiree to catch up or pay late. */
    public static final int LOOK_TICKS = 100;
    /** A pension's line floats at most this often over one statue, while a player is within {@link #NEAR}. */
    public static final int LINE_TICKS = 1200;
    public static final double NEAR = 12;
    /** Tests: each pension's dawn and late pay, "number:paid|unpaid|late", newest last. */
    public static final List<String> HISTORY = new ArrayList<>();

    private static final Map<GlobalPos, Long> LINE_SAID = new HashMap<>();

    private Pensions() {
    }

    static void register() {
        // nothing on the event bus: the clock calls in (its dawn, its tick, the strike test)
    }

    /** A pension: one copper nugget (none in a game without one). */
    public static StaffTable.Wage wage() {
        return Copper.nugget().map(n -> new StaffTable.Wage(n, null, 1)).orElse(StaffTable.Wage.NONE);
    }

    /** The retirees this clock pensions: statues in its site whose file's employer owns it (loaded ones only). */
    public static List<BlockEntity> retirees(TimeClockBlockEntity c, ServerLevel level) {
        List<BlockEntity> out = new ArrayList<>();
        UUID owner = c.owner();
        if (owner == null || !Copper.present()) return out;
        for (BlockEntity be : StatueFiles.inBox(level, Workforce.box(c.getBlockPos()))) {
            Retiree r = StatueFiles.retiree(be);
            StaffFile f = r == null ? null : r.staff();
            if (f != null && owner.equals(f.employer)) out.add(be);
        }
        return out;
    }

    /** The clock's dawn, after its workers' and before the strike test (one call in the clock's dawn). */
    public static void dawn(TimeClockBlockEntity c, ServerLevel level) {
        if (!Copper.present() || !Workforce.enabled()) return;
        long day = Staff.day(level);
        for (BlockEntity be : retirees(c, level)) settle(c, level, be, day);
    }

    /** One retiree's dawn today, if it has not had it: one nugget, or owed. */
    private static void settle(TimeClockBlockEntity c, ServerLevel level, BlockEntity be, long day) {
        Retiree r = StatueFiles.retiree(be);
        if (r == null || r.lastDawn() >= day) return;
        StaffTable.Wage wage = wage();
        boolean paid = wage.none() || c.takeWage(wage);
        boolean wasOwed = r.owed();
        Retiree now = r.dawned(day, paid);
        StatueFiles.setRetiree(be, now);
        BlockPos pos = be.getBlockPos();
        recordPayment(now, paid ? "paid" : "unpaid");
        if (paid) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0);
        } else {
            level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.2, 0.1, 0.2, 0.01);
            say(level, pos);
        }
        if (wasOwed != now.owed()) StatueMarks.changed(level, pos);
    }

    /**
     * The clock's tick (one call): now and then it looks over its retirees. One back from an unloaded chunk has today's
     * dawn if the clock has had it; an owed one is paid late if the drawer has a nugget now; an owed one with a player
     * near says its line (at most once a minute).
     */
    public static void tick(TimeClockBlockEntity c, ServerLevel level, long now) {
        if (!Copper.present() || !Workforce.enabled() || c.owner() == null) return;
        if (Math.floorMod(now + c.getBlockPos().asLong() * 7, (long) LOOK_TICKS) != 0) return;
        long day = Staff.day(level);
        if (c.lastDawn < day) return;
        for (BlockEntity be : retirees(c, level)) {
            Retiree r = StatueFiles.retiree(be);
            if (r == null) continue;
            BlockPos pos = be.getBlockPos();
            if (r.lastDawn() < day) {
                settle(c, level, be, day);
                continue;
            }
            if (!r.owed()) continue;
            StaffTable.Wage wage = wage();
            if (!wage.none() && c.takeWage(wage)) {
                Retiree paid = r.paidLate(day);
                StatueFiles.setRetiree(be, paid);
                recordPayment(paid, "late");
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0);
                StatueMarks.changed(level, pos);
                continue;
            }
            Long said = LINE_SAID.get(GlobalPos.of(level.dimension(), pos));
            if ((said == null || now - said >= LINE_TICKS || now < said)
                    && level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, NEAR, false) != null) say(level, pos);
        }
    }

    private static void recordPayment(Retiree retiree, String outcome) {
        StaffFile file = retiree.staff();
        HISTORY.add((file == null ? "?" : file.number) + ":" + outcome);
        if (HISTORY.size() > 256) HISTORY.remove(0);
    }

    /** "What about my pension?", floating over the statue for five seconds. */
    private static void say(ServerLevel level, BlockPos pos) {
        LINE_SAID.put(GlobalPos.of(level.dimension(), pos.immutable()), level.getGameTime());
        HeadSpeak.goodbyeAt(level, pos, Lines.of("staff.headinajar.pension.unpaid"), Lines.of("staff.headinajar.pension.unpaid_aside"));
    }

    /**
     * The strike test (one call): the retirees this clock pensions whose pension has gone unpaid two dawns running, each
     * counted as an unpaid member of staff.
     */
    public static int unpaid(TimeClockBlockEntity c) {
        if (!(c.getLevel() instanceof ServerLevel level) || !Copper.present()) return 0;
        int n = 0;
        for (BlockEntity be : retirees(c, level)) {
            Retiree r = StatueFiles.retiree(be);
            if (r != null && r.owed() && r.unpaidRun() >= Strikes.UNPAID_RUN) n++;
        }
        return n;
    }
}
