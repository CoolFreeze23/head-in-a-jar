package com.coolfreeze23.headinajar.staff.work.jobs;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.sniffer.SnifferDig;
import com.coolfreeze23.headinajar.staff.second.SecondeeData;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.second.Secondment;
import com.coolfreeze23.headinajar.staff.second.TeamSync;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerLooks;
import com.coolfreeze23.headinajar.staff.work.WorkerPaths;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Survey (0.8.1): a nose digs the card's area for the company and carries each find to the card's Drop-Off.
 * <p>
 * Who reads it: a sniffer on staff, and a seated sniffer head on a <b>pig</b> body (Truffle Season); a sniffer head on
 * any other body is told only a pig roots for it, and anyone else that only a nose can read it ({@link #refusal}).
 * <p>
 * The sniffer digs as vanilla does ({@link SnifferDig}: the block under its nose, {@code #sniffer_diggable_block}, never
 * one of the spots in its own explored memory, vanilla's {@code gameplay/sniffer_digging} dropped at its nose by its own
 * tick). Vanilla's 8-minute sniff cooldown is a brain memory that never counts down on staff, so the survey keeps its
 * own ({@link WorkerData#surveyReady}, saved, on the world's clock): 9,600 ticks after each find. The pig roots the same
 * way with the pig as the digger: the block under its snout, the same table rolled at the snout with the pig as
 * {@code THIS_ENTITY}, its 20 spots kept in the collar's record ({@link SecondeeData#explored}); from 50% team sync the
 * pig's Rooting joins the job and the cooldown halves (4,800).
 * <p>
 * Its day: dig when the cooldown allows (a fresh spot in the area: the nearest, reached on foot, then the nose turned to
 * whichever heading puts fresh soil under it), carry the find to the Drop-Off, and between digs amble about the area.
 * Each find delivered is a task, and so is each 10 minutes on the card.
 * <p>
 * Cost: the area is looked over (its blocks, a 16 by 16 field and its height) once a dig and at most every 200 ticks
 * when there is nothing fresh; between digs a walk to a new point every 10 to 30 seconds. Nothing else runs.
 */
public final class Survey {
    /** Ticks between two finds: vanilla's sniff cooldown ({@code SnifferAi}, 9,600). */
    public static final int COOLDOWN = SnifferDig.VANILLA_COOLDOWN;
    /** Truffle Season: a pig at 50% team sync finds twice as often. */
    public static final int TRUFFLE_COOLDOWN = COOLDOWN / 2;
    /** Ten minutes on the card is a task. */
    public static final int SURVEY_TASK = 12000;
    /** How far ahead of a pig its snout is (a sniffer's nose is {@link SnifferDig#NOSE}). */
    public static final double SNOUT = 0.8;
    /** Nothing fresh to dig: it looks the area over again after this long. */
    static final int RESCAN = 200;
    /** A spot that would not do: the next is looked for after this long. */
    static final int RETRY = 20;
    /** A wander between digs waits this long at each point, and then up to as long again. */
    static final int AMBLE = 200;

    /** What the area scans read, for the cost bench (blocks looked at, since the last read). */
    private static long scanned;

    private Survey() {
    }

    /** The worker's task on its card. */
    static final class Plot {
        final Order.Card card;
        BlockPos target, stand;
        final Jobs.Walk walk = new Jobs.Walk();
        final Set<BlockPos> skip = new HashSet<>();
        BlockPos amble;
        long ambleUntil, retryAt, lastThink, rescanAt;
        int surveyed, finds;
        Order.Stop dest;
        long readyAt;
        boolean digging;
        // the pig's rooting (a sniffer's dig is SnifferDig's)
        BlockPos root;
        long rootStart;
        boolean rootPaid;

        Plot(Order.Card card) {
            this.card = card;
        }

        void aim(BlockPos at, BlockPos standAt) {
            target = at;
            stand = standAt;
            walk.reset();
        }
    }

    // --- who reads it ---------------------------------------------------------------------------------------------

    /** A pig with a sniffer head seated on its collar: Truffle Season. */
    public static boolean truffle(Mob mob) {
        return mob instanceof Pig && Secondees.seated(mob) && Secondees.headType(mob) == EntityType.SNIFFER;
    }

    /** Whether this creature can work a Survey card: a sniffer (of its own head or a sniffer's), or a truffle pig. */
    public static boolean reader(Mob mob) {
        WorkTable.Spec spec = WorkTable.of(mob);
        if (spec == null || !spec.can(WorkTable.SURVEY)) return false;
        return mob instanceof Sniffer || truffle(mob);
    }

    /** Why this worker cannot take a Survey card (a refusal key), or null. */
    static String refusal(Mob mob, WorkTable.Spec spec) {
        if (spec == null || !spec.can(WorkTable.SURVEY)) return "survey.nose";
        if (!(mob instanceof Sniffer) && !truffle(mob)) return "survey.body";
        return null;
    }

    /** The cooldown after a find, for this nose. */
    public static int cooldown(Mob mob) {
        return truffle(mob) && Secondees.teamSync(mob) >= TeamSync.ABILITY ? TRUFFLE_COOLDOWN : COOLDOWN;
    }

    /** How far ahead of the digger its nose is. */
    static double nose(Mob mob) {
        return mob instanceof Sniffer ? SnifferDig.NOSE : SNOUT;
    }

    /** The block under a digger's nose for a heading (degrees, as {@code yRot}). */
    static BlockPos noseAt(Mob mob, float yaw) {
        Vec3 dir = Vec3.directionFromRotation(0, yaw);
        Vec3 n = mob.position().add(dir.scale(nose(mob)));
        return BlockPos.containing(n.x, mob.getY() + 0.2, n.z).below();
    }

    // --- the memory -----------------------------------------------------------------------------------------------

    /** The spots this digger remembers (newest first): a sniffer's own memory, a pig's in its collar record. */
    public static List<GlobalPos> explored(Mob mob) {
        if (mob instanceof Sniffer s) return SnifferDig.explored(s);
        SecondeeData d = Secondees.data(mob);
        return d == null ? List.of() : d.explored;
    }

    /** Whether this digger remembers digging at this block. */
    public static boolean remembers(Mob mob, BlockPos at) {
        if (mob instanceof Sniffer s) return SnifferDig.remembers(s, at);
        GlobalPos here = GlobalPos.of(mob.level().dimension(), at);
        return explored(mob).stream().anyMatch(here::equals);
    }

    /** A pig's memory, kept as a sniffer keeps its own: the newest first, the last 20 behind it. */
    static void remember(Mob mob, BlockPos at) {
        if (mob instanceof Sniffer s) {
            SnifferDig.remember(s, at);
            return;
        }
        SecondeeData d = Secondees.data(mob);
        if (d == null) return;
        List<GlobalPos> kept = d.explored.stream().limit(SnifferDig.MEMORY).collect(Collectors.toCollection(ArrayList::new));
        kept.add(0, GlobalPos.of(mob.level().dimension(), at));
        d.explored.clear();
        d.explored.addAll(kept);
    }

    /** Whether this block is somewhere this digger may dig on this card: fresh soil inside an area and the site. */
    static boolean fresh(ServerLevel level, Mob mob, Order o, BlockPos clock, BlockPos at) {
        if (!WorkerPaths.loaded(level, at) || !Workforce.inBox(clock, at) || !inArea(o, at)) return false;
        BlockState state = level.getBlockState(at);
        if (state.getBlock() instanceof BrushableBlock || !SnifferDig.soil(state)) return false;
        return !remembers(mob, at);
    }

    static boolean inArea(Order o, BlockPos p) {
        for (Order.Area a : o.areas()) if (a.contains(p)) return true;
        return false;
    }

    /** Whether any loaded area of an order holds soil a sniffer digs (true when none of its areas is loaded: on trust). */
    public static boolean anySoil(Level level, Order o, BlockPos clock) {
        boolean looked = false;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (Order.Area a : o.areas()) {
            if (!level.isLoaded(a.a()) || !level.isLoaded(a.b())) continue;
            looked = true;
            BlockPos lo = a.min(), hi = a.max();
            for (int x = lo.getX(); x <= hi.getX(); x++) {
                for (int z = lo.getZ(); z <= hi.getZ(); z++) {
                    for (int y = lo.getY() - 1; y <= hi.getY() + 2; y++) {
                        p.set(x, y, z);
                        if (clock != null && !Workforce.inBox(clock, p)) continue;
                        if (SnifferDig.soil(level.getBlockState(p))) return true;
                    }
                }
            }
        }
        return !looked;
    }

    // --- the think ------------------------------------------------------------------------------------------------

    /** Ends a worker's survey task (a new card, a recall, its shift's end): a dig under way is cut short. */
    static void forget(Mob mob) {
        if (mob instanceof Sniffer s && SnifferDig.digging(s)) SnifferDig.stop(s);
    }

    static void think(ServerLevel level, Mob mob, WorkerData d, WorkTable.Spec spec, Order.Card card) {
        Plot p = d.task instanceof Plot plot && plot.card.equals(card) ? plot : null;
        long now = level.getGameTime();
        if (p == null) {
            forget(mob);
            p = new Plot(card);
            p.lastThink = now;
            d.task = p;
        }
        int since = (int) Mth.clamp(now - p.lastThink, 0, 200);
        p.lastThink = now;
        p.surveyed += since;
        while (p.surveyed >= SURVEY_TASK) {
            p.surveyed -= SURVEY_TASK;
            Jobs.taskDone(mob);
        }
        AABB box = Jobs.box(d);
        float pace = Jobs.pace(mob, spec, WorkTable.SURVEY);
        // a dig under way: it holds still until it has risen
        if (p.digging) {
            if (mob instanceof Sniffer s && SnifferDig.digging(s)) {
                WorkerPaths.stop(mob);
                Jobs.working(d);
                return;
            }
            p.digging = false;
        }
        if (p.root != null) {
            root(level, mob, d, p);
            return;
        }
        if (now < p.retryAt) return;
        // a find goes to the Drop-Off before anything else
        if (d.carrying()) {
            deliver(level, mob, d, p, pace, box);
            return;
        }
        if (now < d.surveyReady) {
            amble(level, mob, d, p, pace, box, now);
            return;
        }
        dig(level, mob, d, p, pace, box, now);
    }

    /** Between digs: an amble about the area, a point every 10 to 20 seconds. */
    private static void amble(ServerLevel level, Mob mob, WorkerData d, Plot p, float pace, AABB box, long now) {
        Jobs.working(d);
        if (p.amble != null && !Jobs.arrived(mob, p.amble) && !p.walk.gaveUp) {
            Jobs.walk(mob, d, p.walk, p.amble, p.amble, pace * 0.6, box);
            return;
        }
        if (p.amble != null) {
            p.amble = null;
            p.ambleUntil = now + AMBLE + mob.getRandom().nextInt(AMBLE);
            WorkerPaths.stop(mob);
        }
        if (now < p.ambleUntil) return;
        Order.Area a = p.card.order().areas().isEmpty() ? null : p.card.order().areas().get(0);
        AABB beat = a == null ? box : a.box().intersect(box);
        p.amble = Security.patrolPoint(level, mob, beat, box);
        p.walk.reset();
        if (p.amble == null) p.ambleUntil = now + AMBLE;
    }

    /** The cooldown is over: to fresh ground, nose down. */
    private static void dig(ServerLevel level, Mob mob, WorkerData d, Plot p, float pace, AABB box, long now) {
        Order o = p.card.order();
        BlockPos clock = d.clock.pos();
        if (p.target == null || !fresh(level, mob, o, clock, p.target) || p.walk.gaveUp) {
            if (p.target != null) {
                // that spot is no good after all (dug by another, or no way there): another, after a moment
                p.skip.add(p.target);
                p.rescanAt = now + RETRY;
            }
            p.target = null;
            if (now < p.rescanAt) return;
            if (!choose(level, mob, o, clock, p, box)) {
                p.skip.clear();
                p.rescanAt = now + RESCAN;
                Jobs.working(d);
                say(mob, d, "survey_done");
                return;
            }
        }
        Jobs.working(d);
        if (!Jobs.walk(mob, d, p.walk, p.stand, p.stand, pace, box)) return;
        // there: the nose turned to fresh soil, the bearing to the target first, then round by eighths
        WorkerPaths.stop(mob);
        double dx = p.target.getX() + 0.5 - mob.getX(), dz = p.target.getZ() + 0.5 - mob.getZ();
        float bearing = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        for (int k = 0; k < 8; k++) {
            float yaw = bearing + (k % 2 == 0 ? 1 : -1) * ((k + 1) / 2) * 45f;
            BlockPos spot = noseAt(mob, yaw);
            if (!fresh(level, mob, o, clock, spot)) continue;
            mob.setYRot(yaw);
            mob.setYBodyRot(yaw);
            mob.setYHeadRot(yaw);
            mob.setXRot(0);
            if (start(level, mob, d, p, spot)) return;
        }
        // no heading from here puts fresh soil under its nose: another spot, after a moment
        p.skip.add(p.target);
        p.target = null;
        p.rescanAt = now + RETRY;
    }

    /** The nearest fresh spot with room to stand at nose's length from it; false: none in the area. */
    private static boolean choose(ServerLevel level, Mob mob, Order o, BlockPos clock, Plot p, AABB box) {
        int reach = (int) Math.round(nose(mob));
        BlockPos best = null, bestStand = null;
        double bestD = Double.MAX_VALUE;
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (Order.Area a : o.areas()) {
            if (!WorkerPaths.loaded(level, a.a()) || !WorkerPaths.loaded(level, a.b())) continue;
            BlockPos lo = a.min(), hi = a.max();
            for (int x = lo.getX(); x <= hi.getX(); x++) {
                for (int z = lo.getZ(); z <= hi.getZ(); z++) {
                    for (int y = lo.getY() - 1; y <= hi.getY() + 2; y++) {
                        q.set(x, y, z);
                        scanned++;
                        double dist = mob.distanceToSqr(Vec3.atCenterOf(q));
                        if (dist >= bestD || p.skip.contains(q) || !fresh(level, mob, o, clock, q)) continue;
                        // room above it for the nose, and somewhere to stand at its length
                        if (!level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty()) continue;
                        BlockPos stand = standFor(level, mob, q.immutable(), reach, box);
                        if (stand == null) continue;
                        best = q.immutable();
                        bestStand = stand;
                        bestD = dist;
                    }
                }
            }
        }
        if (best == null) return false;
        p.aim(best, bestStand);
        return true;
    }

    /** Where to stand to dig at {@code at}: {@code reach} blocks off it on the level above, nearest the digger first. */
    private static BlockPos standFor(ServerLevel level, Mob mob, BlockPos at, int reach, AABB box) {
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos s = at.above().relative(dir, Math.max(1, reach));
            if (!WorkerPaths.loaded(level, s) || !box.contains(Vec3.atCenterOf(s)) || !Jobs.standable(level, s)) continue;
            double dist = mob.distanceToSqr(Vec3.atBottomCenterOf(s));
            if (dist < bestD) {
                bestD = dist;
                best = s;
            }
        }
        return best;
    }

    /** Starts the dig at the block under the nose; false if it would not start. */
    private static boolean start(ServerLevel level, Mob mob, WorkerData d, Plot p, BlockPos spot) {
        if (mob instanceof Sniffer s) {
            String why = SnifferDig.start(s, new Finds(d, p));
            if (why != null) return false;
            p.digging = true;
        } else {
            // the pig roots: nose down at the spot, the find at 6 seconds, up again at 8
            p.root = spot.immutable();
            p.rootStart = level.getGameTime();
            p.rootPaid = false;
            WorkerPaths.stop(mob);
        }
        p.target = null;
        p.skip.clear();
        ServerPlayer boss = employer(level, d);
        if (boss != null) Memos.send(boss, Memos.Memo.SURVEYING);
        return true;
    }

    /** A sniffer's dig, heard from {@link SnifferDig}: its finds into the carry, the cooldown from the find. */
    private record Finds(WorkerData d, Plot p) implements SnifferDig.Listener {
        @Override
        public void found(Sniffer sniffer, List<ItemEntity> finds) {
            boolean any = false;
            for (ItemEntity item : finds) {
                if (!item.isAlive()) continue;
                Farming.carry(sniffer, d, item.getItem().copy());
                item.discard();
                any = true;
            }
            d.surveyReady = sniffer.level().getGameTime() + cooldown(sniffer);
            if (any) {
                p.finds++;
                Jobs.showCarry(sniffer, d);
            }
        }

        @Override
        public void done(Sniffer sniffer, boolean completed) {
            p.digging = false;
        }
    }

    /** The pig's rooting, a think at a time: the snout at the spot, the soil kicked up, the find at 6 seconds. */
    private static void root(ServerLevel level, Mob mob, WorkerData d, Plot p) {
        long age = level.getGameTime() - p.rootStart;
        BlockPos spot = p.root;
        WorkerPaths.stop(mob);
        Jobs.working(d);
        double dx = spot.getX() + 0.5 - mob.getX(), dz = spot.getZ() + 0.5 - mob.getZ();
        if (dx * dx + dz * dz > 1e-4) {
            float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
            mob.setYRot(yaw);
            mob.setYBodyRot(yaw);
            mob.setYHeadRot(yaw);
        }
        BlockState soil = level.getBlockState(spot);
        if (!mob.onGround() || mob.isInWater() || !SnifferDig.soil(soil)) {
            p.root = null;
            return;
        }
        if (age < SnifferDig.SEED_AT) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, soil), spot.getX() + 0.5, spot.getY() + 1.05, spot.getZ() + 0.5,
                    6, 0.2, 0.05, 0.2, 0.05);
            level.playSound(null, spot, soil.getSoundType(level, spot, mob).getHitSound(), SoundSource.NEUTRAL, 0.5f, 0.6f);
            // 0.8.2: the root reads on film: the jar on the collar dips with each stroke and the soil bursts up
            com.coolfreeze23.headinajar.fx.Fx.send(level, com.coolfreeze23.headinajar.fx.Fx.of(com.coolfreeze23.headinajar.fx.Fx.ROOT,
                    Vec3.atBottomCenterOf(spot.above()), null, mob.getId(), -1, (float) (age / 10)));
            return;
        }
        if (!p.rootPaid) {
            p.rootPaid = true;
            Vec3 snout = Vec3.atBottomCenterOf(spot.above());
            LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, snout)
                    .withParameter(LootContextParams.THIS_ENTITY, mob).create(LootContextParamSets.GIFT);
            List<ItemStack> got = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.SNIFFER_DIGGING).getRandomItems(params);
            for (ItemStack s : got) Farming.carry(mob, d, s);
            remember(mob, spot);
            boolean doubled = cooldown(mob) == TRUFFLE_COOLDOWN;
            d.surveyReady = level.getGameTime() + cooldown(mob);
            level.playSound(null, spot, SoundEvents.SNIFFER_DROP_SEED, SoundSource.NEUTRAL, 1, 1.2f);
            if (!got.isEmpty()) {
                p.finds++;
                Jobs.showCarry(mob, d);
                ServerPlayer boss = employer(level, d);
                if (boss != null) {
                    Advance.grant(boss, "truffle_season");
                    if (doubled) Secondment.remark(boss, Secondment.TRUFFLE);
                }
            }
        }
        if (age >= SnifferDig.DIG_TICKS) p.root = null;
    }

    /** The finds to the Drop-Off; each dig's finds delivered is a task. */
    private static void deliver(ServerLevel level, Mob mob, WorkerData d, Plot p, float pace, AABB box) {
        long now = level.getGameTime();
        ItemStack load = d.carried.get(0);
        if (p.dest == null) {
            for (Order.Stop s : p.card.order().destinations(load, false)) {
                if (Hauling.room(level, s, load) > 0) {
                    p.dest = s;
                    break;
                }
            }
            if (p.dest == null) {
                Jobs.held(mob, d, p.card.order().destinations(load, false).isEmpty() ? "cant_get_there" : "drop_off_full");
                p.retryAt = now + Jobs.RETRY_TICKS;
                return;
            }
            p.stand = null;
            p.walk.reset();
            p.readyAt = 0;
        }
        Order.Stop dest = p.dest;
        if (p.stand == null) p.stand = Jobs.standBy(level, mob, dest.pos(), box);
        if (!Jobs.walk(mob, d, p.walk, dest.pos(), p.stand, pace, box)) {
            if (p.walk.gaveUp) {
                Jobs.held(mob, d, "cant_get_there");
                p.dest = null;
                p.retryAt = now + Jobs.RETRY_TICKS;
            }
            return;
        }
        if (p.readyAt == 0) {
            p.readyAt = now + Jobs.actionTicks(pace);
            return;
        }
        if (now < p.readyAt) return;
        p.readyAt = 0;
        IItemHandler into = Jobs.handler(level, dest);
        if (into == null || Jobs.catOn(level, dest.pos())) {
            Jobs.held(mob, d, into == null ? "cant_get_there" : "cat_on_chest");
            p.dest = null;
            p.retryAt = now + Jobs.RETRY_TICKS;
            return;
        }
        for (int i = 0; i < d.carried.size(); i++) {
            ItemStack s = d.carried.get(i);
            if (!dest.accepts(s) && !dest.everythingElse()) continue;
            ItemStack rest = ItemHandlerHelper.insertItemStacked(into, s.copy(), false);
            if (rest.isEmpty()) d.carried.remove(i--);
            else d.carried.set(i, rest);
        }
        mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        p.dest = null;
        p.stand = null;
        p.walk.reset();
        if (!d.carrying()) {
            WorkerLooks.changed(mob);
            Jobs.working(d);
            ServerPlayer boss = employer(level, d);
            for (; p.finds > 0; p.finds--) Jobs.taskDone(mob);
            if (boss != null) Advance.grant(boss, "field_work");
            HISTORY.add(now + " " + mob.getUUID() + " delivered");
            if (HISTORY.size() > 256) HISTORY.remove(0);
        }
    }

    /** What the surveys did, for tests (newest last). */
    public static final List<String> HISTORY = new ArrayList<>();

    private static ServerPlayer employer(ServerLevel level, WorkerData d) {
        UUID id = d.employer;
        return id == null ? null : level.getServer().getPlayerList().getPlayer(id);
    }

    /**
     * A floating line over the worker ({@code staff.headinajar.say.<key>}), with its English beside the key so an older
     * game reads it; at most one each {@code Workforce.SAY_TICKS}, as the brain's own lines.
     */
    static void say(Mob mob, WorkerData d, String key) {
        long now = mob.level().getGameTime();
        if (now - d.lastSaid < Workforce.SAY_TICKS) return;
        d.lastSaid = now;
        Workforce.sayNow(mob, Lines.of("staff.headinajar.say." + key));
    }

    /** Blocks the area scans read, since the last read; then resets (the cost bench). */
    public static long readScanned() {
        long n = scanned;
        scanned = 0;
        return n;
    }
}
