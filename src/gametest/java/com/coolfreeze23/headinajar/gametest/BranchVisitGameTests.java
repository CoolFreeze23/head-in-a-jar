package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.heritage.BranchMap;
import com.coolfreeze23.headinajar.heritage.TrainingModelBlock;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.heritage.FragmentItem;
import com.coolfreeze23.headinajar.heritage.PreviousTenants;
import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import io.netty.channel.embedded.EmbeddedChannel;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.coolfreeze23.headinajar.gametest.SawTableGameTests.earned;

/** Visit the shipped NBT pieces on site34. Its grass at helper y=4 leaves room for both roofs. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class BranchVisitGameTests {
    private record Branch(String name, BlockPos origin, BlockPos barrel, BlockPos gravel, Direction approach) {}

    private static final Branch OFFICE = new Branch("field_office", new BlockPos(4, 4, 10),
            new BlockPos(9, 1, 7), new BlockPos(3, 1, 7), Direction.NORTH);
    private static final Branch KIOSK = new Branch("returns_kiosk", new BlockPos(21, 4, 12),
            new BlockPos(5, 1, 3), new BlockPos(1, 1, 2), Direction.WEST);

    @GameTest(template = "site34")
    public static void tryEveryOfficeModelWithoutSpendingTheSample(GameTestHelper h) {
        for (var room : TrainingModelBlock.Room.values()) {
            String name = room == TrainingModelBlock.Room.CLINIC ? "field_office" : "field_office_" + room.getSerializedName();
            place(h, new Branch(name, OFFICE.origin, OFFICE.barrel, OFFICE.gravel, OFFICE.approach));
            BlockPos desk = OFFICE.origin.offset(6, 2, 7);
            var state = h.getBlockState(desk);
            h.assertTrue(state.is(ModRegistry.TRAINING_MODEL.get()) && state.getValue(TrainingModelBlock.ROOM) == room,
                    "Missing model in " + name);
            h.assertTrue(h.getBlockEntity(OFFICE.origin.offset(6, 3, 8)) instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign
                    && !sign.getFrontText().getMessage(0, false).getString().isBlank(), "Missing plaque in " + name);
            h.assertBlockPresent(Blocks.BARREL, OFFICE.origin.offset(OFFICE.barrel));
            var player = h.makeMockServerPlayerInLevel();
            try {
                stand(h, player, desk.north(2).below());
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
                h.useBlock(desk, player);
                h.assertFalse(earned(h, player, "paid_training"), "Wrong sample awarded " + name);
                ItemStack sample = new ItemStack(switch (room) {
                    case CLINIC -> Items.ROTTEN_FLESH;
                    case CANTEEN -> WorkRegistry.STAFF_LANYARD.get();
                    case RESEARCH -> ModRegistry.SYRINGE.get();
                    case GARAGE -> ModRegistry.SERVO.get();
                    case CONTAINMENT -> ModRegistry.LIFE_SUPPORT_JAR.get();
                });
                player.setItemInHand(InteractionHand.MAIN_HAND, sample.copy());
                h.useBlock(desk, player);
                h.assertTrue(earned(h, player, "paid_training"), "The display did not recognise " + name);
                h.assertTrue(ItemStack.matches(sample, player.getMainHandItem()), "Lost the sample in " + name);
                var drops = Block.getDrops(state, h.getLevel(), h.absolutePos(desk), null);
                h.assertTrue(drops.size() == 1 && drops.getFirst().is(ModRegistry.NEURO_COPPER_WIRE.get()),
                        "Unexpected salvage in " + name);
            } finally {
                player.server.getPlayerList().remove(player);
            }
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void onlyMasterCartographersSellBranchMaps(GameTestHelper h) {
        int maps = 0;
        for (var trades : net.minecraft.world.entity.npc.VillagerTrades.TRADES.entrySet()) {
            for (var tier : trades.getValue().int2ObjectEntrySet()) {
                for (var listing : tier.getValue()) {
                    if (!(listing instanceof BranchMap)) continue;
                    h.assertTrue(trades.getKey() == net.minecraft.world.entity.npc.VillagerProfession.CARTOGRAPHER
                            && tier.getIntKey() == 5, "branch map displaced a lower trade");
                    ++maps;
                }
            }
        }
        h.assertValueEqual(maps, 1, "missing or duplicate branch map listing");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void mapPinsSurviveMapEdges(GameTestHelper h) {
        // This office starts on the northern edge of the map on seed 314159.
        for (BlockPos start : List.of(new BlockPos(-176, 68, 448), new BlockPos(-64, 0, -64),
                new BlockPos(448, 0, 448), new BlockPos(-576, 0, -576), new BlockPos(432, 0, 432))) {
            BlockPos pin = BranchMap.marker(start);
            h.assertTrue(new net.minecraft.world.level.ChunkPos(pin).equals(new net.minecraft.world.level.ChunkPos(start)),
                    "pin moved away from its branch");
            var map = net.minecraft.world.level.saveddata.maps.MapItemSavedData.createFresh(
                    pin.getX(), pin.getZ(), (byte) 2, true, true, h.getLevel().dimension());
            map.addDecoration(net.minecraft.world.level.saveddata.maps.MapDecorationTypes.CYAN_BANNER,
                    h.getLevel(), "+", pin.getX(), pin.getZ(), 180, null);
            h.assertTrue(map.getDecorations().iterator().hasNext(), "missing branch marker at " + start);
        }
        h.succeed();
    }

    private static void place(GameTestHelper h, Branch site) {
        var level = h.getLevel();
        var template = level.getStructureManager().get(HeadInAJar.id(site.name)).orElseThrow();
        BlockPos base = h.absolutePos(site.origin);
        var settings = new StructurePlaceSettings().setRotation(h.getTestRotation())
                .setBoundingBox(BoundingBox.fromCorners(h.absolutePos(new BlockPos(1, 1, 1)),
                        h.absolutePos(new BlockPos(32, 17, 32))));
        var processors = level.registryAccess().registryOrThrow(Registries.PROCESSOR_LIST)
                .getOrThrow(ResourceKey.create(Registries.PROCESSOR_LIST, HeadInAJar.id("branch_foundation")));
        processors.list().forEach(settings::addProcessor);
        h.assertTrue(template.placeInWorld(level, base, base, settings, level.random, Block.UPDATE_CLIENTS),
                "failed to place " + site.name);
    }

    private static void stand(GameTestHelper h, ServerPlayer p, BlockPos feet) {
        h.assertTrue(h.getBlockState(feet).isAir() && h.getBlockState(feet.above()).isAir(),
                "no standing room at " + feet);
        Vec3 v = Vec3.atBottomCenterOf(h.absolutePos(feet));
        p.moveTo(v.x, v.y, v.z, 0, 0);
    }

    private static void labelled(GameTestHelper h, ItemStack stack, String key) {
        Component name = stack.get(DataComponents.ITEM_NAME);
        h.assertTrue(name != null && name.getContents() instanceof TranslatableContents title
                && title.getKey().equals("branch.headinajar." + key), "wrong label on " + stack);
        h.assertValueEqual(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines().size(), stack.is(Items.PAPER) ? 3 : 2, key + " clues");
    }

    /** Open as a player before reading any slots. A premature getItem would roll the table without a visitor. */
    private static void collectSupplies(GameTestHelper h, ServerPlayer p, Branch site) {
        BlockPos at = site.origin.offset(site.barrel);
        stand(h, p, at.north());
        h.assertBlockPresent(Blocks.BARREL, at);
        BarrelBlockEntity barrel = h.getBlockEntity(at);
        h.assertTrue(barrel.getLootTable() != null && barrel.getLootTable().location().equals(HeadInAJar.id("chests/" + site.name)),
                "missing or wrong loot table in " + site.name);
        h.assertTrue(!earned(h, p, "branch"), "branch awarded before opening " + site.name);
        h.useBlock(at, p);
        h.assertTrue(h.getBlockState(at).getValue(BarrelBlock.OPEN), "could not open " + site.name);
        h.assertTrue(earned(h, p, "branch"), "opening " + site.name + " did not count");
        // The client uses the chair unlock to retire its one-line steel hint, even when this opened the tab.
        h.assertFalse(p.getRecipeBook().contains(HeadInAJar.id("separation_chair")),
                "Visiting " + site.name + " skipped the first steel clue");
        h.assertValueEqual(barrel.countItem(ModRegistry.SURGICAL_STEEL_BLEND.get()), 1, "steel blend");
        h.assertValueEqual(barrel.countItem(Items.PAPER), 1, "branch slip");
        h.assertValueEqual(barrel.countItem(Items.BRUSH), 1, "brush");
        int steel = barrel.countItem(Items.BONE_MEAL) + barrel.countItem(Items.COAL) + barrel.countItem(Items.RAW_IRON);
        int wiring = barrel.countItem(Items.COPPER_INGOT) + barrel.countItem(Items.REDSTONE);
        h.assertTrue(steel >= 1 && steel <= 4 && wiring >= 1 && wiring <= 4, "missing or excessive repair supplies");
        h.assertValueEqual(barrel.countItem(Items.AMETHYST_SHARD), site == OFFICE ? 4 : 0, "office optics");
        h.assertValueEqual(barrel.countItem(Items.SLIME_BALL), site == KIOSK ? 2 : 0, "kiosk seals");
        int packaging = barrel.countItem(Items.LEATHER);
        if (site == OFFICE) {
            h.assertValueEqual(barrel.countItem(Items.CHARCOAL), 1, "no starter fuel for the office furnace");
            h.assertTrue(h.getBlockState(site.origin.offset(10, 1, 8)).is(Blocks.FURNACE), "missing office stove");
            h.assertTrue(h.getBlockState(site.origin.offset(7, 1, 4)).is(Blocks.CRAFTING_TABLE), "missing desk");
            packaging += barrel.countItem(Items.GLASS) + barrel.countItem(Items.GLASS_BOTTLE);
            h.assertTrue(barrel.countItem(Items.ROTTEN_FLESH) >= 2 && barrel.countItem(Items.ROTTEN_FLESH) <= 3, "office fuel");
        } else {
            packaging += barrel.countItem(Items.STRING) + barrel.countItem(Items.WHITE_WOOL);
            int saline = barrel.countItem(Items.SUGAR) + barrel.countItem(Items.KELP);
            h.assertTrue(saline >= 1 && saline <= 2, "kiosk saline supplies");
        }
        h.assertTrue(packaging >= 1 && packaging <= 3, "missing or excessive packing materials");
        for (int i = 0; i < barrel.getContainerSize(); i++) {
            ItemStack stack = barrel.getItem(i);
            if (stack.is(Items.PAPER)) labelled(h, stack, site.name);
            if (stack.is(Items.BRUSH)) {
                h.assertTrue(stack.getMaxDamage() > stack.getDamageValue(), "unusable brush");
                p.setItemInHand(InteractionHand.MAIN_HAND, barrel.removeItem(i, 1));
            }
        }
        p.closeContainer();
        odds(h, p, false);
    }

    private static void odds(GameTestHelper h, ServerPlayer p, boolean filed) {
        h.assertValueEqual(earned(h, p, "forwarding_address"), filed, "Change of Address");
        h.assertValueEqual(PreviousTenants.brushOdds(p), filed ? 10 : 20, "trail ruins brushing denominator");
        h.assertValueEqual(PreviousTenants.digOdds(p), filed ? 5 : 10, "sniffer dig denominator");
    }

    private static ItemEntity excavate(GameTestHelper h, ServerPlayer p, Branch site) {
        BlockPos at = site.origin.offset(site.gravel);
        stand(h, p, at.relative(site.approach));
        h.assertBlockPresent(Blocks.COARSE_DIRT, at.below());
        h.assertBlockPresent(Blocks.SUSPICIOUS_GRAVEL, at);
        h.assertTrue(h.getBlockState(at.above()).isAir(), "covered gravel at " + site.name);
        h.assertTrue(Digs.brushOut(h, at, p), "brush failed at " + site.name);
        h.assertBlockPresent(Blocks.GRAVEL, at);
        List<ItemEntity> finds = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at.above())));
        h.assertValueEqual(finds.size(), 1, "branch finds at " + site.name);
        ItemStack standard = finds.getFirst().getItem();
        h.assertTrue(standard.is(Items.CYAN_BANNER) && standard.getCount() == 1, "missing branch standard");
        labelled(h, standard, "standard");
        h.assertValueEqual(standard.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().size(),
                5, "standard pattern layers");
        h.assertTrue(earned(h, p, "branch"), "no branch visit for the excavator");
        odds(h, p, true);
        return finds.getFirst();
    }

    /** Reproduce the seven-block air gap measured under the west edge of a natural kiosk on seed 314159. */
    @GameTest(template = "site34")
    public static void branchFootingsFollowGroundButLeaveDeepVoidsAndContainersAlone(GameTestHelper h) {
        Branch raised = new Branch(KIOSK.name, KIOSK.origin.above(7), KIOSK.barrel, KIOSK.gravel, KIOSK.approach);
        BlockPos ledge = raised.origin.south(2);
        BlockPos chest = ledge.east();
        BlockPos ravine = ledge.east(2);
        BlockPos shallow = ledge.east(3);
        for (int i = 1; i <= 9; i++) h.setBlock(ravine.below(i), Blocks.AIR);
        h.setBlock(ravine.below(10), Blocks.STONE);
        h.setBlock(chest.below(3), Blocks.BARREL);
        h.setBlock(ledge.below(7), Blocks.AIR);
        h.setBlock(ledge.below(8), Blocks.STONE);
        h.setBlock(shallow.below(2), Blocks.DIRT);
        place(h, raised);
        h.assertBlockPresent(Blocks.COBBLESTONE, ledge.below());
        for (int i = 2; i <= 6; i++) h.assertBlockPresent(Blocks.ANDESITE, ledge.below(i));
        h.assertBlockPresent(Blocks.MOSSY_COBBLESTONE, ledge.below(7));
        h.assertBlockPresent(Blocks.STONE, ledge.below(8));
        h.assertBlockPresent(Blocks.COBBLESTONE, shallow.below());
        h.assertBlockPresent(Blocks.DIRT, shallow.below(2));
        h.assertBlockPresent(Blocks.BARREL, chest.below(3));
        h.assertBlockPresent(Blocks.AIR, chest.below());
        h.assertBlockPresent(Blocks.AIR, ravine.below());
        h.assertBlockPresent(Blocks.AIR, ledge.west().below());
        h.succeed();
    }

    /** A pre-existing bank against the front and both kiosk hatches must not bury the route to the finds. */
    @GameTest(template = "site34")
    public static void hillsidesLeaveBothBranchApproachesOpen(GameTestHelper h) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 3; z++) {
                if (z != 0 && x != 0 && x != 6) continue;
                BlockPos edge = KIOSK.origin.offset(x, 0, z);
                h.setBlock(edge, Blocks.AIR);
                h.setBlock(edge.above(), Blocks.DIRT);
                h.setBlock(edge.above(2), Blocks.SNOW_BLOCK);
            }
        }
        for (int x : new int[]{3, 4, 7, 8, 9, 10}) {
            for (int z = x < 5 ? 0 : 1; z <= 1; z++) {
                for (int y = x < 5 ? 1 : 2; y <= 3; y++) h.setBlock(OFFICE.origin.offset(x, y, z), Blocks.DIRT);
            }
        }
        place(h, OFFICE);
        place(h, KIOSK);
        for (int x : new int[]{3, 4}) {
            for (int z = 0; z <= 2; z++) assertClear(h, OFFICE.origin.offset(x, 1, z));
        }
        for (int x = 7; x <= 10; x++) assertClear(h, OFFICE.origin.offset(x, 2, 1));
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= (x == 0 || x == 6 ? 3 : 0); z++) assertClear(h, KIOSK.origin.offset(x, 1, z));
        }
        for (Branch site : List.of(OFFICE, KIOSK)) {
            BlockPos gravel = site.origin.offset(site.gravel);
            h.assertBlockPresent(Blocks.COARSE_DIRT, gravel.below());
            h.assertBlockPresent(Blocks.SUSPICIOUS_GRAVEL, gravel);
            h.assertBlockPresent(Blocks.AIR, gravel.above());
            // SnowAndFreezeFeature uses MOTION_BLOCKING. Only count blocks in this piece, never the test barrier roof.
            boolean covered = false;
            for (int dy = 2; dy <= 5; dy++) {
                covered |= Heightmap.Types.MOTION_BLOCKING.isOpaque().test(h.getBlockState(gravel.above(dy)));
            }
            h.assertTrue(covered, "snow can settle on " + site.name + " gravel");
        }
        h.succeed();
    }

    private static void assertClear(GameTestHelper h, BlockPos at) {
        h.assertBlockPresent(Blocks.AIR, at);
        h.assertBlockPresent(Blocks.AIR, at.above());
        h.assertFalse(h.getBlockState(at.below()).isAir(), "missing footing or sill at " + at);
    }

    @GameTest(template = "site34")
    public static void bothBranchesSupplyVisitorsButOnlyTheExcavatorFilesOnce(GameTestHelper h) {
        place(h, OFFICE);
        place(h, KIOSK);
        ServerPlayer excavator = SawTableGameTests.player(h, new BlockPos(9, 5, 8));
        ServerPlayer visitor = SawTableGameTests.player(h, new BlockPos(23, 5, 10));
        collectSupplies(h, excavator, OFFICE);
        collectSupplies(h, visitor, KIOSK);
        ItemEntity standard = excavate(h, excavator, OFFICE);
        stand(h, visitor, OFFICE.origin.offset(OFFICE.gravel).east());
        standard.setNoPickUpDelay();
        standard.playerTouch(visitor);
        h.assertTrue(visitor.getInventory().countItem(Items.CYAN_BANNER) == 1, "visitor did not receive the souvenir");
        odds(h, visitor, false);
        excavate(h, excavator, KIOSK);
        odds(h, visitor, false);
        SawTableGameTests.done(h, excavator, visitor);
    }

    @GameTest(template = "site34")
    public static void gravelCountsEvenWhenSomeoneElseOpenedTheKiosk(GameTestHelper h) {
        place(h, KIOSK);
        ServerPlayer visitor = SawTableGameTests.player(h, new BlockPos(23, 5, 10));
        ServerPlayer latecomer = SawTableGameTests.player(h, new BlockPos(21, 5, 10));
        collectSupplies(h, visitor, KIOSK);
        h.assertTrue(!earned(h, latecomer, "branch"), "another visitor's barrel counted");
        odds(h, latecomer, false);
        latecomer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
        excavate(h, latecomer, KIOSK);
        odds(h, visitor, false);
        SawTableGameTests.done(h, visitor, latecomer);
    }

    /** Include a real pool element and start reference, as worldgen would. A pasted building alone must not count. */
    private static Runnable markStart(GameTestHelper h, Branch site) {
        var level = h.getLevel();
        var access = level.registryAccess();
        var structure = access.registryOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, HeadInAJar.id(site.name)));
        var pool = access.registryOrThrow(Registries.TEMPLATE_POOL)
                .getOrThrow(ResourceKey.create(Registries.TEMPLATE_POOL, HeadInAJar.id("branches/" + site.name)));
        var element = pool.getRandomTemplate(level.random);
        BlockPos origin = h.absolutePos(site.origin);
        var manager = level.getStructureManager();
        var rotation = h.getTestRotation();
        var bounds = element.getBoundingBox(manager, origin, rotation);
        var piece = new PoolElementStructurePiece(manager, element, origin, 1, rotation, bounds, LiquidSettings.APPLY_WATERLOGGING);
        var home = level.getChunkAt(origin);
        var starts = new HashMap<>(home.getAllStarts());
        var undo = new ArrayList<Runnable>();
        home.setStartForStructure(structure, new StructureStart(structure, home.getPos(), 0, new PiecesContainer(List.of(piece))));
        undo.add(() -> home.setAllStarts(starts));
        for (int x = bounds.minX() >> 4; x <= bounds.maxX() >> 4; x++) {
            for (int z = bounds.minZ() >> 4; z <= bounds.maxZ() >> 4; z++) {
                var chunk = level.getChunk(x, z);
                var refs = new HashMap<>(chunk.getAllReferences());
                if (refs.containsKey(structure)) refs.put(structure, new LongOpenHashSet(refs.get(structure)));
                undo.add(() -> chunk.setAllReferences(refs));
                chunk.addReferenceForStructure(structure, home.getPos().toLong());
            }
        }
        return () -> undo.forEach(Runnable::run);
    }

    private static int messages(ServerPlayer player, String key) {
        var channel = (EmbeddedChannel) player.connection.getConnection().channel();
        int count = 0;
        for (Object packet; (packet = channel.readOutbound()) != null; ) {
            if (packet instanceof ClientboundSystemChatPacket line && line.content().getContents() instanceof TranslatableContents text
                    && text.getKey().equals(key)) count++;
        }
        return count;
    }

    private static void ring(GameTestHelper h, ServerPlayer player, BlockPos button) {
        h.assertBlockPresent(Blocks.STONE_BUTTON, button);
        h.useBlock(button, player);
        h.assertTrue(h.getBlockState(button).getValue(ButtonBlock.POWERED), "service button failed");
        // Run the vanilla release tick now so no temporary structure references survive this synchronous test.
        h.getBlockState(button).tick(h.getLevel(), h.absolutePos(button), h.getLevel().random);
    }

    @GameTest(template = "site34", rotationSteps = 1)
    public static void onlyRealServiceButtonsFileThreeCallsPerListener(GameTestHelper h) {
        place(h, OFFICE);
        place(h, KIOSK);
        BlockPos front = OFFICE.origin.offset(6, 2, 1);
        h.assertTrue(h.getBlockState(front.north()).isAir(), "A porch post hides the service button from the street");
        BlockPos kiosk = KIOSK.origin.offset(2, 2, 1);
        var visitor = TestPlayers.at(h, "Caller", front.north().below());
        var colleague = TestPlayers.at(h, "Late", OFFICE.origin.offset(9, 1, 6));
        ring(h, visitor, front);
        h.assertValueEqual(PreviousTenants.count(visitor), 0, "a pasted structure issued files");
        Runnable removeOffice = markStart(h, OFFICE);
        Runnable removeKiosk = markStart(h, KIOSK);
        try {
            h.setBlock(front.west(), h.getBlockState(front));
            ring(h, visitor, front.west());
            h.assertValueEqual(PreviousTenants.count(visitor), 0, "an extra button in the same building issued files");
            h.useBlock(front, visitor);
            h.useBlock(front, visitor);
            h.assertValueEqual(PreviousTenants.count(visitor), 1, "a held button skipped the second ring");
            h.assertTrue(PreviousTenants.has(visitor, 4), "the third shelf's missed call");
            h.assertValueEqual(messages(visitor, "branch.headinajar.call.again"), 1, "no second ring prompt");
            h.getBlockState(front).tick(h.getLevel(), h.absolutePos(front), h.getLevel().random);
            ring(h, visitor, front);
            h.assertValueEqual(PreviousTenants.count(visitor), 2, "second office call");
            h.assertTrue(earned(h, visitor, "branch") && earned(h, visitor, "prior_art"), "missing visit or file credit");
            odds(h, visitor, false);
            stand(h, visitor, KIOSK.origin.offset(2, 1, 0));
            ring(h, visitor, kiosk);
            h.assertValueEqual(PreviousTenants.count(visitor), 3, "kiosk call");
            messages(visitor, "doris.headinajar.from");
            ring(h, visitor, kiosk);
            h.assertValueEqual(messages(visitor, "doris.headinajar.from"), 1, "replaying a kiosk call");
            stand(h, visitor, front.north().below());
            ring(h, visitor, front);
            h.assertValueEqual(messages(visitor, "doris.headinajar.from"), 2, "replaying both office calls");
            h.assertValueEqual(PreviousTenants.count(visitor), 3, "farmed the service button");
            h.assertValueEqual(visitor.getInventory().countItem(ArchiveRegistry.PERSONNEL_RECORD.get()), 0, "button created paper");
            h.assertValueEqual(PreviousTenants.count(colleague), 0, "a colleague inherited the calls");

            BlockPos box = OFFICE.origin.offset(OFFICE.barrel);
            BarrelBlockEntity empty = h.getBlockEntity(box);
            empty.setLootTable(null);
            empty.clearContent();
            h.useBlock(box, colleague);
            colleague.closeContainer();
            h.assertValueEqual(messages(colleague, "branch.headinajar.call.office"), 1, "empty barrel gave no lead");
            stand(h, colleague, front.north().below());
            PreviousTenants.read(colleague, 4);
            colleague.getInventory().setItem(7, FragmentItem.numbered(2));
            ring(h, colleague, front);
            ring(h, colleague, front);
            h.assertValueEqual(PreviousTenants.count(colleague), 3, "old archive did not get two different unread numbers");
            h.assertFalse(PreviousTenants.has(colleague, 2), "a call duplicated an unfiled paper in the listener's pocket");
            odds(h, colleague, false);
        } finally {
            removeKiosk.run();
            removeOffice.run();
            visitor.server.getPlayerList().remove(visitor);
            colleague.server.getPlayerList().remove(colleague);
        }
        h.succeed();
    }

    @GameTest(template = "site34")
    public static void lastUnreadRecordingClosesAnOldArchiveOnce(GameTestHelper h) {
        place(h, KIOSK);
        var player = TestPlayers.at(h, "Veteran", KIOSK.origin.offset(2, 1, 0));
        BlockPos button = KIOSK.origin.offset(2, 2, 1);
        Runnable undo = markStart(h, KIOSK);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            int books = player.getInventory().countItem(Items.WRITTEN_BOOK);
            for (int n = 1; n <= 12; n++) if (n != 7) PreviousTenants.read(player, n);
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BOOK, 2));
            ring(h, player, button);
            h.assertTrue(earned(h, player, "company_history") && PreviousTenants.has(player, 7), "the last number failed to file");
            h.assertValueEqual(messages(player, "doris.headinajar.receivers"), 1, "missing closing slip");
            h.assertValueEqual(player.getOffhandItem().getCount(), 2, "the original cost a book");
            h.assertValueEqual(player.getInventory().countItem(Items.WRITTEN_BOOK), books + 1, "no original for a last call");
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            ring(h, player, button);
            h.assertValueEqual(messages(player, "doris.headinajar.receivers"), 0, "an ordinary replay repeated the closing slip");
            h.assertValueEqual(player.getInventory().countItem(Items.WRITTEN_BOOK), books + 1, "a replay printed another copy");
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BOOK, 2));
            ring(h, player, button);
            h.assertValueEqual(player.getOffhandItem().getCount(), 2, "rebound a book with an occupied main hand");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            ring(h, player, button);
            h.assertValueEqual(player.getOffhandItem().getCount(), 1, "a replacement must cost one book");
            h.assertValueEqual(player.getInventory().countItem(Items.WRITTEN_BOOK), books + 2, "missing replacement");
        } finally {
            undo.run();
            player.server.getPlayerList().remove(player);
        }
        h.succeed();
    }
}
