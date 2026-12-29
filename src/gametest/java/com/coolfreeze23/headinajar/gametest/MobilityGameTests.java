package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.form.Courier;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.form.RelayRegistry;
import com.coolfreeze23.headinajar.menu.JarMenu;
import com.coolfreeze23.headinajar.module.ModuleEffects;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Getting a jar home: tipping over and rolling, the Wheels module, and the Courier. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class MobilityGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer jar(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        FormActions.detach(player, 3);
        return player;
    }

    private static void done(GameTestHelper h, ServerPlayer p) {
        h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static double speed(ServerPlayer p) {
        ModuleEffects.apply(p, FormActions.state(p));
        return p.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @GameTest(template = "platform")
    public static void bareJarTipsAndRollsSlowly(GameTestHelper h) {
        ServerPlayer p = jar(h);
        double upright = speed(p);
        h.assertTrue(FormActions.drive(p).equals("message.headinajar.tipped") && FormActions.state(p).tipped(), "did not tip over");
        double rolling = speed(p);
        h.assertTrue(rolling > 0 && rolling < upright * 0.15, "rolling speed " + rolling + " vs " + upright);
        h.assertTrue(FormActions.drive(p).equals("message.headinajar.upright") && !FormActions.state(p).tipped(), "did not sit back up");
        h.assertTrue(Math.abs(speed(p) - upright) < 1e-6, "speed not restored");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void wheelsDriveOnCharge(GameTestHelper h) {
        ServerPlayer p = jar(h);
        JarState state = FormActions.state(p);
        double bare = speed(p);
        state.setModule(0, new ItemStack(ModRegistry.module(ModuleType.WHEELS)));
        h.assertTrue(FormActions.drive(p).equals("message.headinajar.wheels_down") && state.wheels() && !state.tipped(), "wheels did not come down");
        double driving = speed(p);
        h.assertTrue(Math.abs(driving - bare * 0.5) < 1e-6, "wheel speed " + driving + " vs " + bare);
        state.setCharge(0);
        h.assertTrue(Math.abs(speed(p) - bare) < 1e-6, "flat wheels still drove");
        state.setCharge(JarState.maxCharge());
        h.assertTrue(FormActions.drive(p).equals("message.headinajar.wheels_up") && !state.wheels(), "wheels did not fold");
        FormActions.state(p).setForm(com.coolfreeze23.headinajar.form.Form.BODY);
        state.setWheels(true);
        ModuleEffects.apply(p, state);
        h.assertFalse(state.wheels(), "wheels stayed down out of jar form");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void boardingAndUnfittingResetTheDrivePoseBeforeSync(GameTestHelper h) {
        ServerPlayer p = jar(h);
        JarState state = FormActions.state(p);
        var rover = h.spawn(ModRegistry.ROVER.get(), FLOOR.east());
        FormActions.drive(p);
        h.assertTrue(state.tipped() && FormActions.mountHost(p, rover), "tipped jar could not board");
        h.assertFalse(state.tipped(), "first hosted pose still rolls the camera");
        FormActions.leaveHost(p);
        var wheels = new ItemStack(ModRegistry.module(ModuleType.WHEELS));
        state.setModule(0, wheels);
        FormActions.drive(p);
        h.assertTrue(state.wheels(), "setup did not deploy wheels");
        var menu = new JarMenu(1, p.getInventory());
        ItemStack removed = menu.getSlot(0).remove(1);
        h.assertTrue(!removed.isEmpty() && !state.wheels(), "removed wheels stayed deployed");
        menu.getSlot(0).set(removed);
        h.assertFalse(state.wheels(), "refitting wheels started the drive");
        FormActions.drive(p);
        h.assertTrue(state.wheels() && FormActions.mountHost(p, rover), "wheeled jar could not board");
        h.assertFalse(state.wheels(), "first hosted pose still has wheels down");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void compactJarIsHeadSized(GameTestHelper h) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR));
        p.moveTo(v.x, v.y, v.z, 0, 0);
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.COMPACT_JAR.get()), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
                new ItemStack(ModRegistry.COLLAR_CAM.get()), p.position().add(1.5, 0, 0), null), "could not separate");
        JarState state = FormActions.state(p);
        h.assertTrue(state.compact() && state.slots() == 3, "not a three-slot compact jar");
        var head = h.getLevel().getEntitiesOfClass(com.coolfreeze23.headinajar.entity.HeadJarEntity.class, p.getBoundingBox().inflate(4)).stream().findFirst().orElse(null);
        h.assertTrue(head != null && head.compact() && Math.abs(head.getBbWidth() - 0.7f) < 1e-4, "the head set down is not in a compact jar");
        h.assertTrue(FormActions.linkedToJar(p) || FormActions.state(p).form() == com.coolfreeze23.headinajar.form.Form.JAR, "could not become the jar");
        p.refreshDimensions();
        h.assertTrue(Math.abs(p.getBbWidth() - 0.7f) < 1e-4, "jar hitbox " + p.getBbWidth());
        state.setCompact(false);
        p.refreshDimensions();
        h.assertTrue(Math.abs(p.getBbWidth() - 0.86f) < 1e-4, "wide jar hitbox " + p.getBbWidth());
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void courierMenuTracksExactFeeAndRemainingTime(GameTestHelper h) {
        ServerPlayer p = jar(h);
        JarState state = FormActions.state(p);
        HeadRegistry registry = HeadRegistry.get(p);
        var body = registry.body(p.getUUID());
        registry.setBody(p.getUUID(), new HeadRegistry.Body(body.entity(), body.spot(), true));
        p.teleportTo(p.getX(), p.getY() + 16, p.getZ());
        int fee = JarState.maxCharge() / 5;
        JarMenu menu = new JarMenu(1, p.getInventory());
        h.assertValueEqual(menu.courierQuote().seconds(), 60, "full-price corpse");
        state.setCharge(fee / 2);
        menu.broadcastChanges();
        h.assertValueEqual(menu.courierQuote().seconds(), 68, "partly paid corpse");
        h.assertValueEqual(menu.courierQuote().fee(), fee / 2, "exact quote");
        menu.clickMenuButton(p, JarMenu.BUTTON_COURIER);
        h.assertValueEqual(menu.courierQuote().status(), Courier.Status.BOOKED, "menu booking");
        h.assertValueEqual(p.getPersistentData().getInt(Courier.KEY), 68 * 20, "time booked");
        h.assertValueEqual(state.charge(), 0, "price taken");
        state.setCharge(500);
        menu.clickMenuButton(p, JarMenu.BUTTON_COURIER);
        h.assertValueEqual(state.charge(), 500, "second click must not charge again");
        for (int i = 0; i < 20; i++) Courier.tick(p);
        menu.broadcastChanges();
        h.assertValueEqual(menu.courierQuote().fee(), fee / 2, "display the fee already paid");
        h.assertValueEqual(menu.courierQuote().seconds(), 67, "live ETA");
        h.assertTrue(Courier.booked(p).getContents() instanceof TranslatableContents text && text.getArgs()[1].equals(67),
                "command and menu differ");
        Courier.cancel(p);
        h.assertValueEqual(state.charge(), 500 + fee / 2, "cancel refund");
        state.setCharge(0);
        registry.setBody(p.getUUID(), new HeadRegistry.Body(body.entity(), new HeadRegistry.Spot(Level.NETHER, body.spot().pos()), true));
        h.assertValueEqual(Courier.book(p), "courier.headinajar.booked", "rescue an empty jar across dimensions");
        h.assertValueEqual(Courier.quote(p).seconds(), 105, "longest rescue");
        h.assertValueEqual(Courier.quote(p).fee(), 0, "zero charge");
        registry.setBody(p.getUUID(), null);
        Courier.tick(p);
        h.assertFalse(p.getPersistentData().contains(Courier.KEY), "a deleted pickup kept the booking for 105 seconds");
        registry.setBody(p.getUUID(), body);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void courierRewardsOnlyPoweredRoutesAndRevisesOnce(GameTestHelper h) {
        ServerPlayer p = jar(h);
        JarState state = FormActions.state(p);
        state.setGoggles(new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
        int before = state.charge();
        HeadRegistry registry = HeadRegistry.get(p);
        var body = registry.body(p.getUUID());
        var dim = h.getLevel().dimension();
        var pickup = new HeadRegistry.Spot(dim, p.position().add(0, 150, 0));
        registry.setBody(p.getUUID(), new HeadRegistry.Body(body.entity(), pickup, false));
        long now = h.getLevel().getGameTime();
        RelayRegistry relays = RelayRegistry.get(h.getLevel().getServer());
        BlockPos a = p.blockPosition().above(60), b = p.blockPosition().above(120);
        try {
            relays.put(new RelayRegistry.Station(RelayRegistry.Kind.MAST, dim, a, 96, null, 100_000, now, 1));
            relays.put(new RelayRegistry.Station(RelayRegistry.Kind.MAST, dim, b, 96, null, 1, now - 5, 1));
            h.assertValueEqual(Courier.quote(p).seconds(), 30, "expired relay must not shorten the trip");
            relays.put(new RelayRegistry.Station(RelayRegistry.Kind.MAST, dim, b, 96, null, 100_000, now, 1));
            h.assertValueEqual(Courier.quote(p).seconds(), 15, "a two-mast route");
            Courier.book(p);
            h.assertValueEqual(p.getPersistentData().getInt(Courier.KEY), 300, "the discount was applied");
            // A different pickup dimension and a death both invalidate the cheap local run.
            var changed = new HeadRegistry.Spot(Level.NETHER, pickup.pos());
            registry.setBody(p.getUUID(), new HeadRegistry.Body(body.entity(), changed, true));
            p.getPersistentData().putInt(Courier.KEY, 20);
            Courier.tick(p);
            h.assertValueEqual(Courier.quote(p).seconds(), 76, "one second left plus freight, crossing and lost discount");
            Courier.tick(p);
            h.assertValueEqual(Courier.quote(p).seconds(), 76, "the route was charged twice");
            h.assertValueEqual(before - state.charge(), JarState.maxCharge() / 5, "no extra FE on a reroute");
            registry.setBody(p.getUUID(), new HeadRegistry.Body(java.util.UUID.randomUUID(), changed, true));
            p.getPersistentData().putInt(Courier.KEY, 1);
            Courier.tick(p);
            h.assertValueEqual(state.charge(), before, "refund on replacement");
            h.assertFalse(p.getPersistentData().contains(Courier.KEY), "transferred the booking to another body");
        } finally {
            relays.remove(dim, a);
            relays.remove(dim, b);
            registry.setBody(p.getUUID(), body);
        }
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void courierPreservesLegacyCountdownAndRefund(GameTestHelper h) {
        ServerPlayer p = jar(h);
        JarState state = FormActions.state(p);
        HeadRegistry registry = HeadRegistry.get(p);
        var body = registry.body(p.getUUID());
        registry.setBody(p.getUUID(), new HeadRegistry.Body(body.entity(), new HeadRegistry.Spot(Level.NETHER, body.spot().pos()), true));
        state.setCharge(0);
        p.getPersistentData().putInt(Courier.KEY, 21);
        p.getPersistentData().putInt(Courier.FEE, 123);
        h.assertValueEqual(Courier.quote(p).seconds(), 2, "display rounds up");
        Courier.tick(p);
        Courier.tick(p);
        h.assertValueEqual(p.getPersistentData().getInt(Courier.KEY), 19, "an existing save was repriced");
        Courier.cancel(p);
        h.assertValueEqual(state.charge(), 123, "refund the original fee");
        registry.setBody(p.getUUID(), body);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void courierBringsTheBodyHome(GameTestHelper h) {
        ServerPlayer p = jar(h);
        // its own body: a neighbouring test may have one standing within reach
        HeadlessBody body = h.getLevel().getEntitiesOfClass(HeadlessBody.class, p.getBoundingBox().inflate(3), b -> p.getUUID().equals(b.ownerId())).stream().findFirst().orElse(null);
        h.assertTrue(body != null, "no body");
        h.assertTrue(Courier.book(p).equals("courier.headinajar.already_here"), "booked a courier for a body right here");
        // far out of reach straight up: 40 blocks sideways lands in whichever test the grid placed next door
        Vec3 far = p.position().add(0, 40, 0);
        p.teleportTo(far.x, far.y, far.z);
        // a real player keeps the chunks round it loaded; a test player is never ticked, so hold its new chunk the same way
        var chunk = new net.minecraft.world.level.ChunkPos(BlockPos.containing(far));
        // 40 blocks off may be the next test's own ground: leave its hold on that chunk as it was
        boolean held = h.getLevel().getForcedChunks().contains(chunk.toLong());
        h.getLevel().setChunkForced(chunk.x, chunk.z, true);
        h.runAfterDelay(20, () -> {
            try {
                int before = FormActions.state(p).charge();
                h.assertTrue(Courier.book(p).equals("courier.headinajar.booked"), "could not book");
                h.assertTrue(before - FormActions.state(p).charge() == JarState.maxCharge() / 5,
                        "Booking the courier should cost one fifth of the jar's maximum charge");
                h.assertTrue(Courier.book(p).equals("courier.headinajar.on_its_way"), "booked twice");
                h.assertTrue(Courier.deliver(p), "not delivered");
                HeadlessBody arrived = h.getLevel().getEntitiesOfClass(HeadlessBody.class, p.getBoundingBox().inflate(4), b -> b.getUUID().equals(body.getUUID()))
                        .stream().findFirst().orElse(null);
                h.assertTrue(arrived != null && arrived.getUUID().equals(body.getUUID()), "the body is not beside the head");
                h.assertTrue(arrived.position().distanceTo(p.position()) < Courier.NEARBY, "delivered too far away");
            } finally {
                if (!held) h.getLevel().setChunkForced(chunk.x, chunk.z, false);
            }
            done(h, p);
        });
    }
}
