package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.function.Consumer;

/** One undecodable record must not make DimensionDataStorage replace everyone's data with a fresh registry. */
final class RegistryRows {
    private RegistryRows() {
    }

    static void read(CompoundTag root, String file, String name, ListTag rejected, Consumer<CompoundTag> decode) {
        ListTag rows = root.getList(name, Tag.TAG_COMPOUND);
        for (int i = 0; i < rows.size(); i++) {
            CompoundTag row = rows.getCompound(i);
            try {
                decode.accept(row);
            } catch (RuntimeException e) {
                rejected.add(row.copy());
                HeadInAJar.LOGGER.warn("Preserving unreadable row {} in {}.dat / {} for repair: {}", i, file, name, e.toString());
            }
        }
    }
}
