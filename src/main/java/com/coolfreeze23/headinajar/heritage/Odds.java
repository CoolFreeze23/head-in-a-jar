package com.coolfreeze23.headinajar.heritage;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The archive's chances (one in 15 brushings a fossil, one in 20 a fragment in trail ruins, one in 10 a sniffer's dig
 * there): each a plain one-in-N roll of the level's random, which tests may settle for one spot and one kind of find
 * without touching any other test's brushings.
 */
public final class Odds {
    /** Tests: a roll settled in advance, by kind and absolute position (none in play). */
    private static final Map<String, Boolean> FORCED = new ConcurrentHashMap<>();

    private Odds() {
    }

    /** One in {@code odds}: the rule itself. */
    public static boolean hits(RandomSource random, int odds) {
        return random.nextInt(odds) == 0;
    }

    /** The roll for one find of {@code kind} at {@code pos}: settled by a test, or one in {@code odds}. */
    public static boolean roll(RandomSource random, String kind, BlockPos pos, int odds) {
        Boolean forced = FORCED.get(key(kind, pos));
        return forced != null ? forced : hits(random, odds);
    }

    /** Tests: settles the roll of {@code kind} at {@code pos} (absolute) until {@link #clear}. */
    public static void force(String kind, BlockPos pos, boolean hit) {
        FORCED.put(key(kind, pos), hit);
    }

    public static void clear(String kind, BlockPos pos) {
        FORCED.remove(key(kind, pos));
    }

    private static String key(String kind, BlockPos pos) {
        return kind + "@" + pos.asLong();
    }
}
