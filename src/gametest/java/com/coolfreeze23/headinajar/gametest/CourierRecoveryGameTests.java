package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.form.Courier;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CourierRecoveryGameTests {
    private static final BlockPos HERE = new BlockPos(12, 2, 7);

    private static void surround(GameTestHelper h, Block floor, Block feet) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos at = HERE.offset(x, 0, z);
                h.setBlock(at.below(), at.equals(HERE) ? Blocks.STONE : floor);
                if (!at.equals(HERE)) h.setBlock(at, feet);
            }
        }
    }

    @GameTest(template = "platform")
    public static void courierWaitsForASafeSpotWithoutChargingTwice(GameTestHelper h) {
        var p = SawTableGameTests.player(h, HERE.west(10));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        h.assertTrue(FormActions.detach(p, 3), "Could not detach");
        var body = (HeadlessBody) h.getLevel().getEntity(FormActions.state(p).body());
        var pickup = HeadRegistry.Spot.of(body);
        Vec3 to = h.absoluteVec(Vec3.atBottomCenterOf(HERE));
        p.moveTo(to.x, to.y, to.z, 0, 0);
        p.setOnGround(true);
        h.assertValueEqual(Courier.book(p), "courier.headinajar.booked", "Could not book");
        int charge = FormActions.state(p).charge();
        surround(h, Blocks.STONE, Blocks.LAVA);
        h.assertFalse(Courier.deliver(p), "Delivered into lava");
        surround(h, Blocks.MAGMA_BLOCK, Blocks.AIR);
        h.assertFalse(Courier.deliver(p), "Delivered onto magma");
        h.assertValueEqual(HeadRegistry.Spot.of(body), pickup, "Moved before a safe spot was available");
        h.assertValueEqual(Courier.quote(p).status(), Courier.Status.BLOCKED, "Missing blocked warning");
        surround(h, Blocks.STONE, Blocks.AIR);
        h.assertTrue(Courier.deliver(p) && body.distanceTo(p) < 3, "Could not deliver once the area was safe");
        h.assertTrue(body.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE), "Lost armour");
        h.assertValueEqual(FormActions.state(p).charge(), charge, "Charged twice");
        SawTableGameTests.done(h, p);
    }
}
