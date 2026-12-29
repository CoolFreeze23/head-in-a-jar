package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.ClipboardItem;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.CardFilters;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.4, the Inbox (4.20): one copper chest a site, marked with the Clipboard (Sneak + Use on a copper chest the board
 * has as a Drop-Off; Use on it again closes it). It is the site's, not a card's: a Hauling or Sorting load with nowhere
 * on its card to go (every Drop-Off full, or none that takes it) goes into the Inbox instead of waiting ("Drop-off full.
 * Left it in the in-tray."), and the site's copper golems on Contract Sorting take from it as from their own desks.
 * Kept in {@link MailroomData}; without the supplier there is no copper chest to mark, so there is never an Inbox.
 */
public final class Inbox {
    /** Marks and deliveries (tests). */
    public static final List<String> EVENTS = new ArrayList<>();

    private Inbox() {
    }

    /** A site's Inbox, if it is in this level; else null. */
    public static BlockPos at(ServerLevel level, GlobalPos clock) {
        if (clock == null || !clock.dimension().equals(level.dimension())) return null;
        return MailroomData.of(level.getServer()).inboxes.get(MailroomData.site(clock));
    }

    /** Sets (or, with null, closes) a site's Inbox. */
    public static void set(ServerLevel level, GlobalPos clock, BlockPos pos) {
        MailroomData m = MailroomData.of(level.getServer());
        if (pos == null) m.inboxes.remove(MailroomData.site(clock));
        else m.inboxes.put(MailroomData.site(clock), pos.immutable());
        m.setDirty();
    }

    /** Whether this is a working Inbox: loaded, still a copper chest. */
    private static boolean open(ServerLevel level, BlockPos pos) {
        return pos != null && level.isLoaded(pos) && Copper.isCopperChest(level.getBlockState(pos));
    }

    /**
     * For Hauling and Sorting: the worker's site's Inbox as a Drop-Off for a stack with nowhere on its card to go, if it
     * has room for some of it and is not where the stack is coming from ({@code not}); else null.
     */
    public static Order.Stop stop(ServerLevel level, WorkerData d, ItemStack stack, BlockPos not) {
        BlockPos pos = d == null ? null : at(level, d.clock);
        if (!open(level, pos) || pos.equals(not)) return null;
        IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        if (h == null || ItemHandlerHelper.insertItemStacked(h, stack.copy(), true).getCount() >= stack.getCount()) return null;
        return new Order.Stop(pos, Direction.UP, true, ItemStack.EMPTY, false);
    }

    /** A Hauling or Sorting delivery has just gone into a Drop-Off: if that was the Inbox, it says so. */
    public static void delivered(ServerLevel level, Mob mob, WorkerData d, Order.Stop dest) {
        BlockPos pos = d == null ? null : at(level, d.clock);
        if (pos == null || !pos.equals(dest.pos())) return;
        Workforce.say(mob, "copper.inbox");
        if (HeadInAJar.TRACE) EVENTS.add("delivered " + pos.toShortString());
    }

    /**
     * The Clipboard on a block of its bound site ({@code ClipboardItem.mark}): the site's Inbox closes on a Use; Sneak +
     * Use on a copper chest the board has as a Drop-Off makes it the Inbox (and takes it off the board, since the Inbox
     * belongs to the site). Returns null for anything else, which the Clipboard marks as before.
     */
    public static Boolean mark(ServerPlayer player, ServerLevel level, ItemStack board, Order o, BlockPos pos,
                               java.util.function.BooleanSupplier claimAllows) {
        if (o.clock().isEmpty()) return null;
        GlobalPos site = o.clock().get();
        BlockPos inbox = at(level, site);
        Order.Stop stop = o.stopAt(pos);
        if (!pos.equals(inbox) && (!player.isSecondaryUseActive() || stop == null || !stop.dropOff()
                || !Copper.isCopperChest(level.getBlockState(pos)))) return null;
        if (!ClipboardItem.mayChangeSite(player, level, site, pos) || !claimAllows.getAsBoolean()) {
            return Refusals.deny(player, "clipboard.not_yours");
        }
        if (pos.equals(inbox)) {
            set(level, site, null);
            if (HeadInAJar.TRACE) EVENTS.add("closed " + pos.toShortString());
            return said(player, level, pos, "message.headinajar.copper.inbox_closed");
        }
        List<Order.Stop> remaining = new ArrayList<>(o.stops());
        remaining.remove(stop);
        board.set(WorkRegistry.ORDER.get(), o.withStops(remaining));
        CardFilters.tidy(board);
        set(level, site, pos);
        if (HeadInAJar.TRACE) EVENTS.add("marked " + pos.toShortString());
        return said(player, level, pos, inbox != null ? "message.headinajar.copper.inbox_moved" : "message.headinajar.copper.inbox");
    }

    private static boolean said(ServerPlayer player, ServerLevel level, BlockPos pos, String key) {
        player.displayClientMessage(Lines.of(key), true);
        level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.6f, 1.3f);
        return true;
    }
}
