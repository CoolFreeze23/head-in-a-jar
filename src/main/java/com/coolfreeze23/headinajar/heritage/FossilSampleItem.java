package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.Locale;

/**
 * A Fossilised Sample: a vial with a pebble in it, from a brushed-out suspicious block. Its creature is unknown until the
 * Centrifuge spins it. It gave blood a very long time ago: a syringe brought to it (dropped on it in an inventory, or
 * used with it in the other hand) is refused.
 */
public class FossilSampleItem extends Item {
    public FossilSampleItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.headinajar.fossilised_sample.unknown").withStyle(ChatFormatting.GRAY));
        Excavation.Site site = FossilRecord.site(stack);
        if (site != null) {
            tooltip.add(Component.translatable("item.headinajar.fossilised_sample.site",
                    Component.translatable("site.headinajar." + site.name().toLowerCase(Locale.ROOT))).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("item.headinajar.fossilised_sample.how").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** A syringe dropped onto it in an inventory: it gave blood a very long time ago. */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (!(other.getItem() instanceof GeneticsItems.SyringeItem)) return false;
        if (player instanceof ServerPlayer server) refuse(server);
        return true;
    }

    /** The refusal, for a syringe at a Fossilised Sample. */
    public static void refuse(ServerPlayer player) {
        Refusals.deny(player, "fossil.syringe");
    }
}
