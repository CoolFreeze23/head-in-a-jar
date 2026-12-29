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

/**
 * Archaeology fixtures use vanilla loot tables and a fixed seed. Brush strokes are ten game ticks apart.
 */
final class Digs {
    private Digs() {
    }

    /**
     * Place suspicious sand or gravel at a relative position and assign the vanilla archaeology loot table.
     */
    static BrushableBlockEntity site(GameTestHelper h, BlockPos at, Block block, String table) {
        h.setBlock(at, block);
        BrushableBlockEntity be = (BrushableBlockEntity) h.getBlockEntity(at);
        var id = ResourceLocation.withDefaultNamespace("archaeology/" + table);
        be.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, id), 12345L);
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
     * Brush from above until the block clears or ten strokes have run. All calls happen in one test tick.
     * Their timestamps advance by ten ticks per stroke to satisfy the vanilla brush cooldown.
     */
    static boolean brushOut(GameTestHelper h, BlockPos at, Player player) {
        if (!(h.getBlockEntity(at) instanceof BrushableBlockEntity be)) return false;
        long firstStroke = h.getLevel().getGameTime();
        for (int i = 0; i < 10; i++) {
            if (be.brush(firstStroke + 10L * i, player, Direction.UP)) return true;
        }
        return false;
    }

    /** A find is intact if the block still holds the item or its unrolled loot table. */
    static boolean intact(GameTestHelper h, BlockPos at) {
        if (!(h.getBlockEntity(at) instanceof BrushableBlockEntity be)) return false;
        if (!be.getItem().isEmpty()) return true;
        return be.saveWithoutMetadata(h.getLevel().registryAccess()).contains("LootTable");
    }

    /** Return the current find, or an empty stack if the table has yet to roll. */
    static ItemStack held(GameTestHelper h, BlockPos at) {
        return h.getBlockEntity(at) instanceof BrushableBlockEntity be ? be.getItem() : ItemStack.EMPTY;
    }
}
