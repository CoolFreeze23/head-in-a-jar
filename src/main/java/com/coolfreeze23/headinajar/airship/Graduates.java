package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffRegister;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.SiteIndex;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.3, the Graduate Scheme (3.5) and the ghastling's side of Grief to Joy (3.4). A ghastling born on company
 * premises (out of a Life Support Cradle, out of a dried ghast made of company tears, or out of one placed on its
 * placer's site) gets a staff number and a file at once, status Work Experience: not employed, not paid, not carded.
 * Its file reads where it came from ("Hydrated day 14, from the tears of Gerald (Ghast).").
 * <p>
 * <b>Shadowing.</b> Vanilla's ghastling follows temptation first, then the nearest visible player, then the nearest
 * adult in {@code #minecraft:followable_friendly_mobs} it can see (26.2 {@code HappyGhastAi}; the supplier's 1.21.1
 * copy keeps the order and the tag, with a range of 5 to 16 where 26.2 has 3 to 16). So while no player is in its sight
 * it follows the nearest adult on that list. Every {@value #CHECK} ticks of its childhood the company counts, without
 * reading its brain, who that adult is: the same test vanilla's sensors make (within 16, in sight, not a spectator; the
 * nearest grown creature of the tag it can see). A count is kept for each worker it was beside; a check with a player
 * in sight counts for nobody. Grown up, a ghastling that spent at least half its childhood ({@value #NEEDED} ticks)
 * beside one worker has learned that worker's job: it is on its file ("Shadowed Bessie (Cow), Farming"), and hired with
 * a Lanyard within a day ({@code Hatchery.GRACE}) it joins as an Associate (0.8.2's start for anything hatched on site)
 * and can do that job as well as its own. Zombies and golems are not on the list, so a ghastling beside a zombie in a
 * Hard Hat and a villager follows the villager.
 * <p>
 * The count lives on the ghastling ({@code headinajar_graduate} in its saved data); the level keeps the numbers of the
 * ghastlings it still looks in on ({@code headinajar_graduates}). Nothing here runs without the supplier: there is no
 * ghastling to file.
 */
public final class Graduates {
    /** How often a level looks in on its graduates (ticks). */
    public static final int CHECK = 100;
    /** A childhood in ticks (vanilla's baby age), and the part of it a graduate must spend beside one worker. */
    public static final int CHILDHOOD = 24000, NEEDED = CHILDHOOD / 2;
    /** Vanilla's sensor reach (16), and how near a ghastling must be to a head for the head to have a visitor. */
    public static final double SIGHT = 16, VISITOR = 8;
    /** The ghastling's saved record. */
    public static final String TAG = "headinajar_graduate";
    /** The tag of creatures a ghastling follows (vanilla's, by id: empty in a game without the supplier). */
    public static final TagKey<EntityType<?>> FOLLOWABLE = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.withDefaultNamespace("followable_friendly_mobs"));
    /** Vanilla's sensors' test for "in sight" ({@code Sensor.TARGET_CONDITIONS}). */
    private static final TargetingConditions IN_SIGHT = TargetingConditions.forNonCombat().range(SIGHT);

    /** Tests: every ghastling given a file ("number:how"), newest last; every graduate that learned a job. */
    public static final List<String> BORN = new CopyOnWriteArrayList<>(), LEARNED = new CopyOnWriteArrayList<>();

    private Graduates() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Graduates::joined);
        NeoForge.EVENT_BUS.addListener(Graduates::left);
        NeoForge.EVENT_BUS.addListener(Graduates::tick);
    }

    static boolean onSite(ServerLevel level, BlockPos pos, UUID owner) {
        return !SiteIndex.get(level).around(pos, owner).isEmpty();
    }

    // --- born -------------------------------------------------------------------------------------------------------

    /** A baby happy ghast joins the level where a marked dried ghast stood (vanilla puts it at the block's bottom centre). */
    static void joined(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof AgeableMob baby)) return;
        if (baby.hasData(ModRegistry.STAFF) && baby.getPersistentData().contains(TAG)) {
            StaffFile f = Staff.of(baby);
            if (f != null && f.career.hatched >= 0 && f.career.grown == -1) Nursery.of(level).in(baby.getUUID(), true);
            return;
        }
        if (event.loadedFromDisk() || !Airship.isGhastling(baby)) return;
        BlockPos pos = baby.blockPosition();
        Vec3 foot = Vec3.atBottomCenterOf(pos);
        if (Math.abs(baby.getX() - foot.x) > 1e-3 || Math.abs(baby.getY() - foot.y) > 1e-3 || Math.abs(baby.getZ() - foot.z) > 1e-3) return;
        Tears.Mark m = Tears.markAt(level, pos);
        if (m == null || Airship.driedGhast().map(b -> level.getBlockState(pos).is(b)).orElse(false)) return;
        Tears.take(level, pos);
        // a dried ghast of company tears is always entered in the register; a plain one only on its placer's site
        if (m.donation() == null && !onSite(level, pos, m.placer())) return;
        born(level, baby, m.donation(), m.placer(), m.placerName(), "hydrated");
    }

    /**
     * A ghastling born on company premises: a number, a file on Work Experience, its employer whoever placed or
     * admitted the dried ghast, its history ({@code how} is {@code hydrated} or {@code cradle}), and its donor's
     * Counsellor told at its next dawn. Returns the file, or null if it already had one.
     */
    @Nullable
    public static StaffFile born(ServerLevel level, Mob baby, @Nullable Tears.Donation donation, UUID employer, String employerName, String how) {
        if (Staff.of(baby) != null) return null;
        long day = Staff.day(level);
        StaffFile f = new StaffFile();
        f.number = StaffRegister.get(level.getServer()).take();
        f.species = BuiltInRegistries.ENTITY_TYPE.getKey(baby.getType()).toString();
        f.nameIndex = level.random.nextInt(Staff.NAMES);
        f.joined = day;
        f.employer = employer;
        f.employerName = employerName == null ? "" : employerName;
        f.career.hatched = level.getGameTime();
        f.note(how, day, donation == null ? "" : json(level, donation.from()));
        baby.setData(ModRegistry.STAFF, f);
        CompoundTag record = new CompoundTag();
        if (donation != null) record.put("donation", donation.save());
        baby.getPersistentData().put(TAG, record);
        Nursery.of(level).in(baby.getUUID(), true);
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) BORN.add(Staff.number(f.number) + ":" + how);
        if (donation != null && TearDonor.COUNSELLOR.equals(donation.donor().kind())) Tears.owed(level, donation.donor().number(), f.number, false);
        ServerPlayer boss = level.getServer().getPlayerList().getPlayer(employer);
        if (boss != null) {
            Staff.numbered(boss, f);
            Memos.send(boss, Memos.Memo.GRADUATE_BORN);
            if (donation != null) Memos.send(boss, Memos.Memo.HYDRATED, donation.donor().who());
        }
        return f;
    }

    /** A component as a history line's argument (read back by {@link #fromJson}). */
    static String json(ServerLevel level, Component c) {
        return Component.Serializer.toJson(c, level.registryAccess());
    }

    /** A history line's argument as a component ({@code Staff.line}). */
    public static Component fromJson(String arg) {
        if (arg == null || arg.isEmpty()) return Component.empty();
        try {
            Component c = Component.Serializer.fromJson(arg, net.minecraft.core.RegistryAccess.EMPTY);
            return c == null ? Component.literal(arg) : c;
        } catch (RuntimeException e) {
            return Component.literal(arg);
        }
    }

    // --- the nursery: shadowing and growing up ----------------------------------------------------------------------

    static void left(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof AgeableMob baby)
                || !baby.hasData(ModRegistry.STAFF) || !baby.getPersistentData().contains(TAG)) return;
        Nursery n = Nursery.of(level);
        n.active.remove(baby.getUUID());
        Entity.RemovalReason reason = baby.getRemovalReason();
        if (reason != null && (reason.shouldDestroy() || reason == Entity.RemovalReason.CHANGED_DIMENSION)) n.in(baby.getUUID(), false);
    }

    /** Every {@value #CHECK} ticks a level looks in on its loaded graduates. */
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % CHECK != 0) return;
        Nursery n = Nursery.of(level);
        if (n.active.isEmpty()) return;
        for (UUID id : List.copyOf(n.active)) {
            Entity e = level.getEntity(id);
            if (e == null) {
                n.active.remove(id);
                continue;
            }
            if (!(e instanceof AgeableMob young) || !young.isAlive()) {
                n.in(id, false);
                continue;
            }
            if (young.isBaby()) look(level, young);
            else {
                grewUp(level, young);
                n.in(id, false);
            }
        }
    }

    /** What one look saw: a player in the ghastling's sight (it follows them), an adult it can follow, or nobody. */
    public enum Seen { PLAYER, ADULT, NOBODY }

    /** Whether a player (not a spectator) is in this ghastling's sight, as vanilla's player sensor sees it. */
    public static boolean playerInSight(ServerLevel level, LivingEntity ghastling) {
        for (Player p : level.players()) {
            if (p.isSpectator() || !ghastling.closerThan(p, SIGHT)) continue;
            if (IN_SIGHT.test(ghastling, p)) return true;
        }
        return false;
    }

    /** The nearest grown creature of {@link #FOLLOWABLE} this ghastling can see, or null. */
    @Nullable
    public static LivingEntity nearestAdult(ServerLevel level, LivingEntity ghastling) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, ghastling.getBoundingBox().inflate(SIGHT, SIGHT, SIGHT),
                e -> e != ghastling && e.isAlive() && !e.isBaby() && e.getType().is(FOLLOWABLE))) {
            double d = e.distanceToSqr(ghastling);
            if (d < bestD && IN_SIGHT.test(ghastling, e)) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    /**
     * One look in on a ghastling (every {@value #CHECK} ticks while it is small; tests call it directly): with no player
     * in sight, the worker it is following, if it follows one, gets a count, with the job it is doing. Returns what it
     * saw.
     */
    public static Seen look(ServerLevel level, LivingEntity ghastling) {
        CompoundTag r = record(ghastling);
        r.putInt("checks", r.getInt("checks") + 1);
        if (playerInSight(level, ghastling)) {
            r.putInt("player", r.getInt("player") + 1);
            save(ghastling, r);
            return Seen.PLAYER;
        }
        LivingEntity adult = nearestAdult(level, ghastling);
        if (!(adult instanceof Mob worker) || !Workforce.isWorker(worker)) {
            save(ghastling, r);
            return adult == null ? Seen.NOBODY : Seen.ADULT;
        }
        WorkerData d = Workforce.data(worker);
        String job = d == null ? null : Order.jobOf(level, d);
        if (job != null) {
            String key = worker.getUUID().toString();
            CompoundTag with = r.getCompound("with");
            int had = with.getInt(key);
            with.putInt(key, had + 1);
            r.put("with", with);
            CompoundTag jobs = r.getCompound("jobs");
            jobs.putString(key, job);
            r.put("jobs", jobs);
            CompoundTag who = r.getCompound("who");
            who.putString(key, json(level, mentorName(worker)));
            r.put("who", who);
            if (had == 0) {
                StaffFile f = Staff.of(ghastling);
                ServerPlayer boss = f == null || f.employer == null ? null : level.getServer().getPlayerList().getPlayer(f.employer);
                if (boss != null) Memos.send(boss, Memos.Memo.SHADOWING);
            }
        }
        save(ghastling, r);
        return Seen.ADULT;
    }

    /** "Bessie (Cow)": a worker's name and kind, as a graduate's file says it. */
    static Component mentorName(Mob worker) {
        return Lines.of("staff.headinajar.donor.named", Workforce.name(worker), worker.getType().getDescription());
    }

    /** How many counts a ghastling has beside a worker (by its id), for tests and the Jade line. */
    public static int with(Entity ghastling, UUID worker) {
        return record(ghastling).getCompound("with").getInt(worker.toString());
    }

    /** How many checks with a player in sight a ghastling has had (they count for nobody). */
    public static int withPlayer(Entity ghastling) {
        return record(ghastling).getInt("player");
    }

    /** The worker a ghastling has spent most of its childhood beside so far (its id), or null. */
    @Nullable
    public static String mentor(Entity ghastling) {
        CompoundTag with = record(ghastling).getCompound("with");
        String best = null;
        for (String k : with.getAllKeys()) if (best == null || with.getInt(k) > with.getInt(best)) best = k;
        return best;
    }

    /** The name of the worker a ghastling is shadowing most (its file's argument), or null. */
    @Nullable
    public static String mentorJson(Entity ghastling) {
        String m = mentor(ghastling);
        return m == null ? null : record(ghastling).getCompound("who").getString(m);
    }

    static CompoundTag record(Entity e) {
        return e.getPersistentData().getCompound(TAG);
    }

    static void save(Entity e, CompoundTag r) {
        e.getPersistentData().put(TAG, r);
    }

    /**
     * A graduate has grown up: the time goes on its file, it has learned the job of the worker it spent most of its
     * childhood beside (at least {@value #NEEDED} ticks), its donor's Counsellor is owed its joy, and its employer is
     * told it may now be hired.
     */
    public static void grewUp(ServerLevel level, Mob mob) {
        StaffFile f = Staff.of(mob);
        if (f == null || f.career.hatched < 0 || f.career.grown != -1) return;
        Nursery.of(level).in(mob.getUUID(), false);
        f.career.grown = level.getGameTime();
        CompoundTag r = record(mob);
        String best = mentor(mob);
        if (best != null && r.getCompound("with").getInt(best) * CHECK >= NEEDED) {
            String job = r.getCompound("jobs").getString(best);
            String who = r.getCompound("who").getString(best);
            if (!job.isEmpty()) {
                f.career.shadowed = job;
                f.career.mentor = who;
                f.note("shadowed", Staff.day(level), job + "\n" + who);
                if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) LEARNED.add(Staff.number(f.number) + ":" + job);
            }
        }
        mob.setData(ModRegistry.STAFF, f);
        Tears.Donation d = Tears.Donation.load(r.getCompound("donation"));
        ServerPlayer boss = f.employer == null ? null : level.getServer().getPlayerList().getPlayer(f.employer);
        if (d != null && TearDonor.COUNSELLOR.equals(d.donor().kind())) {
            Tears.owed(level, d.donor().number(), f.number, true);
            // raised to adulthood from tears all cried by one Grief Counsellor
            if (d.pure() && d.donor().number() > 0 && boss != null) Advance.grant(boss, "turning_that_frown");
        }
        if (boss != null) boss.sendSystemMessage(Lines.of("staff.headinajar.graduate.grown", Staff.number(f.number)).withStyle(ChatFormatting.GRAY));
    }

    /**
     * Hired (the Lanyard, after {@code Hatchery.hired}, which makes it an Associate when it is hired within a day of
     * growing up): a graduate that learned a job keeps it only then, with the advancement and the line; later, it has
     * forgotten.
     */
    public static void hired(ServerPlayer player, Mob mob, @Nullable StaffFile f, boolean fresh) {
        if (f == null || !fresh || f.career.shadowed == null || f.career.shadowed.isEmpty()) return;
        if (Grades.of(f) != Grades.ASSOCIATE || f.career.grown < 0 || player.serverLevel().getGameTime() - f.career.grown > com.coolfreeze23.headinajar.heritage.Hatchery.GRACE) {
            f.career.shadowed = "";
            f.career.mentor = "";
            mob.setData(ModRegistry.STAFF, f);
            return;
        }
        Advance.grant(player, "graduate_scheme");
        player.displayClientMessage(Lines.of("message.headinajar.graduate.hired", fromJson(f.career.mentor),
                Lines.of("staff.headinajar.job." + f.career.shadowed)), true);
    }

    /**
     * What a creature can do at work: its own row, and a job it learned shadowing (at its normal pace) when the row
     * lacks it and has no refusal of its own for it. Called by {@code WorkTable.of}.
     */
    @Nullable
    public static WorkTable.Spec learned(Mob mob, @Nullable WorkTable.Spec spec) {
        if (spec == null || !mob.hasData(ModRegistry.STAFF)) return spec;
        StaffFile f = mob.getData(ModRegistry.STAFF);
        String job = f.career.shadowed;
        if (job == null || job.isEmpty() || spec.can(job) || spec.cannot().containsKey(job) || !WorkTable.JOBS.contains(job)) return spec;
        Map<String, Float> jobs = new HashMap<>(spec.jobs());
        jobs.put(job, 1f);
        return new WorkTable.Spec(spec.hire(), Map.copyOf(jobs), spec.cannot(), spec.shift(), spec.carry(), spec.carryItems(), spec.hands(), spec.walk(),
                spec.move(), spec.attack(), spec.melee(), spec.quirks(), spec.card(), spec.water(), spec.professions());
    }

    // --- visitors ---------------------------------------------------------------------------------------------------

    /**
     * A plinth head's dawn: a ghastling within {@value #VISITOR} that it can see is a visitor (+1, however many come):
     * "A visitor. How lovely." Returns whether it had one.
     */
    public static boolean visitors(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head, StaffFile f) {
        if (f == null) return false;
        Vec3 at = Vec3.atCenterOf(pos);
        var box = new net.minecraft.world.phys.AABB(pos).inflate(VISITOR);
        List<Mob> young = level.getEntitiesOfClass(Mob.class, box, m -> m.isAlive() && Airship.isGhastling(m) && m.distanceToSqr(at) <= VISITOR * VISITOR
                && sees(level, pos, at, m));
        if (young.isEmpty()) return false;
        StaffBlocks.adjust(f, 1);
        com.coolfreeze23.headinajar.block.HeadSpeak.say(head, null, Lines.of(level.random.nextInt(3) == 0 ? "desk.headinajar.visitor.grow" : "desk.headinajar.visitor"), null);
        return true;
    }

    /** Whether the head at {@code pos} can see a creature: nothing between the outside of its own jar and the creature's eyes. */
    static boolean sees(ServerLevel level, BlockPos pos, Vec3 centre, Mob m) {
        Vec3 eye = m.getEyePosition();
        Vec3 from = centre.add(eye.subtract(centre).normalize().scale(0.9));
        var hit = level.clip(new net.minecraft.world.level.ClipContext(from, eye, net.minecraft.world.level.ClipContext.Block.VISUAL,
                net.minecraft.world.level.ClipContext.Fluid.NONE, m));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    // --- saved ------------------------------------------------------------------------------------------------------

    /** The graduates a level still looks in on (not yet grown). */
    static final class Nursery extends SavedData {
        private static final String NAME = "headinajar_graduates";
        final Set<UUID> young = new LinkedHashSet<>();
        // Only currently loaded candidates need mentoring checks. The tag travels with the mob.
        final Set<UUID> active = new LinkedHashSet<>();

        static Nursery of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Nursery::new, Nursery::load, null), NAME);
        }

        void in(UUID id, boolean in) {
            if (in) active.add(id);
            else active.remove(id);
            if (in ? young.add(id) : young.remove(id)) setDirty();
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            for (UUID id : young) list.add(NbtUtils.createUUID(id));
            tag.put("young", list);
            return tag;
        }

        static Nursery load(CompoundTag tag, HolderLookup.Provider registries) {
            Nursery n = new Nursery();
            for (Tag t : tag.getList("young", Tag.TAG_INT_ARRAY)) n.young.add(NbtUtils.loadUUID(t));
            return n;
        }
    }

    /** Whether a ghastling is one this level looks in on (tests). */
    public static boolean inNursery(ServerLevel level, UUID id) {
        return Nursery.of(level).young.contains(id);
    }

    /** Puts a ghastling in the nursery (tests that file one by hand). */
    public static void nurse(ServerLevel level, UUID id) {
        Nursery.of(level).in(id, true);
    }
}
