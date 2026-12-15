package com.coolfreeze23.headinajar.smoke;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.foundation.PonderScene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Replay disposable scene worlds at normal tick resolution after the seek test. No UI or game clock changes. */
final class PonderMotion {
    private final Map<String, Set<String>> pending = new LinkedHashMap<>();
    private final int expected;
    private int scenes, ticks, actors, errors, warnings;
    private long nanos;

    PonderMotion(JsonObject guide) {
        pending.put("dispatch", Set.of("@worker"));
        guide.getAsJsonObject("items").entrySet().forEach(entry -> {
            var cast = new HashSet<String>();
            boolean moves = false;
            for (var value : entry.getValue().getAsJsonObject().getAsJsonArray("steps")) {
                var step = value.getAsJsonObject();
                var name = step.get("focus").getAsString();
                if (name.startsWith("@")) cast.add(name);
                if ("move".equals(step.get("cue").getAsString())) moves = true;
            }
            if (moves) pending.put("item_" + entry.getKey(), cast);
        });
        expected = pending.size();
    }

    void replay(PonderScene scene, List<String> report) {
        String name = scene.getId().getPath();
        var cast = pending.remove(name);
        if (cast == null) return;
        long start = System.nanoTime();
        var result = new JsonObject();
        result.addProperty("scene", name);
        var tracks = new LinkedHashMap<Entity, Track>();
        int time = 0;
        try {
            int end = scene.getTotalTime();
            scene.begin();
            while (time < end) {
                scene.tick();
                time++;
                if (scene.getCurrentTime() != time || (scene.isFinished() && time < end))
                    throw new IllegalStateException("Timeline stopped at " + scene.getCurrentTime() + "/" + end);
                for (Entity entity : scene.getWorld().getEntityList()) {
                    // Dispatch throws a stack into a barrel. Only characters and vehicles need footing.
                    if (entity instanceof ItemEntity || !entity.isAlive()) continue;
                    tracks.computeIfAbsent(entity, e -> new Track(name,
                            BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), e.position())).sample(scene, entity, time);
                }
            }
            boolean needsPig = cast.contains("@worker") || cast.contains("@pig");
            if (tracks.size() < Math.max(1, cast.size()) ||
                    (needsPig && tracks.keySet().stream().noneMatch(Pig.class::isInstance)))
                throw new IllegalStateException("Missing actor, expected " + cast);
            scenes++;
        } catch (RuntimeException | LinkageError e) {
            errors++;
            result.addProperty("error", "tick " + scene.getCurrentTime() + " " + e);
            throw e;
        } finally {
            ticks += time;
            actors += tracks.size();
            result.addProperty("ticks", time);
            var rows = new JsonArray();
            for (var track : tracks.values()) {
                rows.add(track.finish(time));
                errors += track.errors.size();
                warnings += track.warnings.size();
            }
            result.add("actors", rows);
            report.add("PONDER MOTION " + result);
            nanos += System.nanoTime() - start;
        }
    }

    void finish(List<String> report) {
        if (!pending.isEmpty()) report.add("PONDER MOTION MISSING " + pending.keySet());
        report.add("PONDER MOTION SCAN expected=" + expected + " scenes=" + scenes + " ticks=" + ticks
                + " actors=" + actors + " errors=" + (errors + pending.size()) + " warnings=" + warnings
                + " ms=" + nanos / 1_000_000);
    }

    static final class Track {
        final JsonObject row = new JsonObject(), errors = new JsonObject(), warnings = new JsonObject();
        final boolean pig, dispatch, canLift, staysUp, wheels;
        Vec3 previous;
        float previousPhase, previousYaw, previousStride;
        int last, moving, air, unsupported, misaligned, sliding, idle;
        double path, maxStep, maxAngle, maxStride;

        Track(String scene, String id, Vec3 start) {
            row.addProperty("id", id);
            previous = start;
            pig = id.equals("minecraft:pig");
            dispatch = pig && scene.equals("dispatch");
            wheels = scene.equals("item_wheels") && id.equals("headinajar:head_jar");
            // A wall grip, floating skirt and swimming jar deliberately finish above solid ground.
            staysUp = (scene.equals("item_suction_cups") || scene.equals("item_water_jet")) && id.equals("headinajar:head_jar")
                    || scene.equals("item_mecha_hover_skirt") && id.equals("headinajar:hopper");
            // Exempt only the subject of a deliberate lift, wall climb, swim or wheel deployment.
            canLift = switch (scene) {
                case "item_wheels", "item_suction_cups", "item_spider_legs", "item_hop_springs",
                        "item_propeller", "item_water_jet" -> id.equals("headinajar:head_jar");
                case "item_telekinesis" -> id.equals("minecraft:cow");
                case "item_shock_lid" -> id.equals("minecraft:zombie");
                case "item_spider_walker_chassis" -> id.equals("headinajar:spider_walker");
                case "item_kite_frame", "item_hopper_frame", "item_mecha_jump_jets", "item_mecha_glider_wings",
                        "item_mecha_rocket_pack", "item_mecha_spring_heels",
                        "item_mecha_anchor_clamps", "item_mecha_hover_skirt", "item_mecha_grapple_hook",
                        "item_mecha_stilts", "item_mecha_arachnid_legs", "item_skitter_frame",
                        "item_mecha_lava_treads", "item_mecha_aqua_fins" -> id.startsWith("headinajar:");
                default -> false;
            };
        }

        void sample(PonderScene scene, Entity actor, int tick) {
            Vec3 pos = actor.position();
            float yaw = actor.getYRot(), phase = 0, stride = 0;
            if (actor instanceof LivingEntity living) {
                yaw = living.yBodyRot;
                phase = living.walkAnimation.position(1);
                stride = living.walkAnimation.speed(1);
            }
            if (!Double.isFinite(pos.x + pos.y + pos.z + yaw + phase + stride))
                throw new IllegalStateException("Nonfinite pose " + actor.getType());
            // Ponder interpolates from xOld/yOld/zOld, which a scripted move must not overwrite.
            if (pig && last > 0 && previous.distanceToSqr(actor.xOld, actor.yOld, actor.zOld) > .0001)
                first(errors, "interpolationGap", tick, pos, yaw, stride);
            // Scripted actors use setPos and no gravity. onGround() does not establish physical contact.
            var box = actor.getBoundingBox();
            // A pig should not be hanging off the edge of the plate by one hoof.
            var feet = pig ? AABB.ofSize(pos.add(0, -.01, 0), .12, .03, .12)
                    : new AABB(box.minX + .02, box.minY - .025, box.minZ + .02,
                            box.maxX - .02, box.minY + .005, box.maxZ - .02);
            // Check the interpolated body as well as both endpoints, even across a one-tick teleport.
            int steps = Mth.clamp(Mth.ceil(pos.distanceTo(previous) * 8), 1, 128);
            for (int i = 1; i <= steps && !row.has("block"); i++) {
                Vec3 at = previous.lerp(pos, (double) i / steps);
                var body = box.deflate(.025).move(at.subtract(pos));
                for (var hit : scene.getWorld().getBlockCollisions(actor, body)) {
                    for (var part : hit.toAabbs()) {
                        if (!part.intersects(body)) continue;
                        Vec3 point = part.intersect(body).getCenter();
                        if (!visible(scene, point)) continue;
                        var cell = BlockPos.containing(point);
                        row.addProperty("block", BuiltInRegistries.BLOCK.getKey(scene.getWorld().getBlockState(cell).getBlock())
                                + "@" + cell.toShortString());
                        first(pig ? errors : warnings, "blockOverlap", tick, at, yaw, stride);
                        break;
                    }
                    if (row.has("block")) break;
                }
            }
            measure(tick, pos, yaw, phase, stride, scene.getWorld().getBlockCollisions(actor, feet).iterator().hasNext());
        }

        // The world contains the entire schematic, including workstations hidden before a vehicle appears.
        // The editor's own section ray trace applies the current visibility mask without loading any chunks.
        private static boolean visible(PonderScene scene, Vec3 point) {
            for (var element : scene.getElements()) {
                if (!(element instanceof WorldSectionElement section) || !section.isVisible()) continue;
                var hit = section.rayTrace(scene.getWorld(), point, point.add(0, .01, 0)).getSecond();
                if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(BlockPos.containing(point))) return true;
            }
            return false;
        }

        void measure(int tick, Vec3 pos, float yaw, float phase, float stride, boolean supported) {
            if (last == 0) row.add("start", pose(tick, pos, yaw, stride));
            if (dispatch) {
                // Stand beside each barrel, in order. Touching only the endpoint can hide a skipped pickup.
                if (!row.has("pickup") && pos.distanceToSqr(4, 1, 1.5) < .01) row.addProperty("pickup", tick);
                if (row.has("pickup") && !row.has("drop") && pos.distanceToSqr(1.5, 1, 3) < .01)
                    row.addProperty("drop", tick);
            }
            Vec3 delta = pos.subtract(previous);
            double horizontal = delta.horizontalDistance();
            double distance = delta.length();
            path += distance;
            if (distance > maxStep) row.add("fastest", pose(tick, pos, yaw, stride));
            maxStep = Math.max(maxStep, distance);
            maxStride = Math.max(maxStride, stride);
            if (!supported) {
                air++;
                if (++unsupported == 3 && !canLift) first(pig ? errors : warnings, "unsupported", tick, pos, yaw, stride);
            } else unsupported = 0;
            if (horizontal > .005) {
                moving++;
                double angle = Math.abs(Mth.wrapDegrees(yaw - Math.toDegrees(Math.atan2(-delta.x, delta.z))));
                maxAngle = Math.max(maxAngle, angle);
                misaligned = angle > 30 ? misaligned + 1 : 0;
                sliding = stride < horizontal || phase <= previousPhase ? sliding + 1 : 0;
                idle = 0;
                // Allow the model one tick to observe the previous position and a few ticks to turn.
                if (pig && misaligned == 4) first(errors, "headingDrift", tick, pos, yaw, stride);
                if (pig && sliding == 3) first(errors, "sliding", tick, pos, yaw, stride);
            } else {
                misaligned = sliding = 0;
                if (pig && ++idle > 12 && stride > .03) first(errors, "walkingAtRest", tick, pos, yaw, stride);
            }
            previous = pos;
            previousPhase = phase;
            previousYaw = yaw;
            previousStride = stride;
            last = tick;
        }

        JsonObject finish(int time) {
            if (dispatch && !row.has("drop")) errors.addProperty("missedStop", row.has("pickup") ? "drop" : "pickup");
            if (pig && (path < .2 || moving < 4)) errors.addProperty("noWalk", last);
            if (last < time) warnings.addProperty("disappeared", last);
            // Drive draws wheels below the bare jar hitbox. Clearance ranges from 3 pixels
            // on the flat of a square tread to 1 + 2 * sqrt(2) pixels on a corner.
            if (wheels && (previous.y < 1.1874 || previous.y > 1.2394))
                warnings.addProperty("wheelClearance", previous.y);
            if (canLift && !staysUp && !wheels && unsupported > 2) warnings.addProperty("missingLanding", last);
            row.add("end", pose(last, previous, previousYaw, previousStride));
            row.addProperty("path", round(path));
            row.addProperty("maxStep", round(maxStep));
            row.addProperty("movingTicks", moving);
            row.addProperty("airTicks", air);
            row.addProperty("maxHeadingError", round(maxAngle));
            row.addProperty("maxStride", round(maxStride));
            if (!errors.isEmpty()) row.add("errors", errors);
            if (!warnings.isEmpty()) row.add("warnings", warnings);
            return row;
        }

        private static void first(JsonObject out, String key, int tick, Vec3 pos, float yaw, float stride) {
            if (!out.has(key)) out.add(key, pose(tick, pos, yaw, stride));
        }

        // All reported poses use [timeline tick, x, y, z, body yaw degrees, limb speed].
        private static JsonArray pose(int tick, Vec3 pos, float yaw, float stride) {
            var data = new JsonArray();
            data.add(tick);
            data.add(round(pos.x));
            data.add(round(pos.y));
            data.add(round(pos.z));
            data.add(round(yaw));
            data.add(round(stride));
            return data;
        }

        private static double round(double n) {
            return Math.round(n * 10000) / 10000d;
        }
    }
}
