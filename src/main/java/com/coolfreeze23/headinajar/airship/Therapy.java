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
import net.minecraft.world.level.block.Block;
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
        boolean power = cradle.energy().getEnergyStored() > 0, wet = cradle.saline().getFluidAmount() >= STAGE_SALINE;
        if (!power || !wet) {
            String why = !power && !wet ? "cradle.starved" : !power ? "cradle.unpowered" : "cradle.ghast_dry";
            Refusals.deny(player, at, why, Component.translatable("block.headinajar.galvanic_pile"), Component.translatable("item.headinajar.saline_bottle"));
            return;
        }
        cradle.admit(stack, player.getUUID(), player.getGameProfile().getName());
        stack.consume(1, player);
        ServerLevel level = player.serverLevel();
        BlockPos pos = cradle.getBlockPos();
        level.playSound(null, pos, sound("block.dried_ghast.place_in_water", SoundEvents.BOTTLE_EMPTY), SoundSource.BLOCKS, 1, 1);
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6f, 0.8f);
        player.displayClientMessage(Lines.of("message.headinajar.therapy.admitted"), true);
    }

    /** Every second while a dried ghast is in therapy: this stage's saline, then the power, then the time. */
    public static void tick(ServerLevel level, LifeSupportCradleBlockEntity cradle) {
        int stage = cradle.ghastStage(), ticks = cradle.stageTicks();
        boolean fed = cradle.stageFed();
        if (!fed) {
            if (cradle.saline().getFluidAmount() < STAGE_SALINE) return;
            cradle.saline().drain(STAGE_SALINE, IFluidHandler.FluidAction.EXECUTE);
            fed = true;
        }
        if (cradle.energy().getEnergyStored() < FE_PER_SECOND) {
            cradle.therapy(stage, ticks, fed);
            return;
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
        hatch(level, cradle);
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
        cradle.therapy(0, 0, false);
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
        level.addFreshEntity(baby);
        level.playSound(null, baby, sound("entity.ghastling.spawn", SoundEvents.BUBBLE_COLUMN_BUBBLE_POP), SoundSource.BLOCKS, 1, 1);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, at.x, at.y + 0.3, at.z, 16, 0.3, 0.2, 0.3, 0);
        var f = Graduates.born(level, baby, Tears.donation(patient), by == null ? new java.util.UUID(0, 0) : by, byName, "cradle");
        Fx.send(level, Fx.of(Fx.GHAST_HATCH, at, null, -1, baby.getId(), 0));
        HATCHED.add(f == null ? "?" : com.coolfreeze23.headinajar.staff.Staff.number(f.number));
        ServerPlayer boss = by == null ? null : level.getServer().getPlayerList().getPlayer(by);
        if (boss != null && boss.distanceToSqr(at) < 64 * 64) boss.displayClientMessage(Lines.of("message.headinajar.therapy.hatched"), true);
        return baby;
    }

    /** A player uses a Cradle with a dried ghast in it: how far along it is, or what it lacks. */
    public static void status(ServerPlayer player, LifeSupportCradleBlockEntity cradle) {
        boolean power = cradle.energy().getEnergyStored() > 0, dry = !cradle.stageFed() && cradle.saline().getFluidAmount() < STAGE_SALINE;
        if (!power || dry) {
            String why = !power && dry ? "cradle.starved" : !power ? "cradle.unpowered" : "cradle.ghast_dry";
            Refusals.deny(player, Refuser.at(cradle), why, Component.translatable("block.headinajar.galvanic_pile"), Component.translatable("item.headinajar.saline_bottle"));
            return;
        }
        player.displayClientMessage(Lines.of("message.headinajar.therapy.stage", cradle.ghastStage(), STAGES), true);
    }

    /** The Cradle is broken mid-therapy: the dried ghast drops as it came in (fresh: the item carries no stage). */
    public static void interrupted(ServerLevel level, LifeSupportCradleBlockEntity cradle) {
        if (!cradle.inTherapy()) return;
        ItemStack patient = cradle.patient().isEmpty() ? Airship.driedGhast().map(b -> new ItemStack(b.asItem())).orElse(ItemStack.EMPTY) : cradle.patient().copy();
        cradle.therapy(0, 0, false);
        if (!patient.isEmpty()) Block.popResource(level, cradle.getBlockPos(), patient);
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
