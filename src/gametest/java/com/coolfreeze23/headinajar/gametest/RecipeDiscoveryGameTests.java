package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.clarity.AdvancementGuide;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.clarity.MemoQueue;
import com.coolfreeze23.headinajar.clarity.TakeASeat;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class RecipeDiscoveryGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.north(3)));
        player.moveTo(at.x, at.y, at.z, 0, 0);
        return player;
    }

    private static boolean earned(ServerPlayer player, String id) {
        var holder = player.server.getAdvancements().get(HeadInAJar.id(id));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static void craftable(GameTestHelper h, ServerPlayer player, String... ids) {
        var output = new ResultContainer();
        for (var id : ids) {
            var recipe = h.getLevel().getRecipeManager().byKey(HeadInAJar.id(id)).orElseThrow();
            h.assertTrue(output.setRecipeUsed(h.getLevel(), player, recipe), "Limited crafting blocked " + id);
        }
    }

    @GameTest(template = "platform")
    public static void firstSteelTeachesTheTableOnlyOnce(GameTestHelper h) {
        ServerPlayer novice = player(h);
        ServerPlayer returning = player(h);
        try {
            // Mojang's mock overrides isCreative() even after the server switches it to survival.
            h.assertValueEqual(novice.gameMode.getGameModeForPlayer(), GameType.SURVIVAL, "server game mode");
            Memos.send(novice, Memos.Memo.WELCOME);
            for (ServerPlayer p : java.util.List.of(novice, returning)) {
                p.getInventory().add(new ItemStack(ModRegistry.SURGICAL_STEEL_INGOT.get()));
                p.inventoryMenu.broadcastChanges();
                NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(p.server.getPlayerList(), p));
            }
            h.assertValueEqual(Memos.told(novice, Memos.Memo.FIRST_STEEL), 1, "new employee missed the recipe book hint");
            h.assertValueEqual(Memos.told(returning, Memos.Memo.FIRST_STEEL), 0, "backfill sent a tutorial");
            Advance.grant(novice, "separated");
            MemoQueue.backdate(novice, MemoQueue.SPACING);
            MemoQueue.tick(new PlayerTickEvent.Post(novice));
            h.assertValueEqual(Memos.told(novice, Memos.Memo.FIRST_STEEL), 0, "old table instructions after the operation");
        } finally {
            novice.server.getPlayerList().remove(novice);
            returning.server.getPlayerList().remove(returning);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void limitedCraftingHasAPathThroughTheChair(GameTestHelper h) {
        var rule = h.getLevel().getGameRules().getRule(GameRules.RULE_LIMITED_CRAFTING);
        boolean previous = rule.get();
        ServerPlayer p = player(h);
        try {
            rule.set(true, null);
            craftable(h, p, "surgical_steel_blend", "surgical_steel_ingot_from_smelting",
                    "surgical_steel_ingot_from_blasting", "saline_bottle", "suture_kit", "head_satchel");
            h.assertTrue(!p.getRecipeBook().contains(HeadInAJar.id("separation_chair")), "Chair before steel");
            p.getInventory().add(new ItemStack(ModRegistry.SURGICAL_STEEL_INGOT.get()));
            p.inventoryMenu.broadcastChanges();
            h.assertTrue(earned(p, "steel"), "Steel advancement missing");
            craftable(h, p, "surgical_steel_block", "neuro_copper_wire", "lens", "servo", "excision_head",
                    "booth_console", "galvanic_pile", "life_support_jar", "relay_goggles", "collar_cam",
                    "separation_chair", "manipulator_arm", "mecha_plating", "assembly_gantry");
            h.assertTrue(!p.getRecipeBook().contains(HeadInAJar.id("hopper_frame")), "Frame before gantry");
            h.assertTrue(!p.getRecipeBook().contains(HeadInAJar.id("hat_mount")), "Hat mount before separation");
            Advance.grant(p, "separated");
            craftable(h, p, "hat_mount", "collar_zoom_optic", "body_recall_beacon", "cortex_coprocessor",
                    "hub_antenna", "life_sign_monitor", "lunk_chassis", "rover_chassis", "spider_walker_chassis");
            h.assertFalse(p.getRecipeBook().contains(HeadInAJar.id("hopper_frame")), "A utility shell unlocked mecha");
            var gantry = p.server.getAdvancements().get(HeadInAJar.id("gantry"));
            p.getAdvancements().award(gantry, "placed");
            craftable(h, p, "hopper_frame", "mecha_hydraulic_legs");
        } finally {
            rule.set(previous, null);
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    private static void collect(ServerPlayer player, String id) {
        var stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(HeadInAJar.id(id)));
        if (stack.isEmpty()) throw new AssertionError("Missing item " + id);
        player.getInventory().setItem(1, stack);
        player.inventoryMenu.broadcastChanges();
    }

    private static void unknown(GameTestHelper h, ServerPlayer p, String... ids) {
        for (String id : ids) h.assertFalse(p.getRecipeBook().contains(HeadInAJar.id(id)), "Disclosed early " + id);
    }

    private static void knows(GameTestHelper h, ServerPlayer p, String... ids) {
        for (String id : ids) h.assertTrue(p.getRecipeBook().contains(HeadInAJar.id(id)), "Missing recipe " + id);
    }

    private static void recipe(GameTestHelper h, String expected, int width, ItemStack... grid) {
        var level = h.getLevel();
        var input = CraftingInput.of(width, grid.length / width, java.util.List.of(grid));
        var match = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        h.assertTrue(match.isPresent() && match.get().id().equals(HeadInAJar.id(expected)),
                "Expected " + expected + ", got " + match.map(r -> r.id().toString()).orElse("nothing"));
        var result = match.orElseThrow().value().assemble(input, level.registryAccess());
        h.assertValueEqual(result.getCount(), expected.equals("saline_bottle") ? 2 : 1, "wrong output count");
    }

    @GameTest(template = "platform")
    public static void inlandSuppliesWorkAtTheBench(GameTestHelper h) {
        var iron = new ItemStack(Items.IRON_INGOT);
        var steel = new ItemStack(ModRegistry.SURGICAL_STEEL_INGOT.get());
        var copper = new ItemStack(Items.COPPER_INGOT);
        var wire = new ItemStack(ModRegistry.NEURO_COPPER_WIRE.get());
        var dust = new ItemStack(Items.REDSTONE);
        var glass = new ItemStack(Items.GLASS);
        var water = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        for (Item carbon : java.util.List.of(Items.COAL, Items.CHARCOAL)) {
            recipe(h, "surgical_steel_blend", 2, iron, new ItemStack(carbon), new ItemStack(Items.BONE_MEAL), ItemStack.EMPTY);
        }
        for (Item weed : java.util.List.of(Items.SEAGRASS, Items.KELP)) {
            recipe(h, "saline_bottle", 2, new ItemStack(weed), water, dust, new ItemStack(Items.SUGAR));
        }
        for (Item binder : java.util.List.of(Items.HONEYCOMB, Items.SLIME_BALL)) {
            recipe(h, "life_support_jar", 3, ItemStack.EMPTY, copper, ItemStack.EMPTY, glass, new ItemStack(binder),
                    glass, steel, dust, steel);
            recipe(h, "suture_kit", 2, new ItemStack(Items.STRING), new ItemStack(binder),
                    new ItemStack(Items.IRON_NUGGET), new ItemStack(ModRegistry.SALINE_BOTTLE.get()));
        }
        for (Item meat : java.util.List.of(Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.BEEF, Items.COD)) {
            recipe(h, "galvanic_pile", 3, copper, wire, copper, copper, new ItemStack(meat), copper, copper, wire, copper);
            h.assertTrue(GalvanicPileBlockEntity.fuelValue(new ItemStack(meat)) > 0, "a core the Pile cannot burn");
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void preparationAndCareerBadgesMatchThisWorld(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            p.getInventory().setItem(1, new ItemStack(Items.AMETHYST_SHARD));
            p.inventoryMenu.broadcastChanges();
            h.assertFalse(earned(p, "stockroom"), "credited optics without a seal");
            p.getInventory().setItem(1, new ItemStack(Items.HONEYCOMB));
            p.inventoryMenu.broadcastChanges();
            h.assertTrue(earned(p, "stockroom"), "forgot an earlier shard or rejected a wax seal");
            collect(p, "suture_kit");
            h.assertTrue(earned(p, "contingency"), "a prepared player got no credit");
            boolean installed = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(
                    net.minecraft.resources.ResourceLocation.parse("brazil_legends:headless_mule"));
            h.assertValueEqual(p.server.getAdvancements().get(HeadInAJar.id("mula")) != null, installed,
                    "mule challenge shown without its host, or hidden when installed");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void oneIngotIsNotTheWholeCatalogue(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            collect(p, "surgical_steel_ingot");
            knows(h, p, "staff_lanyard", "time_clock", "syringe", "surgical_saw", "synapse_chip",
                    "assembly_gantry", "manipulator_arm", "separation_chair");
            unknown(h, p, "body_printer", "dna_sequencer", "quantum_goggles", "centrifuge", "employee_mount",
                    "life_support_cradle", "clipboard", "treadmill", "relay_mast_mk2", "leyden_jar");
            collect(p, "staff_lanyard");
            knows(h, p, "clipboard", "treadmill", "supervisors_whistle");
            collect(p, "syringe");
            knows(h, p, "centrifuge", "injection_rig", "precision_syringe");
            unknown(h, p, "dna_sequencer", "gene_splicer");
            collect(p, "centrifuge");
            knows(h, p, "dna_sequencer", "gene_splicer");
            collect(p, "surgical_saw");
            knows(h, p, "employee_mount", "nutrient_broth_bucket");
            collect(p, "synapse_chip");
            knows(h, p, "relay_goggles_mk2");
            collect(p, "relay_goggles_mk2");
            knows(h, p, "relay_goggles_mk3");
            collect(p, "relay_goggles_mk3");
            knows(h, p, "quantum_knot");
            unknown(h, p, "quantum_goggles");
            collect(p, "quantum_knot");
            knows(h, p, "quantum_goggles", "entangled_pair");
            h.assertFalse(earned(p, "separated"), "Other careers should not need surgery");
            unknown(h, p, "body_printer");
            collect(p, "life_support_jar");
            knows(h, p, "life_support_cradle", "compact_life_support_jar", "relay_mast");
            collect(p, "separation_chair");
            knows(h, p, "body_printer", "charging_dock");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void sharedChairAndGrandfatheredBooksStayUsable(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            collect(p, "surgical_steel_ingot");
            // A previously known recipe must survive resync, even without its new discovery.
            var prior = p.server.getRecipeManager().byKey(HeadInAJar.id("quantum_goggles")).orElseThrow();
            p.awardRecipes(java.util.List.of(prior));
            Advance.grant(p, "separated");
            NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(p.server.getPlayerList(), p));
            knows(h, p, "life_support_cradle", "relay_mast", "body_printer", "charging_dock",
                    "quantum_goggles", "lunk_chassis");
            unknown(h, p, "dna_sequencer", "mecha_ore_scanner");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void gantryAndComponentsWorkInEitherOrder(GameTestHelper h) {
        for (boolean frameFirst : new boolean[]{true, false}) {
            ServerPlayer p = player(h);
            try {
                collect(p, "surgical_steel_ingot");
                if (frameFirst) collect(p, "hopper_frame");
                unknown(h, p, "mecha_drill", "mecha_ore_scanner");
                for (String name : java.util.List.of("gantry", "workshop/outfitting", "workshop/core")) {
                    p.getAdvancements().award(p.server.getAdvancements().get(HeadInAJar.id(name)), "placed");
                }
                knows(h, p, "hopper_frame", "mecha_hydraulic_legs", "mecha_galvanic_stack");
                if (!frameFirst) {
                    unknown(h, p, "mecha_drill");
                    collect(p, "hopper_frame");
                }
                knows(h, p, "mecha_drill");
                unknown(h, p, "mecha_ore_scanner");
                collect(p, "mecha_galvanic_stack");
                knows(h, p, "mecha_ore_scanner");
            } finally {
                p.server.getPlayerList().remove(p);
            }
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void sharedGantryIntroducesItsOwnRecipes(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            h.setBlock(FLOOR, ModRegistry.ASSEMBLY_GANTRY.get());
            var gantry = (com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity) h.getBlockEntity(FLOOR);
            unknown(h, p, "hopper_frame");
            p.containerMenu = gantry.createMenu(3, p.getInventory(), p);
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Open(p, p.containerMenu));
            h.assertTrue(earned(p, "gantry") && earned(p, "departments"), "A visitor was denied the machine guide");
            knows(h, p, "hopper_frame", "mecha_hydraulic_legs", "mecha_galvanic_stack");
            unknown(h, p, "mecha_drill");
            collect(p, "hopper_frame");
            knows(h, p, "mecha_drill");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void guideIconsHaveDistinctPositionsWithinEachTab(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(p.server.getPlayerList(), p));
            var manager = p.server.getAdvancements();
            var positions = new java.util.HashSet<String>();
            for (var entry : manager.getAllAdvancements()) {
                if (!entry.id().getNamespace().equals(HeadInAJar.MOD_ID)) continue;
                var display = entry.value().display().orElse(null);
                if (display == null) continue;
                var node = manager.tree().get(entry.id());
                h.assertTrue(node != null, "Unreachable advancement " + entry.id());
                String cell = node.root().holder().id() + "/" + display.getX() + "/" + display.getY();
                h.assertTrue(positions.add(cell), "Overlapping icons at " + cell + " for " + entry.id());
                if (node.parent() == null) continue;
                var parent = node.parent().advancement().display().orElseThrow();
                h.assertTrue(display.getX() > parent.getX(), "Guide points backwards at " + entry.id());
                float column = display.getX() / AdvancementGuide.COLUMN_WIDTH;
                h.assertTrue(Math.abs(column - Math.round(column)) < .001f,
                        "Missing guide placement for " + entry.id());
            }
            h.assertFalse(positions.isEmpty(), "No mod advancements loaded");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void guideTracksIndividualPartsAndIndependentCareers(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            collect(p, "surgical_steel_ingot");
            for (String tab : java.util.List.of("personnel", "laboratory", "jar_life", "head_office", "gantry")) {
                h.assertFalse(earned(p, tab), "Premature tab " + tab);
            }
            collect(p, "collar_cam");
            collect(p, "life_support_jar");
            h.assertFalse(earned(p, "packing_list"), "Partial packing list counted as a complete kit");
            collect(p, "relay_goggles");
            h.assertTrue(earned(p, "packing_list"), "Packing in a different order failed");
            collect(p, "syringe");
            h.assertTrue(earned(p, "departments") && earned(p, "laboratory"), "No guide for first lab tool");
            collect(p, "blood_sample");
            collect(p, "dna_fraction");
            h.assertTrue(earned(p, "first_sample") && earned(p, "gene_read"), "Research needs ten samples to start");
            collect(p, "staff_lanyard");
            collect(p, "surgical_saw");
            h.assertTrue(earned(p, "personnel") && earned(p, "head_office"), "Independent departments missing");
            h.assertFalse(earned(p, "jar_life"), "Workshop forced separation");
            Advance.grant(p, "separated");
            h.assertTrue(earned(p, "jar_life"), "A new patient has no guide to the jar controls");
            var tab = p.server.getAdvancements().get(HeadInAJar.id("jar_life"));
            p.getAdvancements().revoke(tab, "done");
            NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(p.server.getPlayerList(), p));
            h.assertTrue(earned(p, "jar_life"), "Returning patient lost the controls tab");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void existingProgressRepairsAMissingBookOnSync(GameTestHelper h) {
        var p = player(h);
        try {
            Advance.grant(p, "separated");
            Advance.grant(p, "assembled");
            // Visit each independent workshop first. Sync must remember these even after the items are gone.
            for (String tool : java.util.List.of("syringe", "centrifuge", "staff_lanyard", "surgical_saw",
                    "synapse_chip", "galvanic_pile", "relay_mast", "relay_goggles_mk2", "relay_goggles_mk3",
                    "quantum_knot", "reinforced_life_support_jar", "saline_recycler")) collect(p, tool);
            var recipes = p.server.getRecipeManager().getRecipes().stream()
                    .filter(r -> r.id().getNamespace().equals(HeadInAJar.MOD_ID) && !r.value().isSpecial()).toList();
            p.resetRecipes(recipes);
            h.assertTrue(!p.getRecipeBook().contains(HeadInAJar.id("surgical_steel_blend")), "Reset failed");
            NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(p.server.getPlayerList(), p));
            for (var recipe : recipes) {
                h.assertTrue(p.getRecipeBook().contains(recipe), "Existing save missing " + recipe.id());
            }
            h.assertTrue(!p.getRecipeBook().contains(HeadInAJar.id("entangle")), "Listed a dynamic recipe");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    private static void feed(ServerPlayer p, BlockPos pos, Item item) {
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        p.gameMode.useItemOn(p, p.serverLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
    }

    @GameTest(template = "platform")
    public static void onlyAcceptedFuelCountsEvenThroughThePressTop(GameTestHelper h) {
        var p = player(h);
        try {
            h.setBlock(FLOOR, ModRegistry.GALVANIC_PILE.get());
            var base = h.absolutePos(FLOOR);
            TallMachine.ensureTop(h.getLevel(), base);
            var pile = (GalvanicPileBlockEntity) h.getBlockEntity(FLOOR);
            feed(p, base, Items.BREAD);
            h.assertTrue(!earned(p, "powered") && pile.fuelLeft() == 0, "Refused bread earned power");
            pile.fuel().insertItem(0, new ItemStack(Items.ROTTEN_FLESH, 64), false);
            feed(p, base, Items.ROTTEN_FLESH);
            h.assertTrue(!earned(p, "powered") && p.getMainHandItem().getCount() == 1, "Full slot counted");
            pile.fuel().extractItem(0, 1, false);
            feed(p, base, Items.SPIDER_EYE);
            h.assertTrue(!earned(p, "powered"), "Incompatible fuel counted");
            feed(p, base.above(), Items.ROTTEN_FLESH);
            h.assertTrue(earned(p, "powered") && pile.fuelLeft() == 64 * 4_000, "Accepted fuel did not count");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void seatMustTouchTheCellThatSendsPower(GameTestHelper h) {
        var p = player(h);
        try {
            var base = h.absolutePos(FLOOR);
            h.setBlock(FLOOR, ModRegistry.GALVANIC_PILE.get());
            TallMachine.ensureTop(h.getLevel(), base);
            h.setBlock(FLOOR.east(), Blocks.STONE);
            h.setBlock(FLOOR.east().above(), ModRegistry.SEPARATION_CHAIR.get());
            var pile = (GalvanicPileBlockEntity) h.getBlockEntity(FLOOR);
            pile.energy().set(1_000);
            TakeASeat.pileChanged(p, h.getLevel(), base);
            h.assertTrue(!earned(p, "chair") && !TakeASeat.touchesFedPile(h.getLevel(), base.east().above()),
                    "Press top counted as a connection");
            h.setBlock(FLOOR.west(), ModRegistry.SEPARATION_CHAIR.get());
            TakeASeat.pileChanged(p, h.getLevel(), base);
            h.assertTrue(earned(p, "chair") && TakeASeat.touchesFedPile(h.getLevel(), base.west()),
                    "Pile base did not count");
            GalvanicPileBlockEntity.pushEnergy(h.getLevel(), base, pile.energy());
            var high = (SeparationChairBlockEntity) h.getBlockEntity(FLOOR.east().above());
            var low = (SeparationChairBlockEntity) h.getBlockEntity(FLOOR.west());
            h.assertTrue(high.energy().getEnergyStored() == 0 && low.energy().getEnergyStored() > 0,
                    "Chair milestone disagrees with actual FE transfer");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }
}
