package com.coolfreeze23.headinajar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A wall notice. Use it to cycle through the company safety notices; each one reads out on the action bar.
 *
 * <p>Notices 0..20 are this block's {@link #NOTICE} property, which is full. Widening it would move the block state
 * ids of every block after it, so a newer game would draw the wrong blocks on an older server. From 0.8.3 the later
 * notices are a second block, {@link SafetyPlacardAddendumBlock} ({@code safety_placard_addendum}), whose own property
 * carries the notice's number itself (21 and on). Both blocks hang, drop and turn the same; a use on the last notice of
 * one puts the next notice up, on whichever block holds it. Everything outside this class talks in notice numbers
 * ({@link #notice}, {@link #withNotice}).
 */
public class SafetyPlacardBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /**
     * The notice shown. Widened once, in 0.6.2, to 0..20, and full from 0.7.2: it never changes again (0.8.3, the
     * addendum block). A notice is in the cycle only once its release ships it ({@link #SHIPPED}).
     */
    public static final IntegerProperty NOTICE = IntegerProperty.create("notice", 0, 20);
    /** The notices the cycle steps through, in order: the twelve of 0.2.0, 12 of 0.6.3, 16 and 18 of 0.6.2, 13, 14, 19 and 20 of 0.7.0, 15 and 17 of 0.7.2. */
    public static final int[] SHIPPED = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
    /** 0.8.3, on the addendum: BRUSH, DO NOT BREAK; MIND THE TENTACLES; THE GHAST IS HAPPY. BE LIKE THE GHAST. */
    public static final int[] ADDED = {21, 22, 23};
    /** 0.8.3, on the addendum: the induction placard for new starters, in the cycle only while a new arrival is registered. */
    public static final int[] INDUCTION = {24, 25, 26};
    /**
     * 0.8.4, on the addendum, in every game (they need no supplier): COPPER IS NOT A PENSION PLAN; DO NOT WAX YOUR
     * COLLEAGUES; THE IN-TRAY IS COPPER. They come after the induction notices.
     */
    public static final int[] COPPER = {27, 28, 29};
    private static final int[] CYCLE = concat(concat(SHIPPED, ADDED), COPPER);
    private static final int[] WITH_INDUCTION = concat(concat(concat(SHIPPED, ADDED), INDUCTION), COPPER);

    private static int[] concat(int[] a, int[] b) {
        return java.util.stream.IntStream.concat(java.util.Arrays.stream(a), java.util.Arrays.stream(b)).toArray();
    }

    /** The cycle in use: the induction notices only while a new arrival (the supplier's creatures) is registered. */
    public static int[] cycle() {
        return com.coolfreeze23.headinajar.supplier.Supplier.delivered().isEmpty() ? CYCLE : WITH_INDUCTION;
    }

    /** The notice after {@code now} in the cycle (a notice not in it, set by command, goes to the first). */
    public static int next(int now) {
        int[] cycle = cycle();
        for (int i = 0; i < cycle.length; i++) if (cycle[i] == now) return cycle[(i + 1) % cycle.length];
        return cycle[0];
    }

    /** The notice a placard state shows, on either block (-1: not a placard). */
    public static int notice(BlockState state) {
        if (state.getBlock() instanceof SafetyPlacardAddendumBlock) return state.getValue(SafetyPlacardAddendumBlock.NOTICE);
        if (state.getBlock() instanceof SafetyPlacardBlock) return state.getValue(NOTICE);
        return -1;
    }

    /** The placard state showing {@code notice}, facing as {@code state} does: this block up to 20, the addendum after. */
    public static BlockState withNotice(BlockState state, int notice) {
        Direction facing = state.hasProperty(FACING) ? state.getValue(FACING) : Direction.NORTH;
        if (notice > NOTICE_MAX) {
            return com.coolfreeze23.headinajar.registry.ModRegistry.SAFETY_PLACARD_ADDENDUM.get().defaultBlockState()
                    .setValue(FACING, facing).setValue(SafetyPlacardAddendumBlock.NOTICE, notice);
        }
        return com.coolfreeze23.headinajar.registry.ModRegistry.SAFETY_PLACARD.get().defaultBlockState().setValue(FACING, facing).setValue(NOTICE, notice);
    }

    /** The last notice this block holds. */
    public static final int NOTICE_MAX = 20;

    public SafetyPlacardBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultNotice(stateDefinition.any().setValue(FACING, Direction.NORTH)));
    }

    /** This block's first notice on {@code state} (the addendum's is 21). */
    protected BlockState defaultNotice(BlockState state) {
        return state.setValue(NOTICE, 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, NOTICE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (face.getAxis().isVertical()) face = context.getHorizontalDirection().getOpposite();
        BlockState state = defaultBlockState().setValue(FACING, face);
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        return level.getBlockState(pos.relative(facing.getOpposite())).isFaceSturdy(level, pos.relative(facing.getOpposite()), facing);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return dir == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)
                ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : state;
    }

    /** The framed board, its back on the wall: the whole face of the block, 3 px deep (facing north: the wall to the south). */
    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 13, 16, 16, 16);
    private static final VoxelShape[] SHAPES = new VoxelShape[4];

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (facing.getAxis().isVertical()) return Shapes.block();
        int i = facing.get2DDataValue();
        if (SHAPES[i] == null) SHAPES[i] = com.coolfreeze23.headinajar.machine.TallMachine.rotate(SHAPE_NORTH, facing);
        return SHAPES[i];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int next = next(notice(state));
        if (!level.isClientSide) {
            level.setBlock(pos, withNotice(state, next), 3);
            player.displayClientMessage(Component.translatable("placard.headinajar." + next), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
