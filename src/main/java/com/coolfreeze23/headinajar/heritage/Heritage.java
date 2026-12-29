package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mining or moving a suspicious block can destroy its find. Digging tools skip or refuse
 * these blocks, and lifting abilities leave them in place. A Manipulator Arm can still brush one.
 * Protect the support too. A falling block can bring down a find higher in the same column,
 * so the support check looks through up to 64 blocks.
 */
public final class Heritage {
    /** The Drill aimed straight at one. */
    public static final String FIND = "heritage.find";
    /** A lift (Telekinesis, the Bulwark, the Tractor Beam) reaching for one. */
    public static final String EVIDENCE = "heritage.evidence";
    /** The Drill aimed at, or a lift reaching for, the ground a find rests on. */
    public static final String HOLDING = "heritage.holding";

    private static final int SUPPORT_SCAN_LIMIT = 64;

    private Heritage() {
    }

    /** A suspicious block: sand or gravel with a find in it (any brushable block, so other mods' ones too). */
    public static boolean find(BlockState state) {
        return state.getBlock() instanceof BrushableBlock;
    }

    /**
     * Whether taking the block at {@code pos} away would drop a find: the blocks above it that fall when unsupported
     * (sand, gravel, suspicious blocks) reach one before anything that stays put.
     */
    public static boolean holdsUp(BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos p = pos.mutable();
        for (int i = 0; i < SUPPORT_SCAN_LIMIT; i++) {
            BlockState above = level.getBlockState(p.move(Direction.UP));
            if (find(above)) return true;
            if (!(above.getBlock() instanceof Fallable)) return false;
        }
        return false;
    }

    /** "Skipped 2 suspicious blocks. Those are for a brush." on the pilot's action bar. */
    public static void skipped(ServerPlayer pilot, int count) {
        if (count <= 0) return;
        pilot.displayClientMessage(count == 1 ? Lines.of("message.headinajar.heritage.skipped_one")
                : Lines.of("message.headinajar.heritage.skipped", count), true);
    }

    /** A sweep that left only the ground under a find: "Left the ground under a find. That is for a brush." */
    public static void heldUp(ServerPlayer pilot) {
        pilot.displayClientMessage(Lines.of("message.headinajar.heritage.held_up"), true);
    }
}
