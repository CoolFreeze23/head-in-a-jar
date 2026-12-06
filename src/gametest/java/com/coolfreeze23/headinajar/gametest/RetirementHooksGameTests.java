package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.Mascot;
import com.coolfreeze23.headinajar.copper.Pensions;
import com.coolfreeze23.headinajar.copper.Retirement;
import com.coolfreeze23.headinajar.copper.RustProofing;
import com.coolfreeze23.headinajar.copper.StatueFiles;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.4: the copper workforce's calls in the shared code (the Mascot's pace, morale and raffle, the Celebration's
 * strike rule, the pensions' strike count and their dawn) change nothing at a site with no statue, which is every site
 * in a game without the supplier: it plays as 0.8.3 did. Runs in both suites.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class RetirementHooksGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @GameTest(template = "platform")
    public static void aSiteWithNoStatueIsAsItWas(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "plain", FLOOR.south(5));
        BlockPos at = FLOOR.north(4);
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(at);
        c.setOwner(p);
        Mob cow = h.spawn(EntityType.COW, FLOOR.east(3));
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), cow), "setup: not hired: " + Refusals.lastDelivered(p));
        h.assertTrue(c.join(cow), "setup: the clock had no room");
        c.lastDawn = Staff.day(h.getLevel()) - 1;
        c.serverTick();
        h.assertValueEqual(c.lastDawn, Staff.day(h.getLevel()), "setup: the clock had no dawn");
        h.assertValueEqual(Mascot.week(c), -1, "a week with no Mascot");
        h.assertValueEqual(Mascot.speed(cow), 1f, "the pace with no Mascot");
        h.assertFalse(Mascot.celebrating(c), "a Celebration with no Mascot");
        StaffTable.Wage wage = new StaffTable.Wage(Items.WHEAT, null, 2);
        h.assertValueEqual(Mascot.raffle(c, wage), wage, "a wage with no Mascot");
        var f = Staff.of(cow);
        int before = f.morale;
        Mascot.morale(c, cow, f);
        h.assertValueEqual(f.morale, before, "morale at a dawn with no Mascot");
        h.assertValueEqual(Pensions.unpaid(c), 0, "unpaid pensions with no retirees");
        h.assertTrue(Pensions.retirees(c, h.getLevel()).isEmpty(), "retirees at a site with no statue");
        h.assertTrue(StatueFiles.inBox(h.getLevel(), Workforce.box(c.getBlockPos())).isEmpty(), "statues at a site with none");
        h.assertFalse(Retirement.retire(h.getLevel(), cow, f), "a cow retired");
        h.assertFalse(RustProofing.staffGolem(cow), "a cow is a staff golem");
        CompoundTag jade = new CompoundTag();
        RustProofing.jade(jade, cow);
        h.assertTrue(jade.isEmpty(), "Jade's rust-proofing on a cow");
        if (!Copper.present()) h.assertTrue(Pensions.wage().none(), "a pension in a game with no copper nugget");
        cow.discard();
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }
}
