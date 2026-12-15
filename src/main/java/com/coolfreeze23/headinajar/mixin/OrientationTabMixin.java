package com.coolfreeze23.headinajar.mixin;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.AdvancementGuide;
import com.coolfreeze23.headinajar.client.AdvancementBookmark;
import com.coolfreeze23.headinajar.client.AdvancementGuideScreen;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementTab;
import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import net.minecraft.util.Mth;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** One initial pan on our own tab. Vanilla still chooses the tab and clamps the pan. */
@Mixin(AdvancementTab.class)
public abstract class OrientationTabMixin implements AdvancementGuideScreen.BookmarkTab {
    @Shadow private double scrollX;
    @Shadow private double scrollY;
    @Shadow @Final private Map<AdvancementHolder, AdvancementWidget> widgets;
    @Unique private AdvancementBookmark headinajar$bookmark;

    @Inject(method = "drawContents", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/gui/screens/advancements/AdvancementTab;centered:Z",
            opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER), require = 0)
    private void headinajar$focusGuide(GuiGraphics graphics, int x, int y, CallbackInfo ci) {
        var tab = (AdvancementTab) (Object) this;
        if (!tab.getRootNode().holder().id().equals(HeadInAJar.id("root"))) return;
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return;
        headinajar$bookmark = AdvancementBookmark.open(tab, widgets);
        var widget = headinajar$bookmark == null ? null : headinajar$bookmark.resolve();
        if (widget != null) {
            // The frame begins three pixels to the right of its widget. Centre it in 234 x 113.
            tab.scroll(101 - widget.getX() - scrollX, 43 - widget.getY() - scrollY);
            return;
        }
        var focus = AdvancementGuide.focus(connection.getAdvancements().getTree());
        if (focus != null) tab.scroll(104 - focus - scrollX, -scrollY);
    }

    @Override
    public boolean headinajar$toggleBookmark(int x, int y) {
        return headinajar$bookmark != null && headinajar$bookmark.toggle(Mth.floor(scrollX), Mth.floor(scrollY), x, y);
    }

    @Inject(method = "drawContents", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"), require = 0)
    private void headinajar$drawBookmark(GuiGraphics graphics, int x, int y, CallbackInfo ci) {
        if (headinajar$bookmark != null) {
            headinajar$bookmark.corner(graphics, Mth.floor(scrollX), Mth.floor(scrollY));
        }
    }

    @Inject(method = "drawTooltips", at = @At("TAIL"))
    private void headinajar$bookmarkHint(GuiGraphics graphics, int x, int y, int width, int height, CallbackInfo ci) {
        if (headinajar$bookmark == null) return;
        headinajar$bookmark.hint(graphics, Mth.floor(scrollX), Mth.floor(scrollY), x, y);
    }
}
