package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.copper.Archive;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.PettyCash;
import com.coolfreeze23.headinajar.copper.RecordsClerk;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.4, the heads with the supplier's copper and shelves: the Records Clerk (4.2) on a real copper golem's head files
 * from a copper chest, turns to look, counts what it is rung with, weathers, retires and is waxed and scraped; the
 * Archive (4.4) on a real shelf, used by hand; the Petty Cash Tin (4.19) on a real copper chest, opened by hand.
 * Registered only when every New Arrival is. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedCopperHeadsGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedCopperHeadsGameTests.class);
    }

    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
        return SawTableGameTests.player(h, at);
    }

    private static ItemStack clerkItem(GameTestHelper h) {
        EntityType<?> type = Copper.golemType().orElseThrow(() -> new GameTestAssertException("no copper golem"));
        return JarredHeadItem.of((Mob) type.create(h.getLevel()));
    }

    private static JarredHeadBlockEntity clerk(GameTestHelper h, BlockPos at) {
        return CopperHeadsGameTests.plinth(h, at, clerkItem(h));
    }

    private static Container container(GameTestHelper h, BlockPos at, BlockState state) {
        h.setBlock(at, state);
        return (Container) h.getBlockEntity(at);
    }

    private static Container copperChest(GameTestHelper h, BlockPos at) {
        return container(h, at, SuppliedPlumbingGameTests.block("minecraft:copper_chest").defaultBlockState());
    }

    private static int count(Container c, net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).is(item)) n += c.getItem(i).getCount();
        return n;
    }

    private static boolean said(JarredHeadBlockEntity head, String what) {
        String at = head.getBlockPos().toShortString() + "|" + what;
        return DeskJobs.said().stream().anyMatch(s -> s.equals(at) || s.startsWith(at + "|"));
    }

    private static boolean filed(JarredHeadBlockEntity head) {
        String at = head.getBlockPos().toShortString() + "|";
        return RecordsClerk.FILED.stream().anyMatch(s -> s.startsWith(at));
    }

    private static void use(GameTestHelper h, ServerPlayer p, JarredHeadBlockEntity head, ItemStack stack) {
        CopperHeadsGameTests.useOn(h, p, head.getBlockPos(), stack);
    }

    // --- 4.2 the Records Clerk ---------------------------------------------------------------------------------------

    /**
     * It takes up to sixteen from the copper chest's first stack and files them where that item already is (not the
     * empty barrel); it looks at the copper chest, then where it filed, then back at the room.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 100)
    public static void theClerkFilesWhereTheItemAlreadyIs(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        JarredHeadBlockEntity head = clerk(h, FLOOR);
        Container copper = copperChest(h, FLOOR.west());
        Container chest = container(h, FLOOR.east(), Blocks.CHEST.defaultBlockState());
        Container barrel = container(h, FLOOR.north(), Blocks.BARREL.defaultBlockState());
        copper.setItem(0, new ItemStack(Items.PAPER, 40));
        chest.setItem(5, new ItemStack(Items.PAPER, 1));
        h.assertValueEqual(RecordsClerk.file(level, head), RecordsClerk.CARRY, "the count filed");
        h.assertValueEqual(count(copper, Items.PAPER), 24, "paper left in the copper chest");
        h.assertValueEqual(count(chest, Items.PAPER), 17, "paper in the chest that had some");
        h.assertValueEqual(count(barrel, Items.PAPER), 0, "paper in the empty barrel");
        h.assertValueEqual(RecordsClerk.FILED.getLast(), head.getBlockPos().toShortString() + "|minecraft:paper|16", "the filing logged");
        h.assertValueEqual(head.heard(), h.absolutePos(FLOOR.west()), "where it looks first");
        h.runAfterDelay(20, () -> h.assertValueEqual(head.heard(), h.absolutePos(FLOOR.east()), "where it looks next"));
        h.runAfterDelay(50, () -> {
            h.assertTrue(head.heard() == null, "it is still looking at " + head.heard());
            h.succeed();
        });
    }

    /** With nowhere that holds it, an empty container; never a copper chest, so nothing goes back and forth. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void theClerkFilesIntoAnEmptyOneButNeverIntoCopper(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        JarredHeadBlockEntity head = clerk(h, FLOOR);
        Container copper = copperChest(h, FLOOR.west());
        Container otherCopper = copperChest(h, FLOOR.east());
        copper.setItem(3, new ItemStack(Items.FLINT, 10));
        h.assertValueEqual(RecordsClerk.file(level, head), 0, "filed into an empty copper chest");
        h.assertValueEqual(count(otherCopper, Items.FLINT), 0, "flint in the other copper chest");
        Container chest = container(h, FLOOR.south(), Blocks.CHEST.defaultBlockState());
        chest.setItem(0, new ItemStack(Items.PAPER, 2));
        Container barrel = container(h, FLOOR.north(), Blocks.BARREL.defaultBlockState());
        h.assertValueEqual(RecordsClerk.file(level, head), 10, "the count filed");
        h.assertValueEqual(count(barrel, Items.FLINT), 10, "flint in the empty barrel");
        h.assertValueEqual(count(chest, Items.FLINT), 0, "flint in the chest of paper");
        h.assertValueEqual(RecordsClerk.file(level, head), 0, "it filed from an empty copper chest");
        h.succeed();
    }

    /** Fed, it files on its own at its desk's pace, and its employer has a paper trail. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 1400)
    public static void aFedClerkFilesOnItsOwn(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.south(3));
        JarredHeadBlockEntity head = clerk(h, FLOOR);
        use(h, p, head, new ItemStack(ModFluids.BROTH.bucket.get()));
        h.assertTrue(head.fed() && head.staff() != null && head.staff().staff(), "setup: the clerk was not fed and hired");
        Container copper = copperChest(h, FLOOR.west());
        Container chest = container(h, FLOOR.east(), Blocks.CHEST.defaultBlockState());
        copper.setItem(0, new ItemStack(Items.PAPER, 20));
        chest.setItem(0, new ItemStack(Items.PAPER, 1));
        h.succeedWhen(() -> {
            h.assertTrue(filed(head), "nothing filed yet");
            h.assertValueEqual(count(chest, Items.PAPER), 17, "paper in the chest");
            h.assertTrue(SawTableGameTests.earned(h, p, "paper_trail"), "no Paper Trail");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /** Fed and rung with something in hand, it counts that item in the containers it touches; unfed, it only rings. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aFedClerkCountsWhatItIsRungWith(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.south(3));
        JarredHeadBlockEntity head = clerk(h, FLOOR);
        use(h, p, head, new ItemStack(ModFluids.BROTH.bucket.get()));
        copperChest(h, FLOOR.west()).setItem(0, new ItemStack(Items.PAPER, 40));
        container(h, FLOOR.east(), Blocks.CHEST.defaultBlockState()).setItem(9, new ItemStack(Items.PAPER, 5));
        use(h, p, head, new ItemStack(Items.PAPER, 3));
        h.assertTrue(said(head, "copper_golem.logged"), "the fed clerk did not count: " + DeskJobs.said());
        h.assertValueEqual(RecordsClerk.count(h.getLevel(), head.getBlockPos(), new ItemStack(Items.PAPER)), 45, "the count");
        h.assertValueEqual(p.getMainHandItem().getCount(), 3, "the paper in hand");

        JarredHeadBlockEntity unfed = clerk(h, FLOOR.east(4));
        use(h, p, unfed, new ItemStack(Items.PAPER, 3));
        h.assertTrue(!said(unfed, "copper_golem.logged") && (said(unfed, "bell.1") || said(unfed, "bell.2")), "the unfed clerk's answer");
        SawTableGameTests.done(h, p);
    }

    /**
     * Placed, its copper clock starts (a stage in 504,000 to 552,000 ticks, as the golem's); a stage at a time to
     * oxidised, where it retires: it says so, its file notes it, it files nothing more and its bell is the last pair.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 120)
    public static void theClerkWeathersAndRetiresInPlace(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = player(h, FLOOR.south(3));
        long placedAt = level.getGameTime();
        JarredHeadBlockEntity head = clerk(h, FLOOR);
        use(h, p, head, new ItemStack(ModFluids.BROTH.bucket.get()));
        copperChest(h, FLOOR.west()).setItem(0, new ItemStack(Items.PAPER, 20));
        container(h, FLOOR.east(), Blocks.BARREL.defaultBlockState());
        h.assertTrue(DeskJobs.rivals(Copper.golemType().orElseThrow(), EntityType.ALLAY), "the clerk and the allay are not rivals");
        h.assertTrue(Language.getInstance().has("desk.headinajar.rivals.records"), "the rivals' line");
        h.runAfterDelay(45, () -> {
            CompoundTag record = head.record();
            long next = record.getLong(RecordsClerk.NEXT), now = level.getGameTime();
            h.assertTrue(next >= placedAt + RecordsClerk.STAGE_FROM && next <= now + RecordsClerk.STAGE_TO, "its first stage is due at " + next);
            h.assertFalse(RecordsClerk.weather(level, head, now), "it weathered early");
            for (int stage = 1; stage <= RecordsClerk.OXIDIZED; stage++) {
                record.putLong(RecordsClerk.NEXT, now - 1);
                h.assertTrue(RecordsClerk.weather(level, head, now), "no stage " + stage);
                h.assertValueEqual(RecordsClerk.stage(record), stage, "the stage");
            }
            h.assertTrue(RecordsClerk.retired(head), "not retired when oxidised");
            h.assertValueEqual(record.getLong(RecordsClerk.NEXT), 0L, "an oxidised clerk's clock");
            h.assertTrue(said(head, "copper_golem.retired"), "it did not say it retired");
            h.assertValueEqual(CopperHeadsGameTests.lastHistory(head.staff()), "clerk_retired", "its file's last line");
            h.assertValueEqual(head.getUpdateTag(level.registryAccess()).getCompound("Look").getString(RecordsClerk.STATE), "oxidized", "the stage its clients are sent");
            for (int i = 0; i < 60; i++) RecordsClerk.pass(level, head);
            h.assertFalse(filed(head), "a retired clerk filed");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER));
            RecordsClerk.ring(level, head, p, true);
            h.assertTrue(!said(head, "copper_golem.logged") && (said(head, "bell.7") || said(head, "bell.8")), "a retired clerk's answer");
            SawTableGameTests.done(h, p);
        });
    }

    /** Honeycomb waxes it (fed or not), an axe takes the wax off or scrapes a stage; each refusal says why. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void theClerkIsWaxedAndScraped(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = player(h, FLOOR.south(3));
        JarredHeadBlockEntity head = clerk(h, FLOOR);
        CompoundTag record = head.record();
        ItemStack comb = new ItemStack(Items.HONEYCOMB, 2);
        use(h, p, head, comb);
        h.assertTrue(RecordsClerk.waxed(record), "honeycomb did not wax it");
        h.assertValueEqual(comb.getCount(), 1, "honeycomb left");
        h.assertTrue(said(head, "copper_golem.waxed"), "no line for the wax");
        use(h, p, head, comb);
        h.assertValueEqual(Refusals.lastDelivered(p), "clerk.waxed_already", "honeycomb on a waxed clerk");
        h.assertValueEqual(comb.getCount(), 1, "honeycomb spent on a waxed clerk");
        h.assertFalse(RecordsClerk.weather(level, head, Long.MAX_VALUE / 2), "a waxed clerk weathered");

        ItemStack axe = new ItemStack(Items.IRON_AXE);
        use(h, p, head, axe);
        h.assertFalse(RecordsClerk.waxed(record), "the axe did not take the wax off");
        h.assertTrue(said(head, "copper_golem.unwaxed") && axe.getDamageValue() == 1, "the wax off: its line and the axe's wear");
        use(h, p, head, axe);
        h.assertValueEqual(Refusals.lastDelivered(p), "clerk.nothing_to_scrape", "an axe on a new clerk");

        record.putString(RecordsClerk.STATE, "oxidized");
        use(h, p, head, comb);
        h.assertValueEqual(Refusals.lastDelivered(p), "clerk.retired", "honeycomb on a retired clerk");
        use(h, p, head, axe);
        h.assertValueEqual(RecordsClerk.stage(record), 2, "the stage scraped back from oxidised");
        h.assertTrue(said(head, "copper_golem.unretired"), "no line for coming out of retirement");
        use(h, p, head, axe);
        h.assertValueEqual(RecordsClerk.stage(record), 1, "the stage scraped");
        h.assertTrue(said(head, "copper_golem.scraped"), "no line for the scrape");
        SawTableGameTests.done(h, p);
    }

    // --- 4.4 the Archive ---------------------------------------------------------------------------------------------

    private static BlockState shelf() {
        return SuppliedPlumbingGameTests.block("minecraft:oak_shelf").defaultBlockState();
    }

    /** The middle of the shelf's front, as a hand would use it. */
    private static void useShelf(GameTestHelper h, ServerPlayer p, BlockPos rel, ItemStack stack) {
        BlockPos abs = h.absolutePos(rel);
        Direction front = Copper.facing(h.getLevel().getBlockState(abs));
        Vec3 at = Vec3.atCenterOf(abs).add(front.getStepX() * 0.5, 0, front.getStepZ() * 0.5);
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        p.gameMode.useItemOn(p, h.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(at, front, abs, false));
    }

    private static ItemStack hiredCow(GameTestHelper h, ServerPlayer p, BlockPos at) {
        ItemStack item = CopperHeadsGameTests.hired(h, p, at, JarredHeadItem.of((Mob) EntityType.COW.create(h.getLevel()))).toItem();
        h.setBlock(at, Blocks.AIR);
        return item;
    }

    /** Put on a shelf by hand, a head is on leave (marked, noted, the memo); taken down by hand, it is back. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 60)
    public static void aHeadOnAShelfIsOnLeaveAndBackInHand(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.south(3));
        ItemStack head = hiredCow(h, p, FLOOR.east(3));
        Container shelf = container(h, FLOOR, shelf());
        useShelf(h, p, FLOOR, head);
        h.runAfterDelay(3, () -> {
            ItemStack on = ItemStack.EMPTY;
            for (int i = 0; i < shelf.getContainerSize(); i++) if (shelf.getItem(i).is(ModRegistry.JARRED_HEAD.get())) on = shelf.getItem(i);
            h.assertFalse(on.isEmpty(), "the head is not on the shelf");
            h.assertTrue(Archive.onLeave(on), "the head on the shelf is not on leave");
            h.assertValueEqual(CopperHeadsGameTests.lastHistory(Staff.of(on)), "leave", "its file's last line");
            h.assertValueEqual(Memos.told(p, Memos.Memo.ON_LEAVE), 1, "the On Leave memo");
            useShelf(h, p, FLOOR, ItemStack.EMPTY);
        });
        h.runAfterDelay(7, () -> {
            ItemStack back = p.getMainHandItem();
            h.assertTrue(back.is(ModRegistry.JARRED_HEAD.get()), "the head is not back in hand: " + back);
            h.assertFalse(Archive.onLeave(back), "the head in hand is still on leave");
            h.assertValueEqual(CopperHeadsGameTests.lastHistory(Staff.of(back)), "back", "its file's last line");
            h.assertValueEqual(Staff.of(back).lastDawn, Staff.day(h.getLevel()), "the dawns owed for the leave");
            SawTableGameTests.done(h, p);
        });
    }

    /** Nine heads on three shelves side by side is Extended Leave; six on two is not. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void nineHeadsOnThreeShelvesIsExtendedLeave(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = player(h, FLOOR.south(4));
        Direction along = Copper.facing(shelf()).getClockWise();
        BlockPos first = FLOOR.relative(along, -3);
        for (int k = 0; k < 2; k++) {
            Container c = container(h, first.relative(along, k), shelf());
            for (int i = 0; i < 3; i++) c.setItem(i, JarredHeadItem.of((Mob) EntityType.COW.create(level)));
        }
        Archive.look(level, h.absolutePos(first), p);
        h.assertValueEqual(Archive.chainHeads(level, h.absolutePos(first)), 6, "heads on two shelves");
        h.assertFalse(SawTableGameTests.earned(h, p, "extended_leave"), "Extended Leave for six");
        Container third = container(h, first.relative(along, 2), shelf());
        for (int i = 0; i < 3; i++) third.setItem(i, JarredHeadItem.of((Mob) EntityType.SHEEP.create(level)));
        Archive.look(level, h.absolutePos(first.relative(along, 1)), p);
        h.assertValueEqual(Archive.chainHeads(level, h.absolutePos(first)), 9, "heads on three shelves");
        h.assertTrue(Archive.onLeave(third.getItem(2)), "a head on the third shelf is not on leave");
        h.assertTrue(SawTableGameTests.earned(h, p, "extended_leave"), "no Extended Leave for nine");
        SawTableGameTests.done(h, p);
    }

    /** Broth on a shelf with heads on it is refused before the shelf takes the bucket. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void noLunchOnTheArchiveShelf(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.south(3));
        Container shelf = container(h, FLOOR, shelf());
        shelf.setItem(0, JarredHeadItem.of((Mob) EntityType.COW.create(h.getLevel())));
        ItemStack bucket = new ItemStack(ModFluids.BROTH.bucket.get());
        useShelf(h, p, FLOOR, bucket);
        h.assertValueEqual(Refusals.lastDelivered(p), "archive.no_lunch", "broth on the shelf");
        h.assertTrue(p.getMainHandItem().is(ModFluids.BROTH.bucket.get()), "the bucket left the hand");
        h.assertTrue(shelf.getItem(1).isEmpty() && shelf.getItem(2).isEmpty(), "the shelf took the bucket");
        SawTableGameTests.done(h, p);
    }

    // --- 4.19 the Petty Cash Tin -------------------------------------------------------------------------------------

    /**
     * A fed piglin head guards a copper chest four blocks off: a stranger who opens it glows and is logged, its employer
     * is not; rung, it reads its log back and strikes the line off.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 60)
    public static void aFedPiglinHeadGuardsTheTin(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer boss = player(h, FLOOR.south(3));
        ServerPlayer stranger = player(h, FLOOR.north(3));
        JarredHeadBlockEntity head = CopperHeadsGameTests.hired(h, boss, FLOOR, JarredHeadItem.of((Mob) EntityType.PIGLIN.create(level)));
        h.assertTrue(head.fed() && head.staff() != null && boss.getUUID().equals(head.staff().employer), "setup: the piglin was not hired by the boss");
        BlockPos tin = FLOOR.east(4);
        copperChest(h, tin);
        BlockPos abs = h.absolutePos(tin);
        stranger.gameMode.useItemOn(stranger, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
        h.assertTrue(stranger.containerMenu != stranger.inventoryMenu, "setup: the copper chest did not open");
        stranger.closeContainer();
        h.assertValueEqual(PettyCash.logged(head), 1, "openings logged");
        h.assertTrue(stranger.hasEffect(MobEffects.GLOWING), "the stranger does not glow");
        h.assertTrue(said(head, "piglin.tin"), "the head did not shout");
        h.assertTrue(SawTableGameTests.earned(h, stranger, "petty_cash"), "no Petty Cash");

        boss.gameMode.useItemOn(boss, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
        boss.closeContainer();
        h.assertValueEqual(PettyCash.logged(head), 1, "the employer was logged");
        h.assertFalse(boss.hasEffect(MobEffects.GLOWING), "the employer glows");

        // too far: a copper chest nine blocks off is nobody's tin
        BlockPos far = FLOOR.west(6).north(6);
        copperChest(h, far);
        h.assertValueEqual(PettyCash.opened(level, h.absolutePos(far), stranger), 0, "a copper chest out of reach");

        CopperHeadsGameTests.useOn(h, boss, head.getBlockPos(), ItemStack.EMPTY);
        h.assertTrue(said(head, "piglin.tin_log"), "the head did not read its log");
        h.assertValueEqual(PettyCash.logged(head), 0, "openings left after the reading");
        SawTableGameTests.done(h, boss, stranger);
    }
}
