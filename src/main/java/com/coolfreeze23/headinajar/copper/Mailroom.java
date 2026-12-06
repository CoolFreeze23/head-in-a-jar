package com.coolfreeze23.headinajar.copper;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 0.8.4, the Mailroom (4.1): a copper golem on the staff.
 * <ul>
 * <li><b>The Home Desk.</b> Neither 26.2 nor the supplier tells a golem which chest it was built over (the copper block
 * under the pumpkin is turned into a copper chest after the golem is placed, and the golem remembers nothing of it). So
 * when a copper golem first joins a level (not loaded from disk) the block under it is written on it
 * ({@link #BUILT_OVER}); at hire its desk is the copper chest there, else the nearest copper chest within 2 of it, else
 * (a golem built before 0.8.4) the nearest within 2 of where it stands ({@link #HOME_DESK}). Contract Sorting takes from
 * it first.</li>
 * <li><b>The lean.</b> At each take and put a staff golem leans in ({@code Fx.GOLEM_LEAN}, drawn by the client) and the
 * chest's lid opens and shuts with vanilla's block event, with the chest's own sound.</li>
 * <li><b>The rung.</b> An empty hand on a staff golem: its noise by its weathering stage, with HR's translation, and
 * its spin sound a step lower a stage.</li>
 * </ul>
 * Nothing here runs without the copper golem: every entry asks {@link Copper#isGolem} first.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID)
public final class Mailroom {
    /** On a copper golem: the block under it when it first joined a level (where it was built), as a long. */
    public static final String BUILT_OVER = "headinajar:built_over";
    /** On a staff copper golem: its Home Desk, as a long. */
    public static final String HOME_DESK = "headinajar:home_desk";
    /** How far from where it was built (or stands) a copper chest may be to be its desk. */
    public static final int DESK_REACH = 2;
    /** How long a lid stays up for a take or a put. */
    public static final int LID_TICKS = 10;
    /** The spin sound's pitch at each stage: a step lower a stage. */
    public static final float[] RUNG_PITCH = {1f, 0.89f, 0.79f, 0.71f};

    /** Lids up, to be shut: the level, the chest, and the game time. */
    private record Lid(ResourceKey<Level> level, BlockPos pos, long at) {
    }

    private static final List<Lid> LIDS = new ArrayList<>();
    /** What was rung and what was said (tests). */
    public static final List<String> SAID = new ArrayList<>();

    private Mailroom() {
    }

    // --- the Home Desk ----------------------------------------------------------------------------------------------

    /** A copper golem joining a level for the first time: the block it stands on is where it was built. */
    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk() || !Copper.isGolem(event.getEntity())) return;
        CompoundTag data = event.getEntity().getPersistentData();
        if (!data.contains(BUILT_OVER)) data.putLong(BUILT_OVER, event.getEntity().blockPosition().below().asLong());
    }

    /** A copper golem's Home Desk while it is still a copper chest there (its chunk loaded), else null. */
    public static BlockPos homeDesk(ServerLevel level, Mob mob) {
        CompoundTag data = mob.getPersistentData();
        if (!data.contains(HOME_DESK)) return null;
        BlockPos pos = BlockPos.of(data.getLong(HOME_DESK));
        return level.isLoaded(pos) && Copper.isCopperChest(level.getBlockState(pos)) ? pos : null;
    }

    /** Finds a golem's desk: the copper chest where it was built, else the nearest within 2 of there, else of where it stands. */
    public static BlockPos findDesk(ServerLevel level, Mob mob) {
        CompoundTag data = mob.getPersistentData();
        BlockPos from = data.contains(BUILT_OVER) ? BlockPos.of(data.getLong(BUILT_OVER)) : mob.blockPosition();
        if (level.isLoaded(from) && Copper.isCopperChest(level.getBlockState(from))) return from;
        BlockPos best = null;
        double near = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(from.offset(-DESK_REACH, -DESK_REACH, -DESK_REACH), from.offset(DESK_REACH, DESK_REACH, DESK_REACH))) {
            if (!level.isLoaded(p) || !Copper.isCopperChest(level.getBlockState(p))) continue;
            double d = p.distSqr(from);
            if (d < near) {
                near = d;
                best = p.immutable();
            }
        }
        return best;
    }

    /**
     * A copper golem has just been hired ({@code Workforce.hire}): its Home Desk is found and said, the memo, and
     * Automation Is Coming.
     */
    public static void hired(ServerPlayer player, Mob mob) {
        if (!Copper.isGolem(mob) || !(mob.level() instanceof ServerLevel level)) return;
        BlockPos desk = findDesk(level, mob);
        if (desk != null) {
            mob.getPersistentData().putLong(HOME_DESK, desk.asLong());
            Workforce.sayNow(mob, Component.translatable("staff.headinajar.say.copper.desk", desk.getX(), desk.getY(), desk.getZ()));
            SAID.add("desk " + desk.toShortString());
        } else {
            mob.getPersistentData().remove(HOME_DESK);
            Workforce.sayNow(mob, Component.translatable("staff.headinajar.say.copper.no_desk"));
            SAID.add("no desk");
        }
        Memos.send(player, Memos.Memo.COPPER_HIRE);
        Advance.grant(player, "automation_is_coming");
    }

    // --- the lean and the lid ---------------------------------------------------------------------------------------

    /**
     * A staff copper golem takes from or puts into a container: it leans in ({@code Fx.GOLEM_LEAN}), and a chest's lid
     * swings up for {@link #LID_TICKS} with the chest's own sound. Anyone else: nothing.
     */
    public static void lean(ServerLevel level, Mob mob, BlockPos pos, boolean taking) {
        if (!Copper.isGolem(mob)) return;
        Fx.send(level, Fx.of(Fx.GOLEM_LEAN, Vec3.atCenterOf(pos), null, mob.getId(), -1, taking ? 1 : 0));
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock)) return;
        boolean shut = !open(level, pos);
        level.blockEvent(pos, state.getBlock(), 1, Math.max(1, ChestBlockEntity.getOpenCount(level, pos)));
        if (shut) level.playSound(null, pos, lidSound(state, true), SoundSource.BLOCKS, 0.5f, pitch(state));
        LIDS.removeIf(l -> l.level == level.dimension() && l.pos.equals(pos));
        LIDS.add(new Lid(level.dimension(), pos.immutable(), level.getGameTime() + LID_TICKS));
    }

    /** Whether a golem's lid is already up here. */
    private static boolean open(ServerLevel level, BlockPos pos) {
        for (Lid l : LIDS) if (l.level == level.dimension() && l.pos.equals(pos)) return true;
        return false;
    }

    /** Lids due down: shut unless a player has the chest open. */
    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (LIDS.isEmpty()) return;
        for (Iterator<Lid> it = LIDS.iterator(); it.hasNext(); ) {
            Lid l = it.next();
            ServerLevel level = event.getServer().getLevel(l.level);
            if (level == null) {
                it.remove();
                continue;
            }
            if (level.getGameTime() < l.at) continue;
            it.remove();
            if (!level.isLoaded(l.pos)) continue;
            BlockState state = level.getBlockState(l.pos);
            if (!(state.getBlock() instanceof ChestBlock)) continue;
            int players = ChestBlockEntity.getOpenCount(level, l.pos);
            level.blockEvent(l.pos, state.getBlock(), 1, players);
            if (players == 0) level.playSound(null, l.pos, lidSound(state, false), SoundSource.BLOCKS, 0.5f, pitch(state));
        }
    }

    /** The chest's own open or close sound: a copper chest's by its stage (by id, where registered), else the chest's. */
    static SoundEvent lidSound(BlockState state, boolean open) {
        if (Copper.isCopperChest(state)) {
            String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            String chest = path.contains("oxidized") ? "copper_chest_oxidized" : path.contains("weathered") ? "copper_chest_weathered" : "copper_chest";
            SoundEvent s = sound("block." + chest + (open ? ".open" : ".close"));
            if (s != null) return s;
        }
        if (state.is(Blocks.TRAPPED_CHEST) || state.is(Blocks.CHEST)) return open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE;
        return open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE;
    }

    /** A copper chest with its own sound plays it as it is; a stand-in chest sound is a little higher. */
    private static float pitch(BlockState state) {
        return Copper.isCopperChest(state) && sound("block.copper_chest.open") != null || state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST) ? 1f : 1.2f;
    }

    /** A vanilla sound by id, when this game has it. */
    public static SoundEvent sound(String path) {
        return BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.withDefaultNamespace(path)).orElse(null);
    }

    // --- the rung ---------------------------------------------------------------------------------------------------

    /** The spin sound of a stage (26.2's: the plain one for new and exposed), by id; else the copper's own hit. */
    public static SoundEvent spin(int stage) {
        SoundEvent s = sound(stage >= 3 ? "entity.copper_golem_oxidized.spin" : stage == 2 ? "entity.copper_golem_weathered.spin" : "entity.copper_golem.spin");
        if (s == null) s = sound("entity.copper_golem.spin");
        return s != null ? s : SoundEvents.COPPER_HIT;
    }

    /**
     * An empty hand on a staff copper golem: its noise by stage, said now ("Tink." new to "Clonk." oxidized, with HR's
     * translation), and its spin sound lower a stage. Answered before the golem's own use, which would otherwise make it
     * drop what it holds. A striker's demands and the staff tools come first.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void rung(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Mob mob) || !Copper.isGolem(mob) || !event.getEntity().getMainHandItem().isEmpty()) return;
        if (!Workforce.isWorkerOn(event.getLevel(), mob)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer) || !(event.getLevel() instanceof ServerLevel level)) return;
        int stage = Math.max(0, Math.min(3, Copper.stage(mob)));
        mob.getLookControl().setLookAt(event.getEntity(), 30, 30);
        Workforce.sayNow(mob, Component.translatable("staff.headinajar.say.copper.rung." + stage));
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), spin(stage), SoundSource.NEUTRAL, 1f, RUNG_PITCH[stage]);
        SAID.add("rung " + stage);
    }
}
