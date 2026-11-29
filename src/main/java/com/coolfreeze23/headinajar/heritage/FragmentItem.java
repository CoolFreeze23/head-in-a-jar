package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * A Personnel Record (Fragment): a torn page of DORIS's records, numbered 1 to 12 in its data. Used, it is read: its
 * text comes to the reader's chat and the first reading files it (see {@link PreviousTenants#read}). It is never used up.
 */
public class FragmentItem extends Item {
    /** The fragment's number, 1 to 12, in its custom data. */
    public static final String NUMBER = "Fragment";

    public FragmentItem(Properties properties) {
        super(properties);
    }

    public static ItemStack numbered(int n) {
        ItemStack stack = new ItemStack(ArchiveRegistry.PERSONNEL_RECORD.get());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.putInt(NUMBER, n));
        return stack;
    }

    /** The fragment's number, or 0 for a page with none (a blank). */
    public static int number(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        int n = data == null ? 0 : data.getUnsafe().getInt(NUMBER);
        return n >= 1 && n <= PreviousTenants.FRAGMENTS ? n : 0;
    }

    @Override
    public Component getName(ItemStack stack) {
        int n = number(stack);
        return n > 0 ? PreviousTenants.name(n) : super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.headinajar.personnel_record.from").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(number(stack) > 0 ? "item.headinajar.personnel_record.how" : "item.headinajar.personnel_record.blank")
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int n = number(stack);
        if (player instanceof ServerPlayer server) {
            if (n == 0) {
                Refusals.deny(server, "fragment.blank");
                return InteractionResultHolder.fail(stack);
            }
            PreviousTenants.read(server, n);
        }
        return n == 0 ? InteractionResultHolder.fail(stack) : InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
