package com.coolfreeze23.headinajar.client.copper;

import com.coolfreeze23.headinajar.copper.Copper;
import com.coolfreeze23.headinajar.copper.LookFrames;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

/**
 * The copper golem's texture at each stage, found by path, never by a file name of ours: the golem's own renderer
 * names the unaffected sheet (a stand-in golem's {@code getTextureLocation}), and each later stage is whichever of
 * the two namings sits beside it in the loaded resources (26.2's {@code copper_golem_exposed.png}, the supplier's
 * {@code exposed_copper_golem.png}, {@link LookFrames#stageTextures}). The statue is drawn with the same four sheets,
 * so its closed eyes and a Records Clerk's head take the stage's own copper under any resource pack. Found once a
 * resource load.
 */
public final class CopperTextures {
    private static final Map<ResourceLocation, ResourceLocation[]> STAGES = new HashMap<>();
    @Nullable
    private static ResourceLocation golem;
    private static boolean looked;

    private CopperTextures() {
    }

    /** Forgets what was found (a resource load, or leaving a world: the stand-in belongs to a level). */
    static void forget() {
        STAGES.clear();
        golem = null;
        looked = false;
    }

    /**
     * The texture of {@code unaffected}'s stage {@code stage} (1-3), or {@code unaffected} itself when the stage is 0 or
     * no sheet of either naming sits beside it.
     */
    public static ResourceLocation stage(ResourceLocation unaffected, int stage) {
        if (unaffected == null || stage <= 0 || stage > 3) return unaffected;
        ResourceLocation[] found = STAGES.computeIfAbsent(unaffected, CopperTextures::find);
        return found[stage] == null ? unaffected : found[stage];
    }

    private static ResourceLocation[] find(ResourceLocation unaffected) {
        ResourceLocation[] out = new ResourceLocation[4];
        out[0] = unaffected;
        var resources = Minecraft.getInstance().getResourceManager();
        for (int s = 1; s <= 3; s++) {
            for (ResourceLocation candidate : LookFrames.stageTextures(unaffected, s)) {
                if (resources.getResource(candidate).isPresent()) {
                    out[s] = candidate;
                    break;
                }
            }
        }
        return out;
    }

    /**
     * The golem's own unaffected sheet, as its renderer names it (null without the supplier, or before a level): read
     * from a stand-in golem once.
     */
    @Nullable
    public static ResourceLocation golem() {
        if (looked) return golem;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        looked = true;
        Entity standIn = Copper.golemType().map(t -> t.create(mc.level)).orElse(null);
        if (standIn instanceof LivingEntity living) {
            EntityRenderer<? super Entity> r = mc.getEntityRenderDispatcher().getRenderer(standIn);
            if (r instanceof LivingEntityRenderer<?, ?> lr) golem = texture(lr, living);
        }
        return golem;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ResourceLocation texture(LivingEntityRenderer renderer, LivingEntity entity) {
        return renderer.getTextureLocation(entity);
    }

    /** A statue's sheet for its copper stage (0-3), or null without the supplier's golem. */
    @Nullable
    public static ResourceLocation statue(int stage) {
        ResourceLocation base = golem();
        return base == null ? null : stage(base, stage);
    }
}
