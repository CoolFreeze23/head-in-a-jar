package com.coolfreeze23.headinajar.smoke;

import com.mojang.logging.LogUtils;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.module.Telekinesis;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Function;

/**
 * Dev-only client check that runs by itself in a hidden window. It creates a flat creative world,
 * reports missing block and item models and names, then plays a script file:
 * a line is a server command, or "wait N", "shot NAME", "hud on|off", "view 0|1|2", "screen NAME|none", or "report TEXT".
 * a line is a server command, or "wait N", "shot NAME", "hud on|off", "view 0|1|2", "report TEXT",
 * "useblock X Y Z" (the player right-clicks the block), "closegui", "inventory", "book" (toggles the
 * open furnace screen's recipe book), "tooltip on|off" (draws the held item's tooltip over the HUD) or "hitboxes on|off".
 */
@Mod(value = HeadInAJar.MOD_ID, dist = Dist.CLIENT)
public class SmokeClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String WORLD = "smoke";

    private final Deque<String> script = new ArrayDeque<>();
    private final List<String> report = java.util.Collections.synchronizedList(new ArrayList<>());
    private final Observer observer = new Observer(report);
    private final Harness harness = new Harness(report, observer);
    private final Frames frames = new Frames(report);
    // world directives ("@world survival", "@keep NAME", "@seed N", "@gamemode MODE", "@difficulty LEVEL", "@observe N")
    private String worldMode = "flat";
    private String keep;
    /** "@join HOST:PORT": connect to that server instead of making a world, and report how the connection ended. */
    private String join;
    /** "@join HOST:PORT play": once in the server's world, run the script there instead of stopping. */
    private boolean joinPlay;
    private int joinTicks;
    private long seed = 12345L;
    private GameType gameMode;
    private long firstInputNanos;
    private long lastInputNanos;
    private Difficulty difficulty;
    private Path dir;
    private int linesRun;
    private int state;
    private int wait = 40;
    private boolean tooltip;

    public SmokeClient(net.neoforged.bus.api.IEventBus modBus) {
        if (Boolean.getBoolean("headinajar.smoke")) {
            GeckoProbe.register(modBus);
            MachineProbe.register(modBus);
            JarsProbe.register(modBus);
            NeoForge.EVENT_BUS.addListener(this::onTick);
            NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre e) -> LoopProbe.tick());
            NeoForge.EVENT_BUS.addListener(this::onRenderGui);
            NeoForge.EVENT_BUS.addListener(frames::onFrame);
            NeoForge.EVENT_BUS.addListener(Bench::onFrame);
            NeoForge.EVENT_BUS.addListener(Bench::onServerPre);
            NeoForge.EVENT_BUS.addListener(Bench::onServerPost);
            NeoForge.EVENT_BUS.register(Perf.class);
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> Bystander.serverTick());
        }
    }

    private void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (tooltip && mc.player != null) {
            event.getGuiGraphics().renderTooltip(mc.font, mc.player.getMainHandItem(), 40, 40);
        }
    }

    private void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Perf.tick();
        try {
            tick(mc);
            // the report so far is written out every 5 s, so a run that crashes the game still leaves its record
            if (dir != null && state == 2 && ++flushTicks % 100 == 0 && report.size() != flushedLines) {
                try {
                    List<String> copy = new ArrayList<>(report);
                    flushedLines = copy.size();
                    Files.write(dir.resolve("report.txt"), copy);
                } catch (RuntimeException | IOException ignored) {
                    // another thread added a line while copying; the next flush catches up
                }
            }
        } catch (Exception e) {
            LOGGER.error("SMOKE: failed", e);
            report.add("EXCEPTION " + e);
            finish(mc);
        }
    }

    private int flushTicks;
    private int flushedLines;
    private String burstName;
    private int burstLeft;
    private int burstFrame;

    private void tick(Minecraft mc) throws IOException {
        if (state == 2) {
            harness.tick();
            frames.tick();
            MachineProbe.PERF.tick();
            observer.tick(mc);
        }
        if (burstLeft > 0) {
            // one frame every other tick (about 10 fps of game time) while a "burst" runs
            if (mc.level != null && mc.level.getGameTime() % 2 == 0) {
                Screenshot.grab(dir.toFile(), String.format("%s_%03d.png", burstName, burstFrame++), mc.getMainRenderTarget(), m -> {
                });
                burstLeft--;
            }
            return;
        }
        if (--wait > 0) return;
        switch (state) {
            case 0 -> {
                if (!(mc.screen instanceof TitleScreen)) {
                    wait = 20;
                    return;
                }
                String out = System.getProperty("headinajar.smoke.out");
                dir = out != null ? Path.of(out) : mc.gameDirectory.toPath().resolve("smoke-out");
                Files.createDirectories(dir);
                mc.options.pauseOnLostFocus = false;
                checkModels(mc);
                Path file = Path.of(System.getProperty("headinajar.smoke.script", "smoke-script.txt"));
                if (Files.exists(file)) {
                    script.addAll(Files.readAllLines(file));
                }
                directives();
                createWorld(mc);
                state = 1;
                wait = 40;
            }
            case 1 -> {
                if (join != null) {
                    if (joinPlay && mc.level != null && mc.player != null && mc.getConnection() != null) {
                        report.add("join " + join + ": joined, in a world; running the script on the server (" + mc.getConnection().getConnection().getRemoteAddress() + ")");
                        mc.options.pauseOnLostFocus = false;
                        Harness.grab();
                        state = 2;
                        wait = 60;
                        return;
                    }
                    joinTick(mc);
                    return;
                }
                if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
                    wait = 20;
                    return;
                }
                mc.options.pauseOnLostFocus = false;
                Harness.grab();
                report.add("world " + mc.getSingleplayerServer().getWorldData().getLevelName() + ": " + worldMode
                        + ", " + mc.gameMode.getPlayerMode().getName() + ", " + mc.level.getDifficulty().getKey()
                        + ", seed " + mc.getSingleplayerServer().getWorldData().worldGenOptions().seed());
                state = 2;
                wait = 60;
            }
            case 2 -> {
                String line = null;
                while (!script.isEmpty() && (line == null || line.isBlank() || line.startsWith("#") || line.startsWith("@"))) {
                    line = script.poll();
                }
                if (line != null && line.startsWith("gamepad ")) {
                    // This is a local test world. Only the operator's setup script may issue server commands.
                    long now = System.nanoTime();
                    if (firstInputNanos == 0) {
                        firstInputNanos = lastInputNanos = now;
                        report.add("Start " + mc.player.blockPosition() + " commands=" +
                                mc.getSingleplayerServer().getWorldData().isAllowCommands());
                    }
                    Path input = dir.resolve("action");
                    if (Files.isRegularFile(input)) {
                        var commands = Files.readAllLines(input);
                        Files.delete(input);
                        if (commands.equals(List.of("stop"))) {
                            finish(mc);
                            return;
                        }
                        for (String command : commands) {
                            if (command.matches("(press|click|hotbar|jump|sprint|sneak|turn|wait|mouse|at|scroll|type|look)( .+)?|shot input[0-9]+")) {
                                script.addLast(command);
                                if (command.startsWith("shot input")) {
                                    report.add("Batch " + command.substring(5) + " ms=" + frames.elapsedMillis());
                                }
                            }
                        }
                        lastInputNanos = now;
                    }
                    if (now - firstInputNanos >= Long.parseLong(line.substring(8)) * 1_000_000_000L
                            || now - lastInputNanos >= 360_000_000_000L) {
                        report.add("Controller timed out");
                        finish(mc);
                        return;
                    }
                    script.addLast(line);
                    return;
                }
                if (line == null || line.isBlank() || line.startsWith("#") || line.startsWith("@")) {
                    finish(mc);
                    return;
                }
                run(mc, line.strip());
                // the report so far, every 10 lines, so a crash part-way keeps what came before it
                if (++linesRun % 10 == 0 && dir != null) {
                    try {
                        // the server thread adds lines too: write a copy taken while holding the list
                        List<String> copy;
                        synchronized (report) {
                            copy = new ArrayList<>(report);
                        }
                        Files.write(dir.resolve("report.txt"), copy);
                    } catch (IOException | RuntimeException e) {
                        LOGGER.error("SMOKE: partial report", e);
                    }
                }
            }
            default -> {
            }
        }
    }

    private void run(Minecraft mc, String line) throws IOException {
        int harnessWait = harness.run(line, script);
        if (harnessWait >= 0) {
            wait = harnessWait;
            return;
        }
        String[] parts = line.split(" ", 2);
        // commands and setup verbs open an unreported observation window, so their effects are not put on the last input
        if (!java.util.Set.of("wait", "waitchant", "shot", "burst", "report", "inspect", "lookat", "riding", "clienthosts", "seatprobe", "hud", "tooltip", "hitboxes",
                "frames", "perf", "flip", "machdebug", "walk", "rightclick", "bystander", "bench", "legbench", "cmdout", "fpscap", "station", "staffed", "chunkloads", "jcstage", "jctear", "samark", "sapost", "saclerk", "saknown").contains(parts[0])) {
            observer.setup(line);
        }
        switch (parts[0]) {
            case "jcstage", "jchatch", "jccheer", "jctear" -> report.add(JarsProbe.run(mc, parts)); // the jars and the Cradle (0.8.3), until their server sides merge
            case "samark", "sapost", "saclerk", "saknown" -> report.add(SaProbe.run(mc, parts)); // the statues' and the furniture's looks (0.8.4), until their server sides merge
            case "blockout", "bojar", "boclear" -> report.add(Blockout.run(mc, parts)); // rough boards: a blockout model with real jars at its seats (0.8.4 true size)
            case "chunkloads" -> report.add(ChunkWatch.run(parts)); // server chunk loads, and those while staff think
            case "stateids" -> report.add(StateIdProbe.ids(dir, parts)); // this game's block state ids (the 0.8.3 placard join)
            case "stateplan" -> {
                var lines = StateIdProbe.plan(mc, parts); // setblock lines for every placard state and our blocks' end states
                for (int i = lines.size() - 1; i >= 0; i--) script.addFirst(lines.get(i));
            }
            case "stateread" -> report.add(StateIdProbe.read(mc));
            case "restprobe" -> report.add(com.coolfreeze23.headinajar.client.RestBakeProbe.run(mc, parts));
            case "station", "staffed" -> StationProbe.run(mc, parts, report); // the stations' numbers, for the old-world check
            case "card", "chatlift" -> report.add(StaffProbe.run(mc, parts)); // the Personnel File and the chat over the bars
            case "staffbadge", "staffband", "headsize", "staffshake", "headlook", "lanyards",
                 "bowlforboard", "momentforfilm", "lookforboard", "curvesfornotes", "linesforbench", "bowlforbench", "headevents" -> report.add(HeadBoard.run(mc, parts)); // the species board, the staff look, the desk
            case "perf" -> {
                // perf NAME TICKS: frame times over TICKS ticks, no capture; the frame cap is lifted; the script carries on
                String[] args = parts[1].split(" ");
                MachineProbe.PERF.start(report, args[0], Integer.parseInt(args[1]));
                wait = 1;
            }
            case "machdebug" -> {
                // machdebug N: what the kit machines' renderer leaves out (1 contents, 2 everything it draws, 4 sparks
                // and wisps), to measure each part's cost; 0 draws all
                com.coolfreeze23.headinajar.client.MachineRenderers.debugOff = Integer.parseInt(parts[1].trim());
                report.add("machdebug " + parts[1].trim());
                wait = 1;
            }
            case "flip" -> {
                // flip sync|stagger PERIOD X1 Y1 Z1 X2 Y2 Z2, or flip off: cycles lamp_probe blocks on the server
                report.add(MachineProbe.flip(mc.getSingleplayerServer(), parts[1].split(" ")) + " (" + MachineProbe.flipCount() + " blocks before this scan)");
                wait = 2;
            }
            case "frames" -> {
                // frames NAME TICKS: every rendered frame for TICKS ticks, into $SMOKE_FRAMES_DIR; the script carries on
                String[] args = parts[1].split(" ");
                frames.start(args[0], Integer.parseInt(args[1]));
                wait = 1;
            }
            case "bystander" -> {
                // bystander VERB ...: the stand-in second player (Bystander.java); its actions are observed like inputs
                String[] a = line.split("\\s+");
                if (java.util.Set.of("useblock", "useitem", "useentity", "attack", "mine", "sneak", "swing", "button", "key", "drive", "chair", "operate", "form", "close").contains(a[1])) {
                    observer.begin(line, 0, Bystander.position());
                } else {
                    observer.setup(line);
                }
                var server = mc.getSingleplayerServer();
                server.execute(() -> report.add(Bystander.run(server, a)));
                wait = 2;
            }
            case "bench" -> {
                // bench start NAME | bench stop: frame and server tick timing without images (Bench.java)
                String[] a = parts[1].trim().split(" +");
                report.add(a[0].equals("start") ? Bench.start(a.length > 1 ? a[1] : "bench") : Bench.stop(mc));
            }
            case "arraybatch" -> {
                // arraybatch on|off: the Cerebral Array's jars drawn in batches by render type, or each part as drawn (for measuring both)
                com.coolfreeze23.headinajar.client.MachineRenderers3.Array.BATCH = parts[1].trim().equals("on");
                report.add("arraybatch " + com.coolfreeze23.headinajar.client.MachineRenderers3.Array.BATCH);
            }
            case "hopperlean" -> {
                // hopperlean on|off: the Hopper's cheap drawing path (parked machines run nothing), for measuring both
                com.coolfreeze23.headinajar.client.HopperRenderer.LEAN = parts[1].trim().equals("on");
                report.add("hopperlean " + com.coolfreeze23.headinajar.client.HopperRenderer.LEAN);
            }
            case "pivot" -> {
                // pivot on|off: the third-person camera turns about the machine (on) or the pilot's eye (off), for stills of both
                com.coolfreeze23.headinajar.client.PilotClient.PIVOT = parts[1].trim().equals("on");
                report.add("pivot " + com.coolfreeze23.headinajar.client.PilotClient.PIVOT);
            }
            case "aimat" -> {
                // aimat TYPE [DY]: puts the crosshair on the nearest entity whose type id contains TYPE (its middle, or DY
                // above its feet), as a player would by moving the mouse: from the camera, not the player's eye. In
                // Shoulder Surfing's view its own camera is turned (its rotation is the mouse's); run it twice a few ticks
                // apart there, since the camera's place moves as it turns.
                String[] a = parts[1].trim().split(" +");
                net.minecraft.world.entity.Entity best = null;
                for (var e : mc.level.entitiesForRendering()) {
                    if (e == mc.player || e == mc.player.getVehicle()) continue;
                    if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().contains(a[0])) continue;
                    if (best == null || e.distanceToSqr(mc.player) < best.distanceToSqr(mc.player)) best = e;
                }
                if (best == null) {
                    report.add("aimat " + a[0] + " -> none in sight");
                } else {
                    var from = mc.gameRenderer.getMainCamera().getPosition();
                    double ty = best.getY() + (a.length > 1 ? Double.parseDouble(a[1]) : best.getBbHeight() / 2);
                    double dx = best.getX() - from.x, dy = ty - from.y, dz = best.getZ() - from.z;
                    float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                    float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                    String how = "player";
                    try {
                        Class<?> api = Class.forName("com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing");
                        Object ss = api.getMethod("getInstance").invoke(null);
                        if ((boolean) api.getMethod("isShoulderSurfing").invoke(ss)) {
                            Object cam = api.getMethod("getCamera").invoke(ss);
                            cam.getClass().getMethod("setYRot", float.class).invoke(cam, yaw);
                            cam.getClass().getMethod("setXRot", float.class).invoke(cam, pitch);
                            how = "shoulder camera";
                        }
                    } catch (ReflectiveOperationException | LinkageError ignored) {
                        // no Shoulder Surfing: the player's rotation is the camera's
                    }
                    if (how.equals("player")) {
                        mc.player.setYRot(yaw);
                        mc.player.setXRot(pitch);
                    }
                    report.add(String.format(java.util.Locale.ROOT, "aimat %s -> %s by the %s, yaw %.0f pitch %.0f", a[0],
                            BuiltInRegistries.ENTITY_TYPE.getKey(best.getType()), how, yaw, pitch));
                }
            }
            case "parkcache" -> {
                // parkcache on|off: parked frames drawn from geometry kept when they parked, or the ordinary way (for measuring both);
                // noshadow: kept, but under a shader pack casting no shadow (to show that the shadow views see a missing one)
                com.coolfreeze23.headinajar.client.ParkedDraw.ON = !parts[1].trim().equals("off");
                com.coolfreeze23.headinajar.client.ParkedDraw.NO_SHADOW = parts[1].trim().equals("noshadow");
                com.coolfreeze23.headinajar.client.ParkedDraw.MAIN_ONLY = parts[1].trim().equals("mainonly");
                report.add("parkcache " + parts[1].trim());
            }
            case "parkstats" -> report.add(com.coolfreeze23.headinajar.client.ParkedDraw.describe());
            case "parktime" -> report.add(com.coolfreeze23.headinajar.client.ParkedDraw.timing());
            case "irisshaders" -> {
                // irisshaders on|off: the shader pack switched on or off as Iris's own settings screen does (its public API)
                try {
                    Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                    Object config = api.getMethod("getConfig").invoke(api.getMethod("getInstance").invoke(null));
                    Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig").getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, parts[1].trim().equals("on"));
                    report.add("irisshaders " + parts[1].trim());
                } catch (ReflectiveOperationException | LinkageError e) {
                    report.add("irisshaders: no Iris (" + e + ")");
                }
            }
            case "dents" -> {
                // dents: every machine within 32 blocks, the dent stage it shows on each side, its health and remembered blows
                StringBuilder sb = new StringBuilder("dents ->");
                for (var e : mc.level.entitiesForRendering()) {
                    if (e instanceof com.coolfreeze23.headinajar.entity.MechaEntity m && e.distanceTo(mc.player) < 32) {
                        sb.append(" [").append(m.frame().id()).append(": ").append(com.coolfreeze23.headinajar.client.MechaDents.describe(m)).append("]");
                    } else if (e instanceof com.coolfreeze23.headinajar.entity.ShellEntity sh && e.distanceTo(mc.player) < 32) {
                        sb.append(" [").append(sh.kind().name().toLowerCase(java.util.Locale.ROOT)).append(": ").append(com.coolfreeze23.headinajar.client.MechaDents.describe(sh)).append("]");
                    }
                }
                report.add(sb.toString());
            }
            case "facing" -> {
                // facing TYPE: every entity of TYPE within 32 blocks, its yaw, body yaw and head yaw on this client and on the server
                String type = parts[1].trim();
                StringBuilder sb = new StringBuilder("facing " + type + " ->");
                var server = mc.getSingleplayerServer();
                for (var e : mc.level.entitiesForRendering()) {
                    if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().contains(type) || e.distanceTo(mc.player) > 32) continue;
                    sb.append(String.format(java.util.Locale.ROOT, " [%s at %.1f %.1f: client yaw %.1f", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(),
                            e.getX(), e.getZ(), e.getYRot()));
                    if (e instanceof net.minecraft.world.entity.LivingEntity le) sb.append(String.format(java.util.Locale.ROOT, " body %.1f head %.1f", le.yBodyRot, le.yHeadRot));
                    var level = server == null ? null : server.getLevel(mc.level.dimension());
                    var se = level == null ? null : level.getEntity(e.getUUID());
                    if (se != null) {
                        sb.append(String.format(java.util.Locale.ROOT, "; server yaw %.1f", se.getYRot()));
                        if (se instanceof net.minecraft.world.entity.LivingEntity sl) sb.append(String.format(java.util.Locale.ROOT, " body %.1f head %.1f", sl.yBodyRot, sl.yHeadRot));
                    }
                    sb.append("]");
                }
                report.add(sb.toString());
            }
            case "moduleatlas" -> {
                // moduleatlas on|off: module sheets and masks drawn on the block atlas's shared buffers, or each its own (for measuring both)
                com.coolfreeze23.headinajar.client.HopperRenderer.modulesOnAtlas(parts[1].trim().equals("on"));
                report.add("moduleatlas " + parts[1].trim());
            }
            case "moduledefer" -> {
                // moduledefer on|off: modules drawn after the frame in batches, or in the middle of it (for measuring both)
                com.coolfreeze23.headinajar.client.HopperRenderer.deferModules(parts[1].trim().equals("on"));
                report.add("moduledefer " + parts[1].trim());
            }
            case "muzzles" -> {
                // muzzles: for the ridden machine, each arm's muzzle as last drawn and as the rest pose reckons it, which side
                // of the body each is on (+ left), the pilot's held item and how many items hands have drawn
                if (mc.player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity m) {
                    StringBuilder b = new StringBuilder("muzzles " + m.frame().id());
                    double yaw = Math.toRadians(m.yBodyRot);
                    var left = new net.minecraft.world.phys.Vec3(Math.cos(yaw), 0, Math.sin(yaw));
                    for (int side = 0; side < m.frame().slots(com.coolfreeze23.headinajar.mecha.MechaModule.Slot.ARM); side++) {
                        int slot = com.coolfreeze23.headinajar.mecha.ArmAim.slot(m, side);
                        var drawn = m.view.muzzle[slot];
                        var rest = com.coolfreeze23.headinajar.mecha.ArmAim.origin(m, side, 1);
                        b.append(String.format(java.util.Locale.ROOT, "; arm %d %s drawn %s rest side %.2f", side, m.arm(side),
                                drawn == null ? "-" : String.format(java.util.Locale.ROOT, "side %.2f (%.2f from rest)", drawn.subtract(m.position()).dot(left), drawn.distanceTo(rest)),
                                rest.subtract(m.position()).dot(left)));
                    }
                    b.append("; held ").append(mc.player.getMainHandItem()).append(", hand items drawn ").append(com.coolfreeze23.headinajar.client.HopperRenderer.handItemsDrawn());
                    report.add(b.toString());
                } else report.add("muzzles -> not riding a machine");
            }
            case "modulesseen" -> {
                // modulesseen: every module file the animated frames have put at a socket so far, by frame
                var seen = com.coolfreeze23.headinajar.client.HopperRenderer.modulesSeen();
                report.add("modules seen: " + seen.size() + " " + String.join(" ", seen));
            }
            // chuteproof LABEL: the Golden Parachute over this player drawn through the old class and today's, every vertex compared
            case "chuteproof" -> report.add(ChuteProof.run(mc, parts.length > 1 ? parts[1].trim() : ""));
            case "chute" -> {
                // chute: every Golden Parachute this client draws, with its clip and tick; and the piloted Kite's flight clip
                report.add("chute -> " + com.coolfreeze23.headinajar.client.Parachute.describe());
                if (mc.player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity m && m.frame().animated()) {
                    var v = m.view;
                    double now = mc.level.getGameTime();
                    var c = com.coolfreeze23.headinajar.mecha.HopperAnimation.main(m, v, now);
                    var cam = mc.gameRenderer.getMainCamera().getPosition();
                    report.add(String.format("flight camera y %.2f, player y %.2f, kite render y %.2f", cam.y, mc.player.getY(), m.getPosition(1).y));
                    report.add(String.format("flight -> %s, y %.2f, ground %s, vy %.3f, speed %.3f, beat %.2f, roll %.1f, pitch %.1f, held %d, battery %d",
                            c == null ? "none" : c.clip().name(), m.getY(), m.onGround(), v.vy, v.speed, v.flapRate, v.roll, v.pitch, m.heldId(), m.battery()));
                }
            }
            // watch X Y Z YAW PITCH | watch follow DX DY DZ YAW PITCH | watch off: film from outside while the keys drive (Watch.java)
            case "watch" -> report.add(Watch.run(mc, parts[1].trim().split(" +")));
            case "fpscap" -> report.add(Bench.fpsCap(mc, line.trim().split(" +")));
            case "salinecheck" -> {
                var menu = (net.minecraft.world.inventory.RecipeBookMenu<?, ?>) mc.player.containerMenu;
                var recipe = mc.level.getRecipeManager().byKey(HeadInAJar.id("saline_bottle")).orElseThrow();
                var list = new net.minecraft.client.gui.screens.recipebook.RecipeCollection(
                        mc.level.registryAccess(), List.of(recipe));
                var contents = new net.minecraft.world.entity.player.StackedContents();
                mc.player.getInventory().fillStackedContents(contents);
                menu.fillCraftSlotsStackedContents(contents);
                list.canCraft(contents, menu.getGridWidth(), menu.getGridHeight(), mc.player.getRecipeBook());
                var result = menu.getSlot(0).getItem();
                report.add("salinecheck " + parts[1] + " grid=" + menu.getGridWidth()
                        + " known=" + mc.player.getRecipeBook().contains(recipe)
                        + " craftable=" + list.isCraftable(recipe) + " output=" + result);
                if (parts[1].equals("fill")) mc.gameMode.handlePlaceRecipe(menu.containerId, recipe, false);
            }
            case "branchsurvey" -> {
                var server = mc.getSingleplayerServer();
                server.submit(() -> BranchSurvey.run(server.overworld(), report)).join();
            }
            case "branch" -> {
                // A naturally generated office or kiosk, without /place or a preselected structure seed.
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                server.execute(() -> {
                    try {
                        report.add(BranchVisit.visit(server.getPlayerList().getPlayer(uuid), parts[1]));
                    } catch (Exception error) {
                        report.add("EXCEPTION branch " + parts[1] + " " + error);
                    }
                });
                wait = 10;
            }
            case "cmdout" -> {
                // cmdout COMMAND: run a server command (permission 4) and report what it printed
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                String command = parts[1].startsWith("/") ? parts[1].substring(1) : parts[1];
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(uuid);
                    var out = new Bench.Collector();
                    server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withSource(out).withPermission(4), command);
                    report.add("cmdout " + command + " -> " + String.join(" / ", out.lines).replace('\n', ' '));
                });
                wait = 2;
            }
            case "wait" -> wait = Integer.parseInt(parts[1]);
            case "waitchant" -> {
                // waitchant X Y Z LEAD: waits until LEAD ticks before the next strike chant of the clock at X Y Z (a chant
                // falls when the game time plus the clock's packed position is a multiple of Strikes.CHANT_TICKS)
                String[] a = parts[1].trim().split(" +");
                long packed = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2])).asLong();
                long now = mc.getSingleplayerServer().overworld().getGameTime();
                int period = com.coolfreeze23.headinajar.staff.Strikes.CHANT_TICKS, lead = Integer.parseInt(a[3]);
                int until = (int) Math.floorMod(-(now + packed), (long) period) - lead;
                if (until < 1) until += period;
                wait = until;
                report.add("waitchant -> " + until + " ticks");
            }
            // Automated visual sampling, kept separate from all keyboard/mouse walkthroughs.
            case "ponderstage" -> {
                PonderFrame.stage(mc, parts[1], report);
                wait = 3;
            }
            case "pondergrab" -> {
                String[] sample = parts[1].split(" ", 2);
                PonderFrame.check(mc, sample[0]);
                String suffix = sample.length == 1 ? "" : "_" + Integer.parseInt(sample[1]);
                Screenshot.grab(dir.toFile(), "qc_" + sample[0] + suffix + ".png", mc.getMainRenderTarget(), m -> {});
                wait = 1;
            }
            case "shot" -> {
                Screenshot.grab(dir.toFile(), parts[1] + ".png", mc.getMainRenderTarget(), m -> {
                });
                wait = 5;
            }
            case "burst" -> {
                // "burst NAME FRAMES": NAME_000.png ... at about 10 fps, for GIFs
                String[] args = parts[1].split(" ");
                burstName = args[0];
                burstLeft = Integer.parseInt(args[1]);
                burstFrame = 0;
                wait = 1;
            }
            case "walk" -> {
                if (parts[1].trim().equals("1")) observer.begin(line, 0);
                mc.options.keyUp.setDown(parts[1].trim().equals("1"));
            }
            case "hud" -> mc.options.hideGui = !parts[1].equals("on");
            case "fitvariant" -> {
                // fitvariant SPECIES shell|mouth: the client option "Host fittings" for a species, as the options screen sets it
                String[] a = parts[1].trim().split(" +");
                @SuppressWarnings("unchecked")
                var value = (net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<com.coolfreeze23.headinajar.Config.NautilusFitting>)
                        com.coolfreeze23.headinajar.Config.CLIENT_SPEC.getValues().get(java.util.List.of("hostFit", a[0]));
                value.set(com.coolfreeze23.headinajar.Config.NautilusFitting.valueOf(a[1].toUpperCase(java.util.Locale.ROOT)));
                com.coolfreeze23.headinajar.client.hostfit.HostFit.choose();
                report.add("fitvariant " + a[0] + " -> " + com.coolfreeze23.headinajar.Config.hostFitVariant(a[0]));
            }
            case "clienthosts" -> {
                for (var e : mc.level.entitiesForRendering()) {
                    if (e instanceof net.minecraft.world.entity.Mob) report.add("client " + e.getType().toShortString() + " host=" + com.coolfreeze23.headinajar.host.Hosts.isHost(e)
                            + " model=" + (mc.getEntityRenderDispatcher().getRenderer(e) instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> r ? r.getModel().getClass().getSimpleName() : "-"));
                }
            }
            case "subtitles" -> {
                // subtitles [clear]: the subtitle log (every sound started near the player since the last clear, with the
                // subtitle the game shows for it); "UNKNOWN EVENT" is a sound that would play nothing
                if (parts.length > 1 && parts[1].trim().equals("clear")) Observer.HEARD.clear();
                else {
                    report.add("subtitles -> " + Observer.HEARD.size() + " sounds");
                    Observer.HEARD.forEach((k, n) -> report.add("  SUBTITLE " + k + (n > 1 ? " x" + n : "")));
                }
            }
            case "loopprobe" -> {
                // loopprobe KINDS TICKS: a room's machine loops asked of the real loop player for TICKS ticks (LoopProbe)
                String[] a = parts[1].trim().split(" ");
                LoopProbe.start(Integer.parseInt(a[0]), Integer.parseInt(a[1]));
                report.add("loopprobe -> " + a[0] + " kinds in a ring, ten Centrifuges together, for " + a[1] + " ticks");
            }
            case "loops" -> report.add("loops -> " + com.coolfreeze23.headinajar.client.fx.SoundLoops.playing() + " playing, "
                    + com.coolfreeze23.headinajar.client.fx.SoundLoops.audible() + " heard (at most " + com.coolfreeze23.headinajar.client.fx.SoundLoops.MAX_AUDIBLE + ")");
            case "hostcopy" -> {
                // hostcopy: the client's own copy of the host files (what a client of a dedicated server steers by)
                try {
                    var f = com.coolfreeze23.headinajar.host.Hosts.class.getDeclaredField("clientDefinitions");
                    f.setAccessible(true);
                    var copy = (java.util.Map<?, ?>) f.get(null);
                    var ghast = copy.get(net.minecraft.resources.ResourceLocation.parse("minecraft:ghast"));
                    report.add("hostcopy -> " + copy.size() + " files on the client" + (ghast instanceof com.coolfreeze23.headinajar.host.HostDefinition d
                            ? ", ghast flight " + d.has("flight") : ", no ghast"));
                } catch (ReflectiveOperationException e) {
                    report.add("hostcopy -> " + e);
                }
            }
            case "camlog" -> {
                // camlog NAME TICKS: every frame's camera kick and field-of-view pull from the effect kit
                String[] args = parts[1].split(" ");
                Perf.camlog(args[0], Integer.parseInt(args[1]), report::add);
            }
            case "emfhost" -> report.add("emfhost -> " + com.coolfreeze23.headinajar.compat.EmfCompat.lastHost + "; " + com.coolfreeze23.headinajar.client.body.HostFx.counts());
            case "fxstate" -> report.add("fxstate " + (parts.length > 1 ? parts[1] : "") + " -> tethers " + com.coolfreeze23.headinajar.client.fx.TetherFx.live()
                    + ", loops " + com.coolfreeze23.headinajar.client.fx.SoundLoops.playing() + ", memos " + java.util.Arrays.toString(com.coolfreeze23.headinajar.client.fx.FxManager.HANDLED)
                    + ", beams drawn/asked " + com.coolfreeze23.headinajar.client.fx.Beams.counts() + ", trauma " + com.coolfreeze23.headinajar.client.fx.CameraDesk.trauma() + ", particles " + mc.particleEngine.countParticles());
            case "view" -> mc.options.setCameraType(net.minecraft.client.CameraType.values()[Integer.parseInt(parts[1])]);
            case "guiscale" -> {
                // guiscale N: the GUI scale option (0 = auto), applied at once as the options screen does
                mc.options.guiScale().set(Integer.parseInt(parts[1].trim()));
                mc.resizeDisplay();
                report.add("guiscale " + parts[1].trim() + " -> " + mc.getWindow().getGuiScaledWidth() + "x" + mc.getWindow().getGuiScaledHeight());
            }
            case "lang" -> {
                // lang CODE: switch the game's language (en_us, pt_br, ...) and reload the translations only;
                // lang CODE full: reload every resource, as the language screen does (textures drawn per language too)
                String[] lang = parts[1].trim().split("\\s+");
                mc.options.languageCode = lang[0];
                mc.getLanguageManager().setSelected(lang[0]);
                if (lang.length > 1 && lang[1].equals("full")) {
                    mc.reloadResourcePacks();
                    wait = 200;
                } else {
                    mc.getLanguageManager().onResourceManagerReload(mc.getResourceManager());
                    wait = 5;
                }
                // chat lays each line out once, as it arrives: lay the lines already there out again in the new language,
                // as a client started in that language would have shown them
                mc.gui.getChat().rescaleChat();
                report.add("lang -> " + mc.getLanguageManager().getSelected());
            }
            case "clientcfg" -> {
                // clientcfg photosensitive|geneQuirks true|false: sets the mod's client option (as its config screen does)
                String[] a = parts[1].trim().split(" ");
                var value = switch (a[0]) {
                    case "photosensitive" -> com.coolfreeze23.headinajar.Config.PHOTOSENSITIVE;
                    case "geneQuirks" -> com.coolfreeze23.headinajar.Config.GENE_QUIRKS;
                    default -> null;
                };
                if (value != null) value.set(Boolean.parseBoolean(a[1]));
                report.add("clientcfg " + parts[1].trim() + " -> " + (value == null ? "unknown" : value.get()));
            }
            case "servercfg" -> {
                // servercfg lanceUnseatsHosts true|false: sets the mod's server option (setup, as an operator editing the file)
                String[] a = parts[1].trim().split(" ");
                var value = switch (a[0]) {
                    case "lanceUnseatsHosts" -> com.coolfreeze23.headinajar.Config.LANCE_UNSEATS_HOSTS;
                    default -> null;
                };
                if (value != null) value.set(Boolean.parseBoolean(a[1]));
                report.add("servercfg " + parts[1].trim() + " -> " + (value == null ? "unknown" : value.get()));
            }
            case "report" -> report.add(parts[1]);
            // legbench N FRAMES: the Spider Walker's leg code timed on this client (LegBench.java)
            case "legbench" -> report.add(LegBench.run(mc, parts.length > 1 ? parts[1].trim().split(" +") : new String[0]));
            // seatprobe ID,ID,...: renders each body with and without its head into a recorder and reports, in blocks from its
            // feet (facing +Z): where the head was (centre x/z, lowest y) and the top of the body under a jar placed there
            case "seatprobe" -> {
                for (String id : parts[1].split(",")) report.add("seat " + id + " " + seatProbe(mc, id));
            }
            // a real right-click, through the key binding, exactly as a player's mouse does it
            case "rightclick" -> {
                observer.begin(line, 0);
                net.minecraft.client.KeyMapping.click(mc.options.keyUse.getKey());
            }
            case "riding" -> report.add("riding " + parts[1] + " -> " + (mc.player.getVehicle() == null ? "nothing"
                    : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mc.player.getVehicle().getType()))
                    + " form=" + mc.player.getData(com.coolfreeze23.headinajar.registry.ModRegistry.JAR_STATE).form()
                    + (mc.player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity v ? String.format(java.util.Locale.ROOT,
                    " jarY-hostY=%.3f seatY=%.3f height=%.2f", mc.player.getY() - v.getY(),
                    com.coolfreeze23.headinajar.host.HostControl.ridingPosition(v).y - v.getY(), mc.player.getBbHeight()) : ""));
            case "screen" -> mc.setScreen(switch (parts[1]) {
                case "pause" -> new net.minecraft.client.gui.screens.PauseScreen(true);
                default -> null;
            });
            case "tooltip" -> tooltip = parts[1].equals("on");
            case "hitboxes" -> mc.getEntityRenderDispatcher().setRenderHitBoxes(parts[1].equals("on"));
            case "closegui" -> mc.player.closeContainer();
            case "inventory" -> mc.setScreen(new InventoryScreen(mc.player));
            case "use" -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            case "look" -> {
                // look YAW PITCH; in Shoulder Surfing's view its own camera is turned too (a coupled camera gives the
                // player its rotation every tick, so turning only the player would be undone)
                String[] a = parts[1].split(" ");
                mc.player.setYRot(Float.parseFloat(a[0]));
                mc.player.setXRot(Float.parseFloat(a[1]));
                try {
                    Class<?> api = Class.forName("com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing");
                    Object ss = api.getMethod("getInstance").invoke(null);
                    if ((boolean) api.getMethod("isShoulderSurfing").invoke(ss)) {
                        Object cam = api.getMethod("getCamera").invoke(ss);
                        cam.getClass().getMethod("setYRot", float.class).invoke(cam, Float.parseFloat(a[0]));
                        cam.getClass().getMethod("setXRot", float.class).invoke(cam, Float.parseFloat(a[1]));
                    }
                } catch (ReflectiveOperationException | LinkageError ignored) {
                    // no Shoulder Surfing: the player's rotation is the camera's
                }
            }
            case "inspect" -> {
                // inspect block X Y Z | inspect me | inspect near TYPE R: reads the server's world into the report; changes nothing
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                String[] a = parts[1].trim().split(" +");
                if (a[0].equals("aim")) {
                    // inspect aim: what the client's crosshair is on now (block, entity or nothing), from the client's hit result
                    report.add("inspect aim -> " + aimText(mc));
                    wait = 1;
                    return;
                }
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(uuid);
                    var level = player.serverLevel();
                    switch (a[0]) {
                        case "block" -> {
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                            var be = level.getBlockEntity(pos);
                            String nbt = be == null ? "-" : be.saveWithoutMetadata(level.registryAccess()).toString();
                            if (nbt.length() > 1500) nbt = nbt.substring(0, 1500) + "...";
                            report.add("inspect block " + a[1] + " " + a[2] + " " + a[3] + " -> " + level.getBlockState(pos) + " " + nbt);
                        }
                        case "me" -> {
                            var st = FormActions.state(player);
                            StringBuilder sb = new StringBuilder("inspect me -> ");
                            sb.append(String.format(java.util.Locale.ROOT, "pos %.1f %.1f %.1f, health %.1f, food %d, ", player.getX(), player.getY(), player.getZ(), player.getHealth(), player.getFoodData().getFoodLevel()));
                            sb.append("vehicle ").append(player.getVehicle() == null ? "-" : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(player.getVehicle().getType()));
                            sb.append(", form ").append(st.form()).append(st.compact() ? " (compact)" : "");
                            sb.append(", charge ").append(st.charge()).append("/").append(st.chargeCapacity());
                            sb.append(", saline ").append(st.saline()).append("/").append(st.maxSaline());
                            sb.append(", integrity ").append(st.integrity()).append("/").append(st.maxIntegrity());
                            sb.append(", link ").append(st.quality()).append("% ").append(String.format(java.util.Locale.ROOT, "%.1f", st.headDistance())).append("m");
                            sb.append(", carrying head ").append(st.carryingHead());
                            sb.append(", modules [");
                            for (int i = 0; i < st.slots(); i++) sb.append(i == 0 ? "" : ",").append(Harness.stackName(st.module(i)));
                            sb.append("], goggles ").append(Harness.stackName(st.goggles())).append(", collar ").append(Harness.stackName(st.collar()));
                            sb.append(", inventory:");
                            var inv = player.getInventory();
                            for (int i = 0; i < inv.getContainerSize(); i++) {
                                var it = inv.getItem(i);
                                if (!it.isEmpty()) sb.append(" ").append(i).append("=").append(Harness.stackName(it).replace("minecraft:", "")).append("x").append(it.getCount());
                            }
                            report.add(sb.toString());
                        }
                        case "near" -> {
                            double r = a.length > 2 ? Double.parseDouble(a[2]) : 16;
                            StringBuilder sb = new StringBuilder("inspect near " + a[1] + " -> ");
                            int n = 0;
                            for (var e : level.getEntities(player, player.getBoundingBox().inflate(r))) {
                                String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();
                                if (!a[1].equals("all") && !id.contains(a[1])) continue;
                                sb.append(String.format(java.util.Locale.ROOT, "%s %s at %.1f %.1f %.1f", n++ == 0 ? "" : ";", id, e.getX(), e.getY(), e.getZ()));
                                if (e instanceof net.minecraft.world.entity.LivingEntity le) sb.append(String.format(java.util.Locale.ROOT, " hp %.1f/%.1f", le.getHealth(), le.getMaxHealth()));
                                if (e.hasCustomName()) sb.append(" \"").append(e.getCustomName().getString()).append("\"");
                                if (e.getVehicle() != null) sb.append(" riding ").append(e.getVehicle().getType().toShortString());
                                if (e instanceof com.coolfreeze23.headinajar.entity.MechaEntity me) sb.append(" battery ").append(me.battery());
                                if (e instanceof net.minecraft.world.entity.Mob mob && mob.isLeashed()) sb.append(" leashed");
                                if (e.isNoGravity()) sb.append(" NoGravity");
                                if (e.onGround()) sb.append(" on ground");
                                if (e instanceof net.minecraft.world.entity.item.ItemEntity ie) sb.append(" item ").append(Harness.stackName(ie.getItem())).append("x").append(ie.getItem().getCount());
                            }
                            report.add(sb.append(n == 0 ? "none" : "").toString());
                        }
                        case "blocks" -> {
                            // inspect blocks ID X1 Y1 Z1 X2 Y2 Z2: where in the box the block ID is (at most 20 listed)
                            var from = new net.minecraft.core.BlockPos(Integer.parseInt(a[2]), Integer.parseInt(a[3]), Integer.parseInt(a[4]));
                            var to = new net.minecraft.core.BlockPos(Integer.parseInt(a[5]), Integer.parseInt(a[6]), Integer.parseInt(a[7]));
                            StringBuilder sb = new StringBuilder("inspect blocks " + a[1] + " -> ");
                            int n = 0;
                            for (var pos : net.minecraft.core.BlockPos.betweenClosed(from, to)) {
                                if (!BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString().contains(a[1])) continue;
                                if (n++ < 20) sb.append(n == 1 ? "" : "; ").append(pos.toShortString());
                            }
                            report.add(sb.append(n == 0 ? "none" : " (" + n + " in all)").toString());
                        }
                        case "entity" -> {
                            // inspect entity TYPE X Y Z [R]: the nearest entity of TYPE within R (default 2) of X Y Z, with its saved data
                            var at = new net.minecraft.world.phys.Vec3(Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]));
                            double r = a.length > 5 ? Double.parseDouble(a[5]) : 2;
                            net.minecraft.world.entity.Entity best = null;
                            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(at, at).inflate(r))) {
                                if (!a[1].equals("all") && !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().contains(a[1])) continue;
                                if (best == null || e.position().distanceToSqr(at) < best.position().distanceToSqr(at)) best = e;
                            }
                            if (best == null) {
                                report.add("inspect entity " + a[1] + " " + a[2] + " " + a[3] + " " + a[4] + " -> none");
                            } else {
                                var tag = new net.minecraft.nbt.CompoundTag();
                                best.saveWithoutId(tag);
                                for (String k : new String[]{"Pos", "Motion", "Rotation", "FallDistance", "Fire", "Air", "OnGround", "PortalCooldown", "UUID", "HurtTime", "HurtByTimestamp", "DeathTime", "FallFlying", "AbsorptionAmount", "Brain", "attributes"}) tag.remove(k);
                                String nbt = tag.toString();
                                if (nbt.length() > 1500) nbt = nbt.substring(0, 1500) + "...";
                                report.add(String.format(java.util.Locale.ROOT, "inspect entity %s %s %s %s -> %s at %.1f %.1f %.1f%s %s", a[1], a[2], a[3], a[4],
                                        net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(best.getType()), best.getX(), best.getY(), best.getZ(),
                                        best instanceof net.minecraft.world.entity.LivingEntity le ? String.format(java.util.Locale.ROOT, " hp %.1f/%.1f", le.getHealth(), le.getMaxHealth()) : "",
                                        nbt));
                            }
                        }
                        default -> report.add("inspect " + a[0] + " -> unknown (block X Y Z, blocks ID box, me, near TYPE R, entity TYPE X Y Z R, aim)");
                    }
                });
                wait = 2;
            }
            case "lookpos" -> {
                // lookpos X Y Z: setup aim, like look: turns the view to a point, from the player's real eye position
                String[] a = parts[1].trim().split(" +");
                var eye = mc.player.getEyePosition();
                double dx = Double.parseDouble(a[0]) - eye.x, dy = Double.parseDouble(a[1]) - eye.y, dz = Double.parseDouble(a[2]) - eye.z;
                float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                mc.player.setYRot(yaw);
                mc.player.setXRot(pitch);
                mc.player.setYHeadRot(yaw);
                report.add(String.format(java.util.Locale.ROOT, "lookpos -> eye %.2f %.2f %.2f, yaw %.1f pitch %.1f", eye.x, eye.y, eye.z, yaw, pitch));
            }
            case "lookat" -> {
                // lookat TYPE [DY]: turn the view (setup, like look) to the nearest entity whose type id contains TYPE,
                // aiming at its middle (or DY blocks above its feet)
                String[] a = parts[1].trim().split(" +");
                net.minecraft.world.entity.Entity best = null;
                for (var e : mc.level.entitiesForRendering()) {
                    if (e == mc.player || e == mc.player.getVehicle()) continue;
                    if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().contains(a[0])) continue;
                    if (best == null || e.distanceToSqr(mc.player) < best.distanceToSqr(mc.player)) best = e;
                }
                if (best == null) {
                    report.add("lookat " + a[0] + " -> none in sight");
                } else {
                    var eye = mc.player.getEyePosition();
                    double ty = best.getY() + (a.length > 1 ? Double.parseDouble(a[1]) : best.getBbHeight() / 2);
                    double dx = best.getX() - eye.x, dy = ty - eye.y, dz = best.getZ() - eye.z;
                    float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                    float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                    mc.player.setYRot(yaw);
                    mc.player.setXRot(pitch);
                    report.add(String.format(java.util.Locale.ROOT, "lookat %s -> %s at %.1f blocks, yaw %.0f pitch %.0f", a[0],
                            BuiltInRegistries.ENTITY_TYPE.getKey(best.getType()), Math.sqrt(dx * dx + dy * dy + dz * dz), yaw, pitch));
                }
            }
            case "book" -> {
                if (mc.screen instanceof AbstractFurnaceScreen<?> furnace) {
                    furnace.recipeBookComponent.toggleVisibility();
                    furnace.resize(mc, furnace.width, furnace.height);
                }
            }
            case "jar", "jar5", "body", "grab", "tkgrab", "dock", "cradlehead", "mastroute", "jam", "locker", "throw", "fit", "charge", "sign", "swap", "separate", "pickup", "chair", "hostify", "mount", "sync", "jarhead", "mecha", "gantry", "arms", "lab", "genes", "headblock", "pilotgenes", "drive", "compact", "vitals", "headvitals", "refit", "library", "cassette", "file", "pick", "fileraw", "sob", "fleecegrown", "secondee", "secondmentforwalk", "teamleadforpromotion", "gradeforstrike", "gradeforbadge", "tasksforreview", "stafffile", "strikeprobe", "gradeforcheck", "strikeforcheck", "grievanceforcheck", "memos", "boardvote", "blockevent", "odds", "headfile", "ghastleash", "ghastjingle", "ghastwage", "ghastcargo", "golemcargo", "golemfx", "grievanceend", "patina" -> {
                // jar | jar5 (take the head off) | body (put it back on the nearest own body) | fit MODULE,MODULE | charge N | grab | throw
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(uuid);
                    var state = FormActions.state(player);
                    switch (parts[0]) {
                        case "jar" -> report.add("jar -> " + FormActions.detach(player, 3));
                        case "compact" -> {
                            // compact 1|0: put the head in a Compact Jar, or back in a wide one
                            state.setCompact(parts[1].equals("1"));
                            player.refreshDimensions();
                            com.coolfreeze23.headinajar.network.Network.sync(player);
                        }
                        case "jar5" -> report.add("jar5 -> " + FormActions.detach(player, 5));
                        case "body" -> {
                            var bodies = player.serverLevel().getEntitiesOfClass(com.coolfreeze23.headinajar.entity.HeadlessBody.class, player.getBoundingBox().inflate(16));
                            report.add("body -> " + (!bodies.isEmpty() && FormActions.reattach(player, bodies.get(0))));
                        }
                        case "fit" -> {
                            String[] names = parts[1].split(",");
                            for (int i = 0; i < names.length; i++) {
                                state.setModule(i, new ItemStack(ModRegistry.module(ModuleType.valueOf(names[i].trim().toUpperCase(java.util.Locale.ROOT)))));
                            }
                        }
                        case "charge" -> state.setCharge(Integer.parseInt(parts[1]));
                        case "vitals" -> {
                            // vitals SALINE% CHARGE% GLASS%: this player's jar, for films of what the jar shows
                            String[] v = parts[1].split(" ");
                            state.setSaline(state.maxSaline() * Integer.parseInt(v[0]) / 100);
                            state.setCharge(state.chargeCapacity() * Integer.parseInt(v[1]) / 100);
                            state.setIntegrity(state.maxIntegrity() * Integer.parseInt(v[2]) / 100);
                            com.coolfreeze23.headinajar.network.Network.sync(player);
                            report.add("vitals -> saline " + state.saline() + ", charge " + state.charge() + ", glass " + state.integrity());
                        }
                        case "headvitals" -> {
                            // headvitals SALINE% CHARGE% GLASS% [RISING]: the nearest placed head with no owner online
                            String[] v = parts[1].split(" ");
                            var heads = player.serverLevel().getEntitiesOfClass(com.coolfreeze23.headinajar.entity.HeadJarEntity.class, player.getBoundingBox().inflate(24));
                            heads.sort(java.util.Comparator.comparingDouble(h -> h.distanceToSqr(player)));
                            if (heads.isEmpty()) report.add("headvitals -> no placed head");
                            else {
                                heads.get(0).showVitalsForFilm(Integer.parseInt(v[0]) | Integer.parseInt(v[1]) << 7 | Integer.parseInt(v[2]) << 14 | (v.length > 3 ? 1 << 21 : 0));
                                report.add("headvitals -> " + heads.get(0).position());
                            }
                        }
                        case "grab", "tkgrab" -> report.add("grab -> " + Telekinesis.grab(player, state));
                        case "throw" -> Telekinesis.throwHeld(player, state);
                        case "swap" -> report.add("swap -> " + (state.form() == com.coolfreeze23.headinajar.form.Form.LINKED
                                ? FormActions.linkedToJar(player) : FormActions.jarToLinked(player)));
                        case "separate" -> report.add("separate -> " + FormActions.separate(player, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()),
                                // separate [GOGGLES]: another pair by item id (relay_goggles_mk2, quantum_goggles, ...)
                                parts.length > 1 ? new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                        net.minecraft.resources.ResourceLocation.parse(parts[1].contains(":") ? parts[1].trim() : "headinajar:" + parts[1].trim())))
                                        : new ItemStack(ModRegistry.RELAY_GOGGLES.get()), new ItemStack(ModRegistry.COLLAR_CAM.get()),
                                player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(1.5)), null));
                        case "pickup" -> {
                            var heads = player.serverLevel().getEntitiesOfClass(com.coolfreeze23.headinajar.entity.HeadJarEntity.class, player.getBoundingBox().inflate(8));
                            report.add("pickup -> " + (!heads.isEmpty() && FormActions.pickUpHead(player, heads.get(0))));
                        }
                        case "hostify", "jarhead" -> {
                            // hostify ENTITY X Y Z: spawn a mob there and saw it into a host; jarhead ENTITY X Y Z [reinforced]: saw off its head into a placed jar
                            String[] a = parts[1].split(" ");
                            var type = net.minecraft.world.entity.EntityType.byString(a[0]).orElseThrow();
                            var at = new net.minecraft.core.BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                            var mob = (net.minecraft.world.entity.Mob) type.spawn(player.serverLevel(), at, net.minecraft.world.entity.MobSpawnType.COMMAND);
                            if (mob instanceof net.minecraft.world.entity.npc.Villager v) {
                                v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN));
                                v.getOffers();
                            }
                            mob.setYRot(180);
                            mob.setYBodyRot(180);
                            mob.setHealth(1);
                            if (parts[0].equals("jarhead")) player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(a.length > 4 && a[4].equals("reinforced") ? ModRegistry.REINFORCED_JAR.get() : ModRegistry.LIFE_SUPPORT_JAR.get()));
                            var result = com.coolfreeze23.headinajar.item.SurgicalSawItem.saw(player, new ItemStack(ModRegistry.SURGICAL_SAW.get()), mob,
                                    net.minecraft.world.InteractionHand.MAIN_HAND);
                            report.add(parts[0] + " " + a[0] + " -> " + result);
                            if (parts[0].equals("jarhead")) {
                                for (var stack : player.getInventory().items) {
                                    if (stack.is(ModRegistry.JARRED_HEAD.get())) {
                                        player.serverLevel().setBlockAndUpdate(at, ModRegistry.JARRED_HEAD_BLOCK.get().defaultBlockState()
                                                .setValue(com.coolfreeze23.headinajar.block.JarredHeadBlock.FACING, net.minecraft.core.Direction.NORTH));
                                        if (player.serverLevel().getBlockEntity(at) instanceof com.coolfreeze23.headinajar.block.JarredHeadBlockEntity head) {
                                            head.load(stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag());
                                            head.setChanged();
                                            player.serverLevel().sendBlockUpdated(at, head.getBlockState(), head.getBlockState(), 3);
                                        }
                                        stack.shrink(1);
                                        break;
                                    }
                                }
                            }
                        }
                        case "mecha" -> {
                            // mecha FRAME X Y Z module,module,...: a fitted mecha owned by the player, battery full
                            // (module@N: that module with its Gantry slider at N, e.g. drill@20 for a low-torque Drill)
                            String[] a = parts[1].split(" ");
                            var frame = com.coolfreeze23.headinajar.mecha.MechaFrame.valueOf(a[0].toUpperCase(java.util.Locale.ROOT));
                            var m = ModRegistry.mechaType(frame).create(player.serverLevel());
                            java.util.List<ItemStack> slots = new java.util.ArrayList<>();
                            for (int i = 0; i < frame.totalSlots(); i++) slots.add(ItemStack.EMPTY);
                            for (String spec : a.length < 5 || a[4].equals("-") ? new String[0] : a[4].split(",")) {
                                String name = spec.contains("@") ? spec.substring(0, spec.indexOf('@')) : spec;
                                var type = com.coolfreeze23.headinajar.mecha.MechaModule.valueOf(name.toUpperCase(java.util.Locale.ROOT));
                                int first = frame.firstIndex(type.slot);
                                for (int i = first; i < first + frame.slots(type.slot); i++) {
                                    if (slots.get(i).isEmpty()) {
                                        ItemStack module = new ItemStack(ModRegistry.mechaModule(type));
                                        if (spec.contains("@")) com.coolfreeze23.headinajar.item.MechaModuleItem.setSlider(module, Integer.parseInt(spec.substring(spec.indexOf('@') + 1)));
                                        slots.set(i, module);
                                        break;
                                    }
                                }
                            }
                            m.setModules(slots);
                            m.setOwner(player.getUUID());
                            m.setBattery(m.batteryCapacity());
                            m.moveTo(Double.parseDouble(a[1]) + 0.5, Double.parseDouble(a[2]), Double.parseDouble(a[3]) + 0.5, 180, 0);
                            // facing north as the Assembly Gantry sets a new machine: body and head with it, not only the yaw
                            m.setYBodyRot(180);
                            m.setYHeadRot(180);
                            player.serverLevel().addFreshEntity(m);
                        }
                        case "refit" -> {
                            // refit module,module,...|-: the nearest machine (16 blocks) given these modules, as the Assembly Gantry sets a machine's slots
                            var machines = player.serverLevel().getEntitiesOfClass(com.coolfreeze23.headinajar.entity.MechaEntity.class, player.getBoundingBox().inflate(16));
                            machines.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(player)));
                            if (machines.isEmpty()) {
                                report.add("refit -> no machine within 16 blocks");
                            } else {
                                var m = machines.get(0);
                                var frame = m.frame();
                                java.util.List<ItemStack> slots = new java.util.ArrayList<>();
                                for (int i = 0; i < frame.totalSlots(); i++) slots.add(ItemStack.EMPTY);
                                for (String name : parts[1].trim().equals("-") ? new String[0] : parts[1].trim().split(",")) {
                                    var type = com.coolfreeze23.headinajar.mecha.MechaModule.valueOf(name.toUpperCase(java.util.Locale.ROOT));
                                    int first = frame.firstIndex(type.slot);
                                    for (int i = first; i < first + frame.slots(type.slot); i++) {
                                        if (slots.get(i).isEmpty()) {
                                            slots.set(i, new ItemStack(ModRegistry.mechaModule(type)));
                                            break;
                                        }
                                    }
                                }
                                m.setModules(slots);
                                report.add("refit " + frame.id() + " -> " + parts[1].trim());
                            }
                        }
                        case "lab" -> {
                            // stocks every lab machine within 10 blocks, and fills the player's gene library
                            String key = com.coolfreeze23.headinajar.genetics.GeneArchive.key(player);
                            var archive = com.coolfreeze23.headinajar.genetics.GeneArchive.get(server);
                            archive.add(key, com.coolfreeze23.headinajar.genetics.Gene.SPIDER_CLIMB, 100);
                            archive.add(key, com.coolfreeze23.headinajar.genetics.Gene.VENOM_SAC, 45);
                            archive.add(key, com.coolfreeze23.headinajar.genetics.Gene.ECHOLOCATION, 70);
                            archive.add(key, com.coolfreeze23.headinajar.genetics.Gene.ENDER_BLINK, 100);
                            archive.add(key, com.coolfreeze23.headinajar.genetics.Gene.GILLS, 18);
                            var base = player.blockPosition();
                            for (var pos : net.minecraft.core.BlockPos.betweenClosed(base.offset(-10, -3, -10), base.offset(10, 3, 10))) {
                                var be = player.serverLevel().getBlockEntity(pos);
                                if (be instanceof com.coolfreeze23.headinajar.block.LabMachine lab) lab.energy().set(lab.energy().getMaxEnergyStored());
                                if (be instanceof com.coolfreeze23.headinajar.block.LabMachines.Centrifuge c) {
                                    c.items().setStackInSlot(0, com.coolfreeze23.headinajar.item.GeneticsItems.sample(ModRegistry.BLOOD_SAMPLE.get(),
                                            net.minecraft.world.entity.EntityType.CAVE_SPIDER, 82));
                                } else if (be instanceof com.coolfreeze23.headinajar.block.LabMachines.Sequencer q) {
                                    q.items().setStackInSlot(0, com.coolfreeze23.headinajar.item.GeneticsItems.sample(ModRegistry.DNA_FRACTION.get(),
                                            net.minecraft.world.entity.EntityType.CAVE_SPIDER, 82));
                                } else if (be instanceof com.coolfreeze23.headinajar.block.LabMachines.Splicer sp) {
                                    sp.pick(player, 0, com.coolfreeze23.headinajar.genetics.Gene.SPIDER_CLIMB);
                                    sp.pick(player, 1, com.coolfreeze23.headinajar.genetics.Gene.VENOM_SAC);
                                    sp.items().setStackInSlot(0, new ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD));
                                    sp.items().setStackInSlot(1, new ItemStack(ModRegistry.BIO_GEL.get(), 4));
                                    sp.items().setStackInSlot(2, new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE, 4));
                                } else if (be instanceof com.coolfreeze23.headinajar.block.LabMachines.InjectionRig rig) {
                                    ItemStack cassette = new ItemStack(ModRegistry.SERUM_CASSETTE.get());
                                    new com.coolfreeze23.headinajar.genetics.Serum(java.util.List.of(new com.coolfreeze23.headinajar.genetics.Serum.Entry(
                                            com.coolfreeze23.headinajar.genetics.Gene.CAT_EYES, 1f)), 85).writeTo(cassette);
                                    rig.items().setStackInSlot(0, cassette);
                                }
                                if (be != null) be.setChanged();
                            }
                            com.coolfreeze23.headinajar.network.Network.syncArchive(player);
                            report.add("lab stocked");
                        }
                        case "genes" -> {
                            // genes TARGET GENE,GENE: TARGET is "me", "mecha" (the one ridden) or "bystander"; one full-strength serum per gene
                            String[] a = parts[1].split(" ");
                            net.minecraft.world.entity.LivingEntity target = a[0].equals("me") ? player : a[0].equals("bystander") ? server.getPlayerList().getPlayerByName("Bystander")
                                    : (net.minecraft.world.entity.LivingEntity) player.getVehicle();
                            var set = target.getData(ModRegistry.GENES);
                            set.clear();
                            for (String name : a.length > 1 ? a[1].split(",") : new String[0]) {
                                set.serums.add(new com.coolfreeze23.headinajar.genetics.Serum(java.util.List.of(new com.coolfreeze23.headinajar.genetics.Serum.Entry(
                                        com.coolfreeze23.headinajar.genetics.Gene.valueOf(name.trim().toUpperCase(java.util.Locale.ROOT)), 1f)), 100));
                            }
                            set.changed();
                            com.coolfreeze23.headinajar.network.Network.syncGenes(target);
                            report.add("genes " + a[0] + " -> " + set.strengths().keySet());
                        }
                        case "patina" -> {
                            // patina TARGET TICKS: sets Patina's unhurt time (a level each in-game day) on "me" or "bystander", as if
                            // that long had passed unhurt (a level takes 24,000 ticks of real play); the client hears it as the game sends it
                            String[] a = parts[1].split(" ");
                            net.minecraft.world.entity.LivingEntity target = a[0].equals("bystander") ? server.getPlayerList().getPlayerByName("Bystander") : player;
                            var set = target.getData(ModRegistry.GENES);
                            set.patina = Integer.parseInt(a[1]);
                            com.coolfreeze23.headinajar.network.Network.syncGenes(target);
                            report.add("patina " + a[0] + " -> " + set.patina + " (level " + com.coolfreeze23.headinajar.genetics.CopperGenes.level(set) + ")");
                        }
                        case "library" -> {
                            // library all PCT | library GENE:PCT,GENE:PCT: adds reads to the player's gene library (to set up a Splicer)
                            String key = com.coolfreeze23.headinajar.genetics.GeneArchive.key(player);
                            var archive = com.coolfreeze23.headinajar.genetics.GeneArchive.get(server);
                            String[] a = parts[1].trim().split(" ");
                            if (a[0].equals("all")) {
                                for (var g : com.coolfreeze23.headinajar.genetics.Gene.values()) archive.add(key, g, Float.parseFloat(a[1]));
                            } else {
                                for (String e : a[0].split(",")) {
                                    String[] kv = e.split(":");
                                    archive.add(key, com.coolfreeze23.headinajar.genetics.Gene.valueOf(kv[0].toUpperCase(java.util.Locale.ROOT)), Float.parseFloat(kv[1]));
                                }
                            }
                            com.coolfreeze23.headinajar.network.Network.syncArchive(player);
                            report.add("library -> " + parts[1].trim());
                        }
                        case "cassette" -> {
                            // cassette GENE,GENE [STABILITY]: a Serum Cassette of these genes at full strength into the inventory
                            String[] a = parts[1].trim().split(" ");
                            java.util.List<com.coolfreeze23.headinajar.genetics.Serum.Entry> entries = new java.util.ArrayList<>();
                            for (String name : a[0].split(",")) entries.add(new com.coolfreeze23.headinajar.genetics.Serum.Entry(
                                    com.coolfreeze23.headinajar.genetics.Gene.valueOf(name.toUpperCase(java.util.Locale.ROOT)), 1f));
                            ItemStack cassette = new ItemStack(ModRegistry.SERUM_CASSETTE.get());
                            new com.coolfreeze23.headinajar.genetics.Serum(entries, a.length > 1 ? Integer.parseInt(a[1]) : 85).writeTo(cassette);
                            player.getInventory().add(cassette);
                            report.add("cassette -> " + a[0]);
                        }
                        case "file" -> {
                            // file SPECIES STAMP: files a species with the player's Staff Directory, as a draw, a saw or a ride does
                            String[] a = parts[1].trim().split(" ");
                            com.coolfreeze23.headinajar.genetics.Directory.file(player, net.minecraft.world.entity.EntityType.byString(a[0]).orElseThrow(),
                                    com.coolfreeze23.headinajar.genetics.Directory.Stamp.valueOf(a[1].toUpperCase(java.util.Locale.ROOT)));
                            report.add("file -> " + parts[1].trim());
                        }
                        case "pick" -> {
                            // pick X Y Z ROW GENE: the Splicer there picks GENE in strand row ROW (0-2), as its buttons do
                            String[] a = parts[1].trim().split(" ");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            if (player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.LabMachines.Splicer sp) {
                                sp.pick(player, Integer.parseInt(a[3]), com.coolfreeze23.headinajar.genetics.Gene.valueOf(a[4].toUpperCase(java.util.Locale.ROOT)));
                                report.add("pick -> row " + a[3] + " " + a[4]);
                            } else report.add("pick -> no Splicer at " + pos);
                        }
                        case "fileraw" -> {
                            // fileraw ID STAMP: puts any id on file (a creature from a mod since removed), straight into the saved book
                            String[] a = parts[1].trim().split(" ");
                            try {
                                var book = com.coolfreeze23.headinajar.genetics.Directory.get(server).book(com.coolfreeze23.headinajar.genetics.GeneArchive.key(player));
                                var f = com.coolfreeze23.headinajar.genetics.Directory.Book.class.getDeclaredField("sets");
                                f.setAccessible(true);
                                @SuppressWarnings("unchecked")
                                var sets = (java.util.Map<com.coolfreeze23.headinajar.genetics.Directory.Stamp, java.util.Set<String>>) f.get(book);
                                sets.get(com.coolfreeze23.headinajar.genetics.Directory.Stamp.valueOf(a[1].toUpperCase(java.util.Locale.ROOT))).add(a[0]);
                                com.coolfreeze23.headinajar.genetics.Directory.login(player);
                                report.add("fileraw -> " + parts[1].trim());
                            } catch (ReflectiveOperationException e) {
                                report.add("fileraw -> " + e);
                            }
                        }
                        case "sob" -> {
                            // sob: the ridden creature (or the player) sobs now, as Weeping Glands does every four minutes
                            var who = player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity v ? v : player;
                            com.coolfreeze23.headinajar.genetics.GeneActives.sob(who, player.serverLevel());
                            report.add("sob -> " + who.getType());
                        }
                        case "fleecegrown" -> {
                            // fleecegrown me|mecha: the carrier's fleece fully grown back, as five minutes of regrowth leave it
                            net.minecraft.world.entity.LivingEntity who = parts[1].trim().equals("me") ? player : (net.minecraft.world.entity.LivingEntity) player.getVehicle();
                            var set = who.getData(ModRegistry.GENES);
                            set.fleece = com.coolfreeze23.headinajar.genetics.GeneNumbers.FLEECE_REGROW;
                            set.changed();
                            com.coolfreeze23.headinajar.network.Network.syncGenes(who);
                            report.add("fleecegrown -> " + who.getType());
                        }
                        case "headblock" -> {
                            // headblock X Y Z ENTITY[,ENTITY...]: stock a turret, array, mount or socket with jarred heads (villagers as librarians; "none" an empty seat)
                            String[] a = parts[1].split(" ");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            java.util.List<ItemStack> heads = new java.util.ArrayList<>();
                            for (String id : a[3].split(",")) {
                                if (id.equals("none")) {            // 0.8.4: an empty seat (the Array's Gallery boards)
                                    heads.add(ItemStack.EMPTY);
                                    continue;
                                }
                                if (id.equals("dragon_head")) {
                                    heads.add(new ItemStack(net.minecraft.world.item.Items.DRAGON_HEAD));
                                    continue;
                                }
                                var type = net.minecraft.world.entity.EntityType.byString(id).orElseThrow();
                                var mob = (net.minecraft.world.entity.Mob) type.create(player.serverLevel());
                                if (mob instanceof net.minecraft.world.entity.npc.Villager v) {
                                    v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.LIBRARIAN));
                                }
                                heads.add(com.coolfreeze23.headinajar.item.JarredHeadItem.of(mob));
                            }
                            var be = player.serverLevel().getBlockEntity(pos);
                            if (be instanceof com.coolfreeze23.headinajar.block.TurretPedestalBlockEntity t) {
                                t.items().setStackInSlot(0, heads.get(0));
                                t.energy().set(40_000);
                                t.setOwner(player.getUUID());
                            } else if (be instanceof com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity arr) {
                                for (int i = 0; i < heads.size() && i < 9; i++) arr.items().setStackInSlot(i, heads.get(i));
                                arr.items().setStackInSlot(9, new ItemStack(ModRegistry.BOARD_ROOM_CORE.get()));
                                arr.broth().fill(new net.neoforged.neoforge.fluids.FluidStack(com.coolfreeze23.headinajar.registry.ModFluids.BROTH.source.get(), 8000),
                                        net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
                            } else if (be instanceof com.coolfreeze23.headinajar.block.EmployeeMountBlockEntity m) {
                                m.items().setStackInSlot(0, heads.get(0));
                            } else if (be instanceof com.coolfreeze23.headinajar.block.NeuralSocketBlockEntity sock) {
                                sock.items().setStackInSlot(0, heads.get(0));
                            }
                            if (be != null) {
                                be.setChanged();
                                player.serverLevel().sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 3);
                            }
                            report.add("headblock " + a[3] + " -> " + (be == null ? "none" : be.getClass().getSimpleName()));
                        }
                        case "dock" -> {
                            // dock X Y Z: a LINKED player carrying their head puts it into the Cradle at X Y Z (FormActions.dockCarried)
                            String[] xyz = parts[1].trim().split(" +");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                            report.add("dock -> " + (player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity c
                                    && FormActions.dockCarried(player, c)));
                        }
                        case "mastroute", "jam" -> {
                            // mastroute X Y Z TX TY TZ: the mast at X Y Z carries a link toward TX TY TZ (as NeuroLink routes it);
                            // jam X Y Z: the jammer at X Y Z has just cut a link
                            String[] a = parts[1].trim().split(" +");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            boolean ok = player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.PowerBlockEntities.Station;
                            if (ok) {
                                var st = (com.coolfreeze23.headinajar.block.PowerBlockEntities.Station) player.serverLevel().getBlockEntity(pos);
                                long now = player.serverLevel().getGameTime();
                                if (parts[0].equals("jam")) st.jammed(now);
                                else st.route(new net.minecraft.core.BlockPos(Integer.parseInt(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5])), now);
                            }
                            report.add(parts[0] + " -> " + ok);
                        }
                        case "cradlehead" -> {
                            // cradlehead X Y Z N [compact]: the Cradle at X Y Z holds the head of made-up player N (offline), as a
                            // dock leaves it: docked there and recorded in the head registry, so the Cradle keeps it
                            String[] xyz = parts[1].trim().split(" +");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                            int n = Integer.parseInt(xyz[3]);
                            boolean ok = player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
                            if (ok) {
                                var c = (com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity) player.serverLevel().getBlockEntity(pos);
                                java.util.UUID id = new java.util.UUID(0x5EEDL, n);
                                c.dock(id, "Guest" + n, net.minecraft.world.item.ItemStack.EMPTY);
                                c.setCompact(xyz.length > 4 && xyz[4].equals("compact"));
                                // cradlehead ... upside: the head floats upside down for a minute, as a botched cut leaves it
                                if (java.util.Arrays.asList(xyz).contains("upside")) c.setUpsideDown(1200);
                                com.coolfreeze23.headinajar.form.HeadRegistry.get(server).setHead(id, new com.coolfreeze23.headinajar.form.HeadRegistry.Head(
                                        com.coolfreeze23.headinajar.form.HeadRegistry.Where.CRADLE,
                                        new com.coolfreeze23.headinajar.form.HeadRegistry.Spot(player.serverLevel().dimension(), net.minecraft.world.phys.Vec3.atBottomCenterOf(pos)), null));
                            }
                            report.add("cradlehead " + n + " -> " + ok);
                        }
                        case "locker" -> {
                            // locker X Y Z: the Body Locker at X Y Z stores the nearest host within 3 blocks (or releases what it holds)
                            String[] xyz = parts[1].trim().split(" +");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                            if (player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.BodyLockerBlockEntity l) {
                                l.use(player);
                                report.add("locker -> " + (l.full() ? "holding" : "empty"));
                            } else {
                                report.add("locker -> no Body Locker there");
                            }
                        }
                        case "drive" -> report.add("drive -> " + FormActions.drive(player));
                        case "pilotgenes" -> {
                            // pilotgenes: plug the jar into the socket under it (socket verb)
                            var below = player.blockPosition().below();
                            if (player.serverLevel().getBlockEntity(below) instanceof com.coolfreeze23.headinajar.block.NeuralSocketBlockEntity sock) {
                                report.add("socket -> " + sock.plugIn(player));
                                for (var d : net.minecraft.core.Direction.values()) sock.setOutput(d, 3 + d.get3DDataValue() * 2);
                            }
                        }
                        case "gantry" -> {
                            String[] a = parts[1].split(" ");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            if (player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.AssemblyGantryBlockEntity g) {
                                var frame = a.length > 3 ? com.coolfreeze23.headinajar.mecha.MechaFrame.valueOf(a[3].toUpperCase(java.util.Locale.ROOT))
                                        : com.coolfreeze23.headinajar.mecha.MechaFrame.BULWARK;
                                g.items().setStackInSlot(0, new ItemStack(ModRegistry.frameItem(frame)));
                                g.items().setStackInSlot(1, new ItemStack(ModRegistry.MECHA_PLATING.get(), 12));
                                // gantry X Y Z [FRAME [module,module,...]]: the frame, plating, these modules (else a standard loadout) and 100 kFE
                                String[] mods = a.length > 4 ? a[4].split(",") : new String[]{"hydraulic_legs", "jump_jets", "cargo_hold", "galvanic_stack", "armor_plating", "life_support_recycler", "drill", "hydraulic_fist", "night_optics"};
                                for (String name : mods) {
                                    var type = com.coolfreeze23.headinajar.mecha.MechaModule.valueOf(name.toUpperCase(java.util.Locale.ROOT));
                                    int first = frame.firstIndex(type.slot);
                                    for (int i = first; i < first + frame.slots(type.slot); i++) {
                                        if (g.items().getStackInSlot(2 + i).isEmpty()) {
                                            g.items().setStackInSlot(2 + i, new ItemStack(ModRegistry.mechaModule(type)));
                                            break;
                                        }
                                    }
                                }
                                g.energy().set(100_000);
                            }
                        }
                        case "arms" -> {
                            if (player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity m) m.armsHeld = Integer.parseInt(parts[1]);
                        }
                        case "mount" -> {
                            // mount [bystander]: the player (or the stand-in) boards the nearest host within 6
                            var who = parts.length > 1 && parts[1].trim().equals("bystander") ? server.getPlayerList().getPlayerByName("Bystander") : player;
                            var hosts = who.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, who.getBoundingBox().inflate(6),
                                    com.coolfreeze23.headinajar.host.Hosts::isHost);
                            hosts.sort(java.util.Comparator.comparingDouble(who::distanceToSqr));
                            report.add("mount -> " + (!hosts.isEmpty() && FormActions.mountHost(who, hosts.get(0))));
                        }
                        case "secondmentforwalk" -> {
                            // secondmentforwalk on|off: setup for the cohesion walker's rows with secondments switched off
                            // (no command sets the server option staff.secondment); each such row puts it back on after itself
                            com.coolfreeze23.headinajar.Config.SECONDMENT.set(parts[1].trim().equals("on"));
                            report.add("secondmentforwalk -> " + com.coolfreeze23.headinajar.Config.SECONDMENT.get());
                        }
                        case "strikeprobe" -> {
                            // strikeprobe X Y Z: reads (changes nothing) the strike at the clock there: its record, and for each
                            // striker whether it is loaded, held by the strike (clockOf), standing in the ring, its state and status
                            String[] a = parts[1].trim().split(" +");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            if (!(player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.TimeClockBlockEntity c)) {
                                report.add("strikeprobe -> no clock");
                            } else {
                                StringBuilder out = new StringBuilder("strikeprobe -> active " + c.strike.active() + ", ring " + c.strike.ring().size() + ":");
                                for (var id : c.strike.ring()) {
                                    var e = player.serverLevel().getEntity(id);
                                    if (!(e instanceof net.minecraft.world.entity.Mob m)) { out.append(" [unloaded]"); continue; }
                                    var d = com.coolfreeze23.headinajar.staff.work.Workforce.data(m);
                                    out.append(" [").append(m.getType().toShortString()).append(" held ").append(com.coolfreeze23.headinajar.staff.Strikes.clockOf(m) != null)
                                            .append(" standing ").append(com.coolfreeze23.headinajar.staff.Strikes.standing(m))
                                            .append(" slot ").append(com.coolfreeze23.headinajar.staff.Strikes.slotOf(m))
                                            .append(" state ").append(d == null ? "-" : d.state).append(" status ").append(d == null ? "-" : d.status)
                                            .append(" at ").append(m.blockPosition().toShortString()).append("]");
                                }
                                report.add(out.toString());
                            }
                        }
                        case "blockevent" -> {
                            // blockevent X Y Z ID PARAM: the block at X Y Z gets block event ID (a machine's own clips: the Employee
                            // Mount's complaint is MachineKit.EV_OWN, its payday EV_OWN + 1), as its own clock would send it
                            String[] a = parts[1].trim().split(" +");
                            var at = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            int id = a[3].equals("own") ? com.coolfreeze23.headinajar.machine.MachineKit.EV_OWN : a[3].equals("own1") ? com.coolfreeze23.headinajar.machine.MachineKit.EV_OWN + 1 : Integer.parseInt(a[3]);
                            var st = player.serverLevel().getBlockState(at);
                            player.serverLevel().blockEvent(at, st.getBlock(), id, Integer.parseInt(a[4]));
                            report.add("blockevent " + id + " -> " + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(st.getBlock()));
                        }
                        case "boardvote" -> {
                            // boardvote X Y Z AYES MOTION: setup, the Board at X Y Z calls a vote now with that many ayes on that
                            // motion index (a vote comes every 5 minutes by itself; this picks the count, e.g. a tie)
                            String[] a = parts[1].trim().split(" +");
                            var at = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            if (player.serverLevel().getBlockEntity(at) instanceof com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity arr) {
                                arr.callVote(player.serverLevel(), Integer.parseInt(a[3]), Integer.parseInt(a[4]));
                                report.add("boardvote -> called");
                            } else report.add("boardvote -> no board");
                        }
                        case "odds" -> {
                            // odds KIND X Y Z true|false: settles the archive's one-in-N roll of KIND (fossil, fragment,
                            // fragment_dig) at that block, as the GameTests do (setup: a find that is 1 in 15 or 20)
                            String[] a = parts[1].trim().split(" +");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                            com.coolfreeze23.headinajar.heritage.Odds.force(a[0], pos, Boolean.parseBoolean(a[4]));
                            report.add("odds " + a[0] + " at " + pos.toShortString() + " -> " + a[4]);
                        }
                        case "ghastleash" -> {
                            // ghastleash [R]: setup for the shades' board (a lead per ghast by hand is slow to script):
                            // every adult happy ghast within R (default 16) is put on this player's lead
                            double r = parts.length > 1 && !parts[1].isBlank() ? Double.parseDouble(parts[1].trim()) : 16;
                            var ghasts = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(r),
                                    com.coolfreeze23.headinajar.airship.Airship::isAdultHappyGhast);
                            for (var g : ghasts) g.setLeashedTo(player, true);
                            report.add("ghastleash -> " + ghasts.size() + " on this player's leads");
                        }
                        case "ghastjingle" -> {
                            // ghastjingle [TICKS]: a test trigger for the shades until the Executive sends it: the premium
                            // jingle's effect memo (Fx.JINGLE) as if this player played it, for the ghasts on its leads
                            float len = parts.length > 1 && !parts[1].isBlank() ? Float.parseFloat(parts[1].trim()) : 30;
                            int n = com.coolfreeze23.headinajar.fx.Fx.send(player.serverLevel(), com.coolfreeze23.headinajar.fx.Fx.of(
                                    com.coolfreeze23.headinajar.fx.Fx.JINGLE, player.position(), null, player.getId(), -1, len));
                            player.serverLevel().playSound(null, player.blockPosition(), com.coolfreeze23.headinajar.fx.HouseSounds.JINGLE.get(),
                                    net.minecraft.sounds.SoundSource.NEUTRAL, 1, 1);
                            report.add("ghastjingle -> sent to " + n);
                        }
                        case "ghastwage" -> {
                            // ghastwage: a test trigger for the Payday Catch until the payday sends it: the nearest adult
                            // happy ghast within 24 is thrown its snowball (Fx.WAGE_THROW) from the nearest snow golem
                            // within 16 of it (its hand), or from 1.5 blocks over this player's head
                            var lvl = player.serverLevel();
                            var ghasts = lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(24),
                                    com.coolfreeze23.headinajar.airship.Airship::isAdultHappyGhast);
                            ghasts.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (ghasts.isEmpty()) {
                                report.add("ghastwage -> no happy ghast within 24");
                            } else {
                                var g = ghasts.get(0);
                                var golems = lvl.getEntitiesOfClass(net.minecraft.world.entity.animal.SnowGolem.class, g.getBoundingBox().inflate(16));
                                golems.sort(java.util.Comparator.comparingDouble(g::distanceToSqr));
                                var from = golems.isEmpty() ? player.position().add(0, 1.5, 0) : golems.get(0).getEyePosition().add(0, -0.4, 0);
                                int thrower = golems.isEmpty() ? -1 : golems.get(0).getId();
                                int n = com.coolfreeze23.headinajar.fx.Fx.send(lvl, com.coolfreeze23.headinajar.fx.Fx.of(
                                        com.coolfreeze23.headinajar.fx.Fx.WAGE_THROW, from, g.position().add(0, 0.875, 0), thrower, g.getId(), 0));
                                report.add("ghastwage -> " + (golems.isEmpty() ? "from the player" : "from a snow golem") + ", sent to " + n);
                            }
                        }
                        case "ghastcargo" -> {
                            // ghastcargo ITEM*COUNT,...: setup for the net's board (hauling needs a route and stops): the
                            // nearest hired happy ghast within 24 carries these (an empty list: nothing)
                            var lvl = player.serverLevel();
                            var ghasts = lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(24),
                                    m -> com.coolfreeze23.headinajar.airship.Airship.isAdultHappyGhast(m) && com.coolfreeze23.headinajar.staff.work.Workforce.isWorker(m));
                            ghasts.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (ghasts.isEmpty()) {
                                report.add("ghastcargo -> no hired happy ghast within 24");
                            } else {
                                var g = ghasts.get(0);
                                var d = com.coolfreeze23.headinajar.staff.work.Workforce.data(g);
                                d.carried.clear();
                                String list = parts.length > 1 ? parts[1].trim() : "";
                                for (String one : list.isEmpty() ? new String[0] : list.split(",")) {
                                    String[] ic = one.trim().split("\\*");
                                    var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(ic[0]));
                                    d.carried.add(new ItemStack(item, ic.length > 1 ? Integer.parseInt(ic[1]) : 1));
                                }
                                com.coolfreeze23.headinajar.staff.work.WorkerLooks.changed(g);
                                report.add("ghastcargo -> " + d.carried + ", net shows " + com.coolfreeze23.headinajar.airship.CargoNet.now(g));
                            }
                        }
                        case "golemcargo" -> {
                            // golemcargo ITEM*COUNT,...: setup for the golem's carry board (a carry needs a Mailroom route
                            // and its chests): the nearest hired copper golem within 24 carries these (an empty list: nothing)
                            var lvl = player.serverLevel();
                            var golems = lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(24),
                                    m -> com.coolfreeze23.headinajar.copper.Copper.isGolem(m) && com.coolfreeze23.headinajar.staff.work.Workforce.isWorker(m));
                            golems.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (golems.isEmpty()) {
                                report.add("golemcargo -> no hired copper golem within 24");
                            } else {
                                var g = golems.get(0);
                                var d = com.coolfreeze23.headinajar.staff.work.Workforce.data(g);
                                d.carried.clear();
                                String list = parts.length > 1 ? parts[1].trim() : "";
                                for (String one : list.isEmpty() ? new String[0] : list.split(",")) {
                                    String[] ic = one.trim().split("\\*");
                                    var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(ic[0]));
                                    d.carried.add(new ItemStack(item, ic.length > 1 ? Integer.parseInt(ic[1]) : 1));
                                }
                                com.coolfreeze23.headinajar.staff.work.WorkerLooks.changed(g);
                                report.add("golemcargo -> " + d.carried + ", hands show " + com.coolfreeze23.headinajar.airship.CargoNet.now(g));
                            }
                        }
                        case "golemfx" -> {
                            // golemfx lean|shrug|scab|wellness|struck [ARG] [TAG]: a stand-in sender for the golem's looks
                            // until the chest, the union and the Wellness Point send them: the effect memo for the nearest
                            // copper golem within 16 (or the one tagged TAG), its point two blocks in front of the golem
                            String[] a = parts.length > 1 ? parts[1].trim().split(" +") : new String[]{"lean"};
                            int kind = switch (a[0]) {
                                case "shrug" -> com.coolfreeze23.headinajar.fx.Fx.GOLEM_SHRUG;
                                case "scab" -> com.coolfreeze23.headinajar.fx.Fx.SCAB;
                                case "wellness" -> com.coolfreeze23.headinajar.fx.Fx.WELLNESS;
                                case "struck" -> com.coolfreeze23.headinajar.fx.Fx.WELLNESS_STRUCK;
                                default -> com.coolfreeze23.headinajar.fx.Fx.GOLEM_LEAN;
                            };
                            float arg = a.length > 1 ? Float.parseFloat(a[1]) : 1;
                            String tag = a.length > 2 ? a[2] : null;
                            var lvl = player.serverLevel();
                            var golems = lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(16),
                                    m -> com.coolfreeze23.headinajar.copper.Copper.isGolem(m) && (tag == null || m.getTags().contains(tag)));
                            golems.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (golems.isEmpty()) {
                                report.add("golemfx -> no copper golem within 16");
                            } else {
                                var g = golems.get(0);
                                double yaw = Math.toRadians(g.yBodyRot);
                                var at = g.position().add(-Math.sin(yaw) * 2, 0.5, Math.cos(yaw) * 2);
                                int n = com.coolfreeze23.headinajar.fx.Fx.send(lvl, com.coolfreeze23.headinajar.fx.Fx.of(kind, at, null, g.getId(), -1, arg));
                                report.add("golemfx -> " + a[0] + " " + arg + " sent to " + n);
                            }
                        }
                        case "grievanceend" -> {
                            // grievanceend: setup for the tear tracks' fade (a grievance ends when morale is back to 40):
                            // the nearest hired worker within 8 with a grievance has it withdrawn, as its end would
                            var workers = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(8),
                                    m -> com.coolfreeze23.headinajar.staff.work.Workforce.isWorker(m) && com.coolfreeze23.headinajar.staff.Staff.of(m) != null
                                            && com.coolfreeze23.headinajar.staff.Staff.of(m).career.grievance);
                            workers.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (workers.isEmpty()) {
                                report.add("grievanceend -> no grievance within 8");
                            } else {
                                var mob = workers.get(0);
                                com.coolfreeze23.headinajar.staff.Grievances.end(mob, com.coolfreeze23.headinajar.staff.Staff.of(mob), null);
                                report.add("grievanceend -> " + mob.getType().toShortString() + " withdrawn");
                            }
                        }
                        case "headfile" -> {
                            // headfile X Y Z: reads (changes nothing) the staff file of the placed head there: morale, grade
                            String[] a = parts[1].trim().split(" +");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                            if (player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.JarredHeadBlockEntity head && head.staff() != null) {
                                var f = head.staff();
                                report.add("headfile " + pos.toShortString() + " -> morale " + f.morale + ", lowDawns " + f.lowDawns + ", grade " + f.career.grade);
                            } else report.add("headfile " + pos.toShortString() + " -> none");
                        }
                        case "memos" -> {
                            // memos: reads (changes nothing) the player's memos: each one had or waiting, and whether one may go now
                            StringBuilder b = new StringBuilder("memos -> canSendNow " + com.coolfreeze23.headinajar.clarity.Memos.canSendNow(player)
                                    + ", chair near " + com.coolfreeze23.headinajar.block.ChairQuiet.near(player) + ";");
                            for (var m : com.coolfreeze23.headinajar.clarity.Memos.Memo.values()) {
                                boolean had = com.coolfreeze23.headinajar.clarity.Memos.sent(player, m);
                                int waiting = com.coolfreeze23.headinajar.clarity.MemoQueue.waiting(player, m);
                                if (had || waiting > 0) b.append(" ").append(m.name()).append(had ? " had" : "").append(waiting > 0 ? " waiting " + waiting : "");
                            }
                            report.add(b.toString());
                        }
                        case "stafffile" -> {
                            // stafffile TYPE: reads (changes nothing) the staff file of the nearest creature whose type id
                            // contains TYPE within 16: morale, low dawns, grade, tasks, the career's fields
                            String t = parts[1].trim();
                            var mobs = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(16),
                                    m -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString().contains(t));
                            mobs.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            var f = mobs.isEmpty() ? null : com.coolfreeze23.headinajar.staff.Staff.of(mobs.get(0));
                            report.add("stafffile " + t + " -> " + (f == null ? "none" : "morale " + f.morale + ", lowDawns " + f.lowDawns + ", lastDawn " + f.lastDawn
                                    + ", paidThrough " + f.paidThrough + ", tasks " + f.tasks + ", grade " + f.career.grade + ", grievance " + f.career.grievance + ", unpaidRun " + f.career.unpaidRun + ", cakeDay " + f.career.cakeDay
                                    + ", worker " + com.coolfreeze23.headinajar.staff.work.Workforce.isWorker(mobs.get(0))));
                        }
                        case "tasksforreview" -> {
                            // tasksforreview N: setup for the Review check (no press gives tasks): the nearest hired worker
                            // within 8 gets N finished tasks, its grade untouched, so the Roster shows it due
                            var workers = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(8),
                                    com.coolfreeze23.headinajar.staff.work.Workforce::isWorker);
                            workers.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (workers.isEmpty()) {
                                report.add("tasksforreview -> no worker within 8");
                            } else {
                                var mob = workers.get(0);
                                var f = com.coolfreeze23.headinajar.staff.Staff.of(mob);
                                f.tasks = Integer.parseInt(parts[1].trim());
                                mob.setData(ModRegistry.STAFF, f);
                                report.add("tasksforreview -> " + mob.getType().toShortString() + " tasks " + f.tasks + ", grade " + com.coolfreeze23.headinajar.staff.Grades.of(f)
                                        + ", due " + com.coolfreeze23.headinajar.staff.Grades.due(f));
                            }
                        }
                        case "gradeforstrike", "gradeforbadge" -> {
                            // gradeforstrike N [R]: setup for the strike check (Interns never strike, and no press gives
                            // tasks): every hired worker within R (default 16) gets grade N and that grade's tasks.
                            // gradeforbadge N: setup for the badge board: the nearest hired worker within 8 only.
                            // Each look is sent as a Review would send it.
                            String[] a = parts[1].trim().split(" +");
                            int grade = Integer.parseInt(a[0]);
                            boolean one = parts[0].equals("gradeforbadge");
                            double r = one ? 8 : a.length > 1 ? Double.parseDouble(a[1]) : 16;
                            var workers = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(r),
                                    com.coolfreeze23.headinajar.staff.work.Workforce::isWorker);
                            workers.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (one && workers.size() > 1) workers = workers.subList(0, 1);
                            StringBuilder out = new StringBuilder(parts[0] + " -> ");
                            for (var mob : workers) {
                                var f = com.coolfreeze23.headinajar.staff.Staff.of(mob);
                                f.career.grade = grade;
                                f.tasks = Math.max(f.tasks, com.coolfreeze23.headinajar.staff.Grades.TASKS[grade]);
                                mob.setData(ModRegistry.STAFF, f);
                                com.coolfreeze23.headinajar.staff.work.WorkerLooks.changed(mob);
                                out.append(mob.getType().toShortString()).append(' ').append(com.coolfreeze23.headinajar.staff.Grades.of(f)).append("; ");
                            }
                            report.add(workers.isEmpty() ? parts[0] + " -> no worker within " + r : out.toString());
                        }
                        case "teamleadforpromotion" -> {
                            // teamleadforpromotion: setup for the promotion check (a Team Lead takes 1,000 tasks; no press
                            // gives tasks): the nearest hired worker within 8 gets the Team Lead grade and 1,000 tasks, its
                            // look sent as a Review would send it
                            var workers = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(8),
                                    com.coolfreeze23.headinajar.staff.work.Workforce::isWorker);
                            workers.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (workers.isEmpty()) {
                                report.add("teamleadforpromotion -> no worker within 8");
                            } else {
                                var mob = workers.get(0);
                                var f = com.coolfreeze23.headinajar.staff.Staff.of(mob);
                                f.career.grade = com.coolfreeze23.headinajar.staff.Grades.TEAM_LEAD;
                                f.tasks = Math.max(f.tasks, com.coolfreeze23.headinajar.staff.Grades.TASKS[com.coolfreeze23.headinajar.staff.Grades.TEAM_LEAD]);
                                mob.setData(ModRegistry.STAFF, f);
                                com.coolfreeze23.headinajar.staff.work.WorkerLooks.changed(mob);
                                report.add("teamleadforpromotion -> " + mob.getType().toShortString() + " grade " + com.coolfreeze23.headinajar.staff.Grades.of(f));
                            }
                        }
                        case "gradeforcheck" -> {
                            // gradeforcheck G [R]: setup for the 0.7.2 client checks (no press gives tasks; a grade takes
                            // 50 to 1,000 of them): every hired worker within R blocks (default 8) gets grade G (0-3) and
                            // the tasks it takes, its look sent as a Review would send it
                            String[] a = parts[1].trim().split(" ");
                            int g = Math.max(0, Math.min(3, Integer.parseInt(a[0])));
                            double r = a.length > 1 ? Double.parseDouble(a[1]) : 8;
                            var workers = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(r),
                                    com.coolfreeze23.headinajar.staff.work.Workforce::isWorker);
                            for (var mob : workers) {
                                var f = com.coolfreeze23.headinajar.staff.Staff.of(mob);
                                f.career.grade = g;
                                f.tasks = Math.max(f.tasks, com.coolfreeze23.headinajar.staff.Grades.TASKS[g]);
                                mob.setData(ModRegistry.STAFF, f);
                                com.coolfreeze23.headinajar.staff.work.WorkerLooks.changed(mob);
                            }
                            report.add("gradeforcheck -> " + workers.size() + " worker(s) at grade " + g);
                        }
                        case "strikeforcheck" -> {
                            // strikeforcheck [UNPAID] [R]: setup for the strike checks and the cost benches (a strike
                            // otherwise needs a week of neglect and a dawn): the nearest Time Clock within R (default 24)
                            // walks out now, as its dawn would start it; each of its staff first gets UNPAID dawns gone
                            // unpaid (default 0), so the Rep's demands carry that back pay
                            String[] a = parts.length > 1 ? parts[1].trim().split(" ") : new String[0];
                            int unpaid = a.length > 0 && !a[0].isEmpty() ? Integer.parseInt(a[0]) : 0;
                            int r = a.length > 1 ? Integer.parseInt(a[1]) : 24;
                            com.coolfreeze23.headinajar.block.TimeClockBlockEntity clock = null;
                            double best = Double.MAX_VALUE;
                            var lvl = player.serverLevel();
                            for (var bp : net.minecraft.core.BlockPos.betweenClosed(player.blockPosition().offset(-r, -6, -r), player.blockPosition().offset(r, 6, r))) {
                                if (lvl.getBlockEntity(bp) instanceof com.coolfreeze23.headinajar.block.TimeClockBlockEntity c && bp.distSqr(player.blockPosition()) < best) {
                                    best = bp.distSqr(player.blockPosition());
                                    clock = c;
                                }
                            }
                            if (clock == null) {
                                report.add("strikeforcheck -> no Time Clock within " + r);
                            } else {
                                var workers = lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(clock.getBlockPos()).inflate(48),
                                        com.coolfreeze23.headinajar.staff.work.Workforce::isWorker);
                                for (var mob : workers) {
                                    var f = com.coolfreeze23.headinajar.staff.Staff.of(mob);
                                    if (unpaid > 0) f.career.unpaidRun = unpaid;
                                    mob.setData(ModRegistry.STAFF, f);
                                }
                                boolean ok = com.coolfreeze23.headinajar.staff.Strikes.start(clock, "check");
                                report.add("strikeforcheck -> " + (ok ? "on strike, ring " + clock.strike.ring().size() : "not started (fewer than two who strike)") + " at " + clock.getBlockPos().toShortString());
                            }
                        }
                        case "grievanceforcheck" -> {
                            // grievanceforcheck head|worker: setup for the Grievance checks (a grievance otherwise takes
                            // two dawns under 15): the nearest plinth head (or hired worker) within 8 gets morale 5 and two
                            // low dawns, then its own dawn hook files Form 66-G as a dawn would
                            String what = parts.length > 1 ? parts[1].trim() : "head";
                            var lvl = player.serverLevel();
                            if (what.equals("worker")) {
                                var workers = lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(8),
                                        com.coolfreeze23.headinajar.staff.work.Workforce::isWorker);
                                workers.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                                if (workers.isEmpty()) {
                                    report.add("grievanceforcheck -> no worker within 8");
                                } else {
                                    var mob = workers.get(0);
                                    var f = com.coolfreeze23.headinajar.staff.Staff.of(mob);
                                    f.morale = 5;
                                    f.lowDawns = 2;
                                    com.coolfreeze23.headinajar.staff.Grievances.dawn(mob, f);
                                    report.add("grievanceforcheck -> " + mob.getType().toShortString() + " grievance " + com.coolfreeze23.headinajar.staff.Staff.of(mob).career.grievance);
                                }
                            } else {
                                com.coolfreeze23.headinajar.block.JarredHeadBlockEntity head = null;
                                double best = Double.MAX_VALUE;
                                for (var bp : net.minecraft.core.BlockPos.betweenClosed(player.blockPosition().offset(-8, -4, -8), player.blockPosition().offset(8, 4, 8))) {
                                    if (lvl.getBlockEntity(bp) instanceof com.coolfreeze23.headinajar.block.JarredHeadBlockEntity h && h.staff() != null && h.staff().staff()
                                            && bp.distSqr(player.blockPosition()) < best) {
                                        best = bp.distSqr(player.blockPosition());
                                        head = h;
                                    }
                                }
                                if (head == null) {
                                    report.add("grievanceforcheck -> no staff head within 8");
                                } else {
                                    var f = head.staff();
                                    f.morale = 5;
                                    f.lowDawns = 2;
                                    com.coolfreeze23.headinajar.staff.Grievances.dawn(head, f);
                                    head.setStaff(f);
                                    com.coolfreeze23.headinajar.staff.StaffBlocks.show(head, f);
                                    report.add("grievanceforcheck -> head at " + head.getBlockPos().toShortString() + " grievance " + f.career.grievance);
                                }
                            }
                        }
                        case "secondee" -> {
                            // secondee canister|glass|teamsync N: setup (no press sets these) for the look's pictures of the
                            // sight-glass steps, the glass and the team-sync ring: the nearest collared host within 8 gets
                            // the value, and its clients are told as the parts tell them (SecondeeSync.changed)
                            String[] a = parts[1].split(" ");
                            var hosts = player.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(8),
                                    com.coolfreeze23.headinajar.staff.second.Secondees::collared);
                            hosts.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
                            if (hosts.isEmpty()) {
                                report.add("secondee -> no collared host within 8");
                            } else {
                                var host = hosts.get(0);
                                var d = com.coolfreeze23.headinajar.staff.second.Secondees.data(host);
                                float v = Float.parseFloat(a[1]);
                                switch (a[0]) {
                                    case "canister" -> d.canister = (int) v;
                                    case "glass" -> d.glass = (int) v;
                                    case "teamsync" -> d.teamSync = v;
                                    default -> report.add("secondee -> canister, glass or teamsync, not " + a[0]);
                                }
                                com.coolfreeze23.headinajar.staff.second.SecondeeSync.changed(host);
                                report.add("secondee " + a[0] + " " + a[1] + " -> " + host.getType().toShortString() + " step " + com.coolfreeze23.headinajar.staff.second.SecondeeSync.step(host));
                            }
                        }
                        case "sync" -> {
                            // sync N [bystander]: the sync of the host the player (or the stand-in) rides
                            String[] a = parts[1].split(" ");
                            var who = a.length > 1 && a[1].equals("bystander") ? server.getPlayerList().getPlayerByName("Bystander") : player;
                            if (who != null && who.getVehicle() != null) com.coolfreeze23.headinajar.host.Hosts.data(who.getVehicle()).sync = Float.parseFloat(a[0]);
                            report.add("sync -> " + (who != null && who.getVehicle() != null ? who.getVehicle().getType().toShortString() + " " + a[0] : "not riding"));
                        }
                        case "chair", "sign" -> {
                            // chair X Y Z: fill the chair at X Y Z with parts and 50 kFE; sign X Y Z: sign Form 27-B as the seated player
                            String[] xyz = parts[1].split(" ");
                            var pos = new net.minecraft.core.BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                            if (player.serverLevel().getBlockEntity(pos) instanceof com.coolfreeze23.headinajar.block.SeparationChairBlockEntity chair) {
                                if (parts[0].equals("chair")) {
                                    chair.items().setStackInSlot(0, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
                                    chair.items().setStackInSlot(1, new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
                                    chair.items().setStackInSlot(2, new ItemStack(ModRegistry.COLLAR_CAM.get()));
                                    chair.items().setStackInSlot(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 4));
                                    chair.energy().set(50_000);
                                } else {
                                    report.add("sign -> " + chair.sign(player));
                                }
                            }
                        }
                        default -> {
                        }
                    }
                });
                wait = 2;
            }
            case "menu" -> {
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                server.execute(() -> FormActions.openMenu(server.getPlayerList().getPlayer(uuid)));
                wait = 10;
            }
            case "useitem" -> {
                // the player uses the held item on the top of a block, on the server
                String[] xyz = parts[1].split(" ");
                BlockPos pos = new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(uuid);
                    var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
                    var result = player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
                    report.add("useitem " + parts[1] + " -> " + result);
                });
                wait = 2;
            }
            case "useblock" -> {
                String[] xyz = parts[1].split(" ");
                BlockPos pos = new BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(uuid);
                    var level = player.serverLevel();
                    level.getBlockState(pos).useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
                });
                wait = 2;
            }
            default -> {
                var server = mc.getSingleplayerServer();
                String command = line.startsWith("/") ? line.substring(1) : line;
                if (server == null) {
                    // joined to a server: the command goes as the player's own chat command (the player must be an operator there)
                    mc.player.connection.sendCommand(command);
                    wait = 2;
                    return;
                }
                var uuid = mc.player.getUUID();
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(uuid);
                    server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(4).withSuppressedOutput(), command);
                });
                wait = 2;
            }
        }
    }

    /** Reads the "@" lines of the script (world mode, kept world, seed, game mode, difficulty, observe window). */
    private void directives() {
        for (String raw : script) {
            String line = raw.strip();
            if (!line.startsWith("@")) continue;
            String[] a = line.substring(1).split("\\s+");
            switch (a[0]) {
                case "world" -> worldMode = a[1];
                case "keep" -> keep = a[1];
                case "join" -> {
                    join = a[1];
                    joinPlay = a.length > 2 && a[2].equals("play");
                }
                case "seed" -> seed = Long.parseLong(a[1]);
                case "gamemode" -> gameMode = GameType.byName(a[1]);
                case "difficulty" -> difficulty = Difficulty.byName(a[1]);
                case "observe" -> observer.window = Integer.parseInt(a[1]);
                default -> {
                }
            }
        }
        if (WORLD.equals(keep)) {
            report.add("@keep smoke is not allowed (the default world is deleted every run); using smoke_kept");
            keep = "smoke_kept";
        }
    }

    /**
     * While joining a server: waits for the connection to end on a screen other than the connecting one (refused) or
     * in a world (joined), then reports the screen's title and every line of text on it, takes a screenshot and stops.
     */
    private void joinTick(Minecraft mc) throws IOException {
        joinTicks++;
        var screen = mc.screen;
        boolean joined = mc.level != null && mc.player != null;
        boolean waiting = screen instanceof net.minecraft.client.gui.screens.ConnectScreen || screen == null && !joined;
        if (waiting && joinTicks < 1200) {
            wait = 5;
            return;
        }
        report.add("join " + join + " after " + joinTicks * 5 + " ticks: " + (joined ? "joined, in a world" : "screen "
                + (screen == null ? "none" : screen.getClass().getSimpleName())));
        if (screen != null) {
            report.add("join screen title: " + screen.getTitle().getString());
            for (var child : screen.children()) {
                if (child instanceof net.minecraft.client.gui.components.AbstractWidget w) {
                    report.add("join screen text: [" + w.getClass().getSimpleName() + "] " + w.getMessage().getString().replace('\n', '|'));
                }
            }
        }
        Screenshot.grab(dir.toFile(), "join_result.png", mc.getMainRenderTarget(), m -> {
        });
        if (joined && mc.getConnection() != null) mc.getConnection().getConnection().disconnect(net.minecraft.network.chat.Component.literal("smoke join check done"));
        finish(mc);
    }

    private void createWorld(Minecraft mc) {
        if (join != null) {
            report.add("joining server " + join);
            net.minecraft.client.gui.screens.ConnectScreen.startConnecting(mc.screen, mc,
                    net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(join),
                    new net.minecraft.client.multiplayer.ServerData("smoke", join, net.minecraft.client.multiplayer.ServerData.Type.OTHER),
                    false, null);
            return;
        }
        String name = keep != null ? keep : WORLD;
        if (keep != null && mc.getLevelSource().levelExists(keep)) {
            report.add("kept world " + keep + " opened (its own game mode, difficulty and seed apply)");
            mc.createWorldOpenFlows().openWorld(keep, () -> {
                report.add("EXCEPTION could not open kept world " + keep);
                finish(mc);
            });
            return;
        }
        boolean survival = worldMode.equals("survival");
        GameType type = gameMode != null ? gameMode : survival ? GameType.SURVIVAL : GameType.CREATIVE;
        Difficulty diff = difficulty != null ? difficulty : survival ? Difficulty.EASY : Difficulty.PEACEFUL;
        boolean blind = script.stream().anyMatch(line -> line.startsWith("gamepad "));
        GameRules rules = new GameRules();
        // Keep the opening spawn point identical across paired trials. Restore the default radius in setup.
        if (blind && survival) rules.getRule(GameRules.RULE_SPAWN_RADIUS).set(0, null);
        var settings = new LevelSettings(name, type, false, diff, !blind, rules, WorldDataConfiguration.DEFAULT);
        var options = new WorldOptions(seed, survival, false);
        var preset = survival ? WorldPresets.NORMAL : WorldPresets.FLAT;
        Function<net.minecraft.core.RegistryAccess, net.minecraft.world.level.levelgen.WorldDimensions> dimensions =
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(preset).value().createWorldDimensions();
        mc.createWorldOpenFlows().createFreshLevel(name, settings, options, dimensions, mc.screen);
    }

    private void checkModels(Minecraft mc) {
        BakedModel missing = mc.getModelManager().getMissingModel();
        int items = 0;
        int states = 0;
        for (var entry : BuiltInRegistries.ITEM.entrySet()) {
            String ns = entry.getKey().location().getNamespace();
            if (!ns.equals(HeadInAJar.MOD_ID)) continue;
            items++;
            Item item = entry.getValue();
            ItemStack stack = new ItemStack(item);
            if (mc.getItemRenderer().getModel(stack, null, null, 0) == missing) {
                report.add("MISSING ITEM MODEL " + entry.getKey().location());
            }
            if (!I18n.exists(stack.getDescriptionId())) {
                report.add("MISSING ITEM NAME " + entry.getKey().location() + " " + stack.getDescriptionId());
            }
        }
        for (var entry : BuiltInRegistries.BLOCK.entrySet()) {
            String ns = entry.getKey().location().getNamespace();
            if (!ns.equals(HeadInAJar.MOD_ID)) continue;
            Block block = entry.getValue();
            if (!I18n.exists(block.getDescriptionId()) && block.asItem() != net.minecraft.world.item.Items.AIR) {
                report.add("MISSING BLOCK NAME " + entry.getKey().location() + " " + block.getDescriptionId());
            }
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                states++;
                if (state.getRenderShape() != RenderShape.MODEL) continue;
                if (mc.getBlockRenderer().getBlockModel(state) == missing) {
                    report.add("MISSING BLOCK MODEL " + state);
                }
            }
        }
        report.add("checked " + items + " items and " + states + " block states");
    }

    private void finish(Minecraft mc) {
        if (state == 3) return;
        try {
            harness.releaseAll();
            observer.flush(mc);
            frames.stop();
            MachineProbe.PERF.stop();
            Frames.drain();
            var server = mc.getSingleplayerServer();
            if (server != null && Bystander.present()) server.executeBlocking(() -> Bystander.remove(server));
        } catch (RuntimeException e) {
            LOGGER.error("SMOKE: finishing", e);
            report.add("EXCEPTION while finishing " + e);
        }
        state = 3;
        try {
            Files.write(dir.resolve("report.txt"), report);
        } catch (IOException e) {
            LOGGER.error("SMOKE: report", e);
        }
        LOGGER.info("SMOKE: finished, {} report lines", report.size());
        mc.stop();
    }

    /** The client's crosshair target: "block ID at X Y Z face F", "entity ID at X Y Z", or "miss". */
    static String aimText(Minecraft mc) {
        var hit = mc.hitResult;
        if (hit instanceof net.minecraft.world.phys.EntityHitResult eh) {
            var e = eh.getEntity();
            return String.format(java.util.Locale.ROOT, "entity %s at %.1f %.1f %.1f", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()), e.getX(), e.getY(), e.getZ());
        }
        if (hit instanceof BlockHitResult bh && hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
            var pos = bh.getBlockPos();
            return "block " + BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock()) + " at " + pos.getX() + " " + pos.getY() + " " + pos.getZ()
                    + " face " + bh.getDirection().getName();
        }
        return "miss";
    }

    private static String seatProbe(Minecraft mc, String id) {
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.parse(id));
        var entity = type.create(mc.level);
        if (!(entity instanceof net.minecraft.world.entity.LivingEntity living)) return "not living";
        entity.setPos(0, 0, 0);
        entity.setYRot(0);
        living.yBodyRot = living.yBodyRotO = 0;
        living.yHeadRot = living.yHeadRotO = 0;
        java.util.List<org.joml.Vector3f> whole = record(mc, entity);
        com.coolfreeze23.headinajar.host.Hosts.data(entity).host = true;
        java.util.List<org.joml.Vector3f> headless = record(mc, entity);
        java.util.Map<String, Integer> left = new java.util.HashMap<>();
        for (var v : headless) left.merge(key(v), 1, Integer::sum);
        java.util.List<org.joml.Vector3f> head = new java.util.ArrayList<>();
        for (var v : whole) {
            Integer n = left.get(key(v));
            if (n != null && n > 0) left.put(key(v), n - 1);
            else head.add(v);
        }
        float hx = 0, hz = 0, hMin = Float.MAX_VALUE;
        for (var v : head) {
            hx += v.x;
            hz += v.z;
            hMin = Math.min(hMin, v.y);
        }
        if (!head.isEmpty()) {
            hx /= head.size();
            hz /= head.size();
        }
        float top = -1, topNear = -1, allTop = -1;
        for (var v : headless) {
            allTop = Math.max(allTop, v.y);
            if (Math.abs(v.x - hx) < 0.3f && Math.abs(v.z - hz) < 0.3f) top = Math.max(top, v.y);
            if (Math.abs(v.x - hx) < 0.15f && Math.abs(v.z - hz) < 0.15f) topNear = Math.max(topNear, v.y);
        }
        return String.format(java.util.Locale.ROOT, "headVerts=%d headX=%.3f headZ=%.3f headMinY=%.3f bodyTop=%.3f bodyTopNear=%.3f allTop=%.3f bb=%.2fx%.2f",
                head.size(), hx, hz, head.isEmpty() ? -1 : hMin, top, topNear, allTop, entity.getBbWidth(), entity.getBbHeight());
    }

    private static String key(org.joml.Vector3f v) {
        return Math.round(v.x * 1000) + "," + Math.round(v.y * 1000) + "," + Math.round(v.z * 1000);
    }

    private static java.util.List<org.joml.Vector3f> record(Minecraft mc, net.minecraft.world.entity.Entity entity) {
        java.util.List<org.joml.Vector3f> out = new java.util.ArrayList<>();
        com.mojang.blaze3d.vertex.VertexConsumer sink = new com.mojang.blaze3d.vertex.VertexConsumer() {
            public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float x, float y, float z) {
                out.add(new org.joml.Vector3f(x, y, z));
                return this;
            }
            public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) { return this; }
            public com.mojang.blaze3d.vertex.VertexConsumer setUv(float u, float v) { return this; }
            public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int u, int v) { return this; }
            public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int u, int v) { return this; }
            public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float x, float y, float z) { return this; }
        };
        try {
            mc.getEntityRenderDispatcher().getRenderer(entity).render(entity, 0, 0, new com.mojang.blaze3d.vertex.PoseStack(), type -> sink, 0xF000F0);
        } catch (RuntimeException e) {
            LOGGER.warn("seat probe could not render {}: {}", entity, e.toString());
        }
        return out;
    }
}
