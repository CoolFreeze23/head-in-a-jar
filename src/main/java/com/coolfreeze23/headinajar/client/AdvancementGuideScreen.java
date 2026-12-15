package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.AdvancementGuide;
import com.coolfreeze23.headinajar.mixin.OrientationScreenAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Pack our visible rows before vanilla builds its widgets. Leave tab selection and scrolling to vanilla. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, value = Dist.CLIENT)
public final class AdvancementGuideScreen {
    private AdvancementGuideScreen() {}

    /** A phone call or a barrel can reveal the tab before the player has learned to make steel. */
    public static boolean offerBlend() {
        var mc = Minecraft.getInstance();
        return mc.player != null && !mc.player.isCreative() && !mc.player.isSpectator()
                && !mc.player.getRecipeBook().contains(HeadInAJar.id("separation_chair"));
    }

    @SubscribeEvent
    public static void beforeInit(ScreenEvent.Init.Pre event) {
        if (!(event.getScreen() instanceof AdvancementsScreen)) return;
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) AdvancementGuide.arrange(connection.getAdvancements().getTree());
    }

    public interface BookmarkTab {
        boolean headinajar$toggleBookmark(int x, int y);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void bookmark(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof AdvancementsScreen screen) || event.getButton() != 0
                || !Screen.hasShiftDown() || Screen.hasControlDown() || Screen.hasAltDown()) return;
        if (!(screen instanceof OrientationScreenAccess access)
                || !(access.headinajar$selectedTab() instanceof BookmarkTab target)) return;
        // Same coordinates as AdvancementsScreen.renderTooltips, including at odd GUI sizes.
        int x = Mth.floor(event.getMouseX()) - (screen.width - AdvancementsScreen.WINDOW_WIDTH) / 2 - 9;
        int y = Mth.floor(event.getMouseY()) - (screen.height - AdvancementsScreen.WINDOW_HEIGHT) / 2 - 18;
        if (target.headinajar$toggleBookmark(x, y)) event.setCanceled(true);
    }
}
