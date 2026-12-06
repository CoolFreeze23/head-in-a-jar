package com.coolfreeze23.headinajar.genetics;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.fx.GeneSounds;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.network.Network;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.4, the copper golem's genes (4.9), read from an Oil Tap sample of the golem.
 * <p>
 * <b>Filing Instinct</b> (metabolism, load 1; a body, or a host whose rider picks things up with a Manipulator Arm or a
 * Magnet; a mecha picks nothing up, so in a Gene Port it does nothing): a pickup tops up a stack already carried (vanilla's
 * own order: the selected slot, the off hand, then the inventory in order), and a new kind is filed into the first empty
 * pocket (slots 9-35) instead of an empty hotbar slot, while a pocket is free ("Filed."), so the hotbar stays for tools.
 * The cost: every pickup tinks ({@code gene.quirk.tink}, a small vanilla bell, quiet, the pitch a little varied).
 * <p>
 * <b>Patina</b> (defence, load 2; a body, a host or a mecha): a level for every {@value #DAY} ticks the carrier goes
 * unhurt while its genes work, up to {@value #MAX_LEVEL}; each level is 1 armour at the genes' usual strength (70% in a
 * body or host, whole in a mecha). Any damage that lands sets it back to none. A lightning bolt's strike on a carrier is
 * cancelled (no damage, and none of the fire the bolt sets on what it strikes) and heals it {@value #LIGHTNING_HEAL},
 * once per bolt. The cost: the carrier turns green, a shade a level (drawn on the client from the synced level).
 * <p>
 * <b>Heritage Metal</b> (Patina with Golem Frame, a synergy: +10 stability, as every pair): and 1 more armour, at the same
 * strength, while both work.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class CopperGenes {
    /** Patina: ticks unhurt for each level (an in-game day), and the most levels. */
    public static final int DAY = 24_000, MAX_LEVEL = 4;
    /** Patina: what a lightning bolt heals instead of hurting. */
    public static final float LIGHTNING_HEAL = 4;
    /** Heritage Metal: armour on top of the pair's two genes (before the genes' 70% in a body or host). */
    public static final double HERITAGE_ARMOUR = 1;
    /** Filing Instinct: "Filed." is said at most this often (ticks), however much is picked up. */
    static final int FILED_EVERY = 100;
    /** Filing Instinct's tink: how loud, and its pitch (with up to {@link #TINK_SPREAD} more, at random). */
    static final float TINK_VOLUME = 0.3f, TINK_PITCH = 1.6f, TINK_SPREAD = 0.3f;

    /** Tests: every tink (the filer's entity id), newest last (at most 64). */
    public static final List<Integer> TINKS = new CopyOnWriteArrayList<>();

    /** Filing Instinct: the hotbar slots that were empty as a pickup began (a bit each), per player, until it ends. */
    private static final Map<Player, Integer> EMPTY_HOTBAR = new WeakHashMap<>();
    /** When each player was last told "Filed." (game time), and last tinked. */
    private static final Map<Player, Long> TOLD = new WeakHashMap<>(), TINKED = new WeakHashMap<>();

    private CopperGenes() {
    }

    private static boolean carries(LivingEntity e) {
        return e.hasData(ModRegistry.GENES) && !e.getData(ModRegistry.GENES).isEmpty();
    }

    // --- Patina ------------------------------------------------------------------------------------------------------

    /** The Patina level a gene set's unhurt time is worth (0-4), whether or not the gene is carried. Either side. */
    public static int level(GeneSet genes) {
        return Math.min(MAX_LEVEL, Math.max(0, genes.patina) / DAY);
    }

    /** The Patina level a body shows now: 0 unless the gene works in it. Either side (the client's copy is synced). */
    public static int level(LivingEntity e) {
        return carries(e) && GeneEffects.has(e, Gene.PATINA) ? level(Genetics.genes(e)) : 0;
    }

    /** Every tick of a gene carrier, both sides (from {@code GeneEffects.tick}); {@code on} false switches it all off. */
    static void tick(LivingEntity e, boolean on, float k) {
        GeneSet genes = Genetics.genes(e);
        boolean patina = on && GeneEffects.has(e, Gene.PATINA);
        GeneEffects.set(e, Attributes.ARMOR, "patina", patina ? level(genes) * GeneEffects.s(e, Gene.PATINA) * k : 0, AttributeModifier.Operation.ADD_VALUE);
        boolean heritage = patina && GeneEffects.has(e, Gene.GOLEM_FRAME);
        GeneEffects.set(e, Attributes.ARMOR, "heritage_metal", heritage ? HERITAGE_ARMOUR * k : 0, AttributeModifier.Operation.ADD_VALUE);
        // the server counts; the client hears of each new level (a key an older client ignores)
        if (!patina || e.level().isClientSide || !e.isAlive() || genes.patina >= MAX_LEVEL * DAY) return;
        int before = level(genes);
        genes.patina++;
        int now = level(genes);
        if (now != before) {
            Network.syncGenes(e);
            tell(e, Component.translatable("message.headinajar.patina.greener", now));
        }
    }

    /** Any damage that lands on a Patina carrier sets its unhurt time back to none (whatever its armour took). */
    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide || event.getOriginalDamage() <= 0 || !carries(e)) return;
        GeneSet genes = Genetics.genes(e);
        if (genes.patina == 0) return;
        int was = level(genes);
        genes.patina = 0;
        if (was > 0) {
            Network.syncGenes(e);
            tell(e, Component.translatable("message.headinajar.patina.lost"));
        }
    }

    /** A bolt that strikes a Patina carrier heals it, once per bolt, and neither burns nor hurts it. */
    @SubscribeEvent
    public static void struck(EntityStruckByLightningEvent event) {
        if (!(event.getEntity() instanceof LivingEntity e) || !(e.level() instanceof ServerLevel level) || !carries(e) || !GeneEffects.has(e, Gene.PATINA)) return;
        event.setCanceled(true);
        LightningBolt bolt = event.getLightning();
        // a bolt strikes what is near it on each of its ticks; the ones it already struck are in its list
        if (bolt.getHitEntities().anyMatch(hit -> hit == e) || !e.isAlive()) return;
        e.heal(LIGHTNING_HEAL);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 24,
                e.getBbWidth() * 0.4, e.getBbHeight() * 0.4, e.getBbWidth() * 0.4, 0.4);
        level.playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.BEACON_POWER_SELECT, e.getSoundSource(), 0.7f, 1.6f);
        tell(e, Component.translatable("message.headinajar.patina.struck"));
    }

    /** Lightning's damage from anything else (no bolt event) is not taken by a Patina carrier either. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void lightning(LivingIncomingDamageEvent event) {
        LivingEntity e = event.getEntity();
        if (event.getSource().is(DamageTypes.LIGHTNING_BOLT) && carries(e) && GeneEffects.has(e, Gene.PATINA)) event.setCanceled(true);
    }

    /** A line for whoever is the carrier: the player in a body, or whoever rides the host or pilots the mecha. */
    private static void tell(LivingEntity e, Component line) {
        if (e instanceof ServerPlayer p) {
            p.displayClientMessage(line, true);
            return;
        }
        for (Entity rider : e.getPassengers()) if (rider instanceof ServerPlayer p) p.displayClientMessage(line, true);
    }

    // --- Filing Instinct ---------------------------------------------------------------------------------------------

    /** Who files this player's pickups: the player in a body with the gene, or the host it rides with the gene; else null. */
    public static LivingEntity filer(Player p) {
        if (carries(p) && GeneEffects.has(p, Gene.FILING_INSTINCT)) return p;
        if (p.getData(ModRegistry.JAR_STATE).form() == Form.HOSTED && p.getVehicle() instanceof LivingEntity host && Hosts.isHost(host)
                && carries(host) && GeneEffects.has(host, Gene.FILING_INSTINCT)) return host;
        return null;
    }

    /** As a pickup begins (after every other say on it): which hotbar slots are empty now. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforePickup(ItemEntityPickupEvent.Pre event) {
        Player p = event.getPlayer();
        if (p.level().isClientSide || event.canPickup().isFalse() || filer(p) == null) {
            EMPTY_HOTBAR.remove(p);
            return;
        }
        int empty = 0;
        for (int i = 0; i < Inventory.getSelectionSize(); i++) if (p.getInventory().items.get(i).isEmpty()) empty |= 1 << i;
        EMPTY_HOTBAR.put(p, empty);
    }

    /** Something was picked up: a new stack in a hotbar slot that was empty goes to a pocket, and the filer tinks. */
    @SubscribeEvent
    public static void picked(ItemEntityPickupEvent.Post event) {
        Player p = event.getPlayer();
        Integer empty = EMPTY_HOTBAR.remove(p);
        LivingEntity filer = empty == null ? null : filer(p);
        if (filer == null || !(p.level() instanceof ServerLevel level)) return;
        if (file(p.getInventory(), empty, event.getOriginalStack()) && p instanceof ServerPlayer server) {
            Long told = TOLD.get(p);
            if (told == null || level.getGameTime() - told >= FILED_EVERY) {
                TOLD.put(p, level.getGameTime());
                server.displayClientMessage(Component.translatable("message.headinajar.filing_instinct.filed"), true);
            }
        }
        // the cost: a tink a pickup (one a tick, however many items rolled in at once)
        Long tinked = TINKED.put(p, level.getGameTime());
        if (tinked != null && tinked == level.getGameTime()) return;
        float pitch = TINK_PITCH + level.random.nextFloat() * TINK_SPREAD;
        level.playSound(null, filer.getX(), filer.getY() + filer.getBbHeight() * 0.6, filer.getZ(), GeneSounds.TINK.get(), filer.getSoundSource(), TINK_VOLUME, pitch);
        TINKS.add(filer.getId());
        while (TINKS.size() > 64) TINKS.remove(0);
    }

    /**
     * Files a pickup: each hotbar slot in {@code wasEmpty} that now holds the picked item (vanilla put a new stack there)
     * is moved to the first empty pocket (slots 9-35), while there is one. Stacks topped up where they were are left
     * alone. Returns whether anything moved.
     */
    public static boolean file(Inventory inv, int wasEmpty, ItemStack picked) {
        boolean moved = false;
        for (int i = 0; i < Inventory.getSelectionSize(); i++) {
            if ((wasEmpty & 1 << i) == 0) continue;
            ItemStack now = inv.items.get(i);
            if (now.isEmpty() || !ItemStack.isSameItemSameComponents(now, picked)) continue;
            int pocket = pocket(inv);
            if (pocket < 0) break;
            inv.items.set(pocket, now);
            inv.items.set(i, ItemStack.EMPTY);
            moved = true;
        }
        if (moved) inv.setChanged();
        return moved;
    }

    /** The first empty pocket slot (9-35), or -1. */
    static int pocket(Inventory inv) {
        for (int i = Inventory.getSelectionSize(); i < inv.items.size(); i++) if (inv.items.get(i).isEmpty()) return i;
        return -1;
    }

    /** A serum went in: Filing Instinct's arrival line (in a mecha, the note that it will do nothing there). */
    public static void injected(ServerPlayer player, java.util.Set<Gene> genes, LivingEntity target) {
        if (!genes.contains(Gene.FILING_INSTINCT)) return;
        player.sendSystemMessage(Component.translatable(target instanceof MechaEntity ? "message.headinajar.filing_instinct.mecha" : "dolores.headinajar.filing_instinct"));
    }
}
