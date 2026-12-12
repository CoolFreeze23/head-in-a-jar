package com.coolfreeze23.headinajar.network;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Optional observer effects for the two shoulder sockets. Forearm IDs still travel in BEAMS. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public record ShoulderBeams(int frame, int left, int right) implements CustomPacketPayload {
    public static final Type<ShoulderBeams> TYPE = new Type<>(HeadInAJar.id("shoulder_beams"));
    private static final StreamCodec<RegistryFriendlyByteBuf, ShoulderBeams> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ShoulderBeams::frame,
            ByteBufCodecs.VAR_INT, ShoulderBeams::left,
            ByteBufCodecs.VAR_INT, ShoulderBeams::right,
            ShoulderBeams::new);

    @Override
    public Type<ShoulderBeams> type() {
        return TYPE;
    }

    public static void register(PayloadRegistrar registrar) {
        registrar.playToClient(TYPE, CODEC, (msg, ctx) -> {
            if (ctx.player().level().getEntity(msg.frame()) instanceof MechaEntity m) {
                m.setBeamHeld(2, msg.left());
                m.setBeamHeld(3, msg.right());
            }
        });
    }

    private static ShoulderBeams of(MechaEntity m) {
        return new ShoulderBeams(m.getId(), m.beamHeld(2), m.beamHeld(3));
    }

    private void send(ServerPlayer viewer) {
        if (viewer.connection != null && viewer.connection.hasChannel(TYPE)) PacketDistributor.sendToPlayer(viewer, this);
    }

    public static void changed(ServerLevel level, MechaEntity m) {
        ShoulderBeams state = of(m);
        for (ServerPlayer viewer : level.getChunkSource().chunkMap.getPlayersWatching(m)) state.send(viewer);
    }

    @SubscribeEvent
    public static void tracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof MechaEntity m && event.getEntity() instanceof ServerPlayer viewer
                && (m.beamHeld(2) >= 0 || m.beamHeld(3) >= 0)) of(m).send(viewer);
    }
}
