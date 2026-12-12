package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.heritage.PreviousTenants;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static com.coolfreeze23.headinajar.gametest.SawTableGameTests.earned;

/** Visit the shipped NBT pieces on site34. Its grass at helper y=4 leaves room for both roofs. */
@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class BranchVisitGameTests {
    private record Branch(String name, BlockPos origin, BlockPos barrel, BlockPos gravel, Direction approach) {}

    private static final Branch OFFICE = new Branch("field_office", new BlockPos(4, 4, 10),
            new BlockPos(9, 1, 7), new BlockPos(3, 1, 7), Direction.NORTH);
    private static final Branch KIOSK = new Branch("returns_kiosk", new BlockPos(21, 4, 12),
            new BlockPos(5, 1, 3), new BlockPos(1, 1, 2), Direction.WEST);

    private static void place(GameTestHelper h, Branch site) {
        var level = h.getLevel();
        var template = level.getStructureManager().get(HeadInAJar.id(site.name)).orElseThrow();
        BlockPos base = h.absolutePos(site.origin);
        var settings = new StructurePlaceSettings().setRotation(h.getTestRotation())
                .setBoundingBox(BoundingBox.fromCorners(h.absolutePos(new BlockPos(1, 1, 1)),
                        h.absolutePos(new BlockPos(32, 17, 32))));
        h.assertTrue(template.placeInWorld(level, base, base, settings, level.random, Block.UPDATE_CLIENTS),
                "failed to place " + site.name);
    }

    private static void stand(GameTestHelper h, ServerPlayer p, BlockPos feet) {
        h.assertTrue(h.getBlockState(feet).isAir() && h.getBlockState(feet.above()).isAir(),
                "no standing room at " + feet);
        Vec3 v = Vec3.atBottomCenterOf(h.absolutePos(feet));
        p.moveTo(v.x, v.y, v.z, 0, 0);
    }

    private static void labelled(GameTestHelper h, ItemStack stack, String key) {
        Component name = stack.get(DataComponents.ITEM_NAME);
        h.assertTrue(name != null && name.getContents() instanceof TranslatableContents title
                && title.getKey().equals("branch.headinajar." + key), "wrong label on " + stack);
        h.assertValueEqual(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).lines().size(), 2, key + " clues");
    }

    /** Open as a player before reading any slots. A premature getItem would roll the table without a visitor. */
    private static void collectSupplies(GameTestHelper h, ServerPlayer p, Branch site) {
        BlockPos at = site.origin.offset(site.barrel);
        stand(h, p, at.north());
        h.assertBlockPresent(Blocks.BARREL, at);
        BarrelBlockEntity barrel = h.getBlockEntity(at);
        h.assertTrue(barrel.getLootTable() != null && barrel.getLootTable().location().equals(HeadInAJar.id("chests/" + site.name)),
                "missing or wrong loot table in " + site.name);
        h.assertTrue(!earned(h, p, "branch"), "branch awarded before opening " + site.name);
        h.useBlock(at, p);
        h.assertTrue(h.getBlockState(at).getValue(BarrelBlock.OPEN), "could not open " + site.name);
        h.assertTrue(earned(h, p, "branch"), "opening " + site.name + " did not count");
        h.assertValueEqual(barrel.countItem(ModRegistry.SURGICAL_STEEL_BLEND.get()), 1, "steel blend");
        h.assertValueEqual(barrel.countItem(Items.PAPER), 1, "branch slip");
        h.assertValueEqual(barrel.countItem(Items.BRUSH), 1, "brush");
        for (int i = 0; i < barrel.getContainerSize(); i++) {
            ItemStack stack = barrel.getItem(i);
            if (stack.is(Items.PAPER)) labelled(h, stack, site.name);
            if (stack.is(Items.BRUSH)) {
                h.assertTrue(stack.getMaxDamage() > stack.getDamageValue(), "unusable brush");
                p.setItemInHand(InteractionHand.MAIN_HAND, barrel.removeItem(i, 1));
            }
        }
        p.closeContainer();
        odds(h, p, false);
    }

    private static void odds(GameTestHelper h, ServerPlayer p, boolean filed) {
        h.assertValueEqual(earned(h, p, "forwarding_address"), filed, "Change of Address");
        h.assertValueEqual(PreviousTenants.brushOdds(p), filed ? 10 : 20, "trail ruins brushing denominator");
        h.assertValueEqual(PreviousTenants.digOdds(p), filed ? 5 : 10, "sniffer dig denominator");
    }

    private static ItemEntity excavate(GameTestHelper h, ServerPlayer p, Branch site) {
        BlockPos at = site.origin.offset(site.gravel);
        stand(h, p, at.relative(site.approach));
        h.assertBlockPresent(Blocks.COARSE_DIRT, at.below());
        h.assertBlockPresent(Blocks.SUSPICIOUS_GRAVEL, at);
        h.assertTrue(h.getBlockState(at.above()).isAir(), "covered gravel at " + site.name);
        h.assertTrue(Digs.brushOut(h, at, p), "brush failed at " + site.name);
        h.assertBlockPresent(Blocks.GRAVEL, at);
        List<ItemEntity> finds = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at.above())));
        h.assertValueEqual(finds.size(), 1, "branch finds at " + site.name);
        ItemStack standard = finds.getFirst().getItem();
        h.assertTrue(standard.is(Items.CYAN_BANNER) && standard.getCount() == 1, "missing branch standard");
        labelled(h, standard, "standard");
        h.assertValueEqual(standard.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers().size(),
                5, "standard pattern layers");
        h.assertTrue(earned(h, p, "branch"), "no branch visit for the excavator");
        odds(h, p, true);
        return finds.getFirst();
    }

    @GameTest(template = "site34")
    public static void bothBranchesSupplyVisitorsButOnlyTheExcavatorFilesOnce(GameTestHelper h) {
        place(h, OFFICE);
        place(h, KIOSK);
        ServerPlayer excavator = SawTableGameTests.player(h, new BlockPos(9, 5, 8));
        ServerPlayer visitor = SawTableGameTests.player(h, new BlockPos(23, 5, 10));
        collectSupplies(h, excavator, OFFICE);
        collectSupplies(h, visitor, KIOSK);
        ItemEntity standard = excavate(h, excavator, OFFICE);
        stand(h, visitor, OFFICE.origin.offset(OFFICE.gravel).east());
        standard.setNoPickUpDelay();
        standard.playerTouch(visitor);
        h.assertTrue(visitor.getInventory().countItem(Items.CYAN_BANNER) == 1, "visitor did not receive the souvenir");
        odds(h, visitor, false);
        excavate(h, excavator, KIOSK);
        odds(h, visitor, false);
        SawTableGameTests.done(h, excavator, visitor);
    }

    @GameTest(template = "site34")
    public static void gravelCountsEvenWhenSomeoneElseOpenedTheKiosk(GameTestHelper h) {
        place(h, KIOSK);
        ServerPlayer visitor = SawTableGameTests.player(h, new BlockPos(23, 5, 10));
        ServerPlayer latecomer = SawTableGameTests.player(h, new BlockPos(21, 5, 10));
        collectSupplies(h, visitor, KIOSK);
        h.assertTrue(!earned(h, latecomer, "branch"), "another visitor's barrel counted");
        odds(h, latecomer, false);
        latecomer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
        excavate(h, latecomer, KIOSK);
        odds(h, visitor, false);
        SawTableGameTests.done(h, visitor, latecomer);
    }
}
