package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.Handbook;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * DOLORES's pager: memos, each sent once to each player the first time the moment it is about happens (the
 * moments a new employee is most likely to be lost in, or about to lose something). A memo is one chat line with a link
 * to the handbook entry that says more; the reader's client plays one beep for it, and can switch memos off
 * ({@code memos} in the client config). Which memos a player has had is kept in the part of their data that survives
 * death, so a memo is never repeated.
 */
public final class Memos {
    /** Remembered with the handbook flag: a bit per memo (the first 32 memos here, the rest in {@link #SENT_MORE}). */
    public static final String SENT = "headinajar_memos";
    /** 0.8.1: memo 32 onwards, a bit each from bit 0 (an int holds 32 bits, and the first is full). */
    public static final String SENT_MORE = "headinajar_memos2";

    /** The memos, in bit order (never reorder: the bits are saved). */
    public enum Memo {
        NO_HANDS("jar/no_hands"),
        HEAD_LEFT("life_support/saline"),
        CHARGE_LOW("jar/charge"),
        HEAD_DRYING("separation/when_it_goes_wrong"),
        FIRST_HOST("staffing/riding"),
        MECHA_BUILT("mecha/piloting"),
        WELCOME("orientation/welcome"), // Retain the saved bit for older worlds. The handbook now carries the introduction.
        STAFF_NUMBER("staffing/personnel"),
        UNPAID_DAWN("staffing/pay"),
        FIRST_HEAD_PLACED("staffing/desk"),
        DISENGAGED("staffing/pay"),
        FIRST_HEAD_DRAW("research/library"),
        FIRST_STATION_DRAW("research/library"),
        // 0.6.2
        COW_APOLOGY("research/departments"),
        SPLICER_SORTED("research/splicing"),
        DIRECTORY_TEN("research/directory"),
        CENSUS("research/directory"),
        FIRST_SPECIES_PRINT("life_support/body_printer"),
        // 0.6.3
        TREADMILL_POWERED("staffing/treadmill"),
        // 0.7.0
        FIRST_HIRE("staffing/workforce"),
        FIRST_CLOCK("staffing/time_clock"),
        DETAIL_HOME("staffing/whistle"),
        SECONDMENT("staffing/secondment"),
        REVIEW_DUE("staffing/grades"),
        TEAM_LEAD("staffing/grades"),
        PROMOTION("staffing/promotion"),
        GRIEVANCE("staffing/pay"),
        STRIKE("staffing/strikes"),
        // 0.8.0
        NEW_ARRIVAL("research/directory"),
        UNSEATED("staffing/riding"),
        /** Sent each time it is due (staff can go missing again), so its bit is never set. */
        DISCONTINUED("staffing/personnel"),
        // 0.8.1 (from here on the bits are kept in SENT_MORE)
        NOSE_FOR_TROUBLE("staffing/desk"),
        TALENT_SCOUT("staffing/desk"),
        HEAD_GARDENER("staffing/desk"),
        SURVEYING("staffing/workforce"),
        SNIFFER_HOST("staffing/riding"),
        // 0.8.2, the Fossil Record and the Previous Tenants
        FOSSIL("research/fossil_record"),
        BIG_BONED("research/fossil_record"),
        DORIS_FIRST("appendix/history"),
        DORIS_FILE("appendix/history"),
        // 0.8.2, Pictogram Filing and Hatched on Site
        /** The first pictogram glued to a Drop-Off (2.10). */
        PICTOGRAMS("staffing/workforce"),
        /** Staff No. 0000 hatched (2.11). */
        STAFF_ZERO("staffing/personnel"),
        // 0.8.2, Desk Dressing
        EYEBLOSSOM("staffing/desk"),
        // 0.8.3, flight
        /** The first ride in a happy ghast's front seat as a jar (3.1). */
        RIDESHARE("staffing/riding"),
        /** The first time the link takes the clouds (3.18). */
        CLOUD_COVER("separation/the_link"),
        // 0.8.3, Grief to Joy and the Graduate Scheme
        /** A dried ghast crafted only of a Disengaged head's tears (3.4). */
        SAD_TEARS("staffing/desk"),
        /** The first ghastling hydrated from company tears (3.4). */
        HYDRATED("staffing/personnel"),
        /** The first ghastling born on company premises (3.5). */
        GRADUATE_BORN("staffing/personnel"),
        /** A graduate first seen following a worker (3.5). */
        SHADOWING("staffing/personnel"),
        // 0.8.3, Air Freight: the first happy ghast hired
        AIR_FREIGHT("staffing/workforce"),
        // 0.8.4, the Copper Workforce (entries may change; the order may not)
        /** The first copper golem hired (4.1). */
        COPPER_HIRE("staffing/workforce"),
        /** The first dawn paid in Scrip (4.3). */
        SCRIP("staffing/pay"),
        /** The first head placed on a shelf (4.4). */
        ON_LEAVE("staffing/desk"),
        /** Unhired golems first seen moving items on a site (4.5). */
        AUTOMATION("staffing/workforce"),
        /** The first staff golem rust-proofed (4.6). */
        RUST_PROOFING("staffing/pay"),
        /** The first staff golem retired (4.6). */
        RETIRED("staffing/personnel"),
        /** The first Mascot read at dawn (4.7). */
        MASCOT("staffing/time_clock"),
        /** The first Wellness Point marked (4.8). */
        WELLNESS("staffing/workforce"),
        // 0.8.4, Downsizing: the first time a player is admitted to the Downsizing Tank
        DOWNSIZING("life_support/downsizing_tank"),
        /** A choice across departments, with no single handbook destination. */
        NEXT_JOBS(""),
        /** The three old cases are separate from the 77-species census. */
        SEALED_FILES("research/fossil_record"),
        FIRST_STEEL("orientation/shopping_list"),
        LOST_HANDBOOK("orientation/welcome"),
        /** Last available bit. Keep the earlier memo indices stable for old saves. */
        PILE_BASE("");

        public final String entry;

        Memo(String entry) {
            this.entry = entry;
        }

        public String key() {
            return "memo.headinajar." + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /**
     * A memo whose moment can come round again (staff gone missing twice): never marked as had, and queued like any
     * other, so it still keeps to one memo a minute.
     */
    public static boolean canSendNow(ServerPlayer player) {
        return !MemoQueue.mustWait(player);
    }

    public static void sendAgain(ServerPlayer player, Memo memo, Object... args) {
        if (player instanceof net.neoforged.neoforge.common.util.FakePlayer) return;
        if (MemoQueue.mustWait(player)) MemoQueue.hold(player, memo, args);
        else deliver(player, memo, args);
    }

    /** What was sent to whom, for tests (newest last). */
    private static final List<String> HISTORY = new ArrayList<>();

    private Memos() {
    }

    /** Check the same conditions at the first opportunity and again after the pager's one-minute delay. */
    private static boolean relevant(ServerPlayer player, JarState state, Memo memo) {
        return switch (memo) {
            case NO_HANDS -> state.form() == Form.JAR && !state.fitted(ModuleType.MANIPULATOR_ARM);
            case CHARGE_LOW -> state.form().isJarred() && state.charge() * 4 < state.chargeCapacity();
            case HEAD_LEFT, HEAD_DRYING -> state.form() == Form.LINKED && !state.carryingHead()
                    && state.headAt() != JarState.HEAD_UNKNOWN && (memo == Memo.HEAD_LEFT
                    || state.headAt() == JarState.HEAD_PLACED && state.saline() * 4 < state.maxSaline());
            case FIRST_HOST, SNIFFER_HOST -> state.form() == Form.HOSTED && player.getVehicle() != null
                    && Hosts.isHost(player.getVehicle()) && !Hosts.data(player.getVehicle()).shell
                    && (memo == Memo.FIRST_HOST || player.getVehicle().getType() == net.minecraft.world.entity.EntityType.SNIFFER);
            case MECHA_BUILT -> state.form() != Form.PILOT && !earned(player, "boarded");
            default -> true;
        };
    }

    /** Dropped advice stays eligible the next time the problem arises. */
    static boolean resolved(ServerPlayer player, Memo memo) {
        JarState state = player.getData(ModRegistry.JAR_STATE);
        return switch (memo) {
            case LOST_HANDBOOK -> !player.gameMode.getGameModeForPlayer().isSurvival() || state.form() != Form.BODY
                    || !Handbook.newEmployee(player) || !earned(player, "root") || earned(player, "steel") || Handbook.carries(player);
            case FIRST_STEEL, PILE_BASE -> !player.gameMode.getGameModeForPlayer().isSurvival() || state.form() != Form.BODY
                    || earned(player, "chair") || earned(player, "signed") || earned(player, "separated");
            default -> !relevant(player, state, memo);
        };
    }

    /** A lost book is still an ordinary drop. Give directions once, never a duplicate. */
    public static void afterDeath(ServerPlayer player) {
        if (!sent(player, Memo.LOST_HANDBOOK) && !resolved(player, Memo.LOST_HANDBOOK)) {
            send(player, Memo.LOST_HANDBOOK);
        }
    }

    static void check(ServerPlayer player, JarState state, boolean justAssembled) {
        if (relevant(player, state, Memo.NO_HANDS)) {
            send(player, Memo.NO_HANDS, Component.keybind("key.headinajar.jar_menu"),
                    Component.translatable("item.headinajar.manipulator_arm"));
        }
        if (relevant(player, state, Memo.HEAD_LEFT)) {
            send(player, Memo.HEAD_LEFT, Component.translatable("item.headinajar.head_satchel"), Component.keybind("key.headinajar.swap"));
            if (relevant(player, state, Memo.HEAD_DRYING)) {
                send(player, Memo.HEAD_DRYING, Component.translatable("item.headinajar.saline_bottle"),
                        Component.translatable("item.headinajar.head_satchel"));
            }
        }
        if (relevant(player, state, Memo.CHARGE_LOW)) {
            send(player, Memo.CHARGE_LOW, Component.translatable("block.headinajar.charging_dock"),
                    Component.translatable("block.headinajar.life_support_cradle"));
        }
        // the Gantry has just built this player's first mecha (seen as its advancement being earned since the last look)
        if (justAssembled && relevant(player, state, Memo.MECHA_BUILT)) {
            send(player, Memo.MECHA_BUILT, Component.keybind("key.headinajar.swap"), Component.keybind("key.sneak"),
                    Component.keybind("key.headinajar.jar_menu"));
        }
        if (relevant(player, state, Memo.FIRST_HOST)) {
            send(player, Memo.FIRST_HOST, Component.keybind("key.headinajar.ability"), Component.keybind("key.sneak"));
            // 0.8.1: the first ride on a sniffer, an endangered species
            if (relevant(player, state, Memo.SNIFFER_HOST)) send(player, Memo.SNIFFER_HOST);
        }
    }


    private static boolean earned(ServerPlayer player, String id) {
        var holder = player.server.getAdvancements().get(HeadInAJar.id(id));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /** Only the first successful hand feed counts. A chair in place already explains the connection. */
    public static void firstPileFeed(ServerPlayer player) {
        if (!sent(player, Memo.PILE_BASE) && !resolved(player, Memo.PILE_BASE)) send(player, Memo.PILE_BASE);
    }

    /** One optional invitation. Keep the actual projects behind a deliberate hover. */
    static void offerJobs(ServerPlayer player) {
        List<Component> jobs = new ArrayList<>();
        if (Workforce.enabled() && !earned(player, "non_human_resources") && !sent(player, Memo.FIRST_HIRE)) {
            jobs.add(Lines.of("memo.headinajar.job.hire", Component.translatable("item.headinajar.staff_lanyard")));
        }
        if (!earned(player, "apology_to_the_cow") && !earned(player, "out_for_blood") && !earned(player, "spliced")
                && !earned(player, "first_sample") && !earned(player, "gene_read")) {
            jobs.add(Lines.of("memo.headinajar.job.sample", Component.translatable("item.headinajar.syringe"),
                    Component.translatable("block.headinajar.centrifuge")));
        }
        if (!earned(player, "gantry") && !earned(player, "assembled")) {
            jobs.add(Lines.of("memo.headinajar.job.gantry", Component.translatable("block.headinajar.assembly_gantry")));
        }
        if (jobs.isEmpty()) return;
        MutableComponent choices = Component.empty();
        for (int i = 0; i < jobs.size(); i++) {
            if (i > 0) choices.append("\n\n");
            choices.append(jobs.get(i));
        }
        Component openings = Lines.of("memo.headinajar.openings", Component.keybind("key.chat"))
                .withStyle(s -> s.withColor(ChatFormatting.AQUA).withUnderlined(true)
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, choices)));
        send(player, Memo.NEXT_JOBS, openings);
    }

    /** The saved int that holds a memo's bit. */
    public static String field(Memo memo) {
        return memo.ordinal() < 32 ? SENT : SENT_MORE;
    }

    /** A memo's bit in its saved int ({@link #field}). */
    public static int bit(Memo memo) {
        return 1 << (memo.ordinal() % 32);
    }

    /** Whether a player has had a memo. */
    public static boolean sent(Player player, Memo memo) {
        return (player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getInt(field(memo)) & bit(memo)) != 0;
    }

    /**
     * Sends a memo if this player has never had it. Returns whether it was sent or is on its way: a memo due less than a
     * minute after the reader's last one, or while a Separation Chair near them operates, waits ({@link MemoQueue}).
     */
    public static boolean send(ServerPlayer player, Memo memo, Object... args) {
        if (player instanceof net.neoforged.neoforge.common.util.FakePlayer || sent(player, memo)) return false;
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        kept.putInt(field(memo), kept.getInt(field(memo)) | bit(memo));
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        if (MemoQueue.mustWait(player)) MemoQueue.hold(player, memo, args);
        else deliver(player, memo, args);
        return true;
    }

    /** The memo goes out now. */
    static void deliver(ServerPlayer player, Memo memo, Object... args) {
        player.sendSystemMessage(line(memo, args));
        if (HeadInAJar.TRACE) HISTORY.add(player.getUUID() + ":" + memo.name());
        MemoQueue.delivered(player);
    }

    /** Whether a memo has gone out to this player or waits to (tests: delivered, or waiting in the queue). */
    public static int told(Player player, Memo memo) {
        String want = player.getUUID() + ":" + memo.name();
        return (int) HISTORY.stream().filter(want::equals).count() + MemoQueue.waiting(player, memo);
    }

    /** The memo as its reader sees it: who it is from, the text, and the handbook entry that says more. */
    public static MutableComponent line(Memo memo, Object... args) {
        if (memo == Memo.WELCOME || memo == Memo.LOST_HANDBOOK) args = new Object[]{Component.keybind("key.advancements")};
        MutableComponent text = Component.translatable("memo.headinajar.from").withStyle(ChatFormatting.GOLD)
                .append(" ").append(com.coolfreeze23.headinajar.supplier.Lines.of(memo.key(), args).withStyle(ChatFormatting.WHITE));
        if (!memo.entry.isEmpty() && Handbook.patchouli()) {
            String target = HeadInAJar.MOD_ID + ":" + memo.entry;
            text.append(" ").append(Component.translatable("memo.headinajar.link").withStyle(s -> s.withColor(ChatFormatting.AQUA)
                    .withUnderlined(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/" + MemoClient.COMMAND + " " + target))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("memo.headinajar.link.hover")))));
        }
        return text;
    }

    public static List<String> history() {
        return HISTORY;
    }
}
