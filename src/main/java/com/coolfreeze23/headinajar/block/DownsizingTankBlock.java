package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.machine.KitMachineBlock;
import com.coolfreeze23.headinajar.machine.MachineTopBlock;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The entire two-block vat accepts clicks, but the front pane has no collision so a player can walk out. Using the
 * tank in jar form requests admission. Sneaking opens the screen instead.
 */
public class DownsizingTankBlock extends KitMachineBlock<DownsizingTank> {
    /** The plinth and grate (to 3 px), the side panes and the back pane (1 px glass at the cell's edges). */
    private static final VoxelShape SOLID = Shapes.or(Block.box(0, 0, 0, 16, 3, 16), Block.box(0, 3, 0, 1, 16, 16),
            Block.box(15, 3, 0, 16, 16, 16), Block.box(1, 3, 15, 15, 16, 16));
    /** Above: the panes up to the cap (6 px into the top cell), the cap and the drum. */
    private static final VoxelShape UPPER_SOLID = Shapes.or(Block.box(0, 0, 0, 1, 6, 16), Block.box(15, 0, 0, 16, 6, 16),
            Block.box(1, 0, 15, 15, 6, 16), Block.box(0, 6, 0, 16, 16, 16));
    private final VoxelShape[] solid = new VoxelShape[4];

    public DownsizingTankBlock(Properties properties) {
        super(properties, () -> ModRegistry.DOWNSIZING_TANK_BE.get(), DownsizingTank::new, DownsizingTank::serverTick,
                Block.box(0, 0, 0, 16, 16, 16), Block.box(0, 0, 0, 16, 16, 16));
    }

    /** Retain the old tank state ID. Its upper half is baked in the top cell for correct light sampling. */
    @Override
    public MachineTopBlock.Kind topKind() {
        return MachineTopBlock.Kind.NONE;
    }

    @Override
    public boolean lampAbove() {
        return true;
    }

    @Override
    public VoxelShape upperCollisionNorth() {
        return UPPER_SOLID;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int i = facingOf(state).get2DDataValue();
        if (solid[i] == null) solid[i] = TallMachine.rotate(SOLID, facingOf(state));
        return solid[i];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // Players in jar form can still sneak to reach the controls.
        if (!player.isShiftKeyDown() && level.getBlockEntity(pos) instanceof DownsizingTank tank
                && com.coolfreeze23.headinajar.form.FormActions.state(player).form() == com.coolfreeze23.headinajar.form.Form.JAR) {
            if (player instanceof ServerPlayer server) tank.admit(server);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        // Resolve any interrupted run before the base class drops the tray contents.
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof DownsizingTank tank) tank.removed();
        super.onRemove(state, level, pos, newState, moved);
    }
}
