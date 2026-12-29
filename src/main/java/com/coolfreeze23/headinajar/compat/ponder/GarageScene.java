package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.block.AssemblyGantryBlock;
import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.menu.AssemblyGantryMenu;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.PonderOverlayElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.createmod.ponder.foundation.ui.PonderUI;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import net.minecraft.world.phys.Vec3;

final class GarageScene {
    private static final MechaFrame HOPPER = MechaFrame.HOPPER;

    static void garage(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("garage", "Assembling your first Hopper");
        scene.configureBasePlate(0, 0, 7);
        OrientationPonder.frame(scene, 0.85f);
        scene.showBasePlate();
        scene.idle(12);

        BlockPos gantry = util.grid().at(3, 1, 3);
        BlockPos pile = gantry.east();
        Vec3 deck = Vec3.atBottomCenterOf(gantry).add(0, AssemblyGantryBlock.DECK, 0);
        Vec3 tray = deck.add(0, -0.25, -0.45);
        ItemStack frame = new ItemStack(ModRegistry.frameItem(HOPPER));
        ItemStack legs = new ItemStack(ModRegistry.mechaModule(MechaModule.HYDRAULIC_LEGS));
        ItemStack stack = new ItemStack(ModRegistry.mechaModule(MechaModule.GALVANIC_STACK));

        scene.addKeyframe();
        scene.world().showSection(util.select().position(gantry), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(75).pointAt(deck.add(0, 1.7, 0))
                .text("Leave three blocks clear above the Assembly Gantry for the Hopper.");
        for (int height = 1; height <= 3; height++) {
            AABB space = new AABB(gantry.above()).expandTowards(0, height - 1, 0);
            int duration = height == 3 ? 49 : 12;
            scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, gantry, space, duration);
            scene.idle(duration);
        }
        scene.idle(4);

        scene.addKeyframe();
        scene.world().showSection(util.select().fromTo(pile, pile.above()), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(overlayTicks(90)).pointAt(util.vector().centerOf(pile))
                .text("Place a Galvanic Pile beside the Gantry. Feed it 3 rotten flesh for 12,000 FE in 30 s.");
        scene.overlay().showControls(util.vector().topOf(pile.above()), Pointing.DOWN, 50)
                .rightClick().withItem(new ItemStack(Items.ROTTEN_FLESH, 3));
        scene.idle(20);
        scene.world().modifyBlock(pile, s -> s.setValue(MachineLamp.LAMP, MachineLamp.WORK), false);
        scene.world().modifyBlockEntity(pile, GalvanicPileBlockEntity.class, press -> {
            CompoundTag pan = new CompoundTag();
            pan.putString("meat", "minecraft:rotten_flesh");
            pan.putByte("lumps", (byte) 2);
            pan.putByte("step", (byte) 8);
            press.readSync(pan);
        });
        scene.effects().emitParticles(util.vector().blockSurface(pile, Direction.WEST),
                scene.effects().simpleParticleEmitter(ParticleTypes.ELECTRIC_SPARK, new Vec3(-0.1, 0.02, -0.06)), 1, 15);
        scene.idle(48);
        scene.world().modifyBlock(pile, s -> s.setValue(MachineLamp.LAMP, MachineLamp.OFF), false);
        scene.world().modifyBlockEntity(pile, GalvanicPileBlockEntity.class, press -> press.readSync(new CompoundTag()));
        scene.world().modifyBlock(gantry, s -> s.setValue(MachineLamp.LAMP, MachineLamp.READY), false);
        scene.effects().indicateSuccess(gantry);
        scene.idle(22);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(84)).pointAt(deck)
                .text("Open the Gantry and put the Hopper Frame in the top-left slot.");
        scene.overlay().showControls(util.vector().blockSurface(gantry, Direction.NORTH), Pointing.UP, 24).rightClick();
        scene.idle(26);
        scene.addInstruction(s -> s.addElement(new SlotRow(deck, frame, legs, stack)));
        scene.idle(16);
        showTray(scene, gantry);
        scene.idle(42);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(72)).pointAt(tray)
                .text("Fit Hydraulic Legs in the green Legs slot so the Hopper can walk.");
        scene.addInstruction(s -> s.forEach(SlotRow.class, row -> row.highlight(1)));
        scene.idle(22);
        showTray(scene, gantry, MechaModule.HYDRAULIC_LEGS);
        scene.idle(50);

        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(82)).pointAt(tray)
                .text("Fit a Galvanic Stack in the gold Core slot for 10 FE/t, even parked.");
        scene.addInstruction(s -> s.forEach(SlotRow.class, row -> row.highlight(3)));
        scene.idle(22);
        showTray(scene, gantry, MechaModule.HYDRAULIC_LEGS, MechaModule.GALVANIC_STACK);
        scene.idle(60);

        scene.addKeyframe();
        scene.addInstruction(s -> s.forEach(SlotRow.class, row -> row.setVisible(false)));
        scene.world().hideSection(util.select().fromTo(pile, pile.above()), Direction.EAST);
        scene.overlay().showText(overlayTicks(98)).pointAt(deck.add(0, 1.2, 0)).colored(PonderPalette.GREEN)
                .text("Press Assemble. It costs 10,000 FE and leaves 2,000 FE in the Hopper.");
        scene.world().modifyBlock(gantry, s -> s.setValue(MachineLamp.LAMP, MachineLamp.WORK), false);
        scene.world().modifyBlockEntity(gantry, AssemblyGantryBlockEntity.class, machine -> {
            CompoundTag state = new CompoundTag();
            state.putBoolean("loaded", true);
            machine.readSync(state);
        });
        scene.effects().emitParticles(deck,
                scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.15, 0)), 3, 10);
        scene.idle(12);

        // The Hopper and turntable run the same build plan at three times normal speed.
        var hopper = MechMotion.assemble(scene, deck);
        scene.idle(68);
        scene.world().modifyBlock(gantry, s -> s.setValue(MachineLamp.LAMP, MachineLamp.READY), false);
        scene.effects().indicateSuccess(gantry.above(2));
        scene.idle(18);
        scene.addKeyframe();
        Vec3 cockpit = deck.add(0, 2.1, 0);
        scene.overlay().showText(overlayTicks(126)).pointAt(cockpit)
                .text("As a jar or carrying your head, use the Hopper. Your head takes the pilot seat.");
        scene.overlay().showControls(deck.add(-.65, 1.5, -1.38), Pointing.RIGHT, 22).rightClick();
        scene.idle(26);
        scene.world().modifyEntity(hopper, entity -> ((MechMotion) entity).board());
        scene.idle(100);
        scene.addKeyframe();
        scene.overlay().showText(overlayTicks(110)).pointAt(cockpit).colored(PonderPalette.GREEN)
                .text("To climb out, hold Sneak and Jar menu together until the bar fills.");
        scene.idle(110);
        scene.markAsFinished();
    }

    /** The first four slots in the actual menu, with the empty Back slot between Legs and Core. */
    private static final class SlotRow extends PonderElementBase implements PonderOverlayElement {
        private static final int[] TINT = {0xff888888, 0xff658865, 0xff66759c, 0xffa79355};
        private final Vec3 deck;
        private final ItemStack[] parts;
        private int active, age;

        SlotRow(Vec3 deck, ItemStack frame, ItemStack legs, ItemStack stack) {
            this.deck = deck;
            parts = new ItemStack[]{frame, legs, ItemStack.EMPTY, stack};
        }

        void highlight(int slot) {
            active = slot;
            age = 0;
        }

        @Override
        public void tick(PonderScene scene) {
            age++;
        }

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks) {
            var anchor = scene.getTransform().sceneToScreen(deck.add(0, 0.65, 0), partialTicks);
            var pose = graphics.pose();
            pose.pushPose();
            // The speech box starts 28 px above its anchor. At large GUI scales
            // leave the title and chapter line clear even while the item slides in.
            int top = screen.width < 400 ? 69 : 49;
            int y = Math.max(top + 28, (int) Math.round(anchor.y));
            int rise = Math.min(20, y - 28 - top);
            pose.translate(Math.round(anchor.x), y, 400);
            PonderUI.renderSpeechBox(graphics, 0, 0, 76, 18, false, Pointing.DOWN, true);
            pose.translate(0, 0, 110);
            int[][] slots = AssemblyGantryMenu.SLOTS;
            for (int i = 0; i < parts.length; i++) {
                int index = i == 0 ? AssemblyGantryBlockEntity.SLOT_FRAME : AssemblyGantryBlockEntity.FIRST_MODULE + i - 1;
                int x = slots[index][0] - slots[0][0];
                graphics.fill(x, 0, x + 18, 18, i == active ? 0xffffff60 : 0xffbababa);
                graphics.fill(x + 1, 1, x + 17, 17, TINT[i]);
                if (i > active || parts[i].isEmpty()) continue;
                float slide = i < active ? 0 : Math.max(0, 1 - (age + partialTicks) / (i == 0 ? 16 : 22));
                graphics.renderItem(parts[i], x + 1, 1 - Math.round(rise * slide * slide));
            }
            pose.popPose();
        }
    }

    // Change only the renderer's frame and module icons. No menu, inventory or server job runs in Ponder.
    private static void showTray(SceneBuilder scene, BlockPos gantry, MechaModule... modules) {
        scene.world().modifyBlockEntity(gantry, AssemblyGantryBlockEntity.class, machine -> {
            CompoundTag tray = new CompoundTag();
            tray.putString("f", BuiltInRegistries.ITEM.getKey(ModRegistry.frameItem(HOPPER)).toString());
            for (MechaModule module : modules) {
                String key = "m" + HOPPER.firstIndex(module.slot);
                tray.putString(key, BuiltInRegistries.ITEM.getKey(ModRegistry.mechaModule(module)).toString());
            }
            machine.readSync(tray);
        });
    }
}
