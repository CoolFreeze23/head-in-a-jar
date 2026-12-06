package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 0.8.3, the Cargo Net: what a hauling happy ghast carries, told to the games that see it, so the net slung under it
 * shows the actual things. A new payload, registered optional (a game without it connects and plays as 0.8.2, and a
 * server sends it only to a game that has the channel); it carries item ids and a rough count, not whole stacks, and
 * goes out only when what shows changes (checked every {@link #EVERY} ticks) and when a player starts seeing the ghast.
 * What a worker carries is read the way the existing carry look reads it ({@link WorkerData#carried}). Nothing here
 * changes what a ghast carries: that is the staff side's. 0.8.4: a staff copper golem's carry goes out the same way, the
 * payload's shape unchanged, so the golem's hands show the real thing.
 */
public final class CargoNet {
    /** At most this many things show in the net: the largest stacks first. */
    public static final int SHOWN = 4;
    /** How often a hauling happy ghast's load is compared with what was last told. */
    public static final int EVERY = 10;

    /** One thing in the net: its item and a count bucket ({@link #bucket}). */
    public record Load(Item item, int bucket) {
        static final StreamCodec<RegistryFriendlyByteBuf, Load> CODEC = StreamCodec.composite(
                ByteBufCodecs.registry(Registries.ITEM), Load::item, ByteBufCodecs.VAR_INT, Load::bucket, Load::new);
    }

    /** What the net under {@code entity} shows (empty: nothing, the net comes off). */
    public record Cargo(int entity, List<Load> loads) implements CustomPacketPayload {
        public static final Type<Cargo> TYPE = new Type<>(HeadInAJar.id("worker_cargo"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Cargo> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Cargo::entity, Load.CODEC.apply(ByteBufCodecs.list(SHOWN)), Cargo::loads, Cargo::new);

        @Override
        public Type<Cargo> type() {
            return TYPE;
        }
    }

    /** What was last told about each ghast, server side. */
    private static final Map<Mob, List<Load>> TOLD = new WeakHashMap<>();

    private CargoNet() {
    }

    /** A count as the net shows it: 0 one item, 1 up to 8, 2 up to 32, 3 more (one to four copies in the net). */
    public static int bucket(int count) {
        return count <= 1 ? 0 : count <= 8 ? 1 : count <= 32 ? 2 : 3;
    }

    /**
     * What the net shows for a carry: the {@link #SHOWN} largest stacks (ties in the order carried), one entry each, with
     * the same item's stacks counted together.
     */
    public static List<Load> of(List<ItemStack> carried) {
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack s : carried) {
            if (s.isEmpty()) continue;
            ItemStack same = null;
            for (ItemStack m : merged) if (m.is(s.getItem())) same = m;
            if (same != null) same.grow(s.getCount());
            else merged.add(s.copyWithCount(s.getCount()));
        }
        List<ItemStack> order = new ArrayList<>(merged);
        order.sort(Comparator.comparingInt(ItemStack::getCount).reversed());
        List<Load> out = new ArrayList<>();
        for (int i = 0; i < order.size() && i < SHOWN; i++) out.add(new Load(order.get(i).getItem(), bucket(order.get(i).getCount())));
        return out;
    }

    /**
     * What a happy ghast's net shows now (empty for one that is not hauling, or not a hired adult happy ghast); 0.8.4: and
     * what a staff copper golem carries in its hands, the same payload.
     */
    public static List<Load> now(Entity e) {
        if (!Airship.isAdultHappyGhast(e) && !Copper.isGolem(e)) return List.of();
        WorkerData d = Workforce.data(e);
        return d == null ? List.of() : of(d.carried);
    }

    public static boolean hears(ServerPlayer player) {
        return player.connection != null && player.connection.hasChannel(Cargo.TYPE);
    }

    private static void send(ServerPlayer player, Mob mob, List<Load> loads) {
        if (hears(player)) PacketDistributor.sendToPlayer(player, new Cargo(mob.getId(), loads));
    }

    /** A hauling happy ghast: every {@link #EVERY} ticks, its load to everyone seeing it if what shows changed. */
    @SubscribeEvent
    public static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level) || mob.tickCount % EVERY != 0) return;
        if (!carries(mob)) return;
        List<Load> loads = now(mob);
        List<Load> told = TOLD.get(mob);
        if (loads.equals(told == null ? List.of() : told)) return;
        if (loads.isEmpty()) TOLD.remove(mob);
        else TOLD.put(mob, loads);
        for (ServerPlayer p : level.getChunkSource().chunkMap.getPlayers(mob.chunkPosition(), false)) send(p, mob, loads);
    }

    /** A player starts seeing a hauling happy ghast: it is told the load (nothing is sent for an empty net). */
    @SubscribeEvent
    public static void tracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Mob mob && carries(mob) && event.getEntity() instanceof ServerPlayer p) {
            List<Load> loads = now(mob);
            if (!loads.isEmpty()) send(p, mob, loads);
        }
    }

    /** A creature whose load is told: a happy ghast (its net), a copper golem (0.8.4: its hands). */
    private static boolean carries(Mob mob) {
        return Airship.isHappyGhast(mob) || Copper.isGolem(mob);
    }

    /** Registers the payload (on the workforce's optional registrar). */
    public static void register(PayloadRegistrar registrar) {
        registrar.playToClient(Cargo.TYPE, Cargo.CODEC, (msg, ctx) -> {
            if (!com.coolfreeze23.headinajar.client.copper.GolemLooks.cargo(msg)) com.coolfreeze23.headinajar.client.airship.GhastLooks.cargo(msg);
        });
    }

    /** The load last told for a ghast (tests), or null when none has gone out. */
    public static List<Load> told(Mob mob) {
        return TOLD.get(mob);
    }
}
