package com.coolfreeze23.headinajar.copper;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

/**
 * 0.8.4, the statues' and the furniture's looks: where things go, as plain numbers (both sides; the client draws with
 * them, the tests check them).
 * <p>
 * <b>The statue's frames.</b> Every look worn by a statue is authored on the standing golem in the looks' frame
 * (art/entity/copper_looks/golem_frame.py: px, the block's bottom centre, y up, the face toward -Z, +X the golem's own
 * right), which is the statue's space once its block is turned by its facing ({@link #yaw}). A statue petrified in
 * another pose has its body and head elsewhere; {@link #frame} is the matrix taking a point authored on the standing
 * golem's body (or head) to the same point on that pose's body (or head). The poses' parts are vanilla 26.2's
 * {@code CopperGolemModel} layer definitions (the supplier's are the same numbers), which the statue draws through a
 * half turn about z ({@code root.zRot = PI}): so a frame is that turn, the pose's part chain (each part's offset, then
 * its rotation Z, Y, X, as {@code ModelPart.translateAndRotate}), the box's shift against the standing box, the
 * standing chain undone, and the half turn again.
 * <ul>
 * <li>standing and star: the entity's own body and head;</li>
 * <li>running: the body leans in {@code body_r1} (offset (1.1, 0.1, 0.7) from the body at (-1.064, -5, 0), turned
 * (0.1204, -0.0064, -0.0779)); the head hangs from the body at (0.7, -5.6, -1.8), forward of the lean;</li>
 * <li>sitting: the body is 3 px lower and deeper (its front plate at z -6.525 in its part, 6 px tall from -4 to 2):
 * the standing body's front is put on that plate; the head sits 2 px lower and 2.325 forward in its part.</li>
 * </ul>
 */
public final class LookFrames {
    public static final int BODY = 0, HEAD = 1;

    /** One part chain link: offset (px) and rotation (radians), as a {@code PartPose}. */
    private record Link(float x, float y, float z, float xr, float yr, float zr) {
        static Link at(float x, float y, float z) {
            return new Link(x, y, z, 0, 0, 0);
        }
    }

    private record Part(List<Link> chain, Vector3f shift) {
    }

    private static final Link STD_BODY = Link.at(0, -5, 0), STD_HEAD = Link.at(0, -6, 0);
    private static final Part[][] PARTS = {
            // standing
            {new Part(List.of(STD_BODY), new Vector3f()), new Part(List.of(STD_BODY, STD_HEAD), new Vector3f())},
            // sitting
            {new Part(List.of(Link.at(0, -3, 2.325f)), new Vector3f(0, 2, -3.525f)),
                    new Part(List.of(Link.at(0, -3, 2.325f), Link.at(0, -6, -0.2f)), new Vector3f(0, 2, -2.325f))},
            // running
            {new Part(List.of(Link.at(-1.064f, -5, 0), new Link(1.1f, 0.1f, 0.7f, 0.1204f, -0.0064f, -0.0779f)), new Vector3f(-0.02f, -0.116f, -0.5f)),
                    new Part(List.of(Link.at(-1.064f, -5, 0), Link.at(0.7f, -5.6f, -1.8f)), new Vector3f(0, -0.1f, 0))},
            // star
            {new Part(List.of(STD_BODY), new Vector3f()), new Part(List.of(STD_BODY, STD_HEAD), new Vector3f())},
    };
    /** The star statue's right arm (raised 110 degrees), and its hand: the arm box's far end in {@code right_arm_r1}. */
    private static final List<Link> STAR_RIGHT_ARM = List.of(STD_BODY, Link.at(-4, -6, 0), new Link(1, 1, 0, 0, 0, 1.9199f));
    private static final Vector3f STAR_HAND = new Vector3f(0, 5, 0);

    private LookFrames() {
    }

    /**
     * The turn (degrees about +Y, as {@code Axis.YP}) that takes a look's frame (face toward -Z) to a block facing
     * {@code facing}: the statue's renderer's {@code -facing.getOpposite().toYRot()}, the same as a block model turned
     * by its facing (north 0, east -90).
     */
    public static float yaw(Direction facing) {
        return 180 - facing.toYRot();
    }

    /** Model space (y down) to the looks' frame (y up, +X the golem's right) and back: a half turn about z. */
    private static Matrix4f flip(Matrix4f m) {
        return m.rotateZ((float) Math.PI);
    }

    private static Matrix4f chain(Matrix4f m, List<Link> links) {
        for (Link l : links) {
            m.translate(l.x, l.y, l.z);
            if (l.xr != 0 || l.yr != 0 || l.zr != 0) m.rotate(new Quaternionf().rotationZYX(l.zr, l.yr, l.xr));
        }
        return m;
    }

    /**
     * The frame (px, the looks' frame) taking a point authored on the standing golem's {@code part} ({@link #BODY} or
     * {@link #HEAD}) to the same point on the statue's {@code pose} ({@link Copper#STANDING} .. {@link Copper#STAR}).
     */
    public static Matrix4f frame(int pose, int part) {
        Part p = PARTS[Math.max(0, Math.min(3, pose))][part];
        Matrix4f m = flip(new Matrix4f());
        chain(m, p.chain());
        m.translate(p.shift());
        // the standing chain undone (it is translations only)
        for (Link l : PARTS[0][part].chain()) m.translate(-l.x, -l.y, -l.z);
        return flip(m);
    }

    /** Where a point authored on the standing golem's part lands on a statue in {@code pose} (px, the looks' frame). */
    public static Vector3f place(int pose, int part, float x, float y, float z) {
        return frame(pose, part).transformPosition(new Vector3f(x, y, z));
    }

    /** The star statue's raised right hand (px, the looks' frame): where its bunting is tied. */
    public static Vector3f starHand() {
        Matrix4f m = flip(new Matrix4f());
        chain(m, STAR_RIGHT_ARM);
        return m.transformPosition(new Vector3f(STAR_HAND));
    }

    // ---- the shelf -------------------------------------------------------------------------------------------------

    /** A shelf's slots are 5 px apart (26.2's ShelfRenderer, 0.3125 blocks), slot 0 on its own left (this frame's +X). */
    public static final float SLOT_STEP = 5;
    /** Where the shelf draws its items, from the block's centre toward its back (the supplier's 0.27 blocks). */
    public static final float ITEM_Z = 0.27f * 16;
    /** The bottom ledge (px, the shelf's frame: its open front toward -Z): its top, its front face, the back board. */
    public static final float LEDGE_TOP = 4, LEDGE_FRONT = 3, BACK = 5;

    /** A shelf slot's centre across the shelf (px, the shelf's frame, front toward -Z). */
    public static float slotX(int slot) {
        return -(slot - 1) * SLOT_STEP;
    }

    // ---- the Records Clerk's stage ---------------------------------------------------------------------------------

    /** The copper stages' names, as vanilla saves a golem's {@code weather_state} and names its textures. */
    public static final List<String> STAGES = List.of("unaffected", "exposed", "weathered", "oxidized");

    /**
     * A golem head's copper stage from a record (0-3, 0 when it says nothing): the golem's own {@code weather_state}
     * (its name, as 26.2 and the supplier save it), else an int {@code CopperStage}.
     */
    public static int stage(CompoundTag tag) {
        if (tag == null) return 0;
        if (tag.contains("weather_state")) {
            int i = STAGES.indexOf(tag.getString("weather_state"));
            if (i >= 0) return i;
        }
        return tag.contains("CopperStage") ? Math.max(0, Math.min(3, tag.getInt("CopperStage"))) : 0;
    }

    /**
     * The places a golem texture of another stage could be, found from the unaffected one's path (never a file name
     * of our own): 26.2 names them {@code copper_golem_exposed.png}, the supplier {@code exposed_copper_golem.png}.
     */
    public static List<ResourceLocation> stageTextures(ResourceLocation unaffected, int stage) {
        if (stage <= 0 || stage > 3) return List.of(unaffected);
        String path = unaffected.getPath(), name = STAGES.get(stage);
        int slash = path.lastIndexOf('/') + 1;
        String dir = path.substring(0, slash), file = path.substring(slash);
        String stem = file.endsWith(".png") ? file.substring(0, file.length() - 4) : file;
        return List.of(unaffected.withPath(dir + stem + "_" + name + ".png"), unaffected.withPath(dir + name + "_" + file));
    }
}
