package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.genetics.Directory;
import com.coolfreeze23.headinajar.genetics.GeneArchive;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 0.8.2, the Fossil Record (2.8): one time in 15, a brushed-out suspicious block from one of the six archaeology tables
 * also gives a Fossilised Sample, beside the find. The Centrifuge spins it (12 s, 3,000 FE) into a DNA Fraction of
 * quality 30 to 50 of a creature fitting its site, chosen as the spin starts for the spinner's team (the Centrifuge's
 * last user; its finder's for a machine nobody has opened). A fossil fraction reads like any other, so the three
 * [REDACTED] cells (the giant, the illusioner, and the zombie horse where the supplier's Mounts of Mayhem content is not
 * registered) are filed at last; it is never printed.
 */
public final class FossilRecord {
    /** One completed brushing in this many gives a fossil; one fossil in this many is a site's rare creature. */
    public static final int ODDS = 15, RARE = 20;
    public static final int MIN_QUALITY = 30, MAX_QUALITY = 50;
    /** The Centrifuge's spin of a fossil: 12 s for 3,000 FE (13 and 12 a tick, turn about). */
    public static final int SPIN_TICKS = 240, SPIN_FE = 3000;
    /** On a Fossilised Sample: its site and its finder's team; on a fraction spun from one: its site. */
    public static final String SITE = "Site", FINDER = "Finder", FOSSIL = "Fossil";
    /** The kind of find, for {@link Odds}. */
    public static final String KIND = "fossil";

    /** The desert's creatures and the ocean ruins', by site; trail ruins choose from {@link #TRAIL_LAND}. */
    public static final List<String> DESERT = ids("husk", "camel", "rabbit");
    public static final List<String> OCEAN_WARM = ids("sniffer", "turtle", "dolphin");
    public static final List<String> OCEAN_COLD = ids("drowned", "cod", "squid");
    /** The Overworld's land creatures, as far as a fossil goes: no fliers, no swimmers, nothing built, no bosses. */
    public static final List<String> TRAIL_LAND = ids("cow", "mooshroom", "pig", "sheep", "chicken", "goat", "rabbit", "fox",
            "panda", "armadillo", "sniffer", "frog", "horse", "donkey", "llama", "camel", "wolf", "cat", "ocelot", "polar_bear",
            "zombie", "husk", "zombie_villager", "skeleton", "stray", "bogged", "skeleton_horse", "spider", "cave_spider",
            "silverfish", "creeper", "witch", "slime", "villager", "wandering_trader", "pillager", "vindicator", "evoker",
            "ravager", "enderman");
    public static final String GIANT = "minecraft:giant", ILLUSIONER = "minecraft:illusioner", ZOMBIE_HORSE = "minecraft:zombie_horse";
    /** The supplier's Mounts of Mayhem drop is known by this id: where it is registered, the zombie horse spawns. */
    public static final String MAYHEM_MARKER = "minecraft:camel_husk";

    private FossilRecord() {
    }

    private static List<String> ids(String... paths) {
        List<String> out = new ArrayList<>();
        for (String p : paths) out.add("minecraft:" + p);
        return List.copyOf(out);
    }

    // --- the find ----------------------------------------------------------------------------------------------------

    /** A suspicious block brushed out (see {@link Excavation#completed}). */
    static void brushed(Excavation.Find f) {
        Excavation.Site site = f.site();
        if (!known(site) || !Odds.roll(f.level().random, KIND, f.pos(), ODDS)) return;
        f.drop(sample(site, f.player()));
        if (f.player() instanceof ServerPlayer p) Memos.send(p, Memos.Memo.FOSSIL);
    }

    /** The six archaeology tables' sites (a block from another table, or none, gives no fossil). */
    public static boolean known(@Nullable Excavation.Site site) {
        return site != null && site != Excavation.Site.OTHER;
    }

    /** A Fossilised Sample from {@code site}, found by {@code finder} (null: nobody). */
    public static ItemStack sample(Excavation.Site site, @Nullable Player finder) {
        ItemStack stack = new ItemStack(ArchiveRegistry.FOSSILISED_SAMPLE.get());
        CompoundTag tag = new CompoundTag();
        tag.putString(SITE, site.name().toLowerCase(Locale.ROOT));
        if (finder != null) tag.putString(FINDER, GeneArchive.key(finder));
        CustomData.set(DataComponents.CUSTOM_DATA, stack, tag);
        return stack;
    }

    /** The site a Fossilised Sample (or a fraction spun from one) came from; null for one without a known site. */
    @Nullable
    public static Excavation.Site site(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        CompoundTag tag = data.getUnsafe();
        String id = tag.contains(SITE) ? tag.getString(SITE) : tag.getString(FOSSIL);
        if (id.isEmpty()) return null;
        try {
            Excavation.Site site = Excavation.Site.valueOf(id.toUpperCase(Locale.ROOT));
            return known(site) ? site : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** The team key of whoever found a Fossilised Sample ("" if nobody did). */
    public static String finder(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.getUnsafe().getString(FINDER);
    }

    /** Whether the Centrifuge takes this: a Fossilised Sample with a known site. */
    public static boolean spinnable(ItemStack stack) {
        return stack.is(ArchiveRegistry.FOSSILISED_SAMPLE.get()) && site(stack) != null;
    }

    /** Whether a fraction chosen for a fossil still fits the fossil in the input (the same site). */
    public static boolean sameSite(ItemStack fraction, ItemStack fossil) {
        return site(fraction) == site(fossil);
    }

    /** Whether a DNA Fraction was spun from a fossil. */
    public static boolean fossil(ItemStack fraction) {
        CustomData data = fraction.get(DataComponents.CUSTOM_DATA);
        return data != null && data.getUnsafe().contains(FOSSIL);
    }

    // --- the spin ----------------------------------------------------------------------------------------------------

    /** Whether the supplier's Mounts of Mayhem content is registered here (by its marker id, never by which mod). */
    public static boolean mayhemRegistered() {
        return com.coolfreeze23.headinajar.supplier.Supplier.registered(MAYHEM_MARKER);
    }

    /**
     * The species a fossil from {@code site} gives a team that has already sampled {@code sampled}: one of the site's
     * creatures, or one time in {@link #RARE} its rare one (the desert's giant; the trail ruins' illusioner, or half the
     * time the zombie horse when both are equally known and {@code mayhem} is false). Trail ruins give a land creature the team has not sampled,
     * while one is left, else any of them. Only creatures this game has are offered.
     */
    public static String species(Excavation.Site site, Set<String> sampled, boolean mayhem, RandomSource random) {
        boolean rare = Odds.hits(random, RARE);
        return switch (site) {
            case DESERT_WELL, DESERT_PYRAMID -> rare && exists(GIANT) ? GIANT : any(DESERT, random);
            case TRAIL_RUINS -> {
                if (rare) {
                    List<String> odd = new ArrayList<>(rareOnes(site, mayhem));
                    odd.removeIf(id -> !exists(id));
                    // The same one-in-twenty roll. Prefer a missing file before repeating a rare.
                    if (odd.stream().anyMatch(id -> !sampled.contains(id))) odd.removeIf(sampled::contains);
                    if (!odd.isEmpty()) yield odd.get(random.nextInt(odd.size()));
                }
                List<String> fresh = new ArrayList<>(TRAIL_LAND);
                fresh.removeIf(sampled::contains);
                yield any(fresh.isEmpty() ? TRAIL_LAND : fresh, random);
            }
            case OCEAN_WARM -> any(OCEAN_WARM, random);
            default -> any(OCEAN_COLD, random);
        };
    }

    /** A site's rare creatures: the giant in a desert; in trail ruins the illusioner, and the zombie horse without Mounts of Mayhem. */
    public static List<String> rareOnes(Excavation.Site site, boolean mayhem) {
        return switch (site) {
            case DESERT_WELL, DESERT_PYRAMID -> List.of(GIANT);
            case TRAIL_RUINS -> mayhem ? List.of(ILLUSIONER) : List.of(ILLUSIONER, ZOMBIE_HORSE);
            default -> List.of();
        };
    }

    /** Everything a site can give at all: its creatures and its rare ones. */
    public static List<String> possible(Excavation.Site site, boolean mayhem) {
        List<String> out = new ArrayList<>(switch (site) {
            case DESERT_WELL, DESERT_PYRAMID -> DESERT;
            case TRAIL_RUINS -> TRAIL_LAND;
            case OCEAN_WARM -> OCEAN_WARM;
            default -> OCEAN_COLD;
        });
        out.addAll(rareOnes(site, mayhem));
        return out;
    }

    private static String any(List<String> from, RandomSource random) {
        List<String> here = from.stream().filter(FossilRecord::exists).toList();
        return here.isEmpty() ? from.get(0) : here.get(random.nextInt(here.size()));
    }

    private static boolean exists(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl != null && BuiltInRegistries.ENTITY_TYPE.containsKey(rl);
    }

    /**
     * The DNA Fraction a Fossilised Sample spins into for team {@code key} ("" for none): quality 30 to 50, marked with
     * its site. Null for a sample with no known site.
     */
    @Nullable
    public static ItemStack spin(ItemStack fossil, MinecraftServer server, String key, RandomSource random) {
        Excavation.Site site = site(fossil);
        if (site == null) return null;
        Set<String> sampled = key == null || key.isEmpty() ? Set.of() : Directory.get(server).book(key).set(Directory.Stamp.SAMPLED);
        String id = species(site, sampled, mayhemRegistered(), random);
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null);
        if (type == null) return null;
        int quality = MIN_QUALITY + random.nextInt(MAX_QUALITY - MIN_QUALITY + 1);
        ItemStack fraction = GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), type, quality);
        CustomData.update(DataComponents.CUSTOM_DATA, fraction, t -> t.putString(FOSSIL, site.name().toLowerCase(Locale.ROOT)));
        return fraction;
    }

    /** A spin finished for team {@code key}: Carbon Dated for every member online. */
    public static void spun(MinecraftServer server, String key) {
        if (server == null || key == null || key.isEmpty()) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (GeneArchive.key(p).equals(key)) com.coolfreeze23.headinajar.Advance.grant(p, CARBON_DATED);
        }
    }

    public static final String CARBON_DATED = "carbon_dated";

    /** A fossil fraction read for team {@code key}: the first giant brings its memo to every member online. */
    public static void read(MinecraftServer server, String key, ItemStack fraction) {
        if (server == null || key == null || key.isEmpty() || !fossil(fraction)) return;
        EntityType<?> type = GeneticsItems.species(fraction);
        if (type == null || !GIANT.equals(Directory.id(type))) return;
        String where = "message.headinajar.fossil.found_in." + (site(fraction) == Excavation.Site.DESERT_PYRAMID ? "desert_pyramid" : "desert_well");
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (GeneArchive.key(p).equals(key)) Memos.send(p, Memos.Memo.BIG_BONED, com.coolfreeze23.headinajar.supplier.Lines.of(where));
        }
    }
}
