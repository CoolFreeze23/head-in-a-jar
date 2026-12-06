package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.SawTable;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Map;

/**
 * 0.8.4, big heads at their true size. A head is always 1:1, in its jar too. The standard jar holds most of them; a head
 * too big for its jar's glass is kept in an Overflow Bell on the jar's base (drawn by the client, which measures the head:
 * nothing is stored). The biggest bell is the M (1.5 blocks): a Bell L, two blocks of steel and glass on a one-block
 * jar, read as something a player walks through, so it was not issued. The giants ({@code saw/intake_reduction}: the
 * ghast, the happy ghast, the elder guardian, the giant, the guardian, the warden, the strider, the camel and the camel
 * husk, and a slime or magma cube of size 4 and up), too big for a Bell M, are reduced on intake at the saw, to a
 * standard jar's glass, and it is on their record ({@value #KEY}: the percentage left), so they are 1:1 to a reduced head everywhere.
 * <p>
 * Reduction on intake is final: the Downsizing Tank does not downsize such a head further, and the Cradle does not
 * rehydrate it. A giant's head with no record (cut before 0.8.4) is reduced by the same rule, "before records began".
 */
public final class BigHeads {
    /** The jarred head's tag key for the percentage of its size left after intake. */
    public static final String KEY = "Intake";
    /**
     * Each giant's size after intake (percent of its true size): its true box, measured in the game from its renderer, fitted
     * to a standard jar's glass held close (12.4 px across, 11.2 tall). The client draws exactly this.
     */
    private static final Map<String, Integer> PERCENT = Map.of(
            "minecraft:ghast", 15, "minecraft:happy_ghast", 12, "minecraft:elder_guardian", 12,
            "minecraft:giant", 20, "minecraft:guardian", 28, "minecraft:warden", 26,
            "minecraft:strider", 39, "minecraft:camel", 49, "minecraft:camel_husk", 49);

    private BigHeads() {
    }

    /** Whether heads of this kind are reduced on intake (a slime's or magma cube's by its size: see the other). */
    public static boolean giant(EntityType<?> type) {
        return type != null && type.is(SawTable.INTAKE);
    }

    /** Whether this head is reduced on intake: its kind's, or a slime's or magma cube's of size 4 and up ({@code Size} 3). */
    public static boolean giant(EntityType<?> type, CompoundTag entity) {
        return giant(type) || cube(type) && entity != null && entity.getInt("Size") >= 3;
    }

    private static boolean cube(EntityType<?> type) {
        return type == EntityType.SLIME || type == EntityType.MAGMA_CUBE;
    }

    /** A giant's size after intake (percent), a slime's or magma cube's by its size (8 px a size; the glass is 11.2 tall). */
    public static int percent(EntityType<?> type, CompoundTag entity) {
        if (cube(type) && entity != null && entity.getInt("Size") >= 3) return Math.round(100 * 11.2f / (8 * (entity.getInt("Size") + 1)));
        return percent(type);
    }

    /**
     * A giant's size after intake (percent), from the table, or for a creature another mod adds to the tag, from its
     * hitbox (a head about as big as its hitbox's larger side).
     */
    public static int percent(EntityType<?> type) {
        Integer p = PERCENT.get(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        if (p != null) return p;
        float big = Math.max(type.getWidth(), type.getHeight()) * 16;
        return Math.max(1, Math.min(100, Math.round(100 * 11.2f / Math.max(11.2f, big))));
    }

    /** Whether a head of this kind (a slime or magma cube at this {@code Size}) is too big for a standard jar's glass, not a giant. */
    public static boolean oversize(EntityType<?> type, CompoundTag entity) {
        if (type == null || giant(type, entity)) return false;
        if (cube(type)) return entity != null && entity.getInt("Size") >= 1;
        return type.is(SawTable.OVERSIZE);
    }

    /** A jarred head's recorded intake (percent), or -1 when it has none (not a giant, or cut before records began). */
    public static int recorded(ItemStack head) {
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        return data != null && data.getUnsafe().contains(KEY) ? data.getUnsafe().getInt(KEY) : -1;
    }

    /** Whether a jarred head is a giant's (reduced on intake, recorded or not). */
    public static boolean reduced(ItemStack head) {
        return head.is(ModRegistry.JARRED_HEAD.get()) && giant(com.coolfreeze23.headinajar.item.JarredHeadItem.type(head),
                com.coolfreeze23.headinajar.item.JarredHeadItem.entityTag(head));
    }

    /**
     * A head just taken by the saw (or by a Promotion): a giant's is reduced on intake (recorded, and a line in its
     * file), and its taker told; an oversize head's taker is told about its bell.
     */
    public static void admit(ItemStack head, ServerLevel level, ServerPlayer taker) {
        if (!head.is(ModRegistry.JARRED_HEAD.get())) return;
        EntityType<?> type = com.coolfreeze23.headinajar.item.JarredHeadItem.type(head);
        CompoundTag entity = com.coolfreeze23.headinajar.item.JarredHeadItem.entityTag(head);
        if (giant(type, entity)) {
            int p = percent(type, entity);
            CustomData.update(DataComponents.CUSTOM_DATA, head, tag -> tag.putInt(KEY, p));
            StaffFile file = Staff.of(head);
            if (file != null) {
                file.note("intake", Staff.day(level), Integer.toString(p));
                Staff.write(head, file);
            }
            if (taker != null) taker.displayClientMessage(Component.translatable("message.headinajar.saw.intake", p), true);
            return;
        }
        if (taker != null && oversize(type, entity)) {
            taker.displayClientMessage(Component.translatable("message.headinajar.saw.bell"), true);
        }
    }
}
