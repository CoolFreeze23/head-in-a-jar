package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.CargoNet;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Checks the cargo data sent for a hired copper golem (0.8.4). A wild golem uses its vanilla hand item.
 * This test covers the shared Cargo Net payload. Checking the rendered hands requires an in-game view.
 * Like {@link SuppliedGameTests}, this runs only when all new arrivals are registered.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedCopperLooksGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedCopperLooksGameTests.class);
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aStaffCopperGolemsCarryIsToldAndAWildOnesIsNot(GameTestHelper h) {
        ServerPlayer boss = TestPlayers.at(h, "golemhands", FLOOR.south(5));
        Mob wild = SuppliedSpeciesGameTests.spawn(h, "copper_golem", FLOOR.west(3));
        wild.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_LOG, 4));
        h.assertTrue(CargoNet.now(wild).isEmpty(), "a wild golem's carry is its own hand item: nothing is sent");
        Mob golem = SuppliedSpeciesGameTests.spawn(h, "copper_golem", FLOOR);
        ItemStack lanyard = new ItemStack(WorkRegistry.STAFF_LANYARD.get());
        boss.setItemInHand(InteractionHand.MAIN_HAND, lanyard);
        h.assertTrue(Workforce.useLanyard(boss, lanyard, golem), "the Lanyard failed to hire the copper golem");
        h.assertTrue(CargoNet.now(golem).isEmpty(), "carrying nothing: empty hands");
        Workforce.data(golem).carried.add(new ItemStack(Items.COBBLESTONE, 20));
        Workforce.data(golem).carried.add(new ItemStack(Items.PAPER, 1));
        h.assertValueEqual(CargoNet.now(golem), List.of(new CargoNet.Load(Items.COBBLESTONE, 2), new CargoNet.Load(Items.PAPER, 0)),
                "its hands show what it carries, the largest first");
        h.runAfterDelay(CargoNet.EVERY + 2, () -> {
            h.assertValueEqual(CargoNet.told(golem), CargoNet.now(golem), "last load sent for the staff copper golem");
            h.assertTrue(CargoNet.told(wild) == null, "the server sent a cargo update for a wild copper golem");
            Workforce.data(golem).carried.clear();
            h.runAfterDelay(CargoNet.EVERY + 2, () -> {
                h.assertTrue(CargoNet.told(golem) == null, "set down: empty hands are told and forgotten");
                h.getLevel().getServer().getPlayerList().remove(boss);
                h.succeed();
            });
        });
    }
}
