package com.coolfreeze23.headinajar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The Safety Placard's later notices (0.8.3 and on): the same board, a second block, because the first block's notice
 * property is full and widening it would move every block state id after it. It is never placed by hand: a placard
 * turned past its last notice becomes this block, and this block turned past its last becomes the first notice again.
 * It is named, dropped and picked as the Safety Placard. An older server never sends it, so a newer game joins an older
 * server unchanged; an older game cannot join a server that has it (it is a block the older game does not know).
 */
public class SafetyPlacardAddendumBlock extends SafetyPlacardBlock {
    /**
     * The notice shown, by its own number (21 is the first). 21 to 52, so later notices need no new block states: a
     * notice is in the cycle only once its release ships it ({@link SafetyPlacardBlock#cycle()}).
     */
    public static final IntegerProperty NOTICE = IntegerProperty.create("notice", 21, 52);
    /** The first and last notices this block holds. */
    public static final int FIRST = 21, LAST = 52;

    public SafetyPlacardAddendumBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockState defaultNotice(BlockState state) {
        return state.setValue(NOTICE, FIRST);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, NOTICE);
    }

    /** The Safety Placard's own name, so Jade and the F3 screen's target say what it is. */
    @Override
    public String getDescriptionId() {
        return "block.headinajar.safety_placard";
    }

    @Override
    @SuppressWarnings("deprecation")
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(com.coolfreeze23.headinajar.registry.ModRegistry.SAFETY_PLACARD_ITEM.get());
    }
}
