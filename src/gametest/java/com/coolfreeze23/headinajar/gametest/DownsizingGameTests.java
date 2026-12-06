package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Therapy;
import com.coolfreeze23.headinajar.block.HeadInfo;
import com.coolfreeze23.headinajar.block.LifeSupportCradleBlockEntity;
import com.coolfreeze23.headinajar.block.SeparationChairBlock;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.entity.HeadJarEntity;
import com.coolfreeze23.headinajar.entity.SeatEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.form.Downsizing;
import com.coolfreeze23.headinajar.form.Form;
import com.coolfreeze23.headinajar.form.FormActions;
import com.coolfreeze23.headinajar.form.FormEvents;
import com.coolfreeze23.headinajar.form.JarState;
import com.coolfreeze23.headinajar.host.HostDefinition;
import com.coolfreeze23.headinajar.host.Hosts;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.item.SurgicalSawItem;
import com.coolfreeze23.headinajar.menu.SeparationChairMenu;
import com.coolfreeze23.headinajar.module.ModuleType;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.SawTable;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.4, Downsizing beyond the Tank: a downsized player's jar and how it saves; old saves read as full size; the saw and
 * the Separation Chair with a downsized head; Rehydration at the Life Support Cradle for a creature's head and for a
 * player's own docked head (and breaking the Cradle mid-therapy); where a downsized rider sits on a small body.
 * {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class DownsizingGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static ItemStack head(GameTestHelper h, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel());
        ItemStack head = JarredHeadItem.of(mob);
        mob.discard();
        return head;
    }

    private static LifeSupportCradleBlockEntity cradle(GameTestHelper h) {
        h.setBlock(FLOOR, ModRegistry.CRADLE.get());
        LifeSupportCradleBlockEntity c = (LifeSupportCradleBlockEntity) h.getBlockEntity(FLOOR);
        c.energy().set(50_000);
        c.saline().fill(new FluidStack(ModFluids.SALINE.source.get(), 1000), IFluidHandler.FluidAction.EXECUTE);
        return c;
    }

    /** The player uses what is in their hand (or nothing) on the Cradle, as a click does. */
    private static void use(GameTestHelper h, ServerPlayer p, LifeSupportCradleBlockEntity c, ItemStack stack) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos pos = c.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static CompoundTag synced(LifeSupportCradleBlockEntity c) {
        CompoundTag t = new CompoundTag();
        c.writeSync(t);
        return t;
    }

    /** Therapy ticks (one a second, as the Cradle calls it) until it ends; the stages it went through. */
    private static List<Integer> runTherapy(GameTestHelper h, LifeSupportCradleBlockEntity c) {
        List<Integer> stages = new ArrayList<>();
        int calls = 0;
        while (c.inTherapy() && calls++ < 400) {
            if (stages.isEmpty() || stages.get(stages.size() - 1) != c.therapyStage()) stages.add(c.therapyStage());
            Therapy.tick(h.getLevel(), c);
        }
        h.assertTrue(calls * 20 >= Therapy.STAGES * Therapy.STAGE_TICKS, "it ended early: " + calls * 20 + " ticks");
        return stages;
    }

    // --- 3. a downsized player -------------------------------------------------------------------------------------

    /** Downsized: two slots (the third module handed back), 600 mB, 6 glass, the small hitbox; saved and loaded so. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void aDownsizedPlayersJar(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Small", FLOOR);
        h.assertTrue(FormActions.detach(p, 3), "setup: detach failed");
        JarState state = FormActions.state(p);
        state.setModule(2, new ItemStack(ModRegistry.module(ModuleType.TELEKINESIS)));
        String refused = Downsizing.refusal(p);
        h.assertTrue(refused == null, "a Life Support Jar refused: " + refused);
        List<ItemStack> surplus = Downsizing.downsize(p);
        h.assertTrue(state.reduced() && Downsizing.reduced(p), "not downsized");
        h.assertValueEqual(state.slots(), Downsizing.SLOTS, "the slots");
        h.assertTrue(surplus.size() == 1 && surplus.get(0).is(ModRegistry.module(ModuleType.TELEKINESIS)), "the surplus module: " + surplus);
        h.assertTrue(state.module(2).isEmpty(), "the third slot still holds its module");
        h.assertValueEqual(state.maxSaline(), Downsizing.SALINE, "the saline it holds");
        h.assertValueEqual(state.maxIntegrity(), Downsizing.INTEGRITY, "the glass");
        h.assertTrue(state.saline() <= Downsizing.SALINE && state.integrity() <= Downsizing.INTEGRITY, "its saline and glass are over the jar's");
        h.assertTrue(FormEvents.jarSize(state) == FormEvents.REDUCED_SIZE, "the size it is given");
        p.refreshDimensions();
        h.assertTrue(Math.abs(p.getBbWidth() - FormEvents.REDUCED_SIZE.width()) < 1e-4 && Math.abs(p.getBbHeight() - FormEvents.REDUCED_SIZE.height()) < 1e-4,
                "its hitbox: " + p.getBbWidth() + " x " + p.getBbHeight());
        h.assertValueEqual(Downsizing.refusal(p), "downsizing.already", "downsized twice");
        // saved and read back through the player's own codec
        Tag saved = JarState.CODEC.encodeStart(NbtOps.INSTANCE, state).getOrThrow();
        h.assertTrue(saved instanceof CompoundTag t && t.getBoolean("reduced"), "not saved as reduced: " + saved);
        JarState back = JarState.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        h.assertTrue(back.reduced() && back.slots() == Downsizing.SLOTS && !back.compact(), "read back: reduced " + back.reduced() + ", slots " + back.slots());
        h.assertValueEqual(back.maxSaline(), Downsizing.SALINE, "read back: saline");
        done(h, p);
    }

    // --- 4. old saves ---------------------------------------------------------------------------------------------

    /**
     * A player's state saved before Downsizing (no {@code reduced}) reads as full size; a jarred head with no
     * {@code Downsized} is unchanged; a Cradle saved by 0.8.3 (no {@code Reduced}, a therapy with no {@code Kind}) holds a
     * full-size head and a dried ghast.
     */
    @GameTest(template = "platform", timeoutTicks = 40)
    public static void oldSavesAreFullSize(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Old", FLOOR);
        h.assertTrue(FormActions.detach(p, 3), "setup: detach failed");
        CompoundTag saved = (CompoundTag) JarState.CODEC.encodeStart(NbtOps.INSTANCE, FormActions.state(p)).getOrThrow();
        saved.remove("reduced");
        JarState old = JarState.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        h.assertTrue(!old.reduced() && old.slots() == 3 && old.form() == Form.JAR, "an old jar read as downsized or changed");
        h.assertTrue(old.maxSaline() == FormActions.state(p).maxSaline() && old.maxIntegrity() == FormActions.state(p).maxIntegrity(), "an old jar's numbers changed");
        // a jarred head as 0.8.3 wrote it
        ItemStack cat = head(h, EntityType.CAT);
        CompoundTag before = cat.get(DataComponents.CUSTOM_DATA).copyTag();
        h.assertFalse(before.contains(Downsizing.DAY), "setup: a new head has a downsized day");
        h.assertFalse(Downsizing.reduced(cat), "an old head reads as downsized");
        h.assertValueEqual(Downsizing.day(cat), -1L, "an old head's day");
        h.assertValueEqual(JarredHeadItem.jar(cat), HeadInfo.jar(before), "the recorded jar");
        // placed and picked up again, nothing is added
        h.setBlock(FLOOR.east(2), ModRegistry.JARRED_HEAD_BLOCK.get());
        var placed = (com.coolfreeze23.headinajar.block.JarredHeadBlockEntity) h.getBlockEntity(FLOOR.east(2));
        placed.load(before);
        h.assertFalse(Downsizing.reduced(placed.jar()), "the placed old head is downsized");
        // a 0.8.3 Cradle: a docked Compact head, and a dried ghast's therapy saved with no kind
        CompoundTag cradle = new CompoundTag();
        cradle.putUUID("Owner", p.getUUID());
        cradle.putString("OwnerName", "Old");
        cradle.putBoolean("Compact", true);
        CompoundTag therapy = new CompoundTag();
        therapy.putInt("Stage", 2);
        cradle.put("Therapy", therapy);
        h.setBlock(FLOOR.west(2), ModRegistry.CRADLE.get());
        LifeSupportCradleBlockEntity c = (LifeSupportCradleBlockEntity) h.getBlockEntity(FLOOR.west(2));
        c.loadWithComponents(cradle, h.getLevel().registryAccess());
        h.assertTrue(c.compact() && !c.reduced(), "the old docked head changed size");
        h.assertTrue(c.ghastStage() == 2 && c.headStage() == 0 && c.headKind() == LifeSupportCradleBlockEntity.HEAD_NONE, "the old therapy is not a dried ghast's");
        h.assertTrue(synced(c).getInt("GhastStage") == 2 && !synced(c).contains("HeadStage"), "the old therapy syncs as something else");
        done(h, p);
    }

    // --- 5. the saw and the Chair ---------------------------------------------------------------------------------

    /** The saw will not fill a Reduced Jar: the cat keeps its head. */
    @GameTest(template = "platform", timeoutTicks = 40)
    public static void theSawRefusesAReducedJar(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR);
        Cat cat = h.spawn(EntityType.CAT, FLOOR.east(2));
        cat.setHealth(1);
        ItemStack reduced = new ItemStack(ModRegistry.REDUCED_JAR.get());
        SawTable.Verdict v = SawTable.verdict(cat, p, reduced, true);
        h.assertValueEqual(v.reason(), "saw.reduced_jar", "the saw's verdict");
        // a Life Support Jar is still fine
        h.assertTrue(SawTable.verdict(cat, p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), true).ok(), "a Life Support Jar refused");
        p.setItemInHand(InteractionHand.OFF_HAND, reduced);
        SurgicalSawItem.saw(p, new ItemStack(ModRegistry.SURGICAL_SAW.get()), cat, InteractionHand.MAIN_HAND);
        h.assertTrue(cat.isAlive() && !Hosts.isHost(cat), "the cat was sawn into a Reduced Jar");
        h.assertTrue(p.getOffhandItem().is(ModRegistry.REDUCED_JAR.get()), "the Reduced Jar was used");
        h.assertValueEqual(Refusals.lastDelivered(p), "saw.reduced_jar", "the line said");
        done(h, p);
    }

    /** A downsized player in the Chair: their head goes into a Reduced Jar (drawn as one), and they stay downsized. */
    @GameTest(template = "platform", timeoutTicks = 320)
    public static void theChairCutsADownsizedHeadIntoAReducedJar(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR);
        JarState state = FormActions.state(p);
        state.setReduced(true);
        state.setSlots(Downsizing.SLOTS);
        h.setBlock(FLOOR, ModRegistry.SEPARATION_CHAIR.get().defaultBlockState().setValue(SeparationChairBlock.FACING, Direction.NORTH));
        SeparationChairBlockEntity chair = (SeparationChairBlockEntity) h.getBlockEntity(FLOOR);
        chair.items().setStackInSlot(0, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()));
        chair.items().setStackInSlot(1, new ItemStack(ModRegistry.RELAY_GOGGLES.get()));
        chair.items().setStackInSlot(2, new ItemStack(ModRegistry.COLLAR_CAM.get()));
        chair.items().setStackInSlot(3, new ItemStack(ModRegistry.SALINE_BOTTLE.get(), 4));
        chair.energy().set(50_000);
        SeatEntity seat = SeatEntity.at(h.getLevel(), h.absolutePos(FLOOR), Direction.NORTH);
        h.assertTrue(p.startRiding(seat, true), "could not sit");
        h.assertTrue(((SeparationChairMenu) chair.createMenu(1, p.getInventory(), p)).clickMenuButton(p, SeparationChairMenu.BUTTON_SIGN), "the Sign button did not start it");
        h.assertTrue(chair.jarKind() == SeparationChairBlockEntity.JAR_REDUCED, "the outlet does not show the Reduced Jar from the signature: " + chair.jarKind());
        h.runAfterDelay(150, () -> h.assertTrue(chair.jarKind() == SeparationChairBlockEntity.JAR_REDUCED, "the jar in use is drawn as " + chair.jarKind()));
        h.runAfterDelay(260, () -> {
            h.assertFalse(chair.running(), "still running");
            h.assertTrue(state.form() == Form.LINKED, "not separated: " + state.form());
            h.assertTrue(state.reduced() && Downsizing.reduced(p), "the chair undid the Downsizing");
            h.assertTrue(state.slots() == Downsizing.SLOTS && !state.compact(), "the jar: slots " + state.slots() + ", compact " + state.compact());
            List<HeadJarEntity> heads = h.getLevel().getEntitiesOfClass(HeadJarEntity.class, new AABB(h.absolutePos(FLOOR)).inflate(3), j -> p.getUUID().equals(j.ownerId()));
            h.assertTrue(heads.size() == 1 && heads.get(0).reduced(), "the head left at the outlet is not in a Reduced Jar");
            CompoundTag tag = chair.getUpdateTag(h.getLevel().registryAccess());
            h.assertValueEqual(tag.getInt("LastJar"), SeparationChairBlockEntity.JAR_REDUCED, "the jar a watcher draws after the cut");
            done(h, p);
        });
    }

    // --- 6. Rehydration ---------------------------------------------------------------------------------------------

    /**
     * A downsized cat's head: a full-size one is refused; admitted, four stages of saline, then out of the seat at full
     * size in a Life Support Jar, its file noted. It syncs as a head, never as a dried ghast.
     */
    @GameTest(template = "platform", timeoutTicks = 100)
    public static void aDownsizedHeadIsRehydrated(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Nurse", FLOOR.south(3));
        LifeSupportCradleBlockEntity c = cradle(h);
        ItemStack full = head(h, EntityType.CAT);
        use(h, p, c, full);
        h.assertValueEqual(Refusals.lastDelivered(p), "therapy.full_size", "a full-size head");
        h.assertFalse(c.inTherapy(), "a full-size head was admitted");
        ItemStack small = head(h, EntityType.CAT);
        StaffFile f = Staff.create(h.getLevel().getServer(), h.getLevel(), EntityType.CAT);
        Staff.employ(f, p);
        Staff.write(small, f);
        small = Downsizing.downsize(small, h.getLevel());
        use(h, p, c, small);
        h.assertTrue(c.inTherapy() && c.headStage() == 1 && c.headKind() == LifeSupportCradleBlockEntity.HEAD_CREATURE,
                "not admitted: " + Refusals.lastDelivered(p));
        h.assertTrue(p.getMainHandItem().isEmpty(), "the head was not taken");
        h.assertFalse(c.free(), "a Cradle with a head in therapy is free");
        CompoundTag sync = synced(c);
        h.assertTrue(sync.getInt("HeadStage") == 1 && !sync.contains("GhastStage") && sync.contains("HeadPatient"), "the sync: " + sync);
        use(h, p, c, Downsizing.downsize(head(h, EntityType.CAT), h.getLevel()));
        h.assertValueEqual(Refusals.lastDelivered(p), "cradle.ghast_busy", "a second head");
        Therapy.REHYDRATED.clear();
        h.assertValueEqual(runTherapy(h, c), List.of(1, 2, 3, 4), "the stages");
        h.assertValueEqual(c.saline().getFluidAmount(), 1000 - Therapy.STAGES * Therapy.STAGE_SALINE, "saline used");
        h.assertValueEqual(Therapy.REHYDRATED, List.of("cat"), "what came out");
        h.assertFalse(c.inTherapy() || synced(c).contains("HeadStage"), "still in therapy");
        List<ItemEntity> out = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FLOOR)).inflate(2), i -> i.getItem().is(ModRegistry.JARRED_HEAD.get()));
        h.assertValueEqual(out.size(), 1, "heads out of the seat");
        ItemStack back = out.get(0).getItem();
        h.assertFalse(Downsizing.reduced(back), "still downsized");
        h.assertValueEqual(JarredHeadItem.jar(back), HeadInfo.LIFE_SUPPORT, "the jar it came out in");
        h.assertValueEqual(Downsizing.day(back), -1L, "its downsized day is still noted");
        StaffFile after = Staff.of(back);
        h.assertTrue(after != null && after.history.stream().anyMatch(e -> e.k().equals("rehydrated")), "no history line");
        h.assertTrue(out.get(0).getY() > c.getBlockPos().getY() + 0.2, "it did not come out of the seat");
        out.get(0).discard();
        done(h, p);
    }

    /** Broken mid-therapy, the Cradle gives the head back as it came in: still downsized. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void brokenMidTherapyTheHeadComesBackDownsized(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Nurse", FLOOR.south(3));
        LifeSupportCradleBlockEntity c = cradle(h);
        use(h, p, c, Downsizing.downsize(head(h, EntityType.CHICKEN), h.getLevel()));
        h.assertTrue(c.inTherapy(), "not admitted: " + Refusals.lastDelivered(p));
        for (int i = 0; i < 140; i++) Therapy.tick(h.getLevel(), c);
        h.assertValueEqual(c.headStage(), 3, "setup: stage 3");
        h.getLevel().destroyBlock(c.getBlockPos(), false);
        h.runAfterDelay(2, () -> {
            List<ItemEntity> back = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FLOOR)).inflate(2), i -> i.getItem().is(ModRegistry.JARRED_HEAD.get()));
            h.assertValueEqual(back.size(), 1, "the head came back");
            h.assertTrue(Downsizing.reduced(back.get(0).getItem()) && JarredHeadItem.type(back.get(0).getItem()) == EntityType.CHICKEN, "it came back changed");
            done(h, p);
        });
    }

    /**
     * A player's own downsized head docked in a Cradle: docked, the Cradle notes it is downsized; anyone else sneaking at
     * it is refused; its owner, sneaking, is admitted; four stages later they are full size, three slots, in a Life
     * Support Jar.
     */
    @GameTest(template = "platform", timeoutTicks = 100)
    public static void aPlayersOwnDockedHeadIsRehydrated(GameTestHelper h) {
        LifeSupportCradleBlockEntity c = cradle(h);
        ServerPlayer p = docked(h, c, "Owner");
        ServerPlayer other = TestPlayers.at(h, "Other", FLOOR.east(2));
        other.setShiftKeyDown(true);
        use(h, other, c, ItemStack.EMPTY);
        h.assertValueEqual(Refusals.lastDelivered(other), "therapy.not_yours", "someone else's head");
        h.assertFalse(c.inTherapy(), "admitted by someone else");
        p.setShiftKeyDown(true);
        use(h, p, c, ItemStack.EMPTY);
        h.assertTrue(c.inTherapy() && c.headKind() == LifeSupportCradleBlockEntity.HEAD_OWN, "the owner was not admitted: " + Refusals.lastDelivered(p));
        h.assertTrue(p.getUUID().equals(c.owner()), "the head left the Cradle");
        CompoundTag sync = synced(c);
        h.assertTrue(sync.getInt("HeadStage") == 1 && sync.getInt("HeadKind") == LifeSupportCradleBlockEntity.HEAD_OWN && !sync.contains("GhastStage"), "the sync: " + sync);
        Therapy.REHYDRATED.clear();
        h.assertValueEqual(runTherapy(h, c), List.of(1, 2, 3, 4), "the stages");
        h.assertValueEqual(Therapy.REHYDRATED, List.of("own"), "what was rehydrated");
        JarState state = FormActions.state(p);
        h.assertTrue(!state.reduced() && !Downsizing.reduced(p), "still downsized");
        h.assertValueEqual(state.slots(), 3, "the slots");
        h.assertTrue(!c.reduced() && p.getUUID().equals(c.owner()), "the docked head: reduced " + c.reduced());
        done(h, p, other);
    }

    /** Broken mid-therapy, the Cradle sets the owner's own head down as it is: still downsized. */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void brokenMidTherapyTheOwnHeadIsSetDownDownsized(GameTestHelper h) {
        LifeSupportCradleBlockEntity c = cradle(h);
        ServerPlayer p = docked(h, c, "Owner");
        p.setShiftKeyDown(true);
        use(h, p, c, ItemStack.EMPTY);
        h.assertTrue(c.inTherapy(), "not admitted: " + Refusals.lastDelivered(p));
        for (int i = 0; i < 70; i++) Therapy.tick(h.getLevel(), c);
        h.getLevel().destroyBlock(c.getBlockPos(), false);
        h.runAfterDelay(2, () -> {
            List<HeadJarEntity> heads = h.getLevel().getEntitiesOfClass(HeadJarEntity.class, new AABB(h.absolutePos(FLOOR)).inflate(2), j -> p.getUUID().equals(j.ownerId()));
            h.assertTrue(heads.size() == 1 && heads.get(0).reduced(), "the head set down is not in its Reduced Jar");
            h.assertTrue(Downsizing.reduced(p), "the owner was rehydrated by a broken Cradle");
            done(h, p);
        });
    }

    /** A downsized player, separated straight into this Cradle (as the Chair pipes a head to one). */
    private static ServerPlayer docked(GameTestHelper h, LifeSupportCradleBlockEntity c, String name) {
        ServerPlayer p = TestPlayers.at(h, name, FLOOR.south(2));
        JarState state = FormActions.state(p);
        state.setReduced(true);
        state.setSlots(Downsizing.SLOTS);
        Vec3 outlet = h.absoluteVec(Vec3.atBottomCenterOf(FLOOR.south(4)));
        h.assertTrue(FormActions.separate(p, new ItemStack(ModRegistry.LIFE_SUPPORT_JAR.get()), new ItemStack(ModRegistry.RELAY_GOGGLES.get()),
                new ItemStack(ModRegistry.COLLAR_CAM.get()), outlet, c), "setup: not separated");
        h.assertTrue(p.getUUID().equals(c.owner()) && c.reduced(), "the downsized head was not docked as one");
        return p;
    }

    // --- 7. where a rider sits ------------------------------------------------------------------------------------

    /**
     * A downsized rider on a cat sits at the cat's {@code neck_reduced} where its host file has one, else at its
     * {@code neck}; a full-size rider at its {@code neck}. A horse has no small seat: either rider at its neck.
     */
    @GameTest(template = "platform", timeoutTicks = 60)
    public static void aDownsizedRiderSitsAtTheSmallNeck(GameTestHelper h) {
        ServerPlayer sawyer = SawTableGameTests.player(h, FLOOR.south(4));
        for (EntityType<? extends Mob> type : List.of(EntityType.CAT, EntityType.HORSE)) {
            Mob host = h.spawn(type, FLOOR);
            host.setHealth(1);
            if (host instanceof net.minecraft.world.entity.TamableAnimal t) t.setTame(false, false);
            SurgicalSawItem.saw(sawyer, new ItemStack(ModRegistry.SURGICAL_SAW.get()), host, InteractionHand.MAIN_HAND);
            h.assertTrue(Hosts.isHost(host), "setup: the " + type.toShortString() + " is not a host");
            HostDefinition def = Hosts.definition(host);
            h.assertTrue(def != null, "no host file for the " + type.toShortString());
            Vec3 full = Hosts.neck(host, false), small = Hosts.neck(host, true);
            Vec3 expected = def.neckReducedOffset() == null ? full : def.neckReducedOffset().scale(host.getScale());
            h.assertTrue(small.distanceTo(expected) < 1e-6, "the " + type.toShortString() + "'s small neck " + small + ", wanted " + expected);
            h.assertTrue(full.distanceTo(def.neckOffset().scale(host.getScale())) < 1e-6, "the " + type.toShortString() + "'s neck " + full);
            if (type == EntityType.HORSE) h.assertTrue(small.distanceTo(full) < 1e-6, "a horse has a small seat");
            // ridden: the seat follows the rider's size
            ServerPlayer rider = TestPlayers.at(h, "Rider", FLOOR.east(2));
            h.assertTrue(FormActions.detach(rider, 3), "setup: detach failed");
            h.assertTrue(FormActions.mountHost(rider, host), "setup: mount failed on the " + type.toShortString());
            Vec3 at = host.getPassengerRidingPosition(rider).subtract(host.position());
            h.assertTrue(at.distanceTo(full.yRot(-host.yBodyRot * ((float) Math.PI / 180f))) < 1e-4, "a full-size rider sits at " + at);
            Downsizing.downsize(rider);
            at = host.getPassengerRidingPosition(rider).subtract(host.position());
            h.assertTrue(at.distanceTo(expected.yRot(-host.yBodyRot * ((float) Math.PI / 180f))) < 1e-4, "a downsized rider sits at " + at);
            rider.stopRiding();
            h.getLevel().getServer().getPlayerList().remove(rider);
            host.discard();
        }
        done(h, sawyer);
    }
}
