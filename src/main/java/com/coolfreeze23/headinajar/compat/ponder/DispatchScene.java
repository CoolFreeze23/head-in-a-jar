package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;

import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import net.minecraft.world.phys.Vec3;

final class DispatchScene {
    private DispatchScene() {
    }

    static void dispatch(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("dispatch", "Hiring a Delivery Pig");
        scene.configureBasePlate(0, 0, 7);
        scene.showBasePlate();
        BlockPos clock = util.grid().at(5, 1, 5);
        BlockPos pickup = util.grid().at(5, 1, 1);
        BlockPos drop = util.grid().at(1, 1, 4);
        // Approach on the camera side with room for the snout beyond the hitbox.
        Vec3 start = util.vector().topOf(clock.north().below()).add(0, 0, -.35);
        Vec3 load = util.vector().topOf(pickup.west().below()).add(-.5, 0, 0);
        Vec3 unload = util.vector().topOf(drop.north().below()).add(0, 0, -.5);
        ItemStack clipboard = new ItemStack(WorkRegistry.CLIPBOARD.get());

        scene.idle(10);
        scene.world().showSection(util.select().position(clock), Direction.DOWN);
        scene.idle(12);
        scene.addKeyframe();
        var pig = scene.world().createEntity(level -> {
            var actor = LessonPig.create(level);
            actor.moveTo(start.x, start.y, start.z, 145, 0);
            actor.yBodyRot = actor.yBodyRotO = actor.yHeadRot = actor.yHeadRotO = 145;
            return actor;
        });
        scene.overlay().showText(overlayTicks(81)).independent(40)
                .text("Hire an adult pig near your Time Clock with a Staff Lanyard.");
        scene.overlay().showControls(start, Pointing.UP, 38).rightClick()
                .withItem(new ItemStack(WorkRegistry.STAFF_LANYARD.get()));
        scene.idle(40);
        scene.world().modifyEntity(pig, e -> ((LessonPig) e).hire(true));
        face(scene, pig, util.vector().centerOf(clock), 10);
        scene.world().modifyBlock(clock, s -> s.setValue(MachineLamp.LAMP, MachineLamp.READY), false);
        scene.effects().indicateSuccess(clock);
        scene.idle(30);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(86)).independent(40)
                .text("Pigs work days. Stock the clock's Pay Drawer with one carrot per dawn.");
        scene.overlay().showOutline(PonderPalette.OUTPUT, clock, util.select().position(clock), 70);
        scene.overlay().showControls(util.vector().topOf(clock), Pointing.DOWN, 60).withItem(new ItemStack(Items.CARROT));
        scene.idle(52);
        face(scene, pig, load, 10);
        scene.idle(23);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(90)).independent(40)
                .text("Use a Clipboard on the clock, then on a stocked barrel to mark the Pick-Up.");
        scene.overlay().showControls(util.vector().topOf(clock), Pointing.DOWN, 32).rightClick().withItem(clipboard);
        scene.idle(30);
        scene.world().showSection(util.select().position(pickup), Direction.DOWN);
        scene.idle(12);
        scene.overlay().showControls(util.vector().topOf(pickup), Pointing.DOWN, 40).rightClick().withItem(clipboard);
        scene.overlay().showOutline(PonderPalette.INPUT, pickup, util.select().position(pickup), 130);
        scene.idle(48);

        scene.addKeyframe();
        scene.world().showSection(util.select().position(drop), Direction.DOWN);
        scene.overlay().showText(overlayTicks(75)).independent(40)
                .text("Sneak and use the Clipboard on a second barrel to mark the Drop-Off.");
        scene.idle(12);
        scene.overlay().showOutline(PonderPalette.OUTPUT, drop, util.select().position(drop), 70);
        scene.overlay().showControls(util.vector().blockSurface(drop, Direction.NORTH), Pointing.UP, 55)
                .rightClick().whileSneaking().withItem(clipboard);
        scene.idle(63);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(85)).independent(40)
                .text("Use the Clipboard in the air. Print a Hauling card with one sheet of paper.");
        Vec3 desk = util.vector().centerOf(3, 2, 2);
        scene.overlay().showControls(desk, Pointing.DOWN, overlayTicks(36)).rightClick().withItem(clipboard);
        scene.idle(36);
        scene.overlay().showControls(desk, Pointing.DOWN, overlayTicks(23)).withItem(new ItemStack(Items.PAPER));
        scene.idle(23);
        scene.overlay().showControls(desk, Pointing.DOWN, overlayTicks(26)).withItem(new ItemStack(WorkRegistry.JOB_CARD.get()));
        scene.idle(26);

        scene.addKeyframe();
        scene.overlay().showText(126).independent(40)
                .text("Give the card to the pig. It carries one stack at a time.");
        scene.overlay().showControls(start.add(0, .7, 0), Pointing.UP, 20).rightClick()
                .withItem(new ItemStack(WorkRegistry.JOB_CARD.get()));
        scene.idle(22);
        scene.world().modifyBlock(clock, s -> s.setValue(MachineLamp.LAMP, MachineLamp.WORK), false);
        scene.overlay().showOutline(PonderPalette.INPUT, pickup, util.select().position(pickup), 60);
        walk(scene, pig, load, 0, 35);
        face(scene, pig, util.vector().centerOf(pickup), 10);
        scene.world().modifyEntity(pig, e -> ((LessonPig) e).nod());
        scene.world().cycleBlockProperty(pickup, BarrelBlock.OPEN);
        Vec3 source = util.vector().topOf(pickup);
        var steel = scene.world().createItemEntity(source, Vec3.ZERO, new ItemStack(ModRegistry.SURGICAL_STEEL_BLOCK_ITEM.get(), 4));
        scene.world().modifyEntity(steel, e -> e.setNoGravity(true));
        arc(scene, steel, source, load.add(0, 1, 0));
        scene.world().modifyEntity(steel, Entity::discard);
        scene.world().modifyEntity(pig, e -> ((LessonPig) e).carry(true));
        scene.world().cycleBlockProperty(pickup, BarrelBlock.OPEN);
        scene.idle(4);
        scene.overlay().showOutline(PonderPalette.OUTPUT, drop, util.select().position(drop), 72);
        walk(scene, pig, unload, 14, 34);
        face(scene, pig, util.vector().centerOf(drop), 7);
        scene.world().modifyEntity(pig, e -> ((LessonPig) e).nod());
        scene.world().cycleBlockProperty(drop, BarrelBlock.OPEN);
        scene.world().modifyEntity(pig, e -> ((LessonPig) e).carry(false));
        var delivered = scene.world().createItemEntity(unload.add(0, 1, 0), Vec3.ZERO,
                new ItemStack(ModRegistry.SURGICAL_STEEL_BLOCK_ITEM.get(), 4));
        scene.world().modifyEntity(delivered, e -> e.setNoGravity(true));
        arc(scene, delivered, unload.add(0, 1, 0), util.vector().topOf(drop).add(0, -.25, 0));
        scene.world().modifyEntity(delivered, Entity::discard);
        scene.world().cycleBlockProperty(drop, BarrelBlock.OPEN);
        scene.world().modifyBlock(clock, s -> s.setValue(MachineLamp.LAMP, MachineLamp.READY), false);
        scene.effects().indicateSuccess(drop);
        scene.idle(22);
    }

    private static void face(SceneBuilder scene, ElementLink<EntityElement> pig, Vec3 target, int ticks) {
        walk(scene, pig, target, ticks, 0);
    }

    private static void walk(SceneBuilder scene, ElementLink<EntityElement> pig, Vec3 to, int turn, int travel) {
        scene.world().modifyEntity(pig, e -> ((LessonPig) e).headFor(to, turn, travel));
        scene.idle(turn + travel + 1);
    }

    private static void arc(SceneBuilder scene, ElementLink<EntityElement> item, Vec3 from, Vec3 to) {
        for (int i = 1; i <= 10; i++) {
            double t = i / 10d;
            Vec3 pos = from.lerp(to, t).add(0, 2 * t * (1 - t), 0);
            scene.world().modifyEntity(item, e -> e.setPos(pos));
            scene.idle(1);
        }
    }
}
