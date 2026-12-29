package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.mixin.OrientationScreenAccess;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

/** One local bookmark per player and save or server. Only the advancement ID survives a tab rebuild. */
public final class AdvancementBookmark {
    private static final int TREE_WIDTH = 234, TREE_HEIGHT = 113;
    private final Path file;
    private final AdvancementTab tab;
    private final Map<AdvancementHolder, AdvancementWidget> widgets;
    private ResourceLocation marked;

    private AdvancementBookmark(Path file, AdvancementTab tab, Map<AdvancementHolder, AdvancementWidget> widgets) {
        this.file = file;
        this.tab = tab;
        this.widgets = widgets;
        try {
            if (Files.isRegularFile(file) && Files.size(file) <= 512) {
                marked = ResourceLocation.tryParse(Files.readString(file).strip());
            }
        } catch (IOException ex) {
            HeadInAJar.LOGGER.warn("Could not read the Orientation Day bookmark", ex);
        }
    }

    public static AdvancementBookmark open(AdvancementTab tab, Map<AdvancementHolder, AdvancementWidget> widgets) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        var local = mc.getSingleplayerServer();
        var remote = mc.getCurrentServer();
        if (local == null && remote == null) return null;
        String world = local != null ? "save:" + local.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize()
                : "server:" + remote.ip;
        String key = mc.player.getUUID() + "/" + world;
        UUID id = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
        Path file = mc.gameDirectory.toPath().resolve("headinajar/bookmarks").resolve(id + ".txt");
        return new AdvancementBookmark(file, tab, widgets);
    }

    public boolean toggle(int dx, int dy, int x, int y) {
        ResourceLocation id = hit(dx, dy, x, y);
        if (id == null) return false;
        ResourceLocation next = id.equals(marked) ? null : id;
        try {
            if (next == null) Files.deleteIfExists(file);
            else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, next.toString());
            }
            marked = next;
            return true;
        } catch (IOException ex) {
            HeadInAJar.LOGGER.warn("Could not update the Orientation Day bookmark", ex);
            return false;
        }
    }

    // The vanilla screen keeps widgets even after removal. Check the current tree as well as the
    // widget's own hidden/progress test. Never draw or pan to a revoked secret, even during reload.
    private AdvancementHolder current(ResourceLocation id) {
        if (id == null) return null;
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return null;
        var node = connection.getAdvancements().getTree().get(id);
        return node != null && node.root() == tab.getRootNode() && node.advancement().display().isPresent()
                ? node.holder() : null;
    }

    public AdvancementWidget resolve() {
        var holder = current(marked);
        if (holder == null) return null;
        var widget = tab.getWidget(holder);
        return widget != null && widget.isMouseOver(0, 0, widget.getX(), widget.getY()) ? widget : null;
    }

    private ResourceLocation hit(int dx, int dy, int x, int y) {
        if (x <= 0 || x >= TREE_WIDTH || y <= 0 || y >= TREE_HEIGHT) return null;
        for (var entry : widgets.entrySet()) {
            if (entry.getValue().isMouseOver(dx, dy, x, y)) {
                var id = entry.getKey().id();
                return current(id) == null ? null : id;
            }
        }
        return null;
    }

    /** The folded paper sits on the frame's top right, clear of the item itself. */
    public void corner(GuiGraphics graphics, int dx, int dy) {
        var widget = resolve();
        if (widget == null) return;
        int right = dx + widget.getX() + 29;
        int top = dy + widget.getY();
        for (int row = 0; row < 8; row++) {
            int y = top + row;
            int left = right - 8 + row;
            if (y < 0 || y >= TREE_HEIGHT || right <= 0 || left >= TREE_WIDTH) continue;
            graphics.fill(Math.max(left, 0), y, Math.min(right, TREE_WIDTH), y + 1, 0xff542f17);
            if (row > 0 && row < 6 && right > 1 && left + 1 < TREE_WIDTH) {
                graphics.fill(Math.max(left + 1, 0), y, Math.min(right - 1, TREE_WIDTH), y + 1,
                        row == 1 ? 0xfffff5bf : 0xffffc441);
            }
        }
    }

    public void hint(GuiGraphics graphics, int dx, int dy, int mouseX, int mouseY) {
        var hovered = hit(dx, dy, mouseX, mouseY);
        boolean selected = hovered != null && hovered.equals(marked);
        if (selected) corner(graphics, dx, dy); // Vanilla redraws the hovered icon over its frame.

        // Vanilla tooltips can extend above the title but always end inside the lower edge of the tree.
        // The first eight vanilla tabs sit above the tree. Allow for the bottom tabs in larger packs.
        // Only use the idle title bar if these tabs would push the hint onto the Done button.
        var font = Minecraft.getInstance().font;
        boolean bottomTabs = tab.getScreen() instanceof OrientationScreenAccess access && access.headinajar$tabs().size() > 8;
        boolean inTitle = bottomTabs && tab.getScreen().height < 284;
        if (inTitle ? hovered != null : hovered == null) return;
        boolean clear = inTitle ? resolve() != null : selected;
        var text = Component.translatable(clear ? "gui.headinajar.unbookmark" : "gui.headinajar.bookmark");
        int width = font.width(text);
        if (inTitle) {
            int x = TREE_WIDTH - width;
            if (x > font.width(tab.getTitle()) + 5) graphics.drawString(font, text, x, -12, 0x50402e, false);
        } else {
            int x = (TREE_WIDTH - width) / 2;
            int y = bottomTabs ? 153 : 126;
            graphics.fill(x - 4, y, x + width + 4, y + 13, 0xb0101010);
            graphics.drawString(font, text, x, y + 2, 0xffffdfa3, false);
        }
    }
}
