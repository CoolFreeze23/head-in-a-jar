package com.coolfreeze23.headinajar.heritage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * 0.8.2, the Heritage Department: what the company adds when a suspicious block is brushed out. Vanilla's
 * {@code BrushableBlockEntity.brushingCompleted} calls {@link #completed} (through {@code BrushableFindMixin}) just before
 * it drops the find, so an extra item is dropped beside the find, never in its place: the block holds one item, and that
 * stays vanilla's. The site is the archaeology loot table the block was filled from (kept by the mixin from the first
 * brush, when vanilla forgets it, and saved with the block).
 */
public final class Excavation {
    private Excavation() {
    }

    /** The archaeology sites, by the loot table vanilla fills their blocks from. */
    public enum Site {
        DESERT_WELL, DESERT_PYRAMID, TRAIL_RUINS, OCEAN_WARM, OCEAN_COLD, OTHER;

        /** The site a block was filled from; null for a block that never had a table (placed by hand, or emptied before 0.8.2). */
        @Nullable
        public static Site of(@Nullable ResourceLocation table) {
            if (table == null) return null;
            if (!"minecraft".equals(table.getNamespace())) return OTHER;
            return switch (table.getPath()) {
                case "archaeology/desert_well" -> DESERT_WELL;
                case "archaeology/desert_pyramid" -> DESERT_PYRAMID;
                case "archaeology/trail_ruins_common", "archaeology/trail_ruins_rare" -> TRAIL_RUINS;
                case "archaeology/ocean_ruin_warm" -> OCEAN_WARM;
                case "archaeology/ocean_ruin_cold" -> OCEAN_COLD;
                default -> OTHER;
            };
        }
    }

    /**
     * One completed brushing. {@code find} is vanilla's find itself, about to drop (empty when the table gave nothing):
     * it may be marked in place (an excavated sniffer egg), never swapped. {@code table} is the loot table it came from.
     */
    public record Find(ServerLevel level, BlockPos pos, @Nullable Player player, @Nullable ResourceLocation table, ItemStack find,
                       @Nullable Direction hit) {
        @Nullable
        public Site site() {
            return Site.of(table);
        }

        /** Drops an extra item beside the find, where vanilla drops it (off the brushed face), standing still. */
        public void drop(ItemStack extra) {
            if (extra.isEmpty()) return;
            double w = EntityType.ITEM.getWidth(), free = 1.0 - w, half = w / 2.0;
            BlockPos at = pos.relative(Objects.requireNonNullElse(hit, Direction.UP), 1);
            ItemEntity item = new ItemEntity(level, at.getX() + 0.5 * free + half, at.getY() + 0.5 + EntityType.ITEM.getHeight() / 2.0F,
                    at.getZ() + 0.5 * free + half, extra);
            item.setDeltaMovement(Vec3.ZERO);
            level.addFreshEntity(item);
        }
    }

    /** Tests: each sees every completed brushing first (none in play). */
    public static final java.util.List<java.util.function.Consumer<Find>> WATCHERS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** Called by the mixin as brushing completes, before vanilla drops the find. */
    public static void completed(Find f) {
        for (var w : WATCHERS) w.accept(f);
        // 2.11: an excavated sniffer egg is marked in place, before anything else drops
        Hatchery.brushed(f);
        // 2.8: one time in 15, a Fossilised Sample
        FossilRecord.brushed(f);
        // 2.9: in trail ruins, one time in 20, a Personnel Record (Fragment)
        PreviousTenants.brushed(f);
    }
}
