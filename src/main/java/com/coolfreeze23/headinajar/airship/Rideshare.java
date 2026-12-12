package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.staff.StaffShake;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 3.1, the Rideshare: a plain jar Uses a harnessed adult happy ghast and is lifted into its front seat. Nothing of the
 * mod steers it: a jar is a player, and the ghast's own riding code makes its first player passenger the driver (while
 * it wears a harness and is not holding still for someone standing on it). No saw, no sync, no host file. Sneak gets
 * off on top, as the game puts riders. What may be boarded is the entity tag {@code headinajar:jar_boardable} (the happy
 * ghast, optional, so the tag loads without the supplier); boats and minecarts keep their own old rule.
 * <p>
 * Refused, each with its line and the ghast shaking no: no harness; a ghastling; a ghast on the payroll; the front seat
 * taken (by someone who has not trusted the jar: "giving someone else a lift"; by anyone else: "the front seat").
 */
public final class Rideshare {
    public static final TagKey<EntityType<?>> JAR_BOARDABLE = TagKey.create(Registries.ENTITY_TYPE, HeadInAJar.id("jar_boardable"));

    private Rideshare() {
    }

    public static boolean boardable(Entity target) {
        return target instanceof LivingEntity && target.getType().is(JAR_BOARDABLE);
    }

    /** Whether a plain jar's Use on this entity is the Rideshare's to answer (both sides). A sawn ghast is a host. */
    public static boolean answers(Player player, Entity target) {
        return boardable(target) && FormActions.state(player).form() == Form.JAR && !Hosts.isHost(target);
    }

    /**
     * Why this jar can't take the front seat, or null when it can. The same on both sides, except that only the server
     * knows who trusts whom (the client says "the front seat is taken" for any rider).
     */
    public static String refusal(Player jar, LivingEntity ride) {
        if (Airship.isHappyGhast(ride)) {
            if (Airship.isGhastling(ride)) return "rideshare.ghastling";
            if (ride instanceof Mob mob && com.coolfreeze23.headinajar.staff.work.Workforce.isWorker(mob)) return "rideshare.on_shift";
            if (!Airship.isHarnessed(ride)) return "rideshare.no_harness";
        }
        Entity front = ride.getFirstPassenger();
        if (front == null || front == jar) return null;
        if (front instanceof Player other && !jar.level().isClientSide && !com.coolfreeze23.headinajar.mecha.Hopper.trusts(other, jar)) {
            return "rideshare.someone_else";
        }
        return "rideshare.front_taken";
    }

    /** The jar's Use on a boardable creature: it boards, or is told why not. The event is always answered here. */
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        LivingEntity ride = (LivingEntity) event.getTarget();
        String no = refusal(player, ride);
        event.setCanceled(true);
        event.setCancellationResult(no == null ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        if (!(player instanceof ServerPlayer server)) return;
        if (no == null && board(server, ride)) return;
        Refusals.deny(server, ride instanceof Mob mob ? StaffShake.at(mob) : com.coolfreeze23.headinajar.feedback.Refuser.at(ride),
                no == null ? "rideshare.front_taken" : no);
    }

    /** Into the front seat. A Propeller jar boarding in the air stops flying (or its flight would drain it as it sits). */
    public static boolean board(ServerPlayer jar, LivingEntity ride) {
        if (jar.getVehicle() == ride) return true;
        // forced past the sneak check only (the seat is free, and the game's mount event still has its say)
        if (!jar.startRiding(ride, true)) return false;
        if (ride.getFirstPassenger() != jar) {
            // someone got there first in the same tick: jars ride at the front, or not at all
            jar.stopRiding();
            return false;
        }
        if (jar.getAbilities().flying) {
            jar.getAbilities().flying = false;
            jar.onUpdateAbilities();
        }
        Memos.send(jar, Memos.Memo.RIDESHARE);
        return true;
    }
}
