package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.anim.SeekingController;
import com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity;
import com.coolfreeze23.headinajar.client.HopperRenderer;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Step;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.genetics.BloodType;
import com.coolfreeze23.headinajar.genetics.Gene;
import com.coolfreeze23.headinajar.item.MechaModuleItem;
import com.coolfreeze23.headinajar.machine.GantryPlan;
import com.coolfreeze23.headinajar.mecha.Bulwark;
import com.coolfreeze23.headinajar.mecha.Chimera;
import com.coolfreeze23.headinajar.mecha.HopperAnimation;
import com.coolfreeze23.headinajar.mecha.Kite;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.mecha.MechaRig;
import com.coolfreeze23.headinajar.mecha.Skitter;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.foundation.element.TrackedElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimatableManager;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** A display-only mech. Position, wheel rotation, props and authored clips share the same seekable Ponder clock. */
final class MechMotion extends MechaEntity implements HopperRenderer.PilotPreview {
    private final MechaRig rig;
    private final String item;
    private final Vec3 base, forward;
    private int started = -1;
    private int boarding = -1;

    static ElementLink<EntityElement> spawn(SceneBuilder scene, Vec3 feet, MechaFrame frame, String item, List<Step> steps) {
        var select = scene.getScene().getSceneBuildingUtil().select();
        var world = scene.world();
        // The stage runs west from the assembling end of the plate. These blocks live only in the schematic.
        switch (item) {
            case "mecha_arachnid_legs", "mecha_stilts", "skitter_frame" -> {
                var ledge = item.equals("skitter_frame") ? select.fromTo(2, 1, 3, 2, 3, 3)
                        : select.fromTo(2, 1, 2, 3, 2, 4);
                // The original schematic only has blocks up to y=1. setBlocks skips cells above its bounds.
                scene.addInstruction(s -> ledge.forEach(pos ->
                        s.getWorld().setBlock(pos, Blocks.STONE_BRICKS.defaultBlockState(), 3)));
                world.showSection(ledge, Direction.DOWN);
            }
            case "mecha_hover_skirt" -> world.setBlocks(select.fromTo(2, 0, 2, 4, 0, 4),
                    Blocks.WATER.defaultBlockState(), false);
            case "mecha_aqua_fins" -> world.setBlocks(select.fromTo(4, 0, 2, 6, 0, 4),
                    Blocks.WATER.defaultBlockState(), false);
            case "mecha_lava_treads" -> world.setBlocks(select.fromTo(4, 0, 3, 6, 0, 5),
                    Blocks.LAVA.defaultBlockState(), false);
            case "wheelhouse_frame" -> world.setBlocks(select.fromTo(2, 0, 3, 6, 0, 5),
                    Blocks.STONE.defaultBlockState(), false);
            case "mecha_tractor_beam" -> world.setBlock(new BlockPos(3, 1, 2), Blocks.AIR.defaultBlockState(), false);
        }
        var link = world.createEntity(level -> new MechMotion(level, feet, frame, item, steps));
        if (item.equals("bulwark_frame") || item.equals("mecha_tractor_beam"))
            scene.addInstruction(s -> s.resolveOptional(link).ifPresent(ref ->
                    ref.ifPresent(entity -> s.addElement(new Load((MechMotion) entity)))));
        return link;
    }

    static ElementLink<EntityElement> assemble(SceneBuilder scene, Vec3 deck) {
        return scene.world().createEntity(level -> new MechMotion(level, deck, MechaFrame.HOPPER, "garage", List.of()));
    }

    void board() {
        boarding = tickCount;
    }

    @Override
    public boolean hasPreviewPilot() {
        return boarding >= 0;
    }

    private MechMotion(Level level, Vec3 feet, MechaFrame frame, String item, List<Step> steps) {
        super(ModRegistry.mechaType(frame), level, frame);
        this.item = item;
        this.rig = MechaRig.of(frame);
        base = feet;
        setNoAi(true);
        setNoGravity(true);
        setSilent(true);
        fit(LessonActors.module(item));
        for (var step : steps) {
            if (step.fitsGantryPart()) fit(LessonActors.module(step.icon()));
        }
        if (frame.locomotion == MechaFrame.Locomotion.LEGS) fit(MechaModule.HYDRAULIC_LEGS);
        if (item.equals("chimera_frame")) fit(MechaModule.HEMO_SYRINGE);
        if (item.equals("serum_cassette")) fit(MechaModule.BIO_INTEGRATION_PORT);
        if (item.equals("garage")) fit(MechaModule.GALVANIC_STACK);
        // The scene clock starts at zero, so the usual -1 would play the burst before takeoff.
        if (item.equals("mecha_rocket_pack")) view.jumpAt = Double.NEGATIVE_INFINITY;
        syncModules();
        setBattery(switch (item) {
            case "garage" -> 2_000;
            case "mecha_spring_heels", "mecha_glider_wings" -> 0;
            default -> frame.battery / 2;
        });
        float yaw = facing(item);
        forward = Vec3.directionFromRotation(0, yaw);
        if (item.equals("garage")) start();
        Vec3 initial = positionAt(sample(-1));
        moveTo(initial.x, initial.y, initial.z, yaw, 0);
        yRotO = yBodyRotO = yBodyRot = yHeadRotO = yHeadRot = yaw;
        setOnGround(initial.y == base.y);
        // Bypass the live renderer's shared parked pose, including the first frame of an airborne lesson.
        setLiftAt(level.getGameTime(), 0);
    }

    private static float facing(String item) {
        return switch (item) {
            case "garage" -> 180;
            case "chimera_frame", "mecha_manipulator_hand" -> -45;
            case "mecha_grapple_hook", "mecha_tractor_beam", "mecha_drill", "mecha_chainsaw" -> 135;
            case "mecha_harvester" -> 148;
            case "bulwark_frame", "wheelhouse_frame", "skitter_frame", "mecha_stilts", "mecha_arachnid_legs",
                 "mecha_hover_skirt", "mecha_aqua_fins", "mecha_lava_treads" -> 90;
            case "hopper_frame", "mecha_hydraulic_legs", "mecha_sprint_servos", "mecha_glider_wings",
                 "mecha_jump_jets", "mecha_rocket_pack", "mecha_spring_heels" -> 105;
            default -> 145;
        };
    }

    /** Reuse the path's final sample for the next step's pointer even when building the storyboard offscreen. */
    static Vec3 end(String item, Vec3 start) {
        var frame = LessonActors.frame(item, List.of(), List.of());
        Sample last = sample(item, MechaRig.of(frame), 160);
        return start.add(Vec3.directionFromRotation(0, facing(item)).scale(last.distance)).add(0, last.rise, 0);
    }

    private void fit(MechaModule part) {
        if (part == null || frame().slots(part.slot) == 0) return;
        int index = frame().firstIndex(part.slot);
        if (!modules().get(index).isEmpty()) return;
        var stack = new ItemStack(ModRegistry.mechaModule(part));
        if (part == MechaModule.SPRINT_SERVOS) MechaModuleItem.setSlider(stack, 100);
        modules().set(index, stack);
    }

    void start() {
        started = tickCount;
    }

    @Override
    public boolean shouldPlayAnimsWhileGamePaused() {
        // Ponder advances while the parent level is paused. GeckoLib otherwise freezes between clips.
        return true;
    }

    private double time(float partial) {
        // Ponder renders between the previous and current integer positions.
        return started < 0 ? -1 : tickCount - started - 1 + partial;
    }

    private Vec3 positionAt(Sample sample) {
        return base.add(forward.scale(sample.distance)).add(0, sample.rise, 0);
    }

    @Override
    public void tick() {
        // PonderLevel increments tickCount and records xOld/yOld/zOld. Never run vehicle AI or live systems here.
        xo = xOld;
        yo = yOld;
        zo = zOld;
        yRotO = yBodyRotO = yHeadRotO = yBodyRot;
        setLiftAt(level().getGameTime(), 0);
        if (started < 0) return;
        int t = tickCount - started;
        Sample p = sample(t);
        Vec3 at = positionAt(p);
        setDeltaMovement(at.subtract(position()));
        setPos(at.x, at.y, at.z);
        setOnGround(p.rise == 0 || p.rise == 2);
        // The lesson's own chassis controller skips HopperAnimation.mainState. Sample each
        // flight tick even while seeking so the wings see air time and the pack sees takeoff.
        if (item.equals("mecha_glider_wings") || item.equals("mecha_rocket_pack"))
            view.update(this, tickCount);
        switch (item) {
            case "garage" -> {
                float turn = (float) GantryPlan.buildAngle(frame(), t * 3, 50);
                setYRot(180 - turn);
                yBodyRot = yHeadRot = getYRot();
                if (level().getBlockEntity(BlockPos.containing(base).below()) instanceof AssemblyGantryBlockEntity gantry) {
                    gantry.idleAnglePrev = gantry.idleAngle;
                    gantry.idleAngle = turn;
                }
            }
            case "skitter_frame" -> {
                Vec3 anchor = base.add(-2.5, 2.8, 0);
                setAnchor(anchor);
                setLineLength(t >= Skitter.LINE_OUT && t < 54 ? (float) at.distanceTo(anchor) : 0);
                setLineMode(t < 36 ? Skitter.REEL : Skitter.RAPPEL);
                view.update(this, tickCount);
            }
            case "chimera_frame" -> {
                if (t == Chimera.TAKE)
                    setGraft(level().getGameTime(), Gene.RUMINANT_GUT, Chimera.colour(BloodType.WARM));
            }
            case "mecha_jump_jets", "mecha_rocket_pack" -> {
                boolean bursts = item.equals("mecha_jump_jets");
                int since = (t - 12) % 10;
                if (bursts) {
                    view.jetsUsed = t < 12 || t >= 46 ? 0 : Math.min(3, (t - 12) / 10 + 1);
                    view.jetAt = view.jetsUsed > 0 && t < 38 ? level().getGameTime() - since : -1;
                }
                if (bursts ? t >= 12 && t < 36 && since < 4 : t >= 2 && t < 26) {
                    for (int side : new int[]{-1, 1}) {
                        Vec3 nozzle = at.add(forward.scale(-.52)).add(forward.z * side * .32, 1.1, -forward.x * side * .32);
                        level().addParticle(ParticleTypes.FLAME, nozzle.x, nozzle.y, nozzle.z, 0, -.23, 0);
                    }
                }
            }
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        var main = new SeekingController<MechaEntity>(this, "main", state -> {
            Sample p = sample(time(state.getPartialTick()));
            if (rig.wheels != null)
                Arrays.fill(view.wheels.spin, (float) (-p.distance * rig.wheels.degPerBlock()));
            var driver = (SeekingController<MechaEntity>) state.getController();
            var clip = rig.clip(p.clip);
            return driver.show(clip.name(), clip.raw(), clip.at(p.phase), item.equals("garage") ? 0 : 2);
        });
        silent(controllers, main);
        if (item.equals("garage")) {
            silent(controllers, new SeekingController<MechaEntity>(this, "board", state -> {
                var driver = (SeekingController<MechaEntity>) state.getController();
                if (boarding < 0) return driver.none();
                double age = Math.max(0, tickCount - boarding - 1 + state.getPartialTick());
                if (age >= HopperAnimation.BOOT_END) return driver.none();
                boolean entering = age < HopperAnimation.BOOT_START;
                var clip = rig.clip(entering ? "board" : "boot");
                return driver.show(clip.name(), clip.raw(), clip.at(entering ? age : age - HopperAnimation.BOOT_START), 0);
            }));
        }
        var verb = switch (item) {
            case "mecha_grapple_hook", "mecha_tractor_beam", "mecha_chainsaw", "mecha_drill",
                    "mecha_harvester", "mecha_manipulator_hand" -> HopperAnimation.verb(LessonActors.module(item));
            default -> null;
        };
        if (verb == null) return;
        // As in the cockpit, these clips run on the working arm in addition to the chassis.
        String action = verb.name().toLowerCase(Locale.ROOT);
        boolean single = verb.start == 0;
        int release = single ? verb.loop : 48;
        var raise = MechaRig.Clip.of(action + "_l", single ? verb.loop : verb.start, false);
        var hold = single ? raise : MechaRig.Clip.of(action + "_loop_l", verb.loop, true);
        var lower = single ? raise : MechaRig.Clip.of(action + "_end_l", verb.end, false);
        silent(controllers, new SeekingController<MechaEntity>(this, "arm_l", state -> {
            var driver = (SeekingController<MechaEntity>) state.getController();
            double t = time(state.getPartialTick());
            if (t < 0 || t >= release + verb.end) return driver.none();
            var clip = single || t < verb.start ? raise : t < release ? hold : lower;
            double phase = single || t < verb.start ? t : t < release ? t - verb.start : t - release;
            return driver.show(clip.name(), clip.raw(), clip.at(phase), 0);
        }));
    }

    private static void silent(AnimatableManager.ControllerRegistrar controllers, SeekingController<MechaEntity> controller) {
        controller.setSoundKeyframeHandler(event -> {});
        controller.setParticleKeyframeHandler(event -> {});
        controller.setCustomInstructionKeyframeHandler(event -> {});
        controllers.add(controller);
    }

    private record Sample(String clip, double phase, double distance, double rise) {
        Sample(String clip, double phase) { this(clip, phase, 0, 0); }
    }

    private static double ramp(double time, int start, int end) {
        return Mth.clamp((time - start) / (end - start), 0, 1);
    }

    private static double ease(double time, int start, int end) {
        return LessonMotion.smooth((time - start) / (end - start));
    }

    private static double arc(double fraction) {
        return 4 * fraction * (1 - fraction);
    }

    /** Each stride consumes the distance the rig was authored for, irrespective of the demo's speed. */
    private static Sample stride(MechaRig rig, double t, int duration, double distance, double rise) {
        double d = distance * ease(t, 0, duration);
        return t >= duration ? new Sample("idle", t - duration, d, rise)
                : new Sample(rig.walk(false).name(), d / rig.walkDesign, d, rise);
    }

    private static Sample landing(MechaRig rig, String clip, double t, double d) {
        int duration = rig.clip(clip).length();
        return t < duration ? new Sample(clip, t, d, 0) : new Sample("idle", t - duration, d, 0);
    }

    private Sample sample(double time) {
        if (boarding >= 0) {
            double age = time + started - boarding;
            if (age >= HopperAnimation.BOOT_END) return new Sample("idle", age - HopperAnimation.BOOT_END);
            if (age >= HopperAnimation.BOOT_START) return new Sample("boot_legs", age - HopperAnimation.BOOT_START);
        }
        return sample(item, rig, time);
    }

    private static Sample sample(String item, MechaRig rig, double time) {
        double t = Math.max(0, time);
        if (time < 0 && !item.equals("mecha_glider_wings") && !item.equals("mecha_anchor_clamps")
                && !item.equals("mecha_aqua_fins") && !item.equals("mecha_lava_treads") && !item.equals("garage"))
            return new Sample("parked", 0);
        return switch (item) {
            case "garage" -> t * 3 < rig.clip("build").length() ? new Sample("build", t * 3) : new Sample("parked", 0);
            case "hopper_frame" -> {
                if (t < 30) yield new Sample("pogo_crouch", t);
                double flight = ramp(t, 31, 43);
                if (t < 43) yield new Sample("pogo_leap", t - 30, 2.55 * flight, 1.25 * arc(flight));
                yield landing(rig, "pogo_land", t - 43, 2.55);
            }
            case "bulwark_frame" -> {
                if (t < Bulwark.GRAB_TICKS) yield new Sample("grab_high", t);
                double stride = rig.walk(true).length() * .5;
                double step = stride * ease(t, Bulwark.GRAB_TICKS, 46);
                if (t < 46) yield new Sample(rig.walk(true).name(), step, step * rig.walkDesign, 0);
                double d = stride * rig.walkDesign;
                if (t < 54) yield new Sample("hold_high", t - 46, d, 0);
                if (t < 54 + Bulwark.SET_TICKS) yield new Sample("grab_high", Bulwark.GRAB_HELD - (t - 54), d, 0);
                yield new Sample("idle", t - 54 - Bulwark.SET_TICKS, d, 0);
            }
            case "chimera_frame" -> t < Chimera.GRAFT_TICKS ? new Sample("graft_l", t) : new Sample("idle", t);
            case "executive_frame" -> t < 30 ? new Sample("drive_jingle", t) : new Sample("idle", t);
            case "colossus_frame" -> {
                // The feet stay planted throughout Siege. Keep the locked pose through the explanation.
                if (t < 40) yield new Sample("siege_in", t);
                if (t < 100) yield new Sample("siege", t - 40);
                yield landing(rig, "siege_out", t - 100, 0);
            }
            case "kite_frame" -> {
                if (t < Kite.TAKEOFF_PUSH) yield new Sample("takeoff", t);
                double up = 1.35 * ease(t, Kite.TAKEOFF_PUSH, 23) * (1 - ease(t, 33, 46));
                if (t < Kite.TAKEOFF_TICKS) yield new Sample("takeoff", t, 0, up);
                if (t < 32) yield new Sample("flap", t - Kite.TAKEOFF_TICKS, 0, up);
                if (t < 46) yield new Sample("flare", t - 32, 0, up);
                yield landing(rig, "land", t - 46, 0);
            }
            case "skitter_frame" -> {
                if (t < Skitter.FIRE_TICKS) yield new Sample("dragline_fire", t);
                if (t < 36) {
                    double s = ease(t, Skitter.FIRE_TICKS, 36);
                    yield new Sample("dragline_reel", t - Skitter.FIRE_TICKS, 1.05 * s, .94 * s);
                }
                if (t < 50) yield new Sample("dragline_rappel", t - 36, 1.05, .94 * (1 - ease(t, 36, 50)));
                yield landing(rig, "dragline_cut", t - 50, 1.05);
            }
            case "wheelhouse_frame" -> {
                if (t < 12) yield new Sample("rush_windup", t);
                // The chassis drives straight. Brake dive consumes the last part of the stopping distance.
                double d = 2.3 * ease(t, 12, 38);
                if (t < 32) yield new Sample("rush", t - 12, d, 0);
                yield landing(rig, "brake", t - 32, d);
            }
            case "mecha_spring_heels" -> {
                double f = ramp(t, 0, 14);
                if (t < 14) yield new Sample("fall", t, .75 * f, 1.1 * arc(f));
                yield landing(rig, "land", t - 14, .75);
            }
            case "mecha_anchor_clamps" -> t < 14 ? new Sample("flare", t, 0, 1.2 * (1 - ease(t, 0, 14)))
                    : landing(rig, "land", t - 14, 0);
            case "mecha_jump_jets" -> {
                if (t >= 46) yield landing(rig, "land", t - 46, 1.95);
                double f = ramp(t, 2, 46);
                // One jump followed by three distinct impulses, the last falling back to the plate.
                double lift = t < 2 ? 0 : t < 32 ? .3 * (t - 2) / 10 + .44 * arc(((t - 2) % 10) / 10)
                        : .9 * (1 - ramp(t, 32, 46)) + .85 * arc(ramp(t, 32, 46));
                yield new Sample(t < 10 ? "jump" : "fall", t < 10 ? t : t - 10, 1.95 * f, lift);
            }
            case "mecha_rocket_pack" -> {
                if (t >= 43) yield landing(rig, "land", t - 43, .65);
                double h = 1.65 * ease(t, 2, 26) * (1 - ease(t, 26, 43));
                yield new Sample(t < 10 ? "jump" : "fall", t < 10 ? t : t - 10, .65 * ease(t, 2, 43), h);
            }
            case "mecha_glider_wings" -> t < 40 ? new Sample("fall", t, 2.25 * t / 40, 1.55 * (1 - t / 40))
                    : landing(rig, "land", t - 40, 2.25);
            case "mecha_hydraulic_legs" -> stride(rig, t, 32, 2.15, 0);
            case "mecha_sprint_servos" -> stride(rig, t, 18, 2.45, 0);
            case "mecha_stilts", "mecha_arachnid_legs" -> {
                int top = item.equals("mecha_stilts") ? 19 : 32;
                double rise = 2 * ease(t, 9, top);
                double d = .65 * ease(t, 0, 9) + 1.85 * ease(t, top, top + 18);
                if (t >= top + 18) yield new Sample("idle", t - top - 18, d, rise);
                yield new Sample("walk", (d + rise) / rig.walkDesign, d, rise);
            }
            case "mecha_hover_skirt" -> new Sample("idle", t, 2.25 * ease(t, 5, 40), .5 * ease(t, 3, 15));
            case "mecha_aqua_fins" -> stride(rig, t, 30, 2.35, -.55 * (1 - ease(t, 1, 7)));
            case "mecha_lava_treads" -> stride(rig, t, 36, 2.4, -.45 * (1 - ease(t, 0, 10)));
            case "mecha_grapple_hook" -> {
                double f = ramp(t, 6, 22);
                if (t < 6) yield new Sample("idle", t);
                if (t < 22) yield new Sample("fall", t - 6, 1.2 * f, .4 * arc(f));
                yield landing(rig, "land", t - 22, 1.2);
            }
            case "mecha_tractor_beam" -> new Sample("idle", t);
            default -> new Sample("parked", 0);
        };
    }

    /** A solid visual prop, with no gravity, block drops or inventory. Sand moves only when the fists lift it. */
    private static final class Load extends TrackedElementBase<MechMotion> {
        Load(MechMotion mech) { super(mech); }

        @Override
        public void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float pt) {
            ifPresent(mech -> {
                double t = mech.time(pt);
                boolean sand = mech.item.equals("bulwark_frame");
                Vec3 at;
                if (sand) {
                    double lift = ease(t, Bulwark.GRAB_LIFT, Bulwark.GRAB_HELD)
                            * (1 - ease(t, 54, 54 + Bulwark.SET_TICKS - 1));
                    Vec3 feet = mech.positionAt(mech.sample(t));
                    // Bulwark's hold point is 57.2 pixels up, 3.1 behind the cockpit.
                    at = feet.add(mech.forward.scale(Mth.lerp(lift, 2, -3.1 / 16))).add(0, lift * 57.2 / 16, 0);
                } else {
                    double lift = ease(t, 8, 19) * (1 - ease(t, 42, 55));
                    at = new Vec3(3.5 - ease(t, 20, 42), 1 + lift * 1.2, 2.5);
                }
                var pose = graphics.pose();
                pose.pushPose();
                pose.translate(at.x - .5, at.y, at.z - .5);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock((sand ? Blocks.SAND : Blocks.STONE)
                        .defaultBlockState(), pose, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            });
        }
    }
}
