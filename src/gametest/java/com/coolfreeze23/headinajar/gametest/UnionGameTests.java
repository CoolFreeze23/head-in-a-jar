package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlock;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.copper.Automation;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.Scab;
import com.coolfreeze23.headinajar.copper.Wellness;
import com.coolfreeze23.headinajar.item.ClipboardItem;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.SiteState;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.work.Order;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * The union and the copper golem (0.8.4) where there are no copper golems: a lightning rod is a block like any other to
 * the Clipboard (a corner, as before), nothing is counted, no morale is lost at dawn, nobody crosses a picket line and
 * the Roster has no notes. With the supplier these pass at once (its own suite covers them).
 * {@code platform32}: 32 x 10 x 32, the floor's top at helper y 5.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class UnionGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 16);

    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void withoutCopperGolemsTheUnionIsAsBefore(GameTestHelper h) {
        if (Copper.present()) {
            h.succeed();
            return;
        }
        ServerPlayer p = TestPlayers.at(h, "union", new BlockPos(16, 6, 22));
        h.setBlock(CLOCK, WorkRegistry.TIME_CLOCK.get().defaultBlockState().setValue(TimeClockBlock.FACING, Direction.SOUTH));
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(CLOCK);
        c.timeOverride = 12000;
        c.setOwner(p);
        c.registerSite();
        ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, board);
        click(h, p, board, h.absolutePos(CLOCK));
        BlockPos rod = h.absolutePos(CLOCK.offset(0, 0, -6));
        h.setBlock(CLOCK.offset(0, 0, -6), Blocks.LIGHTNING_ROD);
        h.assertTrue(!Wellness.isRod(h.getLevel(), rod), "a rod is a Wellness Point with no copper golems");
        h.assertTrue(click(h, p, board, rod), "the Clipboard refused a rod");
        h.assertTrue(Order.of(board).corner().filter(rod::equals).isPresent(), "the rod is not a corner as before: " + Order.of(board));
        h.assertTrue(Wellness.points(h.getLevel(), c.getBlockPos()).isEmpty() && !Memos.sent(p, Memos.Memo.WELLNESS), "a Wellness Point was marked");
        // nobody crosses, nothing counted, no morale lost, no notes on the Roster
        Mob cow = h.spawnWithNoFreeWill(EntityType.COW, CLOCK.offset(3, 0, 3));
        h.assertTrue(!Scab.mayCross(cow) && Scab.chantLine(cow, 0) == -1, "a cow crosses the picket line");
        StaffFile f = new StaffFile();
        f.morale = 50;
        Automation.dawn(h.getLevel(), cow.position(), f);
        h.assertTrue(f.morale == 50, "morale lost to automation: " + f.morale);
        h.assertTrue(Automation.count(c) == 0 && SiteState.withNotes(c, List.of()).isEmpty(), "the Roster has notes");
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static boolean click(GameTestHelper h, ServerPlayer p, ItemStack board, BlockPos abs) {
        return ClipboardItem.mark(p, h.getLevel(), board, abs, Direction.UP, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
    }
}
