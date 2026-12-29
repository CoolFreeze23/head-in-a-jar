package com.coolfreeze23.headinajar.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Collar with a 500 mB broth canister. After fitting it to a host, seat a Jarred Head to control the body.
 * {@code staff.second.Secondment} handles both interactions.
 */
public class SecondmentCollarItem extends Item {
    public SecondmentCollarItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.headinajar.secondment_collar.how").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.headinajar.secondment_collar.note").withStyle(ChatFormatting.DARK_GRAY));
    }
}
