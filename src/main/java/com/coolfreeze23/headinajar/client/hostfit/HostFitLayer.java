package com.coolfreeze23.headinajar.client.hostfit;

import com.coolfreeze23.headinajar.client.airship.GeoPiece;
import com.coolfreeze23.headinajar.client.staff.StaffFit;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * 0.8.4: a host's fitting ({@link HostFit}), drawn on the creature's own model as it moves: each piece in its bone's
 * frame, and the seat's frame kept for the jar drawn on it (the pilot's, from the player's own render; a seconded
 * head's, from the host's Post). Added to every living renderer; a creature without a fit costs a map lookup.
 */
public class HostFitLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final Map<ResourceLocation, GeoPiece> GEOS = new HashMap<>();

    public HostFitLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T host, float limbSwing, float limbSwingAmount,
                       float pt, float ageInTicks, float netHeadYaw, float headPitch) {
        // 0.8.4: the fit for the head on it now (a downsized head's small fitting on a small body)
        HostFit.Fit fit = HostFit.of(host);
        if (fit == null || host.isInvisible() || !com.coolfreeze23.headinajar.client.body.HostFx.headHidden(host)) return;
        int overlay = LivingEntityRenderer.getOverlayCoords(host, 0);
        boolean caught = false;
        for (int i = 0; i < fit.pieces().size(); i++) {
            HostFit.Piece piece = fit.pieces().get(i);
            if (piece.seat()) continue;
            GeoPiece geo = GEOS.computeIfAbsent(piece.geo(), GeoPiece::new);
            pose.pushPose();
            if (StaffFit.enter(pose, getParentModel(), piece.frame())) {
                // the model's space is y down and mirrored; the pieces are built y up, their front toward -Z
                pose.scale(-1, -1, 1);
                if (piece.scale() != 1) pose.scale(piece.scale(), piece.scale(), piece.scale());
                // 0.8.4: a piece's own motion, and the seat caught on its bone where the fit says so
                GeoPiece.Hook hook = HostFitMotion.hook(piece.motion(), host, pt, i == fit.seatPiece() ? fit.seatBone() : null);
                geo.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(piece.texture())), light, overlay, 0xFFFFFFFF, piece.bones(), hook);
                if (i == fit.seatPiece()) caught = HostFitMotion.caught();
            }
            pose.popPose();
        }
        if (fit.seat() != null) {
            ENTRY.set(pose.last().pose());
            pose.pushPose();
            if (caught) HostFitMotion.toCaught(pose);
            if (caught || StaffFit.enter(pose, getParentModel(), fit.seat())) {
                settle(pose, fit);
                HostFit.seated(host, pose);
                // 0.8.4: the pieces drawn in the seat's own frame (a small socket round the Reduced Jar's foot, built y up)
                for (HostFit.Piece piece : fit.pieces()) {
                    if (!piece.seat()) continue;
                    GeoPiece geo = GEOS.computeIfAbsent(piece.geo(), GeoPiece::new);
                    geo.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(piece.texture())), light, overlay, 0xFFFFFFFF, piece.bones(),
                            HostFitMotion.hook(piece.motion(), host, pt, null));
                }
                // a downsized head on a body fitted only for a full-size one: a Reducer Bushing steps the socket down
                // (not in the rider's own first-person view: its eye is at the Reduced Jar's middle, under the bushing's rim)
                if (HostFit.bushed(host) && !ridersOwnView(host)) bushing(pose, buffers, light, overlay);
            }
            pose.popPose();
        }
    }

    /** Whether this host carries the camera in first person: its own rider looking out from the jar. */
    private static boolean ridersOwnView(LivingEntity host) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        return mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && mc.getCameraEntity().getVehicle() == host;
    }

    /** 0.8.4: the Reducer Bushing (art/entity/host_fit/), one size for every socket, built y up round the jar's base at the origin. */
    private static final ResourceLocation BUSHING_GEO = com.coolfreeze23.headinajar.HeadInAJar.id("geo/entity/host_fit/reducer_bushing.geo.json"),
            BUSHING_TEXTURE = com.coolfreeze23.headinajar.HeadInAJar.id("textures/entity/host_fit/reducer_bushing.png");

    /**
     * Draws the Reducer Bushing in a seat's frame (y up, the jar's base at the origin, its front toward -Z): a stepped
     * brass collar from a full-size socket down to the Reduced Jar's foot. Nothing before its model has loaded.
     */
    public static void bushing(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        GeoPiece geo = GEOS.computeIfAbsent(BUSHING_GEO, GeoPiece::new);
        geo.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(BUSHING_TEXTURE)), light, overlay, 0xFFFFFFFF, null, null);
    }

    private static final Matrix4f ENTRY = new Matrix4f(), REST = new Matrix4f();
    private static final Vector3f AT = new Vector3f();
    private static final Quaternionf TURN = new Quaternionf(), RESTING = new Quaternionf();
    /** The jar's own up from the model's space (y down and mirrored): half a turn about Z. */
    private static final Quaternionf FLIP = new Quaternionf().rotationZ((float) Math.PI);

    /**
     * The seat's frame as the jar is drawn in it: where the bone puts it, turned as the bone turns (or, by the fit's
     * {@code upright}, part of the way back to how it is turned at rest, while within its {@code upright_within}), and always rigid and at its own size: no
     * stretch from the renderer's scale (a ghast's 4.5) or the bone's animation (a squid's pulse), so the head in it is
     * always 1:1 (the fit's {@code scale}, never below 1, is the only size it takes).
     */
    private void settle(PoseStack pose, HostFit.Fit fit) {
        Matrix4f live = pose.last().pose();
        live.getTranslation(AT);
        // the rotation alone, whatever the renderer's scale (a ghast's 4.5) or the bone's own stretch (a squid's pulse)
        live.getUnnormalizedRotation(TURN);
        if (fit.upright() > 0) {
            ModelPart[] chain = StaffFit.chain(getParentModel(), fit.seat().bone());
            REST.set(ENTRY);
            for (ModelPart p : chain) {
                PartPose r = p.getInitialPose();
                REST.translate(r.x / 16f, r.y / 16f, r.z / 16f).rotate(RESTING.rotationZYX(r.zRot, r.yRot, r.xRot));
            }
            float[] at = fit.seat().at(), rot = fit.seat().rot();
            float d = (float) (Math.PI / 180);
            REST.translate(at[0] / 16f, at[1] / 16f, at[2] / 16f).rotate(RESTING.rotationZYX(rot[2] * d, rot[1] * d, rot[0] * d));
            REST.getUnnormalizedRotation(RESTING);
            // 0.8.4: past the fit's upright_within (a bat turned over to roost) the jar goes over with the bone
            float dot = Math.abs(TURN.dot(RESTING)) / (float) Math.max(1e-6, Math.sqrt(TURN.lengthSquared() * RESTING.lengthSquared()));
            float off = (float) Math.toDegrees(2 * Math.acos(Math.min(1, dot)));
            if (off <= fit.uprightWithin()) TURN.slerp(RESTING, Math.min(1, fit.upright()));
        }
        TURN.mul(FLIP);
        float s = fit.scale();
        pose.last().pose().translation(AT).rotate(TURN).scale(s);
        pose.last().normal().set(TURN);
    }
}
