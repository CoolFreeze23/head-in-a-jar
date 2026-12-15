package com.coolfreeze23.headinajar.mixin;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.multiplayer.ClientAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** Read the local player's synced progress only on a Gantry slot hover. */
@Mixin(ClientAdvancements.class)
public interface CareerProgressAccess {
    @Accessor("progress")
    Map<AdvancementHolder, AdvancementProgress> headinajar$progress();
}
