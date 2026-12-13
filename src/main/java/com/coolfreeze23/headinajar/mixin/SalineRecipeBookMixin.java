package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.menu.SalineWater;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.stats.RecipeBook;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Apply the server's bottle check when the open recipe book computes its craftable filter. */
@Mixin(RecipeCollection.class)
public abstract class SalineRecipeBookMixin {
    @ModifyExpressionValue(method = "canCraft", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/StackedContents;canCraft(Lnet/minecraft/world/item/crafting/Recipe;Lit/unimi/dsi/fastutil/ints/IntList;)Z"))
    private boolean headinajar$checkWater(boolean possible, @Local RecipeHolder<?> recipe,
                                         @Local(argsOnly = true) RecipeBook book) {
        if (!possible) return false;
        var ingredient = SalineWater.requirement(recipe);
        if (ingredient == null) return true;
        var player = Minecraft.getInstance().player;
        if (player == null || player.getRecipeBook() != book || !(player.containerMenu instanceof RecipeBookMenu<?, ?> menu)) {
            return true;
        }
        return !SalineWater.find(player.getInventory(), menu, ingredient).isEmpty();
    }
}
