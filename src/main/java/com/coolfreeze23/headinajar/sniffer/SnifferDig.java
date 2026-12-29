package com.coolfreeze23.headinajar.sniffer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

/**
 * Run a dig for a hosted or working sniffer while its usual brain is idle. Check the block
 * under its nose, then enter vanilla's DIGGING state. Vanilla handles the animation, sounds
 * and loot. At payout, one nearby item query collects the fresh drops for the listener.
 * <p>
 * Remember the block actually dug in {@code SNIFFER_EXPLORED_POSITIONS}. The caller tracks
 * cooldown because the vanilla cooldown memory only advances while the brain is running.
 */
public final class SnifferDig {
    /** How long the dig lasts (ticks): {@code SnifferAi.Digging(160, 180)}'s shortest. */
    public static final int DIG_TICKS = 160;
    /** When the find comes (ticks into the dig): {@code Sniffer.onDiggingStart} (tickCount + 120). */
    public static final int SEED_AT = 120;
    /** How long it takes to rise after (ticks): {@code SnifferAi.FinishedDigging(40)}. */
    public static final int RISE_TICKS = 40;
    /** How many dug spots it remembers behind the newest: {@code Sniffer.storeExploredPosition}'s {@code limit(20)}. */
    public static final int MEMORY = 20;
    /** Vanilla's own cooldown after a dig, in ticks ({@code SnifferAi.Digging.stop}: {@code SNIFF_COOLDOWN} 9,600). */
    public static final int VANILLA_COOLDOWN = 9600;
    /** How far ahead of the sniffer its nose is: {@code Sniffer.getHeadPosition}. */
    public static final double NOSE = 2.25;

    /** The refusals {@link #check} gives, under {@code refusal.headinajar.}. */
    public static final String SOIL = "sniffer.soil", SAND = "sniffer.sand", REMEMBERS = "sniffer.remembers", WET = "sniffer.wet",
            LAND = "sniffer.land", YOUNG = "sniffer.young", BUSY = "sniffer.busy";

    /** What a caller hears of a dig it started. */
    public interface Listener {
        /** The finds, lying on the ground at the nose (vanilla dropped them). May be empty (a loot table that gave nothing). */
        default void found(Sniffer sniffer, List<ItemEntity> finds) {
        }

        /** The dig is over: {@code completed} when it ran its time, false when it was cut short (water, a fall, death). */
        default void done(Sniffer sniffer, boolean completed) {
        }
    }

    private static final class Dig {
        final Listener listener;
        final BlockPos spot;
        int age;
        boolean paid, risen;

        Dig(Listener listener, BlockPos spot) {
            this.listener = listener;
            this.spot = spot;
        }
    }

    private static final Map<Sniffer, Dig> DIGS = new WeakHashMap<>();

    private SnifferDig() {
    }

    /** Puts the dig's ticker on the game's bus (from the mod's constructor). */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(SnifferDig::tick);
    }

    /** The block a sniffer would dig now: the one under its nose. */
    public static BlockPos spot(Sniffer sniffer) {
        Vec3 nose = sniffer.position().add(sniffer.getForward().scale(NOSE));
        return BlockPos.containing(nose.x, sniffer.getY() + 0.2, nose.z).below();
    }

    /** Whether a block is soil a sniffer digs (vanilla's tag). */
    public static boolean soil(BlockState state) {
        return state.is(BlockTags.SNIFFER_DIGGABLE_BLOCK);
    }

    /** Whether a sniffer is digging now (a dig the company started). */
    public static boolean digging(Sniffer sniffer) {
        return DIGS.containsKey(sniffer);
    }

    /** Why this sniffer may not dig now, or null if it may (the spot is {@link #spot}). */
    public static String check(Sniffer sniffer) {
        if (digging(sniffer)) return BUSY;
        if (sniffer.isBaby()) return YOUNG;
        if (sniffer.isInWater()) return WET;
        if (!sniffer.onGround()) return LAND;
        return checkSpot(sniffer, spot(sniffer));
    }

    /** Why this block is no good to dig for this sniffer, or null if it is (the soil and the memory only). */
    public static String checkSpot(Sniffer sniffer, BlockPos at) {
        BlockState state = sniffer.level().getBlockState(at);
        if (state.getBlock() instanceof BrushableBlock) return SAND;
        if (!soil(state)) return SOIL;
        if (remembers(sniffer, at)) return REMEMBERS;
        return null;
    }

    /** The spots this sniffer remembers digging, newest first (vanilla's memory; empty for none). */
    public static List<GlobalPos> explored(Sniffer sniffer) {
        return sniffer.getBrain().getMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS).orElse(List.of());
    }

    /** Whether this sniffer remembers digging at this block, in this dimension. */
    public static boolean remembers(Sniffer sniffer, BlockPos at) {
        GlobalPos here = GlobalPos.of(sniffer.level().dimension(), at);
        return explored(sniffer).contains(here);
    }

    /** Remembers a dug block as vanilla does ({@code storeExploredPosition}): the newest first, the last 20 behind it. */
    public static void remember(Sniffer sniffer, BlockPos at) {
        List<GlobalPos> list = explored(sniffer).stream().limit(MEMORY).collect(Collectors.toCollection(ArrayList::new));
        list.add(0, GlobalPos.of(sniffer.level().dimension(), at));
        sniffer.getBrain().setMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS, list);
    }

    /**
     * Starts a dig at {@link #spot} if {@link #check} allows it; returns the refusal otherwise. The listener hears the
     * finds and the end. Server side only.
     */
    public static String start(Sniffer sniffer, Listener listener) {
        if (!(sniffer.level() instanceof ServerLevel)) return BUSY;
        String why = check(sniffer);
        if (why != null) return why;
        DIGS.put(sniffer, new Dig(listener == null ? new Listener() {
        } : listener, spot(sniffer).immutable()));
        sniffer.getNavigation().stop();
        sniffer.transitionTo(Sniffer.State.DIGGING);
        return null;
    }

    /** Stops a dig when the rider leaves or the worker moves on. Spots already recorded at the rise stay in memory. */
    public static void stop(Sniffer sniffer) {
        Dig dig = DIGS.remove(sniffer);
        if (dig == null) return;
        sniffer.transitionTo(Sniffer.State.IDLING);
        dig.listener.done(sniffer, false);
    }

    /** Every tick, after the entities have ticked: each dig's payout, rise and end. */
    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || DIGS.isEmpty()) return;
        List<Runnable> after = new ArrayList<>();
        for (Iterator<Map.Entry<Sniffer, Dig>> it = DIGS.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            Sniffer sniffer = e.getKey();
            Dig dig = e.getValue();
            if (sniffer.level() != level) continue;
            if (sniffer.isRemoved() || !sniffer.isAlive()) {
                it.remove();
                after.add(() -> dig.listener.done(sniffer, false));
                continue;
            }
            dig.age++;
            // vanilla's Digging.canStillUse: still on dry ground (the spot's memory was checked at the start)
            if (!dig.risen && (sniffer.isInWater() || !sniffer.onGround() && dig.age > 2)) {
                it.remove();
                sniffer.transitionTo(Sniffer.State.IDLING);
                after.add(() -> dig.listener.done(sniffer, false));
                continue;
            }
            if (!dig.paid && dig.age > SEED_AT) {
                // vanilla's own tick dropped the find at its nose this tick or the one before: hand it to the caller
                dig.paid = true;
                BlockPos nose = dig.spot.above();
                List<ItemEntity> finds = level.getEntitiesOfClass(ItemEntity.class, new AABB(nose).inflate(1.5),
                        i -> i.isAlive() && i.getAge() <= 3);
                after.add(() -> dig.listener.found(sniffer, finds));
            }
            if (!dig.risen && dig.age >= DIG_TICKS) {
                dig.risen = true;
                remember(sniffer, dig.spot);
                sniffer.transitionTo(Sniffer.State.RISING);
            }
            if (dig.age >= DIG_TICKS + RISE_TICKS) {
                it.remove();
                sniffer.transitionTo(Sniffer.State.IDLING);
                after.add(() -> dig.listener.done(sniffer, true));
            }
        }
        // listeners run after the walk, so one may start another dig
        after.forEach(Runnable::run);
    }
}
