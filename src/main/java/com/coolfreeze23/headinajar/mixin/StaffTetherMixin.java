package com.coolfreeze23.headinajar.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 0.8.3, the Tethered Post: a worker tied to a fence knot inside its own site is not walked back to the knot by its
 * lead ({@code staff.work.Tether}); it keeps within reach of the knot by its own walks instead. Anyone else on a lead
 * is as vanilla leads it.
 */
@Mixin(PathfinderMob.class)
public abstract class StaffTetherMixin {
    @Inject(method = "closeRangeLeashBehaviour", at = @At("HEAD"), cancellable = true)
    private void headinajar$tethered(Entity holder, CallbackInfo ci) {
        if (com.coolfreeze23.headinajar.staff.work.Tether.knot((Mob) (Object) this) != null) ci.cancel();
    }
}
