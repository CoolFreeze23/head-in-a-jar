package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.heritage.FossilRecord;
import com.coolfreeze23.headinajar.heritage.FragmentItem;
import com.coolfreeze23.headinajar.heritage.Odds;
import com.coolfreeze23.headinajar.heritage.PreviousTenants;
import com.coolfreeze23.headinajar.host.HostAbilities;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.sniffer.SnifferDig;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.8.2, the Previous Tenants (2.9): one brushing in 20 in trail ruins (and only there) turns up a Personnel Record
 * beside the find; a sniffer host's dig turns one up one time in 10 inside a trail ruin's bounds and never outside;
 * a find prefers a fragment its finder has not read; reading files it for that player alone, kept with their saved
 * data, unlocking its handbook page (a hidden advancement with no display); DOLORES on the first and the twelfth,
 * Prior Art and Company History.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class PreviousTenantsGameTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(at));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        return player;
    }

    private static List<ItemEntity> records(GameTestHelper h, BlockPos absolute, double reach) {
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(reach),
                i -> i.getItem().is(ArchiveRegistry.PERSONNEL_RECORD.get()));
    }

    // --- finding -----------------------------------------------------------------------------------------------------

    /** The rule (one in 20 brushings, one in 10 digs) and a hit in trail ruins: a numbered record beside the find, Prior Art. */
    @GameTest(template = "platform")
    public static void aRecordTurnsUpInTrailRuinsOnly(GameTestHelper h) {
        h.assertValueEqual(PreviousTenants.BRUSH_ODDS, 20, "a brushing's odds");
        h.assertValueEqual(PreviousTenants.DIG_ODDS, 10, "a dig's odds");
        RandomSource random = RandomSource.create(17L);
        int hits = 0;
        for (int i = 0; i < 20_000; i++) if (Odds.hits(random, PreviousTenants.BRUSH_ODDS)) hits++;
        h.assertTrue(hits > 860 && hits < 1140, "one in 20 gave " + hits + " in 20,000");
        ServerPlayer p = player(h, AT.east(4));
        BlockPos trail = AT, well = AT.east(2);
        Digs.gravel(h, trail, "trail_ruins_rare");
        Digs.sand(h, well, "desert_well");
        for (BlockPos at : List.of(trail, well)) {
            Odds.force(PreviousTenants.KIND, h.absolutePos(at), true);
            Odds.force(FossilRecord.KIND, h.absolutePos(at), false);
        }
        try {
            for (BlockPos at : List.of(trail, well)) h.assertTrue(Digs.brushOut(h, at, p), "brushing did not complete at " + at);
        } finally {
            for (BlockPos at : List.of(trail, well)) {
                Odds.clear(PreviousTenants.KIND, h.absolutePos(at));
                Odds.clear(FossilRecord.KIND, h.absolutePos(at));
            }
        }
        List<ItemEntity> found = records(h, h.absolutePos(trail).above(), 0.5);
        h.assertTrue(found.size() == 1, found.size() + " records beside the trail ruins' find");
        int n = FragmentItem.number(found.get(0).getItem());
        h.assertTrue(n >= 1 && n <= PreviousTenants.FRAGMENTS, "the record's number " + n);
        h.assertTrue(h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(trail).above()).inflate(0.5),
                i -> !i.getItem().is(ArchiveRegistry.PERSONNEL_RECORD.get())).size() == 1, "the vanilla find did not drop beside it");
        h.assertTrue(records(h, h.absolutePos(well).above(), 0.5).isEmpty(), "a record outside trail ruins");
        h.assertTrue(SawTableGameTests.earned(h, p, PreviousTenants.PRIOR_ART), "no Prior Art for the finder");
        SawTableGameTests.done(h, p);
    }

    /** A find is one its finder has not read while there is one; when all twelve are read, any (duplicates are paper). */
    @GameTest(template = "platform")
    public static void aFindPrefersAnUnreadRecord(GameTestHelper h) {
        ServerPlayer p = player(h, AT);
        for (int n = 1; n <= PreviousTenants.FRAGMENTS; n++) if (n != 7) mark(p, n);
        RandomSource random = RandomSource.create(3L);
        for (int i = 0; i < 50; i++) h.assertValueEqual(PreviousTenants.pick(p, random), 7, "the one unread record");
        mark(p, 7);
        boolean[] seen = new boolean[PreviousTenants.FRAGMENTS + 1];
        for (int i = 0; i < 600; i++) seen[PreviousTenants.pick(p, random)] = true;
        for (int n = 1; n <= PreviousTenants.FRAGMENTS; n++) h.assertTrue(seen[n], "with all read, fragment " + n + " never came");
        SawTableGameTests.done(h, p);
    }

    private static void mark(Player p, int n) {
        CompoundTag kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        kept.putInt(PreviousTenants.READ, kept.getInt(PreviousTenants.READ) | 1 << (n - 1));
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
    }

    /** The guarantee belongs to the excavator. Finds from either method start a new count. */
    @GameTest(template = "platform")
    public static void anUnfinishedFileCannotMissForever(GameTestHelper h) {
        ServerPlayer p = player(h, AT.east(4)), q = player(h, AT.east(5));
        BlockPos spot = h.absolutePos(AT);
        Vec3 drop = Vec3.atCenterOf(spot.above());
        Runnable restore = ruinAt(h.getLevel(), spot, new BoundingBox(spot));
        Odds.force(PreviousTenants.KIND, spot, false);
        Odds.force(PreviousTenants.DIG_KIND, spot, false);
        try {
            for (int i = 0; i < 18; i++) {
                Digs.gravel(h, AT, "trail_ruins_common");
                h.assertTrue(Digs.brushOut(h, AT, p), "unfinished brush " + i);
            }
            PreviousTenants.dug(h.getLevel(), spot, drop, q);
            h.assertTrue(records(h, spot.above(), 1).isEmpty(), "an unrelated dig inherited earlier searches");
            PreviousTenants.dug(h.getLevel(), spot, drop, p);
            h.assertValueEqual(records(h, spot.above(), 1).size(), 1, "a dig did not count as two brushings");
            Advance.grant(p, "branch_brushed");
            for (int i = 0; i < 4; i++) PreviousTenants.dug(h.getLevel(), spot, drop, p);
            h.assertValueEqual(records(h, spot.above(), 1).size(), 1, "the guarantee did not reset");
            PreviousTenants.dug(h.getLevel(), spot, drop, p);
            h.assertValueEqual(records(h, spot.above(), 1).size(), 2, "no record on the fifth forwarded dig");
            for (int i = 0; i < 4; i++) PreviousTenants.dug(h.getLevel(), spot, drop, q);
            h.assertValueEqual(records(h, spot.above(), 1).size(), 2, "a colleague inherited the forwarding address");
            Odds.force(PreviousTenants.DIG_KIND, spot, true);
            PreviousTenants.dug(h.getLevel(), spot, drop, q);
            Odds.force(PreviousTenants.DIG_KIND, spot, false);
            for (int i = 0; i < 9; i++) PreviousTenants.dug(h.getLevel(), spot, drop, q);
            h.assertValueEqual(records(h, spot.above(), 1).size(), 3, "an early find did not restart the count");
            PreviousTenants.dug(h.getLevel(), spot, drop, q);
            h.assertValueEqual(records(h, spot.above(), 1).size(), 4, "no record on the tenth ordinary dig");
        } finally {
            Odds.clear(PreviousTenants.KIND, spot);
            Odds.clear(PreviousTenants.DIG_KIND, spot);
            restore.run();
        }
        SawTableGameTests.done(h, p, q);
    }

    // --- reading -----------------------------------------------------------------------------------------------------

    /** Read once: filed for that reader alone, its page unlocked, Prior Art, DOLORES; read again: paper. Kept through a save. */
    @GameTest(template = "platform")
    public static void readingFilesItForTheReaderAlone(GameTestHelper h) {
        ServerPlayer p = player(h, AT), q = player(h, AT.east(2));
        h.assertValueEqual(PreviousTenants.count(p), 0, "a new player's records");
        ItemStack record = FragmentItem.numbered(9);
        h.assertTrue(record.getItem().getName(record).getString().contains("9"), "the record's name has no number");
        p.setItemInHand(InteractionHand.MAIN_HAND, record);
        record.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertTrue(PreviousTenants.has(p, 9) && PreviousTenants.count(p) == 1, "Fragment 9 was not filed");
        h.assertFalse(PreviousTenants.has(q, 9), "another player had it filed too");
        h.assertTrue(record.getCount() == 1, "reading used the record up");
        h.assertTrue(SawTableGameTests.earned(h, p, PreviousTenants.page(9)), "the page's advancement was not earned");
        h.assertFalse(SawTableGameTests.earned(h, p, PreviousTenants.page(8)), "another page was unlocked");
        h.assertTrue(SawTableGameTests.earned(h, p, PreviousTenants.PRIOR_ART), "no Prior Art for reading one");
        h.assertTrue(Memos.told(p, Memos.Memo.DORIS_FIRST) == 1, "DOLORES said nothing of the first record");
        h.assertFalse(PreviousTenants.read(p, 9), "a second reading filed it again");
        h.assertValueEqual(PreviousTenants.count(p), 1, "records after a duplicate");
        // kept with the saved player (the part of their data that survives death), and read back
        CompoundTag saved = p.saveWithoutId(new CompoundTag());
        Player back = h.makeMockPlayer(GameType.SURVIVAL);
        back.load(saved);
        h.assertTrue(PreviousTenants.has(back, 9) && PreviousTenants.count(back) == 1, "the record was not read back from the save");
        // each page's advancement has no display: never on the advancement screen
        for (int n = 1; n <= PreviousTenants.FRAGMENTS; n++) {
            AdvancementHolder page = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(PreviousTenants.page(n)));
            h.assertTrue(page != null && page.value().display().isEmpty(), "fragment " + n + "'s page advancement is missing or shown");
        }
        SawTableGameTests.done(h, p, q);
    }

    /** Company History at the twelfth, not before; DOLORES on the twelfth. */
    @GameTest(template = "platform")
    public static void companyHistoryAtTwelve(GameTestHelper h) {
        ServerPlayer p = player(h, AT);
        for (int n = 1; n < PreviousTenants.FRAGMENTS; n++) h.assertTrue(PreviousTenants.read(p, n), "fragment " + n + " was not new");
        h.assertFalse(SawTableGameTests.earned(h, p, PreviousTenants.COMPANY_HISTORY), "Company History at eleven");
        h.assertTrue(Memos.told(p, Memos.Memo.DORIS_FILE) == 0, "DOLORES on DORIS's file at eleven");
        int originalBooks = p.getInventory().countItem(Items.WRITTEN_BOOK);
        h.assertTrue(PreviousTenants.read(p, PreviousTenants.FRAGMENTS), "the twelfth was not new");
        h.assertValueEqual(p.getInventory().countItem(Items.WRITTEN_BOOK), originalBooks + 1, "no signed copy");
        var copy = p.getInventory().items.stream().filter(s -> s.is(Items.WRITTEN_BOOK))
                .map(s -> s.get(DataComponents.WRITTEN_BOOK_CONTENT))
                .filter(b -> b != null && "DORIS".equals(b.author())).findFirst().orElseThrow();
        h.assertValueEqual(copy.pages().size(), 14, "missing pages in the complete file");
        for (int i = 0; i < 14; i++) {
            String key = i == 13 ? "doris.headinajar.transfer" : i == 12 ? "doris.headinajar.return" : PreviousTenants.text(i + 1);
            var page = copy.pages().get(i).raw();
            h.assertTrue(page.getSiblings().stream().anyMatch(c -> c.getContents() instanceof TranslatableContents tr
                    && tr.getKey().equals(key)), "missing translated page " + key);
        }
        PreviousTenants.read(p, 1);
        p.setShiftKeyDown(true);
        PreviousTenants.read(p, 5);
        p.setShiftKeyDown(false);
        h.assertValueEqual(p.getInventory().countItem(Items.WRITTEN_BOOK), originalBooks + 1, "a replay printed a second copy");
        h.assertTrue(SawTableGameTests.earned(h, p, PreviousTenants.COMPANY_HISTORY), "no Company History at twelve");
        h.assertTrue(Memos.told(p, Memos.Memo.DORIS_FILE) == 1, "DOLORES said nothing at twelve");
        SawTableGameTests.done(h, p);
    }

    @GameTest(template = "platform")
    public static void theSignedCopySurvivesAFullInventory(GameTestHelper h) {
        ServerPlayer p = player(h, AT);
        for (int n = 1; n < PreviousTenants.FRAGMENTS; n++) mark(p, n);
        for (int i = 0; i < p.getInventory().items.size(); i++) p.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
        PreviousTenants.read(p, 12);
        h.assertValueEqual(p.getInventory().countItem(Items.DIRT), 36 * 64, "the copy replaced a player's supplies");
        var dropped = h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(2), e -> {
            var book = e.getItem().get(DataComponents.WRITTEN_BOOK_CONTENT);
            return book != null && "DORIS".equals(book.author());
        });
        h.assertValueEqual(dropped.size(), 1, "the original failed to drop");
        SawTableGameTests.done(h, p);
    }

    /** A record with no number (a creative tab's bare one) is refused with its line, never read. */
    @GameTest(template = "platform")
    public static void aBlankRecordIsRefused(GameTestHelper h) {
        ServerPlayer p = player(h, AT);
        ItemStack blank = new ItemStack(ArchiveRegistry.PERSONNEL_RECORD.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, blank);
        blank.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertValueEqual(Refusals.lastDelivered(p), "fragment.blank", "a blank record");
        h.assertValueEqual(PreviousTenants.count(p), 0, "records after a blank");
        SawTableGameTests.done(h, p);
    }

    // --- the sniffer host's dig ----------------------------------------------------------------------------------

    private static final BlockPos HOST_AT = new BlockPos(7, 2, 3);
    /** A spawned sniffer is not on the ground on its first ticks (as SnifferHostGameTests waits). */
    private static final int LAND = 10;

    private static Sniffer host(GameTestHelper h, ServerPlayer sawyer) {
        Sniffer s = h.spawn(EntityType.SNIFFER, HOST_AT);
        s.setHealth(1);
        h.assertTrue(SurgicalSawItem.saw(sawyer, new ItemStack(ModRegistry.SURGICAL_SAW.get()), s, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME,
                "setup: the saw failed on the sniffer");
        s.setHealth(s.getMaxHealth());
        s.setYRot(0);
        s.setYBodyRot(0);
        s.setYHeadRot(0);
        s.setXRot(0);
        Hosts.data(s).sync = 60;
        return s;
    }

    /**
     * A trail ruin's start whose pieces fill {@code box}, written into the chunk holding {@code at} as worldgen writes one:
     * the start in that chunk, a reference to it in every chunk its bounds touch. The runnable puts the chunks back.
     */
    private static Runnable ruinAt(ServerLevel level, BlockPos at, BoundingBox box) {
        Structure ruins = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(BuiltinStructures.TRAIL_RUINS);
        StructurePiece piece = new StructurePiece(StructurePieceType.JIGSAW, 0, box) {
            @Override
            protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
            }

            @Override
            public void postProcess(WorldGenLevel world, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox bounds,
                                    ChunkPos chunkPos, BlockPos pivot) {
            }
        };
        LevelChunk home = level.getChunkAt(at);
        StructureStart start = new StructureStart(ruins, home.getPos(), 0, new PiecesContainer(List.of(piece)));
        BoundingBox bounds = start.getBoundingBox();
        List<Runnable> undo = new java.util.ArrayList<>();
        for (int cx = bounds.minX() >> 4; cx <= bounds.maxX() >> 4; cx++) {
            for (int cz = bounds.minZ() >> 4; cz <= bounds.maxZ() >> 4; cz++) {
                LevelChunk chunk = level.getChunk(cx, cz);
                Map<Structure, StructureStart> starts = new HashMap<>(chunk.getAllStarts());
                Map<Structure, LongSet> refs = new HashMap<>();
                chunk.getAllReferences().forEach((s, set) -> refs.put(s, new LongOpenHashSet(set)));
                undo.add(() -> {
                    chunk.setAllStarts(starts);
                    chunk.setAllReferences(refs);
                });
                if (chunk == home) chunk.setStartForStructure(ruins, start);
                chunk.addReferenceForStructure(ruins, home.getPos().toLong());
            }
        }
        return () -> undo.forEach(Runnable::run);
    }

    /**
     * Inside a trail ruin's bounds, a forced dig turns up a record. The ruin's pieces lie 14 blocks under the grass; vanilla
     * grows a buried structure's box by 12 every way, so its bounds reach to 2 under the dig, within {@code ABOVE}.
     */
    @GameTest(template = "platform", timeoutTicks = 200)
    public static void aSnifferHostDigsUpARecordInATrailRuin(GameTestHelper h) {
        ServerPlayer p = player(h, new BlockPos(2, 2, 2));
        Sniffer s = host(h, p);
        h.runAfterDelay(LAND, () -> {
            BlockPos spot = SnifferDig.spot(s).immutable();
            h.getLevel().setBlockAndUpdate(spot, Blocks.GRASS_BLOCK.defaultBlockState());
            BoundingBox box = new BoundingBox(spot.getX() - 3, spot.getY() - 30, spot.getZ() - 3, spot.getX() + 3, spot.getY() - 14, spot.getZ() + 3);
            Runnable restore = ruinAt(h.getLevel(), spot, box);
            h.assertTrue(PreviousTenants.inTrailRuins(h.getLevel(), spot), "the dig spot is not inside the ruin");
            h.assertTrue(PreviousTenants.inTrailRuins(h.getLevel(), spot.east(14)), "the ruin's bounds are not vanilla's (12 round its pieces)");
            h.assertFalse(PreviousTenants.inTrailRuins(h.getLevel(), spot.east(16)), "a spot past the ruin's bounds counts as inside");
            h.assertFalse(PreviousTenants.inTrailRuins(h.getLevel(), spot.above(PreviousTenants.ABOVE + 3)), "a spot high over the ruin counts as inside");
            Odds.force(PreviousTenants.DIG_KIND, spot, true);
            h.assertTrue(HostAbilities.use(p, s, false), "Dig refused: " + Refusals.lastDelivered(p));
            h.runAfterDelay(SnifferDig.SEED_AT + 4, () -> {
                Odds.clear(PreviousTenants.DIG_KIND, spot);
                restore.run();
                h.assertTrue(records(h, spot, 2.5).size() == 1, "no record from a dig inside a trail ruin");
                h.assertTrue(SawTableGameTests.earned(h, p, PreviousTenants.PRIOR_ART), "no Prior Art for the pilot");
                SnifferDig.stop(s);
                SawTableGameTests.done(h, p);
            });
        });
    }

    /** Outside any trail ruin, the same forced dig turns up nothing but the seed. */
    @GameTest(template = "platform", timeoutTicks = 200)
    public static void aSnifferHostOutsideARuinFindsNoRecord(GameTestHelper h) {
        ServerPlayer p = player(h, new BlockPos(2, 2, 2));
        Sniffer s = host(h, p);
        h.runAfterDelay(LAND, () -> {
            BlockPos spot = SnifferDig.spot(s).immutable();
            h.getLevel().setBlockAndUpdate(spot, Blocks.GRASS_BLOCK.defaultBlockState());
            h.assertFalse(PreviousTenants.inTrailRuins(h.getLevel(), spot), "the test platform is inside a trail ruin");
            Odds.force(PreviousTenants.DIG_KIND, spot, true);
            h.assertTrue(HostAbilities.use(p, s, false), "Dig refused: " + Refusals.lastDelivered(p));
            h.runAfterDelay(SnifferDig.SEED_AT + 4, () -> {
                Odds.clear(PreviousTenants.DIG_KIND, spot);
                h.assertTrue(records(h, spot, 2.5).isEmpty(), "a record from a dig outside any ruin");
                SnifferDig.stop(s);
                SawTableGameTests.done(h, p);
            });
        });
    }
}
