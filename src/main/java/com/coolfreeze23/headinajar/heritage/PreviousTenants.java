package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.2, the Previous Tenants (2.9): twelve numbered fragments of the records of Noggin &amp; Sons (Holdings) Ltd., in
 * liquidation, written by DORIS, the system before DOLORES. One time in 20 a brushing in trail ruins turns one up beside
 * the find, by hand (or by a jar's Manipulator Arm, which brushes with its pilot's hand); one time in 10 a sniffer host's
 * Dig inside a trail ruin does. Finding a branch standard doubles both chances for that excavator. Reading one (using it) files it for that reader alone: a bit in the part of their data
 * that survives death, and a hidden advancement per fragment that unlocks its page of the handbook's appendix, "A Short
 * History of the Company". Once the file is complete, sneak-use any record to retrieve the closing slip.
 */
public final class PreviousTenants {
    public static final int FRAGMENTS = 12;
    /** A trail-ruin brushing in this many gives a fragment; a sniffer host's dig in a trail ruin, one in this many. */
    public static final int BRUSH_ODDS = 20, DIG_ODDS = 10;
    /** The kinds of find, for {@link Odds}. */
    public static final String KIND = "fragment", DIG_KIND = "fragment_dig";
    /** Kept with the player's data that survives death: a bit for each fragment read (bit 0 is Fragment 1). */
    public static final String READ = "headinajar_fragments";
    private static final String SEARCH = "headinajar_archive_search";
    /**
     * A trail ruin is buried (its start 15 blocks under the surface), and vanilla's bounds for a buried structure are its
     * pieces' box grown by 12 every way ({@code Structure.adjustBoundingBox}), which reaches the grass over it: a dig
     * counts as inside when it is within those bounds, or up to this far above them (the ground is not level).
     */
    public static final int ABOVE = 4;
    public static final String PRIOR_ART = "prior_art", COMPANY_HISTORY = "company_history";

    private PreviousTenants() {
    }

    // --- finding -----------------------------------------------------------------------------------------------------

    public static final String ADDRESS = "forwarding_address";
    private static final net.minecraft.resources.ResourceLocation BRANCH = HeadInAJar.id("archaeology/branch_records");

    /** The address is filed per excavator. Placing, copying or trading a souvenir cannot transfer it. */
    private static boolean forwarded(@Nullable Player player) {
        if (!(player instanceof ServerPlayer sp)) return false;
        AdvancementHolder holder = sp.server.getAdvancements().get(HeadInAJar.id(ADDRESS));
        return holder != null && sp.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public static int brushOdds(@Nullable Player player) {
        return forwarded(player) ? BRUSH_ODDS / 2 : BRUSH_ODDS;
    }

    public static int digOdds(@Nullable Player player) {
        return forwarded(player) ? DIG_ODDS / 2 : DIG_ODDS;
    }

    /**
     * Give each unfinished archive a limit on fruitless searches. One brush earns 1/20 of a
     * guaranteed find and a dig earns 2/20. The address doubles both. Switching methods or
     * logging out keeps prior work. Any natural find starts the count again.
     */
    private static boolean find(@Nullable Player finder, RandomSource random, String kind, BlockPos pos, int odds) {
        boolean hit = Odds.roll(random, kind, pos, odds);
        if (!(finder instanceof ServerPlayer player) || player instanceof FakePlayer || count(player) == FRAGMENTS) return hit;
        CompoundTag data = kept(player);
        int progress = data.getInt(SEARCH) + BRUSH_ODDS / odds;
        if (hit || progress >= BRUSH_ODDS) {
            data.remove(SEARCH);
            hit = true;
        } else {
            data.putInt(SEARCH, progress);
        }
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, data);
        return hit;
    }

    /** A suspicious block brushed out (see {@link Excavation#completed}). */
    static void brushed(Excavation.Find f) {
        if (BRANCH.equals(f.table()) && !f.find().isEmpty() && f.player() instanceof ServerPlayer player) {
            if (!forwarded(player)) {
                Advance.grant(player, "branch_brushed");
                if (forwarded(player)) player.sendSystemMessage(Component.translatable("branch.headinajar.filed")
                        .withStyle(ChatFormatting.GOLD));
            }
            return;
        }
        if (f.site() != Excavation.Site.TRAIL_RUINS || !find(f.player(), f.level().random, KIND, f.pos(), brushOdds(f.player()))) return;
        f.drop(FragmentItem.numbered(pick(f.player(), f.level().random)));
        found(f.player());
    }

    /**
     * A sniffer host's dig at {@code spot} has paid out at {@code at} (its nose), for {@code pilot}: inside a trail ruin,
     * normally one time in 10, a fragment comes up with whatever vanilla found.
     */
    public static void dug(ServerLevel level, BlockPos spot, Vec3 at, @Nullable ServerPlayer pilot) {
        if (!inTrailRuins(level, spot) || !find(pilot, level.random, DIG_KIND, spot, digOdds(pilot))) return;
        ItemEntity item = new ItemEntity(level, at.x, at.y, at.z, FragmentItem.numbered(pick(pilot, level.random)));
        item.setDefaultPickUpDelay();
        level.addFreshEntity(item);
        found(pilot);
    }

    private static void found(@Nullable Player finder) {
        if (finder instanceof ServerPlayer p) Advance.grant(p, PRIOR_ART);
    }

    /** Prefer unread numbers the finder does not already carry. A loose page in a pocket is not yet on file. */
    static List<Integer> unread(@Nullable Player finder) {
        List<Integer> numbers = new ArrayList<>();
        int filed = finder == null ? 0 : bits(finder);
        for (int n = 1; n <= FRAGMENTS; n++) if ((filed & (1 << (n - 1))) == 0) numbers.add(n);
        if (finder == null || numbers.size() < 2) return numbers;
        var fresh = new ArrayList<>(numbers);
        var inventory = finder.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var page = inventory.getItem(i);
            if (page.getItem() instanceof FragmentItem) fresh.remove(Integer.valueOf(FragmentItem.number(page)));
        }
        return fresh.isEmpty() ? numbers : fresh;
    }

    /** Once the entire archive is filed, physical finds can still be passed on to colleagues. */
    public static int pick(@Nullable Player finder, RandomSource random) {
        List<Integer> unread = unread(finder);
        if (unread.isEmpty()) return 1 + random.nextInt(FRAGMENTS);
        return unread.get(random.nextInt(unread.size()));
    }

    /**
     * Whether {@code pos} is inside a trail ruin: within vanilla's bounds of one (its start's box), or up to {@link #ABOVE}
     * over them. The starts are the ones the chunk refers to (as vanilla's own structure checks read them).
     */
    public static boolean inTrailRuins(ServerLevel level, BlockPos pos) {
        Structure ruins = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(BuiltinStructures.TRAIL_RUINS);
        if (ruins == null) return false;
        for (StructureStart start : level.structureManager().startsForStructure(new ChunkPos(pos), s -> s == ruins)) {
            BoundingBox box = start.getBoundingBox();
            if (pos.getX() >= box.minX() && pos.getX() <= box.maxX() && pos.getZ() >= box.minZ() && pos.getZ() <= box.maxZ()
                    && pos.getY() >= box.minY() && pos.getY() <= box.maxY() + ABOVE) return true;
        }
        return false;
    }

    // --- reading -----------------------------------------------------------------------------------------------------

    private static CompoundTag kept(Player p) {
        return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** The fragments a player has read, a bit each (bit 0 is Fragment 1). */
    public static int bits(Player p) {
        return kept(p).getInt(READ) & ((1 << FRAGMENTS) - 1);
    }

    public static boolean has(Player p, int n) {
        return n >= 1 && n <= FRAGMENTS && (bits(p) & (1 << (n - 1))) != 0;
    }

    public static int count(Player p) {
        return Integer.bitCount(bits(p));
    }

    /**
     * {@code reader} reads Fragment {@code n}: its text in their chat, and the first time it is filed: its
     * page in the appendix, Prior Art, DOLORES on the first and on the twelfth, Company History at twelve. Returns
     * whether it was new to them.
     */
    public static boolean read(ServerPlayer reader, int n) {
        if (n < 1 || n > FRAGMENTS) return false;
        boolean filed = has(reader, n);
        boolean replay = filed && reader.isShiftKeyDown() && count(reader) == FRAGMENTS;
        if (replay) closingSlip(reader);
        else reader.sendSystemMessage(line(n));
        reader.serverLevel().playSound(null, reader.getX(), reader.getY(), reader.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 1);
        if (replay) return false;
        if (filed) {
            reader.displayClientMessage(Lines.of("message.headinajar.fragment.duplicate", n), true);
            return false;
        }
        CompoundTag kept = kept(reader);
        kept.putInt(READ, kept.getInt(READ) | (1 << (n - 1)));
        reader.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        Advance.grant(reader, page(n));
        Advance.grant(reader, PRIOR_ART);
        int read = count(reader);
        reader.displayClientMessage(Lines.of("message.headinajar.fragment.filed", n, read, FRAGMENTS), true);
        if (read == 1) Memos.send(reader, Memos.Memo.DORIS_FIRST);
        if (read == FRAGMENTS) {
            kept.remove(SEARCH);
            Advance.grant(reader, COMPANY_HISTORY);
            ReceiversCopy.award(reader);
            closingSlip(reader);
            Memos.send(reader, Memos.Memo.DORIS_FILE);
        }
        return true;
    }

    /** Filed with the records, independent of the handbook and the player's optional memo notifications. */
    private static void closingSlip(ServerPlayer reader) {
        reader.sendSystemMessage(Lines.of("doris.headinajar.receivers").withStyle(ChatFormatting.GOLD)
                .append(" ").append(Lines.of("doris.headinajar.return").withStyle(ChatFormatting.WHITE))
                .append("\n").append(Lines.of("doris.headinajar.transfer").withStyle(ChatFormatting.WHITE)));
    }

    /** The hidden advancement (no display) that unlocks Fragment {@code n}'s page of the appendix. */
    public static String page(int n) {
        return "fragment_" + n;
    }

    /** A fragment as its reader sees it in chat: from DORIS, its number, its text. */
    public static MutableComponent line(int n) {
        return Lines.of("doris.headinajar.from").withStyle(ChatFormatting.GOLD).append(" ")
                .append(Lines.of("doris.headinajar.fragment", n, Lines.of(text(n))).withStyle(ChatFormatting.WHITE));
    }

    /** Fragment {@code n}'s text. */
    public static String text(int n) {
        return "doris.headinajar.fragment." + n;
    }

    /** Fragment {@code n}'s name (Personnel Record, Fragment 7). */
    public static Component name(int n) {
        return Component.translatable("item.headinajar.personnel_record.numbered", n);
    }
}
