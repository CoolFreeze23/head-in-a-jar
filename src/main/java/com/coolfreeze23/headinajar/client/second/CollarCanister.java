package com.coolfreeze23.headinajar.client.second;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.JarRenderer;
import com.coolfreeze23.headinajar.client.hostfit.HostFit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Secondment Collar's 2 x 3 x 2 px broth canister, with its sight glass facing out. It follows the bayonet
 * when there is one. On a fixed seat it stands on the back lip or, where the back is obstructed, a side bracket.
 * <p>
 * The art's sheet {@link #SHEET} (16 x 16) holds the four steps as vanilla box UV blocks of 8 x 5 at (0, 0), (8, 0),
 * (0, 5) and (8, 5); the sight glass is each box's whole +z face (u 6-8, v 2-5), the ring's back. Should the sheet be
 * missing from the resources (a pack that drops it), a plain copper stand-in is drawn (chosen once each resource load).
 */
public final class CollarCanister {
    public static final ResourceLocation SHEET = HeadInAJar.id("textures/entity/secondment_canister.png");
    private static final ResourceLocation STAND_IN = ResourceLocation.withDefaultNamespace("textures/block/copper_block.png");
    /** Each step's corner on the sheet: full, two thirds, one third, empty. */
    private static final int[][] STEPS = {{0, 0}, {8, 0}, {0, 5}, {8, 5}};
    private static ModelPart[] parts;
    private static boolean artSheet;

    private CollarCanister() {
    }

    /** Centre of the canister's foot, in pixels from the seat. Side brackets also need a fore/aft offset. */
    private enum Mount {
        WIDE(8, 1.5f), COMPACT(6.5f, 1.5f), BUSHING(5.5f, 2.5f),
        CUP(5.5f, 2), DOME(5.5f, 1), SMALL_CLAMP(6, 3), CHEEK(7, 4, 2),
        RIM(8, 2), PLATE(8, 1), CAVE(8, 1.4f), HULL(8.5f, 3), CUFF(9, 3), FLOOR(8.5f, 0),
        RAIL(8.5f, 2, 2.5f), CLAW(7.5f, 2, 2.5f), TALL_CLAW(7.75f, 3, 2.5f),
        SMALL_CLAW(5, 3, 2), SMALL_TALL_CLAW(5, 3, 2.5f);

        final float radius, height, sideZ;

        Mount(float radius, float height) {
            this(radius, height, 0);
        }

        Mount(float radius, float height, float sideZ) {
            this.radius = radius;
            this.height = height;
            this.sideZ = sideZ;
        }
    }

    private static final String GEO = "geo/entity/host_fit/";

    /** Follow the fitted receiver, so shared fittings and the alternate nautilus seat use the same coordinates. */
    private static Mount mount(LivingEntity host, JarRenderer.Shape shape, boolean ring) {
        if (ring) return shape == JarRenderer.COMPACT ? Mount.COMPACT : Mount.WIDE;
        if (shape.reduced() && !HostFit.hasReduced(host.getType())) return Mount.BUSHING;
        HostFit.Fit fit = HostFit.of(host.getType(), shape.reduced());
        String geo = fit == null || fit.pieces().isEmpty() ? "" : fit.pieces().getFirst().geo().getPath();
        if (shape.reduced()) return switch (geo) {
            case GEO + "sonar_dome.geo.json" -> Mount.DOME;
            case GEO + "special_annexe_small.geo.json" -> Mount.SMALL_CLAMP;
            case GEO + "nautilus_mouth_small.geo.json" -> Mount.CHEEK;
            case GEO + "special_blast_collar_small.geo.json" -> Mount.SMALL_CLAW;
            case GEO + "personnel_gorget_tall_small.geo.json" -> Mount.SMALL_TALL_CLAW;
            default -> Mount.CUP;
        };
        return switch (geo) {
            case GEO + "special_cradle.geo.json", GEO + "special_frog_saddle.geo.json",
                 GEO + "special_harness.geo.json", GEO + "special_turtle_saddle.geo.json" -> Mount.PLATE;
            case GEO + "special_annexe_cave.geo.json" -> Mount.CAVE;
            case GEO + "special_hull.geo.json" -> Mount.HULL;
            case GEO + "nautilus_mount.geo.json" -> Mount.CUFF;
            case GEO + "special_cage.geo.json" -> Mount.FLOOR;
            case GEO + "nautilus_mouth.geo.json" -> Mount.RAIL;
            case GEO + "special_blast_collar.geo.json" -> Mount.CLAW;
            case GEO + "personnel_gorget_tall.geo.json" -> Mount.TALL_CLAW;
            default -> Mount.RIM;
        };
    }

    private static ModelPart part(int u, int v) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("canister", CubeListBuilder.create().texOffs(u, v).addBox(-1, -3, -1, 2, 3, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("canister");
    }

    private static void bake() {
        artSheet = Minecraft.getInstance().getResourceManager().getResource(SHEET).isPresent();
        parts = new ModelPart[4];
        for (int s = 0; s < 4; s++) {
            int u = artSheet ? STEPS[s][0] : 0, v = artSheet ? STEPS[s][1] : 0;
            parts[s] = part(u, v);
        }
    }

    /** The seat is at the origin, facing -Z. Only the free ring turns in its socket. */
    static void render(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity host, JarRenderer.Shape shape,
                       boolean ring, int step, float twist) {
        if (parts == null) bake();
        ModelPart part = parts[Math.max(0, Math.min(3, step))];
        Mount mount = mount(host, shape, ring);
        pose.pushPose();
        if (ring) {
            pose.mulPose(Axis.YP.rotation(-twist));
            pose.translate(0, 0.001f, 0); // same model offset as CollarRing
        }
        if (mount.sideZ != 0) {
            pose.translate(0, 0, mount.sideZ / 16f);
            pose.mulPose(Axis.YP.rotationDegrees(90));
        }
        pose.translate(0, mount.height / 16f, mount.radius / 16f);
        pose.scale(-1, -1, 1);
        part.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(artSheet ? SHEET : STAND_IN)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** Whether the art's sheet is drawn (false: the stand-in). For the harness. */
    public static boolean artSheet() {
        if (parts == null) bake();
        return artSheet;
    }

    /** Forgets the baked parts after a resource reload (called with the ring's). */
    public static void reset() {
        parts = null;
    }
}
