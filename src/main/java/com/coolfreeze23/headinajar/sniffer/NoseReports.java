package com.coolfreeze23.headinajar.sniffer;

import com.coolfreeze23.headinajar.clarity.Memos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.UUID;

/**
 * What the company hears when a sniffer's nose finds trouble, from any post (the Turret Pedestal, Security, a seconded
 * head): the first-find memo and the advancement for a hostile it could not see.
 */
public final class NoseReports {
    private NoseReports() {
    }

    /** The advancement's event: a sniffer raised the alarm on a hostile out of its sight. */
    public static final String NOSE_FOR_TROUBLE = "nose_for_trouble";
    /** What tests can read: each unseen find reported, newest last ("employer|species"). */
    private static final java.util.List<String> FOUND = new java.util.ArrayList<>();

    /**
     * A sniffer working for {@code employer} has smelt {@code target}; {@code unseen} when it had no line of sight to
     * it (behind a wall, or invisible). For an unseen find its employer, when online, has the memo (once ever) and the
     * advancement Nose for Trouble; a find it could see is any Lookout's, and says nothing new.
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
