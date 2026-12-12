package com.coolfreeze23.headinajar.form;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Relay Masts and Signal Jammers, with an energy snapshot so they keep working (and running down) while their chunk
 * is unloaded: a station counts as powered until its stored energy would have run out at its drain rate.
 */
public final class RelayRegistry extends SavedData {
    public enum Kind { MAST, JAMMER }

    public record Station(Kind kind, ResourceKey<Level> dimension, BlockPos pos, int radius, UUID owner, int energy, long time, int drain) {
        public boolean powered(long now) {
            return energy > 0 && (drain <= 0 || now <= time || now - time <= (energy - 1L) / drain);
        }
    }

    private static final String NAME = "headinajar_relays";
    private final ListTag unreadable = new ListTag();
    private final Map<ResourceKey<Level>, Network> networks = new HashMap<>();

    /** Positions and the nearby cells to inspect are independent of power. Never retain all pairwise edges
     * for a dense room of masts. Resolve the latest energy and the expiry for each query. */
    record Mast(BlockPos pos, Vec3 at, int radius, List<List<Integer>> nearby) {
    }

    static final class Network {
        final Map<BlockPos, Station> masts = new HashMap<>(), jammers = new HashMap<>();
        private Mast[] graph;

        private record Cell(int x, int y, int z) {
            static Cell of(BlockPos p, int width) {
                return new Cell(Math.floorDiv(p.getX(), width), Math.floorDiv(p.getY(), width), Math.floorDiv(p.getZ(), width));
            }
        }

        Mast[] graph() {
            if (graph != null) return graph;
            // Width covers the longest possible hop, including bonuses. Only the adjacent 26 cells and
            // the current cell can hold a neighbour. Every candidate list is shared by all masts in the cell.
            int width = Math.max(1, masts.values().stream().mapToInt(Station::radius).max().orElse(1));
            Map<Cell, List<Integer>> cells = new HashMap<>();
            var sorted = masts.keySet().stream().sorted().toList();
            for (int i = 0; i < sorted.size(); i++)
                cells.computeIfAbsent(Cell.of(sorted.get(i), width), k -> new ArrayList<>()).add(i);
            graph = new Mast[sorted.size()];
            cells.forEach((cell, indices) -> {
                List<List<Integer>> nearby = new ArrayList<>();
                for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
                    var bucket = cells.get(new Cell(cell.x + x, cell.y + y, cell.z + z));
                    if (bucket != null) nearby.add(bucket);
                }
                for (int i : indices) {
                    BlockPos p = sorted.get(i);
                    graph[i] = new Mast(p, Vec3.atCenterOf(p).add(0, 1, 0), masts.get(p).radius(), nearby);
                }
            });
            return graph;
        }

        Station put(Station s) {
            if (s.kind == Kind.MAST) {
                jammers.remove(s.pos);
                Station previous = masts.put(s.pos, s);
                if (previous == null || previous.radius != s.radius) graph = null;
                return previous;
            }
            if (masts.remove(s.pos) != null) graph = null;
            return jammers.put(s.pos, s);
        }

        boolean remove(BlockPos pos) {
            if (masts.remove(pos) == null) return jammers.remove(pos) != null;
            graph = null;
            return true;
        }
    }

    Network network(ResourceKey<Level> dimension) {
        return networks.get(dimension);
    }

    public static RelayRegistry get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(RelayRegistry::new, RelayRegistry::load, null), NAME);
    }

    public void put(Station station) {
        Station old = networks.computeIfAbsent(station.dimension, k -> new Network()).put(station);
        // A refill can keep the buffer constant but move its expiry forward.
        if (old == null || old.energy != station.energy || old.radius != station.radius || old.drain != station.drain
                || !java.util.Objects.equals(old.owner, station.owner) || old.time != station.time && station.energy > 0) setDirty();
    }

    public void remove(ResourceKey<Level> dim, BlockPos pos) {
        Network n = network(dim);
        if (n != null && n.remove(pos)) {
            if (n.masts.isEmpty() && n.jammers.isEmpty()) networks.remove(dim);
            setDirty();
        }
    }

    public List<Station> powered(Kind kind, ResourceKey<Level> dim, long now) {
        Network n = network(dim);
        if (n == null) return List.of();
        var stations = kind == Kind.MAST ? n.masts : n.jammers;
        if (stations.isEmpty()) return List.of();
        List<Station> out = new ArrayList<>();
        for (Station s : stations.values()) if (s.powered(now)) out.add(s);
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = unreadable.copy();
        for (Network n : networks.values()) {
            write(list, n.masts);
            write(list, n.jammers);
        }
        tag.put("stations", list);
        return tag;
    }

    private static void write(ListTag list, Map<BlockPos, Station> stations) {
        for (Station s : stations.values()) {
            CompoundTag t = new CompoundTag();
            t.putString("kind", s.kind().name());
            t.putString("dim", s.dimension().location().toString());
            t.putLong("pos", s.pos().asLong());
            t.putInt("radius", s.radius());
            if (s.owner() != null) t.putUUID("owner", s.owner());
            t.putInt("energy", s.energy());
            t.putLong("time", s.time());
            t.putInt("drain", s.drain());
            list.add(t);
        }
    }

    private static RelayRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        RelayRegistry r = new RelayRegistry();
        RegistryRows.read(tag, NAME, "stations", r.unreadable, t -> {
            if (!t.contains("pos", Tag.TAG_LONG) || t.getString("dim").isBlank() || t.contains("owner") && !t.hasUUID("owner"))
                throw new IllegalArgumentException("Invalid station position, dimension or owner");
            Station s = new Station(Kind.valueOf(t.getString("kind")), ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("dim"))),
                    BlockPos.of(t.getLong("pos")), t.getInt("radius"), t.hasUUID("owner") ? t.getUUID("owner") : null,
                    t.getInt("energy"), t.getLong("time"), t.getInt("drain"));
            if (s.radius <= 0 || s.drain <= 0 || s.energy < 0 || s.time < 0) throw new IllegalArgumentException("Invalid station snapshot");
            r.networks.computeIfAbsent(s.dimension, k -> new Network()).put(s);
        });
        return r;
    }
}
