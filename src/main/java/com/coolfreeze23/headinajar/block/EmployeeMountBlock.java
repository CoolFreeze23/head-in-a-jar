package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.machine.KitMachine;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Employee Mount as a small cubicle, the kit's one-block variant: the lamp, the client's tick for its parts and a
 * shape turned with its facing, but no top cell (0.8.4: its 31 px stand in its own cell, drawn and solid into the one above).
 */
public class EmployeeMountBlock extends HeadHolderBlock<EmployeeMountBlockEntity> {
    /**
     * 0.8.4, at true size (facing north): the partition and its cap rail two blocks tall, the desk on its brackets, the
     * jar and its valve, the wall telephone, the stamp's shelf, the lamp. It reaches into the cell above (a large
     * collision shape: solid there too, nothing placed or broken there).
     */
    private static final VoxelShape NORTH = Shapes.or(Block.box(0, 0, 14, 16, 30, 16), Block.box(0, 30, 13, 16, 31, 16), Block.box(0, 4, 0, 16, 6, 14),
            Block.box(3, 2, 10, 13, 4, 15), Block.box(1, 6, 0, 15, 20, 14), Block.box(6, 20, 5, 10, 22, 9), Block.box(11, 21, 10, 15, 27, 15),
            Block.box(1, 21, 8, 5, 28, 15), Block.box(6, 26, 6, 10, 30, 14));
    private final VoxelShape[] shapes = new VoxelShape[4];

    public EmployeeMountBlock(Properties properties) {
        super(properties, () -> ModRegistry.MOUNT_BE.get(), EmployeeMountBlockEntity::new, EmployeeMountBlockEntity::kitTick, NORTH);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MachineLamp.LAMP);
    }

    /**
     * 0.8.4: the Mount stands two blocks tall, so a new one goes only where the cell above is free, and says so when it
     * isn't (one already in a world keeps its place whatever is above it: the partition is then drawn into that block).
     */
    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        BlockPos above = context.getClickedPos().above();
        if (!context.getLevel().isInWorldBounds(above) || !context.getLevel().getBlockState(above).canBeReplaced(context)) {
            if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player)
                com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "machine.no_headroom");
            return null;
        }
        BlockState placed = super.getStateForPlacement(context);
        // nor into another machine's drawn box (an Array's jury rows, a Mount's cubicle): those cells hold air
        if (placed != null && com.coolfreeze23.headinajar.machine.OversizeReach.crowds(context.getLevel(), context.getClickedPos(), placed)) {
            if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player)
                com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "machine.no_headroom");
            return null;
        }
        return placed;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        var facing = state.getValue(FACING);
        int i = facing.get2DDataValue();
        if (shapes[i] == null) shapes[i] = TallMachine.rotate(NORTH, facing);
        return shapes[i];
    }

    @Override
    public <E extends BlockEntity> BlockEntityTicker<E> getTicker(Level level, BlockState state, BlockEntityType<E> type) {
        if (level.isClientSide) return type == ModRegistry.MOUNT_BE.get() ? (l, p, s, be) -> ((KitMachine) be).clientTick() : null;
        return super.getTicker(level, state, type);
    }
}
