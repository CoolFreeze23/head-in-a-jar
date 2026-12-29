package com.coolfreeze23.headinajar.feedback;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Per-player cooldowns and recent messages for one channel (warnings or refusals). */
final class FeedbackHistory {
    private static final int LIMIT = 32;
    private final Map<UUID, Map<String, Integer>> lastTicks = new HashMap<>();
    private final Map<UUID, Deque<String>> delivered = new HashMap<>();

    boolean record(UUID player, String reason, int now, int cooldown) {
        if (!allow(player, reason, now, cooldown)) return false;
        Deque<String> seen = delivered.computeIfAbsent(player, id -> new ArrayDeque<>());
        seen.addLast(reason);
        if (seen.size() > LIMIT) seen.removeFirst();
        return true;
    }

    /** The Nudge sound has its own cooldown and adds no message to the history. */
    boolean allow(UUID player, String key, int now, int cooldown) {
        Map<String, Integer> ticks = lastTicks.computeIfAbsent(player, id -> new HashMap<>());
        Integer previous = ticks.get(key);
        if (previous != null && now >= previous && now - previous < cooldown) return false;
        ticks.put(key, now);
        return true;
    }

    List<String> messages(UUID player) {
        Deque<String> seen = delivered.get(player);
        return seen == null ? List.of() : new ArrayList<>(seen);
    }

    String latest(UUID player) {
        Deque<String> seen = delivered.get(player);
        return seen == null ? null : seen.peekLast();
    }

    void forget(UUID player) {
        lastTicks.remove(player);
        delivered.remove(player);
    }
}
