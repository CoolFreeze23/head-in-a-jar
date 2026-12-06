package com.coolfreeze23.headinajar.entity;

import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

/**
 * A player's head in its jar, set down in the world while the player walks around in their body.
 * Breaking it while they are linked kills them for real.
 */
public class HeadJarEntity extends Entity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(HeadJarEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> OWNER_NAME = SynchedEntityData.defineId(HeadJarEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<ItemStack> GOGGLES = SynchedEntityData.defineId(HeadJarEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> COMPACT = SynchedEntityData.defineId(HeadJarEntity.class, EntityDataSerializers.BOOLEAN);
    /** A botched cut put the head in upside down; it rights itself when the patient's view does. */
    private static final EntityDataAccessor<Boolean> UPSIDE_DOWN = SynchedEntityData.defineId(HeadJarEntity.class, EntityDataSerializers.BOOLEAN);
    /**
     * What the jar shows of its owner's life support, packed (shown, never saved): saline, charge and glass in percent
     * (7 bits each, from the bottom), then a bit while the saline is rising. Kept from the owner's own state.
     */
    private static final EntityDataAccessor<Integer> VITALS = SynchedEntityData.defineId(HeadJarEntity.class, EntityDataSerializers.INT);
    public static final int FULL_VITALS = 100 | 100 << 7 | 100 << 14;
    private int upsideDownTicks;
    public static final float MAX_HEALTH = 10;
    private float health = MAX_HEALTH;
    private int hurtTicks, heatTicks;
    /** The last knock was heat (fire, lava): a jar lost to it is announced as burned. */
    private boolean lastHeat;

    public HeadJarEntity(EntityType<? extends HeadJarEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, Optional.empty());
        builder.define(OWNER_NAME, "");
        builder.define(GOGGLES, ItemStack.EMPTY);
        builder.define(COMPACT, false);
        builder.define(UPSIDE_DOWN, false);
        builder.define(VITALS, FULL_VITALS);
    }

    /** Copies the owner's saline, charge and glass to what watchers see of this jar (sent only when it changes). */
    public void showVitals(com.coolfreeze23.headinajar.form.JarState state) {
        int before = entityData.get(VITALS);
        int saline = Math.round(100f * state.saline() / Math.max(1, state.maxSaline()));
        int charge = Math.round(100f * state.charge() / Math.max(1, state.chargeCapacity()));
        int glass = Math.round(100f * state.integrity() / Math.max(1, state.maxIntegrity()));
        boolean rising = saline > (before & 127);
        entityData.set(VITALS, saline | charge << 7 | glass << 14 | (rising ? 1 << 21 : 0) | before & REDUCED_BIT);
    }

    /** Sets what watchers see directly (the dev client's films; an owner who is online overwrites it). */
    public void showVitalsForFilm(int packed) {
        entityData.set(VITALS, packed);
    }

    /** The packed vitals (see {@link #VITALS}). */
    public int vitals() {
        return entityData.get(VITALS);
    }

    public void setOwner(UUID id, String name) {
        entityData.set(OWNER, Optional.of(id));
        entityData.set(OWNER_NAME, name);
    }

    public UUID ownerId() {
        return entityData.get(OWNER).orElse(null);
    }

    public String ownerName() {
        return entityData.get(OWNER_NAME);
    }

    /**
     * 0.8.4: the head is downsized (in a Reduced Jar), carried in the vitals' bit 22 so watchers learn it with no new
     * synced field (a 0.8.3 server never sets it).
     */
    public static final int REDUCED_BIT = 1 << 22;

    /** Whether the hitbox was last sized for a Reduced Jar (so a vitals update resizes only when that changes). */
    private boolean sizedReduced;

    public boolean reduced() {
        return (entityData.get(VITALS) & REDUCED_BIT) != 0;
    }

    public void setReduced(boolean reduced) {
        int v = entityData.get(VITALS);
        entityData.set(VITALS, reduced ? v | REDUCED_BIT : v & ~REDUCED_BIT);
        refreshDimensions();
    }

    /** The head is in a Compact Jar (head-sized). */
    public boolean compact() {
        return entityData.get(COMPACT);
    }

    public void setCompact(boolean compact) {
        entityData.set(COMPACT, compact);
        refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (COMPACT.equals(key) || VITALS.equals(key) && reduced() != sizedReduced) refreshDimensions();
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        sizedReduced = reduced();
        if (sizedReduced) return com.coolfreeze23.headinajar.form.FormEvents.REDUCED_SIZE;
        return compact() ? com.coolfreeze23.headinajar.form.FormEvents.COMPACT_SIZE : super.getDimensions(pose);
    }

    /** The head floats upside down in the jar (a botched cut), for this many ticks. */
    public boolean upsideDown() {
        return entityData.get(UPSIDE_DOWN);
    }

    public void setUpsideDown(int ticks) {
        upsideDownTicks = Math.max(0, ticks);
        entityData.set(UPSIDE_DOWN, upsideDownTicks > 0);
    }

    public ItemStack goggles() {
        return entityData.get(GOGGLES);
    }

    public void setGoggles(ItemStack goggles) {
        entityData.set(GOGGLES, goggles.copy());
    }

    public int hurtTicks() {
        return hurtTicks;
    }

    @Override
    protected Component getTypeName() {
        String name = ownerName();
        return name.isEmpty() ? super.getTypeName() : Component.translatable("entity.headinajar.head_jar.owned", name);
    }

    private ServerPlayer owner() {
        return ownerId() == null || level().getServer() == null ? null : level().getServer().getPlayerList().getPlayer(ownerId());
    }

    @Override
    public void tick() {
        super.tick();
        if (hurtTicks > 0) hurtTicks--;
        if (heatTicks > 0) heatTicks--;
        // glass doesn't catch fire: only what it stands in heats it
        if (!level().isClientSide && getRemainingFireTicks() > 0) clearFire();
        if (!level().isClientSide && upsideDownTicks > 0 && --upsideDownTicks == 0) entityData.set(UPSIDE_DOWN, false);
        if (!isNoGravity()) setDeltaMovement(getDeltaMovement().add(0, -0.04, 0));
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().multiply(0.6, 0.98, 0.6));
        if (onGround()) setDeltaMovement(getDeltaMovement().multiply(0.5, -0.5, 0.5));
        if (level().isClientSide || ownerId() == null || tickCount % 10 != 0 || level().getServer() == null) return;
        // the registry is the truth: a head that is no longer here (the player swapped into it) disappears
        HeadRegistry registry = HeadRegistry.get(level().getServer());
        HeadRegistry.Head head = registry.head(ownerId());
        if (head == null || head.where() != HeadRegistry.Where.ENTITY || !getUUID().equals(head.entity())) {
            discard();
            return;
        }
        registry.moveHead(ownerId(), getUUID(), HeadRegistry.Spot.of(this));
        // set down on a Charging Dock, the head charges like a jar standing on it
        ServerPlayer owner = owner();
        if (owner != null) com.coolfreeze23.headinajar.block.ChargingDockBlock.chargeHead(this, owner, 10);
        if (owner != null) showVitals(owner.getData(ModRegistry.JAR_STATE));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved()) return false;
        boolean bypass = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        // no player knocks a placed head, its owner included (a swing at your own head is a slip, not a plan): they are
        // told so, and the glass is untouched
        if (!bypass && source.getEntity() instanceof ServerPlayer hitter) {
            boolean own = hitter.getUUID().equals(ownerId());
            com.coolfreeze23.headinajar.feedback.Refusals.deny(hitter, com.coolfreeze23.headinajar.feedback.Refuser.at(this),
                    own ? "head.hit_own" : "head.hit_not_yours", own ? Component.translatable("item.headinajar.head_satchel") : ownerName());
            return false;
        }
        boolean heat = source.is(DamageTypeTags.IS_FIRE);
        if (!bypass && (isInvulnerableTo(source) || (heat ? heatTicks > 0 : hurtTicks > 0))) return false;
        if (!bypass && Config.get(Config.PROTECT_OFFLINE, true) && owner() == null) return false;
        ServerPlayer owner = owner();
        var state = owner == null ? null : owner.getData(ModRegistry.JAR_STATE);
        // the owner's Heat Shield keeps the jar cool wherever it stands, as it does the jar they are
        // (the owner is out in their body, so the module counts as fitted to this jar, and runs on its charge)
        if (heat && !bypass && state != null && state.fitted(com.coolfreeze23.headinajar.module.ModuleType.HEAT_SHIELD) && state.charge() > 0) return false;
        // heat cracks the glass a point a second, never faster: time to come and fetch it
        if (heat) heatTicks = 20;
        else hurtTicks = 10;
        lastHeat = heat;
        level().playSound(null, getX(), getY(), getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_KNOCK.get(), SoundSource.PLAYERS, 1, 1.2f);
        if (owner != null) {
            // the jar's glass is the owner's Jar Integrity
            state.setIntegrity(state.integrity() - (heat && !bypass ? 1 : (int) Math.ceil(amount)));
            if (state.integrity() <= 0) {
                shatter();
            } else {
                // its owner hears of every knock, with what is left and where to go
                int every = com.coolfreeze23.headinajar.form.JarPeril.EVERY;
                Object satchel = Component.translatable("item.headinajar.head_satchel");
                String why = heat ? "head.burning" : "head.hit";
                if (heat || state.integrity() <= com.coolfreeze23.headinajar.form.JarPeril.LOW) {
                    com.coolfreeze23.headinajar.feedback.Warnings.danger(owner, every, why, state.integrity(), state.maxIntegrity(), satchel);
                } else {
                    com.coolfreeze23.headinajar.feedback.Warnings.warn(owner, every, why, state.integrity(), state.maxIntegrity(), satchel);
                }
            }
        } else {
            health -= amount;
            if (health <= 0) shatter();
        }
        return true;
    }

    /** The jar breaks. If its owner is out walking their body, that is a real death ({@link #remove}). */
    private void shatter() {
        ServerLevel level = (ServerLevel) level();
        level.playSound(null, getX(), getY(), getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_SHATTER.get(), SoundSource.PLAYERS, 1.2f, 0.8f);
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GLASS)), getX(), getY() + 0.4, getZ(), 30, 0.25, 0.25, 0.25, 0.1);
        discard();
    }

    /**
     * However the head leaves the world for good (shattered, killed by command, fallen into the void), its record goes
     * with it, and an owner out walking their body dies for real. The mod's own moves (picking it up, swapping into it)
     * change the record first, so they are not read as a loss.
     */
    @Override
    public void remove(RemovalReason reason) {
        boolean lost = reason.shouldDestroy() && !level().isClientSide && !isRemoved();
        super.remove(reason);
        if (lost) lost();
    }

    private void lost() {
        UUID id = ownerId();
        if (id == null || level().getServer() == null) return;
        HeadRegistry registry = HeadRegistry.get(level().getServer());
        HeadRegistry.Head head = registry.head(id);
        if (head == null || head.where() != HeadRegistry.Where.ENTITY || !getUUID().equals(head.entity())) return;
        registry.setHead(id, null);
        ServerPlayer owner = owner();
        if (owner != null && owner.getData(ModRegistry.JAR_STATE).form() == Form.LINKED) {
            FormActions.REAL_DEATH.add(owner.getUUID());
            owner.hurt(com.coolfreeze23.headinajar.form.JarPeril.source(owner, lastHeat
                    ? com.coolfreeze23.headinajar.form.JarPeril.HEAD_BURNED : com.coolfreeze23.headinajar.form.JarPeril.HEAD_LOST, null, null), Float.MAX_VALUE);
            FormActions.REAL_DEATH.remove(owner.getUUID());
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.getUUID().equals(ownerId())) {
            if (level().isClientSide) return InteractionResult.PASS;
            return othersUse((ServerPlayer) player, player.getItemInHand(hand));
        }
        if (level().isClientSide) return InteractionResult.SUCCESS;
        ServerPlayer server = (ServerPlayer) player;
        ItemStack held = player.getItemInHand(hand);
        if (FormActions.fitGoggles(server, held, this, null)) {
            held.shrink(1);
            return InteractionResult.CONSUME;
        }
        boolean saline = held.is(ModRegistry.SALINE_BOTTLE.get()), patch = held.is(ModRegistry.GLASS_PATCH.get());
        if (saline || patch) {
            if (com.coolfreeze23.headinajar.form.LifeSupport.refill(server, player.getData(ModRegistry.JAR_STATE), held.getItem())) {
                held.consume(1, player);
                return InteractionResult.CONSUME;
            }
            // a full jar keeps the bottle (and stays where it is: picking it up is an empty hand's job)
            com.coolfreeze23.headinajar.feedback.Refusals.deny(server, saline ? "head.full" : "head.intact");
            return InteractionResult.FAIL;
        }
        if (FormActions.pickUpHead(server, this)) return InteractionResult.CONSUME;
        if (player.getData(ModRegistry.JAR_STATE).form() == Form.LINKED && !FormActions.hasSatchel(player)) {
            player.displayClientMessage(Component.translatable("message.headinajar.need_satchel"), true);
        }
        return InteractionResult.FAIL;
    }

    /**
     * Someone else's head. A player its owner trusts may top it up with saline or patch its glass (the owner must be
     * online: the jar's levels live with them); anything else is politely refused.
     */
    private InteractionResult othersUse(ServerPlayer player, ItemStack held) {
        ServerPlayer owner = owner();
        boolean saline = held.is(ModRegistry.SALINE_BOTTLE.get()), patch = held.is(ModRegistry.GLASS_PATCH.get());
        if ((saline || patch) && owner != null && HeadRegistry.get(owner.getServer()).trusts(ownerId(), player)) {
            var state = owner.getData(ModRegistry.JAR_STATE);
            if (saline && state.saline() < state.maxSaline()) {
                state.setSaline(state.saline() + 250);
                held.consume(1, player);
                FormActions.give(player, new ItemStack(Items.GLASS_BOTTLE));
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1, 1);
                return InteractionResult.CONSUME;
            }
            if (patch && state.integrity() < state.maxIntegrity()) {
                state.setIntegrity(state.integrity() + 5);
                held.consume(1, player);
                level().playSound(null, getX(), getY(), getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_PATCH.get(), SoundSource.PLAYERS, 1, 1.4f);
                return InteractionResult.CONSUME;
            }
            com.coolfreeze23.headinajar.feedback.Refusals.deny(player, saline ? "head.full" : "head.intact");
            return InteractionResult.FAIL;
        }
        com.coolfreeze23.headinajar.feedback.Refusals.deny(player, com.coolfreeze23.headinajar.feedback.Refuser.at(this), "head.not_yours", ownerName());
        return InteractionResult.FAIL;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) setOwner(tag.getUUID("Owner"), tag.getString("OwnerName"));
        setGoggles(ItemStack.parseOptional(registryAccess(), tag.getCompound("Goggles")));
        health = tag.contains("Health") ? tag.getFloat("Health") : MAX_HEALTH;
        setCompact(tag.getBoolean("Compact"));
        setReduced(tag.getBoolean("Reduced"));
        setUpsideDown(tag.getInt("UpsideDownTicks"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerId() != null) tag.putUUID("Owner", ownerId());
        tag.putString("OwnerName", ownerName());
        tag.put("Goggles", goggles().saveOptional(registryAccess()));
        tag.putFloat("Health", health);
        tag.putBoolean("Compact", compact());
        if (reduced()) tag.putBoolean("Reduced", true);
        if (upsideDownTicks > 0) tag.putInt("UpsideDownTicks", upsideDownTicks);
    }
}
