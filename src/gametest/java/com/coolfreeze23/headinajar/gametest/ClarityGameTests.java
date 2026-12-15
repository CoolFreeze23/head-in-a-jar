package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.ChargingDockBlock;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.clarity.Guideposts;
import com.coolfreeze23.headinajar.clarity.MemoQueue;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.entity.HeadlessBody;
import com.coolfreeze23.headinajar.feedback.Nudge;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.host.HostDefinition;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.Handbook;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.menu.JarMenu;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * What tells a player what they are and what to do next: the career ladder's steps, DOLORES's memos, the handbook's
 * written edition, and the names the rider's HUD shows. Each goes through the path the game itself takes: the player's
 * tick event, a real slot click, a real block placement, the advancement being awarded.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ClarityGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ServerPlayer player(GameTestHelper h, BlockPos at) {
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

    /** The server's once-a-second look, as the player's own tick event delivers it. */
    private static void second(ServerPlayer p) {
        p.tickCount = (p.tickCount / 20 + 1) * 20;
        NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p));
    }

    private static boolean earned(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        if (holder == null) throw new net.minecraft.gametest.framework.GameTestAssertException("no advancement " + id);
        return p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    private static int memos(ServerPlayer p, Memos.Memo memo) {
        // delivered, or waiting its turn (a memo less than a minute after the last waits)
        return Memos.told(p, memo);
    }

    // --- the career ladder ------------------------------------------------------------------------------------

    @GameTest(template = "platform")
    public static void ladderStepsFollowWhatThePlayerDoes(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        // the first step is an item: Surgical Steel in the pocket
        p.getInventory().add(new ItemStack(ModRegistry.SURGICAL_STEEL_INGOT.get()));
        p.inventoryMenu.broadcastChanges(); // as the server does every tick: the inventory's change reaches the advancement
        h.assertTrue(earned(h, p, "steel"), "Surgical Steel in the pocket did not earn Steel Yourself");
        // a placed block: the Separation Chair set down by a real use of its item, against a fed Galvanic Pile
        h.setBlock(FLOOR.east(4), ModRegistry.GALVANIC_PILE.get());
        ((com.coolfreeze23.headinajar.block.GalvanicPileBlockEntity) h.getBlockEntity(FLOOR.east(4))).energy().set(1000);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.SEPARATION_CHAIR_ITEM.get()));
        BlockPos at = h.absolutePos(FLOOR.east(3));
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at.below()).add(0, 0.5, 0), Direction.UP, at.below(), false));
        h.assertTrue(earned(h, p, "chair"), "placing a Separation Chair did not earn Take a Seat");
        // the jar's steps, from its own state: a module fitted through the jar menu's real slot click
        FormActions.detach(p, 3);
        Guideposts.forget(p);
        second(p);
        h.assertFalse(earned(h, p, "first_module"), "a bare jar was told it had a module");
        JarMenu menu = new JarMenu(1, p.getInventory());
        p.containerMenu = menu;
        menu.setCarried(new ItemStack(ModRegistry.MODULES.get(com.coolfreeze23.headinajar.module.ModuleType.MANIPULATOR_ARM).get()));
        menu.clicked(0, 0, ClickType.PICKUP, p);
        h.assertTrue(FormActions.state(p).has(com.coolfreeze23.headinajar.module.ModuleType.MANIPULATOR_ARM), "setup: the arm did not go in");
        h.assertTrue(earned(h, p, "first_module") && earned(h, p, "armed"), "a fitted arm missed credit until the next tick");
        second(p);
        // Restoring a saved value or a refund is not a charging action.
        JarState s = FormActions.state(p);
        s.setCharge(0);
        Guideposts.check(p);
        s.setCharge(s.chargeCapacity());
        Guideposts.check(p);
        var feed = menu.getSlot(JarState.MAX_SLOTS);
        feed.set(new ItemStack(Items.REDSTONE));
        h.assertFalse(earned(h, p, "charged"), "Restoring charge or feeding a full jar earned Plugged In");
        h.assertTrue(feed.hasItem(), "Full jar consumed redstone");
        s.setCharge(s.chargeCapacity() - 1);
        feed.setChanged();
        h.assertTrue(!feed.hasItem() && s.charge() == s.chargeCapacity(), "A one-FE top-up did not finish");
        h.assertTrue(earned(h, p, "charged"), "A real feed-slot top-up did not earn Plugged In");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void pickupAndRecoveryDoNotNeedAPreviousGuidepostTick(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()),
                new ItemStack(ModRegistry.RELAY_GOGGLES.get()), new ItemStack(ModRegistry.COLLAR_CAM.get()),
                h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east())), null), "separation failed");
        var head = h.getEntities(ModRegistry.HEAD_JAR.get()).get(0);
        h.assertFalse(FormActions.pickUpHead(p, head) || earned(h, p, "head_carried"), "credited a missing satchel");
        h.assertFalse(FormActions.suture(p, null) || earned(h, p, "reattached"), "credited a failed suture");
        p.getInventory().add(new ItemStack(ModRegistry.HEAD_SATCHEL.get()));
        h.assertTrue(FormActions.pickUpHead(p, head), "satchel did not collect head");
        // Resume with the head packed and sew it on before the first one-second poll after login.
        Guideposts.forget(p);
        h.assertTrue(FormActions.suture(p, null), "suture failed");
        Guideposts.check(p);
        h.assertTrue(earned(h, p, "head_carried") && earned(h, p, "reattached"), "missed the carry or recovery");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void quickShellRideCountsOnlyAsAShell(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        var rover = h.spawn(ModRegistry.ROVER.get(), FLOOR.east());
        h.assertFalse(FormActions.mountHost(p, rover) || earned(h, p, "shell"), "credited a refused mount");
        h.assertTrue(FormActions.detach(p, 3) && FormActions.mountHost(p, rover), "could not board Rover");
        FormActions.leaveHost(p);
        Guideposts.check(p);
        h.assertTrue(earned(h, p, "shell") && !earned(h, p, "hosted") && !earned(h, p, "boarded"),
                "brief shell ride missed Temp Agency or counted as a mob or mecha");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void dockCreditsTheFirstRealTransferFromAnExternalCable(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.east(2));
        h.setBlock(FLOOR, ModRegistry.CHARGING_DOCK.get());
        var cable = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, h.absolutePos(FLOOR), Direction.NORTH);
        h.assertTrue(cable != null, "Missing dock FE capability");
        FormActions.detach(p, 3);
        JarState state = FormActions.state(p);
        state.setCharge(0);
        Vec3 top = ChargingDockBlock.top(h.absolutePos(FLOOR));
        p.moveTo(top.x, top.y, top.z, 0, 0);
        h.assertTrue(cable.receiveEnergy(20, true) == 20, "Cable rejected simulated input");
        ChargingDockBlock.charge(p, state);
        h.assertTrue(!earned(h, p, "charged") && state.charge() == 0, "An empty dock charged the jar");
        cable.receiveEnergy(20, false);
        h.assertFalse(earned(h, p, "charged"), "Filling the dock counted before it charged the player");
        ChargingDockBlock.charge(p, state);
        h.assertTrue(earned(h, p, "charged") && state.charge() == 20 && cable.getEnergyStored() == 0,
                "A single tick of Pile power failed to charge the jar and earn Plugged In");
        done(h, p);
    }

    @GameTest(template = "platform", timeoutTicks = 60)
    public static void aLinkedOwnerGetsCreditWhenTheCradleChargesTheirHead(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR.east(2));
        h.setBlock(FLOOR, ModRegistry.CRADLE.get());
        var cradle = (LifeSupportCradleBlockEntity) h.getBlockEntity(FLOOR);
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()),
                new ItemStack(ModRegistry.RELAY_GOGGLES.get()), new ItemStack(ModRegistry.COLLAR_CAM.get()),
                h.absoluteVec(Vec3.atBottomCenterOf(FLOOR)), cradle), "Setup failed to dock the head");
        JarState state = FormActions.state(p);
        h.assertTrue(state.form() == Form.LINKED && !earned(h, p, "charged"), "Initial charge counted as a transfer");
        state.setCharge(state.chargeCapacity() - 1);
        cradle.energy().set(101); // 100 FE of upkeep, one FE for the jar
        h.runAfterDelay(22, () -> {
            h.assertTrue(state.charge() == state.chargeCapacity() && earned(h, p, "charged"),
                    "Cradle failed to credit a linked owner for the final FE");
            done(h, p);
        });
    }

    @GameTest(template = "platform")
    public static void aFlatArmGetsChargingAdviceOnBothInputPaths(GameTestHelper h) {
        ServerPlayer direct = player(h, FLOOR), forwarded = player(h, FLOOR.east(3));
        for (ServerPlayer p : List.of(direct, forwarded)) {
            FormActions.detach(p, 3);
            JarState state = FormActions.state(p);
            state.setModule(0, new ItemStack(ModRegistry.MODULES.get(ModuleType.MANIPULATOR_ARM).get()));
            state.setCharge(0);
            Guideposts.check(p);
            h.assertTrue(earned(h, p, "armed") && !state.has(ModuleType.MANIPULATOR_ARM),
                    "A fitted but unpowered arm must count as installed and stay offline");
            h.assertTrue(memos(p, Memos.Memo.NO_HANDS) == 0 && memos(p, Memos.Memo.CHARGE_LOW) == 1,
                    "The memo asked for another arm instead of a recharge");
        }
        Refusals.nudge(direct, Nudge.MINE);
        Refusals.fromClient(forwarded, "jar.arm_empty", -1);
        h.assertTrue(Refusals.lastDelivered(forwarded) == null, "A client injected a server-only refusal");
        Refusals.fromClient(forwarded, Nudge.CONTAINER, -1);
        h.assertValueEqual(Refusals.lastDelivered(direct), "jar.arm_empty", "Direct mining refusal");
        h.assertValueEqual(Refusals.lastDelivered(forwarded), "jar.arm_empty", "Forwarded container refusal");
        Refusals.fromClient(forwarded, "jar.refill_feed", -1);
        h.assertValueEqual(Refusals.lastDelivered(forwarded), "jar.refill_feed", "Lost the saline and glass hint");
        FormActions.state(direct).setModule(0, ItemStack.EMPTY);
        Refusals.nudge(direct, Nudge.MINE);
        h.assertValueEqual(Refusals.lastDelivered(direct), Nudge.MINE, "A missing arm needs the original fitting hint");
        done(h, direct, forwarded);
    }

    @GameTest(template = "platform")
    public static void staleArmAndChargeAdviceDoesNotReachThePlayer(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        Memos.send(p, Memos.Memo.WELCOME);
        FormActions.detach(p, 3);
        JarState state = FormActions.state(p);
        state.setCharge(0);
        Guideposts.check(p);
        h.assertTrue(MemoQueue.waiting(p, Memos.Memo.NO_HANDS) == 1 && MemoQueue.waiting(p, Memos.Memo.CHARGE_LOW) == 1,
                "Setup failed to queue arm and charge advice");
        state.setModule(0, new ItemStack(ModRegistry.MODULES.get(ModuleType.MANIPULATOR_ARM).get()));
        state.setCharge(state.chargeCapacity());
        MemoQueue.backdate(p, MemoQueue.SPACING);
        MemoQueue.tick(new PlayerTickEvent.Post(p));
        h.assertTrue(memos(p, Memos.Memo.NO_HANDS) == 0 && memos(p, Memos.Memo.CHARGE_LOW) == 0,
                "A fix made while the memo waited was ignored");
        state.setCharge(0);
        Guideposts.check(p);
        h.assertTrue(memos(p, Memos.Memo.CHARGE_LOW) == 1, "Skipping stale advice suppressed the next real warning");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void reattachmentClearsQueuedJarAdviceWithoutUsingItUp(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
                new ItemStack(ModRegistry.COLLAR_CAM.get()), h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east(2))), null), "separation failed");
        second(p);
        h.assertTrue(memos(p, Memos.Memo.HEAD_LEFT) == 1, "missing tray memo");
        h.assertTrue(FormActions.linkedToJar(p), "could not enter jar");
        JarState state = FormActions.state(p);
        state.setCharge(0);
        Guideposts.check(p);
        h.assertTrue(MemoQueue.waiting(p, Memos.Memo.NO_HANDS) == 1 && MemoQueue.waiting(p, Memos.Memo.CHARGE_LOW) == 1,
                "jar advice did not wait behind the tray memo");
        HeadlessBody body = (HeadlessBody) h.getLevel().getEntity(state.body());
        h.assertTrue(FormActions.suture(p, body) && state.form() == Form.BODY, "could not reattach");
        MemoQueue.backdate(p, MemoQueue.SPACING);
        MemoQueue.tick(new PlayerTickEvent.Post(p));
        h.assertTrue(memos(p, Memos.Memo.NO_HANDS) == 0 && memos(p, Memos.Memo.CHARGE_LOW) == 0,
                "a whole player received stale jar advice");
        h.assertTrue(FormActions.detach(p, 3), "could not enter a new jar");
        Guideposts.check(p);
        h.assertTrue(memos(p, Memos.Memo.NO_HANDS) == 1, "discarding a stale memo suppressed the next real one");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void refillingAPlacedHeadClearsQueuedDryingAdvice(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
                new ItemStack(ModRegistry.COLLAR_CAM.get()), h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.east(2))), null), "separation failed");
        second(p);
        JarState state = FormActions.state(p);
        state.setSaline(state.maxSaline() / 5);
        Guideposts.check(p);
        h.assertTrue(MemoQueue.waiting(p, Memos.Memo.HEAD_DRYING) == 1, "missing queued saline warning");
        state.setSaline(state.maxSaline());
        MemoQueue.backdate(p, MemoQueue.SPACING);
        MemoQueue.tick(new PlayerTickEvent.Post(p));
        h.assertTrue(memos(p, Memos.Memo.HEAD_DRYING) == 0 && !Memos.sent(p, Memos.Memo.HEAD_DRYING),
                "a warning about a refilled head was delivered or remembered");
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void orientationWaitsForTheFirstBlendAndHasTheNextSteps(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        h.assertTrue(Handbook.giveOnce(p), "No handbook on arrival");
        p.tick();
        second(p);
        h.assertFalse(earned(h, p, "root"), "The gift started Orientation Day on its own");
        p.getInventory().add(new ItemStack(ModRegistry.SURGICAL_STEEL_BLEND.get()));
        p.inventoryMenu.broadcastChanges();
        second(p);
        h.assertTrue(earned(h, p, "root"), "Making the blend did not start Orientation Day");
        h.assertFalse(Memos.sent(p, Memos.Memo.WELCOME), "An unsolicited welcome interrupted the first recipe");
        var server = h.getLevel().getServer().getAdvancements();
        h.assertValueEqual(server.get(HeadInAJar.id("steel")).value().parent().orElseThrow(),
                HeadInAJar.id("root"), "The first step should lead to the furnace");
        for (String id : List.of("powered", "stockroom", "saline", "departments")) {
            h.assertValueEqual(server.get(HeadInAJar.id(id)).value().parent().orElseThrow(),
                    HeadInAJar.id("steel"), id + " does not follow the first ingot");
        }
        h.assertTrue(server.get(HeadInAJar.id("signed")).value().parent().orElseThrow().equals(HeadInAJar.id("chair")), "signing does not follow the chair");
        done(h, p);
    }

    // --- DOLORES's memos --------------------------------------------------------------------------------------

    @GameTest(template = "platform")
    public static void memosComeOnceAtTheMomentsTheyAreAbout(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        second(p);
        h.assertTrue(memos(p, Memos.Memo.NO_HANDS) == 0, "a whole body was told it has no hands");
        FormActions.detach(p, 3);
        JarState s = FormActions.state(p);
        s.setCharge(s.chargeCapacity());
        second(p);
        second(p);
        h.assertTrue(memos(p, Memos.Memo.NO_HANDS) == 1, "the no-hands memo came " + memos(p, Memos.Memo.NO_HANDS) + " times");
        h.assertTrue(memos(p, Memos.Memo.CHARGE_LOW) == 0, "a full jar was told its charge is low");
        s.setCharge(s.chargeCapacity() / 5);
        second(p);
        h.assertTrue(memos(p, Memos.Memo.CHARGE_LOW) == 1, "a jar at a fifth was not told");
        // a linked body that left its head out (the chair's own result): told once that it drinks, then once that it dries
        ServerPlayer q = player(h, FLOOR.south(3));
        h.assertTrue(FormActions.separate(q, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
                new ItemStack(ModRegistry.COLLAR_CAM.get()), h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.south(5))), null), "setup: no separation");
        JarState t = FormActions.state(q);
        second(q);
        h.assertTrue(memos(q, Memos.Memo.HEAD_LEFT) == 1 && memos(q, Memos.Memo.HEAD_DRYING) == 0, "head left out: left "
                + memos(q, Memos.Memo.HEAD_LEFT) + ", drying " + memos(q, Memos.Memo.HEAD_DRYING) + " (form " + t.form() + ", head at "
                + t.headAt() + ", carried " + t.carryingHead() + ", saline " + t.saline() + "/" + t.maxSaline() + ")");
        t.setSaline(t.maxSaline() / 5);
        second(q);
        second(q);
        h.assertTrue(memos(q, Memos.Memo.HEAD_DRYING) == 1, "a drying head was told " + memos(q, Memos.Memo.HEAD_DRYING) + " times");
        // remembered where death can't reach it
        h.assertTrue(Memos.sent(q, Memos.Memo.HEAD_DRYING)
                && q.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getInt(Memos.SENT) != 0, "memos are not remembered past death");
        // the memo names keys as the reader bound them
        Component line = Memos.line(Memos.Memo.NO_HANDS, Component.keybind("key.headinajar.jar_menu"), Component.literal("x"));
        h.assertTrue(line.getString().length() > 0 && hasKeybind(line), "the memo names no key binding");
        done(h, p, q);
    }

    private static boolean hasKeybind(Component c) {
        if (c.getContents() instanceof net.minecraft.network.chat.contents.KeybindContents) return true;
        if (c.getContents() instanceof TranslatableContents t) {
            for (Object a : t.getArgs()) if (a instanceof Component ac && hasKeybind(ac)) return true;
        }
        for (Component s : c.getSiblings()) if (hasKeybind(s)) return true;
        return false;
    }

    @GameTest(template = "platform")
    public static void aFirstHostAndAFirstMechaAreExplained(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        FormActions.detach(p, 3);
        Zombie zombie = h.spawn(EntityType.ZOMBIE, FLOOR.east(2));
        zombie.setHealth(3);
        SurgicalSawItem.saw(p, new ItemStack(ModRegistry.SURGICAL_SAW.get()), zombie, InteractionHand.MAIN_HAND);
        h.assertTrue(Hosts.isHost(zombie), "setup: no host");
        h.assertTrue(FormActions.mountHost(p, zombie), "setup: could not ride the host");
        second(p);
        h.assertTrue(memos(p, Memos.Memo.FIRST_HOST) == 1, "riding a host for the first time was not explained");
        // a mecha's first assembly: the advancement the Gantry awards brings the boarding memo
        AdvancementHolder assembled = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id("assembled"));
        second(p);
        for (String c : assembled.value().criteria().keySet()) p.getAdvancements().award(assembled, c);
        second(p);
        h.assertTrue(memos(p, Memos.Memo.MECHA_BUILT) == 1, "a first mecha was not followed by how to board it");
        done(h, p);
    }

    // --- what the rider's HUD names, and the handbook -----------------------------------------------------------

    @GameTest(template = "platform")
    public static void everyHostAbilityHasAName(GameTestHelper h) {
        Language lang = Language.getInstance();
        List<String> missing = new ArrayList<>();
        for (HostDefinition def : Hosts.definitions().values()) {
            for (var a : List.of(def.primary(), def.secondary())) {
                a.ifPresent(ability -> {
                    if (!lang.has("ability.headinajar." + ability.type())) missing.add(ability.type());
                });
            }
        }
        for (Memos.Memo m : Memos.Memo.values()) if (!lang.has(m.key())) missing.add(m.key());
        h.assertTrue(missing.isEmpty(), "no name for " + missing);
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void onlyOurHandbookGetsTheStarterHint(GameTestHelper h) {
        ItemStack book = Handbook.copy(h.getLevel().getServer());
        h.assertTrue(Handbook.isHandbook(book), "The loaded handbook edition lost its starter hint");
        h.assertTrue(Language.getInstance().has("tooltip.headinajar.clarity.start"), "Missing starter hint");
        h.assertFalse(Handbook.isHandbook(new ItemStack(book.getItem())), "All books of this item type got the hint");
        ItemStack other = new ItemStack(Items.WRITTEN_BOOK);
        other.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
                Filterable.passThrough("Annual Report"), "Noggin & Sons", 0, List.of(), true));
        h.assertFalse(Handbook.isHandbook(other), "Another book by the same author got the hint");
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void theWrittenEditionHoldsTheWholeHandbook(GameTestHelper h) {
        var recipe = h.getLevel().getServer().getRecipeManager().byKey(Handbook.WRITTEN_RECIPE);
        if (recipe.isEmpty()) {
            // Patchouli is installed on this server, so the written edition's recipe is switched off: the gift is the
            // Patchouli book, built from the same text by the same generator
            h.assertTrue(Handbook.patchouli(), "neither edition's recipe loaded");
            h.succeed();
            return;
        }
        ItemStack book = recipe.get().value().getResultItem(h.getLevel().registryAccess());
        var content = book.get(DataComponents.WRITTEN_BOOK_CONTENT);
        h.assertTrue(content != null && content.pages().size() >= 80 && content.pages().size() <= 250,
                "the written edition has " + (content == null ? 0 : content.pages().size()) + " pages");
        // the contents page sends the reader to each chapter
        int links = 0;
        for (Component part : content.pages().get(1).raw().getSiblings()) {
            ClickEvent click = part.getStyle().getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.CHANGE_PAGE) links++;
        }
        h.assertTrue(links >= 9, "the contents page links " + links + " chapters");
        // every page's text is a translation (each reader's client shows it in their own language) that exists
        Language lang = Language.getInstance();
        for (var page : content.pages()) {
            for (Component part : page.raw().getSiblings()) {
                if (part.getContents() instanceof TranslatableContents t && !lang.has(t.getKey())) {
                    throw new net.minecraft.gametest.framework.GameTestAssertException("no text for " + t.getKey());
                }
            }
        }
        h.succeed();
    }

    // --- the first-day handbook never pushes aside what is in hand ---------------------------------------------------

    @GameTest(template = "platform")
    public static void theFirstDayHandbookLandsAwayFromTheHand(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        p.getInventory().selected = 8;
        p.getInventory().setItem(7, new ItemStack(net.minecraft.world.item.Items.BREAD));
        Handbook.giveToTestPlayers = true;
        try {
            NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(p));
        } finally {
            Handbook.giveToTestPlayers = false;
        }
        ItemStack want = Handbook.copy(h.getLevel().getServer());
        var inv = p.getInventory();
        h.assertTrue(inv.getItem(8).isEmpty(), "the handbook went into the slot in hand");
        h.assertTrue(ItemStack.isSameItemSameComponents(inv.getItem(6), want), "the handbook is not in the first free hotbar slot from the right: "
                + inv.getItem(6));
        h.assertTrue(inv.getItem(7).is(net.minecraft.world.item.Items.BREAD), "the bread was moved");
        // a full hotbar: the inventory's last free slot
        ServerPlayer q = player(h, FLOOR.east(2));
        for (int i = 0; i < 9; i++) q.getInventory().setItem(i, new ItemStack(net.minecraft.world.item.Items.DIRT));
        h.assertTrue(Handbook.place(q, want.copy()) == 35, "a full hotbar's gift did not go to the inventory");
        done(h, p, q);
    }

    // --- a dud mutation, and the status command in the reader's own words ----------------------------------------

    @GameTest(template = "platform")
    public static void aDudSerumIsADudNotARejection(GameTestHelper h) {
        var mecha = com.coolfreeze23.headinajar.registry.ModRegistry.mechaType(com.coolfreeze23.headinajar.mecha.MechaFrame.CHIMERA).create(h.getLevel());
        h.assertTrue(mecha != null, "setup: no mecha");
        mecha.moveTo(h.absoluteVec(Vec3.atBottomCenterOf(FLOOR)));
        h.getLevel().addFreshEntity(mecha);
        // a random that always mutates and always rolls the table's dud
        var dud = new net.minecraft.world.level.levelgen.LegacyRandomSource(0) {
            @Override
            public float nextFloat() {
                return 0;
            }

            @Override
            public int nextInt(int bound) {
                return bound == 100 ? 85 : 0;
            }
        };
        var gene = java.util.Arrays.stream(com.coolfreeze23.headinajar.genetics.Gene.values()).filter(g -> g.active).findFirst().orElseThrow();
        var result = com.coolfreeze23.headinajar.genetics.Genetics.inject(mecha,
                new com.coolfreeze23.headinajar.genetics.Serum(List.of(new com.coolfreeze23.headinajar.genetics.Serum.Entry(gene, 1f)), 20),
                com.coolfreeze23.headinajar.genetics.Genetics.Target.MECHA, dud);
        h.assertTrue(result == com.coolfreeze23.headinajar.genetics.Genetics.Result.DUD, "a dud came back as " + result);
        h.assertTrue(Language.getInstance().has("message.headinajar.inject.dud"), "the dud has no line");
        mecha.discard();
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void headOfficeStatusIsInTheReadersLanguage(GameTestHelper h) {
        ServerPlayer p = player(h, FLOOR);
        List<Component> said = new ArrayList<>();
        var source = p.createCommandSourceStack().withSource(new net.minecraft.commands.CommandSource() {
            @Override
            public void sendSystemMessage(Component message) {
                said.add(message);
            }

            @Override
            public boolean acceptsSuccess() {
                return true;
            }

            @Override
            public boolean acceptsFailure() {
                return true;
            }

            @Override
            public boolean shouldInformAdmins() {
                return false;
            }
        });
        h.getLevel().getServer().getCommands().performPrefixedCommand(source, "headoffice status");
        h.assertTrue(!said.isEmpty() && said.get(0).getContents() instanceof TranslatableContents, "no status line: " + said);
        var args = ((TranslatableContents) said.get(0).getContents()).getArgs();
        h.assertTrue(args[1] instanceof Component form && form.getContents() instanceof TranslatableContents t
                && t.getKey().equals("command.headinajar.status.form.body"), "the form is not translated: " + args[1]);
        done(h, p);
    }
}
