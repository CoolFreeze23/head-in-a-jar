package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.FormEvents;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.network.Network;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CarriedSwapGameTests {
    private static final BlockPos FEET = new BlockPos(7, 2, 7);

    private static ServerPlayer carry(GameTestHelper h, EntityDimensions size) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        Vec3 at = h.absoluteVec(Vec3.atBottomCenterOf(FEET));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        FormActions.state(p).setReduced(size == FormEvents.REDUCED_SIZE);
        var jar = size == FormEvents.COMPACT_SIZE ? ModRegistry.COMPACT_JAR.get() : ModRegistry.LIFE_SUPPORT_JAR.get();
        h.assertTrue(FormActions.separate(p, new ItemStack(jar), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
                new ItemStack(ModRegistry.COLLAR_CAM.get()), at.add(0, 0, 2), null), "separation failed");
        p.getInventory().setItem(9, new ItemStack(ModRegistry.HEAD_SATCHEL.get()));
        var head = HeadRegistry.get(p).head(p.getUUID());
        p.interactOn(h.getLevel().getEntity(head.entity()), InteractionHand.MAIN_HAND);
        h.assertTrue(FormActions.state(p).carryingHead() && FormEvents.jarSize(FormActions.state(p)) == size, "wrong head in satchel");
        return p;
    }

    private static void swap(ServerPlayer p) {
        Network.action(p, new Network.JarAction(Network.Action.SWAP));
    }

    private static HeadlessBody wake(GameTestHelper h, ServerPlayer p, boolean beside) {
        Vec3 before = p.position();
        swap(p);
        var state = FormActions.state(p);
        var records = HeadRegistry.get(p);
        var record = records.body(p.getUUID());
        h.assertTrue(state.form() == Form.JAR && !state.carryingHead() && !state.pendingSync(), "swap did not sync a free jar");
        h.assertTrue(record != null && !record.corpse() && record.entity().equals(state.body()), "wrong idle body record");
        var body = (HeadlessBody) h.getLevel().getEntity(record.entity());
        h.assertTrue(body != null && p.getUUID().equals(body.ownerId()) && before.equals(body.position())
                && record.spot().equals(HeadRegistry.Spot.of(body)), "idle body moved or changed owner");
        h.assertValueEqual(records.head(p.getUUID()), new HeadRegistry.Head(HeadRegistry.Where.PLAYER, HeadRegistry.Spot.of(p), null),
                "registered head location");
        h.assertTrue(p.getBbWidth() == FormEvents.jarSize(state).width() && p.getBbHeight() == FormEvents.jarSize(state).height(), "wrong jar size");
        if (beside) {
            h.assertFalse(p.getBoundingBox().intersects(body.getBoundingBox()), "jar overlaps the body");
            h.assertTrue(p.getY() == before.y && p.position().distanceTo(before) <= 1.5 && h.getLevel().noCollision(p), "unsafe landing");
        } else h.assertValueEqual(p.position(), before, "unsafe offset should fall back to the player's feet");
        return body;
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (var p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void carriedJarWakesBesideItsBodyAndSwapsBack(GameTestHelper h) {
        var p = carry(h, FormEvents.JAR_SIZE);
        p.setXRot(90);
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        var body = wake(h, p, true);
        h.assertTrue(p.getXRot() == 90 && p.getYRot() == 0, "swap changed the view");
        h.assertTrue(body.getItemBySlot(EquipmentSlot.FEET).is(Items.IRON_BOOTS) && p.getItemBySlot(EquipmentSlot.FEET).isEmpty(), "lost boots");
        h.assertTrue(h.getEntities(ModRegistry.HEAD_JAR.get()).isEmpty(), "a second head was spawned");
        Vec3 landing = p.position();
        swap(p);
        var registry = HeadRegistry.get(p);
        h.assertTrue(FormActions.state(p).form() == Form.LINKED && p.position().equals(body.position()) && body.isRemoved()
                && registry.body(p.getUUID()) == null && p.getItemBySlot(EquipmentSlot.FEET).is(Items.IRON_BOOTS), "failed to reclaim body");
        var left = registry.head(p.getUUID());
        h.assertTrue(left.where() == HeadRegistry.Where.ENTITY && left.spot().pos().equals(landing)
                && h.getLevel().getEntity(left.entity()) instanceof HeadJarEntity jar && p.getUUID().equals(jar.ownerId())
                && !jar.getBoundingBox().intersects(p.getBoundingBox()), "head not left at its landing");
        wake(h, p, true);
        h.assertTrue(p.position().equals(landing) && h.getEntities(ModRegistry.HEAD_JAR.get()).isEmpty(), "placed head moved or duplicated");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void diagonalSwapClearsBothBoxes(GameTestHelper h) {
        var p = carry(h, FormEvents.JAR_SIZE);
        p.setYRot(-45);
        var body = wake(h, p, true);
        h.assertTrue(p.getX() > body.getX() && p.getZ() > body.getZ(), "ignored clear diagonal");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void clearCornersBehindBarsAreUnreachable(GameTestHelper h) {
        var p = carry(h, FormEvents.JAR_SIZE);
        p.setYRot(-45);
        for (Direction d : Direction.Plane.HORIZONTAL) h.setBlock(FEET.relative(d), Blocks.IRON_BARS);
        wake(h, p, false);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void holesAndDangerousSurfacesLeaveTheJarAtItsFeet(GameTestHelper h) {
        var p = carry(h, FormEvents.JAR_SIZE);
        h.setBlock(FEET.north().below(), Blocks.AIR);
        h.setBlock(FEET.east().below(), Blocks.MAGMA_BLOCK);
        h.setBlock(FEET.south(), Blocks.LAVA);
        h.setBlock(FEET.west(), Blocks.WITHER_ROSE);
        wake(h, p, false);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void anotherPlayersIdleBodyIsOccupied(GameTestHelper h) {
        var p = carry(h, FormEvents.JAR_SIZE);
        var other = h.makeMockServerPlayerInLevel();
        other.moveTo(p.getX(), p.getY(), p.getZ() + 1, 0, 0);
        h.assertTrue(FormActions.detach(other, 3), "could not leave a second body");
        other.moveTo(p.getX(), p.getY(), p.getZ() + 4, 0, 0);
        var record = HeadRegistry.get(other).body(other.getUUID());
        var occupied = h.getLevel().getEntity(record.entity());
        wake(h, p, true);
        h.assertFalse(p.getBoundingBox().intersects(occupied.getBoundingBox()), "jar landed in another player's body");
        swap(p);
        h.assertTrue(occupied.isAlive() && record.equals(HeadRegistry.get(other).body(other.getUUID())), "changed another player's body");
        done(h, p, other);
    }

    @GameTest(template = "platform")
    public static void compactJarFitsBesideAWall(GameTestHelper h) {
        narrowLanding(h, FormEvents.COMPACT_SIZE, 0.38);
    }

    @GameTest(template = "platform")
    public static void reducedJarFitsBesideAWall(GameTestHelper h) {
        narrowLanding(h, FormEvents.REDUCED_SIZE, 0.32);
    }

    private static void narrowLanding(GameTestHelper h, EntityDimensions size, double clearance) {
        var p = carry(h, size);
        h.setBlock(FEET.south().west(), Blocks.STONE);
        p.moveTo(p.getX() - 0.5 + clearance, p.getY(), p.getZ(), 0, 0);
        var body = wake(h, p, true);
        h.assertTrue(p.getX() == body.getX() && p.getZ() > body.getZ(), "clear path for the smaller jar was rejected");
        done(h, p);
    }
}
