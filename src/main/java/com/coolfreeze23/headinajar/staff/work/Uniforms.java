package com.coolfreeze23.headinajar.staff.work;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffShake;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.4, the Uniform Allowance (4.21). A worker of a uniform size (the entity tag {@code headinajar:uniform_sizes}:
 * the zombies, skeletons and piglins, who wear armour as we do) is issued armour by Use: a chestplate, leggings or boots
 * goes on, and comes back on Let go. In chest, legs and feet of one armour material it is In Uniform: +{@link #MORALE}
 * each dawn, and Security at x{@link #SECURITY}. The head is Policy 4.1's: a Hard Hat or nothing, so helmets are still
 * refused (copper included: "Copper is still a helmet."). Works with any material, with or without the supplier; copper
 * is the cheap set where there is copper armour.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Uniforms {
    public static final int MORALE = 2;
    public static final float SECURITY = 1.1f;
    public static final TagKey<EntityType<?>> SIZES = TagKey.create(Registries.ENTITY_TYPE, HeadInAJar.id("uniform_sizes"));
    /** On a worker: the slots it was issued (chest 1, legs 2, feet 4), so Let go gives back only what was issued. */
    public static final String ISSUED = "headinajar:uniform_issued";
    /** The slots a uniform is: Policy 4.1 has the head. */
    public static final List<EquipmentSlot> BODY = List.of(EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    /** Pieces issued and refused (tests). */
    public static final List<String> EVENTS = new ArrayList<>();

    // convertTo clears the old slots before Post. Remember only issued gear, never the mob or its level.
    private static final java.util.Map<Mob, java.util.Map<EquipmentSlot, ItemStack>> CONVERTING = new java.util.WeakHashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void converting(net.neoforged.neoforge.event.entity.living.LivingConversionEvent.Pre event) {
        if (!(event.getEntity() instanceof Mob old) || !Workforce.isWorker(old)) return;
        int issued = old.getPersistentData().getInt(ISSUED);
        CONVERTING.remove(old);
        if (issued == 0) return;
        var snapshot = new java.util.EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);
        for (EquipmentSlot slot : BODY) {
            if ((issued & bit(slot)) != 0 && !old.getItemBySlot(slot).isEmpty()) snapshot.put(slot, old.getItemBySlot(slot).copy());
        }
        CONVERTING.put(old, snapshot);
    }

    static void converted(Mob old, Mob now) {
        var snapshot = CONVERTING.remove(old);
        if (snapshot == null) return;
        int issued = 0;
        for (var entry : snapshot.entrySet()) {
            if (ItemStack.matches(now.getItemBySlot(entry.getKey()), entry.getValue())) issued |= bit(entry.getKey());
        }
        if (issued != 0) now.getPersistentData().putInt(ISSUED, issued);
    }

    private Uniforms() {
    }

    private static int bit(EquipmentSlot slot) {
        return 1 << BODY.indexOf(slot);
    }

    /** The material of the uniform it wears (chest, legs and feet of one armour material), or null. */
    public static Holder<ArmorMaterial> uniform(Mob mob) {
        Holder<ArmorMaterial> material = null;
        for (EquipmentSlot slot : BODY) {
            if (!(mob.getItemBySlot(slot).getItem() instanceof ArmorItem armor)) return null;
            if (material == null) material = armor.getMaterial();
            else if (!material.equals(armor.getMaterial())) return null;
        }
        return material;
    }

    public static boolean inUniform(Mob mob) {
        return uniform(mob) != null;
    }

    /** A worker's dawn: In Uniform, +{@link #MORALE}. */
    public static void dawn(Mob mob, StaffFile f) {
        if (inUniform(mob)) StaffBlocks.adjust(f, MORALE);
    }

    /** The jobs' pace: Security in uniform at x{@link #SECURITY}. */
    public static float pace(Mob mob, String job) {
        return WorkTable.SECURITY.equals(job) && inUniform(mob) ? SECURITY : 1f;
    }

    /** A helmet used on a worker ({@code HardHatItem.use}): Policy 4.1 refuses it, and a copper one says so. */
    public static void helmet(ServerPlayer player, Mob mob, ItemStack stack) {
        boolean copper = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("copper");
        Refusals.deny(player, StaffShake.at(mob), copper ? "uniform.copper_helmet" : "hard_hat.helmet");
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add(copper ? "copper helmet" : "helmet");
    }

    /**
     * A chestplate, leggings or boots used on a worker: issued (the old issued piece back to the player), or refused (no
     * uniform size; its own armour on). Before the creature's own use, and before the player puts it on instead.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void issue(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof ArmorItem armor) || !BODY.contains(armor.getEquipmentSlot())) return;
        if (!(event.getTarget() instanceof Mob mob) || !Workforce.isWorkerOn(event.getLevel(), mob)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (!Workforce.mayExchange(mob, player)) return;
        EquipmentSlot slot = armor.getEquipmentSlot();
        if (!mob.getType().is(SIZES)) {
            Refusals.deny(player, StaffShake.at(mob), "uniform.no_size", Workforce.name(mob));
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("no size");
            return;
        }
        int issued = mob.getPersistentData().getInt(ISSUED);
        ItemStack old = mob.getItemBySlot(slot);
        if (!old.isEmpty() && (issued & bit(slot)) == 0) {
            Refusals.deny(player, StaffShake.at(mob), "uniform.own", Workforce.name(mob));
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("own");
            return;
        }
        mob.setItemSlot(slot, stack.copyWithCount(1));
        mob.setGuaranteedDrop(slot);
        stack.consume(1, player);
        if (!old.isEmpty()) Workforce.give(player, old);
        mob.getPersistentData().putInt(ISSUED, issued | bit(slot));
        mob.level().playSound(null, mob.getX(), mob.getY(), mob.getZ(), armor.getMaterial().value().equipSound().value(), SoundSource.NEUTRAL, 1, 1);
        player.swing(InteractionHand.MAIN_HAND, true);
        Holder<ArmorMaterial> uniform = uniform(mob);
        String key = uniform == null ? "message.headinajar.uniform.issued"
                : uniform.value() == ArmorMaterials.NETHERITE.value() ? "message.headinajar.uniform.netherite" : "message.headinajar.uniform.complete";
        player.displayClientMessage(Component.translatable(key, Workforce.name(mob)), true);
        WorkerLooks.changed(mob);
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add(uniform == null ? "issued" : "uniform");
    }

    /** Let go: the pieces it was issued go back with the Lanyard. */
    public static void letGo(ServerPlayer to, Mob mob) {
        int issued = mob.getPersistentData().getInt(ISSUED);
        if (issued == 0) return;
        for (EquipmentSlot slot : BODY) {
            if ((issued & bit(slot)) == 0) continue;
            ItemStack piece = mob.getItemBySlot(slot);
            if (piece.isEmpty()) continue;
            Workforce.give(to, piece.copy());
            mob.setItemSlot(slot, ItemStack.EMPTY);
        }
        mob.getPersistentData().remove(ISSUED);
    }
}
