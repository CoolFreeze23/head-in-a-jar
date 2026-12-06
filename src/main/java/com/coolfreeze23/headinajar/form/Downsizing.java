package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.block.HeadInfo;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.4, Downsizing: a head wrung dry through a dry sponge to {@value #RATIO} of its size and re-jarred in a Reduced
 * Jar, where it stays, at that size, everywhere (on a shelf, in a hand, on a host, on its own player's body), until
 * Rehydration Therapy at a Life Support Cradle. Nothing here is drawn smaller than it is: a downsized head is small.
 * <p>
 * A creature's head is downsized by its recorded jar alone ({@code "Jar"} = {@link HeadInfo#REDUCED}), which every
 * client already gets wherever it sees the head; the day it was done is kept beside it ({@code "Downsized"}) for the
 * tooltip. A player's own head is {@link JarState#reduced()}, saved with the player and sent to clients in the optional
 * {@code HeadSize} payload. Only Life Support and Compact Jars (the saw's rank 1) can be downsized: the head is wrung
 * small, the jar's third module slot goes, and the jar holds {@value #SALINE} mB and {@value #INTEGRITY} integrity.
 */
public final class Downsizing {
    /** The size a downsized head is, of what it was, everywhere it is drawn and measured. */
    public static final float RATIO = 0.6f;
    /** The Reduced Jar's item id, as a head records it. */
    public static final String JAR = HeadInfo.REDUCED;
    /** A downsized player's jar: two module slots, 600 mB of saline, 6 integrity (thin glass). */
    public static final int SLOTS = 2, SALINE = 600, INTEGRITY = 6;
    /** A downsized member of staff takes this much morale once ("Morale is a separate matter."). */
    public static final int MORALE = 15;
    /** The jarred head's tag key for the day it was downsized. */
    public static final String DAY = "Downsized";

    private Downsizing() {
    }

    // --- what is small ------------------------------------------------------------------------------------------------

    /** Whether a recorded jar id is the Reduced Jar. */
    public static boolean reduced(String jar) {
        return JAR.equals(jar);
    }

    /** Whether a jarred head item is downsized. */
    public static boolean reduced(ItemStack head) {
        return head.is(ModRegistry.JARRED_HEAD.get()) && reduced(JarredHeadItem.jar(head));
    }

    /**
     * Whether a player's own head is downsized. On a server from their saved state; on a client from the {@code HeadSize}
     * the server sent (a server without it never sends one, and nothing there is small).
     */
    public static boolean reduced(Player player) {
        return player != null && player.hasData(ModRegistry.JAR_STATE) && player.getData(ModRegistry.JAR_STATE).reduced();
    }

    /**
     * Whether the head on this host is downsized: its rider's (a jarred player's, whether or not this side has been
     * told yet that it is seated), else the seconded head on its collar (by its jar, which the server has and every
     * client is sent). False with no head on it, except on a client, where an empty host keeps the size of the last
     * head seen on it: a rider's seat and its form reach a client in separate packets, and between them the host must
     * not wear the other size's fitting for a frame.
     */
    public static boolean headReduced(Entity host) {
        if (host == null) return false;
        boolean client = host.level().isClientSide;
        Boolean size = null;
        if (host.getFirstPassenger() instanceof Player rider && rider.hasData(ModRegistry.JAR_STATE)
                && (com.coolfreeze23.headinajar.host.Hosts.pilot(host) == rider || rider.getData(ModRegistry.JAR_STATE).form() == Form.JAR)) {
            size = reduced(rider);
        } else if (client) {
            size = clientSecondee.apply(host);
        } else if (com.coolfreeze23.headinajar.staff.second.Secondees.seated(host)) {
            var d = com.coolfreeze23.headinajar.staff.second.Secondees.data(host);
            size = d != null && reduced(d.head);
        }
        if (!client) return size != null && size;
        if (size != null) {
            LAST_SEEN.put(host, size);
            return size;
        }
        return LAST_SEEN.getOrDefault(host, false);
    }

    /**
     * On a client: the size of the seconded head it was told sits on this host, or null with none seated (set by the
     * client's setup).
     */
    public static java.util.function.Function<Entity, Boolean> clientSecondee = e -> null;
    /** On a client: the size of the last head seen on each host (weakly held: gone with the entity). */
    private static final java.util.Map<Entity, Boolean> LAST_SEEN = new java.util.WeakHashMap<>();

    // --- a creature's head ----------------------------------------------------------------------------------------

    /**
     * Why a creature's jarred head cannot be downsized, as a refusal key under {@code refusal.headinajar.} (its one
     * argument the species), or null when it can.
     */
    public static String refusal(ItemStack head) {
        if (!head.is(ModRegistry.JARRED_HEAD.get())) return "downsizing.no_head";
        if (reduced(head)) return "downsizing.already";
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.getUnsafe();
        EntityType<?> type = JarredHeadItem.type(head);
        // heavy heads: a jar above the standard size, or a creature that needs one (a big slime)
        if (com.coolfreeze23.headinajar.staff.SawTable.rank(HeadInfo.jar(tag)) > 1) return "downsizing.heavy";
        if (type != null && com.coolfreeze23.headinajar.staff.SawTable.needs(type, tag.getCompound("Entity")) > 1) return "downsizing.heavy";
        if (type == null) return "downsizing.no_head";
        // 0.8.4: a giant's head was reduced on intake (there is a minimum); an oversize head would not fit the Reduced Jar's glass
        if (BigHeads.giant(type, tag.getCompound("Entity"))) return "downsizing.already";
        if (BigHeads.oversize(type, tag.getCompound("Entity"))) return "downsizing.oversize";
        return null;
    }

    /**
     * The head downsized: a copy in a Reduced Jar, the day noted, and for a member of staff a line in its history and
     * {@value #MORALE} morale gone (its wage is not touched: "Wages are unchanged. Saline is not.").
     */
    public static ItemStack downsize(ItemStack head, ServerLevel level) {
        ItemStack out = head.copyWithCount(1);
        long day = Staff.day(level);
        CustomData.update(DataComponents.CUSTOM_DATA, out, tag -> {
            tag.putString("Jar", JAR);
            tag.putLong(DAY, day);
            // its first ring in the new jar is about the room
            if (tag.contains("Desk")) tag.getCompound("Desk").remove("Roomy");
        });
        StaffFile file = Staff.of(out);
        if (file != null) {
            file.note("downsized", day, "");
            if (file.staff()) file.morale = Math.max(0, file.morale - MORALE);
            Staff.write(out, file);
        }
        return out;
    }

    /** The head rehydrated to its full size, in a Life Support Jar (the Reduced Jar "is returned to stores"). */
    public static ItemStack rehydrate(ItemStack head, ServerLevel level) {
        ItemStack out = head.copyWithCount(1);
        long day = Staff.day(level);
        CustomData.update(DataComponents.CUSTOM_DATA, out, tag -> {
            tag.putString("Jar", HeadInfo.LIFE_SUPPORT);
            tag.remove(DAY);
        });
        StaffFile file = Staff.of(out);
        if (file != null) {
            file.note("rehydrated", day, "");
            Staff.write(out, file);
        }
        return out;
    }

    /** The day a jarred head was downsized (as the world counts it from 0), or -1. */
    public static long day(ItemStack head) {
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        return data != null && data.getUnsafe().contains(DAY) ? data.getUnsafe().getLong(DAY) : -1;
    }

    // --- a player's own head --------------------------------------------------------------------------------------

    /** Why this player's own head cannot be downsized (a refusal key, no arguments), or null when it can. */
    public static String refusal(Player player) {
        JarState state = player.getData(ModRegistry.JAR_STATE);
        if (state.reduced()) return "downsizing.already";
        if (state.slots() > 3) return "downsizing.management";
        return null;
    }

    /**
     * Downsizes a player's own head: the jar is reduced (no longer Compact: a Reduced Jar is its own), cut to
     * {@value #SLOTS} slots, and its saline and glass held to the Reduced Jar's. Returns the modules surplus to
     * requirements (the slots that went), for the caller to hand back; the player is told and every watcher sent it.
     */
    public static List<ItemStack> downsize(ServerPlayer player) {
        JarState state = player.getData(ModRegistry.JAR_STATE);
        List<ItemStack> surplus = new ArrayList<>();
        for (int i = SLOTS; i < JarState.MAX_SLOTS; i++) {
            ItemStack module = state.module(i);
            if (!module.isEmpty()) surplus.add(module.copy());
            state.setModule(i, ItemStack.EMPTY);
        }
        state.setCompact(false);
        state.setSlots(SLOTS);
        state.setReduced(true);
        state.setSaline(state.saline());
        state.setIntegrity(state.integrity());
        changed(player);
        return surplus;
    }

    /** Rehydrates a player's own head: full size again, in a Life Support Jar's three slots. */
    public static void rehydrate(ServerPlayer player) {
        JarState state = player.getData(ModRegistry.JAR_STATE);
        rehydrate(state);
        changed(player);
    }

    /** Rehydrates a saved state (an offline owner's, or before it is sent). */
    public static void rehydrate(JarState state) {
        state.setReduced(false);
        if (state.slots() < 3) state.setSlots(3);
    }

    /** After a player's size changes: their hitbox and eye, and every client that draws them. */
    public static void changed(ServerPlayer player) {
        player.refreshDimensions();
        com.coolfreeze23.headinajar.network.Network.sync(player);
    }
}
