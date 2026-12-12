package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.DownsizingTank;
import com.coolfreeze23.headinajar.form.Downsizing;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.machine.MachineLamp;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.4, the Downsizing Tank: a creature's head wrung to a Reduced Jar through a dry sponge (its file noted, its
 * morale docked), the heads and sponges it refuses, and a player's own jar admitted, downsized, and interrupted when it
 * leaves the vat. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class DownsizingTankGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    /** A Tank on the floor (both cells) with power, a dry sponge and a bottle of saline loaded. */
    private static DownsizingTank tank(GameTestHelper h) {
        h.setBlock(FLOOR, ModRegistry.DOWNSIZING_TANK.get());
        // the top cell as in a world (its cap is over the jar's head: admission must fit the jar, not a standing body)
        h.assertTrue(com.coolfreeze23.headinajar.machine.TallMachine.ensureTop(h.getLevel(), h.absolutePos(FLOOR)), "setup: no top cell");
        DownsizingTank t = (DownsizingTank) h.getBlockEntity(FLOOR);
        t.energy().set(DownsizingTank.CAPACITY);
        t.items().setStackInSlot(DownsizingTank.SPONGE, new ItemStack(Items.SPONGE));
        t.items().setStackInSlot(DownsizingTank.SALINE, new ItemStack(ModRegistry.SALINE_BOTTLE.get()));
        return t;
    }

    private static void run(GameTestHelper h, DownsizingTank t, int ticks) {
        for (int i = 0; i < ticks; i++) DownsizingTank.serverTick(h.getLevel(), t.getBlockPos(), t.getBlockState(), t);
    }

    private static ItemStack head(GameTestHelper h, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel());
        ItemStack head = JarredHeadItem.of(mob);
        mob.discard();
        return head;
    }

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void tankGaugeFollowsEveryLampState(GameTestHelper h) {
        DownsizingTank tank = tank(h);
        for (MachineLamp lamp : MachineLamp.values()) {
            h.setBlock(FLOOR, tank.getBlockState().setValue(MachineLamp.LAMP, lamp));
            h.assertValueEqual(h.getBlockState(FLOOR.above()).getValue(MachineLamp.LAMP), lamp,
                    "Tank cap must show the active lamp");
        }
        h.succeed();
    }

    /** A cat's head on the payroll goes in a Life Support Jar and comes out in a Reduced Jar, noted and a little sadder. */
    @GameTest(template = "platform", timeoutTicks = 200)
    public static void aCatHeadIsDownsized(GameTestHelper h) {
        ServerPlayer boss = SawTableGameTests.player(h, FLOOR.east(3));
        DownsizingTank t = tank(h);
        ItemStack head = head(h, EntityType.CAT);
        StaffFile f = Staff.create(h.getLevel().getServer(), h.getLevel(), EntityType.CAT);
        f.morale = 50;
        Staff.employ(f, boss);
        Staff.write(head, f);
        t.items().setStackInSlot(DownsizingTank.HEAD, head);
        run(h, t, DownsizingTank.TICKS - 1);
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.OUT_HEAD).isEmpty(), "finished a tick early");
        run(h, t, 1);
        ItemStack out = t.items().getStackInSlot(DownsizingTank.OUT_HEAD);
        h.assertTrue(Downsizing.reduced(out), "the head did not come out in a Reduced Jar: " + JarredHeadItem.jar(out));
        h.assertValueEqual(JarredHeadItem.jar(out), "headinajar:reduced_jar", "the recorded jar");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.HEAD).isEmpty(), "the head is still in the vat");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.OUT_SPONGE).is(Items.WET_SPONGE), "no wet sponge out");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.SPONGE).isEmpty(), "the dry sponge is still in the tray");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.OUT_BOTTLE).is(Items.GLASS_BOTTLE), "the saline's bottle did not come back");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.SALINE).isEmpty(), "the saline was not used");
        StaffFile after = Staff.of(out);
        h.assertTrue(after != null && after.history.stream().anyMatch(e -> e.k().equals("downsized")), "no history line");
        h.assertValueEqual(after.morale, 50 - Downsizing.MORALE, "the morale");
        h.assertValueEqual(t.energy().getEnergyStored(), DownsizingTank.CAPACITY - DownsizingTank.TICKS * DownsizingTank.FE_PER_TICK, "the energy used");
        done(h, boss);
    }

    /** What the Tank will not take: a head that needs a heavier jar, a head already downsized, a wet sponge, no sponge. */
    @GameTest(template = "platform", timeoutTicks = 100)
    public static void theTankRefuses(GameTestHelper h) {
        DownsizingTank t = tank(h);
        // a ravager's head needs a Reinforced Jar: management is not downsized
        ItemStack heavy = head(h, EntityType.RAVAGER);
        h.assertValueEqual(Downsizing.refusal(heavy), "downsizing.heavy", "the ravager's refusal");
        t.items().setStackInSlot(DownsizingTank.HEAD, heavy);
        run(h, t, 40);
        refused(h, t, heavy, "a heavy head");
        // a head already in a Reduced Jar
        ItemStack small = Downsizing.downsize(head(h, EntityType.CAT), h.getLevel());
        t.items().setStackInSlot(DownsizingTank.HEAD, small);
        run(h, t, 40);
        refused(h, t, small, "a downsized head");
        // a cat's head, but the sponge is wet
        ItemStack cat = head(h, EntityType.CAT);
        t.items().setStackInSlot(DownsizingTank.HEAD, cat);
        t.items().setStackInSlot(DownsizingTank.SPONGE, new ItemStack(Items.WET_SPONGE));
        run(h, t, 40);
        refused(h, t, cat, "a wet sponge");
        // and with no sponge at all
        t.items().setStackInSlot(DownsizingTank.SPONGE, ItemStack.EMPTY);
        run(h, t, 40);
        refused(h, t, cat, "no sponge");
        h.assertValueEqual(t.energy().getEnergyStored(), DownsizingTank.CAPACITY, "power spent on refused work");
        h.succeed();
    }

    private static void refused(GameTestHelper h, DownsizingTank t, ItemStack head, String what) {
        h.assertTrue(t.progress() == 0, what + ": the run started");
        h.assertTrue(t.stall() == com.coolfreeze23.headinajar.menu.MachineMenu.NO_INPUT, what + ": not stalled for its input (" + t.stall() + ")");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.OUT_HEAD).isEmpty(), what + ": a head came out");
        h.assertTrue(ItemStack.matches(t.items().getStackInSlot(DownsizingTank.HEAD), head), what + ": the head changed");
    }

    /** A player's own jar Uses the Tank, is admitted, stands still a minute and comes out reduced; the third module is surplus. */
    @GameTest(template = "platform", timeoutTicks = 200)
    public static void aPlayersOwnHeadIsDownsized(GameTestHelper h) {
        DownsizingTank t = tank(h);
        ServerPlayer p = TestPlayers.at(h, "Tank", FLOOR.north(2));
        h.assertTrue(FormActions.detach(p, 3), "setup: detach failed");
        JarState state = FormActions.state(p);
        state.setModule(2, new ItemStack(ModRegistry.module(ModuleType.TELEKINESIS)));
        t.admit(p);
        h.assertTrue(p.getUUID().equals(t.occupant()), "the jar was not admitted: " + com.coolfreeze23.headinajar.feedback.Refusals.lastDelivered(p));
        h.assertTrue(t.inVat(p), "the jar is not in the vat");
        h.assertTrue(state.form() == Form.JAR, "not a jar");
        run(h, t, DownsizingTank.TICKS);
        h.assertTrue(t.occupant() == null, "still an occupant after the run");
        h.assertTrue(state.reduced(), "the player's head is not reduced");
        h.assertValueEqual(state.slots(), Downsizing.SLOTS, "the module slots");
        h.assertValueEqual(state.maxSaline(), Downsizing.SALINE, "the saline capacity");
        h.assertValueEqual(state.maxIntegrity(), Downsizing.INTEGRITY, "the integrity");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.OUT_MODULE).is(ModRegistry.module(ModuleType.TELEKINESIS)), "the surplus module is not in the tray");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.OUT_SPONGE).is(Items.WET_SPONGE), "no wet sponge out");
        // a second Use: already downsized, refused
        t.admit(p);
        h.assertTrue(t.occupant() == null, "a reduced head was admitted again");
        h.assertValueEqual(com.coolfreeze23.headinajar.feedback.Refusals.lastDelivered(p), "downsizing.already", "the second Use's refusal");
        done(h, p);
    }

    /** Leaving the vat mid-run interrupts it: the head unchanged, the sponge wet, the saline kept. */
    @GameTest(template = "platform", timeoutTicks = 200)
    public static void leavingTheVatInterrupts(GameTestHelper h) {
        DownsizingTank t = tank(h);
        ServerPlayer p = TestPlayers.at(h, "Tank", FLOOR.north(2));
        h.assertTrue(FormActions.detach(p, 3), "setup: detach failed");
        t.admit(p);
        h.assertTrue(p.getUUID().equals(t.occupant()), "the jar was not admitted: " + com.coolfreeze23.headinajar.feedback.Refusals.lastDelivered(p));
        run(h, t, 300);
        h.assertTrue(t.progress() == 300, "the run did not advance: " + t.progress());
        var away = h.absoluteVec(net.minecraft.world.phys.Vec3.atBottomCenterOf(FLOOR.north(3)));
        p.teleportTo(away.x, away.y, away.z);
        run(h, t, 1);
        h.assertTrue(t.occupant() == null && t.progress() == 0, "the run went on without its patient");
        h.assertTrue(!FormActions.state(p).reduced(), "the head was downsized anyway");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.OUT_SPONGE).is(Items.WET_SPONGE)
                && t.items().getStackInSlot(DownsizingTank.SPONGE).isEmpty(), "the sponge did not come out wet");
        h.assertTrue(t.items().getStackInSlot(DownsizingTank.SALINE).is(ModRegistry.SALINE_BOTTLE.get()), "the saline was used");
        done(h, p);
    }
}
