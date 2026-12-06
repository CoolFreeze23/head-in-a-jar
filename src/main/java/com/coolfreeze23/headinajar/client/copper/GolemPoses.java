package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.client.StrikeClient;
import com.coolfreeze23.headinajar.client.staff.StaffFit;
import com.coolfreeze23.headinajar.client.staff.StaffLayer;
import com.coolfreeze23.headinajar.client.staff.WorkerLines;
import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.staff.work.WorkerNet;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The copper golem's poses, set right after its model's own animation ({@code StaffPoses.after}, from
 * {@code LivingRendererPoseMixin}). The supplier's golem model resets every part each frame before animating, so these
 * may set or add; every move is eased in and out ({@link GolemMotion}). A staff golem keeps vanilla's idle twirl (its
 * synced state stays IDLE); a pose that needs stillness (the lean, the shrug, the scab's hurry, the Wellness ring)
 * takes the twirl out as it comes in, putting the head back where the golem is looking.
 * <p>
 * The golem's glowing eyes are drawn by the supplier's emissive layer through a second copy of the model, which it
 * animates again on its own: before that copy draws, its parts are matched to the posed model's ({@link #match}, from
 * {@code HierarchicalModelPoseMixin}), so the eyes stay on a head that leans, shakes or bows.
 * <p>
 * Side-Eye is posed here too, on any staff worker's head: it follows an unhired golem carrying something past.
 */
public final class GolemPoses {
    /** The golem model posed this frame (its eyes layer's copy is matched to it), or null. */
    private static EntityModel<?> source;
    private static final Map<HierarchicalModel<?>, List<ModelPart>> PARTS = new WeakHashMap<>();

    private GolemPoses() {
    }

    /** From {@code StaffPoses.after}: a copper golem's poses, or a staff worker's Side-Eye. */
    public static void after(EntityModel<?> model, LivingEntity entity, float pt) {
        source = null;
        if (Copper.isGolem(entity)) {
            if (model instanceof HierarchicalModel<?> h && golem(h, entity, pt)) source = model;
            return;
        }
        if (WorkerLines.look(entity) != null) sideEye(model, entity, pt);
    }

    @SubscribeEvent
    public static void post(RenderLivingEvent.Post<?, ?> event) {
        source = null;
    }

    /** From {@code HierarchicalModelPoseMixin}, as a model draws: a second copy of the posed golem model takes its pose. */
    public static void match(HierarchicalModel<?> model) {
        EntityModel<?> from = source;
        if (from == null || from == model || from.getClass() != model.getClass()) return;
        List<ModelPart> a = parts((HierarchicalModel<?>) from), b = parts(model);
        if (a.size() != b.size()) return;
        for (int i = 0; i < a.size(); i++) b.get(i).copyFrom(a.get(i));
    }

    private static List<ModelPart> parts(HierarchicalModel<?> model) {
        return PARTS.computeIfAbsent(model, m -> m.root().getAllParts().toList());
    }

    // --- the golem --------------------------------------------------------------------------------------------------

    /** The parts by name (null when the model is not the golem's shape, as under a model-replacing pack). */
    private record Parts(ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        static Parts of(HierarchicalModel<?> h) {
            ModelPart root = h.root();
            if (!root.hasChild("body") || !root.hasChild("right_leg") || !root.hasChild("left_leg")) return null;
            ModelPart body = root.getChild("body");
            if (!body.hasChild("head") || !body.hasChild("right_arm") || !body.hasChild("left_arm")) return null;
            return new Parts(body, body.getChild("head"), body.getChild("right_arm"), body.getChild("left_arm"),
                    root.getChild("right_leg"), root.getChild("left_leg"));
        }
    }

    private static boolean golem(HierarchicalModel<?> h, LivingEntity golem, float pt) {
        GolemLooks.State s = GolemLooks.peek(golem);
        WorkerLines.Look look = WorkerLines.look(golem);
        if (s == null && look == null) return false;
        if (s == null) s = GolemLooks.state(golem);
        Parts p = Parts.of(h);
        if (p == null) return false;
        float bodyYaw = Mth.rotLerp(pt, golem.yBodyRotO, golem.yBodyRot);
        float lookYaw = Mth.wrapDegrees(Mth.rotLerp(pt, golem.yHeadRotO, golem.yHeadRot) - bodyYaw) * Mth.DEG_TO_RAD;
        float lookPitch = Mth.lerp(pt, golem.xRotO, golem.getXRot()) * Mth.DEG_TO_RAD;

        // the moves' weights this frame
        boolean picket = look != null && look.has(WorkerNet.PICKET) && heldSign(golem);
        float held = carry(golem, s, look != null && ((look.has(WorkerNet.CARRYING) && !s.cargo.isEmpty()) || picket), pt);
        float lean = GolemMotion.lean(GolemLooks.since(s.leanAt, pt));
        float shrugT = GolemLooks.since(s.shrugAt, pt);
        float shrug = GolemMotion.shrugArm(shrugT);
        float scab = GolemMotion.toggle(s.scab, GolemLooks.since(s.scabAt, pt), GolemMotion.SCAB_EASE);
        float sinceWell = GolemLooks.since(s.wellAt, pt);
        float stand = wellness(s, 1, sinceWell, GolemMotion.WELL_EASE);
        float sit = wellness(s, 2, sinceWell, GolemMotion.SIT_EASE);

        // the twirl out first, where a pose wants the golem still: the head back on where it looks
        float still = Math.max(Math.max(lean, shrug), Math.max(scab, Math.max(stand, sit)));
        if (still > 0) {
            p.body.yRot = Mth.lerp(still, p.body.yRot, 0);
            p.head.yRot = Mth.lerp(still, p.head.yRot, lookYaw);
            p.head.xRot = Mth.lerp(still, p.head.xRot, lookPitch);
        }
        // 6 The Post, Visibly (and the picket card): both arms in vanilla's held pose, a quarter of the walk's swing kept
        if (held > 0.001f) {
            heldArm(p.rightArm, 1, held);
            heldArm(p.leftArm, -1, held);
        }
        // 7 Lean In: tipped in toward the chest, arms to it
        if (lean > 0) {
            p.body.xRot += GolemMotion.LEAN_BODY_X * lean;
            p.head.xRot += GolemMotion.LEAN_HEAD_X * lean;
            arm(p.rightArm, GolemMotion.HELD_X, GolemMotion.HELD_Y, GolemMotion.HELD_Z, lean);
            arm(p.leftArm, GolemMotion.HELD_X, -GolemMotion.HELD_Y, -GolemMotion.HELD_Z, lean);
            if (s.leanTo != null) {
                float turn = Mth.clamp(Mth.wrapDegrees(yawTo(golem, s.leanTo) - bodyYaw) * Mth.DEG_TO_RAD, -GolemMotion.LEAN_TURN, GolemMotion.LEAN_TURN);
                p.body.yRot = Mth.lerp(lean, p.body.yRot, turn);
            }
        }
        // 8 Nowhere to Put It: the item up to its face, the head shaken twice
        if (shrug > 0) {
            arm(p.rightArm, GolemMotion.SHRUG_ARM_X, GolemMotion.SHRUG_ARM_Y, 0, shrug);
            p.head.yRot += GolemMotion.shake(shrugT);
        }
        // 12 Head Down, Walking Fast: the head ducked (the antenna forward like a hunched collar), the arms tucked in
        if (scab > 0) {
            p.head.xRot += GolemMotion.SCAB_HEAD_X * scab;
            p.rightArm.zRot += GolemMotion.SCAB_ARM_Z * scab;
            p.leftArm.zRot -= GolemMotion.SCAB_ARM_Z * scab;
        }
        // 14 Arms Out: arms out to the sides, palms up, looking up at the rod
        if (stand > 0) {
            arm(p.rightArm, GolemMotion.WELL_ARM_X, 0, GolemMotion.WELL_ARM_Z, stand);
            arm(p.leftArm, GolemMotion.WELL_ARM_X, 0, -GolemMotion.WELL_ARM_Z, stand);
            p.head.xRot = Mth.lerp(stand, p.head.xRot, GolemMotion.WELL_HEAD_X);
        }
        // 16 the Sit-In: down on the ground in the rain, legs out, arms on its knees
        if (sit > 0) {
            p.body.y += GolemMotion.SIT_DROP * sit;
            p.body.z += GolemMotion.SIT_BACK * sit;
            for (ModelPart leg : new ModelPart[]{p.rightLeg, p.leftLeg}) {
                leg.y += GolemMotion.SIT_LEG_DROP * sit;
                leg.z += GolemMotion.SIT_LEG_FORWARD * sit;
                leg.xRot = Mth.lerp(sit, leg.xRot, GolemMotion.SIT_LEG_X);
            }
            arm(p.rightArm, GolemMotion.SIT_ARM_X, 0, 0, sit);
            arm(p.leftArm, GolemMotion.SIT_ARM_X, 0, 0, sit);
            p.head.xRot += GolemMotion.SIT_HEAD_X * sit;
        }
        return true;
    }

    /** A Wellness pose's weight: easing in while the golem is in it, out for a while after it left it. */
    private static float wellness(GolemLooks.State s, int which, float since, float ease) {
        if (s.wellness == which) return GolemMotion.toggle(true, since, ease);
        if (s.wellnessWas == which) return GolemMotion.toggle(false, since, ease);
        return 0;
    }

    /** Whether this species holds a picket sign in its fit (the golem's card). */
    private static boolean heldSign(LivingEntity e) {
        StrikeClient.Fit fit = StrikeClient.of(e.getType());
        return fit != null && fit.sign() != null && fit.sign().held();
    }

    /** The carry blend, chased in and out (1 - e^(-k t), t in seconds) so picking up and setting down never snap. */
    static float carry(LivingEntity e, GolemLooks.State s, boolean on, float pt) {
        float now = e.tickCount + pt;
        float dt = Float.isNaN(s.carryAt) ? 1 : Mth.clamp(now - s.carryAt, 0, 5);
        if (Float.isNaN(s.carryAt) && on) s.carry = 1;
        s.carryAt = now;
        s.carry += ((on ? 1 : 0) - s.carry) * (1 - (float) Math.exp(-dt / 20f * GolemMotion.CARRY_EASE_K));
        return s.carry;
    }

    /** An arm to vanilla's held pose, keeping a quarter of the walk's swing; side 1 the right arm, -1 the left. */
    private static void heldArm(ModelPart arm, int side, float w) {
        float swing = arm.xRot * GolemMotion.CARRY_SWING;
        arm(arm, GolemMotion.HELD_X + swing, side * GolemMotion.HELD_Y, side * GolemMotion.HELD_Z, w);
    }

    private static void arm(ModelPart arm, float x, float y, float z, float w) {
        arm.xRot = Mth.lerp(w, arm.xRot, x);
        arm.yRot = Mth.lerp(w, arm.yRot, y);
        arm.zRot = Mth.lerp(w, arm.zRot, z);
    }

    /** Minecraft's yaw (degrees) from an entity to a point. */
    static float yawTo(Entity e, Vec3 to) {
        return (float) (Mth.atan2(to.z - e.getZ(), to.x - e.getX()) * Mth.RAD_TO_DEG) - 90;
    }

    // --- 11 Side-Eye ------------------------------------------------------------------------------------------------

    private static void sideEye(EntityModel<?> model, LivingEntity worker, float pt) {
        GolemLooks.Watch w = GolemLooks.watch(worker);
        if (w == null) return;
        ModelPart head = StaffLayer.head(model, StaffFit.of(worker.getType()));
        if (head == null) return;
        float now = worker.tickCount + pt;
        float dt = Float.isNaN(w.at) ? 0 : Mth.clamp(now - w.at, 0, 5);
        w.at = now;
        Entity golem = w.target >= 0 ? worker.level().getEntity(w.target) : null;
        if (golem != null && !GolemLooks.carryingUnhired(golem)) golem = null;
        float bodyYaw = Mth.rotLerp(pt, worker.yBodyRotO, worker.yBodyRot);
        if (golem != null) {
            float rel = Mth.wrapDegrees(yawTo(worker, golem.getPosition(pt)) - bodyYaw) * Mth.DEG_TO_RAD;
            w.yaw = GolemMotion.chase(w.yaw, Mth.clamp(rel, -GolemMotion.SIDE_MAX, GolemMotion.SIDE_MAX), dt);
        } else {
            // back to where it was looking, at the same rate
            float own = Mth.wrapDegrees(Mth.rotLerp(pt, worker.yHeadRotO, worker.yHeadRot) - bodyYaw) * Mth.DEG_TO_RAD;
            w.yaw = GolemMotion.chase(w.yaw, Mth.clamp(own, -GolemMotion.SIDE_MAX, GolemMotion.SIDE_MAX), dt);
            if (Math.abs(w.yaw - own) < 0.01f) {
                w.weight = 0;
                return;
            }
        }
        w.weight = golem != null ? 1 : w.weight;
        head.yRot = Mth.lerp(w.weight, head.yRot, w.yaw);
        if (model instanceof HumanoidModel<?> hm) hm.hat.copyFrom(hm.head);
    }
}
