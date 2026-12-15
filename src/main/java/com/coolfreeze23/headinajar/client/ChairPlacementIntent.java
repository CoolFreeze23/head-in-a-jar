package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.machine.MachineTopBlock;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/** Predict common right-click conflicts without invoking any block's use handlers during rendering. */
public final class ChairPlacementIntent {
    private ChairPlacementIntent() {}

    @Nullable
    public static InteractionHand hand(Player player, BlockHitResult hit) {
        var item = ModRegistry.SEPARATION_CHAIR_ITEM.get();
        var main = player.getMainHandItem();
        var hand = main.is(item) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (!player.getItemInHand(hand).is(item)) return null;
        if (hand == InteractionHand.OFF_HAND && (main.getItem() instanceof BlockItem || JarFitting.tryOn(player, hit) != null)) {
            return null;
        }
        // Ordinary use opens a container, operates a switch or checks a machine. Sneak-use can place against it.
        if (!player.isSecondaryUseActive()) {
            var level = player.level();
            var pos = MachineTopBlock.machineAt(level, hit.getBlockPos());
            var target = level.getBlockState(pos);
            if (takesClick(player, target) || target.is(ModRegistry.GALVANIC_PILE.get()) || target.is(ModRegistry.SEPARATION_CHAIR.get())
                    || level.getBlockEntity(pos) instanceof Container || target.getMenuProvider(level, pos) != null) return null;
        }
        return hand;
    }

    private static boolean takesClick(Player player, BlockState state) {
        if (state.getBlock() instanceof DoorBlock door) return door.type().canOpenByHand();
        // Vanilla trapdoors except iron open by hand. Other mods can give theirs different rules.
        if (state.is(BlockTags.TRAPDOORS))
            return !state.is(Blocks.IRON_TRAPDOOR) && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("minecraft");
        if (state.is(BlockTags.FENCE_GATES) || state.is(BlockTags.BUTTONS) || state.is(BlockTags.BEDS)
                || state.is(Blocks.LEVER) || state.is(Blocks.NOTE_BLOCK)) return true;
        return player.mayBuild() && (state.is(Blocks.COMPARATOR) || state.is(Blocks.REPEATER) || state.is(Blocks.DAYLIGHT_DETECTOR));
    }
}
