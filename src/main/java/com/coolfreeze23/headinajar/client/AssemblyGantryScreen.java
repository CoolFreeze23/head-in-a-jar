package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.item.MechaFrameItem;
import com.coolfreeze23.headinajar.item.MechaModuleItem;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaLogic;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.EnumSet;
import java.util.Locale;

public class AssemblyGantryScreen extends MachineScreen<AssemblyGantryMenu> {
    private static final int ENERGY_CAPACITY = 100_000;
    private static final int ACTION_Y = AssemblyGantryMenu.INV_Y - 28;
    private static final int STEP_Y = ACTION_Y - 11;
    private static final int STATS_Y = AssemblyGantryMenu.INV_Y - 11;

    public AssemblyGantryScreen(AssemblyGantryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        energy(ENERGY_CAPACITY);
        imageHeight = AssemblyGantryMenu.INV_Y + 82;
        hideInventoryLabel();
        button(6, ACTION_Y, 50, 14, "gui.headinajar.gantry.assemble", AssemblyGantryMenu.ASSEMBLE);
        button(57, ACTION_Y, 64, 14, "gui.headinajar.gantry.disassemble", AssemblyGantryMenu.DISASSEMBLE);
        button(122, ACTION_Y, 48, 14, "gui.headinajar.gantry.repair", AssemblyGantryMenu.REPAIR);
        button(117, 55, 13, 14, "<", AssemblyGantryMenu.PREV);
        button(130, 55, 13, 14, ">", AssemblyGantryMenu.NEXT);
        button(145, 55, 13, 14, "-", AssemblyGantryMenu.MINUS);
        button(158, 55, 13, 14, "+", AssemblyGantryMenu.PLUS);
    }

    @Override
    protected int panelTop(int centeredTop) {
        // Reserve one vanilla recipe toast (160 × 32) without moving the controls as it slides in.
        if (leftPos + imageWidth <= width - 160) return centeredTop;
        return Math.max(centeredTop, Math.min(32, height - imageHeight - 2));
    }

    private MechaFrame frame() {
        return menu.getSlot(AssemblyGantryBlockEntity.SLOT_FRAME).getItem().getItem() instanceof MechaFrameItem f ? f.frame() : null;
    }

    /** The charge the energy gauge shows: a drop (a repair's top-up, an assembly) runs down over about two seconds. */
    private float shownEnergy = -1;
    private float dropPerTick;
    private long lastGaugeTick = -1;

    @Override
    protected long shownAmount(Gauge gauge) {
        if (gauge.index() != 0) return super.shownAmount(gauge);
        int target = (int) super.shownAmount(gauge);
        long tick = minecraft.level == null ? 0 : minecraft.level.getGameTime();
        if (shownEnergy < 0 || target > shownEnergy) {
            shownEnergy = target;
            dropPerTick = 0;
        } else if (target < shownEnergy) {
            if (dropPerTick == 0) dropPerTick = Math.max(1, (shownEnergy - target) / 40f);
            if (tick != lastGaugeTick) shownEnergy = Math.max(target, shownEnergy - dropPerTick * Math.max(1, tick - lastGaugeTick));
            if (shownEnergy <= target) dropPerTick = 0;
        }
        lastGaugeTick = tick;
        return (long) shownEnergy;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        super.renderBg(g, partialTick, mouseX, mouseY);
        MechaFrame frame = frame();
        int selected = menu.data(1);
        for (int i = 0; i < AssemblyGantryBlockEntity.MODULE_SLOTS; i++) {
            Slot slot = menu.getSlot(AssemblyGantryBlockEntity.FIRST_MODULE + i);
            int sx = leftPos + slot.x, sy = topPos + slot.y;
            if (frame != null && misplaced(frame, i, slot.getItem())) {
                g.renderOutline(sx - 1, sy - 1, 18, 18, 0xFFFF5030);
            } else if (frame == null || i >= frame.totalSlots()) {
                g.blit(ConsoleArt.CONTROLS, sx - 1, sy - 1, 0, 184, 18, 18);
            } else {
                int tint = switch (frame.slotAt(i)) {
                    case LEGS -> 0x4060C060;
                    case BACK -> 0x406080E0;
                    case CORE -> 0x40E0C040;
                    case TORSO -> 0x40A0A0A0;
                    case ARM -> 0x40E06060;
                    case SENSOR -> 0x40C060E0;
                };
                g.fill(sx, sy, sx + 16, sy + 16, tint);
                if (!slot.hasItem()) ConsoleArt.module(frame.slotAt(i)).draw(g, sx, sy);
                if (i == selected) g.renderOutline(sx - 1, sy - 1, 18, 18, 0xFFFFFF60);
            }
        }
    }

    private static boolean misplaced(MechaFrame frame, int i, ItemStack stack) {
        return !stack.isEmpty() && (!(stack.getItem() instanceof MechaModuleItem part) || part.type().slot != frame.slotAt(i));
    }

    // Decode a disassembled frame's saved genes only when its component changes.
    private CustomData frameData;
    private int savedSerums;

    private int savedSerums() {
        ItemStack stack = menu.getSlot(AssemblyGantryBlockEntity.SLOT_FRAME).getItem();
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != frameData) {
            frameData = data;
            savedSerums = MechaFrameItem.genes(stack).map(genes -> genes.serums.size()).orElse(0);
        }
        return savedSerums;
    }

    private Component detail;

    /** One prompt. The server still checks the actual build, pad clearance and world collisions on the click. */
    private Component assemblyStep(MechaFrame frame, int wrong, EnumSet<MechaModule> fitted, boolean locked, boolean hovering) {
        if (minecraft.level != null && minecraft.level.getBlockEntity(menu.pos()) instanceof AssemblyGantryBlockEntity gantry) {
            if (gantry.job() != AssemblyGantryBlockEntity.JOB_NONE) return MachineHelp.hint("gantry.wait");
            if (gantry.loaded()) return MachineHelp.hint("gantry.pad");
        }
        if (frame == null) return MachineHelp.hint("frame");
        if (wrong >= 0) return MachineHelp.hint("gantry.move", wrong + 1);
        if (!MechaLogic.walks(frame, fitted::contains)) {
            if (hovering) {
                var options = Component.empty().append(MachineHelp.hint("gantry.options"));
                for (MechaModule legs : MechaLogic.WALKING_LEGS)
                    options.append("\n").append(ModRegistry.mechaModule(legs).getDescription());
                detail = options;
            }
            return MachineHelp.hint("gantry.legs", ModRegistry.mechaModule(MechaLogic.WALKING_LEGS.getFirst()).getDescription());
        }
        int energy = menu.data(0) * 10;
        if (energy < AssemblyGantryBlockEntity.ASSEMBLE_COST) {
            if (hovering) detail = MachineHelp.hint("power");
            return MachineHelp.hint("gantry.charge", energy, AssemblyGantryBlockEntity.ASSEMBLE_COST);
        }
        int ports = frame.genePorts() + (fitted.contains(MechaModule.BIO_INTEGRATION_PORT) ? 1 : 0);
        if (savedSerums() > ports) {
            if (hovering) detail = Component.translatable("refusal.headinajar.gantry.saved_serums", savedSerums, ports);
            return MachineHelp.hint("gantry.port", ModRegistry.mechaModule(MechaModule.BIO_INTEGRATION_PORT).getDescription());
        }
        if (locked) {
            if (hovering) detail = lockTip();
            return MachineHelp.hint("gantry.load");
        }
        return MachineHelp.hint("gantry.assemble");
    }

    private static Component lockTip() {
        return Component.translatable("gui.headinajar.gantry.locked_tip", Math.round(MechaLogic.LOAD_LOCK * 100));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (detail != null) g.renderTooltip(font, font.split(detail, Math.min(185, width - 24)), mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        drawFitted(g, title, 8, titleLabelY, 98, 0x3D3332);
        MechaFrame frame = frame();
        detail = null;
        int x = mouseX - leftPos, y = mouseY - topPos;
        boolean hovering = x >= 8 && x < 168 && y >= STEP_Y && y < STEP_Y + 9;
        if (frame == null) {
            drawFitted(g, assemblyStep(null, -1, EnumSet.noneOf(MechaModule.class), false, hovering), 8, STEP_Y, 160, 0x204D45);
            drawFitted(g, playerInventoryTitle, 8, STATS_Y, 160, 0x404040);
            return;
        }
        int mass = frame.dryMass, power = Math.round(frame.idleDrain()), wrong = -1;
        EnumSet<MechaModule> fitted = EnumSet.noneOf(MechaModule.class);
        for (int i = 0; i < AssemblyGantryBlockEntity.MODULE_SLOTS; i++) {
            ItemStack stack = menu.getSlot(AssemblyGantryBlockEntity.FIRST_MODULE + i).getItem();
            if (misplaced(frame, i, stack)) {
                if (wrong < 0) wrong = i;
            } else if (stack.getItem() instanceof MechaModuleItem m) {
                fitted.add(m.type());
                mass += m.type().mass;
                power += m.type().idlePower;
            }
        }
        float load = mass / (float) frame.load;
        boolean locked = load > MechaLogic.LOAD_LOCK;
        drawFitted(g, assemblyStep(frame, wrong, fitted, locked, hovering), 8, STEP_Y, 160, 0x204D45);
        Component massLine = Component.translatable(locked ? "gui.headinajar.gantry.mass_locked" : "gui.headinajar.gantry.mass", mass, frame.load);
        drawFitted(g, massLine, 8, STATS_Y, 84, load > 1 ? 0x94282A : 0x404040);
        if (locked && x >= 8 && x < 8 + Math.min(85, font.width(massLine)) && y >= STATS_Y - 1 && y < STATS_Y + 9)
            detail = lockTip();
        int selected = menu.data(1);
        ItemStack sel = selected < frame.totalSlots() ? menu.getSlot(AssemblyGantryBlockEntity.FIRST_MODULE + selected).getItem() : ItemStack.EMPTY;
        String kind = selected < frame.totalSlots() ? frame.slotAt(selected).name().toLowerCase(Locale.ROOT) : "torso";
        Component slotLine = sel.getItem() instanceof MechaModuleItem m && m.type().slider != null
                ? Component.translatable("gui.headinajar.gantry.slider", Component.translatable("mecha_slider.headinajar." + m.type().slider), MechaModuleItem.slider(sel))
                : Component.translatable("mecha_slot.headinajar." + kind);
        drawFitted(g, slotLine, 99, STATS_Y, 69, 0x404040);
        drawFitted(g, Component.translatable("gui.headinajar.gantry.power", power, frame.heatCap), 110, titleLabelY, 58, 0x404849);
    }
}
