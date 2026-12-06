package com.coolfreeze23.headinajar.client.staff;

import com.coolfreeze23.headinajar.copper.CopperMarks;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The Roster's Retired section (0.8.4), under the staff and any strike: a heading, then a line for each retiree's statue
 * in the clock's site that the client was told of (its name for those allowed to see it, its grade, and whether its
 * pension is owed). Read from the copper marks the client already has, so nothing new crosses the network; a game
 * without the marks shows no section. The lines carry their own colour.
 */
public final class RetiredSection {
    static final int HEADING = 0x7A4A22, LINE = 0x5A5A5A, OWED = 0xA02020;

    private RetiredSection() {
    }

    /** {@code above} (the strike's lines) and then the Retired section of the site of the clock at {@code clock}. */
    public static List<Component> with(List<Component> above, BlockPos clock) {
        return with(above, clock, null, 0);
    }

    /**
     * As {@link #with(List, BlockPos)}, each line fitted to {@code width} with {@code font}: a line too long goes on two
     * rows, the name and grade (a long name shortened), then whether the pension is paid or OWED under it, so the end
     * always shows. No font: one row a retiree, as it is.
     */
    public static List<Component> with(List<Component> above, BlockPos clock, Font font, int width) {
        List<CopperMarks.Mark> retirees = new ArrayList<>();
        for (CopperMarks.Mark m : CopperMarks.all()) {
            if (m.kind() == CopperMarks.RETIREE && Workforce.inBox(clock, m.pos())) retirees.add(m);
        }
        if (retirees.isEmpty()) return above;
        retirees.sort(Comparator.comparingLong(m -> m.pos().asLong()));
        List<Component> out = new ArrayList<>(above);
        out.add(Component.translatable("gui.headinajar.time_clock.retired", retirees.size()).withColor(HEADING));
        for (CopperMarks.Mark m : retirees) {
            Component name = CopperMarks.nameOf(m);
            if (name == null) name = Component.translatable("gui.headinajar.time_clock.retiree");
            boolean owed = (m.bits() & CopperMarks.OWED) != 0;
            int colour = owed ? OWED : LINE;
            Component grade = Grades.name(m.bits() & CopperMarks.GRADE_MASK);
            Component line = Component.translatable(owed ? "gui.headinajar.time_clock.retired_owed" : "gui.headinajar.time_clock.retired_row", name, grade);
            if (font == null || font.width(line) <= width) {
                out.add(line.copy().withColor(colour));
                continue;
            }
            Component head = Component.translatable("gui.headinajar.time_clock.retired_name", name, grade);
            if (font.width(head) > width) {
                // the name gives way: as much of it as leaves room for the grade, then an ellipsis
                int room = width - font.width(Component.translatable("gui.headinajar.time_clock.retired_name", "\u2026", grade));
                String cut = room > 0 ? font.plainSubstrByWidth(name.getString(), room) : "";
                head = Component.translatable("gui.headinajar.time_clock.retired_name", cut + "\u2026", grade);
            }
            out.add(head.copy().withColor(colour));
            out.add(Component.translatable(owed ? "gui.headinajar.time_clock.retired_owed_tail" : "gui.headinajar.time_clock.retired_row_tail").withColor(colour));
        }
        return out;
    }

    /** Whether the Roster of the clock at {@code clock} has a Retired section. */
    public static boolean any(BlockPos clock) {
        for (CopperMarks.Mark m : CopperMarks.all()) {
            if (m.kind() == CopperMarks.RETIREE && Workforce.inBox(clock, m.pos())) return true;
        }
        return false;
    }
}
