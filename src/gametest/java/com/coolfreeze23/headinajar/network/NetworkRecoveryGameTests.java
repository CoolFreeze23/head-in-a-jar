package com.coolfreeze23.headinajar.network;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.JarState;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class NetworkRecoveryGameTests {
    @GameTest(template = "platform")
    public static void handshakeScoresOnlyRealRounds(GameTestHelper h) {
        var session = new NeuralHandshake.Session(UUID.randomUUID(), 123, 100);
        h.assertTrue(session.input(100, 3) == NeuralHandshake.PENDING, "accepted aggregate before ready");
        session.input(110, NeuralHandshake.READY);
        session.input(111, 2);
        session.input(130, 0);
        session.input(131, 0);
        session.input(142, 1);
        session.input(160, 1);
        session.input(190, 2);
        h.assertTrue(session.input(191, NeuralHandshake.DONE) == NeuralHandshake.PENDING, "the handshake finished before the last ring closed");
        h.assertTrue(session.input(200, NeuralHandshake.DONE) == 2, "wrong result for two hits and one early press");
        h.assertTrue(session.reward(3) == 9 && session.reward(NeuralHandshake.SKIP) == 5, "expected 9 for a perfect score and 5 for skipping");
        h.assertTrue(session.input(341, NeuralHandshake.DONE) == NeuralHandshake.PENDING, "the handshake accepted a finish after the deadline");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void oldHandshakeCannotClaimThePerfectBonus(GameTestHelper h) {
        var session = new NeuralHandshake.Session(UUID.randomUUID(), 0, 100);
        h.assertTrue(session.input(101, 3) == NeuralHandshake.PENDING, "the legacy handshake accepted a perfect score too early");
        h.assertTrue(session.input(105, -8) == NeuralHandshake.PENDING, "the legacy handshake accepted an invalid skip code");
        h.assertTrue(session.input(190, 4) == NeuralHandshake.PENDING, "the legacy handshake accepted a score above three");
        h.assertTrue(session.reward(session.input(190, 3)) == 5, "the legacy score should pay the same as skipping");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void handshakeFollowsRemoteRingsAtLowTps(GameTestHelper h) {
        // A 15 TPS server has only processed 67 ticks when the third ring finishes.
        var modern = new NeuralHandshake.Session(UUID.randomUUID(), 123, NeuralHandshake.clockTick(false, 0, 0));
        var legacy = new NeuralHandshake.Session(UUID.randomUUID(), 0, NeuralHandshake.clockTick(false, 0, 0));
        modern.input(NeuralHandshake.clockTick(false, 0, 0), NeuralHandshake.READY);
        modern.input(NeuralHandshake.clockTick(false, 15, 1000), 0);
        modern.input(NeuralHandshake.clockTick(false, 37, 2500), 1);
        modern.input(NeuralHandshake.clockTick(false, 60, 4000), 2);
        long done = NeuralHandshake.clockTick(false, 67, 4500);
        h.assertTrue(modern.input(done, NeuralHandshake.DONE) == 3, "slow server lost remote inputs");
        h.assertTrue(legacy.input(done, 3) == 3, "slow server discarded legacy finish");
        h.assertTrue(NeuralHandshake.clockTick(true, 10, 60000) == 10, "local pause advanced timer");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void observerUpdatesFollowTheJarLamp(GameTestHelper h) {
        JarState state = new JarState();
        state.setForm(Form.JAR);
        state.setCharge(state.chargeCapacity());
        h.assertTrue(state.recordSync(), "initial sync missing size");
        state.setCharge(state.charge() - 1);
        h.assertTrue(state.pendingSync() && !state.needsObserverSync(), "same-band drain sent to observers");
        h.assertFalse(state.recordSync(), "unchanged head size resent");
        state.setCharge(1);
        h.assertTrue(state.needsObserverSync(), "missed amber lamp");
        state.recordSync();
        state.setCharge(0);
        h.assertTrue(state.needsObserverSync(), "missed empty lamp");
        state.recordSync();
        state.setSaline(2);
        h.assertTrue(state.needsObserverSync(), "missed fluid level");
        state.setReduced(true);
        h.assertTrue(state.recordSync() && !state.pendingSync(), "size transition not consumed");
        h.succeed();
    }
}
