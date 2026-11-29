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
 * 0.8.2, Heritage Protection (2.7). A mined or moved suspicious block loses its find (vanilla: its loot table has no
 * pools, and a fallen one drops its item to nothing), so the company's tools leave them where they lie: the Excavator
 * Scoop and the Drill's 3x3 head skip them and say so once a press; the Drill aimed at one refuses; Telekinesis, the
 * Bulwark's lift and the Tractor Beam refuse to lift one. A hand (a jar's Manipulator Arm with a brush) may still
 * brush it.
 * <p>
 * The ground under a find counts too: a suspicious block falls when the block under it goes, and a fallen one is
 * placed empty or not at all (vanilla's falling block keeps no block entity), so the tools also leave standing every
 * block a find rests on, through any sand or gravel stacked between them.
 */
public final class Heritage {
    /** The Drill aimed straight at one. */
    public static final String FIND = "heritage.find";
    /** A lift (Telekinesis, the Bulwark, the Tractor Beam) reaching for one. */
    public static final String EVIDENCE = "heritage.evidence";
    /** The Drill aimed at, or a lift reaching for, the ground a find rests on. */
    public static final String HOLDING = "heritage.holding";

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
        for (int i = 0; i < 64; i++) {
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
