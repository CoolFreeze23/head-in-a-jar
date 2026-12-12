package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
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

    @GameTest(template = "platform")
    public static void existingProgressRepairsAMissingBookOnSync(GameTestHelper h) {
        var p = player(h);
        try {
            Advance.grant(p, "separated");
            Advance.grant(p, "assembled");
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
