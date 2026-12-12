package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.staff.Band;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.3, Grief to Joy (3.4). Every Ghast Tear the company makes carries its donor ({@link TearDonor}): the Grief
 * Counsellor's dawn tear and a Weeping Glands tear. Eight of them crafted round soul sand make a dried ghast that
 * remembers the donor who gave most (its {@code custom_data.headinajar_donation}, and a lore line any game shows). The
 * placed block has no block entity, so its donation is kept in the level's storage by position
 * ({@code headinajar_dried_ghasts}), back on the item if it is broken, and read when the ghastling it hydrates into
 * appears there ({@link Graduates#born}). When that ghastling grows up, the Counsellor that cried it gets +15 and its
 * first happy line at its next dawn ({@link #dawn}), from a queue kept by staff number ({@code headinajar_grief_to_joy}),
 * since a head can be moved in the meantime.
 * <p>
 * The tears work without the supplier (they are vanilla's); the dried ghast exists only with it, keyed by id.
 */
public final class Tears {
    /** The donation on a dried ghast item's custom data. */
    public static final String DONATION = "headinajar_donation";
    /** A grown ghastling's Counsellor gains this much at its next dawn. */
    public static final int JOY = 15;

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HeadInAJar.MOD_ID);
    /** Who cried a tear (0.8.3). An older game on this server is refused at the door, as for any new item. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TearDonor>> DONOR = COMPONENTS.register("tear_donor",
            () -> DataComponentType.<TearDonor>builder().persistent(TearDonor.CODEC).networkSynchronized(TearDonor.STREAM).cacheEncoding().build());

    /** Tests: every dried ghast crafted with a donation ("id|given|pure|sad"), newest last. */
    public static final List<String> CRAFTED = new CopyOnWriteArrayList<>();

    private Tears() {
    }

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.NORMAL, false, BlockEvent.EntityPlaceEvent.class, Tears::placed);
        NeoForge.EVENT_BUS.addListener(Tears::drops);
        NeoForge.EVENT_BUS.addListener(Tears::craftedBy);
    }

    // --- the tears --------------------------------------------------------------------------------------------------

    /** A Grief Counsellor's tears at dawn: {@code count} of them, carrying the head (its number, name and mood). */
    public static ItemStack counsellor(JarredHeadBlockEntity head, @Nullable StaffFile f, int count) {
        ItemStack tears = new ItemStack(Items.GHAST_TEAR, count);
        int number = f == null || !f.filed() ? 0 : f.number;
        Component who = f == null || !f.filed() ? Component.translatable("entity.minecraft.ghast") : Staff.name(f);
        return new TearDonor(TearDonor.COUNSELLOR, number, who, f != null && Band.of(f).low()).onto(tears);
    }

    /** A Weeping Glands tear: it carries whoever wears the gene (a body, a host, a mecha). */
    public static ItemStack glands(LivingEntity wearer, ItemStack tear) {
        StaffFile f = wearer instanceof Player ? null : Staff.of(wearer);
        return new TearDonor(TearDonor.GLANDS, f == null ? 0 : f.number, Component.literal(wearer.getName().getString()), false).onto(tear);
    }

    // --- the dried ghast --------------------------------------------------------------------------------------------

    /**
     * What a dried ghast was made of: the donor who gave most of its tears (ties go to the first in the grid), how many
     * it gave, whether all eight were that one donor's, and whether all eight were cried by a Disengaged head.
     */
    public record Donation(TearDonor donor, int given, boolean pure, boolean sad) {
        public CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.put("donor", donor.save());
            t.putInt("given", given);
            if (pure) t.putBoolean("pure", true);
            if (sad) t.putBoolean("sad", true);
            return t;
        }

        @Nullable
        public static Donation load(CompoundTag t) {
            if (t == null || !t.contains("donor")) return null;
            TearDonor d = TearDonor.load(t.get("donor"));
            return d == null ? null : new Donation(d, t.getInt("given"), t.getBoolean("pure"), t.getBoolean("sad"));
        }

        /** "Gerald (Ghast)": the Counsellor's name and kind, or the gene wearer's name, for a file line. */
        public Component from() {
            if (TearDonor.GLANDS.equals(donor.kind())) return donor.who();
            return Lines.of("staff.headinajar.donor.named", donor.who(), Component.translatable("entity.minecraft.ghast"));
        }
    }

    /** The donation of the tears in a crafting grid, or null when none carries a donor. */
    @Nullable
    public static Donation donation(Iterable<ItemStack> grid) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, TearDonor> donors = new HashMap<>();
        int tears = 0, sad = 0;
        for (ItemStack s : grid) {
            if (!s.is(Items.GHAST_TEAR)) continue;
            tears++;
            TearDonor d = TearDonor.of(s);
            if (d == null) continue;
            if (d.sad()) sad++;
            counts.merge(d.id(), 1, Integer::sum);
            donors.putIfAbsent(d.id(), d);
        }
        if (counts.isEmpty()) return null;
        String best = null;
        for (var e : counts.entrySet()) if (best == null || e.getValue() > counts.get(best)) best = e.getKey();
        TearDonor top = donors.get(best);
        int given = counts.get(best);
        TearDonor plain = new TearDonor(top.kind(), top.number(), top.who(), false);
        return new Donation(plain, given, given == tears, tears > 0 && sad == tears);
    }

    /** The donation on a dried ghast item, or null. */
    @Nullable
    public static Donation donation(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || !data.contains(DONATION) ? null : Donation.load(data.copyTag().getCompound(DONATION));
    }

    /** Writes a donation onto a dried ghast item, in place, with its lore line ("From the tears of ..."). */
    public static void write(ItemStack stack, @Nullable Donation d) {
        if (d == null || donation(stack) != null) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.put(DONATION, d.save()));
        Component line = Lines.of("lore.headinajar.donation", d.donor().title()).withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GRAY));
        stack.set(DataComponents.LORE, stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).withLineAdded(line));
    }

    public static boolean isDriedGhast(ItemStack stack) {
        return !stack.isEmpty() && Airship.DRIED_GHAST.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    /**
     * A shaped craft's result (the mixin on {@code ShapedRecipe.assemble}, which every crafting table and crafter goes
     * through): a dried ghast made of tears that carry donors remembers them.
     */
    public static void assembled(CraftingInput input, ItemStack result) {
        if (!isDriedGhast(result)) return;
        Donation d = donation(input.items());
        if (d == null) return;
        write(result, d);
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) CRAFTED.add(d.donor().id() + "|" + d.given() + "|" + d.pure() + "|" + d.sad());
    }

    /** A player crafted a dried ghast all of whose tears a Disengaged head cried: DOLORES has noticed. */
    static void craftedBy(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isDriedGhast(event.getCrafting())) return;
        List<ItemStack> grid = new ArrayList<>();
        for (int i = 0; i < event.getInventory().getContainerSize(); i++) grid.add(event.getInventory().getItem(i));
        Donation d = donation(grid);
        if (d != null && d.pure() && d.sad()) Memos.send(player, Memos.Memo.SAD_TEARS);
    }

    /** A player places a dried ghast: its donation, and who placed it, are kept where it stands. */
    static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !Airship.DRIED_GHAST.equals(BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock()))) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            Marks.of(level).remove(event.getPos());
            return;
        }
        // NeoForge puts the stack back as it was before the place for the event: the hand still holds the dried ghast
        ItemStack held = isDriedGhast(player.getMainHandItem()) ? player.getMainHandItem() : player.getOffhandItem();
        placed(level, event.getPos(), player, donation(held));
    }

    /** The mark of a dried ghast placed at {@code pos} by {@code player} (tests call it directly). */
    public static void placed(ServerLevel level, BlockPos pos, ServerPlayer player, @Nullable Donation d) {
        Marks marks = Marks.of(level);
        if (d != null || Graduates.onSite(level, pos, player.getUUID())) marks.put(pos, new Mark(d, player.getUUID(), player.getGameProfile().getName()));
        else marks.remove(pos);
    }

    /** A dried ghast broken with drops: its donation goes back onto the item; the mark is gone from the block. */
    static void drops(BlockDropsEvent event) {
        if (!Airship.DRIED_GHAST.equals(BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()))) return;
        Mark m = Marks.of(event.getLevel()).remove(event.getPos());
        if (m == null || m.donation() == null) return;
        for (var item : event.getDrops()) if (isDriedGhast(item.getItem())) write(item.getItem(), m.donation());
    }

    /** The mark of the dried ghast at a block, or null. */
    @Nullable
    public static Mark markAt(ServerLevel level, BlockPos pos) {
        return Marks.of(level).get(pos);
    }

    /** Takes the mark at a block (the ghastling that hydrated there has come for it). */
    @Nullable
    static Mark take(ServerLevel level, BlockPos pos) {
        return Marks.of(level).remove(pos);
    }

    // --- the Counsellor's joy ---------------------------------------------------------------------------------------

    /** A ghastling cried by Counsellor {@code number} has been born ({@code grown} false) or grown up: told at its dawn. */
    static void owed(ServerLevel level, int number, int ghast, boolean grown) {
        if (number <= 0) return;
        Joy.of(level).add(number, ghast, grown, Staff.day(level));
    }

    /**
     * A plinth head's dawn (called before its desk job): a Grief Counsellor whose ghastling was born has it on its file
     * ("Gave rise to No. 0107, day 14."); one whose ghastling has grown up gains {@value #JOY} and says its first
     * happy line. Returns whether it said that line (its dawn's tear then says nothing over it).
     */
    public static boolean dawn(ServerLevel level, JarredHeadBlockEntity head, StaffFile f) {
        if (f == null || !f.filed() || !"ghast".equals(com.coolfreeze23.headinajar.staff.StaffTable.desk(head.entityType()))) return false;
        List<Joy.Owed> owed = Joy.of(level).take(f.number);
        if (owed.isEmpty()) return false;
        boolean joy = false;
        for (Joy.Owed o : owed) {
            if (o.grown()) {
                com.coolfreeze23.headinajar.staff.StaffBlocks.adjust(f, JOY);
                joy = true;
            } else {
                f.note("gave_rise", o.day(), Staff.number(o.ghast()));
            }
        }
        head.setStaff(f);
        if (joy) {
            com.coolfreeze23.headinajar.block.HeadSpeak.say(head, null, Lines.of("desk.headinajar.ghast.joy.noise"), Lines.of("desk.headinajar.ghast.joy.hr"));
            if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) JOYS.add(head.getBlockPos().toShortString() + "|" + f.number);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, head.getBlockPos().getX() + 0.5, head.getBlockPos().getY() + 1.0,
                    head.getBlockPos().getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0);
        }
        return joy;
    }

    /** Tests: every Counsellor made happy ("x, y, z|number"), newest last. */
    public static final List<String> JOYS = new CopyOnWriteArrayList<>();

    /** What is owed, for tests: how many events wait for a staff number. */
    public static int owedTo(ServerLevel level, int number) {
        return Joy.of(level).waiting(number);
    }

    // --- saved ------------------------------------------------------------------------------------------------------

    /** A placed dried ghast's mark: what it was made of (or null), and who placed it. */
    public record Mark(@Nullable Donation donation, UUID placer, String placerName) {
    }

    /** One level's placed dried ghasts' marks. */
    static final class Marks extends SavedData {
        private static final String NAME = "headinajar_dried_ghasts";
        private final Map<Long, Mark> marks = new HashMap<>();

        static Marks of(net.minecraft.world.level.LevelAccessor level) {
            return ((ServerLevel) level).getDataStorage().computeIfAbsent(new SavedData.Factory<>(Marks::new, Marks::load, null), NAME);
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

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            marks.forEach((k, m) -> {
                CompoundTag t = new CompoundTag();
                t.putLong("pos", k);
                if (m.donation() != null) t.put("donation", m.donation().save());
                t.putUUID("placer", m.placer());
                t.putString("name", m.placerName());
                list.add(t);
            });
            tag.put("marks", list);
            return tag;
        }

        static Marks load(CompoundTag tag, HolderLookup.Provider registries) {
            Marks m = new Marks();
            for (Tag t : tag.getList("marks", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) t;
                if (!c.hasUUID("placer")) continue;
                m.marks.put(c.getLong("pos"), new Mark(Donation.load(c.getCompound("donation")), c.getUUID("placer"), c.getString("name")));
            }
            return m;
        }
    }

    /** What is owed to Grief Counsellors, by staff number, kept by the server (the Overworld's storage). */
    static final class Joy extends SavedData {
        private static final String NAME = "headinajar_grief_to_joy";

        record Owed(int ghast, boolean grown, long day) {
        }

        private final Map<Integer, List<Owed>> owed = new HashMap<>();

        static Joy of(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Joy::new, Joy::load, null), NAME);
        }

        void add(int number, int ghast, boolean grown, long day) {
            owed.computeIfAbsent(number, n -> new ArrayList<>()).add(new Owed(ghast, grown, day));
            setDirty();
        }

        List<Owed> take(int number) {
            List<Owed> o = owed.remove(number);
            if (o == null) return List.of();
            setDirty();
            return o;
        }

        int waiting(int number) {
            return owed.getOrDefault(number, List.of()).size();
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            owed.forEach((n, events) -> {
                for (Owed o : events) {
                    CompoundTag t = new CompoundTag();
                    t.putInt("to", n);
                    t.putInt("ghast", o.ghast());
                    if (o.grown()) t.putBoolean("grown", true);
                    t.putLong("day", o.day());
                    list.add(t);
                }
            });
            tag.put("owed", list);
            return tag;
        }

        static Joy load(CompoundTag tag, HolderLookup.Provider registries) {
            Joy j = new Joy();
            for (Tag t : tag.getList("owed", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) t;
                j.owed.computeIfAbsent(c.getInt("to"), n -> new ArrayList<>()).add(new Owed(c.getInt("ghast"), c.getBoolean("grown"), c.getLong("day")));
            }
            return j;
        }
    }
}
