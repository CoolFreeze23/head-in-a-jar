package com.coolfreeze23.headinajar.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Dev-only checks that a game and a server agree on block state ids (the 0.8.3 placard join). Vanilla calls only, so the
 * same file also runs in an older checkout. Reading changes nothing; the plan's lines are server commands.
 * <ul>
 * <li>{@code stateids [NAMESPACE]}: writes {@code stateids.txt} beside the report: every block this game numbers, in
 * id order, as {@code id key states first-state-id}, and every Safety Placard state with its id; the report gets the
 * totals and whether the placard addendum has ids here (joined to an older server it has none).</li>
 * <li>{@code stateplan X Y Z [NAMESPACE]}: queues one {@code setblock} per Safety Placard state and per first and last
 * state of every other block of NAMESPACE (default headinajar) this game numbers, on a grid from X Y Z (a stone
 * backing behind each placard), each written as this game spells the state. The server parses the spelling with its own
 * blocks and sends back its own id.</li>
 * <li>{@code stateread}: reads each planned position from this game's own copy of the world and reports how many hold
 * exactly the state planned (a wrong id table shows a different state, or another block); a machine that set its own
 * lamp or level since is counted apart, and every other block named.</li>
 * </ul>
 */
final class StateIdProbe {
    private record Planned(BlockPos pos, BlockState state) {
    }

    private static final List<Planned> PLAN = new ArrayList<>();

    private StateIdProbe() {
    }

    static String ids(Path dir, String[] parts) throws IOException {
        String ns = parts.length > 1 ? parts[1].trim() : "headinajar";
        List<String> out = new ArrayList<>();
        int blocks = 0, last = -1, ours = 0, ourStates = 0;
        for (Block b : BuiltInRegistries.BLOCK) {
            var states = b.getStateDefinition().getPossibleStates();
            var key = BuiltInRegistries.BLOCK.getKey(b);
            out.add(BuiltInRegistries.BLOCK.getId(b) + " " + key + " " + states.size() + " " + Block.BLOCK_STATE_REGISTRY.getId(states.get(0)));
            blocks++;
            last = Math.max(last, Block.BLOCK_STATE_REGISTRY.getId(states.get(states.size() - 1)));
            if (key.getNamespace().equals(ns)) {
                ours++;
                ourStates += states.size();
            }
        }
        Block placard = BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse("headinajar:safety_placard"));
        var p = placard.getStateDefinition().getPossibleStates();
        for (BlockState s : p) out.add("placard " + BlockStateParser.serialize(s) + " " + Block.BLOCK_STATE_REGISTRY.getId(s));
        var addendumKey = net.minecraft.resources.ResourceLocation.parse("headinajar:safety_placard_addendum");
        String addendum = "absent";
        if (BuiltInRegistries.BLOCK.containsKey(addendumKey)) {
            Block a = BuiltInRegistries.BLOCK.get(addendumKey);
            addendum = "registered here, block id " + BuiltInRegistries.BLOCK.getId(a) + ", first state id "
                    + Block.BLOCK_STATE_REGISTRY.getId(a.getStateDefinition().getPossibleStates().get(0));
        }
        Files.createDirectories(dir);
        Files.write(dir.resolve("stateids.txt"), out);
        return "stateids -> " + blocks + " blocks numbered, highest state id " + last + ", id map size " + Block.BLOCK_STATE_REGISTRY.size()
                + "; " + ns + ": " + ours + " blocks, " + ourStates + " states; safety_placard " + p.size() + " states, ids "
                + Block.BLOCK_STATE_REGISTRY.getId(p.get(0)) + ".." + Block.BLOCK_STATE_REGISTRY.getId(p.get(p.size() - 1))
                + "; safety_placard_addendum: " + addendum + " (stateids.txt)";
    }

    static List<String> plan(Minecraft mc, String[] parts) {
        String[] a = parts[1].trim().split("\\s+");
        BlockPos origin = new BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
        String ns = a.length > 3 ? a[3] : "headinajar";
        PLAN.clear();
        List<BlockState> states = new ArrayList<>();
        for (Block b : BuiltInRegistries.BLOCK) {
            var key = BuiltInRegistries.BLOCK.getKey(b);
            if (!key.getNamespace().equals(ns)) continue;
            var all = b.getStateDefinition().getPossibleStates();
            if (key.getPath().equals("safety_placard")) {
                states.addAll(all);
            } else {
                states.add(all.get(0));
                if (all.size() > 1) states.add(all.get(all.size() - 1));
            }
        }
        List<String> lines = new ArrayList<>();
        lines.add("report stateplan -> " + states.size() + " states of " + ns + " from " + origin.toShortString());
        int perRow = 24;
        for (int i = 0; i < states.size(); i++) {
            BlockState s = states.get(i);
            BlockPos pos = origin.offset((i % perRow) * 2, 0, (i / perRow) * 3);
            if (BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath().startsWith("safety_placard")
                    && s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                Direction f = s.getValue(BlockStateProperties.HORIZONTAL_FACING);
                BlockPos back = pos.relative(f.getOpposite());
                lines.add("setblock " + back.getX() + " " + back.getY() + " " + back.getZ() + " minecraft:stone");
            }
            lines.add("setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + BlockStateParser.serialize(s));
            PLAN.add(new Planned(pos, s));
        }
        return lines;
    }

    static String read(Minecraft mc) {
        int same = 0, placards = 0, placardsSame = 0, ownState = 0;
        List<String> wrong = new ArrayList<>();
        for (Planned p : PLAN) {
            BlockState here = mc.level.getBlockState(p.pos());
            boolean ok = here == p.state();
            if (ok) same++;
            else if (here.getBlock() == p.state().getBlock()) ownState++;    // the block set its own state since (a lamp, a level)
            else if (wrong.size() < 20) wrong.add(p.pos().toShortString() + " planned " + BlockStateParser.serialize(p.state()) + " shows " + BlockStateParser.serialize(here));
            if (BuiltInRegistries.BLOCK.getKey(p.state().getBlock()).getPath().equals("safety_placard")) {
                placards++;
                if (ok) placardsSame++;
            }
        }
        return "stateread -> " + same + " of " + PLAN.size() + " hold the state planned (Safety Placard " + placardsSame + " of " + placards + "); "
                + ownState + " hold the block planned in a state it set itself since; " + (PLAN.size() - same - ownState) + " hold another block"
                + (wrong.isEmpty() ? "" : "; differ: " + String.join(" | ", wrong));
    }
}
