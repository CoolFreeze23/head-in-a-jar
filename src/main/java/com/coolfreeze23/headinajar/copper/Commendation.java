package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.HardHatItem;
import com.coolfreeze23.headinajar.staff.StaffBlocks;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffShake;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Equipment;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 0.8.4, the Poppy Commendation (4.18). Vanilla's iron golem offers a villager a poppy ({@code OfferFlowerGoal}); a
 * staff iron golem's own goals are off, so the worker brain does it ({@code Quirks.poppy}), and now and then it offers
 * one to a staff copper golem within {@link #REACH} whose antenna is bare instead. Held out for {@link #HOLD_TICKS} with
 * the copper golem still in reach, the poppy goes on its antenna (the slot the supplier keeps it in: the head), with a
 * guaranteed drop. A commended golem is +{@link #MORALE} each dawn while it wears it (found by scanning,
 * {@code Equipment.poppy}); shears take it off as they take any antenna item ("Commendation withdrawn."). The antenna
 * holds one thing: a commended golem refuses a Hard Hat, and a golem in a Hard Hat is not commended. A poppy by hand is
 * refused: commendations come from Security. Without the supplier there is no copper golem, and iron golems give
 * villagers poppies as ever.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Commendation {
    public static final int MORALE = 5;
    /** How near a copper golem must be to be offered the poppy. */
    public static final int REACH = 6;
    /** How long the poppy is held out before it is taken. */
    public static final int HOLD_TICKS = 60;
    /** Gifts, and what was said (tests). */
    public static final List<String> EVENTS = new ArrayList<>();

    /** A poppy held out: to whom, and when it is taken. */
    private record Gift(UUID to, long at) {
    }

    private static final Map<IronGolem, Gift> HELD = new WeakHashMap<>();

    private Commendation() {
    }

    /** Whether a copper golem's antenna is bare (no poppy, nothing on its head). */
    static boolean bare(Mob golem) {
        return Equipment.poppy(golem).isEmpty() && golem.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
    }

    /**
     * A staff iron golem's turn to offer a poppy ({@code Quirks.poppy}): to a staff copper golem within reach with a bare
     * antenna, if there is one. Returns whether it offered one (the villagers wait their turn).
     */
    public static boolean offer(IronGolem iron, ServerLevel level) {
        if (!Copper.present() || HELD.containsKey(iron)) return false;
        Mob best = null;
        double near = Double.MAX_VALUE;
        for (Mob m : level.getEntitiesOfClass(Mob.class, iron.getBoundingBox().inflate(REACH),
                m -> Copper.isGolem(m) && m.isAlive() && Workforce.isWorker(m) && bare(m))) {
            double d = m.distanceToSqr(iron);
            if (d <= REACH * REACH && d < near) {
                near = d;
                best = m;
            }
        }
        if (best == null) return false;
        iron.getLookControl().setLookAt(best, 30, 30);
        iron.offerFlower(true);
        Workforce.say(iron, "poppy_offer");
        HELD.put(iron, new Gift(best.getUUID(), level.getGameTime() + HOLD_TICKS));
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("offered " + best.getUUID());
        return true;
    }

    /** Poppies held out long enough: taken, if the golem is still there with a bare antenna; else put away. */
    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (HELD.isEmpty()) return;
        for (Iterator<Map.Entry<IronGolem, Gift>> it = HELD.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<IronGolem, Gift> e = it.next();
            IronGolem iron = e.getKey();
            if (!(iron.level() instanceof ServerLevel level) || !iron.isAlive()) {
                it.remove();
                continue;
            }
            if (level.getGameTime() < e.getValue().at()) continue;
            it.remove();
            iron.offerFlower(false);
            if (level.getEntity(e.getValue().to()) instanceof Mob golem && golem.isAlive() && Workforce.isWorker(golem) && bare(golem)
                    && golem.distanceToSqr(iron) <= (REACH + 1) * (REACH + 1)) {
                commend(level, iron, golem);
            }
        }
    }

    /** The poppy goes on the antenna; the employer is told. */
    static void commend(ServerLevel level, IronGolem iron, Mob golem) {
        golem.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.POPPY));
        golem.setGuaranteedDrop(EquipmentSlot.HEAD);
        golem.getLookControl().setLookAt(iron, 30, 30);
        level.playSound(null, golem.getX(), golem.getY(), golem.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1, 1.2f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, golem.getX(), golem.getY() + golem.getBbHeight() + 0.3, golem.getZ(), 6, 0.2, 0.2, 0.2, 0);
        UUID employer = Workforce.employer(golem);
        ServerPlayer boss = employer == null ? null : level.getServer().getPlayerList().getPlayer(employer);
        if (boss != null) boss.sendSystemMessage(Component.translatable("chat.headinajar.copper.commended", Workforce.name(golem)));
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("commended " + golem.getUUID());
    }

    /** A staff copper golem's dawn: +{@link #MORALE} while it wears its commendation. */
    public static void dawn(Mob mob, StaffFile f) {
        if (Copper.isGolem(mob) && !Equipment.poppy(mob).isEmpty()) StaffBlocks.adjust(f, MORALE);
    }

    /** Shears (or anything) take the poppy off a staff golem: withdrawn. */
    @SubscribeEvent
    public static void changed(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Mob golem) || golem.level().isClientSide || !Copper.isGolem(golem) || !Workforce.isWorker(golem)) return;
        if (!event.getFrom().is(Items.POPPY) || event.getTo().is(Items.POPPY)) return;
        Workforce.sayNow(golem, Component.translatable("staff.headinajar.say.copper.withdrawn"));
        if (com.coolfreeze23.headinajar.HeadInAJar.TRACE) EVENTS.add("withdrawn " + golem.getUUID());
    }

    /**
     * A poppy by hand on a staff copper golem: commendations come from Security. Before the Team Lead's buttonhole, which
     * still takes any other flower.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void byHand(PlayerInteractEvent.EntityInteract event) {
        if (!event.getItemStack().is(Items.POPPY) || !(event.getTarget() instanceof Mob golem) || !Copper.isGolem(golem)) return;
        if (!Workforce.isWorkerOn(event.getLevel(), golem)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)) return;
        Refusals.deny(player, StaffShake.at(golem), "copper.poppy_garden");
    }

    /**
     * A Hard Hat on a copper golem ({@code HardHatItem.use}): refused while a commendation is on its antenna; else issued,
     * with Facilities' hole. Returns whether it was a copper golem (answered here).
     */
    public static boolean hat(ServerPlayer player, Mob mob, ItemStack stack) {
        if (!Copper.isGolem(mob)) return false;
        if (!Equipment.poppy(mob).isEmpty()) {
            Refusals.deny(player, StaffShake.at(mob), "copper.antenna_taken");
            return true;
        }
        if (HardHatItem.issue(player, mob, stack)) player.displayClientMessage(Component.translatable("message.headinajar.copper.drilled"), true);
        return true;
    }
}
