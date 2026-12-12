package com.coolfreeze23.headinajar.staff.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Head Office's list of who is employed by whom with a lanyard (saved once, in the Overworld's storage, as
 * {@code headinajar_workforce}): each worker's UUID, staff number, species and where it was last seen. It is what the
 * headcount cap counts and what {@code /headoffice staff list} reads; nothing in it is ever loaded to look at a worker.
 */
public final class WorkerIndex extends SavedData {
    private static final String NAME = "headinajar_workforce";

    /** One worker as the index last saw it. */
    public static final class Entry {
        public final UUID id;
        public int number;
        public String species = "";
        public GlobalPos where;

        Entry(UUID id) {
            this.id = id;
        }
    }

    private final Map<UUID, Map<UUID, Entry>> byEmployer = new HashMap<>();
    private final Map<UUID, Integer> memberships = new HashMap<>();
    private final java.util.Set<UUID> pendingCollapse = new java.util.HashSet<>();
    private final Map<UUID, UUID> conversions = new HashMap<>();

    public void collapsed(UUID worker) {
        if (contains(worker) && pendingCollapse.add(worker)) setDirty();
    }

    boolean takeCollapse(UUID worker) {
        if (!pendingCollapse.remove(worker)) return false;
        setDirty();
        return true;
    }

    /** A converted worker may be outside the clock's loaded chunks. */
    public void converted(UUID old, UUID now) {
        conversions.replaceAll((from, to) -> to.equals(old) ? now : to);
        conversions.put(old, now);
        if (pendingCollapse.remove(old)) pendingCollapse.add(now);
        setDirty();
    }

    public UUID takeConversion(UUID worker) {
        UUID current = conversions.remove(worker);
        if (current != null) {
            conversions.values().removeIf(current::equals);
            setDirty();
        }
        return current;
    }

    public boolean contains(UUID worker) {
        return memberships.containsKey(worker);
    }

    private Entry entry(UUID employer, UUID worker) {
        return byEmployer.computeIfAbsent(employer, k -> new LinkedHashMap<>()).computeIfAbsent(worker, id -> {
            memberships.merge(id, 1, Integer::sum);
            return new Entry(id);
        });
    }

    public static WorkerIndex get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(WorkerIndex::new, WorkerIndex::load, null), NAME);
    }

    /** How many workers a player employs. */
    public int count(UUID employer) {
        Map<UUID, Entry> m = byEmployer.get(employer);
        return m == null ? 0 : m.size();
    }

    public Collection<Entry> of(UUID employer) {
        Map<UUID, Entry> m = byEmployer.get(employer);
        return m == null ? java.util.List.of() : m.values();
    }

    public Map<UUID, Map<UUID, Entry>> all() {
        return byEmployer;
    }

    /** A worker hired, or seen where it is now (cheap: only marks the data dirty when the block it stands on changed). */
    public void seen(UUID employer, UUID worker, int number, String species, GlobalPos where) {
        Entry e = entry(employer, worker);
        if (e.number == number && e.species.equals(species) && where.equals(e.where)) return;
        e.number = number;
        e.species = species;
        e.where = where;
        setDirty();
    }

    public void remove(UUID employer, UUID worker) {
        Map<UUID, Entry> m = byEmployer.get(employer);
        if (m != null && m.remove(worker) != null) {
            memberships.computeIfPresent(worker, (k, count) -> count == 1 ? null : count - 1);
            if (!contains(worker)) {
                pendingCollapse.remove(worker);
                conversions.values().removeIf(worker::equals);
            }
            if (m.isEmpty()) byEmployer.remove(employer);
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        byEmployer.forEach((employer, workers) -> workers.values().forEach(e -> {
            CompoundTag t = new CompoundTag();
            t.putUUID("Employer", employer);
            t.putUUID("Id", e.id);
            t.putInt("Number", e.number);
            if (pendingCollapse.contains(e.id)) t.putBoolean("StrikeCollapsed", true);
            t.putString("Species", e.species);
            if (e.where != null) GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, e.where).result().ifPresent(w -> t.put("Where", w));
            list.add(t);
        }));
        tag.put("Workers", list);
        if (!conversions.isEmpty()) {
            ListTag renamed = new ListTag();
            conversions.forEach((old, now) -> {
                CompoundTag row = new CompoundTag();
                row.putUUID("From", old);
                row.putUUID("To", now);
                renamed.add(row);
            });
            tag.put("Conversions", renamed);
        }
        return tag;
    }

    private static WorkerIndex load(CompoundTag tag, HolderLookup.Provider registries) {
        WorkerIndex index = new WorkerIndex();
        for (Tag t : tag.getList("Workers", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            if (!c.hasUUID("Employer") || !c.hasUUID("Id")) continue;
            Entry e = index.entry(c.getUUID("Employer"), c.getUUID("Id"));
            if (c.getBoolean("StrikeCollapsed")) index.pendingCollapse.add(e.id);
            e.number = c.getInt("Number");
            e.species = c.getString("Species");
            e.where = c.contains("Where") ? GlobalPos.CODEC.parse(NbtOps.INSTANCE, c.get("Where")).result().orElse(null) : null;
        }
        for (Tag t : tag.getList("Conversions", Tag.TAG_COMPOUND)) {
            CompoundTag row = (CompoundTag) t;
            if (row.hasUUID("From") && row.hasUUID("To") && index.contains(row.getUUID("To"))) {
                index.conversions.put(row.getUUID("From"), row.getUUID("To"));
            }
        }
        return index;
    }

    /** A position as the index keeps it (the block a worker stands on). */
    public static GlobalPos at(net.minecraft.world.entity.Entity e) {
        return GlobalPos.of(e.level().dimension(), BlockPos.containing(e.position()));
    }
}
