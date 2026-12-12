package com.coolfreeze23.headinajar.machine;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 0.8.4: a Use on one of the mod's blocks whose outline stands out past what vanilla's server takes for a click on a
 * block. The server refuses a click more than one block from the clicked block's centre on any axis
 * ({@code ServerGamePacketListenerImpl.handleUseItemOn}), and judges reach to the block's own cell; the Cerebral Array's
 * jury box (three blocks by three round its cell) and the Employee Mount's cubicle (to 31 px) are clicked out there.
 * For those blocks only, a click anywhere on the block's own outline is taken, and reach is judged to the outline;
 * every other block keeps vanilla's check exactly ({@code mixin.OversizeUseMixin}).
 *
 * <p>Before that, the crosshair has to find them. Vanilla's look walks the cells along the line of sight and stops at
 * the first cell whose own block it hits, so a look at the front row of the jury box over the floor ends on the floor
 * before it ever gets to the Array's cell. {@link #nearer} looks again, for the mod's blocks whose outline stands out of
 * their cell only, and takes theirs when it is nearer ({@code mixin.OversizePickMixin}).
 */
public final class OversizeReach {
    /** How far off its outline's box a click may land and still be on it (the client's hit lies on the surface). */
    static final double EPS = 1.0E-3;
    /** Vanilla's own limit: a click within this of the cell's centre on every axis is taken as it is. */
    static final double VANILLA = 1.0000001;

    private OversizeReach() {}

    // Keep the palette test conservative: state, neighbours and player can all affect the actual outline.
    private static boolean candidate(BlockState state) {
        return HeadInAJar.MOD_ID.equals(state.getBlock().builtInRegistryHolder().key().location().getNamespace());
    }

    /**
     * The outline's box in the world, for one of the mod's blocks whose outline passes vanilla's one block from its
     * centre; null for any other block (vanilla's check stands).
     */
    public static AABB box(BlockGetter level, BlockPos pos, Player player) {
        if (level instanceof Level world && (!world.isInWorldBounds(pos)
                || world.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null)) return null;
        BlockState state = level.getBlockState(pos);
        if (!candidate(state)) return null;
        VoxelShape shape = state.getShape(level, pos, player == null ? CollisionContext.empty() : CollisionContext.of(player));
        if (shape.isEmpty()) return null;
        AABB b = shape.bounds();
        double out = Math.max(Math.max(Math.max(-b.minX, b.maxX - 1), Math.max(-b.minY, b.maxY - 1)), Math.max(-b.minZ, b.maxZ - 1));
        // within half a block of its cell on every side, vanilla's limit already takes every click on it
        if (out <= VANILLA - 0.5) return null;
        return b.move(pos);
    }

    /** True when {@code at} lies on the outline's box of such a block (the click is taken there). */
    public static boolean onOutline(BlockGetter level, BlockPos pos, Vec3 at, Player player) {
        AABB box = box(level, pos, player);
        return box != null && box.inflate(EPS).contains(at);
    }

    /** True when the player's reach (plus {@code buffer}, as vanilla gives it) gets to the outline's box of such a block. */
    public static boolean reaches(Player player, BlockPos pos, double buffer) {
        double d = player.blockInteractionRange() + buffer;
        Vec3 eye = player.getEyePosition();
        if (new AABB(pos).inflate(NEIGHBOURS).distanceToSqr(eye) >= d * d) return false;
        AABB box = box(player.level(), pos, player);
        return box != null && box.distanceToSqr(eye) < d * d;
    }

    /** No outline of the mod's reaches further than this many cells out of its own (the Array's box, the Mount's cubicle). */
    static final int NEIGHBOURS = 1;

    /**
     * The look's hit, or a nearer one on the outline of one of the mod's blocks whose outline stands out of its cell
     * (vanilla's walk misses that part when it lies over another cell's block). Every other block is left to vanilla.
     */
    public static BlockHitResult nearer(BlockGetter level, ClipContext context, BlockHitResult hit) {
        Vec3 from = context.getFrom();
        Vec3 to = hit.getType() == HitResult.Type.MISS ? context.getTo() : hit.getLocation();
        int x0 = Mth.floor(Math.min(from.x, to.x)) - NEIGHBOURS, x1 = Mth.floor(Math.max(from.x, to.x)) + NEIGHBOURS;
        int y0 = Mth.floor(Math.min(from.y, to.y)) - NEIGHBOURS, y1 = Mth.floor(Math.max(from.y, to.y)) + NEIGHBOURS;
        int z0 = Mth.floor(Math.min(from.z, to.z)) - NEIGHBOURS, z1 = Mth.floor(Math.max(from.z, to.z)) + NEIGHBOURS;
        if ((long) (x1 - x0 + 1) * (y1 - y0 + 1) * (z1 - z0 + 1) > 4096) return hit;   // a long look: not a hand's reach
        double best = from.distanceToSqr(to);
        BlockHitResult won = hit;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        Level world = level instanceof Level l ? l : null;
        for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
            for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
                LevelChunk chunk = world == null ? null : world.getChunkSource().getChunkNow(cx, cz);
                if (world != null && chunk == null) continue;
                for (int cy = y0 >> 4; cy <= y1 >> 4; cy++) {
                    LevelChunkSection section = null;
                    if (chunk != null) {
                        int index = chunk.getSectionIndexFromSectionY(cy);
                        if (index < 0 || index >= chunk.getSectionsCount()) continue;
                        section = chunk.getSection(index);
                        if (section.hasOnlyAir() || !section.maybeHas(OversizeReach::candidate)) continue;
                    }
                    for (int x = Math.max(x0, cx << 4); x <= Math.min(x1, (cx << 4) + 15); x++) {
                        for (int y = Math.max(y0, cy << 4); y <= Math.min(y1, (cy << 4) + 15); y++) {
                            for (int z = Math.max(z0, cz << 4); z <= Math.min(z1, (cz << 4) + 15); z++) {
                                p.set(x, y, z);
                                BlockState state = section == null ? level.getBlockState(p) : section.getBlockState(x & 15, y & 15, z & 15);
                                if (state.isAir() || !candidate(state)) continue;
                                VoxelShape shape = context.getBlockShape(state, level, p);
                                if (shape.isEmpty()) continue;
                                AABB b = shape.bounds();
                                if (b.minX >= 0 && b.minY >= 0 && b.minZ >= 0 && b.maxX <= 1 && b.maxY <= 1 && b.maxZ <= 1) continue;   // in its cell: vanilla finds it
                                BlockHitResult mine = shape.clip(from, context.getTo(), p.immutable());
                                if (mine == null) continue;
                                double d = mine.getLocation().distanceToSqr(from);
                                if (d < best) {
                                    best = d;
                                    won = mine;
                                }
                            }
                        }
                    }
                }
            }
        }
        return won;
    }

    /**
     * True when a machine about to stand at {@code pos} as {@code state} would overlap the outline of one of the mod's
     * blocks round it whose outline leaves its own cell (another Array's jury box, a Mount's cubicle, a jar's handle).
     * The room checks see only real blocks; these outlines are drawn into cells that hold air. Its own outline is the
     * state's shape, and its top cell's when it is a tall machine that has one. Placement only: what already stands is
     * left as it is.
     */
    public static boolean crowds(BlockGetter level, BlockPos pos, BlockState state) {
        java.util.List<AABB> mine = new java.util.ArrayList<>();
        for (AABB a : state.getShape(level, pos, CollisionContext.empty()).toAabbs()) mine.add(a.move(pos).deflate(EPS));
        if (state.getBlock() instanceof TallMachine tall && tall.hasTop()) {
            for (AABB a : tall.upperShape(state).toAabbs()) mine.add(a.move(pos.above()).deflate(EPS));
        }
        if (mine.isEmpty()) return false;
        AABB all = mine.get(0);
        for (AABB a : mine) all = all.minmax(a);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(all.minX) - NEIGHBOURS; x <= Mth.floor(all.maxX) + NEIGHBOURS; x++) {
            for (int y = Mth.floor(all.minY) - NEIGHBOURS; y <= Mth.floor(all.maxY) + NEIGHBOURS; y++) {
                for (int z = Mth.floor(all.minZ) - NEIGHBOURS; z <= Mth.floor(all.maxZ) + NEIGHBOURS; z++) {
                    p.set(x, y, z);
                    if (p.equals(pos)) continue;
                    BlockState there = level.getBlockState(p);
                    if (there.isAir() || !HeadInAJar.MOD_ID.equals(BuiltInRegistries.BLOCK.getKey(there.getBlock()).getNamespace())) continue;
                    VoxelShape shape = there.getShape(level, p, CollisionContext.empty());
                    if (shape.isEmpty()) continue;
                    AABB b = shape.bounds();
                    if (b.minX >= 0 && b.minY >= 0 && b.minZ >= 0 && b.maxX <= 1 && b.maxY <= 1 && b.maxZ <= 1) continue;   // in its cell: the room checks see it
                    for (AABB theirs : shape.toAabbs()) {
                        AABB at = theirs.move(p);
                        for (AABB m : mine) if (at.intersects(m)) return true;
                    }
                }
            }
        }
        return false;
    }
}
