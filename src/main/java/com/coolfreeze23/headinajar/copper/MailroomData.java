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
 * 0.8.4, the Mailroom's own records, kept by the server (the Overworld's storage), new in 0.8.4 so an older world simply
 * has none: each site's Inbox (by its Time Clock), and the run of dawns each member of staff was paid in Scrip (by staff
 * number), and how many each employer paid in Scrip on one dawn (Truck System).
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
