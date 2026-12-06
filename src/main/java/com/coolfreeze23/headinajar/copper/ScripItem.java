package com.coolfreeze23.headinajar.copper;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Noggin &amp; Sons Scrip (4.3): paper with a copper nugget's worth of promise on it. Its rules are {@link Scrip}'s. */
public class ScripItem extends Item {
    public ScripItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.headinajar.scrip.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
