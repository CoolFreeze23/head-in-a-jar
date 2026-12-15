package com.coolfreeze23.headinajar.registry;

import com.coolfreeze23.headinajar.entity.MirrorImage;
import com.coolfreeze23.headinajar.heritage.FossilSampleItem;
import com.coolfreeze23.headinajar.heritage.FragmentItem;
import com.coolfreeze23.headinajar.heritage.PreviousTenants;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The archive's entries (0.8.2, the Heritage Department): the Fossilised Sample (2.8), the Personnel Record (Fragment)
 * (2.9), and the Mirror Image, the decoy the illusioner's gene stands beside you. Loaded from
 * {@code ModRegistry.register}, before its registers are handed to the bus.
 */
public final class ArchiveRegistry {
    /** A vial with a pebble in it: a creature from before the company, by the site it was brushed out of. */
    public static final DeferredItem<FossilSampleItem> FOSSILISED_SAMPLE = ModRegistry.tabbed(ModRegistry.ITEMS.register("fossilised_sample",
            () -> new FossilSampleItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON))));

    /** A torn page of DORIS's records, numbered 1 to 12 by its data (the creative tab holds all twelve). */
    public static final DeferredItem<FragmentItem> PERSONNEL_RECORD = ModRegistry.ITEMS.register("personnel_record",
            () -> new FragmentItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    /** A decoy of its carrier: no mind of its own, never saved, gone at a touch or in five seconds. */
    public static final DeferredHolder<EntityType<?>, EntityType<MirrorImage>> MIRROR_IMAGE = ModRegistry.ENTITIES.register("mirror_image",
            () -> EntityType.Builder.<MirrorImage>of(MirrorImage::new, MobCategory.MISC).sized(0.6f, 1.8f).noSummon().noSave()
                    .clientTrackingRange(10).updateInterval(2).build("mirror_image"));

    private ArchiveRegistry() {
    }

    static void register(IEventBus bus) {
        bus.addListener(ArchiveRegistry::attributes);
        bus.addListener(ArchiveRegistry::tab);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(MIRROR_IMAGE.get(), MirrorImage.createAttributes().build());
    }

    /** The twelve fragments, numbered, after the rest of the mod's items. */
    private static void tab(BuildCreativeModeTabContentsEvent event) {
        CreativeCatalogue.personnelEntries(event, out -> {
            for (int n = 1; n <= PreviousTenants.FRAGMENTS; n++) out.accept(FragmentItem.numbered(n));
        });
    }
}
