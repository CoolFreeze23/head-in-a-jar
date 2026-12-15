package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Tooltips;
import com.coolfreeze23.headinajar.client.BlockTooltips;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class Form27BGameTests {
    private static final Set<String> CHAIR = Set.of("separation_chair", "excision_head", "booth_console",
            "servo", "surgical_steel_block", "neuro_copper_wire", "lens");

    // Use the same recipe results as SessionSearchTrees, without loading a client or installing JEI.
    @GameTest(template = "platform")
    public static void oneSearchFindsOnlyTheChairAndItsComponents(GameTestHelper h) {
        var level = h.getLevel();
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var vanilla = new HashSet<String>();
        var creative = new HashSet<String>();
        for (var recipe : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!recipe.id().getNamespace().equals(HeadInAJar.MOD_ID) || recipe.value().isSpecial()) continue;
            var stack = recipe.value().getResultItem(level.registryAccess());
            if (stack.isEmpty()) continue;
            var name = stack.getHoverName();
            var lore = Component.literal("another mod's lore");
            for (boolean withPlayer : List.of(false, true)) {
                var lines = new ArrayList<Component>(List.of(name, lore));
                var event = new ItemTooltipEvent(stack, withPlayer ? player : null, lines,
                        withPlayer ? TooltipFlag.NORMAL.asCreative() : TooltipFlag.NORMAL,
                        withPlayer ? Item.TooltipContext.of(level) : Item.TooltipContext.of(level.registryAccess()));
                Tooltips.tooltip(event);
                BlockTooltips.tooltip(event);
                h.assertTrue(lines.getFirst() == name && lines.getLast() == lore, "lost other lines on " + recipe.id());
                if (lines.stream().anyMatch(line -> line.getString().toLowerCase(Locale.ROOT).contains("27-b"))) {
                    (withPlayer ? creative : vanilla).add(recipe.id().getPath());
                }
            }
        }
        h.assertTrue(vanilla.equals(CHAIR), "Recipe book tooltip matches " + vanilla);
        h.assertTrue(creative.equals(CHAIR), "JEI-style tooltip matches " + creative);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void twoServosForTheChairAndAThirdForTheCamera(GameTestHelper h) {
        var level = h.getLevel();
        var servo = new ItemStack(ModRegistry.SERVO.get());
        for (String part : List.of("separation_chair", "excision_head", "collar_cam")) {
            var recipe = level.getRecipeManager().byKey(HeadInAJar.id(part)).orElseThrow().value();
            h.assertTrue(recipe.getIngredients().stream().filter(slot -> slot.test(servo)).count() == 1,
                    "Check the Servo count for " + part);
        }
        var lines = new ArrayList<Component>();
        servo.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
        Tooltips.tooltip(new ItemTooltipEvent(servo, null, lines, TooltipFlag.NORMAL, Item.TooltipContext.of(level)));
        h.assertTrue(lines.isEmpty(), "Servo help leaked into a hidden tooltip");
        h.succeed();
    }
}
