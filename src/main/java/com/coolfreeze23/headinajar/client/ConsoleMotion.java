package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.block.BodyPrinterBlockEntity;
import com.coolfreeze23.headinajar.client.fx.Comfort;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.menu.BodyPrinterMenu;
import com.coolfreeze23.headinajar.menu.LabMenu;
import com.coolfreeze23.headinajar.menu.MachineMenu;
import com.coolfreeze23.headinajar.menu.SalineMixerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Small details on the faceplates. No client timers, simulated progress or moving hitboxes. */
final class ConsoleMotion {
    private static final int GLASS = 0xFFB9F6EF;
    private static final int BRASS = 0xFFFFCF72;

    private ConsoleMotion() {}

    private static int travel(long tick, int distance) {
        return Math.abs((int) (tick / 2 % (distance * 2)) - distance);
    }

    static void bubble(GuiGraphics g, int x, int bottom, int depth, long tick) {
        if (depth < 3 || Comfort.motion() <= 0) return;
        int rise = (int) (tick / 3 % (depth + 7));
        if (rise < depth) {
            int left = x + (rise > 3 && rise < 9 ? 1 : 0);
            g.fill(left, bottom - rise, left + 1, bottom - rise + 1, GLASS);
        }
    }

    static void machine(GuiGraphics g, MachineMenu menu, int x, int y) {
        var level = Minecraft.getInstance().level;
        if (level == null || Comfort.motion() <= 0) return;
        long tick = level.getGameTime();
        if (menu instanceof AssemblyGantryMenu) {
            if (level.getBlockEntity(menu.pos()) instanceof AssemblyGantryBlockEntity gantry
                    && gantry.job() != AssemblyGantryBlockEntity.JOB_NONE) {
                int stripe = (int) (tick / 2 % 24);
                if (stripe < 13) g.fill(x + 154 + stripe, y + 47, x + 157 + stripe, y + 51, 0x65FFF2AE);
            }
            return;
        }
        if (menu instanceof LabMenu lab && lab.kind == LabMenu.Kind.INJECTION_RIG) {
            bubble(g, x + 40, y + 50, 12, tick);
            if (tick % 97 >= 94) {
                g.fill(x + 42, y + 39, x + 50, y + 41, 0xFFBD7752);
                g.fill(x + 42, y + 40, x + 45, y + 41, 0xFF603730);
                g.fill(x + 47, y + 40, x + 50, y + 41, 0xFF603730);
            }
            return;
        }
        if (menu.statusIndex() < 0 || menu.data(menu.statusIndex()) != MachineMenu.RUNNING) return;
        if (menu instanceof SalineMixerMenu && menu.data(3) > 0) {
            int blade = travel(tick, 5);
            g.fill(x + 76, y + 31, x + 89, y + 35, 0xFF505663);
            g.fill(x + 81, y + 31, x + 83, y + 35, 0xFFB3BEC2);
            g.fill(x + 76 + blade, y + 31, x + 89 - blade, y + 32, 0xFFCAD4DA);
            g.fill(x + 81 - blade, y + 34, x + 84 + blade, y + 35, 0xFF95A8B9);
        } else if (menu instanceof BodyPrinterMenu) {
            int progress = menu.data(2);
            // The finished body can still be waiting for a clear delivery space.
            if (progress <= 0 || progress >= BodyPrinterBlockEntity.TICKS) return;
            int nozzle = x + 99 + travel(tick, 8);
            g.fill(nozzle, y + 27, nozzle + 2, y + 28, GLASS);
            g.fill(x + 103, y + 29, x + 105, y + 31, 0xFF64F3C0);
        } else if (menu instanceof LabMenu lab && menu.data(1) > 0) {
            switch (lab.kind) {
                case CENTRIFUGE -> {
                    int step = (int) (tick / 4 % 4);
                    if (step == 1) return; // The right-hand holder passes behind the sample.
                    int cx = x + (step == 3 ? 25 : 33);
                    int cy = y + (step == 0 ? 35 : step == 2 ? 51 : 43);
                    g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFAE8E);
                }
                case DOWNSIZING_TANK -> {
                    int jaw = travel(tick, 2);
                    g.fill(x + 74, y + 32 + jaw, x + 96, y + 33 + jaw, BRASS);
                    g.fill(x + 74, y + 51 - jaw, x + 96, y + 52 - jaw, BRASS);
                }
                case DNA_SEQUENCER -> {
                    int row = (int) (tick / 3 % 16);
                    if (row < 10) {
                        int u = x + 65 + helix(row), v = y + 56 + 2 * row;
                        g.fill(u, v, u + 3, v + 2, GLASS);
                    }
                }
                case GENE_SPLICER -> {
                    int col = (int) (tick / 3 % 18);
                    if (col < 10) {
                        int u = x + 90 + 2 * col, v = y + 70 - helix(col);
                        g.fill(u, v, u + 2, v + 2, GLASS);
                    }
                }
                default -> { }
            }
        }
    }

    private static int helix(int i) {
        return switch (i) {
            case 1, 8 -> 1;
            case 2, 7 -> 3;
            case 3, 6 -> 5;
            case 4, 5 -> 6;
            default -> 0;
        };
    }
}
