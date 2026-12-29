package com.coolfreeze23.headinajar.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/** Read the shipped entity resources directly, independently of the animation rig under test. */
final class EntityModelAssets {
    private EntityModelAssets() {
    }

    static Set<String> bones(String model) {
        var geometry = read("/assets/headinajar/geo/entity/" + model + ".geo.json");
        var bones = geometry.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        Set<String> names = new HashSet<>();
        for (var bone : bones) names.add(bone.getAsJsonObject().get("name").getAsString());
        return names;
    }

    static JsonObject animations(String model) {
        return read("/assets/headinajar/animations/entity/" + model + ".animation.json").getAsJsonObject("animations");
    }

    static double clipTicks(JsonObject animations, String clip) {
        return animations.getAsJsonObject(clip).get("animation_length").getAsDouble() * 20;
    }

    private static JsonObject read(String path) {
        try (var in = EntityModelAssets.class.getResourceAsStream(path)) {
            if (in == null) throw new AssertionError("Missing entity asset " + path);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            throw new AssertionError("Cannot read entity asset " + path, e);
        }
    }
}
