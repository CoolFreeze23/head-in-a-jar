package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.DeskIndex;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 0.8.4, 4.19 the Petty Cash Tin: a fed piglin head on its plinth guards every copper chest within {@value #REACH}
 * blocks. A player who opens one and is not the head's employer, someone its employer trusts or a teammate glows for
 * five seconds, the head shakes and shouts, and the opening is logged: rung later, the head reads its log back, newest
 * first ("Logged: Alex opened the tin at 14:02."). The company's own rule, with or without the supplier's piglins'
 * (26.2's piglins guard copper chests; the supplier's do not): it needs only the copper chest, by tag.
 * <p>
 * The chest is known to have opened when the player's chest screen opens in the same tick as their use of it (a
 * blocked chest, or a sneak with an item, opens nothing and logs nothing). The log is the head's desk log, kept with
 * its desk (a piglin's head keeps no other there), at most {@value #LOG} lines.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class PettyCash {
    public static final double REACH = 8;
    public static final int LOG = 8, GLOW = 100;
    /** Its desk job's name (the piglin's). */
    static final String DESK = "piglin";
    private static final String PREFIX = "tin|";

    /** Tests: every opening logged ("x y z|name"), newest last (at most 64). */
    public static final List<String> LOGGED = new CopyOnWriteArrayList<>();

    /** Each player's last use of a copper chest: where, and when. */
    private record Use(BlockPos pos, long time) {
    }

    private static final Map<ServerPlayer, Use> USES = new WeakHashMap<>();

    private PettyCash() {
    }

    @SubscribeEvent
    static void used(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (!Copper.isCopperChest(level.getBlockState(event.getPos()))) return;
        USES.put(player, new Use(event.getPos().immutable(), level.getGameTime()));
    }

    @SubscribeEvent
    static void opened(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getContainer() instanceof ChestMenu)) return;
        Use use = USES.remove(player);
        if (use == null || player.serverLevel().getGameTime() - use.time() > 1) return;
        opened(player.serverLevel(), use.pos(), player);
    }

    /** A copper chest at {@code pos} was opened by {@code player}: every guard in reach that does not trust them logs it. */
    public static int opened(ServerLevel level, BlockPos pos, ServerPlayer player) {
        Vec3 at = Vec3.atCenterOf(pos);
        int logged = 0;
        for (BlockPos p : new ArrayList<>(DeskIndex.all(level, DESK))) {
            if (p.getCenter().distanceToSqr(at) > REACH * REACH) continue;
            if (!(level.getBlockEntity(p) instanceof JarredHeadBlockEntity head) || !head.fed()) continue;
            StaffFile f = head.staff();
            if (f == null || !f.staff() || f.employer == null) continue;
            if (HeadRegistry.get(level.getServer()).trusts(f.employer, player)) continue;
            log(level, head, player);
            logged++;
        }
        if (logged > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOW, 0, false, false, true));
            Advance.grant(player, "petty_cash");
        }
        return logged;
    }

    static void log(ServerLevel level, JarredHeadBlockEntity head, ServerPlayer player) {
        String name = player.getGameProfile().getName();
        head.noiseLog.add(PREFIX + name + "|" + clock(level.getDayTime()));
        while (head.noiseLog.size() > LOG) head.noiseLog.remove(0);
        head.setChanged();
        BlockPos pos = head.getBlockPos();
        level.blockEvent(pos, head.getBlockState().getBlock(), JarredHeadBlockEntity.EV_REFUSE, 0);
        level.playSound(null, pos, SoundEvents.PIGLIN_ANGRY, SoundSource.BLOCKS, 1, 1.1f);
        DeskJobs.deskLine(head, player, "piglin.tin");
        LOGGED.add(pos.toShortString() + "|" + name);
        while (LOGGED.size() > 64) LOGGED.remove(0);
    }

    /** The time of day as a clock says it ("14:02"); day time 0 is six in the morning. */
    public static String clock(long dayTime) {
        long t = Math.floorMod(dayTime, 24000L);
        int hours = (int) ((t / 1000 + 6) % 24), minutes = (int) (t % 1000 * 60 / 1000);
        return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
    }

    /** Rung, fed: it reads back its newest logged opening and strikes it off. False when it has none (the usual bell). */
    public static boolean ring(ServerLevel level, JarredHeadBlockEntity head, ServerPlayer player) {
        for (int i = head.noiseLog.size() - 1; i >= 0; i--) {
            String s = head.noiseLog.get(i);
            if (!s.startsWith(PREFIX)) continue;
            String[] parts = s.substring(PREFIX.length()).split("\\|", 2);
            head.noiseLog.remove(i);
            head.setChanged();
            DeskJobs.deskLine(head, player, "piglin.tin_log", parts[0], parts.length > 1 ? parts[1] : "");
            return true;
        }
        return false;
    }

    /** The openings a head has logged and not yet read back (tests). */
    public static int logged(JarredHeadBlockEntity head) {
        int n = 0;
        for (String s : head.noiseLog) if (s.startsWith(PREFIX)) n++;
        return n;
    }

    /** Who it would log: not its employer, anyone they trust, or a teammate (tests). */
    public static boolean trusted(ServerLevel level, StaffFile f, ServerPlayer player) {
        return f != null && f.employer != null && HeadRegistry.get(level.getServer()).trusts(f.employer, player);
    }
}
