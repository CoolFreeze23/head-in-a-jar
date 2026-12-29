package com.coolfreeze23.headinajar.block;

import net.neoforged.neoforge.items.ItemStackHandler;

/** A block entity whose items drop when its block is broken. */
public interface HasItems {
    ItemStackHandler items();

    /**
     * Return ingredients already removed from the slots for an unfinished job. These drop with the machine
     * contents.
     */
    default java.util.List<net.minecraft.world.item.ItemStack> consumed() {
        return java.util.List.of();
    }
}
