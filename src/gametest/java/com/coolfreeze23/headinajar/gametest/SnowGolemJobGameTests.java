package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.AirFreight;
import com.coolfreeze23.headinajar.airship.ColdRoom;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.JobCardItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.staff.StaffTable;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * 0.8.3, the snow golem's jobs (with or without the supplier): a lanyarded snow golem on a Farming card drops 8
 * snowballs into its clock's Pay Drawer at dawn, before the wages (one on another card drops none); the Cold Room, its
 * head on a plinth, puts one snowball into a touching container at dawn (and one for its own pay), two where it snows, none where a snow golem
 * melts ("It is melting. Slowly. Professionally."). {@code platform32}: 32 x 10 x 32, the floor's top at helper y 5,
 * creatures at y 6.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class SnowGolemJobGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 4);

    private static ServerPlayer boss(GameTestHelper h) {
        return TestPlayers.at(h, "Cold", new BlockPos(1, 6, 1));
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner) {
        h.setBlock(CLOCK, WorkRegistry.TIME_CLOCK.get());
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(CLOCK);
        c.setOwner(owner);
        return c;
    }

    private static SnowGolem golem(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity c, BlockPos at, String job) {
        SnowGolem golem = h.spawn(EntityType.SNOW_GOLEM, at);
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), golem), "setup: hire: " + Refusals.lastDelivered(p));
        h.assertTrue(c.join(golem), "setup: the clock had no room");
        StaffFile f = Staff.of(golem);
        f.paidThrough = Staff.day(h.getLevel()) + 10;
        golem.setData(ModRegistry.STAFF, f);
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(Order.EMPTY.withClock(c.site()).withJob(job).withStops(List.of()).withAreas(List.of()), "Cold", 0));
        h.assertTrue(JobCardItem.give(p, card, golem), "setup: the card: " + Refusals.lastDelivered(p));
        Workforce.data(golem).state = WorkerData.State.OFF_SHIFT;
        return golem;
    }

    private static int snowballs(TimeClockBlockEntity c) {
        int n = 0;
        for (int i = 0; i < TimeClockBlockEntity.DRAWER; i++) if (c.drawer().getStackInSlot(i).is(Items.SNOWBALL)) n += c.drawer().getStackInSlot(i).getCount();
        return n;
    }

    /** On a Farming card it fills the drawer with 8 at dawn; a golem on Hauling makes none. */
    @GameTest(template = "platform32")
    public static void aSnowGolemOnAFarmingCardFillsThePayDrawer(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity c = clock(h, p);
        golem(h, p, c, new BlockPos(14, 6, 10), WorkTable.FARMING);
        h.assertValueEqual(AirFreight.golemsDawn(c, h.getLevel()), AirFreight.GOLEM_SNOWBALLS, "snowballs from a farming golem");
        h.assertValueEqual(snowballs(c), AirFreight.GOLEM_SNOWBALLS, "in the drawer");
        golem(h, p, c, new BlockPos(18, 6, 10), WorkTable.HAULING);
        h.assertValueEqual(AirFreight.golemsDawn(c, h.getLevel()), AirFreight.GOLEM_SNOWBALLS, "a hauling golem made snowballs");
        // the clock's own dawn runs it before the wages
        c.lastDawn = Staff.day(h.getLevel()) - 1;
        c.serverTick();
        h.assertValueEqual(snowballs(c), AirFreight.GOLEM_SNOWBALLS * 3, "the clock's dawn did not drop them");
        done(h, p);
    }

    /** The Cold Room's numbers: none where a snow golem melts, two where it snows, one elsewhere. */
    @GameTest(template = "platform32")
    public static void theColdRoomKnowsTheWeather(GameTestHelper h) {
        var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        BlockPos at = h.absolutePos(new BlockPos(16, 6, 16));
        Holder<Biome> desert = biomes.getHolderOrThrow(Biomes.DESERT), snowy = biomes.getHolderOrThrow(Biomes.SNOWY_PLAINS),
                plains = biomes.getHolderOrThrow(Biomes.PLAINS);
        h.assertValueEqual(ColdRoom.snowballs(desert, at), 0, "in a desert");
        h.assertValueEqual(ColdRoom.snowballs(snowy, at), 2, "on snowy plains");
        h.assertValueEqual(ColdRoom.snowballs(plains, at), 1, "on plains");
        h.succeed();
    }

    /** Fed, at dawn it files the day's snowball into the chest it touches, with its line. */
    @GameTest(template = "platform32")
    public static void theColdRoomFilesTheDaysSnowball(GameTestHelper h) {
        ServerPlayer p = boss(h);
        h.assertValueEqual(StaffTable.desk(EntityType.SNOW_GOLEM), "snow_golem", "its desk");
        BlockPos at = new BlockPos(16, 6, 16);
        Mob mob = h.spawn(EntityType.SNOW_GOLEM, new BlockPos(16, 6, 26));
        ((SnowGolem) mob).setPumpkin(false);
        ItemStack stack = JarredHeadItem.of(mob);
        mob.discard();
        h.setBlock(at, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity head = (JarredHeadBlockEntity) h.getBlockEntity(at);
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        head.load(data == null ? new CompoundTag() : data.copyTag());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModFluids.BROTH.bucket.get()));
        BlockPos abs = h.absolutePos(at);
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
        h.assertTrue(head.fed() && head.staff() != null && head.staff().staff(), "setup: the head was not fed");
        h.setBlock(at.east(), Blocks.CHEST);
        ChestBlockEntity chest = (ChestBlockEntity) h.getBlockEntity(at.east());
        int made = ColdRoom.snowballs(h.getLevel().getBiome(abs), abs);
        int want = made == 0 ? 0 : made + 1; // the day's, and one for its own next pay
        DeskJobs.dawn(h.getLevel(), abs, head, head.staff());
        int got = 0;
        for (int i = 0; i < chest.getContainerSize(); i++) if (chest.getItem(i).is(Items.SNOWBALL)) got += chest.getItem(i).getCount();
        h.assertValueEqual(got, want, "snowballs in the chest it touches");
        String line = made == 0 ? "snow_golem.melting" : made == 2 ? "snow_golem.two" : "snow_golem.snowball";
        h.assertTrue(DeskJobs.said().contains(abs.toShortString() + "|" + line), "its line " + line);
        done(h, p);
    }
}
