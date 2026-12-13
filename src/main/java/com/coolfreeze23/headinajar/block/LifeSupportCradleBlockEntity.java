package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.form.LifeSupport;
import com.coolfreeze23.headinajar.machine.MachineTopBlock;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Holds one player's head, safe from harm, while they walk around in their body. */
public class LifeSupportCradleBlockEntity extends BlockEntity implements com.coolfreeze23.headinajar.machine.KitMachine, software.bernie.geckolib.animatable.GeoBlockEntity {
    private UUID owner;
    private int lastSignal = -1;
    private String ownerName = "";
    private ItemStack goggles = ItemStack.EMPTY;
    /** The docked head is in a Compact Jar, so it comes out as one even when its owner is offline. */
    private boolean compact;
    /** 0.8.4: the docked head is downsized, so it comes back out in its Reduced Jar even when its owner is offline. */
    private boolean reduced;
    /** A botched cut piped its head here upside down; it rights itself at this game time (0: upright). */
    private long upsideDownUntil;
    /**
     * 0.8.3, Rehydration Therapy (the Graduate Scheme): a dried ghast in the seat, its stage 1-4 (0: none), how far into
     * the stage it is, whether this stage's saline has been drawn, the item it came as (its donation goes with it), and
     * who admitted it ({@code airship.Therapy}).
     */
    private int ghastStage, stageTicks;
    private boolean stageFed;
    private ItemStack patient = ItemStack.EMPTY;
    private CompoundTag unresolvedPatient;
    private boolean delivering;

    /** Entity-join callbacks can re-enter treatment and even remove the cradle. */
    public boolean deliverPatient(ServerLevel server, net.minecraft.world.entity.Entity result) {
        if (delivering || isRemoved() || !inTherapy()) return false;
        delivering = true;
        try {
            if (!server.addFreshEntity(result)) return false;
            therapy(0, 0, false);
            return true;
        } finally {
            delivering = false;
            if (isRemoved() && inTherapy()) com.coolfreeze23.headinajar.airship.Therapy.interrupted(server, this);
        }
    }

    public boolean delivering() {
        return delivering;
    }

    public CompoundTag unresolvedPatient() {
        return unresolvedPatient;
    }
    private UUID admitter;
    private String admitterName = "";
    /**
     * 0.8.4, Rehydration for heads ({@code airship.Therapy}): what is in therapy when it is not a dried ghast. A downsized
     * creature's jarred head in the seat ({@link #HEAD_CREATURE}, the item kept as {@link #patient}) or the docked owner's
     * own downsized head ({@link #HEAD_OWN}); its stage 1-4 (0: none). Kept apart from {@link #ghastStage} so a client
     * never draws a dried ghast for a head (synced as {@code HeadStage}, never as {@code GhastStage}).
     */
    private int headKind, headStage;
    public static final int HEAD_NONE = 0, HEAD_CREATURE = 1, HEAD_OWN = 2;
    private final Buffer energy = new Buffer(50_000, 2_000, 0, this::setChanged);
    private final net.neoforged.neoforge.fluids.capability.templates.FluidTank saline =
            new net.neoforged.neoforge.fluids.capability.templates.FluidTank(4000, f -> f.getFluid().isSame(com.coolfreeze23.headinajar.registry.ModFluids.SALINE.source.get())) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                }
            };

    public Buffer energy() {
        return energy;
    }

    public net.neoforged.neoforge.fluids.capability.templates.FluidTank saline() {
        return saline;
    }

    public LifeSupportCradleBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.CRADLE_BE.get(), pos, state);
    }

    // --- the machine kit: what the chair shows ---------------------------------------------------------------

    private final com.coolfreeze23.headinajar.machine.MachineKit kit = new com.coolfreeze23.headinajar.machine.MachineKit(this);
    /** When the head was docked (game time; the dock clip runs from it), whether there is power to breathe on, when it last topped the head up. */
    private long dockedAt = Long.MIN_VALUE / 2, lastTopUp = Long.MIN_VALUE / 2;
    private boolean powered, toppingUp;
    /** Client: the shape of the jar last docked, kept for the undock after the server has cleared it. */
    private boolean lastCompact, lastReduced;

    @Override
    public com.coolfreeze23.headinajar.machine.MachineKit kit() {
        return kit;
    }

    /** The docked head is in a Compact Jar. */
    public boolean compact() {
        return compact;
    }

    public boolean lastCompact() {
        return lastCompact;
    }

    /** 0.8.4: the docked head is downsized (its Reduced Jar). */
    public boolean reduced() {
        return reduced;
    }

    public void setReduced(boolean reduced) {
        this.reduced = reduced;
        changed();
    }

    public boolean lastReduced() {
        return lastReduced;
    }

    public long dockedAt() {
        return dockedAt;
    }

    public boolean powered() {
        return powered;
    }

    /** Zero for a free seat, one for no power, two for a dry bag, then three to fifteen for saline. */
    public int signal() {
        if (free()) return 0;
        if (energy.getEnergyStored() <= 0) return 1;
        int amount = Math.min(saline.getFluidAmount(), saline.getCapacity());
        return amount <= 0 ? 2 : 3 + 12 * amount / saline.getCapacity();
    }

    /** The server's tick, then what the chair shows: the lamp, the bag's level, the few things a client draws. */
    public static void kitTick(Level level, BlockPos pos, BlockState state, LifeSupportCradleBlockEntity cradle) {
        serverTick(level, pos, state, cradle);
        cradle.show(level);
        int signal = cradle.signal();
        if (signal != cradle.lastSignal) {
            cradle.lastSignal = signal;
            MachineTopBlock.updateComparators(level, pos);
        }
    }

    private void show(Level level) {
        long now = level.getGameTime();
        powered = energy.getEnergyStored() > 0;
        toppingUp = owner != null && now - lastTopUp < 40;
        boolean wantsSaline = false;
        if (owner != null && level.getServer() != null) {
            var head = level.getServer().getPlayerList().getPlayer(owner);
            if (head != null) {
                var jar = head.getData(ModRegistry.JAR_STATE);
                wantsSaline = jar.form().isDecapitated() && jar.saline() < jar.maxSaline();
            }
        }
        com.coolfreeze23.headinajar.machine.MachineLamp lamp;
        if (owner == null) lamp = powered ? com.coolfreeze23.headinajar.machine.MachineLamp.READY : com.coolfreeze23.headinajar.machine.MachineLamp.OFF;
        else if (!powered) lamp = com.coolfreeze23.headinajar.machine.MachineLamp.LOW;
        else if (wantsSaline && saline.getFluidAmount() == 0) lamp = com.coolfreeze23.headinajar.machine.MachineLamp.WAIT;
        else if (toppingUp) lamp = com.coolfreeze23.headinajar.machine.MachineLamp.WORK;
        else lamp = com.coolfreeze23.headinajar.machine.MachineLamp.READY;
        // 0.8.3: a dried ghast in therapy: working while it hydrates, waiting with no saline for the next stage
        boolean working = toppingUp;
        if (ghastStage > 0 || headStage > 0) {
            boolean dry = !stageFed && saline.getFluidAmount() < com.coolfreeze23.headinajar.airship.Therapy.STAGE_SALINE;
            lamp = !powered ? com.coolfreeze23.headinajar.machine.MachineLamp.LOW : dry ? com.coolfreeze23.headinajar.machine.MachineLamp.WAIT
                    : com.coolfreeze23.headinajar.machine.MachineLamp.WORK;
            working = powered && !dry;
        }
        kit.level(LifeSupportCradleBlock.SALINE, com.coolfreeze23.headinajar.machine.MachineLamp.step(saline.getFluidAmount(), saline.getCapacity()));
        kit.tick(lamp, working, false, 0);
    }

    @Override
    public void writeSync(CompoundTag tag) {
        // 0.8.3: a dried ghast in therapy, its stage (an older client ignores the key)
        if (ghastStage > 0) tag.putInt("GhastStage", ghastStage);
        // 0.8.4: a head in Rehydration, its stage and kind (and a creature's head itself, to draw it in the seat)
        if (headStage > 0) {
            tag.putInt("HeadStage", headStage);
            tag.putInt("HeadKind", headKind);
            if (headKind == HEAD_CREATURE && !patient.isEmpty() && level != null) tag.put("HeadPatient", patient.save(level.registryAccess()));
        }
        if (owner == null) return;
        tag.putUUID("Owner", owner);
        tag.putString("OwnerName", ownerName);
        if (!goggles.isEmpty() && level != null) tag.put("Goggles", goggles.save(level.registryAccess()));
        if (compact) tag.putBoolean("Compact", true);
        if (reduced) tag.putBoolean("Reduced", true);
        if (powered) tag.putBoolean("Powered", true);
        if (toppingUp) tag.putBoolean("Topping", true);
        tag.putLong("DockedAt", dockedAt);
        // a botched head floats upside down for a while: watchers draw it so until then
        if (upsideDownUntil > 0) tag.putLong("UpsideDownUntil", upsideDownUntil);
    }

    @Override
    public void readSync(CompoundTag tag) {
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        ownerName = tag.getString("OwnerName");
        goggles = level == null || !tag.contains("Goggles") ? ItemStack.EMPTY : ItemStack.parseOptional(level.registryAccess(), tag.getCompound("Goggles"));
        compact = tag.getBoolean("Compact");
        reduced = tag.getBoolean("Reduced");
        if (owner != null) {
            lastCompact = compact;
            lastReduced = reduced;
        }
        powered = tag.getBoolean("Powered");
        toppingUp = tag.getBoolean("Topping");
        dockedAt = tag.contains("DockedAt") ? tag.getLong("DockedAt") : Long.MIN_VALUE / 2;
        upsideDownUntil = tag.getLong("UpsideDownUntil");
        readTherapy(tag);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        kit.read(tag);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        kit.read(packet.getTag());
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        return kit.triggerEvent(id, param);
    }

    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) {
        com.coolfreeze23.headinajar.client.MachineAnimations.cradle(this, controllers);
    }

    @Override
    public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object blockEntity) {
        return com.coolfreeze23.headinajar.client.MachineAnimations.now(this);
    }

    /** The Cradle the player stands on (or in), if any. */
    public static LifeSupportCradleBlockEntity under(Player player) {
        BlockPos pos = player.blockPosition();
        for (BlockPos p : new BlockPos[]{pos, pos.below()}) {
            if (player.level().getBlockEntity(p) instanceof LifeSupportCradleBlockEntity cradle) return cradle;
        }
        return null;
    }

    /** The Cradle within this many blocks of a position that is free, nearest first. */
    public static LifeSupportCradleBlockEntity nearbyEmpty(Level level, BlockPos center, int radius) {
        LifeSupportCradleBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (level.getBlockEntity(p) instanceof LifeSupportCradleBlockEntity cradle && cradle.free()) {
                double d = p.distSqr(center);
                if (d < bestDist) {
                    bestDist = d;
                    best = cradle;
                }
            }
        }
        return best;
    }

    public boolean isEmpty() {
        return owner == null;
    }

    /** No head docked and nothing in therapy: a head may be docked here. */
    public boolean free() {
        return owner == null && ghastStage == 0 && headStage == 0;
    }

    // --- 0.8.3, Rehydration Therapy (airship.Therapy holds the rules) -----------------------------------------------

    /** The dried ghast's stage, 1 to 4, while one is in therapy here; 0 otherwise (synced as {@code GhastStage}). */
    public int ghastStage() {
        return ghastStage;
    }

    /** Anything in Rehydration Therapy here: a dried ghast, or (0.8.4) a downsized head. */
    public boolean inTherapy() {
        return ghastStage > 0 || headStage > 0;
    }

    /** The stage of whatever is in therapy here (1-4), 0 when nothing is (on a client, from the synced stage). */
    public int therapyStage() {
        return ghastStage > 0 ? ghastStage : headStage;
    }

    /** 0.8.4: what kind of head is in therapy ({@link #HEAD_NONE} for a dried ghast or nothing). */
    public int headKind() {
        return headStage > 0 ? headKind : HEAD_NONE;
    }

    /** 0.8.4: a downsized head's stage in Rehydration (1-4), 0 when none is in it. */
    public int headStage() {
        return headStage;
    }

    public int stageTicks() {
        return stageTicks;
    }

    public boolean stageFed() {
        return stageFed;
    }

    public ItemStack patient() {
        return patient;
    }

    public UUID admitter() {
        return admitter;
    }

    public String admitterName() {
        return admitterName;
    }

    /** Sets where the therapy is (the server's {@code Therapy}); stage 0 ends it and forgets the patient. */
    public void therapy(int stage, int ticks, boolean fed) {
        boolean head = headKind != HEAD_NONE;
        boolean shown = stage != (head ? headStage : ghastStage);
        if (head) headStage = stage;
        else ghastStage = stage;
        stageTicks = ticks;
        stageFed = fed;
        if (stage == 0) {
            patient = ItemStack.EMPTY;
            unresolvedPatient = null;
            admitter = null;
            admitterName = "";
            headKind = HEAD_NONE;
            headStage = 0;
        }
        if (shown) changed();
        else setChanged();
    }

    /** A dried ghast is admitted: stage 1, nothing drawn yet. */
    public void admit(ItemStack driedGhast, UUID by, String byName) {
        patient = driedGhast.copyWithCount(1);
        admitter = by;
        admitterName = byName == null ? "" : byName;
        headKind = HEAD_NONE;
        therapy(1, 0, false);
    }

    /**
     * 0.8.4: a downsized head is admitted for Rehydration: a creature's jarred head (kept here as it came) or, with an
     * empty stack, the docked owner's own head. Stage 1, nothing drawn yet.
     */
    public void admitHead(ItemStack head, UUID by, String byName) {
        patient = head.isEmpty() ? ItemStack.EMPTY : head.copyWithCount(1);
        admitter = by;
        admitterName = byName == null ? "" : byName;
        headKind = head.isEmpty() ? HEAD_OWN : HEAD_CREATURE;
        therapy(1, 0, false);
    }

    public UUID owner() {
        return owner;
    }

    public String ownerName() {
        return ownerName;
    }

    public ItemStack goggles() {
        return goggles;
    }

    public void dock(UUID owner, String name, ItemStack goggles) {
        if (!owner.equals(this.owner) && level instanceof ServerLevel server) {
            var player = server.getServer().getPlayerList().getPlayer(owner);
            if (player != null) com.coolfreeze23.headinajar.clarity.Expedition.reset(player);
        }
        this.owner = owner;
        this.ownerName = name;
        this.goggles = goggles.copy();
        if (level != null) dockedAt = level.getGameTime();
        changed();
    }

    /**
     * Says what this Cradle lacks to keep a docked head topped up (no power, no saline) and what feeds it; says nothing
     * when it has both. Returns whether it lacked anything.
     */
    public boolean tellWhatIsMissing(net.minecraft.server.level.ServerPlayer player) {
        boolean power = energy.getEnergyStored() > 0, wet = saline.getFluidAmount() > 0;
        if (power && wet) return false;
        String reason = !power && !wet ? "cradle.starved" : !power ? "cradle.unpowered" : "cradle.dry";
        com.coolfreeze23.headinajar.feedback.Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(this), reason,
                net.minecraft.network.chat.Component.translatable("block.headinajar.galvanic_pile"),
                net.minecraft.network.chat.Component.translatable("item.headinajar.saline_bottle"));
        return true;
    }

    public void setCompact(boolean compact) {
        this.compact = compact;
        setChanged();
    }

    /** The docked head floats upside down for this many ticks (a botched cut), as it would at the chair's outlet. */
    public void setUpsideDown(int ticks) {
        upsideDownUntil = level == null || ticks <= 0 ? 0 : level.getGameTime() + ticks;
        changed();
    }

    public boolean upsideDown() {
        return owner != null && level != null && level.getGameTime() < upsideDownUntil;
    }

    public void clear() {
        owner = null;
        ownerName = "";
        goggles = ItemStack.EMPTY;
        compact = false;
        reduced = false;
        upsideDownUntil = 0;
        // the owner's own Rehydration ends with the head leaving (it went at its stage: nothing is changed)
        if (headKind == HEAD_OWN) therapy(0, 0, false);
        changed();
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LifeSupportCradleBlockEntity cradle) {
        // 0.8.3: a dried ghast in therapy hydrates (no head can be docked meanwhile)
        if (cradle.ghastStage > 0 || cradle.headStage > 0 && cradle.headKind == HEAD_CREATURE) {
            if (level.getGameTime() % 20 == 0 && level instanceof ServerLevel server) com.coolfreeze23.headinajar.airship.Therapy.tick(server, cradle);
            return;
        }
        if (cradle.owner == null && level.getGameTime() % 20 == 0) cradle.restSitter(level, pos);
        if (cradle.owner == null || level.getGameTime() % 20 != 0 || level.getServer() == null) return;
        // Check ownership before spending resources or charging a player who has left.
        // the registry is the truth: if the player swapped into this head, the Cradle is empty again
        HeadRegistry.Head head = HeadRegistry.get(level.getServer()).head(cradle.owner);
        if (head == null || head.where() != HeadRegistry.Where.CRADLE || !head.spot().dimension().equals(level.dimension())
                || !BlockPos.containing(head.spot().pos()).equals(pos)) {
            cradle.clear();
            return;
        }
        cradle.upkeep(level.getServer().getPlayerList().getPlayer(cradle.owner), level.getGameTime());
        // 0.8.4: the owner's own head in Rehydration goes on only while its owner is online, so the end always lands on
        // them (offline, it waits at its stage, still docked and topped up)
        if (cradle.headStage > 0 && cradle.headKind == HEAD_OWN && level instanceof ServerLevel server
                && server.getServer().getPlayerList().getPlayer(cradle.owner) != null) {
            com.coolfreeze23.headinajar.airship.Therapy.tick(server, cradle);
        }
    }

    /**
     * A jar resting on an empty Cradle's cushion (it climbed in) is kept topped up as a docked head is: saline, charge and
     * a point of glass every 10 s, from the same tank and buffer.
     */
    private void restSitter(Level level, BlockPos pos) {
        net.minecraft.world.phys.AABB cushion = new net.minecraft.world.phys.AABB(pos).inflate(0.05, 0.5, 0.05);
        for (net.minecraft.world.entity.player.Player p : level.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class, cushion,
                p -> p instanceof net.minecraft.server.level.ServerPlayer && p.isAlive() && cushion.contains(p.position())
                        && p.getData(ModRegistry.JAR_STATE).form() == com.coolfreeze23.headinajar.form.Form.JAR)) {
            upkeep((net.minecraft.server.level.ServerPlayer) p, level.getGameTime());
            return;
        }
    }

    /** Keeps the docked head topped up: saline from the tank, charge from the buffer, +1 integrity every 10 s. */
    private void upkeep(net.minecraft.server.level.ServerPlayer owner, long time) {
        if (owner == null) return;
        var state = owner.getData(ModRegistry.JAR_STATE);
        if (!state.form().isDecapitated()) return;
        energy.set(energy.getEnergyStored() - 100);
        int want = state.maxSaline() - state.saline();
        if (want > 0) {
            int got = saline.drain(want, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE).getAmount();
            state.setSaline(state.saline() + got);
            if (got > 0) lastTopUp = time;
        }
        int room = state.chargeCapacity() - state.charge();
        int moved = Math.min(Math.min(10_000, room), energy.getEnergyStored());
        if (moved > 0) {
            energy.set(energy.getEnergyStored() - moved);
            LifeSupport.recharge(owner, state, moved);
            lastTopUp = time;
        }
        if (time % 200 == 0 && state.integrity() < state.maxIntegrity()) state.setIntegrity(state.integrity() + 1);
    }

    /** The Cradle is being broken: its head is set down where it stood. */
    public void ejectHead() {
        if (owner == null || !(level instanceof ServerLevel server)) return;
        // only a head the registry still has here: one its owner already swapped into is not left behind as a ghost
        HeadRegistry.Head record = HeadRegistry.get(server.getServer()).head(owner);
        if (record == null || record.where() != HeadRegistry.Where.CRADLE || !record.spot().dimension().equals(server.dimension())
                || !BlockPos.containing(record.spot().pos()).equals(worldPosition)) {
            owner = null;
            return;
        }
        HeadJarEntity head = new HeadJarEntity(ModRegistry.HEAD_JAR.get(), server);
        Vec3 at = Vec3.atBottomCenterOf(worldPosition);
        head.moveTo(at.x, at.y, at.z, 0, 0);
        head.setOwner(owner, ownerName);
        head.setGoggles(goggles);
        head.setCompact(compact);
        head.setReduced(reduced);
        if (upsideDown()) head.setUpsideDown((int) (upsideDownUntil - server.getGameTime()));
        if (server.getServer().getPlayerList().getPlayer(owner) instanceof net.minecraft.server.level.ServerPlayer online) {
            head.setCompact(com.coolfreeze23.headinajar.form.FormActions.state(online).compact());
            head.setReduced(com.coolfreeze23.headinajar.form.FormActions.state(online).reduced());
        }
        HeadRegistry registry = HeadRegistry.get(server.getServer());
        if (server.addFreshEntity(head)) {
            registry.setHead(owner, new HeadRegistry.Head(HeadRegistry.Where.ENTITY, HeadRegistry.Spot.of(head), head.getUUID()));
        } else {
            // The block is already being removed. Keep custody with the owner, including across an offline break.
            registry.setHead(owner, new HeadRegistry.Head(HeadRegistry.Where.CARRIED, record.spot(), null));
            var player = server.getServer().getPlayerList().getPlayer(owner);
            if (player != null) com.coolfreeze23.headinajar.form.FormActions.reconcileHead(player);
        }
        owner = null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Energy", energy.serializeNBT(registries));
        tag.put("Saline", saline.writeToNBT(registries, new CompoundTag()));
        if (owner != null) {
            tag.putUUID("Owner", owner);
            tag.putString("OwnerName", ownerName);
            tag.put("Goggles", goggles.saveOptional(registries));
            if (compact) tag.putBoolean("Compact", true);
            if (reduced) tag.putBoolean("Reduced", true);
            if (upsideDownUntil > 0) tag.putLong("UpsideDownUntil", upsideDownUntil);
        }
        if (ghastStage > 0 || headStage > 0) {
            CompoundTag t = new CompoundTag();
            t.putInt("Stage", ghastStage > 0 ? ghastStage : headStage);
            // 0.8.4: a head's therapy says what kind it is (no "Kind": a dried ghast, as 0.8.3 saved it)
            if (headStage > 0) t.putInt("Kind", headKind);
            t.putInt("Ticks", stageTicks);
            if (stageFed) t.putBoolean("Fed", true);
            if (!patient.isEmpty()) t.put("Patient", patient.save(registries));
            else if (unresolvedPatient != null) t.put("Patient", unresolvedPatient.copy());
            if (admitter != null) t.putUUID("By", admitter);
            t.putString("ByName", admitterName);
            tag.put("Therapy", t);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastSignal = -1;
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        if (tag.contains("Energy")) energy.deserializeNBT(registries, tag.get("Energy"));
        if (tag.contains("Saline")) saline.readFromNBT(registries, tag.getCompound("Saline"));
        ownerName = tag.getString("OwnerName");
        goggles = ItemStack.parseOptional(registries, tag.getCompound("Goggles"));
        compact = tag.getBoolean("Compact");
        reduced = tag.getBoolean("Reduced");
        upsideDownUntil = tag.getLong("UpsideDownUntil");
        CompoundTag t = tag.getCompound("Therapy");
        int stage = Math.max(0, Math.min(4, t.getInt("Stage")));
        headKind = stage > 0 ? Math.max(0, Math.min(2, t.getInt("Kind"))) : HEAD_NONE;
        ghastStage = headKind == HEAD_NONE ? stage : 0;
        headStage = headKind == HEAD_NONE ? 0 : stage;
        stageTicks = t.getInt("Ticks");
        stageFed = t.getBoolean("Fed");
        patient = t.contains("Patient") ? ItemStack.parseOptional(registries, t.getCompound("Patient")) : ItemStack.EMPTY;
        unresolvedPatient = patient.isEmpty() && t.contains("Patient") ? t.getCompound("Patient").copy() : null;
        if (ghastStage > 0 && !t.contains("Patient")) {
            // Older ghast-only records may have just the stage. Never replace an explicit undecodable stack.
            patient = com.coolfreeze23.headinajar.airship.Airship.driedGhast()
                    .map(b -> new ItemStack(b.asItem())).orElse(ItemStack.EMPTY);
        }
        admitter = t.hasUUID("By") ? t.getUUID("By") : null;
        admitterName = t.getString("ByName");
    }

    /** Only what a client draws (never the save); never empty: an empty update is skipped by the client, which would keep drawing a head that left. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = kit.syncTag();
        tag.putBoolean("Synced", true);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // --- 0.8.3, Stage by Stage: what a client draws of a dried ghast in Rehydration Therapy ------------------------

    /** How far the dried ghast floats off the seat at each stage (px): it fills, and a filled ghast floats. */
    public static final int[] STAGE_LIFT = {0, 1, 2, 3};
    /** The bellows' breath at each stage (ticks): faster as the chair fills it. */
    public static final int[] STAGE_BREATH = {60, 50, 40, 30};
    /** Client: when this client saw the therapy begin, and when it saw the ghastling leave ({@code Fx.GHAST_HATCH}). */
    private long ghastSeenAt = Long.MIN_VALUE / 2, hatchSeenAt = Long.MIN_VALUE / 2;
    /** Client: the dried ghast's lift easing from one stage's to the next over {@link #LIFT_TICKS}. */
    private float liftFrom, liftTo;
    private long liftStart = Long.MIN_VALUE / 2;
    private static final int LIFT_TICKS = 20;

    /** Client: reads {@code GhastStage} (written into the sync tag by the therapy; absent: no dried ghast). */
    private void readTherapy(CompoundTag tag) {
        setGhastStage(tag.getInt("GhastStage"));
        // 0.8.4: a head in Rehydration (an older server never sends it)
        int stage = Math.max(0, Math.min(4, tag.getInt("HeadStage")));
        int kind = stage > 0 ? tag.getInt("HeadKind") : HEAD_NONE;
        long now = level == null ? 0 : level.getGameTime();
        if (stage != headStage) {
            growFrom = headStage == 0 ? growth(stage) : growth(now);
            growStart = headStage == 0 ? Long.MIN_VALUE / 2 : now;
        }
        headStage = stage;
        headKind = kind;
        // the hose went down to a Reduced Jar's valve: it comes up from there when the head leaves
        if (kind == HEAD_CREATURE) lastReduced = true;
        patient = stage > 0 && kind == HEAD_CREATURE && level != null && tag.contains("HeadPatient")
                ? ItemStack.parseOptional(level.registryAccess(), tag.getCompound("HeadPatient")) : ItemStack.EMPTY;
    }

    // --- 0.8.4, what a client draws of a downsized head in Rehydration ------------------------------------------

    /** How much the downsized head has grown back by the end of each stage, over its downsized size: 0.6 to 0.75 of full. */
    public static float growth(int stage) {
        return 1 + 0.25f * Math.max(0, Math.min(4, stage)) / 4f;
    }

    /** Client: the head's growth easing from one stage's to the next over {@link #LIFT_TICKS}. */
    private float growFrom = 1;
    private long growStart = Long.MIN_VALUE / 2;

    /** Client: how much the downsized head in therapy has grown back now (1 as it came in, 1.25 at the end), eased. */
    public float growth(double now) {
        double t = Math.max(0, Math.min(1, (now - growStart) / LIFT_TICKS));
        double e = -(Math.cos(Math.PI * t) - 1) / 2;
        return (float) (growFrom + (growth(headStage) - growFrom) * e);
    }

    /** Client: a stage seen (from the sync tag, or a setup verb that drives the look before the therapy exists). */
    public void setGhastStage(int stage) {
        stage = Math.max(0, Math.min(4, stage));
        long now = level == null ? 0 : level.getGameTime();
        if (stage > 0 && ghastStage == 0) {
            ghastSeenAt = now;
            liftFrom = liftTo = STAGE_LIFT[stage - 1];
            liftStart = Long.MIN_VALUE / 2;
        } else if (stage > 0 && stage != ghastStage) {
            liftFrom = lift(now);
            liftTo = STAGE_LIFT[stage - 1];
            liftStart = now;
        }
        ghastStage = stage;
    }

    /** Client: the ghastling left the chair (the blanket is flung off now, whether or not the stage has gone yet). */
    public void hatchSeen() {
        if (level != null) hatchSeenAt = level.getGameTime();
    }

    /**
     * Client: a dried ghast sits in the chair now (in therapy, not yet seen to hatch, and there is a dried ghast in this
     * game to draw: without the supplier the chair stays as it was, whatever a server says).
     */
    public boolean drawTherapy() {
        return ghastStage > 0 && hatchSeenAt < ghastSeenAt && com.coolfreeze23.headinajar.airship.Airship.driedGhast().isPresent();
    }

    /** Client: when the therapy was first seen here (the admit clip runs from it). */
    public long ghastSeenAt() {
        return ghastSeenAt;
    }

    /** Client: the dried ghast's lift off the seat now (px), eased between stages (easeInOutSine). */
    public float lift(double now) {
        double t = Math.max(0, Math.min(1, (now - liftStart) / LIFT_TICKS));
        double e = -(Math.cos(Math.PI * t) - 1) / 2;
        return (float) (liftFrom + (liftTo - liftFrom) * e);
    }
}
