package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlock;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.copper.Commendation;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.Inbox;
import com.coolfreeze23.headinajar.copper.Mailroom;
import com.coolfreeze23.headinajar.copper.Scrip;
import com.coolfreeze23.headinajar.copper.SecondedGolems;
import com.coolfreeze23.headinajar.entity.RedundancyPackageEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.item.ClipboardItem;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.JobCardItem;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.MailRegistry;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.SecondRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.second.Secondment;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.staff.work.jobs.ContractSorting;
import com.coolfreeze23.headinajar.supplier.Equipment;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * The Mailroom (0.8.4) with the supplier's own golem, chests and shelves: real staff working a copper chest and a shelf
 * through ordinary printed cards (the release's proof 1), a copper golem hired with its Home Desk and on Contract Sorting
 * (vanilla's rule, the lean, the shrug), the rung by stage, Company Scrip at dawn and by hand, the Inbox, the Poppy
 * Commendation, and a seconded golem body that turns to a statue. Registered only where the copper golem is, so a game
 * without the supplier runs exactly the old suite. {@code platform32}: the floor's top is helper y 5.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class MailroomGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 22);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Copper.present()) event.register(MailroomGameTests.class);
    }

    // --- set-up -------------------------------------------------------------------------------------------------------

    static Block block(String id) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElseThrow(() -> new GameTestAssertException("not registered: " + id));
    }

    @SuppressWarnings("unchecked")
    static EntityType<Mob> golemType() {
        return (EntityType<Mob>) Copper.golemType().orElseThrow(() -> new GameTestAssertException("no copper golem"));
    }

    private static ServerPlayer boss(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Boss", new BlockPos(1, 6, 1));
        p.getInventory().add(new ItemStack(Items.PAPER, 8));
        return p;
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** A clock in daylight (its own time), registered as a site: staff hired near it join it by themselves. */
    private static TimeClockBlockEntity dayClock(GameTestHelper h, ServerPlayer owner) {
        h.setBlock(CLOCK, WorkRegistry.TIME_CLOCK.get().defaultBlockState().setValue(TimeClockBlock.FACING, Direction.SOUTH));
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(CLOCK);
        c.timeOverride = 5000;
        c.setOwner(owner);
        c.registerSite();
        return c;
    }

    /** A clock powered from below: workers put on the Redstone shift work at once. */
    private static TimeClockBlockEntity poweredClock(GameTestHelper h, ServerPlayer owner) {
        h.setBlock(CLOCK, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(CLOCK.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(CLOCK);
        c.setOwner(owner);
        return c;
    }

    private static <T extends Mob> T hire(GameTestHelper h, ServerPlayer p, EntityType<T> type, BlockPos at) {
        T mob = h.spawn(type, at);
        if (mob instanceof Enemy) mob.setHealth(mob.getMaxHealth() * 0.5f);
        if (mob instanceof IronGolem golem) golem.setPlayerCreated(true);
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), mob), "setup: could not hire a " + type + ": " + Refusals.lastDelivered(p));
        return mob;
    }

    private static boolean mark(GameTestHelper h, ServerPlayer p, ItemStack board, BlockPos rel, boolean sneak) {
        BlockPos pos = h.absolutePos(rel);
        p.setShiftKeyDown(sneak);
        try {
            return ClipboardItem.mark(p, h.getLevel(), board, pos, Direction.UP, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        } finally {
            p.setShiftKeyDown(false);
        }
    }

    /** Prints the board's order and takes the card out of the player's inventory (null: refused). */
    private static ItemStack print(ServerPlayer p, ItemStack board) {
        if (!ClipboardItem.print(p, board)) return null;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(WorkRegistry.JOB_CARD.get())) {
                p.getInventory().setItem(i, ItemStack.EMPTY);
                return s;
            }
        }
        return null;
    }

    private static int count(Container c, Item item) {
        int n = 0;
        for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).is(item)) n += c.getItem(i).getCount();
        return n;
    }

    private static WorkerData data(Mob mob) {
        return Workforce.data(mob);
    }

    private static boolean earned(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        return holder != null && p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    // --- proof 1: staff see copper chests and shelves -------------------------------------------------------------------

    /**
     * Two villagers on a site in daylight, each with an ordinary Hauling card printed from the Clipboard and posted on the
     * rack: one carries from a copper chest to a shelf, the other from a shelf to a copper chest. They punch in, take the
     * cards from the rack and move everything; the Clipboard marked all four (the copper chest as a chest).
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 2400)
    public static void staffHaulBetweenCopperChestsAndShelvesOnPrintedCards(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = dayClock(h, p);
        BlockPos a = new BlockPos(10, 6, 14), b = new BlockPos(22, 6, 14), cc = new BlockPos(10, 6, 18), d = new BlockPos(22, 6, 18);
        h.setBlock(a, block("minecraft:copper_chest"));
        h.setBlock(b, block("minecraft:birch_shelf"));
        h.setBlock(cc, block("minecraft:oak_shelf"));
        h.setBlock(d, block("minecraft:exposed_copper_chest"));
        Container chestA = (Container) h.getBlockEntity(a), shelfB = (Container) h.getBlockEntity(b);
        Container shelfC = (Container) h.getBlockEntity(cc), chestD = (Container) h.getBlockEntity(d);
        chestA.setItem(0, new ItemStack(Items.COBBLESTONE, 16));
        shelfC.setItem(0, new ItemStack(Items.DIRT, 16));
        ItemStack[] cards = new ItemStack[2];
        BlockPos[][] runs = {{a, b}, {cc, d}};
        for (int i = 0; i < 2; i++) {
            ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
            h.assertTrue(mark(h, p, board, CLOCK, false), "the board did not bind");
            h.assertTrue(mark(h, p, board, runs[i][0], false), "the Pick-Up was not marked: " + Refusals.lastDelivered(p));
            h.assertTrue(mark(h, p, board, runs[i][1], true), "the Drop-Off was not marked: " + Refusals.lastDelivered(p));
            ClipboardItem.edit(board, o -> o.withJob(WorkTable.HAULING));
            Order o = Order.of(board);
            h.assertTrue(o.pickUps().size() == 1 && o.pickUps().get(0).pos().equals(h.absolutePos(runs[i][0])), "the Pick-Up is " + o.pickUps());
            h.assertTrue(o.dropOffs().size() == 1 && o.dropOffs().get(0).pos().equals(h.absolutePos(runs[i][1])), "the Drop-Off is " + o.dropOffs());
            cards[i] = print(p, board);
            h.assertTrue(cards[i] != null, "the card did not print: " + Refusals.lastDelivered(p));
            c.rack().setStackInSlot(i, cards[i]);
        }
        Villager one = hire(h, p, EntityType.VILLAGER, new BlockPos(14, 6, 19));
        Villager two = hire(h, p, EntityType.VILLAGER, new BlockPos(18, 6, 19));
        h.succeedWhen(() -> {
            h.assertTrue(count(shelfB, Items.COBBLESTONE) == 16 && count(chestA, Items.COBBLESTONE) == 0,
                    "copper chest to shelf: " + count(shelfB, Items.COBBLESTONE) + " on the shelf, " + count(chestA, Items.COBBLESTONE) + " left");
            h.assertTrue(count(chestD, Items.DIRT) == 16 && count(shelfC, Items.DIRT) == 0,
                    "shelf to copper chest: " + count(chestD, Items.DIRT) + " in the chest, " + count(shelfC, Items.DIRT) + " left");
            h.assertTrue(data(one).has(WorkerData.FLAG_PUNCHED) && data(two).has(WorkerData.FLAG_PUNCHED), "they never punched in");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    // --- 4.1 the Mailroom ------------------------------------------------------------------------------------------------

    /**
     * A golem built over a copper chest is hired: the chest is its Home Desk. On Contract Sorting it takes from the desk
     * and puts each stack where vanilla would (the chest that holds that item, else an empty one), leaning in at each;
     * the stack with nowhere to go it shrugs at and puts back. A villager cannot read the card; the card refuses a barrel
     * Drop-Off and a plain chest as Pick-Up.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 2400)
    public static void aGolemSortsFromItsHomeDeskByVanillasRule(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = dayClock(h, p);
        BlockPos desk = new BlockPos(12, 6, 16), x = new BlockPos(20, 6, 14), y = new BlockPos(20, 6, 18), barrel = new BlockPos(24, 6, 16),
                plain = new BlockPos(8, 6, 12);
        h.setBlock(desk, block("minecraft:copper_chest"));
        h.setBlock(x, Blocks.CHEST);
        h.setBlock(y, Blocks.TRAPPED_CHEST);
        h.setBlock(barrel, Blocks.BARREL);
        h.setBlock(plain, Blocks.CHEST);
        Container deskC = (Container) h.getBlockEntity(desk), xC = (Container) h.getBlockEntity(x), yC = (Container) h.getBlockEntity(y);
        deskC.setItem(0, new ItemStack(Items.COBBLESTONE, 16));
        deskC.setItem(1, new ItemStack(Items.DIRT, 16));
        deskC.setItem(2, new ItemStack(Items.GOLD_INGOT, 4));
        xC.setItem(0, new ItemStack(Items.COBBLESTONE, 1));
        Mob golem = hire(h, p, golemType(), desk.above());
        h.assertTrue(h.absolutePos(desk).equals(Mailroom.homeDesk(h.getLevel(), golem)), "the Home Desk is " + Mailroom.homeDesk(h.getLevel(), golem));
        h.assertTrue(earned(h, p, "automation_is_coming"), "Automation Is Coming was not earned");
        Villager v = hire(h, p, EntityType.VILLAGER, new BlockPos(16, 6, 19));
        h.runAfterDelay(25, () -> {
            h.assertTrue(c.has(golem.getUUID()), "setup: the golem did not join the clock");
            ItemStack bad = new ItemStack(WorkRegistry.CLIPBOARD.get());
            mark(h, p, bad, CLOCK, false);
            ClipboardItem.edit(bad, o -> o.withJob(WorkTable.CONTRACT_SORTING));
            mark(h, p, bad, barrel, true);
            h.assertTrue(print(p, bad) == null && "copper.contract.chests".equals(Refusals.lastDelivered(p)), "a barrel Drop-Off printed: " + Refusals.lastDelivered(p));
            ItemStack bad2 = new ItemStack(WorkRegistry.CLIPBOARD.get());
            mark(h, p, bad2, CLOCK, false);
            ClipboardItem.edit(bad2, o -> o.withJob(WorkTable.CONTRACT_SORTING));
            mark(h, p, bad2, x, true);
            mark(h, p, bad2, plain, false);
            h.assertTrue(print(p, bad2) == null && "copper.contract.copper".equals(Refusals.lastDelivered(p)), "a plain chest Pick-Up printed: " + Refusals.lastDelivered(p));
            ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
            mark(h, p, board, CLOCK, false);
            ClipboardItem.edit(board, o -> o.withJob(WorkTable.CONTRACT_SORTING));
            h.assertTrue(mark(h, p, board, x, true) && mark(h, p, board, y, true), "the Drop-Offs were not marked");
            ItemStack card = print(p, board);
            h.assertTrue(card != null, "Contract Sorting did not print: " + Refusals.lastDelivered(p));
            h.assertFalse(JobCardItem.give(p, card.copy(), v), "a villager took Contract Sorting");
            h.assertTrue("card.contract_sorting".equals(Refusals.lastDelivered(p)), "the villager said " + Refusals.lastDelivered(p));
            c.rack().setStackInSlot(0, card);
            h.succeedWhen(() -> {
                h.assertTrue(count(xC, Items.COBBLESTONE) == 17, "the chest that held cobblestone has " + count(xC, Items.COBBLESTONE));
                h.assertTrue(count(yC, Items.DIRT) == 16, "the empty chest has " + count(yC, Items.DIRT) + " dirt");
                h.assertTrue(count(deskC, Items.GOLD_INGOT) == 4 && count(deskC, Items.COBBLESTONE) + count(deskC, Items.DIRT) == 0,
                        "the desk: " + count(deskC, Items.GOLD_INGOT) + " gold, " + count(deskC, Items.COBBLESTONE) + " stone, " + count(deskC, Items.DIRT) + " dirt");
                h.assertTrue(!data(golem).carrying(), "it still carries " + data(golem).carried);
                h.assertTrue(Fx.count(Fx.GOLEM_SHRUG, golem.getId()) >= 1, "no shrug at the gold");
                h.assertTrue(Fx.count(Fx.GOLEM_LEAN, golem.getId()) >= 4, "leaned in " + Fx.count(Fx.GOLEM_LEAN, golem.getId()) + " times");
                h.getLevel().getServer().getPlayerList().remove(p);
            });
        });
    }

    /** An empty hand on a staff golem: its stage's noise, said; the golem keeps what it holds. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void aStaffGolemRingsByItsStage(GameTestHelper h) {
        ServerPlayer p = boss(h);
        poweredClock(h, p);
        Mob golem = hire(h, p, golemType(), new BlockPos(16, 6, 16));
        golem.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        int before = Mailroom.SAID.size();
        p.interactOn(golem, InteractionHand.MAIN_HAND);
        h.assertTrue(Mailroom.SAID.size() > before && Mailroom.SAID.get(Mailroom.SAID.size() - 1).equals("rung " + Math.max(0, Copper.stage(golem))),
                "the ring said " + (Mailroom.SAID.isEmpty() ? "nothing" : Mailroom.SAID.get(Mailroom.SAID.size() - 1)));
        h.assertTrue(golem.getMainHandItem().is(Items.STICK), "the golem gave up what it held");
        done(h, p);
    }

    // --- 4.3 Company Scrip ---------------------------------------------------------------------------------------------

    /**
     * A zombie whose wage is missing takes Scrip from the drawer at dawn: paid (no unpaid run), 3 morale down. A golem
     * paid in Scrip has not noticed (a wage's +10). Scrip by hand is refused. The recipe is there.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32")
    public static void scripPaysAtDawnAndCostsMorale(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = poweredClock(h, p);
        Mob zombie = hire(h, p, EntityType.ZOMBIE, new BlockPos(14, 6, 16));
        Mob golem = hire(h, p, golemType(), new BlockPos(18, 6, 16));
        h.assertTrue(c.join(zombie) && c.join(golem), "setup: the clock had no room");
        c.drawer().insertItem(0, new ItemStack(MailRegistry.SCRIP.get(), 2), false);
        long day = Staff.day(h.getLevel());
        for (Mob m : List.of(zombie, golem)) {
            StaffFile f = Staff.of(m);
            f.lastDawn = day - 1;
            f.paidThrough = day - 1;
            f.morale = 50;
            m.setData(ModRegistry.STAFF, f);
        }
        Shifts.dawn(c, zombie);
        Shifts.dawn(c, golem);
        StaffFile z = Staff.of(zombie), g = Staff.of(golem);
        h.assertTrue(z.morale == 50 + Scrip.MORALE, "the zombie's morale is " + z.morale);
        h.assertTrue(z.paidThrough == day && z.career.unpaidRun == 0, "the zombie was not counted as paid");
        h.assertTrue(g.morale == 60, "the golem's morale is " + g.morale);
        int left = 0;
        for (int i = 0; i < TimeClockBlockEntity.DRAWER; i++) if (c.drawer().getStackInSlot(i).is(MailRegistry.SCRIP.get())) left += c.drawer().getStackInSlot(i).getCount();
        h.assertTrue(left == 0, "Scrip left in the drawer: " + left);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MailRegistry.SCRIP.get()));
        p.interactOn(zombie, InteractionHand.MAIN_HAND);
        h.assertTrue("copper.scrip_by_hand".equals(Refusals.lastDelivered(p)), "Scrip by hand said " + Refusals.lastDelivered(p));
        h.assertTrue(h.getLevel().getRecipeManager().byKey(HeadInAJar.id("scrip")).isPresent(), "no Scrip recipe");
        done(h, p);
    }

    // --- 4.20 the Inbox ------------------------------------------------------------------------------------------------

    /** Sneak + Use on a copper Drop-Off makes it the site's Inbox; a haul with a full Drop-Off goes into it. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 1200)
    public static void theInboxTakesALoadWithNowhereToGo(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = poweredClock(h, p);
        BlockPos in = new BlockPos(16, 6, 12), from = new BlockPos(11, 6, 16), to = new BlockPos(21, 6, 16);
        h.setBlock(in, block("minecraft:copper_chest"));
        h.setBlock(from, Blocks.CHEST);
        h.setBlock(to, Blocks.CHEST);
        Container inbox = (Container) h.getBlockEntity(in), fromC = (Container) h.getBlockEntity(from), toC = (Container) h.getBlockEntity(to);
        fromC.setItem(0, new ItemStack(Items.DIRT, 20));
        for (int i = 0; i < toC.getContainerSize(); i++) toC.setItem(i, new ItemStack(Items.STONE, 64));
        ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
        mark(h, p, board, CLOCK, false);
        h.assertTrue(mark(h, p, board, in, true) && Order.of(board).dropOffs().size() == 1, "setup: the copper Drop-Off was not marked");
        h.assertTrue(mark(h, p, board, in, true), "the Inbox was not marked");
        h.assertTrue(h.absolutePos(in).equals(Inbox.at(h.getLevel(), c.site())), "the site's Inbox is " + Inbox.at(h.getLevel(), c.site()));
        h.assertTrue(Order.of(board).stops().isEmpty(), "the Inbox is still a stop on the board");
        Villager v = hire(h, p, EntityType.VILLAGER, new BlockPos(16, 6, 18));
        h.assertTrue(c.join(v), "setup: the clock had no room");
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(Order.EMPTY.withClock(c.site()).withJob(WorkTable.HAULING).withStops(List.of(
                new Order.Stop(h.absolutePos(from), Direction.UP, false, ItemStack.EMPTY, false),
                new Order.Stop(h.absolutePos(to), Direction.UP, true, ItemStack.EMPTY, false))), "Boss", 0));
        h.assertTrue(JobCardItem.give(p, card, v), "setup: the card was refused: " + Refusals.lastDelivered(p));
        WorkerData d = data(v);
        d.shift = WorkerData.Shift.REDSTONE;
        d.state = WorkerData.State.ON_JOB;
        h.succeedWhen(() -> {
            h.assertTrue(count(inbox, Items.DIRT) == 20 && count(fromC, Items.DIRT) == 0, "in the Inbox " + count(inbox, Items.DIRT) + ", left " + count(fromC, Items.DIRT));
            h.assertTrue(Inbox.EVENTS.stream().anyMatch(e -> e.equals("delivered " + h.absolutePos(in).toShortString())), "no Inbox line");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    // --- 4.18 the Poppy Commendation -----------------------------------------------------------------------------------

    /**
     * A staff iron golem holds a poppy out to a staff copper golem; it goes on the antenna (+5 at dawn). A Hard Hat is
     * then refused, a poppy by hand is refused, and shears take it off: withdrawn.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 300)
    public static void anIronGolemCommendsACopperGolem(GameTestHelper h) {
        ServerPlayer p = boss(h);
        poweredClock(h, p);
        IronGolem iron = hire(h, p, EntityType.IRON_GOLEM, new BlockPos(14, 6, 16));
        Mob golem = hire(h, p, golemType(), new BlockPos(17, 6, 16));
        h.assertTrue(Commendation.offer(iron, h.getLevel()), "no poppy was held out");
        h.runAfterDelay(Commendation.HOLD_TICKS + 5, () -> {
            h.assertTrue(!Equipment.poppy(golem).isEmpty(), "no poppy on the antenna");
            StaffFile f = Staff.of(golem);
            f.morale = 50;
            Commendation.dawn(golem, f);
            h.assertTrue(f.morale == 50 + Commendation.MORALE, "a commended dawn moved morale to " + f.morale);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(WorkRegistry.HARD_HAT.get()));
            p.interactOn(golem, InteractionHand.MAIN_HAND);
            h.assertTrue("copper.antenna_taken".equals(Refusals.lastDelivered(p)), "a hat on a commended golem said " + Refusals.lastDelivered(p));
            h.assertTrue(!Equipment.poppy(golem).isEmpty(), "the hat took the poppy's place");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POPPY));
            p.interactOn(golem, InteractionHand.MAIN_HAND);
            h.assertTrue("copper.poppy_garden".equals(Refusals.lastDelivered(p)), "a poppy by hand said " + Refusals.lastDelivered(p));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
            p.interactOn(golem, InteractionHand.MAIN_HAND);
            h.assertTrue(Equipment.poppy(golem).isEmpty(), "the shears left the poppy on");
            // vanilla notices an equipment change on the wearer's next tick
            h.runAfterDelay(5, () -> {
                h.assertTrue(Commendation.EVENTS.contains("withdrawn " + golem.getUUID()), "no withdrawal");
                done(h, p);
            });
        });
    }

    // --- 4.17 seconded golems ------------------------------------------------------------------------------------------

    /** A golem body with a head seated turns to a statue: the head goes into the post, the collar is set down. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 200)
    public static void aSecondedGolemThatTurnsToAStatueRetiresInPlace(GameTestHelper h) {
        ServerPlayer p = boss(h);
        BlockPos at = new BlockPos(16, 6, 16);
        Mob host = h.spawn(golemType(), at);
        host.setHealth(1);
        p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        SurgicalSawItem.saw(p, new ItemStack(ModRegistry.SURGICAL_SAW.get()), host, InteractionHand.MAIN_HAND);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SecondRegistry.SECONDMENT_COLLAR.get()));
        Secondment.instrument(p, p, p.getMainHandItem(), host, InteractionHand.MAIN_HAND);
        Mob allay = EntityType.ALLAY.create(h.getLevel());
        p.setItemInHand(InteractionHand.MAIN_HAND, JarredHeadItem.of(allay));
        Secondment.instrument(p, p, p.getMainHandItem(), host, InteractionHand.MAIN_HAND);
        h.assertTrue(Secondees.seated(host), "setup: the allay head did not seat: " + Refusals.lastDelivered(p));
        // the golem petrifies as vanilla does it: the statue first, then the body discarded
        h.setBlock(at, block("minecraft:oxidized_copper_golem_statue"));
        host.discard();
        AABB around = new AABB(h.absolutePos(at)).inflate(3);
        h.assertTrue(SecondedGolems.EVENTS.contains("retired " + h.absolutePos(at).toShortString()), "it did not retire in place");
        h.assertTrue(!h.getLevel().getEntitiesOfClass(RedundancyPackageEntity.class, around).isEmpty(), "no package for the head");
        h.assertTrue(h.getLevel().getEntitiesOfClass(ItemEntity.class, around).stream().anyMatch(e -> e.getItem().is(SecondRegistry.SECONDMENT_COLLAR.get())),
                "the collar was not set down");
        done(h, p);
    }
}
