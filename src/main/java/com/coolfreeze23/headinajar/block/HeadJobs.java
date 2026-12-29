package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/** Resolves station jobs, Cerebral Array output and staffing bonuses for jarred heads. */
public final class HeadJobs {
    /** FE/t of a Dragon Head in a Cerebral Array with a Board Room Core. Only one Dragon Head counts: the chair at the head of the table. */
    public static final int DRAGON_HEAD = 300;
    private HeadJobs() {
    }

    public static EntityType<?> type(ItemStack stack) {
        return stack.is(ModRegistry.JARRED_HEAD.get()) ? JarredHeadItem.type(stack) : null;
    }

    /** The stored mob's record, read-only: it is the item's own tag, never copied (callers must not change it). */
    public static CompoundTag entityTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.getUnsafe().getCompound("Entity");
    }

    /** A jarred villager's profession ("librarian", "nitwit", ...), or "" for anything else. */
    public static String profession(ItemStack stack) {
        return HeadInfo.of(stack).profession();
    }

    // Station defaults apply when a species or its corresponding field is missing from the staff table.

    /**
     * Values for the {@code turret} field. {@link #LOOKOUT} and {@link #NOSE} raise alarms without attacking. The
     * sniffer also detects hostiles through walls.
     */
    public static final String LOOKOUT = "lookout", BOW = "bow", BOW_SLOWNESS = "bow_slowness", BOW_POISON = "bow_poison",
            BOW_WEAKNESS = "bow_weakness", FIREBALL = "fireball", LASER = "laser", PULSE = "pulse", BITE = "bite", SNOWBALL = "snowball",
            POTION = "potion", FANGS = "fangs", NOSE = "nose";
    public static final java.util.Set<String> TURRET_ATTACKS = java.util.Set.of(LOOKOUT, BOW, BOW_SLOWNESS, BOW_POISON, BOW_WEAKNESS, FIREBALL,
            LASER, PULSE, BITE, SNOWBALL, POTION, FANGS, NOSE);
    /** The Neural Socket programs (a staff row's {@code socket}): a beat, a count, a stare; {@link #NO_PROGRAM} for none. */
    public static final String NO_PROGRAM = "none", BEAT = "beat", COUNT = "count", STARE = "stare";
    public static final java.util.Set<String> SOCKET_PROGRAMS = java.util.Set.of(NO_PROGRAM, BEAT, COUNT, STARE);

    /** What a head would do on a Turret Pedestal: false for heads with no attack (a pig, a cow, a sniffer). */
    public static boolean turretJob(EntityType<?> type) {
        return attacks(turretAttack(type));
    }

    /** Whether a turret value is an attack (not {@link #LOOKOUT} or {@link #NOSE}). */
    public static boolean attacks(String turret) {
        return !LOOKOUT.equals(turret) && !NOSE.equals(turret);
    }

    /** Whether a head keeps watch with its nose too (0.8.1: the sniffer smells hostiles through walls). */
    public static boolean nose(EntityType<?> type) {
        return type != null && NOSE.equals(turretAttack(type));
    }

    /** Prefer the turret setting in the staff table when present. */
    public static String turretAttack(EntityType<?> type) {
        var row = com.coolfreeze23.headinajar.staff.StaffTable.row(type);
        return row != null && row.turret() != null ? row.turret() : turretTable(type);
    }

    /** Default turret behaviour. Unlisted species keep watch. */
    public static String turretTable(EntityType<?> type) {
        if (type == EntityType.SKELETON) return BOW;
        if (type == EntityType.STRAY) return BOW_SLOWNESS;
        if (type == EntityType.BOGGED) return BOW_POISON;
        if (type == EntityType.BLAZE) return FIREBALL;
        if (type == EntityType.GUARDIAN || type == EntityType.ELDER_GUARDIAN) return LASER;
        if (type == EntityType.CREEPER) return PULSE;
        if (type == EntityType.ZOMBIE || type == EntityType.HUSK || type == EntityType.DROWNED) return BITE;
        if (type == EntityType.SNOW_GOLEM) return SNOWBALL;
        if (type == EntityType.WITCH) return POTION;
        if (type == EntityType.EVOKER) return FANGS;
        if (type == EntityType.SNIFFER) return NOSE;
        return LOOKOUT;
    }

    /** Whether an attack shoots arrows from a chest beside the pedestal. */
    public static boolean arrows(String attack) {
        return attack.startsWith(BOW);
    }

    /** Whether a head has a program to run in a Neural Socket on its own. */
    public static boolean socketJob(EntityType<?> type) {
        return type != null && !NO_PROGRAM.equals(socketProgram(type));
    }

    /** Use the socket program in the staff table when present. */
    public static String socketProgram(EntityType<?> type) {
        var row = com.coolfreeze23.headinajar.staff.StaffTable.row(type);
        return row != null && row.socket() != null ? row.socket() : socketTable(type);
    }

    /** Default Neural Socket program. Unlisted species have no program. */
    public static String socketTable(EntityType<?> type) {
        if (type == EntityType.ZOMBIE || type == EntityType.HUSK || type == EntityType.DROWNED) return BEAT;
        if (type == EntityType.VILLAGER) return COUNT;
        if (type == EntityType.ENDERMAN) return STARE;
        return NO_PROGRAM;
    }

    /** FE/t a head makes in a Cerebral Array by thinking very hard about broth. The Dragon Head needs a Board Room Core. */
    public static int arrayOutput(ItemStack stack, boolean boardRoom) {
        if (stack.is(Items.DRAGON_HEAD)) return boardRoom ? DRAGON_HEAD : 0;
        return arrayOutput(type(stack));
    }

    /** Base FE per tick for a species, including any staff table override. */
    public static int arrayOutput(EntityType<?> type) {
        if (type == null) return 0;
        var row = com.coolfreeze23.headinajar.staff.StaffTable.row(type);
        return row != null && row.array() != null ? row.array() : arrayTable(type);
    }

    /** Default Cerebral Array output for species without a configured rate. */
    public static int arrayTable(EntityType<?> type) {
        if (type == null) return 0;
        if (type == EntityType.ZOMBIE || type == EntityType.HUSK || type == EntityType.DROWNED) return 20;
        if (type == EntityType.VILLAGER || type == EntityType.ZOMBIE_VILLAGER || type == EntityType.WANDERING_TRADER) return 40;
        if (type == EntityType.WITCH || type == EntityType.PIGLIN || type == EntityType.PIGLIN_BRUTE) return 60;
        if (type == EntityType.ENDERMAN) return 80;
        if (type == EntityType.WITHER_SKELETON) return 100;
        if (type == EntityType.EVOKER) return 120;
        return 10;
    }

    // --- villager staff -----------------------------------------------------------------------------------

    /**
     * How well staffed a machine is for a profession: 1 when an Employee Mount on one of its sides holds a paid villager of
     * that profession, 0.5 when unpaid, 0 when nobody (or a nitwit) is there.
     */
    public static float staff(Level level, BlockPos machine, String... professions) {
        float best = 0;
        // a two-cell machine is staffed from either half: a mount on its upper half's sides, or on top of it, counts
        BlockPos top = machine.above();
        boolean tall = level.getBlockState(top).getBlock() instanceof com.coolfreeze23.headinajar.machine.MachineTopBlock;
        for (BlockPos cell : tall ? new BlockPos[]{machine, top} : new BlockPos[]{machine}) {
            for (Direction d : Direction.values()) {
                if (!(level.getBlockEntity(cell.relative(d)) instanceof EmployeeMountBlockEntity mount) || !mount.facesInto(cell)) continue;
                String job = mount.profession();
                for (String p : professions) if (p.equals(job)) best = Math.max(best, mount.paid() ? 1f : 0.5f);
            }
        }
        return best;
    }
}
