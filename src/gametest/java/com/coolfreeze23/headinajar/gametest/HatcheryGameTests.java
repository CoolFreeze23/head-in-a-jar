package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.block.PrintCatalogue;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.heritage.Excavation;
import com.coolfreeze23.headinajar.heritage.Hatchery;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffRegister;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * 0.8.2, Hatched on Site and Staff No. 0000 (2.11): the excavated egg's mark (from a warm ocean ruin, kept through
 * placing and breaking), the snifflet filed on Work Experience on a site, the Lanyard's refusal, an Associate within a
 * day of growing up, No. 0000 once per world and never again, Seniority, the Printer's line, and old files and numbers
 * unchanged. None of it needs the supplier.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class HatcheryGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 22), EGG = new BlockPos(16, 6, 18), EGG2 = new BlockPos(13, 6, 18),
            EGG3 = new BlockPos(19, 6, 18);

    // --- set-up -------------------------------------------------------------------------------------------------------

    private static ServerPlayer boss(GameTestHelper h) {
        return TestPlayers.at(h, "Keeper", new BlockPos(1, 6, 1));
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner) {
        h.setBlock(CLOCK, WorkRegistry.TIME_CLOCK.get());
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(CLOCK);
        c.setOwner(owner);
        return c;
    }

    private static ItemStack excavatedEgg() {
        ItemStack egg = new ItemStack(Items.SNIFFER_EGG);
        Hatchery.mark(egg);
        return egg;
    }

    /** A player places an egg from their hand on the floor at {@code at}, the way a click does. */
    private static void place(GameTestHelper h, ServerPlayer p, BlockPos at, ItemStack egg) {
        p.setItemInHand(InteractionHand.MAIN_HAND, egg);
        BlockPos floor = h.absolutePos(at.below());
        egg.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false)));
        h.assertBlockPresent(Blocks.SNIFFER_EGG, at);
    }

    /** The egg at {@code at} hatches now (vanilla's last tick), and the snifflet it gave. */
    private static Sniffer hatch(GameTestHelper h, BlockPos at) {
        BlockPos abs = h.absolutePos(at);
        h.getLevel().setBlock(abs, Blocks.SNIFFER_EGG.defaultBlockState().setValue(SnifferEggBlock.HATCH, 2), 2);
        h.getLevel().getBlockState(abs).tick(h.getLevel(), abs, h.getLevel().random);
        List<Sniffer> young = h.getLevel().getEntitiesOfClass(Sniffer.class, new AABB(abs).inflate(0.6), Sniffer::isBaby);
        h.assertTrue(young.size() == 1, "the egg gave " + young.size() + " snifflets");
        h.assertBlockNotPresent(Blocks.SNIFFER_EGG, at);
        return young.get(0);
    }

    private static boolean noted(StaffFile f, String key) {
        return f.history.stream().anyMatch(e -> e.k().equals(key));
    }

    /** A seed for which the warm ocean ruin's table gives a sniffer egg, as the brush rolls it. */
    private static long eggSeed(GameTestHelper h, BlockPos abs, Player p) {
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("archaeology/ocean_ruin_warm"));
        LootTable table = h.getLevel().getServer().reloadableRegistries().getLootTable(key);
        for (long seed = 1; seed < 5000; seed++) {
            LootParams params = new LootParams.Builder(h.getLevel()).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(abs))
                    .withLuck(p.getLuck()).withParameter(LootContextParams.THIS_ENTITY, p).create(LootContextParamSets.CHEST);
            if (table.getRandomItems(params, seed).stream().anyMatch(s -> s.is(Items.SNIFFER_EGG))) return seed;
        }
        throw new net.minecraft.gametest.framework.GameTestAssertException("no seed gives a sniffer egg");
    }

    // --- the egg ----------------------------------------------------------------------------------------------------

    @GameTest(template = "platform")
    public static void anEggBrushedOutOfAWarmOceanRuinIsExcavated(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), abs = h.absolutePos(at);
        Player p = h.makeMockPlayer(GameType.SURVIVAL);
        BrushableBlockEntity be = Digs.sand(h, at, "ocean_ruin_warm");
        be.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("archaeology/ocean_ruin_warm")), eggSeed(h, abs, p));
        h.assertTrue(Digs.brushOut(h, at, p), "brushing did not complete");
        List<ItemEntity> eggs = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(1.5), i -> i.getItem().is(Items.SNIFFER_EGG));
        h.assertTrue(eggs.size() == 1, eggs.size() + " eggs dropped");
        ItemStack egg = eggs.get(0).getItem();
        h.assertTrue(Hatchery.excavated(egg), "the egg is not marked");
        var lore = egg.get(DataComponents.LORE);
        h.assertTrue(lore != null && lore.lines().size() == 1, "the egg's lore: " + lore);
        // the same egg from a cold ruin, or anything else from a warm one, is not marked
        ItemStack cold = new ItemStack(Items.SNIFFER_EGG), coal = new ItemStack(Items.COAL);
        Excavation.completed(new Excavation.Find(h.getLevel(), abs, p, ResourceLocation.withDefaultNamespace("archaeology/ocean_ruin_cold"), cold, Direction.UP));
        Excavation.completed(new Excavation.Find(h.getLevel(), abs, p, ResourceLocation.withDefaultNamespace("archaeology/ocean_ruin_warm"), coal, Direction.UP));
        h.assertFalse(Hatchery.excavated(cold), "a cold ruin's egg was marked");
        h.assertTrue(coal.getComponentsPatch().isEmpty(), "coal was marked");
        // marking twice adds nothing
        Hatchery.mark(egg);
        h.assertTrue(egg.get(DataComponents.LORE).lines().size() == 1, "marked twice");
        h.succeed();
    }

    @GameTest(template = "platform32")
    public static void theMarkIsKeptThroughPlacingAndBreaking(GameTestHelper h) {
        ServerPlayer p = boss(h);
        place(h, p, EGG, excavatedEgg());
        Hatchery.Mark m = Hatchery.markAt(h.getLevel(), h.absolutePos(EGG));
        h.assertTrue(m != null && m.excavated() && m.placer().equals(p.getUUID()), "the placed egg's mark: " + m);
        p.gameMode.destroyBlock(h.absolutePos(EGG));
        h.assertTrue(Hatchery.markAt(h.getLevel(), h.absolutePos(EGG)) == null, "the mark outlived the egg");
        List<ItemEntity> eggs = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(EGG)).inflate(1.5), i -> i.getItem().is(Items.SNIFFER_EGG));
        h.assertTrue(eggs.size() == 1 && Hatchery.excavated(eggs.get(0).getItem()), "the broken egg came back unmarked");
        // placed again, it is still excavated
        ItemStack again = eggs.get(0).getItem().copy();
        eggs.get(0).discard();
        place(h, p, EGG, again);
        h.assertTrue(Hatchery.markAt(h.getLevel(), h.absolutePos(EGG)).excavated(), "placed again, the mark was lost");
        // a bred egg off any site of the placer's leaves no mark
        place(h, p, EGG2, new ItemStack(Items.SNIFFER_EGG));
        h.assertTrue(Hatchery.markAt(h.getLevel(), h.absolutePos(EGG2)) == null, "a bred egg off site was marked");
        done(h, p);
    }

    // --- the snifflet -----------------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void aSniffletHatchedOnSiteIsFiledOnWorkExperience(GameTestHelper h) {
        ServerPlayer p = boss(h);
        clock(h, p);
        place(h, p, EGG, new ItemStack(Items.SNIFFER_EGG));
        Hatchery.Mark m = Hatchery.markAt(h.getLevel(), h.absolutePos(EGG));
        h.assertTrue(m != null && !m.excavated(), "an egg on site has no mark: " + m);
        Sniffer baby = hatch(h, EGG);
        StaffFile f = Staff.of(baby);
        h.assertTrue(f != null, "the snifflet has no file");
        h.assertTrue(f.workExperience(), "not on Work Experience");
        h.assertTrue(!f.zero() && f.number > 0, "a bred egg's snifflet got No. " + f.number);
        h.assertTrue(p.getUUID().equals(f.employer), "its employer is not the placer");
        h.assertTrue(noted(f, "hatched") && !noted(f, "before_records"), "its history: " + f.history);
        h.assertFalse(f.staff(), "it is on the payroll");
        h.assertTrue(Hatchery.markAt(h.getLevel(), h.absolutePos(EGG)) == null, "the mark outlived the hatch");
        // the Lanyard still refuses a baby
        h.assertFalse(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), baby), "a snifflet was hired");
        h.assertValueEqual(Refusals.lastDelivered(p), "lanyard.baby", "the refusal");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void offSiteASniffletHatchesAsVanillaSays(GameTestHelper h) {
        ServerPlayer p = boss(h);
        // an excavated egg with no site of the placer's: marked, but the snifflet is nobody's
        place(h, p, EGG, excavatedEgg());
        Sniffer baby = hatch(h, EGG);
        h.assertTrue(Staff.of(baby) == null, "an off-site snifflet was filed");
        // an egg nobody marked (placed before 0.8.2, or by no one)
        h.setBlock(EGG2, Blocks.SNIFFER_EGG);
        Sniffer other = hatch(h, EGG2);
        h.assertTrue(Staff.of(other) == null, "an unmarked egg's snifflet was filed");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void grownAndHiredWithinADayItJoinsAsAnAssociate(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        place(h, p, EGG, new ItemStack(Items.SNIFFER_EGG));
        place(h, p, EGG3, new ItemStack(Items.SNIFFER_EGG));
        Sniffer soon = hatch(h, EGG), late = hatch(h, EGG3);
        // both grow up; the second a day and more ago
        soon.setAge(0);
        late.setAge(0);
        Hatchery.grewUp(h.getLevel(), soon);
        Hatchery.grewUp(h.getLevel(), late);
        Staff.of(late).career.grown = h.getLevel().getGameTime() - Hatchery.GRACE - 1;
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), soon), "not hired: " + Refusals.lastDelivered(p));
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), late), "not hired: " + Refusals.lastDelivered(p));
        StaffFile a = Staff.of(soon), b = Staff.of(late);
        h.assertValueEqual(Grades.of(a), Grades.ASSOCIATE, "hired within a day");
        h.assertTrue(noted(a, "graduated") && noted(a, "hatched") && noted(a, "hired"), "its history: " + a.history);
        h.assertFalse(Grades.due(a), "an Associate with a review due");
        h.assertFalse(a.workExperience(), "still on Work Experience once hired");
        h.assertValueEqual(Grades.of(b), Grades.INTERN, "hired more than a day after growing up");
        h.assertFalse(noted(b, "graduated"), "it graduated late");
        done(h, p);
    }

    @GameTest(template = "platform32", batch = "hatchery_zero_alone")
    public static void staffNoZeroIsEnteredOnceAndNeverAgain(GameTestHelper h) {
        StaffRegister register = StaffRegister.get(h.getLevel().getServer());
        h.assertFalse(register.zeroTaken(), "No. 0000 was entered before this test (another test hatched an excavated egg on a site)");
        ServerPlayer p = boss(h);
        clock(h, p);
        int next = register.peek();
        place(h, p, EGG, excavatedEgg());
        Sniffer zero = hatch(h, EGG);
        StaffFile f = Staff.of(zero);
        h.assertTrue(f != null && f.zero() && f.number == StaffFile.ZERO, "the first excavated snifflet: " + (f == null ? null : f.number));
        h.assertValueEqual(Staff.number(f.number), "0000", "how it is printed");
        h.assertValueEqual(register.peek(), next, "HR's counter moved for No. 0000");
        h.assertTrue(f.history.get(0).k().equals("before_records") && noted(f, "hatched"), "its history: " + f.history);
        h.assertTrue(f.workExperience(), "No. 0000 is not on Work Experience");
        h.assertTrue(Memos.told(p, Memos.Memo.STAFF_ZERO) == 1, "no memo");
        h.assertTrue(SawTableGameTests.earned(h, p, "before_records_began"), "no Before Records Began");
        h.assertTrue(register.zeroTaken(), "the register does not know");
        // the second excavated egg: an ordinary number
        place(h, p, EGG2, excavatedEgg());
        StaffFile second = Staff.of(hatch(h, EGG2));
        h.assertTrue(second != null && !second.zero() && second.number == next, "the second: " + (second == null ? null : second.number));
        // No. 0000 dies: the number is not given again
        zero.kill();
        place(h, p, EGG3, excavatedEgg());
        StaffFile third = Staff.of(hatch(h, EGG3));
        h.assertTrue(third != null && !third.zero(), "No. 0000 was reused after its death");
        // saved and loaded, the register still knows; a register saved before 0.8.2 never had it
        StaffRegister loaded = StaffRegister.load(register.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.zeroTaken() && loaded.peek() == register.peek(), "the register did not keep No. 0000");
        CompoundTag old = new CompoundTag();
        old.putInt("next", 40);
        StaffRegister before = StaffRegister.load(old, h.getLevel().registryAccess());
        h.assertTrue(!before.zeroTaken() && before.peek() == 40, "an old register read differently");
        // the file keeps it too
        StaffFile back = StaffFile.load(f.save());
        h.assertTrue(back != null && back.zero() && back.career.hatched == f.career.hatched, "the file did not keep No. 0000");
        done(h, p);
    }

    // --- No. 0000 elsewhere -----------------------------------------------------------------------------------------

    private static ItemStack head(GameTestHelper h, EntityType<? extends Mob> type, int number) {
        ItemStack s = JarredHeadItem.of(type.create(h.getLevel()));
        if (number != 0) {
            StaffFile f = Staff.create(h.getLevel().getServer(), h.getLevel(), type);
            f.number = number;
            Staff.write(s, f);
        }
        return s;
    }

    @GameTest(template = "platform32")
    public static void atTheBoardNoZeroAlwaysCasts(GameTestHelper h) {
        BlockPos c = new BlockPos(16, 6, 16);
        h.setBlock(c, ModRegistry.CEREBRAL_ARRAY.get());
        CerebralArrayBlockEntity a = (CerebralArrayBlockEntity) h.getBlockEntity(c);
        for (int i = 0; i < 4; i++) a.items().setStackInSlot(i, head(h, EntityType.COW, 0));
        a.items().setStackInSlot(4, head(h, EntityType.SNIFFER, 1));
        a.items().setStackInSlot(5, head(h, EntityType.SNIFFER, StaffFile.ZERO));
        h.assertValueEqual(a.oldest(), 5, "No. 0000 against No. 0001");
        a.items().setStackInSlot(4, head(h, EntityType.SNIFFER, StaffFile.ZERO));
        a.items().setStackInSlot(5, head(h, EntityType.SNIFFER, 1));
        h.assertValueEqual(a.oldest(), 4, "No. 0000 against No. 0001, the other way round");
        a.items().setStackInSlot(5, head(h, EntityType.SNIFFER, 0));
        h.assertValueEqual(a.oldest(), 4, "No. 0000 against a head with no file");
        // a tie: it casts
        a.items().setStackInSlot(5, head(h, EntityType.COW, 0));
        a.callVote(h.getLevel(), 3, 0, true);
        h.assertValueEqual(a.casting(), 1, "No. 0000's casting vote");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void thePrinterDoesNotPrintAntiques(GameTestHelper h) {
        PrintCatalogue.Verdict v = PrintCatalogue.model(GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), EntityType.SNIFFER, 80), true);
        h.assertValueEqual(v.reason(), PrintCatalogue.ANTIQUE, "the sniffer's refusal");
        // synced as "too wide", what an older screen says of a sniffer
        h.assertValueEqual(PrintCatalogue.reasonCode(PrintCatalogue.ANTIQUE), PrintCatalogue.reasonCode("printer.too_wide"), "its number on the screen");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void oldFilesAndNumbersAreUnchanged(GameTestHelper h) {
        h.assertValueEqual(Staff.number(1), "0001", "No. 1");
        h.assertValueEqual(Staff.number(412), "0412", "No. 412");
        h.assertValueEqual(Staff.number(12345), "12345", "No. 12345");
        // a file saved by 0.8.1, with a career: read and saved again with nothing new in it
        StaffFile f = new StaffFile();
        f.number = 412;
        f.species = "minecraft:sniffer";
        f.morale = 64;
        f.career.grade = Grades.SENIOR;
        f.career.link = 77;
        CompoundTag saved = f.save();
        h.assertFalse(saved.getCompound("career").contains("hatched") || saved.getCompound("career").contains("grown"), "an old career gained fields: " + saved);
        StaffFile back = StaffFile.load(saved);
        h.assertTrue(back != null && back.number == 412 && back.career.hatched == -1 && back.career.grown == -1 && !back.zero()
                && !back.workExperience() && Grades.of(back) == Grades.SENIOR, "the old file read differently");
        h.assertTrue(back.save().equals(saved), "the old file saved differently");
        // a file with no career saves none
        StaffFile plain = new StaffFile();
        plain.number = 3;
        h.assertFalse(plain.save().contains("career"), "a blank career was saved");
        // seniority by number, No. 0000 first
        StaffFile zero = new StaffFile();
        zero.number = StaffFile.ZERO;
        h.assertTrue(zero.seniority() < plain.seniority() && plain.seniority() < back.seniority(), "seniority order");
        h.succeed();
    }
}
