package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.block.SafetyPlacardAddendumBlock;
import com.coolfreeze23.headinajar.block.SafetyPlacardBlock;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.8.3: the Safety Placard's later notices on a second block, so that no block state the 0.8.2 game numbers moves (a
 * newer game joins an older server, whose ids it takes over for every block both know). Runs with and without the
 * supplier; the induction notices join the cycle only with it. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class PlacardAddendumGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);
    private static final Direction[] FACINGS = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    /**
     * Every block of the mod in 0.8.2 and its number of block states, measured in the 0.8.2 game (the published tree,
     * {@code stateids} in the smoke client, without the supplier). A game numbers block states block by block, so a
     * newer game shows an older server's blocks right only while each of these keeps its count.
     */
    private static final Map<String, Integer> STATES_082 = new LinkedHashMap<>();

    static {
        String measured = "surgical_steel_block=1 separation_chair=4 life_support_cradle=120 galvanic_pile=24 treadmill=80 "
                + "machine_top=10368 charging_dock=24 saline_mixer=600 body_printer=120 leyden_jar=120 tesla_node=24 relay_mast=24 "
                + "relay_mast_mk2=24 signal_jammer=24 safety_placard=84 jarred_head=4 body_locker=24 assembly_gantry=24 centrifuge=24 "
                + "dna_sequencer=24 gene_splicer=288 injection_rig=384 leech_jar=96 turret_pedestal=24 employee_mount=24 "
                + "cerebral_array=120 neural_socket=24 time_clock=216 cranial_saline=16 nutrient_broth=16";
        for (String pair : measured.split(" ")) {
            String[] kv = pair.split("=");
            STATES_082.put(kv[0], Integer.parseInt(kv[1]));
        }
    }

    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
        return SawTableGameTests.player(h, at);
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        SawTableGameTests.done(h, players);
    }

    private static boolean induction() {
        return !com.coolfreeze23.headinajar.supplier.Supplier.delivered().isEmpty();
    }

    private static void use(GameTestHelper h, ServerPlayer p, BlockPos at) {
        BlockPos abs = h.absolutePos(at);
        h.getLevel().getBlockState(abs).useWithoutItem(h.getLevel(), p, new BlockHitResult(Vec3.atCenterOf(abs), Direction.SOUTH, abs, false));
    }

    /** Every 0.8.2 block keeps its number of states, and the placard its 84 in 0.8.2's order, one after another. */
    @GameTest(template = "platform")
    public static void noBlockStateOf082Moves(GameTestHelper h) {
        List<String> moved = new ArrayList<>();
        STATES_082.forEach((path, count) -> {
            Block b = BuiltInRegistries.BLOCK.getOptional(HeadInAJar.id(path)).orElse(null);
            if (b == null) moved.add(path + " is gone");
            else if (b.getStateDefinition().getPossibleStates().size() != count) {
                moved.add(path + " has " + b.getStateDefinition().getPossibleStates().size() + " states, not " + count);
            }
        });
        h.assertTrue(moved.isEmpty(), "block states moved: " + moved);
        // the placard: facing north, south, west, east, each with notices 0..20, numbered in that order (as 0.8.2's
        // game numbered them: headinajar:safety_placard[facing=north,notice=0] first, [facing=south,notice=0] 22nd)
        var states = ModRegistry.SAFETY_PLACARD.get().getStateDefinition().getPossibleStates();
        h.assertValueEqual(states.size(), 84, "the placard's states");
        int first = Block.BLOCK_STATE_REGISTRY.getId(states.get(0));
        for (int i = 0; i < states.size(); i++) {
            BlockState s = states.get(i);
            h.assertValueEqual(s.getValue(SafetyPlacardBlock.FACING), FACINGS[i / 21], "the facing of state " + i);
            h.assertValueEqual(s.getValue(SafetyPlacardBlock.NOTICE), i % 21, "the notice of state " + i);
            h.assertValueEqual(Block.BLOCK_STATE_REGISTRY.getId(s) - first, i, "the id of " + s);
        }
        h.assertValueEqual(SafetyPlacardBlock.NOTICE.getPossibleValues().size(), 21, "the placard's notice property (0..20 since 0.6.2)");
        h.assertValueEqual(ModRegistry.SAFETY_PLACARD.get().defaultBlockState(), states.get(0), "the placard's default state");
        h.succeed();
    }

    /**
     * The cycle runs from 20 onto the addendum's 21, 22 and 23, the induction notices with new arrivals, then (0.8.4, in
     * every game) the copper notices 27, 28 and 29, then back to 0.
     */
    @GameTest(template = "platform")
    public static void theCycleRunsOntoTheAddendumAndBack(GameTestHelper h) {
        h.assertValueEqual(SafetyPlacardBlock.next(20), 21, "after notice 20");
        h.assertValueEqual(SafetyPlacardBlock.next(21), 22, "after notice 21");
        h.assertValueEqual(SafetyPlacardBlock.next(22), 23, "after notice 22");
        h.assertValueEqual(SafetyPlacardBlock.next(23), induction() ? 24 : 27, "after notice 23");
        if (induction()) {
            h.assertValueEqual(SafetyPlacardBlock.next(24), 25, "after notice 24");
            h.assertValueEqual(SafetyPlacardBlock.next(26), 27, "after notice 26");
        } else {
            h.assertValueEqual(SafetyPlacardBlock.next(24), 0, "an induction notice set by command, with no new arrivals");
        }
        h.assertValueEqual(SafetyPlacardBlock.next(27), 28, "after notice 27");
        h.assertValueEqual(SafetyPlacardBlock.next(28), 29, "after notice 28");
        h.assertValueEqual(SafetyPlacardBlock.next(29), 0, "after notice 29, the last");
        h.assertValueEqual(SafetyPlacardBlock.next(30), 0, "a notice not shipped, set by command");
        h.assertValueEqual(SafetyPlacardBlock.cycle().length, induction() ? 30 : 27, "the cycle's length");
        // real uses: 20 on the placard turns to 21 on the addendum, facing as it did; the cycle's last turns to 0
        BlockPos at = FLOOR;
        h.setBlock(at.north(), Blocks.STONE);
        h.setBlock(at, SafetyPlacardBlock.withNotice(ModRegistry.SAFETY_PLACARD.get().defaultBlockState().setValue(SafetyPlacardBlock.FACING, Direction.SOUTH), 20));
        ServerPlayer p = player(h, FLOOR.south(2));
        use(h, p, at);
        BlockState now = h.getBlockState(at);
        h.assertTrue(now.is(ModRegistry.SAFETY_PLACARD_ADDENDUM.get()), "a use on notice 20 did not put up the addendum: " + now);
        h.assertValueEqual(SafetyPlacardBlock.notice(now), 21, "the notice after 20");
        h.assertValueEqual(now.getValue(SafetyPlacardBlock.FACING), Direction.SOUTH, "the addendum's facing");
        use(h, p, at);
        h.assertValueEqual(SafetyPlacardBlock.notice(h.getBlockState(at)), 22, "the notice after 21");
        int[] cycle = SafetyPlacardBlock.cycle();
        h.setBlock(at, SafetyPlacardBlock.withNotice(h.getBlockState(at), cycle[cycle.length - 1]));
        use(h, p, at);
        now = h.getBlockState(at);
        h.assertTrue(now.is(ModRegistry.SAFETY_PLACARD.get()), "the cycle's last did not go back to the placard: " + now);
        h.assertValueEqual(SafetyPlacardBlock.notice(now), 0, "the notice after the last");
        h.assertValueEqual(now.getValue(SafetyPlacardBlock.FACING), Direction.SOUTH, "the placard's facing");
        done(h, p);
    }

    /** The addendum is the Safety Placard in all but its id: name, item, drop, tool, a jar's press; every shipped notice has its line. */
    @GameTest(template = "platform")
    public static void theAddendumIsASafetyPlacard(GameTestHelper h) {
        SafetyPlacardAddendumBlock a = ModRegistry.SAFETY_PLACARD_ADDENDUM.get();
        h.assertValueEqual(a.getDescriptionId(), ModRegistry.SAFETY_PLACARD.get().getDescriptionId(), "the addendum's name");
        h.assertValueEqual(SafetyPlacardAddendumBlock.NOTICE.getPossibleValues().size(), 32, "the addendum's notices (21..52)");
        h.assertValueEqual(SafetyPlacardBlock.notice(a.defaultBlockState()), 21, "the addendum's first notice");
        h.assertTrue(BuiltInRegistries.ITEM.getOptional(HeadInAJar.id("safety_placard_addendum")).isEmpty(), "the addendum has an item of its own");
        BlockPos at = FLOOR;
        h.setBlock(at.north(), Blocks.STONE);
        BlockState state = SafetyPlacardBlock.withNotice(a.defaultBlockState().setValue(SafetyPlacardBlock.FACING, Direction.SOUTH), 22);
        h.setBlock(at, state);
        BlockPos abs = h.absolutePos(at);
        ItemStack picked = a.getCloneItemStack(h.getLevel(), abs, state);
        h.assertTrue(picked.is(ModRegistry.SAFETY_PLACARD_ITEM.get()), "pick block gives " + picked);
        List<ItemStack> drops = Block.getDrops(state, h.getLevel(), abs, null);
        h.assertTrue(drops.size() == 1 && drops.get(0).is(ModRegistry.SAFETY_PLACARD_ITEM.get()) && drops.get(0).getCount() == 1,
                "the addendum drops " + drops);
        h.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE), "a pickaxe does not mine the addendum");
        h.assertTrue(state.is(TagKey.create(Registries.BLOCK, HeadInAJar.id("head_operable"))), "a jar cannot press the addendum");
        for (int n = 21; n <= 29; n++) {
            h.assertTrue(Language.getInstance().has("placard.headinajar." + n), "the line of notice " + n);
        }
        // it hangs as the placard does: no wall, no placard
        h.setBlock(at.north(), Blocks.AIR);
        h.assertTrue(h.getBlockState(at).isAir(), "the addendum hung on nothing");
        h.succeed();
    }

    /** Every new notice in every facing is placed, saved as a chunk saves it (name and properties) and loaded back the same. */
    @GameTest(template = "platform")
    public static void theNewNoticesArePlacedSavedAndLoaded(GameTestHelper h) {
        var blocks = h.getLevel().holderLookup(Registries.BLOCK);
        BlockPos at = FLOOR;
        h.setBlock(at.north(), Blocks.STONE);
        for (int n : new int[]{21, 22, 23, 24, 25, 26, 27, 28, 29}) {
            for (Direction f : FACINGS) {
                BlockState state = SafetyPlacardBlock.withNotice(ModRegistry.SAFETY_PLACARD.get().defaultBlockState().setValue(SafetyPlacardBlock.FACING, f), n);
                CompoundTag saved = NbtUtils.writeBlockState(state);
                h.assertValueEqual(saved.getString("Name"), "headinajar:safety_placard_addendum", "the saved block of notice " + n);
                h.assertValueEqual(saved.getCompound("Properties").getString("notice"), String.valueOf(n), "the saved notice " + n);
                h.assertValueEqual(NbtUtils.readBlockState(blocks, saved), state, "notice " + n + " facing " + f + " loaded back");
            }
            BlockState placed = SafetyPlacardBlock.withNotice(ModRegistry.SAFETY_PLACARD.get().defaultBlockState().setValue(SafetyPlacardBlock.FACING, Direction.SOUTH), n);
            h.setBlock(at, placed);
            BlockState read = NbtUtils.readBlockState(blocks, NbtUtils.writeBlockState(h.getBlockState(at)));
            h.assertValueEqual(read, placed, "placed notice " + n + " saved and loaded");
        }
        // a 0.8.2 placard's saved form loads as it was
        CompoundTag old = new CompoundTag();
        old.putString("Name", "headinajar:safety_placard");
        CompoundTag props = new CompoundTag();
        props.putString("facing", "west");
        props.putString("notice", "20");
        old.put("Properties", props);
        h.assertValueEqual(NbtUtils.readBlockState(blocks, old), ModRegistry.SAFETY_PLACARD.get().defaultBlockState()
                .setValue(SafetyPlacardBlock.FACING, Direction.WEST).setValue(SafetyPlacardBlock.NOTICE, 20), "a 0.8.2 placard on notice 20");
        h.succeed();
    }

    /** The Board tables "a company airship" and "a window seat for every jar" only while the happy ghast exists. */
    @GameTest(template = "platform")
    public static void theAirshipMotionsNeedTheGhast(GameTestHelper h) {
        h.assertValueEqual(CerebralArrayBlockEntity.motion(10), "airship", "motion 10");
        h.assertValueEqual(CerebralArrayBlockEntity.motion(11), "window_seat", "motion 11");
        boolean ghasts = CerebralArrayBlockEntity.ghastsOnFile();
        h.assertValueEqual(ghasts, BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.withDefaultNamespace("happy_ghast")), "the ghast on file");
        for (boolean sniffer : new boolean[]{false, true}) {
            List<String> tabled = new ArrayList<>();
            for (int draw = 0; draw < CerebralArrayBlockEntity.motions(sniffer, ghasts); draw++) {
                tabled.add(CerebralArrayBlockEntity.motion(CerebralArrayBlockEntity.tabled(draw, sniffer)));
            }
            h.assertValueEqual(tabled.size(), 8 + (sniffer ? 2 : 0) + (ghasts ? 2 : 0), "the motions with sniffer " + sniffer);
            h.assertValueEqual(tabled.contains("airship") && tabled.contains("window_seat"), ghasts, "the airship motions with sniffer " + sniffer);
            h.assertValueEqual(tabled.contains("heritage") && tabled.contains("gardens"), sniffer, "the sniffer's motions");
            h.assertValueEqual(new java.util.HashSet<>(tabled).size(), tabled.size(), "a motion tabled twice: " + tabled);
        }
        h.assertTrue(Language.getInstance().has("array.headinajar.motion.airship") && Language.getInstance().has("array.headinajar.motion.window_seat"),
                "the motions' lines");
        h.succeed();
    }

    /**
     * 0.8.4: the Board tables "automate the canteen", "rust-proofing for all" and "a statue of the chairman" only while the
     * copper golem exists; every mix of seats and creatures tables each motion once, in an equal share; 0.8.3's table
     * is as it was.
     */
    @GameTest(template = "platform")
    public static void theCopperMotionsNeedTheGolem(GameTestHelper h) {
        h.assertValueEqual(CerebralArrayBlockEntity.motion(12), "canteen", "motion 12");
        h.assertValueEqual(CerebralArrayBlockEntity.motion(13), "rust_proofing", "motion 13");
        h.assertValueEqual(CerebralArrayBlockEntity.motion(14), "chairman", "motion 14");
        boolean copper = CerebralArrayBlockEntity.copperOnFile();
        h.assertValueEqual(copper, BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.withDefaultNamespace("copper_golem")), "the golem on file");
        List<String> copperMotions = List.of("canteen", "rust_proofing", "chairman");
        for (boolean sniffer : new boolean[]{false, true}) {
            for (boolean ghasts : new boolean[]{false, true}) {
                for (boolean golems : new boolean[]{false, true}) {
                    List<String> tabled = new ArrayList<>();
                    for (int draw = 0; draw < CerebralArrayBlockEntity.motions(sniffer, ghasts, golems); draw++) {
                        tabled.add(CerebralArrayBlockEntity.motion(CerebralArrayBlockEntity.tabled(draw, sniffer, ghasts, golems)));
                    }
                    String mix = "sniffer " + sniffer + ", ghasts " + ghasts + ", golems " + golems;
                    h.assertValueEqual(tabled.size(), 8 + (sniffer ? 2 : 0) + (ghasts ? 2 : 0) + (golems ? 3 : 0), "the motions with " + mix);
                    h.assertValueEqual(new java.util.HashSet<>(tabled).size(), tabled.size(), "a motion tabled twice with " + mix + ": " + tabled);
                    h.assertValueEqual(tabled.containsAll(copperMotions), golems, "the copper motions with " + mix);
                    h.assertTrue(golems || tabled.stream().noneMatch(copperMotions::contains), "a copper motion without golems: " + tabled);
                    h.assertValueEqual(tabled.contains("airship"), ghasts, "the airship motion with " + mix);
                    h.assertValueEqual(tabled.contains("heritage"), sniffer, "the sniffer's motion with " + mix);
                }
                // 0.8.3's two-way table, unchanged
                for (int draw = 0; draw < CerebralArrayBlockEntity.motions(sniffer, ghasts); draw++) {
                    h.assertValueEqual(CerebralArrayBlockEntity.tabled(draw, sniffer, ghasts, false), CerebralArrayBlockEntity.tabled(draw, sniffer),
                            "draw " + draw + " with sniffer " + sniffer + ", ghasts " + ghasts);
                }
            }
        }
        for (String m : copperMotions) h.assertTrue(Language.getInstance().has("array.headinajar.motion." + m), "the line of " + m);
        // without a single statue in reach, a carried chairman's motion says so (and turns nothing)
        if (!copper) {
            BlockPos board = h.absolutePos(FLOOR);
            h.assertValueEqual(com.coolfreeze23.headinajar.copper.CopperPaperwork.chairman(h.getLevel(), board),
                    com.coolfreeze23.headinajar.copper.CopperPaperwork.NONE, "the chairman without the golem");
            h.assertTrue(com.coolfreeze23.headinajar.copper.CopperPaperwork.nearestStatue(h.getLevel(), board) == null, "a statue without the golem");
        }
        h.succeed();
    }

    /**
     * 0.8.4: staff who can see a copper golem at work complain about automation one time in three (the zombie in its own
     * words), never when none is in sight, and the golem's own head never; without the golem none is ever in sight.
     */
    @GameTest(template = "platform")
    public static void staffComplainAboutAutomationOnlyInSightOfIt(GameTestHelper h) {
        var random = net.minecraft.util.RandomSource.create(84L);
        int cow = 0, zombie = 0;
        for (int i = 0; i < 300; i++) {
            String none = key(com.coolfreeze23.headinajar.block.HeadSpeak.complaint(net.minecraft.world.entity.EntityType.COW, random, false));
            h.assertTrue(!none.endsWith(".automation"), "an automation complaint with no golem in sight: " + none);
            String c = key(com.coolfreeze23.headinajar.block.HeadSpeak.complaint(net.minecraft.world.entity.EntityType.COW, random, true));
            if (c.endsWith(".automation")) {
                h.assertValueEqual(c, "staff.headinajar.complaint.automation", "the cow's automation complaint");
                cow++;
            }
            String z = key(com.coolfreeze23.headinajar.block.HeadSpeak.complaint(net.minecraft.world.entity.EntityType.ZOMBIE, random, true));
            if (z.endsWith(".automation")) {
                h.assertValueEqual(z, "complaint.headinajar.minecraft.zombie.automation", "the zombie's automation complaint");
                zombie++;
            }
        }
        h.assertTrue(cow > 60 && cow < 140, "a cow in sight of a golem complained about automation " + cow + " times in 300");
        h.assertTrue(zombie > 60 && zombie < 140, "a zombie in sight of a golem complained about automation " + zombie + " times in 300");
        h.assertValueEqual(Language.getInstance().getOrDefault("staff.headinajar.noise.zombie"), "Braaains.", "the zombie's noise");
        h.assertValueEqual(Language.getInstance().getOrDefault("complaint.headinajar.minecraft.zombie.automation"), "It has no brain and it has my job.", "the zombie's words");
        if (!CerebralArrayBlockEntity.copperOnFile()) {
            h.assertTrue(!com.coolfreeze23.headinajar.copper.CopperPaperwork.automationInSight(h.getLevel(), h.absolutePos(FLOOR)), "automation in sight without the golem");
        }
        h.succeed();
    }

    private static String key(net.minecraft.network.chat.Component[] said) {
        return said[1].getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? t.getKey() : said[1].getString();
    }
}
