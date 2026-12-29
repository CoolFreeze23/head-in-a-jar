package com.coolfreeze23.headinajar.block;

import com.coolfreeze23.headinajar.machine.KitMachineBlock;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.machine.MachineTopBlock;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.Shapes;

/** A three-by-three jury box for nine jarred heads. The gauge shows the broth level. */
public class CerebralArrayBlock extends KitMachineBlock<CerebralArrayBlockEntity> {
    public static final IntegerProperty BROTH = MachineLamp.level("broth");

    public CerebralArrayBlock(Properties properties) {
        super(properties, () -> ModRegistry.ARRAY_BE.get(), CerebralArrayBlockEntity::new, CerebralArrayBlockEntity::kitTick,
                // The shape reaches the four adjacent cells. The engine skips the diagonals in collision checks.
                // Placement still needs clearance at all four corners.
                Block.box(-16, 0, -16, 32, 16, 32),
                Shapes.or(Block.box(-16, 0, -16, 32, 2, 0), Block.box(-16, 0, 0, 32, 15, 16), Block.box(-16, 0, 16, 32, 32, 32)));
    }

    /** Placement clearance extends one block in each horizontal direction and four blocks up from the base. */
    public static final int REACH = 1, HEIGHT = 4;

    /**
     * Check clearance around the base and top only when placing a new Array. Existing Arrays may overlap their
     * neighbours without breaking them.
     */
    public static boolean roomFor(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        for (int dy = 0; dy < HEIGHT; dy++) {
            for (int dx = -REACH; dx <= REACH; dx++) {
                for (int dz = -REACH; dz <= REACH; dz++) {
                    if (dy < 2 && dx == 0 && dz == 0) continue;          // its own cell and its top's (TallMachineItem looks at that)
                    net.minecraft.core.BlockPos p = pos.offset(dx, dy, dz);
                    if (!level.isInWorldBounds(p) || !level.getBlockState(p).canBeReplaced()) return false;
                }
            }
        }
        return true;
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        if (!roomFor(context.getLevel(), context.getClickedPos())) {
            if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player)
                com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "array.no_room");
            return null;
        }
        BlockState placed = super.getStateForPlacement(context);
        // Air can still contain part of a neighbouring Array or Mount. Check its outline too.
        if (placed != null && com.coolfreeze23.headinajar.machine.OversizeReach.crowds(context.getLevel(), context.getClickedPos(), placed)) {
            if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player)
                com.coolfreeze23.headinajar.feedback.Refusals.deny(player, "array.no_room");
            return null;
        }
        return placed;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BROTH);
    }

    /** A sampling tool draws from the first director that has not given today (the Living Library). */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, BlockState state, net.minecraft.world.level.Level level,
                                                                  net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player,
                                                                  net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        if (stack.getItem() instanceof com.coolfreeze23.headinajar.item.GeneticsItems.SyringeItem && level.getBlockEntity(pos) instanceof CerebralArrayBlockEntity a) {
            if (level.isClientSide) return net.minecraft.world.ItemInteractionResult.SUCCESS;
            if (HeadDonor.array((net.minecraft.server.level.ServerPlayer) player, stack, hand, a)) return net.minecraft.world.ItemInteractionResult.CONSUME;
        }
        if (stack.is(net.minecraft.world.item.Items.CAKE) && level.getBlockEntity(pos) instanceof CerebralArrayBlockEntity a && a.heads() > 0) {
            if (!level.isClientSide) com.coolfreeze23.headinajar.feedback.Refusals.deny((net.minecraft.server.level.ServerPlayer) player,
                    com.coolfreeze23.headinajar.feedback.Refuser.at(a), "staff.board_cake");
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        // 0.8.0: a copper golem statue is not a head for the Board (it would otherwise open the Array's screen)
        if (stack.is(com.coolfreeze23.headinajar.supplier.SuppliedMachines.STATUE_ITEMS) && level.getBlockEntity(pos) instanceof CerebralArrayBlockEntity a) {
            if (!level.isClientSide) com.coolfreeze23.headinajar.feedback.Refusals.deny((net.minecraft.server.level.ServerPlayer) player,
                    com.coolfreeze23.headinajar.feedback.Refuser.at(a), "array.statue");
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    public MachineTopBlock.Kind topKind() {
        return MachineTopBlock.Kind.CEREBRAL_ARRAY;
    }

    /** The lamp is on the gavel's bracket, on the desk. */
    @Override
    public boolean lampAbove() {
        return true;
    }
}
