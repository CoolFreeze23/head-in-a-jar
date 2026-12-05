package com.coolfreeze23.headinajar.client.jars;

import com.coolfreeze23.headinajar.airship.Airship;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * 0.8.3, Stage by Stage: the dried ghast the Life Support Cradle draws in its chair, as vanilla's own block state by id
 * ({@code minecraft:dried_ghast}): its {@code hydration} (0-3) for the therapy's stage (1-4) and its {@code facing} north
 * (the chair's front). Its properties are found by name, so no supplier class is named; without the supplier there is
 * no dried ghast and nothing is drawn.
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
