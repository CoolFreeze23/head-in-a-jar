package com.coolfreeze23.headinajar.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

/** Entry points for optional integrations. Each checks the mod is loaded before touching a class that needs it. */
public final class Compat {
    private Compat() {
    }

    private static boolean loaded(String modId) {
        ModList mods = ModList.get();
        return mods != null && mods.isLoaded(modId);
    }

    public static boolean curios() {
        return loaded("curios");
    }

    /** Whether the player wears this item in a Curios slot (false without Curios). */
    public static boolean wearsCurio(Player player, Item item) {
        return curios() && CuriosCompat.wears(player, item);
    }

    /** Client setup: hooks into Entity Model Features' player animations when it is installed. */
    public static void clientSetup() {
        try {
            if (loaded("entity_model_features")) EmfCompat.register();
        } catch (LinkageError e) {
            com.coolfreeze23.headinajar.HeadInAJar.LOGGER.warn("Entity Model Features hook not loaded: {}", e.toString());
        }
    }
}
