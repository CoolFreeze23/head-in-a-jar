package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.TimeClockBlock;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 0.8.2 regressions for wide workers at the Time Clock and the order of a sniffer's reports. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ReleaseEightTwoGameTests {
    /**
     * A worker wider than a block (a sniffer, 1.9) stands beside its Time Clock, never on it: every spot it is sent to
     * at the clock (the punch, the queue, the line) keeps its box off the clock, within the clock's reach. A worker a
     * block wide keeps the spot as it was.
     */
    @GameTest(template = "platform")
    public static void aWideWorkerStandsBesideItsClockNotOnIt(GameTestHelper h) {
        BlockPos at = new BlockPos(7, 2, 7);
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get().defaultBlockState().setValue(TimeClockBlock.FACING, Direction.SOUTH));
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(at);
        Sniffer sniffer = h.spawn(EntityType.SNIFFER, at.east(5));
        Cow cow = h.spawn(EntityType.COW, at.west(5));
        BlockPos clock = c.getBlockPos();
        Vec3 centre = Vec3.atCenterOf(clock);
        // before 0.8.2 the punch spot was the cell in front of the clock, which a sniffer centred there covers
        h.assertTrue(Shifts.covers(sniffer, Shifts.punchSpot(c), clock), "setup: the old punch spot does not cover the clock");
        java.util.List<BlockPos> spots = new java.util.ArrayList<>();
        spots.add(Shifts.punchSpot(c, sniffer));
        for (int i = 0; i < 10; i++) spots.add(Shifts.clear(sniffer, c, Shifts.lineSpot(c, i)));
        for (BlockPos s : spots) {
            h.assertTrue(!Shifts.covers(sniffer, s, clock), "the sniffer would stand on its clock at " + s);
            double dx = s.getX() + 0.5 - centre.x, dz = s.getZ() + 0.5 - centre.z;
            h.assertTrue(Math.sqrt(dx * dx + dz * dz) <= TimeClockBlockEntity.PUNCH_REACH, "a spot out of the clock's reach: " + s);
        }
        h.assertValueEqual(Shifts.punchSpot(c, cow), Shifts.punchSpot(c), "a cow's punch spot");
        sniffer.discard();
        cow.discard();
        h.succeed();
    }

    private static final BlockPos C = new BlockPos(16, 6, 16);

    /** A sniffer head in a Reinforced jar, placed and fed: the big head in a big jar, which has its snug fit to say. */
    private static JarredHeadBlockEntity snugSniffer(GameTestHelper h, ServerPlayer p) {
        ItemStack item = JarredHeadItem.of(EntityType.SNIFFER.create(h.getLevel()));
        h.setBlock(C, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity head = (JarredHeadBlockEntity) h.getBlockEntity(C);
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putString("Jar", "headinajar:reinforced_life_support_jar");
        head.load(tag);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModFluids.BROTH.bucket.get()));
        BlockPos pos = head.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        return head;
    }

    private static boolean said(JarredHeadBlockEntity head, String what) {
        String at = head.getBlockPos().toShortString() + "|" + what;
        return DeskJobs.said().stream().anyMatch(s -> s.equals(at) || s.startsWith(at + "|"));
    }

    /**
     * A newly placed sniffer head with someone to report says its Talent Scout report on the first ring; "It is a snug
     * fit." waits for a ring with nothing to report.
     */
    @GameTest(template = "platform32", timeoutTicks = 100, batch = "rel82_snug_scout")
    public static void aNewSnifferHeadReportsBeforeItsSnugFit(GameTestHelper h) {
        ServerPlayer p = TestPlayers.protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = snugSniffer(h, p);
        h.assertTrue(HeadSpeak.snug(EntityType.SNIFFER, head.record(), head.jar()) && !head.snug, "setup: the head has no snug fit to say");
        h.assertTrue(head.fed(), "setup: the head is not fed");
        Mob fox = h.spawn(EntityType.FOX, C.north(10));
        fox.setNoAi(true);
        head.rungAt = Long.MIN_VALUE / 2;
        DeskJobs.ring(h.getLevel(), head, p);
        h.assertTrue(said(head, "scout.unfiled"), "the first ring did not report the fox");
        h.assertFalse(said(head, "snug") || head.snug, "the snug fit came before the report");
        fox.discard();
        head.rungAt = Long.MIN_VALUE / 2;
        DeskJobs.ring(h.getLevel(), head, p);
        h.assertTrue(head.snug && said(head, "snug"), "with nothing to report, the snug fit did not come");
        TestPlayers.done(h, p);
    }
}
