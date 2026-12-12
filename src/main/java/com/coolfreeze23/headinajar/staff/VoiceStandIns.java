package com.coolfreeze23.headinajar.staff;

import com.coolfreeze23.headinajar.HeadInAJar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/** A stand-in is never spawned, but holds a strong reference to the level that created it. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class VoiceStandIns {
    private static final Map<ServerLevel, Map<EntityType<?>, Mob>> SPEAKERS = new IdentityHashMap<>();

    private VoiceStandIns() {}

    public static Mob get(ServerLevel level, EntityType<?> type) {
        return SPEAKERS.computeIfAbsent(level, l -> new HashMap<>())
                .computeIfAbsent(type, t -> t.create(level) instanceof Mob m ? m : null);
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) SPEAKERS.remove(level);
    }
}
