package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.host.HostAbilities;
import com.coolfreeze23.headinajar.host.HostControl;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.host.SnifferHost;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.sniffer.SnifferDig;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * 0.8.1, the sniffer host (2.1): Dig at its nose with vanilla's loot and memory, its cooldown (half at full sync), the
 * refusals, the seat going down with the dig, Scent's count, and the built-in Keen Nose. The delivery plan's proof for a
 * host: the dig's cooldown and its explored memory hold (and the memory survives a save).
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class SnifferHostGameTests {
    private static final BlockPos AT = new BlockPos(7, 2, 3);
    /** A spawned sniffer is not on the ground on its first ticks: each test starts this long after. */
    private static final int LAND = 10;

    private static ServerPlayer player(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(new BlockPos(2, 2, 2)));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        return player;
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** A sniffer host made by the saw, facing south (+z), at {@code sync}, with grass under its nose. */
    private static Sniffer host(GameTestHelper h, ServerPlayer sawyer, float sync) {
        Sniffer s = h.spawn(EntityType.SNIFFER, AT);
        s.setHealth(1);
        h.assertTrue(SurgicalSawItem.saw(sawyer, new ItemStack(ModRegistry.SURGICAL_SAW.get()), s, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME,
                "setup: the saw failed on the sniffer");
        s.setHealth(s.getMaxHealth());
        face(s);
        Hosts.data(s).sync = sync;
        h.getLevel().setBlockAndUpdate(SnifferDig.spot(s), Blocks.GRASS_BLOCK.defaultBlockState());
        return s;
    }

    private static void face(Sniffer s) {
        s.setYRot(0);
        s.setYBodyRot(0);
        s.setYHeadRot(0);
        s.setXRot(0);
    }

    private static boolean earned(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        if (holder == null) throw new net.minecraft.gametest.framework.GameTestAssertException("no advancement " + id);
        return p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    @GameTest(template = "platform", timeoutTicks = 280)
    public static void aSnifferHostDigsAtItsNoseRemembersAndCoolsDown(GameTestHelper h) {
        ServerPlayer p = player(h);
        Sniffer s = host(h, p, 60);
        h.runAfterDelay(LAND, () -> digs(h, p, s));
    }

    private static void digs(GameTestHelper h, ServerPlayer p, Sniffer s) {
        BlockPos spot = SnifferDig.spot(s).immutable();
        h.assertTrue(Hosts.definition(s) != null && Hosts.definition(s).has("keen_nose"), "the sniffer host file has no Keen Nose");
        h.assertTrue(HostAbilities.use(p, s, false), "Dig refused: " + Refusals.lastDelivered(p));
        h.assertTrue(SnifferDig.digging(s), "it is not digging");
        h.assertValueEqual(Hosts.data(s).primaryCooldown, 2400, "Dig's cooldown at 60% sync (ticks)");
        h.runAfterDelay(3, () -> {
            // its front goes down, and so does the seat; it stands still while its nose is in the ground
            h.assertTrue(SnifferHost.lowered(s) < -0.3, "the seat did not go down with the dig: " + SnifferHost.lowered(s));
            h.assertTrue(HostControl.riddenSpeed(s, p) == 0, "a digging sniffer can be driven");
        });
        h.runAfterDelay(SnifferDig.SEED_AT + 4, () -> {
            List<ItemEntity> seeds = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(spot).inflate(2),
                    i -> i.getItem().is(Items.TORCHFLOWER_SEEDS) || i.getItem().is(Items.PITCHER_POD));
            h.assertTrue(seeds.size() == 1, "vanilla's dig paid " + seeds.size() + " finds at the nose");
            h.assertTrue(earned(h, p, SnifferHost.DUG), "no Nose to the Grindstone for the find");
        });
        h.runAfterDelay(SnifferDig.DIG_TICKS + SnifferDig.RISE_TICKS + 3, () -> {
            h.assertFalse(SnifferDig.digging(s), "the dig did not end");
            h.assertTrue(SnifferHost.lowered(s) == 0, "the seat did not come back up");
            h.assertTrue(SnifferDig.remembers(s, spot) && SnifferDig.explored(s).size() == 1, "the dug block is not remembered: " + SnifferDig.explored(s));
            // still cooling down: the press is refused
            h.assertFalse(HostAbilities.use(p, s, false), "a second dig went through the cooldown");
            h.assertValueEqual(Refusals.lastDelivered(p), "host.cooling", "the refusal while cooling");
            // off cooldown, the same spot is remembered
            Hosts.data(s).primaryCooldown = 0;
            h.assertFalse(HostAbilities.use(p, s, false), "it dug a spot it remembers");
            h.assertValueEqual(Refusals.lastDelivered(p), SnifferDig.REMEMBERS, "the refusal on a remembered spot");
            done(h, p);
        });
    }

    @GameTest(template = "platform", timeoutTicks = 40)
    public static void aSnifferHostAtFullSyncCoolsDownInAMinute(GameTestHelper h) {
        ServerPlayer p = player(h);
        Sniffer s = host(h, p, 100);
        h.runAfterDelay(LAND, () -> fullSync(h, p, s));
    }

    private static void fullSync(GameTestHelper h, ServerPlayer p, Sniffer s) {
        h.assertTrue(HostAbilities.use(p, s, false), "Dig refused: " + Refusals.lastDelivered(p));
        h.assertValueEqual(Hosts.data(s).primaryCooldown, 1200, "Dig's cooldown at 100% sync (ticks)");
        SnifferDig.stop(s);
        h.assertFalse(SnifferDig.digging(s), "stop did not end the dig");
        h.assertTrue(SnifferDig.explored(s).isEmpty(), "a dig cut short was remembered");
        done(h, p);
    }

    @GameTest(template = "platform", timeoutTicks = 40)
    public static void aSnifferHostRefusesWhatItCannotDig(GameTestHelper h) {
        ServerPlayer p = player(h);
        Sniffer s = host(h, p, 60);
        h.runAfterDelay(LAND, () -> refuses(h, p, s));
    }

    private static void refuses(GameTestHelper h, ServerPlayer p, Sniffer s) {
        BlockPos spot = SnifferDig.spot(s);
        h.getLevel().setBlockAndUpdate(spot, Blocks.STONE.defaultBlockState());
        h.assertFalse(HostAbilities.use(p, s, false), "it dug stone");
        h.assertValueEqual(Refusals.lastDelivered(p), SnifferDig.SOIL, "the refusal on stone");
        h.getLevel().setBlockAndUpdate(spot, Blocks.SUSPICIOUS_SAND.defaultBlockState());
        h.assertFalse(HostAbilities.use(p, s, false), "it dug suspicious sand");
        h.assertValueEqual(Refusals.lastDelivered(p), SnifferDig.SAND, "the refusal on suspicious sand");
        h.getLevel().setBlockAndUpdate(spot, Blocks.MOSS_BLOCK.defaultBlockState());
        Hosts.data(s).sync = 40;
        h.assertFalse(HostAbilities.use(p, s, false), "it dug below 50% sync");
        h.assertFalse(SnifferDig.digging(s), "it is digging below 50% sync");
        Hosts.data(s).sync = 60;
        h.assertTrue(HostAbilities.use(p, s, false), "moss is soil: " + Refusals.lastDelivered(p));
        SnifferDig.stop(s);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void theExploredMemoryIsVanillasAndSurvivesASave(GameTestHelper h) {
        ServerPlayer p = player(h);
        Sniffer s = host(h, p, 60);
        BlockPos base = h.absolutePos(new BlockPos(1, 1, 1));
        for (int i = 0; i < 25; i++) SnifferDig.remember(s, base.east(i));
        List<GlobalPos> kept = SnifferDig.explored(s);
        // vanilla's storeExploredPosition: the last 20, then the newest in front
        h.assertValueEqual(kept.size(), SnifferDig.MEMORY + 1, "spots kept");
        h.assertTrue(kept.get(0).pos().equals(base.east(24)), "the newest is not first: " + kept.get(0));
        h.assertTrue(SnifferDig.remembers(s, base.east(4)) && !SnifferDig.remembers(s, base.east(3)), "the oldest kept is not the 21st newest");
        // saved with the sniffer's brain, read back into a fresh one
        CompoundTag tag = s.saveWithoutId(new CompoundTag());
        Sniffer copy = EntityType.SNIFFER.create(h.getLevel());
        copy.load(tag);
        h.assertTrue(SnifferDig.explored(copy).equals(kept), "the memory did not survive the save: " + SnifferDig.explored(copy));
        h.assertTrue(Hosts.isHost(copy), "the copy is no host");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void scentCountsSuspiciousBlocksAndEggs(GameTestHelper h) {
        ServerPlayer p = player(h);
        Sniffer s = host(h, p, 80);
        h.setBlock(new BlockPos(12, 1, 12), Blocks.SUSPICIOUS_SAND);
        h.setBlock(new BlockPos(1, 1, 12), Blocks.SUSPICIOUS_GRAVEL);
        h.setBlock(new BlockPos(12, 2, 1), Blocks.SNIFFER_EGG);
        List<BlockPos> finds = SnifferHost.finds(h.getLevel(), s.blockPosition(), 32, SnifferHost.CAP);
        h.assertValueEqual(finds.size(), 3, "finds within 32");
        h.assertValueEqual(SnifferHost.finds(h.getLevel(), s.blockPosition(), 3, SnifferHost.CAP).size(), 0, "finds within 3");
        h.assertTrue(HostAbilities.use(p, s, true), "Scent refused: " + Refusals.lastDelivered(p));
        h.assertValueEqual(Hosts.data(s).secondaryCooldown, 600, "Scent's cooldown (ticks)");
        h.assertFalse(HostAbilities.use(p, s, true), "Scent fired through its cooldown");
        Hosts.data(s).sync = 60;
        Hosts.data(s).secondaryCooldown = 0;
        h.assertFalse(HostAbilities.use(p, s, true), "Scent fired below 75% sync");
        done(h, p);
    }
}
