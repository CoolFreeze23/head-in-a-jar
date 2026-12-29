package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.block.SafetyPlacardBlock;
import com.coolfreeze23.headinajar.block.TreadmillBlock;
import com.coolfreeze23.headinajar.block.TreadmillBlockEntity;
import com.coolfreeze23.headinajar.block.TreadmillRate;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.host.HostData;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.coolfreeze23.headinajar.gametest.TestPlayers.done;
import static com.coolfreeze23.headinajar.gametest.TestPlayers.protectedPlayer;

/**
 * 0.8.3's paperwork and placards with the supplier's creatures: the induction notices in the cycle, the Board's airship
 * motions on the floor, the Treadmill's line for a happy ghast. 0.8.4's: the copper notices after the induction ones,
 * "a statue of the chairman" turning a real statue, the golem's own complaints and the staff's about automation.
 * Registered only when every new arrival is (as {@link SuppliedMachineGameTests} is). {@code platform}: 15 x 6 x 15, the
 * floor's top at helper y 1.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class SuppliedPaperworkGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(SuppliedPaperworkGameTests.class);
    }

    private static EntityType<?> happyGhast() {
        return Airship.happyGhastType().orElseThrow(() -> new GameTestAssertException("no happy ghast"));
    }

    /** With new arrivals on file, the induction notices 24 to 26 follow 23, then the copper ones 27 to 29; real uses walk them and back to 0. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void theInductionNoticesFollowTheGhastOnes(GameTestHelper h) {
        h.assertValueEqual(java.util.Arrays.toString(SafetyPlacardBlock.cycle()),
                "[0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29]", "the cycle");
        BlockPos at = FLOOR;
        h.setBlock(at.north(), Blocks.STONE);
        h.setBlock(at, SafetyPlacardBlock.withNotice(ModRegistry.SAFETY_PLACARD.get().defaultBlockState().setValue(SafetyPlacardBlock.FACING, Direction.SOUTH), 23));
        ServerPlayer p = protectedPlayer(h, FLOOR.south(2));
        BlockPos abs = h.absolutePos(at);
        StringBuilder seen = new StringBuilder();
        for (int i = 0; i < 7; i++) {
            h.getLevel().getBlockState(abs).useWithoutItem(h.getLevel(), p, new BlockHitResult(Vec3.atCenterOf(abs), Direction.SOUTH, abs, false));
            BlockState now = h.getBlockState(at);
            seen.append(SafetyPlacardBlock.notice(now)).append(now.is(ModRegistry.SAFETY_PLACARD.get()) ? "p " : "a ");
        }
        h.assertValueEqual(seen.toString(), "24a 25a 26a 27a 28a 29a 0p ", "the notices after 23 (a: the addendum, p: the placard)");
        done(h, p);
    }

    /** A Board votes on "a company airship" and carries it, with its line. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 60)
    public static void theBoardVotesOnACompanyAirship(GameTestHelper h) {
        h.assertTrue(CerebralArrayBlockEntity.ghastsOnFile(), "the happy ghast is not on file");
        h.setBlock(FLOOR, ModRegistry.CEREBRAL_ARRAY.get());
        CerebralArrayBlockEntity a = (CerebralArrayBlockEntity) h.getBlockEntity(FLOOR);
        for (int i = 0; i < 5; i++) a.items().setStackInSlot(i, JarredHeadItem.of(EntityType.COW.create(h.getLevel())));
        a.callVote(h.getLevel(), 3, 10);
        h.assertValueEqual(a.kit().eventParam(CerebralArrayBlockEntity.EV_VOTE) >> 8, 10, "the motion the cards were told");
        h.assertValueEqual(Language.getInstance().getOrDefault("array.headinajar.motion.airship"), "a company airship", "the motion's line");
        h.runAfterDelay(15, () -> {
            h.assertValueEqual(a.lastVote(), "array.headinajar.vote", "vote message for the airship motion");
            h.succeed();
        });
    }

    private static BlockState statue(Direction facing) {
        var block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getOptional(net.minecraft.resources.ResourceLocation.withDefaultNamespace("copper_golem_statue"))
                .orElseThrow(() -> new GameTestAssertException("no copper golem statue"));
        return com.coolfreeze23.headinajar.copper.CopperPaperwork.withFacing(block.defaultBlockState(), facing);
    }

    /**
     * 0.8.4: a Board carries "a statue of the chairman" and the nearest copper golem statue (of two) turns to face it, as
     * the same block with the same block entity (anything kept on it stays); carried again, it is already facing.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 80)
    public static void aStatueOfTheChairmanTurnsTheNearestStatue(GameTestHelper h) {
        h.assertTrue(CerebralArrayBlockEntity.copperOnFile(), "the copper golem is not on file");
        h.assertValueEqual(CerebralArrayBlockEntity.motion(14), "chairman", "motion 14");
        h.setBlock(FLOOR, ModRegistry.CEREBRAL_ARRAY.get());
        CerebralArrayBlockEntity a = (CerebralArrayBlockEntity) h.getBlockEntity(FLOOR);
        for (int i = 0; i < 5; i++) a.items().setStackInSlot(i, JarredHeadItem.of(EntityType.COW.create(h.getLevel())));
        BlockPos near = FLOOR.east(3), far = FLOOR.west(5).north(2);
        h.setBlock(near, statue(Direction.NORTH));
        h.setBlock(far, statue(Direction.NORTH));
        h.assertTrue(com.coolfreeze23.headinajar.copper.Copper.isStatue(h.getBlockState(near)), "the statue block is not in the statues' tag");
        var kept = h.getBlockEntity(near);
        h.assertTrue(kept != null, "the statue has no block entity");
        kept.getPersistentData().putString("headinajar_test", "kept");
        a.callVote(h.getLevel(), 5, 14);
        h.runAfterDelay(15, () -> {
            h.assertValueEqual(a.lastVote(), "array.headinajar.vote", "vote message for the chairman motion");
            h.assertValueEqual(com.coolfreeze23.headinajar.copper.CopperPaperwork.lastChairman, com.coolfreeze23.headinajar.copper.CopperPaperwork.TURNED, "the chairman's line");
            h.assertValueEqual(com.coolfreeze23.headinajar.copper.CopperPaperwork.lastStatue, h.absolutePos(near), "the statue found");
            BlockState turned = h.getBlockState(near);
            // the Board is to the statue's west (in the test's own frame); the statue faces it
            h.assertValueEqual(com.coolfreeze23.headinajar.copper.Copper.facing(turned), h.getTestRotation().rotate(Direction.WEST), "the near statue's facing");
            h.assertValueEqual(com.coolfreeze23.headinajar.copper.Copper.facing(h.getBlockState(far)), h.getTestRotation().rotate(Direction.NORTH), "the far statue turned");
            h.assertTrue(h.getBlockEntity(near) == kept && "kept".equals(kept.getPersistentData().getString("headinajar_test")), "the statue's block entity was replaced");
            h.assertValueEqual(com.coolfreeze23.headinajar.copper.CopperPaperwork.chairman(h.getLevel(), h.absolutePos(FLOOR)),
                    com.coolfreeze23.headinajar.copper.CopperPaperwork.FACING, "carried again");
            h.succeed();
        });
    }

    /** 0.8.4: a copper golem in sight is automation; the golem's head complains in its own words (a chest, the union). */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void automationIsInSightAndTheGolemComplainsInItsOwnWords(GameTestHelper h) {
        EntityType<?> golem = com.coolfreeze23.headinajar.copper.Copper.golemType().orElseThrow(() -> new GameTestAssertException("no copper golem"));
        BlockPos desk = h.absolutePos(FLOOR);
        h.assertTrue(!com.coolfreeze23.headinajar.copper.CopperPaperwork.automationInSight(h.getLevel(), desk), "automation in sight before any golem");
        Entity g = h.spawn(golem, FLOOR.east(4));
        h.assertTrue(com.coolfreeze23.headinajar.copper.CopperPaperwork.automationInSight(h.getLevel(), desk), "a golem 4 blocks off is not in sight");
        h.assertValueEqual(com.coolfreeze23.headinajar.staff.StaffTable.lines(golem, "complaint.chair"), 1, "the golem's chair complaint on file");
        h.assertValueEqual(com.coolfreeze23.headinajar.staff.StaffTable.lines(golem, "complaint.union"), 1, "the golem's union complaint on file");
        var random = net.minecraft.util.RandomSource.create(84L);
        java.util.Set<String> said = new java.util.TreeSet<>();
        for (int i = 0; i < 400; i++) {
            var c = com.coolfreeze23.headinajar.block.HeadSpeak.complaint(golem, random, true);
            said.add(c[1].getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? t.getKey() : c[1].getString());
        }
        h.assertTrue(said.contains("complaint.headinajar.minecraft.copper_golem.chair") && said.contains("complaint.headinajar.minecraft.copper_golem.union"),
                "the golem's own words: " + said);
        h.assertTrue(said.stream().noneMatch(k -> k.endsWith(".automation")), "the golem complained about automation: " + said);
        h.assertValueEqual(Language.getInstance().getOrDefault("complaint.headinajar.minecraft.copper_golem.union"), "I am talking to the union. It is mostly cows.",
                "copper golem's union complaint");
        g.discard();
        h.succeed();
    }

    /** The Treadmill answers a happy ghast's body with its own line, not the ghast's. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aHappyGhastDoesNotDoCardio(GameTestHelper h) {
        TreadmillRate row = TreadmillRate.of(happyGhast());
        h.assertTrue(row != null && row.refuse().orElse("").equals("happy_ghast"), "the happy ghast's belt row: " + row);
        h.assertValueEqual(Language.getInstance().getOrDefault("refusal.headinajar.treadmill.happy_ghast"),
                "Happy ghasts do not do cardio either. They are already happy.", "Treadmill refusal for a happy ghast");
        BlockState state = ModRegistry.TREADMILL.get().defaultBlockState().setValue(TreadmillBlock.FACING, Direction.NORTH);
        BlockPos foot = new BlockPos(7, 2, 9);
        h.setBlock(foot, state);
        h.setBlock(foot.north(), state.setValue(TreadmillBlock.PART, TreadmillBlock.Part.HEAD));
        TreadmillBlockEntity belt = (TreadmillBlockEntity) h.getBlockEntity(foot);
        ServerPlayer p = protectedPlayer(h, new BlockPos(7, 2, 13));
        Vec3 seam = belt.seam();
        Entity e = happyGhast().create(h.getLevel());
        if (!(e instanceof Mob mob)) throw new GameTestAssertException("a happy ghast is not a mob");
        mob.moveTo(seam.x, seam.y, seam.z, 0, 0);
        mob.setPersistenceRequired();
        h.getLevel().addFreshEntity(mob);
        HostData data = Hosts.data(mob);
        data.host = true;
        data.freshness = 100;
        belt.report(p);
        h.assertTrue(belt.walker() == null, "the belt clocked in a happy ghast");
        h.assertValueEqual(Refusals.lastDelivered(p), "treadmill.happy_ghast", "the line for a happy ghast");
        mob.discard();
        done(h, p);
    }
}
