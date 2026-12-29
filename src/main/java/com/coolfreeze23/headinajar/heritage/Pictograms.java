package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.work.CardFilters;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.SiteIndex;
import com.coolfreeze23.headinajar.staff.work.Sites;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.2, Pictogram Filing (2.10): a pottery sherd glued to a marked Drop-Off, so staff who cannot read the labels can
 * sort by picture. A sherd's category is the data map {@code headinajar:pictogram} (sherd to category); a category takes
 * what its item tag {@code headinajar:pictogram/<category>} names, and Burn, Heart and Friend also what the game itself
 * lists (anything that burns in a furnace, anything edible, any staff wage). Plenty names nothing: it is "Everything
 * else" in clay.
 * <p>
 * The container is not the company's, and the Drop-Off lives on a Clipboard or a Job Card item, so the picture is world
 * state of its own: one a container, by position, with the face it was glued to (kept in each level's storage as
 * {@code headinajar_pictograms}). Clients are told by {@link PictoNet}, an optional payload; a game without it simply
 * does not draw them.
 * <p>
 * On a Sorting card a picture counts as one of the worker's filters at that Drop-Off, ahead of the written ones. Staff
 * who cannot read the labels (a {@code cannot.sorting} of {@code card.cannot.sorting_undead}: the zombies) read only
 * the pictures: they take a Sorting card that has a picture on one of its Drop-Offs, never put anything in a Drop-Off
 * whose only label is written, and still refuse a card with no picture at all. An item that two Drop-Offs take goes to
 * the one nearer the Pick-Up.
 */
public final class Pictograms {
    public static final String PLENTY = "plenty", BURN = "burn", HEART = "heart", FRIEND = "friend";
    /** The refusal of staff who cannot read the labels (the undead rows' {@code cannot.sorting}). */
    public static final String CANNOT_READ = "card.cannot.sorting_undead";
    /** How often a level looks at its pictures for a container that is gone (ticks). */
    static final int SWEEP = 200;

    /** A sherd's place in the filing system. */
    public record Category(String id) {
        public static final Codec<Category> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("category").forGetter(Category::id)).apply(i, Category::new));
    }

    /** The sherds' categories (not synced: only the server sorts). */
    public static final DataMapType<Item, Category> CATEGORIES = DataMapType.builder(HeadInAJar.id("pictogram"), Registries.ITEM, Category.CODEC).build();

    /**
     * A picture on a container: the face it was glued to, which way its top points (up for a side; for a top or a
     * bottom, the way the player faced, so it reads upright to them), and the sherd, kept as it was glued on (a sherd
     * the Head Gardener found keeps its "Found by" line when it comes back off).
     */
    public record Picture(Direction face, Direction up, ResourceLocation sherd, ItemStack stack) {
        public Picture {
            stack = stack.isEmpty() ? new ItemStack(BuiltInRegistries.ITEM.get(sherd)) : stack.copyWithCount(1);
        }

        public Picture(Direction face, Direction up, ResourceLocation sherd) {
            this(face, up, sherd, ItemStack.EMPTY);
        }

        public Item item() {
            return BuiltInRegistries.ITEM.get(sherd);
        }

        /** The sherd itself, to hand back or drop. */
        public ItemStack sherdStack() {
            return stack.copy();
        }
    }

    /** Tests: every item an illiterate worker filed into a picture ("employer|item|pos"), newest last. */
    public static final List<String> FILED = new CopyOnWriteArrayList<>();

    private Pictograms() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterDataMapTypesEvent e) -> e.register(CATEGORIES));
        // after a claim mod has had its say on the use (they cancel it before us)
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, false, PlayerInteractEvent.RightClickBlock.class, Pictograms::use);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Pictograms::broken);
        NeoForge.EVENT_BUS.addListener(Pictograms::sent);
        NeoForge.EVENT_BUS.addListener(Pictograms::tick);
    }

    // --- categories ---------------------------------------------------------------------------------------------------

    /** The category a stack files under as a picture (a sherd's), or null: it is not a pictogram. */
    @Nullable
    public static String category(ItemStack stack) {
        if (stack.isEmpty()) return null;
        Category c = stack.getItemHolder().getData(CATEGORIES);
        return c == null ? null : c.id();
    }

    @Nullable
    public static String category(Picture p) {
        return p == null ? null : category(new ItemStack(p.item()));
    }

    public static TagKey<Item> tag(String category) {
        return TagKey.create(Registries.ITEM, HeadInAJar.id("pictogram/" + category));
    }

    /** Whether a picture of this category takes this stack by name (Plenty names nothing: it takes what is left). */
    public static boolean fits(@Nullable String category, ItemStack stack) {
        if (category == null || PLENTY.equals(category) || stack.isEmpty()) return false;
        if (stack.is(tag(category))) return true;
        return switch (category) {
            case BURN -> stack.getBurnTime(RecipeType.SMELTING) > 0;
            case HEART -> stack.has(DataComponents.FOOD);
            case FRIEND -> StaffTable.anyWage(stack);
            default -> false;
        };
    }

    /** A category's name and what it takes, as the glue line says them. */
    public static Component name(String category) {
        return com.coolfreeze23.headinajar.supplier.Lines.of("pictogram.headinajar." + category);
    }

    public static Component takes(String category) {
        return com.coolfreeze23.headinajar.supplier.Lines.of("pictogram.headinajar." + category + ".takes");
    }

    // --- the pictures in a level ------------------------------------------------------------------------------------

    /** The picture on the container at {@code pos}, or null (server). */
    @Nullable
    public static Picture at(Level level, BlockPos pos) {
        return level instanceof ServerLevel server ? Board.of(server).get(pos) : null;
    }

    /** Glues a picture on (tests and the use). */
    public static void put(ServerLevel level, BlockPos pos, Picture p) {
        Board.of(level).put(pos, p);
        PictoNet.changed(level, pos, p);
    }

    /** Takes a picture off (nothing dropped); returns what was there, or null. */
    @Nullable
    public static Picture remove(ServerLevel level, BlockPos pos) {
        Picture was = Board.of(level).remove(pos);
        if (was != null) PictoNet.changed(level, pos, null);
        return was;
    }

    /** The pictures in a chunk (what a client is sent with it). */
    public static Map<BlockPos, Picture> inChunk(ServerLevel level, ChunkPos chunk) {
        return Board.of(level).inChunk(chunk);
    }

    /** Where a refusal at a block shows: its block entity, or the block's centre. */
    static Refuser here(Level level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (be != null) return Refuser.at(be);
        net.minecraft.world.phys.Vec3 centre = net.minecraft.world.phys.Vec3.atCenterOf(pos);
        return () -> centre;
    }

    /** Whether a block is a container staff could be sent to (as the Clipboard sees it). */
    static boolean container(Level level, BlockPos pos, @Nullable Direction face) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, face) != null
                || level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null) != null;
    }

    // --- Sorting --------------------------------------------------------------------------------------------------------

    /** Whether staff of this row cannot read the labels (the undead: zombies, husks, drowned and their kin). */
    public static boolean illiterate(@Nullable WorkTable.Spec spec) {
        return spec != null && !spec.can(WorkTable.SORTING) && CANNOT_READ.equals(spec.cannotKey(WorkTable.SORTING));
    }

    /** The pictures on an order's Drop-Offs in this level, by stop (none for an order of another dimension). */
    static Map<Order.Stop, String> pictures(ServerLevel level, Order o) {
        Map<Order.Stop, String> out = new LinkedHashMap<>();
        if (o.clock().isPresent() && !o.clock().get().dimension().equals(level.dimension())) return out;
        Board board = Board.of(level);
        if (board.isEmpty()) return out;
        for (Order.Stop s : o.dropOffs()) {
            String c = category(board.get(s.pos()));
            if (c != null) out.put(s, c);
        }
        return out;
    }

    /**
     * Whether a worker who cannot read may still take this card: a Sorting card with a picture on one of its Drop-Offs,
     * for a species that hauls.
     */
    public static boolean readsPictures(Mob mob, WorkTable.Spec spec, Order o) {
        if (!WorkTable.SORTING.equals(o.job()) || !illiterate(spec) || !spec.card() || !spec.can(WorkTable.HAULING)) return false;
        return mob.level() instanceof ServerLevel level && !pictures(level, o).isEmpty();
    }

    /**
     * Where a stack may go on a card, best first. Hauling, and a Sorting card with no picture worked by someone who
     * can read, exactly as before ({@link CardFilters#destinations}). Otherwise each Drop-Off names the stack by its
     * picture's category (one filter) and then by as many written filters as the worker's grade has left (a card
     * printed before 0.7.2: its own filter, if the picture has not used the one); a reader who cannot read sees only the
     * pictures. Named Drop-Offs come first (nearest the Pick-Up first), then "Everything else" and Plenty, then open
     * ones (a Drop-Off with no label at all; for one who cannot read, also none written).
     */
    public static List<Order.Stop> destinations(@Nullable ServerLevel level, Order o, ItemStack stack, boolean sorting, @Nullable CardFilters f,
                                                int allowance, boolean literate) {
        if (!sorting || level == null) return CardFilters.destinations(o, stack, sorting, f, allowance);
        Map<Order.Stop, String> pictures = pictures(level, o);
        if (pictures.isEmpty() && literate) return CardFilters.destinations(o, stack, true, f, allowance);
        boolean printed = f != null && f.printed();
        List<Order.Stop> named = new ArrayList<>(), open = new ArrayList<>(), fallback = new ArrayList<>();
        for (Order.Stop s : o.dropOffs()) {
            String category = pictures.get(s);
            boolean labelled = category != null && !PLENTY.equals(category);
            List<ItemStack> written = List.of();
            if (literate) {
                int room = (printed ? Math.max(1, allowance) : 1) - (labelled ? 1 : 0);
                if (room > 0) {
                    if (printed) written = f.read(s, room);
                    else if (!s.filter().isEmpty()) written = List.of(s.filter());
                }
            }
            boolean matches = labelled && fits(category, stack);
            for (ItemStack filter : written) matches |= ItemStack.isSameItem(filter, stack);
            if (matches) named.add(s);
            else if (s.everythingElse() || PLENTY.equals(category)) fallback.add(s);
            else if (!labelled && written.isEmpty() && (literate || unwritten(s, f))) open.add(s);
        }
        if (!named.isEmpty()) {
            if (named.size() > 1 && !o.pickUps().isEmpty()) {
                BlockPos from = o.pickUps().get(0).pos();
                named.sort(Comparator.comparingDouble(s -> s.pos().distSqr(from)));
            }
            return named;
        }
        fallback.addAll(open);
        return fallback;
    }

    /** A Drop-Off with no written filter at all (its own or an extra). */
    private static boolean unwritten(Order.Stop s, @Nullable CardFilters f) {
        if (!s.filter().isEmpty()) return false;
        return f == null || f.read(s, Integer.MAX_VALUE).isEmpty();
    }

    /** Whether there is a picture on this Drop-Off (a misfile goes into the wrong picture, where it can be seen). */
    public static boolean pictured(ServerLevel level, Order.Stop s) {
        return at(level, s.pos()) != null;
    }

    /**
     * A stack delivered by a worker on Sorting: one who cannot read, putting it into a picture, earns its employer
     * Hieroglyphics.
     */
    public static void delivered(ServerLevel level, Mob mob, Order.Stop to, ItemStack what) {
        if (!illiterate(WorkTable.of(mob)) || at(level, to.pos()) == null) return;
        WorkerData d = Workforce.data(mob);
        if (d == null || d.employer == null) return;
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) FILED.add(d.employer + "|" + BuiltInRegistries.ITEM.getKey(what.getItem()) + "|" + to.pos().toShortString());
        ServerPlayer employer = level.getServer().getPlayerList().getPlayer(d.employer);
        if (employer != null) com.coolfreeze23.headinajar.Advance.grant(employer, "hieroglyphics");
    }

    // --- the player's hand ------------------------------------------------------------------------------------------

    /**
     * A use on a block: a sherd glued to a marked Drop-Off, a brick refused, or (sneaking, empty hand) a picture taken
     * back. Anything else is left to the game.
     */
    static void use(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) return;
        InteractionResult r = use(player, level, event.getPos(), event.getFace(), event.getHand(), event.getItemStack());
        if (r != null) {
            event.setCanceled(true);
            event.setCancellationResult(r);
        }
    }

    /** The use itself (tests call it): null to leave the click to the game, else what it did. */
    @Nullable
    public static InteractionResult use(ServerPlayer player, ServerLevel level, BlockPos pos, @Nullable Direction face, InteractionHand hand, ItemStack held) {
        if (face == null) face = Direction.UP;
        Board board = Board.of(level);
        // Sneak and Use with an empty hand: the picture comes off
        if (hand == InteractionHand.MAIN_HAND && held.isEmpty() && player.isSecondaryUseActive()) {
            Picture p = board.get(pos);
            if (p == null) return null;
            if (!mayTouch(player, level, pos)) return InteractionResult.FAIL;
            remove(level, pos);
            ItemStack sherd = p.sherdStack();
            if (!player.getInventory().add(sherd)) player.drop(sherd, false);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT_FAIL, SoundSource.BLOCKS, 0.8f, 1.2f);
            player.displayClientMessage(com.coolfreeze23.headinajar.supplier.Lines.of("message.headinajar.pictogram.off"), true);
            player.swing(hand, true);
            return InteractionResult.SUCCESS;
        }
        String category = category(held);
        boolean brick = held.is(Items.BRICK);
        if (category == null && !brick) return null;
        // a decorated pot takes its sherds the game's way; a block that holds nothing is not a Drop-Off
        if (level.getBlockState(pos).getBlock() instanceof DecoratedPotBlock || !container(level, pos, face)) return null;
        boolean marked = marked(player, level, pos);
        Refuser here = here(level, pos);
        if (brick) {
            if (!marked) return null;
            Refusals.deny(player, here, "pictogram.brick");
            return InteractionResult.FAIL;
        }
        if (!marked) {
            // someone with no business in filing is left alone: the chest opens as it always did
            if (!concerned(player, level, pos)) return null;
            Refusals.deny(player, here, "pictogram.unmarked");
            return InteractionResult.FAIL;
        }
        if (!mayTouch(player, level, pos)) return InteractionResult.FAIL;
        if (board.get(pos) != null) {
            Refusals.deny(player, here, "pictogram.one");
            return InteractionResult.FAIL;
        }
        Direction up = face.getAxis() != Direction.Axis.Y ? Direction.UP
                : face == Direction.UP ? player.getDirection() : player.getDirection().getOpposite();
        put(level, pos, new Picture(face, up, BuiltInRegistries.ITEM.getKey(held.getItem()), held));
        held.consume(1, player);
        level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1f, 1f);
        player.displayClientMessage(com.coolfreeze23.headinajar.supplier.Lines.of("message.headinajar.pictogram.on", name(category), takes(category)), true);
        com.coolfreeze23.headinajar.clarity.Memos.send(player, com.coolfreeze23.headinajar.clarity.Memos.Memo.PICTOGRAMS);
        player.swing(hand, true);
        return InteractionResult.SUCCESS;
    }

    /**
     * Whether a player may put a picture on, or take one off, a container: spawn protection and the vanilla lock hold
     * (a locked container says so itself); a claim mod has already refused the use if it would.
     */
    static boolean mayTouch(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (!player.mayBuild() || !level.mayInteract(player, pos)) {
            Refusals.deny(player, here(level, pos), "pictogram.not_yours");
            return false;
        }
        return !(level.getBlockEntity(pos) instanceof BaseContainerBlockEntity c) || c.canOpen(player);
    }

    /**
     * Whether a container is a marked Drop-Off of this player's: on a Clipboard or a Job Card they carry, or on a card
     * in the rack of a loaded Time Clock they own or are trusted at whose site holds it (or a card one of its staff
     * holds).
     */
    public static boolean marked(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (dropOffOn(inv.getItem(i), level, pos)) return true;
        for (SiteIndex.Site s : SiteIndex.get(level).all()) {
            if (!Workforce.inBox(s.pos(), pos)) continue;
            TimeClockBlockEntity clock = Sites.clock(level, GlobalPos.of(level.dimension(), s.pos()));
            if (clock == null || !clock.trusts(player)) continue;
            for (int i = 0; i < clock.rack().getSlots(); i++) if (dropOffOn(clock.rack().getStackInSlot(i), level, pos)) return true;
            for (UUID id : clock.roster()) {
                Entity e = level.getEntity(id);
                WorkerData d = e instanceof Mob ? Workforce.data(e) : null;
                if (d != null && dropOffOn(d.card, level, pos)) return true;
            }
        }
        return false;
    }

    /** Someone in the filing business here: carrying a Clipboard or a Job Card, or inside a site of theirs. */
    static boolean concerned(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(WorkRegistry.CLIPBOARD.get()) || s.is(WorkRegistry.JOB_CARD.get())) return true;
        }
        return !SiteIndex.get(level).around(pos, player.getUUID()).isEmpty();
    }

    private static boolean dropOffOn(ItemStack stack, ServerLevel level, BlockPos pos) {
        if (stack.isEmpty()) return false;
        Order o = stack.is(WorkRegistry.CLIPBOARD.get()) ? Order.of(stack) : null;
        if (o == null) {
            Order.Card c = Order.card(stack);
            o = c == null ? null : c.order();
        }
        if (o == null || o.clock().isEmpty() || !o.clock().get().dimension().equals(level.dimension())) return false;
        Order.Stop s = o.stopAt(pos);
        return s != null && s.dropOff();
    }

    // --- the container goes ---------------------------------------------------------------------------------------

    /** A player breaks a labelled container: the sherd drops with it (in creative it is simply gone, as the chest is). */
    static void broken(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) return;
        Picture p = remove(level, event.getPos());
        if (p != null && !event.getPlayer().getAbilities().instabuild) Block.popResource(level, event.getPos(), p.sherdStack());
    }

    /** Every so often a level drops the sherds of containers gone some other way (an explosion, a command). */
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % SWEEP != 0) return;
        Board board = Board.of(level);
        if (board.isEmpty()) return;
        for (Map.Entry<BlockPos, Picture> e : board.all().entrySet()) {
            BlockPos pos = e.getKey();
            if (!level.isLoaded(pos) || container(level, pos, e.getValue().face())) continue;
            remove(level, pos);
            Block.popResource(level, pos, e.getValue().sherdStack());
        }
    }

    /** A chunk sent to a player: the pictures in it go with it. */
    static void sent(ChunkWatchEvent.Sent event) {
        PictoNet.sendChunk(event.getPlayer(), event.getLevel(), event.getPos());
    }

    // --- saved ------------------------------------------------------------------------------------------------------

    /** One level's pictures (saved in the level's own storage). */
    public static final class Board extends SavedData {
        private static final String NAME = "headinajar_pictograms";
        private final Map<Long, Picture> pictures = new HashMap<>();

        public static Board of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Board::new, Board::load, null), NAME);
        }

        @Nullable
        public Picture get(BlockPos pos) {
            return pictures.get(pos.asLong());
        }

        void put(BlockPos pos, Picture p) {
            pictures.put(pos.asLong(), p);
            setDirty();
        }

        @Nullable
        Picture remove(BlockPos pos) {
            Picture was = pictures.remove(pos.asLong());
            if (was != null) setDirty();
            return was;
        }

        boolean isEmpty() {
            return pictures.isEmpty();
        }

        Map<BlockPos, Picture> all() {
            Map<BlockPos, Picture> out = new LinkedHashMap<>();
            pictures.forEach((k, v) -> out.put(BlockPos.of(k), v));
            return out;
        }

        Map<BlockPos, Picture> inChunk(ChunkPos chunk) {
            Map<BlockPos, Picture> out = new LinkedHashMap<>();
            if (pictures.isEmpty()) return out;
            pictures.forEach((k, v) -> {
                BlockPos p = BlockPos.of(k);
                if (p.getX() >> 4 == chunk.x && p.getZ() >> 4 == chunk.z) out.put(p, v);
            });
            return out;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            pictures.forEach((k, v) -> {
                CompoundTag t = new CompoundTag();
                t.putLong("pos", k);
                t.putString("face", v.face().getSerializedName());
                t.putString("up", v.up().getSerializedName());
                t.putString("sherd", v.sherd().toString());
                // a sherd with something on it (a name, the Head Gardener's line) is kept whole
                if (!v.stack().getComponentsPatch().isEmpty()) t.put("stack", v.stack().save(registries));
                list.add(t);
            });
            tag.put("pictures", list);
            return tag;
        }

        public static Board load(CompoundTag tag, HolderLookup.Provider registries) {
            Board b = new Board();
            for (Tag t : tag.getList("pictures", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) t;
                Direction face = Direction.byName(c.getString("face")), up = Direction.byName(c.getString("up"));
                ResourceLocation sherd = ResourceLocation.tryParse(c.getString("sherd"));
                if (face == null || sherd == null) continue;
                ItemStack stack = c.contains("stack") ? ItemStack.parse(registries, c.get("stack")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
                b.pictures.put(c.getLong("pos"), new Picture(face, up == null ? Direction.UP : up, sherd, stack));
            }
            return b;
        }
    }
}
