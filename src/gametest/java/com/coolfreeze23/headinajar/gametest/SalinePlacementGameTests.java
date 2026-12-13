package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.menu.SalineWater;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.function.Consumer;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class SalinePlacementGameTests {
    private record Book(ServerPlayer player, RecipeBookMenu<?, ?> menu, RecipeHolder<?> recipe) {
        void click(boolean shift) {
            menu.handlePlacement(shift, recipe, player);
        }
    }

    private static void withBook(GameTestHelper h, boolean table, Consumer<Book> test) {
        var player = h.makeMockServerPlayerInLevel();
        try {
            player.setGameMode(GameType.SURVIVAL);
            var inventory = player.getInventory();
            var recipe = h.getLevel().getRecipeManager().byKey(HeadInAJar.id("saline_bottle")).orElseThrow();
            player.awardRecipes(List.of(recipe));
            RecipeBookMenu<?, ?> menu = player.inventoryMenu;
            if (table) {
                var pos = new BlockPos(7, 2, 7);
                h.setBlock(pos, Blocks.CRAFTING_TABLE);
                menu = new CraftingMenu(1, inventory, ContainerLevelAccess.create(h.getLevel(), h.absolutePos(pos)));
                player.containerMenu = menu;
            }
            inventory.setItem(6, new ItemStack(Items.SUGAR, 3));
            inventory.setItem(7, new ItemStack(table ? Items.SEAGRASS : Items.KELP, 3));
            inventory.setItem(8, new ItemStack(Items.REDSTONE, 3));
            test.accept(new Book(player, menu, recipe));
        } finally {
            player.server.getPlayerList().remove(player);
        }
        h.succeed();
    }

    @GameTest(template = "platform")
    public static void doNotRewriteMultiBottleDatapacks(GameTestHelper h) {
        var id = HeadInAJar.id("saline_bottle");
        var recipe = h.getLevel().getRecipeManager().byKey(id).orElseThrow();
        Ingredient water = SalineWater.requirement(recipe);
        h.assertTrue(water != null, "Stock saline must request water");
        var replacement = new ShapelessRecipe("", CraftingBookCategory.MISC, new ItemStack(ModRegistry.SALINE_BOTTLE.get()),
                NonNullList.of(Ingredient.EMPTY, water, Ingredient.of(Items.POTION)));
        h.assertTrue(SalineWater.requirement(new RecipeHolder<>(id, replacement)) == null, "Ambiguous potion substitution");
        h.succeed();
    }

    private static ItemStack water() {
        return PotionContents.createItemStack(Items.POTION, Potions.WATER);
    }

    private static void takeSaline(GameTestHelper h, Book book) {
        var output = book.menu.getSlot(0).getItem();
        h.assertTrue(output.is(ModRegistry.SALINE_BOTTLE.get()) && output.getCount() == 2, "Missing saline pair");
        book.menu.quickMoveStack(book.player, 0);
        h.assertValueEqual(book.player.getInventory().countItem(ModRegistry.SALINE_BOTTLE.get()), 2, "Saline taken");
        for (int i = 6; i <= 8; i++) {
            h.assertValueEqual(book.player.getInventory().getItem(i).getCount(), 2, "Dry ingredient left in slot " + i);
        }
        for (int i = 0; i < book.menu.getSize(); i++) {
            h.assertFalse(book.menu.getSlot(i).hasItem(), "Leftover or duplicate in grid slot " + i);
        }
    }

    @GameTest(template = "platform")
    public static void salineBookFillsInventoryGrid(GameTestHelper h) {
        withBook(h, false, book -> {
            book.player.getInventory().setItem(0, water());
            book.click(false);
            takeSaline(h, book);
            h.assertValueEqual(book.player.getInventory().countItem(Items.POTION), 0, "Bottle not spent");
        });
    }

    @GameTest(template = "platform")
    public static void salineShiftClickChoosesUsableWaterAtTable(GameTestHelper h) {
        withBook(h, true, book -> {
            var inventory = book.player.getInventory();
            var healing = PotionContents.createItemStack(Items.POTION, Potions.HEALING);
            var named = water();
            named.set(DataComponents.CUSTOM_NAME, Component.literal("Keep"));
            var spring = water();
            spring.set(DataComponents.ITEM_NAME, Component.literal("Spring water"));
            inventory.setItem(0, healing.copy());
            inventory.setItem(1, named.copy());
            inventory.setItem(2, spring.copy());
            inventory.setItem(3, water());
            book.click(true);
            h.assertTrue(ItemStack.matches(book.menu.getSlot(1).getItem(), spring), "Lost the first eligible bottle's components");
            book.click(true);
            takeSaline(h, book);
            h.assertTrue(ItemStack.matches(inventory.getItem(0), healing), "Used a healing potion");
            h.assertTrue(ItemStack.matches(inventory.getItem(1), named), "Used a named bottle");
            h.assertTrue(ItemStack.matches(inventory.getItem(3), water()), "Spent an extra water bottle");
            h.assertValueEqual(inventory.countItem(Items.POTION), 3, "Wrong bottle count");
        });
    }

    @GameTest(template = "platform")
    public static void salineBookReusesWaterAlreadyOnGrid(GameTestHelper h) {
        withBook(h, false, book -> {
            book.menu.getSlot(4).set(water());
            book.click(true);
            takeSaline(h, book);
            h.assertValueEqual(book.player.getInventory().countItem(Items.POTION), 0, "Duplicated water from grid");
        });
    }

    @GameTest(template = "platform")
    public static void salineBookRefusesOtherPotionsWithoutPartialPlacement(GameTestHelper h) {
        withBook(h, true, book -> {
            var inventory = book.player.getInventory();
            var awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
            inventory.setItem(0, awkward.copy());
            inventory.setItem(1, new ItemStack(Items.POTION));
            for (boolean shift : new boolean[]{false, true}) {
                book.click(shift);
                for (int i = 0; i < book.menu.getSize(); i++) {
                    h.assertFalse(book.menu.getSlot(i).hasItem(), "Partial placement in slot " + i);
                }
                h.assertTrue(ItemStack.matches(inventory.getItem(0), awkward), "Changed awkward potion");
                h.assertValueEqual(inventory.countItem(Items.POTION), 2, "Spent a non-water potion");
                for (int i = 6; i <= 8; i++) {
                    h.assertValueEqual(inventory.getItem(i).getCount(), 3, "Moved slot " + i + " without water");
                }
            }
        });
    }
}
