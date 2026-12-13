package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.client.body.CollarRing;
import com.coolfreeze23.headinajar.form.JarState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/** Draws a life-support jar: frame, a head (any player's skin) floating in fluid, optional Relay Goggles, then the glass. */
public final class JarRenderer {
    public static final ResourceLocation TEXTURE = HeadInAJar.id("textures/entity/jar.png");
    public static final ResourceLocation GOGGLES_TEXTURE = HeadInAJar.id("textures/entity/relay_goggles.png");
    /** 0.8.4: the Reduced Jar's own texture (steel base, red tape band, the stencilled 60%). */
    public static final ResourceLocation REDUCED_TEXTURE = HeadInAJar.id("textures/entity/jar_reduced.png");
    /** 0.8.4: the jar's sheet with the intake band (red tape round the glass's shoulder): a giant's head, reduced on intake. */
    public static final ResourceLocation INTAKE_TEXTURE = HeadInAJar.id("textures/entity/jar_intake.png");
    /** Whether the jar being closed now wears the intake band (set round one draw by whoever draws it, then put back). */
    public static boolean intakeBand;
    private static JarModel.Parts jar, reducedJar;
    /** 0.8.4: the Overflow Bells (S, M, L) and their sheets. */
    private static JarModel.Parts[] bells;
    public static final ResourceLocation[] BELL_TEXTURES = {HeadInAJar.id("textures/entity/jar_bell_s.png"),
            HeadInAJar.id("textures/entity/jar_bell_m.png")};
    private static ModelPart head;
    private static ModelPart hat;
    private static ModelPart goggles;
    /** The head inside is life size. */
    public static final float HEAD_SCALE = 1.0f;
    /**
     * The two jars. Sizes scale the 11 px model around its base. Turn and nod are how far the head may move inside the glass;
     * any more turn turns the whole jar, the way a head turns on a neck. The last three place the jar tipped on its side.
     */
    public record Shape(float wide, float tall, float neck, float turn, float nod, float rollLift, float rollSpin, float rollDrop,
                        int kind, float head) {
        /** Which jar: {@link #KIND_WIDE}, {@link #KIND_COMPACT} or {@link #KIND_REDUCED}. */
        public boolean reduced() {
            return kind == KIND_REDUCED;
        }

        private float inside(float yaw) {
            return Mth.clamp(yaw, -turn, turn);
        }

        /** The turn left over for the jar and its bayonet, in radians about the flipped model's Y axis. */
        public float jarTurn(float relativeYaw) {
            float yaw = Mth.wrapDegrees(relativeYaw);
            return (yaw - inside(yaw)) * Mth.DEG_TO_RAD;
        }
    }

    public static final int KIND_WIDE = 0, KIND_COMPACT = 1, KIND_REDUCED = 2;

    /**
     * The wide jars (Life Support, Reinforced, Executive): 1.3x wide and 1.1x tall, so the life-size head (8.8 px with the hat
     * layer) turns right round inside: its hat corner is 6.2 px from the axis and the goggle lenses 5.8, inside 6.5 px of glass.
     */
    public static final Shape WIDE = new Shape(1.3f, 1.1f, 22.5f, 180, 20, 0.45f, 127, 0.48f, KIND_WIDE, 1);
    /**
     * The Compact Jar, at the model's own size (10 px of glass): the head fits facing the front, turns 6 degrees and nods 3
     * inside it, and the jar turns with the rest.
     */
    public static final Shape COMPACT = new Shape(1.0f, 1.0f, 22.8f, 6, 3, 0.34f, 168, 0.41f, KIND_COMPACT, 1);
    /**
     * 0.8.4, the Reduced Jar ({@link JarModel#reduced()}, its own model at its own size): a downsized head, drawn at
     * {@link com.coolfreeze23.headinajar.form.Downsizing#RATIO}, turns right round in it (its hat corner 3.7 px from the
     * axis, inside 4 px of glass). On its side it rolls on a 4.5 px radius.
     */
    public static final Shape REDUCED = new Shape(1.0f, 1.0f, 22.8f, 180, 20, 0.28f, 205, 0.31f, KIND_REDUCED,
            com.coolfreeze23.headinajar.form.Downsizing.RATIO);

    /**
     * What the jar shows of the life support inside it: the saline level (0 dry to 1 full), the charge (0 flat to 1), the
     * crack stage of its glass (0 whole to 3), whether it is being topped up, and what its slosh follows: the id of the
     * entity whose motion moves it (-1 for none) and the yaw the caller has turned the pose by before drawing (degrees,
     * as in {@code Axis.YP.rotationDegrees(yaw)}).
     */
    public record Vitals(float saline, float charge, int cracks, boolean filling, int sloshId, float yaw) {
        /** A jar as it has always been drawn where nothing is known: full, charged, whole, still. */
        public static final Vitals FULL = new Vitals(1, 1, 0, false, -1, 0);

        /** A jar from its owner's state. */
        public static Vitals of(JarState state, int sloshId, float yaw) {
            return new Vitals(state.saline() / (float) Math.max(1, state.maxSaline()), state.charge() / (float) Math.max(1, state.chargeCapacity()),
                    com.coolfreeze23.headinajar.client.body.JarLife.stage(state.integrity() / (float) Math.max(1, state.maxIntegrity())),
                    com.coolfreeze23.headinajar.client.body.JarLife.filling(sloshId, state.saline()), sloshId, yaw);
        }

        /** A placed head, from what its entity shows (see {@code HeadJarEntity.vitals}). */
        public static Vitals packed(int v, int sloshId, float yaw) {
            return new Vitals((v & 127) / 100f, (v >> 7 & 127) / 100f, com.coolfreeze23.headinajar.client.body.JarLife.stage((v >> 14 & 127) / 100f),
                    (v >> 21 & 1) != 0, sloshId, yaw);
        }
    }

    public static Shape shape(boolean compact) {
        return compact ? COMPACT : WIDE;
    }

    /** 0.8.4: a player's jar: the Reduced Jar when their head is downsized, else Compact or wide as before. */
    public static Shape shape(JarState state) {
        return state.reduced() ? REDUCED : shape(state.compact());
    }

    /** 0.8.4: a kept head's jar by its recorded jar id (a creature's head, a docked or placed head). */
    public static Shape shape(String jar) {
        return com.coolfreeze23.headinajar.block.HeadInfo.REDUCED.equals(jar) ? REDUCED
                : com.coolfreeze23.headinajar.block.HeadInfo.COMPACT.equals(jar) ? COMPACT : WIDE;
    }

    /** The model parts and texture of a shape's jar. */
    private static JarModel.Parts parts(Shape shape) {
        if (jar == null) bake();
        return shape.reduced() ? reducedJar : jar;
    }

    private static ResourceLocation texture(Shape shape) {
        return shape.reduced() ? REDUCED_TEXTURE : TEXTURE;
    }

    /** The full saline's top in a shape's jar (px, y down). */
    public static float salineTop(Shape shape) {
        return shape.reduced() ? JarModel.REDUCED_SALINE_TOP : SALINE_TOP;
    }

    /**
     * 0.8.4: the head's size in the jar being drawn now, on top of its jar's own (1 always, but while a machine changes
     * it: the Downsizing Tank's wringing, a Cradle's rehydration). Set round one draw by whoever draws it, then put back.
     */
    public static float headGrowth = 1;

    /** How far the lid is lifted for the jar being drawn now (blocks), and the frame split into body and lid for it. */
    private static float lidLift;
    /** 0.8.1: how clouded the saline is now (0 clear to 1), set while a jar on a sniffer host sniffs. */
    private static float fog;
    /**
     * The sniff fog's opacity at the height of a sniff (0-255); between sniffs it clears to nothing. Judged in a film
     * from beside the jar: 140 is a faint veil, 255 hides the face at each peak, 170 clouds it and the face still shows.
     */
    private static final int FOG_ALPHA = 170;
    /** The sniff fog's texture: vanilla's plain white, so the fog is the tint's milky colour. */
    private static final ResourceLocation FOG_TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    private static ModelPart[] lidParts;

    /**
     * The jar's frame in two parts, everything but the lid and valve, and those two, made from the frame's own baked
     * cubes (so the hop draws exactly the jar the layer has, with nothing copied by hand). The lid and valve are the
     * cubes wholly above the glass's top (y 12 in the model).
     */
    private static ModelPart[] splitFrame() {
        java.util.List<ModelPart.Cube> body = new java.util.ArrayList<>(), lid = new java.util.ArrayList<>();
        jar.frame().visit(new PoseStack(), (pose, path, index, cube) -> (cube.maxY <= 12.001f ? lid : body).add(cube));
        return new ModelPart[]{new ModelPart(body, java.util.Map.of()), new ModelPart(lid, java.util.Map.of())};
    }

    private static void bake() {
        var models = Minecraft.getInstance().getEntityModels();
        jar = JarModel.Parts.of(models.bakeLayer(JarModel.JAR));
        reducedJar = JarModel.Parts.of(models.bakeLayer(JarModel.REDUCED));
        bells = new JarModel.Parts[JarModel.BELL.length];
        for (int i = 0; i < bells.length; i++) bells[i] = JarModel.Parts.of(models.bakeLayer(JarModel.BELL[i]));
        ModelPart root = models.bakeLayer(JarModel.HEAD);
        head = root.getChild("head");
        hat = root.getChild("hat");
        goggles = models.bakeLayer(JarModel.GOGGLES).getChild("goggles");
    }

    /** Clears the baked parts after a resource reload. */
    public static void reset() {
        jar = null;
        reducedJar = null;
        bells = null;
        lidParts = null;
        wheelParts = null;
        CollarRing.reset();
        com.coolfreeze23.headinajar.client.body.JarLife.reset();
    }

    /** A player's skin by id: their live skin if they are online, else the default for that id. */
    public static ResourceLocation skin(UUID owner) {
        if (owner == null) return DefaultPlayerSkin.getDefaultTexture();
        var connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(owner);
        return info != null ? info.getSkin().texture() : DefaultPlayerSkin.get(owner).texture();
    }

    /** A player in jar form. */
    public static void render(AbstractClientPlayer player, JarState state, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
        // on a host the jar sits square on its neck, facing the way its body faces; the head inside looks where you look
        if (state.form() == com.coolfreeze23.headinajar.form.Form.HOSTED && player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity host) {
            bodyYaw = Mth.rotLerp(partialTick, host.yBodyRotO, host.yBodyRot);
        }
        float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
        // plugged into a Neural Socket the jar stands square to it; only the head inside looks round
        if (state.form() == com.coolfreeze23.headinajar.form.Form.SOCKET
                && player.level().getBlockState(player.blockPosition().below()).getBlock() instanceof com.coolfreeze23.headinajar.block.NeuralSocketBlock) {
            float square = player.level().getBlockState(player.blockPosition().below()).getValue(com.coolfreeze23.headinajar.block.MachineBlock.FACING).toYRot();
            float turn = shape(state).turn();
            headYaw = square + Mth.clamp(Mth.wrapDegrees(headYaw - square), -turn, turn);
            bodyYaw = square;
        }
        float pitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());
        pose.pushPose();
        // 0.8.4: on a fitted host the jar sits in its fitting, on the body part the fitting follows, as that was last drawn
        boolean fitted = state.form() == com.coolfreeze23.headinajar.form.Form.HOSTED && !state.tipped() && player.getVehicle() != null
                && com.coolfreeze23.headinajar.client.hostfit.HostFit.toSeat(pose, player.getVehicle(), player, partialTick);
        if (!fitted) pose.mulPose(Axis.YP.rotationDegrees(180.0f - bodyYaw));
        // the head inside turns against the way the seat faces (a fitting on a turning neck turns the jar with it)
        else bodyYaw = com.coolfreeze23.headinajar.client.hostfit.HostFit.seatYaw(player.getVehicle(), bodyYaw);
        float walked = Mth.lerp(partialTick, player.walkDistO, player.walkDist) / 0.6f;
        boolean wheels = state.wheels() && state.fitted(com.coolfreeze23.headinajar.module.ModuleType.WHEELS);
        Shape shape = shape(state);
        if (state.tipped()) {
            // on its side, rolling along: the jar's axis lies across the direction of travel
            pose.translate(0, shape.rollLift(), 0);
            pose.mulPose(Axis.XP.rotationDegrees(walked * shape.rollSpin()));
            pose.mulPose(Axis.ZP.rotationDegrees(90));
            pose.translate(0, -shape.rollDrop(), 0);
        } else if (wheels) {
            pose.translate(0, 3.5f / 16f, 0);
            drawWheels(pose, buffers, light, walked, shape);
        }
        // on a host, the bayonet collar round the base: drawn around the seat, the jar itself unchanged
        // (0.8.4: a downsized head on a body with no small fitting sits in a Reducer Bushing instead: the fitting's layer
        // draws it at a fitted seat, and here where there is none; a small body's own small fitting holds the jar even on
        // a frame its seat was not fresh, as after a stall)
        if (state.form() == com.coolfreeze23.headinajar.form.Form.HOSTED && player.getVehicle() != null && !state.tipped() && state.reduced()) {
            if (!fitted && !com.coolfreeze23.headinajar.client.hostfit.HostFit.hasReduced(player.getVehicle().getType()))
                com.coolfreeze23.headinajar.client.hostfit.HostFitLayer.bushing(pose, buffers, light, LivingEntityRenderer.getOverlayCoords(player, 0));
        } else if (state.form() == com.coolfreeze23.headinajar.form.Form.HOSTED && player.getVehicle() != null && !state.tipped()
                && !(fitted && com.coolfreeze23.headinajar.client.hostfit.HostFit.ringless(player.getVehicle()))) {
            float twist = CollarRing.twist(player.getVehicle(), partialTick) + shape.jarTurn(headYaw - bodyYaw);
            CollarRing.render(pose, buffers, light, state.compact(), twist);
        }
        // the saline, the charge light, the cracks and the slosh, from the state every watcher already has
        lidLift = com.coolfreeze23.headinajar.client.genes.ActivesClient.lidHop(player, partialTick); // a host's Tongue or Spit Gland hops the lid
        fog = state.form() == com.coolfreeze23.headinajar.form.Form.HOSTED ? sniffFog(player.getVehicle(), player.tickCount + partialTick) : 0;
        // 0.8.4: standing in a Downsizing Tank being run on it, the head inside shrinks with the run
        float grown = headGrowth;
        headGrowth = grown * DownsizingTankClient.growth(player);
        draw(pose, buffers, light, LivingEntityRenderer.getOverlayCoords(player, 0), player.getSkin().texture(),
                headYaw - bodyYaw, pitch, player.tickCount + partialTick, state.charge() > 0, !state.goggles().isEmpty(), shape, false,
                Vitals.of(state, player.getId(), 180.0f - bodyYaw));
        headGrowth = grown;
        lidLift = 0;
        fog = 0;
        helmet(player, state, pose, buffers, light);
        pose.popPose();
        speech(state, pose, buffers, light);
    }

    /** The Hat Mount's helmet on a jar whose base is at the pose's origin, facing -Z (wherever the jar is drawn). */
    public static void helmet(net.minecraft.world.entity.player.Player player, JarState state, PoseStack pose, MultiBufferSource buffers, int light) {
        var helmet = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
        if (state.fitted(com.coolfreeze23.headinajar.module.ModuleType.HAT_MOUNT) && !helmet.isEmpty()) {
            pose.pushPose();
            // on the Reduced Jar's lid (10 px up), at the downsized head's size
            boolean small = state.reduced();
            pose.translate(0, small ? 0.6 : 0.98, 0);
            float k = 0.62f * (small ? com.coolfreeze23.headinajar.form.Downsizing.RATIO : 1);
            pose.scale(k, k, k);
            Minecraft.getInstance().getItemRenderer().renderStatic(helmet, net.minecraft.world.item.ItemDisplayContext.HEAD, light,
                    OverlayTexture.NO_OVERLAY, pose, buffers, player.level(), player.getId());
            pose.popPose();
        }
    }

    /** The Speaker Grille's words over a jar whose base is at the pose's origin. */
    public static void speech(JarState state, PoseStack pose, MultiBufferSource buffers, int light) {
        String speech = state.speech();
        if (!speech.isEmpty()) bubble(pose, buffers, light, speech);
    }

    /**
     * Draws a jar facing the pose's -Z with its base at the origin.
     *
     * @param headYaw head turn relative to the jar, in degrees
     */
    public static void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ResourceLocation skin,
                            float headYaw, float pitch, float age, boolean charged, boolean withGoggles) {
        draw(pose, buffers, light, overlay, skin, headYaw, pitch, age, charged, withGoggles, WIDE);
    }

    /** As above, in the given jar. */
    public static void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ResourceLocation skin,
                            float headYaw, float pitch, float age, boolean charged, boolean withGoggles, Shape shape) {
        draw(pose, buffers, light, overlay, skin, headYaw, pitch, age, charged, withGoggles, shape, false);
    }

    /** As above; {@code upsideDown} turns the head over about its own centre (a botched cut), nothing else changes. */
    public static void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ResourceLocation skin,
                            float headYaw, float pitch, float age, boolean charged, boolean withGoggles, Shape shape, boolean upsideDown) {
        draw(pose, buffers, light, overlay, skin, headYaw, pitch, age, charged, withGoggles, shape, upsideDown,
                charged ? Vitals.FULL : new Vitals(1, 0, 0, false, -1, 0));
    }

    /**
     * The whole jar with what it shows of its life support ({@link Vitals}): the saline level with its slosh and bubbles,
     * the lamp on the lid, and the cracks in the glass. Everything that draws a jar comes through here.
     */
    public static void draw(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ResourceLocation skin,
                            float headYaw, float pitch, float age, boolean charged, boolean withGoggles, Shape shape, boolean upsideDown,
                            Vitals vitals) {
        if (jar == null) bake();
        JarModel.Parts jar = parts(shape);
        ResourceLocation tex = texture(shape);
        // a leaking jar standing still leaves a wet patch in front of its chip (switched off in JarLife)
        com.coolfreeze23.headinajar.client.body.JarLife.puddle(pose, buffers, light, vitals, age - (int) age);
        // the head turns as far as the glass lets it; the rest of the turn turns the jar
        float turn = Mth.wrapDegrees(headYaw);
        float inside = shape.inside(turn);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-(turn - inside)));
        pose.pushPose();
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        scaled(pose, shape);
        if (lidLift <= 0 || shape.reduced()) {
            jar.frame().render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(tex)), light, overlay);
            // the charge lamp, set flush into the lid's top face (the Reduced Jar's lid is 4 px lower)
            if (shape.reduced()) pose.translate(-1 / 16f, LAMP_DROP, 1 / 16f);
            com.coolfreeze23.headinajar.client.body.JarLife.lamp(pose, buffers, light, vitals, age);
        } else {
            // the lid (and its lamp) lifted off the jar for a moment: the frame drawn in two parts
            if (lidParts == null) lidParts = splitFrame();
            lidParts[0].render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay);
            pose.pushPose();
            pose.translate(0, -lidLift, 0);
            lidParts[1].render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay);
            com.coolfreeze23.headinajar.client.body.JarLife.lamp(pose, buffers, light, vitals, age);
            pose.popPose();
        }
        pose.popPose();

        // the head bobs a little in the fluid and looks where it is told
        float size = HEAD_SCALE * shape.head() * headGrowth;
        float bob = Mth.sin(age * 0.08f) * 0.35f * shape.head();
        float yaw = inside * Mth.DEG_TO_RAD;
        float xRot = Mth.clamp(pitch, -shape.nod(), shape.nod()) * Mth.DEG_TO_RAD;
        for (ModelPart part : new ModelPart[]{head, hat, goggles}) {
            // upside down: turned half over about x through the head's centre, so it fills the same space
            part.y = shape.neck() + bob - (upsideDown ? 8 * size : 0);
            part.yRot = yaw;
            part.xRot = xRot + (upsideDown ? Mth.PI : 0);
            part.xScale = part.yScale = part.zScale = size;
        }
        head.render(pose, buffers.getBuffer(RenderType.entityTranslucent(skin)), light, overlay);
        hat.render(pose, buffers.getBuffer(RenderType.entityTranslucent(skin)), light, overlay);
        if (withGoggles) goggles.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(GOGGLES_TEXTURE)), light, overlay);

        int fluid = charged ? 0xFFFFFFFF : 0xFF707070;
        scaled(pose, shape);
        if (fog > 0.02f) {
            // the sniff clouds the saline from inside: a milky layer just within the fluid, as thick as the sniff. Drawn
            // before the saline, which is seen through: drawn after, the saline's nearer faces hid it. In plain white:
            // the saline's own texture is a pale green at 41% that a tint can only darken, so it read as more saline.
            pose.pushPose();
            pose.translate(0, 1.24f, 0);
            pose.scale(0.93f, 0.97f, 0.93f);
            pose.translate(0, -1.24f, 0);
            int alpha = Math.round(Mth.clamp(fog, 0, 1) * FOG_ALPHA);
            com.coolfreeze23.headinajar.client.body.JarLife.contents(pose, buffers, light, overlay, alpha << 24 | 0xE4ECEE, jar.fluid(),
                    new Vitals(vitals.saline(), vitals.charge(), 0, false, vitals.sloshId(), vitals.yaw()), vitals.yaw() - (turn - inside), age,
                    FOG_TEXTURE, false);
            pose.popPose();
        }
        // the saline stands at its level (the full jar is the fluid as it always was), sloshing with the jar's motion; in
        // the Reduced Jar, the same levels in its own smaller fluid
        if (shape.reduced()) {
            pose.pushPose();
            pose.translate(0, 23 / 16f, 0);
            pose.scale(7 / 9f, (23 - JarModel.REDUCED_SALINE_TOP) / (23 - SALINE_TOP), 7 / 9f);
            pose.translate(0, -23 / 16f, 0);
        }
        com.coolfreeze23.headinajar.client.body.JarLife.contents(pose, buffers, light, overlay, fluid, fullFluid(shape), vitals,
                vitals.yaw() - (turn - inside), age);
        if (shape.reduced()) pose.popPose();
        jar.glass().render(pose, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, overlay);
        // marks on failing glass (switched off in JarLife)
        com.coolfreeze23.headinajar.client.body.JarLife.glassMarks(pose, buffers, light, overlay, jar.glass(), vitals);
        pose.popPose();
        pose.popPose();
        pose.popPose();
    }

    /**
     * How clouded a riding jar's saline is (0 to 1): on a sniffer host it clouds with each sniff and clears between, in
     * time with vanilla's own sniff (its synced digging, sniffing and scenting states), because the sniffing is being
     * done from the jar.
     */
    static float sniffFog(net.minecraft.world.entity.Entity vehicle, float t) {
        if (!(vehicle instanceof net.minecraft.world.entity.animal.sniffer.Sniffer s)) return 0;
        if (s.diggingAnimationState.isStarted()) {
            // a sniff every 10 ticks, as the dig sends its game event: a quick cloud, a slower clearing
            float u = (t % 10) / 10f;
            return u < 0.25f ? u / 0.25f : Math.max(0, 1 - (u - 0.25f) / 0.45f);
        }
        if (s.scentingAnimationState.isStarted() || s.sniffingAnimationState.isStarted()) {
            float u = (t % 20) / 20f;
            return 0.7f * Mth.sin(u * Mth.PI);
        }
        return 0;
    }

    /**
     * The lamp's drop onto the Reduced Jar's lid (blocks, y down in model space): its lid's top is at 15, not 11; and it
     * is set a pixel in from the lid's corner (the Reduced Jar's lid is 9 px, not 11), so no edge of it shows.
     */
    private static final float LAMP_DROP = 4 / 16f;

    /** The fluid whose levels the saline is drawn in: the 11 px jar's (the Reduced Jar's are the same levels, shrunk to it). */
    private static ModelPart fullFluid(Shape shape) {
        return jar.fluid();
    }

    /** Pushes the jar's size onto the pose, around the base underside (y = 24 px in jar model space). Pop it after. */
    private static void scaled(PoseStack pose, Shape shape) {
        pose.pushPose();
        pose.translate(0, 1.5f, 0);
        pose.scale(shape.wide(), shape.tall(), shape.wide());
        pose.translate(0, -1.5f, 0);
    }

    private static ModelPart wheelParts;
    private static final ResourceLocation WHEELS_TEXTURE = HeadInAJar.id("textures/entity/jar_wheels.png");

    /** The Wheels module under the base plate, turning with the distance driven. */
    private static void drawWheels(PoseStack pose, MultiBufferSource buffers, int light, float walked, Shape shape) {
        if (wheelParts == null) wheelParts = Minecraft.getInstance().getEntityModels().bakeLayer(JarModel.WHEELS);
        pose.pushPose();
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        pose.translate(0, 1.5f, 0);
        pose.scale(shape.wide(), 1, shape.wide());
        pose.translate(0, -1.5f, 0);
        for (int i = 0; i < 4; i++) wheelParts.getChild("wheel_" + i).xRot = walked * 3.8f;
        wheelParts.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(WHEELS_TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** The Speaker Grille's words, floating over the jar like a name tag. */
    private static void bubble(PoseStack pose, MultiBufferSource buffers, int light, String text) {
        var mc = Minecraft.getInstance();
        pose.pushPose();
        pose.translate(0, 1.2, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(-0.022f, -0.022f, 0.022f);
        var font = mc.font;
        float x = -font.width(text) / 2f;
        font.drawInBatch(text, x, 0, 0xFFFFFFFF, false, pose.last().pose(), buffers, net.minecraft.client.gui.Font.DisplayMode.NORMAL, 0x80000000, light);
        pose.popPose();
    }

    /** A jar with something else inside: {@code inside} draws in jar model space and gets the bob offset. */
    public static void drawWith(PoseStack pose, MultiBufferSource buffers, int light, float age, java.util.function.BiConsumer<PoseStack, Float> inside) {
        float bob = openWith(pose, buffers, light, age, WIDE);
        inside.accept(pose, bob);
        closeWith(pose, buffers, light, WIDE);
    }

    /**
     * The first half of a jar with something else inside, in {@code shape}: draws the frame and leaves the pose in jar model
     * space (y down, the base's underside at y = 24 px, unscaled by the shape); returns the fluid's bob offset (px) now.
     * Draw the inside, then {@link #closeWith} with the same shape, which gives the caller its pose back.
     */
    public static float openWith(PoseStack pose, MultiBufferSource buffers, int light, float age, Shape shape) {
        if (jar == null) bake();
        pose.pushPose();
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        scaled(pose, shape);
        parts(shape).frame().render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture(shape))), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        return Mth.sin(age * 0.08f) * 0.35f * shape.head();
    }

    /**
     * 0.8.4: the first half of an Overflow Bell, in place of {@link #openWith}: the bell stands where the jar would, so
     * nothing of the jar is drawn. The pose is left in jar model space (unscaled: the bell is its own model at whole
     * pixels); returns the bob. Draw the head (its neck on the collar, y 21), then {@link #closeBell}.
     */
    public static float openBelled(PoseStack pose, MultiBufferSource buffers, int light, float age, Shape shape) {
        if (jar == null) bake();
        pose.pushPose();
        pose.scale(-1.0f, -1.0f, 1.0f);
        pose.translate(0.0f, -1.501f, 0.0f);
        return Mth.sin(age * 0.08f) * 0.35f;
    }

    /** The second half: bell {@code bell} (1-3)'s frame, saline and glass over the head, and the pose back. */
    public static void closeBell(PoseStack pose, MultiBufferSource buffers, int light, int bell) {
        JarModel.Parts b = bells[Mth.clamp(bell, 1, bells.length) - 1];
        ResourceLocation tex = BELL_TEXTURES[Mth.clamp(bell, 1, bells.length) - 1];
        int overlay = OverlayTexture.NO_OVERLAY;
        b.frame().render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(tex)), light, overlay);
        b.fluid().render(pose, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, overlay);
        b.glass().render(pose, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, overlay);
        pose.popPose();
    }

    /** The saline's top as the jar model has it (px, y down): the fluid stands from here to the base at 23. */
    public static final float SALINE_TOP = 16.5f;

    /**
     * As {@link #closeWith(PoseStack, MultiBufferSource, int, Shape)}, the saline standing up to {@code salineTop} (px, y
     * down; the jar model's own level is {@link #SALINE_TOP}): a creature's head kept in a jar is kept in a fuller one.
     */
    public static void closeWith(PoseStack pose, MultiBufferSource buffers, int light, Shape shape, float salineTop) {
        int overlay = OverlayTexture.NO_OVERLAY;
        JarModel.Parts jar = parts(shape);
        ResourceLocation tex = texture(shape);
        scaled(pose, shape);
        pose.pushPose();
        // the same fluid, taller: stretched up from the base, so its sides keep their colour and its top its meniscus
        pose.translate(0, 23 / 16f, 0);
        pose.scale(1, (23 - salineTop) / (23 - salineTop(shape)), 1);
        pose.translate(0, -23 / 16f, 0);
        jar.fluid().render(pose, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, overlay);
        pose.popPose();
        jar.glass().render(pose, buffers.getBuffer(RenderType.entityTranslucent(intakeBand && !shape.reduced() ? INTAKE_TEXTURE : tex)), light, overlay);
        pose.popPose();
        pose.popPose();
    }

    /** The second half: the fluid and the glass over what was drawn inside, and the pose back as {@link #openWith} found it. */
    public static void closeWith(PoseStack pose, MultiBufferSource buffers, int light, Shape shape) {
        int overlay = OverlayTexture.NO_OVERLAY;
        JarModel.Parts jar = parts(shape);
        ResourceLocation tex = texture(shape);
        scaled(pose, shape);
        jar.fluid().render(pose, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, overlay);
        jar.glass().render(pose, buffers.getBuffer(RenderType.entityTranslucent(tex)), light, overlay);
        // one pop for the second scaled(...), one for the push in openWith: the caller gets its pose back as it gave it
        pose.popPose();
        pose.popPose();
    }

    public static void drawStill(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation skin, float age, boolean withGoggles) {
        draw(pose, buffers, light, OverlayTexture.NO_OVERLAY, skin, 0, 0, age, true, withGoggles);
    }

    /** True when this entity should be drawn as a jar. */
    public static boolean isJar(LivingEntity entity, JarState state) {
        return state.form().isJarred();
    }

    private JarRenderer() {
    }
}
