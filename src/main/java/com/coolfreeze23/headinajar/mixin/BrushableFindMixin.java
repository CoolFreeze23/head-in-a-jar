package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.heritage.Excavation;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * Vanilla clears the loot table on the first brush. Save its id with the block so
 * {@link Excavation#completed} can add site-specific extras before the vanilla find drops.
 * When porting to 26.2, check the new {@code brushingCompleted(ServerLevel, LivingEntity, ItemStack)} signature.
 */
@Mixin(BrushableBlockEntity.class)
public abstract class BrushableFindMixin {
    @Shadow
    @Nullable
    private ResourceKey<LootTable> lootTable;
    @Shadow
    private ItemStack item;
    @Shadow
    @Nullable
    private Direction hitDirection;

    @Unique
    @Nullable
    private ResourceLocation headinajar$table;

    @Inject(method = "unpackLootTable", at = @At("HEAD"))
    private void headinajar$keepTable(Player player, CallbackInfo ci) {
        if (lootTable != null) headinajar$table = lootTable.location();
    }

    @Inject(method = "brushingCompleted", at = @At("HEAD"))
    private void headinajar$completed(Player player, CallbackInfo ci) {
        BrushableBlockEntity self = (BrushableBlockEntity) (Object) this;
        if (!(self.getLevel() instanceof ServerLevel level)) return;
        // brush() has unpacked the find by now; the company's extras go beside it
        if (lootTable != null) headinajar$table = lootTable.location();
        Excavation.completed(new Excavation.Find(level, self.getBlockPos(), player, headinajar$table, item, hitDirection));
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void headinajar$save(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (headinajar$table != null) tag.putString("headinajar_site", headinajar$table.toString());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void headinajar$load(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (tag.contains("headinajar_site", Tag.TAG_STRING)) headinajar$table = ResourceLocation.tryParse(tag.getString("headinajar_site"));
    }
}
