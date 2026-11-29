package com.coolfreeze23.headinajar.genetics;

import com.coolfreeze23.headinajar.entity.MirrorImage;
import com.coolfreeze23.headinajar.registry.ArchiveRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Mirror Image (0.8.2, the illusioner's active gene, load 4: hosts and mecha): two decoys of you stand either side of you
 * for five seconds, and every hostile within reach that had you in mind turns on them instead, as does any that sets its
 * mind on you while they stand. A decoy that is touched is gone. Numbers in {@link GeneNumbers}.
 */
public final class MirrorImages {
    /** The decoys standing for each body (server side). */
    private static final Map<Entity, List<MirrorImage>> STANDING = new WeakHashMap<>();

    private MirrorImages() {
    }

    /** Puts the target hook on the game's bus (called once, with the other genes' events). */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(MirrorImages::target);
    }

    /** Casts the images for {@code body}, aimed by {@code aim} (they stand to its left and right). Null: cast. */
    static String cast(LivingEntity body, LivingEntity aim, ServerLevel level) {
        for (MirrorImage old : standing(body)) old.vanish(level);
        Vec3 look = Vec3.directionFromRotation(0, aim.getYRot());
        Vec3 right = new Vec3(-look.z, 0, look.x);
        double spacing = body.getBbWidth() + GeneNumbers.MIRROR_SPACING;
        List<MirrorImage> made = new ArrayList<>();
        for (int i = 0; i < GeneNumbers.MIRROR_COUNT; i++) {
            int side = i % 2 == 0 ? -1 : 1;
            Vec3 at = place(level, body, right.scale(side), spacing * (1 + i / 2));
            MirrorImage image = new MirrorImage(ArchiveRegistry.MIRROR_IMAGE.get(), level);
            image.moveTo(at.x, at.y, at.z, body.getYRot(), 0);
            image.setYBodyRot(body.getYRot());
            image.setYHeadRot(body.getYRot());
            image.setSource(body);
            level.addFreshEntity(image);
            made.add(image);
            level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + body.getBbHeight() / 2, at.z, 10, 0.3, body.getBbHeight() / 3, 0.3, 0.02);
        }
        STANDING.put(body, made);
        level.playSound(null, body.getX(), body.getY(), body.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1, 1);
        // every hostile near that had you in mind turns on an image
        int n = 0;
        for (Mob mob : level.getEntitiesOfClass(Mob.class, body.getBoundingBox().inflate(GeneNumbers.MIRROR_REACH),
                m -> m.isAlive() && GeneActives.you(body, m.getTarget()))) {
            aimAt(mob, made.get(n++ % made.size()));
        }
        return null;
    }

    /**
     * Where an image stands: {@code distance} along {@code dir} from the body, or as near as there is room for its size;
     * on top of the body when there is no room at all.
     */
    private static Vec3 place(ServerLevel level, LivingEntity body, Vec3 dir, double distance) {
        EntityDimensions size = body.getDimensions(body.getPose());
        for (double d = distance; d >= 0.5; d -= 0.5) {
            Vec3 at = body.position().add(dir.scale(d));
            if (level.noCollision(size.makeBoundingBox(at))) return at;
        }
        return body.position();
    }

    /** Turns a mob on an image, its brain's memory too for the creatures that think with one. */
    private static void aimAt(Mob mob, MirrorImage image) {
        mob.setTarget(image);
        if (mob.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED)) {
            mob.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, image);
        }
    }

    /** The images still standing for {@code body}. */
    public static List<MirrorImage> standing(Entity body) {
        List<MirrorImage> list = STANDING.get(body);
        if (list == null) return List.of();
        return list.stream().filter(m -> m.isAlive() && !m.isRemoved()).toList();
    }

    /** An image has gone (touched, timed out, or its body gone). */
    public static void gone(MirrorImage image) {
        Entity body = image.source();
        if (body == null) {
            STANDING.values().forEach(l -> l.remove(image));
            return;
        }
        List<MirrorImage> list = STANDING.get(body);
        if (list != null) {
            list.remove(image);
            if (list.isEmpty()) STANDING.remove(body);
        }
    }

    /** While images stand, a creature setting its mind on their body (or its rider) sets it on an image instead. */
    private static void target(LivingChangeTargetEvent event) {
        LivingEntity next = event.getNewAboutToBeSetTarget();
        if (next == null || next instanceof MirrorImage || event.getEntity().level().isClientSide || STANDING.isEmpty()) return;
        for (Map.Entry<Entity, List<MirrorImage>> e : STANDING.entrySet()) {
            if (!GeneActives.you(e.getKey(), next)) continue;
            List<MirrorImage> live = standing(e.getKey());
            if (!live.isEmpty()) event.setNewAboutToBeSetTarget(live.get(event.getEntity().getRandom().nextInt(live.size())));
            return;
        }
    }
}
