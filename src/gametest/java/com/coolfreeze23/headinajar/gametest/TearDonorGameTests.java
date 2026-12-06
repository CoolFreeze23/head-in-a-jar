package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.airship.CloudNine;
import com.coolfreeze23.headinajar.airship.TearDonor;
import com.coolfreeze23.headinajar.airship.Tears;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.GeneActives;
import com.coolfreeze23.headinajar.genetics.GeneEffects;
import com.coolfreeze23.headinajar.genetics.GeneNumbers;
import com.coolfreeze23.headinajar.genetics.Genetics;
import com.coolfreeze23.headinajar.genetics.Serum;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.3, Grief to Joy (3.4) and Cloud Nine (3.6), the parts that need no supplier: the Grief Counsellor's dawn tears and
 * a Weeping Glands tear carry their donor (the component, the name, the mood, stacks split by donor), who gave most of
 * a grid of tears, Cloud Nine's heal in the cloud band and only there, and old files, Cradles and genes unchanged.
 * These run in the base suite, with or without the supplier.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class TearDonorGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
        return SawTableGameTests.player(h, at);
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        SawTableGameTests.done(h, players);
    }

    private static JarredHeadBlockEntity fedGhast(GameTestHelper h, ServerPlayer p, BlockPos at) {
        Mob mob = h.spawn(EntityType.GHAST, FLOOR.above(4));
        ItemStack head = JarredHeadItem.of(mob);
        mob.discard();
        h.setBlock(at, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity be = (JarredHeadBlockEntity) h.getBlockEntity(at);
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        be.load(data == null ? new CompoundTag() : data.copyTag());
        ItemStack broth = new ItemStack(ModFluids.BROTH.bucket.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, broth);
        BlockPos pos = be.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), broth, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        h.assertTrue(be.fed() && be.staff() != null && be.staff().filed(), "setup: the ghast head is fed and on file");
        return be;
    }

    private static List<ItemStack> tears(GameTestHelper h, BlockPos near) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(near)).inflate(3), i -> i.getItem().is(Items.GHAST_TEAR))) {
            out.add(e.getItem());
        }
        return out;
    }

    private static String key(Component c) {
        return c != null && c.getContents() instanceof TranslatableContents t ? t.getKey() : null;
    }

    /** The Counsellor's dawn tear names it, by its staff number; a Disengaged dawn's two tears are a separate stack. */
    @GameTest(template = "platform")
    public static void theCounsellorsTearsCarryTheirDonor(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.south(2));
        JarredHeadBlockEntity ghast = fedGhast(h, p, FLOOR);
        StaffFile f = ghast.staff();
        DeskJobs.dawn(h.getLevel(), ghast.getBlockPos(), ghast, f);
        List<ItemStack> first = tears(h, FLOOR);
        h.assertValueEqual(first.size(), 1, "one tear at the first dawn");
        TearDonor d = TearDonor.of(first.get(0));
        h.assertTrue(d != null, "the tear carries no donor");
        h.assertValueEqual(d.kind(), TearDonor.COUNSELLOR, "the donor's kind");
        h.assertValueEqual(d.number(), f.number, "the donor's staff number");
        h.assertFalse(d.sad(), "a Content Counsellor's tear is not sad");
        Component name = first.get(0).get(DataComponents.ITEM_NAME);
        h.assertValueEqual(key(name), "item.headinajar.ghast_tear.counsellor", "the tear's name");
        h.assertTrue(name.getString().contains(Staff.number(f.number)), "the tear's name has the number: " + name.getString());
        h.assertTrue(Language.getInstance().has("item.headinajar.ghast_tear.counsellor"), "the name's line");
        // Disengaged: two tears, sad, and they do not stack with the first
        ghast.staff().morale = 20;
        DeskJobs.dawn(h.getLevel(), ghast.getBlockPos(), ghast, ghast.staff());
        List<ItemStack> all = tears(h, FLOOR);
        int sad = 0;
        for (ItemStack s : all) if (TearDonor.of(s) != null && TearDonor.of(s).sad()) sad += s.getCount();
        h.assertValueEqual(sad, 2, "two sad tears on a Disengaged dawn");
        h.assertFalse(ItemStack.isSameItemSameComponents(first.get(0), all.stream().filter(s -> TearDonor.of(s).sad()).findFirst().orElseThrow()),
                "a sad tear stacks with a content one");
        // a plain tear (found, bought or dropped) has none and is the vanilla item
        ItemStack plain = new ItemStack(Items.GHAST_TEAR);
        h.assertTrue(TearDonor.of(plain) == null && !plain.has(DataComponents.ITEM_NAME), "a plain tear has a donor");
        done(h, p);
    }

    /** A Weeping Glands tear names whoever wears the gene. */
    @GameTest(template = "platform")
    public static void aWeepingGlandsTearCarriesItsWearer(GameTestHelper h) {
        ServerPlayer sawyer = player(h, FLOOR.west(4));
        Cow cow = h.spawn(EntityType.COW, FLOOR);
        cow.setHealth(1);
        h.assertTrue(SurgicalSawItem.saw(sawyer, new ItemStack(ModRegistry.SURGICAL_SAW.get()), cow, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME, "setup: the saw");
        cow.setHealth(cow.getMaxHealth());
        Serum serum = new Serum(List.of(new Serum.Entry(Gene.WEEPING_GLANDS, 1f)), 100);
        h.assertTrue(Genetics.inject(cow, serum, Genetics.Target.HOST, new LegacyRandomSource(1) {
            @Override
            public float nextFloat() {
                return 0.5f;
            }
        }) == Genetics.Result.OK, "setup: the serum");
        h.assertTrue(GeneEffects.has(cow, Gene.WEEPING_GLANDS), "setup: the gene works");
        GeneActives.tear(cow, h.getLevel());
        h.runAfterDelay(2, () -> {
            List<ItemStack> got = h.getLevel().getEntitiesOfClass(ItemEntity.class, cow.getBoundingBox().inflate(2), i -> i.getItem().is(Items.GHAST_TEAR))
                    .stream().map(ItemEntity::getItem).toList();
            h.assertValueEqual(got.size(), 1, "one tear");
            TearDonor d = TearDonor.of(got.get(0));
            h.assertTrue(d != null && TearDonor.GLANDS.equals(d.kind()), "the tear's donor: " + d);
            h.assertValueEqual(d.who().getString(), cow.getName().getString(), "the wearer's name");
            h.assertValueEqual(key(got.get(0).get(DataComponents.ITEM_NAME)), "item.headinajar.ghast_tear.glands", "the tear's name");
            h.assertTrue(GeneNumbers.WEEP_TEAR > 0, "a number");
            done(h, sawyer);
        });
    }

    /** A grid of tears: the donor who gave most, how many, whether all eight were theirs and all sad; plain tears: none. */
    @GameTest(template = "platform")
    public static void whoGaveMost(GameTestHelper h) {
        TearDonor a = new TearDonor(TearDonor.COUNSELLOR, 42, Component.literal("Gerald"), false);
        TearDonor aSad = new TearDonor(TearDonor.COUNSELLOR, 42, Component.literal("Gerald"), true);
        TearDonor b = new TearDonor(TearDonor.GLANDS, 0, Component.literal("Steve"), false);
        List<ItemStack> grid = new ArrayList<>();
        for (int i = 0; i < 3; i++) grid.add(b.onto(new ItemStack(Items.GHAST_TEAR)));
        for (int i = 0; i < 3; i++) grid.add(a.onto(new ItemStack(Items.GHAST_TEAR)));
        for (int i = 0; i < 2; i++) grid.add(aSad.onto(new ItemStack(Items.GHAST_TEAR)));
        grid.add(4, new ItemStack(Items.SOUL_SAND));
        Tears.Donation d = Tears.donation(grid);
        h.assertTrue(d != null, "no donation");
        h.assertValueEqual(d.donor().number(), 42, "Gerald gave most (his sad tears are his too)");
        h.assertValueEqual(d.given(), 5, "five of Gerald's");
        h.assertFalse(d.pure(), "not all Gerald's");
        h.assertFalse(d.sad(), "not all sad");
        List<ItemStack> sadGrid = new ArrayList<>();
        for (int i = 0; i < 8; i++) sadGrid.add(aSad.onto(new ItemStack(Items.GHAST_TEAR)));
        Tears.Donation all = Tears.donation(sadGrid);
        h.assertTrue(all != null && all.pure() && all.sad() && all.given() == 8, "eight sad tears of one Counsellor: " + all);
        // it reads back from saved data the same
        Tears.Donation back = Tears.Donation.load(all.save());
        h.assertTrue(back != null && back.donor().id().equals(all.donor().id()) && back.pure() && back.sad() && back.given() == 8, "the donation reads back");
        List<ItemStack> plain = new ArrayList<>();
        for (int i = 0; i < 8; i++) plain.add(new ItemStack(Items.GHAST_TEAR));
        h.assertTrue(Tears.donation(plain) == null, "plain tears name a donor");
        h.succeed();
    }

    /** Cloud Nine heals in the cloud band (192.33 to 196.33) and not on the ground in clear weather. */
    @GameTest(template = "platform", timeoutTicks = 200)
    public static void cloudNineHealsInTheCloudBand(GameTestHelper h) {
        ServerPlayer sawyer = player(h, FLOOR.west(4));
        Cow up = h.spawn(EntityType.COW, FLOOR);
        Cow down = h.spawn(EntityType.COW, FLOOR.east(3));
        for (Cow c : List.of(up, down)) {
            c.setHealth(1);
            h.assertTrue(SurgicalSawItem.saw(sawyer, new ItemStack(ModRegistry.SURGICAL_SAW.get()), c, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME, "setup: the saw");
            Serum serum = new Serum(List.of(new Serum.Entry(Gene.CLOUD_NINE, 1f)), 100);
            h.assertTrue(Genetics.inject(c, serum, Genetics.Target.HOST, new LegacyRandomSource(1) {
                @Override
                public float nextFloat() {
                    return 0.5f;
                }
            }) == Genetics.Result.OK, "setup: the serum");
            h.assertTrue(GeneEffects.has(c, Gene.CLOUD_NINE), "setup: the gene works");
            c.setNoGravity(true);
            c.setNoAi(true);
            c.setHealth(4);
        }
        Vec3 at = up.position();
        up.teleportTo(at.x, Airship.CLOUD_BOTTOM + 0.5, at.z);
        h.assertTrue(Airship.inCloudBand(up), "setup: in the band");
        h.assertFalse(Airship.inCloudBand(down), "setup: the other is not");
        boolean raining = h.getLevel().isRaining();
        h.runAfterDelay(CloudNine.BODY_EVERY * 2 + 5, () -> {
            h.assertTrue(up.getHealth() >= 5, "no heal in the cloud band: " + up.getHealth());
            if (!raining) h.assertTrue(down.getHealth() <= 4.01f, "healed on the ground with no rain: " + down.getHealth());
            h.assertTrue(CloudNine.pitch(up.getUUID()) > 0.7f && CloudNine.pitch(up.getUUID()) < 1.5f, "the hum's pitch");
            up.discard();
            done(h, sawyer);
        });
    }

    /** Old things are as they were: a file with no career saves as before, a Cradle with no therapy has none, the genes keep their places. */
    @GameTest(template = "platform")
    public static void oldThingsAreUnchanged(GameTestHelper h) {
        StaffFile f = new StaffFile();
        f.number = 7;
        f.species = "minecraft:cow";
        CompoundTag saved = f.save();
        h.assertFalse(saved.contains("career"), "a blank career is saved");
        StaffFile back = StaffFile.load(saved);
        h.assertTrue(back != null && back.career.shadowed.isEmpty() && back.career.mentor.isEmpty(), "an old file reads with no shadowing");
        h.setBlock(FLOOR, ModRegistry.CRADLE.get());
        LifeSupportCradleBlockEntity cradle = (LifeSupportCradleBlockEntity) h.getBlockEntity(FLOOR);
        CompoundTag tag = cradle.saveWithoutMetadata(h.getLevel().registryAccess());
        h.assertFalse(tag.contains("Therapy"), "an empty Cradle saves a therapy");
        CompoundTag sync = new CompoundTag();
        cradle.writeSync(sync);
        h.assertFalse(sync.contains("GhastStage"), "an empty Cradle syncs a stage");
        h.assertTrue(cradle.free() && !cradle.inTherapy(), "an empty Cradle is free");
        h.assertValueEqual(Gene.MIRROR_IMAGE.ordinal() + 1, Gene.CLOUD_NINE.ordinal(), "Cloud Nine is appended after Mirror Image");
        h.assertValueEqual(Gene.CLOUD_NINE.ordinal(), 91, "Cloud Nine's place (0.8.4's genes come after it)");
        h.assertValueEqual(Gene.CLOUD_NINE.load, 3, "load 3");
        h.assertFalse(Gene.CLOUD_NINE.active, "passive");
        h.succeed();
    }
}
