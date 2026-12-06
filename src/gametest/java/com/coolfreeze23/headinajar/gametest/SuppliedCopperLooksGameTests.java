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
 * 0.8.4, the copper golem's looks with the supplier: a staff golem's carry is told to the games that see it (the same
 * payload as the happy ghast's net, its shape unchanged), so its hands show the real thing; a wild golem's own carry is
 * a vanilla hand item and is never sent. The looks themselves are proven on boards and films in the game. Registered
 * only when every new arrival is (as {@link SuppliedGameTests}).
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
        h.assertTrue(Workforce.useLanyard(boss, lanyard, golem), "setup: the golem is hired");
        h.assertTrue(CargoNet.now(golem).isEmpty(), "carrying nothing: empty hands");
        Workforce.data(golem).carried.add(new ItemStack(Items.COBBLESTONE, 20));
        Workforce.data(golem).carried.add(new ItemStack(Items.PAPER, 1));
        h.assertValueEqual(CargoNet.now(golem), List.of(new CargoNet.Load(Items.COBBLESTONE, 2), new CargoNet.Load(Items.PAPER, 0)),
                "its hands show what it carries, the largest first");
        h.runAfterDelay(CargoNet.EVERY + 2, () -> {
            h.assertValueEqual(CargoNet.told(golem), CargoNet.now(golem), "the load is told");
            h.assertTrue(CargoNet.told(wild) == null, "the wild golem's never is");
            Workforce.data(golem).carried.clear();
            h.runAfterDelay(CargoNet.EVERY + 2, () -> {
                h.assertTrue(CargoNet.told(golem) == null, "set down: empty hands are told and forgotten");
                h.getLevel().getServer().getPlayerList().remove(boss);
                h.succeed();
            });
        });
    }
}
