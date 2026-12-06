package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.copper.Archive;
import com.coolfreeze23.headinajar.copper.PettyCash;
import com.coolfreeze23.headinajar.copper.RecordsClerk;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.4, the heads' rules that need nothing of the supplier's: the Petty Cash Tin's clock, a retired Records Clerk's
 * rate at the Cerebral Array (read from its record alone), and leave from the Archive (4.4) on any head's item: the mark,
 * the file, the memo, the return with no dawn owed, a clerk's copper clock moved on by the time away, and a head placed
 * on a plinth still marked. The shelves themselves are {@link SuppliedCopperHeadsGameTests}'.
 * {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CopperHeadsGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    static ItemStack headItem(String type, CompoundTag entity) {
        ItemStack s = new ItemStack(ModRegistry.JARRED_HEAD.get());
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type);
        tag.put("Entity", entity);
        CustomData.set(DataComponents.CUSTOM_DATA, s, tag);
        return s;
    }

    static CompoundTag weathered(String state, long next) {
        CompoundTag e = new CompoundTag();
        e.putString(RecordsClerk.STATE, state);
        if (next != Long.MIN_VALUE) e.putLong(RecordsClerk.NEXT, next);
        return e;
    }

    static JarredHeadBlockEntity plinth(GameTestHelper h, BlockPos at, ItemStack item) {
        h.setBlock(at, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity be = (JarredHeadBlockEntity) h.getBlockEntity(at);
        CustomData data = item.get(DataComponents.CUSTOM_DATA);
        be.load(data == null ? new CompoundTag() : data.copyTag());
        return be;
    }

    static void useOn(GameTestHelper h, ServerPlayer p, BlockPos abs, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        p.gameMode.useItemOn(p, h.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
    }

    /** A head on a plinth, fed (and so hired) by {@code p} with a real bucket. */
    static JarredHeadBlockEntity hired(GameTestHelper h, ServerPlayer p, BlockPos at, ItemStack item) {
        JarredHeadBlockEntity head = plinth(h, at, item);
        useOn(h, p, head.getBlockPos(), new ItemStack(ModFluids.BROTH.bucket.get()));
        return head;
    }

    static String lastHistory(StaffFile f) {
        return f == null || f.history.isEmpty() ? "none" : f.history.getLast().k();
    }

    private static ItemStack cow(GameTestHelper h) {
        return JarredHeadItem.of((Mob) EntityType.COW.create(h.getLevel()));
    }

    @GameTest(template = "platform")
    public static void theTinsClockReadsTheTimeOfDay(GameTestHelper h) {
        h.assertValueEqual(PettyCash.clock(0), "06:00", "day time 0");
        h.assertValueEqual(PettyCash.clock(8033), "14:01", "day time 8033");
        h.assertValueEqual(PettyCash.clock(18000), "00:00", "midnight");
        h.assertValueEqual(PettyCash.clock(24000L * 5 + 23999), "05:59", "the last minute of a later night");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void aRetiredClerkMakesTenAtTheArray(GameTestHelper h) {
        ItemStack oxidized = headItem(RecordsClerk.TYPE, weathered("oxidized", 0));
        ItemStack weathered = headItem(RecordsClerk.TYPE, weathered("weathered", 1000));
        ItemStack cow = headItem("minecraft:cow", weathered("oxidized", 0));
        h.assertValueEqual(RecordsClerk.stage(oxidized), RecordsClerk.OXIDIZED, "an oxidised clerk's stage");
        h.assertValueEqual(RecordsClerk.stage(weathered), 2, "a weathered clerk's stage");
        h.assertValueEqual(RecordsClerk.stage(cow), 0, "a cow has no copper stage");
        h.assertValueEqual(RecordsClerk.arrayRate(oxidized, 30), RecordsClerk.RETIRED_ARRAY, "an oxidised clerk at the Array");
        h.assertValueEqual(RecordsClerk.arrayRate(oxidized, 4), 4, "an oxidised clerk is never raised");
        h.assertValueEqual(RecordsClerk.arrayRate(weathered, 30), 30, "a weathered clerk at the Array");
        h.assertValueEqual(RecordsClerk.arrayRate(cow, 60), 60, "a cow at the Array");
        h.succeed();
    }

    /** On leave and back, as items: marked, noted, the memo once, and back with no dawn owed. */
    @GameTest(template = "platform")
    public static void aHeadOnLeaveComesBackWhereItLeftOff(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.south(3));
        JarredHeadBlockEntity head = hired(h, p, FLOOR, cow(h));
        h.assertTrue(head.staff() != null && head.staff().staff(), "setup: the cow was not hired");
        ItemStack item = head.toItem();
        h.setBlock(FLOOR, net.minecraft.world.level.block.Blocks.AIR);
        long day = Staff.day(level);

        Archive.leave(level, item, p);
        h.assertTrue(Archive.onLeave(item), "the head on leave is not marked");
        h.assertValueEqual(lastHistory(Staff.of(item)), "leave", "its file's last line");
        h.assertValueEqual(Memos.told(p, Memos.Memo.ON_LEAVE), 1, "the On Leave memo");
        Archive.leave(level, cow(h), p);
        h.assertValueEqual(Memos.told(p, Memos.Memo.ON_LEAVE), 1, "the memo went out twice");

        // a week owed, and a thousand ticks away
        StaffFile f = Staff.of(item);
        f.lastDawn = day - 7;
        Staff.write(item, f);
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.getCompound(Archive.LEAVE).putLong("Time", level.getGameTime() - 1000));

        Archive.back(level, item, p);
        h.assertFalse(Archive.onLeave(item), "the head back is still marked");
        StaffFile back = Staff.of(item);
        h.assertValueEqual(lastHistory(back), "back", "its file's last line");
        h.assertValueEqual(back.lastDawn, day, "the dawns owed for the leave");
        Archive.back(level, item, p);
        h.assertValueEqual(Staff.of(item).history, back.history, "a head not on leave came back again");
        SawTableGameTests.done(h, p);
    }

    /** A Records Clerk's copper clock does not run on a shelf: its next stage moves on by the time it was away. */
    @GameTest(template = "platform")
    public static void aClerksCopperClockStopsOnLeave(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ItemStack clerk = headItem(RecordsClerk.TYPE, weathered("exposed", 500_000L));
        ItemStack waxed = headItem(RecordsClerk.TYPE, weathered("exposed", -2L));
        for (ItemStack s : new ItemStack[]{clerk, waxed}) {
            Archive.leave(level, s, null);
            CustomData.update(DataComponents.CUSTOM_DATA, s, tag -> tag.getCompound(Archive.LEAVE).putLong("Time", level.getGameTime() - 2400));
            Archive.back(level, s, null);
        }
        h.assertValueEqual(clerk.get(DataComponents.CUSTOM_DATA).copyTag().getCompound("Entity").getLong(RecordsClerk.NEXT), 502_400L, "the clerk's next stage");
        h.assertValueEqual(waxed.get(DataComponents.CUSTOM_DATA).copyTag().getCompound("Entity").getLong(RecordsClerk.NEXT), -2L, "a waxed clerk's wax");
        h.succeed();
    }

    /** A head placed on a plinth still marked (taken from a broken shelf) is back, on the block. */
    @GameTest(template = "platform")
    public static void aHeadPlacedStillOnLeaveIsBack(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.south(3));
        ItemStack item = hired(h, p, FLOOR, cow(h)).toItem();
        h.setBlock(FLOOR, net.minecraft.world.level.block.Blocks.AIR);
        long day = Staff.day(level);
        Archive.leave(level, item, p);
        StaffFile f = Staff.of(item);
        f.lastDawn = day - 3;
        Staff.write(item, f);
        JarredHeadBlockEntity placed = plinth(h, FLOOR.east(2), item);
        h.assertValueEqual(lastHistory(placed.staff()), "back", "the placed head's file's last line");
        h.assertValueEqual(placed.staff().lastDawn, day, "the dawns owed for the leave");
        h.assertFalse(Archive.onLeave(placed.toItem()), "the head broken off its plinth again is still on leave");
        SawTableGameTests.done(h, p);
    }
}
