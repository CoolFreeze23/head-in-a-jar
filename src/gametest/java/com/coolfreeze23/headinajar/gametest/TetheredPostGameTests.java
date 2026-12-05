package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.JobCardItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.work.Movers;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.Tether;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerPaths;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * 0.8.3, 3.22 the Tethered Post (with or without the supplier): a worker tied to a fence knot inside its own site works
 * within 5 blocks of it: a walk to a stop farther off is refused with its line, a walk within reach goes, a patrol's
 * random point stays within reach; the lead does not walk it back to the knot. Off its site, on a detail, or tied to a
 * knot outside the site, the lead is just a lead. {@code platform32}: 32 x 10 x 32, the floor's top at helper y 5,
 * creatures at y 6.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class TetheredPostGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 4);

    private static ServerPlayer boss(GameTestHelper h) {
        return TestPlayers.at(h, "Post", new BlockPos(1, 6, 1));
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner) {
        h.setBlock(CLOCK, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(CLOCK.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(CLOCK);
        c.setOwner(owner);
        return c;
    }

    private static Cow worker(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity c, BlockPos at) {
        Cow cow = h.spawn(EntityType.COW, at);
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), cow), "setup: hire: " + Refusals.lastDelivered(p));
        h.assertTrue(c.join(cow), "setup: the clock had no room");
        StaffFile f = Staff.of(cow);
        f.paidThrough = Staff.day(h.getLevel()) + 10;
        cow.setData(ModRegistry.STAFF, f);
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(Order.EMPTY.withClock(c.site()).withJob(WorkTable.HAULING).withStops(List.of()).withAreas(List.of()), "Post", 0));
        h.assertTrue(JobCardItem.give(p, card, cow), "setup: the card: " + Refusals.lastDelivered(p));
        WorkerData d = Workforce.data(cow);
        d.shift = WorkerData.Shift.REDSTONE;
        d.state = WorkerData.State.ON_JOB;
        return cow;
    }

    private static LeashFenceKnotEntity post(GameTestHelper h, BlockPos at) {
        h.setBlock(at, Blocks.OAK_FENCE);
        return LeashFenceKnotEntity.getOrCreateKnot(h.getLevel(), h.absolutePos(at));
    }

    /** Within 5 of the knot it works; a stop farther off is refused ("Some have a line."); its patrol stays in reach. */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void aTetheredWorkerWorksWithinFiveOfItsPost(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = clock(h, p);
        Cow cow = worker(h, p, c, new BlockPos(16, 6, 16));
        BlockPos fence = new BlockPos(16, 6, 14);
        cow.setLeashedTo(post(h, fence), true);
        WorkerData d = Workforce.data(cow);
        h.runAfterDelay(10, () -> {
            BlockPos knot = h.absolutePos(fence);
            h.assertValueEqual(Tether.knot(cow, d), knot, "it is not on its post");
            AABB site = Workforce.box(c.getBlockPos());
            WorkerPaths.Result far = WorkerPaths.go(cow, d, h.absolutePos(new BlockPos(16, 6, 24)), 1.0, site, false);
            h.assertValueEqual(far, WorkerPaths.Result.FAILED, "a walk 10 from the post");
            h.assertValueEqual(d.status, "staff.headinajar.say.tethered", "its line");
            d.lastPath = Long.MIN_VALUE / 2;
            WorkerPaths.Result near = WorkerPaths.go(cow, d, h.absolutePos(new BlockPos(18, 6, 17)), 1.0, site, false);
            h.assertTrue(near != WorkerPaths.Result.FAILED, "a walk 3 from the post was refused");
            for (int i = 0; i < 12; i++) {
                BlockPos at = Movers.randomPoint(cow, site);
                h.assertTrue(at == null || Tether.reaches(knot, at), "a patrol point out of reach: " + at);
            }
            d.state = WorkerData.State.DETAIL;
            h.assertTrue(Tether.knot(cow, d) == null, "on a detail it is tethered");
            d.state = WorkerData.State.ON_JOB;
            done(h, p);
        });
    }

    /** A knot outside its site is no post; nor is a player's hand. */
    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void aKnotOffSiteIsJustALead(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = clock(h, p);
        Cow cow = worker(h, p, c, new BlockPos(16, 6, 27));
        cow.setLeashedTo(post(h, new BlockPos(16, 6, 25)), true);
        Cow led = worker(h, p, c, new BlockPos(4, 6, 8));
        led.setLeashedTo(p, true);
        h.runAfterDelay(5, () -> {
            h.assertTrue(cow.isLeashed() && Tether.knot(cow) == null, "a knot 21 from the clock is a post");
            h.assertTrue(led.isLeashed() && Tether.knot(led) == null, "a player's lead is a post");
            done(h, p);
        });
    }

    /** The lead does not walk a tethered worker back to the knot; off its site it does, as vanilla. */
    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void theLeadLetsATetheredWorkerWalk(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = clock(h, p);
        Cow cow = worker(h, p, c, new BlockPos(16, 6, 16));
        LeashFenceKnotEntity knot = post(h, new BlockPos(16, 6, 12));
        cow.setLeashedTo(knot, true);
        h.runAfterDelay(5, () -> {
            BlockPos spot = h.absolutePos(new BlockPos(19, 6, 17));
            cow.getNavigation().moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 1.0);
            BlockPos aimed = cow.getNavigation().getTargetPos();
            cow.closeRangeLeashBehaviour(knot);
            h.assertValueEqual(cow.getNavigation().getTargetPos(), aimed, "the lead walked a tethered worker back to its post");
            Workforce.data(cow).state = WorkerData.State.OFF_SITE;
            cow.closeRangeLeashBehaviour(knot);
            BlockPos now = cow.getNavigation().getTargetPos();
            h.assertTrue(now == null || !now.equals(aimed), "off site the lead did not lead");
            Workforce.data(cow).state = WorkerData.State.ON_JOB;
            done(h, p);
        });
    }
}
