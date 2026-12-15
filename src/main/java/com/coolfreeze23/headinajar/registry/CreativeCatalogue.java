package com.coolfreeze23.headinajar.registry;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaLogic;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static com.coolfreeze23.headinajar.module.ModuleType.*;
import static com.coolfreeze23.headinajar.registry.ModRegistry.*;
import static net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_TAB_ONLY;

/** The main tab owns search. Each department is a single screen of the same stock. */
final class CreativeCatalogue {
    private CreativeCatalogue() {}

    private enum Department {
        WORKSHOP("workshop", SURGICAL_WRENCH, CreativeCatalogue::workshop),
        JARS("jars", MODULES.get(WHEELS), CreativeCatalogue::jars),
        NETWORK("network", RELAY_GOGGLES, CreativeCatalogue::network),
        STAFF("staff", WorkRegistry.STAFF_LANYARD, CreativeCatalogue::staff),
        LAB("lab", SYRINGE, CreativeCatalogue::lab),
        GARAGE("garage", FRAMES.get(MechaFrame.HOPPER), CreativeCatalogue::garage),
        EQUIPMENT("equipment", MECHA_MODULES.get(MechaModule.DRILL), CreativeCatalogue::equipment);

        final String id;
        final ItemLike icon;
        final Consumer<Set<Item>> fill;

        Department(String id, ItemLike icon, Consumer<Set<Item>> fill) {
            this.id = id;
            this.icon = icon;
            this.fill = fill;
        }
    }

    static void registerDepartments() {
        var previous = HeadInAJar.id("main");
        for (Department department : Department.values()) {
            var predecessor = previous;
            TABS.register(department.id, () -> CreativeModeTab.builder()
                    .withTabsBefore(predecessor)
                    .title(Component.translatable("itemGroup.headinajar." + department.id))
                    .icon(() -> new ItemStack(department.icon))
                    .displayItems((params, out) -> {
                        var stock = new LinkedHashSet<Item>();
                        department.fill.accept(stock);
                        stock.forEach(item -> out.accept(item, PARENT_TAB_ONLY));
                    }).build());
            previous = HeadInAJar.id(department.id);
        }
    }

    /** The same event supplies numbered records and optional rewards to both views. */
    static void personnelEntries(BuildCreativeModeTabContentsEvent event, Consumer<CreativeModeTab.Output> entries) {
        if (event.getTab() == TAB.get()) entries.accept(event);
        else if (event.getTabKey().location().equals(HeadInAJar.id(Department.STAFF.id))) {
            entries.accept((stack, visibility) -> event.accept(stack, PARENT_TAB_ONLY));
        }
    }

    private static void add(Set<Item> stock, ItemLike... entries) {
        for (ItemLike entry : entries) stock.add(entry.asItem());
    }

    static void fill(CreativeModeTab.Output out, List<? extends ItemLike> registered) {
        // The first five rows are usable hotbars. First placement wins when the department follows.
        var stock = new LinkedHashSet<Item>();
        add(stock, GALVANIC_PILE_ITEM, Items.ROTTEN_FLESH, SEPARATION_CHAIR_ITEM, LIFE_SUPPORT_JAR,
                RELAY_GOGGLES, COLLAR_CAM, SALINE_BOTTLE, SUTURE_KIT, HEAD_SATCHEL);
        add(stock, module(MANIPULATOR_ARM), module(WHEELS), module(HOP_SPRINGS), CRADLE_ITEM, CHARGING_DOCK_ITEM,
                SALINE_MIXER_ITEM, ModFluids.SALINE.bucket, GLASS_PATCH, REPLACEMENT_BLADE);
        staffKit(stock);
        labKit(stock);
        framesAndLegs(stock);

        for (Department department : Department.values()) department.fill.accept(stock);

        // New tabbed items and fluids remain available. Records and copper rewards only enter via events.
        registered.forEach(entry -> stock.add(entry.asItem()));
        for (ModFluids.Set fluid : ModFluids.ALL) stock.add(fluid.bucket.get());
        stock.forEach(out::accept);
    }

    private static void workshop(Set<Item> stock) {
        add(stock, GALVANIC_PILE_ITEM, SEPARATION_CHAIR_ITEM, CHARGING_DOCK_ITEM, SALINE_MIXER_ITEM,
                SALINE_BOTTLE, ModFluids.SALINE.bucket, REPLACEMENT_BLADE, GLASS_PATCH, SURGICAL_WRENCH);
        add(stock, SURGICAL_STEEL_BLEND, SURGICAL_STEEL_INGOT, SURGICAL_STEEL_BLOCK_ITEM, NEURO_COPPER_WIRE,
                LENS, SERVO, EXCISION_HEAD, BOOTH_CONSOLE, SYNAPSE_CHIP);
        add(stock, LEYDEN_JAR_ITEM, TESLA_NODE_ITEM, TREADMILL_ITEM, SAFETY_PLACARD_ITEM, OIL_TAP, ModFluids.BROTH.bucket);
    }

    private static void jars(Set<Item> stock) {
        add(stock, LIFE_SUPPORT_JAR, COMPACT_JAR, REINFORCED_JAR, EXECUTIVE_JAR, CRADLE_ITEM,
                HEAD_SATCHEL, SUTURE_KIT, module(MANIPULATOR_ARM), module(WHEELS));
        add(stock, module(HOP_SPRINGS), module(PROPELLER), module(WATER_JET), module(SUCTION_CUPS), module(SPIDER_LEGS),
                module(SELF_RIGHTING_GYRO), module(TELEKINESIS), module(DRILL_BIT), module(MAGNET), module(NIGHT_LENS));
        add(stock, module(ARMOR_PLATING), module(HEAT_SHIELD), module(SHOCK_LID), module(SALINE_RECYCLER),
                module(LIFE_SIGN_MONITOR), module(HUB_ANTENNA), module(BODY_RECALL_BEACON), module(CORTEX_COPROCESSOR),
                module(SPEAKER_GRILLE), module(HAT_MOUNT), module(LACRIMAL_LASER));
        add(stock, SURGICAL_SAW, JARRED_HEAD, EMBALMING_FLUID, BODY_LOCKER_ITEM, BODY_PRINTER_ITEM, NEURAL_LACE,
                DOWNSIZING_TANK_ITEM, REDUCED_JAR, NEURAL_SOCKET_ITEM, LUNK_CHASSIS, ROVER_CHASSIS, SPIDER_WALKER_CHASSIS);
    }

    private static void network(Set<Item> stock) {
        add(stock, RELAY_GOGGLES, RELAY_GOGGLES_MK2, RELAY_GOGGLES_MK3, QUANTUM_GOGGLES,
                COLLAR_CAM, RELAY_MAST_ITEM, RELAY_MAST_MK2_ITEM, SIGNAL_JAMMER_ITEM, EMP_GRENADE);
        COLLAR_UPGRADES.values().forEach(upgrade -> stock.add(upgrade.get()));
        add(stock, QUANTUM_KNOT, ENTANGLED_PAIR, ENTANGLED_SHARD);
    }

    private static void staffKit(Set<Item> stock) {
        add(stock, WorkRegistry.STAFF_LANYARD, WorkRegistry.TIME_CLOCK_ITEM, WorkRegistry.CLIPBOARD,
                WorkRegistry.JOB_CARD, WorkRegistry.HARD_HAT, WorkRegistry.SUPERVISORS_WHISTLE,
                SecondRegistry.SECONDMENT_COLLAR, WorkRegistry.PERFORMANCE_REVIEW, WorkRegistry.SEPARATION_NOTICE);
    }

    private static void staff(Set<Item> stock) {
        staffKit(stock);
        add(stock, CONDOLENCE_CARD, EMPLOYEE_MOUNT_ITEM, TURRET_PEDESTAL_ITEM, CEREBRAL_ARRAY_ITEM, BOARD_ROOM_CORE);
    }

    private static void labKit(Set<Item> stock) {
        add(stock, SYRINGE, PRECISION_SYRINGE, LEVIATHAN_NEEDLE, CENTRIFUGE_ITEM, DNA_SEQUENCER_ITEM,
                GENE_SPLICER_ITEM, BIO_GEL, INJECTION_RIG_ITEM, GENE_WASH);
    }

    private static void lab(Set<Item> stock) {
        labKit(stock);
        add(stock, MARROW_DRILL, ECTO_TRAP, LEECH_JAR_ITEM, ArchiveRegistry.FOSSILISED_SAMPLE,
                BLOOD_SAMPLE, DNA_FRACTION, PLASMA_VIAL, SERUM_CASSETTE);
    }

    private static void framesAndLegs(Set<Item> stock) {
        add(stock, ASSEMBLY_GANTRY_ITEM);
        FRAMES.values().forEach(frame -> stock.add(frame.get()));
        // Put legs that get a Hopper moving before the accessories.
        MechaLogic.WALKING_LEGS.forEach(legs -> stock.add(mechaModule(legs)));
        MECHA_MODULES.forEach((part, item) -> {
            if (part.slot == MechaModule.Slot.LEGS) stock.add(item.get());
        });
    }

    private static void garage(Set<Item> stock) {
        framesAndLegs(stock);
        MECHA_MODULES.forEach((part, item) -> {
            if (part.slot == MechaModule.Slot.BACK || part.slot == MechaModule.Slot.CORE) stock.add(item.get());
        });
        add(stock, MECHA_PLATING, PLASMA_PELLET);
    }

    private static void equipment(Set<Item> stock) {
        MECHA_MODULES.forEach((part, item) -> {
            switch (part.slot) {
                case TORSO, ARM, SENSOR -> stock.add(item.get());
            }
        });
    }
}
