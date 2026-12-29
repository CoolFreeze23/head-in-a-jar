package com.coolfreeze23.headinajar.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A body's stored serums and mutations. Successive serum copies of a gene contribute 100%, 50%,
 * then 25% of their individual potency. Later copies add nothing. Mutations and temporary grafts
 * contribute separately at full strength.
 */
public final class GeneSet {
    public static final Codec<GeneSet> CODEC = RecordCodecBuilder.create(i -> i.group(
            Serum.CODEC.listOf().optionalFieldOf("serums", List.of()).forGetter(s -> s.serums),
            Codec.STRING.listOf().optionalFieldOf("mutations", List.of()).forGetter(s -> s.mutations.stream().map(Gene::id).toList()),
            // Older saves start with zero fleece growth and white dye.
            Codec.INT.optionalFieldOf("fleece", 0).forGetter(s -> s.fleece),
            Codec.INT.optionalFieldOf("fleece_colour", 0).forGetter(s -> s.fleeceColour),
            // Patina counts unhurt ticks. Omit zero to preserve the older save and sync format.
            Codec.INT.optionalFieldOf("patina", 0).forGetter(s -> s.patina)
    ).apply(i, (serums, mutations, fleece, colour, patina) -> {
        GeneSet set = new GeneSet();
        set.serums.addAll(serums);
        set.fleece = fleece;
        set.fleeceColour = colour;
        set.patina = patina;
        // an unknown gene id (renamed or removed in a later version) is skipped, not fatal
        mutations.forEach(m -> {
            Gene gene = Gene.byId(m);
            if (gene != null) set.mutations.add(gene);
        });
        return set;
    }));

    public final List<Serum> serums = new ArrayList<>();
    public final List<Gene> mutations = new ArrayList<>();
    /** A gene grafted for a while (the Chimera's Graft): it works at full strength, takes no port and is never saved. */
    public Gene graft;
    /** Fleece: ticks of regrowth (fleeced from {@link GeneNumbers#FLEECE_REGROW}) and the fleece's dye colour id. */
    public int fleece, fleeceColour;
    /** Patina: ticks gone unhurt while carrying it (a level a day, {@link CopperGenes}); any damage sets it to 0. */
    public int patina;
    private Map<Gene, Float> cache;
    private List<Gene> activeGenes;

    /** Whether a Fleece carrier's fleece has grown (the gene itself is asked separately). */
    public boolean fleeced() {
        return fleece >= GeneNumbers.FLEECE_REGROW;
    }

    public boolean isEmpty() {
        return serums.isEmpty() && mutations.isEmpty();
    }

    /** Timed grafts participate in gameplay, but never consume ports or persist as serum. */
    public boolean effective() {
        return graft != null || !isEmpty();
    }

    List<Gene> activeGenes() {
        if (activeGenes == null) {
            // strengths is an EnumMap, so the ability key order remains declaration order.
            List<Gene> out = new ArrayList<>();
            strengths().forEach((gene, strength) -> {
                if (gene.active && strength >= 0.5f) out.add(gene);
            });
            activeGenes = List.copyOf(out);
        }
        return activeGenes;
    }

    public void clear() {
        serums.clear();
        mutations.clear();
        fleece = 0;
        fleeceColour = 0;
        patina = 0;
        changed();
    }

    public void changed() {
        cache = null;
        activeGenes = null;
    }

    public void copyFrom(GeneSet other) {
        serums.clear();
        serums.addAll(other.serums);
        mutations.clear();
        mutations.addAll(other.mutations);
        fleece = other.fleece;
        fleeceColour = other.fleeceColour;
        patina = other.patina;
        changed();
    }

    /** Each gene's working strength (0-1+), after stacking. */
    public Map<Gene, Float> strengths() {
        if (cache != null) return cache;
        Map<Gene, Integer> copies = new EnumMap<>(Gene.class);
        Map<Gene, Float> out = new EnumMap<>(Gene.class);
        for (Serum serum : serums) {
            for (Serum.Entry e : serum.genes()) {
                int n = copies.merge(e.gene(), 1, Integer::sum);
                float factor = n == 1 ? 1f : n == 2 ? 0.5f : n == 3 ? 0.25f : 0f;
                out.merge(e.gene(), e.potency() * factor, Float::sum);
            }
        }
        for (Gene m : mutations) out.merge(m, 1f, Float::sum);
        if (graft != null) out.merge(graft, 1f, Float::sum);
        cache = out;
        return out;
    }

    public float strength(Gene gene) {
        return strengths().getOrDefault(gene, 0f);
    }

    public boolean has(Gene gene) {
        return strength(gene) >= 0.5f;
    }

    public int load() {
        return serums.stream().mapToInt(Serum::load).sum();
    }
}
