package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.airship.CloudNine;
import com.coolfreeze23.headinajar.airship.Graduates;
import com.coolfreeze23.headinajar.airship.TearDonor;
import com.coolfreeze23.headinajar.airship.Tears;
import com.coolfreeze23.headinajar.airship.Therapy;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.LabMachines;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 0.8.3, the Graduate Scheme (3.5) and Cloud Nine's supplied half (3.6), with the supplier. Rehydration Therapy in the
 * Life Support Cradle: its refusals, four stages of {@value Therapy#STAGE_TICKS} ticks and {@value Therapy#STAGE_SALINE}
 * mB each, the stage synced as {@code GhastStage}, the ghastling out of the seat on file with the hatch effect, and a
 * break mid-therapy giving the dried ghast back as it came in. <b>The delivery plan's proof</b>, in two tests on the
 * {@code site34} platform (34 x 18 x 34, grass top at helper y 5; its centre is more than 16 blocks from any other
 * test's ground, so no other test's player is in the ghastling's sight): a ghastling beside a working cow, with a
 * zombie in a Hard Hat nearer, is counted beside the cow while no player is in its sight and learns its job (grown, it
 * is hired an Associate on that job); with a player standing in its sight it is counted beside nobody. Plus visitors at
 * a head's dawn, the happy ghast's gene, the Centrifuge's dried ghast and the ghastling's half sample.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class GraduateSchemeGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);
    /** On site34: the ghastling at the centre, the cow 6 south of it, the zombie 2 south, a watcher 6 north. */
    private static final BlockPos GHASTLING = new BlockPos(17, 7, 17), COW = new BlockPos(17, 5, 23), ZOMBIE = new BlockPos(17, 5, 19),
            WATCHER = new BlockPos(17, 5, 11);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(GraduateSchemeGameTests.class);
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        GriefToJoyGameTests.done(h, players);
    }

    private static EntityType<?> happyGhast() {
        return Airship.happyGhastType().orElseThrow(() -> new GameTestAssertException("no happy ghast"));
    }

    private static Mob ghastling(GameTestHelper h, BlockPos at) {
        Entity e = h.spawn(happyGhast(), at);
        if (!(e instanceof Mob mob)) throw new GameTestAssertException("not a mob");
        ((AgeableMob) mob).setBaby(true);
        mob.setNoAi(true);
        mob.setNoGravity(true);
        return mob;
    }

    private static LifeSupportCradleBlockEntity cradle(GameTestHelper h, boolean power, int saline) {
        h.setBlock(FLOOR, ModRegistry.CRADLE.get());
        LifeSupportCradleBlockEntity c = (LifeSupportCradleBlockEntity) h.getBlockEntity(FLOOR);
        if (power) c.energy().set(50_000);
        if (saline > 0) c.saline().fill(new FluidStack(ModFluids.SALINE.source.get(), saline), IFluidHandler.FluidAction.EXECUTE);
        return c;
    }

    /** The player uses {@code stack} on the Cradle, as a click does. */
    private static void use(GameTestHelper h, ServerPlayer p, LifeSupportCradleBlockEntity c, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = c.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static int syncedStage(LifeSupportCradleBlockEntity c) {
        CompoundTag t = new CompoundTag();
        c.writeSync(t);
        return t.getInt("GhastStage");
    }

    // --- Rehydration Therapy ---------------------------------------------------------------------------------------

    /** Refused with what is wrong (no power, no saline); admitted, stage by stage, then the ghastling out of the seat, on file. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 100)
    public static void rehydrationTherapyInTheCradle(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Graduate", FLOOR.south(3));
        LifeSupportCradleBlockEntity c = cradle(h, false, 0);
        ItemStack dried = GriefToJoyGameTests.driedGhast();
        use(h, p, c, dried);
        h.assertValueEqual(Refusals.lastDelivered(p), "cradle.starved", "no power, no saline");
        c.energy().set(50_000);
        use(h, p, c, dried);
        h.assertValueEqual(Refusals.lastDelivered(p), "cradle.ghast_dry", "no saline");
        h.assertFalse(c.inTherapy(), "admitted with nothing");
        c.saline().fill(new FluidStack(ModFluids.SALINE.source.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        use(h, p, c, dried);
        h.assertTrue(c.inTherapy() && c.ghastStage() == 1, "not admitted: " + Refusals.lastDelivered(p));
        h.assertTrue(dried.isEmpty() || p.getMainHandItem().isEmpty(), "the dried ghast was not taken");
        h.assertValueEqual(syncedStage(c), 1, "the stage synced");
        h.assertFalse(c.free(), "a Cradle in therapy is free for a head");
        ItemStack another = GriefToJoyGameTests.driedGhast();
        use(h, p, c, another);
        h.assertValueEqual(Refusals.lastDelivered(p), "cradle.ghast_busy", "a second applicant");
        List<Integer> stages = new ArrayList<>();
        int calls = 0;
        Mob out = null;
        while (c.inTherapy() && calls++ < 400) {
            if (stages.isEmpty() || stages.get(stages.size() - 1) != c.ghastStage()) stages.add(c.ghastStage());
            if (c.ghastStage() == Therapy.STAGES && c.stageTicks() + 20 >= Therapy.STAGE_TICKS) {
                out = Therapy.hatch(h.getLevel(), c);
                break;
            }
            Therapy.tick(h.getLevel(), c);
        }
        h.assertValueEqual(stages, List.of(1, 2, 3, 4), "the stages");
        h.assertTrue(calls * 20 >= Therapy.STAGES * Therapy.STAGE_TICKS - 40, "it hatched early: " + calls * 20 + " ticks");
        h.assertValueEqual(c.saline().getFluidAmount(), 1000 - Therapy.STAGES * Therapy.STAGE_SALINE, "saline used");
        h.assertTrue(out != null && Airship.isGhastling(out), "no ghastling came out");
        h.assertFalse(c.inTherapy(), "still in therapy");
        h.assertValueEqual(syncedStage(c), 0, "the stage is cleared");
        StaffFile f = Staff.of(out);
        h.assertTrue(f != null && f.workExperience() && p.getUUID().equals(f.employer), "the ghastling's file: Work Experience, its admitter's");
        h.assertTrue(GriefToJoyGameTests.noted(f, "cradle"), "its file says where it came from");
        h.assertValueEqual(Fx.count(Fx.GHAST_HATCH, out.getId()), 1, "the hatch effect");
        h.assertTrue(out.position().y > c.getBlockPos().getY() + 0.2, "it did not come out of the seat");
        // a lanyard on it is the child-labour line
        Object[] no = Workforce.refusal(p, out);
        h.assertTrue(no != null && "lanyard.baby".equals(no[0]), "a ghastling was hireable");
        out.discard();
        done(h, p);
    }

    /** Broken mid-therapy, the Cradle gives back the dried ghast as it came in, donation and all, and nothing hatches. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void therapyInterruptedGivesTheDriedGhastBack(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Graduate", FLOOR.south(3));
        LifeSupportCradleBlockEntity c = cradle(h, true, 1000);
        ItemStack dried = GriefToJoyGameTests.driedGhast();
        Tears.write(dried, new Tears.Donation(new TearDonor(TearDonor.COUNSELLOR, 42, net.minecraft.network.chat.Component.literal("Gerald"), false), 8, true, false));
        use(h, p, c, dried);
        h.assertTrue(c.inTherapy(), "not admitted");
        for (int i = 0; i < 140; i++) Therapy.tick(h.getLevel(), c);
        h.assertValueEqual(c.ghastStage(), 3, "setup: stage 3");
        h.getLevel().destroyBlock(c.getBlockPos(), true);
        h.runAfterDelay(2, () -> {
            List<ItemEntity> back = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FLOOR)).inflate(2), i -> Tears.isDriedGhast(i.getItem()));
            h.assertValueEqual(back.size(), 1, "the dried ghast came back");
            Tears.Donation d = Tears.donation(back.get(0).getItem());
            h.assertTrue(d != null && d.donor().number() == 42, "its donation came back with it");
            h.assertTrue(h.getLevel().getEntitiesOfClass(Mob.class, new AABB(h.absolutePos(FLOOR)).inflate(3), Airship::isGhastling).isEmpty(), "a ghastling hatched");
            done(h, p);
        });
    }

    // --- shadowing: the delivery plan's proof --------------------------------------------------------------------

    /** A cow hired by {@code p} on a Farming card, standing still; a zombie in a Hard Hat nearer the ghastling; the ghastling on file. */
    private record Scene(Mob cow, Mob zombie, Mob ghastling) {
    }

    private static Scene scene(GameTestHelper h, ServerPlayer boss) {
        Mob cow = (Mob) h.spawn(EntityType.COW, COW);
        cow.setNoAi(true);
        h.assertTrue(Workforce.useLanyard(boss, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), cow), "setup: the cow was not hired");
        WorkerData d = Workforce.data(cow);
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(Order.EMPTY.withJob(WorkTable.FARMING), "Boss", 0));
        d.card = card;
        h.assertValueEqual(Order.jobOf(h.getLevel(), d), WorkTable.FARMING, "setup: the cow works Farming");
        Mob zombie = (Mob) h.spawn(EntityType.ZOMBIE, ZOMBIE);
        zombie.setNoAi(true);
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(WorkRegistry.HARD_HAT.get()));
        Mob young = ghastling(h, GHASTLING);
        StaffFile f = Graduates.born(h.getLevel(), young, null, boss.getUUID(), boss.getGameProfile().getName(), "cradle");
        h.assertTrue(f != null && f.workExperience(), "setup: the ghastling is on Work Experience");
        h.assertTrue(Graduates.nearestAdult(h.getLevel(), young) == cow, "the nearest followable adult is not the cow: "
                + Graduates.nearestAdult(h.getLevel(), young));
        return new Scene(cow, zombie, young);
    }

    /**
     * The proof, first half: <b>with no player in sight</b>, the ghastling is counted beside the working cow (not the
     * zombie in a Hard Hat, which is nearer but not on vanilla's list), by the level's own look every
     * {@value Graduates#CHECK} ticks and by direct looks for the rest of its childhood; grown up (the level's look sees
     * it), it has learned Farming, and hired with a Lanyard it joins as an Associate who can farm.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "site34", timeoutTicks = 600)
    public static void aGhastlingShadowsAWorkerWithNoPlayerInSight(GameTestHelper h) {
        ServerPlayer boss = TestPlayers.at(h, "Mentor", new BlockPos(1, 5, 1));
        Scene s = scene(h, boss);
        // the boss stands in the far corner, more than 16 blocks off: no player is in the ghastling's sight
        h.assertTrue(s.ghastling().distanceTo(boss) > Graduates.SIGHT, "setup: the boss is near");
        h.assertFalse(Graduates.playerInSight(h.getLevel(), s.ghastling()), "a player is in sight with nobody near");
        h.runAfterDelay(Graduates.CHECK * 2 + 5, () -> {
            int byLevel = Graduates.with(s.ghastling(), s.cow().getUUID());
            h.assertTrue(byLevel >= 1, "the level's own look counted nothing beside the cow");
            h.assertValueEqual(Graduates.with(s.ghastling(), s.zombie().getUUID()), 0, "counted beside the zombie");
            h.assertValueEqual(Graduates.withPlayer(s.ghastling()), 0, "a check saw a player");
            for (int i = 0; i < Graduates.NEEDED / Graduates.CHECK; i++) {
                h.assertValueEqual(Graduates.look(h.getLevel(), s.ghastling()), Graduates.Seen.ADULT, "what a look saw");
            }
            h.assertTrue(Graduates.with(s.ghastling(), s.cow().getUUID()) * Graduates.CHECK >= Graduates.NEEDED, "not half a childhood beside the cow");
            h.assertValueEqual(Graduates.mentor(s.ghastling()), s.cow().getUUID().toString(), "the ghastling's mentor");
            ((AgeableMob) s.ghastling()).setAge(0);
            h.runAfterDelay(Graduates.CHECK + 5, () -> {
                StaffFile f = Staff.of(s.ghastling());
                h.assertValueEqual(f.career.shadowed, WorkTable.FARMING, "the job it learned");
                h.assertTrue(GriefToJoyGameTests.noted(f, "shadowed"), "its file says whom it shadowed");
                h.assertFalse(Graduates.inNursery(h.getLevel(), s.ghastling().getUUID()), "still in the nursery");
                ServerPlayer back = boss;
                h.assertTrue(Workforce.useLanyard(back, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), s.ghastling()),
                        "the grown graduate was not hired: " + Refusals.lastDelivered(back));
                StaffFile hired = Staff.of(s.ghastling());
                h.assertValueEqual(Grades.of(hired), Grades.ASSOCIATE, "it joins as an Associate");
                h.assertTrue(WorkTable.of(s.ghastling()).can(WorkTable.FARMING), "it cannot do the job it learned");
                h.assertTrue(WorkTable.of(s.ghastling()).can(WorkTable.HAULING), "it lost its own job");
                h.assertTrue(GriefToJoyGameTests.earned(h, back, "graduate_scheme"), "Graduate Scheme");
                s.ghastling().discard();
                done(h, back);
            });
        });
    }

    /**
     * The proof, second half: <b>with a player in sight</b> (vanilla's ghastling follows the player first), every look
     * counts for nobody, the level's and the direct ones alike; grown up, it has learned nothing.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "site34", timeoutTicks = 400)
    public static void noShadowingWithAPlayerInSight(GameTestHelper h) {
        ServerPlayer boss = TestPlayers.at(h, "Mentor", new BlockPos(1, 5, 1));
        Scene s = scene(h, boss);
        ServerPlayer watcher = TestPlayers.at(h, "Watcher", WATCHER);
        h.assertTrue(Graduates.playerInSight(h.getLevel(), s.ghastling()), "setup: the watcher is not in the ghastling's sight");
        h.runAfterDelay(Graduates.CHECK * 2 + 5, () -> {
            h.assertTrue(Graduates.withPlayer(s.ghastling()) >= 1, "the level's look did not see the player");
            h.assertValueEqual(Graduates.with(s.ghastling(), s.cow().getUUID()), 0, "counted beside the cow with a player in sight");
            for (int i = 0; i < Graduates.NEEDED / Graduates.CHECK; i++) {
                h.assertValueEqual(Graduates.look(h.getLevel(), s.ghastling()), Graduates.Seen.PLAYER, "what a look saw");
            }
            h.assertValueEqual(Graduates.with(s.ghastling(), s.cow().getUUID()), 0, "counted beside the cow with a player in sight");
            h.assertTrue(Graduates.mentor(s.ghastling()) == null, "it has a mentor");
            ((AgeableMob) s.ghastling()).setAge(0);
            Graduates.grewUp(h.getLevel(), s.ghastling());
            h.assertTrue(Staff.of(s.ghastling()).career.shadowed.isEmpty(), "it learned a job with a player watching");
            s.ghastling().discard();
            done(h, boss, watcher);
        });
    }

    // --- visitors, the gene, the Centrifuge ----------------------------------------------------------------------

    /** A ghastling within 8 that a head can see is a visitor at its dawn: +1. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aVisitingGhastling(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Graduate", FLOOR.south(3));
        JarredHeadBlockEntity head = GriefToJoyGameTests.counsellor(h, p, FLOOR);
        StaffFile f = head.staff();
        f.morale = 50;
        h.assertFalse(Graduates.visitors(h.getLevel(), head.getBlockPos(), head, f), "a visitor with nobody here");
        Mob young = ghastling(h, FLOOR.east(3).above(1));
        h.assertTrue(Graduates.visitors(h.getLevel(), head.getBlockPos(), head, f), "no visitor");
        h.assertValueEqual(f.morale, 51, "+1 for a visitor");
        young.discard();
        done(h, p);
    }

    /** The happy ghast carries Cloud Nine; a dried ghast spins into a quality-50 fraction and no vial; a ghastling's sample is half. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 60)
    public static void cloudNineFromTheHappyGhast(GameTestHelper h) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(happyGhast()).toString();
        h.assertTrue(Gene.of(id).contains(Gene.CLOUD_NINE), "the happy ghast does not carry Cloud Nine");
        h.setBlock(FLOOR, ModRegistry.CENTRIFUGE.get());
        var c = (LabMachines.Centrifuge) h.getBlockEntity(FLOOR);
        c.energy().set(10_000);
        ItemStack dried = GriefToJoyGameTests.driedGhast();
        h.assertTrue(c.items().isItemValid(0, dried), "the Centrifuge does not take a dried ghast");
        c.items().setStackInSlot(0, dried);
        for (int i = 0; i < LabMachines.Centrifuge.TICKS; i++) LabMachines.Centrifuge.serverTick(h.getLevel(), c.getBlockPos(), c.getBlockState(), c);
        ItemStack dna = c.items().getStackInSlot(1);
        h.assertTrue(dna.is(ModRegistry.DNA_FRACTION.get()) && GeneticsItems.species(dna) == happyGhast(), "the fraction: " + dna);
        h.assertValueEqual(GeneticsItems.quality(dna), CloudNine.DRIED_QUALITY, "its quality");
        h.assertTrue(c.items().getStackInSlot(2).isEmpty() && c.items().getStackInSlot(0).isEmpty(), "a vial, or the dried ghast is still in");
        Mob young = ghastling(h, FLOOR.east(3));
        Mob grown = (Mob) h.spawn(happyGhast(), FLOOR.west(3).above(1));
        grown.setNoAi(true);
        h.assertValueEqual(CloudNine.ghastling(young, 80), 40, "a ghastling's sample is half");
        h.assertValueEqual(CloudNine.ghastling(grown, 80), 80, "a grown ghast's is whole");
        young.discard();
        grown.discard();
        h.succeed();
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }

    static UUID nobody() {
        return new UUID(0, 0);
    }
}
