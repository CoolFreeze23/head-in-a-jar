package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.TextWindowElement;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Opt-in checks for Ponder routes, links, captions and motion. Compile one item route per tick and
 * seek each distinct scene once. The separate {@code PONDER OPEN} log identifies the active lesson
 * on screen. Establishing what opened it requires a corresponding input record.
 */
final class PonderAudit {
    private final List<ResourceLocation> items = BuiltInRegistries.ITEM.keySet().stream()
            .filter(id -> HeadInAJar.MOD_ID.equals(id.getNamespace())).sorted().toList();
    private final Set<ResourceLocation> visited = new HashSet<>();
    private final JsonObject guide;
    private final PonderMotion motion;
    private int cursor, errors, pages, captions, captionTicks, captionConflicts;
    private String last = "";

    PonderAudit() {
        try (var in = new InputStreamReader(Objects.requireNonNull(HeadInAJar.class
                .getResourceAsStream("/assets/headinajar/ponder/guide.json")), StandardCharsets.UTF_8)) {
            guide = JsonParser.parseReader(in).getAsJsonObject();
            motion = new PonderMotion(guide);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    void tick(Minecraft client, List<String> report) {
        if (client.screen instanceof PonderUI ui) {
            var scene = ui.getActiveScene();
            String key = BuiltInRegistries.ITEM.getKey(ui.getSubject().getItem()) + " -> " + scene.getId();
            if (!last.equals(key)) report.add("PONDER OPEN " + key + " " + scene.getTitle());
            last = key;
        } else last = "";
        if (cursor == items.size()) return;
        ResourceLocation item = items.get(cursor++);
        try {
            var index = PonderIndex.getSceneAccess();
            var tags = PonderIndex.getTagAccess();
            var expected = guide.getAsJsonObject("items").getAsJsonObject(item.getPath());
            var tag = HeadInAJar.id(expected.get("group").getAsString());
            if (!tags.getItems(tag).contains(item) || !tags.getListedTags().contains(tags.getRegisteredTag(tag)))
                throw new IllegalStateException("Missing tag " + tag);
            var route = index.compile(item);
            var rest = expected.getAsJsonArray("pages");
            if (route.size() != rest.size() + 1) throw new IllegalStateException(
                    "Wrong page count " + route.size() + " expected " + (rest.size() + 1));
            var unique = new HashSet<ResourceLocation>();
            for (int i = 0; i < route.size(); i++) {
                var scene = route.get(i);
                var name = i == 0 ? item.getPath() : rest.get(i - 1).getAsString();
                boolean tour = guide.getAsJsonObject("tours").has(name);
                var id = HeadInAJar.id(tour ? name : "item_" + name);
                if (!scene.getId().equals(id))
                    throw new IllegalStateException("Wrong chapter " + scene.getId() + " expected " + id);
                if (!unique.add(id)) throw new IllegalStateException("Duplicate chapter " + id);
                if (scene.getTitle().startsWith("headinajar.ponder."))
                    throw new IllegalStateException("Untranslated chapter title for " + id);
                var links = tour ? guide.getAsJsonObject("tourLinks").getAsJsonArray(name)
                        : guide.getAsJsonObject("items").getAsJsonObject(name).getAsJsonArray("links");
                for (var link : links) if (!index.doScenesExistForId(HeadInAJar.id(link.getAsString())))
                    throw new IllegalStateException("Missing link " + link);
                if (!visited.contains(id)) {
                    if (scene.getTotalTime() <= 0) throw new IllegalStateException("Empty scene " + id);
                    try {
                        scene.seekToTime(scene.getTotalTime());
                    } catch (RuntimeException | LinkageError e) {
                        throw new IllegalStateException("Seek " + id + " tick=" + scene.getCurrentTime() + " " + e, e);
                    }
                    motion.replay(scene, report);
                    checkCaptions(scene, report);
                    visited.add(id);
                }
                pages++;
            }
        } catch (RuntimeException | LinkageError e) {
            errors++;
            report.add("PONDER ERROR " + item + " " + e);
            e.printStackTrace();
        }
        if (cursor == items.size()) {
            motion.finish(report);
            report.add("PONDER CAPTION SCAN scenes=" + visited.size() + " cues=" + captions
                    + " ticks=" + captionTicks + " conflicts=" + captionConflicts);
            report.add("PONDER SCAN registered=" + cursor + " mapped="
                    + guide.getAsJsonObject("items").size() + " pages=" + pages + " timelines=" + visited.size() + " errors=" + errors);
        }
    }

    // Checking only the middle of each caption misses the few ticks where two
    // Ponder text boxes can coexist during a fade. Replay the disposable scene.
    private void checkCaptions(PonderScene scene, List<String> report) {
        scene.begin();
        TextWindowElement previous = null;
        int before = captions;
        int firstConflict = -1;
        for (int tick = 1, end = scene.getTotalTime(); tick <= end; tick++) {
            scene.tick();
            captionTicks++;
            TextWindowElement active = null;
            for (var element : scene.getElements()) {
                if (!(element instanceof TextWindowElement text) || !text.isVisible()) continue;
                if (active != null && firstConflict < 0) firstConflict = tick;
                active = text;
            }
            if (active != null && active != previous) captions++;
            previous = active;
        }
        if (firstConflict >= 0 || before == captions) {
            errors++;
            captionConflicts++;
            report.add("PONDER CAPTION ERROR " + scene.getId()
                    + (firstConflict < 0 ? " missing text" : " overlap at tick " + firstConflict));
        }
    }
}
