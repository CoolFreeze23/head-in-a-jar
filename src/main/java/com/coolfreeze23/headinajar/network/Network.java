package com.coolfreeze23.headinajar.network;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.module.Telekinesis;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class Network {
    /** Server to clients: a player's form and jar. */
    public record FormSync(int entityId, JarState state) implements CustomPacketPayload {
        public static final Type<FormSync> TYPE = new Type<>(HeadInAJar.id("form_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, FormSync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, FormSync::entityId, JarState.SYNC_CODEC, FormSync::state, FormSync::new);

        @Override
        public Type<FormSync> type() {
            return TYPE;
        }
    }

    public enum Action {
        OPEN_MENU, ABILITY, THROW, LET_GO, SWAP, SECONDARY, EJECT, JET, DRIVE,
        /** The ability key, pressed where it is bound to the same key as sprint (handled as ABILITY). */
        ABILITY_SHARED
    }

    /** Client to server: a key the jarred player pressed. */
    public record JarAction(Action action) implements CustomPacketPayload {
        public static final Type<JarAction> TYPE = new Type<>(HeadInAJar.id("jar_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, JarAction> CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(i -> Action.values()[i], Action::ordinal), JarAction::action, JarAction::new);

        @Override
        public Type<JarAction> type() {
            return TYPE;
        }
    }

    /** Server to clients: a mob's host state. */
    public record HostSync(int entityId, boolean host, float freshness, float sync, boolean shell) implements CustomPacketPayload {
        public static final Type<HostSync> TYPE = new Type<>(HeadInAJar.id("host_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HostSync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, HostSync::entityId, ByteBufCodecs.BOOL, HostSync::host, ByteBufCodecs.FLOAT, HostSync::freshness,
                ByteBufCodecs.FLOAT, HostSync::sync, ByteBufCodecs.BOOL, HostSync::shell, HostSync::new);

        @Override
        public Type<HostSync> type() {
            return TYPE;
        }
    }

    /** Server to client: where the neck is on each host creature (from the data files). */
    public record HostNecks(java.util.Map<net.minecraft.resources.ResourceLocation, java.util.List<Float>> necks) implements CustomPacketPayload {
        public static final Type<HostNecks> TYPE = new Type<>(HeadInAJar.id("host_necks"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HostNecks> CODEC = StreamCodec.composite(
                ByteBufCodecs.map(java.util.HashMap::new, net.minecraft.resources.ResourceLocation.STREAM_CODEC, ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list())),
                HostNecks::necks, HostNecks::new);

        @Override
        public Type<HostNecks> type() {
            return TYPE;
        }
    }

    /** Server to client: start the Neural Handshake for this host. Client to server: how many rings hit. */
    public record Handshake(int entityId, int hits) implements CustomPacketPayload {
        public static final Type<Handshake> TYPE = new Type<>(HeadInAJar.id("handshake"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Handshake> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Handshake::entityId, ByteBufCodecs.VAR_INT, Handshake::hits, Handshake::new);

        @Override
        public Type<Handshake> type() {
            return TYPE;
        }
    }

    /** Client to server: which mecha arm buttons are held (bit 0 left, bit 1 right). */
    public record ArmInput(int held) implements CustomPacketPayload {
        public static final Type<ArmInput> TYPE = new Type<>(HeadInAJar.id("arm_input"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ArmInput> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ArmInput::held, ArmInput::new);

        @Override
        public Type<ArmInput> type() {
            return TYPE;
        }
    }

    /** Server to clients: the genes a body carries (so movement genes work where the body is steered). */
    public record GeneSync(int entityId, com.coolfreeze23.headinajar.genetics.GeneSet genes) implements CustomPacketPayload {
        public static final Type<GeneSync> TYPE = new Type<>(HeadInAJar.id("gene_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, GeneSync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, GeneSync::entityId, ByteBufCodecs.fromCodec(com.coolfreeze23.headinajar.genetics.GeneSet.CODEC), GeneSync::genes, GeneSync::new);

        @Override
        public Type<GeneSync> type() {
            return TYPE;
        }
    }

    /** Server to client: the player's gene library (gene id to readout %), for the lab screens. */
    public record ArchiveSync(java.util.Map<String, Float> library) implements CustomPacketPayload {
        public static final Type<ArchiveSync> TYPE = new Type<>(HeadInAJar.id("archive_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ArchiveSync> CODEC = StreamCodec.composite(
                ByteBufCodecs.map(java.util.HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.FLOAT), ArchiveSync::library, ArchiveSync::new);

        @Override
        public Type<ArchiveSync> type() {
            return TYPE;
        }
    }

    /** Client to server, from a jar in a Neural Socket: 0 set a face's level, 1 pulse a face, 2 unplug. */
    public record SocketInput(int action, int face, int level) implements CustomPacketPayload {
        public static final Type<SocketInput> TYPE = new Type<>(HeadInAJar.id("socket_input"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SocketInput> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SocketInput::action, ByteBufCodecs.VAR_INT, SocketInput::face, ByteBufCodecs.VAR_INT, SocketInput::level, SocketInput::new);

        @Override
        public Type<SocketInput> type() {
            return TYPE;
        }
    }

    /** Server to client: what the socket's occupant reads (outputs, inputs, then item count, tank fill and capacity). */
    public record SocketStatus(java.util.List<Integer> values) implements CustomPacketPayload {
        public static final Type<SocketStatus> TYPE = new Type<>(HeadInAJar.id("socket_status"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SocketStatus> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), SocketStatus::values, SocketStatus::new);

        @Override
        public Type<SocketStatus> type() {
            return TYPE;
        }
    }

    /** Server to client: a refusal's line, shown on the action bar or over the open screen. */
    public record Refused(net.minecraft.network.chat.Component line) implements CustomPacketPayload {
        public static final Type<Refused> TYPE = new Type<>(HeadInAJar.id("refused"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Refused> CODEC = StreamCodec.composite(
                net.minecraft.network.chat.ComponentSerialization.TRUSTED_STREAM_CODEC, Refused::line, Refused::new);

        @Override
        public Type<Refused> type() {
            return TYPE;
        }
    }

    /** Client to server: input the client cancelled itself, to be refused out loud (with the entity aimed at, or -1). */
    public record RefuseRequest(String reason, int target) implements CustomPacketPayload {
        public static final Type<RefuseRequest> TYPE = new Type<>(HeadInAJar.id("refuse_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, RefuseRequest> CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(64), RefuseRequest::reason, ByteBufCodecs.VAR_INT, RefuseRequest::target, RefuseRequest::new);

        @Override
        public Type<RefuseRequest> type() {
            return TYPE;
        }
    }

    /**
     * A Utility Shell's remembered blows ({@link com.coolfreeze23.headinajar.mecha.Wear}), for its dents: sent when they
     * change and when a player starts seeing the shell. Its channel is optional, so a game without it (0.5.1) still
     * connects and simply shows no shell dents; the server sends it only where the channel is open.
     */
    public record ShellDents(int entityId, long bearings) implements CustomPacketPayload {
        public static final Type<ShellDents> TYPE = new Type<>(HeadInAJar.id("shell_dents"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShellDents> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ShellDents::entityId, ByteBufCodecs.VAR_LONG, ShellDents::bearings, ShellDents::new);

        @Override
        public Type<ShellDents> type() {
            return TYPE;
        }
    }

    /**
     * 0.8.4: a player's head size (0 full, 1 downsized), which the jar sync's fixed layout cannot carry. Optional: a game
     * without it still connects and draws every head full size; the server sends it beside every jar sync, only where the
     * channel is open (a 0.8.3 server never sends one, and nothing there is downsized).
     */
    public record HeadSize(int entityId, byte size) implements CustomPacketPayload {
        public static final Type<HeadSize> TYPE = new Type<>(HeadInAJar.id("head_size"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HeadSize> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, HeadSize::entityId, ByteBufCodecs.BYTE, HeadSize::size, HeadSize::new);

        @Override
        public Type<HeadSize> type() {
            return TYPE;
        }

        static HeadSize of(Player player) {
            return new HeadSize(player.getId(), (byte) (player.getData(ModRegistry.JAR_STATE).reduced() ? 1 : 0));
        }
    }

    /** Sends a shell's remembered blows to a player whose game has the channel for them (a 0.5.1 game has not). */
    public static void shellDents(ServerPlayer player, com.coolfreeze23.headinajar.entity.ShellEntity shell) {
        if (player.connection != null && player.connection.hasChannel(ShellDents.TYPE)) {
            PacketDistributor.sendToPlayer(player, new ShellDents(shell.getId(), shell.hitBearings()));
        }
    }

    /**
     * The version of the mod's payloads. A client and a server with different versions are refused at the handshake with
     * NeoForge's reason ("The client wants the payload to be version: 4, but the server wants it to be version: 5!"),
     * before they can disagree about anything else. Raised whenever what is sent changes shape, including a mecha's synced
     * data (5: the remembered blows, which move the later fields' ids; 6: the Body Printer's Template slot and the Safety
     * Placard's wider notice property; 7: the chair syncs exact FE; 8: Jar menu syncs Courier quotes and time remaining).
     */
    public static final String VERSION = "8";

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(VERSION);
        registrar.playToClient(FormSync.TYPE, FormSync.CODEC, Network::onSync);
        registrar.playToServer(JarAction.TYPE, JarAction.CODEC, Network::onAction);
        registrar.playToClient(HostSync.TYPE, HostSync.CODEC, (msg, ctx) -> {
            if (ctx.player().level().getEntity(msg.entityId()) instanceof net.minecraft.world.entity.Mob mob) {
                var data = com.coolfreeze23.headinajar.host.Hosts.data(mob);
                data.host = msg.host();
                data.freshness = msg.freshness();
                data.sync = msg.sync();
                data.shell = msg.shell();
            }
        });
        registrar.playToClient(HostNecks.TYPE, HostNecks.CODEC, (msg, ctx) -> {
            java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.world.phys.Vec3> necks = new java.util.HashMap<>();
            msg.necks().forEach((id, v) -> necks.put(id, new net.minecraft.world.phys.Vec3(v.get(0), v.get(1), v.get(2))));
            com.coolfreeze23.headinajar.host.Hosts.setClientNecks(necks);
        });
        registrar.playToClient(GeneSync.TYPE, GeneSync.CODEC, (msg, ctx) -> {
            if (ctx.player().level().getEntity(msg.entityId()) instanceof net.minecraft.world.entity.LivingEntity e) {
                e.getData(ModRegistry.GENES).copyFrom(msg.genes());
            }
        });
        registrar.playToClient(ArchiveSync.TYPE, ArchiveSync.CODEC, (msg, ctx) -> {
            java.util.EnumMap<com.coolfreeze23.headinajar.genetics.Gene, Float> lib = new java.util.EnumMap<>(com.coolfreeze23.headinajar.genetics.Gene.class);
            msg.library().forEach((id, v) -> {
                try {
                    lib.put(com.coolfreeze23.headinajar.genetics.Gene.valueOf(id.toUpperCase(java.util.Locale.ROOT)), v);
                } catch (IllegalArgumentException ignored) {
                }
            });
            com.coolfreeze23.headinajar.genetics.GeneArchive.clientLibrary = lib;
        });
        registrar.playToServer(SocketInput.TYPE, SocketInput.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) com.coolfreeze23.headinajar.block.NeuralSocketBlockEntity.input(player, msg.action(), msg.face(), msg.level());
        });
        registrar.playToClient(SocketStatus.TYPE, SocketStatus.CODEC, (msg, ctx) -> com.coolfreeze23.headinajar.client.SocketClient.status = msg.values());
        ShoulderBeams.register(registrar.optional());
        NeuralHandshake.register(registrar.optional());
        registrar.playBidirectional(Handshake.TYPE, Handshake.CODEC, Network::onHandshake);
        registrar.playToServer(ArmInput.TYPE, ArmInput.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) arms(player, msg.held());
        });
        registrar.playToClient(Refused.TYPE, Refused.CODEC, (msg, ctx) -> com.coolfreeze23.headinajar.client.ClientRefusals.show(msg.line()));
        com.coolfreeze23.headinajar.host.HostFiles.register(registrar);
        com.coolfreeze23.headinajar.fx.Fx.register(registrar);
        registrar.playToServer(RefuseRequest.TYPE, RefuseRequest.CODEC, (msg, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player) com.coolfreeze23.headinajar.feedback.Refusals.fromClient(player, msg.reason(), msg.target());
        });
        // optional: a game on either side without it still connects (added in 0.5.2 under the same version)
        registrar.optional().playToClient(ShellDents.TYPE, ShellDents.CODEC, (msg, ctx) -> {
            if (ctx.player().level().getEntity(msg.entityId()) instanceof com.coolfreeze23.headinajar.entity.ShellEntity shell) {
                shell.setHitBearings(msg.bearings());
            }
        });
        // the file card and its rename, optional in the same way (added in 0.6.0 under the same version)
        com.coolfreeze23.headinajar.staff.StaffNet.register(registrar.optional());
        // the Staff Directory's sets (added in 0.6.2), optional too: the Sequencer's tab and the Bio-Scanner read them
        com.coolfreeze23.headinajar.genetics.Directory.register(registrar.optional());
        // the tricks' host state and the pilot's cues (added in 0.6.3), optional too: a game without them is not told
        com.coolfreeze23.headinajar.host.TrickNet.register(registrar.optional());
        // the workforce's lines, looks, names and the whistle's point (added in 0.7.0), optional too
        com.coolfreeze23.headinajar.staff.work.WorkerNet.register(registrar.optional());
        // what sits on a collared host's neck (added in 0.7.1), optional too: a game without it draws a plain host
        com.coolfreeze23.headinajar.staff.second.SecondeeSync.registerPayload(registrar.optional());
        // the pictures on containers (added in 0.8.2), optional too: a game without it draws none
        com.coolfreeze23.headinajar.heritage.PictoNet.register(registrar.optional());
        // the copper furniture's marks: retired staff and the Mascot (added in 0.8.4), optional too
        com.coolfreeze23.headinajar.copper.CopperMarks.register(registrar.optional());
        // a player's head size (added in 0.8.4), optional too: a game without it draws every head full size
        registrar.optional().playToClient(HeadSize.TYPE, HeadSize.CODEC, (msg, ctx) -> {
            if (ctx.player().level().getEntity(msg.entityId()) instanceof Player p) {
                boolean was = p.getData(ModRegistry.JAR_STATE).reduced();
                p.getData(ModRegistry.JAR_STATE).setReduced(msg.size() == 1);
                if (was != (msg.size() == 1)) p.refreshDimensions();
            }
        });
    }

    /** The mecha arm buttons a pilot holds (the ArmInput payload's handler). */
    public static void arms(ServerPlayer player, int held) {
        if (player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity mecha && mecha.getFirstPassenger() == player) {
            // four arm slots, a bit each (left, right, left shoulder, right shoulder): a shoulder weapon answers the
            // button of its side, with the arm below it
            // a Supervisor's Whistle in hand: the buttons are the Whistle's (it blows through a Speaker Grille, or the
            // jar is told it can't whistle), never the arms'
            int buttons = com.coolfreeze23.headinajar.item.WhistleItem.holding(player) ? 0 : held & 3;
            mecha.armsHeld = buttons | (mecha.frame().hasShoulders() ? buttons << 2 : 0);
        }
    }

    /** Shows a refusal's line to its player (over an open screen too, where the action bar is hidden). */
    public static void refused(ServerPlayer player, net.minecraft.network.chat.Component line) {
        if (player.connection != null && player.connection.hasChannel(Refused.TYPE)) PacketDistributor.sendToPlayer(player, new Refused(line));
        else player.displayClientMessage(line, true);
    }

    private static void onSync(FormSync msg, IPayloadContext ctx) {
        Player me = ctx.player();
        if (me.level().getEntity(msg.entityId()) instanceof Player target) {
            JarState state = target.getData(ModRegistry.JAR_STATE);
            boolean changedForm = state.form() != msg.state().form();
            // A Periscope Stalk can be fitted without changing form or pose.
            boolean changedCollar = state.form() == Form.LINKED && !ItemStack.matches(state.collar(), msg.state().collar());
            if (changedForm && target == me) com.coolfreeze23.headinajar.client.fx.SwapFx.formChanging(state.form(), msg.state().form());
            state.copyFrom(msg.state());
            state.takeDirty(true);
            if (changedForm || changedCollar) target.refreshDimensions();
        }
    }

    private static void onAction(JarAction msg, IPayloadContext ctx) {
        if (ctx.player() instanceof ServerPlayer player) action(player, msg);
    }

    /** A key the jarred player pressed (the JarAction payload's handler). */
    public static void action(ServerPlayer player, JarAction msg) {
        JarState state = player.getData(ModRegistry.JAR_STATE);
        // a press of the ability key that is also sprint: when no gene answers it, it was a sprint and nothing is said
        boolean sprintToo = msg.action() == Action.ABILITY_SHARED;
        if (msg.action() == Action.ABILITY_SHARED) {
            com.coolfreeze23.headinajar.form.SharedKey.pressed(player);
            msg = new JarAction(Action.ABILITY);
        }
        if (msg.action() == Action.SWAP) {
            // body to head at any signal (if allowed), head to body only on a good signal
            if (state.form() == com.coolfreeze23.headinajar.form.Form.LINKED) {
                if (!com.coolfreeze23.headinajar.form.NeuroLink.manualUnlinkAllowed()) {
                    com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "swap.unlink_disabled");
                } else if (!FormActions.linkedToJar(player)) {
                    com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "swap.no_head");
                }
            } else if (state.form() == com.coolfreeze23.headinajar.form.Form.JAR) {
                FormActions.jarToLinked(player);
            } else if (state.form() == com.coolfreeze23.headinajar.form.Form.PILOT && player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity mecha) {
                // in the cockpit the swap key opens the Cargo Hold
                mecha.openCargo(player);
            } else if (state.form() == com.coolfreeze23.headinajar.form.Form.HOSTED) {
                com.coolfreeze23.headinajar.feedback.Refusals.deny(player, com.coolfreeze23.headinajar.host.HostEvents.GET_DOWN);
            }
            return;
        }
        if (msg.action() == Action.DRIVE) {
            String result = FormActions.drive(player);
            // the tip-over line names the drive key as it is bound
            if (result != null) player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    result.equals("message.headinajar.tipped") ? "message.headinajar.tipped_keyed" : result,
                    net.minecraft.network.chat.Component.keybind("key.headinajar.drive")), true);
            return;
        }
        boolean power = msg.action() == Action.ABILITY || msg.action() == Action.SECONDARY;
        int which = msg.action() == Action.SECONDARY ? 1 : 0;
        if (power && (state.form() == com.coolfreeze23.headinajar.form.Form.BODY || state.form() == com.coolfreeze23.headinajar.form.Form.LINKED)) {
            if (sprintToo && com.coolfreeze23.headinajar.genetics.GeneEffects.actives(player).isEmpty()) return;
            com.coolfreeze23.headinajar.genetics.GeneKeys.press(player, player, which);
            return;
        }
        if (power && state.form() == com.coolfreeze23.headinajar.form.Form.PILOT && player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity mecha) {
            boolean genes = !com.coolfreeze23.headinajar.genetics.GeneEffects.actives(mecha).isEmpty();
            if (genes && (player.isShiftKeyDown() || com.coolfreeze23.headinajar.mecha.MechaSystems.utilities(mecha).isEmpty())) {
                com.coolfreeze23.headinajar.genetics.GeneKeys.press(player, mecha, which);
                return;
            }
            if (!com.coolfreeze23.headinajar.mecha.MechaSystems.utilities(mecha).isEmpty()) {
                if (which == 0) com.coolfreeze23.headinajar.mecha.MechaSystems.useUtility(mecha, player);
                else com.coolfreeze23.headinajar.mecha.MechaSystems.nextUtility(mecha);
                return;
            }
            // nothing on the utility key: in the cockpit the key is the mecha's, never the jar's own Telekinesis
            com.coolfreeze23.headinajar.feedback.Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(mecha), "mecha.no_utility",
                    net.minecraft.network.chat.Component.translatable("block.headinajar.assembly_gantry"));
            return;
        }
        if (state.form() == com.coolfreeze23.headinajar.form.Form.PILOT && player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity mecha) {
            if (msg.action() == Action.EJECT) {
                com.coolfreeze23.headinajar.mecha.MechaLogic.eject(mecha, player);
                return;
            }
            if (msg.action() == Action.JET) {
                String refused = com.coolfreeze23.headinajar.mecha.MechaLogic.jetRefusal(mecha);
                if (refused != null) com.coolfreeze23.headinajar.feedback.Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(mecha), refused,
                        net.minecraft.network.chat.Component.translatable("block.headinajar.assembly_gantry"));
                else com.coolfreeze23.headinajar.mecha.MechaLogic.jet(mecha);
                return;
            }
        }
        if (state.form() == com.coolfreeze23.headinajar.form.Form.HOSTED && player.getVehicle() instanceof net.minecraft.world.entity.Mob host) {
            if (msg.action() == Action.ABILITY || msg.action() == Action.SECONDARY) {
                // a host's own genes answer the keys as a mecha's do: with sneak held, or when the host has no ability there
                boolean secondary = msg.action() == Action.SECONDARY;
                var def = com.coolfreeze23.headinajar.host.Hosts.definition(host);
                boolean ability = def != null && (secondary ? def.secondary() : def.primary()).isPresent();
                if (!com.coolfreeze23.headinajar.genetics.GeneEffects.actives(host).isEmpty() && (player.isShiftKeyDown() || !ability)) {
                    com.coolfreeze23.headinajar.genetics.GeneKeys.press(player, host, secondary ? 1 : 0);
                } else {
                    com.coolfreeze23.headinajar.host.HostAbilities.use(player, host, secondary);
                }
                return;
            }
        }
        if (msg.action() == Action.SECONDARY && state.form() == com.coolfreeze23.headinajar.form.Form.JAR) {
            com.coolfreeze23.headinajar.form.BoardEvents.laser(player);
            return;
        }
        if (!state.form().isJarred()) return;
        switch (msg.action()) {
            case OPEN_MENU -> FormActions.openMenu(player);
            case ABILITY -> {
                if (state.form() == com.coolfreeze23.headinajar.form.Form.JAR && state.heldEntity() < 0
                        && !state.has(com.coolfreeze23.headinajar.module.ModuleType.TELEKINESIS)) {
                    com.coolfreeze23.headinajar.form.BoardEvents.noModule(player, com.coolfreeze23.headinajar.module.ModuleType.TELEKINESIS);
                } else {
                    Telekinesis.toggle(player, state);
                }
            }
            case THROW -> Telekinesis.throwHeld(player, state);
            case LET_GO -> FormActions.letGo(player);
            default -> {
            }
        }
    }

    private static void onHandshake(Handshake msg, IPayloadContext ctx) {
        if (ctx.flow().isClientbound()) {
            com.coolfreeze23.headinajar.client.ClientHooks.startHandshake(msg.entityId());
            return;
        }
        if (ctx.player() instanceof ServerPlayer player) NeuralHandshake.receive(player, msg.entityId(), 0, msg.hits());
    }

    public static void startHandshake(ServerPlayer player, net.minecraft.world.entity.Entity host) {
        NeuralHandshake.begin(player, host);
    }

    public static void syncHost(net.minecraft.world.entity.Entity host) {
        var d = com.coolfreeze23.headinajar.host.Hosts.data(host);
        HostSync msg = new HostSync(host.getId(), d.host, d.freshness, d.sync, d.shell);
        if (host.level() instanceof net.minecraft.server.level.ServerLevel level) {
            for (ServerPlayer viewer : level.getChunkSource().chunkMap.getPlayersWatching(host)) send(viewer, msg);
        }
    }

    public static void syncHostTo(ServerPlayer viewer, net.minecraft.world.entity.Entity host) {
        var d = com.coolfreeze23.headinajar.host.Hosts.data(host);
        send(viewer, new HostSync(host.getId(), d.host, d.freshness, d.sync, d.shell));
    }

    public static void sendNecks(ServerPlayer player) {
        java.util.Map<net.minecraft.resources.ResourceLocation, java.util.List<Float>> necks = new java.util.HashMap<>();
        com.coolfreeze23.headinajar.host.Hosts.necks().forEach((id, v) -> necks.put(id, java.util.List.of((float) v.x, (float) v.y, (float) v.z)));
        send(player, new HostNecks(necks));
    }

    /** Sends a player's state to them and everyone who can see them. */
    public static void sync(ServerPlayer player) {
        sync(player, true, false);
    }

    public static void resync(ServerPlayer player) {
        sync(player, true, true);
    }

    /** Coalesce routine state changes. Charge is exact for the owner, while other players see
     * the lamp band, power transitions and saline level. Keep both existing wire formats. */
    public static void flush(ServerPlayer player, JarState state) {
        if (!state.pendingSync()) return;
        boolean full = state.needsObserverSync();
        if (state.takeDirty(player.tickCount % 10 == 0)) sync(player, full, false);
    }

    private static void sync(ServerPlayer player, boolean observers, boolean forceSize) {
        JarState state = player.getData(ModRegistry.JAR_STATE);
        FormSync msg = new FormSync(player.getId(), state);
        boolean sizeChanged = state.recordSync() || forceSize;
        HeadSize size = sizeChanged ? HeadSize.of(player) : null;
        send(player, msg);
        if (size != null) send(player, size);
        if (!observers && !sizeChanged) return;
        for (ServerPlayer viewer : player.serverLevel().getChunkSource().chunkMap.getPlayersWatching(player)) {
            if (viewer == player) continue;
            send(viewer, msg);
            if (size != null) send(viewer, size);
        }
    }

    /** Sends a body's genes to everyone watching it (and to itself, if it is a player). */
    public static void syncGenes(net.minecraft.world.entity.LivingEntity entity) {
        if (!(entity.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        GeneSync msg = new GeneSync(entity.getId(), entity.getData(ModRegistry.GENES));
        if (entity instanceof ServerPlayer self) send(self, msg);
        for (ServerPlayer viewer : level.getChunkSource().chunkMap.getPlayersWatching(entity)) if (viewer != entity) send(viewer, msg);
    }

    public static void syncGenesTo(ServerPlayer viewer, net.minecraft.world.entity.LivingEntity entity) {
        send(viewer, new GeneSync(entity.getId(), entity.getData(ModRegistry.GENES)));
    }

    public static void syncArchive(ServerPlayer player) {
        var lib = com.coolfreeze23.headinajar.genetics.GeneArchive.get(player.server).library(com.coolfreeze23.headinajar.genetics.GeneArchive.key(player));
        java.util.Map<String, Float> out = new java.util.HashMap<>();
        lib.forEach((g, v) -> out.put(g.id(), v));
        send(player, new ArchiveSync(out));
    }

    public static void socketStatus(ServerPlayer player, com.coolfreeze23.headinajar.block.NeuralSocketBlockEntity socket) {
        java.util.List<Integer> values = new java.util.ArrayList<>();
        for (var d : net.minecraft.core.Direction.values()) values.add(socket.output(d));
        for (int v : socket.inputs()) values.add(v);
        for (int v : socket.reads()) values.add(v);
        send(player, new SocketStatus(values));
    }

    /** Fake and mock players never agree channels with a client; sending to them would throw. */
    private static void send(ServerPlayer to, CustomPacketPayload msg) {
        if (to.connection != null && to.connection.hasChannel(msg.type())) PacketDistributor.sendToPlayer(to, msg);
    }

    /** Sends another player's state to one viewer, when they start tracking them. */
    public static void syncTo(ServerPlayer viewer, Player target) {
        send(viewer, new FormSync(target.getId(), target.getData(ModRegistry.JAR_STATE)));
        send(viewer, HeadSize.of(target));
    }

    private Network() {
    }
}
