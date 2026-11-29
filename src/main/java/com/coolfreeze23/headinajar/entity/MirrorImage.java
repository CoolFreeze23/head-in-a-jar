package com.coolfreeze23.headinajar.entity;

import com.coolfreeze23.headinajar.genetics.GeneNumbers;
import com.coolfreeze23.headinajar.genetics.MirrorImages;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * Mirror Image (0.8.2, the illusioner's gene, read from a fossil): a decoy of the body that carries the gene, standing
 * beside it for five seconds. It has no mind of its own; hostiles that had the body in mind turn on it instead. It is
 * drawn as its source, live, wherever it stands (the client draws the source's own model here), is never saved, and
 * vanishes at the first touch. When the decoys go, their pilot sees double for a second (the gene's cost, client side).
 */
public class MirrorImage extends LivingEntity {
    private static final EntityDataAccessor<Integer> SOURCE = SynchedEntityData.defineId(MirrorImage.class, EntityDataSerializers.INT);
    private int life = GeneNumbers.MIRROR_TICKS;

    public MirrorImage(EntityType<? extends MirrorImage> type, Level level) {
        super(type, level);
        noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SOURCE, -1);
    }

    /** The body this is an image of. */
    public void setSource(Entity source) {
        entityData.set(SOURCE, source.getId());
        refreshDimensions();
    }

    @Nullable
    public Entity source() {
        int id = entityData == null ? -1 : entityData.get(SOURCE);
        return id < 0 ? null : level().getEntity(id);
    }

    /** Ticks left. */
    public int life() {
        return life;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SOURCE.equals(key)) refreshDimensions();
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        Entity source = level() == null ? null : source();
        return source == null || source instanceof MirrorImage ? super.getDefaultDimensions(pose) : source.getDimensions(source.getPose());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        Entity source = source();
        if (--life <= 0 || source == null || !source.isAlive() || source.level() != level) vanish(level);
    }

    /** Gone in a puff, as an illusion should go. */
    public void vanish(ServerLevel level) {
        if (isRemoved()) return;
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + getBbHeight() / 2, getZ(), 12, getBbWidth() / 3, getBbHeight() / 3, getBbWidth() / 3, 0.02);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.NEUTRAL, 0.6f, 1.3f);
        MirrorImages.gone(this);
        discard();
    }

    /** A copy that is touched vanishes: the blow lands on nothing. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level() instanceof ServerLevel level && !isRemoved() && !isInvulnerableTo(source)) {
            vanish(level);
            return true;
        }
        return false;
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        // the cost: its pilot sees double for a moment
        com.coolfreeze23.headinajar.client.genes.DoubleVision.imageGone(this);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isAffectedByPotions() {
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return NonNullList.withSize(4, ItemStack.EMPTY);
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
}
