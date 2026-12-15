package com.coolfreeze23.headinajar.mixin;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** A tab may have been switched since the last render. Ask the screen at click time. */
@Mixin(AdvancementsScreen.class)
public interface OrientationScreenAccess {
    @Accessor("selectedTab")
    AdvancementTab headinajar$selectedTab();

    @Accessor("tabs")
    Map<AdvancementHolder, AdvancementTab> headinajar$tabs();
}
