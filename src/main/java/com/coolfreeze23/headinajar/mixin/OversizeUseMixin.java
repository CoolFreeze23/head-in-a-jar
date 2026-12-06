package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.machine.OversizeReach;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 0.8.4: a Use on the Cerebral Array's jury box or the Employee Mount's cubicle reaches the server. Vanilla takes a
 * click only within one block of the clicked block's centre and judges reach to that block's cell; for the mod's
 * blocks whose outline stands out further, a click on the outline is taken and reach is judged to the outline
 * ({@link OversizeReach}). Every other block is checked exactly as vanilla checks it.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class OversizeUseMixin {
    @Shadow
    public ServerPlayer player;

    @WrapOperation(method = "handleUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithBlock(Lnet/minecraft/core/BlockPos;D)Z"))
    private boolean headinajar$reachTheOutline(ServerPlayer who, BlockPos pos, double buffer, Operation<Boolean> original) {
        return original.call(who, pos, buffer) || OversizeReach.reaches(who, pos, buffer);
    }

    @WrapOperation(method = "handleUseItemOn",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;atCenterOf(Lnet/minecraft/core/Vec3i;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 headinajar$clickOnTheOutline(Vec3i cell, Operation<Vec3> original, @Local(argsOnly = true) ServerboundUseItemOnPacket packet) {
        Vec3 at = packet.getHitResult().getLocation();
        // measured from where it landed: the click is taken when it is on the outline (vanilla's sum then comes to 0)
        if (OversizeReach.onOutline(player.level(), packet.getHitResult().getBlockPos(), at, player)) return at;
        return original.call(cell);
    }
}
