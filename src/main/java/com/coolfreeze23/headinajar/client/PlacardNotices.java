package com.coolfreeze23.headinajar.client;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Stitches the Safety Placard's localized 48 x 48 notices into the block atlas on resource reload.
 */
public final class PlacardNotices implements SpriteSource {
    public static final MapCodec<PlacardNotices> CODEC = MapCodec.unit(PlacardNotices::new);
    public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);
    /** Includes both the placard and addendum ranges. Missing textures leave gaps. */
    public static final int NOTICES = com.coolfreeze23.headinajar.block.SafetyPlacardAddendumBlock.LAST + 1;

    @Override
    public void run(ResourceManager resources, Output output) {
        addLocalized(resources, output, "placard", "notice_", NOTICES);
    }

    /** Picket signs and notices use a language subfolder and fall back to English per image. */
    static void addLocalized(ResourceManager resources, Output output, String folder, String prefix, int count) {
        var mc = Minecraft.getInstance();
        String language = mc == null || mc.getLanguageManager() == null ? "en_us" : mc.getLanguageManager().getSelected();
        String textures = "textures/" + folder + "/";
        for (int n = 0; n < count; n++) {
            String name = prefix + n;
            ResourceLocation id = HeadInAJar.id("block/" + folder + "/" + name);
            String file = "/" + name + ".png";
            var own = resources.getResource(HeadInAJar.id(textures + language + file));
            var resource = own.isPresent() ? own : resources.getResource(HeadInAJar.id(textures + "en_us" + file));
            resource.ifPresent(r -> output.add(id, r));
        }
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }
}
