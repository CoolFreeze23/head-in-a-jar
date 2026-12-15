package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;

import java.util.EnumSet;
import java.util.Set;

/**
 * The life-support jar in model space (y down, the ground at y = 24, 16 units to a block).
 * The jar texture is 64x64; the head layer uses the player's skin.
 */
public final class JarModel {
    public static final ModelLayerLocation JAR = new ModelLayerLocation(HeadInAJar.id("jar"), "main");
    public static final ModelLayerLocation HEAD = new ModelLayerLocation(HeadInAJar.id("jar"), "head");
    public static final ModelLayerLocation STUMP = new ModelLayerLocation(HeadInAJar.id("neck_stump"), "main");

    // The steel plates close the glass. Leave the mouth open when a host lifts the lid.
    private static final Set<Direction> GLASS_FACES = Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
    // Model Y increases toward the base, so DOWN is the meniscus and UP would overlap the plate.
    public static final Set<Direction> FLUID_FACES = Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN);
    // Each fitting sits flush against a glass wall. Draw the wall once, without a coplanar inner face.
    private static final Set<Direction> RIGHT_PIPE = EnumSet.complementOf(EnumSet.of(Direction.WEST));
    private static final Set<Direction> LEFT_PIPE = EnumSet.complementOf(EnumSet.of(Direction.EAST));
    private static final Set<Direction> STATUS_LIGHT = EnumSet.complementOf(EnumSet.of(Direction.NORTH));

    /** Neck pivot height of the head inside the jar, in model units. */
    public static final float NECK_Y = 22.0f;
    /** Four little wheels under the base plate (jar model space: y down, the base's underside at 24). */
    public static final net.minecraft.client.model.geom.ModelLayerLocation WHEELS =
            new net.minecraft.client.model.geom.ModelLayerLocation(com.coolfreeze23.headinajar.HeadInAJar.id("jar_wheels"), "main");

    public static net.minecraft.client.model.geom.builders.LayerDefinition wheels() {
        var mesh = new net.minecraft.client.model.geom.builders.MeshDefinition();
        var root = mesh.getRoot();
        int i = 0;
        for (float x : new float[]{-6.5f, 4.5f}) {
            for (float z : new float[]{-3.5f, 3.5f}) {
                // a tyre (texture 0,0) and its hub cap (0,10)
                root.addOrReplaceChild("wheel_" + i++, net.minecraft.client.model.geom.builders.CubeListBuilder.create()
                        .texOffs(0, 0).addBox(0, -2, -2, 2, 4, 4)
                        .texOffs(0, 10).addBox(x < 0 ? -0.3f : 1.3f, -1, -1, 1, 2, 2), net.minecraft.client.model.geom.PartPose.offset(x, 25.0f, z));
            }
        }
        root.addOrReplaceChild("axle", net.minecraft.client.model.geom.builders.CubeListBuilder.create().texOffs(0, 16)
                .addBox(-4.5f, -0.5f, -4.5f, 9, 1, 9), net.minecraft.client.model.geom.PartPose.offset(0, 24.5f, 0));
        return net.minecraft.client.model.geom.builders.LayerDefinition.create(mesh, 64, 32);
    }

    public static LayerDefinition jar() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("frame", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5.5f, 23.0f, -5.5f, 11, 1, 11)        // base plate
                .texOffs(0, 12).addBox(-5.5f, 11.0f, -5.5f, 11, 1, 11)       // lid
                .texOffs(44, 0).addBox(-1.5f, 9.5f, -1.5f, 3, 2, 3)          // valve
                .texOffs(44, 5).addBox(5.0f, 15.0f, -0.5f, 1, 6, 1, RIGHT_PIPE)
                .texOffs(52, 5).addBox(-6.0f, 15.0f, -0.5f, 1, 6, 1, LEFT_PIPE)
                .texOffs(44, 14).addBox(-1.0f, 22.0f, 5.0f, 2, 1, 1, STATUS_LIGHT),
                PartPose.ZERO);
        root.addOrReplaceChild("fluid", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-4.5f, 16.5f, -4.5f, 9, 6.5f, 9, FLUID_FACES),
                PartPose.ZERO);
        root.addOrReplaceChild("glass", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-5.0f, 12.0f, -5.0f, 10, 11, 10, GLASS_FACES),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /**
     * 0.8.4: the Reduced Jar, its own model at whole pixels (never the jar above drawn smaller), for a downsized head:
     * 8 px of glass where the Life Support Jar shows 13, 7 tall, on a 9 px steel base, 10 px to the valve's top, so the
     * head at 0.6 (4.8 px, 5.3 with the hat layer) turns right round inside it. Its base's underside is at y = 24 and its
     * saline's bottom at 23, as the other jars' are. Texture {@code jar_reduced.png}, 64x64, laid out as {@link #jar()}'s.
     */
    public static final ModelLayerLocation REDUCED = new ModelLayerLocation(HeadInAJar.id("jar"), "reduced");
    /** The Reduced Jar's full saline's top (px, y down): its own level, as the other jars' {@code SALINE_TOP}. */
    public static final float REDUCED_SALINE_TOP = 18.0f;

    public static LayerDefinition reduced() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("frame", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, 23.0f, -4.5f, 9, 1, 9)          // base plate (steel)
                .texOffs(0, 12).addBox(-4.5f, 15.0f, -4.5f, 9, 1, 9)         // lid (the stencilled 60% on top)
                .texOffs(44, 0).addBox(-1.0f, 14.0f, -1.0f, 2, 1, 2)          // valve
                .texOffs(44, 5).addBox(4.0f, 18.0f, -0.5f, 1, 4, 1, RIGHT_PIPE)
                .texOffs(52, 5).addBox(-5.0f, 18.0f, -0.5f, 1, 4, 1, LEFT_PIPE)
                .texOffs(44, 14).addBox(-1.0f, 22.0f, 4.0f, 2, 1, 1, STATUS_LIGHT),
                PartPose.ZERO);
        root.addOrReplaceChild("fluid", CubeListBuilder.create()
                .texOffs(0, 46).addBox(-3.5f, REDUCED_SALINE_TOP, -3.5f, 7, 23 - REDUCED_SALINE_TOP, 7, FLUID_FACES),
                PartPose.ZERO);
        root.addOrReplaceChild("glass", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-4.0f, 16.0f, -4.0f, 8, 7, 8, GLASS_FACES),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    /**
     * 0.8.4: the Overflow Bells, for a head too big for its jar's glass (a ravager's, a sniffer's), at its true size. Each
     * its own model at whole pixels, {@code n} px of room inside (16, 24: one block, one and a half), standing on
     * the ground where the jar would: a steel collar {@code n+6} across and 3 tall (y 21..24, the head's neck on its top),
     * {@code n+2} of glass on it up to y {@code 19-n}, a steel post up each corner (1 px in from the collar's edge), a lid
     * {@code n+6} across and the jar's
     * copper valve on it, 4 x 2. The saline stands 1 px in from the glass, up to {@code 20-n}. Textures
     * {@code jar_bell_s/m.png}, 256x256, one layout for both (art/entity/jar_bell). There is no Bell L: two blocks of glass
     * on a one-block jar read on film as something a player walks through, so a head too big for the M is a giant's,
     * reduced on intake (form/BigHeads).
     */
    public static final ModelLayerLocation[] BELL = {new ModelLayerLocation(HeadInAJar.id("jar"), "bell_s"),
            new ModelLayerLocation(HeadInAJar.id("jar"), "bell_m")};
    public static final int[] BELL_ROOM = {16, 24};

    public static LayerDefinition bell(int n) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        float c = (n + 6) / 2f, g = (n + 2) / 2f, top = 19 - n;
        root.addOrReplaceChild("frame", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-c, 21.0f, -c, n + 6, 3, n + 6)                  // collar
                .texOffs(0, 42).addBox(-c, top - 1, -c, n + 6, 1, n + 6)              // lid
                .texOffs(160, 0).addBox(-2.0f, top - 3, -2.0f, 4, 2, 4)               // valve
                .texOffs(160, 8).addBox(g, top, g, 1, n + 2, 1)                       // post, back left
                .texOffs(160, 8).addBox(-g - 1, top, g, 1, n + 2, 1)                  // post, back right
                .texOffs(160, 8).addBox(g, top, -g - 1, 1, n + 2, 1)                  // post, front left
                .texOffs(160, 8).addBox(-g - 1, top, -g - 1, 1, n + 2, 1),            // post, front right
                PartPose.ZERO);
        root.addOrReplaceChild("fluid", CubeListBuilder.create()
                .texOffs(0, 151).addBox(-n / 2f, top + 1, -n / 2f, n, n + 1, n, FLUID_FACES),
                PartPose.ZERO);
        root.addOrReplaceChild("glass", CubeListBuilder.create()
                .texOffs(0, 82).addBox(-g, top, -g, n + 2, n + 2, n + 2, GLASS_FACES),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 256, 256);
    }

    public static LayerDefinition head() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8),
                PartPose.offset(0, NECK_Y, 0));
        root.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.4f)),
                PartPose.offset(0, NECK_Y, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    /** The cut neck on top of a Headless Body, in the body's model space (the neck at y = 0). */
    public static LayerDefinition stump() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("stump", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5f, -1.0f, -2.0f, 5, 1, 4)
                .texOffs(0, 5).addBox(-1.5f, -1.6f, -1.0f, 3, 1, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16);
    }

    /** Relay Goggles strapped round the head, pivoting with it (texture 64x32). */
    public static LayerDefinition goggles() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("goggles", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.3f, -5.4f, -4.3f, 8.6f, 2, 8.6f)
                .texOffs(0, 12).addBox(-3.6f, -5.9f, -4.6f, 3, 3, 1)
                .texOffs(8, 12).addBox(0.6f, -5.9f, -4.6f, 3, 3, 1)
                .texOffs(16, 12).addBox(2.5f, -10.5f, 0.5f, 1, 3, 1), PartPose.offset(0, NECK_Y, 0));
        return LayerDefinition.create(mesh, 64, 32);
    }

    /** The Collar Cam bolted on the neck of a body, in the body part's space (neck at y = 0, front is -Z; texture 32x32). */
    public static LayerDefinition collar() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("collar", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0f, -1.6f, -2.5f, 6, 2, 5)
                .texOffs(0, 8).addBox(-1.0f, -2.8f, -3.4f, 2, 2, 1)
                .texOffs(8, 8).addBox(1.6f, -3.8f, 0.5f, 1, 2, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    public static final ModelLayerLocation GOGGLES = new ModelLayerLocation(HeadInAJar.id("relay_goggles"), "main");
    public static final ModelLayerLocation COLLAR = new ModelLayerLocation(HeadInAJar.id("collar_cam"), "main");

    public record Parts(ModelPart frame, ModelPart fluid, ModelPart glass) {
        public static Parts of(ModelPart root) {
            return new Parts(root.getChild("frame"), root.getChild("fluid"), root.getChild("glass"));
        }
    }

    private JarModel() {
    }
}
