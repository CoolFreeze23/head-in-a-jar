package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.menu.SalineWater;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 1.21.1 recipe placement reduces every potion to the same item ID, losing the water component. */
@Mixin(ServerPlaceRecipe.class)
public abstract class SalinePlacementMixin {
    @Shadow protected Inventory inventory;
    @Shadow protected RecipeBookMenu<?, ?> menu;

    // RecipeBookMenu creates a separate ServerPlaceRecipe for each click.
    @Unique private ItemStack headinajar$salineWater = ItemStack.EMPTY;

    @ModifyExpressionValue(method = "recipeClicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/StackedContents;canCraft(Lnet/minecraft/world/item/crafting/Recipe;Lit/unimi/dsi/fastutil/ints/IntList;)Z"))
    private boolean headinajar$checkWater(boolean possible, @Local(argsOnly = true) RecipeHolder<?> recipe) {
        headinajar$salineWater = ItemStack.EMPTY;
        if (!possible) return false;
        var ingredient = SalineWater.requirement(recipe);
        if (ingredient == null) return true;
        headinajar$salineWater = SalineWater.find(inventory, menu, ingredient);
        // Let vanilla send the missing-ingredient ghost before it can place just the dry ingredients.
        return !headinajar$salineWater.isEmpty();
    }

    @ModifyArg(method = "moveItemToGrid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;findSlotMatchingUnusedItem(Lnet/minecraft/world/item/ItemStack;)I"))
    private ItemStack headinajar$restoreWater(ItemStack requested) {
        return !headinajar$salineWater.isEmpty() && requested.is(Items.POTION) ? headinajar$salineWater : requested;
    }
}
