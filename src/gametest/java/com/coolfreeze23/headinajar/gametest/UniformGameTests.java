package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.work.Uniforms;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Uniform Allowance (0.8.4), which needs nothing from the supplier: body armour issued by Use to a worker of a
 * uniform size, In Uniform in chest, legs and feet of one material (+2 at dawn, Security a little faster), the head still
 * Policy 4.1's, a creature with no size and a worker's own armour refused, and the issue back on Let go.
 * {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class UniformGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static void issue(ServerPlayer p, net.minecraft.world.entity.Mob mob, Item piece) {
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(piece));
        p.interactOn(mob, InteractionHand.MAIN_HAND);
    }

    @GameTest(template = "platform")
    public static void aZombieIssuedIronIsInUniformUntilLetGo(GameTestHelper h) {
        ServerPlayer p = StaffRuleGameTests.player(h, new BlockPos(5, 2, 7));
        Zombie z = StaffRuleGameTests.hire(h, p, EntityType.ZOMBIE, FLOOR);
        issue(p, z, Items.IRON_CHESTPLATE);
        h.assertTrue(z.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE), "the chestplate was not issued: " + Refusals.lastDelivered(p));
        h.assertTrue(p.getMainHandItem().isEmpty(), "the chestplate stayed in hand");
        h.assertFalse(Uniforms.inUniform(z), "a chestplate alone is a uniform");
        issue(p, z, Items.IRON_LEGGINGS);
        issue(p, z, Items.GOLDEN_BOOTS);
        h.assertFalse(Uniforms.inUniform(z), "iron and gold are one uniform");
        h.assertTrue(Uniforms.pace(z, WorkTable.SECURITY) == 1f, "Security out of uniform is faster");
        // the gold boots swapped for iron: the gold comes back
        issue(p, z, Items.IRON_BOOTS);
        h.assertTrue(p.getInventory().countItem(Items.GOLDEN_BOOTS) == 1, "the replaced boots did not come back");
        h.assertTrue(Uniforms.inUniform(z), "chest, legs and feet of iron are not a uniform");
        h.assertTrue(Uniforms.pace(z, WorkTable.SECURITY) == Uniforms.SECURITY, "Security in uniform is at " + Uniforms.pace(z, WorkTable.SECURITY));
        h.assertTrue(Uniforms.pace(z, WorkTable.HAULING) == 1f, "Hauling in uniform is faster");
        StaffFile f = new StaffFile();
        f.morale = 50;
        Uniforms.dawn(z, f);
        h.assertTrue(f.morale == 50 + Uniforms.MORALE, "a dawn in uniform moved morale to " + f.morale);
        // the head is still Policy 4.1's: an iron helmet refused (the Hard Hat taken off first)
        z.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        issue(p, z, Items.IRON_HELMET);
        h.assertTrue(z.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && "hard_hat.helmet".equals(Refusals.lastDelivered(p)),
                "an iron helmet with a uniform: " + Refusals.lastDelivered(p));
        // Let go: the issue comes back with the Lanyard
        Workforce.letGo(p, z);
        for (Item piece : new Item[]{Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS})
            h.assertTrue(p.getInventory().countItem(piece) == 1, "not returned on Let go: " + piece);
        h.assertTrue(z.getItemBySlot(EquipmentSlot.CHEST).isEmpty() && z.getItemBySlot(EquipmentSlot.FEET).isEmpty(), "it left in uniform");
        StaffRuleGameTests.done(h, p);
    }

    @GameTest(template = "platform")
    public static void noSizeAndOwnArmourAreRefused(GameTestHelper h) {
        ServerPlayer p = StaffRuleGameTests.player(h, new BlockPos(5, 2, 7));
        Villager v = StaffRuleGameTests.hire(h, p, EntityType.VILLAGER, FLOOR);
        issue(p, v, Items.IRON_CHESTPLATE);
        h.assertTrue(v.getItemBySlot(EquipmentSlot.CHEST).isEmpty() && p.getMainHandItem().is(Items.IRON_CHESTPLATE), "a villager was issued armour");
        h.assertTrue("uniform.no_size".equals(Refusals.lastDelivered(p)), "a villager said " + Refusals.lastDelivered(p));
        Zombie z = StaffRuleGameTests.hire(h, p, EntityType.ZOMBIE, new BlockPos(9, 2, 9));
        z.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
        issue(p, z, Items.IRON_CHESTPLATE);
        h.assertTrue(z.getItemBySlot(EquipmentSlot.CHEST).is(Items.LEATHER_CHESTPLATE), "its own chestplate was confiscated");
        h.assertTrue("uniform.own".equals(Refusals.lastDelivered(p)), "its own armour said " + Refusals.lastDelivered(p));
        // not issued, so not given away on Let go
        Workforce.letGo(p, z);
        h.assertTrue(p.getInventory().countItem(Items.LEATHER_CHESTPLATE) == 0, "Let go gave away its own chestplate");
        StaffRuleGameTests.done(h, p);
    }
}
