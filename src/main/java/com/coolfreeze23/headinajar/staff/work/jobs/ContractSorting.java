package com.coolfreeze23.headinajar.staff.work.jobs;

import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.Inbox;
import com.coolfreeze23.headinajar.copper.Mailroom;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerLooks;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.8.4, the Mailroom: Contract Sorting, the copper golem's own method, with vanilla's rule copied here (never called):
 * <ul>
 * <li>its in-trays are copper chests: its Home Desk first, then the card's Pick-Ups (copper chests only), then the
 * site's Inbox;</li>
 * <li>it takes up to {@link #CARRY} of the first stack it finds there;</li>
 * <li>it puts it in one of the card's Drop-Offs that is a chest or a trapped chest (nothing else) and already holds that
 * item with room for it, else in one that is empty; no filters;</li>
 * <li>nowhere to put it: it shrugs ({@code Fx.GOLEM_SHRUG}, "Tonk.", the no-drop sound), takes it back to the copper
 * chest it came from, and leaves that item where it is for {@link #NOWHERE_TICKS}.</li>
 * </ul>
 * Only a copper golem's body reads the card (a seconded body too, whatever head it wears). The walking is the jobs'
 * own; a cat on a plain chest holds it up as it holds up everyone.
 */
public final class ContractSorting {
    /** Vanilla's carry: 16 items a trip. */
    public static final int CARRY = 16;
    /** How long an item it found nowhere for is left in its in-tray before it tries it again. */
    public static final int NOWHERE_TICKS = 600;
    /** How long a shrug takes before it walks back. */
    static final int SHRUG_TICKS = 20;
    /** What it shrugged at, and what it put where (tests). */
    public static final List<String> EVENTS = new ArrayList<>();

    private ContractSorting() {
    }

    private enum Leg {FETCH, DELIVER, RETURN}

    /** A trip in flight (the worker's {@code task}). */
    static final class Trip {
        final Order.Card card;
        Leg leg = Leg.FETCH;
        /** The in-tray last visited (an index into {@link #trays}). */
        int tray = -1;
        BlockPos target, stand, from, to;
        final Jobs.Walk walk = new Jobs.Walk();
        long readyAt, retryAt;
        /** In-trays found with nothing to take, in a row. */
        int empty;
        /** Items it found nowhere for, and until when it leaves them be. */
        final Map<Item, Long> nowhere = new HashMap<>();

        Trip(Order.Card card) {
            this.card = card;
        }

        void aim(BlockPos pos) {
            target = pos;
            stand = null;
            walk.reset();
            readyAt = 0;
        }
    }

    /** Why this worker cannot read a Contract Sorting card, or null: a copper golem's body reads it. */
    static Object[] refusal(Mob mob, Order.Card card) {
        if (!Copper.isGolem(mob)) return new Object[]{"card.contract_sorting", Workforce.name(mob)};
        return null;
    }

    /**
     * Why a Contract Sorting order may not be printed (a refusal key), or null: it needs a chest to deliver to, its
     * Drop-Offs chests and trapped chests only and its Pick-Ups copper chests only (as far as their chunks are loaded),
     * and, when its clock is loaded, a copper golem on the site's roster. Pick-Ups are not required: each golem brings its
     * own desk.
     */
    public static String printRefusal(net.minecraft.server.level.ServerPlayer player, Order o) {
        if (!Copper.present()) return "copper.contract.absent";
        if (o.dropOffs().isEmpty()) return "copper.contract.no_drop_off";
        ServerLevel level = player.serverLevel();
        boolean here = o.clock().isPresent() && o.clock().get().dimension().equals(level.dimension());
        if (here) {
            for (Order.Stop s : o.dropOffs()) {
                if (level.isLoaded(s.pos()) && !deliversTo(level.getBlockState(s.pos()))) return "copper.contract.chests";
            }
            for (Order.Stop s : o.pickUps()) {
                if (level.isLoaded(s.pos()) && !Copper.isCopperChest(level.getBlockState(s.pos()))) return "copper.contract.copper";
            }
        }
        com.coolfreeze23.headinajar.block.TimeClockBlockEntity clock = o.clock().isEmpty() ? null : com.coolfreeze23.headinajar.staff.work.Sites.clock(level, o.clock().get());
        if (clock != null && clock.getLevel() instanceof ServerLevel at) {
            boolean golem = false;
            for (java.util.UUID id : clock.roster()) {
                if (at.getEntity(id) instanceof Mob m && Copper.isGolem(m)) {
                    golem = true;
                    break;
                }
            }
            if (!golem) return "copper.contract.nobody";
        }
        return null;
    }

    /** A Drop-Off vanilla's rule delivers to: a chest or a trapped chest, nothing else. */
    public static boolean deliversTo(BlockState state) {
        return state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST);
    }

    /** The golem's in-trays on this card, in order: its Home Desk, the card's copper Pick-Ups, the site's Inbox. */
    static List<BlockPos> trays(ServerLevel level, Mob mob, WorkerData d, Order o, AABB box) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos desk = Mailroom.homeDesk(level, mob);
        if (desk != null && box.contains(Vec3.atCenterOf(desk))) out.add(desk);
        for (Order.Stop s : o.pickUps()) {
            if (!out.contains(s.pos()) && level.isLoaded(s.pos()) && Copper.isCopperChest(level.getBlockState(s.pos()))) out.add(s.pos());
        }
        BlockPos inbox = d.clock == null ? null : Inbox.at(level, d.clock);
        if (inbox != null && !out.contains(inbox) && level.isLoaded(inbox) && Copper.isCopperChest(level.getBlockState(inbox))) out.add(inbox);
        return out;
    }

    static IItemHandler handler(ServerLevel level, BlockPos pos) {
        return Jobs.handler(level, new Order.Stop(pos, Direction.UP, false, ItemStack.EMPTY, false));
    }

    /**
     * Where vanilla's rule puts this stack among the card's Drop-Offs: the nearest chest that already holds the item and
     * has room, else the nearest empty chest; null for nowhere.
     */
    static BlockPos destination(ServerLevel level, Mob mob, Order o, ItemStack stack) {
        BlockPos same = null, empty = null;
        double nearSame = Double.MAX_VALUE, nearEmpty = Double.MAX_VALUE;
        for (Order.Stop s : o.dropOffs()) {
            if (!level.isLoaded(s.pos()) || !deliversTo(level.getBlockState(s.pos()))) continue;
            IItemHandler h = handler(level, s.pos());
            if (h == null) continue;
            boolean holds = false, bare = true;
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack in = h.getStackInSlot(i);
                if (in.isEmpty()) continue;
                bare = false;
                if (ItemStack.isSameItemSameComponents(in, stack)) holds = true;
            }
            double dist = mob.distanceToSqr(Vec3.atCenterOf(s.pos()));
            if (holds && ItemHandlerHelper.insertItemStacked(h, stack.copy(), true).getCount() < stack.getCount() && dist < nearSame) {
                nearSame = dist;
                same = s.pos();
            } else if (bare && dist < nearEmpty) {
                nearEmpty = dist;
                empty = s.pos();
            }
        }
        return same != null ? same : empty;
    }

    static void think(ServerLevel level, Mob mob, WorkerData d, WorkTable.Spec spec, Order.Card card) {
        Trip t = d.task instanceof Trip trip && trip.card.equals(card) ? trip : null;
        if (t == null) {
            t = new Trip(card);
            d.task = t;
            // a load carried over (another card, a reload): where the rule puts it, else set down
            if (d.carrying()) t.leg = Leg.DELIVER;
        }
        long now = level.getGameTime();
        if (now < t.retryAt) return;
        float pace = Jobs.pace(mob, spec, WorkTable.CONTRACT_SORTING);
        AABB box = Jobs.box(d);
        switch (t.leg) {
            case FETCH -> fetch(level, mob, d, t, pace, box);
            case DELIVER -> deliver(level, mob, d, t, pace, box);
            case RETURN -> putBack(level, mob, d, t, pace, box);
        }
    }

    /** Walks to the stop and waits out one action there; true when the action is done (and the stop is still there). */
    private static boolean at(ServerLevel level, Mob mob, WorkerData d, Trip t, BlockPos pos, float pace, AABB box) {
        if (t.target == null || !t.target.equals(pos)) t.aim(pos);
        if (!level.isLoaded(pos)) return false;
        if (t.stand == null) t.stand = Jobs.standBy(level, mob, pos, box);
        if (!Jobs.walk(mob, d, t.walk, pos, t.stand, pace, box)) {
            if (t.walk.gaveUp) {
                Jobs.held(mob, d, "cant_get_there");
                t.walk.reset();
                t.retryAt = level.getGameTime() + Jobs.RETRY_TICKS;
                t.target = null;
            }
            return false;
        }
        long now = level.getGameTime();
        if (t.readyAt == 0) {
            t.readyAt = now + Jobs.actionTicks(pace);
            mob.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            return false;
        }
        if (now < t.readyAt) return false;
        t.readyAt = 0;
        if (Jobs.catOn(level, pos)) {
            Jobs.held(mob, d, "cat_on_chest");
            t.retryAt = now + Jobs.RETRY_TICKS;
            return false;
        }
        return true;
    }

    private static void fetch(ServerLevel level, Mob mob, WorkerData d, Trip t, float pace, AABB box) {
        long now = level.getGameTime();
        List<BlockPos> trays = trays(level, mob, d, t.card.order(), box);
        if (trays.isEmpty()) {
            Jobs.held(mob, d, "copper.no_tray");
            t.retryAt = now + Jobs.RETRY_TICKS;
            return;
        }
        if (t.target == null || !trays.contains(t.target)) {
            t.tray = (t.tray + 1) % trays.size();
            t.aim(trays.get(t.tray));
        }
        BlockPos pos = t.target;
        if (!at(level, mob, d, t, pos, pace, box)) return;
        IItemHandler from = handler(level, pos);
        ItemStack got = from == null ? ItemStack.EMPTY : take(from, t, now);
        if (got.isEmpty()) {
            t.target = null;
            if (++t.empty >= trays.size()) {
                t.empty = 0;
                t.retryAt = now + Jobs.RETRY_TICKS;
                Jobs.working(d);
                d.status = "staff.headinajar.say.pick_up_empty";
            }
            return;
        }
        t.empty = 0;
        d.carried.add(got);
        t.from = pos;
        mob.swing(InteractionHand.MAIN_HAND);
        Mailroom.lean(level, mob, pos, true);
        WorkerLooks.changed(mob);
        Jobs.working(d);
        BlockPos to = destination(level, mob, t.card.order(), got);
        if (to == null) {
            shrug(level, mob, d, t, got);
            return;
        }
        t.to = to;
        t.leg = Leg.DELIVER;
        t.aim(to);
    }

    /** Up to {@link #CARRY} of the first stack in the in-tray (skipping what it lately found nowhere for). */
    private static ItemStack take(IItemHandler from, Trip t, long now) {
        for (int slot = 0; slot < from.getSlots(); slot++) {
            ItemStack seen = from.getStackInSlot(slot);
            if (seen.isEmpty()) continue;
            Long until = t.nowhere.get(seen.getItem());
            if (until != null && now < until) continue;
            ItemStack got = from.extractItem(slot, Math.min(CARRY, seen.getMaxStackSize()), false);
            if (!got.isEmpty()) return got;
        }
        return ItemStack.EMPTY;
    }

    /** Nowhere to put it: the shrug, the line, the no-drop sound; then back to where it came from. */
    private static void shrug(ServerLevel level, Mob mob, WorkerData d, Trip t, ItemStack load) {
        Fx.send(level, Fx.of(Fx.GOLEM_SHRUG, mob.position(), null, mob.getId(), -1, 0));
        Workforce.sayNow(mob, Component.translatable("staff.headinajar.say.copper.nowhere"));
        d.status = "staff.headinajar.say.copper.nowhere";
        SoundEvent no = Mailroom.sound("entity.copper_golem.item_no_drop");
        if (no != null) level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), no, SoundSource.NEUTRAL, 1, 1);
        else level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), com.coolfreeze23.headinajar.registry.ModSounds.JAR_TINK.get(), SoundSource.NEUTRAL, 0.6f, 0.8f);
        t.nowhere.put(load.getItem(), level.getGameTime() + NOWHERE_TICKS);
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("nowhere " + load.getItem());
        t.leg = Leg.RETURN;
        t.aim(t.from);
        t.retryAt = level.getGameTime() + SHRUG_TICKS;
    }

    private static void deliver(ServerLevel level, Mob mob, WorkerData d, Trip t, float pace, AABB box) {
        if (!d.carrying()) {
            t.leg = Leg.FETCH;
            t.target = null;
            return;
        }
        ItemStack load = d.carried.get(0);
        if (t.to == null || !level.isLoaded(t.to) || !deliversTo(level.getBlockState(t.to))) {
            t.to = destination(level, mob, t.card.order(), load);
            if (t.to == null) {
                if (t.from != null) shrug(level, mob, d, t, load);
                else setDown(mob, d, t);
                return;
            }
        }
        if (!at(level, mob, d, t, t.to, pace, box)) return;
        IItemHandler into = handler(level, t.to);
        if (into == null) {
            t.to = null;
            return;
        }
        ItemStack rest = ItemHandlerHelper.insertItemStacked(into, load.copy(), false);
        mob.swing(InteractionHand.MAIN_HAND);
        Mailroom.lean(level, mob, t.to, false);
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE && rest.getCount() < load.getCount()) EVENTS.add("put " + (load.getCount() - rest.getCount()) + " " + load.getItem() + " " + t.to.toShortString());
        if (rest.isEmpty()) {
            d.carried.remove(0);
            if (!d.carrying()) {
                Jobs.taskDone(mob);
                t.leg = Leg.FETCH;
                t.target = null;
                t.to = null;
                t.from = null;
            }
            Jobs.working(d);
            WorkerLooks.changed(mob);
            return;
        }
        // full now: the rule again, for what is left
        d.carried.set(0, rest);
        t.to = null;
    }

    /** Back to the copper chest it came from with what it could not place; if that is gone or full, set down. */
    private static void putBack(ServerLevel level, Mob mob, WorkerData d, Trip t, float pace, AABB box) {
        if (!d.carrying()) {
            t.leg = Leg.FETCH;
            t.target = null;
            return;
        }
        if (t.from == null || !level.isLoaded(t.from) || !Copper.isCopperChest(level.getBlockState(t.from))) {
            setDown(mob, d, t);
            return;
        }
        if (!at(level, mob, d, t, t.from, pace, box)) return;
        IItemHandler into = handler(level, t.from);
        ItemStack load = d.carried.get(0);
        ItemStack rest = into == null ? load : ItemHandlerHelper.insertItemStacked(into, load.copy(), false);
        mob.swing(InteractionHand.MAIN_HAND);
        Mailroom.lean(level, mob, t.from, false);
        d.carried.remove(0);
        if (!rest.isEmpty()) mob.spawnAtLocation(rest);
        WorkerLooks.changed(mob);
        if (!d.carrying()) {
            t.leg = Leg.FETCH;
            t.target = null;
            t.from = null;
        }
    }

    /** Nowhere at all for it (its in-tray gone too): set down where it stands, as Hauling does. */
    private static void setDown(Mob mob, WorkerData d, Trip t) {
        for (ItemStack s : d.carried) if (!s.isEmpty()) mob.spawnAtLocation(s);
        d.carried.clear();
        WorkerLooks.changed(mob);
        t.leg = Leg.FETCH;
        t.target = null;
        t.from = null;
        t.to = null;
    }
}
