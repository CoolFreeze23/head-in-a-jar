package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

/**
 * 0.8.4, the chapter's paperwork where it does something: the Board's "a statue of the chairman" and the staff who can
 * see automation from their desk. Both answer "no" in a game without the copper golem.
 */
public final class CopperPaperwork {
    /** How far from the Board a statue of the chairman is looked for, and how far staff can see a copper golem at work. */
    public static final int CHAIRMAN_REACH = 32, AUTOMATION_SIGHT = 16;
    public static final String TURNED = "array.headinajar.chairman.turned", FACING = "array.headinajar.chairman.facing",
            NONE = "array.headinajar.chairman.none";
    /** Server (tests): the last chairman's line key and the statue it turned (or found), else null. */
    public static String lastChairman;
    public static BlockPos lastStatue;

    private CopperPaperwork() {
    }

    /**
     * "A statue of the chairman", carried: the nearest copper golem statue within {@link #CHAIRMAN_REACH} of the Board
     * (looked for among the loaded block entities, a statue being one) turns to face it, by its own {@code facing}. It is
     * the same block in another state, so its block entity, and anything kept on it, stays. The Board's room is told.
     */
    public static String chairman(ServerLevel level, BlockPos board) {
        BlockPos statue = nearestStatue(level, board);
        String key;
        if (statue == null) {
            key = NONE;
        } else {
            BlockState now = level.getBlockState(statue);
            Direction toBoard = facingTowards(statue, board);
            BlockState turned = toBoard == null ? now : withFacing(now, toBoard);
            if (turned == now) {
                key = FACING;
            } else {
                key = TURNED;
                level.setBlock(statue, turned, 3);
                level.playSound(null, statue, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 1, 0.8f);
                level.sendParticles(ParticleTypes.POOF, statue.getX() + 0.5, statue.getY() + 0.1, statue.getZ() + 0.5, 8, 0.3, 0.05, 0.3, 0.01);
            }
        }
        lastChairman = key;
        lastStatue = statue;
        Component line = Lines.of(key);
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(board).inflate(CHAIRMAN_REACH))) p.displayClientMessage(line, false);
        return key;
    }

    /** The nearest copper golem statue within reach of {@code from} in loaded chunks (ties: the lower position), or null. */
    public static BlockPos nearestStatue(ServerLevel level, BlockPos from) {
        if (!Copper.present()) return null;
        BlockPos best = null;
        double bestD = (double) CHAIRMAN_REACH * CHAIRMAN_REACH;
        for (int cx = (from.getX() - CHAIRMAN_REACH) >> 4; cx <= (from.getX() + CHAIRMAN_REACH) >> 4; cx++) {
            for (int cz = (from.getZ() - CHAIRMAN_REACH) >> 4; cz <= (from.getZ() + CHAIRMAN_REACH) >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockPos pos : chunk.getBlockEntities().keySet()) {
                    double d = pos.distSqr(from);
                    if (d > bestD || !Copper.isStatue(level.getBlockState(pos))) continue;
                    if (best == null || d < bestD || pos.asLong() < best.asLong()) {
                        best = pos.immutable();
                        bestD = d;
                    }
                }
            }
        }
        return best;
    }

    /** The horizontal direction from {@code from} to {@code to}, or null when one stands straight above the other. */
    static Direction facingTowards(BlockPos from, BlockPos to) {
        int dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        if (dx == 0 && dz == 0) return null;
        return Direction.getNearest(dx, 0, dz);
    }

    /** The state facing {@code dir} by its property named {@code facing} (no class of the supplier's is named); unchanged if it has none. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static BlockState withFacing(BlockState state, Direction dir) {
        for (Property<?> p : state.getProperties()) {
            if (p.getName().equals("facing") && p.getValueClass() == Direction.class && p.getPossibleValues().contains(dir)) {
                return state.getValue(p) == dir ? state : state.setValue((Property) p, (Comparable) dir);
            }
        }
        return state;
    }

    /** Whether a copper golem (hired or not) is within sight of a desk at {@code pos}: staff there may complain about automation. */
    public static boolean automationInSight(ServerLevel level, BlockPos pos) {
        if (!Copper.present()) return false;
        return !level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(pos).inflate(AUTOMATION_SIGHT),
                e -> e.isAlive() && Copper.isGolem(e)).isEmpty();
    }
}
