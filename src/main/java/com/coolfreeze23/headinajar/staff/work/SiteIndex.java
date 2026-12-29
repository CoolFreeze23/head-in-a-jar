package com.coolfreeze23.headinajar.staff.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Head Office's register of sites in one dimension (saved in that level's own storage as {@code headinajar_sites}):
 * every Time Clock's position and owner. It is what the spacing between clocks is checked against, where an awaiting
 * worker looks for a clock, and what {@code /headoffice staff list} reads. Nothing in it loads a chunk: a clock is only
 * ever read through {@link Sites#clock}, which looks only at loaded ones.
 */
public final class SiteIndex extends SavedData {
    private static final String NAME = "headinajar_sites";

    /** One registered site. */
    public record Site(BlockPos pos, UUID owner, String ownerName) {
    }

    private final Map<Long, Site> sites = new LinkedHashMap<>();
    // A radius of at most 16 reaches this chunk and its eight neighbours. Index that footprint
    // once per change so an idle worker needs only one lookup, including a cheap miss.
    private final Map<UUID, Map<Long, Map<Long, Site>>> nearby = new java.util.HashMap<>();

    private void index(Site site, boolean insert) {
        if (site == null || site.owner == null) return;
        var chunks = nearby.computeIfAbsent(site.owner, k -> new java.util.HashMap<>());
        long key = site.pos.asLong();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                long chunk = net.minecraft.world.level.ChunkPos.asLong((site.pos.getX() >> 4) + x, (site.pos.getZ() >> 4) + z);
                if (insert) chunks.computeIfAbsent(chunk, k -> new LinkedHashMap<>()).put(key, site);
                else {
                    var bucket = chunks.get(chunk);
                    if (bucket == null) continue;
                    bucket.remove(key);
                    if (bucket.isEmpty()) chunks.remove(chunk);
                }
            }
        }
        if (chunks.isEmpty()) nearby.remove(site.owner);
    }

    public static SiteIndex get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(SiteIndex::new, SiteIndex::load, null), NAME);
    }

    public List<Site> all() {
        return List.copyOf(sites.values());
    }

    public Site at(BlockPos pos) {
        return sites.get(pos.asLong());
    }

    /** A clock placed (or found on its first load): registered, or its owner brought up to date. */
    public void add(BlockPos pos, UUID owner, String ownerName) {
        Site was = sites.get(pos.asLong());
        Site now = new Site(pos.immutable(), owner, ownerName == null ? "" : ownerName);
        if (now.equals(was)) return;
        if (was != null && !java.util.Objects.equals(was.owner, owner)) index(was, false);
        sites.put(pos.asLong(), now);
        index(now, true);
        setDirty();
    }

    public void remove(BlockPos pos) {
        Site old = sites.remove(pos.asLong());
        if (old != null) {
            index(old, false);
            setDirty();
        }
    }

    /**
     * The nearest other clock too close to {@code pos} for a new one: within {@code spacing} blocks on both x and z (the
     * Chebyshev distance on the level; any height), or null.
     */
    public Site tooClose(BlockPos pos, int spacing) {
        Site best = null;
        int bestD = Integer.MAX_VALUE;
        for (Site s : sites.values()) {
            if (s.pos.equals(pos)) continue;
            int d = Math.max(Math.abs(s.pos.getX() - pos.getX()), Math.abs(s.pos.getZ() - pos.getZ()));
            if (d <= spacing && d < bestD) {
                best = s;
                bestD = d;
            }
        }
        return best;
    }

    /** The clocks of {@code owner} whose site box holds {@code at}, nearest first. */
    public List<Site> around(BlockPos at, UUID owner) {
        var chunks = nearby.get(owner);
        if (chunks == null) return List.of();
        var candidates = chunks.get(net.minecraft.world.level.ChunkPos.asLong(at));
        if (candidates == null) return List.of();
        List<Site> out = new ArrayList<>();
        for (Site s : candidates.values()) if (Workforce.inBox(s.pos, at)) out.add(s);
        if (out.size() > 1) out.sort(Comparator.comparingDouble(s -> s.pos.distSqr(at)));
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Site s : sites.values()) {
            CompoundTag t = new CompoundTag();
            t.putLong("Pos", s.pos.asLong());
            if (s.owner != null) t.putUUID("Owner", s.owner);
            t.putString("OwnerName", s.ownerName);
            list.add(t);
        }
        tag.put("Sites", list);
        return tag;
    }

    private static SiteIndex load(CompoundTag tag, HolderLookup.Provider registries) {
        SiteIndex index = new SiteIndex();
        for (Tag t : tag.getList("Sites", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            BlockPos pos = BlockPos.of(c.getLong("Pos"));
            index.sites.put(pos.asLong(), new Site(pos, c.hasUUID("Owner") ? c.getUUID("Owner") : null, c.getString("OwnerName")));
        }
        for (Site site : index.sites.values()) index.index(site, true);
        return index;
    }
}
