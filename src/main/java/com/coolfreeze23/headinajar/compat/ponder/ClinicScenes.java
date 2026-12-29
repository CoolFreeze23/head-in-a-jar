package com.coolfreeze23.headinajar.compat.ponder;

import static com.coolfreeze23.headinajar.registry.ModRegistry.*;

import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.client.SignHold;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.menu.SeparationChairMenu;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.PonderOverlayElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import net.minecraft.world.phys.Vec3;

/** One miniature operating room. Every change, including the drawer and its contents, stays in Ponder's level. */
final class ClinicScenes {
    private static final BlockPos CHAIR = new BlockPos(3, 1, 3);
    private static final BlockPos PILE = CHAIR.south();
    private static final Vec3 SEAT = Vec3.atCenterOf(CHAIR);
    private static final Vec3 TRAY = SeparationChairBlockEntity.outlet(CHAIR, Direction.NORTH);

    private ClinicScenes() {}

    private static void floor(SceneBuilder scene) {
        scene.configureBasePlate(0, 0, 7);
        OrientationPonder.frame(scene, .95f);
        scene.showBasePlate();
        scene.idle(8);
    }

    private static void runPile(SceneBuilder scene) {
        var state = GALVANIC_PILE.get().defaultBlockState().setValue(MachineLamp.LAMP, MachineLamp.WORK);
        scene.world().setBlock(PILE, state, false);
        scene.world().setBlock(PILE.above(), TallMachine.topState(state), false);
    }

    private static void loadJar(SceneBuilder scene, int kind) {
        scene.world().modifyBlockEntity(CHAIR, SeparationChairBlockEntity.class, chair -> {
            var registry = chair.getLevel().registryAccess();
            var tag = chair.getUpdateTag(registry);
            tag.putInt("Jar", kind);
            chair.handleUpdateTag(tag, registry);
        });
    }

    static void site(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("site", "Making room for a Separation Chair");
        floor(scene);
        var pile = util.select().fromTo(PILE, PILE.above());
        var tray = util.select().position(CHAIR.west());

        scene.world().showSection(pile, Direction.DOWN);
        scene.idle(16);
        scene.overlay().showText(overlayTicks(78)).text("Start with a Galvanic Pile. Leave two blocks of height for it.")
                .pointAt(Vec3.atCenterOf(PILE.above()));
        scene.idle(78);

        scene.addKeyframe();
        scene.overlay().showOutline(PonderPalette.OUTPUT, "base", util.select().position(PILE), 65);
        scene.overlay().showOutline(PonderPalette.INPUT, "floor", util.select().position(CHAIR.below()), 31);
        scene.overlay().showText(86).text("Face the Pile. Place the chair with its back against the base.")
                .independent(ItemScene.captionY(42));
        scene.overlay().showControls(SEAT, Pointing.RIGHT, 29).rightClick().withItem(new ItemStack(SEPARATION_CHAIR_ITEM.get()));
        scene.idle(30);
        scene.world().showSection(util.select().position(CHAIR), Direction.DOWN);
        scene.idle(18);
        scene.rotateCameraY(-28);
        scene.idle(43);

        scene.addKeyframe();
        scene.world().showSection(tray, Direction.DOWN);
        scene.idle(16);
        scene.overlay().showOutlineWithText(tray, overlayTicks(81)).colored(PonderPalette.RED)
                .text("This barrel blocks the tray on the sitter's left. Remove it.")
                .pointAt(TRAY.add(0, 0.45, 0));
        scene.idle(64);
        scene.world().hideSection(tray, Direction.UP);
        scene.idle(17);
        // Hidden sections still collide in the schematic. Clear the block before showing the usable space.
        scene.world().setBlock(CHAIR.west(), Blocks.AIR.defaultBlockState(), false);

        scene.addKeyframe();
        var room = util.select().position(CHAIR.above());
        // A single-cell selection returns a new compound on the first union.
        for (BlockPos cell : SeparationChairBlockEntity.workSpace(CHAIR, Direction.NORTH)) {
            room = room.add(util.select().position(cell));
        }
        scene.overlay().showOutline(PonderPalette.GREEN, "room", room, 94);
        scene.overlay().showText(94).text("Keep all eight outlined spaces clear for the tray, your feet and the hood.")
                .independent(ItemScene.captionY(42));
        scene.idle(29);
        scene.rotateCameraY(40);
        scene.idle(70);

        scene.addKeyframe();
        scene.rotateCameraY(-40);
        scene.idle(23);
        scene.overlay().showText(overlayTicks(93)).text("By default, feed the Pile 10 pieces of rotten flesh per operation.")
                .pointAt(Vec3.atCenterOf(PILE));
        scene.overlay().showControls(Vec3.atBottomCenterOf(PILE.above(2)), Pointing.DOWN, 36).rightClick()
                .withItem(new ItemStack(Items.ROTTEN_FLESH, 10));
        scene.idle(26);
        runPile(scene);
        for (int i = 0; i < 3; i++) {
            scene.overlay().showBigLine(PonderPalette.OUTPUT, Vec3.atCenterOf(PILE), SEAT, 12);
            scene.idle(17);
        }
        scene.idle(16);
        scene.addKeyframe();
        scene.addInstruction(s -> s.addElement(new Charge()));
        scene.overlay().showText(overlayTicks(106)).text("Sneak and use the chair to check its bar. With no other loads, 40 kFE takes 100 s.")
                .independent(ItemScene.captionY(42));
        scene.idle(72);
        scene.effects().indicateSuccess(CHAIR);
        scene.idle(34);
        scene.markAsFinished();
    }

    static void separation(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("separation", "Signing Form 27-B");
        floor(scene);
        scene.world().showSection(util.select().fromTo(PILE, PILE.above()), Direction.DOWN);
        scene.world().showSection(util.select().position(CHAIR), Direction.DOWN);
        scene.idle(18);

        scene.overlay().showControls(SEAT.add(.65, .35, 0), Pointing.RIGHT, 80).rightClick();
        scene.overlay().showText(overlayTicks(113)).text("To carry your jar later, bring a Head Satchel. Right-click the chair empty-handed to sit.").independent(ItemScene.captionY(42));
        scene.idle(113);

        scene.addKeyframe();
        scene.addInstruction(s -> s.addElement(new Console()));
        scene.overlay().showText(overlayTicks(81)).text("Put a Life Support Jar in the top left slot. Watch the tray.")
                .independent(ItemScene.captionY(42));
        scene.idle(23);
        loadJar(scene, SeparationChairBlockEntity.JAR_WIDE);
        scene.idle(58);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(93)).text("Relay Goggles go below the jar. The Collar Cam goes at the top right.")
                .independent(ItemScene.captionY(35));
        scene.idle(93);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(85)).text("Fill the last slot below the camera with four bottles of Cranial Saline.")
                .independent(ItemScene.captionY(42));
        scene.idle(85);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(106)).text("Hold to sign for 2 s. Sneak in the first 5 s to cancel for 25% of the energy cost.")
                .independent(ItemScene.captionY(35));
        scene.idle(72);
        scene.rotateCameraY(-18);
        scene.idle(34);

        scene.addKeyframe();
        loadJar(scene, SeparationChairBlockEntity.JAR_NONE);
        JarDemo.spawn(scene, TRAY);
        scene.effects().indicateSuccess(CHAIR.west());
        scene.overlay().showOutline(PonderPalette.GREEN, "outlet", util.select().position(CHAIR.west()), 36);
        scene.overlay().showText(overlayTicks(95)).text("You control the body. Your head goes to a free Cradle nearby or the tray.")
                .independent(ItemScene.captionY(42));
        scene.idle(95);
        scene.markAsFinished();
    }

    /** The same 42-pixel bar and 50 kFE buffer as the chair screen, in a time-lapse at default cost. */
    private static final class Charge extends PonderElementBase implements PonderOverlayElement {
        private int age;

        @Override
        public void tick(PonderScene scene) {
            if (++age >= 101) setVisible(false);
        }

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics g, float pt) {
            int stored = Math.min(40, (int) (40 * (age + pt) / 72));
            int x = screen.width / 5 - 21, y = screen.height / 2;
            var pose = g.pose();
            pose.pushPose();
            pose.translate(x, y, 430);
            g.fill(-5, -5, 47, 20, 0xf0101721);
            g.fill(0, 0, 42, 5, 0xff26323a);
            g.fill(0, 0, Math.round(42 * stored / 50f), 5, stored == 40 ? 0xff3fd8f0 : 0xffe0a030);
            g.drawCenteredString(Minecraft.getInstance().font, Component.translatable("gui.headinajar.chair.energy", stored),
                    21, 8, 0xffffffff);
            pose.popPose();
        }
    }

    /** Recreate the menu's four slots in order and hold the same button for the actual signing interval. */
    private static final class Console extends PonderElementBase implements PonderOverlayElement {
        private static final int[] ARRIVE = {23, 81 + 23, 81 + 66, 81 + 93 + 23};
        private static final int PRESS = 81 + 93 + 85 + 16;
        private final ItemStack[] parts = {new ItemStack(LIFE_SUPPORT_JAR.get()), new ItemStack(RELAY_GOGGLES.get()),
                new ItemStack(COLLAR_CAM.get()), new ItemStack(SALINE_BOTTLE.get(), SeparationChairBlockEntity.SALINE_NEEDED)};
        private int age;

        @Override
        public void tick(PonderScene scene) {
            if (++age >= PRESS + SignHold.HOLD_TICKS + 14) setVisible(false);
        }

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics g, float pt) {
            var font = Minecraft.getInstance().font;
            var pose = g.pose();
            pose.pushPose();
            pose.translate(screen.width / 5, screen.height / 2 - 20, 430);
            g.fill(-25, -5, 25, 45, 0xf0101721);
            for (int i = 0; i < parts.length; i++) {
                int[] slot = SeparationChairMenu.SLOT_XY[i];
                int x = slot[0] - SeparationChairMenu.SLOT_XY[0][0] - 19;
                int y = slot[1] - SeparationChairMenu.SLOT_XY[0][1] + 1;
                float t = age + pt - ARRIVE[i];
                int edge = t >= -21 && t < 12 ? 0xff8bdfec : t >= 12 ? 0xff92bd60 : 0xff596475;
                g.fill(x - 1, y - 1, x + 17, y + 17, edge);
                g.fill(x, y, x + 16, y + 16, 0xff26323a);
                if (t < -15) continue;
                int dx = (int) Math.round((i < 2 ? -30 : 30) * LessonMotion.smooth(-t / 15));
                g.renderItem(parts[i], x + dx, y);
                if (parts[i].getCount() > 1) g.renderItemDecorations(font, parts[i], x + dx, y);
            }
            if (age >= ARRIVE[3] + 12) {
                int held = Mth.clamp(age - PRESS, 0, SignHold.HOLD_TICKS);
                var label = Component.translatable(held > 0 ? "gui.headinajar.chair.signing" : "gui.headinajar.chair.sign");
                int half = Math.max(37, font.width(label) / 2 + 5);
                g.fill(-half, 47, half, 62, 0xffede3c8);
                g.fill(-half, 47, -half + 2 * half * held / SignHold.HOLD_TICKS, 62, 0xff8fd08f);
                g.drawString(font, label, -font.width(label) / 2, 51, 0xff3a2a10, false);
            }
            pose.popPose();
        }
    }
}
