package com.coolfreeze23.headinajar.airship;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.mecha.Executive;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 3.20, the Executive's Entourage. Sneak and Use an Executive (yours, or one whose owner trusts you) while happy ghasts
 * are on your leads: up to four are tied to it instead. That is all the mod does with the lead: the ghasts float after
 * the machine by the game's own leash (the happy ghast's elastic lead, snapping at its own 16 blocks), and nothing
 * pulls the machine. When the Executive plays its premium jingle with ghasts tied to it, every client is told
 * ({@link Fx#JINGLE}, the mecha and the jingle's length) and draws the shades and the bob; with four, the pilot earns the
 * hidden Entourage. A ghast whose lead snaps is missed: "Your entourage has lost you."
 */
public final class Entourage {
    public static final int MAX = 4;
    /** How far from the machine a tied ghast is looked for (its lead snaps at 16). */
    public static final double REACH = 24;

    /** The ghasts each Executive had tied to it at its last look. Not saved: rebuilt from the leads on the next look. */
    private static final Map<UUID, Set<UUID>> TIED = new ConcurrentHashMap<>();
    /** Ghasts missed (lead snapped), for tests. */
    private static int lost;

    private Entourage() {
    }

    /** Happy ghasts on this holder's leads, near it. */
    public static List<Mob> on(Entity holder, double reach) {
        if (Airship.happyGhastType().isEmpty()) return List.of();
        return holder.level().getEntitiesOfClass(Mob.class, holder.getBoundingBox().inflate(reach),
                m -> Airship.isAdultHappyGhast(m) && m.isAlive() && m.getLeashHolder() == holder);
    }

    /**
     * Sneak-Use on a mecha with happy ghasts on your leads: they are tied to it (an Executive) or it says it does not
     * keep an entourage. Null when this is not that (no sneak, no ghasts on your leads, not a mecha): the mecha's other
     * uses follow. Decided the same way on both sides; only the server acts ({@code player} is null on the client).
     */
    public static InteractionResult tie(Player clicker, ServerPlayer player, Mob host) {
        if (!(host instanceof MechaEntity mecha) || !clicker.isSecondaryUseActive()) return null;
        List<Mob> mine = on(clicker, 16);
        if (mine.isEmpty()) return null;
        if (!Executive.jingles(mecha)) return refuse(player, mecha, "entourage.only_executive");
        if (player == null) return InteractionResult.SUCCESS;
        if (!mecha.isOwnedBy(player) && (mecha.owner() == null || !HeadRegistry.get(player).trusts(mecha.owner(), player))) {
            return refuse(player, mecha, "mecha.not_yours");
        }
        int room = MAX - on(mecha, REACH).size();
        if (room <= 0) return refuse(player, mecha, "entourage.full");
        int tied = 0;
        for (Mob ghast : mine) {
            if (tied >= room) break;
            ((Leashable) ghast).setLeashedTo(mecha, true);
            tied++;
        }
        List<Mob> after = on(mecha, REACH);
        int now = after.size();
        Set<UUID> tiedIds = TIED.computeIfAbsent(mecha.getUUID(), k -> new HashSet<>());
        for (Mob ghast : after) tiedIds.add(ghast.getUUID());
        mecha.level().playSound(null, mecha.getX(), mecha.getY() + mecha.getBbHeight() * 0.8, mecha.getZ(), SoundEvents.LEASH_KNOT_PLACE, SoundSource.NEUTRAL, 1, 1);
        player.displayClientMessage(Component.translatable("message.headinajar.entourage.tied", now, MAX), true);
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult refuse(ServerPlayer player, MechaEntity mecha, String reason) {
        if (player != null) Refusals.deny(player, Refuser.at(mecha), reason);
        return InteractionResult.CONSUME;
    }

    /** The premium jingle has started: every client near is told, and four ghasts earn the pilot Entourage. */
    public static void jingle(MechaEntity mecha, ServerPlayer pilot) {
        if (!(mecha.level() instanceof ServerLevel level)) return;
        int n = on(mecha, REACH).size();
        if (n == 0) return;
        Fx.send(level, Fx.of(Fx.JINGLE, mecha.position(), null, mecha.getId(), -1, Executive.JINGLE_TICKS));
        if (n >= MAX) Advance.grant(pilot, "entourage");
    }

    /** Twice a second for every Executive: a ghast no longer on its lead, alive and loose, is missed out loud. */
    public static void tick(MechaEntity mecha) {
        if (mecha.tickCount % 10 != 0 || !(mecha.level() instanceof ServerLevel level)) return;
        Set<UUID> was = TIED.get(mecha.getUUID());
        List<Mob> now = on(mecha, REACH);
        if (was == null && now.isEmpty()) return;
        Set<UUID> ids = new HashSet<>();
        for (Mob m : now) ids.add(m.getUUID());
        if (was != null) {
            for (UUID id : was) {
                if (ids.contains(id)) continue;
                if (level.getEntity(id) instanceof Mob ghast && ghast.isAlive() && !ghast.isLeashed()) {
                    lost++;
                    Player told = Hosts.pilot(mecha);
                    if (told == null && mecha.owner() != null) told = level.getPlayerByUUID(mecha.owner());
                    if (told instanceof ServerPlayer sp && sp.distanceTo(mecha) < 64) {
                        sp.displayClientMessage(Component.translatable("message.headinajar.entourage.lost"), true);
                    }
                }
            }
        }
        if (ids.isEmpty()) TIED.remove(mecha.getUUID());
        else TIED.put(mecha.getUUID(), ids);
    }

    /** How many tied ghasts have been missed since the game started (tests). */
    public static int lost() {
        return lost;
    }
}
