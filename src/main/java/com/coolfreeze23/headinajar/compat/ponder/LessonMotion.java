package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.block.ChargingDockBlock;
import com.coolfreeze23.headinajar.block.LeechJarBlockEntity;
import com.coolfreeze23.headinajar.block.TreadmillBlock;
import com.coolfreeze23.headinajar.form.FormEvents;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.TrackedElementBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/** All paths are specified in the local base plate, with no dependency on live-world time or navigation. */
final class LessonMotion {
    private LessonMotion() {}

    static float yaw(Vec3 direction) {
        return (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
    }

    static double smooth(double t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** A short acceleration and braking ramp on either end of a steady walk. */
    static double progress(int tick, int length) {
        int ramp = Math.min(4, length / 3);
        if (tick <= 0) return 0;
        if (tick >= length) return 1;
        if (tick < ramp) return tick * tick / (2d * ramp * (length - ramp));
        if (tick > length - ramp) return 1 - progress(length - tick, length);
        return (tick - ramp * .5) / (length - ramp);
    }

    private static Vec3 at(Map<String, BlockPos> positions, String id) {
        return Vec3.atBottomCenterOf(positions.get(id));
    }

    /** Return the final mark so the next callout points to the actor's new position. */
    static Vec3 play(SceneBuilder scene, ElementLink<EntityElement> link, String item, String actor,
                     Vec3 start, Map<String, BlockPos> marks) {
        if (actor.equals("@mech")) {
            scene.world().modifyEntity(link, LessonActors::move);
            return MechMotion.end(item, start);
        }
        if (actor.equals("@shell")) {
            scene.world().modifyEntity(link, LessonShell::move);
            return item.equals("spider_walker_chassis") ? start.add(-2, 2, 0) : start.add(-3, 0, 0);
        }
        Vec3 end = switch (item) {
            // Leave room for the snout beyond the pig's collision box, as in Dispatch.
            case "time_clock" -> at(marks, "time_clock").add(0, 0, -1.5);
            case "job_card", "performance_review" -> at(marks, "time_clock").add(1.5, 0, 0);
            case "supervisors_whistle" -> at(marks, "@jar").add(-1.5, 0, -1);
            case "separation_notice", "neural_lace" -> start.add(-2.8, 0, 0);
            case "body_locker" -> at(marks, "body_locker").add(0, 0, -1.25);
            case "treadmill" -> at(marks, "treadmill").add(0, TreadmillBlock.DECK, -.5);
            case "leech_jar" -> at(marks, "leech_jar").add(-1.5, 0, 0);
            case "collar_antenna_whip" -> at(marks, "@jar").add(-1.25, 0, .55);
            case "relay_mast", "quantum_goggles", "relay_goggles_mk3" -> start.add(.45, 0, 1.35);
            case "signal_jammer" -> at(marks, "signal_jammer").add(1.1, 0, 0);
            case "body_recall_beacon" -> at(marks, "@jar").add(2.6, 0, 0);
            case "hub_antenna" -> start.add(2.1, 0, 0);
            case "shock_lid" -> start.add(1.5, 0, .65);
            case "mecha_stealth_field" -> start.add(1.3, 0, 1.9);
            case "charging_dock" -> at(marks, "charging_dock").add(0, ChargingDockBlock.TOP, -1 / 16d);
            case "suction_cups" -> start.add(.05, 1.8, 0);
            case "spider_legs" -> at(marks, "minecraft:stone").add(0, 1, 0);
            case "hop_springs" -> start.add(-2.65, 0, 0);
            case "propeller" -> start.add(-1.6, 0, 0);
            case "water_jet" -> start.add(-1, 0, 0);
            case "telekinesis" -> start.add(0, Lift.HEIGHT, 1.3);
            case "wheels" -> start.add(-2.75, 0, 0);
            default -> throw new IllegalArgumentException("Missing movement plan for " + item + " / " + actor);
        };
        if (actor.equals("@worker") || actor.equals("@pig")) {
            scene.world().modifyEntity(link, e -> {
                var pig = (LessonPig) e;
                if (item.equals("time_clock")) pig.hire(true);
                if (item.equals("separation_notice")) pig.hire(false);
                if (item.equals("performance_review")) pig.carry(true);
                pig.headFor(end, 10, 4 + (int) Math.ceil(start.distanceTo(end) / .1));
            });
        } else if (item.equals("telekinesis")) {
            Vec3 eyes = at(marks, "@jar").add(0, FormEvents.JAR_SIZE.eyeHeight(), 0);
            scene.addInstruction(s -> s.resolveOptional(link).ifPresent(ref ->
                    ref.ifPresent(e -> s.addElement(new Lift(e, eyes, start, end)))));
        } else {
            scene.addInstruction(s -> s.resolveOptional(link).ifPresent(ref ->
                    ref.ifPresent(e -> s.addElement(item.equals("wheels")
                            ? new ModulesScene.Drive(e, start, start.distanceTo(end))
                            : new Travel(e, item, start, end, marks.get(item))))));
        }
        return end;
    }

    /** Stay aloft through the power explanation. Only the second press lowers the target. */
    static Vec3 lower(SceneBuilder scene, Vec3 held) {
        scene.addInstruction(s -> s.forEach(Lift.class, lift -> lift.lowering = true));
        return held.add(0, -Lift.HEIGHT, 0);
    }

    private static final class Lift extends TrackedElementBase<Entity> {
        static final double HEIGHT = 1.35;
        private final Vec3 eyes, start, end;
        private int age, descent;
        private boolean lowering;

        Lift(Entity target, Vec3 eyes, Vec3 start, Vec3 end) {
            super(target);
            this.eyes = eyes;
            this.start = start;
            this.end = end;
        }

        @Override
        public void tick(PonderScene scene) {
            if (!isVisible()) return;
            ++age;
            if (lowering) ++descent;
            Vec3 pos = start.lerp(end, smooth((age - 10) / 36d));
            double height = start.y + HEIGHT * (smooth(age / 26d) - smooth(descent / 12d));
            ifPresent(e -> {
                e.setPos(pos.x, height, pos.z);
                if (descent < 12)
                    scene.getOutliner().showLine(this, eyes, e.position().add(0, e.getBbHeight() * .5, 0))
                            .lineWidth(1 / 20f).colored(0x36c8bb);
            });
            if (descent >= 12) setVisible(false);
        }
    }

    private static final class Travel extends TrackedElementBase<Entity> {
        private final String item;
        private final Vec3 start, end;
        private final BlockPos station;
        private final int duration;
        private final float original, turn;
        private int age;
        private double walked;

        Travel(Entity entity, String item, Vec3 start, Vec3 end, BlockPos station) {
            super(entity);
            this.item = item;
            this.start = start;
            this.end = end;
            this.station = station;
            duration = switch (item) {
                case "shock_lid" -> 10;
                case "propeller", "hop_springs", "suction_cups", "water_jet" -> 46;
                default -> 5 + (int) Math.ceil(start.distanceTo(end) / .09);
            };
            original = entity.getYRot();
            Vec3 direction = end.subtract(start);
            turn = switch (item) {
                case "shock_lid" -> Mth.wrapDegrees(yaw(direction.reverse()) - original);
                default -> Mth.wrapDegrees(yaw(direction) - original);
            };
        }

        @Override
        public void tick(PonderScene scene) {
            // Ponder ticks invisible elements too. Once parked, let the running belt's
            // WalkInPlaceMixin advance the host's gait without overwriting it with zero.
            if (!isVisible()) return;
            ++age;
            ifPresent(e -> {
                float angle = original + turn * (float) smooth(age / 9d);
                e.setYRot(angle);
                if (e instanceof LivingEntity mob) {
                    mob.yBodyRot = angle;
                    mob.yHeadRot = angle;
                }
                int tick = age - 9;
                double t = progress(tick, duration);
                Vec3 next = start.lerp(end, t);
                boolean step = true;
                switch (item) {
                    case "shock_lid" -> {
                        next = next.add(0, .38 * Math.sin(t * Math.PI), 0);
                        step = false;
                    }
                    case "hop_springs" -> next = next.add(0, 1.22 * Math.abs(Math.sin(2 * Math.PI * t)), 0);
                    case "propeller" -> next = next.add(0, 1.65 * Math.sin(t * Math.PI), 0);
                    case "charging_dock", "spider_legs", "treadmill" -> {
                        // The front edge is only a few pixels away. Lift onto it before travelling
                        // across the block. A simultaneous diagonal lerp cuts right through the lip.
                        int stepTicks = item.equals("spider_legs") ? 6 : 2;
                        double rise = smooth((double) tick / stepTicks);
                        // Set the leading edge onto the plate as the step finishes.
                        double approach = switch (item) {
                            case "charging_dock" -> .16;
                            case "spider_legs" -> .05;
                            default -> .03; // The cow has a wider stance than the jar.
                        };
                        double across = tick < stepTicks ? approach * rise
                                : approach + (1 - approach) * progress(tick - stepTicks, duration - stepTicks);
                        next = new Vec3(Mth.lerp(across, start.x, end.x), Mth.lerp(rise, start.y, end.y),
                                Mth.lerp(across, start.z, end.z));
                    }
                    case "water_jet" -> next = next.add(0, .08 * Math.sin(2 * Math.PI * t), 0);
                }
                double distance = next.subtract(e.position()).horizontalDistance();
                e.setPos(next);
                // The schematic has no server scan. Send the cow's bearing to the usual
                // client-side carrier animation once the animal is within sampling range.
                if (tick == duration && item.equals("leech_jar")
                        && scene.getWorld().getBlockEntity(station) instanceof LeechJarBlockEntity leech) {
                    var state = new CompoundTag();
                    var side = Direction.fromYRot(yaw(end.subtract(station.getCenter())));
                    state.putByte("side", (byte) side.get2DDataValue());
                    leech.readSync(state);
                }
                if (step && e instanceof LivingEntity mob) {
                    float swing = (float) Math.min(1, distance * 5.6);
                    mob.walkAnimation.update(swing, 1);
                    if (mob instanceof ArmorStand stand) {
                        walked += distance;
                        float stride = (float) (Math.sin(walked * 4.5) * 48 * swing);
                        stand.setLeftLegPose(new Rotations(stride, 0, 0));
                        stand.setRightLegPose(new Rotations(-stride, 0, 0));
                        stand.setLeftArmPose(new Rotations(-stride * .7f, 0, -6));
                        stand.setRightArmPose(new Rotations(stride * .7f, 0, 6));
                    }
                }
            });
            if (age > duration + 10) setVisible(false);
        }
    }
}
