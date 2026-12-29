package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.ponder.foundation.ui.PonderButton;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/** The subject stays the same as the player pages through a route, just like the top-left icon. */
final class RecipePeek extends PonderButton {
    private final PonderUI ui;
    private final ItemStack[] grid;
    private final int side;
    private final boolean[] links;
    private final Component hint;
    private final Component recipeFor;
    private ResourceLocation openedOn;
    private static final int LEFT = 65, TOP = 80;

    RecipePeek(PonderUI ui, ItemStack[] grid, Set<String> chapters) {
        super(18, 58, 37, 11);
        this.ui = ui;
        this.grid = grid;
        recipeFor = Component.translatable("headinajar.ponder.recipe_for", ui.getSubject().getHoverName());
        side = StepOverlay.gridSide(grid);
        links = new boolean[grid.length];
        boolean any = false;
        for (int i = 0; i < grid.length - 1; i++) {
            if (grid[i].isEmpty() || grid[i].is(ui.getSubject().getItem())) continue;
            var id = BuiltInRegistries.ITEM.getKey(grid[i].getItem());
            links[i] = id.getNamespace().equals(HeadInAJar.MOD_ID) && chapters.contains(id.getPath());
            any |= links[i];
        }
        hint = Component.translatable("headinajar.ponder." + (any ? "parts" : "ingredients"));
        setMessage(Component.translatable("headinajar.ponder.recipe"));
    }

    private boolean open() {
        return openedOn != null && openedOn.equals(ui.getActiveScene().getId());
    }

    static boolean openOn(PonderUI ui) {
        for (var child : ui.children())
            if (child instanceof RecipePeek peek) return peek.open();
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!open()) openedOn = null;
    }

    private int ingredient(double x, double y) {
        if (x < LEFT || y < TOP || x >= LEFT + side * 18 || y >= TOP + side * 18) return -1;
        return (int) (y - TOP) / 18 * side + (int) (x - LEFT) / 18;
    }

    @Override
    public boolean isMouseOver(double x, double y) {
        return super.isMouseOver(x, y) || open() && ingredient(x, y) >= 0;
    }

    @Override
    public void onClick(double x, double y) {
        int i = ingredient(x, y);
        if (i < 0) {
            openedOn = open() ? null : ui.getActiveScene().getId();
        } else if (open() && links[i]) {
            openedOn = null;
            ScreenOpener.transitionTo(PonderUI.of(grid[i]));
        }
    }

    @Override
    public void doRender(GuiGraphics g, int mouseX, int mouseY, float partial) {
        var font = ui.getFontRenderer();
        var pose = g.pose();
        pose.pushPose();
        pose.translate(0, 0, 500);
        boolean expanded = open();
        g.fill(16, 57, 57, 70, expanded ? 0xff28665c : 0xdc111926);
        g.drawCenteredString(font, getMessage(), 36, 60, isHovered() || expanded ? 0xffffffff : 0xffa3ebdc);
        if (!expanded && super.isMouseOver(mouseX, mouseY)) {
            // Keep the subject explicit when the active chapter demonstrates a different item.
            g.renderTooltip(font, recipeFor, LEFT - 12, TOP + 12);
        } else if (expanded) {
            int active = ingredient(mouseX, mouseY);
            int right = LEFT + side * 18;
            int middle = TOP + side * 9;
            // Ponder anchors captions around 5/8 to 6/8 of the screen, with a
            // left inset. Keep the ingredient hit targets fixed on small screens.
            int edge = Math.min(right + 197, ui.width * 5 / 8 - 20);
            boolean stacked = edge - right - 41 < 76;
            // Below the grid we can also use the space under the department button.
            int textX = stacked ? 21 : right + 36;
            int textY = stacked ? TOP + side * 18 + 5 : TOP;
            int width = edge - textX - 5;
            var name = (active >= 0 && !grid[active].isEmpty() ? grid[active] : grid[grid.length - 1]).getHoverName();
            int nameEnd = textY + font.wordWrapHeight(name, width);
            int hintY = nameEnd + (stacked ? 2 : 5);
            int hintEnd = hintY + font.wordWrapHeight(hint, width);
            boolean fits = hintEnd <= ui.height - 63;
            int bottom = Math.max(TOP + side * 18, fits ? hintEnd : nameEnd);
            g.fill(LEFT - 5, TOP - 5, edge, bottom + 4, 0xff101625);
            if (stacked) g.fill(textX - 5, textY - 4, LEFT - 5, bottom + 4, 0xff101625);
            g.fill(LEFT - 5, TOP - 5, edge, TOP - 4, 0xff81d3c3);
            for (int i = 0; i < grid.length; i++) {
                boolean result = i == grid.length - 1;
                int x = result ? right + 12 : LEFT + i % side * 18;
                int y = result ? middle - 9 : TOP + i / side * 18;
                int border = result ? 0xff97c95e : links[i] ? 0xff75d8cc : 0xff526378;
                g.fill(x, y, x + 18, y + 18, active == i ? 0xffffffff : border);
                g.fill(x + 1, y + 1, x + 17, y + 17, links[i] ? 0xff173e44 : 0xff1b2636);
                if (!grid[i].isEmpty()) {
                    g.renderItem(grid[i], x + 1, y + 1);
                    g.renderItemDecorations(font, grid[i], x + 1, y + 1);
                }
            }
            g.drawString(font, "→", right + 2, middle - 4, 0xffefdd98);
            g.drawWordWrap(font, name, textX, textY, width, 0xffffffff);
            if (fits) g.drawWordWrap(font, hint, textX, hintY, width, 0xffa3ebdc);
        }
        pose.popPose();
    }
}
