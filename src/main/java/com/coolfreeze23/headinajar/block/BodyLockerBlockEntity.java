package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Stores one host body, frozen in time: no decay while it is inside. Use it to store the nearest host, again to let it out. */
public class BodyLockerBlockEntity extends BlockEntity implements com.coolfreeze23.headinajar.machine.KitMachine, software.bernie.geckolib.animatable.GeoBlockEntity {
    /** Block events: a check-in (the shutter rolls down; the body is already in), a check-out (the body is already out: the show follows). */
    public static final int EV_CHECKIN = com.coolfreeze23.headinajar.machine.MachineKit.EV_OWN, EV_CHECKOUT = EV_CHECKIN + 1;
    /** The refusals' clips: nothing to take or can't (empty), the shutter down (full), not your ticket. */
    public static final int REFUSE_EMPTY = 0, REFUSE_FULL = 1, REFUSE_TICKET = 2;
    private final com.coolfreeze23.headinajar.machine.MachineKit kit = new com.coolfreeze23.headinajar.machine.MachineKit(this);
    /** What the clients are told: 0 empty, 1 a body, 2 a mecha; the entity type shown in the portrait. */
    private int shownStored;
    private String look = "";
    private CompoundTag stored;
    /** The data version the stored body was written at (0: before stamps). */
    private int storedStamp;
    private String storedName = "";
    /**
     * Who checked the body in: only they, or someone they trust, take it out. Saved as {@code StoredOwner}; a locker
     * saved before the key existed has none, and lets anyone take its body out as it always did.
     */
    private java.util.UUID storedOwner;
    /**
     * The kiosk needs no power: the buffer takes none in (so no cable drains into it) and gives none out. It is kept, and
     * still read from and written to {@code Energy}, so a locker saved with a charge in it loads as it was.
     */
    private final Buffer energy = new Buffer(20_000, 0, 0, this::setChanged);

    public BodyLockerBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.LOCKER_BE.get(), pos, state);
    }

    public Buffer energy() {
        return energy;
    }

    public boolean full() {
        return stored != null;
    }

    public void use(Player player) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer sp)) return;
        var source = Refuser.at(this);
        if (stored == null) {
            Vec3 centre = Vec3.atCenterOf(worldPosition);
            var near = server.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(3), m -> Hosts.isHost(m) && !m.isVehicle());
            Mob host = near.stream().filter(m -> mayStore(sp, m)).min((a, b) -> Double.compare(a.distanceToSqr(centre), b.distanceToSqr(centre))).orElse(null);
            if (host == null) {
                // a body is there, but it is someone else's
                if (!near.isEmpty()) {
                    Refusals.deny(sp, source, "locker.not_yours");
                    return;
                }
                // nothing in reach is an answer, not a refusal (a status block refuses nothing to a bare jar)
                player.displayClientMessage(Component.translatable("message.headinajar.locker_none"), true);
                return;
            }
            // 0.8.0: a happy ghast does not fit, and a creaking bound to a heart is the heart's
            String refused = com.coolfreeze23.headinajar.supplier.SuppliedMachines.lockerRefusal(host);
            if (refused != null) {
                Refusals.deny(sp, source, refused);
                return;
            }
            CompoundTag tag = new CompoundTag();
            if (!host.save(tag)) {
                Refusals.deny(sp, source, "locker.cannot_store", host.getDisplayName());
                return;
            }
            com.coolfreeze23.headinajar.supplier.SuppliedMachines.checkIn(host, tag, server.getGameTime());
            String line = com.coolfreeze23.headinajar.supplier.SuppliedMachines.storedLine(host);
            stored = tag;
            storedStamp = com.coolfreeze23.headinajar.supplier.Records.now();
            storedName = host.getDisplayName().getString();
            storedOwner = sp.getUUID();
            host.discard();
            kit.event(EV_CHECKIN, 0);
            server.playSound(null, worldPosition, com.coolfreeze23.headinajar.machine.MachineSounds.LOCKER_THUNK.get(), SoundSource.BLOCKS, 1, 0.95f + server.random.nextFloat() * 0.1f);
            player.displayClientMessage(com.coolfreeze23.headinajar.supplier.Lines.of(line, storedName), true);
        } else {
            // the ticket: the body goes back to whoever checked it in, or to someone they trust
            if (storedOwner != null && !com.coolfreeze23.headinajar.form.HeadRegistry.get(server.getServer()).trusts(storedOwner, sp)) {
                Refusals.deny(sp, source, "locker.not_yours");
                return;
            }
            if (!release(server)) {
                Refusals.deny(sp, source, "locker.unknown", storedName);
                return;
            }
            // the release is instant (the body is out on the click); the shutter's show plays after
            kit.event(EV_CHECKOUT, 0);
            // the kiosk's own latch (the clip carries the rest of the show)
            server.playSound(null, worldPosition, com.coolfreeze23.headinajar.machine.MachineSounds.LOCKER_UNLATCH.get(), SoundSource.BLOCKS, 1, 1);
            player.displayClientMessage(Component.translatable("message.headinajar.locker_released", storedName), true);
        }
        setChanged();
    }

    /** Whether this player may lock this body away: not someone else's mecha, nor someone else's pet. */
    private static boolean mayStore(ServerPlayer player, Mob host) {
        if (host instanceof com.coolfreeze23.headinajar.entity.MechaEntity mecha) return mecha.isOwnedBy(player);
        if (host instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isTame() && pet.getOwnerUUID() != null
                && !pet.getOwnerUUID().equals(player.getUUID())) {
            return com.coolfreeze23.headinajar.form.HeadRegistry.get(player.server).trusts(pet.getOwnerUUID(), player);
        }
        return true;
    }

    /** Lets the stored body out in front of the locker. False (and it stays stored) if it can't be loaded. */
    private boolean release(ServerLevel server) {
        // a copper golem's weathering clock is moved on by its time inside (0.8.0); any other record is let out as stored
        Entity entity = EntityType.loadEntityRecursive(com.coolfreeze23.headinajar.supplier.SuppliedMachines.checkOut(stored, server.getGameTime()), server, e -> e);
        if (entity == null) return false;
        Direction front = getBlockState().getValue(MachineBlock.FACING);
        Vec3 at = Vec3.atBottomCenterOf(worldPosition.relative(front));
        entity.moveTo(at.x, at.y, at.z, front.toYRot(), 0);
        // A restored locker snapshot may predate an already completed checkout. A matching
        // live body on the doorstep is the result of that checkout, never a reason to spawn a copy.
        Entity live = existing(server, entity);
        if (live == null ? !server.addFreshEntity(entity) : !alreadyOut(server, entity, live)) return false;
        stored = null;
        storedOwner = null;
        return true;
    }

    /**
     * Whether this player may break the locker: anyone while it is empty or holds a body stored before owners were
     * saved; otherwise only whoever checked the body in, or someone they trust (teams count), as at the ticket.
     */
    public boolean mayBreak(Player player) {
        if (stored == null || storedOwner == null || !(player instanceof ServerPlayer sp)) return true;
        return com.coolfreeze23.headinajar.form.HeadRegistry.get(sp.server).trusts(storedOwner, sp);
    }

    private static Entity existing(ServerLevel server, Entity candidate) {
        for (ServerLevel other : server.getServer().getAllLevels()) {
            Entity live = other.getEntity(candidate.getUUID());
            if (live != null) return live;
        }
        return null;
    }

    private boolean alreadyOut(ServerLevel server, Entity candidate, Entity live) {
        Vec3 at = Vec3.atBottomCenterOf(worldPosition.relative(getBlockState().getValue(MachineBlock.FACING)));
        return live.level() == server && live.isAlive() && live.getType() == candidate.getType()
                && live.position().distanceToSqr(at) < 1 && Hosts.isHost(live);
    }

    /** Do not destroy the ticket if the installed providers cannot decode this host. */
    boolean readable(ServerLevel server) {
        if (stored == null) return true;
        Entity host = EntityType.loadEntityRecursive(stored.copy(), server, e -> e);
        if (host == null) return false;
        Entity live = existing(server, host);
        return live == null || alreadyOut(server, host, live);
    }

    /** A break refused by {@link #mayBreak}: one line through the refusal rule, at the locker (its ticket rattle). */
    public void refuseBreak(ServerPlayer player) {
        Refusals.deny(player, Refuser.at(this), mayBreak(player) ? "locker.unknown" : "locker.not_yours_break", Component.literal(storedName));
    }

    /** The locker is being broken (or blown up): what it holds walks out rather than vanishing with it. */
    public void releaseOnBreak() {
        if (stored == null || !(level instanceof ServerLevel server)) return;
        if (!release(server)) {
            CompoundTag record = new CompoundTag();
            saveStored(record);
            MachineRecovery.keep(server, worldPosition, "Locker", record);
            stored = null;
            storedOwner = null;
            return;
        }
        server.playSound(null, worldPosition, com.coolfreeze23.headinajar.machine.MachineSounds.LOCKER_UNLATCH.get(), SoundSource.BLOCKS, 1, 0.95f + server.random.nextFloat() * 0.1f);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (stored == null && level instanceof ServerLevel server) {
            CompoundTag record = MachineRecovery.reclaim(server, worldPosition, "Locker");
            if (record != null) {
                loadStored(record);
                setChanged();
            }
        }
    }

    /** The server's tick: what the kiosk shows (the lamp: waiting while it holds a body, ready when empty). */
    public static void kitTick(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, BlockState state, BodyLockerBlockEntity locker) {
        locker.shownStored = locker.stored == null ? 0 : locker.stored.getString("id").contains("mecha") ? 2 : 1;
        locker.look = locker.stored == null ? "" : locker.stored.getString("id");
        com.coolfreeze23.headinajar.machine.MachineLamp lamp = locker.stored != null ? com.coolfreeze23.headinajar.machine.MachineLamp.WAIT : com.coolfreeze23.headinajar.machine.MachineLamp.READY;
        locker.kit.tick(lamp, false, false, 0);
    }

    @Override
    public com.coolfreeze23.headinajar.machine.MachineKit kit() {
        return kit;
    }

    /** 0 empty, 1 a body, 2 a mecha (as the clients see it). */
    public int shownStored() {
        return shownStored;
    }

    /** The stored entity's type id (the portrait). */
    public String look() {
        return look;
    }

    @Override
    public int refusalPart(String reason) {
        if (reason.equals("locker.not_yours") || reason.equals("locker.not_yours_break")) return REFUSE_TICKET;
        return stored != null ? REFUSE_FULL : REFUSE_EMPTY;
    }

    @Override
    public void writeSync(CompoundTag tag) {
        if (shownStored != 0) tag.putByte("stored", (byte) shownStored);
        if (!look.isEmpty()) tag.putString("look", look);
    }

    @Override
    public void readSync(CompoundTag tag) {
        shownStored = tag.getByte("stored");
        look = tag.getString("look");
    }

    @Override
    public void clientTick() {
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = kit.syncTag();
        tag.putBoolean("Synced", true);
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        kit.read(tag);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet,
                             HolderLookup.Provider registries) {
        kit.read(packet.getTag());
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        return kit.triggerEvent(id, param);
    }

    private final software.bernie.geckolib.animatable.instance.AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar controllers) {
        com.coolfreeze23.headinajar.client.MachineAnimations4.locker(this, controllers);
    }

    @Override
    public software.bernie.geckolib.animatable.instance.AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object blockEntity) {
        return com.coolfreeze23.headinajar.client.MachineAnimations.now(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Energy", energy.serializeNBT(registries));
        saveStored(tag);
    }

    private void saveStored(CompoundTag tag) {
        if (stored != null) {
            tag.put("Stored", stored);
            com.coolfreeze23.headinajar.supplier.Records.put(tag, "Stored", storedStamp);
        }
        tag.putString("StoredName", storedName);
        if (storedOwner != null) tag.putUUID("StoredOwner", storedOwner);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Energy")) energy.deserializeNBT(registries, tag.get("Energy"));
        loadStored(tag);
    }

    private void loadStored(CompoundTag tag) {
        stored = tag.contains("Stored") ? tag.getCompound("Stored") : null;
        storedStamp = com.coolfreeze23.headinajar.supplier.Records.stampOf(tag, "Stored");
        storedName = tag.getString("StoredName");
        storedOwner = tag.hasUUID("StoredOwner") ? tag.getUUID("StoredOwner") : null;
    }
}
