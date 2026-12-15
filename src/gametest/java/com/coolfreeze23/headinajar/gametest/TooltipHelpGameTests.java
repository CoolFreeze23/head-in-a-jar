package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.BlockTooltips;
import com.coolfreeze23.headinajar.item.CollarCamItem;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class TooltipHelpGameTests {
    private static final String PROMPT = "tooltip.headinajar.help.details";
    private static final TooltipFlag SHIFT = new Flags(true, false);
    private static final TooltipFlag INDEX = new Flags(false, true);

    private record Flags(boolean hasShiftDown, boolean shouldDisplayAllInformation) implements TooltipFlag {
        public boolean isAdvanced() { return false; }
        public boolean isCreative() { return false; }
    }

    private static List<String> keys(List<Component> lines) {
        return lines.stream().map(Component::getContents).filter(TranslatableContents.class::isInstance)
                .map(TranslatableContents.class::cast).map(TranslatableContents::getKey).toList();
    }

    private static List<String> hover(ItemStack stack, Item.TooltipContext context, TooltipFlag flags) {
        List<Component> lines = new ArrayList<>();
        stack.getItem().appendHoverText(stack, context, lines, flags);
        return keys(lines);
    }

    @GameTest(template = "platform")
    public static void aJarLeadsWithItsUseAndIndexesItsDetails(GameTestHelper h) {
        var context = Item.TooltipContext.of(h.getLevel());
        var search = Item.TooltipContext.of(h.getLevel().registryAccess());
        ItemStack jar = new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get());
        var overview = hover(jar, context, TooltipFlag.NORMAL);
        h.assertTrue(overview.equals(List.of("item.headinajar.life_support_jar.how", "item.headinajar.life_support_jar.slots", PROMPT)),
                "unexpected overview " + overview);
        var full = hover(jar, context, SHIFT);
        h.assertTrue(full.contains("item.headinajar.life_support_jar.wide") && full.contains("tooltip.headinajar.clarity.seals")
                && !full.contains(PROMPT), "missing jar detail " + full);
        h.assertTrue(full.equals(hover(jar, context, INDEX)) && full.equals(hover(jar, search, TooltipFlag.NORMAL.asCreative())),
                "recipe or creative index lost details");
        var compact = hover(new ItemStack(ModRegistry.COMPACT_JAR.get()), context, SHIFT);
        h.assertTrue(compact.contains("item.headinajar.life_support_jar.compact") && !compact.contains("tooltip.headinajar.clarity.seals"),
                "wrong jar variant " + compact);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void controlsAndEquipmentWarningsStayVisible(GameTestHelper h) {
        var context = Item.TooltipContext.of(h.getLevel());
        var wheels = hover(new ItemStack(ModRegistry.module(ModuleType.WHEELS)), context, TooltipFlag.NORMAL);
        h.assertTrue(wheels.containsAll(List.of("tooltip.headinajar.clarity.module.wheels", "tooltip.headinajar.clarity.module.fit",
                "module.headinajar.powered", PROMPT)), "missing controls or cost " + wheels);
        var cam = new ItemStack(ModRegistry.COLLAR_CAM.get());
        CollarCamItem.setCrooked(cam, true);
        h.assertTrue(hover(cam, context, TooltipFlag.NORMAL).contains("item.headinajar.collar_cam.crooked"), "damage warning hidden");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void powerHelpKeepsOtherLinesAndSupportsSearch(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var stack = new ItemStack(ModRegistry.GALVANIC_PILE_ITEM.get());
        var context = Item.TooltipContext.of(h.getLevel());
        var name = stack.getHoverName();
        var extra = Component.literal("other mod or custom lore");
        for (TooltipFlag flags : List.of(TooltipFlag.NORMAL, TooltipFlag.NORMAL.asCreative(), SHIFT, INDEX)) {
            List<Component> lines = new ArrayList<>(List.of(name, extra));
            BlockTooltips.tooltip(new ItemTooltipEvent(stack, player, lines, flags, context));
            var keys = keys(lines);
            boolean full = flags == SHIFT || flags == INDEX;
            h.assertTrue(lines.getFirst() == name && lines.getLast() == extra, "foreign lines changed");
            h.assertTrue(keys.contains("tooltip.headinajar.pile.queue") && keys.contains(PROMPT) != full
                    && keys.contains("tooltip.headinajar.pile.fuels") == full, "incorrect pile help " + keys);
        }
        List<Component> search = new ArrayList<>(List.of(name));
        BlockTooltips.tooltip(new ItemTooltipEvent(stack, null, search, TooltipFlag.NORMAL, context));
        h.assertTrue(keys(search).contains("tooltip.headinajar.remote.pile") && !keys(search).contains(PROMPT), "search lost comparator");
        stack.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
        List<Component> hidden = new ArrayList<>(List.of(name));
        BlockTooltips.tooltip(new ItemTooltipEvent(stack, player, hidden, SHIFT, context));
        h.assertTrue(hidden.size() == 1, "ignored hide_additional_tooltip");
        h.succeed();
    }
}
