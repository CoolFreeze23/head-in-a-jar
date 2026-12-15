package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.item.Handbook;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/** Vanilla recipe book discovery, including a way through the first operation with doLimitedCrafting. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class RecipeDiscovery {
    private RecipeDiscovery() {
    }

    private static final ResourceLocation GANTRY_ACCESS = HeadInAJar.id("workshop/gantry");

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

    // Placing a Gantry and opening an existing one are equivalent, including for late joiners
    // with limited crafting. The block's own access and range check must pass first.
    @SubscribeEvent
    public static void opened(PlayerContainerEvent.Open event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.isSpectator()
                && event.getContainer() instanceof AssemblyGantryMenu menu && menu.stillValid(player)
                && player.level().getBlockEntity(menu.pos()) instanceof AssemblyGantryBlockEntity) {
            Advance.grant(player, "gantry_access");
        }
    }

    /** Login and /reload both precede vanilla's initial book packet. Backfill quietly, including old saves. */
    @SubscribeEvent
    public static void sync(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(player -> {
            // A returning jar owner may have completed Head Start before the controls tab existed.
            if (earned(player, "separated") && !earned(player, "jar_life")) {
                var tab = player.server.getAdvancements().get(HeadInAJar.id("jar_life"));
                if (tab != null) player.getAdvancements().award(tab, "done");
            }
            discover(player, true);
        });
    }

    // In NeoForge 21.1 PlayerAdvancements.award fires AdvancementEarnEvent only inside display().ifPresent.
    // The invisible workshop marker still gets a progress event, with progress updated before this callback.
    @SubscribeEvent
    public static void gantryAccess(AdvancementEvent.AdvancementProgressEvent event) {
        if (GANTRY_ACCESS.equals(event.getAdvancement().id())
                && event.getProgressType() == AdvancementEvent.AdvancementProgressEvent.ProgressType.GRANT
                && event.getAdvancementProgress().isDone() && event.getEntity() instanceof ServerPlayer player) {
            discover(player, false);
        }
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
                if ((Handbook.newEmployee(player) || Memos.sent(player, Memos.Memo.WELCOME))
                        && !Memos.resolved(player, Memos.Memo.FIRST_STEEL)) {
                    Memos.send(player, Memos.Memo.FIRST_STEEL);
                }
            }
            case "powered" -> Memos.firstPileFeed(player);
            case "separated", "gantry", "assembled" -> discover(player, false);
        }
    }

    /**
     * Inventory discoveries are vanilla advancement rewards. Leave their recipes to vanilla until earned.
     * At sync also repair a reset book from the same rewards, without duplicating the lists or polling inventories.
     * Shared machines can bypass the item pickup, so keep recovery and replacement parts available to their users.
     */
    private static void workshops(ServerPlayer player, boolean separated, boolean assembled,
                                  Set<ResourceLocation> pending, Set<ResourceLocation> learned) {
        for (var holder : player.server.getAdvancements().getAllAdvancements()) {
            var id = holder.id();
            if (!id.getNamespace().equals(HeadInAJar.MOD_ID) || !id.getPath().startsWith("workshop/")) continue;
            boolean fallback = switch (id.getPath()) {
                case "workshop/care", "workshop/recovery" -> separated;
                case "workshop/core", "workshop/outfitting" -> assembled;
                default -> false;
            };
            var rewards = holder.value().rewards().recipes();
            if (fallback || player.getAdvancements().getOrStartProgress(holder).isDone()) learned.addAll(rewards);
            else pending.addAll(rewards);
        }
    }

    private static void discover(ServerPlayer player, boolean initialSync) {
        boolean separated = earned(player, "separated") || FormActions.state(player).form() != Form.BODY;
        boolean assembled = earned(player, "assembled");
        boolean gantry = assembled || earned(player, "gantry") || earned(player, "workshop/gantry");
        boolean steel = separated || gantry || earned(player, "steel");
        var pending = new HashSet<ResourceLocation>();
        var learned = new HashSet<ResourceLocation>();
        workshops(player, separated, assembled, pending, learned);
        var book = player.getRecipeBook();
        var missing = new ArrayList<RecipeHolder<?>>();
        for (var recipe : player.server.getRecipeManager().getRecipes()) {
            var id = recipe.id();
            if (!HeadInAJar.MOD_ID.equals(id.getNamespace()) || book.contains(recipe) || recipe.value().isSpecial()) continue;
            if (learned.contains(id) || (!pending.contains(id) && available(id.getPath(), steel, separated, gantry))) {
                missing.add(recipe);
            }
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
