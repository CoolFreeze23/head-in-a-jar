package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.item.RecoveryDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/** Last resort when a removed machine cannot return its contents. A replacement at the
 * same position can reclaim the record, including its owner and original data version. */
final class MachineRecovery extends SavedData {
    private static final String NAME = "headinajar_machine_recovery";
    private static final Factory<MachineRecovery> FACTORY = new Factory<>(MachineRecovery::new, MachineRecovery::load, null);
    private CompoundTag records = new CompoundTag();

    static void keep(ServerLevel level, BlockPos pos, String key, CompoundTag record) {
        MachineRecovery data = level.getDataStorage().computeIfAbsent(FACTORY, NAME);
        String id = key + pos.asLong();
        var queue = data.records.getList(id, net.minecraft.nbt.Tag.TAG_COMPOUND);
        queue.add(record.copy());
        data.records.put(id, queue);
        data.setDirty();
        HeadInAJar.LOGGER.warn("Kept {} at {} in {}. Replace the same machine there to recover it.", key, pos, level.dimension().location());
    }

    static CompoundTag reclaim(ServerLevel level, BlockPos pos, String key) {
        MachineRecovery data = level.getDataStorage().get(FACTORY, NAME);
        if (data == null) return null;
        String id = key + pos.asLong();
        var queue = data.records.getList(id, net.minecraft.nbt.Tag.TAG_COMPOUND);
        if (queue.isEmpty()) return null;
        CompoundTag record = (CompoundTag) queue.remove(0);
        if (queue.isEmpty()) data.records.remove(id);
        data.setDirty();
        return record;
    }

    static void drop(ServerLevel level, BlockPos pos, ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack.copy());
        item.setDefaultPickUpDelay();
        if (!level.addFreshEntity(item)) RecoveryDrops.defer(level, pos, stack);
    }

    private static MachineRecovery load(CompoundTag tag, HolderLookup.Provider registries) {
        MachineRecovery data = new MachineRecovery();
        data.records = tag;
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        return records.copy();
    }
}
