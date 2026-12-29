package com.coolfreeze23.headinajar.host;

/**
 * The boarding handshake can arrive before the passenger update. Wait up to {@link #GRACE_TICKS} for the first
 * confirmed ride. After that, any dismount ends the handshake immediately.
 */
public final class HandshakeRule {
    /** How long the client waits to see itself riding the host before the handshake is dropped. */
    public static final int GRACE_TICKS = 40;

    private HandshakeRule() {
    }

    /**
     * @param ridingIt   the client sees itself riding the handshake's host now
     * @param seenRiding it has seen itself riding that host at least once since the handshake began
     * @param waited     ticks waited so far without ever riding it
     */
    public static boolean over(boolean ridingIt, boolean seenRiding, int waited) {
        if (ridingIt) return false;
        return seenRiding || waited >= GRACE_TICKS;
    }
}
