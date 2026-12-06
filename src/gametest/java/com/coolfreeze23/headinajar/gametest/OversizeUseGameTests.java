package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.machine.OversizeReach;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.4: a Use on the outline of a block that stands out past its cell (the Cerebral Array's jury box, three blocks by
 * three; the Employee Mount's cubicle, two tall) reaches the server as the client sends it, through vanilla's own
 * {@code handleUseItemOn} (mixin.OversizeUseMixin); a click off the outline, and any click on any other block, is
 * judged exactly as vanilla judges it. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class OversizeUseGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    /** A player standing at {@code at}, its join teleport answered (the server takes no Use while it waits for that). */
    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(1));
        p.setGameMode(GameType.SURVIVAL);
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(at));
        p.moveTo(v.x, v.y, v.z, 0, 0);
        return p;
    }

    private static int sequence;

    /** A Use with an empty hand landing at {@code at} (absolute) on the block at {@code pos} (absolute), as the client sends it. */
    private static void use(ServerPlayer p, BlockPos pos, Vec3 at, Direction face) {
        p.connection.handleUseItemOn(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND, new BlockHitResult(at, face, pos, false), ++sequence));
    }

    /** Uses there and says whether a screen opened (closing it again). */
    private static boolean opens(ServerPlayer p, BlockPos pos, Vec3 at, Direction face) {
        use(p, pos, at, face);
        boolean open = p.containerMenu != p.inventoryMenu;
        if (open) p.closeContainer();
        return open;
    }

    /**
     * A Use with a cake there, by a fresh player standing at {@code stand}: the Board refuses cake while it sits (said,
     * so the server can be seen to have taken the click); the key said, or null when nothing reached the block.
     */
    private static String cake(GameTestHelper h, BlockPos stand, BlockPos pos, Vec3 at, Direction face) {
        ServerPlayer p = player(h, stand);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CAKE));
        use(p, pos, at, face);
        String said = Refusals.lastDelivered(p);
        h.getLevel().getServer().getPlayerList().remove(p);
        return said;
    }

    private static void said(GameTestHelper h, String said, String expected, String what) {
        h.assertTrue(java.util.Objects.equals(said, expected), what + ": said " + said + ", expected " + expected);
    }

    @GameTest(template = "platform")
    public static void aUseAnywhereOnTheJuryBoxReachesTheBoard(GameTestHelper h) {
        h.setBlock(FLOOR, ModRegistry.CEREBRAL_ARRAY.get());
        h.setBlock(FLOOR.above(), ModRegistry.MACHINE_TOP.get());
        Mob mob = EntityType.ZOMBIE.create(h.getLevel());
        ((CerebralArrayBlockEntity) h.getBlockEntity(FLOOR)).items().setStackInSlot(0, JarredHeadItem.of(mob));
        mob.discard();
        BlockPos core = h.absolutePos(FLOOR), top = core.above(), front = FLOOR.north(3);
        Vec3 c = Vec3.atCenterOf(core);
        h.assertTrue(OversizeReach.box(h.getLevel(), core, null) != null, "the Array's box is not taken as standing out of its cell");
        String board = "staff.board_cake";
        said(h, cake(h, front, core, c.add(0.3, -0.3, -1.5), Direction.NORTH), board, "a Use on the front jury row");
        said(h, cake(h, front, core, c.add(1.3, -0.2, -1.5), Direction.NORTH), board, "a Use on the front row's corner");
        said(h, cake(h, FLOOR.west(3), core, c.add(-1.5, -0.1, 0.4), Direction.WEST), board, "a Use on the box's west side");
        said(h, cake(h, FLOOR.south(3), core, c.add(0.2, -0.1, 1.5), Direction.SOUTH), board, "a Use on the box's back");
        // the back tier, on the upper cell's outline, more than a block above that cell's centre
        said(h, cake(h, front, top, Vec3.atLowerCornerOf(top).add(0.2, 1.6, 1.0), Direction.NORTH), board, "a Use on the back tier");
        // still from the gavel desk, as before
        said(h, cake(h, front, top, Vec3.atLowerCornerOf(top).add(0.5, 0.5, 0.0), Direction.NORTH), board, "a Use on the gavel desk");
        // off the outline: not taken
        said(h, cake(h, front, core, c.add(0, 0, -2.6), Direction.NORTH), null, "a Use a block in front of the box");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void aUseOnTheCubicleTopReachesTheMount(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.north(3));
        h.setBlock(FLOOR, ModRegistry.EMPLOYEE_MOUNT.get());
        BlockPos mount = h.absolutePos(FLOOR);
        h.assertTrue(OversizeReach.box(h.getLevel(), mount, p) != null, "the Mount's cubicle is not taken as standing out of its cell");
        // the lamp's post, 1.25 above the cell's centre: with an empty hand the Mount says it takes villagers only
        use(p, mount, Vec3.atLowerCornerOf(mount).add(0.5, 1.75, 0.375), Direction.NORTH);
        h.assertValueEqual(Refusals.lastDelivered(p), "mount.needs_villager", "what the Mount said to a Use on its cubicle's top");
        SawTableGameTests.done(h, p);
    }

    @GameTest(template = "platform")
    public static void everyOtherBlockIsJudgedAsVanillaJudgesIt(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.north(3));
        BlockPos table = h.absolutePos(FLOOR.west(2));
        h.setBlock(FLOOR.west(2), Blocks.CRAFTING_TABLE);
        Vec3 c = Vec3.atCenterOf(table);
        h.assertTrue(OversizeReach.box(h.getLevel(), table, p) == null, "a crafting table is taken as one of ours");
        h.assertFalse(opens(p, table, c.add(0, 0, -1.4), Direction.NORTH), "vanilla's limit was loosened for a crafting table");
        h.assertTrue(opens(p, table, c.add(0, 0, -0.5), Direction.NORTH), "a plain Use on a crafting table opened nothing (the test's packets do not arrive)");
        // the mod's blocks that keep inside half a block of their cell are left to vanilla's check too
        h.setBlock(FLOOR.east(2), ModRegistry.TURRET_PEDESTAL.get());
        h.assertTrue(OversizeReach.box(h.getLevel(), h.absolutePos(FLOOR.east(2)), p) == null, "the Turret Pedestal is taken as standing out of its cell");
        h.setBlock(FLOOR.east(4), ModRegistry.JARRED_HEAD_BLOCK.get());
        h.assertTrue(OversizeReach.box(h.getLevel(), h.absolutePos(FLOOR.east(4)), p) == null, "a jarred head's block is taken as standing out of its cell");
        SawTableGameTests.done(h, p);
    }

    /** Stands {@code p} with its eye at {@code eye} (absolute) looking at {@code target}; what its crosshair finds. */
    private static HitResult look(ServerPlayer p, Vec3 eye, Vec3 target) {
        Vec3 d = target.subtract(eye);
        float pitch = (float) Math.toDegrees(Math.atan2(-d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        p.moveTo(eye.x, eye.y - p.getEyeHeight(), eye.z, yaw, pitch);
        p.setYHeadRot(yaw);   // a living thing looks where its head turns
        p.yHeadRotO = yaw;
        return p.pick(p.blockInteractionRange(), 1.0F, false);
    }

    /** What vanilla's own walk finds along the same line (the mixin is not on {@code Level.clip} itself). */
    private static BlockHitResult vanilla(GameTestHelper h, ServerPlayer p, Vec3 eye, Vec3 target) {
        Vec3 to = eye.add(target.subtract(eye).normalize().scale(p.blockInteractionRange()));
        return h.getLevel().clip(new ClipContext(eye, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
    }

    private static void found(GameTestHelper h, HitResult hit, BlockPos expected, String what) {
        BlockPos got = hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK ? b.getBlockPos() : null;
        h.assertTrue(expected.equals(got), what + ": the crosshair found " + got + ", expected " + expected);
    }

    @GameTest(template = "platform")
    public static void theCrosshairFindsTheJuryBoxAndTheCubicle(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.north(3));
        h.setBlock(FLOOR, ModRegistry.CEREBRAL_ARRAY.get());
        h.setBlock(FLOOR.above(), ModRegistry.MACHINE_TOP.get());
        BlockPos core = h.absolutePos(FLOOR), corner = core;
        // the front jury row, low, looked at from three blocks out: the line dips into the floor's cell before the Array's
        Vec3 row = Vec3.atLowerCornerOf(corner).add(0.8, 0.2, -1.0), eye = Vec3.atLowerCornerOf(corner).add(0.8, 1.62, -4.0);
        BlockHitResult before = vanilla(h, p, eye, row);
        h.assertTrue(before.getType() == HitResult.Type.BLOCK && !before.getBlockPos().equals(core),
                "the test's line does not go over the floor first (vanilla found " + before.getBlockPos() + ")");
        found(h, look(p, eye, row), core, "a look at the front jury row over the floor");
        // the box's west side, low, from the west
        found(h, look(p, Vec3.atLowerCornerOf(corner).add(-3.0, 1.62, 0.4), Vec3.atLowerCornerOf(corner).add(-1.0, 0.1, 0.4)), core, "a look at the box's west side");
        // the Mount's cubicle, upper, from the side: the line never crosses the Mount's own cell
        BlockPos at = FLOOR.south(4);
        h.setBlock(at, ModRegistry.EMPLOYEE_MOUNT.get());
        BlockPos mount = h.absolutePos(at);
        Vec3 side = Vec3.atLowerCornerOf(mount).add(0.07, 1.6, 0.7);
        found(h, look(p, side.add(-2.0, 0, 0), side), mount, "a look at the cubicle's upper west side");
        // a look at nothing of ours is vanilla's: the floor in the open
        BlockPos floor = h.absolutePos(FLOOR.west(4).below());
        found(h, look(p, Vec3.atLowerCornerOf(floor).add(0.5, 2.62, -1.5), Vec3.atLowerCornerOf(floor).add(0.5, 1.0, 0.5)), floor, "a look at the floor");
        SawTableGameTests.done(h, p);
    }

    /**
     * A fresh player standing at {@code stand} places {@code item} by a Use on the top of the block at {@code under}
     * (helper), as the client sends it; what it was told (null for nothing).
     */
    private static String place(GameTestHelper h, BlockPos stand, net.minecraft.world.item.Item item, BlockPos under) {
        ServerPlayer p = player(h, stand);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        BlockPos at = h.absolutePos(under);
        use(p, at, Vec3.atLowerCornerOf(at).add(0.5, 1.0, 0.5), Direction.UP);
        String said = Refusals.lastDelivered(p);
        h.getLevel().getServer().getPlayerList().remove(p);
        return said;
    }

    private static void standing(GameTestHelper h, BlockPos at, net.minecraft.world.level.block.Block block, String what) {
        h.assertTrue(h.getBlockState(at).is(block), what + ": " + h.getBlockState(at) + " stands there");
    }

    private static void array(GameTestHelper h, BlockPos at) {
        h.setBlock(at, ModRegistry.CEREBRAL_ARRAY.get());
        h.setBlock(at.above(), ModRegistry.MACHINE_TOP.get());
    }

    @GameTest(template = "platform")
    public static void aNewArrayKeepsOutOfAnotherArraysBox(GameTestHelper h) {
        array(h, FLOOR);
        BlockPos stand = FLOOR.west(4).north(2);
        // two rows out, its back row would sit on the old one's front row, where only air is
        said(h, place(h, stand, ModRegistry.CEREBRAL_ARRAY.get().asItem(), FLOOR.north(2).below()), "array.no_room", "an Array into another's front row");
        standing(h, FLOOR.north(2), Blocks.AIR, "the refused Array");
        standing(h, FLOOR, ModRegistry.CEREBRAL_ARRAY.get(), "the old Array");
        // three rows out, the boxes only touch
        said(h, place(h, stand, ModRegistry.CEREBRAL_ARRAY.get().asItem(), FLOOR.north(3).below()), null, "an Array box to box with another");
        standing(h, FLOOR.north(3), ModRegistry.CEREBRAL_ARRAY.get(), "the Array placed box to box");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void aNewMountKeepsOutOfAnArraysBox(GameTestHelper h) {
        array(h, FLOOR);
        BlockPos stand = FLOOR.east(4);
        said(h, place(h, stand, ModRegistry.EMPLOYEE_MOUNT.get().asItem(), FLOOR.east(1).below()), "machine.no_headroom", "a Mount inside an Array's box");
        standing(h, FLOOR.east(1), Blocks.AIR, "the refused Mount");
        said(h, place(h, stand, ModRegistry.EMPLOYEE_MOUNT.get().asItem(), FLOOR.east(2).below()), null, "a Mount beside an Array's box");
        standing(h, FLOOR.east(2), ModRegistry.EMPLOYEE_MOUNT.get(), "the Mount beside the box");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void aNewMountKeepsOutFromUnderAnArraysOverhang(GameTestHelper h) {
        // an Array on a block: its box starts a block up and hangs over the floor round that block
        h.setBlock(FLOOR, Blocks.STONE);
        array(h, FLOOR.above());
        said(h, place(h, FLOOR.north(4), ModRegistry.EMPLOYEE_MOUNT.get().asItem(), FLOOR.north(1).below()), "machine.no_headroom",
                "a Mount whose cubicle stands into the box overhead");
        standing(h, FLOOR.north(1), Blocks.AIR, "the refused Mount");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void aNewArrayKeepsOffAMountsCubicle(GameTestHelper h) {
        h.setBlock(FLOOR, ModRegistry.EMPLOYEE_MOUNT.get());
        h.setBlock(FLOOR.north(1), Blocks.STONE);
        // on the block in front: its 3x3 cells beside and over the Mount's are air, but the cubicle is drawn there
        said(h, place(h, FLOOR.north(4), ModRegistry.CEREBRAL_ARRAY.get().asItem(), FLOOR.north(1)), "array.no_room", "an Array over a Mount's cubicle");
        standing(h, FLOOR.north(1).above(), Blocks.AIR, "the refused Array");
        standing(h, FLOOR, ModRegistry.EMPLOYEE_MOUNT.get(), "the old Mount");
        h.succeed();
    }
}
