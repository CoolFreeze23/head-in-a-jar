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
 * 0.8.3, Grief to Joy: a dried ghast crafted from tears that carry their donor remembers who gave most. Every crafting
 * table, crafter and shift-click makes the result here (the result is a fresh copy), so it is written once, in place.
 */
@Mixin(ShapedRecipe.class)
public abstract class DriedGhastCraftMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private void headinajar$donor(CraftingInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        com.coolfreeze23.headinajar.airship.Tears.assembled(input, cir.getReturnValue());
    }
}
