package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.CargoNet;
import com.coolfreeze23.headinajar.airship.CompanyLooks;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.work.WorkerLooks;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * 0.8.3, the company ghast's looks, the parts that hold without the supplier: what the Cargo Net shows of a carry (the
 * largest four, merged, a count bucket each), its payload read back as written, and nothing for a creature that is
 * not a happy ghast. The looks themselves are proven on boards and films in the game.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CompanyLooksGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @GameTest(template = "platform")
    public static void theNetShowsTheFourLargestStacks(GameTestHelper h) {
        h.assertValueEqual(CargoNet.bucket(1), 0, "one item: one copy");
        h.assertValueEqual(CargoNet.bucket(8), 1, "up to 8");
        h.assertValueEqual(CargoNet.bucket(9), 2, "9 to 32");
        h.assertValueEqual(CargoNet.bucket(64), 3, "more");
        List<CargoNet.Load> loads = CargoNet.of(List.of(new ItemStack(Items.WHEAT, 20), new ItemStack(Items.COBBLESTONE, 40), ItemStack.EMPTY,
                new ItemStack(Items.CHEST, 1), new ItemStack(Items.COBBLESTONE, 30), new ItemStack(Items.OAK_LOG, 9), new ItemStack(Items.EGG, 3)));
        h.assertValueEqual(loads.size(), CargoNet.SHOWN, "four things show");
        h.assertValueEqual(loads.get(0), new CargoNet.Load(Items.COBBLESTONE, 3), "the two cobblestone stacks count together and come first");
        h.assertValueEqual(loads.get(1), new CargoNet.Load(Items.WHEAT, 2), "then the wheat");
        h.assertValueEqual(loads.get(2), new CargoNet.Load(Items.OAK_LOG, 2), "then the logs");
        h.assertValueEqual(loads.get(3), new CargoNet.Load(Items.EGG, 1), "then the eggs; the single chest is left out");
        h.assertTrue(CargoNet.of(List.of()).isEmpty(), "carrying nothing: nothing shows");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void theCargoPayloadReadsBackAsWritten(GameTestHelper h) {
        CargoNet.Cargo sent = new CargoNet.Cargo(1234, List.of(new CargoNet.Load(Items.COBBLESTONE, 3), new CargoNet.Load(Items.CHEST, 0)));
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess());
        CargoNet.Cargo.CODEC.encode(buf, sent);
        CargoNet.Cargo back = CargoNet.Cargo.CODEC.decode(buf);
        h.assertValueEqual(back, sent, "the entity, the items and the buckets come back");
        h.assertValueEqual(buf.readableBytes(), 0, "and nothing is left over");
        RegistryFriendlyByteBuf empty = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess());
        CargoNet.Cargo.CODEC.encode(empty, new CargoNet.Cargo(7, List.of()));
        h.assertTrue(CargoNet.Cargo.CODEC.decode(empty).loads().isEmpty(), "an empty net (the net comes off) reads back empty");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void onlyAHappyGhastWearsTheBandOrTheNet(GameTestHelper h) {
        ServerPlayer boss = TestPlayers.at(h, "looks", FLOOR.east(3));
        Mob cow = h.spawn(EntityType.COW, FLOOR.above());
        ItemStack lanyard = new ItemStack(WorkRegistry.STAFF_LANYARD.get());
        boss.setItemInHand(InteractionHand.MAIN_HAND, lanyard);
        h.assertTrue(Workforce.useLanyard(boss, lanyard, cow), "setup: the cow is hired");
        Workforce.data(cow).carried.add(new ItemStack(Items.WHEAT, 5));
        h.assertTrue(WorkerLooks.colour(cow) >= 0, "the cow is on staff");
        h.assertFalse(CompanyLooks.wearsBand(cow, WorkerLooks.colour(cow)), "a cow on staff wears no hi-vis band");
        h.assertFalse(CompanyLooks.slingsNet(cow, WorkerLooks.colour(cow), true), "and slings no net");
        h.assertTrue(CargoNet.now(cow).isEmpty(), "and its carry is never sent as a net");
        h.getLevel().getServer().getPlayerList().remove(boss);
        h.succeed();
    }
}
