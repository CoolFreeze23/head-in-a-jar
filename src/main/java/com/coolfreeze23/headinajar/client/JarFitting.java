package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.item.LifeSupportJarItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;

/** A fitting keeps neither the player nor their world alive. No entity, attachment or stack is created for it. */
public record JarFitting(int wearer, ResourceKey<Level> dimension, BlockPos table, InteractionHand hand,
                         LifeSupportJarItem jar, int start, float yaw) {
    public static final int TICKS = 120;

    /** The main hand gets first refusal. A jar in the other hand only answers if the main hand is empty. */
    @Nullable
    public static JarFitting tryOn(Player player, HitResult target) {
        if (!player.isSecondaryUseActive() || !(target instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return null;
        InteractionHand hand = player.getMainHandItem().isEmpty() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        if (!(player.getItemInHand(hand).getItem() instanceof LifeSupportJarItem jar) || !available(player, hit.getBlockPos())) return null;
        return new JarFitting(player.getId(), player.level().dimension(), hit.getBlockPos().immutable(), hand, jar,
                player.tickCount, player.getYRot() + 180);
    }

    /** Release sneak and walk around the table to see how the head turns in this size of glass. */
    public boolean visibleTo(Player player) {
        int age = player.tickCount - start;
        return age >= 0 && age < TICKS && player.getId() == wearer && player.level().dimension() == dimension
                && player.getItemInHand(hand).is(jar) && available(player, table);
    }

    private static boolean available(Player player, BlockPos table) {
        Level level = player.level();
        return player.isAlive() && !player.isSpectator() && !player.isPassenger()
                && (!player.hasData(ModRegistry.JAR_STATE) || player.getData(ModRegistry.JAR_STATE).form() == Form.BODY)
                && table.distToCenterSqr(player.position()) <= 8 * 8 && level.getWorldBorder().isWithinBounds(table)
                && level.isLoaded(table) && level.getBlockState(table).is(Blocks.CRAFTING_TABLE) && level.isEmptyBlock(table.above());
    }
}
