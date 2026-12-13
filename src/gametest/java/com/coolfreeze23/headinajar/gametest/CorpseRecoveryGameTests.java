package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CorpseRecoveryGameTests {
    private static final BlockPos HOME = new BlockPos(7, 2, 7);

    private static HeadlessBody loseBody(GameTestHelper h, ServerPlayer p) {
        p.getInventory().clearContent();
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        p.getInventory().add(new ItemStack(Items.DIAMOND, 3));
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.REINFORCED_JAR.get()),
                new ItemStack(ModRegistry.RELAY_GOGGLES.get()), new ItemStack(ModRegistry.COLLAR_CAM.get()),
                h.absoluteVec(Vec3.atBottomCenterOf(HOME.east())), null), "Separation failed");
        FormActions.state(p).setModule(0, new ItemStack(ModRegistry.module(ModuleType.HOP_SPRINGS)));
        h.assertTrue(FormActions.bodyDied(p), "Body survived");
        var body = (HeadlessBody) h.getLevel().getEntity(FormActions.state(p).body());
        h.assertTrue(body != null && body.isCorpse(), "Missing corpse");
        return body;
    }

    private static void use(ServerPlayer p, HeadlessBody body, boolean sneak) {
        p.setShiftKeyDown(sneak);
        p.interactOn(body, InteractionHand.MAIN_HAND);
    }

    private static void inspect(GameTestHelper h, ServerPlayer p, HeadlessBody body) {
        use(p, body, false);
        h.assertTrue(p.containerMenu instanceof ChestMenu && body.isAlive(), "Inspection must open the belongings");
        p.closeContainer();
    }

    @GameTest(template = "platform")
    public static void bareJarCanReturnWithEverythingExceptItsEmptyJar(GameTestHelper h) {
        var p = SawTableGameTests.player(h, HOME);
        var body = loseBody(h, p);
        use(p, body, true);
        h.assertTrue(p.containerMenu instanceof ChestMenu && body.isAlive(), "Sneaking alone spent the jar");
        p.closeContainer();
        inspect(h, p, body);
        use(p, body, true);
        var inv = p.getInventory();
        h.assertTrue(FormActions.state(p).form() == Form.BODY && p.getHealth() == 6, "Normal suture recovery was not applied");
        h.assertTrue(body.isRemoved() && HeadRegistry.get(p).body(p.getUUID()) == null, "A second corpse survived");
        h.assertValueEqual(inv.countItem(ModRegistry.REINFORCED_JAR.get()), 0, "Returned the broken jar");
        h.assertValueEqual(inv.countItem(ModRegistry.module(ModuleType.HOP_SPRINGS)), 1, "Lost the module");
        h.assertValueEqual(inv.countItem(Items.DIAMOND), 3, "Lost the belongings");
        h.assertTrue(p.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE), "Lost worn armour");
        h.assertTrue(inv.countItem(ModRegistry.RELAY_GOGGLES.get()) == 1 && inv.countItem(ModRegistry.COLLAR_CAM.get()) == 1,
                "Lost the goggles or collar");
        h.assertFalse(FormActions.emergencySuture(p, body), "The same confirmation worked twice");
        SawTableGameTests.done(h, p);
    }

    @GameTest(template = "platform")
    public static void occupiedHandsCannotConfirmAndASuppliedKitAlwaysWins(GameTestHelper h) {
        var p = SawTableGameTests.player(h, HOME);
        var body = loseBody(h, p);
        for (var hand : InteractionHand.values()) {
            inspect(h, p, body);
            p.setItemInHand(hand, new ItemStack(Items.STICK));
            use(p, body, true);
            h.assertTrue(body.isAlive() && p.getItemInHand(hand).is(Items.STICK), "Occupied hand spent the jar or the item");
            p.closeContainer();
            p.setItemInHand(hand, ItemStack.EMPTY);
        }
        inspect(h, p, body);
        body.belongings().addItem(new ItemStack(ModRegistry.SUTURE_KIT.get()));
        use(p, body, true);
        h.assertTrue(FormActions.state(p).form() == Form.BODY && p.getInventory().countItem(ModRegistry.REINFORCED_JAR.get()) == 1,
                "The kit supplied after inspection did not preserve the jar");
        h.assertValueEqual(p.getInventory().countItem(ModRegistry.SUTURE_KIT.get()), 0, "Kit was not spent");
        SawTableGameTests.done(h, p);
    }

    @GameTest(template = "platform", timeoutTicks = 340)
    public static void confirmationExpiresAndDoesNotTransferToATrustedJar(GameTestHelper h) {
        var p = SawTableGameTests.player(h, HOME);
        var body = loseBody(h, p);
        var friend = SawTableGameTests.player(h, HOME.west());
        FormActions.detach(friend, 3);
        var registry = HeadRegistry.get(p);
        registry.setTrust(p.getUUID(), friend.getUUID(), true);
        inspect(h, p, body);
        inspect(h, friend, body);
        use(friend, body, true);
        h.assertTrue(body.isAlive() && FormActions.state(friend).form() == Form.JAR, "Trust gave the other player a body");
        friend.closeContainer();
        registry.setTrust(p.getUUID(), friend.getUUID(), false);
        h.runAfterDelay(302, () -> {
            use(p, body, true);
            h.assertTrue(body.isAlive() && p.containerMenu instanceof ChestMenu, "A stale warning spent the jar");
            p.closeContainer();
            SawTableGameTests.done(h, p, friend);
        });
    }
}
