package com.coolfreeze23.headinajar.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * 0.8.2: archaeology for tests. A suspicious block filled from a vanilla archaeology table (as worldgen fills it), or
 * holding a given find, and a brushing done the way a player's brush does it (ten strokes, ten ticks apart).
 */
final class Digs {
    private Digs() {
    }

    /** Suspicious sand or gravel at {@code at} (relative), filled from {@code minecraft:archaeology/<table>}. */
    static BrushableBlockEntity site(GameTestHelper h, BlockPos at, Block block, String table) {
        h.setBlock(at, block);
        BrushableBlockEntity be = (BrushableBlockEntity) h.getBlockEntity(at);
        be.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("archaeology/" + table)), 12345L);
        be.setChanged();
        return be;
    }

    static BrushableBlockEntity sand(GameTestHelper h, BlockPos at, String table) {
        return site(h, at, Blocks.SUSPICIOUS_SAND, table);
    }

    static BrushableBlockEntity gravel(GameTestHelper h, BlockPos at, String table) {
        return site(h, at, Blocks.SUSPICIOUS_GRAVEL, table);
    }

    /**
     * Brushes the block at {@code at} (relative) to the end, from above, by {@code player}: returns whether it completed
     * (the block turned to plain sand or gravel). Done at once, with brush times ten ticks apart, as vanilla counts them.
     */
    static boolean brushOut(GameTestHelper h, BlockPos at, Player player) {
        if (!(h.getBlockEntity(at) instanceof BrushableBlockEntity be)) return false;
        long t = h.getLevel().getGameTime();
        for (int i = 0; i < 10; i++) {
            if (be.brush(t + 10L * i, player, Direction.UP)) return true;
        }
        return false;
    }

    /** Whether a suspicious block still stands at {@code at} with its find in it (a table not yet rolled, or an item). */
    static boolean intact(GameTestHelper h, BlockPos at) {
        if (!(h.getBlockEntity(at) instanceof BrushableBlockEntity be)) return false;
        if (!be.getItem().isEmpty()) return true;
        return be.saveWithoutMetadata(h.getLevel().registryAccess()).contains("LootTable");
    }

    /** The find a block holds now (empty while its table is not rolled). */
    static ItemStack held(GameTestHelper h, BlockPos at) {
        return h.getBlockEntity(at) instanceof BrushableBlockEntity be ? be.getItem() : ItemStack.EMPTY;
    }
}
