package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/** Check the shipped guide against the live registry without linking any client or renderer classes. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class PonderGuideGameTests {
    private static final Set<String> TOURS = Set.of("site", "separation", "recovery", "modules", "dispatch", "assignments", "research", "garage");
    private static final Set<String> ACTORS = Set.of("@jar", "@mech", "@shell", "@host", "@body", "@worker", "@player");

    private record Group(String icon) {}
    private record Step(String focus, int x, int z, String icon, int readingLength) {}
    private record Chapter(String group, List<String> links, List<String> pages, List<Step> steps) {}
    private record Guide(Map<String, Group> groups, Map<String, Integer> tours,
                         Map<String, List<String>> tourLinks, Map<String, Chapter> items) {}

    private static InputStream asset(String path) {
        return Objects.requireNonNull(HeadInAJar.class.getResourceAsStream("/assets/headinajar/" + path), path);
    }

    private static <T> T json(String path, Class<T> type) throws IOException {
        try (var reader = new InputStreamReader(asset(path), StandardCharsets.UTF_8)) {
            // Gson's typed map adapter also rejects repeated chapter IDs instead of silently overwriting them.
            return new Gson().fromJson(reader, type);
        }
    }

    private static ResourceLocation id(String name) {
        return name.contains(":") ? ResourceLocation.parse(name) : HeadInAJar.id(name);
    }

    @GameTest(template = "platform")
    public static void ponderMachinesHaveTheirUpperHalvesAndCaptions(GameTestHelper h) throws IOException {
        Guide guide = json("ponder/guide.json", Guide.class);
        Set<String> registered = new TreeSet<>();
        for (ResourceLocation key : BuiltInRegistries.ITEM.keySet()) {
            if (key.getNamespace().equals(HeadInAJar.MOD_ID)) registered.add(key.getPath());
        }
        var missing = new TreeSet<>(registered);
        missing.removeAll(guide.items.keySet());
        var extra = new TreeSet<>(guide.items.keySet());
        extra.removeAll(registered);
        h.assertTrue(missing.isEmpty() && extra.isEmpty(), "Ponder missing " + missing + ", extra " + extra);
        h.assertTrue(TOURS.equals(guide.tours.keySet()) && TOURS.equals(guide.tourLinks.keySet()), "Ponder tour list");
        guide.groups.forEach((tag, group) -> h.assertTrue(registered.contains(group.icon)
                && tag.equals(guide.items.get(group.icon).group), "Invalid tag icon for " + tag));

        Set<String> destinations = new HashSet<>(registered);
        for (String tour : TOURS) {
            h.assertTrue(destinations.add(tour), "Ambiguous Ponder ID " + tour);
            destinations(h, tour, guide.tourLinks.get(tour), registered);
            var cells = schematic(h, tour);
            h.assertTrue(tour.equals("modules") || cells.values().stream().anyMatch(s ->
                    BuiltInRegistries.BLOCK.getKey(s.getBlock()).getNamespace().equals(HeadInAJar.MOD_ID)),
                    "Missing machine in " + tour);
        }

        var captions = new HashMap<>(guide.tours);
        var usedPages = new HashSet<String>();
        int links = guide.tourLinks.values().stream().mapToInt(List::size).sum();
        for (var entry : guide.items.entrySet()) {
            String item = entry.getKey();
            Chapter chapter = entry.getValue();
            h.assertTrue(guide.groups.containsKey(chapter.group), item + " unknown tag " + chapter.group);
            destinations(h, item, chapter.links, registered);
            destinations(h, item, chapter.pages, destinations);
            usedPages.addAll(chapter.pages);
            links += chapter.links.size();
            h.assertTrue(chapter.steps.stream().anyMatch(s -> item.equals(s.icon)), item + " never shown in its own lesson");
            String scene = "item_" + item;
            var cells = schematic(h, scene);
            for (Step step : chapter.steps) {
                h.assertTrue(BuiltInRegistries.ITEM.containsKey(id(step.icon)), item + " unknown icon " + step.icon);
                var pos = new BlockPos(step.x, 1, step.z);
                h.assertTrue(cells.containsKey(pos.below()), item + " outside stage at " + pos);
                if (step.focus.startsWith("@")) {
                    h.assertTrue(ACTORS.contains(step.focus) || BuiltInRegistries.ENTITY_TYPE.containsKey(
                            ResourceLocation.withDefaultNamespace(step.focus.substring(1))), item + " unknown actor " + step.focus);
                } else {
                    var expected = id(step.focus.split("#", 2)[0]);
                    h.assertTrue(cells.containsKey(pos) && BuiltInRegistries.BLOCK.getKey(cells.get(pos).getBlock()).equals(expected),
                            item + " expected " + step.focus + " at " + pos);
                }
            }
            captions.put(scene, chapter.steps.size());
        }
        h.assertTrue(usedPages.containsAll(TOURS), "Unreachable Ponder tour");
        for (String locale : List.of("en_us", "pt_br")) {
            var strings = json("lang/" + locale + ".json", JsonObject.class);
            caption(h, strings, locale, "related");
            for (var key : List.of("recipe", "parts", "ingredients")) caption(h, strings, locale, key);
            String recipeFor = strings.get("headinajar.ponder.recipe_for").getAsString();
            h.assertTrue(recipeFor.split("%s", -1).length == 2, locale + " recipe tooltip needs the subject");
            guide.items.forEach((item, chapter) -> {
                for (int i = 0; i < chapter.steps.size(); i++) {
                    String key = "headinajar.ponder.item_" + item + ".text_" + (i + 1);
                    var line = strings.get(key).getAsString().replace("%%", "%");
                    h.assertTrue(line.length() <= chapter.steps.get(i).readingLength, "Reading time too short for " + locale + " " + key);
                }
            });
            for (String tag : guide.groups.keySet()) {
                caption(h, strings, locale, "tag." + tag);
                caption(h, strings, locale, "tag." + tag + ".description");
            }
            captions.forEach((scene, count) -> {
                caption(h, strings, locale, scene + ".header");
                for (int i = 1; i <= count; i++) caption(h, strings, locale, scene + ".text_" + i);
            });
        }
        HeadInAJar.LOGGER.info("Ponder coverage: {}/{} registered items, {} tours, {} tags, {} links, {} schematics, 2 locales",
                guide.items.size(), registered.size(), TOURS.size(), guide.groups.size(), links, captions.size());
        h.succeed();
    }

    /** A valid destination can still strand a learner, e.g. in a cycle of two upgrade recipes. */
    @GameTest(template = "platform")
    public static void ponderRoutesTeachCompleteTasksAndLeadBackHome(GameTestHelper h) throws IOException {
        var guide = json("ponder/guide.json", Guide.class);
        var items = guide.items;
        for (var locale : List.of("en_us", "pt_br")) {
            var strings = json("lang/" + locale + ".json", JsonObject.class);
            for (var label : List.of("chapter", "browse")) {
                caption(h, strings, locale, label);
                String value = strings.get("headinajar.ponder." + label).getAsString();
                h.assertTrue(!value.contains("%%") && value.split("%s", -1).length == 3,
                        locale + " chapter label needs two arguments: " + value);
            }
        }
        for (var entry : items.entrySet()) {
            int size = entry.getValue().links.size();
            h.assertTrue(size >= 2 && size <= 4, "No alternate route or too many buttons at " + entry.getKey());
        }
        for (var tour : guide.tourLinks.entrySet())
            h.assertTrue(tour.getValue().size() >= 2 && tour.getValue().size() <= 4,
                    "Expected two to four shortcuts on " + tour.getKey());
        String start = "surgical_steel_blend";
        for (boolean reverse : List.of(false, true)) {
            Set<String> reached = new HashSet<>(Set.of(start));
            int before;
            do {
                before = reached.size();
                items.forEach((item, chapter) -> chapter.links.forEach(to -> {
                    if (reached.contains(reverse ? to : item)) reached.add(reverse ? item : to);
                }));
            } while (before != reached.size());
            var lost = new TreeSet<>(items.keySet());
            lost.removeAll(reached);
            h.assertTrue(lost.isEmpty(), (reverse ? "Cannot return to steel from " : "Cannot reach from steel: ") + lost);
        }
        sequence(h, items, start, "surgical_steel_ingot", "separation_chair", "site", "separation", "recovery");
        sequence(h, items, "separation_chair", "site", "separation", "recovery", "modules", "suture_kit");
        sequence(h, items, "staff_lanyard", "time_clock", "clipboard", "job_card", "dispatch", "assignments");
        sequence(h, items, "syringe", "centrifuge", "dna_sequencer", "gene_splicer", "injection_rig");
        sequence(h, items, "assembly_gantry", "garage", "hopper_frame", "mecha_plating");
        h.assertTrue(guide.tours.get("garage") >= 8, "Garage tour ends before boarding and getting out");
        sequence(h, items, "hopper_frame", "garage", "mecha_hydraulic_legs", "mecha_galvanic_stack");
        for (String item : List.of("servo", "charging_dock", "mecha_plating"))
            h.assertTrue(items.get(item).links.contains("assembly_gantry"), item + " has no route to assembly");
        sequence(h, items, "entangled_pair", "entangled_shard", "separation");
        h.succeed();
    }

    private static void sequence(GameTestHelper h, Map<String, Chapter> items, String item, String... expected) {
        var pages = items.get(item).pages;
        int last = -1;
        for (var id : expected) {
            int index = pages.indexOf(id);
            h.assertTrue(index > last, item + " needs " + id + " in order, got " + pages);
            last = index;
        }
    }

    private static void destinations(GameTestHelper h, String origin, List<String> targets, Set<String> known) {
        var seen = new HashSet<>(Set.of(origin));
        h.assertTrue(!targets.isEmpty(), "No destinations from " + origin);
        for (String target : targets) {
            h.assertTrue(known.contains(target), origin + " unknown destination " + target);
            h.assertTrue(seen.add(target), origin + " duplicate destination " + target);
        }
    }

    private static void caption(GameTestHelper h, JsonObject strings, String locale, String suffix) {
        String key = "headinajar.ponder." + suffix;
        h.assertTrue(strings.has(key) && !strings.get(key).getAsString().isBlank(), locale + " missing " + key);
    }

    private static Map<BlockPos, BlockState> schematic(GameTestHelper h, String lesson) throws IOException {
        Map<BlockPos, BlockState> cells = new HashMap<>();
        try (var input = asset("ponder/" + lesson + ".nbt")) {
            var root = NbtIo.readCompressed(input, NbtAccounter.create(1048576));
            var size = root.getList("size", Tag.TAG_INT);
            var palette = root.getList("palette", Tag.TAG_COMPOUND);
            for (var entry : root.getList("blocks", Tag.TAG_COMPOUND)) {
                var block = (CompoundTag) entry;
                var pos = block.getList("pos", Tag.TAG_INT);
                for (int i = 0; i < 3; i++) {
                    h.assertTrue(pos.getInt(i) >= 0 && pos.getInt(i) < size.getInt(i), lesson + " out of bounds " + pos);
                }
                var state = palette.getCompound(block.getInt("state"));
                var parsed = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), state);
                h.assertValueEqual(BuiltInRegistries.BLOCK.getKey(parsed.getBlock()).toString(), state.getString("Name"), lesson);
                var key = new BlockPos(pos.getInt(0), pos.getInt(1), pos.getInt(2));
                h.assertTrue(cells.put(key, parsed) == null, lesson + " overlapping blocks at " + key);
            }
        }
        cells.forEach((pos, state) -> {
            if (state.getBlock() instanceof TallMachine tall && tall.hasTop()) {
                h.assertTrue(TallMachine.topState(state).equals(cells.get(pos.above())), lesson + " wrong top at " + pos);
            } else if (state.is(ModRegistry.MACHINE_TOP.get())) {
                BlockState lower = cells.get(pos.below());
                h.assertTrue(lower != null && lower.getBlock() instanceof TallMachine machine && machine.hasTop(),
                        lesson + " orphan machine top at " + pos);
            }
        });
        return cells;
    }
}
