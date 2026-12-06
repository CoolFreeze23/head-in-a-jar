package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.copper.CopperMarks;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * The copper workforce's furniture, drawn (0.8.4): the marked statues ({@link StatueLooks}), the Archive's shelves
 * ({@link ShelfLooks}) and the Records Clerk's internal post ({@link ClerkPost}). One world pass after the block
 * entities, one tick, and the client's copy of the marks kept to what this game can see: a chunk's marks go with the
 * chunk, and all of them with the level or the connection.
 */
public final class CopperLooks {
    /** Statues dressed within this (blocks). */
    private static final double STATUES = 64;
    /** The shelves are looked through every this many ticks. */
    private static final int SCAN_EVERY = 4;
    /** The marks are checked against the chunks this game holds every this many ticks. */
    private static final int PRUNE_EVERY = 20;

    private static ClientLevel shownIn;

    private CopperLooks() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> ItemProperties.register(ModRegistry.JARRED_HEAD.get(),
                HeadInAJar.id("shelved"), (stack, level, entity, seed) -> ShelfLooks.shelved(stack))));
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener(
                (ResourceManagerReloadListener) manager -> CopperTextures.forget()));
        NeoForge.EVENT_BUS.addListener(CopperLooks::tick);
        NeoForge.EVENT_BUS.addListener(CopperLooks::render);
        NeoForge.EVENT_BUS.addListener(CopperLooks::unloaded);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> forget(null));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> forget(Minecraft.getInstance().level));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.Clone e) -> forget(Minecraft.getInstance().level));
    }

    /** The effect kinds drawn here. */
    public static void fx(Fx fx) {
        if (fx.kind() == Fx.CLERK_POST) ClerkPost.handle(fx);
    }

    /** Everything this client knew of the furniture, forgotten (a new level, or the connection gone). */
    private static void forget(ClientLevel now) {
        CopperMarks.forgetAll();
        ShelfLooks.forget();
        ClerkPost.forget();
        CopperTextures.forget();
        shownIn = now;
    }

    /** Keeps what is known to the level being shown (a dimension change brings a new level and new chunks). */
    private static void sameLevel() {
        ClientLevel now = Minecraft.getInstance().level;
        if (now != shownIn) forget(now);
    }

    private static void unloaded(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel level && level == shownIn) CopperMarks.forgetChunk(event.getChunk().getPos().toLong());
    }

    /**
     * The marks of chunks this game no longer holds, forgotten. A chunk dropped from the client's cache does not always
     * say so (a long teleport replaces the cache's window whole), so the copy is also checked against the cache.
     */
    private static void prune(ClientLevel level) {
        Set<Long> gone = new HashSet<>();
        for (CopperMarks.Mark mark : CopperMarks.all()) {
            int cx = mark.pos().getX() >> 4, cz = mark.pos().getZ() >> 4;
            if (!level.hasChunk(cx, cz)) gone.add(ChunkPos.asLong(cx, cz));
        }
        for (long chunk : gone) CopperMarks.forgetChunk(chunk);
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        sameLevel();
        if (mc.isPaused()) return;
        if (mc.level.getGameTime() % SCAN_EVERY == 0) ShelfLooks.scan(mc.level, mc.player.blockPosition());
        if (mc.level.getGameTime() % PRUNE_EVERY == 0) prune(mc.level);
        ClerkPost.tick(mc.level);
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;
        sameLevel();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack() == null ? new PoseStack() : event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float now = level.getGameTime() + partial;
        Set<BlockPos> clocks = new HashSet<>();
        for (CopperMarks.Mark mark : CopperMarks.all()) {
            BlockPos pos = mark.pos();
            if (CopperMarks.weekOf(mark) >= 0 && clocks.add(mark.link()) && mark.link().distToCenterSqr(cam) < STATUES * STATUES
                    && level.isLoaded(mark.link())) {
                StatueLooks.clockCard(pose, buffers, level, cam, mark);
            }
            if (pos.distToCenterSqr(cam) > STATUES * STATUES || !level.isLoaded(pos)) continue;
            // the bunting reaches from the statue to its clock, so a Mascot is kept while either is in sight
            AABB box = new AABB(pos).inflate(0.1);
            if (CopperMarks.weekOf(mark) >= 0) box = box.minmax(new AABB(mark.link()));
            if (event.getFrustum() != null && !event.getFrustum().isVisible(box)) continue;
            StatueLooks.draw(pose, buffers, level, cam, mark, now);
        }
        ShelfLooks.render(pose, buffers, level, cam, event.getFrustum());
        ClerkPost.render(pose, buffers, level, cam, partial);
        buffers.endBatch();
    }
}
