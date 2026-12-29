package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.menu.SeparationChairMenu;
import com.coolfreeze23.headinajar.menu.SeparationChairMenu.Step;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The chair console: the next action, parts, blade wear, and Form 27-B with a Sign button that must be held
 * for two seconds by the player sitting in the chair.
 */
public class SeparationChairScreen extends AbstractContainerScreen<SeparationChairMenu> {
    private static final ResourceLocation BACKGROUND = ConsoleArt.panel("separation_chair");
    private static final int SIGN_X = 74, SIGN_Y = 70, SIGN_W = 94, SIGN_H = 16;
    private final SignHold hold = new SignHold();
    private final ItemStack[] ghosts = {
            new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
            new ItemStack(ModRegistry.COLLAR_CAM.get()), new ItemStack(ModRegistry.SALINE_BOTTLE.get())
    };
    private Step step = Step.RUNNING;
    private int lastCharge = -1, chargingTicks;

    public SeparationChairScreen(SeparationChairMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 180;
        inventoryLabelY = imageHeight - 93;
        titleLabelY = 5;
    }

    private static Component help(String key, Object... args) {
        return Component.translatable("gui.headinajar.chair.help." + key, args);
    }

    private Component part(int slot) {
        int count = slot == SeparationChairBlockEntity.SLOT_SALINE ? menu.salineNeeded() : 1;
        return help("part", count, ghosts[slot].getHoverName());
    }

    private Component heading() {
        return switch (step) {
            case RUNNING -> Component.translatable("gui.headinajar.chair.running",
                    Math.round(100f * menu.opTick() / SeparationChairBlockEntity.OP_TICKS));
            case POWER -> help("need", energyLabel(SeparationChairBlockEntity.energyCost() - menu.energy()));
            case READY -> help("ready");
            case ALREADY -> help("already");
            default -> help("next");
        };
    }

    private Component action(Step current) {
        return switch (current) {
            case RUNNING -> Component.translatable("refusal.headinajar.chair.in_use");
            case ALREADY -> help("reattach");
            case BLOCKED -> {
                var blocked = menu.obstruction();
                yield blocked == null ? Component.empty() : help("clear", Component.translatable(menu.chair().spaceName(blocked)));
            }
            case POWER -> chargingTicks > 0 ? help("charging", energyLabel(SeparationChairBlockEntity.energyCost())) : help("power");
            case JAR, GOGGLES, COLLAR, SALINE -> part(current.slot);
            case SIT -> help("sit");
            case READY -> help("commit", SeparationChairBlockEntity.CUT_TICK / 20);
        };
    }

    private boolean overSign(double mx, double my) {
        return mx >= leftPos + SIGN_X && mx < leftPos + SIGN_X + SIGN_W && my >= topPos + SIGN_Y && my < topPos + SIGN_Y + SIGN_H;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        // the screen's own press, so any mouse button works whatever the attack and use keys are bound to
        if (!overSign(mx, my)) return super.mouseClicked(mx, my, button);
        Step current = menu.nextStep(minecraft.player);
        if (current == Step.READY) hold.press(button);
        else ClientRefusals.local(action(current));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (hold.release(button)) return true;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        double mx = minecraft.mouseHandler.xpos() * width / minecraft.getWindow().getScreenWidth();
        double my = minecraft.mouseHandler.ypos() * height / minecraft.getWindow().getScreenHeight();
        if (lastCharge >= 0 && menu.energy() > lastCharge) chargingTicks = 20;
        else if (chargingTicks > 0) chargingTicks--;
        lastCharge = menu.energy();
        if (hold.holding() && hold.tick(overSign(mx, my), menu.nextStep(minecraft.player) == Step.READY)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SeparationChairMenu.BUTTON_SIGN);
        }
    }

    @Override
    public void removed() {
        hold.reset();
        super.removed();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        // energy bar under the slots
        int energy = menu.energy();
        int cost = SeparationChairBlockEntity.energyCost();
        int capacity = Math.max(SeparationChairBlockEntity.CAPACITY, cost);
        int filled = Math.round(42f * Math.min(1, energy / (float) capacity));
        g.fill(leftPos + 26, topPos + 70, leftPos + 68, topPos + 75, 0xFF26323A);
        g.fill(leftPos + 26, topPos + 70, leftPos + 26 + filled, topPos + 75, energy >= cost ? 0xFF3FD8F0 : 0xFFE0A030);
        if (chargingTicks > 0 && filled > 1 && minecraft.level != null
                && com.coolfreeze23.headinajar.client.fx.Comfort.motion() > 0) {
            int mark = leftPos + 26 + (int) (minecraft.level.getGameTime() % filled);
            g.fill(mark, topPos + 70, mark + 1, topPos + 75, 0x90FFFFFF);
        }
        // the Sign button: paper with a fill that grows while held
        int x = leftPos + SIGN_X, y = topPos + SIGN_Y;
        boolean ok = step == Step.READY;
        int border = ok && overSign(mouseX, mouseY) ? 0xFF124736 : 0xFF493F40;
        g.fill(x, y, x + SIGN_W, y + SIGN_H, border);
        g.fill(x + 1, y + 1, x + SIGN_W - 1, y + SIGN_H - 1, ok ? 0xFF78A07A : 0xFF968E85);
        g.fill(x + 1, y + 1, x + SIGN_W - 2, y + SIGN_H - 2, ok ? 0xFFF3FFDC : 0xFFF2EDDC);
        g.fill(x + 2, y + 2, x + SIGN_W - 2, y + SIGN_H - 3, ok ? 0xFFBCE6AD : 0xFFC9C3B5);
        if (hold.held() > 0) g.fill(x + 1, y + 1, x + 1 + (SIGN_W - 2) * hold.held() / SignHold.HOLD_TICKS, y + SIGN_H - 1, 0xFF8FD08F);
    }

    private static Component energyLabel(int fe) {
        return fe >= 1000 && fe % 1000 == 0
                ? Component.translatable("gui.headinajar.chair.energy", fe / 1000)
                : Component.translatable("gui.headinajar.chair.energy_fe", fe);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, 0x404040, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        Component stored = energyLabel(menu.energy());
        g.drawString(font, stored, 36 - font.width(stored) / 2, 77, 0x404040, false);

        int ink = step == Step.READY ? 0x1B542D : step == Step.BLOCKED || step == Step.ALREADY ? 0x882617 : 0x234453;
        g.drawString(font, heading(), SIGN_X, 16, ink, false);
        int y = 26;
        for (var line : font.split(action(step), SIGN_W)) {
            if (y > 53) break;
            g.drawString(font, line, SIGN_X, y, 0x272727, false);
            y += font.lineHeight;
        }
        int risk = menu.botchChance();
        Component wear = risk > 0 ? help("risk", risk) : Component.translatable("gui.headinajar.chair.wear", menu.wear());
        g.drawString(font, wear, SIGN_X, 61, risk > 0 ? 0x882617 : 0x404040, false);
        Component sign = switch (step) {
            case READY -> Component.translatable(hold.held() > 0 ? "gui.headinajar.chair.signing" : "gui.headinajar.chair.sign");
            case SIT -> Component.translatable("gui.headinajar.chair.sit");
            default -> help("locked");
        };
        g.drawString(font, sign, SIGN_X + (SIGN_W - font.width(sign)) / 2, SIGN_Y + 4, 0x3A2A10, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        step = menu.nextStep(minecraft.player);
        super.render(g, mouseX, mouseY, partialTick);
        if (!hold.holding() && overSign(mouseX, mouseY)) {
            if (step != Step.READY) {
                g.renderComponentTooltip(font, List.of(heading(), action(step)), mouseX, mouseY);
                return;
            }
            g.renderComponentTooltip(font, signingTerms(), mouseX, mouseY);
            return;
        }
        if (hoveredSlot != null && hoveredSlot.index < ghosts.length && !hoveredSlot.hasItem() && step != Step.RUNNING) {
            g.renderComponentTooltip(font, List.of(part(hoveredSlot.index), help("transfer")), mouseX, mouseY);
            return;
        }
        renderTooltip(g, mouseX, mouseY);
    }

    private List<Component> signingTerms() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("gui.headinajar.chair.form").withStyle(ChatFormatting.GOLD));
        if (menu.botchChance() > 0) lines.add(help("blade", menu.botchChance()).copy().withStyle(ChatFormatting.RED));
        lines.add(Component.translatable("gui.headinajar.chair.form.hold", SignHold.HOLD_TICKS / 20));
        lines.add(Component.translatable("gui.headinajar.chair.form.cancel", Component.keybind("key.sneak"),
                SeparationChairBlockEntity.CUT_TICK / 20));
        lines.add(Component.translatable("gui.headinajar.chair.form.fee", energyLabel(SeparationChairBlockEntity.cancellationCost())));
        lines.add(help("payment", energyLabel(SeparationChairBlockEntity.energyCost())).copy().withStyle(ChatFormatting.YELLOW));
        boolean packed = minecraft.player.getInventory().hasAnyMatching(s -> s.is(ModRegistry.SUTURE_KIT.get()));
        lines.add(Component.translatable("gui.headinajar.chair.form." + (packed ? "insured" : "insurance"))
                .withStyle(packed ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        lines.add(Component.translatable("gui.headinajar.chair.form.body", minecraft.player.getName()).withStyle(ChatFormatting.GRAY));
        return lines;
    }

    @Override
    protected void renderSlot(GuiGraphics g, Slot slot) {
        super.renderSlot(g, slot);
        if (slot.index >= ghosts.length || step == Step.RUNNING) return;
        if (!slot.hasItem()) {
            g.renderFakeItem(ghosts[slot.index], slot.x, slot.y);
            g.fill(net.minecraft.client.renderer.RenderType.guiGhostRecipeOverlay(), slot.x, slot.y, slot.x + 16, slot.y + 16, 0x808B8B8B);
        }
        if (slot.index == step.slot) g.renderOutline(slot.x - 1, slot.y - 1, 18, 18, 0xFFFFDC5B);
    }
}
