package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.mecha.HopperNet;
import com.coolfreeze23.headinajar.mecha.HopperSounds;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.animation.keyframe.event.data.ParticleKeyframeData;
import software.bernie.geckolib.animation.keyframe.event.data.SoundKeyframeData;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.util.RenderUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Renders the Golden Parachute and both Redundancy Package canopies at the carrier's feet.
 * The server supplies the state and deployment age. Drift steers the canopy and proximity to the ground
 * triggers the flare. Folded cloth stays at the landing point while the carrier moves on.
 * When the pilot looks down through the canopy, only the cloth fades.
 */
public final class Parachute {
    private static final ResourceLocation GEO = HeadInAJar.id("geo/entity/golden_parachute.geo.json");
    private static final ResourceLocation ANIMATIONS = HeadInAJar.id("animations/entity/golden_parachute.animation.json");
    private static final ResourceLocation TEXTURE = HeadInAJar.id("textures/entity/golden_parachute.png");

    /**
     * How a canopy is drawn over what it carries: its model, clips and texture (each drawn as modelled, 16 px a block,
     * its origin at the carrier's feet, turned with it), its clips' sounds' pitch, the crown's height over the feet
     * (blocks, where its gilt flakes start), and the bones tied to the carrier itself, left out once it is down and the
     * carrier has gone on without them (a package's parcel stays on the head's lid: the head is on its plinth by then).
     */
    public record Style(ResourceLocation geo, ResourceLocation animations, ResourceLocation texture, float pitch, double crown,
                        Set<String> tied) {
    }

    /** The Golden Parachute over a player's jar fired clear of a mecha. */
    public static final Style GOLDEN = new Style(GEO, ANIMATIONS, TEXTURE, 1, 46 / 16.0, Set.of());
    private static final ResourceLocation PACKAGE_TEXTURE = HeadInAJar.id("textures/entity/redundancy_package.png");
    /** The package's parcel, its ties and its label: on the jar's lid. */
    private static final Set<String> PARCEL = Set.of("harness", "pack", "flap", "tag");
    /**
     * A seconded head's Redundancy Package over a wide jar (Life Support, Reinforced, Executive): its own canopy, half
     * the Golden Parachute, a parcel tied to the lid, the parachute's bones and clips; its sounds a little higher.
     */
    public static final Style PACKAGE = new Style(HeadInAJar.id("geo/entity/redundancy_package.geo.json"),
            HeadInAJar.id("animations/entity/redundancy_package.animation.json"), PACKAGE_TEXTURE, 1.3f, 32 / 16.0, PARCEL);
    /** The same over the Compact Jar, whose lid is lower: everything above the lid 1 px down. */
    public static final Style PACKAGE_COMPACT = new Style(HeadInAJar.id("geo/entity/redundancy_package_compact.geo.json"),
            HeadInAJar.id("animations/entity/redundancy_package_compact.animation.json"), PACKAGE_TEXTURE, 1.3f, 31 / 16.0, PARCEL);
    private static final int DEPLOY = 30, STREAM_FROM = 13, LAND = 40, WATER = 60, FLARE = 16, STEER = 12;
    /** Sideways drift that steers (blocks a tick), and the flare's height over the ground (blocks). */
    static final double STEER_SPEED = 0.03, FLARE_HEIGHT = 2.5;
    /** The faint cloth's alpha, and the pitch (degrees down) past which the pilot's own camera sees it faint. */
    private static final int FAINT_ALPHA = 0x55;
    private static final float FAINT_PITCH = 50;
    /** Bones whose first cube is cloth seen faint from above (the panels; the crown's and the pilot chute's are all cloth). */
    private static final Set<String> PANELS = Set.of("panel_f", "panel_b", "panel_l", "panel_r");

    /** One jar's parachute as this client knows it. */
    static final class Chute {
        int state;
        double firedAt, foldAt = -1, flareAt = -1, steerAt = -1;
        /** The deploy's rate (1 as drawn; faster for a short drop). */
        float rate = 1;
        int steerSide;
        boolean water;
        Vec3 landed;
        float landYaw;
        float swingX, swingZ;
        String clip = "";
        double tick = -1;
        Vec3 lastPos;
    }

    private static final Map<Integer, Chute> CHUTES = new HashMap<>();

    private Parachute() {
    }

    /** The server says this entity's parachute changed state; {@code age} is the ticks since it was fired. */
    public static void set(int entityId, int state, int age, float rate) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        long now = level.getGameTime();
        Chute c = CHUTES.get(entityId);
        if (state == HopperNet.FOLDED || state == HopperNet.SUNK) {
            if (c == null) return;
            c.foldAt = now;
            c.water = state == HopperNet.SUNK;
            var e = level.getEntity(entityId);
            c.landed = e != null ? e.position() : c.lastPos;
            c.landYaw = e == null ? 0 : bodyYaw(e);
            return;
        }
        if (c == null || c.foldAt >= 0) {
            c = new Chute();
            CHUTES.put(entityId, c);
        }
        c.state = state;
        c.firedAt = now - age;
        c.rate = rate > 0 ? rate : 1;
    }

    public static boolean shown(int entityId) {
        return CHUTES.containsKey(entityId);
    }

    /**
     * An entity whose canopy's state rides its own synced data (the Redundancy Package): tells this client's canopy the
     * state when it differs from the one last told ({@code told}, the caller's), and returns the state told.
     * {@code firedAt}: the game tick it was fired.
     */
    public static int follow(Entity e, int told, int state, long firedAt, float rate) {
        if (state == told) return told;
        set(e.getId(), state, (int) Math.max(0, e.level().getGameTime() - firedAt), rate);
        return state;
    }

    /** The entity is gone from this client: its canopy with it. */
    public static void forget(int entityId) {
        CHUTES.remove(entityId);
    }

    /** The yaw a carrier's canopy turns with: a creature's body, anything else's own. */
    private static float bodyYaw(Entity e) {
        return e instanceof LivingEntity l ? l.yBodyRot : e.getYRot();
    }

    private static float bodyYaw(Entity e, float partialTick) {
        return e instanceof LivingEntity l ? Mth.rotLerp(partialTick, l.yBodyRotO, l.yBodyRot) : Mth.rotLerp(partialTick, e.yRotO, e.getYRot());
    }

    private record Choice(String clip, double tick) {
    }

    /** Keep the harness's string representation separate from the render path. */
    static String[] choose(Entity carrier, Chute c, double now) {
        Choice choice = chooseClip(carrier, c, now);
        return new String[]{choice.clip(), Double.toString(choice.tick())};
    }

    private static Choice chooseClip(Entity carrier, Chute c, double now) {
        if (c.foldAt >= 0) {
            double t = now - c.foldAt;
            return new Choice(c.water ? "water" : "land", t);
        }
        // the deploy's own ticks: played faster for a short drop
        double t = (now - c.firedAt) * c.rate;
        if (c.state == HopperNet.TANGLED) {
            return t < STREAM_FROM ? new Choice("deploy", t) : new Choice("streamer", t - STREAM_FROM);
        }
        if (t < DEPLOY) return new Choice("deploy", t);
        // the flare, once, when the ground comes within reach below
        if (c.flareAt < 0 && !carrier.level().noCollision(carrier, carrier.getBoundingBox().expandTowards(0, -FLARE_HEIGHT, 0))) c.flareAt = now;
        if (c.flareAt >= 0 && now - c.flareAt < FLARE) return new Choice("flare", now - c.flareAt);
        // steering: the drift across the jar's facing
        Vec3 v = new Vec3(carrier.getX() - carrier.xo, 0, carrier.getZ() - carrier.zo);
        float yaw = bodyYaw(carrier) * Mth.DEG_TO_RAD;
        double across = v.x * -Mth.cos(yaw) + v.z * -Mth.sin(yaw);
        int side = across > STEER_SPEED ? 1 : across < -STEER_SPEED ? -1 : 0;
        if (side != 0) {
            if (c.steerSide != side || c.steerAt < 0) {
                c.steerSide = side;
                c.steerAt = now;
            }
            return new Choice(side > 0 ? "steer_r" : "steer_l", Math.min(now - c.steerAt, STEER - 0.01));
        }
        c.steerAt = -1;
        c.steerSide = 0;
        return new Choice("descend", now);
    }

    /** Draws the Golden Parachute over a player's jar (the pose is at the player's feet). */
    public static void render(Entity carrier, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        render(carrier, GOLDEN, partialTick, pose, buffers, light);
    }

    /** Draws the parachute over anything that carries one, in its style (the pose is at the carrier's feet). */
    public static void render(Entity carrier, Style style, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Chute c = CHUTES.get(carrier.getId());
        if (c == null) return;
        double now = carrier.level().getGameTime() + partialTick;
        if (carrier.isRemoved() || now - c.firedAt > 1500 || c.foldAt >= 0 && now - c.foldAt >= (c.water ? WATER : LAND)) {
            CHUTES.remove(carrier.getId());
            return;
        }
        Model model = model(style);
        if (model == null) return;
        c.lastPos = carrier.position();
        Choice choice = chooseClip(carrier, c, now);
        effects(carrier, style, c, model, choice.clip(), choice.tick());
        model.pose(choice.clip(), choice.tick());
        // the swing with the jar's drift, damped; eased out once it is down
        var v = carrier.getDeltaMovement();
        if (carrier != Minecraft.getInstance().player) v = new Vec3(carrier.getX() - carrier.xo, carrier.getY() - carrier.yo, carrier.getZ() - carrier.zo);
        float down = c.foldAt >= 0 ? 0 : 1;
        c.swingX += ((float) Mth.clamp(-v.z * 60, -25, 25) * down - c.swingX) * 0.08f;
        c.swingZ += ((float) Mth.clamp(v.x * 60, -25, 25) * down - c.swingZ) * 0.08f;
        float yaw;
        pose.pushPose();
        if (c.foldAt >= 0 && c.landed != null) {
            // the cloth lies where it came down, whatever the jar does next
            double x = Mth.lerp(partialTick, carrier.xo, carrier.getX()), y = Mth.lerp(partialTick, carrier.yo, carrier.getY()), z = Mth.lerp(partialTick, carrier.zo, carrier.getZ());
            pose.translate(c.landed.x - x, c.landed.y - y, c.landed.z - z);
            yaw = c.landYaw;
        } else {
            yaw = bodyYaw(carrier, partialTick);
        }
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        var mc = Minecraft.getInstance();
        boolean faint = carrier == mc.getCameraEntity() && !mc.options.getCameraType().isFirstPerson()
                && (mc.gameRenderer.getMainCamera().getXRot() > FAINT_PITCH
                || mc.gameRenderer.getMainCamera().getPosition().y > carrier.getY() + 39 / 16.0);
        // two passes, one buffer each (asking for the second buffer ends the first): the solid cubes, then the faint cloth
        VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(style.texture()));
        for (GeoBone top : model.baked.topLevelBones()) walk(pose, top, solid, false, faint, 180 - yaw, c, light, c.foldAt >= 0 ? style.tied() : Set.of());
        if (faint) {
            VertexConsumer thin = buffers.getBuffer(RenderType.entityTranslucent(style.texture()));
            for (GeoBone top : model.baked.topLevelBones()) walk(pose, top, thin, true, faint, 180 - yaw, c, light, c.foldAt >= 0 ? style.tied() : Set.of());
        }
        pose.popPose();
    }

    private static void walk(PoseStack pose, GeoBone bone, VertexConsumer vc, boolean thinPass, boolean faint, float turn, Chute c, int light,
                             Set<String> leftOut) {
        pose.pushPose();
        if (bone.getName().equals("canopy") && (c.swingX != 0 || c.swingZ != 0)) {
            // the drift's swing, in the world's frame, about the swivel
            float px = bone.getPivotX() / 16f, py = bone.getPivotY() / 16f, pz = bone.getPivotZ() / 16f;
            pose.translate(px, py, pz);
            pose.mulPose(Axis.YP.rotationDegrees(-turn));
            pose.mulPose(Axis.XP.rotationDegrees(c.swingX));
            pose.mulPose(Axis.ZP.rotationDegrees(c.swingZ));
            pose.mulPose(Axis.YP.rotationDegrees(turn));
            pose.translate(-px, -py, -pz);
        }
        RenderUtil.prepMatrixForBone(pose, bone);
        if (!bone.isHidden() && !leftOut.contains(bone.getName())) {
            List<GeoCube> cubes = bone.getCubes();
            boolean cloth = bone.getName().equals("cloth") || bone.getName().equals("pilot");
            for (int i = 0; i < cubes.size(); i++) {
                boolean see = faint && (cloth || PANELS.contains(bone.getName()) && i == 0);
                if (see == thinPass) cube(pose, cubes.get(i), vc, light, see ? FAINT_ALPHA << 24 | 0xFFFFFF : 0xFFFFFFFF);
            }
        }
        if (!bone.isHidingChildren()) for (GeoBone child : bone.getChildBones()) walk(pose, child, vc, thinPass, faint, turn, c, light, leftOut);
        pose.popPose();
    }

    /** One cube, as GeckoLib's own renderer draws it. */
    private static void cube(PoseStack pose, GeoCube cube, VertexConsumer vc, int light, int colour) {
        pose.pushPose();
        RenderUtil.translateToPivotPoint(pose, cube);
        RenderUtil.rotateMatrixAroundCube(pose, cube);
        RenderUtil.translateAwayFromPivotPoint(pose, cube);
        Matrix3f normalPose = pose.last().normal();
        Matrix4f posePose = new Matrix4f(pose.last().pose());
        for (GeoQuad quad : cube.quads()) {
            if (quad == null) continue;
            Vector3f normal = normalPose.transform(new Vector3f(quad.normal()));
            RenderUtil.fixInvertedFlatCube(cube, normal);
            for (GeoVertex vertex : quad.vertices()) {
                Vector4f p = posePose.transform(new Vector4f(vertex.position().x(), vertex.position().y(), vertex.position().z(), 1));
                vc.addVertex(p.x(), p.y(), p.z(), colour, vertex.texU(), vertex.texV(), OverlayTexture.NO_OVERLAY, light, normal.x(), normal.y(), normal.z());
            }
        }
        pose.popPose();
    }

    /** The clips' sounds and particles, each once as its tick passes (none for a clip met part-way: nothing of the past). */
    private static void effects(Entity carrier, Style style, Chute c, Model model, String clip, double tick) {
        double before = c.tick;
        boolean same = clip.equals(c.clip);
        c.clip = clip;
        c.tick = tick;
        Animation a = model.clips.get(clip);
        if (a == null || !same || tick <= before || tick - before > 3) return;
        var mc = Minecraft.getInstance();
        if (mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(carrier.position()) > 32 * 32) return;
        Vec3 at = c.foldAt >= 0 && c.landed != null ? c.landed : carrier.position();
        for (SoundKeyframeData s : a.keyFrames().sounds()) {
            if (s.getStartTick() <= before || s.getStartTick() > tick) continue;
            String[] fields = MachineKeyframes.soundFields(s.getSound());
            if (fields == null) continue;
            String id = fields[0].trim();
            var sound = HopperSounds.get(id);
            if (sound == null) continue;
            float pitch = MachineKeyframes.parameter(fields, 2, 1);
            carrier.level().playLocalSound(at.x, at.y + 2, at.z, sound, SoundSource.PLAYERS, 1,
                    HopperSounds.pitch(id, pitch * style.pitch(), carrier.getRandom()), false);
        }
        for (ParticleKeyframeData d : a.keyFrames().particles()) {
            if (d.getStartTick() <= before || d.getStartTick() > tick) continue;
            ParticleOptions type = switch (d.getEffect()) {
                case "gilt_flakes" -> new DustParticleOptions(new Vector3f(0.95f, 0.78f, 0.3f), 0.8f);
                case "bubble" -> ParticleTypes.BUBBLE;
                case "splash" -> ParticleTypes.SPLASH;
                default -> null;
            };
            if (type == null) continue;
            double y = at.y + (c.foldAt >= 0 ? 0.3 : style.crown());
            for (int i = 0; i < 6; i++) {
                carrier.level().addParticle(type, at.x + (carrier.getRandom().nextDouble() - 0.5) * 1.6, y, at.z + (carrier.getRandom().nextDouble() - 0.5) * 1.6,
                        0, 0.02, 0);
            }
        }
    }

    // --- the model -------------------------------------------------------------------------------------------------

    /** The parachute's baked model and clips, posed straight from GeckoLib's baked keyframes (no controller runs). */
    static final class Model {
        final BakedGeoModel baked;
        final Map<String, Animation> clips = new HashMap<>();
        final Map<String, GeoBone> bones = new HashMap<>();
        final GeoBone[] all;
        final Map<GeoBone, float[]> rest = new java.util.IdentityHashMap<>();
        String posedClip = "";
        double posedTick = Double.NaN;

        Model(BakedGeoModel baked, BakedAnimations animations) {
            this.baked = baked;
            all = ModuleLayer.indexBones(baked, bones);
            for (GeoBone bone : all) rest.put(bone, ModuleLayer.capturePose(bone));
            for (Animation a : animations.animations().values()) clips.put(a.name(), a);
        }

        void pose(String clip, double tick) {
            Animation a = clips.get(clip);
            if (a == null) return;
            tick = ModuleLayer.clipTick(a, tick);
            if (clip.equals(posedClip) && tick == posedTick) return;
            posedClip = clip;
            posedTick = tick;
            for (GeoBone bone : all) ModuleLayer.restore(bone, rest.get(bone));
            for (BoneAnimation track : a.boneAnimations()) {
                GeoBone bone = bones.get(track.boneName());
                if (bone != null) ModuleLayer.applyTrack(bone, rest.get(bone), track, tick);
            }
        }
    }

    /** One posing model per model file (it takes the bones' rest pose when it is made, so only one may pose them). */
    private static final Map<ResourceLocation, Model> LOADED = new HashMap<>();

    /** The model as loaded (again after a resource reload bakes a new one), or null before GeckoLib has it. */
    static Model model(Style style) {
        BakedGeoModel baked = GeckoLibCache.getBakedModels().get(style.geo());
        BakedAnimations animations = GeckoLibCache.getBakedAnimations().get(style.animations());
        if (baked == null || animations == null) return null;
        Model loaded = LOADED.get(style.geo());
        if (loaded == null || loaded.baked != baked) {
            loaded = new Model(baked, animations);
            LOADED.put(style.geo(), loaded);
        }
        return loaded;
    }

    /** What the dev harness reports: each shown parachute's clip and tick. */
    public static String describe() {
        StringBuilder out = new StringBuilder();
        for (var e : CHUTES.entrySet()) out.append(e.getKey()).append(' ').append(e.getValue().clip).append(String.format(" %.1f; ", e.getValue().tick));
        return out.length() == 0 ? "none" : out.toString();
    }
}
