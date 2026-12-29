package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.block.AssemblyGantryBlock;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.PowerBlockEntities;
import com.coolfreeze23.headinajar.block.SafetyPlacardBlock;
import com.coolfreeze23.headinajar.block.TreadmillBlock;
import com.coolfreeze23.headinajar.block.TreadmillBlockEntity;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Chapter;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Step;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;


import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.overlayTicks;
import static com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.icon;

/** A short, seekable demonstration. All changes are visual, scoped to the disposable Ponder level. */
final class ItemScene {
    private ItemScene() {}

    /** Ponder anchors independent panels nine pixels above the requested line on a centred 200 px canvas. */
    static int captionY(int requested) {
        var window = Minecraft.getInstance().getWindow();
        int top = window.getGuiScaledWidth() < 360 ? 62 : 51;
        return Math.max(requested, top + 9 - Math.floorDiv(window.getGuiScaledHeight() - 200, 2));
    }

    static void show(SceneBuilder scene, SceneBuildingUtil util, String item, Chapter chapter) {
        var icons = chapter.steps().stream().map(Step::icon).toList();
        var actors = new HashMap<String, ElementLink<EntityElement>>();
        var stations = new HashSet<String>();
        var marks = new HashMap<String, Vec3>();
        var positions = new HashMap<String, BlockPos>();
        for (var step : chapter.steps()) positions.put(step.focus(), new BlockPos(step.x(), 1, step.z()));
        boolean large = positions.containsKey("@mech") || positions.containsKey("cerebral_array");
        scene.title("item_" + item, chapter.title());
        scene.configureBasePlate(0, 0, 7);
        float scale = positions.size() == 1 ? .97f : .87f;
        boolean onDeck = item.equals("mecha_plating") || item.equals("assembly_gantry");
        if (large) scale = !onDeck && positions.containsKey("@mech")
                && LessonActors.height("@mech", item, icons, chapter.links()) < 3 ? .81f : .70f;
        OrientationPonder.frame(scene, scale);
        scene.showBasePlate();
        scene.idle(9);
        // Show the approaching feet on the open side of the wall. Keep the delivery lane
        // side-on during the actual trip so the player's view does not turn with the animal.
        float pan = switch (item) {
            case "spider_walker_chassis", "mecha_stilts", "mecha_arachnid_legs", "mecha_stealth_field",
                    "skitter_frame", "mecha_target_lock", "mecha_tesla_coil", "mecha_thorn_plating",
                    "mecha_passenger_pod", "mecha_ender_satchel", "kite_frame", "chimera_frame" -> 55;
            case "time_clock" -> -38;
            case "mecha_harvester", "mecha_chainsaw", "mecha_drill", "mecha_manipulator_hand" -> 35;
            case "job_card", "separation_notice", "performance_review", "supervisors_whistle" -> 18;
            default -> -17;
        };
        if (item.equals("performance_review")) {
            scene.world().showSection(util.select().position(positions.get("time_clock")), Direction.DOWN);
            stations.add("time_clock");
            scene.idle(14);
        }
        Vec3 previous = null;
        for (int i = 0; i < chapter.steps().size(); i++) {
            Step step = chapter.steps().get(i);
            String name = step.focus();
            BlockPos pos = positions.get(name);
            boolean actor = name.startsWith("@");
            boolean first = stations.add(name);
            if (first && Workpiece.prepareTool(item, name) && stations.add("@mech")) {
                // The item pointer visits the machine last. Put it on stage before operating the tool.
                scene.world().hideSection(util.select().position(positions.get("assembly_gantry")), Direction.DOWN);
                scene.idle(16);
                previous = null;
                Vec3 mark = Vec3.atBottomCenterOf(positions.get("@mech"));
                if (item.equals("mecha_harvester")) mark = mark.add(0, 0, 1.25);
                marks.put("@mech", mark);
                actors.put("@mech", LessonActors.spawn(scene, mark, "@mech", item, icons, chapter.links(), chapter.steps()));
            }
            if (item.equals("supervisors_whistle") && step.cue().equals("move") && stations.add("@jar")) {
                Vec3 destination = Vec3.atBottomCenterOf(positions.get("@jar"));
                actors.put("@jar", LessonActors.spawn(scene, destination, "@jar", item, icons,
                        chapter.links(), chapter.steps()));
            }
            if (i > 0) scene.addKeyframe();
            if (first) {
                // Retire the donor when the result appears. The headless cow stays on its original mark.
                String retiring = switch (item) {
                    case "surgical_saw" -> name.equals("@host") ? "@cow" : null;
                    case "jarred_head" -> name.equals("jarred_head") ? "@villager" : null;
                    case "oil_tap" -> name.equals("centrifuge") ? "@iron_golem" : null;
                    default -> null;
                };
                if (retiring != null && actors.containsKey(retiring)) {
                    scene.world().modifyEntity(actors.remove(retiring), e -> {
                        e.setInvisible(true);
                        e.discard();
                    });
                    if (retiring.equals("@cow")) marks.put(name, Vec3.atBottomCenterOf(positions.get(retiring)));
                    previous = null;
                }
            }
            if (item.equals("suture_kit") && name.equals("@player") && step.cue().equals("warn"))
                scene.world().modifyEntity(actors.get(name), e ->
                        ((LivingEntity) e).setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY));
            Vec3 feet = Vec3.atBottomCenterOf(pos);
            double height;
            if (actor) {
                if (first && name.equals("@sheep") && item.equals("kite_frame"))
                    scene.world().setBlock(pos.below(), Blocks.GRASS_BLOCK.defaultBlockState(), false);
                if (item.equals("water_jet") && name.equals("@jar")) {
                    if (first) scene.world().showSection(util.select().fromTo(1, 1, 2, 5, 1, 4), Direction.DOWN);
                    feet = feet.add(0, .5, 0);
                }
                // Keep the wide jar's side pipe one pixel forward of the dock's rear column.
                if (item.equals("charging_dock") && name.equals("@jar")) feet = feet.add(0, 0, -1 / 16d);
                if (name.equals("@jar") && (item.equals("life_support_jar") || item.equals("compact_life_support_jar")))
                    feet = Vec3.atBottomCenterOf(positions.get("minecraft:crafting_table").above());
                if (first && name.equals("@mech")) {
                    if (onDeck) {
                        BlockPos pad = positions.get("assembly_gantry");
                        if (stations.add("assembly_gantry")) {
                            scene.world().showSection(util.select().position(pad), Direction.DOWN);
                            scene.idle(16);
                        }
                        feet = Vec3.atBottomCenterOf(pad).add(0, AssemblyGantryBlock.DECK, 0);
                        marks.put(name, feet);
                    }
                    // Return clear space to the frame once the bench or the gantry has done its job.
                    boolean removed = false;
                    if (item.equals("assembly_gantry") && stations.contains("galvanic_pile")) {
                        BlockPos pile = positions.get("galvanic_pile");
                        scene.world().hideSection(util.select().fromTo(pile, pile.above()), Direction.EAST);
                        removed = true;
                    }
                    for (String station : List.of("minecraft:crafting_table", "assembly_gantry")) {
                        if (onDeck && station.equals("assembly_gantry")) continue;
                        if (!stations.contains(station) || chapter.steps().stream().skip(i)
                                .anyMatch(later -> later.focus().equals(station))) continue;
                        scene.world().hideSection(util.select().position(positions.get(station)), Direction.DOWN);
                        removed = true;
                    }
                    if (removed) {
                        scene.idle(onDeck ? 16 : 14);
                        previous = null;
                    }
                }
                feet = marks.getOrDefault(name, feet);
                if (item.equals("telekinesis") && name.equals("@cow") && step.cue().equals("success")) {
                    feet = LessonMotion.lower(scene, feet);
                    marks.put(name, feet);
                }
                height = LessonActors.height(name, item, icons, chapter.links());
                if (first) actors.put(name, LessonActors.spawn(scene, feet, name, item, icons, chapter.links(), chapter.steps()));
            } else {
                String path = name.split("#", 2)[0];
                ResourceLocation id = path.contains(":") ? ResourceLocation.parse(path)
                        : com.coolfreeze23.headinajar.HeadInAJar.id(path);
                BlockState state = BuiltInRegistries.BLOCK.getOptional(id).orElseThrow().defaultBlockState();
                boolean tall = state.getBlock() instanceof TallMachine machine && machine.hasTop();
                height = name.equals("cerebral_array") ? 3.6 : tall || name.equals("employee_mount") ? 2 : 1;
                var end = switch (name) {
                    case "treadmill" -> pos.north();
                    case "minecraft:stone_bricks" -> item.equals("suction_cups") ? pos.above(2) :
                            item.equals("spider_walker_chassis") ? pos.south().above() : pos;
                    case "safety_placard" -> pos.south();
                    default -> tall ? pos.above() : pos;
                };
                var section = util.select().fromTo(item.equals("spider_walker_chassis") ? pos.north() : pos, end);
                if (Workpiece.prepareTool(item, name))
                    section = Workpiece.section(scene, util, item, pos, first);
                if (first) {
                    if (switch (item) {
                        case "saline_mixer", "downsizing_tank", "centrifuge", "tesla_node" -> name.equals(item);
                        case "surgical_wrench" -> name.equals("tesla_node");
                        default -> false;
                    }) {
                        var pile = pos.south();
                        scene.world().showSection(util.select().fromTo(pile, pile.above()), Direction.DOWN);
                    }
                    scene.world().showSection(section, Direction.DOWN);
                    if (name.equals("jarred_head")) scene.world().modifyBlockEntity(pos, JarredHeadBlockEntity.class, jar -> {
                        var data = new CompoundTag();
                        data.putString("Type", "minecraft:villager");
                        jar.load(data);
                    });
                }
                if (item.equals("relay_mast") && name.equals(item) && step.cue().equals("power")) {
                    var pile = pos.south();
                    scene.world().showSection(util.select().fromTo(pile, pile.above()), Direction.DOWN);
                }
                if (name.equals("signal_jammer") && step.cue().equals("power"))
                    beside(scene, util, pos.south(), ModRegistry.GALVANIC_PILE.get().defaultBlockState()
                            .setValue(MachineLamp.LAMP, MachineLamp.WORK));
                if (name.equals("treadmill") && step.icon().equals("leyden_jar"))
                    beside(scene, util, pos.east(), ModRegistry.LEYDEN_JAR.get().defaultBlockState());
                if (first || step.cue().equals("warn"))
                    scene.overlay().showOutline(tint(step), name, section, first ? 23 : 45);
            }
            if (first) scene.idle(actor ? 8 : 14);

            Vec3 target = feet.add(0, Math.min(2.25, height * .65), 0);
            int ticks = step.durationTicks();
            if (name.equals("@sheep") && (item.equals("collar_thermal_overlay") || item.equals("mecha_thermal_imaging"))) {
                // Ponder doesn't run the world's entity-outline shader. Trace the animal's
                // bounds on the scene layer so a viewer can still follow the scan.
                var bounds = net.minecraft.world.entity.EntityType.SHEEP.getDimensions().makeBoundingBox(feet);
                scene.overlay().chaseBoundingBoxOutline(PonderPalette.OUTPUT, name, bounds, ticks);
            }
            var caption = scene.overlay().showText(overlayTicks(ticks + 4)).colored(tint(step));
            if (step.cue().equals("move")) caption.independent(captionY(40));
            else caption.pointAt(target);
            caption.text(step.text());
            var stack = icon(step.icon());
            boolean click = step.cue().equals("use") || step.cue().equals("sneak");
            if (click) {
                boolean compact = Minecraft.getInstance().getWindow().getGuiScaledHeight() < 280;
                Pointing side = compact || item.equals("executive_frame") ? Pointing.RIGHT : Pointing.DOWN;
                var controls = scene.overlay().showControls(target.add(0, .52, 0), side, 58).rightClick();
                if (!needsEmptyHand(item, step)) controls.withItem(stack);
                if (step.cue().equals("sneak")) controls.whileSneaking();
            }
            int stepIndex = i;
            if (!click || name.equals("minecraft:crafting_table"))
                scene.addInstruction(s -> s.addElement(new StepOverlay(item, chapter, stepIndex, target, ticks)));

            if (previous != null && !target.equals(previous) && !step.cue().equals("warn")) {
                for (int n = 1; n <= 4; n++) {
                    scene.overlay().showLine(tint(step), previous, previous.lerp(target, n / 4d), n == 4 ? 17 : 3);
                    scene.idle(3);
                }
            } else scene.idle(12);
            if (actor) {
                var link = actors.get(name);
                if (step.cue().equals("move"))
                    marks.put(name, LessonMotion.play(scene, link, item, name, feet, positions));
                if (item.equals("signal_jammer") && name.equals("@player") && step.cue().equals("show"))
                    station(scene, positions.get("signal_jammer"), true, false, null);
                if (step.icon().equals("staff_lanyard") && (name.equals("@pig") || name.equals("@worker")) && click)
                    scene.world().modifyEntity(link, e -> ((LessonPig) e).hire(true));
                if (step.icon().equals("hard_hat") && name.equals("@zombie"))
                    scene.world().modifyEntity(link, e -> ((LivingEntity) e).setItemSlot(EquipmentSlot.HEAD, stack.copy()));
            } else {
                operate(scene, pos, step, positions, marks);
                // Keep the same host and motion track through storage and retrieval.
                if (item.equals("body_locker") && name.equals("body_locker") && actors.containsKey("@host"))
                    scene.world().modifyEntity(actors.get("@host"), e -> e.setInvisible(step.cue().equals("use")));
            }
            StaffDisplay.apply(scene, step, pos, actors.get("@host"));
            if (step.cue().equals("success") || step.cue().equals("take"))
                scene.effects().indicateSuccess(actor ? BlockPos.containing(feet) : pos);
            if (step.cue().equals("power")) scene.effects().indicateRedstone(pos);
            if (i == 1) scene.rotateCameraY(pan);
            // Leave the line of sight open through the result (especially the wall torch
            // and the animal opposite a frame). A replay restores the starting camera.
            if (i == chapter.steps().size() - 1 && !step.cue().equals("move") && pan != 55 && pan != 35)
                scene.rotateCameraY(-pan);
            int action = Workpiece.perform(scene, item, step, pos, actors.get("@mech"));
            scene.idle(ticks - 8 - action);
            previous = actor && marks.containsKey(name) ? target.add(marks.get(name).subtract(feet)) : target;
        }
        scene.markAsFinished();
    }

    /** The caption may describe an installed part or form even when the player clicks empty-handed. */
    private static boolean needsEmptyHand(String item, Step step) {
        return switch (step.focus()) {
            case "downsizing_tank", "body_locker", "neural_socket", "@shell" -> true;
            case "safety_placard" -> step.icon().equals("safety_placard");
            case "jarred_head" -> step.icon().equals("personnel_record");
            case "minecraft:chest" -> step.icon().equals("manipulator_arm");
            case "@host", "@mech" -> step.icon().equals("life_support_jar");
            case "@jar" -> step.icon().equals("head_satchel") && step.cue().equals("use");
            case "life_support_cradle" -> item.equals("reduced_jar");
            default -> false;
        };
    }

    private static PonderPalette tint(Step step) {
        return switch (step.cue()) {
            case "warn" -> PonderPalette.RED;
            case "success", "take" -> PonderPalette.GREEN;
            case "feed", "equip" -> PonderPalette.INPUT;
            case "power" -> PonderPalette.OUTPUT;
            default -> PonderPalette.WHITE;
        };
    }

    /** These supporting machines extend above the original one-block schematic. */
    private static void beside(SceneBuilder scene, SceneBuildingUtil util, BlockPos pos, BlockState lower) {
        scene.addInstruction(s -> {
            s.getWorld().setBlock(pos, lower, 3);
            s.getWorld().setBlock(pos.above(), TallMachine.topState(lower), 3);
        });
        scene.world().showSection(util.select().fromTo(pos, pos.above()), Direction.DOWN);
    }

    private static void operate(SceneBuilder scene, BlockPos pos, Step step, Map<String, BlockPos> positions,
                                Map<String, Vec3> marks) {
        String focus = step.focus();
        if (focus.startsWith("relay_mast") || focus.equals("signal_jammer")) {
            boolean second = focus.equals("relay_mast_mk2");
            boolean active = step.cue().equals("success") || (second && step.cue().equals("power"));
            BlockPos next = second ? positions.get("relay_mast") : positions.get("relay_mast_mk2");
            if (second && step.cue().equals("power")) station(scene, next, true, true, pos);
            if (marks.containsKey("@player")) next = BlockPos.containing(marks.get("@player"));
            station(scene, pos, active || step.cue().equals("power"), active, next);
            return;
        }
        boolean working = step.cue().equals("power") || step.cue().equals("feed");
        if (working || step.cue().equals("success") || step.cue().equals("take")) {
            for (BlockPos p : List.of(pos, pos.above())) scene.world().modifyBlock(p, state -> {
                if (state.hasProperty(MachineLamp.LAMP))
                    return state.setValue(MachineLamp.LAMP, working ? MachineLamp.WORK : MachineLamp.READY);
                if (state.getBlock() instanceof AbstractFurnaceBlock)
                    return state.setValue(AbstractFurnaceBlock.LIT, working);
                return state;
            }, false);
        }
        if (focus.equals("safety_placard") && (step.cue().equals("use") || step.cue().equals("success")))
            scene.world().modifyBlock(pos, state -> SafetyPlacardBlock.withNotice(state,
                    step.cue().equals("use") ? SafetyPlacardBlock.next(SafetyPlacardBlock.notice(state)) : 0), false);
        if (focus.equals("treadmill") && working) {
            for (BlockPos p : List.of(pos, pos.north()))
                scene.world().modifyBlock(p, state -> state.setValue(TreadmillBlock.RUNNING, true)
                        .setValue(TreadmillBlock.DIAL, TreadmillBlockEntity.dial(10)), false);
        }
        if (focus.equals("charging_dock") && positions.containsKey("tesla_node#2")) {
            scene.overlay().showBigLine(PonderPalette.OUTPUT, positions.get("tesla_node").above().getCenter(),
                    positions.get("tesla_node#2").above().getCenter(), 80);
        }
        if (focus.equals("tesla_node#2") && positions.containsKey("tesla_node")
                && (step.cue().equals("use") || step.cue().equals("power"))) {
            BlockPos start = positions.get("tesla_node");
            for (var p : List.of(start, pos)) scene.world().modifyBlockEntity(p, PowerBlockEntities.TeslaNode.class, node -> {
                var state = new CompoundTag();
                boolean sender = p.equals(start);
                state.putLong(sender ? "to" : "from", (sender ? pos : start).asLong());
                state.putBoolean("send", sender);
                node.readSync(state);
            });
            scene.overlay().showBigLine(PonderPalette.OUTPUT, start.above().getCenter(), pos.above().getCenter(), 40);
        }
    }

    /** Mirror Station.kitTick in the schematic. A powered, idle station has a green lamp. */
    private static void station(SceneBuilder scene, BlockPos pos, boolean powered, boolean active, BlockPos next) {
        MachineLamp lamp = active ? MachineLamp.WORK : powered ? MachineLamp.READY : MachineLamp.OFF;
        for (var p : List.of(pos, pos.above()))
            scene.world().modifyBlock(p, b -> b.hasProperty(MachineLamp.LAMP)
                    ? b.setValue(MachineLamp.LAMP, lamp) : b, false);
        scene.addInstruction(s -> {
            if (!(s.getWorld().getBlockEntity(pos) instanceof PowerBlockEntities.Station station)) return;
            boolean rise = powered != station.powered();
            boolean turn = active && !station.carrying();
            var state = new CompoundTag();
            state.putBoolean("on", powered);
            state.putBoolean("carry", active && station.mast());
            state.putBoolean("jam", active && !station.mast());
            if (active && station.mast() && next != null) state.putLong("aim", next.asLong());
            station.readSync(state);
            if (!station.mast()) return;
            // Seed the parked bearing so the first real aim swings the dish instead of snapping.
            if (Float.isNaN(station.yaw)) station.yaw = station.yawFrom = station.yawTo = 0;
            if (!powered) station.poweredAt = s.getWorld().getGameTime() - 20;
            if (!rise && !turn) return;
            // The world clock can be paused. Keep the renderer's native tilt and turn curves
            // on scene time for their full duration, including the settle after a 180° swing.
            s.addElement(new PonderElementBase() {
                int age;

                @Override
                public void tick(PonderScene scene) {
                    if (age >= 41) return;
                    long start = scene.getWorld().getGameTime() - ++age;
                    if (rise) station.poweredAt = start;
                    if (turn) station.turnAt = start;
                }
            });
        });
    }
}
