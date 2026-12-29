package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.client.fx.SoundLoops;
import com.coolfreeze23.headinajar.fx.FxSounds;
import com.coolfreeze23.headinajar.fx.HouseSounds;
import com.coolfreeze23.headinajar.machine.MachineSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Supplier;

/**
 * Dev-only sound test. Request several machine loops in a ring four blocks from the player and ten
 * identical Centrifuge loops in a row, 0.4 blocks apart. The {@code loops} command reports how many
 * loops play and how many are audible. No machines need to be placed.
 */
final class LoopProbe {
    private static final List<Supplier<SoundEvent>> KINDS = List.of(MachineSounds.MIXER_PADDLE::get, MachineSounds.PRINTER_WHIRR::get,
            MachineSounds.ARRAY_STEAM::get, MachineSounds.TESLA_HUM::get, MachineSounds.JAMMER_WHIRR::get, FxSounds.TESLA_ARC::get,
            FxSounds.TK_HOLD::get, HouseSounds.DRIVE::get, HouseSounds.ROLL::get, HouseSounds.PROPELLER::get);
    static int ticksLeft, kinds;

    static void start(int kinds, int ticks) {
        LoopProbe.kinds = Math.min(kinds, KINDS.size());
        ticksLeft = ticks;
    }

    static void tick() {
        var mc = Minecraft.getInstance();
        if (ticksLeft <= 0 || mc.player == null) return;
        ticksLeft--;
        Vec3 c = mc.player.position();
        for (int i = 0; i < kinds; i++) {
            double a = 2 * Math.PI * i / kinds;
            SoundLoops.want("probe" + i, KINDS.get(i).get(), SoundSource.BLOCKS, c.add(4 * Math.cos(a), 1, 4 * Math.sin(a)), 1, 1);
        }
        for (int i = 0; i < 10; i++) {
            SoundLoops.want("probe_centrifuge" + i, MachineSounds.CENTRIFUGE_WHINE.get(), SoundSource.BLOCKS, c.add(-2 + 0.4 * i, 1, 6), 0.6f, 1.1f);
        }
    }

    private LoopProbe() {
    }
}
