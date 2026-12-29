package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.block.LifeSupportCradleBlock;
import com.coolfreeze23.headinajar.client.CollarLayer;
import com.coolfreeze23.headinajar.client.JarModel;
import com.coolfreeze23.headinajar.client.JarRenderer;
import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.machine.MachineTopBlock;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.math.Axis;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.TrackedElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import net.minecraft.world.phys.Vec3;

final class RecoveryScene {
    private RecoveryScene() {}

    static void recovery(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("recovery", "Carrying and docking your head");
        scene.configureBasePlate(0, 0, 7);
        OrientationPonder.frame(scene, .9f);
        scene.rotateCameraY(18);
        scene.showBasePlate();
        BlockPos bench = util.grid().at(5, 1, 2);
        BlockPos cradle = util.grid().at(3, 1, 3);
        BlockPos pile = cradle.west();
        Vec3 start = util.vector().topOf(bench);
        // Use the docked jar's exact offset in MachineRenderers.Cradle.
        Vec3 seat = Vec3.atBottomCenterOf(cradle).add(0, 6 / 16.0, -1 / 16.0);

        // Prepare the station first so the player has both hands free for the transfer.
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(cradle, cradle.above()), Direction.DOWN);
        scene.idle(16);
        scene.world().showSection(util.select().fromTo(pile, pile.above()), Direction.DOWN);
        scene.overlay().showText(overlayTicks(92))
                .text("Fuel the Galvanic Pile beside the Life Support Cradle with rotten flesh.")
                .independent(ItemScene.captionY(38));
        scene.idle(18);
        scene.overlay().showControls(util.vector().topOf(pile.above()), Pointing.DOWN, 32)
                .rightClick().withItem(new ItemStack(Items.ROTTEN_FLESH));
        scene.idle(24);
        scene.world().modifyBlock(pile, s -> s.setValue(MachineLamp.LAMP, MachineLamp.WORK), false);
        supply(scene, cradle, 0, MachineLamp.READY);
        scene.overlay().showOutline(PonderPalette.INPUT, "contact", util.select().fromTo(cradle, pile), 34);
        scene.idle(50);

        scene.addKeyframe();
        scene.overlay().showText(78)
                .text("Use two bottles of Cranial Saline on the Cradle to add 500 mB.")
                .independent(ItemScene.captionY(38));
        for (int i = 1; i <= 2; i++) {
            scene.overlay().showControls(util.vector().topOf(cradle.above()), Pointing.DOWN, 27)
                    .rightClick().withItem(new ItemStack(ModRegistry.SALINE_BOTTLE.get()));
            scene.idle(18);
            supply(scene, cradle, MachineLamp.step(250 * i, 4000), MachineLamp.READY);
            scene.effects().indicateSuccess(cradle.above());
            scene.idle(23);
        }

        scene.addKeyframe();
        scene.world().showSection(util.select().position(bench), Direction.DOWN);
        scene.idle(16);
        var head = JarDemo.spawn(scene, start);
        JarDemo.vitals(scene, head, 50, 24, false);
        scene.overlay().showText(overlayTicks(101))
                .text("Keep a Head Satchel in your inventory. Right-click your jar with an empty hand.")
                .independent(ItemScene.captionY(38));
        scene.overlay().showControls(start.add(0, 1, 0), Pointing.DOWN, overlayTicks(32))
                .withItem(new ItemStack(ModRegistry.HEAD_SATCHEL.get()));
        scene.idle(32);
        scene.overlay().showControls(start.add(0, 1, 0), Pointing.DOWN, 29).rightClick();
        scene.idle(25);
        scene.addInstruction(s -> s.resolveOptional(head).ifPresent(ref ->
                ref.ifPresent(e -> s.addElement(new Carrier((HeadJarEntity) e, start, seat)))));
        scene.idle(Carrier.PICKUP);

        scene.addKeyframe();
        scene.world().hideSection(util.select().position(bench), Direction.UP);
        scene.overlay().showText(overlayTicks(80))
                .text("Dry jars lose integrity. Carrying yours saves saline and keeps the link at 100%.")
                .independent(ItemScene.captionY(38));
        scene.idle(Carrier.TURN);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(81))
                .text("Right-click the empty Cradle with a free hand to dock your head.")
                .independent(ItemScene.captionY(38));
        scene.overlay().showControls(util.vector().topOf(cradle.above()), Pointing.DOWN, Carrier.CLICK).rightClick();
        scene.idle(Carrier.CLICK + Carrier.DOCK);
        scene.idle(17);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(96))
                .text("The Cradle refills your jar. The light on the lid turns green at 25% charge.")
                .colored(PonderPalette.GREEN).independent(ItemScene.captionY(38));
        supply(scene, cradle, 0, MachineLamp.WORK);
        for (int percent = 55; percent <= 100; percent += 5) {
            JarDemo.vitals(scene, head, percent, 24, true);
            scene.idle(2);
        }
        JarDemo.vitals(scene, head, 100, 26, false);
        scene.effects().indicateSuccess(cradle.above());
        scene.idle(22);
        supply(scene, cradle, 0, MachineLamp.READY);
        scene.idle(54);
        scene.markAsFinished();
    }

    /**
     * A linked player turns in place between the worktop and the seat. The model belongs to this scene,
     * so posing the arms cannot affect first-person hands or leave the live player in the carrying pose.
     */
    private static final class Carrier extends TrackedElementBase<HeadJarEntity> {
        static final int PICKUP = 44, TURN = 80, CLICK = 32, DOCK = 32;
        private static final int RELEASE = PICKUP + TURN + CLICK;
        private static final Vec3 FEET = new Vec3(5.25, 1, 4.25);
        private final PlayerModel<AbstractClientPlayer> body;
        private final ModelPart collar;
        private final ResourceLocation skin;
        private final Vec3 start, seat;
        private int age;

        Carrier(HeadJarEntity jar, Vec3 start, Vec3 seat) {
            super(jar);
            this.start = start;
            this.seat = seat;
            var mc = Minecraft.getInstance();
            var models = mc.getEntityModels();
            boolean slim = mc.player != null && mc.player.getSkin().model() == PlayerSkin.Model.SLIM;
            body = new PlayerModel<>(models.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
            body.head.visible = body.hat.visible = false;
            body.young = false;
            collar = models.bakeLayer(JarModel.COLLAR).getChild("collar");
            skin = JarRenderer.skin(jar.ownerId());
        }

        private static float yaw(float time) {
            return 189 - 75 * (float) LessonMotion.smooth((time - PICKUP - 10) / 53);
        }

        @Override
        public void tick(PonderScene scene) {
            if (++age > RELEASE + DOCK) return;
            float yaw = yaw(age);
            // Wide-jar grip from HeadCarry, including the offset from the hands to the base.
            Vec3 hands = FEET.add(new Vec3(0, .54, -.63).yRot((float) Math.toRadians(180 - yaw)));
            double take = LessonMotion.smooth((age - 9) / 27.0);
            double put = LessonMotion.smooth((age - RELEASE) / (double) DOCK);
            // Slide clear of the barrel before lowering into the grip. Approach the seat from its open front.
            Vec3 pos = start.lerp(hands, take).add(0, 1.6 * take * (1 - take), 1.8 * take * (1 - take))
                    .lerp(seat, put).add(new Vec3(1.2, 1.45, -3.75).scale(put * (1 - put)));
            ifPresent(jar -> {
                jar.setPos(pos);
                jar.setYRot((float) ((145 + (yaw - 145) * take) * (1 - put) + 180 * put));
            });
        }

        @Override
        public void renderLast(PonderLevel world, MultiBufferSource buffers, GuiGraphics g, float pt) {
            float t = age + pt - 1;
            float grip = (float) (LessonMotion.smooth((t - 5) / 20) * (1 - LessonMotion.smooth((t - RELEASE - 9) / 20)));
            body.rightArm.xRot = body.leftArm.xRot = -.75f * grip;
            body.rightArm.zRot = .82f * grip;
            body.leftArm.zRot = -.82f * grip;
            body.leftSleeve.copyFrom(body.leftArm);
            body.rightSleeve.copyFrom(body.rightArm);
            var pose = g.pose();
            pose.pushPose();
            pose.translate(FEET.x, FEET.y, FEET.z);
            pose.mulPose(Axis.YP.rotationDegrees(180 - yaw(t)));
            pose.scale(-.9375f, -.9375f, .9375f);
            pose.translate(0, -1.501, 0);
            body.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(skin)),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            collar.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(CollarLayer.TEXTURE)),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    private static void supply(SceneBuilder scene, BlockPos cradle, int level, MachineLamp lamp) {
        scene.world().modifyBlock(cradle, s -> s.setValue(LifeSupportCradleBlock.SALINE, level)
                .setValue(MachineLamp.LAMP, lamp), false);
        scene.world().modifyBlock(cradle.above(), s -> s.setValue(MachineTopBlock.SALINE, level)
                .setValue(MachineLamp.LAMP, lamp), false);
    }
}
