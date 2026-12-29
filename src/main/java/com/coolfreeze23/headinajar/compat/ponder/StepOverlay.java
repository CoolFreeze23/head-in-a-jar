package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.item.QuantumItems;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Step;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Chapter;
import net.createmod.ponder.api.element.PonderOverlayElement;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Items travel to and from machine slots in screen space. They cannot land in a player's inventory. */
final class StepOverlay extends PonderElementBase implements PonderOverlayElement {
    private final Step step;
    private final ItemStack icon;
    private final ItemStack[] grid;
    private final GantryInset gantry;
    private final Vec3 target;
    private final int duration;
    private int age;

    StepOverlay(String item, Chapter chapter, int stepIndex, Vec3 target, int duration) {
        var step = chapter.steps().get(stepIndex);
        this.gantry = step.focus().equals("assembly_gantry") ? new GantryInset(item, chapter, stepIndex) : null;
        this.step = step;
        this.icon = OrientationPonder.icon(step.icon());
        this.target = target;
        this.duration = duration;
        this.grid = step.focus().equals("minecraft:crafting_table") ? recipe(item, step.icon()) : null;
    }

    /** Ask the active world for its recipe, including data-pack replacements and actual ingredient alternatives. */
    private ItemStack[] recipe(String item, String focus) {
        if (item.equals("entangled_shard")) return pairingGrid(focus);
        // A compact jar can be both an input and an output of the same lesson.
        // Only the last, reverse craft uses the unpacking recipe.
        if (step.cue().equals("take") && !item.equals(focus)) {
            String unpack = switch (item) {
                case "compact_life_support_jar" -> "life_support_jar_from_compact";
                case "reduced_jar" -> "life_support_jar_from_reduced";
                case "surgical_steel_block" -> "surgical_steel_ingot_from_block";
                default -> null;
            };
            if (unpack != null) return recipeGrid(unpack, focus, OrientationPonder.icon(item), icon);
        }
        // A chapter may demonstrate using this part to make the next one. Only switch to that
        // grid when it really consumes this part. An ingredient highlight stays on the original grid.
        if (!focus.equals(item) && !focus.contains(":")) {
            var next = recipeGrid(focus, focus, OrientationPonder.icon(item), icon);
            if (next != null) return next;
        }
        return recipeGrid(item, item, ItemStack.EMPTY, icon);
    }

    /** The custom recipe requires a linked shard. A plain registry stack never matches. */
    private ItemStack[] pairingGrid(String focus) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        var holder = level.getRecipeManager().byKey(HeadInAJar.id("entangle")).orElse(null);
        if (holder == null || !(holder.value() instanceof CraftingRecipe recipe)) return null;
        var device = OrientationPonder.icon(focus.equals("collar_cam") ? focus : "relay_goggles");
        var shard = OrientationPonder.icon("entangled_shard");
        QuantumItems.entangle(shard, new UUID(0, 27));
        var input = CraftingInput.of(2, 1, List.of(shard, device));
        if (!recipe.matches(input, level)) return null;
        return new ItemStack[]{shard, device, ItemStack.EMPTY, ItemStack.EMPTY,
                recipe.assemble(input, level.registryAccess())};
    }

    /** The last cell is the result, after either four hand slots or nine bench slots. */
    static int gridSide(ItemStack[] grid) {
        return grid.length == 5 ? 2 : 3;
    }

    static ItemStack[] recipeGrid(String recipeId, String item, ItemStack required, ItemStack icon) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        var holder = level.getRecipeManager().byKey(HeadInAJar.id(recipeId)).orElse(null);
        if (holder == null || !(holder.value() instanceof CraftingRecipe recipe)
                || !(recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe)) return null;
        var result = recipe.getResultItem(level.registryAccess());
        if (!result.is(OrientationPonder.icon(item).getItem())) return null;
        var ingredients = recipe.getIngredients();
        if (!required.isEmpty() && ingredients.stream().noneMatch(i -> i.test(required))) return null;
        int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        if (width < 1 || width > 3 || ingredients.size() > width * 3) return null;
        // A shapeless recipe that fits in hand should look the same as the inventory grid.
        boolean hand = recipe instanceof ShapelessRecipe && ingredients.size() <= 4;
        if (hand) width = 2;
        int side = hand ? 2 : 3;
        var stacks = new ItemStack[side * side + 1];
        Arrays.fill(stacks, ItemStack.EMPTY);
        for (int i = 0; i < ingredients.size(); i++) {
            var ingredient = ingredients.get(i);
            if (ingredient.isEmpty()) continue;
            var choices = ingredient.getItems();
            if (choices.length == 0) return null;
            stacks[i / width * side + i % width] = !icon.isEmpty() && ingredient.test(icon) ? icon
                    : !required.isEmpty() && ingredient.test(required) ? required : choices[0];
        }
        stacks[stacks.length - 1] = result;
        return stacks;
    }

    @Override
    public void tick(PonderScene scene) {
        if (++age >= duration) setVisible(false);
    }

    @Override
    public void render(PonderScene scene, PonderUI screen, GuiGraphics g, float pt) {
        // The interactive recipe replaces the demonstration inset and moving icons.
        if (RecipePeek.openOn(screen)) return;
        var anchor = scene.getTransform().sceneToScreen(target, pt);
        float time = age + pt;
        float t = Mth.clamp((time - 7) / 25, 0, 1);
        float slide = t * t * (3 - 2 * t);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(0, 0, 420);
        if (gantry != null) gantry.render(screen, g, time);
        if (grid != null && screen.height >= 225) {
            int side = gridSide(grid);
            int size = side * 18;
            int y = Math.max(113, screen.height / 2 - 25);
            // Include the result slot when fitting above Ponder's bottom controls.
            float scale = Math.min(screen.width < 450 ? .82f : 1f, (screen.height - 60f - y) / (size + 25));
            int x = Math.round(screen.width * .19f - size * scale / 2);
            pose.pushPose();
            pose.translate(x, y, 0);
            pose.scale(scale, scale, 1);
            g.fill(-4, -4, size + 4, size + 4, 0xe50e1421);
            for (int n = 0; n < grid.length - 1; n++)
                slot(g, n % side * 18, n / side * 18, grid[n], time - n * 1.2f, false);
            g.fill(size / 2 - 3, size + 1, size / 2 + 3, size + 7, 0xffeee2b2);
            slot(g, size / 2 - 9, size + 7, grid[grid.length - 1], time - 15, true);
            pose.popPose();
        }
        boolean input = step.cue().equals("feed") || step.cue().equals("equip");
        boolean output = step.cue().equals("take");
        float motion = input ? 1 - slide : output ? slide : 1;
        // Right-click callouts already carry the held stack.
        if (!step.cue().equals("use") && !step.cue().equals("sneak")) {
            int offset = step.focus().equals("@mech") ? 54 : 30;
            int x = Math.round(anchor.x - 9 - offset * motion);
            int y = Math.round(anchor.y - 11 - 21 * motion - 12 * Mth.sin(motion * Mth.PI));
            if (step.cue().equals("move")) {
                // Keep icons clear of the entire path even while the camera turns.
                x = Math.max(16, screen.width / 5 - 9);
                y = screen.height / 3 - 9;
            }
            // Leave the title and chapter count clear, including the item's seven-pixel entrance.
            y = Math.max(81, y);
            if (!input || time < 33) slot(g, x, y, icon, time, output);
        }
        pose.popPose();
    }

    private void slot(GuiGraphics g, int x, int y, ItemStack stack, float time, boolean result) {
        boolean active = !stack.isEmpty() && stack.is(icon.getItem());
        int edge = result ? 0xff92bd60 : active ? 0xff8bdfec : 0xff596475;
        g.fill(x, y, x + 18, y + 18, edge);
        g.fill(x + 1, y + 1, x + 17, y + 17, active ? 0xff243e4f : 0xff181e26);
        if (stack.isEmpty() || time < 0) return;
        int top = y + 1 - Math.round(7 * Mth.clamp(1 - time / 7, 0, 1));
        g.renderItem(stack, x + 1, top);
        if (stack.getCount() > 1) g.renderItemDecorations(Minecraft.getInstance().font, stack, x + 1, top);
    }
}
