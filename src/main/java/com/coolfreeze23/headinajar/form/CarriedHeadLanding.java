package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.entity.HeadlessBody;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Find space for a carried jar without moving its idle body or stepping up or down. */
final class CarriedHeadLanding {
    private static final int[] TURNS = {0, 45, -45, 90, -90, 135, -135, 180};

    /** Try the direction the player faces first, even when looking straight down. Null means wake in place. */
    static Vec3 beside(ServerPlayer player, HeadlessBody body, EntityDimensions jar) {
        ServerLevel level = player.serverLevel();
        Vec3 feet = player.position();
        if (player.isSleeping() || player.isVehicle() || player.getAbilities().flying
                || !supported(level, player, feet)) return null;

        // The boxes are square. On a diagonal one axis still needs to clear both half-widths.
        double step = (body.getBbWidth() + jar.width()) / 2.0 + 1.0 / 16;
        AABB start = jar.makeBoundingBox(feet).intersect(body.getBoundingBox());
        float facing = Math.round(player.getYRot() / 45.0f) * 45.0f;
        for (int turn : TURNS) {
            Vec3 direction = Vec3.directionFromRotation(0, facing + turn);
            Vec3 at = feet.add(Math.round(direction.x) * step, 0, Math.round(direction.z) * step);
            AABB box = jar.makeBoundingBox(at);
            // Check the entire passage. A clear diagonal endpoint alone could put the jar through a corner.
            AABB passage = start.minmax(box);
            if (box.intersects(body.getBoundingBox()) || box.minY < level.getMinBuildHeight() || box.maxY > level.getMaxBuildHeight()
                    || !level.getWorldBorder().isWithinBounds(passage)
                    || !level.hasChunksAt(BlockPos.containing(passage.minX, passage.minY - 1, passage.minZ),
                            BlockPos.containing(passage.maxX, passage.maxY, passage.maxZ))
                    || !level.noCollision(player, passage) || !supported(level, player, at)) continue;
            // Placed heads and idle bodies are pickable but do not block ordinary movement.
            if (!level.getEntities(player, passage, e -> e != body && e.isPickable() && !e.isSpectator()).isEmpty()) continue;
            if (level.getBlockStates(passage.deflate(1.0E-6).expandTowards(0, -0.01, 0)).noneMatch(state ->
                    player.getType().isBlockDangerous(state) || !state.getFluidState().isEmpty() || state.is(BlockTags.PORTALS))) {
                return at;
            }
        }
        return null;
    }

    /** The centre needs a floor. A sliver of the body's ledge under the jar's rim is not enough. */
    private static boolean supported(ServerLevel level, ServerPlayer player, Vec3 feet) {
        return !level.noBlockCollision(player, AABB.ofSize(feet.add(0, -0.005, 0), 0.01, 0.01, 0.01));
    }

    private CarriedHeadLanding() {
    }
}
