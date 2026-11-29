package com.coolfreeze23.headinajar.host;

import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.feedback.Refuser;
import com.coolfreeze23.headinajar.sniffer.SnifferDig;
import com.coolfreeze23.headinajar.supplier.Lines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The sniffer host (0.8.1): its Dig (vanilla's dig at its nose, through {@link SnifferDig}) and its Scent (every
 * suspicious block and sniffer egg within 32, counted by the server and outlined by the pilot's own client). Its
 * built-in Keen Nose (the gene's puffs off suspicious blocks, for the pilot) is drawn by the client
 * ({@code client.genes.GentleClient}) from the host file's {@code keen_nose} flag.
 * <p>
 * Cost: Scent reads the loaded chunks' block entities within its radius, and only the chunk sections whose palette
 * could hold a sniffer egg; it fires at most once in 30 s per body. A Scent's raised nose is one map entry for 2 s.
 */
public final class SnifferHost {
    /** At most this many finds are counted or outlined. */
    public static final int CAP = 256;
    /** How long the body holds its nose up for a Scent (ticks): vanilla's shortest {@code Scenting(40, 80)}. */
    public static final int SCENTING = 40;
    /** The advancement for a seed dug from a sniffer host. */
    public static final String DUG = "nose_to_the_grindstone";

    private static final Map<Sniffer, Long> NOSE_UP = new WeakHashMap<>();

    private SnifferHost() {
    }

    /** Puts the Scent's nose-down timer on the game's bus (from the mod's constructor). */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(SnifferHost::tick);
    }

    // --- Dig -----------------------------------------------------------------------------------------------------

    /** Dig: the body digs where its nose is, as a sniffer does. Null when it started, else the refusal. */
    static String dig(ServerPlayer pilot, Mob host, HostDefinition.Ability a) {
        if (!(host instanceof Sniffer sniffer)) {
            Refusals.deny(pilot, Refuser.at(host), HostTricks.UNKNOWN, host.getDisplayName());
            return HostAbilities.SAID;
        }
        BlockPos spot = SnifferDig.spot(sniffer);
        if (!pilot.serverLevel().mayInteract(pilot, spot)) return "mecha.arm.protected";
        UUID who = pilot.getUUID();
        return SnifferDig.start(sniffer, new SnifferDig.Listener() {
            @Override
            public void found(Sniffer s, List<ItemEntity> finds) {
                if (!(s.level() instanceof ServerLevel level)) return;
                ServerPlayer p = level.getServer().getPlayerList().getPlayer(who);
                // 0.8.2: inside a trail ruin, the dig may turn up one of DORIS's records too
                com.coolfreeze23.headinajar.heritage.PreviousTenants.dug(level, spot, finds.isEmpty()
                        ? net.minecraft.world.phys.Vec3.atCenterOf(spot.above()) : finds.get(0).position(), p);
                if (finds.isEmpty()) return;
                if (p == null) return;
                p.displayClientMessage(Lines.of("message.headinajar.host.dig_found", finds.get(0).getItem().getHoverName()), true);
                com.coolfreeze23.headinajar.Advance.grant(p, DUG);
            }
        });
    }

    /** A sniffer host's dig cooldown: the ability's, or its {@code cooldown_full} at 100% sync. */
    static int cooldown(HostDefinition.Ability a, HostData data) {
        return data.effectiveSync() >= 100 && a.params().containsKey("cooldown_full") ? (int) a.param("cooldown_full", a.cooldown()) : a.cooldown();
    }

    /**
     * How far a sniffer's seat is lowered now (0, or negative while it digs): its digging shape is 0.4 shorter than its
     * standing one, on both sides (vanilla refreshes the size from the synced state), so the jar goes down with it.
     */
    public static double lowered(net.minecraft.world.entity.Entity host) {
        if (!(host instanceof Sniffer s)) return 0;
        double standing = net.minecraft.world.entity.EntityType.SNIFFER.getHeight() * s.getAgeScale();
        return Math.min(0, s.getBbHeight() - standing);
    }

    /** The digging shape's drop: vanilla's digging shape is this much shorter than the standing one. */
    public static final double DIG_DROP = 0.4;

    /**
     * How far the seat is down now (0, or negative). The server goes by the digging shape ({@link #lowered}). A client
     * follows the body as it is drawn, so the jar rides the back down and up instead of sinking into it or floating
     * over it: vanilla's dig keeps the body up for its first 1.33 s and drops it 7 px by 1.5 s; its stand-up holds it
     * down until 0.75 s and raises it by 1.5 s ({@code SnifferAnimation.SNIFFER_DIG}, {@code SNIFFER_STAND_UP}), while
     * the shape changes at the start of each. The times are the animations' own, as last drawn.
     */
    public static double seatDrop(net.minecraft.world.entity.Entity host) {
        if (!(host instanceof Sniffer s)) return 0;
        if (!s.level().isClientSide) return lowered(host);
        double drop = DIG_DROP * s.getAgeScale();
        if (s.diggingAnimationState.isStarted()) {
            float t = s.diggingAnimationState.getAccumulatedTime() / 1000f;
            return -drop * net.minecraft.util.Mth.clamp((t - 1.3333f) / 0.1667f, 0, 1);
        }
        if (s.risingAnimationState.isStarted()) {
            float t = s.risingAnimationState.getAccumulatedTime() / 1000f;
            return -drop * (1 - net.minecraft.util.Mth.clamp((t - 0.75f) / 0.75f, 0, 1));
        }
        return 0;
    }

    // --- Scent ---------------------------------------------------------------------------------------------------

    /** Scent: counts the finds within its radius and has the pilot's client outline them. Null when it fired. */
    static String scent(ServerPlayer pilot, Mob host, HostDefinition.Ability a) {
        ServerLevel level = pilot.serverLevel();
        int radius = (int) a.param("radius", 32), ticks = (int) a.param("duration", 200);
        List<BlockPos> finds = finds(level, host.blockPosition(), radius, CAP);
        if (!TrickNet.cue(pilot, "scent", ticks, radius)) {
            // a game with no outlines: a puff over each find, for the pilot alone
            for (BlockPos p : finds) level.sendParticles(pilot, ParticleTypes.DUST_PLUME, true, p.getX() + 0.5, p.getY() + 1.05, p.getZ() + 0.5, 4, 0.2, 0.05, 0.2, 0.01);
        }
        if (host instanceof Sniffer sniffer && !SnifferDig.digging(sniffer)) {
            sniffer.transitionTo(Sniffer.State.SCENTING);
            NOSE_UP.put(sniffer, level.getGameTime() + SCENTING);
        }
        int n = finds.size();
        pilot.displayClientMessage(n == 0 ? Lines.of("message.headinajar.host.scent_none", radius)
                : n == 1 ? Lines.of("message.headinajar.host.scent_one") : Lines.of("message.headinajar.host.scent", n), true);
        return null;
    }

    /** What a sniffer's nose finds: suspicious sand and gravel, and sniffer eggs. */
    public static boolean find(BlockState state) {
        return state.getBlock() instanceof BrushableBlock || state.is(Blocks.SNIFFER_EGG);
    }

    /**
     * The finds within {@code radius} (a sphere) of {@code centre} in loaded chunks, nearest first, at most {@code cap}:
     * suspicious blocks from the chunks' block entities, and sniffer eggs from the sections whose palette may hold one.
     * Either side may ask (the pilot's client outlines what its own copy of the world holds).
     */
    public static List<BlockPos> finds(Level level, BlockPos centre, int radius, int cap) {
        List<BlockPos> out = new ArrayList<>();
        long r2 = (long) radius * radius;
        int minY = Math.max(level.getMinBuildHeight(), centre.getY() - radius), maxY = Math.min(level.getMaxBuildHeight() - 1, centre.getY() + radius);
        for (int cx = (centre.getX() - radius) >> 4; cx <= (centre.getX() + radius) >> 4; cx++) {
            for (int cz = (centre.getZ() - radius) >> 4; cz <= (centre.getZ() + radius) >> 4; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof BrushableBlockEntity && be.getBlockPos().distSqr(centre) <= r2) out.add(be.getBlockPos());
                }
                for (int sy = SectionPos.blockToSectionCoord(minY); sy <= SectionPos.blockToSectionCoord(maxY); sy++) {
                    int index = chunk.getSectionIndexFromSectionY(sy);
                    if (index < 0 || index >= chunk.getSections().length) continue;
                    LevelChunkSection section = chunk.getSections()[index];
                    if (section.hasOnlyAir() || !section.maybeHas(s -> s.is(Blocks.SNIFFER_EGG))) continue;
                    for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                        if (!section.getBlockState(x, y, z).is(Blocks.SNIFFER_EGG)) continue;
                        BlockPos at = new BlockPos((cx << 4) + x, (sy << 4) + y, (cz << 4) + z);
                        if (at.distSqr(centre) <= r2) out.add(at);
                    }
                }
            }
        }
        out.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(centre)));
        return out.size() > cap ? new ArrayList<>(out.subList(0, cap)) : out;
    }

    /** A Scent's nose comes down after its 2 s (unless a dig took over meanwhile). */
    private static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || NOSE_UP.isEmpty()) return;
        long now = level.getGameTime();
        NOSE_UP.entrySet().removeIf(e -> {
            Sniffer s = e.getKey();
            if (s.level() != level) return false;
            if (s.isRemoved()) return true;
            if (now < e.getValue()) return false;
            if (!SnifferDig.digging(s)) s.transitionTo(Sniffer.State.IDLING);
            return true;
        });
    }
}
