package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.entity.SeatEntity;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.menu.SeparationChairMenu;
import com.coolfreeze23.headinajar.menu.SeparationChairMenu.Step;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ChairGuidanceGameTests {
    private static final BlockPos AT = new BlockPos(7, 2, 7);

    private static SeparationChairBlockEntity chair(GameTestHelper h) {
        h.setBlock(AT, ModRegistry.SEPARATION_CHAIR.get());
        return (SeparationChairBlockEntity) h.getBlockEntity(AT);
    }

    private static SeparationChairMenu panel(SeparationChairBlockEntity chair, ServerPlayer player) {
        return (SeparationChairMenu) chair.createMenu(1, player.getInventory(), player);
    }

    private static void sit(GameTestHelper h, ServerPlayer p) {
        h.assertTrue(p.startRiding(SeatEntity.at(h.getLevel(), h.absolutePos(AT), Direction.NORTH), true), "could not sit");
    }

    private static void advance(GameTestHelper h, SeparationChairBlockEntity chair, int ticks) {
        for (int i = 0; i < ticks; i++) {
            SeparationChairBlockEntity.serverTick(h.getLevel(), chair.getBlockPos(), chair.getBlockState(), chair);
        }
    }

    @GameTest(template = "platform")
    public static void shiftClickToppingUpSalineSavesTheNewCount(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, AT.east(2));
        var chair = chair(h);
        var menu = panel(chair, p);
        chair.items().setStackInSlot(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 2));
        p.getInventory().setItem(0, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 2));
        var chunk = h.getLevel().getChunkAt(chair.getBlockPos());
        chunk.setUnsaved(false);
        menu.quickMoveStack(p, menu.slots.size() - 9);
        h.assertTrue(menu.salineNeeded() == 0 && p.getInventory().getItem(0).isEmpty(), "saline did not merge");
        h.assertTrue(chunk.isUnsaved(), "merged saline was not marked for saving");
        TestPlayers.done(h, p);
    }

    @GameTest(template = "platform")
    public static void panelFollowsTheMissingPartAndLiveClearance(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, AT.east(2));
        var chair = chair(h);
        var menu = panel(chair, p);
        h.setBlock(AT.west(), Blocks.STONE);
        h.assertValueEqual(menu.nextStep(p), Step.BLOCKED, "tray obstruction takes priority");
        h.setBlock(AT.west(), Blocks.AIR);
        if (SeparationChairBlockEntity.energyCost() > 0) h.assertValueEqual(menu.nextStep(p), Step.POWER, "unpowered");
        chair.energy().set(SeparationChairBlockEntity.energyCost());
        h.assertValueEqual(menu.nextStep(p), Step.JAR, "first part");
        chair.items().setStackInSlot(0, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
        h.assertValueEqual(menu.nextStep(p), Step.GOGGLES, "second part");
        chair.items().setStackInSlot(1, new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
        h.assertValueEqual(menu.nextStep(p), Step.COLLAR, "third part");
        chair.items().setStackInSlot(2, new ItemStack(ModRegistry.COLLAR_CAM.get()));
        chair.items().setStackInSlot(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 3));
        h.assertTrue(menu.nextStep(p) == Step.SALINE && menu.salineNeeded() == 1, "wrong remaining saline");
        chair.items().insertItem(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get()), false);
        h.assertValueEqual(menu.nextStep(p), Step.SIT, "observer was offered a signature");
        sit(h, p);
        h.assertValueEqual(menu.nextStep(p), Step.READY, "patient cannot sign");
        h.setBlock(AT.north().above(2), Blocks.STONE);
        h.assertValueEqual(menu.nextStep(p), Step.BLOCKED, "hood obstruction missed");
        h.assertValueEqual(chair.spaceName(menu.obstruction()), "gui.headinajar.chair.space.front_ceiling",
                "Reported an empty aisle instead of the low ceiling");
        h.setBlock(AT.north().above(2), Blocks.AIR);
        h.setBlock(AT.north().west().above(2), Blocks.STONE);
        h.assertValueEqual(chair.spaceName(menu.obstruction()), "gui.headinajar.chair.space.front_left_ceiling",
                "Front-left ceiling obstruction missed");
        h.assertFalse(menu.clickMenuButton(p, SeparationChairMenu.BUTTON_SIGN), "server accepted an obstructed signature");
        h.setBlock(AT.north().west().above(2), Blocks.AIR);
        h.assertTrue(menu.clickMenuButton(p, SeparationChairMenu.BUTTON_SIGN), "could not sign after clearing the hood");
        h.assertValueEqual(menu.nextStep(p), Step.RUNNING, "second signature offered");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.SALINE_BOTTLE.get()));
        menu.quickMoveStack(p, 31 + p.getInventory().selected);
        h.assertTrue(chair.items().getStackInSlot(3).getCount() == 4 && p.getMainHandItem().getCount() == 1, "merged into a locked slot");
        chair.abort(p, "abort");
        TestPlayers.done(h, p);
    }

    private static void load(SeparationChairBlockEntity chair) {
        chair.energy().set(SeparationChairBlockEntity.energyCost());
        chair.items().setStackInSlot(0, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
        chair.items().setStackInSlot(1, new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
        chair.items().setStackInSlot(2, new ItemStack(ModRegistry.COLLAR_CAM.get()));
        chair.items().setStackInSlot(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 6));
    }

    @GameTest(template = "platform")
    public static void obstructionBeforeOrAfterPaymentReturnsExactlyOneSet(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, AT);
        var chair = chair(h);
        load(chair);
        sit(h, p);
        h.assertTrue(chair.sign(p), "The patient could not sign before the tray was blocked");
        h.setBlock(AT.west(), Blocks.STONE);
        advance(h, chair, SeparationChairBlockEntity.CUT_TICK + 1);
        h.assertFalse(chair.running(), "signed through an obstructed tray");
        h.assertTrue(chair.energy().getEnergyStored() == SeparationChairBlockEntity.energyCost(), "charged a cancellation fee on mechanical failure");
        h.setBlock(AT.west(), Blocks.AIR);
        h.assertTrue(chair.sign(p), "The patient could not sign again after the tray was cleared");
        advance(h, chair, SeparationChairBlockEntity.CUT_TICK + 1);
        h.assertTrue(chair.committed() && chair.energy().getEnergyStored() == 0 && chair.items().getStackInSlot(3).getCount() == 2, "payment not taken");
        var registries = h.getLevel().registryAccess();
        chair.loadWithComponents(chair.saveWithoutMetadata(registries), registries);
        h.setBlock(AT.west(), Blocks.STONE);
        chair.finishNow(p);
        chair.abort(p, "abort");
        chair.finishNow(p);
        h.assertTrue(!chair.running() && !chair.committed() && FormActions.state(p).form() == Form.BODY, "patient left half separated");
        h.assertTrue(chair.energy().getEnergyStored() == SeparationChairBlockEntity.energyCost(), "incorrect refund after reload");
        h.assertTrue(chair.missing().isEmpty() && chair.items().getStackInSlot(3).getCount() == 6, "wrong part or saline refund");
        h.assertTrue(h.getEntities(ModRegistry.HEAD_JAR.get()).isEmpty(), "unpaid head on tray");
        h.setBlock(AT.west(), Blocks.AIR);
        h.assertTrue(chair.sign(p), "refunded parts cannot be used");
        advance(h, chair, SeparationChairBlockEntity.CUT_TICK + 1);
        chair.finishNow(p);
        h.assertTrue(FormActions.state(p).form() == Form.LINKED && chair.energy().getEnergyStored() == 0, "retry did not pay");
        h.assertTrue(chair.items().getStackInSlot(3).getCount() == 2 && h.getEntities(ModRegistry.HEAD_JAR.get()).size() == 1, "retry spent or created the wrong count");
        TestPlayers.done(h, p);
    }

    @GameTest(template = "platform")
    public static void firstPatientHasNoWearRiskAndFreshBladeIsNotWasted(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, AT.east(2));
        var chair = chair(h);
        var menu = panel(chair, p);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.REPLACEMENT_BLADE.get()));
        var pos = chair.getBlockPos();
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        h.assertTrue(p.getMainHandItem().getCount() == 1, "fresh blade consumed a spare");
        chair.setWear(100);
        h.assertTrue(menu.botchChance() == 0, "first visit carried a risk");
        var separated = p.server.getAdvancements().get(HeadInAJar.id("separated"));
        h.assertTrue(separated != null && p.getAdvancements().award(separated, "done"), "missing separation milestone");
        h.assertTrue(menu.botchChance() == (Config.get(Config.BOTCH_ENABLED, true) ? 40 : 0), "return visit ignored wear");
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        h.assertTrue(chair.wear() == 0 && menu.botchChance() == 0 && p.getMainHandItem().isEmpty(), "worn blade not replaced");
        TestPlayers.done(h, p);
    }
}
