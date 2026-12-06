package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.block.HeadInfo;
import com.coolfreeze23.headinajar.block.JarredHeadBlock;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.staff.Band;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * A jarred mob head: the jar, with the mob's own head (from its own model and texture) floating inside. A creature that
 * is all head (a slime, a ghast, a bee ...) or whose model has no head to take is drawn whole, shrunk to sit in the jar.
 */
public class JarredHeadRenderer implements BlockEntityRenderer<JarredHeadBlockEntity> {
    private static boolean listening;

    public JarredHeadRenderer(BlockEntityRendererProvider.Context context) {
        if (!listening) {
            listening = true;
            // leaving a world (or the server): the stand-ins hold the old client world, so they go
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) -> forget());
        }
    }

    /** Beyond this the head stops turning (it is drawn looking ahead). */
    private static final double TURN_DISTANCE = 32;
    /** Beyond this a creature drawn whole is not drawn (its head part, if it has one, is). */
    private static final double WHOLE_DISTANCE = 48;

    /**
     * The real jar at 1:1 on its plinth (the block's model), its base at (0, 7, 0) px, facing the way the head was set
     * down; the head inside turns to the nearest player, nods when a trade goes through and shakes when it refuses. Its
     * morale shows: an Engaged head holds itself up and bobs a little more; a Disengaged one (or one with a Grievance)
     * hangs its head and looks away from whoever is near.
     */
    @Override
    public void render(JarredHeadBlockEntity head, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        EntityType<?> type = head.entityType();
        if (head.getLevel() == null) return;
        if (type == null) {
            // a discontinued model ("On leave."): its jar stays on the plinth, glass and saline, empty until its creature
            // is registered again
            if (head.onLeave()) {
                pose.pushPose();
                pose.translate(0.5, 7 / 16.0, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(-head.getBlockState().getValue(JarredHeadBlock.FACING).toYRot()));
                draw(null, null, 0, head.jar(), pose, buffers, light, head.getLevel().getGameTime() + partialTick, 0, 0, 1, true, Extra.NONE);
                pose.popPose();
            }
            return;
        }
        float age = head.getLevel().getGameTime() + partialTick;
        float yaw = Mth.lerp(partialTick, head.yawPrev, head.yaw), pitch = Mth.lerp(partialTick, head.pitchPrev, head.pitch);
        double now = head.getLevel().getGameTime() + partialTick;
        double nod = head.since(JarredHeadBlockEntity.EV_NOD, now), no = head.since(JarredHeadBlockEntity.EV_REFUSE, now);
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (head.getBlockPos().getCenter().distanceToSqr(camera) > TURN_DISTANCE * TURN_DISTANCE) yaw = pitch = 0;
        // morale: the band the server sent
        Band band = head.band();
        float bob = 1;
        if (band == Band.GRIEVANCE) {
            // Form 66-G: turned to the wall (the Employee Mount's 150 degrees), not turning to anyone
            yaw = GRIEVANCE_YAW;
            pitch = 12;
        } else if (band == Band.ENGAGED) {
            pitch -= 4;
            bob = 1.4f;
        } else if (band.low()) {
            // 0.8.3, Visitor Hours: a low head lifts its chin for a ghastling (the only thing that does it without cake)
            float visit = 1 - Mth.lerp(partialTick, head.visitPrev, head.visit);
            pitch += 12 * visit;
            yaw += away(head, yaw, partialTick) * visit;
        }
        // 0.8.3, the Cure: a cured head keeps its slump until the snowball lands, then snaps up
        pitch += com.coolfreeze23.headinajar.client.jars.JarsClient.curePitch(head, now, band.low() || band == Band.GRIEVANCE);
        // ... and one that faced the wall keeps facing it until then, and comes round as it snaps up
        float wall = com.coolfreeze23.headinajar.client.jars.JarsClient.cureWall(head, now);
        if (wall > 0 && band != Band.GRIEVANCE) yaw = Mth.lerp(wall, yaw, GRIEVANCE_YAW);
        if (nod >= 0 && nod < 10) pitch += (float) (20 * Math.sin(Math.PI * nod / 10));
        if (no >= 0 && no < 12) yaw += (float) (25 * Math.sin(2 * Math.PI * no / 6) * (1 - no / 12));
        // the desk's moments (curves M1-M5 in HeadMoments), on top of the turn and the nod
        HeadMoments.Offsets m = HeadMoments.at(head, now);
        pitch += m.pitch();
        yaw += m.yaw();
        // the bowl and spoon, in the block's own space, turned as the plinth's model is
        PlinthBowl.draw(head, now, pose, buffers, light, overlay);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-head.getBlockState().getValue(JarredHeadBlock.FACING).toYRot()));
        if (head.badge() >= 0) StaffBadge.draw(pose, buffers, light, head.badge(), StaffBadge.PLINTH);
        pose.translate(0, 7 / 16.0, 0);
        CompoundTag record = head.entityTag();
        Extra extra = m.roll() == 0 && m.forward() == 0 && m.rise() == 0 ? Extra.of(dress(head)) : new Extra(m.roll(), m.forward(), m.rise(), 0, dress(head));
        draw(type, record.contains("VillagerData") ? record.getCompound("VillagerData") : null, size(record), head.jar(),
                pose, buffers, light, age, yaw, pitch, bob, true, extra);
        // 0.8.3: the marks on the glass (the Cure's splat, the happy ghast's breath)
        // (not on the Reduced Jar, nor on an Overflow Bell: their glass is not where the marks are laid)
        if (!HeadInfo.REDUCED.equals(head.jar()) && bell(type, size(record), null, head.jar()) == 0) com.coolfreeze23.headinajar.client.jars.JarDecals.draw(head.getBlockPos(),
                head.getBlockState().getValue(JarredHeadBlock.FACING), type, HeadInfo.COMPACT.equals(head.jar()), pose, buffers, light, now);
        pose.popPose();
    }

    /**
     * What a head does on top of its turn and nod, all zero at rest: a roll (degrees, about its own front), a push toward
     * where it faces and a rise (px); the saline's ripple (0 still, 1 a Lookout's alarm); and how it is dressed.
     */
    public record Extra(float roll, float forward, float rise, float ripple, Dress dress) {
        public static final Extra NONE = new Extra(0, 0, 0, 0, Dress.NONE);

        static Extra of(Dress dress) {
            return dress == Dress.NONE ? NONE : new Extra(0, 0, 0, 0, dress);
        }

        /** Only the saline's ripple. */
        public static Extra ripple(float amount) {
            return amount <= 0 ? NONE : new Extra(0, 0, 0, amount, Dress.NONE);
        }
    }

    /**
     * What the record says of how a head looks (synced as the block's {@code Look}): a sheep's fleece colour (ARGB) or
     * none when shorn, a brown mooshroom, a goat's horns gone, an allay's held item.
     */
    public static final class Dress {
        public static final Dress NONE = new Dress(-1, false, false, true, true, ItemStack.EMPTY);
        final int wool;
        final boolean sheared, brown, leftHorn, rightHorn;
        final ItemStack held;
        /** 0.8.4: a copper golem's head (a Records Clerk) at its copper stage, 1-3 (0 unaffected). */
        final int copper;

        Dress(int wool, boolean sheared, boolean brown, boolean leftHorn, boolean rightHorn, ItemStack held) {
            this(wool, sheared, brown, leftHorn, rightHorn, held, 0);
        }

        Dress(int wool, boolean sheared, boolean brown, boolean leftHorn, boolean rightHorn, ItemStack held, int copper) {
            this.wool = wool;
            this.sheared = sheared;
            this.brown = brown;
            this.leftHorn = leftHorn;
            this.rightHorn = rightHorn;
            this.held = held;
            this.copper = copper;
        }

        /** 0.8.4: a copper golem's head at its stage (0-3). */
        static Dress copper(int stage) {
            return stage <= 0 ? NONE : new Dress(-1, false, false, true, true, ItemStack.EMPTY, stage);
        }

        /** Read from a look tag (the client's registries for the held item). */
        static Dress of(EntityType<?> type, CompoundTag look) {
            if (look.isEmpty() || type == null) return NONE;
            // 0.8.4: the Records Clerk weathers in its jar; its stage is the golem's own weather_state in the look
            if (com.coolfreeze23.headinajar.copper.Copper.COPPER_GOLEM.equals(BuiltInRegistries.ENTITY_TYPE.getKey(type))) {
                return copper(com.coolfreeze23.headinajar.copper.LookFrames.stage(look));
            }
            int wool = -1;
            boolean sheared = false, brown = false, left = true, right = true;
            ItemStack held = ItemStack.EMPTY;
            if (type == EntityType.SHEEP) {
                sheared = look.getBoolean("Sheared");
                if (look.contains("Color")) wool = net.minecraft.world.entity.animal.Sheep.getColor(net.minecraft.world.item.DyeColor.byId(look.getByte("Color")));
            } else if (type == EntityType.MOOSHROOM) {
                brown = "brown".equals(look.getString("Type"));
            } else if (type == EntityType.GOAT) {
                left = !look.contains("HasLeftHorn") || look.getBoolean("HasLeftHorn");
                right = !look.contains("HasRightHorn") || look.getBoolean("HasRightHorn");
            } else if (type == EntityType.ALLAY) {
                var hands = look.getList("HandItems", net.minecraft.nbt.Tag.TAG_COMPOUND);
                var level = Minecraft.getInstance().level;
                if (!hands.isEmpty() && level != null && !hands.getCompound(0).isEmpty()) {
                    held = ItemStack.parseOptional(level.registryAccess(), hands.getCompound(0));
                }
            } else {
                return NONE;
            }
            if (wool == -1 && !sheared && !brown && left && right && held.isEmpty()) return NONE;
            return new Dress(wool, sheared, brown, left, right, held);
        }
    }

    /** Each placed head's dress, read again only when its look tag is a new one (a sync replaces the tag). */
    private static final Map<JarredHeadBlockEntity, Object[]> DRESSES = new WeakHashMap<>();

    static Dress dress(JarredHeadBlockEntity head) {
        CompoundTag look = head.look();
        if (look.isEmpty()) return Dress.NONE;
        Object[] known = DRESSES.get(head);
        if (known != null && known[0] == look) return (Dress) known[1];
        Dress d = Dress.of(head.entityType(), look);
        DRESSES.put(head, new Object[]{look, d});
        return d;
    }

    /** A slime's or magma cube's size from its record ({@code Size} is saved one less than the size), 0 when not there. */
    public static int size(CompoundTag entity) {
        return entity != null && entity.contains("Size") ? entity.getInt("Size") + 1 : 0;
    }

    /** Per head, how far it is turned away from the nearest player now (degrees) and which way it last chose. */
    private static final Map<JarredHeadBlockEntity, float[]> AWAY = new WeakHashMap<>();

    /**
     * A low head turns 20 degrees away from the player it would look at: to the side away from them, chosen again only
     * once they are well to one side (so a player in front does not flip it from side to side), and eased over.
     */
    /** A plinth head with a grievance open faces this far round from its facing (the Employee Mount's wall yaw). */
    static final float GRIEVANCE_YAW = 150;

    private static float away(JarredHeadBlockEntity head, float yaw, float partialTick) {
        float[] s = AWAY.computeIfAbsent(head, h -> new float[]{0, (h.getBlockPos().hashCode() & 1) == 0 ? 1 : -1, -1});
        if (yaw > 8) s[1] = -1;
        else if (yaw < -8) s[1] = 1;
        float want = 20 * s[1];
        float t = head.getLevel().getGameTime() + partialTick;
        float dt = s[2] < 0 ? 1000 : Math.max(0, t - s[2]);
        s[2] = t;
        // eased: a fifth of the way each tick, as the head's own turn is
        s[0] += (want - s[0]) * (1 - (float) Math.pow(0.8, dt));
        return s[0];
    }

    /**
     * The jar's lid and valve rise 7 px over the cell; the bowl reaches 2 px past the plinth's front. 0.8.4: an Overflow
     * Bell reaches past the cell all round and up to its valve (the biggest: 2.4 blocks across, 2.5 tall).
     */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(JarredHeadBlockEntity head) {
        var front = head.getBlockState().getValue(JarredHeadBlock.FACING).getOpposite();
        var box = new net.minecraft.world.phys.AABB(head.getBlockPos()).expandTowards(0, 0.5, 0)
                .expandTowards(front.getStepX() * 2 / 16.0, 0, front.getStepZ() * 2 / 16.0);
        int bell = bell(head.entityType(), size(head.entityTag()), null, head.jar());
        if (bell == 0) return box;
        double half = (BELLS[bell - 1] + 6) / 32.0, up = (BELLS[bell - 1] + 8) / 16.0;
        var c = head.getBlockPos().getCenter();
        return box.minmax(new net.minecraft.world.phys.AABB(c.x - half, head.getBlockPos().getY(), c.z - half, c.x + half, head.getBlockPos().getY() + up, c.z + half));
    }

    /** A whole jarred head (jar and the mob's head inside), at the pose's origin; {@code entityTag}: the villager data, or null. */
    public static void drawJar(EntityType<?> type, CompoundTag entityTag, PoseStack pose, MultiBufferSource buffers, int light, float age) {
        draw(type, entityTag, 0, null, pose, buffers, light, age, 0, 0, 1, false);
    }

    /**
     * 0.8.4: a jarred head on a shelf (on leave): still (it does not tick, so its saline does not bob), its chin down
     * {@code pitch} degrees, in the jar it went into, a Records Clerk at its copper stage ({@code copperStage} 0-3).
     */
    public static void drawShelved(EntityType<?> type, CompoundTag record, String jar, int copperStage, PoseStack pose, MultiBufferSource buffers,
                                   int light, float pitch) {
        CompoundTag villager = record != null && record.contains("VillagerData") ? record.getCompound("VillagerData") : null;
        draw(type, villager, size(record), jar, pose, buffers, light, 0, 0, pitch, 0, true, Extra.of(Dress.copper(copperStage)));
    }

    /** As above, the head inside turned {@code yaw} degrees (clockwise from above, as a player turns) and tipped {@code pitch} (down). */
    public static void drawJar(EntityType<?> type, CompoundTag entityTag, PoseStack pose, MultiBufferSource buffers, int light, float age,
                               float yaw, float pitch) {
        draw(type, entityTag, 0, null, pose, buffers, light, age, yaw, pitch, 1, false);
    }

    /**
     * A whole jarred head in the jar it went into ({@code jar}: the jar's item id, null for a Life Support Jar), at the
     * pose's origin. {@code villagerData}: a villager's data, or null; {@code size}: a slime's or magma cube's size (1, 2,
     * 4 ...), 0 when not known. Always drawn in full (the file card's photo and other screens use this one).
     */
    public static void drawJar(EntityType<?> type, CompoundTag villagerData, int size, String jar, PoseStack pose, MultiBufferSource buffers, int light, float age) {
        draw(type, villagerData, size, jar, pose, buffers, light, age, 0, 0, 1, false);
    }

    /**
     * As above, in the world: the head turned {@code yaw} and tipped {@code pitch} degrees, its bob in the fluid {@code bob}
     * times the usual. A creature drawn whole is left out beyond {@link #WHOLE_DISTANCE} of the camera (the pose's own
     * offset, as the level's renderers set it up), its head part drawn instead if it has one.
     */
    public static void drawJar(EntityType<?> type, CompoundTag villagerData, int size, String jar, PoseStack pose, MultiBufferSource buffers, int light, float age,
                               float yaw, float pitch, float bob) {
        draw(type, villagerData, size, jar, pose, buffers, light, age, yaw, pitch, bob, true, Extra.NONE);
    }

    /** As above, with what the head does on top of its turn, the saline's ripple and its dress ({@link Extra}). */
    public static void drawJar(EntityType<?> type, CompoundTag villagerData, int size, String jar, PoseStack pose, MultiBufferSource buffers, int light, float age,
                               float yaw, float pitch, float bob, Extra extra) {
        draw(type, villagerData, size, jar, pose, buffers, light, age, yaw, pitch, bob, true, extra);
    }

    private static final Quaternionf TURN = new Quaternionf();

    private static void draw(EntityType<?> type, CompoundTag villagerData, int size, String jar, PoseStack pose, MultiBufferSource buffers, int light, float age,
                             float yaw, float pitch, float bobScale, boolean world) {
        draw(type, villagerData, size, jar, pose, buffers, light, age, yaw, pitch, bobScale, world, Extra.NONE);
    }

    private static void draw(EntityType<?> type, CompoundTag villagerData, int size, String jar, PoseStack pose, MultiBufferSource buffers, int light, float age,
                             float yaw, float pitch, float bobScale, boolean world, Extra extra) {
        boolean compact = HeadInfo.COMPACT.equals(jar);
        // 0.8.4: a downsized head is in the Reduced Jar, at 0.6 of its true size
        boolean reduced = HeadInfo.REDUCED.equals(jar);
        JarRenderer.Shape shape = JarRenderer.shape(jar);
        Look look = type == null ? null : look(type, size, villagerData);
        boolean far = false;
        if (world && look != null && look.whole) {
            var m = pose.last().pose();
            far = m.m30() * m.m30() + m.m31() * m.m31() + m.m32() * m.m32() > WHOLE_DISTANCE * WHOLE_DISTANCE;
        }
        int kind = reduced ? 2 : compact ? 1 : 0;
        // 0.8.4: the head at its true size (a giant's as reduced on intake), in this jar or in an Overflow Bell on its base
        boolean asWhole = look != null && look.whole && !far;
        // (sized by the whole creature even where its head part alone is drawn, far off: the bell does not come and go)
        Fit fit = look == null ? null : fit(look, kind, (reduced ? com.coolfreeze23.headinajar.form.Downsizing.RATIO : 1) * headGrowth, look.whole);
        int bell = fit == null ? 0 : fit.bell();
        pose.pushPose();
        float turn = Mth.wrapDegrees(yaw);
        if (compact || fit != null && fit.held()) {
            // the Compact Jar, a long head and a bell hold the head close: past a little turn, the whole jar turns, as a
            // player's does
            float limit = compact ? shape.turn() : HELD_TURN;
            float inside = Mth.clamp(turn, -limit, limit);
            pose.mulPose(Axis.YP.rotationDegrees(-(turn - inside)));
            turn = inside;
        }
        float bob = (bell > 0 ? JarRenderer.openBelled(pose, buffers, light, age, shape) : JarRenderer.openWith(pose, buffers, light, age, shape)) * bobScale;
        float saline = SALINE_TOP[kind];
        if (extra.ripple() > 0) {
            // a Lookout's alarm: the saline stirs (its top rises and falls, never below its rest level, so no head pokes
            // out of it) and the head bobs quicker in it
            float r = extra.ripple();
            saline -= r * (0.6f + 0.45f * Mth.sin(age * 1.3f) + 0.15f * Mth.sin(age * 3.1f + 1)) * shape.head();
            bob += r * 0.4f * Mth.sin(age * 1.9f);
        }
        if (look != null) {
            if (asWhole) drawWhole(look, pose, buffers, light, age, bob, turn, pitch, fit, kind, extra);
            else if (look.head != null && !(look.whole && look.headIsRoot)) drawHead(look, villagerData, pose, buffers, light, bob, turn, pitch, fit, kind, extra);
        }
        if (bell > 0) JarRenderer.closeBell(pose, buffers, light, bell);
        else {
            // a giant's head, reduced on intake, wears the intake band
            JarRenderer.intakeBand = look != null && look.giant;
            JarRenderer.closeWith(pose, buffers, light, shape, saline);
            JarRenderer.intakeBand = false;
        }
        pose.popPose();
    }

    // --- the room inside the jars (jar model space: px, y down, the base's underside at 24) --------------------------

    /**
     * 0.8.4, true size. The room a head has in each jar (wide, compact and the Reduced Jar), in the jar model's space (px,
     * y down, the base's underside at 24), as the glass really stands once {@link JarRenderer} has scaled it (the wide
     * jar's 10 px glass is 13 px across and 12.1 tall). Where a head's neck sits (and a whole creature's feet): on the
     * base plate.
     */
    static final float[] NECK = {22.55f, 22.6f, 22.95f}, FLOOR = NECK;
    /** How far from the axis a head may reach and still turn right round (the wide jar's is a player's head's room). */
    private static final float[] TURN_REACH = {6.4f, 4.6f, 3.8f};
    /** Half the width and depth a head held close (facing the front, the jar turning for it) may have. */
    private static final float[] HELD_HALF = {6.2f, 4.6f, 3.8f};
    /** How tall a head may be: its top under the lid, with room for the bob. */
    private static final float[] HEIGHT = {11.2f, 10.1f, 6.75f};
    /**
     * The saline's top in a jar that holds a creature's head (the jar model's own units, as {@code closeWith} takes them):
     * topped up to just under the lid, so a head at its true size floats under the surface.
     */
    static final float[] SALINE_TOP = {12.2f, 12.3f, 16.2f};
    /** A head held close turns this far inside its jar (degrees); past it the jar turns, as the Compact Jar's does. */
    private static final float HELD_TURN = 6;
    /**
     * The Overflow Bells (0.8.4): a head too big for its jar's glass stands on the jar's base in a glass bell of its own,
     * {@link JarModel#bell} at 16 or 24 px inside (1 and 1.5 blocks), never drawn smaller. Its neck is on the bell's
     * collar. A head too big for the M is a giant's (reduced on intake): a two-block Bell L read on film as glass a player
     * walks through.
     */
    public static final int[] BELLS = {16, 24};
    static final float BELL_NECK = 21;
    /** How far a goat's head is raised in its jar (degrees about its own x; negative lifts the muzzle). */
    private static final float GOAT_RAISE = -50f;
    /**
     * 0.8.4: the head's size in the jar being drawn now, on top of its jar's own (1 always, but while a machine changes
     * it: the Downsizing Tank's wringing, a Cradle's rehydration). Set round one draw by whoever draws it, then put back.
     */
    public static float headGrowth = 1;

    /**
     * How a head sits in its jar: {@code size}, its size against its true size (1, but 0.6 downsized, a giant's ratio
     * reduced on intake, a machine's growth); {@code lift}, how far it floats above its neck (px); {@code held}, whether
     * it is held close (the jar turns past {@link #HELD_TURN}); {@code bell}, 0 in the jar's own glass, else the
     * Overflow Bell it stands in (1-2, {@link #BELLS}).
     */
    public record Fit(float size, float lift, boolean held, int bell) {
    }

    /**
     * 0.8.4: how {@code look} sits in a jar of {@code kind} at {@code k} times its true size (whole: the creature drawn
     * whole). The head is never drawn smaller than it is: past its jar's glass it gets a bell. Only a giant (the
     * {@code saw/intake_reduction} tag, or a creature too big for the biggest bell) is smaller, because it was reduced on
     * intake: then {@code size} carries that ratio too.
     */
    static Fit fit(Look look, int kind, float k, boolean whole) {
        float f = k * intake(look, whole);
        float w = (whole ? look.ww : look.tw) * f, d = (whole ? look.wd : look.td) * f, h = (whole ? look.wh : look.th) * f;
        float reach = (whole ? look.wreach : look.treach) * f, room = Math.max(w, d);
        if (h <= HEIGHT[kind] + 0.01f) {
            if (reach <= TURN_REACH[kind] + 0.01f) return new Fit(f, Math.max(0, (HEIGHT[kind] - h) / 2), false, 0);
            if (room <= 2 * HELD_HALF[kind] + 0.01f) return new Fit(f, Math.max(0, (HEIGHT[kind] - h) / 2), true, 0);
        }
        for (int i = 0; i < BELLS.length; i++) {
            int n = BELLS[i];
            if (room <= n + 0.5f && h <= n + 0.5f) return new Fit(f, Math.max(0, (n + 0.5f - h) / 2), reach > n / 2f + 0.75f, i + 1);
        }
        return new Fit(f, 0, true, BELLS.length);
    }

    /**
     * The size a giant is reduced to on intake: the one on its record (the saw's table, so what is drawn is what the file
     * says), or for a creature too big for the biggest bell and not on the list, the wide jar's glass, held close.
     */
    private static float intake(Look look, boolean whole) {
        if (!look.giant) return 1;
        if (com.coolfreeze23.headinajar.form.BigHeads.giant(look.type)) return com.coolfreeze23.headinajar.form.BigHeads.percent(look.type) / 100f;
        float room = Math.max(whole ? look.ww : look.tw, whole ? look.wd : look.td), h = whole ? look.wh : look.th;
        return Math.min(1, Math.min(2 * HELD_HALF[0] / Math.max(0.01f, room), HEIGHT[0] / Math.max(0.01f, h)));
    }

    /** 0.8.4: the bell (0 none, 1-2) a kept head stands in, in the jar it went into ({@code jar}: its item id, null for a Life Support Jar). */
    public static int bell(EntityType<?> type, int size, CompoundTag villagerData, String jar) {
        Look look = type == null ? null : look(type, size, villagerData);
        if (look == null) return 0;
        int kind = HeadInfo.REDUCED.equals(jar) ? 2 : HeadInfo.COMPACT.equals(jar) ? 1 : 0;
        return fit(look, kind, kind == 2 ? com.coolfreeze23.headinajar.form.Downsizing.RATIO : 1, look.whole).bell();
    }

    /** 0.8.4: a giant's size after its reduction on intake (0-1), or 1 for any other head. */
    public static float intake(EntityType<?> type, int size) {
        Look look = type == null ? null : look(type, size, null);
        return look == null ? 1 : intake(look, look.whole);
    }

    /** The head part (and what goes with it), its box's bottom centre at the jar's neck, turned and tipped about it. */
    private static void drawHead(Look look, CompoundTag villagerData, PoseStack pose, MultiBufferSource buffers, int light, float bob,
                                 float yaw, float pitch, Fit fit, int kind, Extra extra) {
        float neck = fit.bell() > 0 ? BELL_NECK : NECK[kind];
        // its model drawn at its renderer's own scale (a ghast's 4.5, a cat's 0.8) times its size: true size
        float s = look.rs * fit.size();
        float lift = fit.lift();
        Dress dress = extra.dress();
        pose.pushPose();
        pose.translate(0, (neck - lift + bob) / 16f, 0);
        pose.mulPose(TURN.rotationZYX(0, (yaw + look.side) * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD));
        // a moment's push toward where it looks, rise and roll (all 0 at rest)
        if (extra.forward() != 0 || extra.rise() != 0) pose.translate(0, -extra.rise() / 16f, -extra.forward() / 16f);
        if (extra.roll() != 0) pose.mulPose(Axis.ZP.rotationDegrees(extra.roll()));
        pose.scale(s, s, s);
        pose.translate(-look.hcx / 16f, -look.hbottom / 16f, -look.hcz / 16f);
        // the head as the creature holds it at rest (a hoglin's snout down, a goat's head bowed)
        if (look.rest != null) pose.mulPose(look.rest);
        int overlay = OverlayTexture.NO_OVERLAY;
        // a villager's hat brim is wider than the glass: it stays outside the jar
        boolean rim = look.rim != null && look.rim.visible;
        if (look.rim != null) look.rim.visible = false;
        // a goat's horns as it still has them (the model's own switch, as the goat's renderer sets it)
        if (look.leftHorn != null) look.leftHorn.visible = dress.leftHorn;
        if (look.rightHorn != null) look.rightHorn.visible = dress.rightHorn;
        ResourceLocation texture = dress.brown && look.textureBrown != null ? look.textureBrown : look.texture;
        // 0.8.4: a Records Clerk drawn greener by its stage (the stage's sheet found by path beside the golem's own)
        if (dress.copper > 0) texture = com.coolfreeze23.headinajar.client.copper.CopperTextures.stage(texture, dress.copper);
        VertexConsumer base = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        part(look.head, pose, base, light, overlay, 0, 0, 0, 0, 0, 0, -1);
        if (look.leftHorn != null) look.leftHorn.visible = true;
        if (look.rightHorn != null) look.rightHorn.visible = true;
        for (int i = 0; i < look.extras.length; i++) {
            float[] o = look.extraPose[i];
            part(look.extras[i], pose, base, light, overlay, o[0], o[1], o[2], o[3], o[4], o[5], -1);
        }
        for (int i = 0; i < look.overlays.length; i++) {
            // a sheep's fleece: in its dye's colour, and not there once it is shorn
            boolean wool = look.overlayWool[i];
            if (wool && dress.sheared) continue;
            float[] o = look.overlayPose[i];
            part(look.overlays[i], pose, buffers.getBuffer(RenderType.entityCutoutNoCull(look.overlayTexture[i])), light, overlay,
                    o[0], o[1], o[2], o[3], o[4], o[5], wool ? dress.wool : -1);
        }
        // an allay's held item, at its chin, turning with it
        if (!dress.held.isEmpty()) held(look, dress.held, pose, buffers, light);
        // a villager's (or zombie villager's) biome clothes and trade hat, as its own layer dresses its head
        if (look.dressed && villagerData != null) {
            for (ResourceLocation layer : dress(look.dressPrefix, villagerData)) {
                if (layer != null) part(look.head, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(layer)), light, overlay, 0, 0, 0, 0, 0, 0, -1);
            }
        }
        if (look.pumpkin) pumpkin(pose, buffers, light);
        if (look.rim != null) look.rim.visible = rim;
        pose.popPose();
    }

    /** The snow golem's carved pumpkin, where its own layer puts it on the head (in the head part's space). */
    private static void pumpkin(PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0, -0.34375f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.scale(0.625f, -0.625f, -0.625f);
        pose.translate(-0.5f, -0.5f, -0.5f);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(net.minecraft.world.level.block.Blocks.CARVED_PUMPKIN.defaultBlockState(), pose, buffers,
                light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
    }

    /**
     * An item held at the head's chin (an allay's): a quarter of a block's item at the head's own scale, upright, at
     * its chin, half below it and in front (a head scaled to fill its jar has little room under its chin), so it turns and nods with
     * the head (head part space: px, y down, front -Z).
     */
    private static void held(Look look, ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(look.hcx / 16f, (look.hbottom - 0.3f) / 16f, (look.hminZ - 1.2f) / 16f);
        // back to the world's way up, its face to the front
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        pose.scale(HELD_SCALE, HELD_SCALE, HELD_SCALE);
        // an item's sheets are batches drawn after every block entity, so behind the jar's glass and saline (drawn at
        // once) it would fail the depth test and vanish: it is drawn at once too, as the head is
        MultiBufferSource now = type -> buffers.getBuffer(type == net.minecraft.client.renderer.Sheets.translucentItemSheet()
                || type == net.minecraft.client.renderer.Sheets.translucentCullBlockSheet()
                || type == net.minecraft.client.renderer.Sheets.cutoutBlockSheet() || type == net.minecraft.client.renderer.Sheets.solidBlockSheet()
                ? RenderType.entityCutoutNoCull(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS) : type);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, net.minecraft.world.item.ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                pose, now, Minecraft.getInstance().level, 0);
        pose.popPose();
    }

    /** The held item's size: FIXED draws a flat item a whole block (16 px) across, so 0.22 is 3.5 px at the head's scale. */
    private static final float HELD_SCALE = 0.22f;

    /** The whole creature through its own renderer (no shadow, no name), standing on the jar's floor, turned about its middle. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void drawWhole(Look look, PoseStack pose, MultiBufferSource buffers, int light, float age, float bob, float yaw, float pitch, Fit fit,
                                  int kind, Extra extra) {
        float floor = fit.bell() > 0 ? BELL_NECK : FLOOR[kind];
        // drawn through its own renderer, which applies its own scale: its size alone
        float s = fit.size();
        float lift = fit.lift();
        Entity e = look.entity;
        int tick = Mth.floor(age);
        e.tickCount = tick;
        pose.pushPose();
        pose.translate(0, (floor - lift + bob) / 16f, 0);
        // back to the world's way up (the renderer turns it over again itself)
        pose.scale(-1, -1, 1);
        pose.mulPose(TURN.rotationZYX(0, -(yaw + look.side) * Mth.DEG_TO_RAD, -pitch * Mth.DEG_TO_RAD));
        // a moment's push toward where it faces (the jar's front, -Z, as the creature is turned), rise (y is up here) and roll
        if (extra.forward() != 0 || extra.rise() != 0) pose.translate(0, extra.rise() / 16f, -extra.forward() / 16f);
        if (extra.roll() != 0) pose.mulPose(Axis.ZP.rotationDegrees(-extra.roll()));
        pose.scale(s, s, s);
        pose.translate(-look.wcx / 16f, -look.wbottom / 16f, -look.wcz / 16f);
        ((EntityRenderer) look.renderer).render(e, FACING_YAW, age - tick, pose, buffers, light);
        pose.popPose();
    }

    /** A creature turned this way looks out of the jar's front (-Z), as a head part does. */
    private static final float FACING_YAW = 180;
    /**
     * Long swimmers show their side, as fish in a tank do (a fish facing you is a sliver). These tables are keyed by id
     * string (0.8.0), so a creature another mod delivers under vanilla's name has a row without its class being named.
     */
    private static final Set<String> SIDE_ON = ids("cod", "salmon", "tropical_fish", "tadpole", "silverfish", "endermite");
    /** Heads whose face is on their sides, down a long snout: turned three-quarters, so the eyes show. */
    private static final Set<String> THREE_QUARTER = ids("hoglin", "zoglin", "frog");

    private static Set<String> ids(String... paths) {
        return java.util.Arrays.stream(paths).map(p -> "minecraft:" + p).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private static String id(EntityType<?> type) {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    /** Draws {@code part} at the given place and turn (px, radians), its own pose put back afterwards. */
    private static void part(ModelPart part, PoseStack pose, VertexConsumer buffer, int light, int overlay,
                             float x, float y, float z, float xRot, float yRot, float zRot, int colour) {
        float px = part.x, py = part.y, pz = part.z, rx = part.xRot, ry = part.yRot, rz = part.zRot;
        float sx = part.xScale, sy = part.yScale, sz = part.zScale;
        boolean visible = part.visible;
        part.x = x;
        part.y = y;
        part.z = z;
        part.xRot = xRot;
        part.yRot = yRot;
        part.zRot = zRot;
        part.xScale = part.yScale = part.zScale = 1;
        part.visible = true;
        part.render(pose, buffer, light, overlay, colour);
        part.x = px;
        part.y = py;
        part.z = pz;
        part.xRot = rx;
        part.yRot = ry;
        part.zRot = rz;
        part.xScale = sx;
        part.yScale = sy;
        part.zScale = sz;
        part.visible = visible;
    }

    // --- what each creature looks like, worked out once ----------------------------------------------------------

    /** Creatures that are all head: drawn whole in the jar. */
    private static final Set<String> ALL_HEAD = ids("slime", "magma_cube", "shulker", "vex", "bee",
            "silverfish", "endermite", "tadpole", "ghast",
            // a fish's head alone is a stub of a block: the whole fish reads
            "cod", "salmon",
            // 0.8.0: the sulfur cube is one cube, as a slime is
            "sulfur_cube");

    /**
     * Parts beside the head that belong to the face (siblings in the model, not the head's own children): a chicken's beak
     * and wattle, a rabbit's ears and nose. Field names, as the model classes have them.
     */
    private static final Map<String, String[]> EXTRAS = Map.of(
            "minecraft:chicken", new String[]{"beak", "redThing"},
            "minecraft:rabbit", new String[]{"rightEar", "leftEar", "nose"});

    /**
     * Creatures with no head part whose drawing whole would not fit the jar's saline: the parts that stand for the head
     * (the first is the head, the rest go with it). A ghast's body is its face, a squid's mantle its head; a strider is
     * all body on legs; the Wither is three heads. The first part is looked for anywhere in the model (a nautilus keeps
     * its body under a root part), the rest among the model root's own children.
     */
    private static final Map<String, String[]> PARTS = Map.of(
            "minecraft:ghast", new String[]{"body"},
            "minecraft:squid", new String[]{"body"},
            "minecraft:glow_squid", new String[]{"body"},
            "minecraft:strider", new String[]{"body"},
            "minecraft:wither", new String[]{"center_head", "right_head", "left_head"},
            // 0.8.0: the happy ghast is its face, as the ghast is; a nautilus's head is the part with the tentacles, under
            // its shell
            "minecraft:happy_ghast", new String[]{"body"},
            "minecraft:nautilus", new String[]{"body"},
            "minecraft:zombie_nautilus", new String[]{"body"});

    /** Layers that dress the head with a model of their own and a texture of their own (wool, a drowned's weed, a stray's rags). */
    private static final Set<String> HEAD_LAYERS = Set.of("SheepFurLayer", "DrownedOuterLayer", "SkeletonClothingLayer");

    /** One creature's stand-in and how its head (or whole body) sits in each jar. */
    static final class Look {
        final EntityType<?> type;
        final Entity entity;
        final EntityRenderer<?> renderer;
        final boolean whole;
        ModelPart head;
        /** The head part is the model's root (a creature with no head of its own): for faces only, never drawn as a head. */
        boolean headIsRoot;
        ResourceLocation texture;
        ModelPart[] extras = new ModelPart[0];
        float[][] extraPose = new float[0][];
        ModelPart[] overlays = new ModelPart[0];
        float[][] overlayPose = new float[0][];
        ResourceLocation[] overlayTexture = new ResourceLocation[0];
        /** Which overlays are a sheep's fleece (tinted by its dye, left off when shorn). */
        boolean[] overlayWool = new boolean[0];
        /** A brown mooshroom's texture (the stand-in is red); a goat's horns (children of its head), or null. */
        ResourceLocation textureBrown;
        ModelPart leftHorn, rightHorn;
        boolean dressed, pumpkin;
        /** Degrees a whole creature is turned from facing the front (a fish side-on). */
        float side;
        String dressPrefix;
        /** A villager's hat brim (a child of its head), left off in the jar. */
        ModelPart rim;
        /** The head's box (px, part space, y down): its bottom centre and its front. */
        float hcx, hbottom, hcz, hminZ;
        /** The head part's own turn as the model rests (null when none). */
        org.joml.Quaternionf rest;
        /** The whole creature's box (px, the renderer's space, y up): its bottom centre. */
        float wcx, wbottom, wcz;
        /**
         * 0.8.4, true size: the renderer's own scale (a ghast's 4.5, a cat's 0.8); the head's true box (its model's box at
         * that scale: width, depth, height, and its farthest reach from its turning axis); the whole creature's, as its
         * renderer draws it; and whether it is a giant (reduced on intake).
         */
        float rs = 1, tw, td, th, treach, ww, wd, wh, wreach;
        boolean giant;
        /** The head and texture for the renderers that take a face from it. */
        Head asHead;
        /** What was measured (the model's own px), for the notes and the species board. */
        float headReach, headHeight, wholeReach, wholeHeight;

        Look(EntityType<?> type, Entity entity, EntityRenderer<?> renderer, boolean whole) {
            this.type = type;
            this.entity = entity;
            this.renderer = renderer;
            this.whole = whole;
        }
    }

    /** One look per creature (and per slime size), made in the current client world; let go with it. */
    private static final Map<EntityType<?>, Look[]> LOOKS = new IdentityHashMap<>();
    private static final int SIZES = 9;
    private static net.minecraft.client.multiplayer.ClientLevel looksLevel;

    /** Forgets every stand-in (leaving a world). */
    public static void forget() {
        LOOKS.clear();
        looksLevel = null;
    }

    /** The look of {@code type} (a slime at {@code size}; a villager dressed by its data), or null when it cannot be drawn. */
    static Look look(EntityType<?> type, int size, CompoundTag villagerData) {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        if (looksLevel != mc.level) {
            // another world since they were made (a dimension change makes a new client world)
            LOOKS.clear();
            looksLevel = mc.level;
        }
        int slot = type == EntityType.SLIME || type == EntityType.MAGMA_CUBE ? Mth.clamp(size, 0, SIZES - 1) : 0;
        Look[] bySize = LOOKS.computeIfAbsent(type, t -> new Look[SIZES]);
        Look look = bySize[slot];
        // the renderers are made again on a resource reload: the old parts are no longer the ones drawn
        if (look != null && look.renderer != null && mc.getEntityRenderDispatcher().getRenderer(look.entity) != look.renderer) look = null;
        if (look == null) {
            look = make(type, slot);
            bySize[slot] = look;
        }
        if (look.renderer == null) return null;
        if (look.entity instanceof net.minecraft.world.entity.npc.VillagerDataHolder holder && villagerData != null && !villagerData.isEmpty()) {
            var data = villagerData(villagerData);
            if (data != null && data != holder.getVillagerData()) holder.setVillagerData(data);
        }
        return look;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Look make(EntityType<?> type, int size) {
        var mc = Minecraft.getInstance();
        Entity entity = type.create(mc.level);
        if (entity == null) return new Look(type, null, null, false);
        if (entity instanceof net.minecraft.world.entity.monster.Slime slime && size > 0) slime.setSize(size, false);
        standIn(entity);
        EntityRenderer<?> renderer = mc.getEntityRenderDispatcher().getRenderer(entity);
        EntityModel<?> model = renderer instanceof LivingEntityRenderer<?, ?> living ? living.getModel() : null;
        ModelPart head = model == null ? null : HostHeads.find(model);
        ModelPart horseMouth = null;
        if (model instanceof net.minecraft.client.model.HorseModel<?>) {
            // a horse's head comes on its neck and mane: the skull and muzzle alone
            ModelPart parts = field(model, "headParts");
            if (parts != null && parts.hasChild("head")) {
                head = parts.getChild("head");
                if (parts.hasChild("upper_mouth")) horseMouth = parts.getChild("upper_mouth");
            }
        }
        String key = id(type);
        String[] parts = PARTS.get(key);
        var named = parts != null && model instanceof HierarchicalModel<?> hierarchical ? hierarchical.getAnyDescendantWithName(parts[0]) : java.util.Optional.<ModelPart>empty();
        if (named.isPresent()) head = named.get();
        else parts = null;
        boolean whole = parts == null && (ALL_HEAD.contains(key) || head == null);
        Look look = new Look(type, entity, renderer, whole);
        if (SIDE_ON.contains(key)) look.side = 90;
        else if (THREE_QUARTER.contains(key)) look.side = 35;
        if (head == null && model instanceof HierarchicalModel<?> hierarchical) {
            // no head: its whole body stands for one where only a face is wanted (the Cerebral Array's specimen jars)
            head = hierarchical.root();
            look.headIsRoot = true;
        }
        look.head = head;
        if (renderer instanceof LivingEntityRenderer living && entity instanceof LivingEntity le) look.texture = living.getTextureLocation(le);
        if (head != null && model != null && !look.headIsRoot) {
            List<ModelPart> extras = new ArrayList<>();
            List<float[]> poses = new ArrayList<>();
            var headPose = head.getInitialPose();
            if (model instanceof net.minecraft.client.model.HumanoidModel<?> humanoid) {
                extras.add(humanoid.hat);
                poses.add(relative(humanoid.hat, headPose));
            }
            if (horseMouth != null) {
                extras.add(horseMouth);
                poses.add(relative(horseMouth, headPose));
            }
            if (parts != null) {
                var root = ((HierarchicalModel<?>) model).root();
                for (int i = 1; i < parts.length; i++) {
                    if (!root.hasChild(parts[i])) continue;
                    extras.add(root.getChild(parts[i]));
                    poses.add(relative(root.getChild(parts[i]), headPose));
                }
            }
            for (String name : EXTRAS.getOrDefault(key, new String[0])) {
                ModelPart p = field(model, name);
                if (p != null) {
                    extras.add(p);
                    poses.add(relative(p, headPose));
                }
            }
            look.extras = extras.toArray(new ModelPart[0]);
            look.extraPose = poses.toArray(new float[0][]);
            if (renderer instanceof LivingEntityRenderer<?, ?> living) layers(look, living, headPose);
            look.dressed = type == EntityType.VILLAGER || type == EntityType.ZOMBIE_VILLAGER;
            look.dressPrefix = type == EntityType.VILLAGER ? "villager" : "zombie_villager";
            look.pumpkin = type == EntityType.SNOW_GOLEM;
            if (type == EntityType.VILLAGER || type == EntityType.ZOMBIE_VILLAGER || type == EntityType.WANDERING_TRADER) look.rim = field(model, "hatRim");
            if (type == EntityType.GOAT) {
                if (head.hasChild("left_horn")) look.leftHorn = head.getChild("left_horn");
                if (head.hasChild("right_horn")) look.rightHorn = head.getChild("right_horn");
                // its face is a muzzle bowed 55 degrees, under 7 px of horn: as it grazes it is 20 px tall and fits the jar
                // at a third of its size. Raised, it looks out at you, horns swept back, and fits at half.
                look.rest = new org.joml.Quaternionf().rotationX(GOAT_RAISE * Mth.DEG_TO_RAD);
            }
        }
        if (entity instanceof net.minecraft.world.entity.animal.MushroomCow cow && renderer instanceof LivingEntityRenderer living) {
            // the stand-in is red; a brown one's texture as its renderer picks it
            cow.setVariant(net.minecraft.world.entity.animal.MushroomCow.MushroomType.BROWN);
            look.textureBrown = living.getTextureLocation(cow);
            cow.setVariant(net.minecraft.world.entity.animal.MushroomCow.MushroomType.RED);
        }
        if (look.head != null && look.texture != null) look.asHead = new Head(look.head, look.texture);
        measure(look);
        return look;
    }

    /** Fish out of water lie on their side and a shulker keeps its lid shut: in a jar of saline they swim, and it peeks. */
    private static void standIn(Entity entity) {
        try {
            if (IN_WATER == null) {
                IN_WATER = Entity.class.getDeclaredField("wasTouchingWater");
                IN_WATER.setAccessible(true);
            }
            IN_WATER.setBoolean(entity, true);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        if (entity instanceof net.minecraft.world.entity.monster.Shulker) {
            try {
                for (String name : new String[]{"currentPeekAmount", "currentPeekAmountO"}) {
                    Field f = net.minecraft.world.entity.monster.Shulker.class.getDeclaredField(name);
                    f.setAccessible(true);
                    f.setFloat(entity, 0.4f);
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        // a pufferfish in a jar is puffed up: all head, as the saw found it
        if (entity instanceof net.minecraft.world.entity.animal.Pufferfish puffer) puffer.setPuffState(2);
        entity.setYRot(FACING_YAW);
        entity.setXRot(0);
        if (entity instanceof LivingEntity living) {
            living.yBodyRot = living.yBodyRotO = FACING_YAW;
            living.yHeadRot = living.yHeadRotO = FACING_YAW;
        }
        entity.yRotO = FACING_YAW;
        entity.xRotO = 0;
    }

    private static Field IN_WATER;

    /** {@code part}'s place and turn relative to the head's (both as the model rests). */
    private static float[] relative(ModelPart part, net.minecraft.client.model.geom.PartPose head) {
        var p = part.getInitialPose();
        return new float[]{p.x - head.x, p.y - head.y, p.z - head.z, p.xRot, p.yRot, p.zRot};
    }

    /** A model part held in a field of the model (or its superclasses), or null. */
    private static ModelPart field(Object model, String name) {
        for (Class<?> c = model.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                if (f.getType() != ModelPart.class) return null;
                f.setAccessible(true);
                return (ModelPart) f.get(model);
            } catch (NoSuchFieldException e) {
                // look further up
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    /** The head layers ({@link #HEAD_LAYERS}): each one's own model's head, drawn over the head with that layer's texture. */
    private static void layers(Look look, LivingEntityRenderer<?, ?> renderer, net.minecraft.client.model.geom.PartPose headPose) {
        List<RenderLayer<?, ?>> found;
        try {
            Field f = LivingEntityRenderer.class.getDeclaredField("layers");
            f.setAccessible(true);
            found = new ArrayList<>((List<RenderLayer<?, ?>>) f.get(renderer));
        } catch (ReflectiveOperationException | RuntimeException e) {
            return;
        }
        List<ModelPart> parts = new ArrayList<>();
        List<float[]> poses = new ArrayList<>();
        List<ResourceLocation> textures = new ArrayList<>();
        List<Boolean> wool = new ArrayList<>();
        for (RenderLayer<?, ?> layer : found) {
            if (!HEAD_LAYERS.contains(layer.getClass().getSimpleName())) continue;
            EntityModel<?> model = null;
            ResourceLocation texture = null;
            for (Class<?> c = layer.getClass(); c != null && c != RenderLayer.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    try {
                        f.setAccessible(true);
                        Object value = f.get(java.lang.reflect.Modifier.isStatic(f.getModifiers()) ? null : layer);
                        if (model == null && value instanceof EntityModel<?> m) model = m;
                        if (texture == null && value instanceof ResourceLocation r) texture = r;
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                    }
                }
            }
            ModelPart head = model == null ? null : HostHeads.find(model);
            if (head == null || texture == null) continue;
            parts.add(head);
            poses.add(relative(head, headPose));
            textures.add(texture);
            wool.add(layer instanceof net.minecraft.client.renderer.entity.layers.SheepFurLayer);
        }
        look.overlays = parts.toArray(new ModelPart[0]);
        look.overlayPose = poses.toArray(new float[0][]);
        look.overlayTexture = textures.toArray(new ResourceLocation[0]);
        look.overlayWool = new boolean[wool.size()];
        for (int i = 0; i < wool.size(); i++) look.overlayWool[i] = wool.get(i);
    }

    /** The boxes once: the head with all that goes with it, and the whole creature as its renderer draws it. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void measure(Look look) {
        look.rs = rendererScale(look);
        Bounds b = new Bounds();
        boolean rim = look.rim != null && look.rim.visible;
        if (look.rim != null) look.rim.visible = false;
        if (look.head != null && !look.headIsRoot) {
            PoseStack pose = new PoseStack();
            var at = look.head.getInitialPose();
            if (at.xRot != 0 || at.yRot != 0 || at.zRot != 0) look.rest = new org.joml.Quaternionf().rotationZYX(at.zRot, at.yRot, at.xRot);
            if (look.rest != null) pose.mulPose(look.rest);
            part(look.head, pose, b, 0, 0, 0, 0, 0, 0, 0, 0, -1);
            for (int i = 0; i < look.extras.length; i++) {
                float[] o = look.extraPose[i];
                part(look.extras[i], pose, b, 0, 0, o[0], o[1], o[2], o[3], o[4], o[5], -1);
            }
            for (int i = 0; i < look.overlays.length; i++) {
                float[] o = look.overlayPose[i];
                part(look.overlays[i], pose, b, 0, 0, o[0], o[1], o[2], o[3], o[4], o[5], -1);
            }
            if (look.pumpkin) {
                // the snow golem's carved pumpkin (drawn over the head, not part of it): a 10 px block about the head
                b.minX = Math.min(b.minX, -5 / 16f);
                b.maxX = Math.max(b.maxX, 5 / 16f);
                b.minZ = Math.min(b.minZ, -5 / 16f);
                b.maxZ = Math.max(b.maxZ, 5 / 16f);
                b.minY = Math.min(b.minY, -10.5f / 16f);
                b.maxY = Math.max(b.maxY, -0.5f / 16f);
            }
            if (b.any()) {
                // a turning head needs its corners' reach; one facing the front of the Compact Jar only its sides
                look.hcx = b.cx();
                look.hcz = b.cz();
                look.hbottom = b.maxY * 16;
                look.hminZ = b.minZ * 16;
                look.headReach = b.reach();
                look.headHeight = (b.maxY - b.minY) * 16;
                look.tw = (b.maxX - b.minX) * 16 * look.rs;
                look.td = (b.maxZ - b.minZ) * 16 * look.rs;
                look.th = look.headHeight * look.rs;
                look.treach = look.headReach * look.rs;
            }
        }
        if (look.rim != null) look.rim.visible = rim;
        if (look.whole && look.renderer != null) {
            b.clear();
            try {
                ((EntityRenderer) look.renderer).render(look.entity, FACING_YAW, 0, new PoseStack(), b, 0xF000F0);
            } catch (RuntimeException e) {
                // a renderer that cannot draw a stand-in: drawn as nothing
            }
            if (look.type == EntityType.PUFFERFISH && b.any()) {
                // its renderer bobs it up and down 0.08 of a block: room for that, so it never dips through the saline
                b.minY -= 0.08f;
                b.maxY += 0.08f;
            }
            if (b.any()) {
                look.wcx = b.cx();
                look.wcz = b.cz();
                look.wbottom = b.minY * 16;
                look.wholeReach = b.reach();
                look.wholeHeight = (b.maxY - b.minY) * 16;
                look.ww = (b.maxX - b.minX) * 16;
                look.wd = (b.maxZ - b.minZ) * 16;
                look.wh = look.wholeHeight;
                look.wreach = look.wholeReach;
            }
        }
        // a giant: reduced on intake (the tag), or too big for the biggest bell however it came to be in a jar
        look.giant = look.type.is(com.coolfreeze23.headinajar.staff.SawTable.INTAKE) || fit(look, 0, 1, look.whole).bell() == BELLS.length
                && (look.whole ? Math.max(look.ww, look.wd) > BELLS[BELLS.length - 1] + 0.5f || look.wh > BELLS[BELLS.length - 1] + 0.5f
                : Math.max(look.tw, look.td) > BELLS[BELLS.length - 1] + 0.5f || look.th > BELLS[BELLS.length - 1] + 0.5f);
    }

    /**
     * The scale a creature's renderer draws it at (a ghast's 4.5, a cat's 0.8, a baby's half): its {@code scale} method
     * (the most derived one) run on a blank pose, times the creature's own scale. The head part alone is drawn through
     * the model, not the renderer, so this is what makes it its true size.
     */
    private static float rendererScale(Look look) {
        if (!(look.renderer instanceof LivingEntityRenderer<?, ?>) || !(look.entity instanceof LivingEntity le)) return 1;
        try {
            java.lang.reflect.Method m = null;
            for (Class<?> c = look.renderer.getClass(); c != null && m == null; c = c.getSuperclass()) {
                for (java.lang.reflect.Method x : c.getDeclaredMethods()) {
                    var p = x.getParameterTypes();
                    if (x.getName().equals("scale") && p.length == 3 && p[1] == PoseStack.class && p[2] == float.class) {
                        m = x;
                        break;
                    }
                }
            }
            if (m == null) return le.getScale();
            m.setAccessible(true);
            PoseStack ps = new PoseStack();
            m.invoke(look.renderer, le, ps, 0f);
            var mat = ps.last().pose();
            float sx = (float) Math.sqrt(mat.m00() * mat.m00() + mat.m01() * mat.m01() + mat.m02() * mat.m02());
            float s = sx * le.getScale();
            return s > 0.01f && s < 64 ? s : 1;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            return 1;
        }
    }

    /** What a creature's look measured, for the species board: "head" or "whole", its true box (px), and how it sits in each jar. */
    public static String describe(EntityType<?> type, int size) {
        Look look = look(type, size, null);
        if (look == null) return "none";
        boolean whole = look.whole;
        StringBuilder out = new StringBuilder();
        out.append(String.format(java.util.Locale.ROOT, "%s true %.1fx%.1fx%.1f reach %.1f rscale %.3f%s", whole ? "whole" : "head",
                whole ? look.ww : look.tw, whole ? look.wd : look.td, whole ? look.wh : look.th, whole ? look.wreach : look.treach, look.rs,
                look.giant ? " giant" : ""));
        String[] kinds = {"wide", "compact", "reduced"};
        for (int k = 0; k < 3; k++) {
            Fit f = fit(look, k, k == 2 ? com.coolfreeze23.headinajar.form.Downsizing.RATIO : 1, whole);
            out.append(String.format(java.util.Locale.ROOT, " %s %.3f%s%s", kinds[k], f.size(), f.held() ? " held" : "",
                    f.bell() > 0 ? " bell" + BELLS[f.bell() - 1] : ""));
        }
        if (!whole) out.append(" extras ").append(look.extras.length).append(" layers ").append(look.overlays.length);
        return out.toString();
    }

    /** The smallest box round every vertex drawn into it (it takes every buffer and draws nothing). */
    static final class Bounds implements VertexConsumer, MultiBufferSource {
        float minX, minY, minZ, maxX, maxY, maxZ;

        Bounds() {
            clear();
        }

        void clear() {
            minX = minY = minZ = Float.POSITIVE_INFINITY;
            maxX = maxY = maxZ = Float.NEGATIVE_INFINITY;
        }

        boolean any() {
            return minX <= maxX;
        }

        float cx() {
            return (minX + maxX) / 2 * 16;
        }

        float cz() {
            return (minZ + maxZ) / 2 * 16;
        }

        /** The farthest a corner reaches from the box's vertical axis (px). */
        float reach() {
            float hx = (maxX - minX) / 2 * 16, hz = (maxZ - minZ) / 2 * 16;
            return (float) Math.sqrt(hx * hx + hz * hz);
        }

        /** The larger half-width (px). */
        float half() {
            return Math.max(maxX - minX, maxZ - minZ) / 2 * 16;
        }

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return this;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            minZ = Math.min(minZ, z);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
            maxZ = Math.max(maxZ, z);
            return this;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
            addVertex(x, y, z);
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }

    // --- villagers --------------------------------------------------------------------------------------------------

    /** A villager's look by its data tag, parsed once (it is drawn every frame). */
    private static final Map<CompoundTag, VillagerData> VILLAGER_DATA = new HashMap<>();

    private static VillagerData villagerData(CompoundTag tag) {
        var known = VILLAGER_DATA.get(tag);
        if (known != null) return known;
        var parsed = VillagerData.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag).result().orElse(null);
        if (parsed != null) {
            if (VILLAGER_DATA.size() > 256) {
                VILLAGER_DATA.clear();
                DRESS.clear();
            }
            VILLAGER_DATA.put(tag.copy(), parsed);
        }
        return parsed;
    }

    /** A villager's biome clothes and trade hat textures (as its profession layer has them), by its parsed data. */
    private static final Map<VillagerData, ResourceLocation[]> DRESS = new IdentityHashMap<>();

    private static ResourceLocation[] dress(String prefix, CompoundTag tag) {
        VillagerData data = villagerData(tag);
        if (data == null) return new ResourceLocation[0];
        return DRESS.computeIfAbsent(data, d -> {
            ResourceLocation biome = BuiltInRegistries.VILLAGER_TYPE.getKey(d.getType());
            ResourceLocation job = BuiltInRegistries.VILLAGER_PROFESSION.getKey(d.getProfession());
            return new ResourceLocation[]{
                    biome.withPath(p -> "textures/entity/" + prefix + "/type/" + p + ".png"),
                    d.getProfession() == VillagerProfession.NONE ? null : job.withPath(p -> "textures/entity/" + prefix + "/profession/" + p + ".png")};
        });
    }

    // --- for the other renderers: a creature's head part and texture --------------------------------------------------

    /** A mob's head part and its texture (the part as the mob's model has it; restore its pose after drawing). */
    record Head(ModelPart part, ResourceLocation texture) {
    }

    /** The head of {@code type} (a villager dressed by its data; a creature with no head, its whole model), or null. */
    static Head head(EntityType<?> type, CompoundTag villagerData) {
        Look look = look(type, 0, villagerData);
        return look == null ? null : look.asHead;
    }
}
