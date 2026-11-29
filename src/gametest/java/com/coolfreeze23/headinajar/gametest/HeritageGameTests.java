package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.heritage.Excavation;
import com.coolfreeze23.headinajar.heritage.Heritage;
import com.coolfreeze23.headinajar.item.MechaModuleItem;
import com.coolfreeze23.headinajar.mecha.Bulwark;
import com.coolfreeze23.headinajar.mecha.HopperNet;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.mecha.MechaModule;
import com.coolfreeze23.headinajar.module.ModuleEffects;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.module.Telekinesis;
import com.coolfreeze23.headinajar.network.Network;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * 0.8.2, the Heritage Department: the brushing hook (owner decision 1) and Heritage Protection (2.7). The delivery plan's
 * proof that no find is ever destroyed by a mecha is here: every tool over suspicious sand and suspicious gravel, the
 * find still in the block afterwards.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class HeritageGameTests {
    /** Brushing out a block filled from a table: the hook sees its find before it drops, and the site it came from. */
    @GameTest(template = "platform")
    public static void theBrushHookSeesTheFindAndItsSite(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        Digs.sand(h, at, "desert_well");
        List<Excavation.Find> seen = new CopyOnWriteArrayList<>();
        BlockPos abs = h.absolutePos(at);
        Consumer<Excavation.Find> w = f -> {
            if (f.pos().equals(abs)) seen.add(f);
        };
        Excavation.WATCHERS.add(w);
        Player p = h.makeMockPlayer(GameType.SURVIVAL);
        boolean done;
        try {
            done = Digs.brushOut(h, at, p);
        } finally {
            Excavation.WATCHERS.remove(w);
        }
        h.assertTrue(done, "brushing did not complete");
        h.assertTrue(seen.size() == 1, "the hook saw " + seen.size() + " brushings, not 1");
        h.assertTrue(seen.get(0).site() == Excavation.Site.DESERT_WELL, "site " + seen.get(0).site() + ", not the desert well");
        h.assertBlockPresent(Blocks.SAND, at);
        h.succeed();
    }

    /** The site outlives the first brush (when vanilla forgets its table) and a save of the block. */
    @GameTest(template = "platform")
    public static void theSiteIsKeptThroughASave(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        BrushableBlockEntity be = Digs.gravel(h, at, "trail_ruins_common");
        Player p = h.makeMockPlayer(GameType.SURVIVAL);
        be.brush(h.getLevel().getGameTime(), p, net.minecraft.core.Direction.UP);
        CompoundTag saved = be.saveWithoutMetadata(h.getLevel().registryAccess());
        h.assertFalse(saved.contains("LootTable"), "the first brush did not roll the table");
        h.assertTrue(saved.getString("headinajar_site").equals("minecraft:archaeology/trail_ruins_common"), "the site was not saved: " + saved);
        // a fresh block, loaded from that save, brushed out
        h.setBlock(at, Blocks.SUSPICIOUS_GRAVEL);
        BrushableBlockEntity again = (BrushableBlockEntity) h.getBlockEntity(at);
        again.loadWithComponents(saved, h.getLevel().registryAccess());
        List<Excavation.Find> seen = new CopyOnWriteArrayList<>();
        BlockPos abs = h.absolutePos(at);
        Consumer<Excavation.Find> w = f -> {
            if (f.pos().equals(abs)) seen.add(f);
        };
        Excavation.WATCHERS.add(w);
        try {
            Digs.brushOut(h, at, p);
        } finally {
            Excavation.WATCHERS.remove(w);
        }
        h.assertTrue(seen.size() == 1 && seen.get(0).site() == Excavation.Site.TRAIL_RUINS, "the loaded block did not know its site: " + seen);
        h.succeed();
    }

    /** An extra dropped through the hook lands beside the find, where vanilla drops it, and the find still drops. */
    @GameTest(template = "platform")
    public static void anExtraDropsBesideTheFind(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        Digs.sand(h, at, "desert_pyramid");
        BlockPos abs = h.absolutePos(at);
        Consumer<Excavation.Find> w = f -> {
            if (f.pos().equals(abs)) f.drop(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK));
        };
        Excavation.WATCHERS.add(w);
        try {
            Digs.brushOut(h, at, h.makeMockPlayer(GameType.SURVIVAL));
        } finally {
            Excavation.WATCHERS.remove(w);
        }
        List<ItemEntity> items = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs.above()).inflate(0.5));
        h.assertTrue(items.stream().anyMatch(i -> i.getItem().is(net.minecraft.world.item.Items.STICK)), "no extra beside the find");
        h.assertTrue(items.stream().anyMatch(i -> !i.getItem().is(net.minecraft.world.item.Items.STICK)), "the vanilla find did not drop");
        h.succeed();
    }

    // --- 2.7, Heritage Protection: the delivery plan's proof that no find is ever destroyed by a mecha ------------------

    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer pilot(GameTestHelper h, BlockPos at) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.spawnInvulnerableTime = 0;
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(at));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        return player;
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** A machine of {@code frame} with these modules (sliders at {@code slider}), a full battery, facing south. */
    private static MechaEntity mecha(GameTestHelper h, MechaFrame frame, BlockPos at, UUID owner, int slider, MechaModule... mods) {
        MechaEntity m = h.spawn(ModRegistry.mechaType(frame), at);
        List<ItemStack> slots = new ArrayList<>();
        for (int i = 0; i < m.frame().totalSlots(); i++) slots.add(ItemStack.EMPTY);
        java.util.Set<Integer> used = new java.util.HashSet<>();
        for (MechaModule mod : mods) {
            int i = m.frame().firstIndex(mod.slot);
            while (used.contains(i)) i++;
            used.add(i);
            ItemStack stack = new ItemStack(ModRegistry.mechaModule(mod));
            MechaModuleItem.setSlider(stack, slider);
            slots.set(i, stack);
        }
        m.setModules(slots);
        m.setOwner(owner);
        m.setBattery(m.batteryCapacity());
        m.setYRot(0);
        m.setYBodyRot(0);
        m.yBodyRotO = 0;
        return m;
    }

    /** The player, as a jar, climbs in by a real click on the machine. */
    private static void board(GameTestHelper h, ServerPlayer p, MechaEntity m) {
        if (FormActions.state(p).form() == Form.BODY) FormActions.detach(p, 3);
        p.interactOn(m, InteractionHand.MAIN_HAND);
        h.assertTrue(p.getVehicle() == m && FormActions.state(p).form() == Form.PILOT, "the click did not board: " + FormActions.state(p).form());
        m.setOnGround(true);
        p.setYRot(0);
        p.setXRot(0);
    }

    /**
     * A 3x3 patch of the floor three blocks ahead of {@code at}: plain sand in the middle, suspicious sand and gravel
     * round it (each filled from a table), on bedrock so nothing under them is dug away. Returns the ring.
     */
    private static List<BlockPos> patch(GameTestHelper h, BlockPos at) {
        BlockPos c = at.south(3).below();
        List<BlockPos> ring = new ArrayList<>();
        int n = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos p = c.offset(dx, 0, dz);
                h.setBlock(p.below(), Blocks.BEDROCK);
                if (dx == 0 && dz == 0) {
                    h.setBlock(p, Blocks.SAND);
                    continue;
                }
                if (n++ % 2 == 0) Digs.sand(h, p, "desert_pyramid");
                else Digs.gravel(h, p, "trail_ruins_common");
                ring.add(p);
            }
        }
        return ring;
    }

    private static void lookAt(GameTestHelper h, ServerPlayer p, BlockPos rel) {
        p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(h.absolutePos(rel)).add(0, 0.5, 0));
    }

    private static boolean said(ServerPlayer p, String reason) {
        return Refusals.delivered(p).contains(reason);
    }

    private static void allIntact(GameTestHelper h, List<BlockPos> finds, String what) {
        for (BlockPos f : finds) {
            h.assertTrue(Digs.intact(h, f), what + ": the find at " + f + " was destroyed (" + h.getBlockState(f) + ")");
        }
    }

    /** The Scoop's 3x3 sweep digs the sand and leaves every suspicious block round it, find and all. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theScoopSkipsSuspiciousSandAndGravel(GameTestHelper h) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), 50, MechaModule.HYDRAULIC_LEGS, MechaModule.EXCAVATOR_SCOOP);
        board(h, p, m);
        List<BlockPos> ring = patch(h, at);
        BlockPos middle = at.south(3).below();
        h.runAfterDelay(2, () -> {
            lookAt(h, p, middle);
            Network.arms(p, 1);
        });
        h.runAfterDelay(14, () -> Network.arms(p, 0));
        h.runAfterDelay(18, () -> {
            h.assertTrue(h.getBlockState(middle).isAir(), "the scoop did not dig the plain sand: " + h.getBlockState(middle));
            allIntact(h, ring, "the Scoop");
            h.assertFalse(said(p, "mecha.arm.protected"), "a skipped find was called protected ground");
            done(h, p);
        });
    }

    /** The Drill's 3x3 head (torque 50 or more) breaks the sand and goes round the suspicious blocks in its square. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theDrillsSquareSkipsSuspiciousSandAndGravel(GameTestHelper h) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), 80, MechaModule.HYDRAULIC_LEGS, MechaModule.DRILL);
        board(h, p, m);
        List<BlockPos> ring = patch(h, at);
        BlockPos middle = at.south(3).below();
        h.runAfterDelay(2, () -> {
            lookAt(h, p, middle);
            Network.arms(p, 1);
        });
        h.runAfterDelay(24, () -> Network.arms(p, 0));
        h.runAfterDelay(28, () -> {
            h.assertTrue(h.getBlockState(middle).isAir(), "the drill did not break the plain sand: " + h.getBlockState(middle));
            allIntact(h, ring, "the Drill's 3x3 head");
            done(h, p);
        });
    }

    /** The Drill aimed straight at a find (at either torque) refuses, and the find stays in the block. */
    private static void drillAimedAt(GameTestHelper h, Block block, int torque) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), torque, MechaModule.HYDRAULIC_LEGS, MechaModule.DRILL);
        board(h, p, m);
        BlockPos find = at.south(3).below();
        h.setBlock(find.below(), Blocks.BEDROCK);
        Digs.site(h, find, block, block == Blocks.SUSPICIOUS_SAND ? "desert_well" : "trail_ruins_rare");
        h.runAfterDelay(2, () -> {
            lookAt(h, p, find);
            Network.arms(p, 1);
        });
        h.runAfterDelay(40, () -> Network.arms(p, 0));
        h.runAfterDelay(44, () -> {
            h.assertTrue(Digs.intact(h, find), "the aimed drill destroyed the find: " + h.getBlockState(find));
            h.assertTrue(said(p, Heritage.FIND), "the aimed drill did not refuse: " + Refusals.delivered(p));
            done(h, p);
        });
    }

    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theDrillAimedAtSuspiciousSandRefuses(GameTestHelper h) {
        drillAimedAt(h, Blocks.SUSPICIOUS_SAND, 20);
    }

    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theDrillAimedAtSuspiciousGravelRefuses(GameTestHelper h) {
        drillAimedAt(h, Blocks.SUSPICIOUS_GRAVEL, 80);
    }

    /** The Tractor Beam will not take a find out of the ground. */
    private static void beamAt(GameTestHelper h, Block block) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), 50, MechaModule.HYDRAULIC_LEGS, MechaModule.TRACTOR_BEAM);
        board(h, p, m);
        BlockPos find = at.south(4);
        Digs.site(h, find, block, block == Blocks.SUSPICIOUS_SAND ? "ocean_ruin_warm" : "ocean_ruin_cold");
        h.runAfterDelay(2, () -> {
            lookAt(h, p, find);
            Network.arms(p, 1);
        });
        h.runAfterDelay(8, () -> Network.arms(p, 0));
        h.runAfterDelay(12, () -> {
            h.assertTrue(m.beamHeld(0) == -1, "the beam holds something");
            h.assertTrue(Digs.intact(h, find), "the beam took the find: " + h.getBlockState(find));
            h.assertTrue(said(p, Heritage.EVIDENCE), "the beam did not refuse: " + Refusals.delivered(p));
            done(h, p);
        });
    }

    @GameTest(template = "platform", timeoutTicks = 40)
    public static void theTractorBeamRefusesSuspiciousSand(GameTestHelper h) {
        beamAt(h, Blocks.SUSPICIOUS_SAND);
    }

    @GameTest(template = "platform", timeoutTicks = 40)
    public static void theTractorBeamRefusesSuspiciousGravel(GameTestHelper h) {
        beamAt(h, Blocks.SUSPICIOUS_GRAVEL);
    }

    /** The Bulwark's fists close on air over a find: the refused grab, and the find stays put. */
    private static void bulwarkAt(GameTestHelper h, Block block) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.BULWARK, at, p.getUUID(), 50, MechaModule.HYDRAULIC_LEGS);
        board(h, p, m);
        BlockPos find = at.south(2);
        Digs.site(h, find, block, block == Blocks.SUSPICIOUS_SAND ? "desert_pyramid" : "trail_ruins_common");
        h.runAfterDelay(2, () -> {
            HopperNet.drive(p, true);
            HopperNet.drive(p, false);
        });
        h.runAfterDelay(2 + Bulwark.GRAB_CLOSE + 4, () -> {
            h.assertTrue(m.heldId() == -1, "the Bulwark holds something: " + h.getLevel().getEntity(m.heldId()));
            h.assertTrue(Digs.intact(h, find), "the Bulwark lifted the find: " + h.getBlockState(find));
            h.assertTrue(said(p, Heritage.EVIDENCE), "the Bulwark did not refuse: " + Refusals.delivered(p));
            done(h, p);
        });
    }

    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theBulwarkRefusesToLiftSuspiciousSand(GameTestHelper h) {
        bulwarkAt(h, Blocks.SUSPICIOUS_SAND);
    }

    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theBulwarkRefusesToLiftSuspiciousGravel(GameTestHelper h) {
        bulwarkAt(h, Blocks.SUSPICIOUS_GRAVEL);
    }

    /** A bare jar's Telekinesis will not lift a find (a lifted block keeps no block entity: its find would be lost). */
    private static void telekinesisAt(GameTestHelper h, Block block) {
        ServerPlayer p = pilot(h, FLOOR);
        BlockPos find = FLOOR.east(2).south(3);
        Digs.site(h, find, block, block == Blocks.SUSPICIOUS_SAND ? "desert_well" : "trail_ruins_rare");
        FormActions.detach(p, 3);
        FormActions.state(p).setModule(0, new ItemStack(ModRegistry.module(ModuleType.TELEKINESIS)));
        ModuleEffects.apply(p, FormActions.state(p));
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east(2)));
        p.moveTo(v.x, v.y, v.z, 0, 0);
        var held = Telekinesis.grab(p, FormActions.state(p));
        h.assertTrue(held == null, "Telekinesis lifted " + held);
        h.assertTrue(Digs.intact(h, find), "Telekinesis took the find: " + h.getBlockState(find));
        h.assertTrue(said(p, Heritage.EVIDENCE), "Telekinesis did not refuse: " + Refusals.delivered(p));
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void telekinesisRefusesSuspiciousSand(GameTestHelper h) {
        telekinesisAt(h, Blocks.SUSPICIOUS_SAND);
    }

    @GameTest(template = "platform")
    public static void telekinesisRefusesSuspiciousGravel(GameTestHelper h) {
        telekinesisAt(h, Blocks.SUSPICIOUS_GRAVEL);
    }

    // --- the ground under a find (client pass): undermined, a find falls and is lost, so it stands too ----------------

    /**
     * A 3x3 patch of plain sand on bedrock three blocks ahead, with a find standing two high on its south-east corner
     * (sand, then the find on top). Returns {corner, the sand between, the find}.
     */
    private static BlockPos[] column(GameTestHelper h, BlockPos at) {
        BlockPos c = at.south(3).below();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                h.setBlock(c.offset(dx, -1, dz), Blocks.BEDROCK);
                h.setBlock(c.offset(dx, 0, dz), Blocks.SAND);
            }
        }
        BlockPos corner = c.offset(1, 0, 1);
        h.setBlock(corner.above(), Blocks.SAND);
        Digs.sand(h, corner.above(2), "desert_well");
        return new BlockPos[]{corner, corner.above(), corner.above(2)};
    }

    private static void sweepUnderAFind(GameTestHelper h, MechaModule tool, int slider) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), slider, MechaModule.HYDRAULIC_LEGS, tool);
        board(h, p, m);
        BlockPos[] col = column(h, at);
        BlockPos middle = at.south(3).below();
        h.runAfterDelay(2, () -> {
            lookAt(h, p, middle);
            Network.arms(p, 1);
        });
        h.runAfterDelay(24, () -> Network.arms(p, 0));
        h.runAfterDelay(30, () -> {
            h.assertTrue(h.getBlockState(middle).isAir(), tool + " did not dig the plain sand: " + h.getBlockState(middle));
            h.assertBlockPresent(Blocks.SAND, col[0]);
            h.assertBlockPresent(Blocks.SAND, col[1]);
            h.assertTrue(Digs.intact(h, col[2]), tool + " undermined the find: " + h.getBlockState(col[2]));
            h.assertFalse(said(p, "mecha.arm.protected"), "the ground under a find was called protected ground");
            done(h, p);
        });
    }

    /** The Scoop's sweep leaves standing the sand a find rests on, through the sand between them. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theScoopLeavesTheGroundUnderAFind(GameTestHelper h) {
        sweepUnderAFind(h, MechaModule.EXCAVATOR_SCOOP, 50);
    }

    /** So does the Drill's 3x3 head. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theDrillsSquareLeavesTheGroundUnderAFind(GameTestHelper h) {
        sweepUnderAFind(h, MechaModule.DRILL, 80);
    }

    /**
     * A block of sand at {@code at} (on bedrock) with a find on top, and the player's look on the sand's north face
     * (from the north, so the line of sight passes in front of the find). Returns {the sand, the find}.
     */
    private static BlockPos[] ledge(GameTestHelper h, ServerPlayer p, BlockPos at) {
        h.setBlock(at.below(), Blocks.BEDROCK);
        h.setBlock(at, Blocks.SAND);
        Digs.sand(h, at.above(), "desert_pyramid");
        BlockPos abs = h.absolutePos(at);
        p.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(abs.getX() + 0.5, abs.getY() + 0.5, abs.getZ() + 0.02));
        return new BlockPos[]{at, at.above()};
    }

    /** The Drill's single bit aimed at the ground a find rests on refuses, and both stay. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void theDrillAimedUnderAFindRefuses(GameTestHelper h) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), 20, MechaModule.HYDRAULIC_LEGS, MechaModule.DRILL);
        board(h, p, m);
        BlockPos[][] spot = new BlockPos[1][];
        h.runAfterDelay(2, () -> {
            spot[0] = ledge(h, p, at.south(3));
            Network.arms(p, 1);
        });
        h.runAfterDelay(40, () -> Network.arms(p, 0));
        h.runAfterDelay(44, () -> {
            h.assertBlockPresent(Blocks.SAND, spot[0][0]);
            h.assertTrue(Digs.intact(h, spot[0][1]), "the find fell: " + h.getBlockState(spot[0][1]));
            h.assertTrue(said(p, Heritage.HOLDING), "the drill did not refuse: " + Refusals.delivered(p));
            done(h, p);
        });
    }

    /** The Tractor Beam will not lift the ground a find rests on. */
    @GameTest(template = "platform", timeoutTicks = 40)
    public static void theTractorBeamWillNotLiftTheGroundUnderAFind(GameTestHelper h) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), 50, MechaModule.HYDRAULIC_LEGS, MechaModule.TRACTOR_BEAM);
        board(h, p, m);
        BlockPos[][] spot = new BlockPos[1][];
        h.runAfterDelay(2, () -> {
            spot[0] = ledge(h, p, at.south(4));
            Network.arms(p, 1);
        });
        h.runAfterDelay(8, () -> Network.arms(p, 0));
        h.runAfterDelay(12, () -> {
            h.assertTrue(m.beamHeld(0) == -1, "the beam holds something");
            h.assertBlockPresent(Blocks.SAND, spot[0][0]);
            h.assertTrue(Digs.intact(h, spot[0][1]), "the find fell: " + h.getBlockState(spot[0][1]));
            h.assertTrue(said(p, Heritage.HOLDING), "the beam did not refuse: " + Refusals.delivered(p));
            done(h, p);
        });
    }

    /** A jar's Telekinesis will not lift the ground a find rests on. */
    @GameTest(template = "platform")
    public static void telekinesisWillNotLiftTheGroundUnderAFind(GameTestHelper h) {
        ServerPlayer p = pilot(h, FLOOR);
        FormActions.detach(p, 3);
        FormActions.state(p).setModule(0, new ItemStack(ModRegistry.module(ModuleType.TELEKINESIS)));
        ModuleEffects.apply(p, FormActions.state(p));
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east(2)));
        p.moveTo(v.x, v.y, v.z, 0, 0);
        BlockPos[] spot = ledge(h, p, FLOOR.east(2).south(3));
        p.setYRot(0);
        p.setXRot(0);
        var held = Telekinesis.grab(p, FormActions.state(p));
        h.assertTrue(held == null, "Telekinesis lifted " + held);
        h.assertBlockPresent(Blocks.SAND, spot[0]);
        h.assertTrue(Digs.intact(h, spot[1]), "the find fell: " + h.getBlockState(spot[1]));
        h.assertTrue(said(p, Heritage.HOLDING), "Telekinesis did not refuse: " + Refusals.delivered(p));
        done(h, p);
    }

    /**
     * A wall of sand three high two blocks ahead, standing on a sand base that runs a block nearer, with a find on top of
     * each of its three columns. The tool digs the wall from beside (the middle block's face) and then the base from
     * above (the layer under the wall): every find, and the sand under each, still there. Returns the finds.
     */
    private static void wallFromBesideAndBelow(GameTestHelper h, MechaModule tool, int slider) {
        BlockPos at = FLOOR.east(3);
        ServerPlayer p = pilot(h, FLOOR);
        MechaEntity m = mecha(h, MechaFrame.HOPPER, at, p.getUUID(), slider, MechaModule.HYDRAULIC_LEGS, tool);
        board(h, p, m);
        List<BlockPos> finds = new ArrayList<>(), ground = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            BlockPos col = at.south(2).east(dx);
            h.setBlock(col.below(2), Blocks.BEDROCK);
            h.setBlock(col.below(), Blocks.SAND);
            h.setBlock(col, Blocks.SAND);
            h.setBlock(col.above(), Blocks.SAND);
            if (dx == 0) Digs.gravel(h, col.above(2), "trail_ruins_common");
            else Digs.sand(h, col.above(2), "desert_well");
            finds.add(col.above(2));
            ground.add(col.below());
            ground.add(col);
            ground.add(col.above());
            BlockPos near = at.south().east(dx);
            h.setBlock(near.below(2), Blocks.BEDROCK);
            h.setBlock(near.below(), Blocks.SAND);
            h.setBlock(at.east(dx).below(), Blocks.BEDROCK);
        }
        BlockPos wall = at.south(2).above(), base = at.south().below();
        h.runAfterDelay(2, () -> {
            p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(h.absolutePos(wall)).add(0, 0, -0.49));
            Network.arms(p, 1);
        });
        h.runAfterDelay(26, () -> Network.arms(p, 0));
        h.runAfterDelay(30, () -> {
            p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(h.absolutePos(base)).add(0, 0.49, 0));
            Network.arms(p, 1);
        });
        h.runAfterDelay(54, () -> Network.arms(p, 0));
        h.runAfterDelay(70, () -> {
            h.assertTrue(h.getBlockState(base).isAir(), tool + " did not dig the base in front of the wall: " + h.getBlockState(base));
            allIntact(h, finds, tool + " from beside and below");
            for (BlockPos g : ground) h.assertBlockPresent(Blocks.SAND, g);
            h.assertFalse(said(p, "mecha.arm.protected"), "the ground under a find was called protected ground");
            done(h, p);
        });
    }

    /** The Scoop dug against a wall of finds from beside and below: nothing falls, every find stays in its block. */
    @GameTest(template = "platform", timeoutTicks = 100)
    public static void theScoopFromBesideAndBelowLeavesEveryFind(GameTestHelper h) {
        wallFromBesideAndBelow(h, MechaModule.EXCAVATOR_SCOOP, 50);
    }

    /** The same for the Drill's 3x3 head. */
    @GameTest(template = "platform", timeoutTicks = 100)
    public static void theDrillFromBesideAndBelowLeavesEveryFind(GameTestHelper h) {
        wallFromBesideAndBelow(h, MechaModule.DRILL, 80);
    }

    /**
     * Mirror Image's double vision lays the picture over itself; it must not turn it upside down. Vanilla's "invert"
     * vertex program flips the picture's Y, so the program must not use it (the client's view, read from the mod's
     * own resources).
     */
    @GameTest(template = "platform")
    public static void doubleVisionDoesNotTurnThePictureOver(GameTestHelper h) {
        String json;
        try {
            var path = net.neoforged.fml.ModList.get().getModFileById(HeadInAJar.MOD_ID).getFile()
                    .findResource("assets", HeadInAJar.MOD_ID, "shaders", "program", "double_vision.json");
            json = java.nio.file.Files.readString(path);
        } catch (Exception e) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("double_vision.json unreadable: " + e);
        }
        var vertex = com.google.gson.JsonParser.parseString(json).getAsJsonObject().get("vertex").getAsString();
        h.assertTrue(!vertex.endsWith("invert"), "the double vision uses the flipping vertex program: " + vertex);
        h.assertTrue(vertex.endsWith("blit"), "the double vision's vertex program is " + vertex + ", not blit");
        h.succeed();
    }
}
