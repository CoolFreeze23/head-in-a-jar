package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.mecha.MechaLogic;
import com.coolfreeze23.headinajar.supplier.Equipment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Optional;

/**
 * Looks up happy ghasts, ghastlings and dried ghasts by registry ID so the mod can load without them.
 *
 * <p>Minecraft 1.21.1 lacks server-side cloud height. To match 26.2, use the Overworld's four-block band
 * starting at 192.33 in dimensions with a sky and no ceiling. Any part of the body can overlap the band.
 * Open-sky precipitation at the entity's block also qualifies, including snow.
 */
public final class Airship {
    public static final ResourceLocation HAPPY_GHAST = ResourceLocation.withDefaultNamespace("happy_ghast");
    public static final ResourceLocation DRIED_GHAST = ResourceLocation.withDefaultNamespace("dried_ghast");
    /** Vanilla's Overworld cloud bottom, and the band's depth. */
    public static final double CLOUD_BOTTOM = 192.33, CLOUD_DEPTH = 4.0;

    private Airship() {}

    /** The happy ghast's type, when the supplier registers it. */
    public static Optional<EntityType<?>> happyGhastType() {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(HAPPY_GHAST);
    }

    /** The dried ghast block, when the supplier registers it. */
    public static Optional<Block> driedGhast() {
        return BuiltInRegistries.BLOCK.getOptional(DRIED_GHAST);
    }

    public static boolean isHappyGhast(Entity e) {
        return e != null && HAPPY_GHAST.equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()));
    }

    /** A grown happy ghast (a ghastling is the same type, as a baby). */
    public static boolean isAdultHappyGhast(Entity e) {
        return isHappyGhast(e) && !(e instanceof AgeableMob a && a.isBaby());
    }

    public static boolean isGhastling(Entity e) {
        return isHappyGhast(e) && e instanceof AgeableMob a && a.isBaby();
    }

    /** Wears a harness, read by tag through the slot adapter (1.4), never by slot. */
    public static boolean isHarnessed(LivingEntity e) {
        return !Equipment.harness(e).isEmpty();
    }

    /** Whether this level has the cloud band at all (a sky and no ceiling: the Overworld, not the Nether or the End). */
    public static boolean hasClouds(Level level) {
        return level.dimensionType().hasSkyLight() && !level.dimensionType().hasCeiling();
    }

    /** In the cloud band: the entity's top reaches the cloud bottom and its feet are no higher than 4 above it. */
    public static boolean inCloudBand(Entity e) {
        if (!hasClouds(e.level())) return false;
        double y = e.getY();
        return y + e.getBbHeight() >= CLOUD_BOTTOM && y <= CLOUD_BOTTOM + CLOUD_DEPTH;
    }

    /** Precipitation (rain or snow) falling at this block under open sky: vanilla's {@code precipitationAt != NONE}. */
    public static boolean weatherAt(Level level, BlockPos pos) {
        if (!level.isRaining() || !level.canSeeSky(pos)) return false;
        if (level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() > pos.getY()) return false;
        return level.getBiome(pos).value().getPrecipitationAt(pos) != Biome.Precipitation.NONE;
    }

    /** The happy ghast's own fast-heal condition, for any entity: in the cloud band, or in weather at its block. */
    public static boolean healingWeather(Entity e) {
        return inCloudBand(e) || weatherAt(e.level(), e.blockPosition());
    }

    /**
     * In the air by flight, not by a jump or a fall: creative or Propeller flight, an elytra, or riding something that
     * flies and is off the ground (a happy ghast, any flying mob or animal, a flying host, a mecha aloft on its own
     * means, anything with no gravity). A player standing on a mountain top in the clouds is not flying.
     */
    public static boolean flying(Player p) {
        if (p.getAbilities().flying || p.isFallFlying()) return true;
        Entity root = p.getRootVehicle();
        if (root == p || root.onGround() || root.isInWater()) return false;
        if (isHappyGhast(root) || root instanceof FlyingMob || root instanceof FlyingAnimal
                || root.isNoGravity()) return true;
        if (root instanceof MechaEntity m) return MechaLogic.aloft(m);
        if (root instanceof Mob mob) {
            var def = Hosts.definition(mob);
            return def != null && def.has("flight");
        }
        return false;
    }

    /** The happy ghast this entity rides, or null. */
    public static LivingEntity ghastUnder(Entity e) {
        return e != null && e.getVehicle() instanceof LivingEntity v && isHappyGhast(v) && v.isAlive() ? v : null;
    }

    /**
     * What a player leaves behind aboard a happy ghast (its body when it swaps into its head, its set-down head when it
     * swaps into its body) keeps a seat there instead of dropping out of the sky. Nothing happens when there is no ghast
     * or no free seat.
     */
    public static boolean keepSeat(Entity left, LivingEntity ghast) {
        return ghast != null && ghast.isAlive() && left.isAlive() && ghast.getPassengers().size() < 4 && left.startRiding(ghast, true);
    }
}
