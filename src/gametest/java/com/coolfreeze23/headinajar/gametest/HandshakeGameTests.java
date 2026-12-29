package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.host.HandshakeRule;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Neural Handshake on boarding a host starts even when the client learns it is riding a tick late. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class HandshakeGameTests {
    @GameTest(template = "platform")
    public static void aHandshakeWaitsForTheRideToShow(GameTestHelper h) {
        // not riding yet, inside the grace: the handshake waits
        h.assertFalse(HandshakeRule.over(false, false, 0), "dropped on the first tick, before the ride showed");
        h.assertFalse(HandshakeRule.over(false, false, HandshakeRule.GRACE_TICKS - 1), "dropped inside the grace");
        // riding: never over for being off the host
        h.assertFalse(HandshakeRule.over(true, false, 0), "over while riding");
        h.assertFalse(HandshakeRule.over(true, true, HandshakeRule.GRACE_TICKS + 5), "over while riding, after the grace");
        // never riding within the grace: over
        h.assertTrue(HandshakeRule.over(false, false, HandshakeRule.GRACE_TICKS), "kept waiting past the grace");
        // riding seen, then lost (got down, the host gone): over at once
        h.assertTrue(HandshakeRule.over(false, true, 0), "went on after getting down");
        h.succeed();
    }

    /** The saw used on an armour stand (a living thing that is not a creature) says what it is for. */
    @GameTest(template = "platform")
    public static void theSawOnAnArmourStandSaysWhatItIsFor(GameTestHelper h) {
        var p = TestPlayers.protectedPlayer(h, new BlockPos(7, 2, 7));
        var stand = h.spawn(EntityType.ARMOR_STAND, new BlockPos(7, 2, 9));
        p.setItemInHand(InteractionHand.MAIN_HAND,
                new ItemStack(ModRegistry.SURGICAL_SAW.get()));
        // a click on an armour stand reaches the server first as an interaction at a point on it (the stand's own)
        var result = CommonHooks.onInteractEntityAt(p, stand, stand.position().add(0, 1, 0),
                InteractionHand.MAIN_HAND);
        h.assertTrue(result != null && !result.consumesAction(), "the stand took the saw's click: " + result);
        h.assertValueEqual(Refusals.lastDelivered(p), "saw.furniture", "saw refusal for a hit on the armour stand");
        // A second click by the same player would reuse the previous refusal during its cooldown.
        var other = TestPlayers.protectedPlayer(h, new BlockPos(8, 2, 7));
        other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.SURGICAL_SAW.get()));
        h.assertTrue(Refusals.lastDelivered(other) == null, "fresh player already has a refusal");
        other.interactOn(stand, InteractionHand.MAIN_HAND);
        h.assertValueEqual(Refusals.lastDelivered(other), "saw.furniture", "plain saw interaction with an armour stand");
        TestPlayers.done(h, p, other);
    }
}
