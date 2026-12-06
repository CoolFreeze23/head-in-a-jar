package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 0.8.4, 4.4 the Archive: Jarred Heads on a shelf (the supplier's {@code #minecraft:wooden_shelves}, three a block, put
 * there by hand or by a powered shelf's hotbar swap) are <b>on leave</b>. A head kept as an item never ticks, draws no
 * wage, eats no broth, loses no morale and is nobody's colleague anyway; leave is what makes the return clean. Put on
 * a shelf, the head's item is marked ({@value #LEAVE}: the day and the game time) and its file says "On leave from day
 * 9."; taken down (into the hand that took it, or placed on a plinth straight from a broken shelf), it comes back:
 * its file says so, its last dawn is today (so it takes no catch-up wage and no catch-up morale for the leave), and a
 * Records Clerk's copper clock is moved on by the time it was away. A promoted head stays on the Board while on leave
 * (its promotion is on its file, untouched); the Board says it would like it back.
 * <p>
 * The shelf is the supplier's block, so nothing here names its class: a shelf is found by tag, its slots through
 * vanilla's {@link Container} (its block entity is one). It is looked at the tick after a player uses one, which is
 * when vanilla's shelf has swapped (a single slot, or the hotbar with a powered chain).
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Archive {
    /** The mark on a head's item while it is on a shelf. */
    public static final String LEAVE = "Leave";
    /** Extended Leave: this many heads on one chain of shelves (three shelves of three). */
    public static final int EXTENDED = 9, CHAIN = 3;

    /** Shelves used this tick, looked at the next. */
    private record Used(ServerLevel level, BlockPos pos, UUID player) {
    }

    private static final List<Used> USED = new ArrayList<>();

    private Archive() {
    }

    public static boolean onLeave(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.getUnsafe().contains(LEAVE);
    }

    // --- the shelf's use ---------------------------------------------------------------------------------------------

    @SubscribeEvent
    static void used(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) return;
        BlockState state = level.getBlockState(event.getPos());
        if (!state.is(Copper.SHELVES)) return;
        // lunch on a shelf: refused before the shelf takes the bucket
        if (event.getItemStack().is(ModFluids.BROTH.bucket.get()) && heads(level, event.getPos()) > 0) {
            Refusals.deny(player, "archive.no_lunch");
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }
        USED.add(new Used(level, event.getPos().immutable(), player.getUUID()));
    }

    @SubscribeEvent
    static void tick(ServerTickEvent.Post event) {
        if (USED.isEmpty()) return;
        List<Used> now = new ArrayList<>(USED);
        USED.clear();
        for (Used u : now) {
            ServerPlayer player = u.level().getServer().getPlayerList().getPlayer(u.player());
            if (player != null && u.level().isLoaded(u.pos())) look(u.level(), u.pos(), player);
        }
    }

    /**
     * After a player used a shelf: heads that came off it (into their inventory) are back; heads now on it, and on the
     * shelves beside it, are on leave; nine on one chain is Extended Leave.
     */
    public static void look(ServerLevel level, BlockPos pos, ServerPlayer player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(ModRegistry.JARRED_HEAD.get()) && onLeave(s)) back(level, s, player);
        }
        for (BlockPos at : row(level, pos)) {
            if (!(level.getBlockEntity(at) instanceof Container shelf)) continue;
            boolean changed = false;
            for (int i = 0; i < shelf.getContainerSize(); i++) {
                ItemStack s = shelf.getItem(i);
                if (s.is(ModRegistry.JARRED_HEAD.get()) && !onLeave(s)) {
                    leave(level, s, player);
                    changed = true;
                }
            }
            if (changed && shelf instanceof BlockEntity be) be.setChanged();
        }
        if (chainHeads(level, pos) >= EXTENDED) Advance.grant(player, "extended_leave");
    }

    // --- leave and back ----------------------------------------------------------------------------------------------

    /** A head goes on leave: marked, noted on its file, and its placer told (the memo the first time). */
    public static void leave(ServerLevel level, ItemStack head, ServerPlayer by) {
        long day = Staff.day(level);
        CompoundTag mark = new CompoundTag();
        mark.putLong("Day", day);
        mark.putLong("Time", level.getGameTime());
        StaffFile f = Staff.of(head);
        if (f != null) {
            f.note("leave", day, "");
            Staff.write(head, f);
        }
        CustomData.update(DataComponents.CUSTOM_DATA, head, tag -> tag.put(LEAVE, mark));
        if (by == null) return;
        Component name = name(head, f);
        boolean board = f != null && f.career != null && f.career.promotedDay >= 0;
        by.displayClientMessage(Lines.of(board ? "message.headinajar.archive.board" : "message.headinajar.archive.shelved", name), true);
        Memos.send(by, Memos.Memo.ON_LEAVE, name);
    }

    /** A head comes back from leave (in a hand, still an item): its file says so, and the leave is not owed for. */
    public static void back(ServerLevel level, ItemStack head, ServerPlayer by) {
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.getUnsafe().contains(LEAVE)) return;
        long away = Math.max(0, level.getGameTime() - data.getUnsafe().getCompound(LEAVE).getLong("Time"));
        StaffFile f = Staff.of(head);
        if (f != null) {
            returned(level, f);
            Staff.write(head, f);
        }
        CustomData.update(DataComponents.CUSTOM_DATA, head, tag -> {
            tag.remove(LEAVE);
            if (tag.contains("Entity")) clock(tag.getCompound("Entity"), away);
        });
        if (by != null) by.displayClientMessage(Lines.of("message.headinajar.archive.back", name(head, f)), true);
    }

    /** What the lines call a head: its name on file, else its creature. */
    private static Component name(ItemStack head, StaffFile f) {
        if (f != null) return Staff.name(f);
        return JarredHeadItem.type(head) != null ? JarredHeadItem.type(head).getDescription() : head.getHoverName();
    }

    /** A head placed on a plinth with its leave mark still on (taken from a broken shelf): back, on the block. */
    public static void placed(ServerLevel level, JarredHeadBlockEntity head, CompoundTag tag) {
        if (!tag.contains(LEAVE)) return;
        long away = Math.max(0, level.getGameTime() - tag.getCompound(LEAVE).getLong("Time"));
        StaffFile f = head.staff();
        if (f != null) returned(level, f);
        clock(head.record(), away);
    }

    private static void returned(ServerLevel level, StaffFile f) {
        long day = Staff.day(level);
        f.note("back", day, "");
        // it picks up where it left off: no dawn is owed for the days on the shelf
        f.lastDawn = Math.max(f.lastDawn, day);
    }

    /** A Records Clerk's copper clock runs only at a desk: the leave is added to the time of its next stage. */
    static void clock(CompoundTag record, long away) {
        if (away > 0 && record.contains(RecordsClerk.NEXT) && record.getLong(RecordsClerk.NEXT) > 0) {
            record.putLong(RecordsClerk.NEXT, record.getLong(RecordsClerk.NEXT) + away);
        }
    }

    // --- shelves -----------------------------------------------------------------------------------------------------

    /** Jarred heads on this shelf. */
    public static int heads(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof Container shelf) || !level.getBlockState(pos).is(Copper.SHELVES)) return 0;
        int n = 0;
        for (int i = 0; i < shelf.getContainerSize(); i++) if (shelf.getItem(i).is(ModRegistry.JARRED_HEAD.get())) n++;
        return n;
    }

    /** The shelves side by side with this one (same facing, in a row along its front), up to two each way, in order. */
    static List<BlockPos> row(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        List<BlockPos> out = new ArrayList<>();
        if (!state.is(Copper.SHELVES)) return out;
        Direction facing = Copper.facing(state), along = facing.getClockWise();
        BlockPos start = pos;
        for (int k = 1; k < CHAIN; k++) {
            BlockPos p = pos.relative(along, -k);
            BlockState s = level.getBlockState(p);
            if (!s.is(Copper.SHELVES) || Copper.facing(s) != facing) break;
            start = p;
        }
        for (int k = 0; k < CHAIN * 2 - 1; k++) {
            BlockPos p = start.relative(along, k);
            BlockState s = level.getBlockState(p);
            if (!s.is(Copper.SHELVES) || Copper.facing(s) != facing) break;
            out.add(p);
        }
        return out;
    }

    /** The most heads on three shelves side by side that include this one (a chain is at most three). */
    public static int chainHeads(ServerLevel level, BlockPos pos) {
        List<BlockPos> row = row(level, pos);
        int at = row.indexOf(pos), best = 0;
        for (int first = Math.max(0, at - CHAIN + 1); first <= at && first < row.size(); first++) {
            int n = 0;
            for (int k = first; k < Math.min(row.size(), first + CHAIN); k++) n += heads(level, row.get(k));
            best = Math.max(best, n);
        }
        return best;
    }
}
