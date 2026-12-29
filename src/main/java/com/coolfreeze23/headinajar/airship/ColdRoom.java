package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A fed snow golem head stocks an adjacent container at dawn. It makes an extra snowball for its next wage and
 * another where it is cold enough to snow. Melting biomes stop production. Overflow drops in front of the plinth.
 */
public final class ColdRoom {
    private ColdRoom() {
    }

    /** Snowballs a head makes at dawn in this biome at this spot: 0 where a snow golem melts, 2 where it snows, else 1. */
    public static int snowballs(Holder<Biome> biome, BlockPos pos) {
        if (biome.is(BiomeTags.SNOW_GOLEM_MELTS)) return 0;
        return biome.value().coldEnoughToSnow(pos) ? 2 : 1;
    }

    /** The head's dawn (fed, desk jobs on: {@code DeskJobs.dawn}). */
    public static void dawn(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head) {
        int n = snowballs(level.getBiome(pos), pos);
        if (n <= 0) {
            level.sendParticles(ParticleTypes.FALLING_WATER, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0);
            DeskJobs.deskLine(head, null, "snow_golem.melting");
            return;
        }
        // Payroll takes the extra snowball from the same chest.
        ItemStack left = put(level, pos, new ItemStack(Items.SNOWBALL, n + 1));
        if (!left.isEmpty()) DeskJobs.give(level, head, left);
        level.playSound(null, pos, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
        level.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.01);
        DeskJobs.deskLine(head, null, n == 2 ? "snow_golem.two" : "snow_golem.snowball");
    }

    /** Puts a stack into the containers touching {@code pos} (six sides, in order); returns what did not fit. */
    static ItemStack put(ServerLevel level, BlockPos pos, ItemStack stack) {
        for (Direction d : Direction.values()) {
            BlockPos at = pos.relative(d);
            if (!level.isLoaded(at)) continue;
            BlockEntity be = level.getBlockEntity(at);
            if (be == null) continue;
            IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, at, d.getOpposite());
            if (h == null) continue;
            stack = ItemHandlerHelper.insertItemStacked(h, stack, false);
            if (stack.isEmpty()) return ItemStack.EMPTY;
        }
        return stack;
    }
}
