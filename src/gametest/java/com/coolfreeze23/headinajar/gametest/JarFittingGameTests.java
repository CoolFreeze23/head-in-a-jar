package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.JarFitting;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class JarFittingGameTests {
    @GameTest(template = "platform")
    public static void aFittingBorrowsNothingAndLeavesTheTableFree(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 2, 4);
        h.setBlock(at, Blocks.CRAFTING_TABLE);
        BlockPos table = h.absolutePos(at);
        Vec3 top = Vec3.atBottomCenterOf(table.above());
        var hit = new BlockHitResult(top, Direction.UP, table, false);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(top.add(0, -1, 2));
        ItemStack jar = new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, jar.copy());
        h.assertTrue(JarFitting.tryOn(player, hit) == null, "ordinary crafting was intercepted");
        player.setShiftKeyDown(true);
        h.assertTrue(JarFitting.tryOn(player, BlockHitResult.miss(top, Direction.UP, table)) == null, "a miss counted as a hit");
        var fitting = JarFitting.tryOn(player, hit);
        h.assertTrue(fitting != null && fitting.visibleTo(player), "no fitting on a clear table");
        player.setShiftKeyDown(false);
        player.tickCount += JarFitting.TICKS - 1;
        h.assertTrue(fitting.visibleTo(player), "standing up ended the fitting early");
        player.tickCount++;
        h.assertFalse(fitting.visibleTo(player), "the preview outlived its six seconds");
        h.assertTrue(ItemStack.matches(jar, player.getMainHandItem()), "the fitting changed the jar");
        h.assertBlockPresent(Blocks.CRAFTING_TABLE, at);
        h.assertTrue(h.getLevel().isEmptyBlock(table.above()), "the fitting placed a block");

        player.setShiftKeyDown(true);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModRegistry.COMPACT_JAR.get()));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
        h.assertTrue(JarFitting.tryOn(player, hit) == null, "the off-hand jar took a torch placement");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var compact = JarFitting.tryOn(player, hit);
        h.assertTrue(compact != null && compact.jar().compact(), "wrong off-hand fitting");
        h.setBlock(at.above(), Blocks.STONE);
        h.assertTrue(!compact.visibleTo(player) && JarFitting.tryOn(player, hit) == null, "a covered table kept the preview");
        h.setBlock(at.above(), Blocks.AIR);
        player.getData(ModRegistry.JAR_STATE).setForm(Form.LINKED);
        h.assertTrue(JarFitting.tryOn(player, hit) == null, "a second head appeared for a linked body");
        h.succeed();
    }
}
