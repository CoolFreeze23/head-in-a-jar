package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.HeadRegistry;
import com.coolfreeze23.headinajar.form.NeuroLink;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.3, Head in the Clouds (3.18), with or without the supplier: the link's cloud row applies to anyone flying
 * through the cloud band, and to nobody else (a player standing at cloud height, or flying above or below it, keeps
 * every number it had); the memo; and the advancement for a linked body flying in cloud with its head far below.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CloudLinkGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer separated(GameTestHelper h, String name, ItemStack goggles) {
        ServerPlayer p = TestPlayers.at(h, name, FLOOR);
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), goggles, new ItemStack(ModRegistry.COLLAR_CAM.get()),
                h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east(2))), null), "separate failed");
        h.assertValueEqual(FormActions.state(p).form(), Form.LINKED, "the form after the chair");
        return p;
    }

    private static void at(ServerPlayer p, double y) {
        p.moveTo(p.getX(), y, p.getZ());
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    /** x0.9 flying through the band; nothing standing in it, nothing flying below or above it. */
    @GameTest(template = "platform")
    public static void theLinkTakesTheCloudsOnlyInFlight(GameTestHelper h) {
        ServerPlayer p = separated(h, "Cloud", new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
        double y = Airship.CLOUD_BOTTOM - 0.5;
        at(p, y);
        h.assertTrue(Airship.inCloudBand(p), "setup: in the band at " + p.getY());
        double standing = NeuroLink.environment(p);
        p.getAbilities().flying = true;
        double flying = NeuroLink.environment(p);
        h.assertTrue(Math.abs(flying - standing * NeuroLink.CLOUD_COVER) < 1e-9, "flying in cloud: " + flying + " against " + standing);
        // below and above the band, flight changes nothing
        for (double other : new double[]{150, Airship.CLOUD_BOTTOM + Airship.CLOUD_DEPTH + 0.5}) {
            at(p, other);
            h.assertFalse(Airship.inCloudBand(p), "setup: out of the band at " + other);
            double f = NeuroLink.environment(p);
            p.getAbilities().flying = false;
            double g = NeuroLink.environment(p);
            p.getAbilities().flying = true;
            h.assertTrue(Math.abs(f - g) < 1e-9, "flying at " + other + " changed the link: " + f + " against " + g);
        }
        // a player who never flies keeps every number, cloud or no cloud
        p.getAbilities().flying = false;
        at(p, y);
        h.assertTrue(!Airship.flying(p) && Math.abs(NeuroLink.environment(p) - standing) < 1e-9, "standing in cloud changed the link");
        done(h, p);
    }

    /**
     * Flying linked in the band with the head 48+ blocks below and the link above 50%: the memo and Head in the Clouds.
     * Quantum Goggles hold the link at any distance, so the height is what is tested.
     */
    @GameTest(template = "platform")
    public static void headInTheCloudsIsEarnedInTheClouds(GameTestHelper h) {
        ServerPlayer p = separated(h, "Nimbus", new ItemStack(ModRegistry.QUANTUM_GOGGLES.get()));
        AdvancementHolder adv = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id("head_in_the_clouds"));
        if (adv == null) throw new GameTestAssertException("no advancement head_in_the_clouds");
        // on the ground: nothing
        tick(p);
        h.assertFalse(p.getAdvancements().getOrStartProgress(adv).isDone(), "earned on the ground");
        at(p, Airship.CLOUD_BOTTOM);
        tick(p);
        h.assertFalse(p.getAdvancements().getOrStartProgress(adv).isDone(), "earned standing in the clouds (not flying)");
        // creative flight (a survival mock may not fly, and the server would ground it)
        p.getAbilities().mayfly = true;
        p.getAbilities().flying = true;
        tick(p);
        tick(p);
        h.assertTrue(FormActions.state(p).quality() > 50, "setup: the link is " + FormActions.state(p).quality());
        var head = HeadRegistry.get(p).head(p.getUUID());
        h.assertTrue(p.getAdvancements().getOrStartProgress(adv).isDone(), "not earned flying linked in the clouds: y " + p.getY() + ", in band "
                + Airship.inCloudBand(p) + ", flying " + Airship.flying(p) + ", link " + FormActions.state(p).quality() + ", head "
                + (head == null ? "none" : head.where() + " at " + head.spot().pos()));
        h.assertTrue(Memos.told(p, Memos.Memo.CLOUD_COVER) > 0, "no cloud memo");
        done(h, p);
    }

    /** A player tick on a tenth tick (the link and the cloud checks run every ten). */
    private static void tick(ServerPlayer p) {
        p.tickCount = (p.tickCount / 10 + 1) * 10;
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p));
    }
}
