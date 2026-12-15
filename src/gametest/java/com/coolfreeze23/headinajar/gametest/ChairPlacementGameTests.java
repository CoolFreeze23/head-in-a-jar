package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.client.ChairPlacementIntent;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Set;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ChairPlacementGameTests {
    private static final BlockPos AT = new BlockPos(7, 2, 7);

    @GameTest(template = "platform")
    public static void chairPreviewMatchesItemUseAndPatientLeft(GameTestHelper h) {
        var player = SawTableGameTests.player(h, AT.east(3));
        var chair = ModRegistry.SEPARATION_CHAIR.get();
        BlockPos seat = h.absolutePos(AT);
        h.setBlock(AT.below(), Blocks.DIRT);
        for (Direction look : Direction.Plane.HORIZONTAL) {
            player.setYRot(look.toYRot());
            boolean replace = look.getAxis() == Direction.Axis.X;
            InteractionHand hand = replace ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            if (replace) h.setBlock(AT, Blocks.SHORT_GRASS);
            BlockPos clicked = replace ? seat : seat.below();
            var hit = new BlockHitResult(Vec3.atBottomCenterOf(clicked.above()), Direction.UP, clicked, false);
            var item = new ItemStack(ModRegistry.SEPARATION_CHAIR_ITEM.get());
            player.setItemInHand(hand, item);
            var site = chair.preview(new BlockPlaceContext(player, hand, item, hit));
            h.assertTrue(site.fits() && site.pos().equals(seat), "wrong replacement cell " + look);
            h.assertValueEqual(site.pileContact(), seat.relative(look), "Pile should sit behind patient");
            BlockPos left = seat.relative(look.getClockWise());
            h.assertValueEqual(BlockPos.containing(SeparationChairBlockEntity.outlet(seat, site.facing())), left, "wrong tray side");
            player.gameMode.useItemOn(player, h.getLevel(), item, hand, hit);
            h.assertValueEqual(h.getBlockState(AT), site.state(), "real chair disagrees with preview " + look);
            h.setBlock(AT, Blocks.AIR);
        }
        SawTableGameTests.done(h, player);
    }

    @GameTest(template = "platform")
    public static void chairMarksOnlyAppearWhenUseCanReachTheChair(GameTestHelper h) {
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var pos = h.absolutePos(AT);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos.above()), Direction.UP, pos, false);
        player.setPos(Vec3.atBottomCenterOf(pos.north(2)));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModRegistry.SEPARATION_CHAIR_ITEM.get()));
        h.setBlock(AT, Blocks.DIRT);
        h.assertValueEqual(ChairPlacementIntent.hand(player, hit), InteractionHand.OFF_HAND, "ordinary offhand placement");
        for (var target : java.util.List.of(Blocks.CHEST, ModRegistry.GALVANIC_PILE.get(), Blocks.CRAFTING_TABLE)) {
            h.setBlock(AT, target);
            player.setShiftKeyDown(false);
            h.assertTrue(ChairPlacementIntent.hand(player, hit) == null, "use is taken by " + target);
            player.setShiftKeyDown(true);
            h.assertValueEqual(ChairPlacementIntent.hand(player, hit), InteractionHand.OFF_HAND, "sneak placement against " + target);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
        h.assertTrue(ChairPlacementIntent.hand(player, hit) == null, "main hand fitting takes priority");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.SEPARATION_CHAIR_ITEM.get()));
        h.assertValueEqual(ChairPlacementIntent.hand(player, hit), InteractionHand.MAIN_HAND, "main hand first");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void chairPreviewRespectsVanillaSwitchesAndIronTrapdoors(GameTestHelper h) {
        var player = SawTableGameTests.player(h, AT.east(3));
        h.setBlock(AT.below(), Blocks.STONE);
        var pos = h.absolutePos(AT);
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos.above()), Direction.UP, pos, false);
        var hand = InteractionHand.MAIN_HAND;
        for (var target : java.util.List.of(Blocks.OAK_FENCE_GATE, Blocks.OAK_TRAPDOOR, Blocks.COPPER_TRAPDOOR,
                Blocks.LEVER, Blocks.STONE_BUTTON, Blocks.IRON_TRAPDOOR)) {
            var state = target.defaultBlockState();
            var face = net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;
            if (state.hasProperty(face)) state = state.setValue(face, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR);
            h.setBlock(AT, state);
            var chair = new ItemStack(ModRegistry.SEPARATION_CHAIR_ITEM.get());
            player.setItemInHand(hand, chair);
            player.setShiftKeyDown(false);
            boolean ordinary = target == Blocks.IRON_TRAPDOOR;
            h.assertTrue(ordinary == (ChairPlacementIntent.hand(player, hit) == hand), "wrong click preview on " + target);
            player.gameMode.useItemOn(player, h.getLevel(), chair, hand, hit);
            h.assertTrue(ordinary == h.getBlockState(AT.above()).is(ModRegistry.SEPARATION_CHAIR.get()), "ordinary click on " + target);
            if (!ordinary) {
                player.setShiftKeyDown(true);
                h.assertValueEqual(ChairPlacementIntent.hand(player, hit), hand, "missing sneak preview on " + target);
                player.gameMode.useItemOn(player, h.getLevel(), chair, hand, hit);
                h.assertTrue(h.getBlockState(AT.above()).is(ModRegistry.SEPARATION_CHAIR.get()), "sneak click on " + target);
            }
            h.setBlock(AT.above(), Blocks.AIR);
            h.setBlock(AT, Blocks.AIR);
        }
        SawTableGameTests.done(h, player);
    }

    @GameTest(template = "platform")
    public static void chairMarksAllAndOnlyWorkingCells(GameTestHelper h) {
        h.setBlock(AT, ModRegistry.SEPARATION_CHAIR.get());
        var chair = (SeparationChairBlockEntity) h.getBlockEntity(AT);
        var level = h.getLevel();
        BlockPos seat = chair.getBlockPos(), front = seat.north(), left = seat.west();
        var cells = SeparationChairBlockEntity.workSpace(seat, Direction.NORTH);
        h.assertValueEqual(Set.copyOf(cells), Set.of(left, left.above(), seat.above(), front, front.above(),
                front.above(2), front.west().above(), front.west().above(2)), "working volume");
        h.setBlock(AT.south(), ModRegistry.GALVANIC_PILE.get());
        h.setBlock(AT.north().west(), Blocks.STONE);
        h.setBlock(AT.west().below(), Blocks.DIRT);
        h.setBlock(AT.west(), Blocks.SHORT_GRASS);
        h.assertTrue(SeparationChairBlockEntity.blockedAt(level, seat, Direction.NORTH) == null,
                "rear Pile, low corner and non-colliding plant must stay clear");
        for (BlockPos cell : cells) {
            level.setBlockAndUpdate(cell, Blocks.STONE_SLAB.defaultBlockState());
            h.assertTrue(SeparationChairBlockEntity.obstructed(level, cell)
                    && cell.equals(SeparationChairBlockEntity.blockedAt(level, seat, Direction.NORTH)), "missed slab at " + cell);
            h.assertTrue((chair.trayBlocked() != null) == (cell.equals(left) || cell.equals(left.above())), "wrong tray mark");
            level.setBlockAndUpdate(cell, Blocks.AIR.defaultBlockState());
        }
        h.succeed();
    }
}
