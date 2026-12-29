package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * What the server tells clients about the statues it keeps files on ({@link CopperMarks}): a retiree's badge (its
 * employer's colour, its grade, whether its pension is owed, its name for those who may see it) and a site's Mascot
 * (the week its clock read from it today, and that clock). A statue that is both sends one {@link CopperMarks#RETIREE}
 * mark with {@link CopperMarks#AS_MASCOT}. Sent with each chunk a player is sent, and to everyone with the chunk when a
 * file changes; the name is written for each reader, so it reaches only the employer and those they trust.
 */
public final class StatueMarks {
    /** Tests: every change told, as "x y z kind bits", newest last. */
    public static final List<String> HISTORY = new ArrayList<>();

    private StatueMarks() {
    }

    /** The mark for this statue as {@code viewer} is told it, or null when it carries nothing to draw. */
    @Nullable
    public static CopperMarks.Mark mark(ServerLevel level, BlockEntity be, @Nullable ServerPlayer viewer) {
        BlockPos pos = be.getBlockPos().immutable();
        Retiree r = StatueFiles.retiree(be);
        MascotFile m = StatueFiles.mascot(be);
        long today = Staff.day(level);
        int week = m != null && m.day() == today && m.clock().isPresent() ? m.week() : -1;
        BlockPos clock = week >= 0 ? m.clock().get() : pos;
        if (r != null) {
            StaffFile f = r.staff();
            if (f == null) return null;
            int bits = Grades.of(f) & CopperMarks.GRADE_MASK;
            if (r.owed()) bits |= CopperMarks.OWED;
            if (week >= 0) bits |= CopperMarks.AS_MASCOT | (week & 3) << CopperMarks.WEEK_SHIFT;
            return new CopperMarks.Mark(pos, CopperMarks.RETIREE, StaffBlocks.colour(level, f), bits, clock, name(f, viewer));
        }
        if (week >= 0) return new CopperMarks.Mark(pos, CopperMarks.MASCOT, 0, week & 3, clock, "");
        return null;
    }

    /** The name as a mark carries it for this reader: the employer's own name for it, "#" and a pool index, or nothing. */
    static String name(StaffFile f, @Nullable ServerPlayer viewer) {
        if (viewer == null || !Staff.maySeeName(f, viewer)) return "";
        if (f.customName != null && !f.customName.isEmpty()) return f.customName.startsWith("#") ? "#" + f.customName : f.customName;
        return "#" + Math.floorMod(f.nameIndex, Staff.NAMES);
    }

    /** A chunk sent to a player: its statues' marks go with it. */
    static void sent(ChunkWatchEvent.Sent event) {
        ServerPlayer player = event.getPlayer();
        if (!Copper.present() || !CopperMarks.hears(player)) return;
        List<CopperMarks.Mark> marks = new ArrayList<>();
        for (BlockEntity be : StatueFiles.inChunk(event.getLevel(), event.getPos())) {
            CopperMarks.Mark m = mark(event.getLevel(), be, player);
            if (m != null) marks.add(m);
        }
        CopperMarks.sendChunk(player, event.getPos(), marks);
    }

    /** A statue's files changed (or it went): told to every game that has its chunk, each with its own reading of the name. */
    public static void changed(ServerLevel level, BlockPos pos) {
        BlockEntity be = StatueFiles.statue(level, pos);
        CopperMarks.Mark plain = be == null ? null : mark(level, be, null);
        int kind = plain == null ? CopperMarks.NONE : plain.kind();
        int bits = plain == null ? 0 : plain.bits();
        HISTORY.add(pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + kind + " " + bits);
        if (HISTORY.size() > 256) HISTORY.remove(0);
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false)) {
            if (!CopperMarks.hears(player)) continue;
            CopperMarks.Mark m = be == null ? null : mark(level, be, player);
            if (m == null) m = CopperMarks.Mark.none(pos);
            PacketDistributor.sendToPlayer(player, new CopperMarks.Shown(CopperMarks.Shown.CHANGES, List.of(m)));
        }
    }
}
