package com.coolfreeze23.headinajar.genetics;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The genes a body carries: the serums injected into it and any mutations. Saved on the body (a player in BODY/LINKED
 * form, a Headless Body, a host, a mecha). The same gene twice works at 50%, a third copy at 25%, then not at all.
 */
public final class GeneSet {
    public static final Codec<GeneSet> CODEC = RecordCodecBuilder.create(i -> i.group(
            Serum.CODEC.listOf().optionalFieldOf("serums", List.of()).forGetter(s -> s.serums),
            Codec.STRING.listOf().optionalFieldOf("mutations", List.of()).forGetter(s -> s.mutations.stream().map(Gene::id).toList()),
            // Fleece (0.6.2): how far the fleece has grown back (ticks; grown at GeneNumbers.FLEECE_REGROW) and its dye
            // colour; both optional, so older saves read as a bare, white fleece
            Codec.INT.optionalFieldOf("fleece", 0).forGetter(s -> s.fleece),
            Codec.INT.optionalFieldOf("fleece_colour", 0).forGetter(s -> s.fleeceColour),
            // Patina (0.8.4): ticks the carrier has gone unhurt (capped at four days); optional, so an older save reads
            // as none, and a set with none saves and syncs exactly as before (an older client ignores the key)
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
    /** Patina: ticks gone unhurt while carrying it (a level a day, {@code copper.CopperGenes}); any damage sets it to 0. */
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
        cache = null;
        activeGenes = null;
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
        cache = null;
        activeGenes = null;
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
