package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.CerebralArrayBlockEntity;
import com.coolfreeze23.headinajar.feedback.Refusals;
import com.coolfreeze23.headinajar.item.JarredHeadItem;
import com.coolfreeze23.headinajar.menu.LabMenu;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 0.8.4, the Board's Gallery (the Cerebral Array at true size, CerebralArrayBlockEntity#seatRefusal): a head in an
 * Overflow Bell sits in the back row's centre seat and nowhere else, one at a time, and while it sits the seats beside
 * it are withdrawn; each refusal is said. An Array saved before 0.8.4 keeps every head where it was. A new Array needs
 * its box clear, a new Employee Mount the cell above it. {@code platform}: 15 x 6 x 15, the floor's top at helper y 1.
 */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class GalleryGameTests {
    private static final BlockPos FLOOR = new BlockPos(7, 2, 7);

    private static ItemStack head(GameTestHelper h, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel());
        ItemStack head = JarredHeadItem.of(mob);
        mob.discard();
        return head;
    }

    private static CerebralArrayBlockEntity array(GameTestHelper h) {
        h.setBlock(FLOOR, ModRegistry.CEREBRAL_ARRAY.get());
        return (CerebralArrayBlockEntity) h.getBlockEntity(FLOOR);
    }

    private static LabMenu menu(CerebralArrayBlockEntity a, ServerPlayer p) {
        return (LabMenu) a.createMenu(1, p.getInventory(), p);
    }

    /** A click with this head on the cursor on that seat (what the container click packet runs). */
    private static void offer(LabMenu menu, ServerPlayer p, ItemStack head, int slot) {
        menu.setCarried(head);
        menu.clicked(slot, 0, ClickType.PICKUP, p);
    }

    @GameTest(template = "platform")
    public static void aBelledHeadSitsOnlyInTheGallery(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.east(3));
        CerebralArrayBlockEntity a = array(h);
        h.assertTrue(CerebralArrayBlockEntity.belled(head(h, EntityType.WITCH)), "a witch's head does not come in a bell");
        h.assertFalse(CerebralArrayBlockEntity.belled(head(h, EntityType.ZOMBIE)), "a zombie's head comes in a bell");
        LabMenu menu = menu(a, p);
        offer(menu, p, head(h, EntityType.WITCH), 0);
        h.assertTrue(a.items().getStackInSlot(0).isEmpty(), "the bell was seated in the front row");
        h.assertValueEqual(Refusals.lastDelivered(p), "array.gallery_only", "the refusal for a bell in the front row");
        offer(menu, p, menu.getCarried(), CerebralArrayBlockEntity.GALLERY);
        h.assertTrue(a.items().getStackInSlot(CerebralArrayBlockEntity.GALLERY).is(ModRegistry.JARRED_HEAD.get()), "the bell was not seated in the Gallery");
        h.assertTrue(menu.getCarried().isEmpty(), "the bell stayed on the cursor");
        // shift-clicked in from the inventory, a bell goes to the Gallery or nowhere
        CerebralArrayBlockEntity b = (CerebralArrayBlockEntity) h.getBlockEntity(FLOOR);
        b.items().setStackInSlot(CerebralArrayBlockEntity.GALLERY, ItemStack.EMPTY);
        p.getInventory().setItem(0, head(h, EntityType.RAVAGER));
        LabMenu again = menu(b, p);
        int hotbar0 = again.slots.size() - 9;
        again.quickMoveStack(p, hotbar0);
        h.assertTrue(!b.items().getStackInSlot(CerebralArrayBlockEntity.GALLERY).isEmpty(), "the shift-clicked bell did not go to the Gallery");
        for (int i = 0; i < CerebralArrayBlockEntity.HEAD_SLOTS; i++) {
            if (i != CerebralArrayBlockEntity.GALLERY) h.assertTrue(b.items().getStackInSlot(i).isEmpty(), "the shift-clicked bell went to seat " + i);
        }
        SawTableGameTests.done(h, p);
    }

    @GameTest(template = "platform")
    public static void aSecondBelledHeadIsRefused(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.east(3));
        CerebralArrayBlockEntity a = array(h);
        a.items().setStackInSlot(CerebralArrayBlockEntity.GALLERY, head(h, EntityType.WITCH));
        LabMenu menu = menu(a, p);
        ItemStack ravager = head(h, EntityType.RAVAGER);
        offer(menu, p, ravager, 3);
        h.assertTrue(a.items().getStackInSlot(3).isEmpty(), "a second bell was seated");
        h.assertValueEqual(Refusals.lastDelivered(p), "array.gallery_taken", "the refusal for a second bell");
        // nor swapped for the one in the Gallery
        offer(menu, p, menu.getCarried(), CerebralArrayBlockEntity.GALLERY);
        h.assertValueEqual(JarredHeadItem.type(a.items().getStackInSlot(CerebralArrayBlockEntity.GALLERY)), EntityType.WITCH, "the Gallery's bell");
        h.assertValueEqual(JarredHeadItem.type(menu.getCarried()), EntityType.RAVAGER, "the second bell left the cursor");
        // by shift-click, the same
        ServerPlayer q = SawTableGameTests.player(h, FLOOR.west(3));
        q.getInventory().setItem(0, head(h, EntityType.RAVAGER));
        LabMenu other = menu(a, q);
        other.clicked(other.slots.size() - 9, 0, ClickType.QUICK_MOVE, q);
        h.assertValueEqual(Refusals.lastDelivered(q), "array.gallery_taken", "the refusal for a shift-clicked second bell");
        h.assertTrue(q.getInventory().getItem(0).is(ModRegistry.JARRED_HEAD.get()), "the shift-clicked bell left the inventory");
        SawTableGameTests.done(h, p, q);
    }

    @GameTest(template = "platform")
    public static void theSeatsBesideTheBellAreWithdrawn(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.east(3));
        CerebralArrayBlockEntity a = array(h);
        a.items().setStackInSlot(CerebralArrayBlockEntity.GALLERY, head(h, EntityType.WITCH));
        h.assertTrue(a.withdrawn(CerebralArrayBlockEntity.WING_L) && a.withdrawn(CerebralArrayBlockEntity.WING_R), "the seats beside the bell are not withdrawn");
        LabMenu menu = menu(a, p);
        offer(menu, p, head(h, EntityType.ZOMBIE), CerebralArrayBlockEntity.WING_L);
        h.assertTrue(a.items().getStackInSlot(CerebralArrayBlockEntity.WING_L).isEmpty(), "a head took a withdrawn seat");
        h.assertValueEqual(Refusals.lastDelivered(p), "array.seat_withdrawn", "the refusal for a withdrawn seat");
        // through the handler too (what any other way in sees)
        h.assertFalse(a.items().isItemValid(CerebralArrayBlockEntity.WING_R, head(h, EntityType.ZOMBIE)), "the other withdrawn seat takes a head");
        // any other seat is open
        offer(menu, p, menu.getCarried(), 4);
        h.assertTrue(!a.items().getStackInSlot(4).isEmpty(), "the middle seat refused a standard head");
        // the bell gone, the seats are back
        a.items().setStackInSlot(CerebralArrayBlockEntity.GALLERY, ItemStack.EMPTY);
        h.assertTrue(a.items().isItemValid(CerebralArrayBlockEntity.WING_L, head(h, EntityType.ZOMBIE)), "the seat stayed withdrawn after the bell left");
        // and a bell is not seated while a seat beside the Gallery is taken
        a.items().setStackInSlot(CerebralArrayBlockEntity.WING_R, head(h, EntityType.ZOMBIE));
        offer(menu, p, head(h, EntityType.WITCH), CerebralArrayBlockEntity.GALLERY);
        h.assertTrue(a.items().getStackInSlot(CerebralArrayBlockEntity.GALLERY).isEmpty(), "the bell sat with a seat beside it taken");
        h.assertValueEqual(Refusals.lastDelivered(p), "array.gallery_elbows", "the refusal for no elbow room");
        SawTableGameTests.done(h, p);
    }

    /**
     * An Array saved before 0.8.4 (its seats filled when any head took any seat: the save format is unchanged) keeps
     * every head in its seat through a load, bells outside the Gallery and heads beside a Gallery bell included; each
     * can still be taken out.
     */
    @GameTest(template = "platform")
    public static void anOldArrayKeepsEveryHeadWhereItWas(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.east(3));
        CerebralArrayBlockEntity old = array(h);
        EntityType<?>[] seats = {EntityType.WITCH, EntityType.ZOMBIE, EntityType.RAVAGER, null, EntityType.SKELETON, EntityType.PIGLIN,
                EntityType.CREEPER, EntityType.WITCH, EntityType.HUSK};
        for (int i = 0; i < seats.length; i++) {
            if (seats[i] != null) old.items().setStackInSlot(i, head(h, (EntityType<? extends Mob>) seats[i]));
        }
        old.items().setStackInSlot(CerebralArrayBlockEntity.SLOT_CORE, new ItemStack(ModRegistry.BOARD_ROOM_CORE.get()));
        CompoundTag saved = old.saveWithoutMetadata(h.getLevel().registryAccess());
        CerebralArrayBlockEntity loaded = new CerebralArrayBlockEntity(old.getBlockPos(), old.getBlockState());
        loaded.loadWithComponents(saved, h.getLevel().registryAccess());
        for (int i = 0; i < seats.length; i++) {
            ItemStack s = loaded.items().getStackInSlot(i);
            if (seats[i] == null) h.assertTrue(s.isEmpty(), "seat " + i + " was filled on loading");
            else h.assertValueEqual(JarredHeadItem.type(s), seats[i], "seat " + i + " after loading");
        }
        h.assertTrue(loaded.items().getStackInSlot(CerebralArrayBlockEntity.SLOT_CORE).is(ModRegistry.BOARD_ROOM_CORE.get()), "the core after loading");
        h.assertValueEqual(loaded.saveWithoutMetadata(h.getLevel().registryAccess()).getCompound("Items"), saved.getCompound("Items"), "the seats changed on saving again");
        // the old Array in the world: its out-of-place bell comes out by hand
        old.loadWithComponents(saved, h.getLevel().registryAccess());
        LabMenu menu = menu(old, p);
        menu.clicked(0, 0, ClickType.PICKUP, p);
        h.assertValueEqual(JarredHeadItem.type(menu.getCarried()), EntityType.WITCH, "the bell in the front row came out");
        menu.clicked(CerebralArrayBlockEntity.WING_L, 0, ClickType.QUICK_MOVE, p);
        h.assertTrue(old.items().getStackInSlot(CerebralArrayBlockEntity.WING_L).isEmpty(), "the head beside the Gallery bell did not come out");
        SawTableGameTests.done(h, p);
    }

    @GameTest(template = "platform")
    public static void aNewArrayNeedsItsBoxClear(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.south(4));
        BlockPos below = h.absolutePos(FLOOR.below());
        // a post where the front-left seat would stand
        h.setBlock(FLOOR.east().north(), Blocks.OAK_FENCE);
        ItemStack item = new ItemStack(ModRegistry.CEREBRAL_ARRAY_ITEM.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, item);
        item.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));
        h.assertBlockNotPresent(ModRegistry.CEREBRAL_ARRAY.get(), FLOOR);
        h.assertValueEqual(Refusals.lastDelivered(p), "array.no_room", "the refusal for a box with a post in it");
        h.setBlock(FLOOR.east().north(), Blocks.AIR);
        item.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));
        h.assertBlockPresent(ModRegistry.CEREBRAL_ARRAY.get(), FLOOR);
        SawTableGameTests.done(h, p);
    }

    @GameTest(template = "platform")
    public static void aNewMountNeedsTheCellAboveIt(GameTestHelper h) {
        ServerPlayer p = SawTableGameTests.player(h, FLOOR.south(3));
        BlockPos below = h.absolutePos(FLOOR.below());
        h.setBlock(FLOOR.above(), Blocks.STONE);
        ItemStack item = new ItemStack(ModRegistry.EMPLOYEE_MOUNT_ITEM.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, item);
        item.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));
        h.assertBlockNotPresent(ModRegistry.EMPLOYEE_MOUNT.get(), FLOOR);
        h.assertValueEqual(Refusals.lastDelivered(p), "machine.no_headroom", "the refusal for a Mount under a block");
        h.setBlock(FLOOR.above(), Blocks.AIR);
        item.useOn(new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below).add(0, 0.5, 0), Direction.UP, below, false)));
        h.assertBlockPresent(ModRegistry.EMPLOYEE_MOUNT.get(), FLOOR);
        SawTableGameTests.done(h, p);
    }
}
