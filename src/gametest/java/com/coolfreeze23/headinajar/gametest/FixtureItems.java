package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.MechaModuleItem;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** Each fixture is a fresh stack so tests can mutate it independently. */
final class FixtureItems {
    private FixtureItems() {
    }

    static ItemStack head(GameTestHelper h, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel());
        try {
            return JarredHeadItem.of(mob);
        } finally {
            mob.discard();
        }
    }

    /** The standard frame tests start with the slider at its midpoint. */
    static ItemStack module(MechaModule module) {
        ItemStack stack = new ItemStack(ModRegistry.mechaModule(module));
        MechaModuleItem.setSlider(stack, 50);
        return stack;
    }
}
