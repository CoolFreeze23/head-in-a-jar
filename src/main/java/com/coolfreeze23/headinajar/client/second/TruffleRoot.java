package com.coolfreeze23.headinajar.client.second;

import com.coolfreeze23.headinajar.fx.Fx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 0.8.2: a truffle pig's rooting, so that it reads on film. Each stroke ({@link Fx#ROOT}, every think while it roots)
 * dips the jar on the pig's collar forward and down and back up, and kicks a burst of the spot's soil into the air; a
 * pig standing still with its jar over its snout otherwise shows nothing of the work.
 */
public final class TruffleRoot {
    /** One stroke, down and up, in ticks (a worker thinks every 10). */
    static final float STROKE = 10f;
    /** How far the jar goes at the bottom of a stroke: down, forward (blocks) and tipped forward (degrees). */
    static final float DROP = 0.22f, REACH = 0.16f, PITCH = 28f;
    private static final int BURST = 12;
    /** The client tick each pig's last stroke began. */
    private static final Map<Entity, Long> STARTED = new WeakHashMap<>();

    private TruffleRoot() {
    }

    public static void stroke(Fx fx) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity pig = level.getEntity(fx.entityA());
        if (pig != null) STARTED.put(pig, level.getGameTime());
        BlockPos spot = BlockPos.containing(fx.a()).below();
        BlockState soil = level.getBlockState(spot);
        if (soil.isAir()) return;
        RandomSource r = level.random;
        BlockParticleOption dirt = new BlockParticleOption(ParticleTypes.BLOCK, soil);
        for (int i = 0; i < BURST; i++) {
            double a = r.nextDouble() * Math.PI * 2, out = 0.04 + r.nextDouble() * 0.08;
            level.addParticle(dirt, fx.a().x + Math.cos(a) * 0.15, fx.a().y + 0.05, fx.a().z + Math.sin(a) * 0.15,
                    Math.cos(a) * out, 0.18 + r.nextDouble() * 0.16, Math.sin(a) * out);
        }
    }

    /** How far through its dip the jar is (0 at rest, 1 at the bottom of a stroke). */
    static float dip(Entity host, float pt) {
        Long at = STARTED.get(host);
        if (at == null || host.level() == null) return 0;
        float t = host.level().getGameTime() - at + pt;
        if (t < 0 || t >= STROKE) return 0;
        return Mth.sin(Mth.PI * t / STROKE);
    }
}
