package com.coolfreeze23.headinajar.heritage;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.item.LifeSupportJarItem;
import com.coolfreeze23.headinajar.item.MechaFrameItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;

/** Tabletop cutaways. Trying an ingredient here never consumes it or starts a real operation. */
public final class TrainingModelBlock extends Block {
    public enum Room implements StringRepresentable {
        CLINIC(12.2), CANTEEN(12.9), RESEARCH(13.8), GARAGE(11.88), CONTAINMENT(11.4);

        // Keep one easy target across the plinth, up to the tallest cube in tools/gen_training.py.
        private final VoxelShape northSouth, eastWest;

        Room(double height) {
            northSouth = Block.box(1, 0, 0, 15, height, 16);
            eastWest = Block.box(0, 0, 1, 16, height, 15);
        }

        @Override public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public boolean accepts(ItemStack stack) {
            if (stack.isEmpty()) return false;
            return switch (this) {
                case CLINIC -> GalvanicPileBlockEntity.fuelValue(stack) > 0;
                case CANTEEN -> stack.is(WorkRegistry.STAFF_LANYARD.get());
                case RESEARCH -> stack.getItem() instanceof GeneticsItems.SyringeItem;
                case GARAGE -> stack.getItem() instanceof MechaFrameItem || stack.is(ModRegistry.SERVO.get());
                case CONTAINMENT -> stack.getItem() instanceof LifeSupportJarItem;
            };
        }
    }

    public static final EnumProperty<Room> ROOM = EnumProperty.create("room", Room.class);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final MapCodec<TrainingModelBlock> CODEC = simpleCodec(TrainingModelBlock::new);
    private static final int DEMONSTRATE = 1;

    public TrainingModelBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ROOM, Room.CLINIC).setValue(FACING, Direction.NORTH));
    }

    @Override protected MapCodec<TrainingModelBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(ROOM, FACING);
    }
    @Override protected BlockState rotate(BlockState state, Rotation turn) {
        return state.setValue(FACING, turn.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Room room = state.getValue(ROOM);
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? room.eastWest : room.northSouth;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                          Player player, BlockHitResult hit) {
        explain(state, level, pos, player, ItemStack.EMPTY);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                                       Player player, InteractionHand hand, BlockHitResult hit) {
        explain(state, level, pos, player, stack);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void explain(BlockState state, Level level, BlockPos pos, Player player, ItemStack sample) {
        if (!(player instanceof ServerPlayer reader) || reader.isSpectator()) return;
        Room room = state.getValue(ROOM);
        boolean correct = room.accepts(sample);
        reader.displayClientMessage(Component.translatable("branch.headinajar.model." + room.getSerializedName()
                + (correct ? ".match" : "")), true);
        level.playSound(null, pos, correct ? SoundEvents.EXPERIENCE_ORB_PICKUP : SoundEvents.LEVER_CLICK,
                SoundSource.BLOCKS, 0.4f, correct ? 1.2f : 0.75f);
        if (correct) {
            level.blockEvent(pos, state.getBlock(), DEMONSTRATE, room.ordinal());
            Advance.grant(reader, "paid_training");
        }
    }

    @Override protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (id != DEMONSTRATE || param != state.getValue(ROOM).ordinal()) return false;
        if (level.isClientSide) com.coolfreeze23.headinajar.client.TrainingModels.play(level, pos, state);
        return true;
    }
}
