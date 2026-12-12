package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.SeparationChairBlock;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.clarity.MemoQueue;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.entity.SeatEntity;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.StaffRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class MultiplayerProgressGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);
    private static final Memos.Memo ZERO = Memos.Memo.STAFF_ZERO;

    private static SeparationChairBlockEntity chair(GameTestHelper h, BlockPos pos, Direction facing) {
        h.setBlock(pos, ModRegistry.SEPARATION_CHAIR.get().defaultBlockState().setValue(SeparationChairBlock.FACING, facing));
        var c = (SeparationChairBlockEntity) h.getBlockEntity(pos);
        c.items().setStackInSlot(0, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
        c.items().setStackInSlot(1, new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
        c.items().setStackInSlot(2, new ItemStack(ModRegistry.COLLAR_CAM.get()));
        c.items().setStackInSlot(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 4));
        c.energy().set(SeparationChairBlockEntity.energyCost());
        return c;
    }

    @GameTest(template = "platform", batch = "neighbouring_chairs")
    public static void adjoiningChairsOnlyAcceptTheirOwnPatients(GameTestHelper h) {
        var north = chair(h, FLOOR, Direction.NORTH);
        var south = chair(h, FLOOR.south(), Direction.SOUTH);
        ServerPlayer a = TestPlayers.at(h, "North", FLOOR.north(2));
        ServerPlayer b = TestPlayers.at(h, "South", FLOOR.south(3));
        try {
            h.assertTrue(a.startRiding(SeatEntity.at(h.getLevel(), north.getBlockPos(), north.facing()), true), "North seat");
            h.assertTrue(north.seated() == a && south.seated() == null, "South counted the neighbouring seat as occupied");
            h.assertFalse(south.sign(a), "A signature was accepted from the adjacent chair");
            h.assertTrue(b.startRiding(SeatEntity.at(h.getLevel(), south.getBlockPos(), south.facing()), true), "South seat");
            h.assertTrue(north.seated() == a && south.seated() == b, "Patient identities crossed");
            h.assertTrue(north.sign(a) && south.sign(b), "Back-to-back chairs with clear workspaces could not both start");
            a.stopRiding();
            SeparationChairBlockEntity.serverTick(h.getLevel(), north.getBlockPos(), north.getBlockState(), north);
            SeparationChairBlockEntity.serverTick(h.getLevel(), south.getBlockPos(), south.getBlockState(), south);
            h.assertTrue(!north.running() && north.seated() == null, "North kept the other patient");
            h.assertTrue(south.running() && b.getUUID().equals(south.patient()) && south.seated() == b,
                    "North's cancellation interrupted the other operation");
        } finally {
            a.server.getPlayerList().remove(a);
            b.server.getPlayerList().remove(b);
        }
        h.succeed();
    }

    private static StaffRegister reload(GameTestHelper h, StaffRegister register) {
        var registries = h.getLevel().registryAccess();
        return StaffRegister.load(register.save(new CompoundTag(), registries), registries);
    }

    private static boolean earned(GameTestHelper h, ServerPlayer player) {
        return SawTableGameTests.earned(h, player, "before_records_began");
    }

    /** A private register keeps the test from spending the test world's unique No. 0000. */
    @GameTest(template = "platform", batch = "nursery_mail")
    public static void anOfflineHatchWaitsForItsOwnerAcrossReloadAndAnInterruptedMemo(GameTestHelper h) {
        var board = h.getLevel().getScoreboard();
        var team = board.addPlayerTeam("egg" + UUID.randomUUID().toString().substring(0, 8));
        ServerPlayer owner = TestPlayers.at(h, "Owner", FLOOR);
        ServerPlayer partner = TestPlayers.at(h, "Partner", FLOOR.east(2));
        try {
            board.addPlayerToTeam(owner.getScoreboardName(), team);
            board.addPlayerToTeam(partner.getScoreboardName(), team);
            var registry = new StaffRegister();
            h.assertTrue(registry.excavatedHatch(owner.getUUID()), "First owner did not reserve No. 0000");
            h.assertFalse(registry.excavatedHatch(owner.getUUID()), "A second hatch took No. 0000 again");
            for (int i = 0; i <= StaffRegister.WAITING; i++) registry.hold(owner.getUUID(), "notice " + i);
            var restored = reload(h, registry);
            restored.deliverHatch(partner);
            h.assertFalse(earned(h, partner) || Memos.sent(partner, ZERO), "The teammate received the owner's discovery");
            h.assertFalse(earned(h, owner), "The owner was credited before returning");
            Memos.send(owner, Memos.Memo.WELCOME);
            restored.deliverHatch(owner);
            h.assertTrue(earned(h, owner), "A full Exit Interview queue displaced the hatch advancement");
            h.assertTrue(MemoQueue.waiting(owner, ZERO) == 1, "The zero notice skipped the pager cooldown");
            MemoQueue.loggedOut(new PlayerEvent.PlayerLoggedOutEvent(owner));
            h.assertFalse(Memos.sent(owner, ZERO), "The pager marked an interrupted notice as read");
            var resumed = reload(h, restored);
            resumed.deliverHatch(owner);
            h.assertTrue(Memos.told(owner, ZERO) == 1 && MemoQueue.waiting(owner, ZERO) == 0, "Unique notice lost on relog");
            reload(h, resumed).deliverHatch(owner);
            h.assertTrue(Memos.told(owner, ZERO) == 1, "Repeated No. 0000 notice");
            h.assertTrue(resumed.release(owner.getUUID()).size() == StaffRegister.WAITING, "Hatch consumed the employer's ordinary mail");
            h.assertFalse(resumed.save(new CompoundTag(), h.getLevel().registryAccess()).contains("excavations"),
                    "Completed award remains pending");
        } finally {
            board.removePlayerTeam(team);
            owner.server.getPlayerList().remove(owner);
            partner.server.getPlayerList().remove(partner);
        }
        h.succeed();
    }

    @GameTest(template = "platform", batch = "nursery_mail")
    public static void laterExcavatedHatchesEarnTheirOwnAwardWithoutClaimingAnOldZero(GameTestHelper h) {
        CompoundTag old = new CompoundTag();
        old.putBoolean("zero", true); // pre-upgrade world, no record of the original placer
        var register = StaffRegister.load(old, h.getLevel().registryAccess());
        ServerPlayer p = TestPlayers.at(h, "Later", FLOOR);
        try {
            h.assertFalse(register.excavatedHatch(p.getUUID()), "A legacy world issued No. 0000 twice");
            reload(h, register).deliverHatch(p);
            h.assertTrue(earned(h, p) && !Memos.sent(p, ZERO), "Later hatch missed its own award or claimed No. 0000");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }
}
