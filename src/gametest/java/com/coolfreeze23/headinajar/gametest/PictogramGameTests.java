package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.TimeClockBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.heritage.Pictograms;
import com.coolfreeze23.headinajar.item.JobCardItem;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import com.coolfreeze23.headinajar.registry.WorkRegistry;
import com.coolfreeze23.headinajar.staff.Grades;
import com.coolfreeze23.headinajar.staff.work.CardFilters;
import com.coolfreeze23.headinajar.staff.work.Order;
import com.coolfreeze23.headinajar.staff.work.WorkTable;
import com.coolfreeze23.headinajar.staff.work.WorkerData;
import com.coolfreeze23.headinajar.staff.work.Workforce;
import com.coolfreeze23.headinajar.staff.work.jobs.Jobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.8.2, Pictogram Filing (2.10): a sherd on a marked Drop-Off, its refusals, its categories, Sorting by picture (one
 * filter, the nearer of two, zombies and Interns), Hieroglyphics, and nothing changed for a Drop-Off with no picture.
 * None of it needs the supplier. Workers are on the Redstone shift with the clock powered.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class PictogramGameTests {
    private static final BlockPos CLOCK = new BlockPos(16, 6, 22);
    private static final BlockPos FROM = new BlockPos(11, 6, 16), A = new BlockPos(21, 6, 14), B = new BlockPos(21, 6, 16), C = new BlockPos(21, 6, 18);

    // --- set-up -------------------------------------------------------------------------------------------------------

    private static ServerPlayer boss(GameTestHelper h) {
        return TestPlayers.at(h, "Filer", new BlockPos(1, 6, 1));
    }

    /** Takes the test's pictures down (the level keeps them otherwise) and ends it. */
    private static void done(GameTestHelper h, ServerPlayer p, BlockPos... pictured) {
        for (BlockPos rel : pictured) Pictograms.remove(h.getLevel(), h.absolutePos(rel));
        if (p != null) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static TimeClockBlockEntity clock(GameTestHelper h, ServerPlayer owner) {
        h.setBlock(CLOCK, WorkRegistry.TIME_CLOCK.get());
        h.setBlock(CLOCK.below(), Blocks.REDSTONE_BLOCK);
        TimeClockBlockEntity c = (TimeClockBlockEntity) h.getBlockEntity(CLOCK);
        c.setOwner(owner);
        return c;
    }

    private static BarrelBlockEntity barrel(GameTestHelper h, BlockPos at, ItemStack... items) {
        h.setBlock(at, Blocks.BARREL);
        BarrelBlockEntity b = (BarrelBlockEntity) h.getBlockEntity(at);
        for (int i = 0; i < items.length; i++) b.setItem(i, items[i]);
        return b;
    }

    private static Order.Stop pickUp(GameTestHelper h, BlockPos at) {
        return new Order.Stop(h.absolutePos(at), Direction.UP, false, ItemStack.EMPTY, false);
    }

    private static Order.Stop dropOff(GameTestHelper h, BlockPos at, ItemStack filter, boolean everythingElse) {
        return new Order.Stop(h.absolutePos(at), Direction.UP, true, filter.isEmpty() ? ItemStack.EMPTY : filter.copyWithCount(1), everythingElse);
    }

    private static Order order(TimeClockBlockEntity clock, List<Order.Stop> stops) {
        return Order.EMPTY.withClock(clock.site()).withJob(WorkTable.SORTING).withStops(stops);
    }

    private static ItemStack card(TimeClockBlockEntity clock, List<Order.Stop> stops) {
        ItemStack card = new ItemStack(WorkRegistry.JOB_CARD.get());
        card.set(WorkRegistry.JOB_CARD_DATA.get(), new Order.Card(order(clock, stops), "Filer", 0));
        return card;
    }

    /** A Clipboard bound to the clock with the order's stops, in the player's inventory (not the hand). */
    private static ItemStack clipboard(ServerPlayer p, TimeClockBlockEntity clock, List<Order.Stop> stops) {
        ItemStack board = new ItemStack(WorkRegistry.CLIPBOARD.get());
        board.set(WorkRegistry.ORDER.get(), order(clock, stops));
        p.getInventory().setItem(9, board);
        return board;
    }

    private static ItemStack sherd(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(name + "_pottery_sherd")));
    }

    /** A picture glued straight on (set-up: the gluing itself is tested by hand). */
    private static void picture(GameTestHelper h, BlockPos at, String sherd) {
        Pictograms.put(h.getLevel(), h.absolutePos(at), new Pictograms.Picture(Direction.UP, Direction.NORTH,
                net.minecraft.resources.ResourceLocation.withDefaultNamespace(sherd + "_pottery_sherd")));
    }

    private static InteractionResult use(GameTestHelper h, ServerPlayer p, BlockPos at, ItemStack held, boolean sneak) {
        p.setItemInHand(InteractionHand.MAIN_HAND, held);
        p.setShiftKeyDown(sneak);
        try {
            return Pictograms.use(p, h.getLevel(), h.absolutePos(at), Direction.NORTH, InteractionHand.MAIN_HAND, p.getMainHandItem());
        } finally {
            p.setShiftKeyDown(false);
        }
    }

    private static <T extends Mob> T hire(GameTestHelper h, ServerPlayer p, TimeClockBlockEntity clock, EntityType<T> type, BlockPos at) {
        T mob = h.spawn(type, at);
        if (mob instanceof net.minecraft.world.entity.monster.Enemy) mob.setHealth(mob.getMaxHealth() * 0.5f);
        h.assertTrue(Workforce.useLanyard(p, new ItemStack(WorkRegistry.STAFF_LANYARD.get()), mob), "setup: could not hire a " + type + ": " + Refusals.lastDelivered(p));
        h.assertTrue(clock.join(mob), "setup: the clock had no room");
        return mob;
    }

    private static void work(GameTestHelper h, ServerPlayer p, Mob mob, ItemStack card) {
        h.assertTrue(JobCardItem.give(p, card, mob), "setup: the card was refused: " + Refusals.lastDelivered(p));
        WorkerData d = Workforce.data(mob);
        d.shift = WorkerData.Shift.REDSTONE;
        d.state = WorkerData.State.ON_JOB;
    }

    private static int count(net.minecraft.world.Container c, Item item) {
        int n = 0;
        for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).is(item)) n += c.getItem(i).getCount();
        return n;
    }

    private static List<BlockPos> to(List<Order.Stop> stops) {
        List<BlockPos> out = new ArrayList<>();
        for (Order.Stop s : stops) out.add(s.pos());
        return out;
    }

    // --- on and off ---------------------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void aSherdGoesOnAMarkedDropOffAndComesBackOff(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        barrel(h, FROM);
        barrel(h, A);
        clipboard(p, clock, List.of(pickUp(h, FROM), dropOff(h, A, ItemStack.EMPTY, false)));
        // on: the picture is on the face clicked, the sherd is used up, the memo is sent (a named sherd, kept whole)
        ItemStack named = sherd("mourner");
        named.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Grandmother"));
        h.assertValueEqual(use(h, p, A, named, false), InteractionResult.SUCCESS, "the glue");
        Pictograms.Picture pic = Pictograms.at(h.getLevel(), h.absolutePos(A));
        h.assertTrue(pic != null && pic.face() == Direction.NORTH && pic.item() == Items.MOURNER_POTTERY_SHERD, "the picture: " + pic);
        h.assertTrue(p.getMainHandItem().isEmpty(), "the sherd was not used");
        h.assertValueEqual(Pictograms.category(pic), "mourner", "the category");
        h.assertTrue(com.coolfreeze23.headinajar.clarity.Memos.told(p, com.coolfreeze23.headinajar.clarity.Memos.Memo.PICTOGRAMS) == 1, "no memo");
        // one a container
        h.assertValueEqual(use(h, p, A, sherd("skull"), false), InteractionResult.FAIL, "a second sherd");
        h.assertValueEqual(Refusals.lastDelivered(p), "pictogram.one", "the refusal");
        h.assertTrue(Pictograms.at(h.getLevel(), h.absolutePos(A)).item() == Items.MOURNER_POTTERY_SHERD, "the first picture was replaced");
        // off: sneak and use with an empty hand
        h.assertValueEqual(use(h, p, A, ItemStack.EMPTY, true), InteractionResult.SUCCESS, "taking it off");
        h.assertTrue(Pictograms.at(h.getLevel(), h.absolutePos(A)) == null, "the picture stayed");
        boolean back = false;
        for (ItemStack s : p.getInventory().items) back |= s.is(Items.MOURNER_POTTERY_SHERD) && s.getHoverName().getString().equals("Grandmother");
        h.assertTrue(back, "the sherd did not come back as it went on");
        // with nothing on it, an empty hand is the game's (the barrel opens)
        h.assertTrue(use(h, p, A, ItemStack.EMPTY, true) == null, "an empty hand on a bare barrel was taken");
        done(h, p, A);
    }

    @GameTest(template = "platform32", timeoutTicks = 400)
    public static void breakingTheContainerDropsTheSherd(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        barrel(h, FROM);
        barrel(h, A);
        barrel(h, B);
        clipboard(p, clock, List.of(pickUp(h, FROM), dropOff(h, A, ItemStack.EMPTY, false), dropOff(h, B, ItemStack.EMPTY, false)));
        use(h, p, A, sherd("miner"), false);
        use(h, p, B, sherd("heart"), false);
        // broken by a player
        p.gameMode.destroyBlock(h.absolutePos(A));
        h.assertTrue(Pictograms.at(h.getLevel(), h.absolutePos(A)) == null, "the picture outlived its barrel");
        List<ItemEntity> drops = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(A)).inflate(1));
        h.assertTrue(drops.stream().anyMatch(i -> i.getItem().is(Items.MINER_POTTERY_SHERD)), "the sherd did not drop");
        // gone some other way: the level's sweep drops it
        h.setBlock(B, Blocks.AIR);
        h.succeedWhen(() -> {
            h.assertTrue(Pictograms.at(h.getLevel(), h.absolutePos(B)) == null, "the sweep left the picture");
            List<ItemEntity> more = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(B)).inflate(1));
            h.assertTrue(more.stream().anyMatch(i -> i.getItem().is(Items.HEART_POTTERY_SHERD)), "the swept sherd did not drop");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    @GameTest(template = "platform32")
    public static void theRefusalsAndTheLock(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        barrel(h, FROM);
        barrel(h, A);
        barrel(h, B);
        barrel(h, C);
        clipboard(p, clock, List.of(pickUp(h, FROM), dropOff(h, A, ItemStack.EMPTY, false), dropOff(h, C, ItemStack.EMPTY, false)));
        // not a Drop-Off (B), or a Pick-Up (FROM)
        h.assertValueEqual(use(h, p, B, sherd("skull"), false), InteractionResult.FAIL, "an unmarked barrel");
        h.assertValueEqual(Refusals.lastDelivered(p), "pictogram.unmarked", "the refusal");
        h.assertValueEqual(use(h, p, FROM, sherd("skull"), false), InteractionResult.FAIL, "a Pick-Up");
        h.assertValueEqual(Refusals.lastDelivered(p), "pictogram.unmarked", "the Pick-Up's refusal");
        // a brick
        h.assertValueEqual(use(h, p, A, new ItemStack(Items.BRICK), false), InteractionResult.FAIL, "a brick");
        h.assertValueEqual(Refusals.lastDelivered(p), "pictogram.brick", "the brick's refusal");
        h.assertTrue(p.getMainHandItem().is(Items.BRICK), "the brick was used");
        // a brick anywhere else is the game's
        h.assertTrue(use(h, p, B, new ItemStack(Items.BRICK), false) == null, "a brick on a plain barrel was taken");
        // a locked barrel stays as it is (the game says it is locked)
        BarrelBlockEntity locked = (BarrelBlockEntity) h.getBlockEntity(C);
        CompoundTag t = locked.saveWithoutMetadata(h.getLevel().registryAccess());
        t.putString("Lock", "Petty Cash");
        locked.loadWithComponents(t, h.getLevel().registryAccess());
        h.assertValueEqual(use(h, p, C, sherd("skull"), false), InteractionResult.FAIL, "a locked barrel");
        h.assertTrue(Pictograms.at(h.getLevel(), h.absolutePos(C)) == null, "a locked barrel took a picture");
        // someone with no clipboard and no site of theirs here: the barrel opens as it always did
        ServerPlayer stranger = TestPlayers.at(h, "Visitor", new BlockPos(2, 6, 2));
        h.assertTrue(use(h, stranger, B, sherd("skull"), false) == null, "a stranger's sherd was refused");
        h.getLevel().getServer().getPlayerList().remove(stranger);
        done(h, p, A, B, C);
    }

    @GameTest(template = "platform32")
    public static void aDropOffOnARackedCardIsMarked(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        barrel(h, FROM);
        barrel(h, A);
        clock.rack().setStackInSlot(0, card(clock, List.of(pickUp(h, FROM), dropOff(h, A, ItemStack.EMPTY, false))));
        // no clipboard in hand or pocket: the card in the clock's rack marks it
        h.assertTrue(Pictograms.marked(p, h.getLevel(), h.absolutePos(A)), "the racked card's Drop-Off was not marked");
        h.assertFalse(Pictograms.marked(p, h.getLevel(), h.absolutePos(FROM)), "a Pick-Up counted as a Drop-Off");
        ServerPlayer stranger = TestPlayers.at(h, "Visitor", new BlockPos(2, 6, 2));
        h.assertFalse(Pictograms.marked(stranger, h.getLevel(), h.absolutePos(A)), "someone else's clock marked it for a stranger");
        h.getLevel().getServer().getPlayerList().remove(stranger);
        done(h, p);
    }

    // --- categories ---------------------------------------------------------------------------------------------------

    @GameTest(template = "platform")
    public static void everySherdHasACategoryAndEachTakesItsOwn(GameTestHelper h) {
        TagKey<Item> sherds = TagKey.create(Registries.ITEM, net.minecraft.resources.ResourceLocation.withDefaultNamespace("decorated_pot_sherds"));
        int n = 0;
        for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(sherds)) {
            h.assertTrue(Pictograms.category(new ItemStack(holder.value())) != null, "no category: " + holder.getRegisteredName());
            n++;
        }
        h.assertValueEqual(n, 23, "vanilla's sherds");
        h.assertTrue(Pictograms.category(new ItemStack(Items.BRICK)) == null, "a brick has a category");
        Object[][] fits = {
                {"miner", Items.COAL}, {"miner", Items.IRON_ORE}, {"miner", Items.COBBLESTONE}, {"sheaf", Items.WHEAT_SEEDS},
                {"shelter", Items.OAK_LOG}, {"shelter", Items.BIRCH_PLANKS}, {"snort", Items.TORCHFLOWER_SEEDS}, {"snort", Items.POPPY},
                {"skull", Items.BONE}, {"danger", Items.TNT}, {"archer", Items.ARROW}, {"blade", Items.IRON_SWORD}, {"blade", Items.STONE_AXE},
                {"scrape", Items.BRUSH}, {"arms_up", Items.IRON_CHESTPLATE}, {"brewer", Items.NETHER_WART}, {"burn", Items.STICK},
                {"burn", Items.OAK_PLANKS}, {"heart", Items.BREAD}, {"heartbreak", Items.POISONOUS_POTATO}, {"angler", Items.COD},
                {"prize", Items.DIAMOND}, {"explorer", Items.COMPASS}, {"flow", Items.WATER_BUCKET}, {"guster", Items.WIND_CHARGE},
                {"howl", Items.BEEF}, {"friend", Items.ROTTEN_FLESH}, {"friend", Items.WHEAT}, {"mourner", ModRegistry.CONDOLENCE_CARD.get()},
                {"mourner", WorkRegistry.SEPARATION_NOTICE.get()}, {"mourner", WorkRegistry.PERFORMANCE_REVIEW.get()}};
        for (Object[] f : fits) {
            h.assertTrue(Pictograms.fits((String) f[0], new ItemStack((Item) f[1])), f[0] + " does not take " + f[1]);
        }
        Object[][] not = {{"miner", Items.OAK_LOG}, {"heart", Items.STONE}, {"mourner", Items.PAPER}, {"burn", Items.STONE}, {"blade", Items.BOW}};
        for (Object[] f : not) h.assertFalse(Pictograms.fits((String) f[0], new ItemStack((Item) f[1])), f[0] + " takes " + f[1]);
        // Plenty names nothing: it is "Everything else"
        h.assertFalse(Pictograms.fits("plenty", new ItemStack(Items.DIRT)), "Plenty named dirt");
        h.succeed();
    }

    // --- Sorting by picture -----------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void aPictureCountsAsOneFilter(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        barrel(h, FROM);
        barrel(h, A);
        barrel(h, C);
        picture(h, A, "miner");
        Order o = order(clock, List.of(pickUp(h, FROM), dropOff(h, A, new ItemStack(Items.SAND), false), dropOff(h, C, ItemStack.EMPTY, true)));
        Order.Stop a = o.stopAt(h.absolutePos(A));
        // a 0.7.2 card: the Drop-Off's own filter (sand) and two extras (dirt, gravel)
        CardFilters f = CardFilters.NONE.withExtra(a.pos(), 0, new ItemStack(Items.DIRT)).withExtra(a.pos(), 1, new ItemStack(Items.GRAVEL)).stamped();
        BlockPos at = h.absolutePos(A), rest = h.absolutePos(C);
        var level = h.getLevel();
        // an Intern reads one: the picture
        int intern = Grades.FILTERS[Grades.INTERN], associate = Grades.FILTERS[Grades.ASSOCIATE], senior = Grades.FILTERS[Grades.SENIOR];
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.COAL), true, f, intern, true)), List.of(at), "an Intern's coal");
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.SAND), true, f, intern, true)), List.of(rest), "an Intern's sand");
        // an Associate reads three: the picture, sand and dirt (not gravel)
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.SAND), true, f, associate, true)), List.of(at), "an Associate's sand");
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.DIRT), true, f, associate, true)), List.of(at), "an Associate's dirt");
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.GRAVEL), true, f, associate, true)), List.of(rest), "an Associate's gravel");
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.GRAVEL), true, f, senior, true)), List.of(at), "a Senior's gravel");
        // a card from before 0.7.2: one filter, and the picture is it
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.COAL), true, null, 1, true)), List.of(at), "an old card's coal");
        h.assertValueEqual(to(Pictograms.destinations(level, o, new ItemStack(Items.SAND), true, null, 1, true)), List.of(rest), "an old card's sand");
        // Hauling never reads pictures
        h.assertTrue(Pictograms.destinations(level, o, new ItemStack(Items.COAL), false, f, 9, true).equals(o.destinations(new ItemStack(Items.COAL), false)),
                "Hauling read the picture");
        done(h, p, A);
    }

    @GameTest(template = "platform32")
    public static void anItemThatFitsTwoGoesToTheNearer(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        BlockPos near = new BlockPos(13, 6, 16), far = new BlockPos(24, 6, 16);
        barrel(h, FROM);
        barrel(h, near);
        barrel(h, far);
        // heart (food) and heartbreak (food nobody wants) both take rotten flesh; the farther is marked first
        picture(h, far, "heartbreak");
        picture(h, near, "heart");
        Order o = order(clock, List.of(pickUp(h, FROM), dropOff(h, far, ItemStack.EMPTY, false), dropOff(h, near, ItemStack.EMPTY, false)));
        List<BlockPos> flesh = to(Pictograms.destinations(h.getLevel(), o, new ItemStack(Items.ROTTEN_FLESH), true, null, 1, true));
        h.assertValueEqual(flesh, List.of(h.absolutePos(near), h.absolutePos(far)), "rotten flesh, nearest first");
        // bread only fits the heart
        h.assertValueEqual(to(Pictograms.destinations(h.getLevel(), o, new ItemStack(Items.BREAD), true, null, 1, true)), List.of(h.absolutePos(near)), "bread");
        done(h, p, near, far);
    }

    @GameTest(template = "platform32")
    public static void staffWhoCannotReadSeeOnlyPictures(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        barrel(h, FROM);
        barrel(h, A);
        barrel(h, B);
        barrel(h, C);
        List<Order.Stop> stops = List.of(pickUp(h, FROM), dropOff(h, A, ItemStack.EMPTY, false), dropOff(h, B, new ItemStack(Items.COBBLESTONE), false),
                dropOff(h, C, ItemStack.EMPTY, false));
        Zombie zombie = hire(h, p, clock, EntityType.ZOMBIE, new BlockPos(14, 6, 14));
        // no picture anywhere: the old refusal
        Object[] no = Jobs.refusal(zombie, Order.card(card(clock, stops)));
        h.assertTrue(no != null && "card.cannot.sorting_undead".equals(no[0]), "a zombie took a card of words: " + (no == null ? null : no[0]));
        // a picture on one Drop-Off: it can read that card
        picture(h, A, "miner");
        h.assertTrue(Jobs.refusal(zombie, Order.card(card(clock, stops))) == null, "a zombie refused a card with a picture");
        // the words mean nothing to it: cobblestone is not put in the written Drop-Off, but where nothing is written
        Order o = order(clock, stops);
        h.assertValueEqual(to(Pictograms.destinations(h.getLevel(), o, new ItemStack(Items.COAL), true, null, 1, false)), List.of(h.absolutePos(A)), "coal");
        h.assertValueEqual(to(Pictograms.destinations(h.getLevel(), o, new ItemStack(Items.COBBLESTONE), true, null, 1, false)), List.of(h.absolutePos(A)),
                "cobblestone is stone: the Miner takes it");
        h.assertValueEqual(to(Pictograms.destinations(h.getLevel(), o, new ItemStack(Items.DIRT), true, null, 1, false)), List.of(h.absolutePos(C)),
                "dirt went to a written Drop-Off");
        // Plenty is everything else, before an open Drop-Off
        picture(h, C, "plenty");
        barrel(h, new BlockPos(21, 6, 20));
        List<Order.Stop> more = new ArrayList<>(stops);
        more.add(dropOff(h, new BlockPos(21, 6, 20), ItemStack.EMPTY, false));
        h.assertValueEqual(to(Pictograms.destinations(h.getLevel(), order(clock, more), new ItemStack(Items.DIRT), true, null, 1, false)),
                List.of(h.absolutePos(C), h.absolutePos(new BlockPos(21, 6, 20))), "dirt: Plenty, then the open one");
        // a husk, drowned and their kin are the same; a villager reads both
        h.assertTrue(Pictograms.illiterate(WorkTable.of(EntityType.HUSK)) && Pictograms.illiterate(WorkTable.of(EntityType.DROWNED)), "the husk reads");
        h.assertFalse(Pictograms.illiterate(WorkTable.of(EntityType.VILLAGER)), "the villager cannot read");
        done(h, p, A, C);
    }

    @GameTest(template = "platform32", timeoutTicks = 1600, batch = "pictogram_zombie_alone")
    public static void aZombieSortsIntoPicturesHieroglyphics(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        net.minecraft.world.level.block.entity.ChestBlockEntity from;
        h.setBlock(FROM, Blocks.CHEST);
        from = (net.minecraft.world.level.block.entity.ChestBlockEntity) h.getBlockEntity(FROM);
        from.setItem(0, new ItemStack(Items.COAL, 6));
        from.setItem(1, new ItemStack(Items.OAK_LOG, 6));
        BarrelBlockEntity miner = barrel(h, A), shelter = barrel(h, C), written = barrel(h, B);
        picture(h, A, "miner");
        picture(h, C, "shelter");
        Zombie zombie = hire(h, p, clock, EntityType.ZOMBIE, new BlockPos(14, 6, 14));
        // a zombie in a Hard Hat, sorting slowly and correctly
        zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(WorkRegistry.HARD_HAT.get()));
        work(h, p, zombie, card(clock, List.of(pickUp(h, FROM), dropOff(h, A, ItemStack.EMPTY, false), dropOff(h, B, new ItemStack(Items.OAK_LOG), false),
                dropOff(h, C, ItemStack.EMPTY, false))));
        h.succeedWhen(() -> {
            h.assertTrue(count(miner, Items.COAL) == 6, "coal in the Miner: " + count(miner, Items.COAL));
            h.assertTrue(count(shelter, Items.OAK_LOG) == 6, "logs in the Shelter: " + count(shelter, Items.OAK_LOG));
            h.assertTrue(count(written, Items.OAK_LOG) == 0, "the zombie read the label");
            h.assertTrue(SawTableGameTests.earned(h, p, "hieroglyphics"), "no Hieroglyphics");
            done(h, p, A, C);
        });
    }

    @GameTest(template = "platform32", timeoutTicks = 1600, batch = "pictogram_intern_alone")
    public static void anInternSortsIntoAPicture(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        h.setBlock(FROM, Blocks.CHEST);
        var from = (net.minecraft.world.level.block.entity.ChestBlockEntity) h.getBlockEntity(FROM);
        from.setItem(0, new ItemStack(Items.WHEAT_SEEDS, 5));
        from.setItem(1, new ItemStack(Items.SAND, 5));
        BarrelBlockEntity sheaf = barrel(h, A), rest = barrel(h, C);
        picture(h, A, "sheaf");
        Villager v = hire(h, p, clock, EntityType.VILLAGER, new BlockPos(14, 6, 14));
        h.assertValueEqual(Grades.of(com.coolfreeze23.headinajar.staff.Staff.of(v)), Grades.INTERN, "not an Intern");
        // its card names sand at the Sheaf too; an Intern reads one filter there, and the picture is it
        ItemStack card = card(clock, List.of(pickUp(h, FROM), dropOff(h, A, new ItemStack(Items.SAND), false), dropOff(h, C, ItemStack.EMPTY, true)));
        card.set(WorkRegistry.FILTERS.get(), CardFilters.NONE.stamped());
        work(h, p, v, card);
        h.succeedWhen(() -> {
            h.assertTrue(count(sheaf, Items.WHEAT_SEEDS) == 5, "seeds in the Sheaf: " + count(sheaf, Items.WHEAT_SEEDS));
            h.assertTrue(count(rest, Items.SAND) == 5, "sand in everything else: " + count(rest, Items.SAND));
            h.assertFalse(SawTableGameTests.earned(h, p, "hieroglyphics"), "a villager earned Hieroglyphics");
            done(h, p, A);
        });
    }

    // --- old worlds ---------------------------------------------------------------------------------------------------

    @GameTest(template = "platform32")
    public static void aDropOffWithNoPictureSortsAsBefore(GameTestHelper h) {
        ServerPlayer p = boss(h);
        TimeClockBlockEntity clock = clock(h, p);
        Order o = order(clock, List.of(pickUp(h, FROM), dropOff(h, A, new ItemStack(Items.SAND), false), dropOff(h, B, ItemStack.EMPTY, false),
                dropOff(h, C, ItemStack.EMPTY, true)));
        CardFilters f = CardFilters.NONE.withExtra(h.absolutePos(A), 0, new ItemStack(Items.COBBLESTONE)).stamped();
        ItemStack[] kinds = {new ItemStack(Items.SAND), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.COAL), new ItemStack(Items.OAK_LOG)};
        for (ItemStack k : kinds) {
            for (int allowance : new int[]{1, 3, 6, 9}) {
                for (CardFilters cf : new CardFilters[]{null, f}) {
                    for (boolean sorting : new boolean[]{true, false}) {
                        h.assertTrue(Pictograms.destinations(h.getLevel(), o, k, sorting, cf, allowance, true).equals(CardFilters.destinations(o, k, sorting, cf, allowance)),
                                "a Drop-Off with no picture read differently: " + k + " " + allowance);
                    }
                }
            }
        }
        // a Stop saved by 0.8.1 reads exactly as it did (its shape is unchanged)
        CompoundTag old = new CompoundTag();
        old.put("pos", net.minecraft.nbt.NbtUtils.writeBlockPos(h.absolutePos(A)));
        old.putString("face", "north");
        old.putBoolean("drop_off", true);
        Order.Stop s = Order.Stop.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, old).result().orElse(null);
        h.assertTrue(s != null && s.dropOff() && s.face() == Direction.NORTH && s.filter().isEmpty() && !s.everythingElse(), "an old stop: " + s);
        done(h, p);
    }

    @GameTest(template = "platform")
    public static void thePicturesAreSavedWithTheLevel(GameTestHelper h) {
        BlockPos at = new BlockPos(2, 2, 2);
        h.setBlock(at, Blocks.BARREL);
        ItemStack named = new ItemStack(Items.PRIZE_POTTERY_SHERD);
        named.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Petty Cash"));
        Pictograms.put(h.getLevel(), h.absolutePos(at), new Pictograms.Picture(Direction.EAST, Direction.UP,
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("prize_pottery_sherd"), named));
        Pictograms.Board board = Pictograms.Board.of(h.getLevel());
        CompoundTag saved = board.save(new CompoundTag(), h.getLevel().registryAccess());
        Pictograms.Board loaded = Pictograms.Board.load(saved, h.getLevel().registryAccess());
        Pictograms.Picture p = loaded.get(h.absolutePos(at));
        h.assertTrue(p != null && p.face() == Direction.EAST && p.up() == Direction.UP && p.item() == Items.PRIZE_POTTERY_SHERD, "the loaded picture: " + p);
        h.assertValueEqual(p.sherdStack().getHoverName().getString(), "Petty Cash", "the kept sherd's name");
        h.assertTrue(Pictograms.inChunk(h.getLevel(), new net.minecraft.world.level.ChunkPos(h.absolutePos(at))).containsKey(h.absolutePos(at)), "not in its chunk");
        done(h, null, at);
    }
}
