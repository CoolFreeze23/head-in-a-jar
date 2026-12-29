package com.coolfreeze23.headinajar.copper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The server keeps Mailroom records in Overworld storage. Inboxes are keyed by Time Clock, consecutive Scrip
 * payments by staff number and daily Scrip totals by employer. Older worlds start with empty records.
 */
public final class MailroomData extends SavedData {
    private static final String NAME = "headinajar_mailroom";

    /** A site's Time Clock (as a string: dimension and position) to its Inbox. */
    final Map<String, BlockPos> inboxes = new HashMap<>();

    /** Scrip dawns in a row: the last day paid in Scrip, and how many in a row up to it. */
    record Run(long day, int run) {
    }

    final Map<Integer, Run> scrip = new HashMap<>();
    /** Per employer: the day counted, and how many staff were paid in Scrip on it. */
    final Map<UUID, Run> truck = new HashMap<>();

    public static MailroomData of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(MailroomData::new, MailroomData::load, null), NAME);
    }

    static String site(GlobalPos clock) {
        return clock.dimension().location() + " " + clock.pos().asLong();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag in = new ListTag();
        inboxes.forEach((site, pos) -> {
            CompoundTag t = new CompoundTag();
            t.putString("site", site);
            t.putLong("pos", pos.asLong());
            in.add(t);
        });
        tag.put("inboxes", in);
        ListTag runs = new ListTag();
        scrip.forEach((n, r) -> {
            CompoundTag t = new CompoundTag();
            t.putInt("staff", n);
            t.putLong("day", r.day());
            t.putInt("run", r.run());
            runs.add(t);
        });
        tag.put("scrip", runs);
        ListTag trucks = new ListTag();
        truck.forEach((who, r) -> {
            CompoundTag t = new CompoundTag();
            t.putUUID("employer", who);
            t.putLong("day", r.day());
            t.putInt("paid", r.run());
            trucks.add(t);
        });
        tag.put("truck", trucks);
        return tag;
    }

    static MailroomData load(CompoundTag tag, HolderLookup.Provider registries) {
        MailroomData m = new MailroomData();
        for (Tag t : tag.getList("inboxes", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            m.inboxes.put(c.getString("site"), BlockPos.of(c.getLong("pos")));
        }
        for (Tag t : tag.getList("scrip", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            m.scrip.put(c.getInt("staff"), new Run(c.getLong("day"), c.getInt("run")));
        }
        for (Tag t : tag.getList("truck", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (c.hasUUID("employer")) m.truck.put(c.getUUID("employer"), new Run(c.getLong("day"), c.getInt("paid")));
        }
        return m;
    }
}
