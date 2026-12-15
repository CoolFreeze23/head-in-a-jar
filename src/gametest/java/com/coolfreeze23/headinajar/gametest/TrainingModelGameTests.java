package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.heritage.TrainingModelBlock;
import com.coolfreeze23.headinajar.heritage.TrainingModelBlock.Room;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class TrainingModelGameTests {
    private static final BlockPos FIRST = new BlockPos(5, 2, 7);

    @GameTest(template = "platform")
    public static void trainingPlinthTurnsWithEachModel(GameTestHelper h) {
        var pos = h.absolutePos(FIRST);
        for (Room room : Room.values()) {
            double height = switch (room) {
                case CLINIC -> 12.2;
                case CANTEEN -> 12.9;
                case RESEARCH -> 13.8;
                case GARAGE -> 11.88;
                case CONTAINMENT -> 11.4;
            };
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                var state = ModRegistry.TRAINING_MODEL.get().defaultBlockState()
                        .setValue(TrainingModelBlock.ROOM, room).setValue(TrainingModelBlock.FACING, facing);
                double x = facing == Direction.NORTH || facing == Direction.SOUTH ? 1 : 0;
                double z = 1 - x;
                var bounds = state.getShape(h.getLevel(), pos).bounds();
                h.assertTrue(bounds.minX * 16 == x && bounds.maxX * 16 == 16 - x
                                && bounds.minZ * 16 == z && bounds.maxZ * 16 == 16 - z
                                && bounds.minY == 0 && Math.abs(bounds.maxY * 16 - height) < 1.0e-6,
                        "Plinth outline for " + room + " facing " + facing + " was " + bounds);
                h.assertTrue(bounds.equals(state.getCollisionShape(h.getLevel(), pos).bounds()),
                        "Collision and outline disagree for " + room + " facing " + facing);
            }
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void onlyMatchingSamplesRunTheShowEvenAfterTraining(GameTestHelper h) {
        ServerPlayer player = SawTableGameTests.player(h, FIRST.east(2).north(2));
        for (Room room : Room.values()) {
            h.setBlock(FIRST.east(room.ordinal()), ModRegistry.TRAINING_MODEL.get().defaultBlockState()
                    .setValue(TrainingModelBlock.ROOM, room)
                    .setValue(TrainingModelBlock.FACING, Direction.from2DDataValue(room.ordinal() % 4)));
        }
        trySamples(h, player, false);
        h.runAfterDelay(2, () -> {
            checkEvents(h, player, 0);
            trySamples(h, player, true);
        });
        h.runAfterDelay(4, () -> {
            checkEvents(h, player, 1);
            trySamples(h, player, true);
        });
        h.runAfterDelay(6, () -> {
            checkEvents(h, player, 1);
            SawTableGameTests.done(h, player);
        });
    }

    private static void trySamples(GameTestHelper h, ServerPlayer player, boolean match) {
        for (Room room : Room.values()) {
            BlockPos pos = FIRST.east(room.ordinal());
            var before = h.getBlockState(pos);
            ItemStack sample = new ItemStack(!match ? Items.STICK : switch (room) {
                case CLINIC -> Items.ROTTEN_FLESH;
                case CANTEEN -> WorkRegistry.STAFF_LANYARD.get();
                case RESEARCH -> ModRegistry.PRECISION_SYRINGE.get();
                case GARAGE -> ModRegistry.frameItem(MechaFrame.HOPPER);
                case CONTAINMENT -> ModRegistry.COMPACT_JAR.get();
            });
            player.setItemInHand(InteractionHand.MAIN_HAND, sample.copy());
            h.useBlock(pos, player);
            h.assertTrue(ItemStack.matches(sample, player.getMainHandItem()), "Changed the sample in " + room);
            h.assertTrue(h.getBlockState(pos) == before && !before.hasBlockEntity(), "Changed the desk in " + room);
        }
    }

    private static void checkEvents(GameTestHelper h, ServerPlayer player, int expected) {
        var channel = (EmbeddedChannel) player.connection.getConnection().channel();
        int[] counts = new int[Room.values().length];
        for (Object packet; (packet = channel.readOutbound()) != null;) {
            if (!(packet instanceof ClientboundBlockEventPacket event) || event.getBlock() != ModRegistry.TRAINING_MODEL.get()) continue;
            for (Room room : Room.values()) {
                if (!event.getPos().equals(h.absolutePos(FIRST.east(room.ordinal())))) continue;
                h.assertValueEqual(event.getB1(), room.ordinal(), "Wrong lesson for " + room);
                counts[room.ordinal()]++;
            }
        }
        for (Room room : Room.values()) h.assertValueEqual(counts[room.ordinal()], expected, "Lesson count for " + room);
    }
}
