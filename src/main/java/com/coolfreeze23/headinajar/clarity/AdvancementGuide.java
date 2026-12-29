package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.lang.ref.WeakReference;

/** One vanilla tab. Keep the chair route in the first four rows, with room for independent careers below. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class AdvancementGuide {
    public static final float COLUMN_WIDTH = 1.18f;
    private static WeakReference<AdvancementTree> arranged = new WeakReference<>(null);

    private AdvancementGuide() {}

    static boolean earned(ServerPlayer player, String id) {
        var holder = player.server.getAdvancements().get(HeadInAJar.id(id));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    @SubscribeEvent
    public static void sync(OnDatapackSyncEvent event) {
        var manager = event.getPlayerList().getServer().getAdvancements();
        // A reload constructs a fresh tree. Never keep a previous world's advancements alive.
        if (arranged.get() == manager.tree()) return;
        arranged = new WeakReference<>(manager.tree());

        arrange(manager.tree());
    }

    // The server lays out the whole tree. On the client only visible advancements are present.
    // Skip unused rows so trying a single career never centres the screen on empty space.
    public static void arrange(AdvancementTree tree) {
        var root = tree.get(HeadInAJar.id("root"));
        if (root == null || root.parent() != null) return;
        int y = 0;
        for (String row : ROWS) {
            int x = -1;
            boolean used = false;
            for (String name : row.split(" ")) {
                ++x;
                if (name.equals("-")) continue;
                var entry = tree.get(HeadInAJar.id(name));
                if (entry == null || entry.root() != root) continue;
                var display = entry.advancement().display().orElse(null);
                if (display == null) continue;
                display.setLocation(COLUMN_WIDTH * x, y);
                used = true;
            }
            if (used) ++y;
        }
    }

    // Return the horizontal position of the best visible milestone. The screen handles centring.
    // Prefer the first module once it appears, otherwise focus on the chair.
    public static Integer focus(AdvancementTree tree) {
        var node = tree.get(HeadInAJar.id("first_module"));
        if (node == null) node = tree.get(HeadInAJar.id("chair"));
        // A visitor may try a friend's workstation before making any steel.
        if (node == null) node = tree.get(HeadInAJar.id("departments"));
        if (node == null) return null;
        return node.advancement().display().map(d -> (int) (d.getX() * 28)).orElse(null);
    }

    private static final String[] ROWS = {
            "- - stockroom branch forwarding_address prior_art company_history first_module armed charged shell",
            "root steel powered chair signed separated jar_life head_carried travel_expenses periscope",
            "- - saline packing_list contingency - botched reattached link_lost headless_horseman head_in_the_clouds commuter cargo_class",
            "- - departments - - - - hosted synced nose_to_the_grindstone headless_aviator",
            "- - - - paid_training - - - - secondment team_spirit",
            "- - - - - - - - - headless_chicken redundancy",
            "- - - - - - - - - entirely_head truffle_season",
            "- - - - - - - - - mula",
            "- - - - - - - - - relieved_of_your_post",
            "- - - - - - - - - nose_job",
            "- - - - corporate_wellness cardio_department away_day",
            "- - - personnel non_human_resources clocking_in in_writing field_work",
            "- - - - - automation_is_coming constructive_feedback middle_management promoted",
            "- - - - - airmail industrial_action collective_bargaining closed_shop",
            "- - - - - graduate_scheme benefits_package act_of_god",
            "- - - - - - culture_fit hieroglyphics",
            "- - - - - - efficiency_savings scouted",
            "- - - - - - long_service emeritus",
            "- - - - - - - restructuring",
            "- - - - - - - pizza_party",
            "- - - - - - - crossing_the_line",
            "- - - - - - - funny_money",
            "- - - - carbon_dated",
            "- - - laboratory first_sample gene_read spliced legendary",
            "- - - - - out_for_blood complete_census off_the_books",
            "- - - staff_number - before_records_began blood_bank",
            "- - - - - turning_that_frown apology_to_the_cow",
            "- - - - - - new_starters",
            "- - - - - - - made_to_order",
            "- - - - - - - synergy",
            "- - - - - - - mutated",
            "- - - - - - - chimera",
            "- - - - - boarded entourage",
            "- - - gantry assembled frequent_flyer flight_deck",
            "- - - - - heavy_head chairman",
            "- - - - - parachute",
            "- - - - headhunter board_meeting brain_trust",
            "- - - head_office staffed pay_grade family_values",
            "- - - - lunch_is_served neighbourhood_watch nose_for_trouble",
            "- - - - socket_pulse - green_fingers",
            "- - - - - - let_them_eat_cake",
            "- - - - - - self_funding",
            "- - - - - - truck_system",
            "- - - - - - extended_leave",
            "- - - - - - paper_trail",
            "- - - - - - petty_cash",
    };
}
