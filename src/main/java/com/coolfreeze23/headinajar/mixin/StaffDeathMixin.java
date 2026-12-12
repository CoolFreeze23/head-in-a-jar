package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.staff.work.WorkRules;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Both vanilla death implementations consult the same veto. Even a LOWEST listener can cancel. */
@Mixin({LivingEntity.class, ServerPlayer.class})
abstract class StaffDeathMixin {
    @WrapOperation(method = "die", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/CommonHooks;onLivingDeath(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)Z"))
    private boolean headinajar$confirmedDeath(LivingEntity dead, DamageSource source, Operation<Boolean> original) {
        boolean vetoed = original.call(dead, source);
        if (!vetoed && !dead.isRemoved() && !dead.level().isClientSide) WorkRules.confirmedDeath(dead, source);
        return vetoed;
    }

    @Inject(method = "die", at = @At("TAIL"))
    private void headinajar$finishDeath(DamageSource source, CallbackInfo ci) {
        WorkRules.finishDeath((LivingEntity) (Object) this);
    }
}
