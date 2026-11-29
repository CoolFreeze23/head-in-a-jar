package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.heritage.Excavation;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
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
 * Owner decision 1 (0.8.2): archaeology's extras. Vanilla forgets which loot table a suspicious block came from at its
 * first brush; this keeps it (and saves it with the block), and as brushing completes, before the find drops, hands the
 * company the find and its site ({@link Excavation#completed}), so an extra item drops beside the find, never instead of
 * it. On the jump checklist: 26.2's {@code brushingCompleted} takes (ServerLevel, LivingEntity, ItemStack).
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
        if (tag.contains("headinajar_site", 8)) headinajar$table = ResourceLocation.tryParse(tag.getString("headinajar_site"));
    }
}
