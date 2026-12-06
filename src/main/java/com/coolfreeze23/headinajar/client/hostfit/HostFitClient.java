package com.coolfreeze23.headinajar.client.hostfit;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;

/** 0.8.4: wires the host fittings in (the layer on every living renderer, the fit files, the seat's origin). */
public final class HostFitClient {
    private HostFitClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(HostFitClient::layers);
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener(new HostFit.Loader()));
        // 0.8.4: a seconded head's size, as this client was told its jar (null: none seated)
        com.coolfreeze23.headinajar.form.Downsizing.clientSecondee = e -> {
            var seen = com.coolfreeze23.headinajar.client.second.SecondeeClient.of(e);
            return seen != null && seen.seated ? com.coolfreeze23.headinajar.form.Downsizing.reduced(seen.jar) : null;
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, HostFitClient::pre);
        // a seat is fresh for the frame it was drawn in and the next (counted in frames, so a stall does not age it)
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderFrameEvent.Pre e) -> HostFit.frame++);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> HostFit.forget());
        // a fit's variant picked in the client config shows at once
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Loading e) -> refit(e.getConfig()));
        modBus.addListener((net.neoforged.fml.event.config.ModConfigEvent.Reloading e) -> refit(e.getConfig()));
    }

    private static void refit(net.neoforged.fml.config.ModConfig config) {
        if (config.getSpec() == com.coolfreeze23.headinajar.Config.CLIENT_SPEC) HostFit.choose();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void layers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            if (event.getRenderer(type) instanceof LivingEntityRenderer living) living.addLayer(new HostFitLayer(living));
        }
    }

    /** Before anything moves the pose (a rotting body's sag comes later, and the seat goes down with it). */
    private static void pre(RenderLivingEvent.Pre<?, ?> event) {
        if (HostFit.of(event.getEntity()) != null) HostFit.origin(event.getEntity(), event.getPoseStack());
    }
}
