package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.HeadJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.TurretPedestalBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Warnings;
import com.coolfreeze23.headinajar.genetics.Directory;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.sniffer.HeadGardener;
import com.coolfreeze23.headinajar.sniffer.NoseReports;
import com.coolfreeze23.headinajar.sniffer.TalentScout;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static com.coolfreeze23.headinajar.gametest.TestPlayers.done;
import static com.coolfreeze23.headinajar.gametest.TestPlayers.protectedPlayer;

/**
 * 0.8.1, the sniffer head at work: the nose at a Turret Pedestal (2.2), the Talent Scout (2.3), the Head Gardener (2.4)
 * and Seniority at the Board (2.6). None of it needs the supplier.
 * <p>
 * {@code platform32}: 32 x 10 x 32, dirt under a grass floor (grass is soil a sniffer digs); the floor's top is helper
 * y 5. A test whose head smells 12 or 16 blocks round runs in a batch of its own, so no other test's creatures are near.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class SnifferDeskGameTests {
    private static final BlockPos C = new BlockPos(16, 6, 16);

    private static ItemStack jarred(GameTestHelper h, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel());
        return JarredHeadItem.of(mob);
    }

    private static JarredHeadBlockEntity plinth(GameTestHelper h, BlockPos at, EntityType<? extends Mob> type) {
        ItemStack head = jarred(h, type);
        h.setBlock(at, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity be = (JarredHeadBlockEntity) h.getBlockEntity(at);
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        be.load(data == null ? new CompoundTag() : data.copyTag());
        return be;
    }

    private static void useOn(GameTestHelper h, ServerPlayer p, JarredHeadBlockEntity head, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = head.getBlockPos();
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        p.gameMode.useItemOn(p, h.getLevel(), stack, InteractionHand.MAIN_HAND, hit);
    }

    /** A sniffer head on a plinth, fed (and so hired) by {@code p} with a real bucket. */
    private static JarredHeadBlockEntity sniffer(GameTestHelper h, ServerPlayer p, BlockPos at) {
        JarredHeadBlockEntity head = plinth(h, at, EntityType.SNIFFER);
        useOn(h, p, head, new ItemStack(ModFluids.BROTH.bucket.get()));
        return head;
    }

    private static String key(Component c) {
        return c != null && c.getContents() instanceof TranslatableContents t ? t.getKey() : null;
    }

    private static Object arg(Component c, int i) {
        return c != null && c.getContents() instanceof TranslatableContents t && t.getArgs().length > i ? t.getArgs()[i] : null;
    }

    private static <T extends Mob> T still(GameTestHelper h, EntityType<T> type, BlockPos at) {
        T mob = h.spawn(type, at);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        return mob;
    }

    private static boolean said(JarredHeadBlockEntity head, String what) {
        String at = head.getBlockPos().toShortString() + "|" + what;
        return DeskJobs.said().stream().anyMatch(s -> s.equals(at) || s.startsWith(at + "|"));
    }

    // --- memos past the 32nd ------------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void theMemosPastThirtyTwoKeepTheirOwnBits(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        h.assertTrue(Memos.send(p, Memos.Memo.TALENT_SCOUT), "the memo was not sent");
        h.assertTrue(Memos.sent(p, Memos.Memo.TALENT_SCOUT), "the memo was not kept as had");
        h.assertTrue(!Memos.sent(p, Memos.Memo.NO_HANDS), "memo 32 took the first memo's bit");
        h.assertTrue(!Memos.send(p, Memos.Memo.TALENT_SCOUT), "the memo was sent twice");
        h.assertTrue(Memos.send(p, Memos.Memo.NO_HANDS), "the first memo is taken");
        done(h, p);
    }

    // --- 2.2: the nose at a Turret Pedestal -----------------------------------------------------------------------------

    private static TurretPedestalBlockEntity turret(GameTestHelper h, ServerPlayer p, EntityType<? extends Mob> head) {
        h.setBlock(C, ModRegistry.TURRET_PEDESTAL.get());
        var t = (TurretPedestalBlockEntity) h.getBlockEntity(C);
        t.energy().set(40_000);
        t.use(p, jarred(h, head));
        return t;
    }

    /** A stone wall three blocks east of the pedestal, five wide and four high: no line of sight through it. */
    private static void wall(GameTestHelper h) {
        for (int z = -2; z <= 2; z++) for (int y = 0; y < 4; y++) h.setBlock(C.offset(3, y, z), Blocks.STONE);
    }

    private static boolean foundFor(ServerPlayer p) {
        return NoseReports.found().stream().anyMatch(s -> s.startsWith(p.getUUID() + "|"));
    }

    @GameTest(template = "platform32", batch = "sniffer_nose_fit")
    public static void aSnifferHeadFitsAsANose(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        TurretPedestalBlockEntity t = turret(h, p, EntityType.SNIFFER);
        h.assertTrue(t.lookout() && HeadJobs.nose(EntityType.SNIFFER), "the sniffer head is not a nose");
        h.assertValueEqual(HeadJobs.turretAttack(EntityType.SNIFFER), HeadJobs.NOSE, "the sniffer row's turret");
        h.assertTrue(!HeadJobs.nose(EntityType.COW) && !HeadJobs.turretJob(EntityType.SNIFFER), "a cow is a nose, or the sniffer attacks");
        h.assertTrue(Warnings.delivered(p).contains("turret.nose"), "no nose warning");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 200, batch = "sniffer_nose_wall")
    public static void theNoseSmellsAHostileBehindAWall(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.west(5));
        TurretPedestalBlockEntity t = turret(h, p, EntityType.SNIFFER);
        wall(h);
        var husk = still(h, EntityType.HUSK, C.east(6));
        float health = husk.getHealth();
        h.runAfterDelay(40, () -> {
            h.assertTrue(!t.sees(husk), "the wall does not hide the husk");
            h.assertTrue(t.alarmed(), "the nose is not alarmed by a husk behind a wall");
            h.assertTrue(husk.hasEffect(MobEffects.GLOWING), "the husk does not glow");
            h.assertValueEqual(h.getBlockState(C).getAnalogOutputSignal(h.getLevel(), h.absolutePos(C)), 15, "the comparator while alarmed");
            h.assertValueEqual(husk.getHealth(), health, "the nose hurt the husk");
            h.assertTrue(foundFor(p), "the unseen find was not reported");
            h.assertTrue(Memos.told(p, Memos.Memo.NOSE_FOR_TROUBLE) == 1, "no Nose for Trouble memo");
            h.assertTrue(TestPlayers.earned(h, p, NoseReports.NOSE_FOR_TROUBLE), "no Nose for Trouble advancement");
            done(h, p);
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 200, batch = "sniffer_nose_cow")
    public static void anyOtherLookoutStillNeedsToSee(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.west(5));
        TurretPedestalBlockEntity t = turret(h, p, EntityType.COW);
        wall(h);
        still(h, EntityType.HUSK, C.east(6));
        h.runAfterDelay(40, () -> {
            h.assertTrue(!t.alarmed(), "a cow Lookout saw through a wall");
            done(h, p);
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 200, batch = "sniffer_nose_reach")
    public static void theNoseReachesTwelveThroughWalls(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.west(5));
        TurretPedestalBlockEntity t = turret(h, p, EntityType.SNIFFER);
        wall(h);
        still(h, EntityType.HUSK, C.east(14));
        h.runAfterDelay(40, () -> {
            h.assertTrue(!t.alarmed(), "the nose smelt a husk 14 blocks off behind a wall");
            h.assertTrue(!foundFor(p), "a find out of reach was reported");
            done(h, p);
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 200, batch = "sniffer_nose_sight")
    public static void inSightItAlarmsAtSixteenAsAnyLookout(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.west(5));
        TurretPedestalBlockEntity t = turret(h, p, EntityType.SNIFFER);
        var husk = still(h, EntityType.HUSK, C.east(14));
        h.runAfterDelay(40, () -> {
            h.assertTrue(t.sees(husk) && t.alarmed(), "the nose did not alarm on a husk in sight at 14");
            h.assertTrue(!foundFor(p) && Memos.told(p, Memos.Memo.NOSE_FOR_TROUBLE) == 0, "a find in sight was reported as unseen");
            done(h, p);
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 200, batch = "sniffer_nose_invisible")
    public static void anInvisibleHostileIsSmelt(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.west(5));
        TurretPedestalBlockEntity t = turret(h, p, EntityType.SNIFFER);
        var husk = still(h, EntityType.HUSK, C.east(5));
        husk.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 2000, 0, false, false));
        h.runAfterDelay(40, () -> {
            h.assertTrue(t.alarmed() && husk.hasEffect(MobEffects.GLOWING), "an invisible husk was not smelt");
            h.assertTrue(foundFor(p), "an invisible find was not reported as unseen");
            done(h, p);
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 200, batch = "sniffer_nose_colleagues")
    public static void itDoesNotSmellColleagues(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.west(5));
        TurretPedestalBlockEntity t = turret(h, p, EntityType.SNIFFER);
        ServerPlayer ghost = protectedPlayer(h, C.east(4));
        ghost.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 2000, 0, false, false));
        // what the effect does on the player's own tick (a test player is not ticked)
        ghost.setInvisible(true);
        h.runAfterDelay(40, () -> {
            h.assertTrue(!t.alarmed(), "the nose smelt an invisible player");
            h.assertTrue(t.toldColleagues(), "it did not say it does not smell colleagues");
            done(h, p, ghost);
        });
    }

    // --- 2.3: the Talent Scout ------------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void theCompassHasEightPoints(GameTestHelper h) {
        h.assertValueEqual(TalentScout.point(0, -10), "n", "north");
        h.assertValueEqual(TalentScout.point(7, -7), "ne", "north-east");
        h.assertValueEqual(TalentScout.point(10, 0), "e", "east");
        h.assertValueEqual(TalentScout.point(5, 5), "se", "south-east");
        h.assertValueEqual(TalentScout.point(0, 3), "s", "south");
        h.assertValueEqual(TalentScout.point(-4, 4), "sw", "south-west");
        h.assertValueEqual(TalentScout.point(-9, 1), "w", "west");
        h.assertValueEqual(TalentScout.point(-6, -6), "nw", "north-west");
        h.succeed();
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_turns")
    public static void theScoutTurnsToWhatTheDirectoryLacks(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        Mob fox = still(h, EntityType.FOX, C.north(10));
        Mob cow = still(h, EntityType.COW, C.east(4));
        // the cow is on file already: it is the fox it turns to
        Directory.file(p, EntityType.COW, Directory.Stamp.SAMPLED);
        Mob found = TalentScout.sniff(h.getLevel(), head);
        h.assertTrue(found == fox, "it turned to " + found + ", not the fox");
        h.assertTrue(fox.blockPosition().equals(head.heard()), "the head does not face the fox");
        h.assertTrue(TalentScout.scoutedBy(fox, h.getLevel().getGameTime()) != null, "the fox is not marked as scouted");
        h.assertTrue(TalentScout.scoutedBy(cow, h.getLevel().getGameTime()) == null, "the filed cow is marked");
        h.assertTrue(Memos.told(p, Memos.Memo.TALENT_SCOUT) == 1, "no Talent Scout memo");
        // filed, the fox is nobody new
        Directory.file(p, EntityType.FOX, Directory.Stamp.JARRED);
        h.assertTrue(TalentScout.sniff(h.getLevel(), head) == null && head.heard() == null, "it still faces a filed fox");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_ring")
    public static void ringingItReportsByTheCompass(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        still(h, EntityType.FOX, C.north(10));
        head.rungAt = Long.MIN_VALUE / 2;
        DeskJobs.ring(h.getLevel(), head, p);
        h.assertTrue(said(head, "scout.unfiled"), "no report");
        Component hr = head.saidSecond();
        h.assertValueEqual(key(hr), "desk.headinajar.sniffer.unfiled", "the report over the jar");
        h.assertValueEqual(arg(hr, 1), 10, "the distance");
        h.assertValueEqual(key((Component) arg(hr, 2)), "desk.headinajar.sniffer.dir.n", "the direction");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_nobody")
    public static void withNobodyNewItHasSmelledEveryone(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        DeskJobs.ring(h.getLevel(), head, p);
        h.assertTrue(said(head, "scout.nobody"), "no 'smelled everyone'");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_redacted")
    public static void aRedactedCreatureIsNotOnAnyFile(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        still(h, EntityType.ILLUSIONER, C.east(6));
        DeskJobs.ring(h.getLevel(), head, p);
        h.assertTrue(said(head, "scout.unknown"), "the illusioner was named");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_stopped")
    public static void disengagedItHasStopped(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        still(h, EntityType.FOX, C.north(10));
        head.staff().morale = 10;
        DeskJobs.ring(h.getLevel(), head, p);
        h.assertTrue(said(head, "scout.stopped"), "a Disengaged scout still reports");
        h.assertValueEqual(TalentScout.every(head), TalentScout.SNIFF_DISENGAGED, "a Disengaged scout's sniff");
        head.staff().morale = 80;
        h.assertValueEqual(TalentScout.every(head), TalentScout.SNIFF_ENGAGED, "an Engaged scout's sniff");
        head.staff().morale = 50;
        h.assertValueEqual(TalentScout.every(head), TalentScout.SNIFF, "a Content scout's sniff");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_unfed")
    public static void unfedItRingsAsBefore(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = plinth(h, C, EntityType.SNIFFER);
        still(h, EntityType.FOX, C.north(10));
        head.snug = true;
        DeskJobs.ring(h.getLevel(), head, p);
        h.assertTrue(DeskJobs.said().stream().anyMatch(s -> s.startsWith(head.getBlockPos().toShortString() + "|bell.")), "an unfed scout did not give a bell line");
        h.assertTrue(TalentScout.scoutedBy(h.getLevel().getEntitiesOfClass(Mob.class, new AABB(h.absolutePos(C)).inflate(12),
                m -> m.getType() == EntityType.FOX).get(0), h.getLevel().getGameTime()) == null, "an unfed scout pointed");
        done(h, p);
    }

    private static boolean hire(ServerPlayer p, Mob target) {
        return Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), target);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_hire")
    public static void aScoutedHireJoinsAtSixty(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        Mob cow = still(h, EntityType.COW, C.east(5));
        h.assertTrue(TalentScout.sniff(h.getLevel(), head) == cow, "the scout did not point at the cow");
        Mob other = still(h, EntityType.COW, C.west(14).north(14));
        h.assertTrue(hire(p, cow), "the scouted cow was not hired");
        StaffFile f = Staff.of(cow);
        h.assertValueEqual(f.morale, StaffBlocks.START + TalentScout.SCOUTED_MORALE, "a scouted hire's morale");
        h.assertTrue(f.history.stream().anyMatch(e -> e.k().equals("scouted")), "no 'Scouted by' line on its file");
        h.assertTrue(TestPlayers.earned(h, p, TalentScout.SCOUTED), "no Scouted advancement");
        h.assertTrue(hire(p, other), "the other cow was not hired");
        h.assertValueEqual(Staff.of(other).morale, StaffBlocks.START, "an unscouted hire's morale");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_expires")
    public static void aScoutsTipLastsFiveMinutes(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        Mob cow = still(h, EntityType.COW, C.east(5));
        TalentScout.sniff(h.getLevel(), head);
        cow.getPersistentData().getCompound(TalentScout.TAG).putLong("At", h.getLevel().getGameTime() - TalentScout.SCOUTED_FOR - 1);
        h.assertTrue(hire(p, cow), "the cow was not hired");
        h.assertValueEqual(Staff.of(cow).morale, StaffBlocks.START, "a tip one tick past expiry still counted");
        done(h, p);
    }

    @GameTest(template = "platform32", timeoutTicks = 100, batch = "sniffer_scout_shortlist")
    public static void atDawnItFilesAShortlist(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        h.setBlock(C.below(), Blocks.STONE);
        JarredHeadBlockEntity head = sniffer(h, p, C);
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, head.staff());
        String at = head.getBlockPos().toShortString() + "|sniffer.shortlist|";
        String filed = DeskJobs.said().stream().filter(s -> s.startsWith(at)).reduce((a, b) -> b).orElse(null);
        h.assertTrue(filed != null, "no shortlist at dawn");
        String id = filed.substring(at.length());
        h.assertTrue(Directory.ON_THE_BOOKS.contains(id) || com.coolfreeze23.headinajar.supplier.Supplier.delivered().contains(id), "the shortlist named " + id);
        String k = key(head.said());
        h.assertTrue("desk.headinajar.sniffer.shortlist".equals(k) || "desk.headinajar.sniffer.shortlist_bare".equals(k), "the jar said " + k);
        done(h, p);
    }

    // --- 2.4: the Head Gardener -----------------------------------------------------------------------------------------

    private static List<ItemStack> drops(GameTestHelper h, BlockPos near) {
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(near)).inflate(3)).stream().map(ItemEntity::getItem).toList();
    }

    private static boolean seed(ItemStack s) {
        return s.is(Items.TORCHFLOWER_SEEDS) || s.is(Items.PITCHER_POD);
    }

    @GameTest(template = "platform32")
    public static void theFindGoesIntoATouchingChest(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        h.setBlock(C.east(), Blocks.CHEST);
        var chest = (ChestBlockEntity) h.getBlockEntity(C.east());
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, head.staff());
        ItemStack found = ItemStack.EMPTY;
        for (int i = 0; i < chest.getContainerSize(); i++) if (seed(chest.getItem(i))) found = chest.getItem(i);
        h.assertTrue(!found.isEmpty(), "the find is not in the chest");
        h.assertValueEqual(HeadGardener.finder(found), head.staff().number, "the find's note");
        h.assertTrue(found.get(DataComponents.LORE) != null && !found.get(DataComponents.LORE).lines().isEmpty(), "no 'Found by' line");
        h.assertTrue(drops(h, C).stream().noneMatch(SnifferDeskGameTests::seed), "a find dropped as well");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void withNoChestItPlantsOnFarmland(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        BlockPos soil = C.west(3).below();
        h.setBlock(soil, Blocks.FARMLAND);
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, head.staff());
        var crop = h.getBlockState(soil.above());
        h.assertTrue(crop.is(Blocks.TORCHFLOWER_CROP) || crop.is(Blocks.PITCHER_CROP), "nothing planted: " + crop);
        h.assertTrue(drops(h, C).stream().noneMatch(SnifferDeskGameTests::seed), "a planted find dropped as well");
        h.assertTrue(said(head, "sniffer.planted"), "no 'It planted it.'");
        h.assertTrue(Memos.told(p, Memos.Memo.HEAD_GARDENER) == 1, "no garden memo");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void farmlandTooFarOrTakenIsLeftAlone(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        BlockPos far = C.west(6).below(), taken = C.east(2).below();
        h.setBlock(far, Blocks.FARMLAND);
        h.setBlock(taken, Blocks.FARMLAND);
        h.setBlock(taken.above(), Blocks.WHEAT);
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, head.staff());
        h.assertTrue(h.getBlockState(far.above()).isAir() && h.getBlockState(taken.above()).is(Blocks.WHEAT), "it planted out of reach, or over a crop");
        h.assertTrue(drops(h, C).stream().filter(SnifferDeskGameTests::seed).count() == 1, "the find is not by the bowl");
        h.assertTrue(drops(h, C).stream().filter(SnifferDeskGameTests::seed).allMatch(s -> HeadGardener.finder(s) == head.staff().number), "the find by the bowl has no note");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void sevenEngagedDawnsFindItsGrandmother(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        StaffFile f = head.staff();
        // Engaged at each dawn (set again each time: a dislike may move it)
        for (int i = 0; i < HeadGardener.GRANDMOTHER - 1; i++) {
            f.morale = 90;
            DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, f);
        }
        h.assertTrue(drops(h, C).stream().noneMatch(s -> s.is(Items.SNORT_POTTERY_SHERD)), "the picture came early");
        h.assertValueEqual(head.engagedDawns, HeadGardener.GRANDMOTHER - 1, "Engaged dawns counted");
        f.morale = 90;
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, f);
        h.assertTrue(drops(h, C).stream().filter(s -> s.is(Items.SNORT_POTTERY_SHERD)).count() == 1, "no picture of its grandmother");
        h.assertTrue(said(head, "sniffer.grandmother"), "no grandmother line");
        h.assertValueEqual(head.engagedDawns, 0, "the count after the picture");
        // a dawn that is not Engaged starts the count again
        f.morale = 90;
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, f);
        f.morale = 50;
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, f);
        h.assertValueEqual(head.engagedDawns, 0, "a Content dawn kept the count");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void payingItWithItsOwnFindIsSelfFunding(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        StaffFile f = head.staff();
        // someone else's find, then a plain seed: neither is self-funding
        StaffFile stranger = new StaffFile();
        stranger.number = f.number + 1000;
        f.paidThrough = -1;
        useOn(h, p, head, HeadGardener.mark(new ItemStack(Items.TORCHFLOWER_SEEDS), stranger, h.getLevel()));
        h.assertTrue(!TestPlayers.earned(h, p, HeadGardener.SELF_FUNDING), "paid with another head's find");
        head.staff().paidThrough = -1;
        useOn(h, p, head, HeadGardener.mark(new ItemStack(Items.TORCHFLOWER_SEEDS), f, h.getLevel()));
        h.assertTrue(TestPlayers.earned(h, p, HeadGardener.SELF_FUNDING), "paid with its own find, no Self-Funding");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void itsOwnFindInTheChestPaysItsWage(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        JarredHeadBlockEntity head = sniffer(h, p, C);
        h.setBlock(C.east(), Blocks.CHEST);
        var chest = (ChestBlockEntity) h.getBlockEntity(C.east());
        StaffFile f = head.staff();
        chest.setItem(0, HeadGardener.mark(new ItemStack(Items.TORCHFLOWER_SEEDS), f, h.getLevel()));
        f.paidThrough = -1;
        f.lastDawn = -1;
        StaffBlocks.dawn(h.getLevel(), head.getBlockPos(), head, f);
        h.assertTrue(f.paidThrough >= Staff.day(h.getLevel()), "its own find did not pay it");
        h.assertTrue(TestPlayers.earned(h, p, HeadGardener.SELF_FUNDING), "paid from the chest with its own find, no Self-Funding");
        done(h, p);
    }

    // --- 2.6: Seniority -------------------------------------------------------------------------------------------------

    /** An Array of {@code cows} cow heads and the given sniffer heads after them. */
    private static CerebralArrayBlockEntity board(GameTestHelper h, int cows, ItemStack... sniffers) {
        h.setBlock(C, ModRegistry.CEREBRAL_ARRAY.get());
        CerebralArrayBlockEntity a = (CerebralArrayBlockEntity) h.getBlockEntity(C);
        int i = 0;
        for (; i < cows; i++) a.items().setStackInSlot(i, jarred(h, EntityType.COW));
        for (ItemStack s : sniffers) a.items().setStackInSlot(i++, s);
        return a;
    }

    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void aTieIsCarriedOnTheOldestMembersCastingVote(GameTestHelper h) {
        CerebralArrayBlockEntity a = board(h, 5, jarred(h, EntityType.SNIFFER));
        a.callVote(h.getLevel(), 3, 0, true);
        h.assertValueEqual(a.casting(), 1, "the casting vote");
        // the cards are told 4 to 3: one more than the seats, the casting vote counted
        h.assertValueEqual(a.kit().eventParam(CerebralArrayBlockEntity.EV_VOTE) & 0xFF, 4 | 3 << 4, "the cards' counts");
        h.runAfterDelay(15, () -> {
            h.assertValueEqual(a.lastVote(), "array.headinajar.vote_casting", "the vote's line");
            h.succeed();
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void theOldestMemberCanAbstainFromProgress(GameTestHelper h) {
        CerebralArrayBlockEntity a = board(h, 5, jarred(h, EntityType.SNIFFER));
        a.callVote(h.getLevel(), 3, 1, false);
        h.assertValueEqual(a.kit().eventParam(CerebralArrayBlockEntity.EV_VOTE) & 0xFF, 3 | 4 << 4, "the cards' counts");
        h.runAfterDelay(15, () -> {
            h.assertValueEqual(a.lastVote(), "array.headinajar.vote_abstained", "the vote's line");
            h.succeed();
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void withNoSnifferATieIsStillNotCarried(GameTestHelper h) {
        CerebralArrayBlockEntity a = board(h, 6);
        h.assertValueEqual(a.oldest(), -1, "an oldest member among cows");
        a.callVote(h.getLevel(), 3, 0, true);
        h.assertValueEqual(a.casting(), 0, "a casting vote with no sniffer");
        h.assertValueEqual(a.kit().eventParam(CerebralArrayBlockEntity.EV_VOTE) & 0xFF, 3 | 3 << 4, "the cards' counts");
        h.runAfterDelay(15, () -> {
            h.assertValueEqual(a.lastVote(), "array.headinajar.vote_lost", "the vote's line");
            h.succeed();
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void aClearVoteNeedsNoCastingVote(GameTestHelper h) {
        CerebralArrayBlockEntity a = board(h, 5, jarred(h, EntityType.SNIFFER));
        a.callVote(h.getLevel(), 4, 0, false);
        h.assertValueEqual(a.casting(), 0, "a casting vote on 4 to 2");
        h.runAfterDelay(15, () -> {
            h.assertValueEqual(a.lastVote(), "array.headinajar.vote", "the vote's line");
            h.succeed();
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 60)
    public static void itTablesItsOwnMotionsAndBacksThem(GameTestHelper h) {
        h.assertValueEqual(CerebralArrayBlockEntity.motion(CerebralArrayBlockEntity.OPEN_MOTIONS), "heritage", "the first sniffer motion");
        h.assertValueEqual(CerebralArrayBlockEntity.motion(CerebralArrayBlockEntity.OPEN_MOTIONS + 1), "gardens", "the second sniffer motion");
        CerebralArrayBlockEntity a = board(h, 5, jarred(h, EntityType.SNIFFER));
        a.callVote(h.getLevel(), 3, CerebralArrayBlockEntity.OPEN_MOTIONS, null);
        h.assertValueEqual(a.casting(), 1, "it did not back its own motion");
        h.succeed();
    }

    @GameTest(template = "platform32")
    public static void ofTwoSniffersTheOlderStaffNumberDecides(GameTestHelper h) {
        ServerPlayer p = protectedPlayer(h, C.south(3));
        ItemStack younger = jarred(h, EntityType.SNIFFER), older = jarred(h, EntityType.SNIFFER);
        StaffFile a1 = Staff.create(h.getLevel().getServer(), h.getLevel(), EntityType.SNIFFER);
        StaffFile a2 = Staff.create(h.getLevel().getServer(), h.getLevel(), EntityType.SNIFFER);
        // the file made first has the older (lower) number
        Staff.write(older, a1);
        Staff.write(younger, a2);
        CerebralArrayBlockEntity a = board(h, 4, younger, older);
        h.assertValueEqual(a.oldest(), 5, "the older sniffer's seat");
        done(h, p);
    }
}
