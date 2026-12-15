package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.Advance;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.clarity.Guideposts;
import com.coolfreeze23.headinajar.clarity.MemoQueue;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class CareerPathsGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);
    private static final Memos.Memo JOBS = Memos.Memo.NEXT_JOBS;

    private static void keys(Component line, List<String> keys) {
        if (line.getContents() instanceof TranslatableContents text) {
            keys.add(text.getKey());
            for (Object arg : text.getArgs()) if (arg instanceof Component part) keys(part, keys);
        }
        HoverEvent hover = line.getStyle().getHoverEvent();
        if (hover != null && hover.getValue(HoverEvent.Action.SHOW_TEXT) != null) {
            keys.add("hover:begin");
            keys(hover.getValue(HoverEvent.Action.SHOW_TEXT), keys);
            keys.add("hover:end");
        }
        for (Component sibling : line.getSiblings()) keys(sibling, keys);
    }

    /** Check the translated messages actually sent to the reader. */
    private static List<String> chat(ServerPlayer player) {
        List<String> keys = new ArrayList<>();
        var channel = (EmbeddedChannel) player.connection.getConnection().channel();
        for (Object packet; (packet = channel.readOutbound()) != null; ) {
            if (packet instanceof ClientboundSystemChatPacket line && !line.overlay()) keys(line.content(), keys);
        }
        return keys;
    }

    private static JarState operated(ServerPlayer p) {
        JarState state = FormActions.state(p);
        state.setForm(Form.LINKED);
        state.fillJar();
        state.setHeadAt(JarState.HEAD_PLACED);
        Advance.grant(p, "separated");
        return state;
    }

    // Separate batch so another test's operating chair cannot silence the pager within 32 blocks.
    @GameTest(template = "platform", batch = "career_paths")
    public static void optionalWorkWaitsForSafetyAndOmitsJobsFinishedWhileWaiting(GameTestHelper h) {
        var p = TestPlayers.at(h, "Options", FLOOR);
        try {
            JarState state = operated(p);
            Guideposts.check(p);
            h.assertTrue(Memos.told(p, Memos.Memo.HEAD_LEFT) == 1 && Memos.told(p, JOBS) == 0, "Jobs displaced the head warning");
            state.setCarryingHead(true);
            Guideposts.check(p);
            h.assertTrue(Memos.told(p, JOBS) == 0, "A stale job list was queued before the minute elapsed");
            Advance.grant(p, "non_human_resources");
            MemoQueue.backdate(p, MemoQueue.SPACING);
            state.setRollTicks(20);
            Guideposts.check(p);
            h.assertTrue(Memos.told(p, JOBS) == 0, "A recovering patient was offered overtime");
            state.setRollTicks(0);
            Guideposts.check(p);
            var line = chat(p);
            // Advancement chat contains its own hover text. Inspect the invitation alone.
            int invitation = line.indexOf("memo.headinajar.openings");
            h.assertTrue(invitation >= 0, "Missing overtime invitation");
            var details = line.subList(invitation, line.size());
            int begin = details.indexOf("hover:begin"), end = details.indexOf("hover:end");
            for (String job : List.of("memo.headinajar.job.sample", "memo.headinajar.job.gantry")) {
                h.assertTrue(begin >= 0 && details.indexOf(job) > begin && details.lastIndexOf(job) < end,
                        "Overtime assignments must only appear on hover " + details);
            }
            h.assertTrue(line.contains(JOBS.key()) && line.contains("memo.headinajar.from")
                    && line.contains("item.headinajar.syringe") && line.contains("block.headinajar.centrifuge")
                    && line.contains("block.headinajar.assembly_gantry") && !line.contains("memo.headinajar.job.hire"),
                    "Wrong unfinished branches " + line);
            Guideposts.forget(p);
            MemoQueue.backdate(p, MemoQueue.SPACING);
            Guideposts.check(p);
            h.assertTrue(Memos.told(p, JOBS) == 1, "The invitation repeated");
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform", batch = "career_paths")
    public static void onlyAnEquippedJarWithSuppliesGetsTheRemainingJob(GameTestHelper h) {
        var p = TestPlayers.at(h, "Armed", FLOOR);
        try {
            Advance.grant(p, "apology_to_the_cow");
            Advance.grant(p, "assembled");
            JarState state = operated(p);
            state.setForm(Form.JAR);
            state.setSlots(3);
            state.setModule(0, new ItemStack(ModRegistry.MODULES.get(ModuleType.MANIPULATOR_ARM).get()));
            state.setCharge(state.chargeCapacity() / 3);
            Guideposts.check(p);
            h.assertTrue(Memos.told(p, JOBS) == 0, "Almost flat jar offered overtime");
            state.setCharge(state.chargeCapacity());
            Guideposts.check(p);
            var line = chat(p);
            h.assertTrue(line.contains(JOBS.key()) && line.contains("item.headinajar.staff_lanyard")
                    && !line.contains("memo.headinajar.job.sample") && !line.contains("memo.headinajar.job.gantry"),
                    "The only opening should be hiring " + line);
        } finally {
            p.server.getPlayerList().remove(p);
        }
        h.succeed();
    }

    @GameTest(template = "platform", batch = "career_paths")
    public static void oldCareersAndAnEmptyShortlistStayQuiet(GameTestHelper h) {
        var veteran = TestPlayers.at(h, "Veteran", FLOOR);
        var busy = TestPlayers.at(h, "Busy", FLOOR.east(2));
        try {
            Advance.grant(veteran, "separated"); // existing progress, no operation in this session
            FormActions.state(veteran).setForm(Form.LINKED);
            FormActions.state(veteran).setCarryingHead(true);
            Guideposts.check(veteran);
            h.assertTrue(Memos.told(veteran, JOBS) == 0, "Existing career got a new invitation");
            Advance.grant(busy, "non_human_resources");
            Advance.grant(busy, "out_for_blood");
            busy.getAdvancements().award(busy.server.getAdvancements().get(HeadInAJar.id("gantry")), "placed");
            operated(busy).setForm(Form.BODY);
            Guideposts.check(busy);
            h.assertTrue(Memos.told(busy, JOBS) == 0, "Empty invitation");
        } finally {
            veteran.server.getPlayerList().remove(veteran);
            busy.server.getPlayerList().remove(busy);
        }
        h.succeed();
    }

    private static int broth(CerebralArrayBlockEntity board) {
        return board.broth().getFluidInTank(0).getAmount();
    }

    @GameTest(template = "platform", batch = "career_paths", timeoutTicks = 100)
    public static void longerLunchSavesOnlyOneMillibucketWithAFedQuorum(GameTestHelper h) {
        var level = h.getLevel();
        // Choose a position whose automatic five-minute vote cannot replace the scheduled motions.
        long untilVote = Math.floorMod(h.absolutePos(FLOOR).asLong() - level.getGameTime() - 10, CerebralArrayBlockEntity.VOTE_TICKS);
        BlockPos place = untilVote <= 100 ? FLOOR.south(2) : FLOOR;
        h.setBlock(place, ModRegistry.CEREBRAL_ARRAY.get());
        var board = (CerebralArrayBlockEntity) h.getBlockEntity(place);
        var head = JarredHeadItem.of(EntityType.ZOMBIE.create(level));
        for (int i = 0; i < 5; i++) board.items().setStackInSlot(i, head.copy());
        board.broth().fill(new FluidStack(ModFluids.BROTH.source.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        var witness = TestPlayers.at(h, "Lunch", FLOOR.north(3));
        int lunch = 1;
        h.assertValueEqual(CerebralArrayBlockEntity.motion(lunch), "lunch", "Lunch motion");
        board.callVote(level, 2, lunch);
        h.runAfterDelay(24, () -> {
            h.assertTrue(board.brothAfterLunch(level.getGameTime(), 5) == 5 && !chat(witness).contains("array.headinajar.lunch"),
                    "A failed vote paid for lunch");
            board.callVote(level, 3, lunch);
        });
        h.runAfterDelay(38, () -> {
            var line = chat(witness);
            h.assertTrue(line.contains("array.headinajar.motion.lunch") && line.contains("array.headinajar.lunch"), "Missing lunch feedback " + line);
            int before = broth(board);
            var saved = board.saveWithoutMetadata(level.registryAccess());
            long through = saved.getLong("LunchThrough");
            var loaded = new CerebralArrayBlockEntity(board.getBlockPos(), board.getBlockState());
            loaded.loadWithComponents(saved, level.registryAccess());
            h.assertTrue(through > level.getGameTime() + 1180 && through <= level.getGameTime() + 1200
                    && loaded.brothAfterLunch(through, 5) == 4 && loaded.brothAfterLunch(through + 1, 5) == 5,
                    "Reload lost or extended the one-minute lunch");
            h.assertTrue(loaded.brothAfterLunch(through, 2) == 1 && loaded.brothAfterLunch(through, 1) == 1,
                    "Lunch removed the last mB after other discounts");
            board.callVote(level, 5, lunch);
            h.runAfterDelay(20, () -> {
                h.assertTrue(before - broth(board) == 4 && board.output() == board.potential(), "Lunch changed output or the wrong amount of broth");
                h.assertTrue(board.saveWithoutMetadata(level.registryAccess()).getLong("LunchThrough") == through
                        && !chat(witness).contains("array.headinajar.lunch"), "Repeated vote extended lunch");
                board.items().setStackInSlot(4, ItemStack.EMPTY);
                h.assertTrue(board.brothAfterLunch(level.getGameTime(), 4) == 4, "Four heads kept the discount");
                board.items().setStackInSlot(4, head.copy());
                board.broth().drain(1000, IFluidHandler.FluidAction.EXECUTE);
                h.runAfterDelay(21, () -> {
                    h.assertTrue(board.output() == 0, "An empty urn still produced power");
                    level.getServer().getPlayerList().remove(witness);
                    h.succeed();
                });
            });
        });
    }
}
