package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.block.BodyLockerBlockEntity;
import com.coolfreeze23.headinajar.block.BodyPrinterBlockEntity;
import com.coolfreeze23.headinajar.block.MachineBlock;
import com.coolfreeze23.headinajar.block.PowerBlockEntities;
import com.coolfreeze23.headinajar.block.PrintCatalogue;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.form.RelayRegistry;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class MachineRecoveryGameTests {
    private static final BlockPos AT = new BlockPos(7, 2, 7);

    @GameTest(template = "platform")
    public static void savedGantryKeepsRejectedBuildUntilItCanStand(GameTestHelper h) {
        var player = SawTableGameTests.player(h, AT.east(3));
        var level = h.getLevel();
        var registry = level.registryAccess();
        h.setBlock(AT, ModRegistry.ASSEMBLY_GANTRY.get());
        var gantry = (AssemblyGantryBlockEntity) h.getBlockEntity(AT);
        gantry.energy().set(50_000);
        gantry.items().setStackInSlot(0, new ItemStack(ModRegistry.frameItem(MechaFrame.HOPPER)));
        gantry.items().setStackInSlot(2, new ItemStack(ModRegistry.mechaModule(MechaModule.HYDRAULIC_LEGS)));
        h.assertTrue(gantry.button(player, AssemblyGantryMenu.ASSEMBLE), "assembly setup");
        var saved = gantry.saveWithoutMetadata(registry);
        UUID id = saved.getCompound("PendingBuild").getUUID("UUID");
        gantry.loadWithComponents(saved, registry);
        Consumer<EntityJoinLevelEvent> cancel = e -> {
            if (id.equals(e.getEntity().getUUID())) e.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(cancel);
        try {
            AssemblyGantryBlockEntity.serverTick(level, gantry.getBlockPos(), gantry.getBlockState(), gantry);
        } finally {
            NeoForge.EVENT_BUS.unregister(cancel);
        }
        h.assertTrue(level.getEntity(id) == null && gantry.saveWithoutMetadata(registry).contains("PendingBuild"), "lost refused build");
        h.runAfterDelay(24, () -> {
            h.assertTrue(level.getEntity(id) != null && !gantry.saveWithoutMetadata(registry).contains("PendingBuild"), "retry lost the frame");
            h.setBlock(AT, Blocks.AIR);
            h.assertTrue(h.getEntities(EntityType.ITEM).isEmpty(), "refunded a successful build twice");
            SawTableGameTests.done(h, player);
        });
    }

    @GameTest(template = "platform")
    public static void aReplacementLockerRecoversARefusedForcedCheckout(GameTestHelper h) {
        var player = SawTableGameTests.player(h, AT.east(3));
        h.setBlock(AT, ModRegistry.BODY_LOCKER.get());
        var locker = (BodyLockerBlockEntity) h.getBlockEntity(AT);
        var cow = h.spawn(EntityType.COW, AT.west(2));
        Hosts.data(cow).host = true;
        locker.use(player);
        h.assertTrue(locker.full() && cow.isRemoved(), "check-in setup");
        Consumer<EntityJoinLevelEvent> cancel = e -> {
            if (cow.getUUID().equals(e.getEntity().getUUID())) e.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(cancel);
        try {
            h.setBlock(AT, Blocks.AIR);
        } finally {
            NeoForge.EVENT_BUS.unregister(cancel);
        }
        h.assertTrue(h.getLevel().getEntity(cow.getUUID()) == null, "veto failed");
        h.setBlock(AT, ModRegistry.BODY_LOCKER.get());
        h.runAfterDelay(3, () -> {
            var replacement = (BodyLockerBlockEntity) h.getBlockEntity(AT);
            h.assertTrue(replacement.full(), "missing recovered ticket");
            h.assertValueEqual(replacement.saveWithoutMetadata(h.getLevel().registryAccess()).getUUID("StoredOwner"), player.getUUID(), "owner");
            replacement.use(player);
            h.assertTrue(!replacement.full() && h.getLevel().getEntity(cow.getUUID()) != null, "recovered checkout");
            SawTableGameTests.done(h, player);
        });
    }

    @GameTest(template = "platform")
    public static void aMissingSpeciesReturnsSolidsWithoutOverwritingTheNextTemplate(GameTestHelper h) {
        var level = h.getLevel();
        var registry = level.registryAccess();
        h.setBlock(AT, ModRegistry.BODY_PRINTER.get());
        var printer = (BodyPrinterBlockEntity) h.getBlockEntity(AT);
        var first = GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), EntityType.RABBIT, 75);
        var second = GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), EntityType.COW, 90);
        printer.items().setStackInSlot(BodyPrinterBlockEntity.TEMPLATE, second);
        var saved = printer.saveWithoutMetadata(registry);
        saved.putUUID("Client", UUID.randomUUID());
        saved.putString("PrintSpecies", "review:missing_species");
        saved.putInt("PrintSize", PrintCatalogue.Size.TINY.code());
        saved.putInt("Progress", 15);
        saved.put("PrintTemplate", first.save(registry));
        printer.loadWithComponents(saved, registry);
        for (int i = 0; i < 2; i++) BodyPrinterBlockEntity.serverTick(level, printer.getBlockPos(), printer.getBlockState(), printer);
        for (int i = 0; i < BodyPrinterBlockEntity.NEED.length; i++)
            h.assertValueEqual(printer.items().getStackInSlot(i).getCount(), BodyPrinterBlockEntity.NEED[i] / 4, "solid refund " + i);
        h.assertTrue(!printer.printing() && ItemStack.matches(second, printer.items().getStackInSlot(BodyPrinterBlockEntity.TEMPLATE)), "lost next template");
        var drops = h.getEntities(EntityType.ITEM);
        h.assertTrue(drops.size() == 1 && ItemStack.matches(first, drops.getFirst().getItem()), "lost or duplicated original template");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void anObstructedBodyWaitsForTheDoorstepWithoutChangingTheRegistry(GameTestHelper h) {
        var level = h.getLevel();
        var registry = level.registryAccess();
        h.setBlock(AT, ModRegistry.BODY_PRINTER.get());
        var printer = (BodyPrinterBlockEntity) h.getBlockEntity(AT);
        var pos = printer.getBlockPos();
        var door = pos.relative(printer.getBlockState().getValue(MachineBlock.FACING));
        var customer = SawTableGameTests.player(h, AT.east(3));
        FormActions.state(customer).setForm(Form.JAR);
        var owner = customer.getUUID();
        var saved = printer.saveWithoutMetadata(registry);
        saved.putUUID("Client", owner);
        saved.putInt("Progress", BodyPrinterBlockEntity.TICKS - 1);
        printer.loadWithComponents(saved, registry);
        printer.energy().set(1000);
        level.setBlockAndUpdate(door, Blocks.STONE.defaultBlockState());
        BodyPrinterBlockEntity.serverTick(level, pos, printer.getBlockState(), printer);
        var heads = HeadRegistry.get(level.getServer());
        h.assertTrue(printer.printing() && heads.body(owner) == null, "delivered into a wall");
        int remaining = printer.energy().getEnergyStored();
        level.setBlockAndUpdate(door, Blocks.AIR.defaultBlockState());
        h.runAfterDelay(25, () -> {
            h.assertTrue(!printer.printing() && heads.body(owner) != null && level.getEntity(heads.body(owner).entity()) != null, "missing retry");
            h.assertValueEqual(printer.energy().getEnergyStored(), remaining, "charged while waiting");
            heads.clear(owner);
            SawTableGameTests.done(h, customer);
        });
    }

    @GameTest(template = "platform")
    public static void aStationDebitsItsUnloadedTimeOnlyOnce(GameTestHelper h) {
        h.setBlock(AT, ModRegistry.SIGNAL_JAMMER.get());
        var level = h.getLevel();
        var registry = level.registryAccess();
        var station = (PowerBlockEntities.Station) h.getBlockEntity(AT);
        h.runAfterDelay(12, () -> {
            station.energy().set(100);
            var saved = station.saveWithoutMetadata(registry);
            saved.putLong("Accounted", level.getGameTime() - 10);
            station.loadWithComponents(saved, registry);
            h.assertValueEqual(station.energy().getEnergyStored(), 60, "elapsed drain");
            station.energy().receiveEnergy(50, false);
            PowerBlockEntities.Station.tick(level, station.getBlockPos(), station.getBlockState(), station);
            h.assertValueEqual(station.energy().getEnergyStored(), 110, "charged twice");
            saved.remove("Accounted");
            station.loadWithComponents(saved, registry);
            h.assertValueEqual(station.energy().getEnergyStored(), 100, "legacy timestamp default");
            var relays = new RelayRegistry();
            var at = station.getBlockPos();
            long now = level.getGameTime();
            relays.put(new RelayRegistry.Station(RelayRegistry.Kind.JAMMER, level.dimension(), at, 16, null, 100, now, 4));
            relays.setDirty(false);
            relays.put(new RelayRegistry.Station(RelayRegistry.Kind.JAMMER, level.dimension(), at, 16, null, 100, now + 20, 4));
            h.assertTrue(relays.isDirty(), "extended expiry was not saved");
            h.setBlock(AT, Blocks.AIR);
            h.succeed();
        });
    }
}
