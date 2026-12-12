package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The career ladder's steps that are a change of state rather than an item or a placed block: the first module, the
 * arm, the head carried, the head back on, a shell, the cockpit. Checked once a second along with {@link Memos}.
 * Plugged In is awarded at the transfer itself, even when upkeep eats the entire charge between two checks.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Guideposts {
    /** What was seen last second, per player (not saved: a step is the advancement itself, which is). */
    private static final Map<ServerPlayer, Seen> SEEN = new WeakHashMap<>();
    private static final String NEXT_JOBS_DUE = "headinajar_next_jobs_due";

    record Seen(Form form, boolean assembled) {
    }

    private Guideposts() {
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        check(player);
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SEEN.remove(player);
    }

    /** Only a fresh first operation starts this invitation. Loading an existing career must stay quiet. */
    @SubscribeEvent
    public static void operated(AdvancementEvent.AdvancementEarnEvent event) {
        if (event.getAdvancement().id().equals(HeadInAJar.id("separated"))
                && event.getEntity() instanceof ServerPlayer player
                && player.getData(ModRegistry.JAR_STATE).form() == Form.LINKED
                && !Memos.sent(player, Memos.Memo.NEXT_JOBS)) {
            // Survives logging out before the patient is ready. A death cancels the invitation.
            player.getPersistentData().putBoolean(NEXT_JOBS_DUE, true);
        }
    }

    /** One look at a player's state: the steps it shows, then the memos it calls for. Public for tests. */
    public static void check(ServerPlayer player) {
        JarState state = player.getData(ModRegistry.JAR_STATE);
        Form form = state.form();
        var holder = player.server.getAdvancements().get(HeadInAJar.id("assembled"));
        boolean assembled = holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
        Seen last = SEEN.put(player, new Seen(form, assembled));
        if (form.isJarred() && state.modules().stream().anyMatch(s -> !s.isEmpty())) Advance.grant(player, "first_module");
        if (form.isJarred() && state.fitted(ModuleType.MANIPULATOR_ARM)) Advance.grant(player, "armed");
        if (state.carryingHead()) Advance.grant(player, "head_carried");
        if (form == Form.PILOT && player.getVehicle() instanceof MechaEntity) Advance.grant(player, "boarded");
        if (form == Form.HOSTED && player.getVehicle() != null && Hosts.isHost(player.getVehicle()) && Hosts.data(player.getVehicle()).shell) {
            Advance.grant(player, "shell");
        }
        if (last != null && form == Form.BODY && last.form().isDecapitated()) Advance.grant(player, "reattached");
        Memos.check(player, state, last != null && assembled && !last.assembled());
        // Safety memos always go first. Choose work when the pager is clear so a job completed in the meantime
        // never appears in an old suggestion, and so this optional memo never queues ahead of an urgent one.
        if (player.getPersistentData().getBoolean(NEXT_JOBS_DUE) && readyForWork(player, state) && Memos.canSendNow(player)) {
            player.getPersistentData().remove(NEXT_JOBS_DUE);
            Memos.offerJobs(player);
        }
    }

    private static boolean readyForWork(ServerPlayer player, JarState state) {
        if (!player.isAlive() || player.isSpectator() || state.rollTicks() > 0) return false;
        return switch (state.form()) {
            case LINKED -> state.carryingHead() || state.headAt() == JarState.HEAD_DOCKED && state.saline() * 2 >= state.maxSaline();
            case BODY -> true;
            case JAR -> state.has(ModuleType.MANIPULATOR_ARM) && state.charge() * 2 >= state.chargeCapacity()
                    && state.saline() * 2 >= state.maxSaline();
            default -> false;
        };
    }

    /** Forget what was seen (a test that changes a player's form by hand starts again from here). */
    public static void forget(ServerPlayer player) {
        SEEN.remove(player);
    }
}
