package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.Genetics;
import com.coolfreeze23.headinajar.genetics.Serum;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.ClipboardItem;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.JobCardItem;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.menu.ClipboardMenu;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.SecondRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.sniffer.SnifferDig;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.second.SecondeeData;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.second.Secondment;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.Movers;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.staff.work.jobs.Jobs;
import com.coolfreeze23.headinajar.staff.work.jobs.Noses;
import com.coolfreeze23.headinajar.staff.work.jobs.Survey;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.TorchflowerCropBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sniffers at work (0.8.1): the Survey card (the dig as vanilla does it, on the worker's own saved cooldown, never one of
 * its remembered spots, each find carried to the Drop-Off), its refusals, Truffle Season on a pig body (its own saved
 * memory, the halved cooldown from 50% team sync), Security and the detail by smell, the guards' preference for what a
 * nose pointed at, the new pairings, the Removals Van, Ancient Stock, Farmers planting both seeds, the memo bits, old
 * saves, and the cost bench (a yard of surveying sniffers against a yard of farmers).
 * <p>
 * {@code platform32}: 32 x 10 x 32, dirt under a grass floor whose top is helper y 5; creatures stand at y 6. Grass is
 * sniffer-diggable. Workers are on the Redstone shift with the clock powered, so nothing waits on the hour.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class SnifferWorkGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 22);
    private static final String COST = "sniffer_cost";

    // --- set-up -------------------------------------------------------------------------------------------------------

    private static ServerPlayer boss(GameTestHelper h) {
        return TestPlayers.at(h, "Boss", new BlockPos(1, 6, 1));
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** A Time Clock of {@code owner}'s at {@code at}, powered (the Redstone shift runs). */
    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner, BlockPos at) {
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(at);
        c.setOwner(owner);
        return c;
    }

    /** A creature hired through the Lanyard, joined to the clock, paid ahead (a dawn in the test never sends it asking). */
    private static <T extends Mob> T hire(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity clock, EntityType<T> type, BlockPos at) {
        T mob = h.spawn(type, at);
        if (mob instanceof net.minecraft.world.entity.monster.Enemy) mob.setHealth(mob.getMaxHealth() * 0.5f);
        boolean hired = Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), mob);
        h.assertTrue(hired, "setup: could not hire a " + type + ": " + Refusals.lastDelivered(p));
        h.assertTrue(clock.join(mob), "setup: the clock had no room");
        paidAhead(h, mob);
        return mob;
    }

    private static void paidAhead(GameTestHelper h, Mob mob) {
        StaffFile f = Staff.of(mob);
        if (f == null) return;
        f.paidThrough = Staff.day(h.getLevel()) + 10;
        mob.setData(ModRegistry.STAFF, f);
    }

    private static ChestBlockEntity chest(GameTestHelper h, BlockPos at, ItemStack... items) {
        h.setBlock(at, Blocks.CHEST);
        ChestBlockEntity c = (ChestBlockEntity) h.getBlockEntity(at);
        for (int i = 0; i < items.length; i++) c.setItem(i, items[i]);
        return c;
    }

    private static Order.Stop pickUp(GameTestHelper h, BlockPos at) {
        return new Order.Stop(h.absolutePos(at), Direction.UP, false, ItemStack.EMPTY, false);
    }

    private static Order.Stop dropOff(GameTestHelper h, BlockPos at) {
        return new Order.Stop(h.absolutePos(at), Direction.UP, true, ItemStack.EMPTY, false);
    }

    private static Order.Area area(GameTestHelper h, BlockPos a, BlockPos b) {
        return new Order.Area(h.absolutePos(a), h.absolutePos(b));
    }

    private static ItemStack card(TimeClockBlockEntity clock, String job, List<Order.Stop> stops, List<Order.Area> areas) {
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        Order o = Order.EMPTY.withClock(clock.site()).withJob(job).withStops(stops).withAreas(areas);
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(o, "Boss", 0));
        return card;
    }

    /** Gives the card by hand (the real path) and puts the worker on the job, on the Redstone shift. */
    private static WorkerData work(GameTestHelper h, ServerPlayer p, Mob mob, ItemStack card) {
        boolean given = JobCardItem.give(p, card, mob);
        h.assertTrue(given, "setup: the card was refused: " + Refusals.lastDelivered(p));
        WorkerData d = Workforce.data(mob);
        d.shift = WorkerData.Shift.REDSTONE;
        d.state = WorkerData.State.ON_JOB;
        return d;
    }

    private static int count(ChestBlockEntity c) {
        int n = 0;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            if (s.is(Items.TORCHFLOWER_SEEDS) || s.is(Items.PITCHER_POD)) n += s.getCount();
        }
        return n;
    }

    /** Whether a block (absolute) is inside the box between two corners given relative to the test (any rotation). */
    private static boolean inside(GameTestHelper h, BlockPos at, BlockPos relA, BlockPos relB) {
        BlockPos a = h.absolutePos(relA), b = h.absolutePos(relB);
        return at.getX() >= Math.min(a.getX(), b.getX()) && at.getX() <= Math.max(a.getX(), b.getX())
                && at.getY() >= Math.min(a.getY(), b.getY()) && at.getY() <= Math.max(a.getY(), b.getY())
                && at.getZ() >= Math.min(a.getZ(), b.getZ()) && at.getZ() <= Math.max(a.getZ(), b.getZ());
    }

    private static int tasks(Mob mob) {
        StaffFile f = Staff.of(mob);
        return f == null ? 0 : f.tasks;
    }

    private static boolean earned(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        h.assertTrue(holder != null, "no advancement " + id);
        return p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /** A host made by the saw (worn down first). */
    private static <T extends Mob> T host(GameTestHelper h, ServerPlayer p, EntityType<T> type, BlockPos at) {
        T mob = h.spawn(type, at);
        mob.setHealth(1);
        p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        SurgicalSawItem.saw(p, new ItemStack(ModRegistry.SURGICAL_SAW.get()), mob, InteractionHand.MAIN_HAND);
        h.assertTrue(Hosts.isHost(mob), "setup: the saw made no " + type.getDescription().getString() + " host: " + Refusals.lastDelivered(p));
        return mob;
    }

    /** The collar and then a jarred head of {@code headType}, each pressed on with the player's hand; the canister filled. */
    private static SecondeeData second(GameTestHelper h, ServerPlayer p, Mob host, EntityType<? extends Mob> headType) {
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SecondRegistry.SECONDMENT_COLLAR.get()));
        Secondment.instrument(p, p, p.getMainHandItem(), host, InteractionHand.MAIN_HAND);
        Mob head = headType.create(h.getLevel());
        h.assertTrue(head != null, "setup: no " + headType);
        p.setItemInHand(InteractionHand.MAIN_HAND, JarredHeadItem.of(head));
        Secondment.instrument(p, p, p.getMainHandItem(), host, InteractionHand.MAIN_HAND);
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.assertTrue(Secondees.seated(host), "setup: the " + headType.getDescription().getString() + " head did not seat on the "
                + host.getType().getDescription().getString() + ": " + Refusals.lastDelivered(p));
        SecondeeData d = Secondees.data(host);
        d.canister = SecondeeData.CANISTER;
        return d;
    }

    /** A sniffer surveying a 9 by 9 meadow at x 6-14, z 6-14 with a chest at (20, 6, 10) for the finds. */
    private static Sniffer surveyor(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity clock, ChestBlockEntity[] chest) {
        chest[0] = chest(h, new BlockPos(20, 6, 10));
        Sniffer s = hire(h, p, clock, EntityType.SNIFFER, new BlockPos(10, 6, 17));
        work(h, p, s, card(clock, WorkTable.SURVEY, List.of(dropOff(h, new BlockPos(20, 6, 10))),
                List.of(area(h, new BlockPos(6, 5, 6), new BlockPos(14, 5, 14)))));
        return s;
    }

    // --- the Survey card: the dig, the find, the memory, the cooldown ------------------------------------------------

    /** It digs fresh grass in its area as vanilla does, carries the find to the Drop-Off; a task, the advancement. */
    @GameTest(template = "platform32", timeoutTicks = 1600)
    public static void aSurveyingSnifferDigsAndDeliversItsFind(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        ChestBlockEntity[] chest = new ChestBlockEntity[1];
        Sniffer s = surveyor(h, p, clock, chest);
        int before = tasks(s);
        long start = h.getLevel().getGameTime();
        h.succeedWhen(() -> {
            h.assertTrue(count(chest[0]) == 1, "finds delivered: " + count(chest[0]));
            h.assertTrue(tasks(s) == before + 1, "the find was not one task: " + (tasks(s) - before));
            List<GlobalPos> memory = SnifferDig.explored(s);
            h.assertTrue(memory.size() == 1, "remembered spots: " + memory);
            BlockPos dug = memory.get(0).pos();
            h.assertTrue(h.getLevel().getBlockState(dug).is(Blocks.GRASS_BLOCK), "it remembers a spot that is not the grass: " + dug);
            h.assertTrue(inside(h, dug, new BlockPos(6, 5, 6), new BlockPos(14, 5, 14)), "it dug outside its area at " + dug);
            WorkerData d = Workforce.data(s);
            long now = h.getLevel().getGameTime();
            h.assertTrue(d.surveyReady > now && d.surveyReady <= now + Survey.COOLDOWN && d.surveyReady >= start + Survey.COOLDOWN,
                    "the cooldown runs to " + d.surveyReady + " at " + now);
            h.assertTrue(earned(h, p, "field_work"), "no Field Work");
            h.assertTrue(Memos.told(p, Memos.Memo.SURVEYING) == 1, "the surveying memo went out " + Memos.told(p, Memos.Memo.SURVEYING) + " times");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /** On its cooldown it never digs, though fresh grass is all round it. */
    @GameTest(template = "platform32", timeoutTicks = 500)
    public static void theSurveyCooldownHoldsOnStaff(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        ChestBlockEntity[] chest = new ChestBlockEntity[1];
        Sniffer s = surveyor(h, p, clock, chest);
        Workforce.data(s).surveyReady = h.getLevel().getGameTime() + Survey.COOLDOWN;
        h.onEachTick(() -> h.assertFalse(SnifferDig.digging(s), "it dug on its cooldown"));
        h.runAfterDelay(400, () -> {
            h.assertTrue(count(chest[0]) == 0, "a find came on the cooldown");
            h.assertTrue(SnifferDig.explored(s).isEmpty(), "it remembers a dig on the cooldown");
            done(h, p);
        });
    }

    /** The cooldown and the explored memory are saved with the worker and read back (an old save has neither). */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void theCooldownAndTheMemorySurviveASave(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        Sniffer s = hire(h, p, clock, EntityType.SNIFFER, new BlockPos(10, 6, 10));
        long ready = h.getLevel().getGameTime() + 1234;
        Workforce.data(s).surveyReady = ready;
        // more than vanilla keeps: the newest and the last 20 behind it stay
        for (int i = 0; i < 25; i++) SnifferDig.remember(s, h.absolutePos(new BlockPos(i, 5, 3)));
        List<GlobalPos> memory = SnifferDig.explored(s);
        h.assertTrue(memory.size() == SnifferDig.MEMORY + 1, "kept " + memory.size() + " spots, not " + (SnifferDig.MEMORY + 1));
        h.assertTrue(memory.get(0).pos().equals(h.absolutePos(new BlockPos(24, 5, 3))), "the newest is not first");
        h.assertTrue(SnifferDig.checkSpot(s, h.absolutePos(new BlockPos(20, 5, 3))) == SnifferDig.REMEMBERS, "a remembered spot is diggable");
        CompoundTag tag = new CompoundTag();
        s.saveWithoutId(tag);
        Sniffer back = EntityType.SNIFFER.create(h.getLevel());
        back.load(tag);
        WorkerData d = Workforce.data(back);
        h.assertTrue(d != null && d.surveyReady == ready, "the cooldown came back as " + (d == null ? "no record" : d.surveyReady));
        h.assertTrue(SnifferDig.explored(back).equals(memory), "the memory came back as " + SnifferDig.explored(back));
        // a worker saved before 0.8.1 has no cooldown: it may dig at once
        Tag old = WorkerData.CODEC.encodeStart(NbtOps.INSTANCE, Workforce.data(s)).getOrThrow();
        ((CompoundTag) old).remove("survey_ready");
        WorkerData oldRecord = WorkerData.CODEC.parse(NbtOps.INSTANCE, old).getOrThrow();
        h.assertTrue(oldRecord.surveyReady == 0 && oldRecord.employer.equals(p.getUUID()), "an old record read wrong");
        done(h, p);
    }

    /** A spot it remembers is never dug again: an area of one remembered grass block stays undug. */
    @GameTest(template = "platform32", timeoutTicks = 400)
    public static void itNeverDigsASpotItRemembers(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        // one grass block in a ring of stone, nothing diggable under it
        for (int x = 7; x <= 13; x++) for (int z = 7; z <= 13; z++) h.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
        h.setBlock(new BlockPos(10, 5, 10), Blocks.GRASS_BLOCK);
        h.setBlock(new BlockPos(10, 4, 10), Blocks.STONE);
        chest(h, new BlockPos(20, 6, 10));
        Sniffer s = hire(h, p, clock, EntityType.SNIFFER, new BlockPos(10, 6, 16));
        SnifferDig.remember(s, h.absolutePos(new BlockPos(10, 5, 10)));
        work(h, p, s, card(clock, WorkTable.SURVEY, List.of(dropOff(h, new BlockPos(20, 6, 10))),
                List.of(area(h, new BlockPos(10, 5, 10), new BlockPos(10, 5, 10)))));
        h.onEachTick(() -> h.assertFalse(SnifferDig.digging(s), "it dug a spot it remembers"));
        h.runAfterDelay(300, () -> {
            h.assertTrue(SnifferDig.explored(s).size() == 1, "it dug: " + SnifferDig.explored(s));
            done(h, p);
        });
    }

    // --- refusals ---------------------------------------------------------------------------------------------------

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

    /** The Clipboard: Survey on the order screen; no area, no Drop-Off, no soil and no nose on the roster each refuse. */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void theClipboardPrintsASurveyOnlyForANose(GameTestHelper h) {
        ServerPlayer p = boss(h);
        p.getAbilities().instabuild = true;
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, board);
        h.assertTrue(mark(h, p, board, CLOCK, false), "setup: the Clipboard did not bind");
        // the order screen's fifth job button picks Survey
        ClipboardMenu menu = new ClipboardMenu(0, p.getInventory(), InteractionHand.MAIN_HAND);
        h.assertTrue(menu.clickMenuButton(p, ClipboardMenu.JOB + WorkTable.JOBS.indexOf(WorkTable.SURVEY)), "the Survey button did nothing");
        h.assertTrue(WorkTable.SURVEY.equals(Order.of(board).job()), "the order is on " + Order.of(board).job());
        h.assertFalse(ClipboardItem.print(p, board), "a survey with no area printed");
        h.assertTrue("survey.no_soil".equals(Refusals.lastDelivered(p)), "said " + Refusals.lastDelivered(p));
        // a meadow, no Drop-Off
        mark(h, p, board, new BlockPos(10, 5, 8), false);
        mark(h, p, board, new BlockPos(14, 5, 12), false);
        h.assertTrue(Order.of(board).areas().size() == 1, "setup: the meadow was not marked");
        chest(h, new BlockPos(20, 6, 10));
        h.assertFalse(ClipboardItem.print(p, board), "a survey with no Drop-Off printed");
        h.assertTrue("survey.drop_off".equals(Refusals.lastDelivered(p)), "said " + Refusals.lastDelivered(p));
        mark(h, p, board, new BlockPos(20, 6, 10), true);
        // nobody with a nose on the roster (a cow)
        hire(h, p, clock, EntityType.COW, new BlockPos(24, 6, 24));
        h.assertFalse(ClipboardItem.print(p, board), "a survey printed with no nose on site");
        h.assertTrue("survey.nobody".equals(Refusals.lastDelivered(p)), "said " + Refusals.lastDelivered(p));
        hire(h, p, clock, EntityType.SNIFFER, new BlockPos(24, 6, 18));
        h.assertTrue(ClipboardItem.print(p, board), "a survey with a sniffer on site was refused: " + Refusals.lastDelivered(p));
        // an area of stone (after the first refusal's quiet spell: the same line twice in a moment is said once)
        h.runAfterDelay(Refusals.DEBOUNCE + 2, () -> {
            mark(h, p, board, new BlockPos(10, 5, 8), false);
            // (inside the site's box: the clock at z 22 reaches z 6)
            for (int x = 4; x <= 6; x++) for (int z = 10; z <= 12; z++) for (int y = 4; y <= 7; y++) h.setBlock(new BlockPos(x, y, z), y <= 5 ? Blocks.STONE : Blocks.AIR);
            mark(h, p, board, new BlockPos(4, 5, 10), false);
            mark(h, p, board, new BlockPos(6, 5, 12), false);
            h.assertTrue(Order.of(board).areas().size() == 1, "setup: the stone was not marked: " + Order.of(board).areas());
            h.assertFalse(ClipboardItem.print(p, board), "a survey of stone printed");
            h.assertTrue("survey.no_soil".equals(Refusals.lastDelivered(p)), "said " + Refusals.lastDelivered(p));
            done(h, p);
        });
    }

    /** By hand: anyone without a nose is told so; a sniffer head on a body that is not a pig is told only a pig roots. */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void onlyANoseTakesASurveyCard(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        List<Order.Area> meadow = List.of(area(h, new BlockPos(6, 5, 6), new BlockPos(14, 5, 14)));
        List<Order.Stop> stops = List.of(dropOff(h, new BlockPos(20, 6, 10)));
        chest(h, new BlockPos(20, 6, 10));
        var cow = hire(h, p, clock, EntityType.COW, new BlockPos(24, 6, 24));
        h.assertFalse(JobCardItem.give(p, card(clock, WorkTable.SURVEY, stops, meadow), cow), "a cow took a Survey card");
        h.assertTrue("survey.nose".equals(Refusals.lastDelivered(p)), "said " + Refusals.lastDelivered(p));
        Mob bull = host(h, p, EntityType.COW, new BlockPos(4, 6, 24));
        second(h, p, bull, EntityType.SNIFFER);
        clock.join(bull);
        h.assertFalse(JobCardItem.give(p, card(clock, WorkTable.SURVEY, stops, meadow), bull), "a sniffer head on a cow took a Survey card");
        h.assertTrue("survey.body".equals(Refusals.lastDelivered(p)), "said " + Refusals.lastDelivered(p));
        Sniffer s = hire(h, p, clock, EntityType.SNIFFER, new BlockPos(10, 6, 17));
        h.assertTrue(JobCardItem.give(p, card(clock, WorkTable.SURVEY, stops, meadow), s), "a sniffer refused: " + Refusals.lastDelivered(p));
        // and a sniffer takes Security now, and Hauling as before
        h.assertTrue(Jobs.refusal(s, card(clock, WorkTable.SECURITY, List.of(), List.of()).get(WorkRegistry.JOB_CARD_DATA.get())) == null,
                "a sniffer refuses Security");
        done(h, p);
    }

    // --- Truffle Season -----------------------------------------------------------------------------------------------

    /** A pig with a sniffer head roots for the card: the find to the Drop-Off, its spot in the collar's record, the rest. */
    @GameTest(template = "platform32", timeoutTicks = 1600)
    public static void truffleSeasonAPigRootsForTheSniffer(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        ChestBlockEntity box = chest(h, new BlockPos(20, 6, 10));
        Pig pig = host(h, p, EntityType.PIG, new BlockPos(10, 6, 17));
        SecondeeData sd = second(h, p, pig, EntityType.SNIFFER);
        h.assertTrue(clock.join(pig), "setup: the clock had no room");
        paidAhead(h, pig);
        // below half sync it finds as a sniffer does; from half sync, twice as often
        sd.teamSync = 30;
        h.assertTrue(Survey.cooldown(pig) == Survey.COOLDOWN, "a pig at 30% sync waits " + Survey.cooldown(pig));
        sd.teamSync = 60;
        h.assertTrue(Survey.cooldown(pig) == Survey.TRUFFLE_COOLDOWN, "a pig at 60% sync waits " + Survey.cooldown(pig));
        work(h, p, pig, card(clock, WorkTable.SURVEY, List.of(dropOff(h, new BlockPos(20, 6, 10))),
                List.of(area(h, new BlockPos(6, 5, 6), new BlockPos(14, 5, 14)))));
        long start = h.getLevel().getGameTime();
        h.succeedWhen(() -> {
            h.assertTrue(count(box) == 1, "finds delivered: " + count(box));
            h.assertTrue(sd.explored.size() == 1, "the collar remembers " + sd.explored);
            BlockPos rooted = sd.explored.get(0).pos();
            h.assertTrue(inside(h, rooted, new BlockPos(6, 5, 6), new BlockPos(14, 5, 14)), "it rooted outside its area at " + rooted);
            WorkerData d = Workforce.data(pig);
            h.assertTrue(d.surveyReady >= start + Survey.TRUFFLE_COOLDOWN && d.surveyReady < start + Survey.COOLDOWN, "the truffle cooldown is " + d.surveyReady);
            h.assertTrue(earned(h, p, "truffle_season"), "no Truffle Season");
            h.assertTrue(earned(h, p, "field_work"), "no Field Work");
            long lines = Secondment.said().stream().filter(x -> x.equals(p.getUUID() + "|" + Secondment.TRUFFLE)).count();
            h.assertTrue(lines == 1, "Truffle Season's line was said " + lines + " times");
            // the collar's memory is saved with it, and a remembered spot is never rooted again
            CompoundTag tag = new CompoundTag();
            pig.saveWithoutId(tag);
            Pig back = EntityType.PIG.create(h.getLevel());
            back.load(tag);
            SecondeeData again = Secondees.data(back);
            h.assertTrue(again != null && again.explored.equals(sd.explored), "the collar's memory came back as " + (again == null ? "none" : again.explored));
            h.assertTrue(Survey.remembers(pig, sd.explored.get(0).pos()), "the pig forgets where it rooted");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    // --- pairings and the Removals Van ------------------------------------------------------------------------------

    /** DOLORES's new lines, each once; and a sniffer body carries three stacks. */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void theNewPairingsAndTheRemovalsVan(GameTestHelper h) {
        ServerPlayer p = boss(h);
        h.assertTrue(Secondment.PAIRS.size() <= 32 && Secondment.PAIRS.stream().distinct().count() == Secondment.PAIRS.size(), "the pairing bits overflow");
        h.assertTrue(Secondment.PAIRS.indexOf("sniffer_pig") == 12 && Secondment.PAIRS.indexOf("piglin_strider") == 15, "an old pairing's bit moved");
        Mob wolf = host(h, p, EntityType.WOLF, new BlockPos(6, 6, 6));
        second(h, p, wolf, EntityType.SNIFFER);
        Mob van = host(h, p, EntityType.SNIFFER, new BlockPos(16, 6, 16));
        second(h, p, van, EntityType.ZOMBIE);
        for (String pair : new String[]{"sniffer_wolf", "zombie_sniffer"}) {
            long n = Secondment.said().stream().filter(x -> x.equals(p.getUUID() + "|" + pair)).count();
            h.assertTrue(n == 1, pair + " said " + n + " times");
        }
        // once: a second sniffer head on a second wolf says nothing new
        Mob wolf2 = host(h, p, EntityType.WOLF, new BlockPos(6, 6, 12));
        second(h, p, wolf2, EntityType.SNIFFER);
        long n = Secondment.said().stream().filter(x -> x.equals(p.getUUID() + "|sniffer_wolf")).count();
        h.assertTrue(n == 1, "sniffer_wolf said " + n + " times");
        WorkTable.Spec spec = WorkTable.of(van);
        h.assertTrue(spec != null && spec.carry() == Secondees.SNIFFER_BODY_CARRY, "a sniffer body carries " + (spec == null ? "nothing" : spec.carry()));
        // a living sniffer still carries its own one
        h.assertTrue(WorkTable.of(EntityType.SNIFFER).carry() == 1, "a living sniffer's carry changed");
        done(h, p);
    }

    // --- the Removals Van on the move -----------------------------------------------------------------------------------

    /**
     * A worker wider than a block is there where its walk ends: beside a chest its navigation leaves a sniffer up to two
     * blocks and more off the spot to stand (the van stopped 2.1 off and gave up, "Can't get there."). A block-wide one
     * is held to the old reach.
     */
    @GameTest(template = "platform32", timeoutTicks = 20)
    public static void aWideWorkerIsThereWhereItsWalkEnds(GameTestHelper h) {
        BlockPos spot = h.absolutePos(new BlockPos(10, 6, 10));
        Sniffer s = h.spawn(EntityType.SNIFFER, new BlockPos(10, 6, 10));
        s.setNoAi(true);
        s.moveTo(spot.getX() + 0.5 + 2.1, spot.getY(), spot.getZ() + 0.5);
        h.assertTrue(Movers.arrived(s, spot), "a sniffer 2.1 off its spot is not there");
        s.moveTo(spot.getX() + 0.5 + 2.2, spot.getY(), spot.getZ() + 0.5 + 1.4);
        h.assertTrue(Movers.arrived(s, spot), "a sniffer 2.2 and 1.4 off its spot is not there");
        s.moveTo(spot.getX() + 0.5 + 3.6, spot.getY(), spot.getZ() + 0.5);
        h.assertFalse(Movers.arrived(s, spot), "a sniffer 3.6 off its spot is there");
        Mob cow = h.spawn(EntityType.COW, new BlockPos(20, 6, 10));
        cow.setNoAi(true);
        cow.moveTo(spot.getX() + 0.5 + 0.7, spot.getY(), spot.getZ() + 0.5);
        h.assertTrue(Movers.arrived(cow, spot), "a cow 0.7 off its spot is not there");
        cow.moveTo(spot.getX() + 0.5 + 1.0, spot.getY(), spot.getZ() + 0.5);
        h.assertFalse(Movers.arrived(cow, spot), "a cow 1.0 off its spot is there (the old reach changed)");
        h.succeed();
    }

    /** A sniffer body with a villager's head on a Hauling card takes three stacks a trip from one chest to another. */
    @GameTest(template = "platform32", timeoutTicks = 1600)
    public static void aSnifferBodyHaulsThreeStacksATrip(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        ChestBlockEntity from = chest(h, new BlockPos(4, 6, 10), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.OAK_LOG, 64),
                new ItemStack(Items.SAND, 64), new ItemStack(Items.DIRT, 64), new ItemStack(Items.GRAVEL, 64));
        ChestBlockEntity to = chest(h, new BlockPos(26, 6, 10));
        Mob van = host(h, p, EntityType.SNIFFER, new BlockPos(14, 6, 14));
        second(h, p, van, EntityType.VILLAGER);
        h.assertTrue(clock.join(van), "setup: the clock had no room");
        paidAhead(h, van);
        WorkerData d = work(h, p, van, card(clock, WorkTable.HAULING, List.of(pickUp(h, new BlockPos(4, 6, 10)), dropOff(h, new BlockPos(26, 6, 10))), List.of()));
        int[] most = {0};
        h.onEachTick(() -> most[0] = Math.max(most[0], d.carried.size()));
        h.succeedWhen(() -> {
            int stacks = 0;
            for (int i = 0; i < to.getContainerSize(); i++) if (!to.getItem(i).isEmpty()) stacks++;
            h.assertTrue(stacks >= 3, "stacks delivered: " + stacks + " (it carried at most " + most[0] + " at once)");
            h.assertTrue(most[0] == Secondees.SNIFFER_BODY_CARRY, "it carried " + most[0] + " stacks at once");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    // --- Security and the detail by smell -----------------------------------------------------------------------------

    /** Through a wall: the hostile glows and is marked, the sniffer points at it and never strikes it; players are never smelled. */
    @GameTest(template = "platform32", timeoutTicks = 600)
    public static void aSnifferOnSecuritySmellsThroughAWallAndNeverFights(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        // a wall across z 14, three high, from one side of the floor to the other
        for (int x = 1; x <= 30; x++) for (int y = 6; y <= 8; y++) h.setBlock(new BlockPos(x, y, 14), Blocks.STONE);
        Husk husk = h.spawn(EntityType.HUSK, new BlockPos(16, 6, 9));
        husk.setNoAi(true);
        husk.setPersistenceRequired();
        float health = husk.getHealth();
        ServerPlayer sneak = TestPlayers.at(h, "Sneak", new BlockPos(18, 6, 18));
        sneak.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 2000, 0, false, false));
        Sniffer s = hire(h, p, clock, EntityType.SNIFFER, new BlockPos(16, 6, 18));
        work(h, p, s, card(clock, WorkTable.SECURITY, List.of(), List.of()));
        h.succeedWhen(() -> {
            h.assertTrue(husk.hasEffect(MobEffects.GLOWING), "the husk behind the wall does not glow");
            h.assertTrue(Noses.marked(husk), "the husk is not marked");
            String mine = Noses.HISTORY.stream().filter(x -> x.contains(s.getUUID() + " " + husk.getUUID())).findFirst().orElse(null);
            h.assertTrue(mine != null && mine.endsWith(" true"), "the find was not reported as out of sight: " + mine);
            h.assertTrue(husk.getHealth() == health, "the sniffer struck the husk");
            h.assertFalse(sneak.hasEffect(MobEffects.GLOWING), "the sniffer smelt a player");
            h.getLevel().getServer().getPlayerList().remove(p);
            h.getLevel().getServer().getPlayerList().remove(sneak);
        });
    }

    /** A guard goes for the hostile a nose pointed at before a nearer one it did not. */
    @GameTest(template = "platform32", timeoutTicks = 900)
    public static void guardsGoForWhatTheNosePointedAtFirst(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, new BlockPos(16, 6, 16));
        Husk near = h.spawn(EntityType.HUSK, new BlockPos(16, 6, 10));
        Husk marked = h.spawn(EntityType.HUSK, new BlockPos(16, 6, 25));
        for (Husk husk : new Husk[]{near, marked}) {
            husk.setNoAi(true);
            husk.setPersistenceRequired();
        }
        // the nose is 12 or more from the near husk and 4 from the far one
        Sniffer s = hire(h, p, clock, EntityType.SNIFFER, new BlockPos(16, 6, 29));
        work(h, p, s, card(clock, WorkTable.SECURITY, List.of(), List.of()));
        Vindicator guard = hire(h, p, clock, EntityType.VINDICATOR, new BlockPos(16, 6, 14));
        guard.setHealth(guard.getMaxHealth());
        h.runAfterDelay(40, () -> {
            h.assertTrue(Noses.marked(marked) && !Noses.marked(near), "setup: the nose marked " + Noses.marked(marked) + "/" + Noses.marked(near));
            work(h, p, guard, card(clock, WorkTable.SECURITY, List.of(), List.of()));
        });
        h.succeedWhen(() -> {
            h.assertFalse(marked.isAlive(), "the marked husk still stands");
            h.assertTrue(near.isAlive(), "the guard went for the nearer husk first");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /** On a player's detail a sniffer points at what is coming (and still never fights). */
    @GameTest(template = "platform32", timeoutTicks = 400)
    public static void aSnifferOnADetailPointsAtWhatIsComing(GameTestHelper h) {
        ServerPlayer p = boss(h);
        p.teleportTo(h.getLevel(), h.absolutePos(new BlockPos(16, 6, 20)).getX() + 0.5, h.absolutePos(new BlockPos(16, 6, 20)).getY(),
                h.absolutePos(new BlockPos(16, 6, 20)).getZ() + 0.5, 0, 0);
        Sniffer s = h.spawn(EntityType.SNIFFER, new BlockPos(16, 6, 17));
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), s), "setup: not hired");
        paidAhead(h, s);
        ItemStack whistle = new ItemStack(WorkRegistry.SUPERVISORS_WHISTLE.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, whistle);
        net.neoforged.neoforge.common.CommonHooks.onInteractEntity(p, s, InteractionHand.MAIN_HAND);
        h.assertTrue(com.coolfreeze23.headinajar.staff.work.Detail.on(s, p), "setup: the sniffer did not join the detail");
        Husk husk = h.spawn(EntityType.HUSK, new BlockPos(16, 6, 8));
        husk.setNoAi(true);
        husk.setPersistenceRequired();
        float health = husk.getHealth();
        h.succeedWhen(() -> {
            h.assertTrue(husk.hasEffect(MobEffects.GLOWING), "the husk coming does not glow");
            h.assertTrue(Noses.HISTORY.stream().anyMatch(x -> x.contains(s.getUUID() + " " + husk.getUUID())), "the sniffer never pointed");
            h.assertTrue(husk.getHealth() == health, "the sniffer struck the husk");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    // --- Ancient Stock, the Farmers, the memos, old saves ------------------------------------------------------------

    /** Torchflower seed and pitcher pod are +8 catalysts; a pitcher pod makes heirloom stock, which doubles the rare share. */
    @GameTest(template = "platform32", timeoutTicks = 20)
    public static void ancientStockCatalysts(GameTestHelper h) {
        h.assertTrue(Genetics.catalystBonus(new ItemStack(Items.TORCHFLOWER_SEEDS)) == 8, "torchflower seed");
        h.assertTrue(Genetics.catalystBonus(new ItemStack(Items.PITCHER_POD)) == 8, "pitcher pod");
        h.assertTrue(Genetics.catalystBonus(new ItemStack(Items.SLIME_BALL)) == 5 && Genetics.catalystBonus(new ItemStack(Items.NETHER_STAR)) == 40,
                "an old catalyst changed");
        h.assertTrue(Genetics.heirloom(new ItemStack(Items.PITCHER_POD)) && !Genetics.heirloom(new ItemStack(Items.TORCHFLOWER_SEEDS)), "heirloom");
        Serum plain = Genetics.splice(List.of(Gene.KEEN_NOSE), java.util.Map.of(Gene.KEEN_NOSE, 100f), 8);
        Serum heir = Genetics.splice(List.of(Gene.KEEN_NOSE), java.util.Map.of(Gene.KEEN_NOSE, 100f), 8, true);
        h.assertTrue(!plain.heirloom() && heir.heirloom() && plain.stability() == heir.stability(), "the splice");
        // an ordinary serum is saved as before (no new key); heirloom comes back; an old cassette reads as plain
        CompoundTag plainTag = plain.toTag(), heirTag = heir.toTag();
        h.assertFalse(plainTag.contains("heirloom"), "a plain serum saves a heirloom key");
        h.assertTrue(Serum.CODEC.parse(NbtOps.INSTANCE, heirTag).getOrThrow().heirloom(), "heirloom was not saved");
        // the mutation table, by the same dice: the rare share doubles, the dud stays
        int[] plainCounts = rolls(false), heirCounts = rolls(true);
        double plainRare = plainCounts[2] / 40000.0, heirRare = heirCounts[2] / 40000.0;
        h.assertTrue(Math.abs(plainRare - 0.08) < 0.01 && Math.abs(heirRare - 0.16) < 0.01, String.format(Locale.ROOT, "rare %.3f / %.3f", plainRare, heirRare));
        h.assertTrue(Math.abs(plainCounts[1] - heirCounts[1]) / 40000.0 < 0.01, "the dud share moved");
        h.succeed();
    }

    /** Common, dud, rare counts of 40,000 rolls. */
    private static int[] rolls(boolean heirloom) {
        RandomSource r = RandomSource.create(81);
        int[] out = new int[3];
        for (int i = 0; i < 40000; i++) {
            Gene g = Genetics.rollMutation(r, heirloom);
            out[g == null ? 1 : g == Gene.HYBRID_VIGOUR || g == Gene.CHIMERIC_HARMONY ? 2 : 0]++;
        }
        return out;
    }

    /** A Farmer plants both of the sniffer's seeds from its Pick-Up: a torchflower seed and a pitcher pod. */
    @GameTest(template = "platform32", timeoutTicks = 1200)
    public static void farmersPlantTorchflowersAndPitchers(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, CLOCK);
        for (int x = 8; x <= 9; x++) {
            h.setBlock(new BlockPos(x, 5, 8), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
            h.setBlock(new BlockPos(x, 4, 8), Blocks.WATER);
        }
        // (inside the site's box: the clock at z 22 reaches z 6)
        chest(h, new BlockPos(12, 6, 8), new ItemStack(Items.TORCHFLOWER_SEEDS), new ItemStack(Items.PITCHER_POD));
        chest(h, new BlockPos(12, 6, 12));
        Villager v = h.spawn(EntityType.VILLAGER, new BlockPos(13, 6, 9));
        v.setVillagerData(v.getVillagerData().setProfession(VillagerProfession.FARMER));
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), v), "setup: not hired");
        clock.join(v);
        paidAhead(h, v);
        work(h, p, v, card(clock, WorkTable.FARMING, List.of(pickUp(h, new BlockPos(12, 6, 8)), dropOff(h, new BlockPos(12, 6, 12))),
                List.of(area(h, new BlockPos(8, 5, 8), new BlockPos(9, 5, 8)))));
        h.succeedWhen(() -> {
            var a = h.getBlockState(new BlockPos(8, 6, 8)).getBlock();
            var b = h.getBlockState(new BlockPos(9, 6, 8)).getBlock();
            h.assertTrue(a instanceof TorchflowerCropBlock || b instanceof TorchflowerCropBlock || a == Blocks.TORCHFLOWER || b == Blocks.TORCHFLOWER,
                    "no torchflower planted: " + a + ", " + b);
            h.assertTrue(a instanceof PitcherCropBlock || b instanceof PitcherCropBlock, "no pitcher planted: " + a + ", " + b);
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    /** Memos past the 31st keep their own bits (the first int is full) and never touch the first memos'. */
    @GameTest(template = "platform32", timeoutTicks = 20)
    public static void theSurveyMemoKeepsItsOwnBit(GameTestHelper h) {
        ServerPlayer p = boss(h);
        h.assertFalse(Memos.sent(p, Memos.Memo.SURVEYING) || Memos.sent(p, Memos.Memo.NO_HANDS), "setup: memos already had");
        h.assertTrue(Memos.send(p, Memos.Memo.SURVEYING), "the memo did not go");
        h.assertTrue(Memos.sent(p, Memos.Memo.SURVEYING), "the memo is not remembered");
        h.assertFalse(Memos.sent(p, Memos.Memo.NO_HANDS), "the survey memo's bit is another memo's");
        h.assertFalse(Memos.send(p, Memos.Memo.SURVEYING), "the memo went twice");
        h.assertTrue(Memos.Memo.values().length <= 64, "more memos than the two ints hold");
        done(h, p);
    }

    /** An order on Survey keeps its job through the card's codec; a collar saved before 0.8.1 reads with no memory. */
    @GameTest(template = "platform32", timeoutTicks = 20)
    public static void surveyCardsAndOldCollarsLoad(GameTestHelper h) {
        Order o = Order.EMPTY.withJob(WorkTable.SURVEY).withAreas(List.of(new Order.Area(BlockPos.ZERO, new BlockPos(3, 0, 3))));
        Order back = Order.CODEC.parse(NbtOps.INSTANCE, Order.CODEC.encodeStart(NbtOps.INSTANCE, o).getOrThrow()).getOrThrow();
        h.assertTrue(back.job().equals(WorkTable.SURVEY) && back.areas().equals(o.areas()), "the order came back as " + back);
        SecondeeData d = new SecondeeData();
        d.collar = true;
        Tag tag = SecondeeData.CODEC.encodeStart(NbtOps.INSTANCE, d).getOrThrow();
        h.assertFalse(((CompoundTag) tag).contains("explored"), "an empty memory is saved");
        ((CompoundTag) tag).remove("explored");
        SecondeeData old = SecondeeData.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow();
        h.assertTrue(old.collar && old.explored.isEmpty(), "an old collar read wrong");
        h.assertTrue(WorkTable.JOBS.indexOf(WorkTable.SURVEY) == 4 && WorkTable.JOBS.indexOf(WorkTable.SECURITY) == 3, "the old jobs moved");
        h.succeed();
    }

    // --- the cost bench -----------------------------------------------------------------------------------------------

    /**
     * The delivery plan's proof: a yard of surveying sniffers costs what a yard of farmers costs. Four villager Farmers on
     * a 9 by 9 field of ripe wheat and four sniffers surveying a 9 by 9 meadow share one site for 1,200 ticks; each
     * worker's job thinks are timed ({@code Jobs.BENCH}: the job's whole think, paths included) and the area scans
     * counted. The sniffers' average think must cost no more than the farmers' (with a margin for timer noise).
     */
    @GameTest(template = "platform32", timeoutTicks = 1500, batch = COST)
    public static void aYardOfSniffersCostsWhatAYardOfFarmersCosts(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p, new BlockPos(16, 6, 16));
        // the farm: ripe wheat on wet farmland at x 2-10, z 2-10, a chest for the harvest
        for (int x = 2; x <= 10; x++) {
            for (int z = 2; z <= 10; z++) {
                h.setBlock(new BlockPos(x, 5, z), Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7));
                h.setBlock(new BlockPos(x, 6, z), ((CropBlock) Blocks.WHEAT).getStateForAge(7));
            }
        }
        chest(h, new BlockPos(12, 6, 6));
        // the meadow: grass at x 18-28, z 2-12, a chest for the finds
        chest(h, new BlockPos(16, 6, 6));
        ItemStack farm = card(clock, WorkTable.FARMING, List.of(dropOff(h, new BlockPos(12, 6, 6))), List.of(area(h, new BlockPos(2, 5, 2), new BlockPos(10, 5, 10))));
        ItemStack meadow = card(clock, WorkTable.SURVEY, List.of(dropOff(h, new BlockPos(16, 6, 6))), List.of(area(h, new BlockPos(18, 5, 2), new BlockPos(28, 5, 12))));
        List<Mob> farmers = new ArrayList<>(), sniffers = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Villager v = h.spawn(EntityType.VILLAGER, new BlockPos(4 + i * 2, 6, 13));
            v.setVillagerData(v.getVillagerData().setProfession(VillagerProfession.FARMER));
            h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), v), "setup: a farmer was not hired");
            h.assertTrue(clock.join(v), "setup: no room");
            paidAhead(h, v);
            work(h, p, v, farm.copy());
            farmers.add(v);
            Sniffer s = hire(h, p, clock, EntityType.SNIFFER, new BlockPos(19 + i * 3, 6, 15));
            work(h, p, s, meadow.copy());
            sniffers.add(s);
        }
        for (Mob m : farmers) Jobs.BENCH.put(m, new long[2]);
        for (Mob m : sniffers) Jobs.BENCH.put(m, new long[2]);
        Survey.readScanned();
        h.runAfterDelay(1200, () -> {
            long[] f = sum(farmers), s = sum(sniffers);
            long scanned = Survey.readScanned();
            for (Mob m : farmers) Jobs.BENCH.remove(m);
            for (Mob m : sniffers) Jobs.BENCH.remove(m);
            double farmUs = f[1] / 1000.0 / Math.max(1, f[0]), sniffUs = s[1] / 1000.0 / Math.max(1, s[0]);
            String line = String.format(Locale.ROOT, "sniffer cost bench: farmers %d thinks, %.1f us a think, %.3f ms a tick; sniffers %d thinks, %.1f us a think, "
                            + "%.3f ms a tick, %d blocks scanned, %d digs",
                    f[0], farmUs, f[1] / 1e6 / 1200, s[0], sniffUs, s[1] / 1e6 / 1200, scanned,
                    sniffers.stream().mapToInt(m -> SnifferDig.explored((Sniffer) m).size()).sum());
            HeadInAJar.LOGGER.info(line);
            h.assertTrue(f[0] > 300 && s[0] > 300, "too few thinks to judge: " + line);
            h.assertTrue(sniffUs <= farmUs * 1.25 + 5, "the sniffers cost more than the farmers: " + line);
            done(h, p);
        });
    }

    private static long[] sum(List<Mob> mobs) {
        long[] out = new long[2];
        for (Mob m : mobs) {
            long[] b = Jobs.BENCH.get(m);
            if (b == null) continue;
            out[0] += b[0];
            out[1] += b[1];
        }
        return out;
    }
}
