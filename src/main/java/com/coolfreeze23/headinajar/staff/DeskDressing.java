package com.coolfreeze23.headinajar.staff;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.HeadDonor;
import com.coolfreeze23.headinajar.block.HeadSpeak;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.entity.ShellEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.staff.second.Secondees;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.WorkerLooks;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiPredicate;

/**
 * Desk Dressing (0.8.2): everything placed near a member of staff that changes its dawn morale, as one family with one
 * cap. At a dawn the dressing's bonuses together give at most {@link #CAP}; its penalties are never capped. A plinth head
 * reads what is round its plinth; a site's staff read what is round their Time Clock.
 * <ul>
 * <li><b>Family Photos</b>: a decorated pot within {@link #PHOTO_REACH} with a sherd picturing the head's kind, +3 (one
 * photo a head), and the head looks at it now and then; a Heartbreak sherd overrides, -3; a photo shattered (vanilla's
 * two ways: a tool in {@code #breaks_decorated_pots} without Silk Touch, or a projectile that may break it) costs the
 * head it was a photo for 10 at once.</li>
 * <li><b>Office Plants</b>: a potted plant within {@link #PLANT_REACH} of a head or a Time Clock, +2; a potted
 * torchflower ({@code headinajar:dressing/ancient}) +4 instead; a potted dead bush ({@code dressing/dead}) -2.</li>
 * <li><b>The brush</b>: brushing a placed staff head (or a seconded head on its collar) dusts it, +2 at the next dawn,
 * once a day.</li>
 * <li><b>The buttonhole</b>: a small flower on your own living Team Lead, worn on its lanyard until the next dawn, +5.</li>
 * <li><b>By id</b> (block tags whose entries are optional, so they are empty without the supplier): a firefly bush
 * within {@link #FIREFLY_REACH} of a Time Clock that showed its fireflies (brightness 13 or less) during the Night shift,
 * +2 to the Night shift; a potted open eyeblossom within {@link #WATCH_HEAD} of a plinth or {@link #WATCH_CLOCK} of a
 * Time Clock watches its staff: they work {@link #WATCHED_SPEED} times as fast while it is open (not dressing, never
 * capped) and lose 3 at the next dawn; dressed cinnabar within {@link #CINNABAR_REACH}, +2 for a Board head or a Team
 * Lead ("Befitting."); raw or potent sulfur within {@link #SULFUR_REACH}, -2, or +2 for a sulfur cube.</li>
 * </ul>
 * Nothing here is synced but two things older games ignore: the head's photo spot (a new key in the plinth's update tag)
 * and the buttonhole's flower (new bits in the worker's look).
 */
public final class DeskDressing {
    /** The most the dressing's bonuses together give at one dawn. */
    public static final int CAP = 5;
    public static final int SHATTERED = -10;
    /** Reaches, in blocks from block centre to block centre. */
    public static final int PHOTO_REACH = 4, PLANT_REACH = 4, WATCH_HEAD = 2, WATCH_CLOCK = 8, FIREFLY_REACH = 8, CINNABAR_REACH = 4,
            SULFUR_REACH = 4;
    /** The firefly bush shows its fireflies at this brightness or less (vanilla's {@code FireflyBushBlock}). */
    public static final int FIREFLY_BRIGHTNESS = 13;
    /** Watched by an open eyeblossom, staff work this much faster. */
    public static final float WATCHED_SPEED = 1.2f;
    /** How often a head or a clock looks round for an open eyeblossom and fireflies, and how often a head looks for its photo. */
    public static final int SAMPLE_TICKS = 100, LOOK_TICKS = 200;

    public static final TagKey<Block> ANCIENT = tag("ancient"), DEAD = tag("dead"), WATCHING = tag("watching"), FIREFLIES = tag("fireflies"),
            BEFITTING = tag("befitting"), SMELLS = tag("smells");
    public static final TagKey<EntityType<?>> SMELLS_OF_HOME = TagKey.create(Registries.ENTITY_TYPE, HeadInAJar.id("dressing/smells_of_home"));

    /** Saved on a plinth head's desk ({@link JarredHeadBlockEntity#dressing()}), on a worker, and on a clock. */
    static final String DUSTED = "Dusted", DUSTED_DAY = "DustedDay", WATCHED = "Watched";
    public static final String MOB_DUSTED = "headinajar_dusted", MOB_DUSTED_DAY = "headinajar_dusted_day", BUTTONHOLE = "headinajar_buttonhole",
            CLOCK_WATCHED = "headinajar_watched", CLOCK_FIREFLIES = "headinajar_fireflies";

    /** One row of the family, and what it gives at a dawn. */
    public enum Row {
        PHOTO(3), PLANT(2), ANCIENT(4), DUSTED(2), BUTTONHOLE(5), FIREFLIES(2), BEFITTING(2), HOME(2),
        HEARTBREAK(-3), DEAD(-2), WATCHED(-3), SMELLS(-2);

        public final int value;

        Row(int value) {
            this.value = value;
        }

        public boolean bonus() {
            return value > 0;
        }

        /** The line's key under {@code message.headinajar.dressing.}. */
        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** The line said at a dawn, the first of these that applies: penalties, then the cap, then the bonuses with lines. */
    private static final Row[] PENALTY_LINES = {Row.HEARTBREAK, Row.WATCHED, Row.DEAD, Row.SMELLS};
    private static final Row[] BONUS_LINES = {Row.HOME, Row.BEFITTING, Row.FIREFLIES, Row.ANCIENT};

    /** One dawn's dressing: the rows that apply, and the rule. */
    public record Dawn(Set<Row> rows) {
        public static final Dawn NONE = new Dawn(Set.of());

        /** The bonuses before the cap. */
        public int bonuses() {
            return rows.stream().filter(Row::bonus).mapToInt(r -> r.value).sum();
        }

        /** The bonuses after the cap: at most {@link #CAP}. */
        public int bonus() {
            return Math.min(CAP, bonuses());
        }

        /** The penalties, in full. */
        public int penalty() {
            return rows.stream().filter(r -> !r.bonus()).mapToInt(r -> r.value).sum();
        }

        /** What morale moves by at this dawn: the capped bonuses and the penalties in full. */
        public int total() {
            return bonus() + penalty();
        }

        public boolean capped() {
            return bonuses() > CAP;
        }

        public boolean has(Row row) {
            return rows.contains(row);
        }

        /** The key of the line said for it (under {@code message.headinajar.dressing.}), or null for none. */
        public String line() {
            for (Row r : PENALTY_LINES) if (rows.contains(r)) return r.key();
            if (capped()) return "capped";
            for (Row r : BONUS_LINES) if (rows.contains(r)) return r.key();
            return null;
        }
    }

    // --- the photo's kinds ---------------------------------------------------------------------------------------------

    /** Which sherd pictures whose family (the Heart Pottery Sherd is everyone's: "a letter from home"). */
    private static final Map<Item, Set<EntityType<?>>> FAMILY = new HashMap<>();

    static {
        FAMILY.put(Items.SNORT_POTTERY_SHERD, Set.of(EntityType.SNIFFER));
        FAMILY.put(Items.HOWL_POTTERY_SHERD, Set.of(EntityType.WOLF));
        Set<EntityType<?>> skeletons = Set.of(EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED);
        FAMILY.put(Items.ARCHER_POTTERY_SHERD, skeletons);
        FAMILY.put(Items.SKULL_POTTERY_SHERD, skeletons);
        FAMILY.put(Items.DANGER_POTTERY_SHERD, Set.of(EntityType.CREEPER));
        FAMILY.put(Items.GUSTER_POTTERY_SHERD, Set.of(EntityType.BREEZE));
        FAMILY.put(Items.ANGLER_POTTERY_SHERD, Set.of(EntityType.COD, EntityType.SALMON, EntityType.TROPICAL_FISH, EntityType.PUFFERFISH));
        FAMILY.put(Items.FRIEND_POTTERY_SHERD, Set.of(EntityType.VILLAGER));
    }

    /** Whether a sherd pictures this kind of creature. */
    public static boolean pictures(Item sherd, EntityType<?> type) {
        if (type == null) return false;
        if (sherd == Items.HEART_POTTERY_SHERD) return true;
        Set<EntityType<?>> family = FAMILY.get(sherd);
        return family != null && family.contains(type);
    }

    /** Whether a pot is someone's ex: a Heartbreak sherd on any face. */
    public static boolean heartbreak(PotDecorations d) {
        return d.ordered().contains(Items.HEARTBREAK_POTTERY_SHERD);
    }

    /** Whether a pot is a family photo for this kind: a face pictures it, and no face is a Heartbreak. */
    public static boolean photoFor(PotDecorations d, EntityType<?> type) {
        if (heartbreak(d)) return false;
        for (Item i : d.ordered()) if (pictures(i, type)) return true;
        return false;
    }

    /** The photo and the ex's picture nearest a plinth (null where there is none). */
    public record Photos(BlockPos photo, BlockPos heartbreak) {
    }

    public static Photos photos(Level level, BlockPos pos, EntityType<?> type) {
        BlockPos photo = null, ex = null;
        double best = Double.MAX_VALUE, bestEx = Double.MAX_VALUE;
        for (BlockEntity be : HeadDonor.blockEntitiesNear(level, pos, PHOTO_REACH)) {
            if (!(be instanceof DecoratedPotBlockEntity pot)) continue;
            double d = be.getBlockPos().distSqr(pos);
            if (d > PHOTO_REACH * PHOTO_REACH) continue;
            PotDecorations decorations = pot.getDecorations();
            if (heartbreak(decorations)) {
                if (d < bestEx) {
                    bestEx = d;
                    ex = be.getBlockPos().immutable();
                }
            } else if (photoFor(decorations, type) && d < best) {
                best = d;
                photo = be.getBlockPos().immutable();
            }
        }
        return new Photos(photo, ex);
    }

    // --- the rows ------------------------------------------------------------------------------------------------------

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, HeadInAJar.id("dressing/" + name));
    }

    /** Whether a block tag has anything in it (the supplier's rows are empty without it). */
    public static boolean present(TagKey<Block> tag) {
        return BuiltInRegistries.BLOCK.getTag(tag).map(HolderSet::size).orElse(0) > 0;
    }

    /** Whether a block within {@code r} of {@code pos} (a sphere) passes the test. */
    static boolean any(Level level, BlockPos pos, int r, BiPredicate<BlockPos, BlockState> test) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;
                    p.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!level.isLoaded(p)) continue;
                    if (test.test(p, level.getBlockState(p))) return true;
                }
            }
        }
        return false;
    }

    static boolean any(Level level, BlockPos pos, int r, TagKey<Block> tag) {
        return present(tag) && any(level, pos, r, (p, s) -> s.is(tag));
    }

    /** A potted plant: any flower pot holding something (other mods' plants too). */
    public static boolean potted(BlockState s) {
        return s.getBlock() instanceof FlowerPotBlock pot && pot.getPotted() != Blocks.AIR;
    }

    /** Office Plants round a spot: the best plant (a torchflower or any other), and a dead bush. */
    static void plants(Level level, BlockPos pos, Set<Row> rows) {
        EnumSet<Row> found = EnumSet.noneOf(Row.class);
        any(level, pos, PLANT_REACH, (p, s) -> {
            if (!potted(s)) return false;
            if (s.is(DEAD)) found.add(Row.DEAD);
            else if (s.is(ANCIENT)) found.add(Row.ANCIENT);
            // an open eyeblossom is management, not decor (it watches: Row.WATCHED); a closed one is a plant
            else if (!s.is(WATCHING)) found.add(Row.PLANT);
            return found.contains(Row.ANCIENT) && found.contains(Row.DEAD);
        });
        if (found.contains(Row.ANCIENT)) found.remove(Row.PLANT);
        rows.addAll(found);
    }

    /** Raw or potent sulfur round a spot: it smells of eggs, or of home to a sulfur cube. */
    static void sulfur(Level level, BlockPos pos, EntityType<?> kind, Set<Row> rows) {
        if (!any(level, pos, SULFUR_REACH, SMELLS)) return;
        rows.add(kind != null && kind.is(SMELLS_OF_HOME) ? Row.HOME : Row.SMELLS);
    }

    /** A Board head: promoted from Team Lead, or one that has sat at a Cerebral Array. */
    public static boolean board(StaffFile f) {
        if (f == null) return false;
        if (Grades.of(f) == Grades.TEAM_LEAD || f.career != null && f.career.promotedDay >= 0) return true;
        for (StaffFile.Entry e : f.history) if (e.k().equals("promoted") || e.k().equals(Staff.BOARD)) return true;
        return false;
    }

    // --- a plinth head's dawn ------------------------------------------------------------------------------------------

    /** What dresses a plinth head now (read at its dawn; nothing is spent by reading). */
    public static Dawn of(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head, StaffFile f) {
        EntityType<?> type = head.entityType();
        Set<Row> rows = EnumSet.noneOf(Row.class);
        Photos p = photos(level, pos, type);
        if (p.heartbreak() != null) rows.add(Row.HEARTBREAK);
        else if (p.photo() != null) rows.add(Row.PHOTO);
        plants(level, pos, rows);
        CompoundTag d = head.dressing();
        if (d.getBoolean(DUSTED)) rows.add(Row.DUSTED);
        if (d.getBoolean(WATCHED)) rows.add(Row.WATCHED);
        if (board(f) && any(level, pos, CINNABAR_REACH, BEFITTING)) rows.add(Row.BEFITTING);
        sulfur(level, pos, type, rows);
        return new Dawn(rows);
    }

    /** A plinth head's dawn (after lunch, colleagues and dislikes): the dressing, once, with its line. */
    public static Dawn dawn(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head, StaffFile f) {
        Dawn dawn = of(level, pos, head, f);
        CompoundTag d = head.dressing();
        d.remove(DUSTED);
        d.remove(WATCHED);
        head.setChanged();
        StaffBlocks.adjust(f, dawn.total());
        remember(head.getBlockPos().toShortString(), dawn);
        String line = dawn.line();
        // one line a dawn, and never over another dawn line said this tick (a colleague's or a rival's)
        if (line != null && head.saidAt() != level.getGameTime()) {
            HeadSpeak.say(head, null, Lines.of("message.headinajar.dressing." + line), null);
            said(head.getBlockPos().toShortString() + "|" + line);
        }
        ServerPlayer employer = employer(level, f);
        told(employer, dawn);
        return dawn;
    }

    /** The memo and the advancements a dawn earns the employer (online). */
    private static void told(ServerPlayer employer, Dawn dawn) {
        if (employer == null) return;
        if (dawn.has(Row.WATCHED)) Memos.send(employer, Memos.Memo.EYEBLOSSOM);
        if (dawn.has(Row.PHOTO)) Advance.grant(employer, FAMILY_VALUES);
        if (dawn.has(Row.ANCIENT)) Advance.grant(employer, GREEN_FINGERS);
    }

    public static final String FAMILY_VALUES = "family_values", GREEN_FINGERS = "green_fingers";

    private static ServerPlayer employer(Level level, StaffFile f) {
        return f == null || f.employer == null || level.getServer() == null ? null : level.getServer().getPlayerList().getPlayer(f.employer);
    }

    // --- a site worker's dawn ------------------------------------------------------------------------------------------

    /** What dresses a worker on this clock's roster now (read at its dawn). */
    public static Dawn of(TimeClockBlockEntity c, Mob mob, StaffFile f) {
        Level level = c.getLevel();
        WorkerData d = Workforce.data(mob);
        if (level == null || d == null) return Dawn.NONE;
        BlockPos pos = c.getBlockPos();
        Set<Row> rows = EnumSet.noneOf(Row.class);
        plants(level, pos, rows);
        CompoundTag kept = mob.getPersistentData();
        if (kept.getBoolean(MOB_DUSTED)) rows.add(Row.DUSTED);
        if (kept.contains(BUTTONHOLE)) rows.add(Row.BUTTONHOLE);
        CompoundTag clock = c.getPersistentData();
        if (clock.getBoolean(CLOCK_FIREFLIES) && d.shift == WorkerData.Shift.NIGHT) rows.add(Row.FIREFLIES);
        if (clock.getBoolean(CLOCK_WATCHED)) rows.add(Row.WATCHED);
        if (Grades.of(f) == Grades.TEAM_LEAD && any(level, pos, CINNABAR_REACH, BEFITTING)) rows.add(Row.BEFITTING);
        sulfur(level, pos, Secondees.payType(mob), rows);
        return new Dawn(rows);
    }

    /** The lines each clock's staff have said this dawn (one of each a clock, whoever says it first). */
    private static final Map<TimeClockBlockEntity, String> SAID_DAWN = new WeakHashMap<>();

    /** A worker's dawn at its clock (after its wage and "pleasant"): the dressing, once; the dust and the flower come off. */
    public static Dawn dawn(TimeClockBlockEntity c, Mob mob, StaffFile f) {
        Dawn dawn = of(c, mob, f);
        CompoundTag kept = mob.getPersistentData();
        kept.remove(MOB_DUSTED);
        boolean flower = kept.contains(BUTTONHOLE);
        kept.remove(BUTTONHOLE);
        if (flower) WorkerLooks.changed(mob);
        StaffBlocks.adjust(f, dawn.total());
        remember(mob.getUUID().toString(), dawn);
        String line = dawn.line();
        if (line != null && c.getLevel() != null) {
            String key = Staff.day(c.getLevel()) + "|";
            String said = SAID_DAWN.get(c);
            if (said == null || !said.startsWith(key)) said = key;
            if (!said.contains("|" + line + "|")) {
                SAID_DAWN.put(c, said + line + "|");
                Workforce.sayNow(mob, Lines.of("message.headinajar.dressing." + line));
                said(mob.getUUID() + "|" + line);
            }
        }
        told(employer(mob.level(), f), dawn);
        return dawn;
    }

    /** After a clock's dawn has been had by everyone on its roster: the night's eyeblossom and fireflies are forgotten. */
    public static void afterClockDawn(TimeClockBlockEntity c) {
        CompoundTag clock = c.getPersistentData();
        if (clock.contains(CLOCK_WATCHED) || clock.contains(CLOCK_FIREFLIES)) {
            clock.remove(CLOCK_WATCHED);
            clock.remove(CLOCK_FIREFLIES);
            c.setChanged();
        }
    }

    // --- what is seen through the day and night ------------------------------------------------------------------------

    /** When each head and clock last saw an open eyeblossom (game time; not saved: seen again within a sample). */
    private static final Map<Object, Long> OPEN = new WeakHashMap<>();

    /** A placed head's tick: now and then it looks for its photo, and for an open eyeblossom watching it. */
    public static void tick(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head) {
        if (head.entityType() == null) return;
        long phase = Math.floorMod(level.getGameTime() + pos.asLong() * 31, (long) LOOK_TICKS);
        if (phase == 0) look(level, pos, head);
        if (phase % SAMPLE_TICKS == 0) watch(level, pos, head);
    }

    /** The head finds its photo (or its ex's picture, which it cannot stop looking at), and turns to it now and then. */
    public static void look(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head) {
        Photos p = photos(level, pos, head.entityType());
        BlockPos at = p.heartbreak() != null ? p.heartbreak() : p.photo();
        boolean fresh = at != null && head.photo() == -1;
        head.setPhoto(at == null ? -1 : at.asLong());
        StaffFile f = head.staff();
        if (fresh && p.photo() != null && p.heartbreak() == null && f != null && f.staff()) Advance.grant(employer(level, f), FAMILY_VALUES);
    }

    /** An open eyeblossom within {@link #WATCH_HEAD} of a staff head: it is watched (until its next dawn). */
    public static void watch(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head) {
        StaffFile f = head.staff();
        if (f == null || !f.staff() || !any(level, pos, WATCH_HEAD, WATCHING)) return;
        OPEN.put(head, level.getGameTime());
        if (!head.dressing().getBoolean(WATCHED)) {
            head.dressing().putBoolean(WATCHED, true);
            head.setChanged();
        }
    }

    /** A clock's tick: now and then it looks for an open eyeblossom, and in the Night shift for fireflies. */
    public static void clockTick(TimeClockBlockEntity c, ServerLevel level, long now) {
        if (Math.floorMod(now + c.getBlockPos().asLong() * 31, (long) SAMPLE_TICKS) != 0) return;
        sample(c, level, Shifts.on(WorkerData.Shift.NIGHT, c));
    }

    /** One look round a clock ({@code night}: its Night shift is on, so fireflies count). */
    public static void sample(TimeClockBlockEntity c, ServerLevel level, boolean night) {
        BlockPos pos = c.getBlockPos();
        CompoundTag clock = c.getPersistentData();
        if (any(level, pos, WATCH_CLOCK, WATCHING)) {
            OPEN.put(c, level.getGameTime());
            if (!clock.getBoolean(CLOCK_WATCHED)) {
                clock.putBoolean(CLOCK_WATCHED, true);
                c.setChanged();
            }
        }
        if (night && !clock.getBoolean(CLOCK_FIREFLIES) && fireflies(level, pos)) {
            clock.putBoolean(CLOCK_FIREFLIES, true);
            c.setChanged();
        }
    }

    /** A firefly bush within {@link #FIREFLY_REACH} showing its fireflies: brightness 13 or less where it stands. */
    public static boolean fireflies(Level level, BlockPos pos) {
        return present(FIREFLIES) && any(level, pos, FIREFLY_REACH, (p, s) -> s.is(FIREFLIES) && level.getMaxLocalRawBrightness(p) <= FIREFLY_BRIGHTNESS);
    }

    private static boolean recent(Object o, Level level) {
        Long t = OPEN.get(o);
        if (t == null || level == null) return false;
        long age = level.getGameTime() - t;
        return age >= 0 && age <= SAMPLE_TICKS + 20;
    }

    /** A fed head's timed desk work under an open eyeblossom: {@link #WATCHED_SPEED} times as fast (1 otherwise). */
    public static float speed(JarredHeadBlockEntity head) {
        return present(WATCHING) && recent(head, head.getLevel()) ? WATCHED_SPEED : 1f;
    }

    /** A worker whose clock an open eyeblossom watches: {@link #WATCHED_SPEED} times as fast (1 otherwise). */
    public static float speed(Mob mob) {
        if (!present(WATCHING)) return 1f;
        WorkerData d = Workforce.data(mob);
        if (d == null || d.clock == null || !d.clock.dimension().equals(mob.level().dimension())) return 1f;
        BlockPos at = d.clock.pos();
        if (!mob.level().isLoaded(at) || !(mob.level().getBlockEntity(at) instanceof TimeClockBlockEntity c)) return 1f;
        return recent(c, mob.level()) ? WATCHED_SPEED : 1f;
    }

    // --- the shattered photo -------------------------------------------------------------------------------------------

    /**
     * A decorated pot shattered at {@code pos} (vanilla cracks it before it breaks): each staff head within
     * {@link #PHOTO_REACH} it was a family photo for loses {@link #SHATTERED} at once, and says so.
     */
    public static int shattered(ServerLevel level, BlockPos pos, PotDecorations decorations, ServerPlayer by) {
        int hurt = 0;
        for (BlockEntity be : HeadDonor.blockEntitiesNear(level, pos, PHOTO_REACH)) {
            if (!(be instanceof JarredHeadBlockEntity head) || be.getBlockPos().distSqr(pos) > PHOTO_REACH * PHOTO_REACH) continue;
            StaffFile f = head.staff();
            if (f == null || !f.staff() || !photoFor(decorations, head.entityType())) continue;
            StaffBlocks.adjust(f, SHATTERED);
            head.setStaff(f);
            StaffBlocks.show(head, f);
            Component name = Staff.name(f);
            HeadSpeak.say(head, null, Lines.of("desk.headinajar.dressing.shattered", name), null);
            said(head.getBlockPos().toShortString() + "|shattered");
            level.playSound(null, head.getBlockPos(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 0.4f, 0.6f);
            if (by != null) by.displayClientMessage(Lines.of("message.headinajar.dressing.shattered", name), true);
            hurt++;
        }
        return hurt;
    }

    /** Whether a tool shatters a pot as vanilla's {@code DecoratedPotBlock.playerWillDestroy} does. */
    public static boolean shatters(ItemStack tool) {
        return tool.is(ItemTags.BREAKS_DECORATED_POTS) && !EnchantmentHelper.hasTag(tool, EnchantmentTags.PREVENTS_DECORATED_POT_SHATTERING);
    }

    /** A pot a player went to break with a shattering tool, settled at the end of the tick. */
    private record Breaking(ServerLevel level, BlockPos pos, PotDecorations decorations, ServerPlayer by) {
    }

    private static final List<Breaking> BREAKING = new ArrayList<>();

    /**
     * A player breaking a pot with a tool that shatters it. A break event is also posted as a question (may this player
     * change this block?) by the Phase gene and by a mecha's mining, so nothing is counted here: at the end of the tick
     * the pot must really be gone, and broken by the player's own hand, not by a mecha they pilot (which takes a pot
     * whole).
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broken(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level) || !event.getState().is(Blocks.DECORATED_POT)) return;
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.getVehicle() instanceof MechaEntity) return;
        if (!(level.getBlockEntity(event.getPos()) instanceof DecoratedPotBlockEntity pot) || !shatters(player.getMainHandItem())) return;
        if (BREAKING.size() < 256) BREAKING.add(new Breaking(level, event.getPos().immutable(), pot.getDecorations(), player));
    }

    @SubscribeEvent
    public static void settle(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (BREAKING.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        for (java.util.Iterator<Breaking> it = BREAKING.iterator(); it.hasNext(); ) {
            Breaking b = it.next();
            if (b.level() != level) continue;
            it.remove();
            if (!level.getBlockState(b.pos()).is(Blocks.DECORATED_POT)) shattered(level, b.pos(), b.decorations(), b.by());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void shot(ProjectileImpactEvent event) {
        Projectile shot = event.getProjectile();
        if (event.isCanceled() || !(shot.level() instanceof ServerLevel level) || event.getRayTraceResult().getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = ((BlockHitResult) event.getRayTraceResult()).getBlockPos();
        if (!level.getBlockState(pos).is(Blocks.DECORATED_POT) || !(level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity pot)) return;
        // vanilla's DecoratedPotBlock.onProjectileHit breaks it only for a projectile that may interact and break here
        if (!shot.mayInteract(level, pos) || !shot.mayBreak(level)) return;
        shattered(level, pos, pot.getDecorations(), shot.getOwner() instanceof ServerPlayer sp ? sp : null);
    }

    /** A decorated pot set down by a player near a staff head it is a family photo for: Family Values. */
    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)
                || !event.getPlacedBlock().is(Blocks.DECORATED_POT) || !(level.getBlockEntity(event.getPos()) instanceof DecoratedPotBlockEntity pot)) return;
        for (BlockEntity be : HeadDonor.blockEntitiesNear(level, event.getPos(), PHOTO_REACH)) {
            if (be instanceof JarredHeadBlockEntity head && be.getBlockPos().distSqr(event.getPos()) <= PHOTO_REACH * PHOTO_REACH
                    && head.staff() != null && head.staff().staff() && photoFor(pot.getDecorations(), head.entityType())) {
                Advance.grant(player, FAMILY_VALUES);
                return;
            }
        }
    }

    // --- the brush -----------------------------------------------------------------------------------------------------

    private static void brushed(ServerLevel level, Vec3 at, ServerPlayer player, ItemStack brush, InteractionHand hand, boolean glint) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 1, 1);
        level.sendParticles(ParticleTypes.DUST_PLUME, at.x, at.y, at.z, 5, 0.2, 0.15, 0.2, 0.01);
        if (glint) level.sendParticles(ParticleTypes.WAX_OFF, at.x, at.y + 0.1, at.z, 6, 0.25, 0.2, 0.25, 0.5);
        brush.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        player.swing(hand, true);
    }

    /** A brush on a placed head: its glass dusted with a glint; on staff, +2 at the next dawn, once a day. */
    public static void brush(ServerLevel level, JarredHeadBlockEntity head, ServerPlayer player, ItemStack brush, InteractionHand hand) {
        StaffFile f = head.staff();
        boolean staff = f != null && f.staff();
        long day = Staff.day(level);
        CompoundTag d = head.dressing();
        if (staff && d.contains(DUSTED_DAY) && d.getLong(DUSTED_DAY) == day) {
            Refusals.deny(player, Refuser.at(head), "dressing.dusted_today");
            return;
        }
        brushed(level, Vec3.atCenterOf(head.getBlockPos()).add(0, 0.2, 0), player, brush, hand, true);
        if (staff) {
            d.putBoolean(DUSTED, true);
            d.putLong(DUSTED_DAY, day);
            head.setChanged();
        }
        String line = staff ? "dusted" : "dusted_trophy";
        HeadSpeak.say(head, player, Lines.of("message.headinajar.dressing." + line), null);
        said(head.getBlockPos().toShortString() + "|" + line);
    }

    /**
     * A brush on a body (from {@code HostInteractions} for hosts, mechas and shells; from {@link #interact} for your own
     * headless body): a seconded head on its collar is dusted as a plinth head is; a host is groomed, a machine cared for,
     * a corpse tidied. Returns what the click did.
     */
    public static InteractionResult brushBody(ServerPlayer player, ItemStack brush, Entity target, InteractionHand hand) {
        if (player == null) return InteractionResult.SUCCESS;
        ServerLevel level = player.serverLevel();
        Vec3 at = target.position().add(0, target.getBbHeight() * 0.7, 0);
        String line;
        if (target instanceof Mob mob && Secondees.seated(mob) && Staff.of(mob) != null && Staff.of(mob).staff()) {
            CompoundTag kept = mob.getPersistentData();
            long day = Staff.day(level);
            if (kept.contains(MOB_DUSTED_DAY) && kept.getLong(MOB_DUSTED_DAY) == day) {
                Refusals.deny(player, StaffShake.at(mob), "dressing.dusted_today");
                return InteractionResult.CONSUME;
            }
            kept.putBoolean(MOB_DUSTED, true);
            kept.putLong(MOB_DUSTED_DAY, day);
            line = "dusted";
            brushed(level, at, player, brush, hand, true);
        } else {
            line = target instanceof HeadlessBody ? "tidied" : target instanceof MechaEntity || target instanceof ShellEntity ? "machine" : "groomed";
            brushed(level, at, player, brush, hand, false);
        }
        player.displayClientMessage(Lines.of("message.headinajar.dressing." + line), true);
        said(target.getUUID() + "|" + line);
        return InteractionResult.SUCCESS;
    }

    // --- the buttonhole ------------------------------------------------------------------------------------------------

    /** The flowers a buttonhole can be drawn as (its look's index is 1 + the place here; 15 any other). */
    public static final List<ResourceLocation> FLOWERS = List.of("dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip",
            "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley", "wither_rose", "torchflower")
            .stream().map(ResourceLocation::withDefaultNamespace).toList();
    /** Each one's petal colour (0xRRGGBB), the last for any other flower. */
    public static final int[] FLOWER_COLOURS = {0xF4D11F, 0xC8201E, 0x2FA4DE, 0xB164D6, 0xDDE6EE, 0xD5352B, 0xEE8A26, 0xEDEDE4, 0xEFA1C6,
            0xEDEDE0, 0x4467D8, 0xF7F7F2, 0x2B2622, 0xE2742B, 0xE85A9A};
    public static final int OTHER_FLOWER = 15;

    /** The flower a worker wears today as its look's index (0 none). */
    public static int flower(Mob mob) {
        CompoundTag b = mob.getPersistentData().getCompound(BUTTONHOLE);
        if (b.isEmpty()) return 0;
        ResourceLocation id = ResourceLocation.tryParse(b.getString("Flower"));
        int i = id == null ? -1 : FLOWERS.indexOf(id);
        return i < 0 ? OTHER_FLOWER : i + 1;
    }

    /**
     * A small flower on your own living Team Lead: worn on its lanyard until the next dawn, when it gives +5 (under the
     * cap) and comes off. A second the same day is refused; one on your own staff below Team Lead is refused (unless the
     * creature would eat it: then it is its own business). Returns null when this click is not the buttonhole's.
     */
    public static InteractionResult buttonhole(ServerPlayer player, ItemStack flower, Mob mob) {
        if (!flower.is(ItemTags.SMALL_FLOWERS) || !Workforce.isWorker(mob) || Hosts.isHost(mob)) return null;
        if (!player.getUUID().equals(Workforce.employer(mob))) return null;
        StaffFile f = Staff.of(mob);
        if (f == null || !f.staff()) return null;
        if (Grades.of(f) != Grades.TEAM_LEAD) {
            if (mob instanceof Animal animal && animal.isFood(flower)) return null;
            Refusals.deny(player, StaffShake.at(mob), "dressing.not_a_lead", Workforce.name(mob));
            return InteractionResult.CONSUME;
        }
        CompoundTag kept = mob.getPersistentData();
        long day = Staff.day(mob.level());
        if (kept.contains(BUTTONHOLE) || kept.contains(BUTTONHOLE + "_day") && kept.getLong(BUTTONHOLE + "_day") == day) {
            Refusals.deny(player, StaffShake.at(mob), "dressing.flower_today");
            return InteractionResult.CONSUME;
        }
        CompoundTag b = new CompoundTag();
        b.putString("Flower", BuiltInRegistries.ITEM.getKey(flower.getItem()).toString());
        b.putLong("Day", day);
        kept.put(BUTTONHOLE, b);
        kept.putLong(BUTTONHOLE + "_day", day);
        Component name = flower.getHoverName();
        flower.consume(1, player);
        ServerLevel level = player.serverLevel();
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.AZALEA_LEAVES_PLACE, SoundSource.NEUTRAL, 1, 1.3f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + mob.getBbHeight() * 0.7, mob.getZ(), 5, 0.2, 0.2, 0.2, 0);
        player.displayClientMessage(Lines.of("message.headinajar.dressing.buttonhole", Workforce.name(mob), name), true);
        WorkerLooks.changed(mob);
        said(mob.getUUID() + "|buttonhole");
        return InteractionResult.SUCCESS;
    }

    /** At the Promotion's confetti: the candidate's flower goes up with it, and comes off. Returns whether one did. */
    public static boolean confetti(Mob mob) {
        CompoundTag b = mob.getPersistentData().getCompound(BUTTONHOLE);
        if (b.isEmpty() || !(mob.level() instanceof ServerLevel level)) return false;
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.tryParse(b.getString("Flower")));
        ItemStack stack = new ItemStack(item == Items.AIR ? Items.POPPY : item);
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack), mob.getX(), mob.getY() + mob.getBbHeight() + 0.2, mob.getZ(),
                12, 0.15, 0.1, 0.15, 0.35);
        mob.getPersistentData().remove(BUTTONHOLE);
        WorkerLooks.changed(mob);
        return true;
    }

    // --- events --------------------------------------------------------------------------------------------------------

    public static void register() {
        NeoForge.EVENT_BUS.register(DeskDressing.class);
    }

    /** The brush on your own headless body, and the buttonhole on a living worker (hosts go through HostInteractions). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (event.isCanceled() || event.getHand() != InteractionHand.MAIN_HAND) return;
        Player clicker = event.getEntity();
        ItemStack held = event.getItemStack();
        if (com.coolfreeze23.headinajar.form.FormEvents.lockedOut(clicker)) return;
        InteractionResult r = null;
        if (held.getItem() instanceof BrushItem && event.getTarget() instanceof HeadlessBody body && clicker.getUUID().equals(body.ownerId())) {
            r = clicker instanceof ServerPlayer sp ? brushBody(sp, held, body, event.getHand()) : InteractionResult.SUCCESS;
        } else if (clicker instanceof ServerPlayer sp && held.is(ItemTags.SMALL_FLOWERS) && event.getTarget() instanceof Mob mob
                && Workforce.isWorker(mob) && !Hosts.isHost(mob)) {
            // the server decides (a client does not know whose staff it is, or its grade)
            r = buttonhole(sp, held, mob);
        }
        if (r != null) {
            event.setCanceled(true);
            event.setCancellationResult(r);
        }
    }

    // --- for tests -----------------------------------------------------------------------------------------------------

    private static final Map<String, Dawn> LAST = new HashMap<>();
    private static final List<String> HISTORY = new ArrayList<>();

    /** The last dawn's dressing of the head at {@code pos} ({@code toShortString}) or the worker with this id. */
    public static Dawn last(String key) {
        return LAST.get(key);
    }

    /** What was said and done ("x, y, z|line" or "uuid|line"), oldest first. */
    public static List<String> history() {
        return HISTORY;
    }

    private static void remember(String key, Dawn dawn) {
        if (LAST.size() > 1024) LAST.clear();
        LAST.put(key, dawn);
    }

    private static void said(String what) {
        HISTORY.add(what);
        if (HISTORY.size() > 512) HISTORY.remove(0);
    }

    private DeskDressing() {
    }
}
