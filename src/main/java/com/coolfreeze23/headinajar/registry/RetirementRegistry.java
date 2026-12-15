package com.coolfreeze23.headinajar.registry;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.MascotFile;
import com.coolfreeze23.headinajar.copper.Retiree;
import com.coolfreeze23.headinajar.copper.RetireeLoot;
import com.coolfreeze23.headinajar.item.LongServiceCertificateItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Retirement and the Mascot's entries (0.8.4, 4.6 and 4.7): the Long Service Certificate, the two files a copper golem
 * statue can carry as data components on its block entity (a retiree's, the Mascot's), and the loot modifier that
 * carries them onto the statue's item when it is mined (the statue's own loot table copies only its custom name).
 * Loaded from {@code ModRegistry.register}, before its registers are handed to the bus.
 */
public final class RetirementRegistry {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HeadInAJar.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, HeadInAJar.MOD_ID);

    /** HR's certificate for a member of staff who retired: never crafted; read by hovering. In the tab only with copper golems. */
    public static final DeferredItem<LongServiceCertificateItem> LONG_SERVICE_CERTIFICATE = ModRegistry.ITEMS.register("long_service_certificate",
            () -> new LongServiceCertificateItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    /** A retired member of staff's file, on its statue (and on the statue's item while it is carried). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Retiree>> RETIREE = COMPONENTS.register("retiree",
            () -> DataComponentType.<Retiree>builder().persistent(Retiree.CODEC).networkSynchronized(Retiree.STREAM).build());

    /** The Mascot's file: the week its clock read last, and its Employee of the Month. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MascotFile>> MASCOT = COMPONENTS.register("mascot",
            () -> DataComponentType.<MascotFile>builder().persistent(MascotFile.CODEC).networkSynchronized(MascotFile.STREAM).build());

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<RetireeLoot>> RETIREE_LOOT =
            LOOT_MODIFIERS.register("statue_files", () -> RetireeLoot.CODEC);

    private RetirementRegistry() {
    }

    static void register(IEventBus bus) {
        COMPONENTS.register(bus);
        LOOT_MODIFIERS.register(bus);
        bus.addListener(RetirementRegistry::tab);
    }

    /** The certificate in the creative tab, where there are copper golems to retire. */
    private static void tab(BuildCreativeModeTabContentsEvent event) {
        CreativeCatalogue.personnelEntries(event, out -> {
            if (Copper.present()) out.accept(LONG_SERVICE_CERTIFICATE.get());
        });
    }
}
