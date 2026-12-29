package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.heritage.FragmentItem;
import com.coolfreeze23.headinajar.heritage.PreviousTenants;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaLogic;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import com.coolfreeze23.headinajar.registry.MailRegistry;
import com.coolfreeze23.headinajar.registry.RetirementRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import static com.coolfreeze23.headinajar.registry.ModRegistry.*;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CreativeCatalogueGameTests {
    /** Build the registered tab, including the conditional and numbered stacks supplied by tab events. */
    private static CreativeModeTab build(GameTestHelper h, CreativeModeTab tab) {
        var level = h.getLevel();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess()));
        return tab;
    }

    @GameTest(template = "platform")
    public static void eachStockItemAndNumberedRecordAppearsOnceInBrowseAndSearch(GameTestHelper h) {
        var tab = build(h, TAB.get());
        var remaining = new HashSet<Item>();
        ITEMS.getEntries().forEach(entry -> remaining.add(entry.get()));
        remaining.add(Items.ROTTEN_FLESH);
        remaining.remove(ArchiveRegistry.PERSONNEL_RECORD.get());
        if (Copper.nugget().isEmpty()) remaining.remove(MailRegistry.SCRIP.get());
        if (!Copper.present()) remaining.remove(RetirementRegistry.LONG_SERVICE_CERTIFICATE.get());
        int records = 0;
        for (ItemStack stack : tab.getDisplayItems()) {
            h.assertTrue(stack.getCount() == 1 && tab.contains(stack), "Missing from search or bad count: " + stack);
            if (stack.is(ArchiveRegistry.PERSONNEL_RECORD.get())) {
                records++;
                h.assertTrue(FragmentItem.number(stack) == records, "Expected personnel record " + records);
            } else {
                h.assertTrue(remaining.remove(stack.getItem()), "Unexpected or duplicate stock: " + stack);
            }
        }
        h.assertTrue(remaining.isEmpty(), "Missing stock: " + remaining);
        h.assertTrue(records == PreviousTenants.FRAGMENTS, "Wrong number of personnel records: " + records);
        h.assertTrue(tab.getSearchTabDisplayItems().size() == tab.getDisplayItems().size(), "Extra search entries");
        h.succeed();
    }

    private static JsonObject asset(String path) throws IOException {
        try (var input = HeadInAJar.class.getResourceAsStream("/assets/headinajar/" + path);
             var reader = new InputStreamReader(Objects.requireNonNull(input, path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    @GameTest(template = "platform")
    public static void departmentsMatchPonderAndCoverMainStockWithoutRepeatingSearch(GameTestHelper h) throws IOException {
        var sorted = CreativeModeTabRegistry.getSortedCreativeModeTabs().stream()
                .map(CreativeModeTabRegistry::getName)
                .filter(id -> id.getNamespace().equals(HeadInAJar.MOD_ID))
                .map(id -> id.getPath()).toList();
        h.assertValueEqual(sorted, List.of("main", "workshop", "jars", "network", "staff", "lab", "garage", "equipment"),
                "Creative tabs in NeoForge order");

        var chapters = asset("ponder/guide.json").getAsJsonObject("items");
        var english = asset("lang/en_us.json");
        var portuguese = asset("lang/pt_br.json");
        h.assertValueEqual(english.get("itemGroup.headinajar").getAsString(), "Head in a Jar", "Creative title");

        var remaining = ItemStackLinkedSet.createTypeAndComponentsSet();
        for (ItemStack stack : build(h, TAB.get()).getDisplayItems()) {
            if (BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(HeadInAJar.MOD_ID)) remaining.add(stack);
        }
        var icons = new HashSet<Item>();
        for (String id : sorted) {
            var tab = build(h, BuiltInRegistries.CREATIVE_MODE_TAB.get(HeadInAJar.id(id)));
            var icon = tab.getIconItem();
            h.assertTrue(tab.shouldDisplay() && !icon.isEmpty() && icons.add(icon.getItem()), "Hidden or repeated icon: " + id);
            h.assertTrue(tab.getDisplayItems().stream().anyMatch(stack -> stack.is(icon.getItem())), "Missing icon item: " + id);
            if (id.equals("main")) continue;
            String key = "itemGroup.headinajar." + id;
            h.assertTrue(english.has(key) && !english.get(key).getAsString().isBlank()
                            && portuguese.has(key) && !portuguese.get(key).getAsString().isBlank(),
                    "Missing tab title: " + id);
            h.assertTrue(tab.getDisplayItems().size() <= 45, "Department requires scrolling: " + id);
            h.assertTrue(tab.getSearchTabDisplayItems().isEmpty(), "Duplicate search entries in " + id);
            int records = 0;
            for (ItemStack stack : tab.getDisplayItems()) {
                h.assertTrue(stack.getCount() == 1 && remaining.remove(stack), "Unexpected or duplicate in " + id + ": " + stack);
                String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                var chapter = Objects.requireNonNull(chapters.getAsJsonObject(item), "Missing Ponder chapter for " + item);
                String group = Objects.requireNonNull(chapter.get("group"), "Missing Ponder group for " + item).getAsString();
                String expected = switch (group) {
                    case "clinic" -> "jars";
                    case "drive" -> "garage";
                    default -> group;
                };
                h.assertValueEqual(id, expected, "Department for " + item);
                if (stack.is(ArchiveRegistry.PERSONNEL_RECORD.get())) {
                    h.assertValueEqual(FragmentItem.number(stack), ++records, "Record number in " + id);
                }
            }
        }
        h.assertTrue(remaining.isEmpty(), "Missing from departments: " + remaining);
        h.succeed();
    }

    private static void sequence(GameTestHelper h, List<Item> items, int start, ItemLike... expected) {
        for (int i = 0; i < expected.length; i++) {
            h.assertTrue(start >= 0 && start + i < items.size() && items.get(start + i) == expected[i].asItem(),
                    "Expected " + expected[i].asItem() + " at Creative slot " + (start + i));
        }
    }

    @GameTest(template = "platform")
    public static void starterHotbarAndDepartmentLeadsStayInView(GameTestHelper h) {
        var items = build(h, TAB.get()).getDisplayItems().stream().map(ItemStack::getItem).toList();
        sequence(h, items, 0, GALVANIC_PILE_ITEM, Items.ROTTEN_FLESH, SEPARATION_CHAIR_ITEM, LIFE_SUPPORT_JAR,
                RELAY_GOGGLES, COLLAR_CAM, SALINE_BOTTLE, SUTURE_KIT, HEAD_SATCHEL);
        sequence(h, items, 9, module(ModuleType.MANIPULATOR_ARM), module(ModuleType.WHEELS));
        sequence(h, items, 18, WorkRegistry.STAFF_LANYARD, WorkRegistry.TIME_CLOCK_ITEM, WorkRegistry.CLIPBOARD);
        sequence(h, items, 27, SYRINGE, PRECISION_SYRINGE, LEVIATHAN_NEEDLE, CENTRIFUGE_ITEM, DNA_SEQUENCER_ITEM);
        sequence(h, items, 36, ASSEMBLY_GANTRY_ITEM, frameItem(MechaFrame.HOPPER));
        sequence(h, items, 37, FRAMES.values().toArray(ItemLike[]::new));
        sequence(h, items, 45, MechaLogic.WALKING_LEGS.stream().map(leg -> mechaModule(leg)).toArray(ItemLike[]::new));
        sequence(h, items, items.indexOf(COMPACT_JAR.get()), COMPACT_JAR, REINFORCED_JAR, EXECUTIVE_JAR);
        sequence(h, items, items.indexOf(RELAY_GOGGLES_MK2.get()), RELAY_GOGGLES_MK2, RELAY_GOGGLES_MK3, QUANTUM_GOGGLES);
        sequence(h, items, items.indexOf(RELAY_MAST_ITEM.get()), RELAY_MAST_ITEM, RELAY_MAST_MK2_ITEM);
        h.succeed();
    }
}
