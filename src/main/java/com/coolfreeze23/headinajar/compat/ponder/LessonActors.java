package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.compat.ponder.OrientationPonder.Step;
import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.form.FormEvents;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaLogic;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.mojang.math.Axis;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.TrackedElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/** Every actor belongs to the schematic. Rewinding a scene recreates the cast and all of its animation state. */
final class LessonActors {
    private LessonActors() {}

    static ElementLink<EntityElement> spawn(SceneBuilder scene, Vec3 feet, String actor, String item,
                                            List<String> icons, List<String> links, List<Step> steps) {
        if (actor.equals("@mech"))
            return MechMotion.spawn(scene, feet, frame(item, icons, links), item, steps);
        if (actor.equals("@jar")) {
            var link = JarDemo.spawn(scene, feet);
            if (item.equals("hat_mount")) {
                // The jar first appears for the mount. Seat the hat as the next equip icon arrives.
                int mountTicks = steps.get(1).durationTicks();
                scene.addInstruction(s -> s.resolveOptional(link).ifPresent(ref ->
                        ref.ifPresent(e -> s.addElement(new Helmet(e, mountTicks + 12 + 32)))));
            }
            scene.world().modifyEntity(link, entity -> {
                var jar = (HeadJarEntity) entity;
                switch (item) {
                    // Square the jar to the ledge or water lane before it appears. Turning an
                    // 11 px plate at 1.3x scale would sweep the corners through the stone.
                    case "suction_cups", "charging_dock" -> jar.setYRot(-90);
                    case "spider_legs", "water_jet" -> jar.setYRot(90);
                    case "compact_life_support_jar" -> jar.setCompact(true);
                    case "reduced_jar" -> jar.setReduced(true);
                    case "relay_goggles_mk2" -> jar.setGoggles(new ItemStack(ModRegistry.RELAY_GOGGLES_MK2.get()));
                    case "relay_goggles_mk3" -> jar.setGoggles(new ItemStack(ModRegistry.RELAY_GOGGLES_MK3.get()));
                    case "quantum_goggles" -> jar.setGoggles(new ItemStack(ModRegistry.QUANTUM_GOGGLES.get()));
                }
            });
            return link;
        }
        return scene.world().createEntity(level -> {
            Entity e = switch (actor) {
                case "@worker", "@pig" -> LessonPig.create(level);
                case "@shell" -> LessonShell.create(level, item);
                case "@body" -> {
                    var body = new HeadlessBody(ModRegistry.HEADLESS_BODY.get(), level);
                    var player = Minecraft.getInstance().player;
                    if (player != null) body.setOwner(player.getUUID(), player.getGameProfile().getName());
                    body.setCollar(true);
                    yield body;
                }
                case "@player" -> mannequin(level, item);
                default -> Objects.requireNonNull(type(actor, item).create(level), actor);
            };
            if (e instanceof LessonPig pig) pig.hire(actor.equals("@worker") && !item.equals("time_clock"));
            if (actor.equals("@host")) Hosts.data(e).host = true;
            if (e instanceof Mob mob) mob.setNoAi(true);
            e.setNoGravity(true);
            e.setSilent(true);
            e.setDeltaMovement(Vec3.ZERO);
            float yaw = actor.equals("@shell") && !item.equals("lunk_chassis") ? 90 :
                    actor.equals("@host") || actor.equals("@cow") ? 108 : 145;
            e.moveTo(feet.x, feet.y, feet.z, yaw, 0);
            if (e instanceof LivingEntity living) {
                living.yBodyRotO = living.yBodyRot = living.yHeadRotO = living.yHeadRot = yaw;
            }
            return e;
        });
    }

    /** A placed head has no armour slots. Match JarRenderer.helmet on the demo's full-size lid. */
    private static final class Helmet extends TrackedElementBase<Entity> {
        private final ItemStack hat = OrientationPonder.icon("hard_hat");
        private int delay;

        Helmet(Entity jar, int delay) {
            super(jar);
            this.delay = delay;
        }

        @Override
        public void tick(PonderScene scene) {
            if (delay > 0) delay--;
        }

        @Override
        public void renderLast(PonderLevel level, MultiBufferSource buffers, GuiGraphics graphics, float pt) {
            if (delay > 0) return;
            ifPresent(jar -> {
                var pose = graphics.pose();
                pose.pushPose();
                pose.translate(Mth.lerp(pt, jar.xOld, jar.getX()), Mth.lerp(pt, jar.yOld, jar.getY()) + .98,
                        Mth.lerp(pt, jar.zOld, jar.getZ()));
                pose.mulPose(Axis.YP.rotationDegrees(180 - jar.getYRot()));
                pose.scale(.62f, .62f, .62f);
                Minecraft.getInstance().getItemRenderer().renderStatic(hat, ItemDisplayContext.HEAD,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, jar.level(), jar.getId());
                pose.popPose();
            });
        }
    }

    /** A dressed mannequin lets the lesson show both hands without creating a network player. */
    private static ArmorStand mannequin(Level level, String item) {
        var stand = new ArmorStand(EntityType.ARMOR_STAND, level);
        var pose = stand.saveWithoutId(new CompoundTag());
        pose.putBoolean("ShowArms", true);
        pose.putBoolean("NoBasePlate", true);
        stand.load(pose);
        stand.setSilent(true);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.PLAYER_HEAD));
        stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
        stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
        stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        var held = switch (item) {
            case "injection_rig" -> ModRegistry.SERUM_CASSETTE.get();
            case "mecha_medical_injector" -> ModRegistry.BIO_GEL.get();
            case "relay_mast", "signal_jammer", "emp_grenade" -> ModRegistry.COLLAR_CAM.get();
            case "entangled_shard", "quantum_knot" -> ModRegistry.ENTANGLED_PAIR.get();
            case "job_card" -> Items.PAPER;
            default -> BuiltInRegistries.ITEM.getOptional(HeadInAJar.id(item)).orElseThrow();
        };
        if (!item.equals("mecha_passenger_pod"))
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(held));
        if (item.startsWith("collar_") && !item.equals("collar_cam"))
            stand.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModRegistry.COLLAR_CAM.get()));
        return stand;
    }

    static float height(String actor, String item, List<String> icons, List<String> links) {
        return switch (actor) {
            case "@jar" -> switch (item) {
                case "compact_life_support_jar" -> FormEvents.COMPACT_SIZE.height();
                case "reduced_jar" -> FormEvents.REDUCED_SIZE.height();
                default -> FormEvents.JAR_SIZE.height();
            };
            case "@player" -> EntityType.ARMOR_STAND.getHeight();
            case "@body" -> ModRegistry.HEADLESS_BODY.get().getHeight();
            case "@mech" -> frame(item, icons, links).height;
            default -> type(actor, item).getHeight();
        };
    }

    private static EntityType<?> type(String actor, String item) {
        return switch (actor) {
            case "@shell" -> switch (item) {
                case "rover_chassis" -> ModRegistry.ROVER.get();
                case "spider_walker_chassis" -> ModRegistry.SPIDER_WALKER.get();
                default -> ModRegistry.LUNK.get();
            };
            case "@worker" -> EntityType.PIG;
            case "@host" -> EntityType.COW;
            default -> BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.withDefaultNamespace(actor.substring(1)))
                    .orElseThrow(() -> new IllegalArgumentException("Unknown Ponder actor " + actor));
        };
    }

    static MechaModule module(String id) {
        for (var mod : MechaModule.values()) if (mod.id().equals(id)) return mod;
        return null;
    }

    static MechaFrame frame(String item, List<String> icons, List<String> links) {
        // Fusion Bottle, Cargo Hold and legs put a Hopper over its load limit.
        if (item.equals("plasma_pellet")) return MechaFrame.BULWARK;
        var part = module(item);
        // An accessory in a single Legs slot only leaves a working vehicle if the frame moves on its own.
        boolean needsWings = part != null && part.slot == MechaModule.Slot.LEGS && !MechaLogic.WALKING_LEGS.contains(part);
        for (var id : Stream.concat(Stream.of(item), Stream.concat(icons.stream(), links.stream())).toList()) {
            for (var frame : MechaFrame.values()) {
                if (!id.equals(frame.id() + "_frame")) continue;
                if (part != null && frame.slots(part.slot) == 0) continue;
                if (!needsWings || frame.locomotion == MechaFrame.Locomotion.WINGS) return frame;
            }
        }
        return needsWings ? MechaFrame.KITE : MechaFrame.HOPPER;
    }

    static void move(Entity e) {
        if (e instanceof MechMotion mech) mech.start();
    }
}
