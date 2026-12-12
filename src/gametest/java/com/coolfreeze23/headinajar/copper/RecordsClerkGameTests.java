package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class RecordsClerkGameTests {
    @GameTest(template = "platform")
    public static void clerkSkipsRejectingEmptySlotAndPrefersMatchingStacks(GameTestHelper h) {
        var at = BlockPos.ZERO;
        var source = new RecordsClerk.Side(at, new ItemStackHandler(1), true);
        var reject = new RecordsClerk.Side(at.north(), new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return false;
            }
        }, false);
        var empty = new RecordsClerk.Side(at.south(), new ItemStackHandler(1), false);
        var sorted = new ItemStackHandler(1);
        var match = new RecordsClerk.Side(at.east(), sorted, false);
        var sides = List.of(source, reject, empty, match);
        var parcel = new ItemStack(Items.DIAMOND, 3);
        h.assertTrue(RecordsClerk.destination(sides, source, parcel) == empty, "a non-insertable side blocked filing");
        sorted.setStackInSlot(0, new ItemStack(Items.DIAMOND));
        h.assertTrue(RecordsClerk.destination(sides, source, parcel) == match, "matching chest did not take priority");
        h.assertValueEqual(sorted.getStackInSlot(0).getCount(), 1, "selection mutated the inventory");
        h.succeed();
    }
}
