package com.coolfreeze23.headinajar.sniffer;

import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.staff.Band;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The Head Gardener (0.8.1): what a fed sniffer head does with its dawn find. Each find goes into a container touching
 * the plinth (as the allay's calls do); else, a seed, onto empty farmland within 4, planted; else by the bowl as before.
 * Engaged for seven dawns running, it finds a Snort Pottery Sherd once, and the count starts again. Everything it finds
 * carries a quiet "Found by" note (vanilla's custom data and lore: no new component), and paying a sniffer head its wage
 * with a seed it found itself earns the hidden advancement Self-Funding.
 */
public final class HeadGardener {
    /** Engaged dawns in a row for the sherd. */
    public static final int GRANDMOTHER = 7;
    /** How far it plants (blocks across, and down and up from the plinth). */
    public static final int PLANT_REACH = 4, PLANT_DOWN = 2, PLANT_UP = 1;
    /** The find's note, in its custom data: the finder's staff number and its name as a history line keeps it. */
    public static final String FOUND_BY = "headinajar_found_by";
    /** The hidden advancement's event. */
    public static final String SELF_FUNDING = "self_funding";
    private static final String DESK = "desk.headinajar.sniffer.";

    private HeadGardener() {
    }

    /** Where each find went, for tests (newest last: "x, y, z|item|container", "|planted", "|bowl"). */
    private static final List<String> WENT = new ArrayList<>();

    public static List<String> went() {
        return WENT;
    }

    /**
     * A fed sniffer head's dawn job: over soil a sniffer digs, it rolls vanilla's sniffer dig table and puts what it found
     * away; the Engaged count and the grandmother picture; and the Talent Scout's shortlist.
     */
    public static void dawn(ServerLevel level, BlockPos pos, JarredHeadBlockEntity head, StaffFile f) {
        boolean said = false;
        if (level.getBlockState(pos.below()).is(BlockTags.SNIFFER_DIGGABLE_BLOCK)) {
            boolean planted = false;
            for (ItemStack s : DeskJobs.roll(level, BuiltInLootTables.SNIFFER_DIGGING, EntityType.SNIFFER, head, LootContextParamSets.GIFT)) {
                planted |= put(level, head, f, mark(s, f, level), true);
            }
            level.playSound(null, pos, SoundEvents.SNIFFER_DROP_SEED, SoundSource.BLOCKS, 1, 1);
            line(head, planted ? "sniffer.planted" : "sniffer.found");
            said = true;
            if (planted && f.employer != null) {
                ServerPlayer employer = level.getServer().getPlayerList().getPlayer(f.employer);
                if (employer != null) Memos.send(employer, Memos.Memo.HEAD_GARDENER);
            }
            // seven Engaged dawns running: the picture, once, then the count starts again
            head.engagedDawns = Band.of(f) == Band.ENGAGED ? head.engagedDawns + 1 : 0;
            if (head.engagedDawns >= GRANDMOTHER) {
                head.engagedDawns = 0;
                put(level, head, f, mark(new ItemStack(Items.SNORT_POTTERY_SHERD), f, level), false);
                level.playSound(null, pos, SoundEvents.SNIFFER_HAPPY, SoundSource.BLOCKS, 1, 1);
                line(head, "sniffer.grandmother");
            }
            head.setChanged();
        }
        TalentScout.dawn(level, head, f, said);
    }

    private static void line(JarredHeadBlockEntity head, String key) {
        head.say(Lines.of("desk.headinajar." + key), null);
        DeskJobs.said().add(head.getBlockPos().toShortString() + "|" + key);
    }

    // --- the note ------------------------------------------------------------------------------------------------------

    /** Marks a find with its finder: the staff number in custom data, "Found by Bessie, No. 0042." as lore. */
    public static ItemStack mark(ItemStack stack, StaffFile f, ServerLevel level) {
        if (stack.isEmpty() || f == null) return stack;
        CompoundTag note = new CompoundTag();
        note.putInt("Number", f.number);
        note.putString("By", TalentScout.scoutArg(f));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.put(FOUND_BY, note));
        Component lore = Lines.of("lore.headinajar.found_by", Staff.name(f), Staff.number(f.number))
                .withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(true));
        stack.set(DataComponents.LORE, new ItemLore(List.of(lore)));
        return stack;
    }

    /** The staff number of the head that found this, or -1. */
    public static int finder(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return -1;
        CompoundTag t = data.getUnsafe();
        return t.contains(FOUND_BY) ? t.getCompound(FOUND_BY).getInt("Number") : -1;
    }

    /** Whether this is a wage the head found itself. */
    public static boolean ownFind(ItemStack stack, StaffFile f) {
        return f != null && f.number > 0 && finder(stack) == f.number;
    }

    /** A sniffer head paid with a seed it found: the hidden advancement, for whoever paid (the employer at dawn). */
    public static void paid(ServerPlayer payer, StaffFile f, List<ItemStack> wage) {
        if (payer == null || f == null) return;
        for (ItemStack s : wage) {
            if (ownFind(s, f)) {
                com.coolfreeze23.headinajar.Advance.grant(payer, SELF_FUNDING);
                return;
            }
        }
    }

    // --- putting it away -----------------------------------------------------------------------------------------------

    /**
     * Puts one find away: a touching container first, then (a seed, when {@code plant}) empty farmland within reach, then
     * by the bowl. Returns whether it was planted.
     */
    static boolean put(ServerLevel level, JarredHeadBlockEntity head, StaffFile f, ItemStack stack, boolean plant) {
        BlockPos pos = head.getBlockPos();
        String item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        for (Direction d : Direction.values()) {
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(d), d.getOpposite());
            if (handler == null) continue;
            ItemStack left = ItemHandlerHelper.insertItem(handler, stack.copy(), false);
            if (left.getCount() == stack.getCount()) continue;
            level.playSound(null, pos, SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.BLOCKS, 0.6f, 0.8f);
            went(pos, item, "container");
            if (left.isEmpty()) return false;
            stack = left;
        }
        if (plant && plantNear(level, pos, stack)) {
            went(pos, item, "planted");
            return true;
        }
        DeskJobs.give(level, head, stack);
        went(pos, item, "bowl");
        return false;
    }

    private static void went(BlockPos pos, String item, String where) {
        WENT.add(pos.toShortString() + "|" + item + "|" + where);
        if (WENT.size() > 64) WENT.remove(0);
    }

    /** Plants a seed on the nearest empty farmland within reach (never breaks a block). Returns whether it did. */
    static boolean plantNear(ServerLevel level, BlockPos pos, ItemStack seed) {
        if (!(seed.getItem() instanceof BlockItem item)) return false;
        BlockState crop = item.getBlock().defaultBlockState();
        List<BlockPos> farmland = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-PLANT_REACH, -PLANT_DOWN - 1, -PLANT_REACH), pos.offset(PLANT_REACH, PLANT_UP - 1, PLANT_REACH))) {
            if (level.getBlockState(p).is(Blocks.FARMLAND) && level.getBlockState(p.above()).isAir()) farmland.add(p.immutable());
        }
        farmland.sort(Comparator.comparingDouble(p -> p.distSqr(pos)));
        for (BlockPos soil : farmland) {
            BlockPos at = soil.above();
            if (!crop.canSurvive(level, at)) continue;
            level.setBlock(at, crop, 3);
            level.gameEvent(GameEvent.BLOCK_PLACE, at, GameEvent.Context.of(crop));
            level.playSound(null, at, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1, 1);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, 6, 0.25, 0.15, 0.25, 0);
            seed.shrink(1);
            return true;
        }
        return false;
    }
}
