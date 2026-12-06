package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.genetics.CopperGenes;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.GeneSet;
import com.coolfreeze23.headinajar.genetics.Genetics;
import com.coolfreeze23.headinajar.genetics.Serum;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Map;

/**
 * 0.8.4, the copper golem's genes (4.9), without the supplier: Filing Instinct files a new kind into a pocket and tops up
 * a stack already carried; Patina gains a level a day unhurt to four and loses it all to any hit; lightning heals a
 * carrier 4 and neither hurts nor burns it, once per bolt; Heritage Metal pairs and adds its armour; and nothing older
 * moved (the genes' places, a gene set saved without Patina).
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CopperGeneGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);
    private static final double EPS = 1e-3;

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static Serum serum(Gene... genes) {
        return new Serum(java.util.Arrays.stream(genes).map(g -> new Serum.Entry(g, 1f)).toList(), 100);
    }

    private static void inject(GameTestHelper h, net.minecraft.world.entity.LivingEntity e, Genetics.Target target, Gene... genes) {
        Genetics.Result r = Genetics.inject(e, serum(genes), target, new LegacyRandomSource(1) {
            @Override
            public float nextFloat() {
                return 0.5f;
            }
        });
        h.assertTrue(r == Genetics.Result.OK, "injecting " + List.of(genes) + " into " + e.getType() + ": " + r);
    }

    /** A cow sawn into a host (no AI) carrying {@code genes}. */
    private static Cow host(GameTestHelper h, ServerPlayer sawyer, BlockPos at, Gene... genes) {
        Cow cow = h.spawn(EntityType.COW, at);
        cow.setHealth(1);
        h.assertTrue(SurgicalSawItem.saw(sawyer, new ItemStack(ModRegistry.SURGICAL_SAW.get()), cow, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME,
                "setup: the saw");
        cow.setNoAi(true);
        cow.setHealth(cow.getMaxHealth());
        if (genes.length > 0) inject(h, cow, Genetics.Target.HOST, genes);
        return cow;
    }

    /** {@code stack} lying at the player's feet, picked up now (vanilla's touch, with its pickup events). */
    private static void touch(GameTestHelper h, ServerPlayer p, ItemStack stack) {
        ItemEntity item = new ItemEntity(h.getLevel(), p.getX(), p.getY(), p.getZ(), stack);
        item.setNoPickUpDelay();
        h.getLevel().addFreshEntity(item);
        item.playerTouch(p);
        if (item.isAlive()) item.discard();
    }

    private static double modifier(Mob e, String gene) {
        AttributeModifier m = e.getAttribute(Attributes.ARMOR).getModifier(HeadInAJar.id("gene_" + gene));
        return m == null ? 0 : m.amount();
    }

    // --- Filing Instinct ---------------------------------------------------------------------------------------------

    /**
     * A new kind goes to the first empty pocket, not an empty hotbar slot; more of a kind already carried tops up its
     * stack where it is; a colleague without the gene is vanilla's (the first empty hotbar slot); with every pocket full
     * the hotbar takes it after all; and the filer tinks.
     */
    @GameTest(template = "platform")
    public static void filingInstinctFilesIntoAPocket(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Filer", FLOOR);
        ServerPlayer plain = TestPlayers.at(h, "Plain", FLOOR.east(3));
        inject(h, p, Genetics.Target.BODY, Gene.FILING_INSTINCT);
        h.assertTrue(CopperGenes.filer(p) == p && CopperGenes.filer(plain) == null, "setup: who files");
        Inventory inv = p.getInventory();
        inv.selected = 0;
        inv.items.set(0, new ItemStack(Items.IRON_PICKAXE));
        inv.items.set(20, new ItemStack(Items.COBBLESTONE, 10));

        touch(h, p, new ItemStack(Items.DIRT, 5));
        h.assertTrue(inv.items.get(9).is(Items.DIRT) && inv.items.get(9).getCount() == 5, "the dirt is not in the first pocket: " + inv.items.get(9));
        for (int i = 1; i < 9; i++) h.assertTrue(inv.items.get(i).isEmpty(), "the hotbar took a new kind, slot " + i + ": " + inv.items.get(i));
        touch(h, p, new ItemStack(Items.COBBLESTONE, 3));
        h.assertValueEqual(inv.items.get(20).getCount(), 13, "the cobblestone carried in slot 20 was not topped up");
        h.assertTrue(inv.items.get(1).isEmpty() && inv.items.get(10).isEmpty(), "the cobblestone started a stack of its own");
        touch(h, p, new ItemStack(Items.DIRT, 4));
        h.assertValueEqual(inv.items.get(9).getCount(), 9, "the dirt in the pocket was not topped up");
        h.assertTrue(CopperGenes.TINKS.contains(p.getId()), "the filer never tinked");

        plain.getInventory().selected = 0;
        plain.getInventory().items.set(0, new ItemStack(Items.IRON_PICKAXE));
        touch(h, plain, new ItemStack(Items.DIRT, 5));
        h.assertTrue(plain.getInventory().items.get(1).is(Items.DIRT), "without the gene the dirt should go to the hotbar: " + plain.getInventory().items.get(1));
        h.assertFalse(CopperGenes.TINKS.contains(plain.getId()), "a colleague without the gene tinked");

        // every pocket full: the hotbar after all
        for (int i = 9; i < 36; i++) if (inv.items.get(i).isEmpty()) inv.items.set(i, new ItemStack(Items.STONE));
        touch(h, p, new ItemStack(Items.GRAVEL, 2));
        h.assertTrue(inv.items.get(1).is(Items.GRAVEL), "with the pockets full the gravel was not taken into the hotbar: " + inv.items.get(1));
        done(h, p, plain);
    }

    // --- Patina ------------------------------------------------------------------------------------------------------

    /**
     * A host gains a level each day it goes unhurt (0.7 armour at a host's 70%), stops at four, and any hit sets it back
     * to none; its armour goes with it.
     */
    @GameTest(template = "platform", timeoutTicks = 100)
    public static void patinaGrowsADayAtATimeAndAHitResetsIt(GameTestHelper h) {
        ServerPlayer sawyer = TestPlayers.at(h, "Sawyer", FLOOR.west(3));
        Cow cow = host(h, sawyer, FLOOR, Gene.PATINA);
        GeneSet genes = Genetics.genes(cow);
        h.assertValueEqual(CopperGenes.level(cow), 0, "a new carrier's level");
        genes.patina = CopperGenes.DAY - 2;
        h.runAfterDelay(4, () -> {
            h.assertValueEqual(CopperGenes.level(cow), 1, "a day unhurt");
            h.assertTrue(Math.abs(modifier(cow, "patina") - 0.7) < EPS, "a day's armour in a host: " + modifier(cow, "patina"));
            genes.patina = 4 * CopperGenes.DAY - 2;
            h.runAfterDelay(6, () -> {
                h.assertValueEqual(CopperGenes.level(cow), 4, "four days unhurt");
                h.assertValueEqual(genes.patina, 4 * CopperGenes.DAY, "the count stops at four days");
                h.assertTrue(Math.abs(modifier(cow, "patina") - 2.8) < EPS, "four days' armour in a host: " + modifier(cow, "patina"));
                h.assertTrue(cow.hurt(h.getLevel().damageSources().generic(), 1), "setup: the hit");
                h.assertValueEqual(genes.patina, 0, "a hit did not reset the days");
                h.runAfterDelay(2, () -> {
                    h.assertValueEqual(CopperGenes.level(cow), 0, "the level after a hit");
                    h.assertTrue(modifier(cow, "patina") == 0, "armour left after a hit: " + modifier(cow, "patina"));
                    cow.discard();
                    done(h, sawyer);
                });
            });
        });
    }

    /**
     * A bolt's strike on a Patina host heals it 4 instead of hurting it, sets no fire on it and keeps its days; a plain cow
     * struck by the same bolt is hurt and set alight.
     */
    @GameTest(template = "platform")
    public static void lightningHealsAPatinaCarrier(GameTestHelper h) {
        ServerPlayer sawyer = TestPlayers.at(h, "Sawyer", FLOOR.west(3));
        Cow cow = host(h, sawyer, FLOOR, Gene.PATINA);
        Cow plain = h.spawn(EntityType.COW, FLOOR.east(2));
        plain.setNoAi(true);
        GeneSet genes = Genetics.genes(cow);
        genes.patina = 2 * CopperGenes.DAY + 10;
        cow.setHealth(4);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east(1)));
        bolt.moveTo(at.x, at.y, at.z);
        // as the bolt itself does it, for each creature in its reach
        for (Cow c : List.of(cow, plain)) if (!EventHooks.onEntityStruckByLightning(c, bolt)) c.thunderHit(h.getLevel(), bolt);
        h.assertTrue(Math.abs(cow.getHealth() - 8) < EPS, "the carrier was not healed 4: " + cow.getHealth());
        h.assertFalse(cow.isOnFire(), "the carrier was set alight");
        h.assertValueEqual(CopperGenes.level(cow), 2, "the strike cost the carrier its days");
        h.assertTrue(plain.getHealth() < plain.getMaxHealth() && plain.isOnFire(), "the plain cow was not struck");
        cow.discard();
        plain.discard();
        done(h, sawyer);
    }

    /** A real bolt beside a Patina host: healed 4 once (not once per tick it strikes), unhurt, its days kept. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void aRealBoltHealsOncePerBolt(GameTestHelper h) {
        ServerPlayer sawyer = TestPlayers.at(h, "Sawyer", FLOOR.west(3));
        Cow cow = host(h, sawyer, FLOOR, Gene.PATINA);
        Genetics.genes(cow).patina = CopperGenes.DAY + 10;
        cow.setHealth(2);
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
        // two blocks off, so the fire it starts where it lands is not under the cow
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east(2)));
        bolt.moveTo(at.x, at.y, at.z);
        h.getLevel().addFreshEntity(bolt);
        h.runAfterDelay(6, () -> {
            h.assertTrue(Math.abs(cow.getHealth() - 6) < EPS, "healed other than 4 once: " + cow.getHealth());
            h.assertFalse(cow.isOnFire(), "the carrier was set alight");
            h.assertValueEqual(CopperGenes.level(cow), 1, "the bolt cost the carrier its days");
            cow.discard();
            if (bolt.isAlive()) bolt.discard();
            done(h, sawyer);
        });
    }

    // --- Heritage Metal ----------------------------------------------------------------------------------------------

    /** Patina with Golem Frame is Heritage Metal: +10 stability, as every pair, and 1 more armour (0.7 in a host). */
    @GameTest(template = "platform", timeoutTicks = 40)
    public static void heritageMetalPairs(GameTestHelper h) {
        Gene[] pair = Gene.pairsIn(List.of(Gene.PATINA, Gene.GOLEM_FRAME), true).stream().findFirst().orElse(null);
        h.assertTrue(pair != null && pair[0] == Gene.PATINA && pair[1] == Gene.GOLEM_FRAME, "Patina and Golem Frame are not a pair");
        h.assertValueEqual(Gene.pairKey(pair, true), "synergy.headinajar.patina.golem_frame", "its name's key");
        h.assertTrue(Gene.pairsIn(List.of(Gene.PATINA, Gene.GOLEM_FRAME), false).isEmpty(), "Patina and Golem Frame fight");
        h.assertValueEqual(Genetics.stability(List.of(Gene.PATINA, Gene.GOLEM_FRAME), Map.of(Gene.PATINA, 100f, Gene.GOLEM_FRAME, 100f), 0), 85,
                "the pair's stability (100 - 10 - 15 + 10)");
        ServerPlayer sawyer = TestPlayers.at(h, "Sawyer", FLOOR.west(3));
        Cow both = host(h, sawyer, FLOOR, Gene.PATINA, Gene.GOLEM_FRAME);
        Cow one = host(h, sawyer, FLOOR.east(3), Gene.PATINA);
        h.runAfterDelay(3, () -> {
            h.assertTrue(Math.abs(modifier(both, "heritage_metal") - 0.7) < EPS, "Heritage Metal's armour in a host: " + modifier(both, "heritage_metal"));
            h.assertTrue(modifier(one, "heritage_metal") == 0, "Heritage Metal without Golem Frame");
            both.discard();
            one.discard();
            done(h, sawyer);
        });
    }

    // --- old things --------------------------------------------------------------------------------------------------

    /** The genes keep their places; the two new ones are at the end; a gene set saved without Patina reads and saves as before. */
    @GameTest(template = "platform")
    public static void olderGenesAndSavesAreUnchanged(GameTestHelper h) {
        h.assertValueEqual(Gene.CHIMERIC_HARMONY.ordinal(), 48, "Chimeric Harmony's ordinal");
        h.assertValueEqual(Gene.FETCH.ordinal(), 88, "Fetch's ordinal");
        h.assertValueEqual(Gene.MIRROR_IMAGE.ordinal(), 90, "Mirror Image's ordinal");
        h.assertValueEqual(Gene.CLOUD_NINE.ordinal(), 91, "Cloud Nine's ordinal");
        h.assertValueEqual(Gene.FILING_INSTINCT.ordinal(), 92, "Filing Instinct's ordinal");
        h.assertValueEqual(Gene.PATINA.ordinal(), 93, "Patina's ordinal");
        h.assertValueEqual(Gene.values().length, 94, "genes");
        h.assertTrue(Gene.FILING_INSTINCT.load == 1 && Gene.FILING_INSTINCT.stability == 5 && Gene.FILING_INSTINCT.category == Gene.Category.METABOLISM
                && !Gene.FILING_INSTINCT.active, "Filing Instinct's numbers");
        h.assertTrue(Gene.PATINA.load == 2 && Gene.PATINA.stability == 10 && Gene.PATINA.category == Gene.Category.DEFENCE && !Gene.PATINA.active,
                "Patina's numbers");
        h.assertValueEqual(Gene.of("minecraft:copper_golem"), List.of(Gene.FILING_INSTINCT, Gene.PATINA), "the copper golem's genes");

        GeneSet set = new GeneSet();
        set.serums.add(serum(Gene.GILLS));
        Tag saved = GeneSet.CODEC.encodeStart(NbtOps.INSTANCE, set).getOrThrow();
        h.assertFalse(((CompoundTag) saved).contains("patina"), "a set with no Patina days saves a key for them");
        CompoundTag old = ((CompoundTag) saved).copy();
        GeneSet back = GeneSet.CODEC.parse(NbtOps.INSTANCE, old).getOrThrow();
        h.assertTrue(back.patina == 0 && back.serums.size() == 1, "an old set read back wrong");
        set.patina = 3 * CopperGenes.DAY;
        GeneSet days = GeneSet.CODEC.parse(NbtOps.INSTANCE, GeneSet.CODEC.encodeStart(NbtOps.INSTANCE, set).getOrThrow()).getOrThrow();
        h.assertValueEqual(days.patina, 3 * CopperGenes.DAY, "Patina's days through a save");
        h.assertValueEqual(CopperGenes.level(days), 3, "the level they are worth");
        h.succeed();
    }
}
