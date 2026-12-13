package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.server.ServerAdvancementManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.lang.ref.WeakReference;

/**
 * Use the native advancement screen. Vanilla lays out even the invisible descendants and
 * centres the view on the visible bounds. Late challenges used to push the first module and
 * the return trip off screen before anyone could see them. Four rows fit at every GUI scale.
 * Keep the first two generations in those rows. Optional challenges can scroll as usual.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class AdvancementGuide {
    public static final float COLUMN_WIDTH = 1.18f;
    private static WeakReference<AdvancementTree> arranged = new WeakReference<>(null);

    private AdvancementGuide() {}

    @SubscribeEvent
    public static void sync(OnDatapackSyncEvent event) {
        var manager = event.getPlayerList().getServer().getAdvancements();
        // A reload constructs a fresh tree. Never keep a previous world's advancements alive.
        if (arranged.get() == manager.tree()) return;
        arranged = new WeakReference<>(manager.tree());

        tab(manager, "root",
                "steel powered chair signed separated botched",
                "stockroom departments",
                "saline packing_list contingency",
                "branch forwarding_address prior_art company_history");
        tab(manager, "jar_life",
                "first_module armed charged shell",
                "head_carried travel_expenses periscope head_in_the_clouds commuter cargo_class",
                "reattached link_lost headless_horseman headless_aviator",
                "hosted synced nose_to_the_grindstone nose_job",
                "- - secondment team_spirit",
                "- - headless_chicken redundancy",
                "- - entirely_head truffle_season",
                "- - mula",
                "- - relieved_of_your_post");
        tab(manager, "laboratory",
                "carbon_dated",
                "first_sample gene_read spliced legendary",
                "- out_for_blood complete_census off_the_books",
                "staff_number before_records_began blood_bank",
                "- turning_that_frown apology_to_the_cow",
                "- - new_starters",
                "- - - made_to_order",
                "- - - synergy",
                "- - - mutated",
                "- - - chimera");
        tab(manager, "personnel",
                "corporate_wellness cardio_department away_day",
                "non_human_resources clocking_in in_writing field_work",
                "- automation_is_coming constructive_feedback middle_management promoted",
                "- airmail industrial_action collective_bargaining closed_shop",
                "- graduate_scheme benefits_package act_of_god",
                "- - culture_fit hieroglyphics",
                "- - efficiency_savings scouted",
                "- - long_service emeritus",
                "- - - restructuring",
                "- - - pizza_party",
                "- - - crossing_the_line",
                "- - - funny_money");
        tab(manager, "head_office",
                "headhunter board_meeting brain_trust",
                "staffed pay_grade family_values",
                "lunch_is_served neighbourhood_watch nose_for_trouble",
                "socket_pulse - green_fingers",
                "- - let_them_eat_cake",
                "- - self_funding",
                "- - truck_system",
                "- - extended_leave",
                "- - paper_trail",
                "- - petty_cash");
        tab(manager, "gantry",
                "- boarded entourage",
                "assembled frequent_flyer flight_deck",
                "- heavy_head chairman",
                "- parachute");
    }

    // Rows start one column beyond the tab icon. Missing optional entries simply leave a space.
    private static void tab(ServerAdvancementManager manager, String root, String... rows) {
        var node = manager.tree().get(HeadInAJar.id(root));
        if (node == null || node.parent() != null) return;
        node.advancement().display().ifPresent(display -> display.setLocation(0, 1.5f));
        for (int y = 0; y < rows.length; y++) {
            int x = 0;
            for (String name : rows[y].split(" ")) {
                ++x;
                if (name.equals("-")) continue;
                var entry = manager.tree().get(HeadInAJar.id(name));
                if (entry == null || entry.root() != node) continue;
                var display = entry.advancement().display().orElse(null);
                if (display != null) display.setLocation(COLUMN_WIDTH * x, y);
            }
        }
    }
}
