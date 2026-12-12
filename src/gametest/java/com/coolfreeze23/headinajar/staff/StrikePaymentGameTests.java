package com.coolfreeze23.headinajar.staff;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class StrikePaymentGameTests {
    @GameTest(template = "platform")
    public static void overlappingWagesCannotSpendTheSameFish(GameTestHelper h) {
        BlockPos pos = new BlockPos(7, 2, 7);
        h.setBlock(pos, WorkRegistry.TIME_CLOCK.get());
        var clock = (TimeClockBlockEntity) h.getBlockEntity(pos);
        var flexible = new Strikes.Owed(new StaffTable.Wage(null, ItemTags.FISHES, 1), 2);
        var exact = new Strikes.Owed(new StaffTable.Wage(Items.COD, null, 1), 2);
        for (var bill : List.of(List.of(flexible, exact), List.of(exact, flexible))) {
            clock.drawer().setStackInSlot(0, new ItemStack(Items.COD, 2));
            var missing = new Strikes.Payment(clock, bill);
            h.assertValueEqual(missing.reserve(0) + missing.reserve(1), 2, "two cod counted as four fish");
            h.assertValueEqual(clock.drawer().getStackInSlot(0).getCount(), 2, "short drawer partially debited");
            clock.drawer().setStackInSlot(1, new ItemStack(Items.SALMON, 2));
            var paid = new Strikes.Payment(clock, bill);
            h.assertValueEqual(paid.reserve(0) + paid.reserve(1), 4, "did not reassign flexible wages");
            paid.pay(clock);
            h.assertTrue(clock.drawer().getStackInSlot(0).isEmpty() && clock.drawer().getStackInSlot(1).isEmpty(),
                    "the plan failed to withdraw all four fish");
        }
        h.succeed();
    }
}
