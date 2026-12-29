package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlock;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.copper.Automation;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.Scab;
import com.coolfreeze23.headinajar.copper.Wellness;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.item.ClipboardItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.SiteState;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffEvents;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.Strikes;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

import static com.coolfreeze23.headinajar.gametest.TestPlayers.done;

/**
 * The union and the copper golem (0.8.4, 4.5 and 4.8), with the supplier's golem:
 * <ul>
 * <li>the Headcount Question: an unhired golem's held stack changing on site is counted (off site and hired it is not),
 * the memo, the Roster's line, -2 a golem within 8 at dawn capped at -4 and off with {@code staff.automationMorale},
 * the Time and Motion Study after seven dawns from the real counts, Let Go's "position automated";</li>
 * <li>the Scab: a golem near a striking ring is named (Crossing the Line), hurries and is glared at; the chant turns to
 * "Scab! Scab!"; the Rep demands it; a cake while it works is eaten and the strike goes on; hired off the picket line
 * it joins the ring, and the settlement is a closed shop; a striking golem chants "Tink! Tink!";</li>
 * <li>the Wellness Programme: the Clipboard marks a rod (off site, full, unmarked again); in a storm an Exposed staff
 * golem stands by it facing it, an unaffected one does not, a Grievance refuses, under half health it is not sent;
 * vanilla's bolt over the rod reaches every cell of the ring; a bolt makes it a stage younger with the paperwork and
 * Act of God, and one it leaves under half health stays for it and is not called unwell; a golem it kills left for
 * "Incident 0031: wellness".</li>
 * </ul>
 * Registered only when every new arrival is (as {@link SuppliedPlumbingGameTests} is). {@code platform32}: 32 x 10 x 32,
 * the floor's top at helper y 5 (mobs stand at y 6). The storm is a test's ({@link Wellness#TEST_STORM}), never the
 * server's weather.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedUnionGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 16);
    private static final long DAY = 20;

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedUnionGameTests.class);
    }

    // --- set-up -------------------------------------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static EntityType<Mob> golemType() {
        return (EntityType<Mob>) SuppliedSpeciesGameTests.type("copper_golem");
    }

    private static ServerPlayer boss(GameTestHelper h, BlockPos at) {
        return TestPlayers.at(h, "union", at);
    }

    private static TimeClockBlockEntity clock(GameTestHelper h, BlockPos at, ServerPlayer owner) {
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get().defaultBlockState().setValue(TimeClockBlock.FACING, Direction.SOUTH));
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(at);
        c.timeOverride = 12000;
        c.setOwner(owner);
        c.registerSite();
        c.strike.dayOverride = DAY;
        return c;
    }

    /** An unhired golem standing still where it is put (no brain of its own: nothing moves it but the test). */
    private static Mob stillGolem(GameTestHelper h, BlockPos at) {
        return h.spawnWithNoFreeWill(golemType(), at);
    }

    /** The golem takes up a stack now and puts it down {@code later} ticks on (the held stack is what is watched). */
    private static void sorts(GameTestHelper h, Mob golem, int count, int later) {
        h.runAfterDelay(10, () -> golem.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.COBBLESTONE, count)));
        h.runAfterDelay(10 + later, () -> golem.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY));
    }

    private static void file(Mob m, java.util.function.Consumer<StaffFile> change) {
        StaffFile f = Staff.of(m);
        change.accept(f);
        m.setData(ModRegistry.STAFF, f);
    }

    private static boolean has(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        h.assertTrue(holder != null, "no advancement " + id);
        return p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static String key(Component c) {
        return c.getContents() instanceof TranslatableContents t ? t.getKey() : c.getString();
    }

    private static boolean noted(List<String> history, String what) {
        for (String s : history) if (s.contains(what)) return true;
        return false;
    }

    /**
     * Sets a golem's weathering stage through its own save tag (the state's name, under whatever key the creature keeps
     * it), so no class of the supplier's is named. Fails with the tag when it cannot be found.
     */
    static void stage(GameTestHelper h, Mob golem, int stage) {
        String want = List.of("unaffected", "exposed", "weathered", "oxidized").get(stage);
        CompoundTag tag = golem.saveWithoutId(new CompoundTag());
        String found = null;
        for (String k : tag.getAllKeys()) {
            Tag t = tag.get(k);
            if (t instanceof StringTag s && List.of("unaffected", "exposed", "weathered", "oxidized").contains(s.getAsString().toLowerCase(java.util.Locale.ROOT))) found = k;
        }
        if (found == null && tag.get("weather_state") instanceof net.minecraft.nbt.NumericTag) {
            tag.putInt("weather_state", stage);
        } else {
            h.assertTrue(found != null, "setup: no weather state in the golem's tag: " + tag);
            tag.putString(found, want);
        }
        golem.load(tag);
        h.assertTrue(Copper.stage(golem) == stage, "setup: the golem's stage is " + Copper.stage(golem) + ", want " + stage);
    }

    /** A copper golem hired by {@code p} onto {@code c}, paid ahead, of a grade. */
    private static Mob hiredGolem(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity c, BlockPos at, int grade) {
        Mob g = MomentsGameTests.staff(h, p, golemType(), at, grade);
        h.assertTrue(c.join(g), "setup: the clock had no room");
        file(g, f -> f.paidThrough = Staff.day(h.getLevel()) + 10);
        return g;
    }

    // --- 4.5 the Headcount Question -----------------------------------------------------------------------------------

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 200)
    public static void anUnhiredGolemSortingOnSiteIsCounted(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(16, 6, 22));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        Mob on = stillGolem(h, CLOCK.offset(3, 0, 3));
        sorts(h, on, 16, 20);
        h.runAfterDelay(60, () -> {
            int[] tally = Automation.Data.get(h.getLevel()).tallyOf(c.getBlockPos());
            h.assertTrue(tally != null && tally[0] == 16, "the site's tally is " + (tally == null ? "none" : tally[0]) + ", want 16");
            h.assertTrue(Automation.count(c) == 1, "the Roster counts " + Automation.count(c));
            List<Component> notes = SiteState.withNotes(c, List.of());
            h.assertTrue(notes.size() == 1 && key(notes.get(0)).equals("gui.headinajar.time_clock.automation_one"), "the Roster's notes: " + notes);
            h.assertTrue(Memos.sent(p, Memos.Memo.AUTOMATION), "no memo");
            h.assertTrue(Automation.working(h.getLevel(), on), "a golem that just moved items is not working");
            // a hired golem is a colleague: not counted, not working
            Mob hired = hiredGolem(h, p, c, CLOCK.offset(-3, 0, 3), Grades.ASSOCIATE);
            hired.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.COBBLESTONE, 5));
            h.runAfterDelay(5, () -> {
                hired.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                h.runAfterDelay(5, () -> {
                    int[] after = Automation.Data.get(h.getLevel()).tallyOf(c.getBlockPos());
                    h.assertTrue(after[0] == 16, "a hired golem's stack was counted: " + after[0]);
                    h.assertTrue(!Automation.working(h.getLevel(), hired), "a hired golem counts as automation");
                    done(h, p);
                });
            });
        });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 200)
    public static void aGolemOffSiteIsNobodysBusiness(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(4, 6, 4));
        // a clock in one corner: its box (16 out) does not reach the far corner
        TimeClockBlockEntity c = clock(h, new BlockPos(1, 6, 1), p);
        Mob off = stillGolem(h, new BlockPos(29, 6, 29));
        sorts(h, off, 8, 10);
        h.runAfterDelay(40, () -> {
            h.assertTrue(Automation.Data.get(h.getLevel()).tallyOf(c.getBlockPos()) == null, "a golem off site was counted");
            h.assertTrue(Automation.count(c) == 0 && !Memos.sent(p, Memos.Memo.AUTOMATION), "off site counted on the Roster or memo'd");
            done(h, p);
        });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 300)
    public static void staffNearAGolemLoseMoraleAtDawnCapped(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(16, 6, 26));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        Mob near = MomentsGameTests.staff(h, p, EntityType.COW, CLOCK.offset(-6, 0, 0), Grades.ASSOCIATE);
        Mob far = MomentsGameTests.staff(h, p, EntityType.COW, CLOCK.offset(12, 0, 8), Grades.ASSOCIATE);
        h.assertTrue(c.join(near) && c.join(far), "setup: the clock had no room");
        List<Mob> golems = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Mob g = stillGolem(h, CLOCK.offset(-8, 0, -2 + 2 * i));
            golems.add(g);
            sorts(h, g, 4, 10);
        }
        h.runAfterDelay(40, () -> {
            net.minecraft.server.level.ServerLevel level = h.getLevel();
            long day = Staff.day(level);
            for (Mob m : List.of(near, far)) file(m, f -> {
                f.morale = 60;
                f.lastDawn = day - 1;
                f.paidThrough = day;
            });
            // three golems within 8 of one cow: -4, not -6; the other is 9 and more from all of them
            Shifts.dawn(c, near);
            Shifts.dawn(c, far);
            // both were paid (and whatever else a dawn gives both alike): the difference is the golems'
            int a = Staff.of(near).morale, b = Staff.of(far).morale;
            h.assertTrue(b - a == Automation.CAP, "near three golems: morale " + a + " against " + b + " far from them, want " + Automation.CAP + " less");
            // one golem: -2 (the plinth heads' dawn reads the same rule)
            StaffFile one = Staff.of(near);
            one.morale = 50;
            Automation.Data.get(level).forget(golems.get(0).getUUID());
            Automation.Data.get(level).forget(golems.get(1).getUUID());
            Automation.dawn(level, near.position(), one);
            h.assertTrue(one.morale == 50 - Automation.LOSS, "one golem: morale " + one.morale);
            // the server's switch: no morale lost
            Config.AUTOMATION_MORALE.set(false);
            try {
                one.morale = 50;
                Automation.dawn(level, near.position(), one);
                h.assertTrue(one.morale == 50, "automationMorale off: morale " + one.morale);
            } finally {
                Config.AUTOMATION_MORALE.set(true);
            }
            done(h, p);
        });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 300)
    public static void theTimeAndMotionStudyComesFromRealCounts(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(16, 6, 22));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        Mob cow = MomentsGameTests.staff(h, p, EntityType.COW, CLOCK.offset(-4, 0, 0), Grades.ASSOCIATE);
        h.assertTrue(c.join(cow), "setup: the clock had no room");
        Mob golem = stillGolem(h, CLOCK.offset(4, 0, 4));
        sorts(h, golem, 12, 10);
        h.runAfterDelay(40, () -> {
            Automation.staffMoved(cow, 5);
            int before = Automation.HISTORY.size();
            for (int i = 0; i < Automation.STUDY_DAWNS - 1; i++) SiteState.afterDawn(c);
            h.assertTrue(!noted(Automation.HISTORY.subList(before, Automation.HISTORY.size()), "study"), "a study before the seventh dawn");
            SiteState.afterDawn(c);
            BlockPos at = c.getBlockPos();
            String want = "study " + at.getX() + " " + at.getY() + " " + at.getZ() + " 12 5";
            h.assertTrue(Automation.HISTORY.contains(want), "no study " + want + ": " + Automation.HISTORY.subList(before, Automation.HISTORY.size()));
            h.assertTrue(has(h, p, "efficiency_savings"), "the golems were ahead: no Efficiency Savings");
            int[] t = Automation.Data.get(h.getLevel()).tallyOf(at);
            h.assertTrue(t[0] == 0 && t[1] == 0 && t[2] == 0, "the tally did not start again");
            done(h, p);
        });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 300)
    public static void letGoWhileAGolemWorksTheDropOffIsAutomation(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(16, 6, 26));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        BlockPos chest = CLOCK.offset(6, 0, -6), other = CLOCK.offset(-10, 0, -10);
        h.setBlock(chest, Blocks.CHEST);
        h.setBlock(other, Blocks.CHEST);
        Mob automated = MomentsGameTests.staff(h, p, EntityType.COW, CLOCK.offset(-4, 0, 2), Grades.ASSOCIATE);
        Mob kept = MomentsGameTests.staff(h, p, EntityType.COW, CLOCK.offset(-4, 0, 4), Grades.ASSOCIATE);
        h.assertTrue(c.join(automated) && c.join(kept), "setup: the clock had no room");
        Workforce.data(automated).card = card(c, List.of(new Order.Stop(h.absolutePos(chest), Direction.UP, true, ItemStack.EMPTY, false)));
        Workforce.data(kept).card = card(c, List.of(new Order.Stop(h.absolutePos(other), Direction.UP, true, ItemStack.EMPTY, false)));
        // a golem puts a stack down beside the first one's Drop-Off
        Mob golem = stillGolem(h, chest.offset(1, 0, 0));
        sorts(h, golem, 8, 10);
        h.runAfterDelay(40, () -> {
            Workforce.letGo(p, automated);
            Workforce.letGo(p, kept);
            String a = Staff.of(automated).left.why(), b = Staff.of(kept).left.why();
            h.assertTrue(Automation.AUTOMATED.equals(a), "left for " + a + ", want position automated");
            h.assertTrue(!Automation.AUTOMATED.equals(b), "a worker whose Drop-Off no golem worked left for " + b);
            done(h, p);
        });
    }

    private static ItemStack card(TimeClockBlockEntity clock, List<Order.Stop> stops) {
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        Order o = Order.EMPTY.withClock(clock.site()).withJob("hauling").withStops(stops).withAreas(List.of());
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(o, "Union", 0));
        return card;
    }

    // --- 4.5 the Scab -------------------------------------------------------------------------------------------------

    /** A site on strike now (from the files, with no dawn): four Associate cows, all under 40. */
    private static void onStrike(GameTestHelper h, ServerPlayer p, java.util.function.BiConsumer<TimeClockBlockEntity, List<Mob>> then) {
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        List<Mob> cows = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            double a = 2 * Math.PI * i / 4;
            cows.add(MomentsGameTests.staff(h, p, EntityType.COW, CLOCK.offset((int) Math.round(6 * Math.cos(a)), 0, (int) Math.round(6 * Math.sin(a))), Grades.ASSOCIATE));
        }
        h.runAfterDelay(30, () -> {
            for (Mob m : cows) h.assertTrue(c.has(m.getUUID()), "setup: a cow did not join the clock");
            for (Mob m : cows) file(m, f -> f.morale = 20);
            SiteState.afterDawn(c);
            h.assertTrue(c.strike.active(), "setup: no strike");
            then.accept(c, cows);
        });
    }

    private static boolean use(ServerPlayer p, Mob mob, ItemStack held) {
        p.setItemInHand(InteractionHand.MAIN_HAND, held);
        PlayerInteractEvent.EntityInteract e = new PlayerInteractEvent.EntityInteract(p, InteractionHand.MAIN_HAND, mob);
        Strikes.interact(e);
        return e.isCanceled();
    }

    private static Mob rep(TimeClockBlockEntity c, List<Mob> staff) {
        return staff.stream().filter(m -> m.getUUID().equals(c.strike.rep())).findFirst().orElseThrow();
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 900)
    public static void aGolemNearThePicketLineIsAScab(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        onStrike(h, p, (c, cows) -> {
            Mob golem = stillGolem(h, CLOCK.offset(0, 0, 8));
            h.startSequence()
                    .thenWaitUntil(() -> h.assertTrue(Scab.inside(c).contains(golem), "the ring has not seen the golem"))
                    .thenExecute(() -> {
                        h.assertTrue(c.strike.scabs().contains(golem.getUUID()), "the strike did not name the golem");
                        h.assertTrue(has(h, p, "crossing_the_line"), "no Crossing the Line");
                        h.assertTrue(Fx.count(Fx.SCAB, golem.getId()) >= 1, "no Fx.SCAB in");
                        h.assertTrue(Scab.hurrying(golem), "the scab is not hurrying");
                        Component chant = Scab.chant(c, cows.get(0));
                        h.assertTrue(chant != null && key(chant).equals("staff.headinajar.say.scab"), "the chant is " + chant);
                    })
                    // a striker standing in the ring glares at it
                    .thenWaitUntil(() -> {
                        Mob standing = cows.stream().filter(Strikes::standing).findFirst().orElse(null);
                        h.assertTrue(standing != null, "nobody standing yet");
                        float want = (float) (Mth.atan2(golem.getZ() - standing.getZ(), golem.getX() - standing.getX()) * Mth.RAD_TO_DEG) - 90;
                        h.assertTrue(Math.abs(Mth.wrapDegrees(standing.getYRot() - want)) < 5, "a striker faces " + standing.getYRot() + ", not the scab at " + want);
                    })
                    .thenExecute(() -> golem.teleportTo(golem.getX(), golem.getY(), golem.getZ() + 6))
                    .thenWaitUntil(() -> h.assertTrue(!Scab.inside(c).contains(golem), "the golem left and is still a scab"))
                    .thenExecute(() -> {
                        h.assertTrue(!Scab.hurrying(golem), "still hurrying off the line");
                        h.assertTrue(Fx.count(Fx.SCAB, golem.getId()) >= 2, "no Fx.SCAB out");
                        h.assertTrue(Scab.chant(c, cows.get(0)) == null, "the chant is still Scab");
                        done(h, p);
                    });
        });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 400)
    public static void aCakeWhileAGolemWorksIsEaten(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        onStrike(h, p, (c, cows) -> {
            Mob golem = stillGolem(h, CLOCK.offset(10, 0, 10));
            golem.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.COBBLESTONE, 16));
            Mob rep = rep(c, cows);
            // nothing owed (they were paid): the cake would end it, but the golem is working
            ItemStack cake = new ItemStack(Items.CAKE);
            h.assertTrue(use(p, rep, cake) && c.strike.active(), "the strike ended with a golem working");
            h.assertValueEqual(Refusals.lastDelivered(p), "strike.golem_working", "settlement refusal while the golem is working");
            h.assertTrue(cake.isEmpty(), "the cake was not eaten");
            // the Rep's demands and the Roster name it
            h.assertTrue(use(p, rep, ItemStack.EMPTY) && noted(Scab.HISTORY, c.getBlockPos().toShortString() + " demand"), "the Rep did not demand the golem");
            List<Component> roster = SiteState.demands.apply(c);
            h.assertTrue(roster.stream().anyMatch(x -> key(x).equals("gui.headinajar.time_clock.scab")), "the Roster has no line for the golem: " + roster);
            // taken off site: the cake settles it
            golem.discard();
            h.assertTrue(use(p, rep, new ItemStack(Items.CAKE)) && !c.strike.active(), "the cake did not settle it with the golem gone");
            h.assertTrue(!has(h, p, "closed_shop"), "a closed shop with no golem hired");
            done(h, p);
        });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 600)
    public static void aGolemHiredOffThePicketLineJoinsIt(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        onStrike(h, p, (c, cows) -> {
            Mob golem = h.spawn(golemType(), CLOCK.offset(0, 0, 7));
            Mob cow = h.spawn(EntityType.COW, CLOCK.offset(2, 0, 7));
            // anyone else still may not cross; the golem may
            h.assertTrue(!Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), cow), "a cow was hired onto a striking site");
            h.assertValueEqual(Refusals.lastDelivered(p), "strike.hire", "refusal to hire a cow during a strike");
            h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), golem), "the golem was refused: " + Refusals.lastDelivered(p));
            h.startSequence()
                    .thenWaitUntil(() -> h.assertTrue(c.has(golem.getUUID()) && c.strike.ring().contains(golem.getUUID()), "the golem has not joined the ring"))
                    .thenExecute(() -> {
                        h.assertTrue(c.strike.joined().contains(golem.getUUID()) && SiteState.striker.test(golem), "not a striker");
                        h.assertTrue(Grades.of(Staff.of(golem)) == Grades.INTERN, "a new golem is not an Intern (its sign is FAIR WAX by that)");
                        h.assertTrue(!c.strike.rep().equals(golem.getUUID()) && c.strike.owed(golem.getUUID()) == 0, "the new member is the Rep or owed");
                        // settled: a closed shop, everyone back at 50. Another test turning the world's day over is a
                        // dawn at this clock too, and an unpaid one: the back pay it made goes in the drawer first
                        List<Strikes.Owed> bill = Strikes.bill(c);
                        int slot = 0;
                        for (Strikes.Owed o : bill) if (o.wage().item() != null) c.drawer().insertItem(slot++, new ItemStack(o.wage().item(), o.count()), false);
                        boolean used = use(p, rep(c, cows), new ItemStack(Items.CAKE));
                        h.assertTrue(used && !c.strike.active(), "the cake did not settle it (used: " + used + ", back pay: " + bill.size() + ", said: "
                                + Refusals.lastDelivered(p) + ", golems working on site: " + Scab.working(h.getLevel(), c).stream()
                                .map(m -> m.getUUID().equals(golem.getUUID()) ? "ours" : m.blockPosition().toShortString()).toList() + ")");
                        h.assertTrue(has(h, p, "closed_shop"), "no Closed Shop");
                        h.assertTrue(Staff.of(golem).morale == Strikes.AGREED_MORALE, "the golem's morale " + Staff.of(golem).morale);
                        done(h, p);
                    });
        });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 100)
    public static void aStrikingGolemChantsTink(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 2));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        Mob golem = hiredGolem(h, p, c, CLOCK.offset(3, 0, 0), Grades.ASSOCIATE);
        Mob cow = MomentsGameTests.staff(h, p, EntityType.COW, CLOCK.offset(-3, 0, 0), Grades.ASSOCIATE);
        h.assertTrue(Scab.chantLine(golem, 0) == Scab.GOLEM_CHANT && Scab.chantLine(golem, 1) == Scab.GOLEM_CHANT, "the golem does not chant Tink");
        h.assertTrue(Scab.chantLine(golem, 3) == -1 && Scab.chantLine(cow, 0) == -1, "Tink for the wrong round or a cow");
        h.assertTrue(Scab.voice(golem) != null && Scab.voice(cow) == null, "the golem's voice");
        h.assertTrue(Strikes.walksOut(golem) && Strikes.counts(golem), "a hired golem does not strike");
        done(h, p);
    }

    // --- 4.8 the Wellness Programme -----------------------------------------------------------------------------------

    private static ItemStack board(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity c) {
        ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, board);
        click(h, p, board, c.getBlockPos());
        return board;
    }

    private static boolean click(GameTestHelper h, ServerPlayer p, ItemStack board, BlockPos abs) {
        return ClipboardItem.mark(p, h.getLevel(), board, abs, Direction.UP, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 100)
    public static void theClipboardMarksAWellnessPoint(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(4, 6, 4));
        TimeClockBlockEntity c = clock(h, new BlockPos(1, 6, 1), p);
        ItemStack board = board(h, p, c);
        BlockPos[] rods = {new BlockPos(6, 6, 6), new BlockPos(8, 6, 6), new BlockPos(10, 6, 6), new BlockPos(12, 6, 6), new BlockPos(14, 6, 6)};
        for (BlockPos r : rods) h.setBlock(r, Blocks.LIGHTNING_ROD);
        BlockPos off = new BlockPos(29, 6, 29);
        h.setBlock(off, Blocks.LIGHTNING_ROD);
        BlockPos site = c.getBlockPos();
        h.assertTrue(click(h, p, board, h.absolutePos(rods[0])), "the first rod was not marked: " + Refusals.lastDelivered(p));
        h.assertTrue(Wellness.points(h.getLevel(), site).contains(h.absolutePos(rods[0])),
                "the first lightning rod is missing from the site's wellness points");
        h.assertTrue(Memos.sent(p, Memos.Memo.WELLNESS), "marking the first rod sent no wellness memo");
        h.assertTrue(Order.of(board).stops().isEmpty() && Order.of(board).corner().isEmpty(), "the rod went on the order as well");
        for (int i = 1; i < Wellness.MAX_POINTS; i++) h.assertTrue(click(h, p, board, h.absolutePos(rods[i])), "rod " + i + " was not marked");
        h.assertTrue(!click(h, p, board, h.absolutePos(rods[4])), "a fifth point was marked");
        h.assertValueEqual(Refusals.lastDelivered(p), "wellness.full", "refusal to mark a fifth wellness point");
        h.assertTrue(!click(h, p, board, h.absolutePos(off)), "a rod off site was marked");
        h.assertValueEqual(Refusals.lastDelivered(p), "wellness.off_site", "refusal to mark a lightning rod outside the site");
        // again: unmarked; a broken rod loses its mark
        h.assertTrue(click(h, p, board, h.absolutePos(rods[0])) && !Wellness.points(h.getLevel(), site).contains(h.absolutePos(rods[0])),
                "clicking the first rod again did not remove its mark");
        h.setBlock(rods[1], Blocks.AIR);
        h.assertTrue(!Wellness.points(h.getLevel(), site).contains(h.absolutePos(rods[1])), "a broken rod kept its mark");
        h.assertTrue(Wellness.points(h.getLevel(), site).size() == 2, "points left " + Wellness.points(h.getLevel(), site));
        done(h, p);
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 60)
    public static void theBoltReachesEveryCellOfTheRing(GameTestHelper h) {
        // a rod on the floor, one on a post of one and of two: vanilla's bolt lands one over the rod
        for (int post = 0; post <= 2; post++) {
            BlockPos rod = new BlockPos(6 + 8 * post, 6 + post, 16);
            for (int y = 0; y < post; y++) h.setBlock(rod.below(post - y), Blocks.STONE);
            h.setBlock(rod, Blocks.LIGHTNING_ROD);
            BlockPos abs = h.absolutePos(rod);
            AABB bolt = Wellness.boltBox(Vec3.atBottomCenterOf(abs.above()));
            List<BlockPos> cells = Wellness.cells(h.getLevel(), abs);
            h.assertTrue(cells.size() >= 8, "only " + cells.size() + " cells round a rod on a post of " + post);
            for (BlockPos cell : cells) {
                // a copper golem standing there (0.49 wide, 0.98 high)
                AABB body = new AABB(cell.getX() + 0.255, cell.getY(), cell.getZ() + 0.255, cell.getX() + 0.745, cell.getY() + 0.98, cell.getZ() + 0.745);
                h.assertTrue(body.intersects(bolt), "a golem at " + cell + " is out of the bolt's reach (post " + post + ")");
            }
        }
        h.succeed();
    }

    /** A site with one Wellness Point (a rod on the floor 8 north of the clock) where it storms. */
    private static BlockPos wellnessSite(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity c) {
        BlockPos rod = CLOCK.offset(0, 0, -8);
        h.setBlock(rod, Blocks.LIGHTNING_ROD);
        ItemStack board = board(h, p, c);
        h.assertTrue(click(h, p, board, h.absolutePos(rod)), "setup: the rod was not marked: " + Refusals.lastDelivered(p));
        return h.absolutePos(rod);
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 700)
    public static void inAStormExposedGolemsStandByTheRod(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 28));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        BlockPos rod = wellnessSite(h, p, c);
        Mob exposed = hiredGolem(h, p, c, CLOCK.offset(4, 0, 2), Grades.ASSOCIATE);
        Mob young = hiredGolem(h, p, c, CLOCK.offset(-4, 0, 2), Grades.ASSOCIATE);
        stage(h, exposed, 1);
        Wellness.TEST_STORM.add(rod.asLong());
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(Wellness.standing(exposed), "the exposed golem is not standing by the rod"))
                .thenExecute(() -> {
                    double dx = Math.abs(exposed.getBlockX() - rod.getX()), dz = Math.abs(exposed.getBlockZ() - rod.getZ());
                    h.assertTrue(dx <= Wellness.RING && dz <= Wellness.RING, "it stands " + dx + ", " + dz + " from the rod");
                    float want = (float) (Mth.atan2(rod.getZ() + 0.5 - exposed.getZ(), rod.getX() + 0.5 - exposed.getX()) * Mth.RAD_TO_DEG) - 90;
                    h.assertTrue(Math.abs(Mth.wrapDegrees(exposed.getYRot() - want)) < 5, "it does not face the rod");
                    h.assertTrue(Fx.count(Fx.WELLNESS, exposed.getId()) >= 1, "no Fx.WELLNESS");
                    h.assertTrue(Wellness.rodOf(young) == null && !Wellness.standing(young), "an unaffected golem went to the rod");
                    Wellness.TEST_STORM.remove(rod.asLong());
                })
                .thenWaitUntil(() -> h.assertTrue(!Wellness.standing(exposed) && Wellness.rodOf(exposed) == null, "still standing after the storm"))
                .thenExecute(() -> {
                    h.assertTrue(Fx.count(Fx.WELLNESS, exposed.getId()) >= 2, "no Fx.WELLNESS off");
                    done(h, p);
                });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 300)
    public static void aGrievanceSitsItOutAndTheUnwellAreNotSent(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 28));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        BlockPos rod = wellnessSite(h, p, c);
        Mob aggrieved = hiredGolem(h, p, c, CLOCK.offset(4, 0, 2), Grades.ASSOCIATE);
        Mob unwell = hiredGolem(h, p, c, CLOCK.offset(-4, 0, 2), Grades.ASSOCIATE);
        stage(h, aggrieved, 2);
        stage(h, unwell, 2);
        file(aggrieved, f -> f.career.grievance = true);
        unwell.setHealth(unwell.getMaxHealth() / 2 - 1);
        Wellness.TEST_STORM.add(rod.asLong());
        h.startSequence()
                .thenWaitUntil(() -> {
                    h.assertTrue(noted(Wellness.HISTORY, aggrieved.getUUID() + " refused"), "the aggrieved golem did not refuse");
                    h.assertTrue(noted(Wellness.HISTORY, unwell.getUUID() + " unwell"), "the unwell golem was not held back");
                })
                .thenIdle(40)
                .thenExecute(() -> {
                    h.assertTrue(!Wellness.standing(aggrieved) && !Wellness.standing(unwell), "one of them is standing by the rod");
                    h.assertTrue(Fx.count(Fx.WELLNESS, aggrieved.getId()) >= 1, "no Fx.WELLNESS for the sit-in");
                    Wellness.TEST_STORM.remove(rod.asLong());
                    done(h, p);
                });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 800)
    public static void theBoltMakesThemAStageYounger(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 28));
        ServerPlayer neighbour = boss(h, new BlockPos(28, 6, 28));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        BlockPos rod = wellnessSite(h, p, c);
        Mob golem = hiredGolem(h, p, c, CLOCK.offset(4, 0, 2), Grades.ASSOCIATE);
        stage(h, golem, 2);
        // someone else's golem by the rod, on nobody's site of theirs: hired as the bolt comes (a hire with no site of its
        // employer's does not stay where it was put)
        Mob[] theirsOf = new Mob[1];
        Wellness.TEST_STORM.add(rod.asLong());
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(Wellness.standing(golem), "not standing by the rod"))
                .thenExecute(() -> {
                    Mob theirs = MomentsGameTests.staff(h, neighbour, golemType(), h.relativePos(rod).offset(-2, 0, -1), Grades.ASSOCIATE);
                    stage(h, theirs, 1);
                    // held where it was put: with no site of its employer's it follows its employer, and from 32 blocks
                    // off the shuttle takes it away (its AI is not what the bolt needs)
                    theirs.setNoAi(true);
                    // and put by the rod in world coordinates, as the rod's are (it was found 34 blocks off on the hub otherwise)
                    Vec3 by = Vec3.atBottomCenterOf(rod.offset(-2, 0, -1));
                    theirs.teleportTo(by.x, by.y, by.z);
                    theirsOf[0] = theirs;
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
                    bolt.moveTo(Vec3.atBottomCenterOf(rod.above()));
                    h.getLevel().addFreshEntity(bolt);
                })
                .thenWaitUntil(() -> h.assertTrue(Copper.stage(golem) == 1, "the golem's stage is " + Copper.stage(golem)))
                .thenIdle(2)
                .thenExecute(() -> {
                    Mob theirs = theirsOf[0];
                    golem.clearFire();
                    // the bolt's later flashes must not kill it before it is seen to go back to work
                    golem.setHealth(golem.getMaxHealth());
                    golem.setInvulnerable(true);
                    theirs.clearFire();
                    h.assertTrue(noted(Wellness.HISTORY, golem.getUUID() + " younger 2>1"), "no paperwork: " + Wellness.HISTORY);
                    h.assertTrue(Fx.count(Fx.WELLNESS_STRUCK, golem.getId()) == 1, "Fx.WELLNESS_STRUCK " + Fx.count(Fx.WELLNESS_STRUCK, golem.getId()) + " times");
                    h.assertTrue(has(h, p, "act_of_god"), "no Act of God");
                    h.assertTrue(Staff.of(golem).history.stream().anyMatch(e -> e.k().equals("wellness")), "nothing in its file");
                    h.assertTrue(Copper.stage(theirs) == 0 && noted(Wellness.HISTORY, theirs.getUUID() + " elsewhere"), "the neighbour's golem: stage "
                            + Copper.stage(theirs) + " at " + theirs.blockPosition().toShortString() + ", the rod at " + rod.toShortString()
                            + (theirs.isRemoved() ? ", removed (" + theirs.getRemovalReason() + ")" : ""));
                    h.assertTrue(!has(h, neighbour, "act_of_god"), "Act of God for someone else's programme");
                })
                // the rod struck, it goes back to work though the storm goes on (a session waits for the bolt, not a clock)
                .thenWaitUntil(() -> h.assertTrue(Wellness.rodOf(golem) == null, "still at the rod after its bolt (alive: " + golem.isAlive()
                        + ", standing: " + Wellness.standing(golem) + ")"))
                .thenExecute(() -> {
                    Wellness.TEST_STORM.remove(rod.asLong());
                    done(h, p, neighbour);
                });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 800)
    public static void aGolemItsBoltLeavesUnderHalfIsNotCalledUnwell(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 28));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        BlockPos rod = wellnessSite(h, p, c);
        Mob golem = hiredGolem(h, p, c, CLOCK.offset(4, 0, 2), Grades.ASSOCIATE);
        stage(h, golem, 2);
        Wellness.TEST_STORM.add(rod.asLong());
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(Wellness.standing(golem), "not standing by the rod"))
                .thenExecute(() -> {
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
                    bolt.moveTo(Vec3.atBottomCenterOf(rod.above()));
                    h.getLevel().addFreshEntity(bolt);
                })
                .thenWaitUntil(() -> h.assertTrue(Copper.stage(golem) == 1, "the golem's stage is " + Copper.stage(golem)))
                .thenExecute(() -> {
                    // burnt by its own bolt: under half health, alive, and kept alive through the bolt's later flashes
                    golem.clearFire();
                    golem.setHealth(golem.getMaxHealth() / 2 - 1);
                    golem.setInvulnerable(true);
                })
                .thenIdle(10)
                .thenExecute(() -> {
                    h.assertTrue(!noted(Wellness.HISTORY, golem.getUUID() + " unwell"), "called unwell after its own bolt: " + Wellness.HISTORY);
                    h.assertTrue(Wellness.standing(golem), "it left the rod before its paperwork was done");
                })
                .thenWaitUntil(() -> h.assertTrue(Wellness.rodOf(golem) == null, "still at the rod after its bolt"))
                .thenExecute(() -> {
                    h.assertTrue(!noted(Wellness.HISTORY, golem.getUUID() + " unwell"), "called unwell as it went: " + Wellness.HISTORY);
                    h.assertTrue(noted(Wellness.HISTORY, golem.getUUID() + " released"), "not released: " + Wellness.HISTORY);
                    Wellness.TEST_STORM.remove(rod.asLong());
                    done(h, p);
                });
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform32", timeoutTicks = 800)
    public static void aGolemTheBoltKillsDiedOfWellness(GameTestHelper h) {
        ServerPlayer p = boss(h, new BlockPos(2, 6, 28));
        TimeClockBlockEntity c = clock(h, CLOCK, p);
        BlockPos rod = wellnessSite(h, p, c);
        Mob golem = hiredGolem(h, p, c, CLOCK.offset(4, 0, 2), Grades.ASSOCIATE);
        stage(h, golem, 1);
        Wellness.TEST_STORM.add(rod.asLong());
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(Wellness.standing(golem), "not standing by the rod"))
                .thenExecute(() -> {
                    // well enough when it went; not for a bolt (5 damage)
                    golem.setHealth(3);
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
                    bolt.moveTo(Vec3.atBottomCenterOf(rod.above()));
                    h.getLevel().addFreshEntity(bolt);
                })
                .thenWaitUntil(() -> h.assertTrue(!golem.isAlive(), "the golem survived"))
                .thenExecute(() -> {
                    StaffFile f = Staff.of(golem);
                    h.assertTrue(f.left != null && Wellness.INCIDENT.equals(f.left.why()), "it left for " + (f.left == null ? "nothing" : f.left.why()));
                    h.assertTrue(StaffEvents.exits().stream().anyMatch(s -> s.contains("|" + Wellness.INCIDENT + "|")), "no Exit Interview for the incident");
                    Wellness.TEST_STORM.remove(rod.asLong());
                    done(h, p);
                });
    }
}
