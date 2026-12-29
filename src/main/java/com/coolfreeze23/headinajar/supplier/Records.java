package com.coolfreeze23.headinajar.supplier;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Jarred heads, Body Lockers, Gantries and Staff Shuttles store whole creatures as data.
 * Write the game's data version alongside each record under {@code <key>DataVersion} so upgrades
 * can identify the original format without altering the creature's own tag.
 */
public final class Records {
    public static final String SUFFIX = "DataVersion";
    /** Records that predate version stamps came from Minecraft 1.21.1. */
    public static final int UNSTAMPED = 3955;

    private Records() {
    }

    /** This game's data version. */
    public static int now() {
        return SharedConstants.getCurrentVersion().getDataVersion().getVersion();
    }

    /** Stamps the record at {@code key} in {@code parent} as written now. */
    public static void stamp(CompoundTag parent, String key) {
        parent.putInt(key + SUFFIX, now());
    }

    /** The stamp on the record at {@code key}, or 0 when it has none. */
    public static int stampOf(CompoundTag parent, String key) {
        return parent != null && parent.contains(key + SUFFIX, Tag.TAG_INT) ? parent.getInt(key + SUFFIX) : 0;
    }

    /** The data version the record at {@code key} was written at ({@link #UNSTAMPED} when it has no stamp). */
    public static int savedAt(CompoundTag parent, String key) {
        int v = stampOf(parent, key);
        return v > 0 ? v : UNSTAMPED;
    }

    /** Preserve the original version when copying a record. A zero stamp leaves the destination untouched. */
    public static void put(CompoundTag parent, String key, int stamp) {
        if (stamp > 0) parent.putInt(key + SUFFIX, stamp);
    }

    // --- discontinued lines -------------------------------------------------------------------------------------------

    /** A nonempty id is discontinued if malformed or absent from the entity registry. */
    public static boolean discontinued(String id) {
        return id != null && !id.isEmpty() && !Supplier.registered(id);
    }

    /** Use the translation if available, with a readable name derived from the id as a fallback. */
    public static Component speciesName(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id == null ? "" : id);
        if (rl == null) return Component.literal(String.valueOf(id));
        String[] words = rl.getPath().split("_");
        StringBuilder b = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            if (b.length() > 0) b.append(' ');
            b.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return Component.translatableWithFallback("entity." + rl.getNamespace() + "." + rl.getPath().replace('/', '.'), b.toString());
    }
}
