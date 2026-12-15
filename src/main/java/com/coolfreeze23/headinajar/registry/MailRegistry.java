package com.coolfreeze23.headinajar.registry;

import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.ScripItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Mailroom's entries (0.8.4): Noggin &amp; Sons Scrip (4.3). Always registered, so a world keeps its ids; shown in
 * the creative tab, and crafted, only where the copper nugget exists (with the supplier). Loaded from
 * {@code ModRegistry.register}, before its registers are handed to the bus.
 */
public final class MailRegistry {
    /** Company Scrip: a wage that is not a wage. */
    public static final DeferredItem<ScripItem> SCRIP = ModRegistry.ITEMS.register("scrip", () -> new ScripItem(new Item.Properties()));

    private MailRegistry() {
    }

    static void register(IEventBus bus) {
        bus.addListener(MailRegistry::tab);
    }

    /** Scrip after the rest of the mod's items, where there is a copper nugget to print it on. */
    private static void tab(BuildCreativeModeTabContentsEvent event) {
        CreativeCatalogue.personnelEntries(event, out -> {
            if (Copper.nugget().isPresent()) out.accept(SCRIP.get());
        });
    }
}
