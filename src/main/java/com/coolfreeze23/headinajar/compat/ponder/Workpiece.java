package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Step;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.WallTorchBlock;

/** Visible changes made by tools on the disposable stage. No harvesting, inventory or drop logic runs. */
final class Workpiece {
    private Workpiece() {}

    static boolean prepareTool(String item, String focus) {
        return switch (item) {
            case "mecha_harvester" -> focus.equals("minecraft:farmland");
            case "mecha_chainsaw" -> focus.equals("minecraft:oak_log");
            case "mecha_drill" -> focus.equals("minecraft:stone");
            default -> false;
        };
    }

    private static Selection cropPatch(SceneBuildingUtil util, BlockPos pos) {
        return util.select().fromTo(pos.offset(-2, 0, -2), pos.offset(2, 0, 2));
    }

    static Selection section(SceneBuilder scene, SceneBuildingUtil util, String item, BlockPos pos, boolean first) {
        if (item.equals("mecha_harvester")) {
            var patch = cropPatch(util, pos);
            if (first) {
                var soil = util.select().fromTo(pos.offset(-2, -1, -2), pos.offset(2, -1, 2));
                scene.world().setBlocks(soil, Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7), false);
                scene.world().setBlocks(patch, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7), false);
                // Leave one immature plant for the player to compare after the pass.
                scene.world().setBlock(pos.offset(-1, 0, -2),
                        Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 3), false);
            }
            return patch;
        }
        boolean saw = item.equals("mecha_chainsaw");
        var target = saw ? util.select().fromTo(pos, pos.above(2))
                : util.select().fromTo(pos.west(), pos.east().above(2));
        // The file only contains the first layer. Extend the schematic before showing the section.
        if (first) scene.addInstruction(s -> target.forEach(p ->
                s.getWorld().setBlock(p, (saw ? Blocks.OAK_LOG : Blocks.STONE).defaultBlockState(), 3)));
        return target;
    }

    /** Return the number of ticks taken from the caption's existing reading time. */
    static int perform(SceneBuilder scene, String item, Step step, BlockPos pos, ElementLink<EntityElement> mech) {
        if (item.equals("drill_bit") && step.focus().equals("minecraft:stone") && step.cue().equals("take")) {
            scene.world().destroyBlock(pos);
            return 0;
        }
        if (mech == null) return 0;
        boolean hand = item.equals("mecha_manipulator_hand") && step.focus().equals("minecraft:stone");
        if (!hand && !prepareTool(item, step.focus())) return 0;
        String cue = switch (item) {
            case "mecha_drill" -> "show";
            case "mecha_chainsaw" -> "warn";
            default -> "success";
        };
        if (!step.cue().equals(cue)) return 0;
        scene.world().modifyEntity(mech, LessonActors::move);
        scene.idle(8);
        if (hand) {
            var torch = pos.north();
            scene.world().setBlock(torch, Blocks.WALL_TORCH.defaultBlockState()
                    .setValue(WallTorchBlock.FACING, Direction.NORTH), false);
            scene.world().showSection(scene.getScene().getSceneBuildingUtil().select().position(torch), Direction.DOWN);
            return 8;
        }
        if (item.equals("mecha_harvester")) {
            var patch = cropPatch(scene.getScene().getSceneBuildingUtil(), pos);
            scene.world().modifyBlocks(patch, s -> s.is(Blocks.WHEAT) && s.getValue(CropBlock.AGE) == 7
                    ? Blocks.WHEAT.defaultBlockState() : s, false);
            return 8;
        }
        boolean saw = item.equals("mecha_chainsaw");
        // Ten increments take Ponder's crack overlay all the way through to block removal.
        for (int i = 0; i < 10; i++) {
            if (saw) scene.world().incrementBlockBreakingProgress(pos);
            else for (var p : BlockPos.betweenClosed(pos.west(), pos.east().above(2)))
                scene.world().incrementBlockBreakingProgress(p.immutable());
            scene.idle(3);
        }
        if (!saw) return 38;
        scene.world().destroyBlock(pos.above());
        scene.idle(4);
        scene.world().destroyBlock(pos.above(2));
        return 42;
    }
}
