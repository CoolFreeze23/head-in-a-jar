package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.clarity.Expedition;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.machine.TallMachine;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class RemoteShiftGameTests {
    private static final BlockPos HOME = new BlockPos(4, 2, 4);
    // Diagonal in the 32-block test room. Within Mk I range, but over 32 horizontal blocks away.
    private static final BlockPos BASE = new BlockPos(4, 6, 4);
    private static final BlockPos FAR = new BlockPos(28, 6, 28);

    private static void readers(GameTestHelper h) {
        TallMachine.ensureTop(h.getLevel(), h.absolutePos(HOME));
        // The bottom comparator reads directly. The top one looks through one solid block.
        h.setBlock(HOME.east().below(), Blocks.STONE);
        h.setBlock(HOME.east(), Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, Direction.WEST));
        h.setBlock(HOME.west().above(), Blocks.STONE);
        h.setBlock(HOME.west(2), Blocks.STONE);
        h.setBlock(HOME.west(2).above(), Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, Direction.EAST));
    }

    private static void assertReaders(GameTestHelper h, int expected) {
        for (BlockPos at : new BlockPos[]{HOME.east(), HOME.west(2).above()}) {
            var reader = (ComparatorBlockEntity) h.getBlockEntity(at);
            h.assertValueEqual(reader.getOutputSignal(), expected, "Comparator at " + at);
        }
    }

    @GameTest(template = "platform", timeoutTicks = 60)
    public static void pileReportsTheSlotAndTheLastBurnToBothComparators(GameTestHelper h) {
        h.setBlock(HOME, ModRegistry.GALVANIC_PILE.get());
        readers(h);
        var pile = (GalvanicPileBlockEntity) h.getBlockEntity(HOME);
        var pipe = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(HOME), Direction.UP);
        h.assertTrue(pipe != null, "Missing fuel port");
        pile.energy().set(GalvanicPileBlockEntity.CAPACITY);
        pipe.insertItem(0, new ItemStack(Items.ROTTEN_FLESH, 64), true);
        h.assertValueEqual(pile.signal(), 0, "A simulated insertion or stored FE counted as fuel");
        pipe.insertItem(0, new ItemStack(Items.ROTTEN_FLESH, 32), false);
        h.runAfterDelay(5, () -> {
            assertReaders(h, 8);
            pipe.insertItem(0, new ItemStack(Items.ROTTEN_FLESH, 32), false);
        });
        h.runAfterDelay(10, () -> {
            assertReaders(h, 15);
            pile.fuel().extractItem(0, 63, false);
            pile.energy().extractEnergy(1, false);
        });
        h.runAfterDelay(15, () -> {
            assertReaders(h, 1);
            h.assertTrue(pile.fuel().getStackInSlot(0).isEmpty(), "Last piece is still in the hopper slot");
            h.assertValueEqual(pile.burning(), 3_999, "A one-FE gap consumed a whole tick of fuel");
            var registries = h.getLevel().registryAccess();
            var saved = pile.saveWithoutMetadata(registries);
            saved.putInt("Burning", 1);
            pile.loadWithComponents(saved, registries);
            h.assertValueEqual(pile.signal(), 1, "Reload lost the last burning FE");
            pile.energy().extractEnergy(1, false);
        });
        h.runAfterDelay(20, () -> {
            assertReaders(h, 0);
            pipe.insertItem(0, new ItemStack(Items.ROTTEN_FLESH, 64), false);
        });
        h.runAfterDelay(25, () -> {
            assertReaders(h, 15);
            h.setBlock(HOME, Blocks.AIR);
        });
        h.runAfterDelay(30, () -> {
            assertReaders(h, 0);
            h.succeed();
        });
    }

    private static LifeSupportCradleBlockEntity dock(GameTestHelper h, ServerPlayer player, BlockPos at) {
        h.setBlock(at, ModRegistry.CRADLE.get());
        var cradle = (LifeSupportCradleBlockEntity) h.getBlockEntity(at);
        h.assertTrue(FormActions.separate(player, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()),
                new ItemStack(ModRegistry.RELAY_GOGGLES.get()), new ItemStack(ModRegistry.COLLAR_CAM.get()),
                h.absoluteVec(Vec3.atBottomCenterOf(at)), cradle), "Head did not dock");
        return cradle;
    }

    @GameTest(template = "platform", timeoutTicks = 75)
    public static void cradleReportsOccupancyAndSuppliesIncludingRemoval(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, HOME.south(2));
        var cradle = dock(h, p, HOME);
        readers(h);
        var fluid = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(HOME), Direction.NORTH);
        h.assertTrue(fluid != null, "Missing saline port");
        var half = new FluidStack(ModFluids.SALINE.source.get(), 2_000);
        h.runAfterDelay(5, () -> {
            assertReaders(h, 1);
            cradle.energy().receiveEnergy(2_000, false);
            fluid.fill(half.copy(), IFluidHandler.FluidAction.SIMULATE);
        });
        h.runAfterDelay(10, () -> {
            assertReaders(h, 2);
            fluid.fill(half.copy(), IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(15, () -> {
            assertReaders(h, 9);
            fluid.fill(half.copy(), IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(20, () -> {
            assertReaders(h, 15);
            var registries = h.getLevel().registryAccess();
            cradle.loadWithComponents(cradle.saveWithoutMetadata(registries), registries);
            h.assertValueEqual(cradle.signal(), 15, "Reload lost the Cradle supply level");
            p.getInventory().add(new ItemStack(ModRegistry.HEAD_SATCHEL.get()));
            h.assertTrue(FormActions.undock(p, cradle), "Could not retrieve head");
        });
        h.runAfterDelay(25, () -> {
            assertReaders(h, 0);
            h.assertTrue(FormActions.dockCarried(p, cradle), "Could not return head");
        });
        h.runAfterDelay(30, () -> {
            assertReaders(h, 15);
            cradle.energy().set(0);
        });
        h.runAfterDelay(35, () -> {
            assertReaders(h, 1);
            h.setBlock(HOME, Blocks.AIR);
        });
        h.runAfterDelay(40, () -> {
            assertReaders(h, 0);
            SawTableGameTests.done(h, p);
        });
    }

    @GameTest(template = "platform")
    public static void therapyOccupiesTheSeatEvenWithoutAPlayerHead(GameTestHelper h) {
        h.setBlock(HOME, ModRegistry.CRADLE.get());
        var cradle = (LifeSupportCradleBlockEntity) h.getBlockEntity(HOME);
        cradle.energy().set(2_000);
        h.assertValueEqual(cradle.signal(), 0, "An empty powered seat is free");
        cradle.admitHead(new ItemStack(ModRegistry.JARRED_HEAD.get()), java.util.UUID.randomUUID(), "Test");
        h.assertValueEqual(cradle.signal(), 2, "The creature patient was not counted");
        cradle.therapy(0, 0, false);
        h.assertValueEqual(cradle.signal(), 0, "Discharge left an occupied seat");
        h.succeed();
    }

    private static void arrive(GameTestHelper h, ServerPlayer player, BlockPos at) {
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(at));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        player.tickCount += 10 - player.tickCount % 10;
        Expedition.returned(new PlayerTickEvent.Post(player));
    }

    private static boolean earned(ServerPlayer player) {
        var holder = player.server.getAdvancements().get(HeadInAJar.id("travel_expenses"));
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static ItemEntity mine(GameTestHelper h, ServerPlayer player, BlockPos at) {
        arrive(h, player, at);
        h.setBlock(at.east(), Blocks.COAL_ORE);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        BlockPos target = h.absolutePos(at.east());
        h.assertTrue(player.gameMode.destroyBlock(target), "Could not mine the coal ore");
        return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(target).inflate(0.25),
                item -> item.getItem().is(Items.COAL)).getFirst();
    }

    private static void collect(ItemEntity ore, ServerPlayer player) {
        ore.setNoPickUpDelay();
        ore.playerTouch(player);
    }

    @GameTest(template = "platform32")
    public static void travelExpensesNeedsARealPickupAndReturn(GameTestHelper h) {
        BlockPos near = BASE.south(2);
        ServerPlayer miner = SawTableGameTests.player(h, near), visitor = SawTableGameTests.player(h, FAR.south());
        dock(h, miner, BASE);
        collect(mine(h, miner, near), miner);
        arrive(h, miner, FAR);
        arrive(h, miner, near);
        h.assertFalse(earned(miner), "Walking with coal mined at home qualified");
        collect(mine(h, miner, FAR), visitor);
        arrive(h, miner, near);
        h.assertFalse(earned(miner) || earned(visitor), "Somebody else's pickup qualified");
        collect(mine(h, miner, FAR), miner);
        h.assertFalse(earned(miner), "The trip finished away from home");
        int coal = miner.getInventory().countItem(Items.COAL);
        h.assertTrue(coal >= 2, "Miner did not collect the coal");
        int before = miner.totalExperience;
        arrive(h, miner, near);
        h.assertTrue(earned(miner), "A valid expedition did not earn Travel Expenses");
        h.assertValueEqual(miner.totalExperience, before + 25, "Missing expedition reimbursement");
        h.assertValueEqual(miner.getInventory().countItem(Items.COAL), coal, "The company kept the sample");
        arrive(h, miner, near);
        h.assertValueEqual(miner.totalExperience, before + 25, "Standing at home collected a second reward");
        SawTableGameTests.done(h, miner, visitor);
    }

    @GameTest(template = "platform32")
    public static void redockingAndMissingSamplesDoNotQualifyButTheTripCanBeRetried(GameTestHelper h) {
        BlockPos near = BASE.south(2);
        ServerPlayer p = SawTableGameTests.player(h, near);
        var cradle = dock(h, p, BASE);
        collect(mine(h, p, FAR), p);
        p.getInventory().add(new ItemStack(ModRegistry.HEAD_SATCHEL.get()));
        h.assertTrue(FormActions.undock(p, cradle) && FormActions.dockCarried(p, cradle), "Setup could not redock the head");
        arrive(h, p, near);
        h.assertFalse(earned(p), "A new docking inherited the previous trip");
        collect(mine(h, p, FAR), p);
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            if (p.getInventory().getItem(i).is(Items.COAL)) p.getInventory().setItem(i, ItemStack.EMPTY);
        }
        arrive(h, p, near);
        h.assertFalse(earned(p), "Arriving without a sample earned the trip");
        collect(mine(h, p, FAR), p);
        arrive(h, p, near);
        h.assertTrue(earned(p), "An interrupted trip prevented retrying");
        SawTableGameTests.done(h, p);
    }
}
