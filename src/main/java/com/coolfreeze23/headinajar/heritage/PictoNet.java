package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What clients are told about the pictures on containers (2.10): the optional payload {@code headinajar:pictograms}.
 * With every chunk a player is sent that has pictures in it, the chunk's pictures (the client forgets a chunk's pictures
 * when it forgets the chunk); and each picture glued or taken off, to the players who have its chunk. Optional: a game
 * on either side without it still connects, and the server sends it only where the channel is open, so an older game
 * simply draws no pictures.
 */
public final class PictoNet {
    private PictoNet() {
    }

    /** One picture: where, its face and its top (direction ids), and the sherd (empty: taken off). */
    public record Entry(BlockPos pos, int face, int up, String sherd) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Entry::pos, ByteBufCodecs.VAR_INT, Entry::face, ByteBufCodecs.VAR_INT, Entry::up,
                ByteBufCodecs.stringUtf8(256), Entry::sherd, Entry::new);

        public Direction faceDir() {
            return Direction.from3DDataValue(face);
        }

        public Direction upDir() {
            return Direction.from3DDataValue(up);
        }

        @Nullable
        public ResourceLocation sherdId() {
            return sherd.isEmpty() ? null : ResourceLocation.tryParse(sherd);
        }
    }

    /**
     * Pictures. {@code chunk}: a whole chunk's (packed {@link ChunkPos}), whose old pictures the client drops first;
     * {@link Long#MIN_VALUE} for changes only.
     */
    public record Shown(long chunk, List<Entry> entries) implements CustomPacketPayload {
        public static final Type<Shown> TYPE = new Type<>(HeadInAJar.id("pictograms"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Shown> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, Shown::chunk, Entry.STREAM.apply(ByteBufCodecs.list(4096)), Shown::entries, Shown::new);
        public static final long CHANGES = Long.MIN_VALUE;

        @Override
        public Type<Shown> type() {
            return TYPE;
        }
    }

    /** Registers the payload on an optional registrar ({@code registrar.optional()} in {@code Network}). */
    public static void register(PayloadRegistrar registrar) {
        registrar.playToClient(Shown.TYPE, Shown.CODEC, (msg, ctx) -> com.coolfreeze23.headinajar.client.PictogramClient.shown(msg));
    }

    /** Whether this player's game has the channel. */
    public static boolean hears(ServerPlayer player) {
        return player.connection != null && player.connection.hasChannel(Shown.TYPE);
    }

    static Entry entry(BlockPos pos, @Nullable Pictograms.Picture p) {
        if (p == null) return new Entry(pos.immutable(), 1, 1, "");
        return new Entry(pos.immutable(), p.face().get3DDataValue(), p.up().get3DDataValue(), p.sherd().toString());
    }

    /** A chunk's pictures to one player (nothing when the chunk has none). */
    static void sendChunk(ServerPlayer player, ServerLevel level, ChunkPos chunk) {
        if (!hears(player)) return;
        Map<BlockPos, Pictograms.Picture> in = Pictograms.inChunk(level, chunk);
        if (in.isEmpty()) return;
        List<Entry> entries = new ArrayList<>();
        in.forEach((pos, p) -> entries.add(entry(pos, p)));
        PacketDistributor.sendToPlayer(player, new Shown(chunk.toLong(), entries));
    }

    /** A picture glued on ({@code p}) or taken off (null): told to every game that has the chunk. */
    static void changed(ServerLevel level, BlockPos pos, @Nullable Pictograms.Picture p) {
        Shown msg = new Shown(Shown.CHANGES, List.of(entry(pos, p)));
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false)) {
            if (hears(player)) PacketDistributor.sendToPlayer(player, msg);
        }
    }
}
