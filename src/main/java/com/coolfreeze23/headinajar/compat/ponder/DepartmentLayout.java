package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.createmod.ponder.foundation.ui.PonderButton;
import net.createmod.ponder.foundation.ui.PonderTagScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.ArrayList;

/** Fit the featured item and the native department grid together on small screens. */
final class DepartmentLayout {
    // Ponder's 20px buttons accept hover and clicks up to four pixels outside each edge.
    private static final int PAD = 4, CELL = 20 + 2 * PAD, GAP = 12, MARGIN = 8;

    private DepartmentLayout() {}

    static void fit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PonderTagScreen screen)
                || !screen.getTag().getId().getNamespace().equals(HeadInAJar.MOD_ID)) return;

        PonderButton main = null;
        var others = new ArrayList<PonderButton>();
        boolean clipped = false;
        for (var child : screen.children()) {
            if (!(child instanceof PonderButton button)) continue;
            var stack = button.getItem();
            if (stack == null || stack.isEmpty()) continue;
            if (stack.is(screen.getTag().getMainItem().getItem())) main = button;
            else others.add(button);
            clipped |= button.getX() < PAD || button.getX() + button.getWidth() + PAD > screen.width;
        }
        if (!clipped || main == null || others.isEmpty()) return;

        // Keep the native number of rows where possible. Leave room for Ponder's fixed
        // heading and description if the widest departments need one extra row.
        int available = screen.width - 2 * MARGIN - CELL - GAP;
        int capacity = Math.max(1, available / CELL);
        int nativeRows = Math.min(3, Math.ceilDiv(others.size(), 11));
        int rows = Math.max(nativeRows, Math.ceilDiv(others.size(), capacity));
        int columns = Math.ceilDiv(others.size(), rows);
        int dx = columns == 1 ? CELL : Math.min(36, (available - CELL) / (columns - 1));
        int dy = rows == nativeRows ? 36 : 30;
        int gridWidth = CELL + dx * (columns - 1);
        int left = (screen.width - CELL - GAP - gridWidth) / 2;
        int centre = screen.getItemsY() + (rows == nativeRows ? 0 : 5);
        main.setPosition(left + PAD, centre - 10);
        int index = 0;
        for (int row = 0; row < rows; row++) {
            int count = others.size() / rows + (row < others.size() % rows ? 1 : 0);
            int x = left + CELL + GAP + PAD + dx * (columns - count) / 2;
            int y = centre - 10 - dy * (rows - 1) / 2 + dy * row;
            for (int column = 0; column < count; column++) {
                others.get(index++).setPosition(x + dx * column, y);
            }
        }
    }
}
