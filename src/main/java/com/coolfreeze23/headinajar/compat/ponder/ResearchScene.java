package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.block.GeneSplicerBlock;
import com.coolfreeze23.headinajar.block.InjectionRigBlock;
import com.coolfreeze23.headinajar.block.LabMachines;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.genetics.Genetics;
import com.coolfreeze23.headinajar.item.GeneticsItems;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import java.util.Map;

final class ResearchScene {
    private static final int QUALITY = 50;

    static void research(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("research", "Learn to graze with cow DNA");
        scene.configureBasePlate(0, 0, 7);
        OrientationPonder.frame(scene, .8f);
        scene.showBasePlate();
        var world = scene.world();
        var overlay = scene.overlay();
        BlockPos centrifuge = new BlockPos(6, 1, 4);
        BlockPos sequencer = new BlockPos(4, 1, 4);
        BlockPos splicer = new BlockPos(2, 1, 4);
        BlockPos rig = new BlockPos(0, 1, 4);
        BlockPos grass = new BlockPos(2, 1, 1);
        Vec3 rotor = util.vector().topOf(centrifuge.above());
        Vec3 reader = util.vector().topOf(sequencer.above());
        Vec3 bench = util.vector().topOf(3, 1, 4);
        Vec3 spool = util.vector().topOf(splicer.above());
        Vec3 needle = util.vector().topOf(rig.above());
        var meadow = util.select().fromTo(2, 1, 1, 5, 2, 2);

        scene.idle(8);
        world.showSection(meadow, Direction.DOWN);
        scene.idle(16);
        var cow = world.createEntity(level -> {
            Cow animal = new Cow(EntityType.COW, level);
            animal.moveTo(5, 2, 1.85, 106, 0);
            animal.yBodyRotO = animal.yBodyRot = animal.yHeadRotO = animal.yHeadRot = 106;
            animal.setNoAi(true);
            animal.setSilent(true);
            return animal;
        });
        Vec3 flank = new Vec3(5, 2.85, 1.55);
        Vec3 drawn = flank.add(-1, .75, 0);
        ItemStack blood = GeneticsItems.sample(ModRegistry.BLOOD_SAMPLE.get(), EntityType.COW, QUALITY);
        ItemStack dna = GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(), EntityType.COW, QUALITY);
        overlay.showText(overlayTicks(82)).text("Use a Syringe on a healthy cow to draw a Blood Sample.").independent(ItemScene.captionY(42));
        overlay.showControls(flank.add(0, .85, 0), Pointing.DOWN, 35).rightClick()
                .withItem(new ItemStack(ModRegistry.SYRINGE.get()));
        scene.idle(36);
        world.modifyEntity(cow, entity -> ((Cow) entity).hurtTime = 8);
        transfer(scene, blood, flank, drawn, 16, 46);
        scene.idle(30);
        // Cut back to the bench. The donor and the raised pasture would mask the centrifuge's vial rack.
        world.modifyEntity(cow, Entity::discard);
        world.hideSection(meadow, Direction.DOWN);
        scene.idle(16);

        scene.addKeyframe();
        world.showSection(util.select().fromTo(5, 1, 4, 6, 2, 4), Direction.DOWN);
        overlay.showText(overlayTicks(108)).text("Power all four machines. The Centrifuge yields a DNA Fraction and a Plasma Vial per sample.")
                .independent(ItemScene.captionY(42));
        scene.idle(16);
        overlay.showOutline(PonderPalette.INPUT, centrifuge, util.select().fromTo(centrifuge, centrifuge.above()), 34);
        transfer(scene, blood, drawn, rotor, 18, 0);
        scene.idle(18);
        lamp(scene, centrifuge, MachineLamp.WORK);
        world.modifyBlockEntity(centrifuge, LabMachines.Centrifuge.class, machine -> {
            var tag = new CompoundTag();
            tag.putByte("n", (byte) 1);
            machine.readSync(tag);
        });
        scene.addInstruction(s -> s.addElement(new Transfer(blood, rotor, rotor, 36, 0, true)));
        scene.idle(36);
        lamp(scene, centrifuge, MachineLamp.READY);
        world.modifyBlockEntity(centrifuge, LabMachines.Centrifuge.class, machine -> {
            var tag = new CompoundTag();
            tag.putByte("dna", (byte) 1);
            tag.putByte("vials", (byte) 1);
            machine.readSync(tag);
        });
        transfer(scene, new ItemStack(ModRegistry.PLASMA_VIAL.get()), rotor, rotor.add(1, 0, -.6), 12, 22);
        transfer(scene, dna, rotor, rotor, 0, 54);
        scene.idle(38);

        scene.addKeyframe();
        world.showSection(util.select().fromTo(sequencer, sequencer.above()), Direction.DOWN);
        overlay.showText(overlayTicks(132)).text("Load cow DNA in the Sequencer. Press Auto once. Add more until Ruminant Gut reaches 30%.")
                .independent(ItemScene.captionY(42));
        scene.idle(16);
        overlay.showOutline(PonderPalette.INPUT, sequencer, util.select().fromTo(sequencer, sequencer.above()), 34);
        world.modifyBlockEntity(centrifuge, LabMachines.Centrifuge.class, machine -> machine.readSync(new CompoundTag()));
        // A quality-50 cow fraction adds 7.5 points on Auto. Show each read, including the one that unlocks Draft.
        float gain = Genetics.readGain(QUALITY, LabMachines.Sequencer.AUTO_ACCURACY, 1);
        for (int i = 1; i <= 4; i++) {
            transfer(scene, dna, rotor, reader, 16, 0);
            scene.idle(16);
            if (i == 1) {
                lamp(scene, sequencer, MachineLamp.WORK);
                world.modifyBlockEntity(sequencer, LabMachines.Sequencer.class, machine -> {
                    var tag = new CompoundTag();
                    tag.putBoolean("loaded", true);
                    tag.putBoolean("auto", true);
                    machine.readSync(tag);
                });
            }
            int percent = Math.round(i * gain);
            scene.addInstruction(s -> s.addElement(new Readout(reader, percent)));
            scene.idle(8);
        }
        world.modifyBlockEntity(sequencer, LabMachines.Sequencer.class, machine -> {
            var tag = new CompoundTag();
            tag.putBoolean("auto", true);
            machine.readSync(tag);
        });
        lamp(scene, sequencer, MachineLamp.WAIT);
        scene.effects().indicateSuccess(sequencer);
        scene.idle(20);

        scene.addKeyframe();
        world.showSection(util.select().fromTo(1, 1, 4, 3, 2, 4), Direction.DOWN);
        overlay.showText(overlayTicks(112)).text("In the Gene Splicer, pick Ruminant Gut in Livestock. Add Bio-Gel and a glass bottle. Press Splice.")
                .independent(ItemScene.captionY(42));
        scene.idle(16);
        overlay.showOutline(PonderPalette.INPUT, splicer, util.select().fromTo(splicer, splicer.above()), 44);
        world.modifyBlockEntity(splicer, LabMachines.Splicer.class, machine -> {
            var tag = new CompoundTag();
            tag.putByteArray("spools", new byte[]{(byte) (Gene.RUMINANT_GUT.ordinal() + 1), 0, 0});
            machine.readSync(tag);
        });
        for (ItemStack ingredient : List.of(new ItemStack(ModRegistry.BIO_GEL.get()), new ItemStack(Items.GLASS_BOTTLE))) {
            transfer(scene, ingredient, bench, spool, 20, 2);
            scene.idle(22);
        }
        lamp(scene, splicer, MachineLamp.WORK);
        for (int i = 1; i <= 3; i++) {
            scene.idle(8);
            int stitch = i;
            world.modifyBlock(splicer, state -> state.setValue(GeneSplicerBlock.STITCH, stitch), false);
        }
        ItemStack cassette = new ItemStack(ModRegistry.SERUM_CASSETTE.get());
        Genetics.splice(List.of(Gene.RUMINANT_GUT), Map.of(Gene.RUMINANT_GUT, 30f), 0).writeTo(cassette);
        lamp(scene, splicer, MachineLamp.READY);
        transfer(scene, cassette, spool, spool, 0, 44);
        scene.effects().indicateSuccess(splicer);
        scene.idle(28);

        scene.addKeyframe();
        world.showSection(util.select().fromTo(rig, rig.above()), Direction.DOWN);
        overlay.showText(100).text("In your body, load the Serum Cassette in the Injection Rig. Press Inject. Stay still for 1½ s.")
                .independent(ItemScene.captionY(35));
        scene.idle(16);
        overlay.showOutline(PonderPalette.INPUT, rig, util.select().fromTo(rig, rig.above()), 28);
        transfer(scene, cassette, spool, needle, 20, 0);
        world.modifyBlock(splicer, state -> state.setValue(GeneSplicerBlock.STITCH, 0), false);
        scene.idle(20);
        var patient = LessonActors.spawn(scene, new Vec3(1.35, 1, 2.65), "@player", "injection_rig",
                List.of(), List.of(), List.of());
        world.modifyEntity(patient, e -> {
            var person = (LivingEntity) e;
            person.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            person.setYRot(27);
            person.yRotO = 27;
            person.yBodyRotO = person.yBodyRot = person.yHeadRotO = person.yHeadRot = 27;
        });
        injection(scene, rig, true);
        // The patient's position is fixed until the rig's normal delivery tick.
        Vec3 arm = rig.above().getCenter().add(.35, 0, 0);
        Vec3 shoulder = new Vec3(1.35, 2.35, 2.65);
        scene.idle(LabMachines.InjectionRig.JAB - 12);
        for (int i = 1; i <= 4; i++) {
            overlay.showLine(PonderPalette.OUTPUT, arm, arm.lerp(shoulder, i / 4.0), i < 4 ? 3 : 9);
            scene.idle(3);
        }
        injection(scene, rig, false);
        scene.effects().indicateSuccess(new BlockPos(1, 2, 2));
        transfer(scene, new ItemStack(Items.GLASS_BOTTLE), needle, needle.add(1, 0, 0), 16, 18);
        scene.idle(38);

        scene.addKeyframe();
        world.modifyEntity(patient, Entity::discard);
        world.hideSection(util.select().fromTo(0, 1, 4, 6, 2, 4), Direction.UP);
        scene.idle(16);
        world.showSection(meadow, Direction.DOWN);
        scene.idle(16);
        overlay.showText(overlayTicks(102)).text("Hungry? Sneak and use a grass block with an empty hand. Each bite restores one food point.")
                .independent(ItemScene.captionY(35)).colored(PonderPalette.GREEN);
        overlay.showOutline(PonderPalette.GREEN, grass, util.select().position(grass), 48);
        overlay.showControls(util.vector().topOf(grass), Pointing.DOWN, 42).rightClick().whileSneaking();
        scene.idle(48);
        world.setBlock(grass, Blocks.DIRT.defaultBlockState(), true);
        scene.effects().indicateSuccess(grass);
        scene.idle(54);
        scene.markAsFinished();
    }

    private static void injection(SceneBuilder scene, BlockPos pos, boolean active) {
        var state = ModRegistry.INJECTION_RIG.get().defaultBlockState()
                .setValue(InjectionRigBlock.SERUM, active ? 1 + Gene.RUMINANT_GUT.category.ordinal() : 0)
                .setValue(InjectionRigBlock.COUNTER, active ? 1 : 0)
                .setValue(MachineLamp.LAMP, active ? MachineLamp.WORK : MachineLamp.WAIT);
        scene.world().setBlock(pos, state, false);
        scene.world().setBlock(pos.above(), TallMachine.topState(state), false);
        scene.world().modifyBlockEntity(pos, LabMachines.InjectionRig.class, machine -> {
            var tag = new CompoundTag();
            tag.putBoolean("loaded", active);
            machine.readSync(tag);
        });
    }

    private static void lamp(SceneBuilder scene, BlockPos machine, MachineLamp state) {
        scene.world().modifyBlock(machine, block -> block.setValue(MachineLamp.LAMP, state), false);
    }

    private static void transfer(SceneBuilder scene, ItemStack stack, Vec3 from, Vec3 to, int ticks, int hold) {
        scene.addInstruction(s -> s.addElement(new Transfer(stack, from, to, ticks, hold, false)));
    }

    /** Render the actual stack face-on. Dropped item entities bob, turn edge-on and can merge between reads. */
    private static final class Transfer extends PonderElementBase implements PonderOverlayElement {
        private final ItemStack stack;
        private final Vec3 from, to;
        private final int ticks, hold;
        private final boolean spin;
        private int age;

        Transfer(ItemStack stack, Vec3 from, Vec3 to, int ticks, int hold, boolean spin) {
            this.stack = stack;
            this.from = from;
            this.to = to;
            this.ticks = ticks;
            this.hold = hold;
            this.spin = spin;
        }

        @Override
        public void tick(PonderScene scene) {
            if (++age >= ticks + hold) setVisible(false);
        }

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics g, float pt) {
            double t = ticks == 0 ? 1 : LessonMotion.smooth((age + pt) / ticks);
            Vec3 at = from.lerp(to, t).add(0, 2.2 * t * (1 - t), 0);
            if (spin) {
                double a = t * 4 * Math.PI, radius = .72 * Math.sin(t * Math.PI);
                at = from.add(radius * Math.sin(a), 0, radius * Math.cos(a));
            }
            var p = scene.getTransform().sceneToScreen(at, pt);
            g.pose().pushPose();
            g.pose().translate(Math.round(p.x) - 8, Math.round(p.y) - 18, 430);
            g.fill(-1, -1, 17, 17, 0xe5101721);
            g.renderItem(stack, 0, 0);
            g.pose().popPose();
        }
    }

    private static final class Readout extends PonderElementBase implements PonderOverlayElement {
        private final Vec3 reader;
        private final int percent;
        private int age;

        Readout(Vec3 reader, int percent) {
            this.reader = reader;
            this.percent = percent;
        }

        @Override
        public void tick(PonderScene scene) {
            if (++age >= 24) setVisible(false);
        }

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics g, float pt) {
            var p = scene.getTransform().sceneToScreen(reader, pt);
            g.pose().pushPose();
            g.pose().translate(Math.round(p.x) + 25, Math.round(p.y) - 11, 430);
            g.fill(-14, -6, 14, 7, 0xf0101721);
            g.drawCenteredString(Minecraft.getInstance().font, percent + "%", 0, -4,
                    percent >= 30 ? 0xffb1e170 : 0xff8bdfec);
            g.pose().popPose();
        }
    }
}
