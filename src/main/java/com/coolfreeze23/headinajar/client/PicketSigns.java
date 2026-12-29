package com.coolfreeze23.headinajar.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Stitches each localized 48 x 32 picket slogan into the block atlas when resources reload.
 */
public final class PicketSigns implements SpriteSource {
    public static final MapCodec<PicketSigns> CODEC = MapCodec.unit(PicketSigns::new);
    public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);

    @Override
    public void run(ResourceManager resources, Output output) {
        PlacardNotices.addLocalized(resources, output, "picket", "sign_", StrikeClient.SLOGANS);
    }

    @Override
    public SpriteSourceType type() {
        return TYPE;
    }
}
