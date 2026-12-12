package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

import java.util.ArrayList;
import java.util.Set;

/** Vanilla recipe book discovery, including a way through the first operation with doLimitedCrafting. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class RecipeDiscovery {
    private RecipeDiscovery() {
    }

    // No steel, chair, or previous advancement required to get started. Only one handbook recipe will be loaded.
    private static final Set<String> START = Set.of(
            "surgical_steel_blend", "surgical_steel_ingot_from_smelting", "surgical_steel_ingot_from_blasting",
            "handbook_copy", "handbook_copy_written", "neuro_copper_wire", "lens", "relay_goggles",
            "galvanic_pile", "saline_bottle", "head_satchel", "glass_patch", "suture_kit");

    private static final Set<String> JAR_EQUIPMENT = Set.of(
            "armor_plating", "drill_bit", "hat_mount", "heat_shield", "hop_springs", "lacrimal_laser",
            "magnet", "night_lens", "propeller", "self_righting_gyro", "shock_lid",
            "speaker_grille", "spider_legs", "suction_cups", "water_jet", "wheels",
            "body_recall_beacon", "cortex_coprocessor", "hub_antenna", "life_sign_monitor");

    private static boolean earned(ServerPlayer player, String name) {
        var holder = player.server.getAdvancements().get(HeadInAJar.id(name));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    // The gantry and its plating are workshop recipes. Building one must never require already having placed it.
    private static boolean available(String id, boolean steel, boolean separated, boolean gantry) {
        if (START.contains(id)) return true;
        // The handbook recommends packing the arm while the player still has hands.
        if (id.equals("mecha_plating") || id.equals("manipulator_arm")) return steel;
        // Utility shells are the jar's first vehicles. They do not use a Gantry or mecha parts.
        if (id.endsWith("_chassis")) return separated || gantry;
        if (id.startsWith("mecha_") || id.endsWith("_frame")) return gantry;
        if (JAR_EQUIPMENT.contains(id) || (id.startsWith("collar_") && !id.equals("collar_cam"))) return separated;
        return steel;
    }

    /** Login and /reload both precede vanilla's initial book packet. Backfill quietly, including old saves. */
    @SubscribeEvent
    public static void sync(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(player -> discover(player, true));
    }

    @SubscribeEvent
    public static void earned(AdvancementEvent.AdvancementEarnEvent event) {
        var id = event.getAdvancement().id();
        if (!HeadInAJar.MOD_ID.equals(id.getNamespace()) || !(event.getEntity() instanceof ServerPlayer player)) return;
        switch (id.getPath()) {
            case "steel" -> {
                discover(player, false);
                // The inventory book only lists 2x2 recipes. Send the table hint on first acquisition,
                // never on login, recipe backfill, or when the player has already found the chair.
                if (Memos.sent(player, Memos.Memo.WELCOME) && !Memos.resolved(player, Memos.Memo.FIRST_STEEL)) {
                    Memos.send(player, Memos.Memo.FIRST_STEEL);
                }
            }
            case "separated", "gantry", "assembled" -> discover(player, false);
        }
    }

    private static void discover(ServerPlayer player, boolean initialSync) {
        boolean separated = earned(player, "separated") || FormActions.state(player).form() != Form.BODY;
        boolean gantry = earned(player, "gantry") || earned(player, "assembled");
        boolean steel = separated || gantry || earned(player, "steel");
        var book = player.getRecipeBook();
        var missing = new ArrayList<RecipeHolder<?>>();
        for (var recipe : player.server.getRecipeManager().getRecipes()) {
            var id = recipe.id();
            if (!HeadInAJar.MOD_ID.equals(id.getNamespace()) || book.contains(recipe) || recipe.value().isSpecial()) continue;
            if (available(id.getPath(), steel, separated, gantry)) missing.add(recipe);
        }

        if (initialSync) {
            // Vanilla will send the complete book immediately after this event. Avoid an ADD notification for
            // every historical discovery, while still notifying vanilla's recipe_unlocked criteria.
            for (var recipe : missing) {
                book.add(recipe);
                CriteriaTriggers.RECIPE_UNLOCKED.trigger(player, recipe);
            }
        } else if (!missing.isEmpty()) {
            // One vanilla ADD batch (and one grouped recipe toast) for this milestone.
            player.awardRecipes(missing);
        }
    }
}
