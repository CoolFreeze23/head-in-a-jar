package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.Shifts;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ClockingInGameTests {
    private static ServerPlayer reconnect(ServerPlayer old) {
        var cookie = CommonListenerCookie.createInitial(old.getGameProfile(), false);
        var player = new ServerPlayer(old.server, old.serverLevel(), cookie.gameProfile(), cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        old.server.getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    private static boolean earned(ServerPlayer player) {
        var holder = player.server.getAdvancements().get(HeadInAJar.id("clocking_in"));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    @GameTest(template = "platform32", timeoutTicks = 700)
    public static void firstPunchOfflineStillCountsOnTheNextShift(GameTestHelper h) {
        BlockPos at = new BlockPos(16, 6, 16);
        var employer = TestPlayers.at(h, "shiftboss", at.east(4));
        var bystander = TestPlayers.at(h, "witness", at.west(4));
        var players = h.getLevel().getServer().getPlayerList();
        h.setBlock(at, WorkRegistry.TIME_CLOCK.get());
        var clock = (TimeClockBlockEntity) h.getBlockEntity(at);
        clock.timeOverride = Shifts.DAY_START;
        clock.setOwner(employer);
        clock.registerSite();
        var worker = h.spawn(EntityType.VILLAGER, at.north());
        h.assertTrue(Workforce.useLanyard(employer, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), worker), "Could not hire worker");
        var data = Workforce.data(worker);
        h.assertTrue(clock.join(worker), "Could not join roster");
        Shifts.setShift(employer, clock, worker, WorkerData.Shift.DAY);
        players.remove(employer);

        ServerPlayer[] back = {null};
        h.onEachTick(() -> {
            if (back[0] == null) {
                if (!data.has(WorkerData.FLAG_PUNCHED)) return;
                h.assertTrue(players.getPlayer(data.employer) == null, "Employer was online for the first punch");
                h.assertFalse(earned(bystander), "The loaded site gave credit to a bystander");
                back[0] = reconnect(employer);
                h.assertFalse(earned(back[0]), "The employer earned the advancement before returning to a shift");
                clock.timeOverride = Shifts.NIGHT_START;
                Shifts.setShift(back[0], clock, worker, WorkerData.Shift.NIGHT);
                return;
            }
            if (!clock.punchedFor(worker.getUUID(), Shifts.stamp(WorkerData.Shift.NIGHT, clock))) return;
            h.assertTrue(earned(back[0]), "An earlier offline punch blocked credit for the new shift");
            h.assertFalse(earned(bystander), "A bystander got the employer's advancement");
            players.remove(back[0]);
            players.remove(bystander);
            h.succeed();
        });
    }
}
