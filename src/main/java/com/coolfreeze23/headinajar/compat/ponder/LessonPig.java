package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.client.staff.WorkerLines;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A scene-local hauler. Ponder supplies the previous position and advances tickCount even while paused. */
final class LessonPig extends Pig implements WorkerLines.Preview {
    private final WorkerLines.Look badge = new WorkerLines.Look();
    private boolean hired;
    private Vec3 from, destination;
    private int age, turnTicks, travelTicks;
    private float initialYaw, turn;
    private int nod;

    static LessonPig create(Level level) {
        return new LessonPig(level);
    }

    private LessonPig(Level level) {
        super(EntityType.PIG, level);
        setSilent(true);
        setNoGravity(true);
        setNoAi(true);
        setOnGround(true);
        badge.colour = 0x36a89b;
    }

    @Override
    public WorkerLines.Look uniform() {
        return hired ? badge : null;
    }

    void hire(boolean value) {
        hired = value;
        badge.bits = 0;
    }

    void carry(boolean value) {
        badge.bits = value ? WorkerNet.CARRYING : 0;
    }

    void nod() {
        nod = 10;
    }

    /** Turn at the previous stop, then take a straight, measured walk. Never rotate through the long arc. */
    void headFor(Vec3 point, int turning, int walking) {
        from = position();
        destination = point;
        initialYaw = getYRot();
        turn = Mth.wrapDegrees(LessonMotion.yaw(point.subtract(from)) - initialYaw);
        turnTicks = turning;
        travelTicks = walking;
        age = 0;
    }

    @Override
    public void tick() {
        yBodyRotO = yBodyRot;
        yHeadRotO = yHeadRot;
        yRotO = getYRot();
        xRotO = getXRot();
        xo = getX();
        yo = getY();
        zo = getZ();
        float stride = 0;
        if (destination != null) {
            ++age;
            if (age <= turnTicks) {
                float body = initialYaw + turn * (float) LessonMotion.smooth(age / (double) turnTicks);
                float head = initialYaw + turn * (float) LessonMotion.smooth(Math.min(1, (age + 1d) / turnTicks));
                setYRot(body);
                yBodyRot = body;
                yHeadRot = head;
            } else if (age <= turnTicks + travelTicks) {
                double t = LessonMotion.progress(age - turnTicks, travelTicks);
                Vec3 next = from.lerp(destination, t);
                // A pig's six-pixel legs need a shorter step than a biped. Drive both phase and swing
                // from this tick's displacement, without coasting after the last hoof lands.
                stride = (float) Math.min(1, next.distanceTo(position()) * 7.2);
                setPos(next);
            } else destination = null;
        }
        walkAnimation.update(stride, 1);
        setXRot(nod > 0 ? 23 * Mth.sin((10 - nod--) * Mth.PI / 10) : 0);
    }
}
