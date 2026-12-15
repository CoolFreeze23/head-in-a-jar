package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.block.LabMachines;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.clarity.AdvancementGuide;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.clarity.MemoQueue;
import com.coolfreeze23.headinajar.clarity.TakeASeat;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.item.Handbook;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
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
        ServerPlayer novice = player(h), returning = player(h), legacy = player(h), creative = player(h);
        var players = java.util.List.of(novice, returning, legacy, creative);
        try {
            // Mojang's mock overrides isCreative() even after the server switches it to survival.
            h.assertValueEqual(novice.gameMode.getGameModeForPlayer(), GameType.SURVIVAL, "server game mode");
            creative.setGameMode(GameType.CREATIVE);
            h.assertTrue(Handbook.giveOnce(novice) && Handbook.giveOnce(creative), "The quiet gift was missing");
            Memos.send(legacy, Memos.Memo.WELCOME);
            for (ServerPlayer p : players) {
                collect(p, "surgical_steel_ingot");
                h.assertTrue(earned(p, "root"), "Picking up steel without making the blend missed orientation");
                NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(p.server.getPlayerList(), p));
            }
            var hint = Memos.Memo.FIRST_STEEL;
            h.assertValueEqual(Memos.told(novice, hint), 1, "new employee missed the recipe book hint");
            h.assertValueEqual(MemoQueue.waiting(novice, hint), 0, "an intro delayed the table instructions");
            h.assertValueEqual(Memos.told(returning, hint), 0, "backfill sent a tutorial");
            h.assertValueEqual(Memos.told(creative, hint), 0, "testing steel in Creative sent a tutorial");
            h.assertValueEqual(MemoQueue.waiting(legacy, hint), 1, "a previously welcomed employee lost the hint");
            Advance.grant(legacy, "separated");
            MemoQueue.backdate(legacy, MemoQueue.SPACING);
            MemoQueue.tick(new PlayerTickEvent.Post(legacy));
            h.assertValueEqual(Memos.told(legacy, hint), 0, "old table instructions after the operation");
        } finally {
            for (ServerPlayer p : players) p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void firstPileFeedOnlyExplainsAnUnconnectedChair(GameTestHelper h) {
        ServerPlayer novice = player(h), ready = player(h), waiting = player(h), creative = player(h);
        try {
            creative.setGameMode(GameType.CREATIVE);
            Advance.grant(ready, "chair_powered");
            Memos.send(waiting, Memos.Memo.WELCOME);
            var hint = Memos.Memo.PILE_BASE;
            for (var p : java.util.List.of(novice, ready, waiting, creative)) Advance.grant(p, "pile_fed");
            h.assertTrue(earned(novice, "powered") && earned(ready, "chair"), "Missing advancement after hook");
            h.assertValueEqual(Memos.told(novice, hint), 1, "missing base hint on first hand feed");
            Advance.grant(novice, "pile_fed");
            Memos.firstPileFeed(novice);
            h.assertValueEqual(Memos.told(novice, hint), 1, "repeated fuel hint");
            h.assertValueEqual(Memos.told(ready, hint), 0, "already connected");
            h.assertValueEqual(Memos.told(creative, hint), 0, "creative player");
            h.assertValueEqual(MemoQueue.waiting(waiting, hint), 1, "hint ignored pager spacing");
            Advance.grant(waiting, "chair_powered");
            MemoQueue.backdate(waiting, MemoQueue.SPACING);
            MemoQueue.tick(new PlayerTickEvent.Post(waiting));
            h.assertValueEqual(Memos.told(waiting, hint), 0, "obsolete hint after connecting the chair");
            h.assertValueEqual(MemoQueue.waiting(waiting, hint), 0, "obsolete entry stuck in the queue");
        } finally {
            for (var p : java.util.List.of(novice, ready, waiting, creative)) p.server.getPlayerList().remove(p);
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
            var gantry = p.server.getAdvancements().get(HeadInAJar.id("workshop/gantry"));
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
            h.assertFalse(earned(p, "stockroom") || earned(p, "root"), "Vanilla loot started orientation");
            collect(p, "lens");
            h.assertTrue(earned(p, "stockroom"), "Did not remember the earlier wax seal");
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
                for (String name : java.util.List.of("workshop/gantry", "workshop/outfitting", "workshop/core")) {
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
            h.assertTrue(earned(p, "workshop/gantry"), "A visitor was denied the machine recipes");
            h.assertFalse(earned(p, "gantry") || earned(p, "departments"), "Opening a menu counted as mecha work");
            knows(h, p, "hopper_frame", "mecha_hydraulic_legs", "mecha_galvanic_stack");
            unknown(h, p, "mecha_drill");
            collect(p, "hopper_frame");
            knows(h, p, "mecha_drill");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    private static void hire(GameTestHelper h, ServerPlayer p) {
        var pig = h.spawn(EntityType.PIG, FLOOR.west(2));
        pig.setBaby(false);
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), pig), "Pig refused a job");
    }

    private static void drawSample(GameTestHelper h, ServerPlayer p) {
        var syringe = ModRegistry.SYRINGE.get();
        h.assertTrue(syringe.draw(p, new ItemStack(syringe), h.spawn(EntityType.PIG, FLOOR.east(2)),
                InteractionHand.MAIN_HAND) == InteractionResult.CONSUME, "Sample failed");
        h.assertTrue(earned(p, "first_sample") && earned(p, "laboratory") && earned(p, "departments"),
                "A real sample did not open Research");
    }

    @GameTest(template = "platform")
    public static void experimentsNeedAnOperatorEvenInCreative(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            p.setGameMode(GameType.CREATIVE);
            for (String item : java.util.List.of("syringe", "blood_sample", "centrifuge", "dna_fraction",
                    "surgical_saw", "staff_lanyard", "time_clock", "assembly_gantry")) collect(p, item);
            h.assertTrue(visibleGoals(p).isEmpty(), "Browsing Creative inventory started a career");
            var syringe = ModRegistry.SYRINGE.get();
            syringe.draw(p, new ItemStack(syringe), h.spawn(EntityType.SKELETON, FLOOR.west(2)), InteractionHand.MAIN_HAND);
            h.assertFalse(earned(p, "first_sample") || earned(p, "laboratory"), "Refused sample got credit");
            drawSample(h, p);
            h.setBlock(FLOOR, ModRegistry.DNA_SEQUENCER.get());
            var machine = (LabMachines.Sequencer) h.getBlockEntity(FLOOR);
            var input = GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), EntityType.RABBIT, 80);
            machine.items().setStackInSlot(0, input.copy());
            machine.energy().set(0);
            h.assertFalse(machine.button(p, LabMachines.Sequencer.CALL) || earned(p, "gene_read"), "Unpowered read counted");
            h.assertTrue(machine.read(h.getLevel(), 0.5f) && !earned(p, "gene_read"), "Machine read gave the player credit");
            machine.items().setStackInSlot(0, input);
            machine.energy().set(40_000);
            h.assertTrue(machine.button(p, LabMachines.Sequencer.CALL) && earned(p, "gene_read"), "Manual read got no credit");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    // Inspect the same set of advancements vanilla sends, including incomplete ancestors of a shortcut.
    private static java.util.Set<String> visibleGoals(ServerPlayer player) {
        var visible = new java.util.HashSet<String>();
        var root = player.server.getAdvancements().tree().get(HeadInAJar.id("root"));
        AdvancementVisibilityEvaluator.evaluateVisibility(root,
                node -> player.getAdvancements().getOrStartProgress(node.holder()).isDone(),
                (node, show) -> { if (show) visible.add(node.holder().id().getPath()); });
        return visible;
    }

    @GameTest(template = "platform")
    public static void vanillaPlayStaysQuietAndOnlyTheChosenCareerOpens(GameTestHelper h) {
        ServerPlayer p = player(h);
        try {
            Handbook.giveOnce(p);
            for (Item item : java.util.List.of(Items.CRAFTING_TABLE, Items.IRON_INGOT, Items.AMETHYST_SHARD, Items.SLIME_BALL)) {
                p.getInventory().setItem(1, new ItemStack(item));
                p.inventoryMenu.broadcastChanges();
            }
            p.tick();
            h.assertTrue(visibleGoals(p).isEmpty(), "Ordinary supplies opened a mod tab");
            collect(p, "surgical_steel_blend");
            var start = visibleGoals(p);
            h.assertTrue(start.containsAll(java.util.List.of("root", "steel")) && start.size() <= 6,
                    "The first screen lost the furnace or showed too much " + start);
            collect(p, "surgical_steel_ingot");
            var steel = visibleGoals(p);
            h.assertTrue(steel.containsAll(java.util.List.of("chair", "branch", "packing_list")) && steel.size() <= 9,
                    "Steel should show the chair, the office and its packing list " + steel);
            collect(p, "syringe");
            h.assertTrue(visibleGoals(p).equals(steel), "Looking at a syringe revealed careers");
            drawSample(h, p);
            var lab = visibleGoals(p);
            h.assertTrue(lab.contains("first_sample") && !lab.contains("personnel") && !lab.contains("head_office")
                    && !lab.contains("gantry"), "Trying one career exposed the other departments " + lab);
            Advance.grant(p, "branch_call");
            h.assertFalse(visibleGoals(p).contains("paid_training"), "The office model secret was given away");
            Advance.grant(p, "paid_training");
            h.assertTrue(visibleGoals(p).contains("paid_training"), "Training remained hidden after the demonstration");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    // Use a packet round trip so relaying out the client's visible subset cannot alter the server tree.
    private static void inOpeningView(GameTestHelper h, ServerPlayer player, String... expected) {
        var tree = new AdvancementTree();
        var data = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), player.registryAccess());
        try {
            var manager = player.server.getAdvancements();
            var visible = visibleGoals(player).stream().map(name -> manager.get(HeadInAJar.id(name))).toList();
            AdvancementHolder.LIST_STREAM_CODEC.encode(data, visible);
            tree.addAll(AdvancementHolder.LIST_STREAM_CODEC.decode(data));
        } finally {
            data.release();
        }
        AdvancementGuide.arrange(tree);
        int width = 0, height = 0;
        for (var node : tree.nodes()) {
            var icon = node.advancement().display().orElseThrow();
            width = Math.max(width, (int) (icon.getX() * 28) + 28);
            height = Math.max(height, (int) (icon.getY() * 27) + 27);
        }
        int panX = width <= 234 ? 117 - width / 2 : Math.clamp(104 - AdvancementGuide.focus(tree), 234 - width, 0);
        int panY = height <= 113 ? 56 - height / 2 : 0;
        for (String name : expected) {
            var icon = tree.get(HeadInAJar.id(name)).advancement().display().orElseThrow();
            int x = panX + (int) (icon.getX() * 28), y = panY + (int) (icon.getY() * 27);
            h.assertTrue(x >= 0 && x + 26 <= 234 && y >= 0 && y + 26 <= 113,
                    name + " outside initial view at " + x + ", " + y);
        }
    }

    @GameTest(template = "platform")
    public static void openingViewKeepsTheCurrentOperationInFrame(GameTestHelper h) {
        for (String tool : java.util.List.of("staff_lanyard", "syringe")) {
            ServerPlayer p = player(h);
            try {
                collect(p, "surgical_steel_ingot");
                collect(p, tool);
                if (tool.equals("syringe")) drawSample(h, p);
                else hire(h, p);
                inOpeningView(h, p, "steel", "chair", "powered", "stockroom", "saline", "packing_list");
                Advance.grant(p, "separated");
                inOpeningView(h, p, "jar_life", "first_module", "head_carried", "hosted", "reattached",
                        "armed", "travel_expenses", "link_lost", "synced");
            } finally {
                p.server.getPlayerList().remove(p);
            }
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void guideIconsShareOneTabWithDistinctPositions(GameTestHelper h) {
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
                h.assertValueEqual(node.root().holder().id(), HeadInAJar.id("root"), "Extra tab for " + entry.id());
                String cell = display.getX() + "/" + display.getY();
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
            for (String goal : java.util.List.of("personnel", "laboratory", "jar_life", "head_office", "gantry")) {
                h.assertFalse(earned(p, goal), "Premature milestone " + goal);
            }
            collect(p, "collar_cam");
            collect(p, "life_support_jar");
            h.assertFalse(earned(p, "packing_list"), "Partial packing list counted as a complete kit");
            collect(p, "relay_goggles");
            h.assertTrue(earned(p, "packing_list"), "Packing in a different order failed");
            for (String item : java.util.List.of("syringe", "blood_sample", "dna_fraction", "staff_lanyard",
                    "surgical_saw", "jarred_head", "assembly_gantry", "manipulator_arm")) collect(p, item);
            for (String goal : java.util.List.of("departments", "first_sample", "gene_read", "personnel",
                    "head_office", "laboratory", "gantry", "first_module", "hosted")) {
                h.assertFalse(earned(p, goal), "Item pickup awarded " + goal);
            }
            hire(h, p);
            h.assertTrue(earned(p, "personnel") && earned(p, "non_human_resources"), "Actual hire got no credit");
            h.assertFalse(visibleGoals(p).contains("laboratory"), "A personnel file started a lab career");
            h.setBlock(FLOOR, ModRegistry.EMPLOYEE_MOUNT.get());
            var mount = (com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity) h.getBlockEntity(FLOOR);
            var villager = h.spawn(EntityType.VILLAGER, FLOOR.east(3));
            ItemStack head = JarredHeadItem.of(villager);
            villager.discard();
            mount.use(p, head);
            h.assertTrue(earned(p, "head_office") && earned(p, "staffed"), "Fitting a head got no credit");
            h.assertFalse(earned(p, "jar_life"), "Workshop forced separation");
            Advance.grant(p, "separated");
            h.assertTrue(earned(p, "jar_life"), "A new patient has no guide to the jar controls");
            var tab = p.server.getAdvancements().get(HeadInAJar.id("jar_life"));
            p.getAdvancements().revoke(tab, "done");
            NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(p.server.getPlayerList(), p));
            h.assertTrue(earned(p, "jar_life"), "Returning patient lost the controls branch");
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
