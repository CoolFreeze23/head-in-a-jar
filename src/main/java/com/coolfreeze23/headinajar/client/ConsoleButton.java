package com.coolfreeze23.headinajar.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Enamel faceplates on vanilla buttons, retaining keyboard focus, narration and tooltips. */
final class ConsoleButton extends Button {
    private final boolean primary;

    ConsoleButton(int x, int y, int width, int height, Component label, OnPress press, boolean primary) {
        super(x, y, width, height, label, press, DEFAULT_NARRATION);
        this.primary = primary;
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int row = switch (height) {
            case 12 -> 0;
            case 14 -> 20;
            case 18 -> 40;
            case 20 -> 60;
            default -> -1;
        };
        if (row < 0 || width > 96) {
            super.renderWidget(g, mouseX, mouseY, partialTick);
            return;
        }

        // Each face is 96 pixels wide. Keep its two-pixel bevel intact on shorter buttons.
        boolean highlight = active && isHoveredOrFocused();
        int u = !active || (!primary && !highlight) ? 96 : 0;
        int v = row + (!active || highlight ? 80 : 0);
        g.blit(ConsoleArt.CONTROLS, getX(), getY(), u, v, width - 2, height);
        g.blit(ConsoleArt.CONTROLS, getX() + width - 2, getY(), u + 94, v, 2, height);
        var font = Minecraft.getInstance().font;
        int color = active ? 0xFFFFFFFF : 0xFFB0B0B0;
        int length = font.width(getMessage());
        int space = width - 4;
        // Keep short translations visible at once. Long labels still get vanilla's scrolling.
        if (length <= space || length > space * 1.25f) {
            renderString(g, font, color);
            return;
        }
        float scale = (float) space / length;
        g.pose().pushPose();
        g.pose().translate(getX() + 2, getY() + (height - font.lineHeight) / 2, 0);
        g.pose().scale(scale, 1, 1);
        g.drawString(font, getMessage(), 0, 0, color);
        g.pose().popPose();
    }
}
