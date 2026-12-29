package com.coolfreeze23.headinajar.network;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.host.Hosts;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** New peers report individual presses. The server measures time from the first mounted client tick. */
public record NeuralHandshake(int hostId, int challenge, int action) implements CustomPacketPayload {
    public static final int START = -3, READY = -2, SKIP = -1, DONE = 3;
    public static final int ROUND_TICKS = 30;
    static final int PENDING = -4;
    private static final int SESSION_TIMEOUT_TICKS = 240;
    private static final int EARLIEST_FINISH_TICK = 3 * ROUND_TICKS - 5;
    static final Type<NeuralHandshake> TYPE = new Type<>(HeadInAJar.id("handshake_press"));
    private static final StreamCodec<RegistryFriendlyByteBuf, NeuralHandshake> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, NeuralHandshake::hostId, ByteBufCodecs.VAR_INT, NeuralHandshake::challenge,
            ByteBufCodecs.VAR_INT, NeuralHandshake::action, NeuralHandshake::new);

    @Override
    public Type<NeuralHandshake> type() {
        return TYPE;
    }

    static void register(PayloadRegistrar registrar) {
        registrar.playBidirectional(TYPE, CODEC, (msg, ctx) -> {
            if (ctx.flow().isClientbound()) {
                if (msg.action == START && msg.challenge != 0)
                    com.coolfreeze23.headinajar.client.ClientHooks.startHandshake(msg.hostId, msg.challenge);
            } else if (ctx.player() instanceof ServerPlayer player) {
                receive(player, msg.hostId, msg.challenge, msg.action);
            }
        });
    }

    // Only touched on the server thread. No value retains its player or level.
    private static final Map<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();

    static final class Session {
        final UUID host;
        final int challenge;
        final long opened;
        long ready = Long.MIN_VALUE;
        int presses, hits;

        Session(UUID host, int challenge, long tick) {
            this.host = host;
            this.challenge = challenge;
            opened = tick;
        }

        int reward(int result) {
            // An old peer cannot prove individual hits. Never pay more than the opt-out bonus
            // for a self-reported total, even if the peer declined the optional channel.
            if (result == SKIP) return 5;
            return challenge == 0 ? Math.min(5, result * 3) : result * 3;
        }

        /** Only one input per round counts. A premature finish cannot award sync. */
        int input(long tick, int action) {
            if (tick < opened || tick - opened > SESSION_TIMEOUT_TICKS) return PENDING;
            if (challenge == 0) {
                // Protocol 6 clients only know how to send a total. Keep the original opt-out and
                // require the three rounds to have elapsed, with a small client/server tick allowance.
                if (action == SKIP || (action >= 0 && action <= 3 && tick - opened >= EARLIEST_FINISH_TICK)) return action;
                return PENDING;
            }
            if (ready == Long.MIN_VALUE) {
                if (action == SKIP) return SKIP;
                if (action == READY) ready = tick;
                return PENDING;
            }
            int elapsed = (int) (tick - ready);
            if (action == DONE && elapsed >= EARLIEST_FINISH_TICK) return hits;
            if (action < 0 || action >= 3 || (presses & (1 << action)) != 0) return PENDING;
            int phase = elapsed - action * ROUND_TICKS;
            if (phase < -3 || phase > ROUND_TICKS + 3) return PENDING;
            presses |= 1 << action;
            // The client ring crosses the target at tick 20, with a three-tick window.
            // Allow two more ticks for scheduling and jitter between the ready and press messages.
            if (Math.abs(phase - 20) <= 5) hits++;
            return PENDING;
        }
    }

    // A remote client runs the ring at 20 Hz even when the server falls behind. In a local
    // game both sides pause together, so time spent in the pause menu must not expire a round.
    static long clockTick(boolean local, int playerTick, long serverMillis) {
        return local ? playerTick : Math.floorDiv(serverMillis, 50L);
    }

    private static long now(ServerPlayer player) {
        return clockTick(player.connection.getConnection().isMemoryConnection(), player.tickCount, net.minecraft.Util.getMillis());
    }

    static void begin(ServerPlayer player, Entity host) {
        cancel(player);
        if (player.connection == null || player.getVehicle() != host) return;
        boolean modern = player.connection.hasChannel(TYPE);
        if (!modern && !player.connection.hasChannel(Network.Handshake.TYPE)) return;
        int nonce = modern ? 1 + player.getRandom().nextInt(Integer.MAX_VALUE - 1) : 0;
        SESSIONS.put(player, new Session(host.getUUID(), nonce, now(player)));
        if (modern) PacketDistributor.sendToPlayer(player, new NeuralHandshake(host.getId(), nonce, START));
        else PacketDistributor.sendToPlayer(player, new Network.Handshake(host.getId(), 0));
    }

    public static void cancel(ServerPlayer player) {
        SESSIONS.remove(player);
    }

    static void receive(ServerPlayer player, int hostId, int challenge, int action) {
        Session session = SESSIONS.get(player);
        if (session == null || session.challenge != challenge || player.connection == null) return;
        long tick = now(player);
        if (!player.isAlive() || !(player.getVehicle() instanceof Mob host) || !host.isAlive()
                || !session.host.equals(host.getUUID()) || host.level() != player.level()
                || !Hosts.isHost(host) || tick - session.opened > SESSION_TIMEOUT_TICKS) {
            cancel(player);
            return;
        }
        if (host.getId() != hostId) return;
        int result = session.input(tick, action);
        if (result == PENDING) return;
        cancel(player);
        var data = Hosts.data(host);
        if (data.handshaken) return;
        data.handshaken = true;
        data.sync = Math.min(100, data.sync + session.reward(result));
        if (result >= 0 && result < 3)
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONFUSION, 40 * (3 - result)));
        Network.syncHost(host);
    }
}
