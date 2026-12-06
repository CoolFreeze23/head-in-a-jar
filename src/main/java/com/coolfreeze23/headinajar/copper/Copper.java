package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.supplier.SuppliedContainers;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Optional;

/**
 * 0.8.4, The Copper Workforce. The copper golem, its statue, the copper chest, the shelf and the copper lantern exist
 * only when the supplier registers them, so everything here is keyed to their {@code minecraft:} ids and tags and
 * answers "no" when they are absent: a game without them plays as 0.8.3.
 * <p>
 * The golem's weathering is read without naming the supplier's class:
 * <ul>
 * <li>its stage is vanilla's {@link WeatheringCopper.WeatherState}, a synced value, found among the entity's synced
 * values by its type ({@link #stage}), on either side;</li>
 * <li>its timer is in its save tag (26.2's {@code next_weather_age}: -2 waxed, -1 not yet set, else the game time of the
 * next stage, so an unloaded golem catches up a stage a tick when it is next loaded); read it only now and then
 * ({@link #isWaxed}).</li>
 * </ul>
 * The statue's pose and facing are read from its block state by property name ({@link #pose}), never by the signal.
 */
public final class Copper {
    public static final ResourceLocation COPPER_GOLEM = ResourceLocation.withDefaultNamespace("copper_golem");
    public static final ResourceLocation COPPER_NUGGET = ResourceLocation.withDefaultNamespace("copper_nugget");
    public static final ResourceLocation COPPER_LANTERN = ResourceLocation.withDefaultNamespace("copper_lantern");
    /** The statues (every stage, waxed or not), the copper chests, and the shelves, by their own tags. */
    public static final TagKey<Block> STATUES = SuppliedContainers.STATUES;
    public static final TagKey<Block> COPPER_CHESTS = SuppliedContainers.COPPER_CHEST_TAG;
    public static final TagKey<Block> SHELVES = TagKey.create(Registries.BLOCK, ResourceLocation.withDefaultNamespace("wooden_shelves"));
    /** 26.2's tag of every lightning rod (the supplier adds the weathering ones); the plain rod is 1.21.1's own. */
    public static final TagKey<Block> LIGHTNING_RODS = TagKey.create(Registries.BLOCK, ResourceLocation.withDefaultNamespace("lightning_rods"));
    /** The statue's four poses, in vanilla's order (its comparator signal is the index + 1: standing 1, sitting 2, running 3, star 4). */
    public static final List<String> POSES = List.of("standing", "sitting", "running", "star");
    public static final int STANDING = 0, SITTING = 1, RUNNING = 2, STAR = 3;
    /** 26.2's save tag key for the weathering timer, and its waxed value. */
    public static final String NEXT_WEATHER_AGE = "next_weather_age";
    public static final long WAXED = -2L;

    private Copper() {
    }

    /** The copper golem's type, when the supplier registers it. */
    public static Optional<EntityType<?>> golemType() {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(COPPER_GOLEM);
    }

    /** True when this game has vanilla's copper golem (the chapter's switch). */
    public static boolean present() {
        return golemType().isPresent();
    }

    /** Vanilla's copper golem (never Friends & Foes', which is a different creature with its own rows). */
    public static boolean isGolem(Entity e) {
        return e != null && COPPER_GOLEM.equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()));
    }

    /** The copper nugget, when this game has one (1.21.1 does not). */
    public static Optional<Item> nugget() {
        return BuiltInRegistries.ITEM.getOptional(COPPER_NUGGET);
    }

    /**
     * A copper golem's weathering stage, 0 (unaffected) to 3 (oxidized), on either side, or -1 if it is not a copper golem.
     * Found among its synced values by type, so no class of the supplier's is named.
     */
    public static int stage(Entity e) {
        if (!isGolem(e)) return -1;
        List<SynchedEntityData.DataValue<?>> values = e.getEntityData().getNonDefaultValues();
        if (values != null) {
            for (SynchedEntityData.DataValue<?> v : values) {
                if (v.value() instanceof WeatheringCopper.WeatherState w) return w.ordinal();
            }
        }
        return 0; // the default value is UNAFFECTED
    }

    /**
     * Whether a copper golem is waxed (its weathering stopped), from its save tag. Server side, and only now and then: it
     * writes the whole entity.
     */
    public static boolean isWaxed(Entity e) {
        if (!isGolem(e)) return false;
        CompoundTag tag = e.saveWithoutId(new CompoundTag());
        return tag.contains(NEXT_WEATHER_AGE) && tag.getLong(NEXT_WEATHER_AGE) == WAXED;
    }

    public static boolean isStatue(BlockState state) {
        return state.is(STATUES);
    }

    public static boolean isCopperChest(BlockState state) {
        return state.is(COPPER_CHESTS);
    }

    /** A lightning rod of any copper stage (26.2's tag where it is filled, else the plain rod). */
    public static boolean isLightningRod(BlockState state) {
        return state.is(LIGHTNING_RODS) || state.is(Blocks.LIGHTNING_ROD);
    }

    /** A statue's pose ({@link #STANDING} to {@link #STAR}), read by its property's name, or -1 if it is not a statue. */
    public static int pose(BlockState state) {
        if (!isStatue(state)) return -1;
        for (Property<?> p : state.getProperties()) {
            if (p.getName().contains("pose")) {
                String value = valueName(state, p);
                int i = POSES.indexOf(value);
                if (i >= 0) return i;
            }
        }
        return STANDING;
    }

    /** A statue's facing (where its face looks), or north. */
    public static Direction facing(BlockState state) {
        return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
    }

    /** A statue's copper stage from its block's id (0 unaffected to 3 oxidized), or -1. */
    public static int statueStage(BlockState state) {
        if (!isStatue(state)) return -1;
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return path.contains("oxidized") ? 3 : path.contains("weathered") ? 2 : path.contains("exposed") ? 1 : 0;
    }

    /** Whether a type is vanilla's copper golem (a seated secondee's pay type, a species read from a row). */
    public static boolean isGolemType(EntityType<?> type) {
        return type != null && COPPER_GOLEM.equals(BuiltInRegistries.ENTITY_TYPE.getKey(type));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String valueName(BlockState state, Property p) {
        return p.getName(state.getValue(p));
    }
}
