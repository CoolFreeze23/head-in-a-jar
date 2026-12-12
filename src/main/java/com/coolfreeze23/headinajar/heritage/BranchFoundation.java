package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Short masonry footings for the two rigid branch pieces. The template's lowest layer is its floor. */
public final class BranchFoundation extends StructureProcessor {
    private static final int MAX_GAP = 8;
    private static final DeferredRegister<StructureProcessorType<?>> TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, HeadInAJar.MOD_ID);
    private static final MapCodec<BranchFoundation> CODEC = MapCodec.unit(BranchFoundation::new);
    private static final Supplier<StructureProcessorType<BranchFoundation>> TYPE =
            TYPES.<StructureProcessorType<BranchFoundation>>register("branch_foundation", () -> () -> CODEC);

    private BranchFoundation() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return TYPE.get();
    }

    @Override
    public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos origin, BlockPos pivot,
            List<StructureBlockInfo> original, List<StructureBlockInfo> placed, StructurePlaceSettings settings) {
        // The engine passes the whole rotated piece once per chunk. Check the write box before even reading terrain.
        var bounds = settings.getBoundingBox();
        if (bounds == null) return placed;
        List<StructureBlockInfo> result = null;
        for (var floor : placed) {
            BlockPos at = floor.pos();
            if (at.getY() != origin.getY() || floor.state().isAir() || !bounds.isInside(at)) continue;
            for (int depth = 1; depth <= MAX_GAP + 1; depth++) {
                BlockPos below = at.below(depth);
                if (!bounds.isInside(below) || level.isOutsideBuildHeight(below)) break;
                BlockState state = level.getBlockState(below);
                if (state.isAir() || state.is(Blocks.SNOW) || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.WATER)) continue;
                // Anchor only on natural ground. Leave deep voids, lava, buried rooms and their contents alone.
                if (depth == 1 || !ground(state)) break;
                if (result == null) result = new ArrayList<>(placed);
                for (int i = depth - 1; i > 0; i--) {
                    var material = i == 1 ? Blocks.COBBLESTONE : i == depth - 1 ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE;
                    result.add(new StructureBlockInfo(at.below(i), material.defaultBlockState(), null));
                }
                break;
            }
        }
        // Let StructureTemplate perform the writes, under the same clipping and placement rules as the floor.
        return result == null ? placed : result;
    }

    private static boolean ground(BlockState state) {
        return !state.hasBlockEntity() && (state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY)
                || state.is(Blocks.SANDSTONE) || state.is(Blocks.SNOW_BLOCK));
    }
}
