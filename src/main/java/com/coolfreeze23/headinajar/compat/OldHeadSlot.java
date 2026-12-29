package com.coolfreeze23.headinajar.compat;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.item.RelayGogglesItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Recover goggles from the retired Curios head slot on login, before Curios returns them on the next tick.
 * A bare jar cannot pick up overflow drops. Try the Ender Chest first, keep any remaining drops alive,
 * and tell the player where each kind of goggles went.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class OldHeadSlot {
    private OldHeadSlot() {
    }

    /** The player whose items are being handed back right now (the hand-back runs on the server thread, at once). */
    private static ServerPlayer giving;
    /** Marks an item dropped by a hand-back: it never despawns, and a touch that would destroy it does not pick it up. */
    public static final String KEPT = HeadInAJar.MOD_ID + ":handed_back";
    /** Goggles put in the Ender Chest, and dropped, during the current hand-back. */
    private static final Set<Item> TO_CHEST = new LinkedHashSet<>();
    private static final Set<Item> TO_FLOOR = new LinkedHashSet<>();

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && Compat.curios()) {
            giveBack(player, () -> CuriosCompat.giveBackInvalid(player));
        }
    }

    /**
     * Runs a hand-back that gives the player items as Curios does (into the inventory, the rest dropped at their feet)
     * with the safety above, and tells the player where any goggles went.
     */
    public static void giveBack(ServerPlayer player, Runnable handBack) {
        Map<Item, Integer> before = goggles(player.getInventory());
        TO_CHEST.clear();
        TO_FLOOR.clear();
        giving = player;
        try {
            handBack.run();
        } finally {
            giving = null;
        }
        goggles(player.getInventory()).forEach((item, count) -> {
            if (count > before.getOrDefault(item, 0)) tell(player, "inventory", item);
        });
        TO_CHEST.forEach(item -> tell(player, "ender_chest", item));
        TO_FLOOR.forEach(item -> tell(player, "floor", item));
        TO_CHEST.clear();
        TO_FLOOR.clear();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dropped(EntityJoinLevelEvent event) {
        ServerPlayer player = giving;
        if (player == null || !(event.getEntity() instanceof ItemEntity drop) || event.getLevel() != player.level()) return;
        ItemStack stack = drop.getItem().copy();
        ItemStack rest = player.getEnderChestInventory().addItem(stack.copy());
        if (stack.getItem() instanceof RelayGogglesItem && rest.getCount() < stack.getCount()) TO_CHEST.add(stack.getItem());
        if (rest.isEmpty()) {
            event.setCanceled(true);
            return;
        }
        drop.setItem(rest);
        drop.setUnlimitedLifetime();
        drop.getPersistentData().putBoolean(KEPT, true);
        if (rest.getItem() instanceof RelayGogglesItem) TO_FLOOR.add(rest.getItem());
    }

    /**
     * A player with infinite materials (creative) who touches an item none of which fits in their inventory destroys it
     * (vanilla {@code Inventory.add}). A handed-back item is not picked up by such a touch: it stays where it lies
     * until there is room for it.
     */
    @SubscribeEvent
    public static void touched(ItemEntityPickupEvent.Pre event) {
        ItemEntity drop = event.getItemEntity();
        Player player = event.getPlayer();
        if (drop.getPersistentData().getBoolean(KEPT) && player.hasInfiniteMaterials() && !fits(player.getInventory(), drop.getItem())) {
            event.setCanPickup(TriState.FALSE);
        }
    }

    /** Whether any of this stack would go into the inventory (where vanilla's pickup puts it). */
    static boolean fits(Inventory inventory, ItemStack stack) {
        return inventory.getFreeSlot() >= 0 || !stack.isDamaged() && inventory.getSlotWithRemainingSpace(stack) >= 0;
    }

    private static Map<Item, Integer> goggles(Inventory inventory) {
        Map<Item, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack s = inventory.getItem(i);
            if (s.getItem() instanceof RelayGogglesItem) counts.merge(s.getItem(), s.getCount(), Integer::sum);
        }
        return counts;
    }

    private static void tell(ServerPlayer player, String where, Item item) {
        player.sendSystemMessage(Component.translatable("message.headinajar.curios_head." + where, Component.translatable(item.getDescriptionId())));
    }
}
