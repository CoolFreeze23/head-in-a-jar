package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.machine.OversizeReach;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 0.8.4: the crosshair finds the Cerebral Array's jury box and the Employee Mount's cubicle wherever they are drawn.
 * Vanilla's look stops at the first cell along the line of sight whose own block it hits, so the part of an outline that
 * stands over another cell (the jury box's front row over the floor) was looked through. After vanilla's look, the
 * mod's blocks whose outline stands out of their cell are looked at again and the nearer hit is kept
 * ({@link OversizeReach#nearer}); every other block is found exactly as vanilla finds it.
 */
@Mixin(Entity.class)
public abstract class OversizePickMixin {
    @WrapOperation(method = "pick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult headinajar$lookAtTheOutline(Level level, ClipContext context, Operation<BlockHitResult> original) {
        return OversizeReach.nearer(level, context, original.call(level, context));
    }
}
