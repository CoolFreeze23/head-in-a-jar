package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.form.NeuroLink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Travel Expenses. Only an actual pickup on the trip qualifies. The samples stay in the employee's inventory. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Expedition {
    public static final int DISTANCE = 32;
    private static final int RETURN_RADIUS = 3;
    private static final String ADVANCEMENT = "travel_expenses";
    private static final String TICKET = "headinajar_travel_expenses";

    // Track loose drops only until pickup, without changing their components or retaining unloaded entities.
    private record Drop(UUID miner, HeadRegistry.Head head) {}
    private static final Map<ItemEntity, Drop> DROPS = new WeakHashMap<>();

    private Expedition() {}

    /** The player's own docked head, or null. Registry-only so distant or unloaded Cradles stay unloaded. */
    @Nullable
    public static HeadRegistry.Head dockedHead(ServerPlayer player) {
        var state = FormActions.state(player);
        if (state.form() != Form.LINKED || state.carryingHead()) return null;
        HeadRegistry.Head head = HeadRegistry.get(player).head(player.getUUID());
        return head != null && head.where() == HeadRegistry.Where.CRADLE ? head : null;
    }

    private static boolean eligible(ServerPlayer player) {
        return player.isAlive() && player.gameMode.getGameModeForPlayer().isSurvival() && !(player instanceof FakePlayer);
    }

    private static boolean away(Vec3 at, Vec3 home) {
        double dx = at.x - home.x, dz = at.z - home.z;
        return dx * dx + dz * dz >= DISTANCE * DISTANCE;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void mined(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player) || !eligible(player)
                || !event.getState().is(Tags.Blocks.ORES) || event.getDrops().isEmpty()) return;
        var head = dockedHead(player);
        if (head == null || !head.spot().dimension().equals(event.getLevel().dimension())
                || event.getLevel() != player.serverLevel() || !away(player.position(), head.spot().pos())
                || !away(Vec3.atCenterOf(event.getPos()), head.spot().pos())) return;
        var holder = player.server.getAdvancements().get(HeadInAJar.id(ADVANCEMENT));
        if (holder == null || player.getAdvancements().getOrStartProgress(holder).isDone()
                || NeuroLink.quality(player, FormActions.state(player), head.spot()) <= 0) return;
        Drop drop = new Drop(player.getUUID(), head);
        for (ItemEntity item : event.getDrops()) DROPS.put(item, drop);
    }

    @SubscribeEvent
    public static void collected(ItemEntityPickupEvent.Post event) {
        Drop drop = DROPS.get(event.getItemEntity());
        if (drop == null || !(event.getPlayer() instanceof ServerPlayer player)
                || !player.getUUID().equals(drop.miner()) || !eligible(player)) return;
        // A new docking makes a new registry record, even for the same block and owner.
        HeadRegistry.Head head = dockedHead(player);
        if (head != drop.head() || !head.spot().dimension().equals(player.level().dimension())
                || NeuroLink.quality(player, FormActions.state(player), head.spot()) <= 0) return;
        DROPS.remove(event.getItemEntity());
        CompoundTag data = player.getPersistentData();
        boolean first = !data.contains(TICKET);
        CompoundTag ticket = data.getCompound(TICKET);
        ticket.putLong("Home", BlockPos.containing(head.spot().pos()).asLong());
        // Keep every kind collected. Losing one sample never prevents trying a different ore.
        ticket.putBoolean(key(event.getOriginalStack()), true);
        data.put(TICKET, ticket);
        if (first) player.displayClientMessage(Component.translatable("message.headinajar.remote.return"), true);
    }

    private static String key(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    /** Start clean even if a head was taken out and redocked between two checks. */
    public static void reset(ServerPlayer player) {
        player.getPersistentData().remove(TICKET);
    }

    @SubscribeEvent
    public static void changedWorld(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) reset(player);
    }

    @SubscribeEvent
    public static void returned(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 0
                || !player.getPersistentData().contains(TICKET)) return;
        CompoundTag ticket = player.getPersistentData().getCompound(TICKET);
        HeadRegistry.Head head = dockedHead(player);
        if (!eligible(player) || head == null || !head.spot().dimension().equals(player.level().dimension())
                || ticket.getLong("Home") != BlockPos.containing(head.spot().pos()).asLong()) {
            reset(player);
            return;
        }
        if (player.position().distanceToSqr(head.spot().pos()) > RETURN_RADIUS * RETURN_RADIUS) return;
        BlockPos home = BlockPos.containing(head.spot().pos());
        if (!(player.serverLevel().getBlockEntity(home) instanceof LifeSupportCradleBlockEntity cradle)
                || !player.getUUID().equals(cradle.owner())
                || NeuroLink.quality(player, FormActions.state(player), head.spot()) <= 0) return;
        if (!player.getInventory().hasAnyMatching(stack -> !stack.isEmpty() && ticket.getBoolean(key(stack)))) return;
        reset(player);
        Advance.grant(player, ADVANCEMENT);
    }
}
