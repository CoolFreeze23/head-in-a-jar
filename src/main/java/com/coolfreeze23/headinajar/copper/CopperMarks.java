package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 0.8.4: what clients are told about company copper furniture they cannot otherwise know, the optional payload
 * {@code headinajar:copper_marks}: which statues are retired staff (and are owed a pension), and which statue is a
 * site's Mascot (and its week). A new payload, registered optional: a game on either side without it still connects,
 * and the server sends it only where the channel is open, so an older game draws plain statues. Sent as the pictures
 * are ({@code PictoNet}): a whole chunk's marks when a player is sent the chunk, and each change to the players who have
 * its chunk. The server side decides what is marked; the client keeps what it was told here, for the looks to read.
 */
public final class CopperMarks {
    /** Mark kinds. {@link #NONE} takes a mark off. */
    public static final int NONE = 0, RETIREE = 1, MASCOT = 2;
    /** {@link #RETIREE} bits: the grade in the low 2 bits (0 Associate .. 3 Team Lead), and owed (its pension unpaid). */
    public static final int GRADE_MASK = 3, OWED = 4;

    private CopperMarks() {
    }

    /**
     * One mark. {@code pos}: the statue. {@code colour}: the employer's colour (RGB), as the lanyard is drawn.
     * {@code bits}: the kind's bits ({@link #GRADE_MASK}, {@link #OWED} for a retiree; the week for a Mascot, a statue
     * pose index from {@link Copper#POSES}). {@code link}: the Mascot's Time Clock (else the statue itself).
     * {@code text}: the retiree's name (else empty).
     */
    public record Mark(BlockPos pos, int kind, int colour, int bits, BlockPos link, String text) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Mark> STREAM = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Mark::pos, ByteBufCodecs.VAR_INT, Mark::kind, ByteBufCodecs.INT, Mark::colour,
                ByteBufCodecs.VAR_INT, Mark::bits, BlockPos.STREAM_CODEC, Mark::link, ByteBufCodecs.stringUtf8(64), Mark::text,
                Mark::new);

        public static Mark none(BlockPos pos) {
            return new Mark(pos.immutable(), NONE, 0, 0, pos.immutable(), "");
        }
    }

    /**
     * Marks. {@code chunk}: a whole chunk's (packed {@link ChunkPos}), whose old marks the client drops first;
     * {@link #CHANGES} for changes only.
     */
    public record Shown(long chunk, List<Mark> marks) implements CustomPacketPayload {
        public static final Type<Shown> TYPE = new Type<>(HeadInAJar.id("copper_marks"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Shown> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, Shown::chunk, Mark.STREAM.apply(ByteBufCodecs.list(1024)), Shown::marks, Shown::new);
        public static final long CHANGES = Long.MIN_VALUE;

        @Override
        public Type<Shown> type() {
            return TYPE;
        }
    }

    /** Registers the payload on an optional registrar. */
    public static void register(PayloadRegistrar registrar) {
        registrar.playToClient(Shown.TYPE, Shown.CODEC, (msg, ctx) -> shown(msg));
    }

    /** Whether this player's game has the channel. */
    public static boolean hears(ServerPlayer player) {
        return player.connection != null && player.connection.hasChannel(Shown.TYPE);
    }

    /** A chunk's marks to one player (nothing when there are none). */
    public static void sendChunk(ServerPlayer player, ChunkPos chunk, List<Mark> marks) {
        if (marks.isEmpty() || !hears(player)) return;
        PacketDistributor.sendToPlayer(player, new Shown(chunk.toLong(), marks));
    }

    /** A mark set or changed (or taken off: {@link Mark#none}), told to every game that has its chunk. */
    public static void changed(ServerLevel level, Mark mark) {
        Shown msg = new Shown(Shown.CHANGES, List.of(mark));
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(new ChunkPos(mark.pos()), false)) {
            if (hears(player)) PacketDistributor.sendToPlayer(player, msg);
        }
    }

    // ---- the client's copy (the client thread only) ----

    private static final Map<BlockPos, Mark> SHOWN = new ConcurrentHashMap<>();

    static void shown(Shown msg) {
        if (msg.chunk() != Shown.CHANGES) forgetChunk(msg.chunk());
        for (Mark m : msg.marks()) {
            if (m.kind() == NONE) SHOWN.remove(m.pos());
            else SHOWN.put(m.pos(), m);
        }
    }

    /** The mark the client was told for this block, or null. */
    @Nullable
    public static Mark at(BlockPos pos) {
        return SHOWN.get(pos);
    }

    /** Every mark the client knows (for the looks' world pass). */
    public static Collection<Mark> all() {
        return Collections.unmodifiableCollection(SHOWN.values());
    }

    /** Forgets a chunk's marks (when the client forgets the chunk). */
    public static void forgetChunk(long chunk) {
        SHOWN.keySet().removeIf(p -> ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4) == chunk);
    }

    /** Forgets everything (on leaving a world or a level). */
    public static void forgetAll() {
        SHOWN.clear();
    }

    // ---- 0.8.4, retirement and the Mascot (rt): one mark a statue, so a retiree that is also its site's Mascot ----

    /**
     * {@link #RETIREE} bits beside the grade and {@link #OWED}: the statue is also its site's Mascot; its week is then in
     * {@code (bits >> WEEK_SHIFT) & 3} and {@code link} is the Time Clock (a {@link #MASCOT} mark's week is its whole
     * {@code bits}). The grade in {@link #GRADE_MASK} is {@code staff.Grades}' (0 Intern, 1 Associate, 2 Senior
     * Associate, 3 Team Lead).
     */
    public static final int AS_MASCOT = 8, WEEK_SHIFT = 4;

    /** The week a mark's statue set for its clock today ({@link Copper#POSES} index), or -1 when it is not a Mascot. */
    public static int weekOf(Mark m) {
        if (m.kind() == MASCOT) return m.bits() & 3;
        if (m.kind() == RETIREE && (m.bits() & AS_MASCOT) != 0) return (m.bits() >> WEEK_SHIFT) & 3;
        return -1;
    }

    /**
     * A retiree's name as its reader may see it: the name its employer gave it, a given name from the reader's own
     * language's pool ({@code text} "#" and the pool's index; a given name that itself starts with "#" is sent with one
     * more), or null when the server did not send it (the reader is not its employer or trusted by them).
     */
    @Nullable
    public static net.minecraft.network.chat.Component nameOf(Mark m) {
        String t = m.text();
        if (t.isEmpty()) return null;
        if (t.startsWith("##")) return net.minecraft.network.chat.Component.literal(t.substring(1));
        if (t.startsWith("#")) {
            try {
                return net.minecraft.network.chat.Component.translatable("staff.headinajar.name." + Integer.parseInt(t.substring(1)));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return net.minecraft.network.chat.Component.literal(t);
    }
}
