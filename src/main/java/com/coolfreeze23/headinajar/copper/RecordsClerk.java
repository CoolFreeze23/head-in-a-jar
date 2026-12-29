package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.4, 4.2 the Records Clerk: the copper golem's head on a plinth (sawn as any head is, with an empty jar in the off
 * hand; it is bloodless, so the Oil Tap samples it, as the golem's oil row says).
 * <ul>
 * <li><b>Filing.</b> Fed, every {@value #FILE_PASSES} passes (30 seconds; Engaged a fifth faster, Disengaged at half
 * speed, as every rate job) it moves one stack of at most {@value #CARRY} (the golem's own carry) from a copper chest
 * touching its plinth into another touching container that already holds that item, else an empty one: 26.2's own
 * rule for the golem ({@code TransportItemsBetweenContainers}), copied, never called. Copper chests are only ever where
 * it takes from (the golem's in-trays), so two of them never pass a stack back and forth. It turns its head to the
 * chest it takes from and then to the one it puts in ({@link JarredHeadBlockEntity#setHeard}), and sends
 * {@link Fx#CLERK_POST} for the item's flight.</li>
 * <li><b>The count.</b> Rung with a stack in hand, fed, it counts that item in the touching containers: "Logged: 212
 * Cobblestone."</li>
 * <li><b>It weathers in the jar.</b> Its stage and timer are the golem's own save keys in the head's record
 * ({@code weather_state}, {@code next_weather_age}: -2 waxed, -1 not yet set, else the game time of the next stage), so
 * a head keeps the stage of the golem it was cut from, and a stage passes every 504,000 to 552,000 ticks of game time
 * (21 to 23 days) while it is on a plinth, catching up a stage a pass after a long time away, as the golem does.
 * Honeycomb waxes it; an axe takes the wax off, or scrapes a stage. Fully oxidised it stops ("Retired in place."), and
 * makes only {@value #RETIRED_ARRAY} FE/t at a Cerebral Array. The stage reaches clients as the jar's look
 * ({@code weather_state} in its sync tag's {@code Look}, a key an older game ignores).</li>
 * </ul>
 */
public final class RecordsClerk {
    /** Its desk job's name in the staff table. */
    public static final String DESK = "copper_golem";
    public static final String TYPE = "minecraft:copper_golem";
    /** The save keys of 26.2's golem (and the supplier's), kept on the head's record. */
    public static final String STATE = "weather_state", NEXT = Copper.NEXT_WEATHER_AGE;
    public static final List<String> STAGES = List.of("unaffected", "exposed", "weathered", "oxidized");
    public static final int OXIDIZED = 3;
    /** A stage every this many ticks of game time, at random between the two (26.2's numbers). */
    public static final int STAGE_FROM = 504_000, STAGE_TO = 552_000;
    /** Filing every this many passes (of {@link DeskJobs#PASS} ticks: 30 seconds), and at most this many items a move. */
    public static final int FILE_PASSES = 15, CARRY = 16;
    /** A fully oxidised clerk at the Cerebral Array (FE/t). */
    public static final int RETIRED_ARRAY = 10;
    /** The head's turn: to the destination this many ticks after the source, then back to its front. */
    static final int TURN_TO_DEST = 12, TURN_BACK = 40;

    /** Tests: what it filed, newest last ("x y z|item|count"). At most 64. */
    public static final List<String> FILED = new CopyOnWriteArrayList<>();

    /** Per head, not saved: filing progress (in passes), and its head's turn (dest, when to turn there, when to turn back). */
    private static final Map<JarredHeadBlockEntity, float[]> PROGRESS = new WeakHashMap<>();
    private static final Map<JarredHeadBlockEntity, Turn> TURNS = new WeakHashMap<>();

    private record Turn(long destination, long faceAt, long returnAt) {
    }

    private RecordsClerk() {
    }

    /** A Records Clerk: the copper golem's head (vanilla's, never Friends & Foes'). */
    public static boolean is(JarredHeadBlockEntity head) {
        return TYPE.equals(head.typeId());
    }

    /** A Records Clerk's type, by id (either side). */
    public static boolean is(EntityType<?> type) {
        return type != null && TYPE.equals(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
    }

    // --- the stage ---------------------------------------------------------------------------------------------------

    /** The stage in a golem's record (0 unaffected to 3 oxidized). */
    public static int stage(CompoundTag record) {
        int i = STAGES.indexOf(record.getString(STATE).toLowerCase(Locale.ROOT));
        return Math.max(0, i);
    }

    /** The stage of a jarred head item (0 for anything but a clerk). */
    public static int stage(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return 0;
        CompoundTag tag = data.getUnsafe();
        return TYPE.equals(tag.getString("Type")) ? stage(tag.getCompound("Entity")) : 0;
    }

    public static boolean waxed(CompoundTag record) {
        return record.contains(NEXT) && record.getLong(NEXT) == Copper.WAXED;
    }

    static long next(CompoundTag record) {
        return record.contains(NEXT) ? record.getLong(NEXT) : -1L;
    }

    static void setStage(CompoundTag record, int stage) {
        record.putString(STATE, STAGES.get(Math.max(0, Math.min(OXIDIZED, stage))));
    }

    /** Whether it has stopped: fully oxidised, retired in place. */
    public static boolean retired(JarredHeadBlockEntity head) {
        return is(head) && stage(head.record()) >= OXIDIZED;
    }

    // --- the tick ----------------------------------------------------------------------------------------------------

    /** Every server tick of a placed head (fed or not): its turn, and once a pass its weathering. */
    public static void tick(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head, long now) {
        if (!is(head)) return;
        Turn turn = TURNS.get(head);
        if (turn != null) {
            if (turn.faceAt() > 0 && now >= turn.faceAt()) {
                TURNS.put(head, new Turn(turn.destination(), 0, turn.returnAt()));
                head.setHeard(BlockPos.of(turn.destination()));
            } else if (now >= turn.returnAt()) {
                TURNS.remove(head);
                head.setHeard(null);
            }
        }
        if ((now + Math.floorMod(pos.hashCode(), DeskJobs.PASS)) % DeskJobs.PASS == 0) weather(level, head, now);
    }

    /** 26.2's {@code CopperGolem.updateWeathering}, on the head: at most one stage a pass. Returns whether it moved. */
    public static boolean weather(ServerLevel level, JarredHeadBlockEntity head, long now) {
        CompoundTag record = head.record();
        long next = next(record);
        if (next == Copper.WAXED) return false;
        int stage = stage(record);
        if (next == -1L) {
            if (stage >= OXIDIZED) return false;
            record.putLong(NEXT, now + level.random.nextIntBetweenInclusive(STAGE_FROM, STAGE_TO));
            head.setChanged();
            return false;
        }
        if (stage >= OXIDIZED || now < next) return false;
        int to = stage + 1;
        setStage(record, to);
        record.putLong(NEXT, to >= OXIDIZED ? 0L : next + level.random.nextIntBetweenInclusive(STAGE_FROM, STAGE_TO));
        head.recordChanged();
        if (to >= OXIDIZED) retire(level, head);
        return true;
    }

    /** Fully oxidised: it stops, and says so; its file notes the day. */
    static void retire(ServerLevel level, JarredHeadBlockEntity head) {
        StaffFile f = head.staff();
        if (f != null) {
            f.note("clerk_retired", Staff.day(level), "");
            head.setStaff(f);
        }
        PROGRESS.remove(head);
        level.playSound(null, head.getBlockPos(), SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 0.8f, 0.6f);
        DeskJobs.deskLine(head, null, "copper_golem.retired");
    }

    // --- filing ------------------------------------------------------------------------------------------------------

    /** One pass of a fed clerk's desk (from {@link DeskJobs}'s pass). */
    public static void pass(ServerLevel level, JarredHeadBlockEntity head) {
        if (retired(head)) return;
        float[] p = PROGRESS.computeIfAbsent(head, h -> new float[1]);
        p[0] += DeskJobs.rate(head);
        if (p[0] < FILE_PASSES) return;
        p[0] -= FILE_PASSES;
        file(level, head);
    }

    /** A touching container: its side and its handler. */
    record Side(BlockPos pos, IItemHandler items, boolean copper) {
    }

    static List<Side> sides(ServerLevel level, BlockPos pos) {
        List<Side> out = new ArrayList<>();
        for (Direction d : Direction.values()) {
            BlockPos at = pos.relative(d);
            IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, at, d.getOpposite());
            if (items != null) out.add(new Side(at, items, Copper.isCopperChest(level.getBlockState(at))));
        }
        return out;
    }

    /**
     * Files one stack now, if there is one to file and somewhere to put it. Returns the count moved (0 for none). The
     * source is the first copper chest touching the plinth with anything in it, the stack its first; the destination
     * the first other touching container (never a copper chest) already holding that item with room for some of it,
     * else the first empty one.
     */
    public static int file(ServerLevel level, JarredHeadBlockEntity head) {
        BlockPos pos = head.getBlockPos();
        List<Side> sides = sides(level, pos);
        for (Side from : sides) {
            if (!from.copper()) continue;
            int slot = -1;
            for (int i = 0; i < from.items().getSlots(); i++) {
                if (!from.items().getStackInSlot(i).isEmpty()) {
                    slot = i;
                    break;
                }
            }
            if (slot < 0) continue;
            ItemStack want = from.items().extractItem(slot, CARRY, true);
            if (want.isEmpty()) continue;
            Side to = destination(sides, from, want);
            if (to == null) return 0;
            int fits = want.getCount() - ItemHandlerHelper.insertItem(to.items(), want.copy(), true).getCount();
            if (fits <= 0) return 0;
            ItemStack moving = from.items().extractItem(slot, fits, false);
            ItemStack left = ItemHandlerHelper.insertItem(to.items(), moving, false);
            // whatever would not go in after all goes back where it came from
            int moved = moving.getCount() - left.getCount();
            if (!left.isEmpty()) {
                ItemStack residue = ItemHandlerHelper.insertItem(from.items(), left, false);
                if (!residue.isEmpty()) net.minecraft.world.level.block.Block.popResource(level, from.pos(), residue);
            }
            if (moved <= 0) return 0;
            filed(level, head, from.pos(), to.pos(), want, moved);
            return moved;
        }
        return 0;
    }

    static Side destination(List<Side> sides, Side from, ItemStack want) {
        Side empty = null;
        for (Side s : sides) {
            if (s == from || s.copper()) continue;
            boolean any = false, holds = false;
            for (int i = 0; i < s.items().getSlots(); i++) {
                ItemStack in = s.items().getStackInSlot(i);
                if (in.isEmpty()) continue;
                any = true;
                if (ItemStack.isSameItem(in, want)) holds = true;
            }
            // An empty destination is a fallback. A matching stack later in the search still wins.
            if (!holds && (any || empty != null)) continue;
            if (ItemHandlerHelper.insertItem(s.items(), want.copy(), true).getCount() >= want.getCount()) continue;
            if (holds) return s;
            empty = s;
        }
        return empty;
    }

    private static void filed(ServerLevel level, JarredHeadBlockEntity head, BlockPos from, BlockPos to, ItemStack what, int moved) {
        // the head looks at the chest it takes from, then at where it puts it, then back to the room
        long now = level.getGameTime();
        head.setHeard(from);
        TURNS.put(head, new Turn(to.asLong(), now + TURN_TO_DEST, now + TURN_BACK));
        Fx.send(level, Fx.of(Fx.CLERK_POST, Vec3.atCenterOf(from), Vec3.atCenterOf(to), -1, -1, BuiltInRegistries.ITEM.getId(what.getItem())));
        FILED.add(head.getBlockPos().toShortString() + "|" + BuiltInRegistries.ITEM.getKey(what.getItem()) + "|" + moved);
        while (FILED.size() > 64) FILED.remove(0);
        // its first filing for its employer is the paper trail
        StaffFile f = head.staff();
        if (f != null && f.employer != null) {
            ServerPlayer employer = level.getServer().getPlayerList().getPlayer(f.employer);
            if (employer != null) com.coolfreeze23.headinajar.Advance.grant(employer, "paper_trail");
        }
    }

    // --- the bell ----------------------------------------------------------------------------------------------------

    /**
     * Rung (the bell and the nod are done): fed, with a stack in hand, it counts that item; otherwise a bell line by its
     * stage (Tink. new, Tonk. Exposed, Tunk. Weathered, Clonk. Oxidized: the row's bells 1-2, 3-4, 5-6, 7-8).
     */
    public static void ring(ServerLevel level, JarredHeadBlockEntity head, ServerPlayer player, boolean fed) {
        ItemStack held = player.getMainHandItem();
        if (fed && !held.isEmpty() && !retired(head)) {
            int n = count(level, head.getBlockPos(), held);
            DeskJobs.deskLine(head, player, "copper_golem.logged", n, held.getHoverName());
            return;
        }
        int stage = stage(head.record());
        int a = stage * 2 + 1;
        int n = head.lastBell == a ? a + 1 : head.lastBell == a + 1 ? a : a + level.random.nextInt(2);
        head.lastBell = n;
        head.setChanged();
        Component[] l = HeadSpeak.bell(head, n, player);
        HeadSpeak.say(head, player, l[0], l[1]);
        DeskJobs.said().add(head.getBlockPos().toShortString() + "|bell." + n);
    }

    /** How many of this item are in the containers touching the plinth. */
    public static int count(ServerLevel level, BlockPos pos, ItemStack what) {
        int n = 0;
        for (Side s : sides(level, pos)) {
            for (int i = 0; i < s.items().getSlots(); i++) {
                ItemStack in = s.items().getStackInSlot(i);
                if (ItemStack.isSameItem(in, what)) n += in.getCount();
            }
        }
        return n;
    }

    // --- wax and the axe ---------------------------------------------------------------------------------------------

    /** Honeycomb or an axe: its desk items (they work fed or not: copper is copper). */
    public static boolean deskItem(ItemStack stack) {
        return stack.is(Items.HONEYCOMB) || stack.is(ItemTags.AXES);
    }

    /** Honeycomb waxes it; an axe takes the wax off, or scrapes a stage, as on the golem. Returns whether it was one of those. */
    public static boolean use(ServerLevel level, JarredHeadBlockEntity head, ServerPlayer player, ItemStack stack, InteractionHand hand) {
        if (!is(head) || !deskItem(stack)) return false;
        CompoundTag record = head.record();
        BlockPos pos = head.getBlockPos();
        Refuser refuser = Refuser.at(head);
        if (stack.is(Items.HONEYCOMB)) {
            if (waxed(record)) return deny(player, refuser, "clerk.waxed_already");
            if (stage(record) >= OXIDIZED) return deny(player, refuser, "clerk.retired");
            record.putLong(NEXT, Copper.WAXED);
            head.recordChanged();
            stack.consume(1, player);
            level.levelEvent(null, 3003, pos, 0);
            DeskJobs.deskLine(head, player, "copper_golem.waxed");
            return true;
        }
        if (waxed(record)) {
            record.putLong(NEXT, -1L);
            head.recordChanged();
            level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1, 1);
            level.levelEvent(null, 3004, pos, 0);
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            DeskJobs.deskLine(head, player, "copper_golem.unwaxed");
            return true;
        }
        int stage = stage(record);
        if (stage <= 0) return deny(player, refuser, "clerk.nothing_to_scrape");
        boolean wasRetired = stage >= OXIDIZED;
        setStage(record, stage - 1);
        record.putLong(NEXT, -1L);
        head.recordChanged();
        level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1, 1);
        level.levelEvent(null, 3005, pos, 0);
        stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        DeskJobs.deskLine(head, player, wasRetired ? "copper_golem.unretired" : "copper_golem.scraped");
        return true;
    }

    private static boolean deny(ServerPlayer player, Refuser refuser, String reason) {
        Refusals.deny(player, refuser, reason);
        return true;
    }

    // --- the Cerebral Array ------------------------------------------------------------------------------------------

    /** A head's rate at the Array: a fully oxidised clerk makes {@value #RETIRED_ARRAY}; anything else its rate. */
    public static int arrayRate(ItemStack head, int rate) {
        return stage(head) >= OXIDIZED ? Math.min(rate, RETIRED_ARRAY) : rate;
    }
}
