package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffRegister;
import com.coolfreeze23.headinajar.staff.work.SiteIndex;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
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
 * 0.8.2, Hatched on Site (2.11). A sniffer egg brushed out of a warm ocean ruin is marked as excavated (its lore, which
 * every game shows, and {@code custom_data.headinajar_excavated}). The egg block has no block entity, so a placed egg's
 * mark lives in the level's storage by position ({@code headinajar_egg_marks}): written when a player places an egg that
 * is excavated or stands inside one of their Time Clock sites, carried back onto the item if the egg is broken, and
 * read when the snifflet hatches there (vanilla hatches it at the block's centre, a baby, a moment after the block
 * goes).
 * <p>
 * A snifflet that hatches inside one of the placer's sites gets a staff number and a file at once: "Hatched on site",
 * its employer the placer, its status Work Experience (it is not on the payroll, and the Lanyard still refuses a baby).
 * Grown up and hired within a day of growing up, it joins as an Associate. The first sniffer ever hatched from an
 * excavated egg in a world is Staff No. 0000 ({@link StaffFile#ZERO}), which HR's counter never issues; the number is
 * never given again, not even after its death.
 */
public final class Hatchery {
    /** The excavated mark in an egg item's custom data. */
    public static final String EXCAVATED = "headinajar_excavated";
    /** Hired within this many ticks of growing up: an Associate. */
    public static final long GRACE = 24000L;
    /** How often a level looks in on its snifflets (ticks). */
    static final int CHECK = 100;

    /** Tests: every snifflet given a file ("number:excavated"), newest last. */
    public static final List<String> HATCHED = new CopyOnWriteArrayList<>();

    private Hatchery() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.NORMAL, false, BlockEvent.EntityPlaceEvent.class, Hatchery::placed);
        NeoForge.EVENT_BUS.addListener(Hatchery::drops);
        NeoForge.EVENT_BUS.addListener(Hatchery::joined);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, Hatchery::loggedIn);
        NeoForge.EVENT_BUS.addListener(Hatchery::tick);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOW, Hatchery::died);
    }

    // --- the egg ----------------------------------------------------------------------------------------------------

    /** A suspicious block brushed out (see {@link Excavation#completed}): a warm ocean ruin's sniffer egg is marked. */
    static void brushed(Excavation.Find f) {
        if (f.site() == Excavation.Site.OCEAN_WARM && f.find().is(Items.SNIFFER_EGG)) mark(f.find());
    }

    /** Marks an egg item as excavated, in place (once). */
    public static void mark(ItemStack egg) {
        if (!egg.is(Items.SNIFFER_EGG) || excavated(egg)) return;
        CustomData.update(DataComponents.CUSTOM_DATA, egg, t -> t.putBoolean(EXCAVATED, true));
        Component line = Lines.of("lore.headinajar.excavated").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GRAY));
        egg.set(DataComponents.LORE, egg.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).withLineAdded(line));
    }

    public static boolean excavated(ItemStack stack) {
        if (!stack.is(Items.SNIFFER_EGG)) return false;
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        return d != null && d.contains(EXCAVATED);
    }

    /** A player places an egg: its mark is written where it stands (an excavated egg, or any egg on a site of theirs). */
    static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!event.getPlacedBlock().is(Blocks.SNIFFER_EGG) || !(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            Marks.of(level).remove(event.getPos());
            return;
        }
        // NeoForge puts the stack back as it was before the place for the event: the hand still holds the egg
        ItemStack held = player.getMainHandItem().is(Items.SNIFFER_EGG) ? player.getMainHandItem() : player.getOffhandItem();
        placed(level, event.getPos(), player, excavated(held));
    }

    /** The mark of an egg placed at {@code pos} by {@code player} (tests call it directly). */
    public static void placed(ServerLevel level, BlockPos pos, ServerPlayer player, boolean excavated) {
        Marks marks = Marks.of(level);
        if (excavated || onSite(level, pos, player.getUUID())) {
            marks.put(pos, new Mark(excavated, player.getUUID(), player.getGameProfile().getName()));
        } else marks.remove(pos);
    }

    /** An egg broken with drops: an excavated egg's mark goes back onto the egg item; the mark is gone from the block. */
    static void drops(BlockDropsEvent event) {
        if (!event.getState().is(Blocks.SNIFFER_EGG)) return;
        Mark m = Marks.of(event.getLevel()).remove(event.getPos());
        if (m == null || !m.excavated()) return;
        for (ItemEntity item : event.getDrops()) mark(item.getItem());
    }

    /** The mark of the egg at a block, or null (tests). */
    @Nullable
    public static Mark markAt(ServerLevel level, BlockPos pos) {
        return Marks.of(level).get(pos);
    }

    static boolean onSite(ServerLevel level, BlockPos pos, UUID owner) {
        return !SiteIndex.get(level).around(pos, owner).isEmpty();
    }

    // --- the snifflet -----------------------------------------------------------------------------------------------

    /** A baby sniffer joins the level where a marked egg stood, at the block's centre (as vanilla hatches it). */
    static void joined(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Sniffer baby) || !baby.isBaby()) return;
        BlockPos pos = baby.blockPosition();
        Vec3 centre = Vec3.atCenterOf(pos);
        if (Math.abs(baby.getX() - centre.x) > 1e-3 || Math.abs(baby.getY() - centre.y) > 1e-3 || Math.abs(baby.getZ() - centre.z) > 1e-3) return;
        Marks marks = Marks.of(level);
        Mark m = marks.get(pos);
        if (m == null || level.getBlockState(pos).is(Blocks.SNIFFER_EGG)) return;
        marks.remove(pos);
        hatched(level, baby, m);
    }

    /**
     * A snifflet out of a marked egg: on a site of the placer's, filed at once (Work Experience); the first from an
     * excavated egg in the world is No. 0000. Off site it is vanilla's. Returns the file, or null.
     */
    @Nullable
    public static StaffFile hatched(ServerLevel level, Mob baby, Mark m) {
        if (Staff.of(baby) != null || !onSite(level, baby.blockPosition(), m.placer())) return null;
        StaffRegister register = StaffRegister.get(level.getServer());
        boolean zero = m.excavated() && register.excavatedHatch(m.placer());
        long day = Staff.day(level);
        StaffFile f = new StaffFile();
        f.number = zero ? StaffFile.ZERO : register.take();
        f.species = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(baby.getType()).toString();
        f.nameIndex = level.random.nextInt(Staff.NAMES);
        f.joined = day;
        f.employer = m.placer();
        f.employerName = m.placerName();
        f.career.hatched = level.getGameTime();
        if (zero) f.note("before_records", day, "");
        f.note("hatched", day, "");
        baby.setData(ModRegistry.STAFF, f);
        Marks.of(level).nursery(baby.getUUID(), true);
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) HATCHED.add(Staff.number(f.number) + ":" + m.excavated());
        ServerPlayer placer = level.getServer().getPlayerList().getPlayer(m.placer());
        if (placer != null) {
            if (m.excavated()) register.deliverHatch(placer);
            if (!zero) Staff.numbered(placer, f);
        }
        return f;
    }

    /** A teammate can keep the nursery loaded while its owner is away. File the hatch before any exit notices. */
    static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) StaffRegister.get(player.server).deliverHatch(player);
    }

    /** Every so often a level looks in on its snifflets: one grown up has the time on its file. */
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % CHECK != 0) return;
        Marks marks = Marks.of(level);
        if (marks.nursery.isEmpty()) return;
        for (UUID id : List.copyOf(marks.nursery)) {
            Entity e = level.getEntity(id);
            if (e == null) continue;
            if (!(e instanceof AgeableMob young) || !young.isAlive()) {
                marks.nursery(id, false);
                continue;
            }
            if (young.isBaby()) continue;
            grewUp(level, young);
            marks.nursery(id, false);
        }
    }

    /** A creature hatched on site has grown up: the time goes on its file. */
    public static void grewUp(ServerLevel level, Mob mob) {
        StaffFile f = Staff.of(mob);
        if (f == null || f.career.hatched < 0 || f.career.grown != -1) return;
        f.career.grown = level.getGameTime();
        mob.setData(ModRegistry.STAFF, f);
    }

    /**
     * Hired (the Lanyard, {@code Workforce.hire}): a creature hatched on site, taken on for the first time within a day
     * of growing up, joins as an Associate.
     */
    public static void hired(ServerLevel level, Mob mob, @Nullable StaffFile f, boolean fresh) {
        if (f == null || !fresh || f.career.hatched < 0) return;
        Marks.of(level).nursery(mob.getUUID(), false);
        long now = level.getGameTime();
        if (f.career.grown == -1) f.career.grown = now;
        if (now - f.career.grown > GRACE || Grades.of(f) != Grades.INTERN) {
            mob.setData(ModRegistry.STAFF, f);
            return;
        }
        f.career.grade = Grades.ASSOCIATE;
        f.note("graduated", Staff.day(level), "");
        mob.setData(ModRegistry.STAFF, f);
    }

    /** No. 0000 has died: its employer is told the number goes with it. */
    static void died(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity().level() instanceof ServerLevel level)) return;
        Marks.of(level).nursery(event.getEntity().getUUID(), false);
        StaffFile f = Staff.of(event.getEntity());
        if (f == null || !f.zero() || f.employer == null) return;
        Component line = Lines.of("staff.headinajar.zero_gone").withStyle(ChatFormatting.GRAY);
        ServerPlayer employer = level.getServer().getPlayerList().getPlayer(f.employer);
        if (employer != null) employer.sendSystemMessage(line);
        else StaffRegister.get(level.getServer()).hold(f.employer, Component.Serializer.toJson(line, level.registryAccess()));
    }

    // --- saved ------------------------------------------------------------------------------------------------------

    /** A placed egg's mark: excavated or not, and who placed it. */
    public record Mark(boolean excavated, UUID placer, String placerName) {
    }

    /** One level's placed eggs' marks, and the snifflets on file not yet grown (saved in the level's own storage). */
    static final class Marks extends SavedData {
        private static final String NAME = "headinajar_egg_marks";
        private final Map<Long, Mark> marks = new HashMap<>();
        private final Set<UUID> nursery = new LinkedHashSet<>();

        static Marks of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Marks::new, Marks::load, null), NAME);
        }

        @Nullable
        Mark get(BlockPos pos) {
            return marks.get(pos.asLong());
        }

        void put(BlockPos pos, Mark m) {
            marks.put(pos.asLong(), m);
            setDirty();
        }

        @Nullable
        Mark remove(BlockPos pos) {
            Mark was = marks.remove(pos.asLong());
            if (was != null) setDirty();
            return was;
        }

        void nursery(UUID id, boolean in) {
            if (in ? nursery.add(id) : nursery.remove(id)) setDirty();
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            marks.forEach((k, m) -> {
                CompoundTag t = new CompoundTag();
                t.putLong("pos", k);
                if (m.excavated()) t.putBoolean("excavated", true);
                t.putUUID("placer", m.placer());
                t.putString("name", m.placerName());
                list.add(t);
            });
            tag.put("marks", list);
            ListTag young = new ListTag();
            for (UUID id : nursery) young.add(NbtUtils.createUUID(id));
            tag.put("nursery", young);
            return tag;
        }

        static Marks load(CompoundTag tag, HolderLookup.Provider registries) {
            Marks m = new Marks();
            for (Tag t : tag.getList("marks", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) t;
                if (!c.hasUUID("placer")) continue;
                m.marks.put(c.getLong("pos"), new Mark(c.getBoolean("excavated"), c.getUUID("placer"), c.getString("name")));
            }
            for (Tag t : tag.getList("nursery", Tag.TAG_INT_ARRAY)) m.nursery.add(NbtUtils.loadUUID(t));
            return m;
        }
    }
}
