package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.menu.SeparationChairMenu;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ChairEnergyGameTests {
    @GameTest(template = "platform")
    public static void chairBufferTracksOperationCostAndPreservesBankedPower(GameTestHelper h) {
        // A local cost supplier keeps these live reloads isolated from other tests and the actual server config.
        var cost = new AtomicInteger(40_000);
        var buffer = new SeparationChairBlockEntity.ChairBuffer(cost::get, () -> {});
        h.assertTrue(buffer.getMaxEnergyStored() == 50_000, "Original capacity changed");
        buffer.set(50_000);
        cost.set(50_001);
        h.assertTrue(buffer.receiveEnergy(20, true) == 1 && buffer.getEnergyStored() == 50_000, "Bad simulated top-up");
        h.assertTrue(buffer.receiveEnergy(20, false) == 1 && buffer.getEnergyStored() == 50_001, "Cannot pay odd cost");
        cost.set(1_000_000);
        h.assertTrue(buffer.receiveEnergy(10_000, false) == 2_000, "Chair input rate changed");
        for (int i = 0; i < 500; i++) buffer.receiveEnergy(2_000, false);
        h.assertTrue(buffer.getEnergyStored() == 1_000_000, "Cannot reach maximum configured operation cost");

        var registries = h.getLevel().registryAccess();
        var saved = buffer.serializeNBT(registries);
        cost.set(40_000);
        var restored = new SeparationChairBlockEntity.ChairBuffer(cost::get, () -> {});
        restored.deserializeNBT(registries, saved);
        h.assertTrue(restored.getEnergyStored() == 1_000_000 && restored.getMaxEnergyStored() == 1_000_000,
                "Reducing the cost discarded banked power");
        restored.set(restored.getEnergyStored() - cost.get());
        h.assertTrue(restored.getEnergyStored() == 960_000 && restored.receiveEnergy(20, false) == 0,
                "Spending banked power discarded or refilled the surplus");
        cost.set(60_000);
        restored.refund(1_000_000, 40_000);
        h.assertTrue(restored.getEnergyStored() == 1_000_000, "Failed operation lost banked power after a config change");
        restored.set(49_999);
        cost.set(0);
        h.assertTrue(restored.receiveEnergy(20, false) == 1 && restored.getMaxEnergyStored() == 50_000,
                "A free operation must still use the original buffer");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void chairMenuKeepsEveryFe(GameTestHelper h) {
        var chair = new SeparationChairBlockEntity(BlockPos.ZERO, ModRegistry.SEPARATION_CHAIR.get().defaultBlockState());
        var player = h.makeMockServerPlayerInLevel();
        var menu = (SeparationChairMenu) chair.createMenu(1, player.getInventory(), player);
        for (int fe : new int[]{0, 1, 39_999, 40_000, 40_001, 50_000, 999_999, 1_000_000}) {
            chair.energy().deserializeNBT(h.getLevel().registryAccess(), net.minecraft.nbt.IntTag.valueOf(fe));
            h.assertTrue(menu.energy() == fe, "Chair menu rounded or truncated " + fe + " FE");
            h.assertTrue(chair.missing().contains("power") == (fe < SeparationChairBlockEntity.energyCost()),
                    "Server readiness disagrees with the displayed charge");
        }
        h.succeed();
    }
}
