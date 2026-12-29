package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.menu.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

/** Each machine has its own faceplate. Synced menu values drive the instruments and input hints. */
public class MachineScreen<M extends MachineMenu> extends AbstractContainerScreen<M> {
    /** A vertical gauge: data index, capacity, colour, and a tooltip key taking the amount and capacity. */
    public record Gauge(int x, int y, int w, int h, int index, int capacity, int scale, int color, String key) {
    }

    /** A left-to-right progress arrow filled from data[index] / max. */
    public record Arrow(int x, int y, int index, int max) {
    }

    private record StatusLine(int x, int y, String key, int[] indexes) {}
    private record WrappedLine(int x, int y, int width, String key) {}
    private record MenuButton(int x, int y, int width, int height, String key, int id) {}

    private final ResourceLocation panel;
    private final List<Gauge> gauges = new ArrayList<>();
    private final List<Arrow> arrows = new ArrayList<>();
    private final List<StatusLine> lines = new ArrayList<>();
    private final List<WrappedLine> wrapped = new ArrayList<>();
    private final List<MenuButton> buttons = new ArrayList<>();
    private boolean inventoryLabel = true;

    public MachineScreen(M menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        panel = ConsoleArt.panel(BuiltInRegistries.MENU.getKey(menu.getType()).getPath());
        titleLabelY = 5;
        inventoryLabelY = 74;
    }

    public MachineScreen<M> hideInventoryLabel() {
        inventoryLabelY = 10_000;
        return this;
    }

    public MachineScreen<M> energy(int capacity) {
        gauges.add(new Gauge(8, 17, 6, 56, 0, capacity, 10, 0xFF3FD8F0, "gui.headinajar.energy"));
        return this;
    }

    public MachineScreen<M> gauge(int x, int y, int w, int h, int index, int capacity, int color, String key) {
        gauges.add(new Gauge(x, y, w, h, index, capacity, 1, color, key));
        return this;
    }

    /** An arrow whose length is itself a synced number (a batch shortened by staff): max = data[maxIndex]. */
    public MachineScreen<M> arrowOf(int x, int y, int index, int maxIndex) {
        arrows.add(new Arrow(x, y, index, -1 - maxIndex));
        return this;
    }

    public MachineScreen<M> arrow(int x, int y, int index, int max) {
        arrows.add(new Arrow(x, y, index, max));
        return this;
    }

    /** A status line at (x, y): translation key and the data indexes passed to it. */
    public MachineScreen<M> line(int x, int y, String key, int... indexes) {
        lines.add(new StatusLine(x, y, key, indexes.clone()));
        return this;
    }

    /** A line of text at (x, y) wrapped to {@code width} pixels, one line under the other (for text that differs in length by language). */
    public MachineScreen<M> wrappedLine(int x, int y, int width, String key) {
        wrapped.add(new WrappedLine(x, y, width, key));
        return this;
    }

    /** No "Inventory" label over the player's slots (its row is used by the machine's own text). */
    public MachineScreen<M> noInventoryLabel() {
        inventoryLabel = false;
        return this;
    }

    /** A button that sends menu button {@code id}. */
    public MachineScreen<M> button(int x, int y, int w, int h, String key, int id) {
        buttons.add(new MenuButton(x, y, w, h, key, id));
        return this;
    }

    protected int panelTop(int centeredTop) {
        return centeredTop;
    }

    @Override
    protected void init() {
        super.init();
        topPos = panelTop(topPos);
        for (MenuButton button : buttons) {
            addRenderableWidget(new ConsoleButton(leftPos + button.x, topPos + button.y, button.width, button.height,
                    Component.translatable(button.key), btn -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button.id),
                    button == buttons.getFirst()));
        }
    }

    // The Directory takes the whole panel, without a machine or player inventory underneath.
    void drawPanel(GuiGraphics g) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        g.fill(x + 3, y + 3, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFC6C6C6);
    }

    /** The coordinates are the top left of the 16x16 item, inside the frame. */
    static void drawSlotFrame(GuiGraphics g, int sx, int sy) {
        g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
        g.fill(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
        g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.blit(panel, x, y, 0, 0, imageWidth, imageHeight);
        for (Slot slot : menu.slots) {
            if (!(slot instanceof MachineMenu.MachineSlot)) break;
            if (slot.hasItem()) continue;
            ConsoleArt.Socket stencil = ConsoleArt.input(menu, slot.index);
            if (stencil != null) stencil.draw(g, x + slot.x, y + slot.y);
        }
        for (Gauge gauge : gauges) {
            int fill = Math.clamp(shownAmount(gauge) * gauge.h / Math.max(1, gauge.capacity), 0, gauge.h);
            ConsoleArt.gauge(g, x + gauge.x, y + gauge.y, gauge.w, gauge.h, fill, gauge.color);
            if (gauge.w >= 12 && minecraft.level != null && menu.statusIndex() >= 0
                    && menu.data(menu.statusIndex()) == MachineMenu.RUNNING) {
                ConsoleMotion.bubble(g, x + gauge.x + 5, y + gauge.y + gauge.h - 2, fill - 3, minecraft.level.getGameTime());
            }
        }
        ConsoleMotion.machine(g, menu, x, y);
        for (Arrow arrow : arrows) {
            int max = arrow.max < 0 ? menu.data(-1 - arrow.max) : arrow.max;
            ConsoleArt.progress(g, x + arrow.x, y + arrow.y, menu.data(arrow.index), max);
        }
    }

    protected long shownAmount(Gauge gauge) {
        return (long) menu.data(gauge.index) * gauge.scale;
    }

    /** A pause reason replaces the title when the two labels would overlap. */
    final void drawMachineTitle(GuiGraphics g, Component name, int status) {
        Component why = status > 0 && status < MachineMenu.STALLS.length
                ? Component.translatable("gui.headinajar.stall." + MachineMenu.STALLS[status]) : null;
        int whyX = why == null ? 0 : imageWidth - 7 - font.width(why);
        if (why != null && titleLabelX + font.width(name) + 6 > whyX) {
            drawFitted(g, why, titleLabelX, titleLabelY, imageWidth - 16, 0x902020);
        } else {
            drawFitted(g, name, titleLabelX, titleLabelY, imageWidth - 16, 0x3D3332);
            if (why != null) g.drawString(font, why, whyX, titleLabelY, 0x902020, false);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        int status = menu.statusIndex() < 0 ? 0 : menu.data(menu.statusIndex());
        drawMachineTitle(g, title, status);
        // One action in place of "Inventory". The mixer gauges and slot borders extend through row 73.
        Component step = MachineHelp.next(menu, status);
        if (step != null) drawFitted(g, step, 8, 74, imageWidth - 16, 0x204D45);
        else if (inventoryLabel) g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        for (WrappedLine row : wrapped) {
            int y = row.y;
            for (var part : font.split(Component.translatable(row.key), row.width)) {
                g.drawString(font, part, row.x, y, 0x404040, false);
                y += font.lineHeight + 1;
            }
        }
        for (StatusLine row : lines) {
            Object[] args = new Object[row.indexes.length];
            for (int i = 0; i < args.length; i++) args[i] = menu.data(row.indexes[i]);
            drawFitted(g, Component.translatable(row.key, args), row.x, row.y, imageWidth - row.x - 6, 0x404040);
        }
    }

    /** Keep a translated label within its own column, including with wider resource pack fonts. */
    protected void drawFitted(GuiGraphics g, Component text, int x, int y, int width, int color) {
        float scale = Math.min(1f, (float) width / Math.max(1, font.width(text)));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        // Keep the full seven-pixel letter height when a translation runs slightly wide.
        g.pose().scale(scale, scale >= 0.8f ? 1 : scale, 1);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int mouseX, int mouseY) {
        if (hoveredSlot instanceof MachineMenu.MachineSlot && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            Component hint = MachineHelp.slot(menu, hoveredSlot.index);
            if (hint != null) {
                g.renderTooltip(font, font.split(hint, Math.min(180, width - 24)), mouseX, mouseY);
                return;
            }
        }
        super.renderTooltip(g, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        for (Gauge gauge : gauges) {
            int gx = leftPos + gauge.x, gy = topPos + gauge.y;
            if (mouseX >= gx && mouseX < gx + gauge.w && mouseY >= gy && mouseY < gy + gauge.h) {
                g.renderTooltip(font, Component.translatable(gauge.key, (long) menu.data(gauge.index) * gauge.scale, gauge.capacity), mouseX, mouseY);
            }
        }
        renderTooltip(g, mouseX, mouseY);
    }
}
