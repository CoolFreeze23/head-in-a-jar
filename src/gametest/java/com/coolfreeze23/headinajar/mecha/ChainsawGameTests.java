package com.coolfreeze23.headinajar.mecha;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Set;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ChainsawGameTests {
    @GameTest(template = "platform")
    public static void chainsawKeepsBranchReachedByTwoPaths(GameTestHelper h) {
        BlockPos trunk = new BlockPos(7, 2, 7);
        BlockPos top = trunk.above();
        BlockPos branch = top.east();
        h.setBlock(trunk, Blocks.OAK_LOG);
        h.setBlock(top, Blocks.OAK_LOG);
        h.setBlock(branch, Blocks.OAK_LOG);

        // Both the trunk and its top enqueue the branch before the first visit.
        Set<BlockPos> found = MechaLogic.tree(h.getLevel(), h.absolutePos(trunk));
        Set<BlockPos> expected = Set.of(h.absolutePos(trunk), h.absolutePos(top), h.absolutePos(branch));
        h.assertTrue(found.equals(expected), "Expected logs " + expected + ", found " + found);
        h.succeed();
    }
}
