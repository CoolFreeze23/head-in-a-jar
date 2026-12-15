package com.coolfreeze23.headinajar.compat.ponder;

import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** The usual placed head, owned and ticked entirely by the scene. The anchor is the underside of the jar. */
final class JarDemo {
    private JarDemo() {
    }

    static double ease(double t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** Use the same packed fluid, charge and intact glass as a player's placed jar. */
    static void vitals(SceneBuilder scene, ElementLink<EntityElement> head, int saline, int charge, boolean filling) {
        int packed = saline | charge << 7 | 100 << 14 | (filling ? 1 << 21 : 0);
        scene.world().modifyEntity(head, e -> ((HeadJarEntity) e).showVitalsForFilm(packed));
    }

    static ElementLink<EntityElement> spawn(SceneBuilder scene, Vec3 base) {
        return scene.world().createEntity(level -> {
            var jar = new HeadJarEntity(ModRegistry.HEAD_JAR.get(), level);
            var player = Minecraft.getInstance().player;
            // HeadJarRenderer uses the default player skin if there is no owner.
            if (player != null) jar.setOwner(player.getUUID(), player.getGameProfile().getName());
            jar.setGoggles(new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
            jar.moveTo(base.x, base.y, base.z, 145, 0);
            jar.setSilent(true);
            jar.setNoGravity(true);
            jar.setDeltaMovement(Vec3.ZERO);
            return jar;
        });
    }
}
