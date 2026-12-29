package com.coolfreeze23.headinajar.client.jars;

import com.coolfreeze23.headinajar.airship.Airship;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Maps Cradle stages 1 through 4 to hydration levels 0 through 3 on the north-facing dried ghast.
 * Resolve the block and properties by name. If the optional block is absent, draw nothing.
 */
public final class DriedGhastLook {
    private DriedGhastLook() {
    }

    private static Block block;
    private static BlockState[] states;

    /** The dried ghast's block state for a therapy stage (1-4), or null when there is none to draw. */
    public static BlockState state(int stage) {
        if (stage < 1 || stage > 4) return null;
        Block now = Airship.driedGhast().orElse(null);
        if (now == null) return null;
        if (now != block || states == null) {
            block = now;
            states = new BlockState[4];
            for (int i = 0; i < 4; i++) states[i] = with(with(now.defaultBlockState(), "hydration", i), "facing", Direction.NORTH);
        }
        return states[stage - 1];
    }

    /** The state with its property {@code name} set to {@code value}, if it has that property and value; else as it was. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static BlockState with(BlockState state, String name, Object value) {
        Property property = state.getBlock().getStateDefinition().getProperty(name);
        if (property == null) return state;
        for (Object v : property.getPossibleValues()) {
            if (v.equals(value)) return state.setValue(property, (Comparable) v);
        }
        return state;
    }
}
