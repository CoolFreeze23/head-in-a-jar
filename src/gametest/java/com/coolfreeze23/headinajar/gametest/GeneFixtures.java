package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.Serum;
import net.minecraft.world.level.levelgen.LegacyRandomSource;

import java.util.Arrays;

final class GeneFixtures {
    private GeneFixtures() {
    }

    /** Control rejection and mutation checks without changing the other seeded rolls. */
    static LegacyRandomSource rolls(float roll) {
        return new LegacyRandomSource(1) {
            @Override
            public float nextFloat() {
                return roll;
            }
        };
    }

    static Serum serum(Gene... genes) {
        return serum(100, genes);
    }

    static Serum serum(int stability, Gene... genes) {
        return new Serum(Arrays.stream(genes).map(g -> new Serum.Entry(g, 1f)).toList(), stability);
    }
}
