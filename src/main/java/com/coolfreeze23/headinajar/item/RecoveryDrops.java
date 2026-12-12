package com.coolfreeze23.headinajar.item;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayDeque;

/** Last resort for a refused item drop when its original holder has been removed.
 * Keep native item data, even if its provider is missing. Never load a chunk to deliver it. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class RecoveryDrops extends SavedData {
    private static final String NAME = "headinajar_recovery_drops";
    private static final Factory<RecoveryDrops> FACTORY = new Factory<>(RecoveryDrops::new, RecoveryDrops::load, null);
    private final ArrayDeque<CompoundTag> pending = new ArrayDeque<>();

    public static void defer(ServerLevel level, BlockPos at, ItemStack stack) {
        if (!stack.isEmpty()) defer(level, at, (CompoundTag) stack.save(level.registryAccess()));
    }

    public static void defer(ServerLevel level, BlockPos at, CompoundTag item) {
        RecoveryDrops data = level.getDataStorage().computeIfAbsent(FACTORY, NAME);
        CompoundTag row = new CompoundTag();
        row.putLong("At", at.asLong());
        row.put("Stack", item.copy());
        data.pending.addLast(row);
        data.setDirty();
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 200 != 0) return;
        RecoveryDrops data = level.getDataStorage().get(FACTORY, NAME);
        if (data == null) return;
        int budget = Math.min(16, data.pending.size());
        for (int i = 0; i < budget; i++) {
            CompoundTag row = data.pending.getFirst();
            BlockPos at = BlockPos.of(row.getLong("At"));
            boolean delivered = false;
            if (row.contains("At", Tag.TAG_LONG) && level.isLoaded(at)) {
                CompoundTag raw = row.getCompound("Stack");
                var id = net.minecraft.resources.ResourceLocation.tryParse(raw.getString("id"));
                // Do not repeatedly ask the decoder to log a missing provider.
                ItemStack stack = id != null && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)
                        ? ItemStack.parseOptional(level.registryAccess(), raw.copy()) : ItemStack.EMPTY;
                if (!stack.isEmpty()) {
                    ItemEntity entity = new ItemEntity(level, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, stack);
                    entity.setDefaultPickUpDelay();
                    delivered = level.addFreshEntity(entity);
                }
            }
            data.pending.removeFirst();
            if (delivered) data.setDirty();
            else data.pending.addLast(row);
        }
    }

    private static RecoveryDrops load(CompoundTag tag, HolderLookup.Provider registries) {
        RecoveryDrops data = new RecoveryDrops();
        for (Tag t : tag.getList("Pending", Tag.TAG_COMPOUND)) data.pending.addLast((CompoundTag) t);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        list.addAll(pending);
        tag.put("Pending", list);
        return tag;
    }
}
