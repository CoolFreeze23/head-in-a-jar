package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.menu.BodyPrinterMenu;
import com.coolfreeze23.headinajar.menu.LabMenu;
import com.coolfreeze23.headinajar.menu.MachineMenu;
import com.coolfreeze23.headinajar.menu.SalineMixerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** The fixed panels use the menu's slot coordinates. Moving parts share one 256 by 256 sheet. */
final class ConsoleArt {
    static final ResourceLocation CONTROLS = panel("controls");

    private ConsoleArt() {}

    static ResourceLocation panel(String name) {
        return HeadInAJar.id("textures/gui/console/" + name + ".png");
    }

    // Twelve 16-pixel stencils per row, starting at y=204. Only empty inputs get a stencil.
    enum Socket {
        FRAME(0), PLATE(1), LEGS(2), BACK(3), CORE(4), TORSO(5), ARM(6), SENSOR(7),
        VIAL(8), BOTTLE(9), HEAD(10), SPONGE(11), CASSETTE(12), LOCK(13),
        LEAF(14), DUST(15), BLOCK(16), GEL(17), FLESH(18);

        final int u;
        final int v;

        Socket(int cell) {
            u = cell % 12 * 16;
            v = 204 + cell / 12 * 16;
        }

        void draw(GuiGraphics g, int x, int y) {
            g.blit(CONTROLS, x, y, u, v, 16, 16);
        }
    }

    static Socket module(MechaModule.Slot type) {
        return switch (type) {
            case LEGS -> Socket.LEGS;
            case BACK -> Socket.BACK;
            case CORE -> Socket.CORE;
            case TORSO -> Socket.TORSO;
            case ARM -> Socket.ARM;
            case SENSOR -> Socket.SENSOR;
        };
    }

    static Socket input(MachineMenu menu, int index) {
        if (menu instanceof AssemblyGantryMenu) return switch (index) {
            case 0 -> Socket.FRAME;
            case 1 -> Socket.PLATE;
            default -> null;
        };
        if (menu instanceof SalineMixerMenu) return switch (index) {
            case 0, 2 -> Socket.DUST;
            case 1 -> Socket.LEAF;
            case 3 -> Socket.BOTTLE;
            default -> null;
        };
        if (menu instanceof BodyPrinterMenu) return switch (index) {
            case 0 -> Socket.FLESH;
            case 1, 2 -> Socket.BLOCK;
            case 3 -> Socket.GEL;
            default -> null;
        };
        if (!(menu instanceof LabMenu lab)) return null;
        return switch (lab.kind) {
            case CENTRIFUGE, DNA_SEQUENCER -> index == 0 ? Socket.VIAL : null;
            case INJECTION_RIG -> Socket.CASSETTE;
            case GENE_SPLICER -> switch (index) {
                case 1 -> Socket.GEL;
                case 2 -> Socket.BOTTLE;
                default -> null;
            };
            case CEREBRAL_ARRAY -> {
                if (index == CerebralArrayBlockEntity.SLOT_CORE) yield Socket.CORE;
                if (MachineHelp.seatWithdrawn(menu, index)) yield Socket.LOCK;
                yield Socket.HEAD;
            }
            case DOWNSIZING_TANK -> switch (index) {
                case 0 -> Socket.HEAD;
                case 1 -> Socket.SPONGE;
                case 2 -> Socket.BOTTLE;
                default -> null;
            };
        };
    }

    static void gauge(GuiGraphics g, int x, int y, int w, int h, int fill, int color) {
        int bottom = y + h;
        int top = bottom - Math.clamp(fill, 0, h);
        if (top < bottom) {
            g.fill(x, top, x + w, bottom, color);
            g.fill(x, top, x + w, top + 1, 0x90FFFFFF);
            g.fill(x + w - 2, top, x + w, bottom, 0x52031B30);
        }
        g.fill(x + 1, y, x + 2, bottom, 0x40FFFFFF);
        for (int mark = bottom - 8; mark > y; mark -= 8) {
            g.fill(x + w - 2, mark, x + w, mark + 1, 0xAF14212D);
        }
    }

    static void progress(GuiGraphics g, int x, int y, int current, int max) {
        g.blit(CONTROLS, x, y, 0, 160, 27, 11);
        if (max <= 0 || current <= 0) return;
        int pixels = Math.clamp(27L * current / max, 1, 27);
        g.blit(CONTROLS, x, y, 0, 172, pixels, 11);
    }
}
