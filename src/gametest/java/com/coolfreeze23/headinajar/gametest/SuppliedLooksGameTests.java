package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.CargoNet;
import com.coolfreeze23.headinajar.airship.CompanyLooks;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.WorkerLooks;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * 0.8.3, the company ghast's looks with the supplier: who gets the Hi-Vis Band and the Cargo Net (a happy ghast on
 * staff; never a wild one, never a ghastling), and the net's load as the server reads it from the carry and keeps it
 * told. Registered only when every new arrival is (as {@link SuppliedGameTests}).
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedLooksGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedLooksGameTests.class);
    }

    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aHappyGhastOnStaffWearsTheBandAndSlingsTheNet(GameTestHelper h) {
        ServerPlayer boss = TestPlayers.at(h, "fleet", FLOOR.south(5));
        Mob wild = SuppliedSpeciesGameTests.spawn(h, "happy_ghast", FLOOR.west(4));
        Mob ghastling = SuppliedSpeciesGameTests.spawn(h, "happy_ghast", FLOOR.east(4));
        ((AgeableMob) ghastling).setBaby(true);
        h.assertFalse(CompanyLooks.wearsBand(wild, WorkerLooks.colour(wild)), "a wild happy ghast wears no band");
        h.assertFalse(CompanyLooks.wearsBand(ghastling, 0), "a ghastling never wears one, whatever it is told");
        Mob ghast = SuppliedSpeciesGameTests.spawn(h, "happy_ghast", FLOOR);
        ItemStack lanyard = new ItemStack(WorkRegistry.STAFF_LANYARD.get());
        boss.setItemInHand(InteractionHand.MAIN_HAND, lanyard);
        h.assertTrue(Workforce.useLanyard(boss, lanyard, ghast), "setup: the happy ghast is hired");
        int colour = WorkerLooks.colour(ghast);
        h.assertTrue(CompanyLooks.wearsBand(ghast, colour), "on staff: the hi-vis band");
        h.assertFalse(CompanyLooks.slingsNet(ghast, colour, (WorkerLooks.bits(ghast) & WorkerNet.CARRYING) != 0), "carrying nothing: no net");
        h.assertTrue(CargoNet.now(ghast).isEmpty(), "and nothing in it");
        Workforce.data(ghast).carried.add(new ItemStack(Items.COBBLESTONE, 40));
        Workforce.data(ghast).carried.add(new ItemStack(Items.WHEAT, 3));
        h.assertTrue(CompanyLooks.slingsNet(ghast, colour, (WorkerLooks.bits(ghast) & WorkerNet.CARRYING) != 0), "carrying: the net");
        h.assertValueEqual(CargoNet.now(ghast), List.of(new CargoNet.Load(Items.COBBLESTONE, 3), new CargoNet.Load(Items.WHEAT, 1)),
                "the net shows what it carries, the largest first");
        // the server keeps the last load it told (checked every 10 ticks), and forgets it when the net empties
        h.runAfterDelay(CargoNet.EVERY + 2, () -> {
            h.assertValueEqual(CargoNet.told(ghast), CargoNet.now(ghast), "the load is told");
            Workforce.data(ghast).carried.clear();
            h.runAfterDelay(CargoNet.EVERY + 2, () -> {
                h.assertTrue(CargoNet.told(ghast) == null, "an empty net is told and forgotten");
                h.getLevel().getServer().getPlayerList().remove(boss);
                h.succeed();
            });
        });
    }
}
