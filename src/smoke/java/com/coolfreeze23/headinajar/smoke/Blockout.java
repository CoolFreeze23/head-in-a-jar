package com.coolfreeze23.headinajar.smoke;

import com.coolfreeze23.headinajar.client.JarredHeadRenderer;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dev-only, for rough boards (0.8.4 true-size machines): a blockout model drawn in the world as flat coloured boxes, with
 * real jars (the game's own {@link JarredHeadRenderer#drawJar}) at its seats. Nothing is placed in the world; nothing is
 * sent to the server.
 * <ul>
 * <li>{@code blockout NAME X Y Z FILE}: the boxes in FILE ({"boxes": [[x0,y0,z0,x1,y1,z1,"rrggbb"], ...]}, model px,
 * origin the block's bottom centre, front -Z) drawn with their origin at the bottom centre of block X Y Z, unturned (the
 * front faces north, toward a camera looking south);</li>
 * <li>{@code bojar NAME TYPE PX PY PZ [YAW] [PROFESSION]}: a jarred TYPE head in its jar (the Life Support Jar, or the
 * Overflow Bell its size needs) with its foot at PX PY PZ px from blockout NAME's origin;</li>
 * <li>{@code boclear}: nothing drawn.</li>
 * </ul>
 */
final class Blockout {
    private Blockout() {
    }

    private record Box(float x0, float y0, float z0, float x1, float y1, float z1, int rgb) {
    }

    private record Jar(EntityType<?> type, CompoundTag villager, Vec3 at, float yaw) {
    }

    private static final Map<String, Vec3> ORIGINS = new LinkedHashMap<>();
    private static final Map<String, List<Box>> BOXES = new LinkedHashMap<>();
    private static final List<Jar> JARS = new ArrayList<>();
    private static boolean registered;

    static String run(Minecraft mc, String[] parts) {
        String[] a = parts.length > 1 ? parts[1].trim().split("\\s+") : new String[0];
        try {
            if (!registered) {
                NeoForge.EVENT_BUS.addListener(Blockout::render);
                registered = true;
            }
            switch (parts[0]) {
                case "blockout" -> {
                    Vec3 origin = new Vec3(Integer.parseInt(a[1]) + 0.5, Integer.parseInt(a[2]), Integer.parseInt(a[3]) + 0.5);
                    JsonObject json = JsonParser.parseString(Files.readString(Path.of(a[4]))).getAsJsonObject();
                    List<Box> boxes = new ArrayList<>();
                    for (var e : json.getAsJsonArray("boxes")) {
                        JsonArray b = e.getAsJsonArray();
                        boxes.add(new Box(b.get(0).getAsFloat(), b.get(1).getAsFloat(), b.get(2).getAsFloat(), b.get(3).getAsFloat(),
                                b.get(4).getAsFloat(), b.get(5).getAsFloat(), Integer.parseInt(b.get(6).getAsString(), 16)));
                    }
                    ORIGINS.put(a[0], origin);
                    BOXES.put(a[0], boxes);
                    return "blockout " + a[0] + " -> " + boxes.size() + " boxes at " + origin;
                }
                case "bojar" -> {
                    Vec3 origin = ORIGINS.get(a[0]);
                    if (origin == null) return "bojar -> no blockout " + a[0];
                    EntityType<?> type = EntityType.byString(a[1]).orElseThrow();
                    Vec3 at = origin.add(Float.parseFloat(a[2]) / 16, Float.parseFloat(a[3]) / 16, Float.parseFloat(a[4]) / 16);
                    float yaw = a.length > 5 ? Float.parseFloat(a[5]) : 0;
                    CompoundTag villager = null;
                    if (a.length > 6) {
                        villager = new CompoundTag();
                        villager.putString("type", "minecraft:plains");
                        villager.putString("profession", a[6]);
                        villager.putInt("level", 2);
                    }
                    JARS.add(new Jar(type, villager, at, yaw));
                    return "bojar " + a[1] + " -> " + JarredHeadRenderer.describe(type, 0);
                }
                case "boclear" -> {
                    ORIGINS.clear();
                    BOXES.clear();
                    JARS.clear();
                    return "boclear -> ok";
                }
                default -> {
                    return parts[0] + " -> unknown";
                }
            }
        } catch (Exception e) {
            return parts[0] + " -> FAILED " + e;
        }
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || ORIGINS.isEmpty()) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        PoseStack pose = event.getPoseStack() == null ? new PoseStack() : event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        TextureAtlasSprite white = mc.getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(ResourceLocation.withDefaultNamespace("block/white_concrete"));
        float u = (white.getU0() + white.getU1()) / 2, v = (white.getV0() + white.getV1()) / 2;
        VertexConsumer buf = buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        for (var entry : BOXES.entrySet()) {
            Vec3 o = ORIGINS.get(entry.getKey());
            pose.pushPose();
            pose.translate(o.x - cam.x, o.y - cam.y, o.z - cam.z);
            pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
            for (Box b : entry.getValue()) {
                int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(o.add((b.x0 + b.x1) / 32, (b.y0 + b.y1) / 32 + 0.05, (b.z0 + b.z1) / 32)));
                box(buf, pose.last(), b, u, v, light);
            }
            pose.popPose();
        }
        float age = mc.level.getGameTime() + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Jar j : JARS) {
            pose.pushPose();
            pose.translate(j.at.x - cam.x, j.at.y - cam.y, j.at.z - cam.z);
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(j.at.add(0, 0.3, 0)));
            JarredHeadRenderer.drawJar(j.type, j.villager, 0, null, pose, buffers, light, age, j.yaw, 0, 1);
            pose.popPose();
        }
        buffers.endBatch();
    }

    private static void box(VertexConsumer buf, PoseStack.Pose m, Box b, float u, float v, int light) {
        int r = b.rgb >> 16 & 255, g = b.rgb >> 8 & 255, bl = b.rgb & 255;
        float x0 = b.x0, y0 = b.y0, z0 = b.z0, x1 = b.x1, y1 = b.y1, z1 = b.z1;
        quad(buf, m, r, g, bl, u, v, light, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(buf, m, r, g, bl, u, v, light, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(buf, m, r, g, bl, u, v, light, 0, 0, -1, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(buf, m, r, g, bl, u, v, light, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(buf, m, r, g, bl, u, v, light, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(buf, m, r, g, bl, u, v, light, 1, 0, 0, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
    }

    private static void quad(VertexConsumer buf, PoseStack.Pose m, int r, int g, int b, float u, float v, int light, float nx, float ny, float nz,
                             float... p) {
        for (int i = 0; i < 12; i += 3) {
            buf.addVertex(m, p[i], p[i + 1], p[i + 2]).setColor(r, g, b, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(m, nx, ny, nz);
        }
    }
}
