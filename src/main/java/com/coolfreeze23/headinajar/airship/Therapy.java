package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.block.LifeSupportCradleBlock;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.3, Rehydration Therapy (the Graduate Scheme, 3.5). Use a dried ghast on a powered Life Support Cradle with no head
 * in it and saline in its tank: it takes the seat. Saline hydrates four times as fast as water: vanilla's dried ghast
 * takes 5,000 ticks a stage, the Cradle {@value #STAGE_TICKS}, drawing {@value #STAGE_SALINE} mB as each of the four
 * stages starts and its usual power while it works. Out of water a placed dried ghast dries back a stage, so the Cradle
 * holds the stage itself (the item carries none). At the end of the fourth stage the ghastling floats up out of the
 * seat, already on file (Work Experience, {@link Graduates#born}), and every client draws the blanket flung off
 * ({@code Fx.GHAST_HATCH}). Breaking the Cradle mid-therapy drops the dried ghast as it came in, donation and all.
 * The stage is synced as {@code GhastStage} for the Cradle's renderer.
 */
public final class Therapy {
    /** Ticks a stage takes in saline (vanilla's 5,000 in water, four times as fast), and the saline each stage draws. */
    public static final int STAGE_TICKS = 1250, STAGE_SALINE = 100;
    /** Four stages, as vanilla's four hydration levels. */
    public static final int STAGES = 4;
    /** FE a therapy takes every second (as the Cradle's upkeep of a docked head). */
    public static final int FE_PER_SECOND = 100;
    /** How far the line "Therapy interrupted" is heard. */
    static final double HEARD = 8;

    /** Tests: every ghastling out of a Cradle ("number"), newest last. */
    public static final List<String> HATCHED = new CopyOnWriteArrayList<>();

    private Therapy() {
    }

    /** A player uses a dried ghast on a Cradle: admitted, or refused with what is wrong. */
    public static void admit(ServerPlayer player, LifeSupportCradleBlockEntity cradle, ItemStack stack) {
        Refuser at = Refuser.at(cradle);
        if (cradle.inTherapy()) {
            Refusals.deny(player, at, "cradle.ghast_busy");
            return;
        }
        if (!cradle.isEmpty()) {
            Refusals.deny(player, at, "cradle.ghast_head", Component.literal(cradle.ownerName()));
            return;
        }
        if (!ready(player, cradle)) return;
        cradle.admit(stack, player.getUUID(), player.getGameProfile().getName());
        stack.consume(1, player);
        ServerLevel level = player.serverLevel();
        BlockPos pos = cradle.getBlockPos();
        level.playSound(null, pos, sound("block.dried_ghast.place_in_water", SoundEvents.BOTTLE_EMPTY), SoundSource.BLOCKS, 1, 1);
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6f, 0.8f);
        player.displayClientMessage(Lines.of("message.headinajar.therapy.admitted"), true);
    }

    /**
     * 0.8.4: a player uses a downsized creature's jarred head on a Cradle: admitted for Rehydration (the same four stages,
     * saline and power as a dried ghast's), or refused with what is wrong. A head at its full size is refused.
     */
    public static void admitHead(ServerPlayer player, LifeSupportCradleBlockEntity cradle, ItemStack stack) {
        Refuser at = Refuser.at(cradle);
        if (com.coolfreeze23.headinajar.form.BigHeads.reduced(stack)) {
            // 0.8.4: reduced on intake, which is final
            Refusals.deny(player, at, "therapy.intake");
            return;
        }
        if (!com.coolfreeze23.headinajar.form.Downsizing.reduced(stack)) {
            Refusals.deny(player, at, "therapy.full_size");
            return;
        }
        if (cradle.inTherapy()) {
            Refusals.deny(player, at, "cradle.ghast_busy");
            return;
        }
        if (!cradle.isEmpty()) {
            Refusals.deny(player, at, "cradle.ghast_head", Component.literal(cradle.ownerName()));
            return;
        }
        if (!ready(player, cradle)) return;
        cradle.admitHead(stack, player.getUUID(), player.getGameProfile().getName());
        stack.consume(1, player);
        admitted(player, cradle);
    }

    /**
     * 0.8.4: the owner of a downsized head docked in a Cradle asks for Rehydration (sneaking, they use the Cradle). Only
     * the owner: anyone else is told the head must ask in person. Returns false when the docked head is not downsized
     * (the Cradle does what it always did).
     */
    public static boolean admitOwn(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        if (cradle.isEmpty() || !cradle.reduced()) return false;
        Refuser at = Refuser.at(cradle);
        if (!player.getUUID().equals(cradle.owner())) {
            Refusals.deny(player, at, "therapy.not_yours");
            return true;
        }
        if (!ready(player, cradle)) return true;
        cradle.admitHead(ItemStack.EMPTY, player.getUUID(), player.getGameProfile().getName());
        admitted(player, cradle);
        return true;
    }

    /** Power and this stage's saline, or the refusal that says which is missing. */
    private static boolean ready(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        boolean power = cradle.energy().getEnergyStored() >= FE_PER_SECOND;
        boolean wet = cradle.stageFed() || cradle.saline().getFluidAmount() >= STAGE_SALINE;
        if (power && wet) return true;
        if (!power && wet) return Refusals.deny(player, Refuser.at(cradle), "cradle.therapy_power", FE_PER_SECOND);
        return Refusals.deny(player, Refuser.at(cradle), power ? "cradle.ghast_dry" : "cradle.starved",
                Component.translatable("block.headinajar.galvanic_pile"), Component.translatable("item.headinajar.saline_bottle"));
    }

    /** A head is in: the bottle's glug and the line. */
    private static void admitted(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        BlockPos pos = cradle.getBlockPos();
        player.serverLevel().playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1, 1);
        player.serverLevel().playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6f, 0.8f);
        player.displayClientMessage(Lines.of("message.headinajar.therapy.head_admitted"), true);
    }

    /** Every second while something is in therapy: this stage's saline, then the power, then the time. */
    public static void tick(ServerLevel level, LifeSupportCradleBlockEntity cradle) {
        int stage = cradle.therapyStage(), ticks = cradle.stageTicks();
        if (stage == 0 || cradle.delivering() || unavailable(cradle)) return;
        // A completed last stage survives an entity-join veto, including across a save.
        if (stage < STAGES || ticks < STAGE_TICKS) {
            if (cradle.energy().getEnergyStored() < FE_PER_SECOND) return;
            boolean fed = cradle.stageFed();
            if (!fed) {
                if (cradle.saline().getFluidAmount() < STAGE_SALINE) return;
                cradle.saline().drain(STAGE_SALINE, IFluidHandler.FluidAction.EXECUTE);
                fed = true;
            }
            cradle.energy().set(cradle.energy().getEnergyStored() - FE_PER_SECOND);
            ticks += 20;
            if (ticks < STAGE_TICKS) {
                cradle.therapy(stage, ticks, fed);
                return;
            }
            if (stage < STAGES) {
                cradle.therapy(stage + 1, 0, false);
                level.playSound(null, cradle.getBlockPos(), sound("block.dried_ghast.transition", SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT), SoundSource.BLOCKS, 1, 1);
                BlockPos p = cradle.getBlockPos();
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5, 12, 0.25, 0.1, 0.25, 0.05);
                return;
            }
            cradle.therapy(STAGES, STAGE_TICKS, true);
        }
        if (cradle.headKind() != LifeSupportCradleBlockEntity.HEAD_NONE) rehydrated(level, cradle);
        else hatch(level, cradle);
    }

    /** Tests: every head rehydrated in a Cradle ("own" for a player's own), newest last. */
    public static final List<String> REHYDRATED = new CopyOnWriteArrayList<>();

    /**
     * 0.8.4: the last stage is done for a downsized head. A creature's comes out at full size in a Life Support Jar,
     * set out at the seat (where a ghastling leaves); a player's own is full size again where it is docked (its owner is
     * online: the own-head therapy only goes on while they are). Returns the creature's head, or empty.
     */
    public static ItemStack rehydrated(ServerLevel level, LifeSupportCradleBlockEntity cradle) {
        int kind = cradle.headKind();
        ItemStack patient = cradle.patient().copy();
        java.util.UUID by = cradle.admitter();
        if (!cradle.inTherapy() || cradle.delivering() || kind == LifeSupportCradleBlockEntity.HEAD_NONE || unavailable(cradle)) return ItemStack.EMPTY;
        Vec3 at = seat(cradle);
        ServerPlayer told;
        ItemStack out = ItemStack.EMPTY;
        if (kind == LifeSupportCradleBlockEntity.HEAD_OWN) {
            cradle.therapy(0, 0, false);
            told = cradle.owner() == null ? null : level.getServer().getPlayerList().getPlayer(cradle.owner());
            if (told != null) com.coolfreeze23.headinajar.form.Downsizing.rehydrate(told);
            cradle.setReduced(false);
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) REHYDRATED.add("own");
        } else {
            out = com.coolfreeze23.headinajar.form.Downsizing.rehydrate(patient, level);
            net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(level, at.x, at.y, at.z, out.copy());
            item.setDeltaMovement(0, 0.15, 0);
            item.setDefaultPickUpDelay();
            if (!cradle.deliverPatient(level, item)) return ItemStack.EMPTY;
            told = by == null ? null : level.getServer().getPlayerList().getPlayer(by);
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) REHYDRATED.add(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(
                    java.util.Objects.requireNonNullElse(com.coolfreeze23.headinajar.item.JarredHeadItem.type(out), net.minecraft.world.entity.EntityType.PIG)).getPath());
        }
        level.playSound(null, cradle.getBlockPos(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1, 1.2f);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, at.x, at.y + 0.5, at.z, 16, 0.25, 0.2, 0.25, 0);
        if (told != null && told.distanceToSqr(at) < 64 * 64) told.displayClientMessage(Lines.of("message.headinajar.therapy.rehydrated"), true);
        return out;
    }

    /** The seat of a Cradle, where a head's jar sits: what is in therapy comes out of here. */
    public static Vec3 seat(LifeSupportCradleBlockEntity cradle) {
        return TallMachine.local(cradle.getBlockPos(), cradle.getBlockState(), 0, 6, -1);
    }

    /** The last stage is done: the ghastling floats up out of the seat, on file, a little damp. Returns it, or null. */
    public static Mob hatch(ServerLevel level, LifeSupportCradleBlockEntity cradle) {
        ItemStack patient = cradle.patient().copy();
        java.util.UUID by = cradle.admitter();
        String byName = cradle.admitterName();
        if (cradle.ghastStage() == 0 || cradle.delivering() || unavailable(cradle)) return null;
        Entity e = Airship.happyGhastType().map(t -> t.create(level)).orElse(null);
        if (!(e instanceof Mob baby)) return null;
        if (baby instanceof AgeableMob young) young.setBaby(true);
        Vec3 at = seat(cradle);
        BlockState state = cradle.getBlockState();
        Direction facing = state.hasProperty(LifeSupportCradleBlock.FACING) ? state.getValue(LifeSupportCradleBlock.FACING) : Direction.NORTH;
        float yaw = facing.toYRot();
        baby.moveTo(at.x, at.y, at.z, yaw, 0);
        baby.setYHeadRot(yaw);
        baby.setYBodyRot(yaw);
        baby.setDeltaMovement(0, 0.25, 0);
        if (!cradle.deliverPatient(level, baby)) return null;
        level.playSound(null, baby, sound("entity.ghastling.spawn", SoundEvents.BUBBLE_COLUMN_BUBBLE_POP), SoundSource.BLOCKS, 1, 1);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, at.x, at.y + 0.3, at.z, 16, 0.3, 0.2, 0.3, 0);
        var f = Graduates.born(level, baby, Tears.donation(patient), by == null ? new java.util.UUID(0, 0) : by, byName, "cradle");
        Fx.send(level, Fx.of(Fx.GHAST_HATCH, at, null, -1, baby.getId(), 0));
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) HATCHED.add(f == null ? "?" : com.coolfreeze23.headinajar.staff.Staff.number(f.number));
        ServerPlayer boss = by == null ? null : level.getServer().getPlayerList().getPlayer(by);
        if (boss != null && boss.distanceToSqr(at) < 64 * 64) boss.displayClientMessage(Lines.of("message.headinajar.therapy.hatched"), true);
        return baby;
    }

    /** A player uses a Cradle with a dried ghast in it: how far along it is, or what it lacks. */
    private static boolean unavailable(LifeSupportCradleBlockEntity cradle) {
        return cradle.headKind() != LifeSupportCradleBlockEntity.HEAD_OWN && (cradle.patient().isEmpty()
                || cradle.ghastStage() > 0 && Airship.happyGhastType().isEmpty());
    }

    public static void status(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        if (unavailable(cradle) || cradle.therapyStage() == STAGES && cradle.stageTicks() >= STAGE_TICKS) {
            player.displayClientMessage(Lines.of("message.headinajar.therapy.waiting"), true);
            return;
        }
        if (!ready(player, cradle)) return;
        player.displayClientMessage(Lines.of("message.headinajar.therapy.stage", cradle.therapyStage(), STAGES), true);
    }

    /**
     * The Cradle is broken mid-therapy: the dried ghast drops as it came in (fresh: the item carries no stage); 0.8.4: a
     * creature's head drops as it came in (still downsized), and an owner's own head is set down by the Cradle's own
     * eject, still downsized (nothing to drop here).
     */
    public static void interrupted(ServerLevel level, LifeSupportCradleBlockEntity cradle) {
        if (!cradle.inTherapy() || cradle.delivering()) return;
        if (cradle.headKind() == LifeSupportCradleBlockEntity.HEAD_OWN) {
            cradle.therapy(0, 0, false);
            return;
        }
        BlockPos pos = cradle.getBlockPos();
        ItemStack patient = cradle.patient().copy();
        if (cradle.unresolvedPatient() != null) {
            com.coolfreeze23.headinajar.item.RecoveryDrops.defer(level, pos, cradle.unresolvedPatient());
        }
        cradle.therapy(0, 0, false);
        if (!patient.isEmpty() && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) {
            var drop = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, patient);
            drop.setDefaultPickUpDelay();
            if (!level.addFreshEntity(drop)) com.coolfreeze23.headinajar.item.RecoveryDrops.defer(level, pos, patient);
        }
        Vec3 at = Vec3.atCenterOf(cradle.getBlockPos());
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(at) <= HEARD * HEARD) p.displayClientMessage(Lines.of("message.headinajar.therapy.interrupted"), true);
        }
    }

    /** A sound by id (the supplier's), or a stand-in when it is not registered. */
    static SoundEvent sound(String id, SoundEvent fallback) {
        return BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.withDefaultNamespace(id)).orElse(fallback);
    }

    /** What the saline tank must be filled with, for tests. */
    static boolean saline(net.neoforged.neoforge.fluids.FluidStack f) {
        return f.getFluid().isSame(ModFluids.SALINE.source.get());
    }
}
