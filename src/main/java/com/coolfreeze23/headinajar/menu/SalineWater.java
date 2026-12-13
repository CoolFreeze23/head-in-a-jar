package com.coolfreeze23.headinajar.menu;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;

import javax.annotation.Nullable;

/** Keep the first eligible bottle's components while vanilla applies its normal unused-item filters. */
public final class SalineWater extends StackedContents {
    private static final ResourceLocation SALINE = HeadInAJar.id("saline_bottle");
    private final Ingredient ingredient;
    private ItemStack bottle = ItemStack.EMPTY;

    private SalineWater(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    /** Respect data packs replacing this recipe. Only repair the component-based water ingredient. */
    @Nullable
    public static Ingredient requirement(RecipeHolder<?> recipe) {
        if (!SALINE.equals(recipe.id())) return null;
        var water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        Ingredient required = null;
        // An item ID can only be restored unambiguously when one slot calls for a potion.
        // Leave multi-bottle recipes and alternative potion ingredients entirely to the pack.
        for (var ingredient : recipe.value().getIngredients()) {
            var choices = ingredient.getItems();
            for (ItemStack choice : choices) {
                if (!choice.is(Items.POTION)) continue;
                if (required != null || choices.length != 1
                        || !(ingredient.getCustomIngredient() instanceof DataComponentIngredient)
                        || !ingredient.test(water) || ingredient.test(new ItemStack(Items.POTION))) return null;
                required = ingredient;
            }
        }
        return required;
    }

    public static ItemStack find(Inventory inventory, RecipeBookMenu<?, ?> menu, Ingredient ingredient) {
        var search = new SalineWater(ingredient);
        inventory.fillStackedContents(search);
        // The grid is returned to inventory before placement, so a bottle already there also counts.
        if (search.bottle.isEmpty()) menu.fillCraftSlotsStackedContents(search);
        return search.bottle;
    }

    @Override
    public void accountStack(ItemStack stack) {
        if (bottle.isEmpty() && stack.is(Items.POTION) && ingredient.test(stack)) {
            bottle = stack.copyWithCount(1);
        }
    }
}
