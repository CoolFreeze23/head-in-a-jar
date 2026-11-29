package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.heritage.PictoNet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * The pictures on containers (2.10), drawn: each sherd's own decorated-pot picture, a small clay plaque on the face it
 * was glued to, lit by the block in front of it. What this game knows comes from {@link PictoNet}: a chunk's pictures
 * with the chunk, and each change; they are forgotten with the chunk, the level and the connection.
 */
public final class PictogramClient {
    /** The plaque: a pot side's own shape (14 by 16), at five eighths of the face's height. */
    private static final float HALF_W = 0.27f, HALF_H = 0.31f;
    /** How far in front of the face it sits (a sign's thickness). */
    private static final float PROUD = 0.004f;
    /** Drawn only this near (blocks). */
    private static final double RANGE = 48;

    private static final Map<Long, PictoNet.Entry> SHOWN = new HashMap<>();
    private static ClientLevel shownIn;

    private PictogramClient() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(PictogramClient::render);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> clear(null));
        NeoForge.EVENT_BUS.addListener(PictogramClient::unloaded);
    }

    private static void clear(ClientLevel now) {
        SHOWN.clear();
        shownIn = now;
    }

    /** Keeps the pictures to the level being shown. */
    private static void sameLevel() {
        ClientLevel now = Minecraft.getInstance().level;
        if (now != shownIn) clear(now);
    }

    /** The payload's handler. */
    public static void shown(PictoNet.Shown msg) {
        sameLevel();
        if (msg.chunk() != PictoNet.Shown.CHANGES) forget(new ChunkPos(msg.chunk()));
        for (PictoNet.Entry e : msg.entries()) {
            if (e.sherd().isEmpty()) SHOWN.remove(e.pos().asLong());
            else SHOWN.put(e.pos().asLong(), e);
        }
    }

    /** What this game knows of the picture at a block (tests, the smoke client): its sherd, or null. */
    public static ResourceLocation at(BlockPos pos) {
        PictoNet.Entry e = SHOWN.get(pos.asLong());
        return e == null ? null : e.sherdId();
    }

    private static void forget(ChunkPos chunk) {
        Iterator<PictoNet.Entry> it = SHOWN.values().iterator();
        while (it.hasNext()) {
            BlockPos p = it.next().pos();
            if (p.getX() >> 4 == chunk.x && p.getZ() >> 4 == chunk.z) it.remove();
        }
    }

    private static void unloaded(ChunkEvent.Unload event) {
        if (event.getLevel() == shownIn && !SHOWN.isEmpty()) forget(event.getChunk().getPos());
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        sameLevel();
        if (SHOWN.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack() == null ? new PoseStack() : event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        boolean drew = false;
        for (PictoNet.Entry e : SHOWN.values()) {
            BlockPos pos = e.pos();
            if (pos.distToCenterSqr(cam) > RANGE * RANGE || !level.isLoaded(pos)) continue;
            if (event.getFrustum() != null && !event.getFrustum().isVisible(new AABB(pos).inflate(0.05))) continue;
            ResourceLocation id = e.sherdId();
            Item item = id == null ? null : BuiltInRegistries.ITEM.get(id);
            Material material = item == null ? null : Sheets.getDecoratedPotMaterial(DecoratedPotPatterns.getPatternFromItem(item));
            if (material == null) material = Sheets.DECORATED_POT_SIDE;
            Direction face = e.faceDir(), up = e.upDir();
            if (up.getAxis() == face.getAxis()) up = face.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
            int light = LevelRenderer.getLightColor(level, pos.relative(face));
            plaque(material.buffer(buffers, RenderType::entityCutoutNoCull), pose.last(), cam, pos, face, up, light);
            drew = true;
        }
        if (drew) buffers.endBatch(RenderType.entityCutoutNoCull(Sheets.DECORATED_POT_SHEET));
    }

    /** One plaque: the pot side's picture (u 1 to 15 of 16, the whole height), upright for its reader. */
    private static void plaque(VertexConsumer vc, PoseStack.Pose pose, Vec3 cam, BlockPos pos, Direction face, Direction up, int light) {
        Vector3f n = face.step(), u = up.step();
        // the reader's right: up across the face's normal
        Vector3f r = new Vector3f(u).cross(n);
        float cx = (float) (pos.getX() + 0.5 - cam.x) + n.x * (0.5f + PROUD);
        float cy = (float) (pos.getY() + 0.5 - cam.y) + n.y * (0.5f + PROUD);
        float cz = (float) (pos.getZ() + 0.5 - cam.z) + n.z * (0.5f + PROUD);
        float u0 = 1 / 16f, u1 = 15 / 16f;
        corner(vc, pose, cx, cy, cz, r, u, -HALF_W, HALF_H, u0, 0, light, n);
        corner(vc, pose, cx, cy, cz, r, u, -HALF_W, -HALF_H, u0, 1, light, n);
        corner(vc, pose, cx, cy, cz, r, u, HALF_W, -HALF_H, u1, 1, light, n);
        corner(vc, pose, cx, cy, cz, r, u, HALF_W, HALF_H, u1, 0, light, n);
    }

    private static void corner(VertexConsumer vc, PoseStack.Pose pose, float cx, float cy, float cz, Vector3f r, Vector3f u, float a, float b,
                               float tu, float tv, int light, Vector3f n) {
        vc.addVertex(pose, cx + r.x * a + u.x * b, cy + r.y * a + u.y * b, cz + r.z * a + u.z * b)
                .setColor(255, 255, 255, 255).setUv(tu, tv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, n.x, n.y, n.z);
    }
}
