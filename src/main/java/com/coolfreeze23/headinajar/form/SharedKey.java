package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.genetics.GeneEffects;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.module.ModuleType;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

/**
 * When sprint and an ability share a binding, tell the player once after the first successful activation.
 * Leave both bindings unchanged.
 */
public final class SharedKey {
    /** Remembered in the part of a player's data that survives death. */
    public static final String TOLD = "headinajar_shared_key_told";

    private SharedKey() {
    }

    /** Whether the ability key does something in this player's form right now (sprint aside). */
    public static boolean abilityAnswers(ServerPlayer player) {
        JarState state = FormActions.state(player);
        return switch (state.form()) {
            case JAR -> state.heldEntity() >= 0 || state.fitted(ModuleType.TELEKINESIS);
            case BODY, LINKED -> !GeneEffects.actives(player).isEmpty();
            case PILOT -> player.getVehicle() instanceof com.coolfreeze23.headinajar.entity.MechaEntity mecha
                    && (!com.coolfreeze23.headinajar.mecha.MechaSystems.utilities(mecha).isEmpty()
                    || !GeneEffects.actives(mecha).isEmpty());
            case HOSTED -> {
                if (!(player.getVehicle() instanceof Mob host)) yield false;
                var definition = Hosts.definition(host);
                yield definition != null && definition.primary().isPresent() || !GeneEffects.actives(host).isEmpty();
            }
            default -> false;
        };
    }

    /** A press of the shared key: the one-time notice, if the ability answers it. Returns whether the notice was sent. */
    public static boolean pressed(ServerPlayer player) {
        CompoundTag kept = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (kept.getBoolean(TOLD) || !abilityAnswers(player)) return false;
        kept.putBoolean(TOLD, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        player.sendSystemMessage(Component.translatable("message.headinajar.shared_key", Component.keybind("key.headinajar.ability"),
                Component.translatable("key.sprint"), Component.translatable("controls.title")).withStyle(ChatFormatting.GRAY));
        return true;
    }
}
