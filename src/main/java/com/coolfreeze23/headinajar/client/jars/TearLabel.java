package com.coolfreeze23.headinajar.client.jars;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Checks the {@code headinajar:tear_donor} component by ID so labelled Ghast Tears work with any
 * provider. A missing component leaves the tear unlabelled.
 */
public final class TearLabel {
    private TearLabel() {
    }

    public static final ResourceLocation DONOR = HeadInAJar.id("tear_donor");
    private static DataComponentType<?> type;
    private static boolean looked;

    /** Whether this stack is a Ghast Tear with a donor on it. */
    public static boolean labelled(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.GHAST_TEAR)) return false;
        if (!looked) {
            type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(DONOR);
            looked = true;
        }
        return type != null && stack.has(type);
    }
}
