package com.coolfreeze23.headinajar.smoke;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;

import static com.coolfreeze23.headinajar.smoke.BranchVisit.local;

/** Measure the rotated, naturally generated piece in situ. Never place a block, open a barrel or teleport the player. */
final class BranchTerrain {
    private BranchTerrain() {}

    static String measure(ServerLevel level, String name, PoolElementStructurePiece piece, BlockPos barrel, BlockPos gravel) {
        boolean office = name.equals("field_office");
        var origin = piece.getPosition();
        var centre = local(piece, office ? 6 : 3, 1, office ? 5 : 2);
        String biome = level.getBiome(centre).unwrapKey().orElseThrow().location().getPath();
        int footings = 0, gaps = 0, deepest = 0, water = 0, trees = 0, snow = 0;
        int min = 12, max = -12, piers = 0;
        StringBuilder intrusions = new StringBuilder();
        int width = office ? 13 : 7, depth = office ? 11 : 6;
        for (int x = -1; x <= width; x++) {
            for (int z = -1; z <= depth; z++) {
                BlockPos at = local(piece, x, 0, z);
                // Relief in the one-block perimeter, excluding the canopy, snow layers and liquids.
                if (x == -1 || x == width || z == -1 || z == depth) {
                    int y = 12;
                    for (; y > -12; y--) {
                        BlockPos sample = at.above(y);
                        var state = level.getBlockState(sample);
                        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(Blocks.SNOW)) continue;
                        if (!state.getCollisionShape(level, sample).isEmpty()) break;
                    }
                    min = Math.min(min, y);
                    max = Math.max(max, y);
                    continue;
                }
                boolean floor = office ? x >= 1 && x <= 11 && z <= 9 && (z >= 2 || x <= 6)
                        : z == 0 || (x >= 1 && x <= 5 ? z <= 4 : z <= 3);
                if (!floor) continue;
                footings++;
                if (level.getBlockState(at.below()).is(Blocks.COBBLESTONE)) piers++;
                int gap = 0;
                while (gap < 12) {
                    BlockPos below = at.below(gap + 1);
                    if (!level.getBlockState(below).getCollisionShape(level, below).isEmpty()) break;
                    gap++;
                }
                if (gap > 0) gaps++;
                deepest = Math.max(deepest, gap);
                for (int y = 1; y <= 3; y++) {
                    var state = level.getBlockState(at.above(y));
                    if (!state.getFluidState().isEmpty()) water++;
                    if (state.is(Blocks.SNOW)) snow++;
                    if (state.is(BlockTags.LEAVES) || (state.is(BlockTags.LOGS) && !state.is(Blocks.STRIPPED_SPRUCE_LOG))) {
                        trees++;
                        if (trees <= 8) intrusions.append(x).append(',').append(y).append(',').append(z).append(';');
                    }
                }
            }
        }

        boolean supplied = level.getBlockEntity(barrel) instanceof BarrelBlockEntity box && box.getLootTable() != null;
        boolean supported = level.getBlockState(gravel.below()).is(Blocks.COARSE_DIRT);
        boolean exposed = level.getBlockEntity(gravel) instanceof BrushableBlockEntity dig
                && dig.saveWithoutMetadata(level.registryAccess()).getString("LootTable").equals("headinajar:archaeology/branch_records")
                && clear(level, gravel.above()) && !level.getBlockState(gravel.above()).is(Blocks.SNOW);
        boolean barrelAccess = stand(level, local(piece, office ? 9 : 5, 1, office ? 6 : 2));
        boolean brushAccess = stand(level, local(piece, office ? 3 : 0, 1, office ? 6 : 2));
        int paths = 0;
        for (int x : office ? new int[]{3, 4} : new int[]{0, 6}) {
            boolean walk = true;
            for (int z = 0; z <= 2; z++) walk &= stand(level, local(piece, x, 1, z));
            if (walk) paths++;
        }
        int windows = 0;
        if (office) for (int x = 7; x <= 10; x++) if (clear(level, local(piece, x, 2, 1))) windows++;
        boolean usable = supplied && supported && exposed && barrelAccess && brushAccess
                && paths == 2 && (!office || windows > 0);
        return (usable ? "terrain " : "EXCEPTION terrain ") + name + " at " + origin.toShortString() + " " + piece.getRotation()
                + " biome=" + biome + " relief=" + min + ".." + max + " gaps=" + gaps + "/" + footings + " maxGap=" + deepest
                + " piers=" + piers + " fluid=" + water + " foliage=" + trees + " snow=" + snow
                + (trees > 0 ? " foliageXYZ=" + intrusions : "") + " paths=" + paths + (office ? " window=" + windows + "/4" : "")
                + " stocked=" + supplied + " supported=" + supported + " exposed=" + exposed
                + " barrelAccess=" + barrelAccess + " brushAccess=" + brushAccess;
    }

    private static boolean stand(ServerLevel level, BlockPos feet) {
        return clear(level, feet) && clear(level, feet.above()) && !clear(level, feet.below())
                && level.getFluidState(feet.below()).isEmpty();
    }

    private static boolean clear(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
    }
}
