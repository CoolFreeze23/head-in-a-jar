package com.coolfreeze23.headinajar.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Checks for overlapping key mappings so a press with no applicable jar action remains available to
 * other bindings.
 */
public final class KeyShare {
    private KeyShare() {
    }

    public static boolean withAnother(KeyMapping mine) {
        for (KeyMapping other : Minecraft.getInstance().options.keyMappings) {
            if (other != mine && !other.isUnbound() && other.same(mine)) return true;
        }
        return false;
    }
}
