package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.google.gson.Gson;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.scene.PonderStoryBoard;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.foundation.PonderIndex;
import net.createmod.ponder.foundation.ui.PonderButton;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Client-only. The manifest is compiled alongside the NBT, with no scene worlds retained between visits. */
public final class OrientationPonder implements PonderPlugin {
    record Step(String focus, int x, int z, String icon, String cue, String text, int readingLength) {
        /** Allow time for the longer translation, including the fades, without desynchronizing actors. */
        int durationTicks() {
            int length = Math.max(text.length(), readingLength);
            return Math.max(Mth.clamp(55 + length * 2 / 3, 86, 112), 12 + (length * 5 + 3) / 4);
        }

        /** Warning icons can refer to alternative equipment. Only install parts shown in a fitting step. */
        boolean fitsGantryPart() {
            return focus.equals("assembly_gantry") && !cue.equals("warn");
        }
    }

    record Chapter(String group, String title, List<String> links, List<String> pages, List<Step> steps) {}
    record Group(String icon, String title, String description) {}
    record Guide(Map<String, Group> groups, Map<String, Chapter> items, Map<String, List<String>> tourLinks) {}

    /** Keep the back row and raised cockpit below the title at high GUI scales. */
    static void frame(SceneBuilder scene, float scale) {
        int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();
        float compact = Mth.clamp((300 - height) / 60f, 0, 1);
        scene.scaleSceneView(scale * (1 - .20f * compact));
        scene.setSceneOffsetY(-.72f * compact);
    }

    // Ponder adds five ticks at each end of showText and showControls. Budget those
    // fades plus two clear ticks inside the existing window so the next instruction
    // never draws over the old one. Keep keyframes and machine motion in sync.
    static int overlayTicks(int windowTicks) {
        return windowTicks - 2 * 5 - 2;
    }

    private final Guide guide;
    private static final Map<String, PonderStoryBoard> TOURS = Map.of(
            "site", ClinicScenes::site, "separation", ClinicScenes::separation, "recovery", RecoveryScene::recovery,
            "modules", ModulesScene::modules, "dispatch", DispatchScene::dispatch,
            "assignments", AssignmentsScene::assignments,
            "research", ResearchScene::research, "garage", GarageScene::garage);

    private OrientationPonder() {
        try (var reader = new InputStreamReader(Objects.requireNonNull(HeadInAJar.class
                .getResourceAsStream("/assets/headinajar/ponder/guide.json")), StandardCharsets.UTF_8)) {
            guide = new Gson().fromJson(reader, Guide.class);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    public static void install() {
        var plugin = new OrientationPonder();
        PonderIndex.addPlugin(plugin);
        NeoForge.EVENT_BUS.addListener(plugin::addShortcuts);
        NeoForge.EVENT_BUS.addListener(DepartmentLayout::fit);
    }

    static ItemStack icon(String name) {
        ResourceLocation key = name.contains(":") ? ResourceLocation.parse(name) : HeadInAJar.id(name);
        return BuiltInRegistries.ITEM.getOptional(key).orElseThrow().getDefaultInstance();
    }

    @Override
    public String getModId() {
        return HeadInAJar.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        guide.items.forEach((id, chapter) -> {
            var item = HeadInAJar.id(id);
            var tag = HeadInAJar.id(chapter.group);
            add(helper, item, tag, id);
            for (String page : chapter.pages) add(helper, item, tag, page);
        });
    }

    private void add(PonderSceneRegistrationHelper<ResourceLocation> helper, ResourceLocation item,
                     ResourceLocation tag, String page) {
        var tour = TOURS.get(page);
        if (tour != null) helper.addStoryBoard(item, page, tour, tag);
        else {
            var chapter = Objects.requireNonNull(guide.items.get(page), page);
            helper.addStoryBoard(item, "item_" + page,
                    (scene, util) -> ItemScene.show(scene, util, page, chapter), tag);
        }
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        guide.groups.forEach((name, group) -> helper.registerTag(HeadInAJar.id(name))
                .item(icon(group.icon).getItem()).title(group.title).description(group.description).addToIndex().register());
        guide.items.forEach((id, chapter) -> helper.addTagToComponent(HeadInAJar.id(id), HeadInAJar.id(chapter.group)));
    }

    /** Native Ponder navigation preserves the open inventory, breadcrumb trail and back button. */
    private void addShortcuts(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PonderUI ui)) return;
        var id = BuiltInRegistries.ITEM.getKey(ui.getSubject().getItem());
        if (!id.getNamespace().equals(HeadInAJar.MOD_ID)) return;
        Chapter chapter = guide.items.get(id.getPath());
        if (chapter == null) return;
        for (int i = 0; i < 4; i++) event.addListener(new Shortcut(ui, i));
        var grid = StepOverlay.recipeGrid(id.getPath(), id.getPath(), ItemStack.EMPTY, ItemStack.EMPTY);
        if (grid != null) event.addListener(new RecipePeek(ui, grid, guide.items.keySet()));
    }

    private final class Shortcut extends PonderButton {
        private final PonderUI ui;
        private final int slot;
        private ResourceLocation scene;
        private Component position;
        private final List<Component> contents = new ArrayList<>();

        Shortcut(PonderUI ui, int slot) {
            super(0, 24);
            this.ui = ui;
            this.slot = slot;
            // Catnip otherwise places the tooltip under the following buttons in the row.
            lockedTooltipY = 42;
            updatePage();
        }

        @Override
        public void tick() {
            super.tick();
            updatePage();
        }

        private void updatePage() {
            ResourceLocation current = ui.getActiveScene().getId();
            if (Objects.equals(scene, current)) return;
            scene = current;
            List<String> links = List.of();
            if (scene != null && scene.getNamespace().equals(HeadInAJar.MOD_ID)) {
                String path = scene.getPath();
                Chapter chapter = path.startsWith("item_") ? guide.items.get(path.substring(5)) : null;
                links = chapter == null ? guide.tourLinks.getOrDefault(path, List.of()) : chapter.links;
            }
            // A route back to the current item would just re-open its first page.
            String subject = BuiltInRegistries.ITEM.getKey(ui.getSubject().getItem()).getPath();
            if (slot == 0) updateContents(subject);
            var targets = links.stream().filter(k -> !k.equals(subject)).toList();
            visible = active = slot < targets.size();
            if (!visible) return;
            // The native title occupies x=58..238. Wrap at the right edge before reaching it.
            int columns = ui.width < 360 ? 2 : targets.size();
            setX(ui.width - 28 * (columns - slot % columns) - (ui.width < 410 ? 0 : 22));
            setY(ui.width < 360 ? 6 + 28 * (slot / columns) : 24);
            String item = targets.get(slot);
            var stack = icon(item);
            showing(stack);
            setMessage(stack.getHoverName());
            toolTip.clear();
            toolTip.add(stack.getHoverName());
            toolTip.add(Component.translatable("headinajar.ponder.item_" + item + ".header").withStyle(ChatFormatting.AQUA));
            withCallback(() -> ScreenOpener.transitionTo(PonderUI.of(stack)));
        }

        /** Describe this item's route, even when the current page demonstrates a different item. */
        private void updateContents(String subject) {
            position = null;
            contents.clear();
            if (scene == null || !scene.getNamespace().equals(HeadInAJar.MOD_ID)) return;
            List<String> route = new ArrayList<>();
            route.add(subject);
            route.addAll(guide.items.get(subject).pages);
            for (int i = 0; i < route.size(); i++) {
                String page = route.get(i);
                String id = TOURS.containsKey(page) ? page : "item_" + page;
                boolean current = id.equals(scene.getPath());
                if (current) position = Component.translatable("headinajar.ponder.chapter", i + 1, route.size());
                contents.add(Component.literal((i + 1) + ". ")
                        .append(Component.translatable("headinajar.ponder." + id + ".header"))
                        .withStyle(current ? ChatFormatting.AQUA : ChatFormatting.WHITE));
            }
            var keys = Minecraft.getInstance().options;
            contents.add(Component.translatable("headinajar.ponder.browse",
                    keys.keyLeft.getTranslatedKeyMessage(), keys.keyRight.getTranslatedKeyMessage())
                    .withStyle(ChatFormatting.GRAY));
        }

        @Override
        public void doRender(GuiGraphics graphics, int x, int y, float pt) {
            super.doRender(graphics, x, y, pt);
            if (slot != 0 || !isVisible()) return;
            var font = ui.getFontRenderer();
            if (ui.width >= 490) {
                var label = Component.translatable("headinajar.ponder.related");
                graphics.drawString(font, label, getX() - font.width(label) - 10, getY() + 6, 0xffd5eee7, true);
            }
            // Below the native two-line title and above the department tag. Keep the
            // full itinerary off the stage until the player asks for it.
            if (position == null || (ui.width < 410 && 69 + font.width(position) >= getX())) return;
            boolean hover = x >= 62 && x <= 66 + font.width(position) && y >= 57 && y < 72;
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 500);
            graphics.drawString(font, position, 64, 60, hover ? 0xffffffff : 0xffa3ebdc, true);
            if (hover) graphics.renderComponentTooltip(font, contents, x, y);
            graphics.pose().popPose();
        }
    }
}
