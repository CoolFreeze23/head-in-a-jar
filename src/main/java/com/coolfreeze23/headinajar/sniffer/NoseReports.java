package com.coolfreeze23.headinajar.sniffer;

import com.coolfreeze23.headinajar.clarity.Memos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.UUID;

/**
 * Share Nose for Trouble reports across the Turret Pedestal, Security and seconded heads.
 */
public final class NoseReports {
    private NoseReports() {
    }

    /** The advancement's event: a sniffer raised the alarm on a hostile out of its sight. */
    public static final String NOSE_FOR_TROUBLE = "nose_for_trouble";
    /** What tests can read: each unseen find reported, newest last ("employer|species"). */
    private static final java.util.List<String> FOUND = new java.util.ArrayList<>();

    /**
     * Record only hostiles found through a wall or while invisible. An online employer
     * receives the advancement and a one-time memo.
     */
    public static void reported(ServerLevel level, UUID employer, Mob target, boolean unseen) {
        if (!unseen || employer == null || target == null || level.getServer() == null) return;
        FOUND.add(employer + "|" + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()));
        if (FOUND.size() > 64) FOUND.remove(0);
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(employer);
        if (p == null) return;
        Memos.send(p, Memos.Memo.NOSE_FOR_TROUBLE);
        com.coolfreeze23.headinajar.Advance.grant(p, NOSE_FOR_TROUBLE);
    }

    /** Tests: the unseen finds reported, newest last. */
    public static java.util.List<String> found() {
        return FOUND;
    }
}
