package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.clarity.MemoQueue;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.item.Handbook;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class FirstShiftGameTests {
    private static final Memos.Memo LOST = Memos.Memo.LOST_HANDBOOK;

    private static ServerPlayer recruit(GameTestHelper h) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        var kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        kept.putBoolean(Handbook.NEW_EMPLOYEE, true);
        kept.putBoolean(Handbook.GIVEN, true);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        return p;
    }

    private static void startOrientation(ServerPlayer player) {
        player.getInventory().add(new ItemStack(ModRegistry.SURGICAL_STEEL_BLEND.get()));
        player.inventoryMenu.broadcastChanges();
    }

    @GameTest(template = "platform")
    public static void aRealDeathGivesDirectionsOnlyOnce(GameTestHelper h) {
        ServerPlayer p = recruit(h);
        try {
            Handbook.respawned(new PlayerEvent.PlayerRespawnEvent(p, false));
            h.assertFalse(Memos.sent(p, LOST), "A death before Orientation Day started a tutorial");
            startOrientation(p);
            Handbook.respawned(new PlayerEvent.PlayerRespawnEvent(p, true));
            h.assertFalse(Memos.sent(p, LOST), "End return is not a death");
            p.setItemInHand(InteractionHand.OFF_HAND, Handbook.copy(p.server));
            Handbook.respawned(new PlayerEvent.PlayerRespawnEvent(p, false));
            h.assertFalse(Memos.sent(p, LOST), "Handbook still in the offhand");
            p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            for (int i = 0; i < 2; i++) Handbook.respawned(new PlayerEvent.PlayerRespawnEvent(p, false));
            h.assertValueEqual(Memos.told(p, LOST), 1, "Missing or repeated recovery hint");
            h.assertFalse(Handbook.carries(p) || Handbook.giveOnce(p), "A second book was issued");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void recoveryPreservesOldMemoFlagsAndStaysPersonal(GameTestHelper h) {
        ServerPlayer first = recruit(h);
        ServerPlayer second = recruit(h);
        try {
            startOrientation(first);
            // A previously issued book and the last memo bit used by the preceding build.
            var saved = first.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            saved.putInt("headinajar_memos", 0x80000001);
            saved.putInt("headinajar_memos2", 0x20000000);
            first.getPersistentData().put(Player.PERSISTED_NBT_TAG, saved.copy());
            h.assertTrue(Memos.sent(first, Memos.Memo.FIRST_STEEL) && !Memos.sent(first, LOST),
                    "A saved memo shifted into the new recovery bit");
            Memos.afterDeath(first);
            var after = first.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            h.assertValueEqual(after.getInt("headinajar_memos"), 0x80000001, "Old memo flags changed");
            h.assertValueEqual(after.getInt("headinajar_memos2"), 0x60000000, "Wrong recovery flag");
            h.assertTrue(after.getBoolean(Handbook.GIVEN) && !Memos.sent(second, LOST),
                    "Recovery changed the book flag or leaked to another player");
        } finally {
            first.server.getPlayerList().remove(first);
            second.server.getPlayerList().remove(second);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void staleRecoveryHintsStayQuiet(GameTestHelper h) {
        for (boolean book : new boolean[]{true, false}) {
            ServerPlayer p = recruit(h);
            try {
                startOrientation(p);
                Memos.send(p, Memos.Memo.WELCOME);
                Memos.afterDeath(p);
                h.assertValueEqual(MemoQueue.waiting(p, LOST), 1, "Recovery should respect memo spacing");
                p.getInventory().add(book ? Handbook.copy(p.server) : new ItemStack(ModRegistry.SURGICAL_STEEL_INGOT.get()));
                p.inventoryMenu.broadcastChanges();
                MemoQueue.backdate(p, MemoQueue.SPACING);
                MemoQueue.tick(new PlayerTickEvent.Post(p));
                h.assertValueEqual(Memos.told(p, LOST), 0, "Outdated recovery after " + (book ? "pickup" : "steel"));
            } finally {
                p.server.getPlayerList().remove(p);
            }
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void pileQueuesOnlyWhatFitsThroughEitherHalf(GameTestHelper h) {
        ServerPlayer p = recruit(h);
        try {
            BlockPos at = new BlockPos(7, 2, 7);
            h.setBlock(at, ModRegistry.GALVANIC_PILE.get());
            BlockPos base = h.absolutePos(at);
            p.moveTo(Vec3.atBottomCenterOf(base.north(2)));
            h.assertTrue(TallMachine.ensureTop(h.getLevel(), base), "Pile top missing");
            var pile = (GalvanicPileBlockEntity) h.getBlockEntity(at);
            feed(h, p, base.above(), new ItemStack(Items.ROTTEN_FLESH, 63), 0);
            feed(h, p, base, new ItemStack(Items.COD, 2), 2);
            feed(h, p, base, new ItemStack(Items.ROTTEN_FLESH, 10), 9);
            feed(h, p, base.above(), new ItemStack(Items.ROTTEN_FLESH, 1), 1);
            h.assertValueEqual(pile.fuel().getStackInSlot(0).getCount(), 64, "Fuel was lost");
            h.assertValueEqual(pile.burning(), 0, "Inserting fuel spent it early");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    private static void feed(GameTestHelper h, ServerPlayer p, BlockPos pos, ItemStack fuel, int left) {
        p.setItemInHand(InteractionHand.MAIN_HAND, fuel);
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
        h.assertValueEqual(p.getMainHandItem().getCount(), left, "Wrong queue remainder");
    }
}
