package com.coolfreeze23.headinajar.client.jars;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 0.8.3, Labelled Tears: a Ghast Tear the company made carries its donor (the tears' own data component,
 * {@code headinajar:tear_donor}), and wears a paper tag on a string to show it. The component is looked up by id, so
 * this reads it whoever registers it (and answers "no" when nothing does). Works without the supplier: the tear is
 * vanilla's.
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
