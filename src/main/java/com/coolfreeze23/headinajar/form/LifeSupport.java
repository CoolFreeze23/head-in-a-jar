package com.coolfreeze23.headinajar.form;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Keeping a head alive: Cranial Saline drains slowly while the head is out in the world (never while docked or
 * carried), a dry jar loses Jar Integrity, and integrity soaks up damage before the player's health.
 */
public final class LifeSupport {
    private LifeSupport() {
    }

    /** External power actually entering a jar. Initial charge and refunded fees are not transfers. */
    public static void recharge(Player owner, JarState state, int amount) {
        int moved = Math.min(amount, state.chargeCapacity() - state.charge());
        if (moved <= 0) return;
        state.setCharge(state.charge() + moved);
        if (state.form().isDecapitated()) Advance.grant(owner, "charged");
    }

    public static int drainTicks(JarState state) {
        int seconds = Config.SPEC.isLoaded() ? Config.SALINE_DRAIN_SECONDS.get() : 12;
        // the recycler is in the jar, so it works wherever the head is (worn or set down), on any charge left
        boolean recycling = state.form().isDecapitated() && state.fitted(ModuleType.SALINE_RECYCLER) && state.charge() > 0;
        return seconds * 20 * (recycling ? 2 : 1);
    }

    /** Whether the head is drying out: it's the player, or a Head Jar standing in the world. */
    public static boolean exposed(ServerPlayer player, JarState state) {
        if (state.form().isJarred()) return true;
        if (state.form() != Form.LINKED || state.carryingHead()) return false;
        HeadRegistry.Head head = HeadRegistry.get(player).head(player.getUUID());
        return head != null && head.where() == HeadRegistry.Where.ENTITY;
    }

    public static void tick(ServerPlayer player, JarState state) {
        if (exposed(player, state)) {
            if (player.tickCount % drainTicks(state) == 0) state.setSaline(state.saline() - 1);
            if (state.saline() <= 0 && player.tickCount % 600 == 0) dehydrate(player, state);
        }
        // Life Sign Monitor: the idle body's health on the jar's HUD
        if (state.form() == Form.JAR && player.tickCount % 20 == 0 && state.body() != null) {
            if (player.serverLevel().getEntity(state.body()) instanceof HeadlessBody body) {
                state.setBodyHealth(body.isCorpse() ? 0 : body.getHealth(), body.getMaxHealth());
            }
        }
    }

    private static void dehydrate(ServerPlayer player, JarState state) {
        player.displayClientMessage(Component.translatable("message.headinajar.dehydrating"), true);
        if (state.integrity() > 0) {
            state.setIntegrity(state.integrity() - 1);
            if (state.integrity() > 0 || state.form().isJarred()) return;
        }
        if (state.form() == Form.LINKED) {
            // the placed head dried out completely
            FormActions.REAL_DEATH.add(player.getUUID());
            player.hurt(player.damageSources().dryOut(), Float.MAX_VALUE);
            // a totem or creative mode kept them alive: the next death of their body is an ordinary one again
            FormActions.REAL_DEATH.remove(player.getUUID());
        } else {
            player.hurt(player.damageSources().dryOut(), 1);
        }
    }

    /** Integrity soaks up damage to a jar first. */
    public static void absorb(Player player, JarState state, LivingIncomingDamageEvent event) {
        if (event.getAmount() <= 0) return;
        // the Shock Lid zaps whoever hit the jar in melee, glass or no glass
        if (state.has(ModuleType.SHOCK_LID) && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && event.getSource().getDirectEntity() == event.getSource().getEntity() && state.spend(500)) {
            attacker.hurt(player.damageSources().lightningBolt(), 3);
            attacker.knockback(0.6, player.getX() - attacker.getX(), player.getZ() - attacker.getZ());
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.SHOCK_LID.get(), SoundSource.PLAYERS, 1, 0.94f + player.getRandom().nextFloat() * 0.12f);
        }
        if (state.integrity() <= 0) return;
        float absorbed = Math.min(state.integrity(), event.getAmount());
        if (!player.level().isClientSide) {
            state.setIntegrity(state.integrity() - (int) Math.ceil(absorbed));
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_KNOCK.get(), SoundSource.PLAYERS, 1, 1.1f);
        }
        event.setAmount(event.getAmount() - absorbed);
    }

    /** Uses one refill item on this player's jar: a saline bottle (+250 mB) or a glass patch (+5 integrity). */
    public static boolean refill(ServerPlayer player, JarState state, Item item) {
        if (!state.form().isDecapitated()) return false;
        if (item == ModRegistry.SALINE_BOTTLE.get() && state.saline() < state.maxSaline()) {
            state.setSaline(state.saline() + 250);
            FormActions.give(player, new ItemStack(Items.GLASS_BOTTLE));
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1, 1);
            return true;
        }
        if (item == ModRegistry.GLASS_PATCH.get() && state.integrity() < state.maxIntegrity()) {
            state.setIntegrity(state.integrity() + 5);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), com.coolfreeze23.headinajar.fx.HouseSounds.JAR_PATCH.get(), SoundSource.PLAYERS, 1, 1.4f);
            return true;
        }
        return false;
    }
}
