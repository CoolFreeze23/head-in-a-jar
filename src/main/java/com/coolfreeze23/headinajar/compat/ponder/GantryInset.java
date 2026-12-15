package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Chapter;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Step;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;

import static com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity.*;
import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.icon;

/** A view of the real frame-dependent slot layout. Only show parts introduced in this demonstration. */
final class GantryInset {
    private final MechaFrame frame;
    private final ItemStack[] stacks;
    private int active = -1;
    private boolean inserting;

    GantryInset(String item, Chapter chapter, int stepIndex) {
        var icons = chapter.steps().stream().map(Step::icon).toList();
        frame = LessonActors.frame(item, icons, chapter.links());
        stacks = new ItemStack[FIRST_MODULE + frame.totalSlots()];
        Arrays.fill(stacks, ItemStack.EMPTY);
        String chassis = frame.id() + "_frame";
        // A repair consumes plates with the assembled mech on the deck and the frame slot empty.
        // For assembly, leave a slot empty until its own step. A lesson about another part starts
        // with the same walking gear as the working mech in MechMotion.
        List<String> fitted = chapter.steps().stream()
                .filter(s -> s.focus().equals("assembly_gantry") && !s.cue().equals("warn"))
                .map(Step::icon).toList();
        boolean repair = item.equals("mecha_plating");
        if (!repair && !fitted.contains(chassis)) stacks[SLOT_FRAME] = icon(chassis);
        for (int i = 0; i <= stepIndex; i++) {
            var step = chapter.steps().get(i);
            if (!step.focus().equals("assembly_gantry")) continue;
            int slot = -1;
            if (step.icon().equals(chassis)) slot = SLOT_FRAME;
            else if (step.icon().equals("mecha_plating")) slot = SLOT_PLATING;
            else {
                MechaModule part = LessonActors.module(step.icon());
                if (part != null && frame.slots(part.slot) > 0)
                    slot = FIRST_MODULE + frame.firstIndex(part.slot);
            }
            if (slot >= 0 && !step.cue().equals("warn")) {
                ItemStack next = icon(step.icon());
                if (stepIndex == i) {
                    active = slot;
                    inserting = !stacks[slot].is(next.getItem());
                }
                stacks[slot] = next;
            }
        }
        if (!stacks[SLOT_FRAME].isEmpty() && frame.locomotion == MechaFrame.Locomotion.LEGS &&
                fitted.stream().map(LessonActors::module).noneMatch(m -> m != null && m.slot == MechaModule.Slot.LEGS))
            stacks[FIRST_MODULE + frame.firstIndex(MechaModule.Slot.LEGS)] = icon(MechaModule.HYDRAULIC_LEGS.id());
    }

    private int tint(int slot) {
        if (slot < FIRST_MODULE || stacks[SLOT_FRAME].isEmpty()) return 0xff909b9d;
        return switch (frame.slotAt(slot - FIRST_MODULE)) {
            case LEGS -> 0xff60c060;
            case BACK -> 0xff6080e0;
            case CORE -> 0xffe0c040;
            case TORSO -> 0xffa0a0a0;
            case ARM -> 0xffe06060;
            case SENSOR -> 0xffc060e0;
        };
    }

    void render(PonderUI screen, GuiGraphics g, float time) {
        if (active < 0 || screen.width < 320 || screen.height < 210) return;
        float scale = Math.min(1, screen.width / 580f);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(screen.width * .18f - 65 * scale, Math.max(113, screen.height * .5f - 26 * scale), 0);
        pose.scale(scale, scale, 1);
        var layout = AssemblyGantryMenu.SLOTS;
        g.fill(-4, -4, 134, Math.max(58, layout[stacks.length - 1][1] - layout[0][1] + 22), 0xe60e1421);
        for (int i = 0; i < stacks.length; i++) {
            int x = layout[i][0] - layout[0][0];
            int y = layout[i][1] - layout[0][1];
            g.fill(x, y, x + 18, y + 18, active == i ? 0xfffff6ba : 0xff38434f);
            g.fill(x + 1, y + 1, x + 17, y + 17, 0xff202737);
            g.fill(x + 1, y + 1, x + 17, y + 17, tint(i) & 0xffffff | (active == i ? 0x99000000 : 0x5c000000));
            float slide = active == i && inserting ? Mth.clamp(1 - time / 15, 0, 1) : 0;
            if (!stacks[i].isEmpty()) g.renderItem(stacks[i], x + 1, y + 1 - Math.round(21 * slide * slide));
        }
        pose.popPose();
    }
}
