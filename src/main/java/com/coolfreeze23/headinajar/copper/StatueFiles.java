package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.registry.RetirementRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The files a copper golem statue carries (a retiree's, the Mascot's) as data components on its block entity, read and
 * written without the supplier's class: any block entity standing in a statue block will do, since components are the
 * base class's. A statue is found by scanning the block entities of the loaded chunks a box touches (nothing here loads
 * a chunk: a statue in an unloaded chunk is not there until it is loaded again).
 */
public final class StatueFiles {
    private StatueFiles() {
    }

    /** The statue's block entity at {@code pos} (a statue, loaded), or null. */
    @Nullable
    public static BlockEntity statue(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos) || !Copper.isStatue(level.getBlockState(pos))) return null;
        return level.getBlockEntity(pos);
    }

    @Nullable
    public static Retiree retiree(@Nullable BlockEntity be) {
        return be == null ? null : be.components().get(RetirementRegistry.RETIREE.get());
    }

    @Nullable
    public static MascotFile mascot(@Nullable BlockEntity be) {
        return be == null ? null : be.components().get(RetirementRegistry.MASCOT.get());
    }

    /** Sets (or, with null, takes off) one of the statue's components, keeping the rest (its custom name among them). */
    public static <T> void set(BlockEntity be, DataComponentType<T> type, @Nullable T value) {
        DataComponentMap.Builder b = DataComponentMap.builder();
        for (TypedDataComponent<?> c : be.components()) {
            if (c.type() != type) add(b, c);
        }
        if (value != null) b.set(type, value);
        be.setComponents(b.build());
        be.setChanged();
    }

    private static <T> void add(DataComponentMap.Builder b, TypedDataComponent<T> c) {
        b.set(c.type(), c.value());
    }

    public static void setRetiree(BlockEntity be, @Nullable Retiree r) {
        set(be, RetirementRegistry.RETIREE.get(), r);
    }

    public static void setMascot(BlockEntity be, @Nullable MascotFile m) {
        set(be, RetirementRegistry.MASCOT.get(), m);
    }

    /** Every loaded statue whose block is in this box, nearest the box's centre first. */
    public static List<BlockEntity> inBox(ServerLevel level, AABB box) {
        return inBox(level, box, false);
    }

    @Nullable
    static BlockEntity nearest(ServerLevel level, AABB box) {
        List<BlockEntity> one = inBox(level, box, true);
        return one.isEmpty() ? null : one.getFirst();
    }

    private static List<BlockEntity> inBox(ServerLevel level, AABB box, boolean nearestOnly) {
        List<BlockEntity> out = new ArrayList<>();
        if (!Copper.present()) return out;
        var center = box.getCenter();
        Comparator<BlockEntity> order = Comparator.comparingDouble((BlockEntity be) -> be.getBlockPos().getCenter().distanceToSqr(center))
                .thenComparingLong(be -> be.getBlockPos().asLong());
        int x0 = SectionPos.blockToSectionCoord(box.minX), x1 = SectionPos.blockToSectionCoord(box.maxX - 1e-6);
        int z0 = SectionPos.blockToSectionCoord(box.minZ), z1 = SectionPos.blockToSectionCoord(box.maxZ - 1e-6);
        for (int cx = x0; cx <= x1; cx++) {
            for (int cz = z0; cz <= z1; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos p = be.getBlockPos();
                    if (!be.isRemoved() && box.contains(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) && Copper.isStatue(be.getBlockState())) {
                        if (!nearestOnly || out.isEmpty()) out.add(be);
                        else if (order.compare(be, out.getFirst()) < 0) out.set(0, be);
                    }
                }
            }
        }
        if (!nearestOnly) out.sort(order);
        return out;
    }

    /** Every loaded statue in one chunk. */
    public static List<BlockEntity> inChunk(ServerLevel level, ChunkPos chunk) {
        List<BlockEntity> out = new ArrayList<>();
        if (!Copper.present() || !level.hasChunk(chunk.x, chunk.z)) return out;
        for (BlockEntity be : level.getChunk(chunk.x, chunk.z).getBlockEntities().values()) {
            if (!be.isRemoved() && Copper.isStatue(be.getBlockState())) out.add(be);
        }
        return out;
    }
}
