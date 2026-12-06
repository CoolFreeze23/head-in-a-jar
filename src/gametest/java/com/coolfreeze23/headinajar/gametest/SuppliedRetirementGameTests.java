package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.Mascot;
import com.coolfreeze23.headinajar.copper.MascotFile;
import com.coolfreeze23.headinajar.copper.Pensions;
import com.coolfreeze23.headinajar.copper.Retiree;
import com.coolfreeze23.headinajar.copper.Retirement;
import com.coolfreeze23.headinajar.copper.RustProofing;
import com.coolfreeze23.headinajar.copper.StatueFiles;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.ClipboardItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.RetirementRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.Strikes;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 0.8.4, Rust-Proofing, Retirement, the Pension and the Mascot (4.6, 4.7), with the supplier's copper golem and its
 * statues: the release's proofs 2 (a golem retires and keeps its file through mining and placing the statue) and 3
 * (unloaded golems catch up on reload without paying three pensions), and each rule. Registered only when every new
 * arrival is (as {@link SuppliedGameTests} is), so a game without them runs exactly the old suite. Dawns are had by
 * setting the clock's last dawn back, never by moving the world's time. {@code platform}: 15 x 6 x 15, the floor's top
 * at helper y 1.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedRetirementGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedRetirementGameTests.class);
    }

    // --- set-up -------------------------------------------------------------------------------------------------------

    private static BlockState block(String path) {
        Block b = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.withDefaultNamespace(path))
                .orElseThrow(() -> new GameTestAssertException("not registered: block " + path));
        return b.defaultBlockState();
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(path))
                .orElseThrow(() -> new GameTestAssertException("not registered: item " + path));
    }

    /** A statue in a pose by its name (standing, sitting, running, star). */
    private static BlockState posed(BlockState state, String pose) {
        for (Property<?> p : state.getProperties()) {
            if (p.getName().contains("pose")) return with(state, p, pose);
        }
        throw new GameTestAssertException("the statue has no pose");
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> p, String value) {
        return state.setValue(p, p.getValue(value).orElseThrow(() -> new GameTestAssertException("no pose " + value)));
    }

    /** A Time Clock of {@code owner}'s, powered (the Redstone shift runs). */
    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner, BlockPos at) {
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(at);
        c.setOwner(owner);
        return c;
    }

    /** Hired by the Lanyard (the real path) onto the clock, paid ahead, standing still, at this grade. */
    private static <T extends Mob> T hire(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity clock, T mob, int grade) {
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), mob), "setup: not hired: " + Refusals.lastDelivered(p));
        h.assertTrue(clock.join(mob), "setup: the clock had no room");
        StaffFile f = Staff.of(mob);
        f.career.grade = grade;
        f.tasks = Grades.TASKS[grade];
        f.paidThrough = Staff.day(h.getLevel()) + 10;
        f.morale = 50;
        mob.setData(ModRegistry.STAFF, f);
        mob.setNoAi(true);
        return mob;
    }

    private static Mob golem(GameTestHelper h, BlockPos at) {
        return SuppliedSpeciesGameTests.spawn(h, "copper_golem", at);
    }

    /** Rewrites the golem's weathering as its save has it (its stage by name; its next tick, -2 waxed). */
    private static void weather(Mob golem, String state, long next) {
        CompoundTag t = golem.saveWithoutId(new CompoundTag());
        t.putString("weather_state", state);
        t.putLong("next_weather_age", next);
        golem.load(t);
    }

    private static int nuggets(TimeClockBlockEntity c) {
        Item nugget = item("copper_nugget");
        int n = 0;
        for (int i = 0; i < c.drawer().getSlots(); i++) if (c.drawer().getStackInSlot(i).is(nugget)) n += c.drawer().getStackInSlot(i).getCount();
        return n;
    }

    private static long count(List<String> history, String entry) {
        return history.stream().filter(entry::equals).count();
    }

    private static Retiree retireeAt(GameTestHelper h, BlockPos rel) {
        BlockEntity be = StatueFiles.statue(h.getLevel(), h.absolutePos(rel));
        return StatueFiles.retiree(be);
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static void use(ServerPlayer p, GameTestHelper h, ItemStack stack, BlockPos abs) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
    }

    // --- proof 2: retirement keeps the file through mining and placing --------------------------------------------------

    /**
     * Proof 2. An unwaxed Team Lead copper golem on staff reaches Oxidized and petrifies (the game's own chance, a few
     * hundred ticks): it retires, not dies; its file goes onto the statue with its number, grade and tasks; HR leaves a
     * Long Service Certificate. The statue is mined with a pickaxe: its item carries the file. Placed elsewhere, the file
     * is back on the block. Scraped back to Unaffected and woken with an axe, the golem that steps out is the same
     * member of staff: its number, grade and tasks, at 30 morale, back on its old clock.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 3000)
    public static void proofTwoARetireeKeepsItsFileThroughMiningAndPlacing(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "retiring", FLOOR.south(5));
        TimeClockBlockEntity c = clock(h, p, FLOOR.north(5));
        Mob golem = hire(h, p, c, golem(h, FLOOR), Grades.TEAM_LEAD);
        StaffFile was = Staff.of(golem);
        int number = was.number, tasks = was.tasks;
        weather(golem, "oxidized", 0);
        BlockPos statue = golem.blockPosition().immutable();
        BlockPos placed = h.absolutePos(FLOOR.east(4));
        Object[] item = new Object[1];
        h.startSequence()
                .thenWaitUntil(() -> {
                    h.assertTrue(Retirement.HISTORY.contains(number + ":retired"), "not retired yet");
                    h.assertTrue(Copper.isStatue(h.getLevel().getBlockState(statue)), "no statue where it stood");
                })
                .thenExecute(() -> {
                    Retiree r = StatueFiles.retiree(StatueFiles.statue(h.getLevel(), statue));
                    h.assertTrue(r != null && r.staff() != null, "the statue carries no file");
                    StaffFile f = r.staff();
                    h.assertValueEqual(f.number, number, "the file's number on the statue");
                    h.assertValueEqual(Grades.of(f), Grades.TEAM_LEAD, "the file's grade on the statue");
                    h.assertValueEqual(f.tasks, tasks, "the file's tasks on the statue");
                    h.assertTrue(f.left != null && Retirement.REASON.equals(f.left.why()), "the file is not closed as retired: " + f.left);
                    h.assertTrue(r.site().isPresent() && r.site().get().equals(c.site()), "the statue does not know its site");
                    h.assertFalse(c.has(golem.getUUID()), "the retiree is still on the roster");
                    h.assertFalse(h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(statue).inflate(2),
                            e -> e.getItem().is(RetirementRegistry.LONG_SERVICE_CERTIFICATE.get())).isEmpty(), "no Long Service Certificate");
                    h.assertTrue(h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(statue).inflate(2),
                            e -> e.getItem().is(ModRegistry.CONDOLENCE_CARD.get())).isEmpty(), "a Condolence Card for a retirement");
                    // mined with a pickaxe, by hand, in survival
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
                    h.assertTrue(p.gameMode.destroyBlock(statue), "the statue would not be mined");
                    h.assertFalse(Copper.isStatue(h.getLevel().getBlockState(statue)), "the statue is still standing");
                })
                .thenExecute(() -> {
                    ItemStack stack = null;
                    for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(statue).inflate(3), e -> e.getItem().has(RetirementRegistry.RETIREE.get()))) {
                        stack = e.getItem().copy();
                        e.discard();
                    }
                    for (int i = 0; stack == null && i < p.getInventory().getContainerSize(); i++) {
                        if (p.getInventory().getItem(i).has(RetirementRegistry.RETIREE.get())) stack = p.getInventory().removeItemNoUpdate(i);
                    }
                    h.assertTrue(stack != null, "the statue's item does not carry the file");
                    Retiree r = stack.get(RetirementRegistry.RETIREE.get());
                    h.assertValueEqual(r.staff().number, number, "the file's number on the item");
                    item[0] = stack;
                    // placed elsewhere: the file is on the block again
                    use(p, h, stack, placed.below());
                    Retiree back = StatueFiles.retiree(StatueFiles.statue(h.getLevel(), placed));
                    h.assertTrue(back != null && back.staff() != null, "the placed statue carries no file");
                    h.assertValueEqual(back.staff().number, number, "the file's number on the placed statue");
                    h.assertValueEqual(Grades.of(back.staff()), Grades.TEAM_LEAD, "the file's grade on the placed statue");
                    h.assertValueEqual(back.staff().tasks, tasks, "the file's tasks on the placed statue");
                    // scraped back to Unaffected (three), then the axe wakes it (four)
                    for (int i = 0; i < 4; i++) use(p, h, new ItemStack(Items.IRON_AXE), placed);
                })
                .thenWaitUntil(() -> h.assertTrue(Retirement.HISTORY.contains(number + ":recalled"), "not recalled: " + Retirement.HISTORY))
                .thenExecute(() -> {
                    h.assertFalse(Copper.isStatue(h.getLevel().getBlockState(placed)), "the statue still stands after the wake-up");
                    List<Mob> back = h.getLevel().getEntitiesOfClass(Mob.class, new AABB(placed).inflate(3),
                            m -> Copper.isGolem(m) && Staff.of(m) != null && Staff.of(m).number == number);
                    h.assertValueEqual(back.size(), 1, "the recalled golem with its number");
                    Mob g = back.get(0);
                    StaffFile f = Staff.of(g);
                    h.assertTrue(f.left == null && f.staff(), "the recalled golem is not on staff");
                    h.assertValueEqual(Grades.of(f), Grades.TEAM_LEAD, "the recalled golem's grade");
                    h.assertValueEqual(f.tasks, tasks, "the recalled golem's tasks");
                    h.assertValueEqual(f.morale, Retirement.RECALL_MORALE, "the recalled golem's morale");
                    h.assertTrue(Workforce.isWorker(g), "the recalled golem is not a worker");
                    h.assertTrue(c.has(g.getUUID()), "the recalled golem is not back on its clock");
                    g.discard();
                    done(h, p);
                });
    }

    // --- proof 3: catch-up on reload, one pension ----------------------------------------------------------------------

    /**
     * Proof 3, the golem. A staff golem saved with its weathering timer three stages in the past (an unloaded chunk) is
     * loaded again: it catches its stages up a tick each, as the game does, reaches Oxidized and retires. At the next
     * dawn (its statue having missed three) the statue takes one copper nugget from the Pay Drawer: one, not three; and
     * nothing more however long the clock ticks.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 3200)
    public static void proofThreeAnUnloadedGolemCatchesUpAndTakesOnePension(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = TestPlayers.at(h, "reloaded", FLOOR.south(5));
        TimeClockBlockEntity c = clock(h, p, FLOOR.north(5));
        Mob golem = hire(h, p, c, golem(h, FLOOR), Grades.ASSOCIATE);
        int number = Staff.of(golem).number;
        long behind = level.getGameTime() - 3L * 552_000 - 1;
        if (behind == -1 || behind == -2) behind -= 5;
        // saved as an unloaded chunk would save it, with a timer three stages gone
        weather(golem, "unaffected", behind);
        CompoundTag saved = new CompoundTag();
        h.assertTrue(golem.save(saved), "setup: the golem would not save");
        golem.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        Entity again = EntityType.loadEntityRecursive(saved, level, e -> e);
        h.assertTrue(again instanceof Mob, "setup: the golem would not load");
        h.assertTrue(level.addFreshEntity(again), "setup: the golem was not added back");
        Mob reloaded = (Mob) again;
        h.assertValueEqual(Staff.of(reloaded).number, number, "setup: the reloaded golem's file");
        BlockPos statue = reloaded.blockPosition().immutable();
        long[] paidBefore = new long[1];
        h.startSequence()
                .thenExecuteAfter(4, () -> h.assertTrue(Copper.stage(reloaded) == 3 || reloaded.isRemoved(),
                        "the reloaded golem did not catch up its stages: stage " + Copper.stage(reloaded)))
                .thenWaitUntil(() -> h.assertTrue(Retirement.HISTORY.contains(number + ":retired"), "not retired yet"))
                .thenExecute(() -> {
                    BlockEntity be = StatueFiles.statue(level, statue);
                    Retiree r = StatueFiles.retiree(be);
                    h.assertTrue(r != null, "the statue carries no file");
                    long day = Staff.day(level);
                    // three dawns missed, then the clock's dawn
                    StatueFiles.setRetiree(be, new Retiree(r.file(), r.site(), r.retired(), day - 3, day - 3, 0));
                    c.drawer().insertItem(0, new ItemStack(item("copper_nugget"), 5), false);
                    c.lastDawn = day - 1;
                    paidBefore[0] = count(Pensions.HISTORY, number + ":paid");
                })
                .thenIdle(2 * Pensions.LOOK_TICKS + 5)
                .thenExecute(() -> {
                    h.assertValueEqual(c.lastDawn, Staff.day(level), "the clock had no dawn");
                    h.assertValueEqual(nuggets(c), 4, "nuggets left in the Pay Drawer after the dawn (one pension, not three)");
                    h.assertValueEqual(count(Pensions.HISTORY, number + ":paid") - paidBefore[0], 1L, "pensions paid");
                    Retiree r = StatueFiles.retiree(StatueFiles.statue(level, statue));
                    h.assertValueEqual(r.lastDawn(), Staff.day(level), "the statue's last dawn");
                    h.assertFalse(r.owed(), "the paid pension is owed");
                    done(h, p);
                });
    }

    /**
     * Proof 3, the statue. A retiree's statue whose chunk was not loaded for three dawns (its last dawn three days ago)
     * is not there at its clock's dawn; when it is back, the clock's look round finds it and pays it today's pension,
     * once.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 800)
    public static void proofThreeAStatueBackAfterThreeDawnsIsPaidOnce(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = TestPlayers.at(h, "returning", FLOOR.south(5));
        TimeClockBlockEntity c = clock(h, p, FLOOR.north(5));
        long day = Staff.day(level);
        StaffFile f = new StaffFile();
        f.number = 900_000 + level.getRandom().nextInt(90_000);
        f.employer = p.getUUID();
        f.species = "minecraft:copper_golem";
        f.career.grade = Grades.ASSOCIATE;
        int number = f.number;
        c.drawer().insertItem(0, new ItemStack(item("copper_nugget"), 5), false);
        c.lastDawn = day - 1;
        BlockPos statue = h.absolutePos(FLOOR.east(3));
        h.startSequence()
                .thenExecuteAfter(2, () -> {
                    h.assertValueEqual(c.lastDawn, day, "the clock had no dawn");
                    h.assertValueEqual(nuggets(c), 5, "a pension paid to a statue that was not there");
                    // back: the statue's chunk is loaded again, its file three dawns behind
                    level.setBlockAndUpdate(statue, block("oxidized_copper_golem_statue"));
                    BlockEntity be = StatueFiles.statue(level, statue);
                    h.assertTrue(be != null, "setup: no statue block entity");
                    StatueFiles.setRetiree(be, new Retiree(f.save(), Optional.of(c.site()), day - 10, day - 3, day - 3, 0));
                })
                .thenIdle(3 * Pensions.LOOK_TICKS)
                .thenExecute(() -> {
                    h.assertValueEqual(nuggets(c), 4, "nuggets left after the statue came back (one pension)");
                    h.assertValueEqual(count(Pensions.HISTORY, number + ":paid"), 1L, "pensions paid");
                    Retiree r = StatueFiles.retiree(StatueFiles.statue(level, statue));
                    h.assertValueEqual(r.lastDawn(), day, "the statue's last dawn");
                    h.assertValueEqual(r.paidThrough(), day, "paid through");
                    done(h, p);
                });
    }

    // --- the rules ------------------------------------------------------------------------------------------------------

    /**
     * Rust-Proofing: honeycomb on a staff golem waxes and enrols it (+10, Jade's "rust-proofing"); again is refused; an
     * axe takes the wax off (-10); an axe on the unwaxed golem scrapes a stage (-5); on an Unaffected one it is refused.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 200)
    public static void rustProofingEnrolsWithdrawsAndScrapes(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "benefits", FLOOR.south(2));
        TimeClockBlockEntity c = clock(h, p, FLOOR.north(5));
        Mob golem = hire(h, p, c, golem(h, FLOOR), Grades.ASSOCIATE);
        weather(golem, "exposed", h.getLevel().getGameTime() + 400_000);
        int number = Staff.of(golem).number;
        h.startSequence()
                .thenExecute(() -> {
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.HONEYCOMB));
                    p.interactOn(golem, InteractionHand.MAIN_HAND);
                })
                .thenExecuteAfter(1, () -> {
                    h.assertTrue(Copper.isWaxed(golem), "the honeycomb did not wax the golem");
                    h.assertValueEqual(Staff.of(golem).morale, 50 + RustProofing.ENROLLED, "morale after enrolment");
                    h.assertTrue(RustProofing.HISTORY.contains(number + ":enrolled"), "not enrolled");
                    CompoundTag jade = new CompoundTag();
                    RustProofing.jade(jade, golem);
                    h.assertTrue(jade.getBoolean("RustProofed"), "Jade does not say rust-proofed");
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.HONEYCOMB));
                    p.interactOn(golem, InteractionHand.MAIN_HAND);
                    h.assertValueEqual(Refusals.lastDelivered(p), "rust_proofing.already", "honeycomb again");
                })
                .thenExecuteAfter(1, () -> {
                    h.assertValueEqual(Staff.of(golem).morale, 50 + RustProofing.ENROLLED, "morale after a refused honeycomb");
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
                    p.interactOn(golem, InteractionHand.MAIN_HAND);
                })
                .thenExecuteAfter(1, () -> {
                    h.assertFalse(Copper.isWaxed(golem), "the axe left the wax on");
                    h.assertValueEqual(Staff.of(golem).morale, 50, "morale after the wax came off");
                    h.assertValueEqual(Copper.stage(golem), 1, "the unwaxing axe also scraped");
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
                    p.interactOn(golem, InteractionHand.MAIN_HAND);
                })
                .thenExecuteAfter(1, () -> {
                    h.assertValueEqual(Copper.stage(golem), 0, "the axe did not scrape a stage");
                    h.assertValueEqual(Staff.of(golem).morale, 50 + RustProofing.WITHDRAWN + RustProofing.ENROLLED + RustProofing.EXFOLIATED, "morale after a scrape");
                    p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
                    p.interactOn(golem, InteractionHand.MAIN_HAND);
                    h.assertValueEqual(Refusals.lastDelivered(p), "rust_proofing.nothing_to_scrape", "an axe on an Unaffected golem");
                    golem.discard();
                    done(h, p);
                });
    }

    /**
     * The Mascot: the statue nearest the clock is read at dawn by its pose. Crunch Week is a tenth faster and -2 a dawn;
     * a pose changed mid-week waits for the next dawn; Wellness Week +2 and a tenth slower; Celebration costs a wage one
     * more item and no strike may start. A statue farther than 4 is not the Mascot.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 200)
    public static void theMascotSetsTheWeekAtDawn(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = TestPlayers.at(h, "mascot", FLOOR.south(5));
        BlockPos at = FLOOR.north(4);
        TimeClockBlockEntity c = clock(h, p, at);
        Mob cow = hire(h, p, c, h.spawn(EntityType.COW, FLOOR.east(4)), Grades.ASSOCIATE);
        h.setBlock(at.east(6), posed(block("copper_golem_statue"), "star"));
        // nothing within 4 yet: no Mascot
        c.lastDawn = Staff.day(level) - 1;
        c.serverTick();
        h.assertValueEqual(Mascot.week(c), -1, "a week from a statue 6 off the clock");
        h.assertValueEqual(Mascot.speed(cow), 1f, "pace with no Mascot");
        h.setBlock(at.east(2), posed(block("copper_golem_statue"), "running"));
        c.lastDawn = Staff.day(level) - 1;
        c.serverTick();
        h.assertValueEqual(Mascot.week(c), Copper.RUNNING, "the week read off a running Mascot");
        h.assertValueEqual(Mascot.speed(cow), Mascot.CRUNCH_PACE, "Crunch Week's pace");
        StaffFile f = Staff.of(cow);
        f.morale = 50;
        Mascot.morale(c, cow, f);
        h.assertValueEqual(f.morale, 50 + Mascot.CRUNCH_MORALE, "Crunch Week's dawn");
        // flicked mid-week: nothing until morning
        h.setBlock(at.east(2), posed(block("copper_golem_statue"), "sitting"));
        h.assertValueEqual(Mascot.week(c), Copper.RUNNING, "the week changed before dawn");
        c.lastDawn = Staff.day(level) - 1;
        c.serverTick();
        h.assertValueEqual(Mascot.week(c), Copper.SITTING, "Wellness Week");
        h.assertValueEqual(Mascot.speed(cow), Mascot.WELLNESS_PACE, "Wellness Week's pace");
        f.morale = 50;
        Mascot.morale(c, cow, f);
        h.assertValueEqual(f.morale, 50 + Mascot.WELLNESS_MORALE, "Wellness Week's dawn");
        h.setBlock(at.east(2), posed(block("copper_golem_statue"), "star"));
        c.lastDawn = Staff.day(level) - 1;
        c.serverTick();
        h.assertTrue(Mascot.celebrating(c), "no Celebration off a star");
        h.assertFalse(Strikes.mayStart(c), "a strike may start in a Celebration");
        StaffTable.Wage wage = new StaffTable.Wage(Items.WHEAT, null, 2);
        h.assertValueEqual(Mascot.raffle(c, wage).count(), 3, "a Celebration wage");
        h.assertValueEqual(Mascot.speed(cow), 1f, "a Celebration's pace");
        // the week is kept on the statue: a server started again still knows it
        Mascot.forgetReadings();
        h.assertValueEqual(Mascot.week(c), Copper.STAR, "the week after the readings were forgotten");
        MascotFile m = StatueFiles.mascot(StatueFiles.statue(level, h.absolutePos(at.east(2))));
        h.assertTrue(m != null && m.week() == Copper.STAR && m.day() == Staff.day(level), "the statue does not keep the week: " + m);
        cow.discard();
        done(h, p);
    }

    /**
     * Employee of the Month: the Clipboard, sneaking, on the Mascot names the next worker on the roster (+5 at dawn, -1
     * for everyone else), then the next, then the post is vacant. Not sneaking it is refused and the pose stays; on a
     * statue that is not the Mascot, sneaking, it is refused with its line.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 200)
    public static void employeeOfTheMonthByClipboard(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = TestPlayers.at(h, "eotm", FLOOR.south(5));
        BlockPos at = FLOOR.north(4);
        TimeClockBlockEntity c = clock(h, p, at);
        Mob first = hire(h, p, c, h.spawn(EntityType.COW, FLOOR.east(4)), Grades.ASSOCIATE);
        Mob second = hire(h, p, c, h.spawn(EntityType.COW, FLOOR.west(4)), Grades.ASSOCIATE);
        h.setBlock(at.east(2), posed(block("copper_golem_statue"), "standing"));
        h.setBlock(at.east(6).south(4), posed(block("copper_golem_statue"), "standing"));
        BlockPos mascot = h.absolutePos(at.east(2)), other = h.absolutePos(at.east(6).south(4));
        ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
        board.set(WorkRegistry.ORDER.get(), Order.EMPTY.withClock(c.site()));
        p.setItemInHand(InteractionHand.MAIN_HAND, board);
        // not sneaking: refused, and the Clipboard does not turn the statue
        BlockState before = level.getBlockState(mascot);
        p.setShiftKeyDown(false);
        p.gameMode.useItemOn(p, level, board, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(mascot), Direction.UP, mascot, false));
        h.assertValueEqual(Refusals.lastDelivered(p), "clipboard.statue", "the Clipboard on a statue, standing");
        h.assertValueEqual(level.getBlockState(mascot), before, "the Clipboard turned the statue");
        p.setShiftKeyDown(true);
        h.assertTrue(p.isSecondaryUseActive(), "setup: not sneaking");
        // not the Mascot
        ClipboardItem.mark(p, level, board, other, Direction.UP, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(other), Direction.UP, other, false));
        h.assertValueEqual(Refusals.lastDelivered(p), "mascot.not_mascot", "sneaking on a statue that is not the Mascot");
        // the first, the second, then vacant
        ClipboardItem.mark(p, level, board, mascot, Direction.UP, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(mascot), Direction.UP, mascot, false));
        UUID named = StatueFiles.mascot(StatueFiles.statue(level, mascot)).employee().orElse(null);
        h.assertValueEqual(named, first.getUUID(), "the first Employee of the Month");
        StaffFile a = Staff.of(first), b = Staff.of(second);
        a.morale = 50;
        b.morale = 50;
        c.lastDawn = Staff.day(level) - 1;
        Mascot.dawn(c, level);
        Mascot.morale(c, first, a);
        Mascot.morale(c, second, b);
        h.assertValueEqual(a.morale, 50 + Mascot.EMPLOYEE_MORALE, "the Employee of the Month's dawn");
        h.assertValueEqual(b.morale, 50 + Mascot.PASSED_OVER_MORALE, "everyone else's dawn");
        ClipboardItem.mark(p, level, board, mascot, Direction.UP, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(mascot), Direction.UP, mascot, false));
        h.assertValueEqual(StatueFiles.mascot(StatueFiles.statue(level, mascot)).employee().orElse(null), second.getUUID(), "the next Employee of the Month");
        ClipboardItem.mark(p, level, board, mascot, Direction.UP, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(mascot), Direction.UP, mascot, false));
        h.assertTrue(StatueFiles.mascot(StatueFiles.statue(level, mascot)).employee().isEmpty(), "the post is not vacant after the last");
        p.setShiftKeyDown(false);
        first.discard();
        second.discard();
        done(h, p);
    }

    /**
     * The Pension and the strike test: two retirees in the site unpaid two dawns running count as two unpaid members of
     * staff, so two contented workers meet the test; paid, they do not. A retiree whose employer does not own the clock
     * is not its to pension.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 200)
    public static void unpaidPensionsCountInTheStrikeTest(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = TestPlayers.at(h, "pensions", FLOOR.south(5));
        TimeClockBlockEntity c = clock(h, p, FLOOR.north(5));
        Mob one = hire(h, p, c, h.spawn(EntityType.COW, FLOOR.east(4)), Grades.ASSOCIATE);
        Mob two = hire(h, p, c, h.spawn(EntityType.COW, FLOOR.west(4)), Grades.ASSOCIATE);
        for (Mob m : List.of(one, two)) {
            StaffFile f = Staff.of(m);
            f.morale = 60;
            f.career.unpaidRun = 0;
            m.setData(ModRegistry.STAFF, f);
        }
        h.assertFalse(Strikes.meetsTest(c), "setup: two contented workers meet the test");
        long day = Staff.day(level);
        BlockPos[] at = {h.absolutePos(FLOOR.east(2)), h.absolutePos(FLOOR.west(2)), h.absolutePos(FLOOR.north(2))};
        for (int i = 0; i < at.length; i++) {
            level.setBlockAndUpdate(at[i], block("oxidized_copper_golem_statue"));
            StaffFile f = new StaffFile();
            f.number = 800_000 + i * 1000 + level.getRandom().nextInt(1000);
            // the third is somebody else's retiree
            f.employer = i < 2 ? p.getUUID() : UUID.randomUUID();
            StatueFiles.setRetiree(StatueFiles.statue(level, at[i]), new Retiree(f.save(), Optional.of(c.site()), day - 9, day - 1, day - 3, 2));
        }
        h.assertValueEqual(Pensions.retirees(c, level).size(), 2, "the clock's retirees");
        h.assertValueEqual(Pensions.unpaid(c), 2, "unpaid pensions");
        h.assertTrue(Strikes.meetsTest(c), "two unpaid pensions do not count in the strike test");
        // paid late from the drawer: owed no more
        c.drawer().insertItem(0, new ItemStack(item("copper_nugget"), 4), false);
        // the clock has had today's dawn (its look round waits for it)
        c.lastDawn = day;
        for (int t = 0; t < Pensions.LOOK_TICKS; t++) Pensions.tick(c, level, level.getGameTime() + t);
        h.assertValueEqual(Pensions.unpaid(c), 0, "unpaid pensions after the drawer was filled");
        h.assertValueEqual(nuggets(c), 2, "nuggets taken for the two late pensions");
        h.assertFalse(Strikes.meetsTest(c), "paid pensions still count in the strike test");
        one.discard();
        two.discard();
        done(h, p);
    }

    /**
     * A retiree as a colleague: the Lanyard on its statue is refused ("An axe will bring it back; HR will not."); the
     * Clipboard, sneaking, cannot let it go but forgets it on the second press (its file comes off; the badge back).
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 200)
    public static void aRetireeRefusesTheLanyardAndIsForgottenOnTheSecondPress(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer p = TestPlayers.at(h, "forget", FLOOR.south(5));
        TimeClockBlockEntity c = clock(h, p, FLOOR.north(5));
        BlockPos statue = h.absolutePos(FLOOR.east(5));
        level.setBlockAndUpdate(statue, block("oxidized_copper_golem_statue"));
        StaffFile f = new StaffFile();
        f.number = 700_000 + level.getRandom().nextInt(90_000);
        f.employer = p.getUUID();
        long day = Staff.day(level);
        StatueFiles.setRetiree(StatueFiles.statue(level, statue), new Retiree(f.save(), Optional.of(c.site()), day, day, day, 0));
        use(p, h, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), statue);
        h.assertValueEqual(Refusals.lastDelivered(p), "lanyard.retired", "the Lanyard on a retiree");
        h.assertTrue(StatueFiles.retiree(StatueFiles.statue(level, statue)) != null, "the Lanyard took the file off");
        ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
        board.set(WorkRegistry.ORDER.get(), Order.EMPTY.withClock(c.site()));
        p.setItemInHand(InteractionHand.MAIN_HAND, board);
        p.setShiftKeyDown(true);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(statue), Direction.UP, statue, false);
        ClipboardItem.mark(p, level, board, statue, Direction.UP, InteractionHand.MAIN_HAND, hit);
        h.assertValueEqual(Refusals.lastDelivered(p), "retired.let_go", "the first press on a retiree");
        h.assertTrue(StatueFiles.retiree(StatueFiles.statue(level, statue)) != null, "forgotten on the first press");
        ClipboardItem.mark(p, level, board, statue, Direction.UP, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(StatueFiles.retiree(StatueFiles.statue(level, statue)) == null, "not forgotten on the second press");
        h.assertTrue(Retirement.HISTORY.contains(f.number + ":forgotten"), "no forgetting on file");
        p.setShiftKeyDown(false);
        done(h, p);
    }
}
