package com.coolfreeze23.headinajar.mixin;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shaped crafts that inherit data from their ingredients. Every table, crafter and shift-click produces a fresh
 * result here, so dried ghast donors and upgraded frames' genes work the same way in all three.
 */
@Mixin(ShapedRecipe.class)
public abstract class DriedGhastCraftMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private void headinajar$inheritData(CraftingInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        com.coolfreeze23.headinajar.airship.Tears.assembled(input, cir.getReturnValue());
        com.coolfreeze23.headinajar.item.MechaFrameItem.upgrade(input, cir.getReturnValue());
    }
}
