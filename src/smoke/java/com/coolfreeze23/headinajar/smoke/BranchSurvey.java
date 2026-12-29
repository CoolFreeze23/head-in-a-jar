package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

/** Evaluate fresh normal-world structure starts in memory. Never ask the running world for a chunk. */
final class BranchSurvey {
    private static final int FIRST_SEED = 10000;
    private static final int LAST_SEED = 10023;
    private static final int RADIUS = 1024;
    private static final ResourceKey<StructureSet> BRANCHES = ResourceKey.create(
            Registries.STRUCTURE_SET, HeadInAJar.id("branches"));

    private BranchSurvey() {}

    private record Candidate(ChunkPos chunk, BlockPos locate, long distanceSquared) {}

    static void run(ServerLevel level, List<String> report) {
        if (!(level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator)
                || !generator.stable(NoiseGeneratorSettings.OVERWORLD)
                || !(generator.getBiomeSource() instanceof MultiNoiseBiomeSource biomes)
                || !biomes.stable(MultiNoiseBiomeSourceParameterLists.OVERWORLD)) {
            throw new IllegalStateException("branchsurvey requires the normal Overworld preset");
        }
        var registries = level.registryAccess();
        var sets = registries.lookupOrThrow(Registries.STRUCTURE_SET);
        var branches = sets.getOrThrow(BRANCHES).value();
        if (!(branches.placement() instanceof RandomSpreadStructurePlacement spread)) {
            throw new IllegalStateException("Expected a random spread for headinajar:branches");
        }
        var heights = LevelHeightAccessor.create(level.getMinBuildHeight(), level.getHeight());
        var totals = new TreeMap<String, Integer>();
        int misses = 0;
        report.add("branchsurvey normal seeds=" + FIRST_SEED + ".." + LAST_SEED + " radius=" + RADIUS
                + " horizontal blocks from climate spawn target"
                + " to /locate coordinates. Valid starts only. Final player spawn, terrain access and loot untested.");
        for (long seed = FIRST_SEED; seed <= LAST_SEED; seed++) {
            var noise = RandomState.create(registries.asGetterLookup(), NoiseGeneratorSettings.OVERWORLD, seed);
            var state = ChunkGeneratorStructureState.createForNormal(noise, seed, biomes, sets);
            BlockPos spawn = noise.sampler().findSpawnPosition();
            String prefix = "branchsurvey seed=" + seed + " spawn=" + spawn.getX() + "," + spawn.getZ();
            boolean found = false;
            if (state.possibleStructureSets().stream().anyMatch(set -> set.is(BRANCHES))) {
                for (var candidate : candidates(state, spread, spawn)) {
                    String type = generate(level, heights, state, branches, candidate.chunk());
                    if (type == null) continue;
                    totals.merge(type, 1, Integer::sum);
                    report.add(prefix + " nearest=" + type + " at=" + candidate.locate().getX() + ","
                            + candidate.locate().getZ() + " distance="
                            + String.format(Locale.ROOT, "%.2f", Math.sqrt(candidate.distanceSquared())));
                    found = true;
                    break;
                }
            }
            if (!found) {
                misses++;
                report.add(prefix + " nearest=none within=" + RADIUS);
            }
        }
        int seeds = LAST_SEED - FIRST_SEED + 1;
        report.add("branchsurvey summary seeds=" + seeds + " hits=" + (seeds - misses) + " misses=" + misses + " nearest=" + totals);
    }

    private static List<Candidate> candidates(ChunkGeneratorStructureState state,
                                              RandomSpreadStructurePlacement spread, BlockPos spawn) {
        // One potential start per spread region. Include edge regions on either side of zero.
        int step = spread.spacing();
        var offset = spread.getLocatePos(new ChunkPos(0, 0));
        int x = spawn.getX() - offset.getX(), z = spawn.getZ() - offset.getZ();
        var results = new ArrayList<Candidate>();
        for (int rx = Math.floorDiv(x - RADIUS, 16 * step); rx <= Math.floorDiv(x + RADIUS, 16 * step); rx++) {
            for (int rz = Math.floorDiv(z - RADIUS, 16 * step); rz <= Math.floorDiv(z + RADIUS, 16 * step); rz++) {
                var chunk = spread.getPotentialStructureChunk(state.getLevelSeed(), rx * step, rz * step);
                var at = spread.getLocatePos(chunk);
                long dx = at.getX() - spawn.getX(), dz = at.getZ() - spawn.getZ();
                long squared = dx * dx + dz * dz;
                // Includes the structure set's exclusion zone around village placements.
                if (squared <= RADIUS * RADIUS && spread.isStructureChunk(state, chunk.x, chunk.z)) {
                    results.add(new Candidate(chunk, at, squared));
                }
            }
        }
        results.sort(Comparator.comparingLong(Candidate::distanceSquared));
        return results;
    }

    private static String generate(ServerLevel level, LevelHeightAccessor heights, ChunkGeneratorStructureState state,
                                   StructureSet branches, ChunkPos chunk) {
        // Same seed and weighted retries without replacement as ChunkGenerator.createStructures.
        var generator = level.getChunkSource().getGenerator();
        var random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureSeed(state.getLevelSeed(), chunk.x, chunk.z);
        var entries = new ArrayList<>(branches.structures());
        int weight = 0;
        for (var entry : entries) weight += entry.weight();
        while (!entries.isEmpty()) {
            int roll = random.nextInt(weight);
            int index = 0;
            while ((roll -= entries.get(index).weight()) >= 0) index++;
            var entry = entries.remove(index);
            weight -= entry.weight();
            var structure = entry.structure().value();
            var start = structure.generate(level.registryAccess(), generator, generator.getBiomeSource(),
                    state.randomState(), level.getStructureManager(), state.getLevelSeed(), chunk, 0, heights,
                    structure.biomes()::contains);
            if (start.isValid()) return entry.structure().unwrapKey().orElseThrow().location().getPath();
        }
        return null;
    }
}
