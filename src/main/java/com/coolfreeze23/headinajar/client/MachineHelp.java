package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.item.MechaModuleItem;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.mixin.CareerProgressAccess;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.block.LabMachines;
import com.coolfreeze23.headinajar.form.Downsizing;
import com.coolfreeze23.headinajar.item.MechaFrameItem;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.menu.BodyPrinterMenu;
import com.coolfreeze23.headinajar.menu.LabMenu;
import com.coolfreeze23.headinajar.menu.MachineMenu;
import com.coolfreeze23.headinajar.menu.SalineMixerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

import java.util.Locale;

/** Read only synced menu state. A running process keeps the progress arrow, with no checklist over it. */
final class MachineHelp {
    private MachineHelp() {}

    static boolean seatWithdrawn(MachineMenu menu, int slot) {
        return (slot == CerebralArrayBlockEntity.WING_L || slot == CerebralArrayBlockEntity.WING_R)
                && CerebralArrayBlockEntity.belled(menu.getSlot(CerebralArrayBlockEntity.GALLERY).getItem());
    }

    static Component hint(String key, Object... args) {
        return Component.translatable("gui.headinajar.machine." + key, args);
    }

    static Component next(MachineMenu menu, int status) {
        if (menu instanceof SalineMixerMenu) {
            // Bottling is independent of mixing and keeps working when the batch is paused.
            if (menu.getSlot(4).hasItem()) return hint("collect");
            if (menu.data(2) >= 250 && !menu.getSlot(3).hasItem()) return hint("bottle");
            if (status == MachineMenu.OUTPUT_BLOCKED) return null;
            if (menu.data(1) < 1000) return hint("water");
            if (!menu.getSlot(0).hasItem()) return hint("sugar");
            if (!menu.getSlot(1).hasItem()) return hint("kelp");
            if (!menu.getSlot(2).hasItem()) return hint("redstone");
            return status == MachineMenu.NO_POWER ? hint("power") : null;
        }
        if (!(menu instanceof LabMenu lab)) return null;
        return switch (lab.kind) {
            case CENTRIFUGE, DOWNSIZING_TANK -> {
                boolean spin = lab.kind == LabMenu.Kind.CENTRIFUGE;
                if (status == MachineMenu.NO_POWER) yield hint("power");
                if (status == MachineMenu.OUTPUT_BLOCKED) yield hint("clear");
                if (status == MachineMenu.UNREADABLE) yield hint("replace");
                if (!menu.getSlot(0).hasItem()) {
                    if (menu.data(1) > 0) yield null;
                    if (menu.getSlot(spin ? 1 : 3).hasItem()) yield hint(spin ? "sequence" : "collect");
                    yield hint(spin ? "sample" : "head");
                }
                if (spin || status != MachineMenu.NO_INPUT) yield null;
                if (Downsizing.refusal(menu.getSlot(0).getItem()) != null) yield hint("smaller");
                if (!menu.getSlot(1).hasItem()) yield hint("sponge");
                if (menu.getSlot(1).getItem().is(Items.WET_SPONGE)) yield hint("dry");
                yield hint("saline");
            }
            case INJECTION_RIG -> {
                if (!menu.getSlot(0).hasItem()) yield hint("serum");
                if (menu.data(0) * 10 < LabMachines.InjectionRig.COST) yield hint("charge");
                yield Component.translatable("gui.headinajar.rig.how");
            }
            case CEREBRAL_ARRAY -> {
                if (menu.data(3) == 0) yield hint("seat");
                yield menu.data(2) == 0 ? hint("broth") : null;
            }
            // These screens already use the strip above the inventory for their controls.
            case DNA_SEQUENCER, GENE_SPLICER -> null;
        };
    }

    private static boolean earned(ClientAdvancements tasks, String id) {
        var holder = tasks.get(HeadInAJar.id(id));
        if (holder == null || !(tasks instanceof CareerProgressAccess access)) return false;
        var progress = access.headinajar$progress().get(holder);
        return progress != null && progress.isDone();
    }

    /** No extra packets or polling, and no promise of another port if this frame already has one fitted. */
    private static boolean suggestPort(MachineMenu menu, int totalSlots) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return false;
        var tasks = connection.getAdvancements();
        if (!earned(tasks, "gene_read") || !(earned(tasks, "assembled") || earned(tasks, "boarded"))) return false;
        for (int i = 0; i < totalSlots; i++) {
            var stack = menu.getSlot(AssemblyGantryBlockEntity.FIRST_MODULE + i).getItem();
            if (stack.getItem() instanceof MechaModuleItem part && part.type() == MechaModule.BIO_INTEGRATION_PORT)
                return false;
        }
        return true;
    }

    static Component slot(MachineMenu menu, int slot) {
        if (menu instanceof SalineMixerMenu) return switch (slot) {
            case 0 -> Items.SUGAR.getDescription();
            case 1 -> hint("kelp_types");
            case 2 -> Items.REDSTONE.getDescription();
            case 3 -> Items.GLASS_BOTTLE.getDescription();
            default -> hint("output");
        };
        if (menu instanceof BodyPrinterMenu) return switch (slot) {
            case 0 -> Items.ROTTEN_FLESH.getDescription();
            case 1 -> Items.BONE_BLOCK.getDescription();
            case 2 -> Items.REDSTONE_BLOCK.getDescription();
            case 3 -> Items.SLIME_BALL.getDescription();
            default -> null; // The template has its own lock and specimen information.
        };
        if (menu instanceof AssemblyGantryMenu) {
            if (slot == AssemblyGantryBlockEntity.SLOT_PLATING) return hint("repair");
            if (slot == AssemblyGantryBlockEntity.SLOT_FRAME
                    || !(menu.getSlot(AssemblyGantryBlockEntity.SLOT_FRAME).getItem().getItem() instanceof MechaFrameItem frame))
                return hint("frame");
            int i = slot - AssemblyGantryBlockEntity.FIRST_MODULE;
            if (i >= frame.frame().totalSlots()) return hint("unused");
            var type = frame.frame().slotAt(i);
            String kind = type.name().toLowerCase(Locale.ROOT);
            var label = hint("module", Component.translatable("mecha_slot.headinajar." + kind));
            if (type == MechaModule.Slot.TORSO && suggestPort(menu, frame.frame().totalSlots())) {
                return label.copy().append("\n").append(hint("gantry.crossover",
                        ModRegistry.mechaModule(MechaModule.BIO_INTEGRATION_PORT).getDescription()));
            }
            return label;
        }
        if (!(menu instanceof LabMenu lab)) return null;
        return switch (lab.kind) {
            case CENTRIFUGE -> slot == 0 ? hint("samples") : hint("output");
            case DNA_SEQUENCER -> Component.translatable("gui.headinajar.sequencer.insert");
            case GENE_SPLICER -> switch (slot) {
                case LabMachines.Splicer.SLOT_CATALYST -> hint("catalyst");
                case LabMachines.Splicer.SLOT_GEL -> Component.translatable("item.headinajar.bio_gel");
                case LabMachines.Splicer.SLOT_BOTTLE -> Items.GLASS_BOTTLE.getDescription();
                default -> hint("output");
            };
            case INJECTION_RIG -> Component.translatable("item.headinajar.serum_cassette");
            case DOWNSIZING_TANK -> switch (slot) {
                case 0 -> Component.translatable("item.headinajar.jarred_head");
                case 1 -> hint("sponge");
                case 2 -> Component.translatable("item.headinajar.saline_bottle");
                default -> hint("output");
            };
            case CEREBRAL_ARRAY -> {
                if (slot == CerebralArrayBlockEntity.SLOT_CORE) yield Component.translatable("item.headinajar.board_room_core");
                if (slot == CerebralArrayBlockEntity.GALLERY) yield hint("gallery");
                if (seatWithdrawn(menu, slot))
                    yield Component.translatable("refusal.headinajar.array.seat_withdrawn");
                yield hint("seat");
            }
        };
    }
}
