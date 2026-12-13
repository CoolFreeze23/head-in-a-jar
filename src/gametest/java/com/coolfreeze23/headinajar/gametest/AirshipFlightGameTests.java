package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.airship.Entourage;
import com.coolfreeze23.headinajar.airship.Flight;
import com.coolfreeze23.headinajar.airship.Rideshare;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.entity.MechaEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.form.Courier;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.fx.Fx;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.mecha.Executive;
import com.coolfreeze23.headinajar.mecha.MechaFrame;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.supplier.Supplier;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 0.8.3 flight with the supplier's happy ghast: the Rideshare (3.1) and the delivery plan's first proof, In-Flight
 * Delivery (3.17), what is left aboard keeping its seat, the Flight Deck (3.19), the Executive's Entourage (3.20) and the
 * Jar Barge (3.21). Registered only when every new arrival is (as {@link SuppliedGameTests} is), so a game without the
 * supplier runs exactly the old suite.
 * <p>
 * A ridden creature is moved by its driver's own client: the game's server leaves a player-driven ghast where it is and
 * waits for the client to say where it went. A {@link #driver} stands in for that client: a mock player that is "local"
 * (as the game's own {@code makeMockPlayer} is), so the server runs, for it, the same riding code the driver's client
 * runs ({@code LivingEntity.travelRidden}: the ghast's {@code getRiddenInput} from the driver's look and keys, then its
 * own flight).
 * <p>
 * {@code platform32}: 32 x 10 x 32, the floor's top at helper y 5; {@code platform}: 15 x 6 x 15, the floor's top at
 * helper y 1.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class AirshipFlightGameTests {
    private static final BlockPos CENTRE = new BlockPos(16, 6, 16);
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);
    private static final AtomicInteger NEXT = new AtomicInteger();

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(AirshipFlightGameTests.class);
    }

    // --- setup ----------------------------------------------------------------------------------------------------------

    /** A survival mock player whose own client, so to speak, is this server: what it drives, the server moves. */
    static ServerPlayer driver(GameTestHelper h, String prefix, BlockPos at) {
        String name = prefix + NEXT.incrementAndGet();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name.substring(0, Math.min(16, name.length()))), false);
        ServerPlayer player = new ServerPlayer(h.getLevel().getServer(), h.getLevel(), cookie.gameProfile(), cookie.clientInformation()) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return true;
            }

            @Override
            public boolean isLocalPlayer() {
                return true;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        h.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        player.spawnInvulnerableTime = 0;
        Vec3 v = h.absoluteVec(Vec3.atBottomCenterOf(at));
        player.moveTo(v.x, v.y, v.z, 0, 0);
        return player;
    }

    static ServerPlayer player(GameTestHelper h, String prefix, BlockPos at) {
        ServerPlayer p = TestPlayers.at(h, prefix, at);
        p.setGameMode(GameType.SURVIVAL);
        return p;
    }

    static Mob ghast(GameTestHelper h, BlockPos at, boolean ai) {
        Mob ghast = (Mob) h.spawn(SuppliedSpeciesGameTests.type("happy_ghast"), at);
        ghast.setNoAi(!ai);
        return ghast;
    }

    /** A harness put on the game's way: a colleague with a body uses one on the ghast, and leaves. */
    static void harness(GameTestHelper h, Mob ghast) {
        ServerPlayer fitter = player(h, "Fitter", FLOOR);
        fitter.moveTo(ghast.getX() + 3, ghast.getY(), ghast.getZ());
        fitter.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SuppliedPlumbingGameTests.item("minecraft:white_harness")));
        fitter.interactOn(ghast, InteractionHand.MAIN_HAND);
        h.getLevel().getServer().getPlayerList().remove(fitter);
        h.assertTrue(Airship.isHarnessed(ghast), "setup: the harness did not go on");
    }

    /** A plain jar standing beside the ghast. */
    static ServerPlayer jar(GameTestHelper h, ServerPlayer p) {
        h.assertTrue(FormActions.detach(p, 3), "setup: detach failed");
        return p;
    }

    /** The jar's Use on the creature, the way the game delivers it (the interaction event, then the creature). */
    static InteractionResult use(ServerPlayer p, Entity target) {
        return p.interactOn(target, InteractionHand.MAIN_HAND);
    }

    static boolean earned(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        if (holder == null) throw new GameTestAssertException("no advancement " + id);
        return p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /** The player's tick as its connection would run it (a mock player's connection never ticks). */
    static void tick(ServerPlayer p) {
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p));
    }

    static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    static double horizontal(Vec3 a, Vec3 b) {
        return Math.sqrt((a.x - b.x) * (a.x - b.x) + (a.z - b.z) * (a.z - b.z));
    }

    // --- 3.1 the Rideshare, and the delivery plan's first proof ----------------------------------------------------------

    /**
     * The delivery plan's proof: a jar flies a living ghast with no host code. Half one, the jar is the controlling
     * passenger: a plain jar (form JAR, not HOSTED) Uses a harnessed adult ghast that has never been sawn, is seated
     * first, and is what the ghast's own {@code getControllingPassenger} returns; the ghast has no host data at all
     * (not a host, sync 0, no pilot by the mod's rules). Half two, the ghast's own riding code moves it under the jar's
     * input: with no input it stays where it hovers; with the jar's forward key held and its look tilted up, the same
     * ghast flies forward and climbs, along the jar's heading, every tick of it the ghast's own travel.
     */
    @GameTest(template = "platform32", timeoutTicks = 200)
    public static void aJarFliesALivingGhastWithNoHostCode(GameTestHelper h) {
        Mob ghast = ghast(h, CENTRE.above(1), true);
        harness(h, ghast);
        ServerPlayer p = jar(h, driver(h, "Rider", CENTRE.east(3)));
        p.setYRot(0);
        p.setXRot(-30);
        h.assertTrue(use(p, ghast).consumesAction(), "the jar's Use was not answered");
        // half one: the jar is the controlling passenger, and nothing about the ghast is the mod's
        h.assertTrue(p.getVehicle() == ghast && ghast.getFirstPassenger() == p, "the jar is not in the front seat");
        h.assertValueEqual(FormActions.state(p).form(), Form.JAR, "the jar's form aboard");
        h.assertTrue(ghast.getControllingPassenger() == p, "the ghast's own controller is " + ghast.getControllingPassenger());
        h.assertFalse(Hosts.isHost(ghast), "the ghast became a host");
        h.assertTrue(Hosts.pilot(ghast) == null, "the mod counts a pilot on the ghast");
        h.assertTrue(!ghast.hasData(ModRegistry.HOST_DATA) || Hosts.data(ghast).sync == 0 && !Hosts.data(ghast).host, "the ghast has host data");
        h.assertTrue(Memos.told(p, Memos.Memo.RIDESHARE) > 0, "no first-ride memo");
        Vec3 start = ghast.position();
        Vec3[] still = new Vec3[1];
        h.runAfterDelay(30, () -> {
            still[0] = ghast.position();
            // the keys go down: forward, the look tilted up
            p.zza = 1;
        });
        h.onEachTick(() -> {
            if (still[0] != null) {
                p.zza = 1;
                p.setXRot(-30);
            }
        });
        h.runAfterDelay(80, () -> {
            Vec3 end = ghast.position();
            double idle = start.distanceTo(still[0]), flown = horizontal(still[0], end);
            h.assertTrue(idle < 0.75, "the ghast moved " + idle + " with no input");
            h.assertTrue(flown > 3, "the ghast flew " + flown + " blocks in 50 ticks under the jar's input");
            h.assertTrue(end.z - still[0].z > 0.8 * flown, "not along the jar's heading (south): " + still[0] + " to " + end);
            h.assertTrue(end.y - still[0].y > 0.5, "it did not climb with the jar looking up: " + still[0].y + " to " + end.y);
            h.assertTrue(p.getVehicle() == ghast && ghast.getControllingPassenger() == p && !Hosts.isHost(ghast), "the ride changed hands");
            done(h, p);
        });
    }

    /** Each refusal with its line: no harness, a ghastling, a ghast on staff, a stranger in front, a friend in front. */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void theRideshareRefusesWithItsLines(GameTestHelper h) {
        ServerPlayer p = jar(h, player(h, "Hitch", CENTRE.east(4)));
        Mob bare = ghast(h, CENTRE.north(8).above(1), false);
        use(p, bare);
        h.assertValueEqual(Refusals.lastDelivered(p), "rideshare.no_harness", "an unharnessed ghast");
        Mob baby = ghast(h, CENTRE.south(8).above(1), false);
        ((AgeableMob) baby).setBaby(true);
        use(p, baby);
        h.assertValueEqual(Refusals.lastDelivered(p), "rideshare.ghastling", "a ghastling");
        h.assertTrue(p.getVehicle() == null, "the jar boarded a refused ghast");
        // a ghast on the payroll is not a company car
        ServerPlayer boss = player(h, "Boss", CENTRE.west(4));
        Mob staff = ghast(h, CENTRE.west(8).above(1), false);
        harness(h, staff);
        Workforce.hire(boss, staff);
        h.assertTrue(Workforce.isWorker(staff), "setup: the ghast was not hired");
        use(p, staff);
        h.assertValueEqual(Refusals.lastDelivered(p), "rideshare.on_shift", "a ghast on staff");
        // the front seat: taken by someone who has not trusted the jar, then by someone who has
        Mob taken = ghast(h, CENTRE.east(9).above(1), false);
        harness(h, taken);
        ServerPlayer other = player(h, "Driver", CENTRE.east(9));
        h.assertTrue(other.startRiding(taken), "setup: the driver did not board");
        use(p, taken);
        h.assertValueEqual(Refusals.lastDelivered(p), "rideshare.someone_else", "a stranger in front");
        HeadRegistry.get(other).setTrust(other.getUUID(), p.getUUID(), true);
        h.runAfterDelay(12, () -> {
            use(p, taken);
            h.assertValueEqual(Refusals.lastDelivered(p), "rideshare.front_taken", "a friend in front");
            h.assertTrue(p.getVehicle() == null && taken.getFirstPassenger() == other, "the jar took a seat");
            done(h, p, boss, other);
        });
    }

    /**
     * Aboard: sneak gets off on top (the game's own dismount spot); a Propeller jar boarding in flight stops flying; a
     * ghast with a jar in front refuses a second jar; the tag names the happy ghast; Commuter counts the driver's blocks.
     */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void aboardTheRideshare(GameTestHelper h) {
        h.assertTrue(SuppliedSpeciesGameTests.type("happy_ghast").is(Rideshare.JAR_BOARDABLE), "the happy ghast is not jar_boardable");
        Mob ghast = ghast(h, CENTRE.above(1), false);
        harness(h, ghast);
        ServerPlayer p = jar(h, player(h, "Prop", CENTRE.east(3)));
        p.getAbilities().flying = true;
        use(p, ghast);
        h.assertTrue(p.getVehicle() == ghast, "the jar did not board");
        h.assertFalse(p.getAbilities().flying, "the jar is still flying in its seat");
        ServerPlayer second = jar(h, player(h, "Second", CENTRE.west(3)));
        use(second, ghast);
        h.assertValueEqual(Refusals.lastDelivered(second), "rideshare.front_taken", "a second jar");
        // Commuter: the driver's blocks, kept with the player (499.5 flown, then a block more)
        CompoundTag kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        kept.putDouble(Flight.COMMUTED, Flight.COMMUTER_BLOCKS - 0.5);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
        tick(p);
        ghast.setPos(ghast.getX() + 1, ghast.getY(), ghast.getZ());
        h.assertTrue(ghast.getControllingPassenger() == p, "setup: the jar does not drive");
        tick(p);
        h.assertTrue(earned(h, p, "commuter"), "no Commuter after 500 blocks");
        // sneak: off on top
        p.stopRiding();
        h.assertTrue(p.getVehicle() == null, "the jar is still aboard");
        h.assertTrue(Math.abs(p.getY() - ghast.getBoundingBox().maxY) < 0.01, "got off at y " + p.getY() + ", the top is " + ghast.getBoundingBox().maxY);
        done(h, p, second);
    }

    // --- 3.17 In-Flight Delivery, and seats kept -------------------------------------------------------------------------

    /** The Courier seats the body behind the jar (seat 2); with every seat taken it waits, then delivers beside it. */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void theCourierDeliversToASeat(GameTestHelper h) {
        Mob ghast = ghast(h, CENTRE.above(1), false);
        harness(h, ghast);
        ServerPlayer p = jar(h, player(h, "Parcel", CENTRE.east(3)));
        HeadlessBody body = h.getEntities(ModRegistry.HEADLESS_BODY.get()).stream().filter(b -> p.getUUID().equals(b.ownerId())).findFirst()
                .orElseThrow(() -> new GameTestAssertException("no body"));
        body.teleportTo(body.getX() + 10, body.getY(), body.getZ());
        use(p, ghast);
        h.assertTrue(p.getVehicle() == ghast, "setup: the jar did not board");
        h.assertTrue(Courier.deliver(p), "the delivery did not arrive");
        HeadlessBody seated = (HeadlessBody) h.getLevel().getEntity(body.getUUID());
        h.assertTrue(seated != null && seated.getVehicle() == ghast, "the body is not aboard");
        h.assertValueEqual(ghast.getPassengers().indexOf(seated), 1, "the body's seat (0 is the front)");
        h.assertTrue(ghast.getFirstPassenger() == p && ghast.getControllingPassenger() == p, "the body took the front");
        // full: three seats behind the jar taken, the delivery waits
        seated.stopRiding();
        seated.teleportTo(seated.getX() + 10, seated.getY(), seated.getZ());
        List<Mob> filler = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Mob c = h.spawn(EntityType.CHICKEN, CENTRE.south(5));
            c.setNoAi(true);
            h.assertTrue(c.startRiding(ghast, true), "setup: a chicken did not sit");
            filler.add(c);
        }
        h.assertFalse(Courier.deliver(p), "delivered with no seat free");
        h.assertValueEqual(p.getPersistentData().getInt(Courier.KEY), 1, "the delivery is not held");
        h.assertValueEqual(Courier.quote(p).status(), Courier.Status.HELD, "a full ghast should put the delivery on hold");
        h.assertTrue(seated.getVehicle() == null, "the body was seated with no seat");
        // landed (off the ghast): delivered beside the jar
        p.stopRiding();
        h.assertTrue(Courier.deliver(p), "the held delivery did not arrive after landing");
        HeadlessBody beside = (HeadlessBody) h.getLevel().getEntity(body.getUUID());
        h.assertTrue(beside.getVehicle() == null && beside.distanceTo(p) < 3, "not delivered beside the jar");
        done(h, p);
    }

    @GameTest(template = "platform32")
    public static void vetoedDeliveryDoesNotDropTheBodyFromTheAirship(GameTestHelper h) {
        Mob ghast = ghast(h, CENTRE.above(), false);
        harness(h, ghast);
        ServerPlayer p = jar(h, player(h, "Seat", CENTRE.east(3)));
        var body = (HeadlessBody) h.getLevel().getEntity(FormActions.state(p).body());
        body.moveTo(body.getX() + 10, body.getY(), body.getZ());
        var pickup = HeadRegistry.Spot.of(body);
        HeadRegistry.get(p).moveBody(p.getUUID(), body.getUUID(), pickup);
        use(p, ghast);
        h.assertTrue(p.getVehicle() == ghast, "Could not board");
        h.assertValueEqual(Courier.book(p), "courier.headinajar.booked", "Could not book");
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityMountEvent> veto = event -> {
            if (event.isMounting() && event.getEntityMounting() == body) event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(veto);
        try {
            h.assertFalse(Courier.deliver(p), "A refused mount counted as a delivery");
        } finally {
            NeoForge.EVENT_BUS.unregister(veto);
        }
        h.assertTrue(body.isAlive() && !body.isPassenger() && body.position().equals(pickup.pos()), "The refused body fell out of the airship");
        h.assertValueEqual(HeadRegistry.get(p).body(p.getUUID()).spot(), pickup, "The pickup record moved");
        h.assertTrue(Courier.deliver(p) && body.getVehicle() == ghast, "The next seat did not work");
        done(h, p);
    }

    /** A linked body riding a happy ghast that swaps into its head leaves the body in its seat, not in the sky. */
    @GameTest(template = "platform32", timeoutTicks = 100)
    public static void whatIsLeftAboardKeepsItsSeat(GameTestHelper h) {
        Mob ghast = ghast(h, CENTRE.above(1), false);
        harness(h, ghast);
        ServerPlayer p = player(h, "Aviator", CENTRE.east(3));
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
                new ItemStack(ModRegistry.COLLAR_CAM.get()), h.absoluteVec(Vec3.atBottomCenterOf(CENTRE.east(6))), null), "setup: separate failed");
        use(p, ghast);
        h.assertTrue(p.getVehicle() == ghast, "setup: the linked body did not board (the game's own Use)");
        h.assertTrue(FormActions.linkedToJar(p), "the swap to the head failed");
        HeadlessBody body = h.getEntities(ModRegistry.HEADLESS_BODY.get()).stream().filter(b -> p.getUUID().equals(b.ownerId())).findFirst()
                .orElseThrow(() -> new GameTestAssertException("no body left"));
        h.assertTrue(body.getVehicle() == ghast, "the body was left in the air, not in its seat");
        h.assertTrue(p.getVehicle() == null && FormActions.state(p).form() == Form.JAR, "the jar is not in its head");
        // nobody steers now: a body is not a driver
        h.assertTrue(ghast.getControllingPassenger() == null, "the ghast has a driver: " + ghast.getControllingPassenger());
        done(h, p);
    }

    // --- 3.19 the Flight Deck ----------------------------------------------------------------------------------------

    /** A Kite comes down onto a hovering happy ghast, rests on its top (the ghast holds still), and takes off again. */
    @GameTest(template = "platform32", timeoutTicks = 260)
    public static void aKiteLandsOnTheGhastAndTakesOffAgain(GameTestHelper h) {
        Mob ghast = ghast(h, CENTRE.above(2), false);
        ServerPlayer p = driver(h, "Deck", CENTRE.east(6));
        MechaEntity kite = h.spawn(ModRegistry.mechaType(MechaFrame.KITE), CENTRE.above(10));
        kite.setOwner(p.getUUID());
        kite.setBattery(kite.batteryCapacity());
        FormActions.detach(p, 3);
        h.assertTrue(FormActions.mountHost(p, kite), "setup: could not board the Kite");
        double top = ghast.getBoundingBox().maxY;
        h.onEachTick(() -> tick(p));
        h.runAfterDelay(80, () -> {
            h.assertTrue(kite.onGround() && Math.abs(kite.getY() - top) < 0.1, "the Kite is not resting on the ghast: y " + kite.getY() + ", top " + top);
            h.assertTrue(Flight.deckUnder(kite) == ghast, "no ghast under the Kite");
            h.assertTrue(kite.getPersistentData().getBoolean(Flight.ON_DECK), "the landing was not noticed");
            h.assertTrue(ghast.isAlive() && ghast.getHealth() == ghast.getMaxHealth(), "the landing hurt the ghast: " + ghast.getHealth());
            p.setJumping(true);
        });
        h.runAfterDelay(200, () -> {
            h.assertTrue(kite.getY() > top + 1.5, "the Kite did not take off: y " + kite.getY());
            h.assertTrue(earned(h, p, "flight_deck"), "no Flight Deck");
            done(h, p);
        });
    }

    // --- 3.20 the Executive's Entourage ------------------------------------------------------------------------------

    /** Four ghasts tied to the Executive (a fifth refused, another frame refused); the jingle tells clients; Entourage. */
    @GameTest(template = "platform32", timeoutTicks = 120)
    public static void theExecutiveKeepsAnEntourage(GameTestHelper h) {
        ServerPlayer p = player(h, "Exec", CENTRE);
        MechaEntity exec = h.spawn(ModRegistry.mechaType(MechaFrame.EXECUTIVE), CENTRE.east(4));
        exec.setOwner(p.getUUID());
        exec.setBattery(exec.batteryCapacity());
        MechaEntity hopper = h.spawn(ModRegistry.mechaType(MechaFrame.HOPPER), CENTRE.west(5));
        hopper.setOwner(p.getUUID());
        List<Mob> ghasts = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Mob g = ghast(h, CENTRE.north(6).east(i * 5 - 10).above(2), false);
            ((Leashable) g).setLeashedTo(p, true);
            ghasts.add(g);
        }
        p.setShiftKeyDown(true);
        use(p, hopper);
        h.assertValueEqual(Refusals.lastDelivered(p), "entourage.only_executive", "a Hopper");
        use(p, exec);
        h.assertValueEqual(Entourage.on(exec, Entourage.REACH).size(), Entourage.MAX, "ghasts tied to the Executive");
        h.assertValueEqual(Entourage.on(p, 32).size(), 1, "ghasts left on the player's leads");
        h.runAfterDelay(12, () -> {
            use(p, exec);
            h.assertValueEqual(Refusals.lastDelivered(p), "entourage.full", "a fifth");
            p.setShiftKeyDown(false);
            // the pilot plays the jingle: the clients are told, and four is an Entourage
            h.assertTrue(FormActions.detach(p, 3) && FormActions.mountHost(p, exec), "setup: could not board the Executive");
            int before = Fx.count(Fx.JINGLE, exec.getId());
            Executive.input(p, true);
            h.assertValueEqual(Fx.count(Fx.JINGLE, exec.getId()), before + 1, "jingle memos");
            h.assertTrue(earned(h, p, "entourage"), "no Entourage");
            // a lead let go (as a snap lets it go): the entourage is missed
            int lost = Entourage.lost();
            exec.tickCount = (exec.tickCount / 10 + 1) * 10;
            Entourage.tick(exec);
            Mob gone = Entourage.on(exec, Entourage.REACH).get(0);
            ((Leashable) gone).dropLeash(true, false);
            exec.tickCount += 10;
            Entourage.tick(exec);
            h.assertValueEqual(Entourage.lost(), lost + 1, "ghasts missed");
            done(h, p);
        });
    }

    // --- 3.21 the Jar Barge -----------------------------------------------------------------------------------------

    /** A jar in a boat on a happy ghast's lead is lifted with the boat (it is cargo, not the driver) and stays in it. */
    @GameTest(template = "platform32", timeoutTicks = 200)
    public static void aJarInALiftedBoatStaysAboard(GameTestHelper h) {
        Boat boat = h.spawn(EntityType.BOAT, CENTRE);
        ServerPlayer p = jar(h, player(h, "Barge", CENTRE.east(2)));
        use(p, boat);
        h.assertTrue(p.getVehicle() == boat, "setup: the jar did not board the boat");
        h.assertTrue(boat.getControllingPassenger() == p, "a jar in a free boat should drive it");
        Mob ghast = ghast(h, CENTRE.above(4), false);
        boat.setLeashedTo(ghast, true);
        h.assertTrue(Flight.cargo(boat) && boat.getControllingPassenger() == null, "a jar on a ghast's lead still drives the boat");
        double floor = boat.getY();
        h.onEachTick(() -> {
            if (ghast.getY() < h.absoluteVec(Vec3.atBottomCenterOf(CENTRE)).y + 14) ghast.setPos(ghast.getX() + 0.05, ghast.getY() + 0.1, ghast.getZ());
            tick(p);
        });
        h.runAfterDelay(150, () -> {
            h.assertTrue(boat.isLeashed() && boat.getLeashHolder() == ghast, "the lead snapped");
            h.assertTrue(boat.getY() > floor + 3, "the boat was not lifted: " + floor + " to " + boat.getY());
            h.assertTrue(p.getVehicle() == boat, "the jar fell out of the boat");
            h.assertTrue(Flight.liftedByGhast(boat), "not counted as lifted");
            // Cargo Class: 99.5 blocks flown, then a block more
            CompoundTag kept = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
            kept.putDouble(Flight.BARGED, Flight.CARGO_BLOCKS - 0.5);
            p.getPersistentData().put(Player.PERSISTED_NBT_TAG, kept);
            tick(p);
            boat.setPos(boat.getX() + 1, boat.getY(), boat.getZ());
            tick(p);
            h.assertTrue(earned(h, p, "cargo_class"), "no Cargo Class");
            done(h, p);
        });
    }
}
