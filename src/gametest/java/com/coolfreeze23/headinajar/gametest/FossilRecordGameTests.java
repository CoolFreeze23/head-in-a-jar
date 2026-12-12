package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.LabMachines;
import com.coolfreeze23.headinajar.block.PrintCatalogue;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.entity.MirrorImage;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.genetics.Directory;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.GeneArchive;
import com.coolfreeze23.headinajar.genetics.GeneEffects;
import com.coolfreeze23.headinajar.genetics.GeneNumbers;
import com.coolfreeze23.headinajar.genetics.Genetics;
import com.coolfreeze23.headinajar.genetics.MirrorImages;
import com.coolfreeze23.headinajar.genetics.Serum;
import com.coolfreeze23.headinajar.heritage.Excavation;
import com.coolfreeze23.headinajar.heritage.FossilRecord;
import com.coolfreeze23.headinajar.heritage.Odds;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.mecha.MechaLogic;
import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 0.8.2, the Fossil Record (2.8): one completed brushing in 15 at one of the six archaeology sites gives a Fossilised
 * Sample beside the find (never at a block with no site); the site's table of creatures, and the zombie horse only
 * where the supplier's Mounts of Mayhem id is not registered; the Centrifuge's 12 s, 3,000 FE spin; reading a fossil
 * fraction files a [REDACTED] cell by hand and earns Off the Books; the Printer and the syringe refuse; Big Boned and
 * Mirror Image on a host and a mecha; and nothing an older world had changes by a number.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class FossilRecordGameTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.spawnInvulnerableTime = 0;
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(at));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        return player;
    }

    private static List<ItemEntity> dropped(GameTestHelper h, BlockPos at) {
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at).above()).inflate(0.5));
    }

    /** A random source whose int rolls are always the second choice (never a rare one), and so whose quality is 31. */
    private static RandomSource second() {
        return new LegacyRandomSource(1) {
            @Override
            public int nextInt(int bound) {
                return bound > 1 ? 1 : 0;
            }
        };
    }

    private static ItemStack fossilFraction(EntityType<?> type, int quality, String site) {
        ItemStack f = GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), type, quality);
        CustomData.update(DataComponents.CUSTOM_DATA, f, t -> t.putString(FossilRecord.FOSSIL, site));
        return f;
    }

    // --- the find ----------------------------------------------------------------------------------------------------

    /** The rule: one in 15 for a fossil, one in 20 for a rare creature, by the level's random (30,000 seeded rolls). */
    @GameTest(template = "platform")
    public static void aFossilIsOneBrushingInFifteen(GameTestHelper h) {
        h.assertValueEqual(FossilRecord.ODDS, 15, "a fossil's odds");
        h.assertValueEqual(FossilRecord.RARE, 20, "a rare creature's odds");
        RandomSource random = RandomSource.create(82L);
        int hits = 0, rare = 0;
        for (int i = 0; i < 30_000; i++) {
            if (Odds.hits(random, FossilRecord.ODDS)) hits++;
            if (Odds.hits(random, FossilRecord.RARE)) rare++;
        }
        // 2,000 and 1,500 expected; four standard deviations either way
        h.assertTrue(hits > 1820 && hits < 2180, "one in 15 gave " + hits + " in 30,000");
        h.assertTrue(rare > 1350 && rare < 1650, "one in 20 gave " + rare + " in 30,000");
        h.succeed();
    }

    /** A hit at a desert well: a Fossilised Sample beside the find (the find still drops), its site and finder on it, the memo. */
    @GameTest(template = "platform")
    public static void aFossilDropsBesideTheFind(GameTestHelper h) {
        ServerPlayer p = player(h, AT.east(3));
        Digs.sand(h, AT, "desert_well");
        BlockPos abs = h.absolutePos(AT);
        Odds.force(FossilRecord.KIND, abs, true);
        boolean done;
        try {
            done = Digs.brushOut(h, AT, p);
        } finally {
            Odds.clear(FossilRecord.KIND, abs);
        }
        h.assertTrue(done, "brushing did not complete");
        List<ItemEntity> items = dropped(h, AT);
        List<ItemEntity> fossils = items.stream().filter(i -> i.getItem().is(ArchiveRegistry.FOSSILISED_SAMPLE.get())).toList();
        h.assertTrue(fossils.size() == 1, fossils.size() + " fossils beside the find");
        h.assertTrue(items.stream().anyMatch(i -> !i.getItem().is(ArchiveRegistry.FOSSILISED_SAMPLE.get())), "the vanilla find did not drop");
        ItemStack fossil = fossils.get(0).getItem();
        h.assertTrue(FossilRecord.site(fossil) == Excavation.Site.DESERT_WELL, "the fossil's site: " + FossilRecord.site(fossil));
        h.assertValueEqual(FossilRecord.finder(fossil), GeneArchive.key(p), "the fossil's finder");
        h.assertTrue(Memos.told(p, Memos.Memo.FOSSIL) == 1, "no memo for the first fossil");
        SawTableGameTests.done(h, p);
    }

    /** A miss gives only the find; a block with no site (placed by hand, or emptied before 0.8.2) or another table never gives one. */
    @GameTest(template = "platform")
    public static void noFossilOnAMissOrWithoutASite(GameTestHelper h) {
        BlockPos miss = AT, bare = AT.east(2), other = AT.east(4);
        Digs.sand(h, miss, "ocean_ruin_warm");
        // a block holding a find but no table: placed by hand, or a 0.8.1 world's block brushed once before the update
        h.setBlock(bare, Blocks.SUSPICIOUS_SAND);
        ((BrushableBlockEntity) h.getBlockEntity(bare)).loadWithComponents(itemOnly(h), h.getLevel().registryAccess());
        // a table that is not one of the six archaeology tables
        h.setBlock(other, Blocks.SUSPICIOUS_GRAVEL);
        ((BrushableBlockEntity) h.getBlockEntity(other)).setLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.withDefaultNamespace("chests/simple_dungeon")), 1L);
        Odds.force(FossilRecord.KIND, h.absolutePos(miss), false);
        Odds.force(FossilRecord.KIND, h.absolutePos(bare), true);
        Odds.force(FossilRecord.KIND, h.absolutePos(other), true);
        try {
            var p = h.makeMockPlayer(GameType.SURVIVAL);
            for (BlockPos at : List.of(miss, bare, other)) h.assertTrue(Digs.brushOut(h, at, p), "brushing did not complete at " + at);
        } finally {
            for (BlockPos at : List.of(miss, bare, other)) Odds.clear(FossilRecord.KIND, h.absolutePos(at));
        }
        for (BlockPos at : List.of(miss, bare, other)) {
            h.assertFalse(dropped(h, at).stream().anyMatch(i -> i.getItem().is(ArchiveRegistry.FOSSILISED_SAMPLE.get())), "a fossil at " + at);
        }
        h.assertTrue(dropped(h, bare).stream().anyMatch(i -> i.getItem().is(Items.BRICK)), "the hand-placed block's find did not drop");
        h.succeed();
    }

    private static CompoundTag itemOnly(GameTestHelper h) {
        CompoundTag tag = new CompoundTag();
        tag.put("item", new ItemStack(Items.BRICK).save(h.getLevel().registryAccess()));
        return tag;
    }

    // --- the species ---------------------------------------------------------------------------------------------

    /** Each site's table: everything a fossil gives is the site's; the rare ones turn up; the trail ruins' team rule. */
    @GameTest(template = "platform")
    public static void theSitesPickTheirOwnCreatures(GameTestHelper h) {
        RandomSource random = RandomSource.create(1729L);
        boolean mayhem = FossilRecord.mayhemRegistered();
        for (Excavation.Site site : Excavation.Site.values()) {
            if (!FossilRecord.known(site)) continue;
            List<String> may = FossilRecord.possible(site, mayhem);
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < 4000; i++) {
                String id = FossilRecord.species(site, Set.of(), mayhem, random);
                h.assertTrue(may.contains(id), site + " gave " + id);
                seen.add(id);
            }
            for (String rare : FossilRecord.rareOnes(site, mayhem)) h.assertTrue(seen.contains(rare), site + " never gave its rare " + rare);
        }
        h.assertValueEqual(FossilRecord.possible(Excavation.Site.OCEAN_WARM, mayhem), FossilRecord.OCEAN_WARM, "warm ocean ruins");
        h.assertValueEqual(FossilRecord.possible(Excavation.Site.OCEAN_COLD, mayhem), FossilRecord.OCEAN_COLD, "cold ocean ruins");
        h.assertTrue(FossilRecord.possible(Excavation.Site.DESERT_WELL, mayhem).containsAll(List.of("minecraft:husk", "minecraft:camel",
                "minecraft:rabbit", FossilRecord.GIANT)), "the desert's table");
        for (String known : List.of(FossilRecord.ILLUSIONER, FossilRecord.ZOMBIE_HORSE)) {
            RandomSource roll = RandomSource.create(662);
            boolean fresh = false;
            for (int i = 0; i < 1000; i++) {
                String choice = FossilRecord.species(Excavation.Site.TRAIL_RUINS, Set.of(known), false, roll);
                h.assertFalse(known.equals(choice), "a duplicate rare was preferred to the final file");
                if (FossilRecord.rareOnes(Excavation.Site.TRAIL_RUINS, false).contains(choice)) fresh = true;
            }
            h.assertTrue(fresh, "the second rare file could not be found");
        }
        // trail ruins: a land creature the team has not sampled, while one is left
        Set<String> sampled = new HashSet<>(FossilRecord.TRAIL_LAND);
        sampled.remove("minecraft:cow");
        for (int i = 0; i < 20; i++) {
            String id = FossilRecord.species(Excavation.Site.TRAIL_RUINS, sampled, mayhem, second());
            h.assertValueEqual(id, "minecraft:cow", "the one land creature the team has not sampled");
        }
        // every one sampled: any land creature
        String any = FossilRecord.species(Excavation.Site.TRAIL_RUINS, Set.copyOf(FossilRecord.TRAIL_LAND), mayhem, second());
        h.assertTrue(FossilRecord.TRAIL_LAND.contains(any), "with every land creature sampled: " + any);
        h.succeed();
    }

    /** The zombie horse from trail ruins only where Mounts of Mayhem's marker id is not registered: by id, both ways. */
    @GameTest(template = "platform")
    public static void theZombieHorseRuleIsById(GameTestHelper h) {
        boolean marker = BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.withDefaultNamespace("camel_husk"));
        h.assertValueEqual(FossilRecord.mayhemRegistered(), marker, "Mounts of Mayhem is known by minecraft:camel_husk");
        h.assertTrue(FossilRecord.rareOnes(Excavation.Site.TRAIL_RUINS, false).contains(FossilRecord.ZOMBIE_HORSE), "no zombie horse without the supplier's id");
        h.assertFalse(FossilRecord.rareOnes(Excavation.Site.TRAIL_RUINS, true).contains(FossilRecord.ZOMBIE_HORSE), "a zombie horse with the supplier's id");
        h.assertTrue(FossilRecord.rareOnes(Excavation.Site.TRAIL_RUINS, true).contains(FossilRecord.ILLUSIONER), "no illusioner with the supplier's id");
        // this game, whichever it is: the zombie horse turns up from fossils exactly when the marker is absent
        RandomSource random = RandomSource.create(5L);
        boolean horse = false;
        for (int i = 0; i < 6000; i++) horse |= FossilRecord.ZOMBIE_HORSE.equals(FossilRecord.species(Excavation.Site.TRAIL_RUINS, Set.of(),
                FossilRecord.mayhemRegistered(), random));
        h.assertTrue(horse != marker, (marker ? "a zombie horse came from a fossil with the supplier's id registered"
                : "no zombie horse came from 6,000 trail fossils without the supplier's id"));
        h.succeed();
    }

    // --- the spin ------------------------------------------------------------------------------------------------

    /** 12 s and 3,000 FE: a fossil fraction of quality 30 to 50 of a site's creature, the glass back, Carbon Dated for its team. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theCentrifugeSpinsAFossil(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.east(2));
        h.setBlock(FLOOR, ModRegistry.CENTRIFUGE.get());
        var c = (LabMachines.Centrifuge) h.getBlockEntity(FLOOR);
        c.energy().set(10_000);
        ItemStack fossil = FossilRecord.sample(Excavation.Site.DESERT_PYRAMID, p);
        h.assertTrue(c.items().isItemValid(0, fossil), "the Centrifuge does not take a Fossilised Sample");
        c.items().setStackInSlot(0, fossil);
        h.assertValueEqual(c.ticks(), FossilRecord.SPIN_TICKS, "a fossil's spin (ticks)");
        LabMachines.Centrifuge.serverTick(h.getLevel(), c.getBlockPos(), c.getBlockState(), c);
        ItemStack chosen = c.pending().copy();
        h.assertTrue(chosen.is(ModRegistry.DNA_FRACTION.get()), "no creature was chosen as the spin started");
        for (int i = 1; i < FossilRecord.SPIN_TICKS - 1; i++) LabMachines.Centrifuge.serverTick(h.getLevel(), c.getBlockPos(), c.getBlockState(), c);
        h.assertTrue(c.items().getStackInSlot(1).isEmpty(), "it finished before 12 s");
        LabMachines.Centrifuge.serverTick(h.getLevel(), c.getBlockPos(), c.getBlockState(), c);
        ItemStack dna = c.items().getStackInSlot(1);
        h.assertTrue(ItemStack.isSameItemSameComponents(dna, chosen), "the fraction is not the one chosen at the start: " + dna);
        h.assertTrue(FossilRecord.fossil(dna) && FossilRecord.site(dna) == Excavation.Site.DESERT_PYRAMID, "the fraction is not marked a fossil's");
        int q = GeneticsItems.quality(dna);
        h.assertTrue(q >= 30 && q <= 50, "quality " + q);
        h.assertTrue(FossilRecord.possible(Excavation.Site.DESERT_PYRAMID, FossilRecord.mayhemRegistered()).contains(Directory.id(GeneticsItems.species(dna))),
                "a desert fossil gave " + GeneticsItems.species(dna));
        h.assertTrue(c.items().getStackInSlot(2).is(Items.GLASS_BOTTLE) && c.items().getStackInSlot(0).isEmpty(), "no glass back, or the fossil is still in");
        h.assertValueEqual(c.energy().getEnergyStored(), 10_000 - FossilRecord.SPIN_FE, "energy left");
        h.assertTrue(SawTableGameTests.earned(h, p, FossilRecord.CARBON_DATED), "no Carbon Dated for the finder's team");
        SawTableGameTests.done(h, p);
    }

    /** An old world's Centrifuge (no fossil, no pending fraction saved) spins blood exactly as before: 8 s, 19 FE a tick. */
    @GameTest(template = "platform")
    public static void bloodSpinsAsBefore(GameTestHelper h) {
        h.setBlock(FLOOR, ModRegistry.CENTRIFUGE.get());
        var c = (LabMachines.Centrifuge) h.getBlockEntity(FLOOR);
        CompoundTag old = c.saveWithoutMetadata(h.getLevel().registryAccess());
        h.assertFalse(old.contains("Pending"), "an idle Centrifuge saves a pending fraction");
        c.energy().set(10_000);
        c.items().setStackInSlot(0, GeneticsItems.sample(ModRegistry.BLOOD_SAMPLE.get(), EntityType.COW, 64));
        h.assertValueEqual(c.ticks(), LabMachines.Centrifuge.TICKS, "a blood spin (ticks)");
        for (int i = 0; i < LabMachines.Centrifuge.TICKS; i++) LabMachines.Centrifuge.serverTick(h.getLevel(), c.getBlockPos(), c.getBlockState(), c);
        ItemStack dna = c.items().getStackInSlot(1);
        h.assertTrue(GeneticsItems.species(dna) == EntityType.COW && GeneticsItems.quality(dna) == 64 && !FossilRecord.fossil(dna), "the cow's fraction changed: " + dna);
        h.assertValueEqual(c.energy().getEnergyStored(), 10_000 - LabMachines.Centrifuge.TICKS * LabMachines.Centrifuge.FE_PER_TICK, "energy left");
        // the gene ordinals the Splicer syncs: the old ones never move, the fossil genes come last
        h.assertValueEqual(Gene.FETCH.ordinal(), 88, "Fetch's ordinal");
        h.assertValueEqual(Gene.BIG_BONED.ordinal(), 89, "Big Boned's ordinal");
        h.assertValueEqual(Gene.MIRROR_IMAGE.ordinal(), 90, "Mirror Image's ordinal");
        h.succeed();
    }

    /** Trail ruins for a team: the spin chooses a land creature that team has not sampled. */
    @GameTest(template = "platform")
    public static void aTrailFossilFindsTheTeamSomethingNew(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.east(2));
        String key = GeneArchive.key(p);
        var server = h.getLevel().getServer();
        for (String id : FossilRecord.TRAIL_LAND) {
            if (!id.equals("minecraft:wolf")) Directory.file(server, key, BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)), Directory.Stamp.SAMPLED, null);
        }
        ItemStack fraction = FossilRecord.spin(FossilRecord.sample(Excavation.Site.TRAIL_RUINS, p), server, key, second());
        h.assertTrue(fraction != null && GeneticsItems.species(fraction) == EntityType.WOLF, "the team's one unsampled land creature was not chosen: " + fraction);
        h.assertValueEqual(GeneticsItems.quality(fraction), 31, "quality");
        SawTableGameTests.done(h, p);
    }

    // --- reading and refusing ----------------------------------------------------------------------------------------

    /** Read by hand, a giant's fossil fraction files its [REDACTED] cell in the caller's name, earns Off the Books, and brings the memo. */
    @GameTest(template = "platform")
    public static void aGiantFossilIsFiledByHand(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.east(2));
        h.setBlock(FLOOR, ModRegistry.DNA_SEQUENCER.get());
        var s = (LabMachines.Sequencer) h.getBlockEntity(FLOOR);
        s.energy().set(40_000);
        s.items().setStackInSlot(0, fossilFraction(EntityType.GIANT, 40, "desert_well"));
        int seed = s.saveWithoutMetadata(h.getLevel().registryAccess()).getInt("Seed");
        h.assertTrue(s.button(p, LabMachines.Sequencer.CALL + LabMachines.Sequencer.encode(LabMachines.Sequencer.bases(seed))), "the read was refused");
        Directory.Book book = Directory.get(h.getLevel().getServer()).book(GeneArchive.key(p));
        h.assertTrue(book.has(Directory.Stamp.SAMPLED, FossilRecord.GIANT), "the giant was not filed");
        h.assertValueEqual(book.filedBy().get(FossilRecord.GIANT), p.getGameProfile().getName(), "who filed the giant");
        h.assertTrue(SawTableGameTests.earned(h, p, "off_the_books"), "no Off the Books for a [REDACTED] cell");
        h.assertTrue(GeneArchive.get(h.getLevel().getServer()).readout(GeneArchive.key(p), Gene.BIG_BONED) > 0, "Big Boned was not read");
        h.assertTrue(Memos.told(p, Memos.Memo.BIG_BONED) == 1, "no memo for the first giant");
        SawTableGameTests.done(h, p);
    }

    /** The Body Printer will not print a fossil fraction; the same creature's ordinary fraction is not refused for it. */
    @GameTest(template = "platform")
    public static void thePrinterDoesNotPrintTheExtinct(GameTestHelper h) {
        h.assertValueEqual(PrintCatalogue.model(fossilFraction(EntityType.RABBIT, 50, "desert_well"), true).reason(), "printer.fossil", "a fossil fraction's verdict");
        h.assertTrue(!"printer.fossil".equals(PrintCatalogue.model(GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), EntityType.RABBIT, 50), true).reason()),
                "an ordinary fraction was refused as a fossil");
        h.assertValueEqual(PrintCatalogue.REASONS[PrintCatalogue.reasonCode("printer.fossil")], "printer.fossil", "the screen's number for the refusal");
        h.succeed();
    }

    /** A syringe at a Fossilised Sample: in the other hand, or dropped on it in an inventory, it is refused with its line. */
    @GameTest(template = "platform", timeoutTicks = 40)
    public static void aSyringeAtAFossilIsRefused(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        ItemStack syringe = new ItemStack(ModRegistry.SYRINGE.get());
        ItemStack fossil = FossilRecord.sample(Excavation.Site.OCEAN_COLD, p);
        // dropped onto the fossil in an inventory: the click is taken, nothing swaps, and the line comes
        boolean took = fossil.getItem().overrideOtherStackedOnMe(fossil, syringe, p.inventoryMenu.getSlot(9), net.minecraft.world.inventory.ClickAction.PRIMARY,
                p, net.minecraft.world.entity.SlotAccess.NULL);
        h.assertTrue(took, "the syringe dropped on the fossil was not stopped");
        h.assertValueEqual(Refusals.lastDelivered(p), "fossil.syringe", "the syringe dropped on a fossil");
        h.assertFalse(fossil.getItem().overrideOtherStackedOnMe(fossil, new ItemStack(Items.STICK), p.inventoryMenu.getSlot(9),
                net.minecraft.world.inventory.ClickAction.PRIMARY, p, net.minecraft.world.entity.SlotAccess.NULL), "a stick dropped on a fossil was stopped");
        // used with the fossil in the other hand (after the refusal's own debounce)
        h.runAfterDelay(Refusals.DEBOUNCE + 2, () -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, syringe);
            p.setItemInHand(InteractionHand.OFF_HAND, fossil);
            int before = Refusals.delivered(p).size();
            syringe.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            h.assertTrue(Refusals.delivered(p).size() > before && "fossil.syringe".equals(Refusals.lastDelivered(p)),
                    "the syringe with a fossil in the other hand: " + Refusals.delivered(p));
            p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            syringe.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            h.assertValueEqual(Refusals.lastDelivered(p), "gene.syringe_air", "the syringe alone still says what it is for");
            SawTableGameTests.done(h, p);
        });
    }

    // --- the genes -----------------------------------------------------------------------------------------------

    private static Serum serum(Gene gene) {
        return new Serum(List.of(new Serum.Entry(gene, 1f)), 100);
    }

    private static void give(GameTestHelper h, LivingEntity body, Genetics.Target target, Gene gene) {
        RandomSource calm = new LegacyRandomSource(1) {
            @Override
            public float nextFloat() {
                return 0.5f;
            }
        };
        h.assertTrue(Genetics.inject(body, serum(gene), target, calm) == Genetics.Result.OK, "setup: " + gene + " did not go into " + body);
        h.assertTrue(GeneEffects.has(body, gene), "setup: " + gene + " does not work in " + body);
    }

    private static <T extends Mob> T host(GameTestHelper h, EntityType<T> type, BlockPos at, ServerPlayer sawyer) {
        T mob = h.spawn(type, at);
        mob.setHealth(1);
        h.assertTrue(SurgicalSawItem.saw(sawyer, new ItemStack(ModRegistry.SURGICAL_SAW.get()), mob, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME,
                "setup: the saw failed on " + type);
        mob.setHealth(mob.getMaxHealth());
        return mob;
    }

    /** Load 4: a body cannot take either; a host and a mecha can. Big Boned's health and footing, and its slower walk. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void bigBonedOnAHostAndAMecha(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.west(3));
        for (Gene g : List.of(Gene.BIG_BONED, Gene.MIRROR_IMAGE)) {
            h.assertValueEqual(g.load, 4, g + "'s load");
            h.assertTrue(Genetics.Target.lightestFor(g.load) == Genetics.Target.HOST, g + " fits a body");
            h.assertTrue(g.sources.size() == 1, g + "'s carriers");
        }
        h.assertTrue(Genetics.inject(p, serum(Gene.BIG_BONED), Genetics.Target.BODY, RandomSource.create(1)) == Genetics.Result.TOO_HEAVY, "a body took Big Boned");
        Pig pig = host(h, EntityType.PIG, FLOOR, p);
        double health = pig.getAttributeValue(Attributes.MAX_HEALTH), speed = pig.getAttributeValue(Attributes.MOVEMENT_SPEED);
        give(h, pig, Genetics.Target.HOST, Gene.BIG_BONED);
        GeneEffects.tick(pig);
        float k = GeneEffects.scale(pig);
        h.assertTrue(Math.abs(pig.getAttributeValue(Attributes.MAX_HEALTH) - (health + GeneNumbers.BIG_BONED_HEALTH * k)) < 1e-4, "a host's health " + pig.getMaxHealth());
        h.assertTrue(Math.abs(pig.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) - GeneNumbers.BIG_BONED_KNOCKBACK * k) < 1e-4, "a host's knockback resistance");
        h.assertTrue(Math.abs(pig.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * (1 + GeneNumbers.BIG_BONED_SLOW)) < 1e-4, "a host's pace "
                + pig.getAttributeValue(Attributes.MOVEMENT_SPEED) + " from " + speed);
        MechaEntity m = h.spawn(ModRegistry.CHIMERA.get(), FLOOR.east(4));
        double mHealth = m.getAttributeValue(Attributes.MAX_HEALTH);
        float pace = MechaLogic.riddenSpeed(m);
        give(h, m, Genetics.Target.MECHA, Gene.BIG_BONED);
        GeneEffects.tick(m);
        h.assertTrue(Math.abs(m.getAttributeValue(Attributes.MAX_HEALTH) - (mHealth + GeneNumbers.BIG_BONED_HEALTH)) < 1e-4, "a mecha's health in full");
        h.assertTrue(Math.abs(MechaLogic.riddenSpeed(m) - pace * (1 + GeneNumbers.BIG_BONED_SLOW)) < 1e-4, "a mecha's pace " + MechaLogic.riddenSpeed(m) + " from " + pace);
        SawTableGameTests.done(h, p);
    }

    /** Mirror Image on a host: two images, the hostile after its rider turns on them, a newcomer too; 12 s cooldown; gone in 5 s. */
    @GameTest(template = "platform", timeoutTicks = 160)
    public static void mirrorImageOnAHostDrawsTheHostiles(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.west(4));
        Pig pig = host(h, EntityType.PIG, FLOOR, p);
        give(h, pig, Genetics.Target.HOST, Gene.MIRROR_IMAGE);
        Zombie zombie = h.spawn(EntityType.ZOMBIE, FLOOR.north(5));
        zombie.setTarget(pig);
        h.assertTrue(zombie.getTarget() == pig, "setup: the zombie is not after the pig");
        h.assertTrue(GeneEffects.fire(pig, pig, 0) == null, "Mirror Image did not cast");
        List<MirrorImage> images = MirrorImages.standing(pig);
        h.assertValueEqual(images.size(), GeneNumbers.MIRROR_COUNT, "images standing");
        for (MirrorImage image : images) h.assertTrue(image.source() == pig && image.distanceTo(pig) > 0.5, "an image is not of the pig, or stands in it");
        h.assertTrue(zombie.getTarget() instanceof MirrorImage, "the zombie still goes for the pig: " + zombie.getTarget());
        Zombie late = h.spawn(EntityType.ZOMBIE, FLOOR.south(5));
        late.setTarget(pig);
        h.assertTrue(late.getTarget() instanceof MirrorImage, "a hostile that set its mind on the pig after was not drawn off");
        h.assertValueEqual(GeneEffects.cooldown(pig, 0), GeneNumbers.MIRROR_COOLDOWN, "the cooldown (ticks)");
        h.assertValueEqual(GeneEffects.fire(pig, pig, 0), "gene.cooling", "a second cast while cooling");
        // a touched image is gone
        MirrorImage first = images.get(0);
        first.hurt(h.getLevel().damageSources().mobAttack(zombie), 3);
        h.assertTrue(first.isRemoved() && MirrorImages.standing(pig).size() == GeneNumbers.MIRROR_COUNT - 1, "a touched image did not vanish");
        h.runAfterDelay(GeneNumbers.MIRROR_TICKS + 2, () -> {
            h.assertTrue(MirrorImages.standing(pig).isEmpty(), "images still stand after 5 s");
            h.assertTrue(h.getLevel().getEntitiesOfClass(MirrorImage.class, new AABB(h.absolutePos(FLOOR)).inflate(12)).isEmpty(), "an image entity is left");
            zombie.discard();
            late.discard();
            SawTableGameTests.done(h, p);
        });
    }

    /** Mirror Image on a mecha: the images are of the mecha, in full, and a hostile after it turns on them. */
    @GameTest(template = "platform", timeoutTicks = 40)
    public static void mirrorImageOnAMecha(GameTestHelper h) {
        MechaEntity m = h.spawn(ModRegistry.CHIMERA.get(), FLOOR);
        give(h, m, Genetics.Target.MECHA, Gene.MIRROR_IMAGE);
        Zombie zombie = h.spawn(EntityType.ZOMBIE, FLOOR.north(6));
        zombie.setTarget(m);
        h.assertTrue(GeneEffects.fire(m, m, 0) == null, "Mirror Image did not cast on a mecha");
        List<MirrorImage> images = MirrorImages.standing(m);
        h.assertValueEqual(images.size(), GeneNumbers.MIRROR_COUNT, "images of the mecha");
        h.assertTrue(images.stream().allMatch(i -> i.source() == m && Math.abs(i.getBbWidth() - m.getBbWidth()) < 1e-3), "an image is not the mecha's size");
        h.assertTrue(zombie.getTarget() instanceof MirrorImage, "the zombie still goes for the mecha");
        for (MirrorImage i : images) i.discard();
        zombie.discard();
        h.succeed();
    }
}
