package com.coolfreeze23.headinajar.clarity;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/** Keep our help together under the name, leaving lore, attributes and other mods' lines intact. */
public final class TooltipHelp {
    private final List<Component> lines;
    private final boolean expanded;
    private int next;

    public TooltipHelp(ItemTooltipEvent event) {
        lines = event.getToolTip();
        next = Math.min(1, lines.size());
        // Search trees pass no player. A live creative inventory does, and should still get the short view.
        expanded = event.getEntity() == null || expanded(event.getFlags());
    }

    private static boolean expanded(TooltipFlag flag) {
        return flag.shouldDisplayAllInformation() || flag.hasShiftDown();
    }

    public void line(String key, Object... args) {
        lines.add(next++, Component.translatable(key, args).withStyle(ChatFormatting.GRAY));
    }

    private static Component prompt() {
        // TooltipFlag reads the physical Shift key, independently of the player's sneak binding.
        return Component.translatable("tooltip.headinajar.help.details").withStyle(ChatFormatting.DARK_GRAY);
    }

    /** Call once after the overview, only when there is more to show. */
    public boolean details() {
        if (!expanded) lines.add(next++, prompt());
        return expanded;
    }

    /** Item.appendHoverText has no player. Vanilla search builds a registries-only context. */
    public static boolean details(Item.TooltipContext context, TooltipFlag flag, List<Component> lines) {
        if (expanded(flag) || (context.level() == null && context.registries() != null)) return true;
        lines.add(prompt());
        return false;
    }
}
