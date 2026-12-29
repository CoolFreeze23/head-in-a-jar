package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.ChargeHud;
import com.coolfreeze23.headinajar.client.JarModel;
import com.coolfreeze23.headinajar.client.JarRenderer;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.menu.JarMenu;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.math.Axis;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.PonderOverlayElement;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.createmod.ponder.foundation.element.TrackedElementBase;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import net.minecraft.world.phys.Vec3;

final class ModulesScene {
    private static final Vec3 START = new Vec3(5.5, 1, 3.5);
    private static final int STEP = 82;

    private ModulesScene() {
    }

    static void modules(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("modules", "Driving a jar and opening chests");
        scene.configureBasePlate(0, 0, 7);
        OrientationPonder.frame(scene, .86f);
        scene.showBasePlate();
        scene.idle(10);
        BlockPos chest = new BlockPos(0, 1, 3);
        var target = util.select().position(chest);
        scene.world().showSection(target, Direction.DOWN);
        var jar = JarDemo.spawn(scene, START);
        JarDemo.vitals(scene, jar, 100, 0, false);
        scene.idle(16);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(94)).independent(ItemScene.captionY(45))
                .text("After separation, press Swap (Home) to control the jar and J for its menu.");
        scene.idle(48);
        scene.addInstruction(s -> s.addElement(new Slots()));
        scene.idle(46);
        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(STEP)).independent(ItemScene.captionY(45))
                .text("Shift-click a Manipulator Arm to fit it. This lets you use blocks.");
        scene.idle(STEP);
        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(STEP)).independent(ItemScene.captionY(45))
                .text("Fit Wheels in a second slot to drive the jar.");
        scene.idle(STEP);
        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(STEP)).independent(ItemScene.captionY(45))
                .text("Low charge? Put a redstone block in the feed slot on the right.");
        scene.idle(40);
        JarDemo.vitals(scene, jar, 100, Math.round(100 * charge()), false);
        scene.idle(STEP - 40);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(84)).independent(ItemScene.captionY(38))
                .text("Close the menu. Lower the Wheels (V by default) and use the movement keys.");
        scene.idle(14);
        scene.addInstruction(s -> s.resolveOptional(jar).ifPresent(link ->
                link.ifPresent(e -> s.addElement(new Drive(e)))));
        scene.idle(70);
        scene.addKeyframe();
        scene.overlay().showControls(chest.getCenter().add(0, 1, 0), Pointing.DOWN, 26).rightClick();
        scene.overlay().showOutline(PonderPalette.GREEN, chest, target, 28);
        scene.overlay().showText(overlayTicks(81)).independent(ItemScene.captionY(38)).colored(PonderPalette.GREEN)
                .text("Right-click the chest. The Manipulator Arm opens it.");
        scene.idle(28);
        scene.world().modifyBlockEntity(chest, ChestBlockEntity.class, box -> box.triggerEvent(1, 1));
        scene.idle(11);
        scene.effects().indicateSuccess(chest.above());
        scene.idle(42);
        scene.markAsFinished();
    }

    private static float charge() {
        return Math.min(1, JarMenu.chargeValue(new ItemStack(Items.REDSTONE_BLOCK)) / (float) JarState.maxCharge());
    }

    /** A close-up of the three active slots and the feed slot. No client menu or inventory is opened. */
    private static final class Slots extends PonderElementBase implements PonderOverlayElement {
        private final ItemStack arm = new ItemStack(ModRegistry.module(ModuleType.MANIPULATOR_ARM));
        private final ItemStack wheels = new ItemStack(ModRegistry.module(ModuleType.WHEELS));
        private final ItemStack power = new ItemStack(Items.REDSTONE_BLOCK);
        private final float chargeFraction = charge();
        private int age = STEP - 46;

        @Override
        public void tick(PonderScene scene) {
            if (++age >= STEP * 4) setVisible(false);
        }

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float pt) {
            // Keep the callout left of the jar and away from the caption and header, even at large GUI scales.
            var anchor = scene.getTransform().sceneToScreen(START.add(0, .5, 0), pt);
            var pose = graphics.pose();
            pose.pushPose();
            int x = Math.round(anchor.x) - 17;
            int feedY = JarMenu.FEED_Y - JarMenu.MODULE_Y;
            int feedX = x >= 168 ? JarMenu.FEED_X - JarMenu.MODULE_X : 60;
            pose.translate(x, Math.round(anchor.y), 400);
            PonderUI.renderSpeechBox(graphics, 0, 0, feedX + 18, feedY + 18, false, Pointing.RIGHT, true);
            pose.translate(0, 0, 110);
            float time = age + pt;
            for (int i = 3; i < feedX / 18; i++)
                graphics.fill(18 * i + 1, 1, 18 * i + 17, 17, 0xff30343c);
            slot(graphics, 0, 0, arm, time - STEP);
            slot(graphics, 18, 0, wheels, time - 2 * STEP);
            slot(graphics, 36, 0, ItemStack.EMPTY, -1);
            float feeding = time - 3 * STEP;
            slot(graphics, feedX, feedY, feeding < 32 ? power : ItemStack.EMPTY, feeding);
            ChargeHud.drawBar(graphics, 1, feedY + 6, feedX - 6, chargeFraction * Mth.clamp((feeding - 32) / 8, 0, 1));
            pose.popPose();
        }

        private static void slot(GuiGraphics graphics, int x, int y, ItemStack stack, float time) {
            graphics.fill(x, y, x + 18, y + 18, time >= 0 && time < 28 ? 0xff7fcde0 : 0xffbababa);
            graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xff66696c);
            if (time >= 0 && !stack.isEmpty())
                graphics.renderItem(stack, x + 1, y + 1 + (int) Math.round((y == 0 ? 14 : -20) * LessonMotion.smooth(1 - time / 15)));
        }
    }

    /** Placed heads lack the player's running gear. Draw its actual wheel model at the same interpolated base. */
    static final class Drive extends TrackedElementBase<Entity> {
        private static final ResourceLocation TEXTURE = HeadInAJar.id("textures/entity/jar_wheels.png");
        private final ModelPart wheels = Minecraft.getInstance().getEntityModels().bakeLayer(JarModel.WHEELS);
        private int age;
        private final Vec3 start;
        private final double distance;

        Drive(Entity jar) {
            this(jar, START, 3.65);
        }

        Drive(Entity jar, Vec3 start, double distance) {
            super(jar);
            this.start = start;
            this.distance = distance;
        }

        @Override
        public void tick(PonderScene scene) {
            if (++age > 54) return;
            double lift = LessonMotion.smooth(age / 10.0);
            double travel = distance * LessonMotion.smooth((age - 10) / 44.0);
            ifPresent(e -> {
                e.setYRot((float) (145 - 55 * lift));
                e.setPos(start.x - travel, start.y + lift * clearance(travel), start.z);
            });
        }

        // Each square tyre is 4 px across, on a pivot 1 px below the jar base. Roll one face per 4 px.
        private static float spin(double travel) {
            return (float) (travel * 2 * Math.PI / JarRenderer.WIDE.wide());
        }

        private static double clearance(double travel) {
            float angle = spin(travel);
            return (1 + 2 * (Math.abs(Math.cos(angle)) + Math.abs(Math.sin(angle)))) / 16;
        }

        @Override
        public void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float pt) {
            ifPresent(e -> {
                double x = Mth.lerp(pt, e.xOld, e.getX());
                double y = Mth.lerp(pt, e.yOld, e.getY());
                double travel = start.x - x;
                float deployed = (float) ((y - start.y) / clearance(travel));
                if (deployed <= .01f) return;
                var pose = graphics.pose();
                pose.pushPose();
                pose.translate(x, y, start.z);
                pose.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
                pose.scale(-JarRenderer.WIDE.wide(), -deployed, JarRenderer.WIDE.wide());
                pose.translate(0, -1.5, 0);
                for (int i = 0; i < 4; i++) wheels.getChild("wheel_" + i).xRot = spin(travel);
                wheels.render(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY);
                pose.popPose();
            });
        }
    }
}
