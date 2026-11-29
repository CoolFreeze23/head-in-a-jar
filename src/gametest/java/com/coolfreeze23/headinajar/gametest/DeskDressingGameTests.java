package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.entity.ShellEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.DeskDressing;
import com.coolfreeze23.headinajar.staff.DeskDressing.Dawn;
import com.coolfreeze23.headinajar.staff.DeskDressing.Row;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Promotion;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerLooks;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 0.8.2, Desk Dressing (2.12): everything placed near a member of staff that moves its dawn morale, as one family with
 * one cap. The delivery plan's proof is {@link #everyBonusOnOneHeadGivesFive}, {@link #penaltiesApplyInFullOnTopOfTheCap}
 * (a plinth head) and {@link #aSiteWorkerIsCappedAtFiveToo} (a Time Clock's staff): each runs a real dawn for a dressed
 * member of staff and an undressed one beside it, and the difference is the dressing.
 * <p>
 * The supplier's rows (fireflies, eyeblossoms, cinnabar, sulfur) are block tags of optional entries: each test of them
 * checks the rule when the id is registered, and that the row is simply absent when it is not, so the class passes with
 * and without the supplier. {@code platform32}: 32 x 10 x 32, dirt under a grass floor; the floor's top is helper y 5.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class DeskDressingGameTests {
    /** The dressed head (or clock) and the plain one, far enough apart that nothing of one reaches the other. */
    private static final BlockPos A = new BlockPos(7, 6, 7), B = new BlockPos(25, 6, 25);

    private static ServerPlayer player(GameTestHelper h) {
        return SawTableGameTests.player(h, new BlockPos(16, 6, 16));
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        SawTableGameTests.done(h, players);
    }

    // --- set-ups --------------------------------------------------------------------------------------------------------

    private static JarredHeadBlockEntity plinth(GameTestHelper h, BlockPos at, EntityType<? extends Mob> type) {
        ItemStack head = JarredHeadItem.of(type.create(h.getLevel()));
        h.setBlock(at, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity be = (JarredHeadBlockEntity) h.getBlockEntity(at);
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        be.load(data == null ? new CompoundTag() : data.copyTag());
        return be;
    }

    private static void useOn(GameTestHelper h, ServerPlayer p, JarredHeadBlockEntity head, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = head.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    /** A head on a plinth, hired by {@code p} with its first lunch (a real bucket of broth). */
    private static JarredHeadBlockEntity hired(GameTestHelper h, ServerPlayer p, BlockPos at, EntityType<? extends Mob> type) {
        JarredHeadBlockEntity head = plinth(h, at, type);
        useOn(h, p, head, new ItemStack(ModFluids.BROTH.bucket.get()));
        h.assertTrue(head.staff() != null && head.staff().staff(), "setup: the head was not hired");
        return head;
    }

    /** A real dawn for a plinth head (paid today, at 50): what its morale moved by. */
    private static int dawn(GameTestHelper h, JarredHeadBlockEntity head) {
        StaffFile f = head.staff();
        f.morale = 50;
        f.paidThrough = Staff.day(h.getLevel());
        f.lastDawn = -1;
        StaffBlocks.dawn(h.getLevel(), head.getBlockPos(), head, f);
        return head.staff().morale - 50;
    }

    private static Dawn last(JarredHeadBlockEntity head) {
        return DeskDressing.last(head.getBlockPos().toShortString());
    }

    private static Dawn last(Mob mob) {
        return DeskDressing.last(mob.getUUID().toString());
    }

    private static void pot(GameTestHelper h, BlockPos at, Item... faces) {
        h.setBlock(at, Blocks.DECORATED_POT);
        Item[] f = {Items.BRICK, Items.BRICK, Items.BRICK, Items.BRICK};
        for (int i = 0; i < faces.length; i++) f[i] = faces[i];
        ((DecoratedPotBlockEntity) h.getBlockEntity(at)).setFromItem(DecoratedPotBlockEntity.createDecoratedPotItem(new PotDecorations(f[0], f[1], f[2], f[3])));
    }

    /** A supplied block by its minecraft: id, or null when this game has no such block. */
    private static Block supplied(String id) {
        ResourceLocation key = ResourceLocation.withDefaultNamespace(id);
        return BuiltInRegistries.BLOCK.containsKey(key) ? BuiltInRegistries.BLOCK.get(key) : null;
    }

    /** A Time Clock of {@code owner}'s, powered (the Redstone shift runs). */
    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner, BlockPos at) {
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(at);
        c.setOwner(owner);
        return c;
    }

    /** A creature hired with the Lanyard and joined to the clock, at this grade. */
    private static <T extends Mob> T worker(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity clock, EntityType<T> type, BlockPos at, int grade) {
        T mob = h.spawn(type, at);
        if (mob instanceof Enemy) mob.setHealth(mob.getMaxHealth() * 0.5f);
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), mob), "setup: not hired: " + Refusals.lastDelivered(p));
        h.assertTrue(clock.join(mob), "setup: the clock had no room");
        StaffFile f = Staff.of(mob);
        f.career.grade = grade;
        f.tasks = Grades.TASKS[grade];
        mob.setData(ModRegistry.STAFF, f);
        mob.setNoAi(true);
        return mob;
    }

    /** A real dawn for a worker at its clock (paid today, at 50): what its morale moved by. */
    private static int dawn(GameTestHelper h, TimeClockBlockEntity c, Mob mob) {
        StaffFile f = Staff.of(mob);
        f.morale = 50;
        f.paidThrough = Staff.day(h.getLevel());
        f.lastDawn = -1;
        mob.setData(ModRegistry.STAFF, f);
        Shifts.dawn(c, mob);
        return Staff.of(mob).morale - 50;
    }

    private static int bits(Mob mob) {
        return WorkerNet.flower(WorkerLooks.bits(mob));
    }

    // --- the proof: the cap holds at +5 ---------------------------------------------------------------------------------

    /**
     * Every bonus a plinth head can have, stacked on one sniffer head: its family photo (Snort, +3), a potted torchflower
     * (+4), a dusting (+2) and, with the supplier, dressed cinnabar for a promoted head (+2). The dawn gives exactly +5
     * more than the same dawn for the same head with nothing round it.
     */
    @GameTest(template = "platform32")
    public static void everyBonusOnOneHeadGivesFive(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity dressed = hired(h, p, A, EntityType.SNIFFER), plain = hired(h, p, B, EntityType.SNIFFER);
        pot(h, A.east(2), Items.SNORT_POTTERY_SHERD);
        h.setBlock(A.north(2), Blocks.POTTED_TORCHFLOWER);
        useOn(h, p, dressed, new ItemStack(Items.BRUSH));
        Block cinnabar = supplied("polished_cinnabar");
        int expect = 3 + 4 + 2;
        if (cinnabar != null) {
            h.setBlock(A.west(2), cinnabar);
            dressed.staff().career.promotedDay = 0;
            plain.staff().career.promotedDay = 0;
            expect += 2;
        }
        int withIt = dawn(h, dressed), without = dawn(h, plain);
        Dawn d = last(dressed);
        h.assertTrue(d != null, "no dressing at the dressed head's dawn");
        h.assertValueEqual(d.bonuses(), expect, "the bonuses before the cap: " + d.rows());
        h.assertValueEqual(d.bonus(), DeskDressing.CAP, "the bonuses after the cap");
        h.assertValueEqual(d.penalty(), 0, "penalties with none round it");
        h.assertValueEqual(withIt - without, 5, "the dressed dawn against the plain one (" + withIt + " and " + without + ")");
        h.assertValueEqual(last(plain).rows(), Set.of(), "the plain head's dressing");
        h.assertValueEqual(d.line(), "capped", "the dawn's line");
        done(h, p);
    }

    /**
     * The same head with penalties added: a Heartbreak pot (it overrides the photo, -3) and a potted dead bush (-2); with
     * the supplier also an open eyeblossom within 2 (-3) and raw sulfur within 4 (-2). The capped +5 stays; every
     * penalty comes off in full on top of it.
     */
    @GameTest(template = "platform32")
    public static void penaltiesApplyInFullOnTopOfTheCap(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity dressed = hired(h, p, A, EntityType.SNIFFER), plain = hired(h, p, B, EntityType.SNIFFER);
        pot(h, A.east(2), Items.SNORT_POTTERY_SHERD);
        pot(h, A.south(2), Items.HEARTBREAK_POTTERY_SHERD);
        h.setBlock(A.north(2), Blocks.POTTED_TORCHFLOWER);
        h.setBlock(A.north(2).east(1), Blocks.POTTED_DEAD_BUSH);
        useOn(h, p, dressed, new ItemStack(Items.BRUSH));
        int penalties = -3 - 2;
        Block cinnabar = supplied("polished_cinnabar"), eyeblossom = supplied("potted_open_eyeblossom"), sulfur = supplied("sulfur");
        if (cinnabar != null) {
            h.setBlock(A.west(2), cinnabar);
            dressed.staff().career.promotedDay = 0;
            plain.staff().career.promotedDay = 0;
        }
        if (eyeblossom != null) {
            h.setBlock(A.west(1).north(1), eyeblossom);
            DeskDressing.watch(h.getLevel(), dressed.getBlockPos(), dressed);
            // the eyeblossom's speed is not dressing: a fifth faster whatever the cap
            h.assertTrue(DeskDressing.speed(dressed) == DeskDressing.WATCHED_SPEED, "the watched head is not faster");
            penalties -= 3;
        }
        if (sulfur != null) {
            h.setBlock(A.east(3).south(1), sulfur);
            penalties -= 2;
        }
        int withIt = dawn(h, dressed), without = dawn(h, plain);
        Dawn d = last(dressed);
        h.assertTrue(!d.has(Row.PHOTO) && d.has(Row.HEARTBREAK), "the Heartbreak pot did not override the photo: " + d.rows());
        h.assertTrue(d.bonuses() > DeskDressing.CAP, "the bonuses are not over the cap: " + d.rows());
        h.assertValueEqual(d.bonus(), DeskDressing.CAP, "the capped bonuses");
        h.assertValueEqual(d.penalty(), penalties, "the penalties: " + d.rows());
        h.assertValueEqual(withIt - without, DeskDressing.CAP + penalties, "the dressed dawn against the plain one (" + withIt + " and " + without + ")");
        h.assertValueEqual(d.line(), "heartbreak", "the dawn's line (a penalty is said before the cap)");
        done(h, p);
    }

    /**
     * A Time Clock's Team Lead with a potted torchflower by the clock (+4) and a buttonhole (+5), and with the supplier
     * dressed cinnabar by the clock (+2): +5 against an undressed Team Lead at another clock. Then a potted dead bush
     * (-2), and with the supplier raw sulfur (-2) and an open eyeblossom watching the clock (-3), all in full.
     */
    @GameTest(template = "platform32")
    public static void aSiteWorkerIsCappedAtFiveToo(GameTestHelper h) {
        ServerPlayer p = player(h);
        TimeClockBlockEntity ca = clock(h, p, A), cb = clock(h, p, B);
        Mob dressed = worker(h, p, ca, EntityType.COW, A.east(2).south(2), Grades.TEAM_LEAD);
        Mob plain = worker(h, p, cb, EntityType.COW, B.west(2).north(2), Grades.TEAM_LEAD);
        h.setBlock(A.north(2), Blocks.POTTED_TORCHFLOWER);
        h.assertValueEqual(DeskDressing.buttonhole(p, new ItemStack(Items.POPPY), dressed), InteractionResult.SUCCESS, "the buttonhole");
        Block cinnabar = supplied("polished_cinnabar");
        if (cinnabar != null) h.setBlock(A.west(2), cinnabar);
        int withIt = dawn(h, ca, dressed), without = dawn(h, cb, plain);
        Dawn d = last(dressed);
        h.assertTrue(d.has(Row.ANCIENT) && d.has(Row.BUTTONHOLE), "the worker's rows: " + d.rows());
        h.assertValueEqual(d.bonus(), DeskDressing.CAP, "the capped bonuses: " + d.rows());
        h.assertValueEqual(withIt - without, 5, "the dressed dawn against the plain one (" + withIt + " and " + without + ")");
        h.assertValueEqual(bits(dressed), 0, "the buttonhole did not come off at dawn");
        // the penalties, in full, at the next dawn
        h.setBlock(A.east(2), Blocks.POTTED_DEAD_BUSH);
        DeskDressing.buttonhole(p, new ItemStack(Items.POPPY), dressed);
        int penalties = -2;
        Block sulfur = supplied("sulfur"), eyeblossom = supplied("potted_open_eyeblossom");
        if (sulfur != null) {
            h.setBlock(A.west(3).north(1), sulfur);
            penalties -= 2;
        }
        if (eyeblossom != null) {
            h.setBlock(A.south(4), eyeblossom);
            DeskDressing.sample(ca, h.getLevel(), false);
            h.assertTrue(DeskDressing.speed(dressed) == DeskDressing.WATCHED_SPEED, "the watched worker is not faster");
            h.assertTrue(DeskDressing.speed(plain) == 1f, "the unwatched worker is faster");
            penalties -= 3;
        }
        // a buttonhole once a day: the flower of this morning's dawn was today's, so this second one is refused
        withIt = dawn(h, ca, dressed);
        without = dawn(h, cb, plain);
        d = last(dressed);
        h.assertValueEqual(d.penalty(), penalties, "the worker's penalties: " + d.rows());
        h.assertValueEqual(withIt - without, d.bonus() + penalties, "the dressed dawn against the plain one, with penalties");
        done(h, p);
    }

    // --- each row alone -------------------------------------------------------------------------------------------------

    /** A cow head dressed with one thing against a plain cow head: the rows and the difference at a real dawn. */
    private static void alone(GameTestHelper h, Row row, java.util.function.BiConsumer<ServerPlayer, JarredHeadBlockEntity> dress) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity dressed = hired(h, p, A, EntityType.COW), plain = hired(h, p, B, EntityType.COW);
        dress.accept(p, dressed);
        int withIt = dawn(h, dressed), without = dawn(h, plain);
        h.assertValueEqual(last(dressed).rows(), Set.of(row), "the rows");
        h.assertValueEqual(withIt - without, row.value, "the dressed dawn against the plain one");
        if (row == Row.ANCIENT) h.assertTrue(SawTableGameTests.earned(h, p, DeskDressing.GREEN_FINGERS), "no Green Fingers");
        if (row == Row.PHOTO) h.assertTrue(SawTableGameTests.earned(h, p, DeskDressing.FAMILY_VALUES), "no Family Values");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void aLetterFromHomeIsAPhotoForAnyone(GameTestHelper h) {
        alone(h, Row.PHOTO, (p, head) -> pot(h, A.east(3), Items.HEART_POTTERY_SHERD));
    }

    @GameTest(template = "platform32")
    public static void aPottedPlantIsTwo(GameTestHelper h) {
        alone(h, Row.PLANT, (p, head) -> {
            h.setBlock(A.north(3), Blocks.POTTED_POPPY);
            h.setBlock(A.north(3).east(1), Blocks.FLOWER_POT);
        });
    }

    @GameTest(template = "platform32")
    public static void aPottedTorchflowerIsFourAndOnlyOnePlantCounts(GameTestHelper h) {
        alone(h, Row.ANCIENT, (p, head) -> {
            h.setBlock(A.north(2), Blocks.POTTED_TORCHFLOWER);
            h.setBlock(A.south(2), Blocks.POTTED_POPPY);
        });
    }

    @GameTest(template = "platform32")
    public static void aPottedDeadBushInformsFacilities(GameTestHelper h) {
        alone(h, Row.DEAD, (p, head) -> h.setBlock(A.west(2), Blocks.POTTED_DEAD_BUSH));
    }

    @GameTest(template = "platform32")
    public static void anExOnTheDeskIsMinusThree(GameTestHelper h) {
        alone(h, Row.HEARTBREAK, (p, head) -> pot(h, A.east(2), Items.HEART_POTTERY_SHERD, Items.HEARTBREAK_POTTERY_SHERD));
    }

    @GameTest(template = "platform32")
    public static void aDustingIsTwoAtTheNextDawn(GameTestHelper h) {
        alone(h, Row.DUSTED, (p, head) -> useOn(h, p, head, new ItemStack(Items.BRUSH)));
    }

    @GameTest(template = "platform32")
    public static void nothingFarAwayCounts(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.COW);
        // five away: past every plinth reach
        pot(h, A.east(5), Items.HEART_POTTERY_SHERD);
        h.setBlock(A.north(5), Blocks.POTTED_TORCHFLOWER);
        h.setBlock(A.west(5), Blocks.POTTED_DEAD_BUSH);
        dawn(h, head);
        h.assertValueEqual(last(head).rows(), Set.of(), "the rows of things five away");
        done(h, p);
    }

    // --- Family Photos --------------------------------------------------------------------------------------------------

    @GameTest(template = "platform")
    public static void thePhotoKindTable(GameTestHelper h) {
        Map<Item, List<EntityType<?>>> family = Map.of(
                Items.SNORT_POTTERY_SHERD, List.of(EntityType.SNIFFER),
                Items.HOWL_POTTERY_SHERD, List.of(EntityType.WOLF),
                Items.ARCHER_POTTERY_SHERD, List.of(EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED),
                Items.SKULL_POTTERY_SHERD, List.of(EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED),
                Items.DANGER_POTTERY_SHERD, List.of(EntityType.CREEPER),
                Items.GUSTER_POTTERY_SHERD, List.of(EntityType.BREEZE),
                Items.ANGLER_POTTERY_SHERD, List.of(EntityType.COD, EntityType.SALMON, EntityType.TROPICAL_FISH, EntityType.PUFFERFISH),
                Items.FRIEND_POTTERY_SHERD, List.of(EntityType.VILLAGER));
        List<EntityType<?>> everyone = List.of(EntityType.SNIFFER, EntityType.WOLF, EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED,
                EntityType.CREEPER, EntityType.BREEZE, EntityType.COD, EntityType.SALMON, EntityType.TROPICAL_FISH, EntityType.PUFFERFISH,
                EntityType.VILLAGER, EntityType.COW, EntityType.ZOMBIE, EntityType.WARDEN);
        for (var e : family.entrySet()) {
            for (EntityType<?> t : everyone) {
                boolean want = e.getValue().contains(t);
                h.assertTrue(DeskDressing.pictures(e.getKey(), t) == want, e.getKey() + " pictures " + t + ": " + !want);
            }
        }
        for (EntityType<?> t : everyone) {
            h.assertTrue(DeskDressing.pictures(Items.HEART_POTTERY_SHERD, t), "the Heart sherd is not " + t + "'s letter from home");
            h.assertFalse(DeskDressing.pictures(Items.HEARTBREAK_POTTERY_SHERD, t), "Heartbreak is a photo for " + t);
            h.assertFalse(DeskDressing.pictures(Items.MINER_POTTERY_SHERD, t), "Miner is a photo for " + t);
        }
        // a pot with the family on one face and an ex on another is an ex's picture, never a photo
        PotDecorations both = new PotDecorations(Items.SNORT_POTTERY_SHERD, Items.BRICK, Items.HEARTBREAK_POTTERY_SHERD, Items.BRICK);
        h.assertFalse(DeskDressing.photoFor(both, EntityType.SNIFFER), "a Heartbreak pot counted as a photo");
        h.assertTrue(DeskDressing.photoFor(new PotDecorations(Items.BRICK, Items.BRICK, Items.BRICK, Items.SNORT_POTTERY_SHERD), EntityType.SNIFFER),
                "a sherd on the fourth face does not count");
        h.succeed();
    }

    @GameTest(template = "platform32")
    public static void aPotOfSomeoneElsesFamilyIsNotAPhoto(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.COW);
        pot(h, A.east(2), Items.HOWL_POTTERY_SHERD, Items.SNORT_POTTERY_SHERD);
        dawn(h, head);
        h.assertValueEqual(last(head).rows(), Set.of(), "a wolf and a sniffer on a cow's desk");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void onePhotoCountsPerHead(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.WOLF);
        pot(h, A.east(2), Items.HOWL_POTTERY_SHERD);
        pot(h, A.west(2), Items.HOWL_POTTERY_SHERD, Items.HOWL_POTTERY_SHERD);
        pot(h, A.north(3), Items.HEART_POTTERY_SHERD);
        dawn(h, head);
        h.assertValueEqual(last(head).rows(), Set.of(Row.PHOTO), "three photos");
        h.assertValueEqual(last(head).bonuses(), 3, "three photos' worth");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void theHeadLooksAtItsPhoto(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.SNIFFER);
        h.assertValueEqual(head.photo(), -1L, "a photo before there is one");
        pot(h, A.east(3), Items.SNORT_POTTERY_SHERD);
        DeskDressing.look(h.getLevel(), head.getBlockPos(), head);
        h.assertValueEqual(head.photo(), h.absolutePos(A.east(3)).asLong(), "the photo's spot");
        CompoundTag sent = head.getUpdateTag(h.getLevel().registryAccess());
        h.assertValueEqual(sent.getLong("Photo"), h.absolutePos(A.east(3)).asLong(), "the spot clients are told");
        h.assertTrue(SawTableGameTests.earned(h, p, DeskDressing.FAMILY_VALUES), "no Family Values");
        // the ex's picture is the one it cannot stop looking at
        pot(h, A.west(2), Items.HEARTBREAK_POTTERY_SHERD);
        DeskDressing.look(h.getLevel(), head.getBlockPos(), head);
        h.assertValueEqual(head.photo(), h.absolutePos(A.west(2)).asLong(), "the ex's picture's spot");
        h.setBlock(A.west(2), Blocks.AIR);
        h.setBlock(A.east(3), Blocks.AIR);
        DeskDressing.look(h.getLevel(), head.getBlockPos(), head);
        h.assertValueEqual(head.photo(), -1L, "a photo after both went");
        h.assertFalse(head.getUpdateTag(h.getLevel().registryAccess()).contains("Photo"), "a spot sent with no photo");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void aPhotoShatteredByAToolCostsTen(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.SNIFFER), other = hired(h, p, A.north(2), EntityType.COW);
        head.staff().morale = 50;
        other.staff().morale = 50;
        BlockPos at = A.east(2);
        // a break event posted only to ask (the Phase gene's and a mecha's question) breaks nothing
        pot(h, at, Items.SNORT_POTTERY_SHERD);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(
                h.getLevel(), h.absolutePos(at), h.getBlockState(at), p));
        h.runAfterDelay(2, () -> {
            h.assertValueEqual(head.staff().morale, 50, "morale after a question");
            // by hand it is picked up whole: nothing is broken
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.gameMode.destroyBlock(h.absolutePos(at));
        });
        h.runAfterDelay(4, () -> {
            h.assertValueEqual(head.staff().morale, 50, "morale after the pot taken by hand");
            // a Silk Touch pickaxe takes it whole too (vanilla's prevents_decorated_pot_shattering)
            pot(h, at, Items.SNORT_POTTERY_SHERD);
            ItemStack silk = new ItemStack(Items.DIAMOND_PICKAXE);
            silk.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
            p.setItemInHand(InteractionHand.MAIN_HAND, silk);
            p.gameMode.destroyBlock(h.absolutePos(at));
            h.runAfterDelay(2, () -> {
                h.assertValueEqual(head.staff().morale, 50, "morale after a Silk Touch pickaxe");
                // a pickaxe shatters it: the sniffer it was a photo for loses 10, the cow beside it nothing
                pot(h, at, Items.SNORT_POTTERY_SHERD);
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
                p.gameMode.destroyBlock(h.absolutePos(at));
                h.assertTrue(h.getBlockState(at).isAir(), "the pot is still there");
                h.runAfterDelay(2, () -> {
                    h.assertValueEqual(head.staff().morale, 50 + DeskDressing.SHATTERED, "the sniffer's morale after its photo was shattered");
                    h.assertValueEqual(other.staff().morale, 50, "the cow's morale (it was not the cow's photo)");
                    h.assertTrue(DeskDressing.history().contains(head.getBlockPos().toShortString() + "|shattered"), "the head did not say so");
                    done(h, p);
                });
            });
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void aPhotoShotAtCostsTen(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.SKELETON);
        head.staff().morale = 50;
        BlockPos at = A.east(2);
        pot(h, at, Items.ARCHER_POTTERY_SHERD);
        Vec3 over = Vec3.atCenterOf(h.absolutePos(at)).add(0, 3, 0);
        Arrow arrow = new Arrow(h.getLevel(), p, new ItemStack(Items.ARROW), null);
        arrow.setPos(over.x, over.y, over.z);
        arrow.setDeltaMovement(0, -1.5, 0);
        h.getLevel().addFreshEntity(arrow);
        h.succeedWhen(() -> {
            h.assertTrue(h.getBlockState(at).isAir(), "the pot is not broken yet");
            h.assertValueEqual(head.staff().morale, 50 + DeskDressing.SHATTERED, "the skeleton's morale after its photo was shot");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    // --- the brush ------------------------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void theBrushDustsAHeadOnceADay(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.COW);
        ItemStack brush = new ItemStack(Items.BRUSH);
        useOn(h, p, head, brush);
        h.assertValueEqual(brush.getDamageValue(), 1, "the brush's wear");
        h.assertTrue(DeskDressing.history().contains(head.getBlockPos().toShortString() + "|dusted"), "no Dusted line");
        useOn(h, p, head, brush);
        h.assertValueEqual(Refusals.lastDelivered(p), "dressing.dusted_today", "a second dusting the same day");
        h.assertValueEqual(brush.getDamageValue(), 1, "the refused brush wore");
        dawn(h, head);
        h.assertTrue(last(head).has(Row.DUSTED), "no dusting at dawn");
        // had: a second dawn without a new dusting gives none
        dawn(h, head);
        h.assertFalse(last(head).has(Row.DUSTED), "the dusting counted twice");
        // a trophy is dusted and nothing else
        JarredHeadBlockEntity trophy = plinth(h, B, EntityType.PIG);
        useOn(h, p, trophy, brush);
        h.assertTrue(DeskDressing.history().contains(trophy.getBlockPos().toShortString() + "|dusted_trophy"), "no trophy line");
        h.assertFalse(trophy.dressing().getBoolean("Dusted"), "a trophy was dusted for morale");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void theBrushOnBodies(GameTestHelper h) {
        ServerPlayer p = player(h);
        // a host, through the host's own interaction path
        Mob cow = h.spawn(EntityType.COW, A);
        cow.setNoAi(true);
        Hosts.data(cow).host = true;
        ItemStack brush = new ItemStack(Items.BRUSH);
        p.setItemInHand(InteractionHand.MAIN_HAND, brush);
        p.interactOn(cow, InteractionHand.MAIN_HAND);
        h.assertTrue(DeskDressing.history().contains(cow.getUUID() + "|groomed"), "the host was not groomed: " + Refusals.lastDelivered(p));
        h.assertValueEqual(brush.getDamageValue(), 1, "the brush's wear on a host");
        // a machine (a Utility Shell)
        ShellEntity shell = h.spawn(ModRegistry.LUNK.get(), A.east(4));
        h.assertValueEqual(DeskDressing.brushBody(p, brush, shell, InteractionHand.MAIN_HAND), InteractionResult.SUCCESS, "the shell");
        h.assertTrue(DeskDressing.history().contains(shell.getUUID() + "|machine"), "the shell was not cared for");
        // your own headless body, through the interaction
        HeadlessBody body = new HeadlessBody(ModRegistry.HEADLESS_BODY.get(), h.getLevel());
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(A.south(4)));
        body.moveTo(at.x, at.y, at.z, 0, 0);
        body.setOwner(p.getUUID(), p.getGameProfile().getName());
        h.getLevel().addFreshEntity(body);
        p.setItemInHand(InteractionHand.MAIN_HAND, brush);
        p.interactOn(body, InteractionHand.MAIN_HAND);
        h.assertTrue(DeskDressing.history().contains(body.getUUID() + "|tidied"), "the body was not tidied: " + Refusals.lastDelivered(p));
        h.assertValueEqual(brush.getDamageValue(), 3, "the brush's wear after three bodies");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void aLanyardedArmadilloStillGivesItsScute(GameTestHelper h) {
        ServerPlayer p = player(h);
        TimeClockBlockEntity c = clock(h, p, A);
        Mob armadillo = worker(h, p, c, EntityType.ARMADILLO, A.east(3), Grades.INTERN);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
        p.interactOn(armadillo, InteractionHand.MAIN_HAND);
        var scutes = h.getLevel().getEntitiesOfClass(ItemEntity.class, armadillo.getBoundingBox().inflate(3), e -> e.getItem().is(Items.ARMADILLO_SCUTE));
        h.assertFalse(scutes.isEmpty(), "no scute from the lanyarded armadillo");
        done(h, p);
    }

    // --- the buttonhole -------------------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void theButtonholeIsForYourOwnTeamLeadOnceADay(GameTestHelper h) {
        ServerPlayer p = player(h), stranger = SawTableGameTests.player(h, new BlockPos(20, 6, 16));
        TimeClockBlockEntity c = clock(h, p, A);
        Mob lead = worker(h, p, c, EntityType.COW, A.east(2), Grades.TEAM_LEAD);
        Mob intern = worker(h, p, c, EntityType.PIG, A.west(2), Grades.INTERN);
        // someone else's Team Lead: not this player's business (nothing happens here)
        h.assertTrue(DeskDressing.buttonhole(stranger, new ItemStack(Items.POPPY), lead) == null, "a stranger's buttonhole");
        // below Team Lead: refused
        h.assertValueEqual(DeskDressing.buttonhole(p, new ItemStack(Items.POPPY), intern), InteractionResult.CONSUME, "an intern's buttonhole");
        h.assertValueEqual(Refusals.lastDelivered(p), "dressing.not_a_lead", "the intern's refusal");
        // its own Team Lead, through the real interaction: worn, and drawn on the badge
        ItemStack flowers = new ItemStack(Items.CORNFLOWER, 2);
        p.setItemInHand(InteractionHand.MAIN_HAND, flowers);
        p.interactOn(lead, InteractionHand.MAIN_HAND);
        h.assertValueEqual(flowers.getCount(), 1, "the flower was not used");
        h.assertValueEqual(bits(lead), 1 + DeskDressing.FLOWERS.indexOf(ResourceLocation.withDefaultNamespace("cornflower")), "the flower in the look");
        p.interactOn(lead, InteractionHand.MAIN_HAND);
        h.assertValueEqual(Refusals.lastDelivered(p), "dressing.flower_today", "a second flower the same day");
        h.assertValueEqual(flowers.getCount(), 1, "the refused flower was used");
        int moved = dawn(h, c, lead);
        h.assertTrue(last(lead).has(Row.BUTTONHOLE), "no buttonhole at dawn");
        h.assertValueEqual(bits(lead), 0, "the flower is still worn after the dawn");
        h.assertTrue(moved >= 5, "morale moved by " + moved);
        done(h, p, stranger);
    }

    @GameTest(template = "platform", timeoutTicks = Promotion.LENGTH + 60, batch = "dressing_confetti")
    public static void theFlowerGoesUpWithTheConfetti(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "dress", new BlockPos(7, 2, 5));
        Mob cow = MomentsGameTests.staff(h, p, EntityType.COW, new BlockPos(7, 2, 7), Grades.TEAM_LEAD);
        h.assertValueEqual(DeskDressing.buttonhole(p, new ItemStack(Items.TORCHFLOWER), cow), InteractionResult.SUCCESS, "the buttonhole");
        h.assertTrue(bits(cow) != 0, "no flower worn");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.SURGICAL_SAW.get()));
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
        h.assertValueEqual(SurgicalSawItem.saw(p, p.getMainHandItem(), cow, InteractionHand.MAIN_HAND), InteractionResult.CONSUME,
                "the saw did not start the ceremony: " + Refusals.lastDelivered(p));
        h.runAfterDelay(Promotion.CONFETTI + 2, () -> {
            boolean up = Promotion.HISTORY.stream().anyMatch(l -> l.contains(cow.getUUID().toString()) && l.endsWith(" buttonhole"));
            h.assertTrue(up, "the flower did not go up with the confetti");
            h.assertFalse(cow.getPersistentData().contains(DeskDressing.BUTTONHOLE), "the flower is still on the lanyard");
            h.getLevel().getServer().getPlayerList().remove(p);
            h.succeed();
        });
    }

    // --- the rows by id (the supplier's) --------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void theSuppliersRowsAreThereOnlyWithTheirBlocks(GameTestHelper h) {
        Object[][] rows = {{DeskDressing.FIREFLIES, "firefly_bush"}, {DeskDressing.WATCHING, "potted_open_eyeblossom"},
                {DeskDressing.BEFITTING, "polished_cinnabar"}, {DeskDressing.SMELLS, "sulfur"}};
        for (Object[] r : rows) {
            @SuppressWarnings("unchecked")
            var tag = (net.minecraft.tags.TagKey<Block>) r[0];
            boolean registered = supplied((String) r[1]) != null;
            h.assertValueEqual(DeskDressing.present(tag), registered, tag.location() + " against minecraft:" + r[1] + " being registered");
        }
        // the vanilla rows are always there
        h.assertTrue(DeskDressing.present(DeskDressing.ANCIENT) && DeskDressing.present(DeskDressing.DEAD), "the vanilla rows are empty");
        // without the supplier nothing of it is ever read, and nothing is faster
        if (supplied("potted_open_eyeblossom") == null) {
            ServerPlayer p = player(h);
            JarredHeadBlockEntity head = hired(h, p, A, EntityType.COW);
            DeskDressing.watch(h.getLevel(), head.getBlockPos(), head);
            h.assertTrue(DeskDressing.speed(head) == 1f, "a head is faster without eyeblossoms");
            h.assertFalse(head.dressing().contains("Watched"), "a head was watched without eyeblossoms");
            done(h, p);
            return;
        }
        h.succeed();
    }

    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void fireflyBushesCheerTheNightShift(GameTestHelper h) {
        Block bush = supplied("firefly_bush");
        ServerPlayer p = player(h);
        TimeClockBlockEntity c = clock(h, p, A);
        if (bush == null) {
            h.assertFalse(DeskDressing.fireflies(h.getLevel(), c.getBlockPos()), "fireflies without the supplier");
            done(h, p);
            return;
        }
        // its own sampling stays off the Night shift while the light settles (the test samples it itself)
        c.timeOverride = 6000;
        Mob night = worker(h, p, c, EntityType.COW, A.east(2), Grades.INTERN), day = worker(h, p, c, EntityType.PIG, A.west(2), Grades.INTERN);
        Workforce.data(night).shift = WorkerData.Shift.NIGHT;
        Workforce.data(day).shift = WorkerData.Shift.DAY;
        // a bush in the dark (in the ground, dirt all round: it shows its fireflies), within 8; the light settles first
        BlockPos dark = A.north(3).below(3);
        h.setBlock(dark, bush);
        h.runAfterDelay(20, () -> {
            h.assertTrue(h.getLevel().getMaxLocalRawBrightness(h.absolutePos(dark)) <= DeskDressing.FIREFLY_BRIGHTNESS, "setup: the bush is not dark");
            // seen off the Night shift: nothing
            DeskDressing.sample(c, h.getLevel(), false);
            h.assertFalse(c.getPersistentData().getBoolean(DeskDressing.CLOCK_FIREFLIES), "fireflies counted off the Night shift");
            DeskDressing.sample(c, h.getLevel(), true);
            h.assertTrue(c.getPersistentData().getBoolean(DeskDressing.CLOCK_FIREFLIES), "the Night shift's fireflies were not seen");
            dawn(h, c, night);
            dawn(h, c, day);
            h.assertValueEqual(last(night).rows(), Set.of(Row.FIREFLIES), "the Night shift's rows");
            h.assertValueEqual(last(day).rows(), Set.of(), "the Day shift's rows");
            DeskDressing.afterClockDawn(c);
            h.assertFalse(c.getPersistentData().contains(DeskDressing.CLOCK_FIREFLIES), "the night's fireflies were kept past the dawn");
            // the rule is brightness, not night: a bush under the open sky counts exactly when it is 13 or darker there
            h.setBlock(dark, Blocks.DIRT);
            BlockPos open = A.south(3);
            h.setBlock(open, bush);
            boolean showing = h.getLevel().getMaxLocalRawBrightness(h.absolutePos(open)) <= DeskDressing.FIREFLY_BRIGHTNESS;
            h.assertValueEqual(DeskDressing.fireflies(h.getLevel(), c.getBlockPos()), showing, "an open-sky bush's fireflies");
            done(h, p);
        });
    }

    @GameTest(template = "platform32")
    public static void anOpenEyeblossomWatchesAHead(GameTestHelper h) {
        Block eyeblossom = supplied("potted_open_eyeblossom"), closed = supplied("potted_closed_eyeblossom");
        if (eyeblossom == null) {
            h.assertFalse(DeskDressing.present(DeskDressing.WATCHING), "watching without the supplier");
            h.succeed();
            return;
        }
        ServerPlayer p = TestPlayers.at(h, "watched", new BlockPos(16, 6, 16));
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.PIGLIN), far = hired(h, p, B, EntityType.PIGLIN);
        float before = DeskJobs.rate(head);
        // three away is past a plinth's 2: not watched
        h.setBlock(A.east(3), eyeblossom);
        DeskDressing.watch(h.getLevel(), head.getBlockPos(), head);
        h.assertTrue(DeskDressing.speed(head) == 1f, "watched from three away");
        h.setBlock(A.east(3), Blocks.AIR);
        h.setBlock(A.east(2), eyeblossom);
        DeskDressing.watch(h.getLevel(), head.getBlockPos(), head);
        h.assertTrue(Math.abs(DeskJobs.rate(head) - before * DeskDressing.WATCHED_SPEED) < 1e-4, "the timed desk work is not a fifth faster: " + DeskJobs.rate(head));
        // closed by day it is a plant, not a watcher
        if (closed != null) h.setBlock(A.east(2), closed);
        int moved = dawn(h, head), plain = dawn(h, far);
        Dawn d = last(head);
        h.assertTrue(d.has(Row.WATCHED), "not watched at dawn: " + d.rows());
        h.assertValueEqual(moved - plain, d.total(), "the dawn against the plain head");
        h.assertTrue(Memos.told(p, Memos.Memo.EYEBLOSSOM) > 0, "no memo");
        // had: the next dawn, with nobody watching overnight, is not watched
        if (closed != null) h.assertTrue(d.has(Row.PLANT), "a closed eyeblossom is not a plant: " + d.rows());
        dawn(h, head);
        h.assertFalse(last(head).has(Row.WATCHED), "watched twice for one night");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void cinnabarBefitsTheBoardAndTeamLeads(GameTestHelper h) {
        Block cinnabar = supplied("chiseled_cinnabar");
        if (cinnabar == null) {
            h.assertFalse(DeskDressing.present(DeskDressing.BEFITTING), "cinnabar without the supplier");
            h.succeed();
            return;
        }
        ServerPlayer p = player(h);
        JarredHeadBlockEntity board = hired(h, p, A, EntityType.COW), plain = hired(h, p, A.south(6), EntityType.PIG);
        board.staff().note("promoted", 0, "");
        h.setBlock(A.south(3), cinnabar);
        dawn(h, board);
        dawn(h, plain);
        h.assertValueEqual(last(board).rows(), Set.of(Row.BEFITTING), "the Board head's rows");
        h.assertValueEqual(last(board).line(), "befitting", "the Board head's line");
        h.assertValueEqual(last(plain).rows(), Set.of(), "a plain head by the cinnabar");
        TimeClockBlockEntity c = clock(h, p, B);
        h.setBlock(B.north(2), cinnabar);
        Mob lead = worker(h, p, c, EntityType.COW, B.west(2), Grades.TEAM_LEAD), associate = worker(h, p, c, EntityType.PIG, B.east(2), Grades.ASSOCIATE);
        dawn(h, c, lead);
        dawn(h, c, associate);
        h.assertValueEqual(last(lead).rows(), Set.of(Row.BEFITTING), "the Team Lead's rows");
        h.assertValueEqual(last(associate).rows(), Set.of(), "an Associate's rows");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void sulfurSmellsOfEggsAndOfHome(GameTestHelper h) {
        Block sulfur = supplied("potent_sulfur");
        if (sulfur == null) {
            h.assertFalse(DeskDressing.present(DeskDressing.SMELLS), "sulfur without the supplier");
            h.succeed();
            return;
        }
        ServerPlayer p = player(h);
        JarredHeadBlockEntity cow = hired(h, p, A, EntityType.COW);
        h.setBlock(A.east(4), sulfur);
        dawn(h, cow);
        h.assertValueEqual(last(cow).rows(), Set.of(Row.SMELLS), "the cow's rows");
        h.assertValueEqual(last(cow).total(), -2, "the cow's dressing");
        var cube = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.withDefaultNamespace("sulfur_cube"));
        if (cube.isPresent()) {
            @SuppressWarnings("unchecked")
            EntityType<? extends Mob> type = (EntityType<? extends Mob>) cube.get();
            JarredHeadBlockEntity home = hired(h, p, B, type);
            h.setBlock(B.west(3), sulfur);
            dawn(h, home);
            h.assertValueEqual(last(home).rows(), Set.of(Row.HOME), "the sulfur cube's rows");
            h.assertValueEqual(last(home).total(), 2, "the sulfur cube's dressing");
        }
        done(h, p);
    }

    // --- old worlds -----------------------------------------------------------------------------------------------------

    /**
     * A head saved by 0.8.1 (no dressing on its desk, no photo in its update) loads with its morale as it was, and with
     * nothing round it its dawn has no dressing at all: it moves exactly as it did. Its save and what clients are told
     * keep their old keys until something dresses it; a worker's look keeps its old bits.
     */
    @GameTest(template = "platform32")
    public static void anOldWorldsMoraleIsUnchanged(GameTestHelper h) {
        ServerPlayer p = player(h);
        JarredHeadBlockEntity head = hired(h, p, A, EntityType.COW);
        head.staff().morale = 63;
        CompoundTag saved = head.toItem().get(DataComponents.CUSTOM_DATA).copyTag();
        h.assertFalse(saved.getCompound("Desk").contains("Dressing"), "an undressed head's save has a Dressing key");
        h.assertFalse(head.getUpdateTag(h.getLevel().registryAccess()).contains("Photo"), "an undressed head sends a photo");
        JarredHeadBlockEntity again = plinth(h, B, EntityType.COW);
        again.load(saved);
        h.assertValueEqual(again.staff().morale, 63, "the morale it loaded with");
        h.assertTrue(again.dressing().isEmpty(), "dressing loaded from an old head");
        dawn(h, again);
        h.assertValueEqual(last(again).rows(), Set.of(), "an old head's dressing");
        h.assertValueEqual(last(again).total(), 0, "an old head's dressing's total");
        TimeClockBlockEntity c = clock(h, p, A.east(6));
        Mob cow = worker(h, p, c, EntityType.COW, A.east(8), Grades.TEAM_LEAD);
        h.assertValueEqual(bits(cow), 0, "an old worker's flower bits");
        dawn(h, c, cow);
        h.assertValueEqual(last(cow).total(), 0, "an old worker's dressing");
        h.assertFalse(c.getPersistentData().contains(DeskDressing.CLOCK_WATCHED) || c.getPersistentData().contains(DeskDressing.CLOCK_FIREFLIES),
                "an undressed clock saves dressing");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void theCapIsTheRule(GameTestHelper h) {
        // the rule alone: bonuses capped at 5, penalties never
        Dawn all = new Dawn(EnumSet.allOf(Row.class));
        h.assertValueEqual(all.bonus(), 5, "every bonus at once");
        h.assertValueEqual(all.penalty(), -3 - 2 - 3 - 2, "every penalty at once");
        h.assertValueEqual(all.total(), 5 - 10, "everything at once");
        h.assertValueEqual(new Dawn(EnumSet.of(Row.PHOTO)).total(), 3, "a photo alone");
        h.assertValueEqual(new Dawn(EnumSet.of(Row.BUTTONHOLE)).total(), 5, "a buttonhole alone is the cap");
        h.assertValueEqual(new Dawn(EnumSet.of(Row.BUTTONHOLE, Row.DUSTED)).total(), 5, "a buttonhole and a dusting");
        h.assertValueEqual(new Dawn(EnumSet.of(Row.BUTTONHOLE, Row.WATCHED)).total(), 2, "a buttonhole and an eyeblossom");
        h.assertValueEqual(Dawn.NONE.total(), 0, "nothing");
        h.succeed();
    }
}
