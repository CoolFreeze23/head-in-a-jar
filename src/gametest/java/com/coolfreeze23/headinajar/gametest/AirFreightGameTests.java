package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.AirFreight;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.airship.ChiefHappiness;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.HeadJobs;
import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.JobCardItem;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Promotion;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.Strikes;
import com.coolfreeze23.headinajar.staff.work.Movers;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.QuirkState;
import com.coolfreeze23.headinajar.staff.work.Quirks;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import com.coolfreeze23.headinajar.staff.work.Tether;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * 0.8.3, Air Freight (3.2) and the Chief Happiness Officer (3.3), with the happy ghast itself: its staff row's rules
 * (stood on, the rain break, no strikes, the slow Whistle, no steering, no hiring a ridden one), a 4 x 4 x 4 flier's
 * work (a trip over a wall, the punch clear of the clock), payday's throw, Airmail, the memo; the head (the saw, the
 * Promotion, the dawn's lift, the cheer with a snowball, the morale floor, the Grief Counsellor's tear, the Array in
 * rain); and a ghast on a lead (the Tethered Post and the quad lead). Registered only when the supplier has delivered
 * the happy ghast, so a game without it runs the old suite. {@code platform32}: 32 x 10 x 32, the floor's top at
 * helper y 5, creatures at y 6; {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class AirFreightGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);
    private static final BlockPos CLOCK = new BlockPos(16, 6, 4);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Airship.happyGhastType().isPresent()) event.register(AirFreightGameTests.class);
    }

    // --- set-up -------------------------------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    static EntityType<Mob> ghastType() {
        return (EntityType<Mob>) Airship.happyGhastType().orElseThrow(() -> new GameTestAssertException("no happy ghast"));
    }

    private static ServerPlayer boss(GameTestHelper h, BlockPos at) {
        return TestPlayers.at(h, "Freight", at);
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner, BlockPos at) {
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(at);
        c.setOwner(owner);
        return c;
    }

    private static Mob ghast(GameTestHelper h, BlockPos at) {
        Mob mob = h.spawn(ghastType(), at);
        h.assertTrue(Airship.isAdultHappyGhast(mob), "setup: the ghast is a ghastling");
        return mob;
    }

    /** Hired by the Lanyard (the real path), on the clock's roster, paid ahead. */
    private static <T extends Mob> T hire(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity clock, T mob) {
        boolean hired = Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), mob);
        h.assertTrue(hired, "setup: could not hire a " + mob.getType() + ": " + Refusals.lastDelivered(p));
        if (clock != null) h.assertTrue(clock.join(mob), "setup: the clock had no room");
        StaffFile f = Staff.of(mob);
        f.paidThrough = Staff.day(h.getLevel()) + 10;
        mob.setData(ModRegistry.STAFF, f);
        return mob;
    }

    private static ItemStack card(TimeClockBlockEntity clock, String job, List<Order.Stop> stops) {
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        Order o = Order.EMPTY.withClock(clock.site()).withJob(job).withStops(stops).withAreas(List.of());
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(o, "Freight", 0));
        return card;
    }

    private static WorkerData work(GameTestHelper h, ServerPlayer p, Mob mob, ItemStack card, WorkerData.State state) {
        h.assertTrue(JobCardItem.give(p, card, mob), "setup: the card was refused: " + Refusals.lastDelivered(p));
        WorkerData d = Workforce.data(mob);
        d.shift = WorkerData.Shift.REDSTONE;
        d.state = state;
        return d;
    }

    private static ChestBlockEntity chest(GameTestHelper h, BlockPos at, ItemStack... items) {
        h.setBlock(at, Blocks.CHEST);
        ChestBlockEntity c = (ChestBlockEntity) h.getBlockEntity(at);
        for (int i = 0; i < items.length; i++) c.setItem(i, items[i]);
        return c;
    }

    private static int count(ChestBlockEntity c, net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).is(item)) n += c.getItem(i).getCount();
        return n;
    }

    private static boolean earned(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        h.assertTrue(holder != null, "no advancement " + id);
        return p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static String key(Component c) {
        return c != null && c.getContents() instanceof TranslatableContents t ? t.getKey() : null;
    }

    // heads on plinths (platform)

    private static ItemStack jarredHead(GameTestHelper h, EntityType<? extends Mob> type) {
        Mob mob = h.spawn(type, new BlockPos(16, 6, 28));
        ItemStack stack = JarredHeadItem.of(mob);
        mob.discard();
        return stack;
    }

    private static JarredHeadBlockEntity plinth(GameTestHelper h, BlockPos at, EntityType<? extends Mob> type) {
        h.setBlock(at, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity be = (JarredHeadBlockEntity) h.getBlockEntity(at);
        CustomData data = jarredHead(h, type).get(DataComponents.CUSTOM_DATA);
        be.load(data == null ? new CompoundTag() : data.copyTag());
        return be;
    }

    private static void useOn(ServerPlayer p, GameTestHelper h, JarredHeadBlockEntity head, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = head.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static JarredHeadBlockEntity fed(GameTestHelper h, ServerPlayer p, BlockPos at, EntityType<? extends Mob> type) {
        JarredHeadBlockEntity head = plinth(h, at, type);
        useOn(p, h, head, new ItemStack(ModFluids.BROTH.bucket.get()));
        h.assertTrue(head.fed() && head.staff() != null && head.staff().staff(), "setup: the " + type + " head was not fed and hired");
        return head;
    }

    // --- the row --------------------------------------------------------------------------------------------------------

    /** The row: Logistics, the four rules, the Air Freight title, the CHO's bells and desk; Airmail on file. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void theRowCarriesTheRules(GameTestHelper h) {
        EntityType<?> type = ghastType();
        Language lang = Language.getInstance();
        h.assertValueEqual(Staff.department(type), "logistics", "the department");
        Mob mob = ghast(h, FLOOR.above());
        WorkTable.Spec spec = WorkTable.of(mob);
        for (String q : List.of("stood_on", "rain_break", "never_strikes", "slow_whistle")) h.assertTrue(spec.quirk(q), "the quirk " + q);
        h.assertValueEqual(spec.move(), "fly_free", "it flies free");
        h.assertValueEqual(lang.getOrDefault(AirFreight.livingTitle(type)), "Air Freight", "its living title");
        h.assertValueEqual(lang.getOrDefault(HeadSpeak.titleKey(type, new CompoundTag())), "Chief Happiness Officer", "its head's title");
        h.assertValueEqual(StaffTable.bells(type), 4, "its head's bells");
        h.assertValueEqual(StaffTable.desk(type), ChiefHappiness.DESK, "its head's desk");
        h.assertValueEqual(lang.getOrDefault("bell.headinajar.minecraft.happy_ghast.1.hr"), "Is it Friday?", "the first bell");
        h.assertTrue(h.getLevel().getServer().getAdvancements().get(HeadInAJar.id("airmail")) != null, "Airmail is on file");
        h.assertTrue(lang.has(Memos.Memo.AIR_FREIGHT.key()), "the memo's line");
        h.succeed();
    }

    // --- hiring and riding ------------------------------------------------------------------------------------------------

    /** Interviews are held on the ground: a ridden ghast is refused; the first one hired sends the memo. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void aRiddenGhastIsNotHiredAndTheFirstSendsTheMemo(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        ServerPlayer rider = boss(h, new BlockPos(3, 6, 2));
        Mob mob = ghast(h, new BlockPos(16, 6, 16));
        h.assertTrue(rider.startRiding(mob, true), "setup: the rider did not get on");
        Object[] no = Workforce.refusal(p, mob);
        h.assertTrue(no != null && "lanyard.ridden".equals(no[0]), "a ridden ghast was not refused: " + (no == null ? null : no[0]));
        rider.stopRiding();
        hire(h, p, null, mob);
        h.assertTrue(Memos.told(p, Memos.Memo.AIR_FREIGHT) >= 1, "the first happy ghast's memo");
        done(h, p, rider);
    }

    /** Staff may give lifts; staff may not be steered: nobody gets on a working ghast. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void aWorkingGhastIsNotForSteering(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        Mob mob = hire(h, p, null, ghast(h, new BlockPos(16, 6, 16)));
        h.assertFalse(p.startRiding(mob, true), "a player got on a working ghast");
        h.assertTrue(p.getVehicle() == null, "a player rides a working ghast");
        h.assertValueEqual(Refusals.lastDelivered(p), "freight.no_steering", "the refusal");
        done(h, p);
    }

    // --- its rules ----------------------------------------------------------------------------------------------------

    /** Stood on, it holds still and says so; it is not a failed trip; off again, it carries on. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 200)
    public static void itStopsWhileStoodOn(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        TimeClockBlockEntity c = clock(h, p, CLOCK);
        Mob mob = hire(h, p, c, ghast(h, new BlockPos(8, 6, 16)));
        chest(h, new BlockPos(6, 6, 24), new ItemStack(Items.COBBLESTONE, 8));
        chest(h, new BlockPos(26, 6, 24));
        WorkerData d = work(h, p, mob, card(c, WorkTable.HAULING, List.of(
                new Order.Stop(h.absolutePos(new BlockPos(6, 6, 24)), Direction.UP, false, ItemStack.EMPTY, false),
                new Order.Stop(h.absolutePos(new BlockPos(26, 6, 24)), Direction.UP, true, ItemStack.EMPTY, false))), WorkerData.State.ON_JOB);
        ServerPlayer onTop = boss(h, new BlockPos(1, 6, 1));
        h.runAfterDelay(5, () -> onTop.teleportTo(mob.getX(), mob.getBoundingBox().maxY, mob.getZ()));
        h.runAfterDelay(30, () -> {
            h.assertTrue(AirFreight.stoodOn(mob), "the box over its back did not see the player");
            Vec3 at = mob.position();
            h.assertValueEqual(d.status, "staff.headinajar.say.stood_on", "its status");
            h.assertValueEqual(d.pathFails, 0, "being stood on counted as a failed try");
            h.runAfterDelay(20, () -> {
                h.assertTrue(mob.position().distanceTo(at) < 0.05, "it moved while stood on: " + mob.position().distanceTo(at));
                onTop.teleportTo(mob.getX() + 12, mob.getY(), mob.getZ());
                h.runAfterDelay(10, () -> {
                    h.assertFalse(AirFreight.stoodOn(mob), "still stood on");
                    h.assertFalse(AirFreight.holdsStill(mob, d), "it still holds still");
                    done(h, p, onTop);
                });
            });
        });
    }

    /** The rain break: weather starts on it, it stands a minute in it, once a spell; dry again, the next spell counts. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void itStandsAMinuteInTheRain(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        TimeClockBlockEntity c = clock(h, p, CLOCK);
        Mob mob = hire(h, p, c, ghast(h, new BlockPos(16, 6, 16)));
        WorkerData d = work(h, p, mob, card(c, WorkTable.HAULING, List.of()), WorkerData.State.ON_JOB);
        QuirkState q = Quirks.state(mob);
        q.weatherOverride = true;
        Quirks.think(mob, d);
        long now = h.getLevel().getGameTime();
        h.assertTrue(Quirks.holds(mob, d), "it did not stop in the rain");
        h.assertValueEqual(d.status, "staff.headinajar.say.rain_break", "its status");
        h.assertValueEqual(q.rainUntil, now + AirFreight.RAIN_BREAK, "a minute's break");
        q.rainUntil = now - 1;
        Quirks.think(mob, d);
        h.assertFalse(q.holdKey != null && q.holdUntil >= now, "a second break in the same spell");
        q.weatherOverride = false;
        Quirks.think(mob, d);
        h.assertFalse(q.rainHad, "a dry spell did not end the spell");
        q.weatherOverride = true;
        Quirks.think(mob, d);
        h.assertTrue(q.rainUntil > now, "the next spell's break");
        done(h, p);
    }

    /** It never walks out (a cow of the same grade does), and it follows the Whistle at 0.4 of the pace. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void itNeverStrikesAndFollowsSlowly(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        Mob mob = hire(h, p, null, ghast(h, new BlockPos(16, 6, 16)));
        Mob cow = hire(h, p, null, h.spawn(EntityType.COW, new BlockPos(4, 6, 4)));
        for (Mob m : List.of(mob, cow)) {
            StaffFile f = Staff.of(m);
            f.career.grade = Grades.ASSOCIATE;
            m.setData(ModRegistry.STAFF, f);
        }
        h.assertFalse(Strikes.walksOut(mob) || Strikes.counts(mob), "a happy ghast walks out");
        h.assertTrue(Strikes.walksOut(cow), "the cow does not walk out (the test is wrong)");
        h.assertValueEqual(AirFreight.whistlePace(mob), AirFreight.WHISTLE, "its Whistle pace");
        h.assertValueEqual(AirFreight.whistlePace(cow), 1.0, "a cow's Whistle pace");
        done(h, p);
    }

    // --- a 4 x 4 x 4 worker -----------------------------------------------------------------------------------------------

    /**
     * WorkerPaths with a 4 x 4 x 4 flier: it punches in from a spot that keeps its box off the clock, then hauls from a
     * chest to one 20 blocks off, over a wall, and is there by its box (not by its centre, which hovers 2 off). In
     * {@code site34} (34 x 18 x 34, creatures at y 5): a test is roofed with barriers one block over its template, and
     * a 4-block flier needs the room to go up and over.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "site34", timeoutTicks = 1800)
    public static void aGhastPunchesInAndHaulsOverAWall(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 5, 2));
        TimeClockBlockEntity c = clock(h, p, new BlockPos(17, 5, 10));
        Mob mob = hire(h, p, c, ghast(h, new BlockPos(26, 5, 10)));
        ChestBlockEntity from = chest(h, new BlockPos(7, 5, 22), new ItemStack(Items.COBBLESTONE, 16));
        ChestBlockEntity to = chest(h, new BlockPos(27, 5, 22));
        for (int z = 18; z <= 26; z++) for (int y = 5; y <= 6; y++) h.setBlock(new BlockPos(17, y, z), Blocks.STONE);
        WorkerData d = work(h, p, mob, card(c, WorkTable.HAULING, List.of(
                new Order.Stop(h.absolutePos(new BlockPos(7, 5, 22)), Direction.UP, false, ItemStack.EMPTY, false),
                new Order.Stop(h.absolutePos(new BlockPos(27, 5, 22)), Direction.UP, true, ItemStack.EMPTY, false))), WorkerData.State.TO_CLOCK);
        BlockPos spot = Shifts.punchSpot(c, mob);
        h.assertFalse(Shifts.covers(mob, spot, c.getBlockPos()), "its punch spot puts its box on the clock");
        h.succeedWhen(() -> {
            if (count(to, Items.COBBLESTONE) == 0) {
                BlockPos wait = Shifts.punchSpot(c, mob);
                throw new GameTestAssertException("no load delivered yet: " + d.state + " " + d.status + " at " + mob.position() + " clock " + c.getBlockPos()
                        + " spot " + wait + " legs " + Movers.legs(mob, wait, c.box()) + " (" + Movers.whyNoLegs(mob, wait, c.box()) + "); "
                        + Movers.describe(mob) + "; fails " + d.pathFails
                        + ", path " + (h.getLevel().getGameTime() - d.lastPath) + " ago, motion " + mob.getDeltaMovement());
            }
            h.assertTrue(Staff.of(mob).tasks >= 1, "a trip delivered but not counted");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /** A hired happy ghast flies straight to a spot 12 blocks off in the open, and is there. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 400)
    public static void aHappyGhastFliesToASpot(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        Mob mob = hire(h, p, null, ghast(h, new BlockPos(8, 6, 16)));
        WorkerData d = Workforce.data(mob);
        BlockPos spot = h.absolutePos(new BlockPos(20, 6, 16));
        AABB box = new AABB(spot).inflate(20);
        h.succeedWhen(() -> {
            if (!com.coolfreeze23.headinajar.staff.work.WorkerPaths.arrived(mob, spot)) {
                com.coolfreeze23.headinajar.staff.work.WorkerPaths.go(mob, d, spot, 1.0, box, false);
                throw new GameTestAssertException("not there: at " + mob.position() + " legs " + Movers.legs(mob, spot, box) + "; " + Movers.describe(mob)
                        + "; fails " + d.pathFails + ", motion " + mob.getDeltaMovement() + ", state " + d.state);
            }
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /**
     * 0.8.3: a hired happy ghast sent to a spot behind it comes round over about a second, never more than {@link
     * Movers#WIDE_TURN_MAX} degrees a tick, though its own look control faces where it moves (a straight snap before).
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 400)
    public static void aHappyGhastComesRoundWithoutSnapping(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        Mob mob = hire(h, p, null, ghast(h, new BlockPos(8, 6, 16)));
        mob.setYRot(90);
        mob.setYBodyRot(90);
        mob.setYHeadRot(90);
        WorkerData d = Workforce.data(mob);
        BlockPos spot = h.absolutePos(new BlockPos(22, 6, 16));
        AABB box = new AABB(spot).inflate(20);
        float[] last = {90};
        float[] most = {0};
        float[] turned = {0};
        h.onEachTick(() -> {
            float yaw = mob.getYRot();
            float step = Math.abs(net.minecraft.util.Mth.wrapDegrees(yaw - last[0]));
            most[0] = Math.max(most[0], step);
            turned[0] += step;
            last[0] = yaw;
            if (!com.coolfreeze23.headinajar.staff.work.WorkerPaths.arrived(mob, spot))
                com.coolfreeze23.headinajar.staff.work.WorkerPaths.go(mob, d, spot, 1.0, box, false);
        });
        h.succeedWhen(() -> {
            h.assertTrue(com.coolfreeze23.headinajar.staff.work.WorkerPaths.arrived(mob, spot), "not there yet: " + mob.position());
            h.assertTrue(most[0] <= Movers.WIDE_TURN_MAX + 0.01f, "it turned " + most[0] + " degrees in one tick");
            h.assertTrue(turned[0] >= 150, "it did not come round: " + turned[0] + " degrees in all");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /** Arrival for a wide flier is by its box: hovering 2 over the spot beside a chest, it is at the chest. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void aWideFlierArrivesByItsBox(GameTestHelper h) {
        Mob mob = ghast(h, new BlockPos(16, 8, 16));
        h.assertTrue(Movers.wideFlier(mob) || WorkTable.of(mob) != null, "setup");
        BlockPos spot = h.absolutePos(new BlockPos(16, 6, 16));
        h.assertTrue(com.coolfreeze23.headinajar.staff.work.WorkerPaths.arrived(mob, spot), "hovering 2 over a spot it is not there");
        mob.teleportTo(mob.getX(), mob.getY() + 3, mob.getZ());
        h.assertFalse(com.coolfreeze23.headinajar.staff.work.WorkerPaths.arrived(mob, spot), "hovering 5 over a spot it is there");
        h.succeed();
    }

    // --- payday --------------------------------------------------------------------------------------------------------

    /** Paid at dawn, its snowball is thrown: from the Pay Drawer, or by a lanyarded snow golem of the site. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void paydayThrowsTheSnowball(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        TimeClockBlockEntity c = clock(h, p, CLOCK);
        Mob mob = hire(h, p, c, ghast(h, new BlockPos(16, 6, 14)));
        long day = Staff.day(h.getLevel());
        StaffFile f = Staff.of(mob);
        f.paidThrough = day - 1;
        f.lastDawn = day - 1;
        mob.setData(ModRegistry.STAFF, f);
        c.drawer().insertItem(0, new ItemStack(Items.SNOWBALL, 4), false);
        int before = Fx.count(Fx.WAGE_THROW, mob.getId());
        Shifts.dawn(c, mob);
        h.assertValueEqual(Staff.of(mob).paidThrough, day, "it was not paid");
        h.assertValueEqual(Fx.count(Fx.WAGE_THROW, mob.getId()), before + 1, "no throw from the drawer");
        Mob golem = hire(h, p, c, h.spawn(EntityType.SNOW_GOLEM, new BlockPos(16, 6, 9)));
        f = Staff.of(mob);
        f.paidThrough = day - 1;
        f.lastDawn = day - 1;
        mob.setData(ModRegistry.STAFF, f);
        int fromGolem = Fx.count(Fx.WAGE_THROW, golem.getId());
        Shifts.dawn(c, mob);
        h.assertValueEqual(Fx.count(Fx.WAGE_THROW, golem.getId()), fromGolem + 1, "the snow golem did not throw it");
        done(h, p);
    }

    /** Airmail at the fiftieth trip. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void airmailAtFiftyTrips(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        Mob mob = hire(h, p, null, ghast(h, new BlockPos(16, 6, 16)));
        StaffFile f = Staff.of(mob);
        f.tasks = AirFreight.AIRMAIL - 1;
        AirFreight.tripDone(mob, f);
        h.assertFalse(earned(h, p, "airmail"), "Airmail at 49");
        f.tasks = AirFreight.AIRMAIL;
        AirFreight.tripDone(mob, f);
        h.assertTrue(earned(h, p, "airmail"), "no Airmail at 50");
        done(h, p);
    }

    // --- the Chief Happiness Officer ---------------------------------------------------------------------------------

    /** The saw with an Executive jar in the off hand: a Chief Happiness Officer. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 100)
    public static void theSawMakesAChiefHappinessOfficer(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(14, 6, 10));
        Mob mob = ghast(h, new BlockPos(16, 6, 16));
        mob.setHealth(1);
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModRegistry.EXECUTIVE_JAR.get()));
        InteractionResult r = SurgicalSawItem.saw(p, new ItemStack(ModRegistry.SURGICAL_SAW.get()), mob, InteractionHand.MAIN_HAND);
        h.assertValueEqual(r, InteractionResult.CONSUME, "the saw: " + Refusals.lastDelivered(p));
        h.runAfterDelay(10, () -> {
            ItemStack head = ItemStack.EMPTY;
            for (ItemStack s : p.getInventory().items) if (s.is(ModRegistry.JARRED_HEAD.get())) head = s;
            h.assertTrue(!head.isEmpty() && ChiefHappiness.is(JarredHeadItem.type(head)), "no happy ghast head in a jar");
            done(h, p);
        });
    }

    /** A Team Lead on Air Freight promoted to the Board, into an Executive jar: the head is a Chief Happiness Officer. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = Promotion.LENGTH + 80)
    public static void aTeamLeadGhastIsPromotedToChiefHappinessOfficer(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(14, 6, 10));
        Mob mob = hire(h, p, null, ghast(h, new BlockPos(16, 6, 16)));
        StaffFile f = Staff.of(mob);
        f.career.grade = Grades.TEAM_LEAD;
        mob.setData(ModRegistry.STAFF, f);
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModRegistry.EXECUTIVE_JAR.get()));
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.SURGICAL_SAW.get()));
        InteractionResult r = SurgicalSawItem.saw(p, p.getMainHandItem(), mob, InteractionHand.MAIN_HAND);
        h.assertValueEqual(r, InteractionResult.CONSUME, "the ceremony did not start: " + Refusals.lastDelivered(p));
        h.succeedWhen(() -> {
            ItemStack head = ItemStack.EMPTY;
            for (ItemStack s : p.getInventory().items) if (s.is(ModRegistry.JARRED_HEAD.get())) head = s;
            h.assertTrue(!head.isEmpty(), "no head yet");
            h.assertTrue(ChiefHappiness.is(JarredHeadItem.type(head)), "the promoted head is not the happy ghast's");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /** Fed, it lifts staff within 8 by 2 at dawn (a head, and living staff); not one 12 away. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void itLiftsStaffWithinEightAtDawn(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        BlockPos at = new BlockPos(10, 6, 16);
        JarredHeadBlockEntity cho = fed(h, p, at, ghastType());
        JarredHeadBlockEntity near = fed(h, p, at.east(4), EntityType.COW);
        JarredHeadBlockEntity far = fed(h, p, at.east(16), EntityType.COW);
        near.staff().morale = 70;
        far.staff().morale = 70;
        DeskJobs.dawn(h.getLevel(), near.getBlockPos(), near, near.staff());
        DeskJobs.dawn(h.getLevel(), far.getBlockPos(), far, far.staff());
        h.assertValueEqual(near.staff().morale, 72, "a head within 8");
        h.assertValueEqual(far.staff().morale, 70, "a head 16 off");
        StaffFile living = new StaffFile();
        living.morale = 50;
        living.employer = p.getUUID();
        living.number = 1;
        ChiefHappiness.dawn(h.getLevel(), Vec3.atCenterOf(h.absolutePos(at.south(3))), null, living);
        h.assertValueEqual(living.morale, 52, "living staff within 8");
        cho.setBowl(0);
        com.coolfreeze23.headinajar.block.DeskIndex.update(h.getLevel(), cho);
        near.staff().morale = 70;
        DeskJobs.dawn(h.getLevel(), near.getBlockPos(), near, near.staff());
        h.assertValueEqual(near.staff().morale, 70, "an unfed one lifts nobody");
        done(h, p);
    }

    /** Rung with a snowball: the gloomiest head within 8 is Content, the snowball goes, once a day. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void aSnowballRingCheersADisengagedHead(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(10, 6, 12));
        BlockPos at = new BlockPos(10, 6, 16);
        JarredHeadBlockEntity cho = fed(h, p, at, ghastType());
        JarredHeadBlockEntity cow = fed(h, p, at.east(3), EntityType.COW);
        JarredHeadBlockEntity pig = fed(h, p, at.west(3), EntityType.PIG);
        cow.staff().morale = 20;
        pig.staff().morale = 30;
        int cheers = (int) Fx.sent().stream().filter(s -> s.fx().kind() == Fx.CHO_CHEER).count();
        ItemStack snow = new ItemStack(Items.SNOWBALL, 4);
        useOn(p, h, cho, snow);
        h.assertValueEqual(cow.staff().morale, 40, "the gloomiest head was not cheered up to Content");
        h.assertValueEqual(pig.staff().morale, 30, "a second head was cheered");
        h.assertValueEqual(snow.getCount(), 3, "the snowball was not spent");
        h.assertTrue(cho.firstCheer && cho.cheerDay == Staff.day(h.getLevel()), "the day's cheer is not marked");
        h.assertTrue(Fx.sent().stream().filter(s -> s.fx().kind() == Fx.CHO_CHEER).count() > cheers, "no snowball to the glass");
        h.assertTrue(DeskJobs.said().contains(cho.getBlockPos().toShortString() + "|happy_ghast.first_cheer"), "the first cheer's line");
        useOn(p, h, cho, snow);
        h.assertValueEqual(pig.staff().morale, 30, "a second cheer the same day");
        done(h, p);
    }

    /** Its morale never goes under 40. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void itRefusesToBeDisengaged(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        JarredHeadBlockEntity cho = fed(h, p, new BlockPos(10, 6, 16), ghastType());
        StaffFile f = cho.staff();
        f.morale = 10;
        f.lastDawn = Staff.day(h.getLevel()) - 1;
        StaffBlocks.dawn(h.getLevel(), cho.getBlockPos(), cho, f);
        h.assertTrue(f.morale >= ChiefHappiness.FLOOR, "its morale went under 40: " + f.morale);
        h.assertFalse(f.career.grievance, "it filed a grievance");
        done(h, p);
    }

    /** Beside it the Grief Counsellor cries one tear, never its Disengaged second. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void theCounsellorCriesLessBesideIt(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        BlockPos at = new BlockPos(10, 6, 16);
        JarredHeadBlockEntity counsellor = fed(h, p, at, EntityType.GHAST);
        counsellor.firstTear = true;
        counsellor.staff().morale = 20;
        fed(h, p, at.east(4), ghastType());
        DeskJobs.dawn(h.getLevel(), counsellor.getBlockPos(), counsellor, counsellor.staff());
        int tears = 0;
        for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at)).inflate(3))) {
            if (e.getItem().is(Items.GHAST_TEAR)) tears += e.getItem().getCount();
        }
        h.assertValueEqual(tears, 1, "tears beside the Chief Happiness Officer");
        h.assertValueEqual(key(counsellor.said()), "desk.headinajar.ghast.spared", "its line");
        done(h, p);
    }

    /** In a Cerebral Array: 20 FE/t, 40 while weather falls on the Array. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void itThinksHarderInTheRain(GameTestHelper h) {
        EntityType<?> type = ghastType();
        h.assertValueEqual(HeadJobs.arrayOutput(type), 20, "its Array rate");
        BlockPos at = new BlockPos(10, 6, 16);
        h.setBlock(at, ModRegistry.CEREBRAL_ARRAY.get());
        CerebralArrayBlockEntity array = (CerebralArrayBlockEntity) h.getBlockEntity(at);
        array.items().setStackInSlot(0, jarredHead(h, ghastType()));
        array.wetOverride = false;
        h.assertValueEqual(array.potential(), 20, "dry");
        array.wetOverride = true;
        h.assertValueEqual(array.potential(), ChiefHappiness.ARRAY_RAIN, "in the rain");
        array.items().setStackInSlot(0, jarredHead(h, EntityType.COW));
        h.assertValueEqual(array.potential(), 10, "a cow in the rain");
        h.succeed();
    }

    // --- on a lead ---------------------------------------------------------------------------------------------------

    /**
     * The Tethered Post with a happy ghast: tied to a fence knot inside its site it works within 5 of it; a cow on staff
     * can still be tied to a happy ghast (the quad lead), and that is not a tether.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 100)
    public static void aGhastOnAPostAndACowOnAGhast(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        TimeClockBlockEntity c = clock(h, p, CLOCK);
        Mob mob = hire(h, p, c, ghast(h, new BlockPos(16, 6, 16)));
        WorkerData d = work(h, p, mob, card(c, WorkTable.HAULING, List.of()), WorkerData.State.ON_JOB);
        BlockPos fence = new BlockPos(16, 6, 12);
        h.setBlock(fence, Blocks.OAK_FENCE);
        LeashFenceKnotEntity knot = LeashFenceKnotEntity.getOrCreateKnot(h.getLevel(), h.absolutePos(fence));
        mob.setLeashedTo(knot, true);
        h.assertTrue(mob.isLeashed(), "a working ghast cannot be tied up");
        Mob cow = hire(h, p, c, h.spawn(EntityType.COW, new BlockPos(20, 6, 22)));
        work(h, p, cow, card(c, WorkTable.HAULING, List.of()), WorkerData.State.ON_JOB);
        h.assertTrue(cow.canBeLeashed(), "a cow on staff cannot be leashed");
        cow.setLeashedTo(mob, true);
        h.runAfterDelay(20, () -> {
            h.assertValueEqual(Tether.knot(mob, d), h.absolutePos(fence), "the ghast is not on its post");
            h.assertTrue(cow.isLeashed() && cow.getLeashHolder() == mob, "the quad lead let the cow go");
            h.assertTrue(Tether.knot(cow) == null, "a lead to a ghast is a tether");
            done(h, p);
        });
    }
}
