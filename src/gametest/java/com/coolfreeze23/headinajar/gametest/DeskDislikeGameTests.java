package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class DeskDislikeGameTests {
    @GameTest(template = "platform32")
    public static void blazeRemembersWaterUntilTheNextDawn(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos desk = new BlockPos(16, 6, 16);
        h.setBlock(desk.above(2), Blocks.STONE); // Keep rain out of the test.
        h.setBlock(desk, ModRegistry.JARRED_HEAD_BLOCK.get());
        var head = (JarredHeadBlockEntity) h.getBlockEntity(desk);
        head.becomes(EntityType.BLAZE, new CompoundTag());
        var file = Staff.create(level.getServer(), level, EntityType.BLAZE);
        file.morale = 70; // Above the lunch bonus cap on both mornings.
        head.setStaff(file);
        head.setBowl(JarredHeadBlockEntity.BOWL);

        h.setBlock(desk.east(), Blocks.WATER);
        DeskJobs.runPass(level, head);
        DeskJobs.runPass(level, head);
        h.setBlock(desk.east(), Blocks.AIR);
        DeskJobs.runPass(level, head);
        h.assertTrue((head.disliked & DeskJobs.bit("water")) != 0, "A dry pass erased or missed the earlier water exposure");
        h.assertTrue(file.morale == 70, "A dislike should affect morale only at dawn");

        DeskJobs.dawn(level, head.getBlockPos(), head, file);
        h.assertTrue(file.morale == 65, "Repeated water exposure should cost five morale at dawn");
        h.assertTrue(head.disliked == 0, "Dawn should clear the day's observations");
        DeskJobs.dawn(level, head.getBlockPos(), head, file);
        h.assertTrue(file.morale == 65, "Yesterday's water should not count again");
        h.succeed();
    }
}
