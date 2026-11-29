package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The archive's client side (0.8.2): the Mirror Image's look and its cost, the double vision. */
public final class ArchiveClient {
    private ArchiveClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(ArchiveClient::renderers);
        com.coolfreeze23.headinajar.client.genes.DoubleVision.init();
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ArchiveRegistry.MIRROR_IMAGE.get(), MirrorImageRenderer::new);
    }
}
