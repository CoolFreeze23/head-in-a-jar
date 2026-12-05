package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.airship.Airship;
import com.coolfreeze23.headinajar.airship.Graduates;
import com.coolfreeze23.headinajar.airship.TearDonor;
import com.coolfreeze23.headinajar.airship.Tears;
import com.coolfreeze23.headinajar.block.DeskJobs;
import com.coolfreeze23.headinajar.block.JarredHeadBlockEntity;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.registry.ModFluids;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.staff.Staff;
import com.coolfreeze23.headinajar.staff.StaffFile;
import com.coolfreeze23.headinajar.supplier.Supplier;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.3, Grief to Joy (3.4), with the supplier: the dried ghast crafted from a Counsellor's tears remembers who gave
 * most (through vanilla's recipe), keeps it where it is placed and on the item when broken, and the ghastling it
 * hydrates into (the supplier's own block, ticked) is on file with its donor; grown up, its Counsellor rejoices at its
 * next dawn, and a ghastling of one Counsellor's tears earns Turning That Frown. Registered only where every new arrival
 * is ({@link SuppliedGameTests}). {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
@PrefixGameTestTemplate(false)
public class GriefToJoyGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    @SubscribeEvent
    static void register(RegisterGameTestsEvent event) {
        if (Supplier.delivered().size() == Supplier.NEW_ARRIVALS.size()) event.register(GriefToJoyGameTests.class);
    }

    static void done(GameTestHelper h, ServerPlayer... players) {
        for (ServerPlayer p : players) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    static ItemStack driedGhast() {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(Airship.DRIED_GHAST).orElseThrow(() -> new GameTestAssertException("no dried ghast item")));
    }

    static Block driedGhastBlock() {
        return Airship.driedGhast().orElseThrow(() -> new GameTestAssertException("no dried ghast block"));
    }

    /** A fed Grief Counsellor on a plinth at {@code at}, on file and employed by {@code p}. */
    static JarredHeadBlockEntity counsellor(GameTestHelper h, ServerPlayer p, BlockPos at) {
        Mob mob = h.spawn(EntityType.GHAST, FLOOR.above(3));
        ItemStack head = JarredHeadItem.of(mob);
        mob.discard();
        h.setBlock(at, ModRegistry.JARRED_HEAD_BLOCK.get());
        JarredHeadBlockEntity be = (JarredHeadBlockEntity) h.getBlockEntity(at);
        CustomData data = head.get(DataComponents.CUSTOM_DATA);
        be.load(data == null ? new CompoundTag() : data.copyTag());
        ItemStack broth = new ItemStack(ModFluids.BROTH.bucket.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, broth);
        BlockPos pos = be.getBlockPos();
        p.gameMode.useItemOn(p, h.getLevel(), broth, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        h.assertTrue(be.fed() && be.staff() != null && be.staff().filed(), "setup: the Counsellor is fed and on file");
        return be;
    }

    /** The dried ghast vanilla's recipe makes of these eight tears round soul sand (through the real recipe). */
    static ItemStack craft(GameTestHelper h, List<ItemStack> eight) {
        List<ItemStack> items = new ArrayList<>(eight);
        items.add(4, new ItemStack(Items.SOUL_SAND));
        CraftingInput input = CraftingInput.of(3, 3, items);
        var recipe = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel())
                .orElseThrow(() -> new GameTestAssertException("no recipe for eight tears round soul sand"));
        ItemStack out = recipe.value().assemble(input, h.getLevel().registryAccess());
        h.assertTrue(Tears.isDriedGhast(out), "the recipe made " + out);
        return out;
    }

    static List<ItemStack> tears(JarredHeadBlockEntity head, StaffFile f, int n) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < n; i++) out.add(Tears.counsellor(head, f, 1));
        return out;
    }

    static boolean earned(GameTestHelper h, ServerPlayer p, String id) {
        AdvancementHolder holder = h.getLevel().getServer().getAdvancements().get(HeadInAJar.id(id));
        if (holder == null) throw new GameTestAssertException("no advancement " + id);
        return p.getAdvancements().getOrStartProgress(holder).isDone();
    }

    static boolean noted(StaffFile f, String key) {
        return f.history.stream().anyMatch(e -> e.k().equals(key));
    }

    /** A dried ghast at {@code at} at its last hydration stage, in water, and the ghastling it gives when vanilla ticks it. */
    static Mob hydrate(GameTestHelper h, BlockPos at) {
        Block block = driedGhastBlock();
        BlockState state = block.defaultBlockState();
        IntegerProperty hydration = (IntegerProperty) block.getStateDefinition().getProperty("hydration");
        BooleanProperty wet = (BooleanProperty) block.getStateDefinition().getProperty("waterlogged");
        h.assertTrue(hydration != null && wet != null, "setup: the dried ghast's hydration and waterlogged");
        BlockPos abs = h.absolutePos(at);
        h.getLevel().setBlock(abs, state.setValue(hydration, 3).setValue(wet, true), 2);
        h.getLevel().getBlockState(abs).tick(h.getLevel(), abs, h.getLevel().random);
        List<Mob> young = h.getLevel().getEntitiesOfClass(Mob.class, new AABB(abs).inflate(1), Airship::isGhastling);
        h.assertTrue(young.size() == 1, "the dried ghast gave " + young.size() + " ghastlings");
        h.assertFalse(h.getLevel().getBlockState(abs).is(block), "the dried ghast is still there");
        young.get(0).setNoAi(true);
        return young.get(0);
    }

    /** Eight tears from one Counsellor make a dried ghast that remembers it: all its own, not sad, with its lore line. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aDriedGhastRemembersWhoCriedIt(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Grief", FLOOR.south(3));
        JarredHeadBlockEntity head = counsellor(h, p, FLOOR);
        StaffFile f = head.staff();
        ItemStack dried = craft(h, tears(head, f, 8));
        Tears.Donation d = Tears.donation(dried);
        h.assertTrue(d != null, "the crafted dried ghast remembers nothing");
        h.assertValueEqual(d.donor().kind(), TearDonor.COUNSELLOR, "the donor's kind");
        h.assertValueEqual(d.donor().number(), f.number, "the donor's number");
        h.assertTrue(d.pure() && d.given() == 8 && !d.sad(), "eight of one content Counsellor's: " + d);
        ItemLore lore = dried.get(DataComponents.LORE);
        h.assertTrue(lore != null && lore.lines().stream().anyMatch(l -> l.getString().contains(Staff.number(f.number))), "the lore line names the number");
        // mixed: three plain tears and five of the Counsellor's; the Counsellor gave most
        List<ItemStack> mixed = new ArrayList<>(tears(head, f, 5));
        for (int i = 0; i < 3; i++) mixed.add(new ItemStack(Items.GHAST_TEAR));
        Tears.Donation m = Tears.donation(craft(h, mixed));
        h.assertTrue(m != null && m.donor().number() == f.number && m.given() == 5 && !m.pure(), "mixed tears: " + m);
        // plain tears make a plain dried ghast, stackable with any other
        List<ItemStack> plain = new ArrayList<>();
        for (int i = 0; i < 8; i++) plain.add(new ItemStack(Items.GHAST_TEAR));
        ItemStack bare = craft(h, plain);
        h.assertTrue(Tears.donation(bare) == null && ItemStack.isSameItemSameComponents(bare, driedGhast()), "a plain dried ghast is vanilla's");
        done(h, p);
    }

    /** Placed, the donation is kept by position; broken, it goes back on the item. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void theDonationIsKeptWherePlacedAndWhenBroken(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Grief", FLOOR.south(3));
        Tears.Donation d = new Tears.Donation(new TearDonor(TearDonor.COUNSELLOR, 42, net.minecraft.network.chat.Component.literal("Gerald"), false), 8, true, false);
        BlockPos at = FLOOR.east(2);
        h.setBlock(at, driedGhastBlock());
        Tears.placed(h.getLevel(), h.absolutePos(at), p, d);
        Tears.Mark mark = Tears.markAt(h.getLevel(), h.absolutePos(at));
        h.assertTrue(mark != null && mark.donation() != null && mark.donation().donor().number() == 42 && mark.placer().equals(p.getUUID()), "the mark: " + mark);
        h.getLevel().destroyBlock(h.absolutePos(at), true);
        h.runAfterDelay(2, () -> {
            List<ItemEntity> drops = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at)).inflate(2), i -> Tears.isDriedGhast(i.getItem()));
            h.assertValueEqual(drops.size(), 1, "the dried ghast dropped");
            Tears.Donation back = Tears.donation(drops.get(0).getItem());
            h.assertTrue(back != null && back.donor().number() == 42 && back.pure(), "the donation went back on the item: " + back);
            h.assertTrue(Tears.markAt(h.getLevel(), h.absolutePos(at)) == null, "the mark stayed behind");
            done(h, p);
        });
    }

    /**
     * The ghastling a Counsellor's dried ghast hydrates into is on file with its donor; grown up, the Counsellor gains
     * 15 and says its first happy line at its next dawn, and its file says what it gave rise to; one Counsellor's
     * tears all: Turning That Frown.
     */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform", timeoutTicks = 200)
    public static void theCounsellorRejoicesWhenItsGhastlingGrowsUp(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Grief", FLOOR.south(3));
        JarredHeadBlockEntity head = counsellor(h, p, FLOOR);
        StaffFile counsellor = head.staff();
        Tears.Donation d = Tears.donation(craft(h, tears(head, counsellor, 8)));
        BlockPos at = FLOOR.east(3);
        h.setBlock(at, driedGhastBlock());
        Tears.placed(h.getLevel(), h.absolutePos(at), p, d);
        int memos = Memos.told(p, Memos.Memo.HYDRATED);
        Mob ghast = hydrate(h, at);
        StaffFile f = Staff.of(ghast);
        h.assertTrue(f != null && f.filed(), "the ghastling is not on file");
        h.assertTrue(f.workExperience() && p.getUUID().equals(f.employer), "Work Experience, employed by its placer");
        h.assertTrue(noted(f, "hydrated"), "its file says it was hydrated");
        String line = Staff.line(f.history.get(f.history.size() - 1)).getString();
        h.assertTrue(line.contains(Staff.name(counsellor).getString()), "its file names the donor: " + line);
        h.assertTrue(Graduates.inNursery(h.getLevel(), ghast.getUUID()), "the level does not look in on it");
        h.assertValueEqual(Memos.told(p, Memos.Memo.HYDRATED) - memos, 1, "the hydration memo");
        h.assertValueEqual(Tears.owedTo(h.getLevel(), counsellor.number), 1, "the Counsellor is told of its birth");
        ((AgeableMob) ghast).setAge(0);
        Graduates.grewUp(h.getLevel(), ghast);
        h.assertValueEqual(Tears.owedTo(h.getLevel(), counsellor.number), 2, "the Counsellor is owed its joy");
        h.assertTrue(earned(h, p, "turning_that_frown"), "Turning That Frown");
        head.staff().morale = 50;
        int before = head.staff().morale;
        int joys = Tears.JOYS.size();
        DeskJobs.dawn(h.getLevel(), head.getBlockPos(), head, head.staff());
        h.assertTrue(head.staff().morale - before >= Tears.JOY, "morale " + before + " -> " + head.staff().morale);
        h.assertValueEqual(Tears.JOYS.size() - joys, 1, "the happy line");
        // 0.8.3 client pass: the dawn's tear said its own line over the happy one, so nobody ever saw it
        var said = head.said();
        h.assertTrue(said != null && said.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t
                && t.getKey().equals("desk.headinajar.ghast.joy.noise"), "the line over the jar that dawn: " + (said == null ? "none" : said.getString()));
        h.assertTrue(noted(head.staff(), "gave_rise"), "the Counsellor's file says it gave rise to it");
        h.assertValueEqual(Tears.owedTo(h.getLevel(), counsellor.number), 0, "nothing more is owed");
        ghast.discard();
        done(h, p);
    }

    /** A dried ghast placed off any site with no donation hydrates into vanilla's ghastling, on no file. */
    @GameTest(templateNamespace = HeadInAJar.MOD_ID, template = "platform")
    public static void aPlainDriedGhastOffSiteIsVanillas(GameTestHelper h) {
        ServerPlayer p = TestPlayers.at(h, "Grief", FLOOR.south(3));
        BlockPos at = FLOOR.west(2);
        h.setBlock(at, driedGhastBlock());
        Tears.placed(h.getLevel(), h.absolutePos(at), p, null);
        h.assertTrue(Tears.markAt(h.getLevel(), h.absolutePos(at)) == null, "a plain dried ghast off site was marked");
        Mob ghast = hydrate(h, at);
        h.assertTrue(Staff.of(ghast) == null, "a plain ghastling was put on file");
        ghast.discard();
        done(h, p);
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.withDefaultNamespace(path);
    }
}
