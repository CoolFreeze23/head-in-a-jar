package com.coolfreeze23.headinajar.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 0.8.3, the Jar Barge: a jar in a boat on a happy ghast's lead is cargo, not the boat's driver. The game neither pulls
 * nor lifts a leashed boat that a player drives (the player's own client moves it), so while the jar is aboard and the
 * ghast holds the lead, nobody drives the boat: the lead lifts it, and the jar is carried. Decided the same way on both
 * sides from synced state (the lead, the jar's form).
 */
@Mixin(Boat.class)
public abstract class BargeMixin {
    @Inject(method = "getControllingPassenger", at = @At("HEAD"), cancellable = true)
    private void headinajar$cargo(CallbackInfoReturnable<LivingEntity> cir) {
        if (com.coolfreeze23.headinajar.airship.Flight.cargo((Boat) (Object) this)) cir.setReturnValue(null);
    }
}
