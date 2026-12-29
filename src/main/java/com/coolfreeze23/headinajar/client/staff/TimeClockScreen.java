package com.coolfreeze23.headinajar.client.staff;

import com.coolfreeze23.headinajar.menu.TimeClockMenu;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Band;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.work.ClockNet;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The Time Clock shows the Roster, Job Rack, Pay Drawer, Shifts and Broth above the player inventory.
 * Read the active tab, roster and selected row from {@link TimeClockMenu} each frame.
 * Keep scrolling and unfinished name edits local to the screen.
 */
public class TimeClockScreen extends AbstractContainerScreen<TimeClockMenu> {
    private static final String KEY = "gui.headinajar.time_clock.";
    private static final String[] TAB_KEYS = {"roster", "rack", "drawer", "shifts", "broth"};
    // the panel's layout (panel px)
    private static final int X0 = 8, X1 = 168, TAB_Y = 15, TAB_H = 18, TAB_W = 31, TAB_STEP = 32, BODY_Y = TAB_Y + TAB_H;
    /** The roster's rows: eight of 10 px (the default clock's whole staff), then Rename and Recall. */
    private static final int ROW_Y = 35, ROW_H = 10, ROWS = 8, BUTTON_Y = ROW_Y + ROWS * ROW_H + 1, BUTTON_H = 12;
    /** The Shifts tab's rows: eight of 11 px, each with its three buttons. */
    private static final int SHIFT_H = 11, SHIFT_BUTTON_H = 10;
    /** Columns of a roster row: species, name, job card, shift, morale, status. */
    private static final int COL_NAME = 18, NAME_ROOM = 50, COL_JOB = 70, COL_SHIFT = 80, COL_FACE = 89, COL_STATUS = 99;
    /** 0.7.2: the grade's mark at the name's end (the name gives up its room), and the Review and Promote buttons' width. */
    private static final int COL_GRADE = 62, GRADE_NAME_ROOM = 43, ICON_W = 16;
    /** The strike's lines in the Roster (0.7.2): red ink; the grade marks' brass and the tie's red. */
    private static final int STRIKE = 0xA02020, DUE = 0x804407, BRASS = 0xFFD99A35, BRASS_LIGHT = 0xFFF2C650, TIE = 0xFF7A1E1E;
    private static final int SCROLL_W = 3;
    /** The Broth tab (0.7.1): the tank's line and gauge, then six rows of canisters, each with its own small gauge. */
    private static final int BROTH_Y = BODY_Y + 4, GAUGE_Y = BROTH_Y + 11, GAUGE_H = 10, CAN_Y = GAUGE_Y + GAUGE_H + 4, CAN_ROWS = 6,
            CAN_GAUGE_X = 96, CAN_GAUGE_W = 40, CAN_GAUGE_H = 6;
    private static final int BROTH = 0xFFC89A48, BROTH_TOP = 0xFFE3BE72, DRY = 0xA03A2A;
    private static final int CAN = com.coolfreeze23.headinajar.staff.second.SecondeeData.CANISTER;
    private static final int TEXT = 0x303432, FAINT = 0x57554B, NOTE = 0x514D41;
    private static final int CASE_EDGE = 0xFF192B2C, ENAMEL = 0xFF284849, PAPER = 0xFFF4EACF, PAPER_LIGHT = 0xFFFFF7DF;
    private static final int STRIPE = 0xFFE8DDC1, HOVER = 0xFFFFDEA0, SELECTED = 0xFFB2DCCE;
    private static final Pattern ARG = Pattern.compile("%(\\d+\\$)?s");

    private Button rename, recall, review, promote;
    private EditBox nameBox;
    private Tooltip pickFirst, outOfReach;
    /** The first row shown (the Roster and the Shifts share it). */
    private int scroll;
    /** The first canister row shown on the Broth tab. */
    private int brothScroll;
    /** The worker whose name is being typed (its entity id), or -1. */
    private int renaming = -1;
    private final Map<EntityType<?>, ItemStack> eggs = new HashMap<>();
    private final Map<String, ItemStack> cards = new HashMap<>();
    private final ItemStack[] tabIcons;

    public TimeClockScreen(TimeClockMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = TimeClockMenu.WIDTH;
        imageHeight = TimeClockMenu.HEIGHT;
        inventoryLabelY = TimeClockMenu.INV_Y - 11;
        tabIcons = new ItemStack[]{new ItemStack(WorkRegistry.STAFF_LANYARD.get()), new ItemStack(WorkRegistry.JOB_CARD.get()),
                new ItemStack(Items.EMERALD), new ItemStack(Items.CLOCK), new ItemStack(com.coolfreeze23.headinajar.registry.ModFluids.BROTH.bucket.get())};
    }

    @Override
    protected void init() {
        super.init();
        Component renameLabel = Component.translatable(KEY + "rename");
        int renameW = Math.max(50, font.width(renameLabel) + 10), renameX = leftPos + X1 - renameW;
        String typed = nameBox != null ? nameBox.getValue() : "";
        nameBox = new EditBox(font, leftPos + X0 + 1, topPos + BUTTON_Y, renameX - leftPos - X0 - 4, BUTTON_H,
                Component.translatable("screen.headinajar.file.rename"));
        nameBox.setMaxLength(StaffFile.NAME);
        nameBox.setValue(typed);
        nameBox.setHint(Component.translatable("screen.headinajar.file.rename").withStyle(ChatFormatting.DARK_GRAY));
        addRenderableWidget(nameBox);
        // 0.7.2: Review and Promote, two small buttons with their pictures, between Recall and Rename
        int promoteX = renameX - 2 - ICON_W, reviewX = promoteX - 1 - ICON_W;
        recall = addRenderableWidget(Button.builder(Component.translatable(KEY + "recall"), b -> recall())
                .bounds(leftPos + X0, topPos + BUTTON_Y, reviewX - leftPos - X0 - 2, BUTTON_H).build());
        review = addRenderableWidget(new IconButton(reviewX, topPos + BUTTON_Y, Component.translatable(KEY + "review"),
                new ItemStack(WorkRegistry.PERFORMANCE_REVIEW.get()), b -> pressCareer(ClockNet.REVIEW)));
        promote = addRenderableWidget(new IconButton(promoteX, topPos + BUTTON_Y, Component.translatable(KEY + "promote"),
                new ItemStack(com.coolfreeze23.headinajar.registry.ModRegistry.LIFE_SUPPORT_JAR.get()), b -> pressCareer(ClockNet.PROMOTE)));
        rename = addRenderableWidget(Button.builder(renameLabel, b -> pressRename()).bounds(renameX, topPos + BUTTON_Y, renameW, BUTTON_H).build());
        pickFirst = Tooltip.create(Component.translatable(KEY + "pick_first"));
        outOfReach = Tooltip.create(Component.translatable(KEY + "out_of_reach"));
        sync();
        if (renaming >= 0) setFocused(nameBox);
    }

    // --- what the menu says -------------------------------------------------------------------------------------------

    private List<ClockNet.Row> rows() {
        ClockNet.ClockRoster r = menu.roster;
        return r == null ? List.of() : r.rows();
    }

    /** The picked row, if it is still on the roster. */
    private ClockNet.Row picked() {
        List<ClockNet.Row> rows = rows();
        int s = menu.selected();
        return s >= 0 && s < rows.size() ? rows.get(s) : null;
    }

    private boolean textChannel() {
        var connection = minecraft.getConnection();
        return connection != null && connection.hasChannel(WorkerNet.Text.TYPE);
    }

    /** The buttons under the roster as the menu stands: shown on the Roster with rows, live with a row picked. */
    private void sync() {
        if (rename == null) return;
        List<ClockNet.Row> rows = rows();
        boolean roster = menu.tab() == TimeClockMenu.ROSTER && !rows.isEmpty();
        ClockNet.Row row = picked();
        if (renaming >= 0 && (!roster || row == null || row.entity() != renaming)) stopRenaming();
        boolean typing = renaming >= 0;
        rename.visible = roster;
        rename.active = row != null && row.entity() >= 0 && textChannel();
        rename.setTooltip(row == null ? pickFirst : row.entity() < 0 ? outOfReach : null);
        recall.visible = roster && !typing;
        recall.active = row != null;
        recall.setTooltip(row == null ? pickFirst : null);
        nameBox.visible = roster && typing;
        review.visible = promote.visible = roster && !typing;
        ClockNet.CareerRow career = row == null ? null : career(row);
        review.active = career != null && !career.has(ClockNet.CareerRow.TODAY);
        review.setTooltip(Tooltip.create(reviewTip(row, career)));
        promote.active = career != null && career.grade() == com.coolfreeze23.headinajar.staff.Grades.TEAM_LEAD;
        promote.setTooltip(Tooltip.create(promoteTip(row, career)));
        scroll = Math.max(0, Math.min(scroll, size(rows) - ROWS));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        sync();
    }

    // --- pressing things ----------------------------------------------------------------------------------------------

    private void send(int id) {
        if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    /** An order for the worker on a row, by its UUID (never by the row's place, which may have moved). */
    private void order(int kind, ClockNet.Row row, int arg) {
        var connection = minecraft.getConnection();
        if (connection != null && connection.hasChannel(ClockNet.ClockOrder.TYPE)) PacketDistributor.sendToServer(new ClockNet.ClockOrder(kind, row.id(), arg));
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
    }

    private void showTab(int t) {
        if (t == menu.tab()) return;
        menu.showTab(t);
        send(TimeClockMenu.TAB + t);
        click();
        sync();
    }

    private void pick(int row) {
        menu.select(row);
        click();
        sync();
    }

    private void recall() {
        ClockNet.Row row = picked();
        if (row == null) return;
        order(ClockNet.RECALL, row, 0);
    }

    /** Review or Promote on the picked row (the server checks everything again, and refuses with a line). */
    private void pressCareer(int kind) {
        ClockNet.Row row = picked();
        if (row != null) order(kind, row, 0);
    }

    private void pressShift(int row, int shift) {
        menu.select(row);
        List<ClockNet.Row> rows = rows();
        if (row >= 0 && row < rows.size()) order(ClockNet.SHIFT, rows.get(row), shift);
        click();
        sync();
    }

    /** The first press opens the name for typing; the second (or Enter) files it. */
    private void pressRename() {
        ClockNet.Row row = picked();
        if (row == null || row.entity() < 0) return;
        if (renaming != row.entity()) {
            renaming = row.entity();
            String name = row.name().getString();
            nameBox.setValue(name.length() > StaffFile.NAME ? name.substring(0, StaffFile.NAME) : name);
            nameBox.moveCursorToEnd(false);
            nameBox.setHighlightPos(0);
            sync();
            setFocused(nameBox);
            return;
        }
        fileName();
    }

    /** Sends the name typed; the server checks the worker is still this clock's and yours, and cleans the name. */
    private void fileName() {
        if (renaming >= 0 && textChannel()) PacketDistributor.sendToServer(new WorkerNet.Text(WorkerNet.RENAME, renaming, nameBox.getValue()));
        stopRenaming();
        sync();
    }

    private void stopRenaming() {
        renaming = -1;
        if (getFocused() == nameBox) setFocused(null);
        if (nameBox != null) nameBox.setFocused(false);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (renaming >= 0) {
            if (key == 256) { // Escape puts the pen down
                stopRenaming();
                sync();
                return true;
            }
            if (key == 257 || key == 335) {
                fileName();
                return true;
            }
            if (nameBox.isFocused() && (nameBox.keyPressed(key, scan, modifiers) || nameBox.canConsumeInput())) return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            int x = (int) Math.floor(mx) - leftPos, y = (int) Math.floor(my) - topPos;
            for (int t = 0; t < TimeClockMenu.TABS; t++) {
                int tx = X0 + t * TAB_STEP;
                if (x >= tx && x < tx + TAB_W && y >= TAB_Y && y < BODY_Y) {
                    showTab(t);
                    return true;
                }
            }
            List<ClockNet.Row> rows = rows();
            int tab = menu.tab();
            if (!rows.isEmpty() && (tab == TimeClockMenu.ROSTER || tab == TimeClockMenu.SHIFTS)) {
                int h = tab == TimeClockMenu.ROSTER ? ROW_H : SHIFT_H, x1 = listRight(rows);
                int total = size(rows);
                if (total > ROWS && x >= x1 + 1 && x < X1 && y >= ROW_Y && y < ROW_Y + ROWS * h) {
                    // the scroll bar's track pages up or down
                    scroll += y < ROW_Y + thumbY(h, ROWS, total, scroll) ? -ROWS : ROWS;
                    sync();
                    return true;
                }
                int r = rowAt(rows, x, y, h, x1);
                if (r >= 0) {
                    if (tab == TimeClockMenu.SHIFTS) {
                        int[] b = shiftButtons(x1);
                        for (int k = 0; k < 3; k++) {
                            if (x >= b[k * 2] && x < b[k * 2] + b[k * 2 + 1]) {
                                pressShift(r, k);
                                return true;
                            }
                        }
                    }
                    pick(r);
                    return true;
                }
            }
        }
        boolean used = super.mouseClicked(mx, my, button);
        // the screen hands its focus to the button clicked (Rename): while a name is being written the box keeps it
        if (renaming >= 0 && nameBox != null && nameBox.visible) setFocused(nameBox);
        return used;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int tab = menu.tab();
        List<ClockNet.Row> rows = rows();
        if (tab == TimeClockMenu.BROTH && sy != 0) {
            int n = secondees().size();
            if (n > CAN_ROWS) {
                brothScroll = Math.max(0, Math.min(n - CAN_ROWS, brothScroll + (sy > 0 ? -1 : 1)));
                return true;
            }
        }
        if ((tab == TimeClockMenu.ROSTER || tab == TimeClockMenu.SHIFTS) && size(rows) > ROWS && sy != 0) {
            scroll += sy > 0 ? -1 : 1;
            sync();
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    private int listRight(List<ClockNet.Row> rows) {
        return size(rows) > ROWS ? X1 - SCROLL_W - 2 : X1;
    }

    /** The roster row under the pointer (panel px), or -1. */
    private int rowAt(List<ClockNet.Row> rows, int x, int y, int h, int x1) {
        if (x < X0 || x >= x1 || y < ROW_Y) return -1;
        int i = (y - ROW_Y) / h;
        if (i >= ROWS) return -1;
        int r = scroll + i;
        return r < rows.size() ? r : -1;
    }

    private static int thumbHeight(int rowHeight, int visible, int total) {
        return Math.max(6, visible * rowHeight * visible / total);
    }

    /** Offset in the track for a list with more rows than fit on screen. */
    private static int thumbY(int rowHeight, int visible, int total, int first) {
        int travel = visible * rowHeight - thumbHeight(rowHeight, visible, total);
        return travel * first / (total - visible);
    }

    /** The Shifts tab's three buttons on a row ending at x1: x and width of Day, Night, Redstone (panel px). */
    private int[] shiftButtons(int x1) {
        int[] out = new int[6];
        int x = x1;
        for (int k = 2; k >= 0; k--) {
            int w = font.width(shiftName(k)) + 6;
            x -= w;
            out[k * 2] = x;
            out[k * 2 + 1] = w;
            x -= 1;
        }
        return out;
    }

    // --- drawing ------------------------------------------------------------------------------------------------------

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        sync();
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        List<Component> tip = tooltip(mouseX - leftPos, mouseY - topPos);
        if (tip != null && menu.getCarried().isEmpty() && hoveredSlot == null) g.renderComponentTooltip(font, tip, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // A strike takes the tab's place on the header. Drop the title if the two labels won't fit.
        boolean striking = menu.career != null && menu.career.striking();
        Component tab = striking ? Component.translatable(KEY + "strike") : Component.translatable(KEY + TAB_KEYS[menu.tab()]);
        int tabColor = striking ? 0xFFFFA293 : 0xFFFFD67E;
        int tabX = X1 - font.width(tab);
        if (titleLabelX + font.width(title) + 6 > tabX) {
            g.drawString(font, cut(tab, X1 - X0), titleLabelX, titleLabelY, tabColor, false);
        } else {
            g.drawString(font, title, titleLabelX, titleLabelY, PAPER_LIGHT, false);
            g.drawString(font, tab, tabX, titleLabelY, tabColor, false);
        }
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXT, false);
    }

    /** The time card ends just below the roster buttons. Its punched edge stays outside the slot frames. */
    private void timeCard(GuiGraphics g, int x, int y) {
        int right = x + imageWidth, end = y + inventoryLabelY - 1;
        g.fill(x, y, right, end + 1, CASE_EDGE);
        g.fill(x + 1, y + 1, right - 1, end, 0xFF679489);
        g.fill(x + 2, y + 2, right - 1, end, ENAMEL);
        g.fill(x + 3, y + BODY_Y - 1, right - 3, end, CASE_EDGE);
        g.fill(x + 4, y + BODY_Y, right - 4, end, PAPER_LIGHT);
        g.fill(x + 4, y + BODY_Y + 1, right - 4, end, PAPER);
        g.fill(x + X0 - 2, y + ROW_Y, x + X0 - 1, end, 0xFFDBB091);
        for (int py = y + ROW_Y + 3; py + 3 < end; py += ROW_H) {
            g.fill(x + 4, py, x + 6, py + 3, ENAMEL);
        }
        rivet(g, x + 3, y + 7);
        rivet(g, right - 6, y + 7);
    }

    private static void rivet(GuiGraphics g, int x, int y) {
        g.fill(x, y + 1, x + 3, y + 4, CASE_EDGE);
        g.fill(x, y, x + 3, y + 3, BRASS);
        g.fill(x, y, x + 2, y + 1, BRASS_LIGHT);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        int tray = y + inventoryLabelY;
        g.fill(x, tray, x + imageWidth, y + imageHeight, 0xFF000000);
        g.fill(x + 1, tray, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        g.fill(x + 3, tray, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        g.fill(x + 3, tray, x + imageWidth - 3, y + imageHeight - 3, 0xFFC6C6C6);
        timeCard(g, x, y);
        tabs(g, mouseX - x, mouseY - y);
        for (Slot slot : menu.slots) {
            if (!slot.isActive()) continue;
            int sx = x + slot.x, sy = y + slot.y;
            g.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            g.fill(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
            g.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
        }
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        int mx = mouseX - x, my = mouseY - y;
        switch (menu.tab()) {
            case TimeClockMenu.ROSTER -> roster(g, mx, my);
            case TimeClockMenu.RACK -> rack(g);
            case TimeClockMenu.DRAWER -> drawer(g);
            case TimeClockMenu.SHIFTS -> shifts(g, mx, my);
            case TimeClockMenu.BROTH -> broth(g, mx, my);
            default -> {
            }
        }
        pose.popPose();
    }

    /** The active tab joins the panel below it. The others sit two pixels lower. */
    private void tabs(GuiGraphics g, int mx, int my) {
        int x = leftPos, y = topPos, open = menu.tab();
        for (int t = 0; t < TimeClockMenu.TABS; t++) {
            int tx = x + X0 + t * TAB_STEP, ty = y + TAB_Y;
            boolean up = t == open, hover = !up && mx >= X0 + t * TAB_STEP && mx < X0 + t * TAB_STEP + TAB_W && my >= TAB_Y && my < BODY_Y;
            if (up) {
                g.fill(tx, ty, tx + TAB_W, y + BODY_Y, CASE_EDGE);
                g.fill(tx + 1, ty + 1, tx + TAB_W - 1, y + BODY_Y + 1, PAPER);
                g.fill(tx + 1, ty + 1, tx + TAB_W - 1, ty + 3, BRASS);
                g.renderItem(tabIcons[t], tx + (TAB_W - 16) / 2, ty + 1);
            } else {
                g.fill(tx, ty + 2, tx + TAB_W, y + BODY_Y - 1, CASE_EDGE);
                g.fill(tx + 1, ty + 3, tx + TAB_W - 1, y + BODY_Y - 1, hover ? HOVER : 0xFF77988F);
                g.fill(tx + 1, ty + 3, tx + TAB_W - 1, ty + 4, hover ? PAPER_LIGHT : 0xFFA8C5B9);
                g.renderItem(tabIcons[t], tx + (TAB_W - 16) / 2, ty + 2);
            }
        }
    }

    private void roster(GuiGraphics g, int mx, int my) {
        if (menu.roster == null) {
            wrapped(g, Component.translatable(KEY + "no_rows"), ROW_Y + 2, 6);
            return;
        }
        List<ClockNet.Row> rows = rows();
        // 0.8.4: with nobody on it but the retired, the list goes on (their section, which scrolls) under a short note
        if (rows.isEmpty() && !RetiredSection.any(menu.pos())) {
            wrapped(g, Component.translatable(KEY + "nobody"), ROW_Y + 2, 6);
            return;
        }
        int x1 = listRight(rows), hovered = rowAt(rows, mx, my, ROW_H, x1);
        List<Component> strike = underLines(rows);
        for (int i = 0; i < ROWS && scroll + i < rows.size() + strike.size(); i++) {
            int r = scroll + i, y = ROW_Y + i * ROW_H;
            if (r >= rows.size()) {
                // the strike's section under the staff: its heading, then each striker's back pay (0.7.2)
                g.drawString(font, cut(strike.get(r - rows.size()), x1 - X0), X0, y + 1, menu.career != null && menu.career.striking() ? STRIKE : NOTE, false);
                continue;
            }
            ClockNet.Row row = rows.get(r);
            rowBand(g, r, y, ROW_H, x1, hovered, r == menu.selected());
            boolean far = row.entity() < 0;
            int color = far ? FAINT : TEXT;
            ClockNet.CareerRow career = career(row);
            icon(g, egg(row), X0, y + 1, far);
            g.drawString(font, cut(row.name(), career == null ? NAME_ROOM : GRADE_NAME_ROOM), COL_NAME, y + 1, color, false);
            if (career != null) gradeMark(g, career.grade(), COL_GRADE, y + 1);
            if (!row.job().isEmpty()) icon(g, card(row.job()), COL_JOB, y + 1, far);
            shiftPip(g, row.shift(), COL_SHIFT, y + 1);
            face(g, row.face(), COL_FACE, y + 1);
            boolean due = career != null && career.has(ClockNet.CareerRow.DUE) && !career.has(ClockNet.CareerRow.STRIKER);
            Component status = due ? Component.translatable("staff.headinajar.review_due") : status(row);
            g.drawString(font, cut(status, x1 - COL_STATUS - 1), COL_STATUS, y + 1, due ? DUE : color, false);
        }
        scrollBar(g, ROW_Y, ROW_H, ROWS, rows.size() + strike.size(), scroll);
    }

    private void shifts(GuiGraphics g, int mx, int my) {
        if (menu.roster == null) {
            wrapped(g, Component.translatable(KEY + "no_rows"), ROW_Y + 2, 6);
            return;
        }
        List<ClockNet.Row> rows = rows();
        if (rows.isEmpty()) {
            wrapped(g, Component.translatable(KEY + "nobody"), ROW_Y + 2, 6);
            return;
        }
        int x1 = listRight(rows), hovered = rowAt(rows, mx, my, SHIFT_H, x1);
        int[] b = shiftButtons(x1);
        for (int i = 0; i < ROWS && scroll + i < rows.size(); i++) {
            int r = scroll + i, y = ROW_Y + i * SHIFT_H;
            ClockNet.Row row = rows.get(r);
            rowBand(g, r, y, SHIFT_H, x1, -1, r == menu.selected());
            boolean far = row.entity() < 0;
            icon(g, egg(row), X0, y + 1, far);
            g.drawString(font, cut(row.name(), b[0] - COL_NAME - 3), COL_NAME, y + 1, far ? FAINT : TEXT, false);
            for (int k = 0; k < 3; k++) {
                boolean on = row.shift() == k, dim = k == WorkerData.Shift.DAY.ordinal() && row.noDay();
                boolean hover = r == hovered && mx >= b[k * 2] && mx < b[k * 2] + b[k * 2 + 1];
                smallButton(g, b[k * 2], y, b[k * 2 + 1], SHIFT_BUTTON_H, shiftName(k), on, dim, hover);
            }
        }
        scrollBar(g, ROW_Y, SHIFT_H, ROWS, rows.size(), scroll);
    }

    private void rack(GuiGraphics g) {
        ClockNet.ClockRoster roster = menu.roster;
        if (roster != null) {
            List<Integer> takers = roster.takers();
            for (int i = 0; i < takers.size() && i < 8; i++) {
                String n = Integer.toString(takers.get(i));
                int cx = TimeClockMenu.RACK_X + i * 18 + 8;
                g.drawString(font, n, cx - font.width(n) / 2, TimeClockMenu.RACK_Y + 19, takers.get(i) > 0 ? TEXT : FAINT, false);
            }
        }
        wrapped(g, Component.translatable(KEY + "rack_hint"), TimeClockMenu.RACK_Y + 34, 4);
    }

    private void drawer(GuiGraphics g) {
        ClockNet.ClockRoster roster = menu.roster;
        int y = TimeClockMenu.DRAWER_Y + 22;
        if (roster == null) {
            wrapped(g, Component.translatable(KEY + "no_rows"), y, 5);
            return;
        }
        boolean estimate = roster.rows().stream().anyMatch(row -> row.entity() < 0);
        g.drawString(font, cut(Component.translatable(KEY + (estimate ? "owed_estimate" : "owed")), X1 - X0), X0, y, TEXT, false);
        List<ClockNet.Owed> owed = roster.owed();
        if (owed.isEmpty()) {
            wrapped(g, Component.translatable(KEY + "nothing_owed"), y + 12, 4);
            return;
        }
        for (int i = 0; i < owed.size() && i < 18; i++) {
            ClockNet.Owed o = owed.get(i);
            ItemStack stack = new ItemStack(o.asItem());
            int ix = X0 + (i % 9) * 18, iy = y + 11 + (i / 9) * 18;
            g.renderItem(stack, ix, iy);
            g.renderItemDecorations(font, stack, ix, iy, Integer.toString(o.count()));
        }
    }

    // --- the Broth tab (0.7.1) -----------------------------------------------------------------------------------------

    /** The roster places of the seated secondees, in roster order. */
    private List<Integer> secondees() {
        List<Integer> out = new ArrayList<>();
        int n = Math.min(rows().size(), TimeClockMenu.BROTH_ROWS);
        for (int i = 0; i < n; i++) if (menu.canister(i) >= 0) out.add(i);
        return out;
    }

    private void broth(GuiGraphics g, int mx, int my) {
        int tank = menu.brothTank();
        g.drawString(font, cut(Component.translatable(KEY + "broth_tank"), 80), X0, BROTH_Y, TEXT, false);
        Component mb = Component.translatable(KEY + "broth_mb", tank, com.coolfreeze23.headinajar.staff.second.BrothTank.TANK);
        g.drawString(font, mb, X1 - font.width(mb), BROTH_Y, NOTE, false);
        gauge(g, X0, GAUGE_Y, X1 - X0, GAUGE_H, tank, com.coolfreeze23.headinajar.staff.second.BrothTank.TANK, CAN);
        if (menu.roster == null) {
            wrapped(g, Component.translatable(KEY + "no_rows"), CAN_Y + 2, 5);
            return;
        }
        List<Integer> places = secondees();
        if (places.isEmpty()) {
            wrapped(g, Component.translatable(KEY + "no_secondees"), CAN_Y + 2, 6);
            return;
        }
        brothScroll = Math.max(0, Math.min(brothScroll, places.size() - CAN_ROWS));
        List<ClockNet.Row> rows = rows();
        int hovered = canisterAt(places, mx, my);
        int right = places.size() > CAN_ROWS ? X1 - SCROLL_W - 2 : X1;
        // the small gauge ends before the widest amount it can be given (a full canister), so "499 mB" never runs into it
        int gaugeX = Math.min(CAN_GAUGE_X, right - font.width(Component.translatable(KEY + "canister_mb", CAN)) - 3 - CAN_GAUGE_W);
        for (int i = 0; i < CAN_ROWS && brothScroll + i < places.size(); i++) {
            int place = places.get(brothScroll + i), y = CAN_Y + i * ROW_H, mB = menu.canister(place);
            ClockNet.Row row = rows.get(place);
            rowBand(g, brothScroll + i, y, ROW_H, right, hovered, false);
            boolean far = row.entity() < 0;
            icon(g, egg(row), X0, y + 1, far);
            g.drawString(font, cut(row.name(), gaugeX - COL_NAME - 3), COL_NAME, y + 1, far ? FAINT : TEXT, false);
            gauge(g, gaugeX, y + 2, CAN_GAUGE_W, CAN_GAUGE_H, mB, CAN, 0);
            Component left = Component.translatable(KEY + "canister_mb", mB);
            g.drawString(font, left, right - font.width(left), y + 1, mB <= 0 ? DRY : TEXT, false);
        }
        scrollBar(g, CAN_Y, ROW_H, CAN_ROWS, places.size(), brothScroll);
    }

    /** A sunk gauge filled with broth to {@code amount} of {@code most}, with a mark each {@code every} (0: none). */
    private static void gauge(GuiGraphics g, int x, int y, int w, int h, int amount, int most, int every) {
        g.fill(x, y, x + w, y + h, 0xFF373737);
        g.fill(x + 1, y + 1, x + w, y + h, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B);
        int inner = w - 2, fill = most <= 0 ? 0 : (int) Math.round(inner * (double) Math.max(0, Math.min(amount, most)) / most);
        if (amount > 0) fill = Math.max(1, fill);
        if (fill > 0) {
            g.fill(x + 1, y + 1, x + 1 + fill, y + h - 1, BROTH);
            g.fill(x + 1, y + 1, x + 1 + fill, y + 2, BROTH_TOP);
        }
        if (every > 0) {
            for (int m = every; m < most; m += every) {
                int mx = x + 1 + (int) Math.round(inner * (double) m / most);
                g.fill(mx, y + 1, mx + 1, y + h - 1, 0x50000000);
            }
        }
    }

    /** The canister row under the pointer (an index into the secondees' list), or -1. */
    private int canisterAt(List<Integer> places, int x, int y) {
        if (x < X0 || x >= X1 || y < CAN_Y) return -1;
        int i = (y - CAN_Y) / ROW_H;
        if (i >= CAN_ROWS) return -1;
        int r = brothScroll + i;
        return r < places.size() ? r : -1;
    }

    private List<Component> brothTooltip(int x, int y) {
        if (x >= X0 && x < X1 && y >= GAUGE_Y && y < GAUGE_Y + GAUGE_H) {
            return List.of(Component.translatable(KEY + "broth_tank"),
                    Component.translatable(KEY + "broth_mb", menu.brothTank(), com.coolfreeze23.headinajar.staff.second.BrothTank.TANK).withStyle(ChatFormatting.GRAY),
                    Component.translatable(KEY + "broth_hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (menu.roster == null) return null;
        List<Integer> places = secondees();
        int r = canisterAt(places, x, y);
        if (r < 0) return null;
        int place = places.get(r), mB = menu.canister(place);
        ClockNet.Row row = rows().get(place);
        List<Component> tip = new ArrayList<>();
        tip.add(row.name());
        tip.add(Component.translatable(KEY + "canister_line", mB, CAN).withStyle(ChatFormatting.GRAY));
        if (mB <= 0) tip.add(Component.translatable("staff.headinajar.say.secondment.dry").withStyle(ChatFormatting.YELLOW));
        return tip;
    }

    /** Only the roster and shifts use the menu's selected worker. Broth has its own row order. */
    private static void rowBand(GuiGraphics g, int r, int y, int h, int x1, int hovered, boolean selected) {
        int color = selected ? SELECTED : r == hovered ? HOVER : r % 2 == 1 ? STRIPE : 0;
        if (color != 0) g.fill(X0 - 1, y, x1, y + h, color);
        if (selected) g.fill(X0 - 1, y, X0, y + h, ENAMEL);
    }

    private static void scrollBar(GuiGraphics g, int y, int rowHeight, int visible, int total, int first) {
        if (total <= visible) return;
        int x0 = X1 - SCROLL_W, track = visible * rowHeight;
        int thumb = thumbHeight(rowHeight, visible, total);
        int ty = y + thumbY(rowHeight, visible, total, first);
        g.fill(x0 - 1, y - 1, X1 + 1, y + track + 1, CASE_EDGE);
        g.fill(x0, y, X1, y + track, ENAMEL);
        g.fill(x0, ty, X1, ty + thumb, BRASS_LIGHT);
        g.fill(x0 + 1, ty + 1, X1, ty + thumb, BRASS);
    }

    /** A small flat button: raised, sunk when {@code on}, faded when {@code dim}. */
    private void smallButton(GuiGraphics g, int x, int y, int w, int h, Component label, boolean on, boolean dim, boolean hover) {
        g.fill(x, y, x + w, y + h, 0xFF373737);
        if (on) {
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF346761);
            g.fill(x + 1, y + 1, x + w - 1, y + 2, CASE_EDGE);
        } else {
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, dim ? 0xFFCDC9BE : hover ? HOVER : PAPER);
            g.fill(x + 1, y + 1, x + w - 1, y + 2, PAPER_LIGHT);
            g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 0xFFAA9876);
        }
        int color = on ? 0xFFFFFF : dim ? FAINT : TEXT;
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 1, color, false);
    }

    /** Wraps text across the panel starting at y, drawing at most {@code lines} lines. */
    private void wrapped(GuiGraphics g, Component text, int y, int lines) {
        List<FormattedCharSequence> split = font.split(text, X1 - X0);
        for (int i = 0; i < split.size() && i < lines; i++) {
            g.drawString(font, split.get(i), X0, y + i * 10, NOTE, false);
        }
    }

    /** An item drawn at half size (8 px), faded for a worker out of reach. */
    private void icon(GuiGraphics g, ItemStack stack, int x, int y, boolean faded) {
        if (stack.isEmpty()) return;
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(0.5f, 0.5f, 0.5f);
        g.renderItem(stack, 0, 0);
        pose.popPose();
        if (faded) {
            pose.pushPose();
            pose.translate(0, 0, 300);
            g.fill(x, y, x + 8, y + 8, 0xA0C6C6C6);
            pose.popPose();
        }
    }

    /** A 7 px picture from rows of characters: each character's colour from {@code colors} ('.' is none). */
    private static void pixels(GuiGraphics g, int x, int y, String[] rows, Map<Character, Integer> colors) {
        for (int j = 0; j < rows.length; j++) {
            String row = rows[j];
            for (int i = 0; i < row.length(); i++) {
                Integer c = colors.get(row.charAt(i));
                if (c != null) g.fill(x + i, y + j, x + i + 1, y + j + 1, c);
            }
        }
    }

    private static final String[] SUN = {"...o...", ".o...o.", "..yyy..", "oyyyyyo", "..yyy..", ".o...o.", "...o..."};
    private static final String[] MOON = {"..mm...", ".mm....", "mm.....", "mm.....", "mm.....", ".mm....", "..mm..."};
    private static final String[] DUST = {"...d...", "..rrr..", ".rrrrr.", "drrbrrd", ".rrrrr.", "..rrr..", "...d..."};
    private static final Map<Character, Integer> SHIFT_COLORS = Map.of('o', 0xFFD08A28, 'y', 0xFFF2C744, 'm', 0xFF5A6E9C,
            'r', 0xFFB81C1C, 'd', 0xFF6E1010, 'b', 0xFFFF5A4A);

    private static void shiftPip(GuiGraphics g, int shift, int x, int y) {
        String[] p = switch (shift) {
            case 0 -> SUN;
            case 1 -> MOON;
            case 2 -> DUST;
            default -> null;
        };
        if (p != null) pixels(g, x, y, p, SHIFT_COLORS);
    }

    // the morale faces: a smile, a slight one, a flat line, a flat line under a frown
    private static final String[] ENGAGED = {".fffff.", "fffffff", "ffkfkff", "fffffff", "fkfffkf", "ffkkkff", ".fffff."};
    private static final String[] CONTENT = {".fffff.", "fffffff", "ffkfkff", "fffffff", "ffffffk", "fkkkkff", ".fffff."};
    private static final String[] DISENGAGED = {".fffff.", "fffffff", "ffkfkff", "fffffff", "fffffff", "fkkkkkf", ".fffff."};
    private static final String[] GRIEVANCE = {".fffff.", "fkfffkf", "ffkfkff", "fffffff", "fffffff", "fkkkkkf", ".fffff."};

    private static void face(GuiGraphics g, int face, int x, int y) {
        Band band = face >= 0 && face < Band.values().length ? Band.values()[face] : Band.NONE;
        String[] p;
        int skin;
        switch (band) {
            case ENGAGED -> {
                p = ENGAGED;
                skin = 0xFF7CC45A;
            }
            case CONTENT -> {
                p = CONTENT;
                skin = 0xFFC2CC5A;
            }
            case DISENGAGED -> {
                p = DISENGAGED;
                skin = 0xFFD9B04E;
            }
            case GRIEVANCE -> {
                p = GRIEVANCE;
                skin = 0xFFD0604A;
            }
            default -> {
                return;
            }
        }
        pixels(g, x, y, p, Map.of('f', skin, 'k', 0xFF2A2A2A));
    }

    // --- words --------------------------------------------------------------------------------------------------------

    /** A line cut with "..." to {@code room} px. */
    private FormattedCharSequence cut(Component text, int room) {
        if (font.width(text) <= room) return text.getVisualOrderText();
        FormattedText part = font.substrByWidth(text, Math.max(0, room - font.width("...")));
        return Language.getInstance().getVisualOrder(FormattedText.composite(part, FormattedText.of("...")));
    }

    private static Component shiftName(int shift) {
        WorkerData.Shift[] all = WorkerData.Shift.values();
        return shift >= 0 && shift < all.length
                ? Component.translatable("staff.headinajar.shift." + all[shift].name().toLowerCase(Locale.ROOT)) : Component.literal("?");
    }

    private static Component jobName(String job) {
        return job.isEmpty() ? Component.translatable(KEY + "no_job") : Component.translatable("staff.headinajar.job." + job);
    }

    /**
     * A row's status. A stop line sent without its argument (the tool it is out of, say) loses the sentence that needed
     * it; one that is nothing but that sentence takes the worker's name.
     */
    static Component status(ClockNet.Row row) {
        String key = row.status();
        Language lang = Language.getInstance();
        if (key.isEmpty()) return Component.empty();
        if (!lang.has(key)) return Component.translatable(key);
        String raw = lang.getOrDefault(key);
        if (!ARG.matcher(raw).find()) return Component.translatable(key);
        StringBuilder kept = new StringBuilder();
        for (String sentence : raw.split("(?<=[.!?])\\s+")) {
            if (ARG.matcher(sentence).find()) continue;
            if (!kept.isEmpty()) kept.append(' ');
            kept.append(sentence);
        }
        return kept.isEmpty() ? Component.translatable(key, row.name()) : Component.literal(kept.toString().replace("%%", "%"));
    }

    private ItemStack egg(ClockNet.Row row) {
        EntityType<?> type = row.type();
        if (type == null) return ItemStack.EMPTY;
        return eggs.computeIfAbsent(type, t -> {
            SpawnEggItem egg = SpawnEggItem.byId(t);
            return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
        });
    }

    /** A Job Card printed for a job, for its look. */
    private ItemStack card(String job) {
        return cards.computeIfAbsent(job, j -> {
            ItemStack stack = new ItemStack(WorkRegistry.JOB_CARD.get());
            stack.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(Order.EMPTY.withJob(j), "", 0L));
            return stack;
        });
    }

    /** What the pointer is over (panel px), as tooltip lines; null for nothing. */
    private List<Component> tooltip(int x, int y) {
        for (int t = 0; t < TimeClockMenu.TABS; t++) {
            int tx = X0 + t * TAB_STEP;
            if (x >= tx && x < tx + TAB_W && y >= TAB_Y && y < BODY_Y) return List.of(Component.translatable(KEY + TAB_KEYS[t]));
        }
        if (menu.tab() == TimeClockMenu.BROTH) return brothTooltip(x, y);
        ClockNet.ClockRoster roster = menu.roster;
        if (roster == null) return null;
        List<ClockNet.Row> rows = roster.rows();
        switch (menu.tab()) {
            case TimeClockMenu.ROSTER -> {
                int r = rowAt(rows, x, y, ROW_H, listRight(rows));
                if (r < 0) return null;
                List<Component> tip = rowTooltip(rows.get(r));
                ClockNet.CareerRow career = career(rows.get(r));
                if (career != null) {
                    // 0.7.2: the grade, and a review due (the grade it would give) or done today
                    tip.add(1, Component.translatable(KEY + "grade_line", com.coolfreeze23.headinajar.staff.Grades.name(career.grade())).withStyle(ChatFormatting.GRAY));
                    if (career.has(ClockNet.CareerRow.DUE)) {
                        tip.add(2, Component.translatable(KEY + "review_due_line", com.coolfreeze23.headinajar.staff.Grades.name(career.earned())).withStyle(ChatFormatting.GOLD));
                    } else if (career.has(ClockNet.CareerRow.TODAY)) {
                        tip.add(2, Component.translatable(KEY + "reviewed_today").withStyle(ChatFormatting.GRAY));
                    }
                }
                return tip;
            }
            case TimeClockMenu.SHIFTS -> {
                int x1 = listRight(rows), r = rowAt(rows, x, y, SHIFT_H, x1);
                if (r < 0) return null;
                ClockNet.Row row = rows.get(r);
                int[] b = shiftButtons(x1);
                if (row.noDay() && x >= b[0] && x < b[0] + b[1]) {
                    return List.of(Component.translatable("refusal.headinajar.shift.no_hard_hat").withStyle(ChatFormatting.RED));
                }
                return x < b[0] ? rowTooltip(row) : null;
            }
            case TimeClockMenu.RACK -> {
                List<Integer> takers = roster.takers();
                for (int i = 0; i < takers.size() && i < 8; i++) {
                    int sx = TimeClockMenu.RACK_X + i * 18;
                    if (x >= sx && x < sx + 16 && y >= TimeClockMenu.RACK_Y + 17 && y < TimeClockMenu.RACK_Y + 28) {
                        return List.of(Component.translatable(KEY + "takers", takers.get(i)));
                    }
                }
            }
            case TimeClockMenu.DRAWER -> {
                List<ClockNet.Owed> owed = roster.owed();
                int y0 = TimeClockMenu.DRAWER_Y + 33;
                for (int i = 0; i < owed.size() && i < 18; i++) {
                    int ix = X0 + (i % 9) * 18, iy = y0 + (i / 9) * 18;
                    if (x >= ix && x < ix + 16 && y >= iy && y < iy + 16) {
                        ClockNet.Owed o = owed.get(i);
                        return List.of(Component.empty().append(new ItemStack(o.asItem()).getHoverName()).append(" x" + o.count()));
                    }
                }
            }
            default -> {
            }
        }
        return null;
    }

    // --- the career (0.7.2) -------------------------------------------------------------------------------------------

    /** A row's career as last sent, or null (not here, or a server without it). */
    private ClockNet.CareerRow career(ClockNet.Row row) {
        ClockNet.ClockCareer c = menu.career;
        return c == null || row == null ? null : c.of(row.id());
    }

    /** The rows' count, and on the Roster the strike's lines under them. */
    private int size(List<ClockNet.Row> rows) {
        // 0.8.4: and the Retired section under them (Retirement)
        return rows.size() + (menu.tab() == TimeClockMenu.ROSTER ? underLines(rows).size() : 0);
    }

    /**
     * The Roster's lines under the staff: the strike's, then the Retired section (0.8.4), each fitted to the list's width
     * with a scroll bar (so the count does not depend on whether there is one); with nobody on the roster, a note first.
     */
    private List<Component> underLines(List<ClockNet.Row> rows) {
        List<Component> above = strikeLines();
        int width = X1 - SCROLL_W - 2 - X0;
        if (menu.career != null && !menu.career.striking() && !above.isEmpty()) {
            // the Roster's notes (the automation line) on as many rows as they need, not cut short as a striker's are
            List<Component> notes = new ArrayList<>();
            for (Component note : above) notes.addAll(rowsOf(note, width));
            above = notes;
        }
        if (rows.isEmpty()) {
            // the note on as many rows as it needs (in Portuguese it does not fit on one)
            above = new java.util.ArrayList<>(above);
            above.addAll(0, rowsOf(Component.translatable(KEY + "nobody_retired"), width));
        }
        return RetiredSection.with(above, menu.pos(), font, width);
    }

    /** A line split to the width given (panel px), a row each. */
    private List<Component> rowsOf(Component line, int width) {
        List<Component> out = new ArrayList<>();
        for (net.minecraft.network.chat.FormattedText row : font.getSplitter().splitLines(line, width, net.minecraft.network.chat.Style.EMPTY)) {
            out.add(Component.literal(row.getString()));
        }
        return out;
    }

    /** A striking site's section of the Roster: "ON STRIKE" and the demands' heading, then a line a striker. */
    private List<Component> strikeLines() {
        ClockNet.ClockCareer c = menu.career;
        if (c == null) return List.of();
        // 0.8.4: the Roster's notes (the automation line) come in the same list when there is no strike
        if (!c.striking()) return c.demands();
        List<Component> out = new ArrayList<>();
        out.add(Component.translatable(KEY + "strike").append(" \u00b7 ").append(Component.translatable(KEY + "demands")));
        out.addAll(c.demands());
        return out;
    }

    /** A button's tooltip: its name, then what it would do or why it cannot. */
    private static Component tip(String button, Component why, ChatFormatting style) {
        return Component.translatable(KEY + button).withStyle(ChatFormatting.WHITE).append("\n").append(why.copy().withStyle(style));
    }

    /** What Review would do for the picked row, or why it cannot. */
    private static Component reviewTip(ClockNet.Row row, ClockNet.CareerRow career) {
        if (row == null) return tip("review", Component.translatable(KEY + "pick_first"), ChatFormatting.GRAY);
        if (career == null) return tip("review", Component.translatable(KEY + "review_away"), ChatFormatting.GRAY);
        if (career.has(ClockNet.CareerRow.TODAY)) return tip("review", Component.translatable("refusal.headinajar.review.today", row.name()), ChatFormatting.RED);
        return tip("review", Component.translatable(KEY + "review_hint"), ChatFormatting.GRAY);
    }

    /** What Promote would do for the picked row, or why it cannot. */
    private static Component promoteTip(ClockNet.Row row, ClockNet.CareerRow career) {
        if (row == null) return tip("promote", Component.translatable(KEY + "pick_first"), ChatFormatting.GRAY);
        if (career == null) return tip("promote", Component.translatable(KEY + "out_of_reach"), ChatFormatting.GRAY);
        int g = career.grade();
        if (g == com.coolfreeze23.headinajar.staff.Grades.INTERN) return tip("promote", Component.translatable("refusal.headinajar.promotion.intern"), ChatFormatting.RED);
        if (g < com.coolfreeze23.headinajar.staff.Grades.TEAM_LEAD) {
            return tip("promote", Component.translatable("refusal.headinajar.promotion.below", row.name(), com.coolfreeze23.headinajar.staff.Grades.name(g)), ChatFormatting.RED);
        }
        return tip("promote", Component.translatable(KEY + "promote_hint"), ChatFormatting.GRAY);
    }

    /** A grade's mark beside the name, 5 x 7: nothing for an Intern, one brass stripe, two, a Team Lead's tie. */
    private static void gradeMark(GuiGraphics g, int grade, int x, int y) {
        switch (grade) {
            case 1 -> g.fill(x, y + 5, x + 5, y + 7, BRASS);
            case 2 -> {
                g.fill(x, y + 1, x + 5, y + 3, BRASS);
                g.fill(x, y + 5, x + 5, y + 7, BRASS);
            }
            case 3 -> pixels(g, x, y, TIE_MARK, TIE_COLORS);
            default -> {
            }
        }
    }

    private static final String[] TIE_MARK = {".kkk.", "..t..", ".ttt.", ".ttt.", ".ttt.", "..t..", "....."};
    private static final Map<Character, Integer> TIE_COLORS = Map.of('k', BRASS_LIGHT, 't', TIE);

    /** A small button with an item's picture at half size in place of its words (the words in its tooltip and narration). */
    private static final class IconButton extends Button {
        private final ItemStack picture;

        IconButton(int x, int y, Component label, ItemStack picture, OnPress press) {
            super(x, y, ICON_W, BUTTON_H, label, press, DEFAULT_NARRATION);
            this.picture = picture;
        }

        @Override
        public void renderString(GuiGraphics g, net.minecraft.client.gui.Font font, int color) {
            var pose = g.pose();
            pose.pushPose();
            pose.translate(getX() + (width - 8) / 2f, getY() + (height - 8) / 2f, 0);
            pose.scale(0.5f, 0.5f, 0.5f);
            g.renderItem(picture, 0, 0);
            pose.popPose();
            if (!active) g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1, 0x80555555);
        }
    }

    /** A worker's whole row: name, number and species, job, shift, morale, status. */
    private static List<Component> rowTooltip(ClockNet.Row row) {
        List<Component> tip = new ArrayList<>();
        tip.add(row.name());
        Component species = row.type() == null ? null : row.type().getDescription();
        if (row.number() > 0 || species != null) {
            var line = Component.empty().withStyle(ChatFormatting.GRAY);
            if (row.number() > 0) line.append(Component.translatable(KEY + "number", Staff.number(row.number())));
            if (row.number() > 0 && species != null) line.append(" · ");
            if (species != null) line.append(species);
            tip.add(line);
        }
        tip.add(Component.translatable(KEY + "job_line", jobName(row.job())).withStyle(ChatFormatting.GRAY));
        if (row.shift() >= 0) tip.add(Component.translatable(KEY + "shift_line", shiftName(row.shift())).withStyle(ChatFormatting.GRAY));
        Band band = row.face() >= 0 && row.face() < Band.values().length ? Band.values()[row.face()] : Band.NONE;
        if (band != Band.NONE && band != Band.TROPHY) tip.add(Component.translatable(KEY + "morale_line", Component.translatable(band.key())).withStyle(ChatFormatting.GRAY));
        tip.add(status(row).copy().withStyle(ChatFormatting.YELLOW));
        return tip;
    }
}
