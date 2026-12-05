package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.fx.GeneSounds;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.GeneEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.3, Cloud Nine (3.6), the happy ghast's gene: passive, load 3, for a body, a host or a mecha. In the happy ghast's
 * own healing weather ({@link Airship#healingWeather}: the cloud band, or rain or snow falling at its block under open
 * sky, as 26.2's {@code HappyGhast} heals) it regenerates 1 health every {@value #MECHA_EVERY} ticks in a mecha and
 * every {@value #BODY_EVERY} in a body or host (the genes' 70%). Its shoulders or hull steam the while (vanilla's
 * cloud puffs, sent by the server; more at each heal); and every {@value #HUM_EVERY} ticks the carrier hums the company jingle (the cost,
 * {@code gene.quirk.hum}), at a pitch its UUID picks, so a squad caught in the rain hums in rough chords.
 */
public final class CloudNine {
    public static final int MECHA_EVERY = 40, BODY_EVERY = 60, HUM_EVERY = 400;
    /**
     * Between heals, a puff of steam this often; a lingering wisp this often off a mecha's hull, and off a body or host
     * (0.8.3 client pass: one wisp every 20 ticks read as a few grey specks over a Hopper at five blocks in the rain; a
     * steady column reads).
     */
    public static final int STEAM_EVERY = 10, MECHA_WISP_EVERY = 4, BODY_WISP_EVERY = 10;
    /** The hum's pitches: six steps of a C major chord around the file's own C (semitones). */
    static final int[] STEPS = {-5, -3, 0, 2, 4, 7};

    /** Tests: every hum ("entity id|pitch"), newest last (at most 64). */
    public static final List<String> HUMS = new CopyOnWriteArrayList<>();

    private CloudNine() {
    }

    /** Every server tick of a gene carrier (from {@code GeneEffects}). */
    public static void tick(LivingEntity e, ServerLevel level) {
        if (!GeneEffects.has(e, Gene.CLOUD_NINE) || !e.isAlive() || !Airship.healingWeather(e)) return;
        int t = e.tickCount + Math.floorMod(e.getId() * 7, HUM_EVERY);
        int every = e instanceof MechaEntity ? MECHA_EVERY : BODY_EVERY;
        boolean mecha = e instanceof MechaEntity;
        if (t % every == 0) {
            if (e.getHealth() < e.getMaxHealth()) e.heal(1);
            steam(e, level, mecha ? 10 : 5);
        } else if (t % STEAM_EVERY == 0) {
            steam(e, level, mecha ? 3 : 2);
        }
        // a thin column that drifts up and lingers: the steam reads from across a field
        if (t % (mecha ? MECHA_WISP_EVERY : BODY_WISP_EVERY) == 0) wisp(e, level);
        if (t % HUM_EVERY == 0) hum(e, level);
    }

    /** A dried ghast spun in the Centrifuge gives a happy ghast DNA Fraction of this quality (and no Plasma Vial). */
    public static final int DRIED_QUALITY = 50;
    /** How far the Centrifuge's "It rehydrates slightly." is heard. */
    static final double HEARD = 8;

    /** A dried ghast has been spun: everyone near the Centrifuge is told. */
    public static void spun(ServerLevel level, net.minecraft.core.BlockPos pos) {
        var at = net.minecraft.world.phys.Vec3.atCenterOf(pos);
        for (var p : level.players()) {
            if (p.distanceToSqr(at) <= HEARD * HEARD) p.displayClientMessage(com.coolfreeze23.headinajar.supplier.Lines.of("message.headinajar.cloud_nine.spun"), true);
        }
    }

    /** A ghastling's sample: half the quality ("Small, and mostly air."). Returns the quality to give. */
    public static int ghastling(LivingEntity target, int quality) {
        return Airship.isGhastling(target) ? Math.max(1, quality / 2) : quality;
    }

    /**
     * Steam off the top of the carrier (its shoulders, or a mecha's hull): {@code n} puffs of vanilla's cloud, each
     * rising slowly from a point spread over its top, so it reads from across a field in the rain; a few at each heal,
     * one or two every {@value #STEAM_EVERY} ticks between.
     */
    static void steam(LivingEntity e, ServerLevel level, int n) {
        double w = e.getBbWidth() * 0.4, top = e.getY() + e.getBbHeight() * 0.9;
        for (int i = 0; i < n; i++) {
            double x = e.getX() + (level.random.nextDouble() * 2 - 1) * w, z = e.getZ() + (level.random.nextDouble() * 2 - 1) * w;
            // count 0: the three numbers are the puff's own drift (up, a little sideways), not a spread
            level.sendParticles(ParticleTypes.CLOUD, x, top, z, 0, (level.random.nextDouble() - 0.5) * 0.02, 0.06 + level.random.nextDouble() * 0.03,
                    (level.random.nextDouble() - 0.5) * 0.02, 1);
        }
    }

    /** A lingering wisp (vanilla's campfire smoke, rising slowly) off the carrier's top. */
    static void wisp(LivingEntity e, ServerLevel level) {
        double w = e.getBbWidth() * 0.3;
        double x = e.getX() + (level.random.nextDouble() * 2 - 1) * w, z = e.getZ() + (level.random.nextDouble() * 2 - 1) * w;
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, e.getY() + e.getBbHeight() * 0.95, z, 0, 0, 0.04, 0, 1);
    }

    /** The carrier's pitch, from its UUID: one of {@link #STEPS}. */
    public static float pitch(UUID id) {
        int step = STEPS[Math.floorMod(id.hashCode(), STEPS.length)];
        return (float) Math.pow(2, step / 12.0);
    }

    /** The hum, heard by everyone within 16. */
    static void hum(LivingEntity e, ServerLevel level) {
        float p = pitch(e.getUUID());
        level.playSound(null, e.getX(), e.getY(), e.getZ(), GeneSounds.HUM.get(), e.getSoundSource(), 1, p);
        HUMS.add(e.getId() + "|" + p);
        while (HUMS.size() > 64) HUMS.remove(0);
    }
}
