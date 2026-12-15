package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.anim.SeekingController;
import com.coolfreeze23.headinajar.entity.RoverAnimation;
import com.coolfreeze23.headinajar.entity.ShellEntity;
import com.coolfreeze23.headinajar.entity.SpiderWalkerAnimation;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.createmod.catnip.levelWrappers.WrappedLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimatableManager;

import java.util.Arrays;

/** A driverless lesson shell. The scene supplies the clock, the renderer supplies the wheels and leg IK. */
final class LessonShell extends ShellEntity {
    private static final int DRIVE = 21, BRAKE = DRIVE - 4;
    private static final int APPROACH = 11, CREST = 37, ARRIVE = 52;
    private final SceneLevel scene;
    private Vec3 start;
    private int age;

    static ShellEntity create(Level level, String item) {
        return switch (item) {
            case "rover_chassis" -> new LessonShell(new SceneLevel(level), Kind.ROVER);
            case "spider_walker_chassis" -> new LessonShell(new SceneLevel(level), Kind.SPIDER_WALKER);
            default -> new ShellEntity(ModRegistry.LUNK.get(), level, Kind.LUNK);
        };
    }

    private LessonShell(SceneLevel level, Kind kind) {
        super(kind == Kind.ROVER ? ModRegistry.ROVER.get() : ModRegistry.SPIDER_WALKER.get(), level, kind);
        scene = level;
        setOnGround(true);
    }

    static void move(Entity entity) {
        if (entity instanceof LessonShell shell && shell.start == null) shell.start = shell.position();
    }

    // The normal renderer caches a single parked pose for riderless shells. Stay in the settling
    // window after the 20-tick dismount, before the 30-tick cache cutoff. No synthetic rider.
    @Override
    public long boardedAt() {
        return 20 - level().getGameTime();
    }

    @Override
    public boolean shouldPlayAnimsWhileGamePaused() {
        return true;
    }

    @Override
    public void tick() {
        // Ponder advances tickCount and saves xOld/yOld/zOld before this call.
        scene.time = 32L + tickCount;
        xo = xOld;
        yo = yOld;
        zo = zOld;
        yRotO = yHeadRotO = yBodyRotO = yBodyRot;
        if (start == null) return;
        ++age;
        Vec3 next = kind() == Kind.ROVER
                ? start.add(-3 * LessonMotion.progress(age, DRIVE), 0, 0)
                : climb();
        setDeltaMovement(next.subtract(position()));
        setPos(next);
    }

    private Vec3 climb() {
        // The wall's east face is at x=3. Keep the collision box outside until its base clears the lip.
        double contact = 1.5 - SpiderWalkerAnimation.RIG.halfWidth();
        double turn = LessonMotion.smooth((age - APPROACH) / (double) SpiderWalkerAnimation.WALL_TURN);
        // Swing the launcher clear of the face and lift the rear reel off the floor as the nose rises.
        double distance = (contact - .31) * LessonMotion.progress(age, APPROACH)
                + .31 * turn
                + (2 - contact) * LessonMotion.progress(age - CREST, ARRIVE - CREST);
        double rise = .46 * turn + 1.54 * LessonMotion.progress(age - APPROACH, CREST - APPROACH);
        var wall = walker.climb;
        if (age == APPROACH + 1) {
            wall.face = Direction.WEST;
            wall.since = scene.time;
            setOnGround(false);
        } else if (age == CREST + 1) {
            wall.lastFace = wall.face;
            wall.face = null;
            wall.leftAt = scene.time;
            setOnGround(true);
        }
        return start.add(-distance, rise, 0);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        var main = new SeekingController<ShellEntity>(this, "main", state -> {
            float partial = state.getPartialTick();
            double t = start == null ? -1 : age - 1 + partial;
            double distance = start == null ? 0 : start.x - Mth.lerp(partial, xOld, getX());
            var driver = (SeekingController<ShellEntity>) state.getController();
            if (kind() == Kind.ROVER) {
                Arrays.fill(view.wheels.spin, (float) (-distance * RoverAnimation.SPEC.degPerBlock()));
                int end = BRAKE + RoverAnimation.SPEC.brakeLength();
                String name = t < 0 || t >= end ? "idle" : t < RoverAnimation.SPEC.startLength()
                        ? "drive_start" : t < BRAKE ? "drive" : "brake";
                double phase = switch (name) {
                    case "drive_start" -> t;
                    case "drive" -> distance / RoverAnimation.SPEC.driveDesign();
                    case "brake" -> t - BRAKE;
                    default -> tickCount + partial;
                };
                var clip = RoverAnimation.clip(name);
                return driver.show(name, clip.raw(), clip.at(phase), 1);
            }

            // As on the piloted Walker, the procedural solver plants the pads and turns the root
            // through 90 degrees. Its drive clips yield to idle while the solver owns the legs.
            walker.striding = true;
            boolean crest = t >= CREST && t < CREST + SpiderWalkerAnimation.clip("climb_top").length();
            var clip = SpiderWalkerAnimation.clip(crest ? "climb_top" : "idle");
            return driver.show(clip.name(), clip.raw(), clip.at(crest ? t - CREST : tickCount + partial), 1);
        });
        main.setSoundKeyframeHandler(event -> {});
        main.setParticleKeyframeHandler(event -> {});
        main.setCustomInstructionKeyframeHandler(event -> {});
        controllers.add(main);
    }

    /** Ponder borrows the paused world's time. Keep the renderer's leg solver on this actor's timeline. */
    private static final class SceneLevel extends WrappedLevel {
        private long time = 32;

        SceneLevel(Level level) {
            super(level);
        }

        @Override
        public long getGameTime() {
            return time;
        }

        @Override
        public int getBrightness(LightLayer layer, BlockPos pos) {
            return getLevel().getBrightness(layer, pos);
        }
    }
}
