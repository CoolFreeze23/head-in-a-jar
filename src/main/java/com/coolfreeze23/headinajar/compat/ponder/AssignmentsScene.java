package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.registry.WorkRegistry;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import net.minecraft.world.level.block.Blocks;

/** A single worksite redrawn for each card. All of its blocks are available without a supplier. */
final class AssignmentsScene {
    private AssignmentsScene() {}

    static void assignments(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("assignments", "More jobs for your Clipboard");
        scene.configureBasePlate(0, 0, 7);
        OrientationPonder.frame(scene, .84f);
        scene.showBasePlate();
        var world = scene.world();
        var overlay = scene.overlay();
        var clock = new BlockPos(5, 1, 5);
        var source = new BlockPos(5, 1, 1);
        var drop = new BlockPos(1, 1, 5);
        var patch = util.select().fromTo(1, 1, 1, 3, 1, 3);
        var crops = util.select().fromTo(1, 2, 1, 3, 2, 3);
        var clipboard = new ItemStack(WorkRegistry.CLIPBOARD.get());
        var card = new ItemStack(WorkRegistry.JOB_CARD.get());
        scene.idle(8);
        world.showSection(util.select().position(clock), Direction.DOWN);
        scene.idle(14);
        overlay.showText(overlayTicks(120)).independent(ItemScene.captionY(40))
                .text("Bind the Clipboard to the clock. Update marks. Use it in the air to print cards for the Job Rack.");
        overlay.showControls(util.vector().topOf(clock), Pointing.DOWN, overlayTicks(39)).rightClick().withItem(clipboard);
        scene.idle(39);
        overlay.showControls(util.vector().topOf(clock), Pointing.DOWN, overlayTicks(33)).withItem(new ItemStack(Items.PAPER));
        scene.idle(33);
        overlay.showControls(util.vector().topOf(clock), Pointing.DOWN, 36).withItem(card);
        scene.effects().indicateSuccess(clock);
        scene.idle(48);

        scene.addKeyframe();
        overlay.showText(116).independent(ItemScene.captionY(40))
                .text("For Sorting, mark one Pick-Up. Sneak and mark a chest for Drop-Off. Set its filter to wheat.");
        world.showSection(util.select().position(source), Direction.DOWN);
        scene.idle(13);
        overlay.showOutline(PonderPalette.INPUT, source, util.select().position(source), 98);
        overlay.showControls(util.vector().topOf(source), Pointing.DOWN, 32).rightClick().withItem(clipboard);
        scene.idle(24);
        world.showSection(util.select().position(drop), Direction.DOWN);
        scene.idle(13);
        overlay.showOutline(PonderPalette.OUTPUT, drop, util.select().position(drop), 64);
        overlay.showControls(util.vector().topOf(drop), Pointing.DOWN, overlayTicks(38)).rightClick().whileSneaking().withItem(clipboard);
        scene.idle(38);
        overlay.showBigLine(PonderPalette.OUTPUT, util.vector().topOf(source), util.vector().topOf(drop), 30);
        overlay.showControls(util.vector().topOf(drop), Pointing.DOWN, 30).withItem(new ItemStack(Items.WHEAT));
        scene.idle(34);

        scene.addKeyframe();
        world.hideSection(util.select().position(source), Direction.UP);
        world.showSection(patch, Direction.DOWN);
        world.showSection(crops, Direction.DOWN);
        scene.idle(16);
        overlay.showText(102).independent(ItemScene.captionY(40))
                .text("For Farming, hire a villager. Mark a Drop-Off and opposite field corners.");
        overlay.showControls(util.vector().topOf(1, 2, 1), Pointing.DOWN, 29).rightClick().withItem(clipboard);
        scene.idle(33);
        overlay.showControls(util.vector().topOf(3, 2, 3), Pointing.DOWN, 29).rightClick().withItem(clipboard);
        scene.idle(30);
        overlay.showOutline(PonderPalette.INPUT, "field", crops, 39);
        overlay.showOutline(PonderPalette.OUTPUT, drop, util.select().position(drop), 39);
        overlay.showBigLine(PonderPalette.OUTPUT, util.vector().topOf(2, 2, 2), util.vector().topOf(drop), 39);
        scene.idle(44);

        scene.addKeyframe();
        world.hideSection(crops, Direction.UP);
        scene.idle(16);
        for (int x = 1; x <= 3; x++)
            for (int z = 1; z <= 3; z++)
                world.setBlock(new BlockPos(x, 1, z), Blocks.GRASS_BLOCK.defaultBlockState(), false);
        var nose = world.createEntity(level -> {
            var sniffer = new Sniffer(EntityType.SNIFFER, level);
            sniffer.moveTo(2.5, 2, 2.5, 135, 0);
            sniffer.yBodyRotO = sniffer.yBodyRot = sniffer.yHeadRotO = sniffer.yHeadRot = 135;
            sniffer.setNoAi(true);
            sniffer.setSilent(true);
            return sniffer;
        });
        overlay.showText(106).independent(ItemScene.captionY(40))
                .text("For Survey, hire a sniffer first. Mark diggable soil and a Drop-Off for its finds.");
        overlay.showControls(util.vector().topOf(2, 3, 2), Pointing.DOWN, 41).rightClick()
                .withItem(new ItemStack(WorkRegistry.STAFF_LANYARD.get()));
        scene.idle(45);
        overlay.showOutline(PonderPalette.INPUT, "soil", patch, 58);
        overlay.showOutline(PonderPalette.OUTPUT, drop, util.select().position(drop), 58);
        overlay.showControls(util.vector().topOf(drop), Pointing.DOWN, 50).withItem(new ItemStack(Items.TORCHFLOWER_SEEDS));
        scene.idle(65);

        scene.addKeyframe();
        world.modifyEntity(nose, Entity::discard);
        world.hideSection(patch, Direction.UP);
        scene.idle(16);
        // Hiding leaves the blocks in the level. The guard stands in the old field's corner.
        world.setBlocks(patch, Blocks.AIR.defaultBlockState(), false);
        var guard = world.createEntity(level -> {
            var villager = new Villager(EntityType.VILLAGER, level);
            villager.moveTo(3.5, 1, 3.5, 145, 0);
            villager.yBodyRotO = villager.yBodyRot = villager.yHeadRotO = villager.yHeadRot = 145;
            villager.setNoAi(true);
            villager.setSilent(true);
            return villager;
        });
        overlay.showText(overlayTicks(119)).independent(ItemScene.captionY(40))
                .text("For Security, mark a patrol area for a hired villager. Clear all areas to patrol the whole site.");
        overlay.showOutline(PonderPalette.INPUT, "patrol", util.select().fromTo(2, 0, 1, 4, 0, 5), 42);
        scene.idle(46);
        overlay.showOutline(PonderPalette.OUTPUT, "site", util.select().fromTo(0, 0, 0, 6, 0, 6), 64);
        overlay.showControls(util.vector().topOf(3, 2, 3), Pointing.DOWN, 52).rightClick().withItem(card);
        scene.idle(73);

        scene.addKeyframe();
        world.modifyEntity(guard, Entity::discard);
        overlay.showText(overlayTicks(126)).independent(ItemScene.captionY(40))
                .text("For Contract Sorting with Vanilla Backport, hire a copper golem. Mark a plain chest for Drop-Off.");
        overlay.showOutline(PonderPalette.INPUT, clock, util.select().position(clock), 45);
        scene.idle(49);
        overlay.showOutline(PonderPalette.OUTPUT, drop, util.select().position(drop), 65);
        overlay.showControls(util.vector().topOf(drop), Pointing.DOWN, 55).rightClick().whileSneaking().withItem(clipboard);
        scene.idle(61);
        scene.effects().indicateSuccess(drop);
        scene.idle(16);
        scene.markAsFinished();
    }
}

