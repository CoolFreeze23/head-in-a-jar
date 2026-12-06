package com.coolfreeze23.headinajar.client.staff;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.copper.MascotFile;
import com.coolfreeze23.headinajar.copper.Retiree;
import com.coolfreeze23.headinajar.registry.RetirementRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * A mined statue's item says whose file it carries (0.8.4): "Retired: No. 0042, Team Lead" (and that its pension is
 * owed), and "Employee of the Month on file" for a Mascot's. The name is not shown here (the item is anyone's to hold).
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, value = Dist.CLIENT)
public final class StatueTooltips {
    private StatueTooltips() {
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Retiree r = stack.get(RetirementRegistry.RETIREE.get());
        if (r != null) {
            StaffFile f = r.staff();
            if (f != null) {
                event.getToolTip().add(Component.translatable("item.headinajar.statue.retiree", Staff.number(f.number), Grades.name(Grades.of(f)))
                        .withStyle(ChatFormatting.GOLD));
                if (r.owed()) event.getToolTip().add(Component.translatable("item.headinajar.statue.owed").withStyle(ChatFormatting.RED));
            }
        }
        MascotFile m = stack.get(RetirementRegistry.MASCOT.get());
        if (m != null && m.employee().isPresent()) {
            event.getToolTip().add(Component.translatable("item.headinajar.statue.employee").withStyle(ChatFormatting.GRAY));
        }
    }
}
