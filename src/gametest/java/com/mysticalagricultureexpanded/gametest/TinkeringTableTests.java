package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModCrops;
import com.blakebr0.mysticalagriculture.tileentity.TinkeringTableTileEntity;
import com.mysticalagricultureexpanded.feature.tinkering.HiddenTinkeringTable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

/** MA's Tinkering Table: which slots take items, and the table hidden from the game while placed ones keep working. */
public final class TinkeringTableTests {
    private static final BlockPos PLAYER = new BlockPos(3, 1, 3);
    private static final int ITEM_SLOT = 0;
    private static final int FIRST_ESSENCE_SLOT = 3;
    private static final int LAST_ESSENCE_SLOT = 6;
    /** The first slot of the player's inventory past the hotbar. */
    private static final int INVENTORY_SLOT = 9;

    private TinkeringTableTests() { }

    @ModGameTest
    public static void lockedEssenceSlotsTakeNoEssence(GameTestHelper helper) {
        var menu = menuWith(helper, ModItems.INFERIUM_SWORD.get());
        var essence = new ItemStack(ModCrops.AIR.getEssenceItem());

        helper.assertFalse(menu.getSlot(FIRST_ESSENCE_SLOT).mayPlace(essence), "a padlocked essence slot takes essence");
        Expect.equal(helper, shiftClickEssence(helper, menu), 1, "air essence left in the inventory after shift-clicking it under a sword");
        helper.succeed();
    }

    @ModGameTest
    public static void openEssenceSlotsTakeEssence(GameTestHelper helper) {
        var menu = menuWith(helper, ModItems.INFERIUM_STAFF.get());

        Expect.equal(helper, shiftClickEssence(helper, menu), 0, "air essence left in the inventory after shift-clicking it under a staff");
        helper.assertTrue(menu.getSlot(FIRST_ESSENCE_SLOT).hasItem(), "the air essence isn't in its slot");
        helper.succeed();
    }

    @ModGameTest(config = "TinkeringTable.lockedSlotsTakeNoEssence=false")
    public static void lockedEssenceSlotsTakeEssenceWithTheOptionOff(GameTestHelper helper) {
        // MA's own behavior: the essence goes into the padlocked slot, out of sight
        Expect.equal(helper, shiftClickEssence(helper, menuWith(helper, ModItems.INFERIUM_SWORD.get())), 0,
                "air essence left in the inventory after shift-clicking it under a sword, with the option off");
        helper.succeed();
    }

    @ModGameTest(config = "TinkeringTable.enabled=false")
    public static void lockedEssenceSlotsTakeEssenceWithTheChangesOff(GameTestHelper helper) {
        Expect.equal(helper, shiftClickEssence(helper, menuWith(helper, ModItems.INFERIUM_SWORD.get())), 0,
                "air essence left in the inventory after shift-clicking it under a sword, with the changes off");
        helper.succeed();
    }

    @ModGameTest
    public static void theItemSlotTakesItemsWithAugmentSlots(GameTestHelper helper) {
        var menu = menuWith(helper, null);
        for (var item : new Item[] { ModItems.INFERIUM_SWORD.get(), ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModItems.INFERIUM_STAFF.get() })
            helper.assertTrue(menu.getSlot(ITEM_SLOT).mayPlace(new ItemStack(item)), "the table doesn't take " + item);
        helper.assertFalse(menu.getSlot(ITEM_SLOT).mayPlace(new ItemStack(ModCrops.AIR.getEssenceItem())), "the table takes essence as its item");
        helper.succeed();
    }

    @ModGameTest
    public static void theTableHasNoRecipe(GameTestHelper helper) {
        var recipes = helper.getLevel().getServer().getRecipeManager();
        helper.assertTrue(recipes.byKey(recipe("tinkering_table")).isEmpty(), "the Tinkering Table still has a recipe");
        helper.assertTrue(recipes.byKey(recipe("infusion_altar")).isPresent(), "MA's other recipes are gone too");
        helper.succeed();
    }

    @ModGameTest
    public static void theTableIsHiddenFromTheCreativeTabAndJei(GameTestHelper helper) {
        helper.assertFalse(creativeTabHasTable(helper), "the Tinkering Table is in MA's creative tab");
        Expect.equal(helper, HiddenTinkeringTable.hiddenStacks().size(), 1, "stacks hidden from JEI");
        helper.succeed();
    }

    @ModGameTest(config = "TinkeringTable.hideTable=false")
    public static void theTableIsShownWithTheOptionOff(GameTestHelper helper) {
        helper.assertTrue(creativeTabHasTable(helper), "the Tinkering Table isn't in MA's creative tab with the option off");
        helper.assertTrue(HiddenTinkeringTable.hiddenStacks().isEmpty(), "JEI hides the table with the option off");
        helper.succeed();
    }

    @ModGameTest(config = "TinkeringTable.enabled=false")
    public static void theTableIsShownWithTheChangesOff(GameTestHelper helper) {
        helper.assertTrue(creativeTabHasTable(helper), "the Tinkering Table isn't in MA's creative tab with the changes off");
        helper.assertTrue(HiddenTinkeringTable.hiddenStacks().isEmpty(), "JEI hides the table with the changes off");
        helper.succeed();
    }

    @ModGameTest
    public static void aPlacedTableStillWorks(GameTestHelper helper) {
        helper.setBlock(PLAYER, ModBlocks.TINKERING_TABLE.get());
        helper.assertTrue(helper.getBlockEntity(PLAYER, TinkeringTableTileEntity.class) != null, "a placed Tinkering Table has no block entity");
        helper.succeed();
    }

    private static ResourceKey<Recipe<?>> recipe(String name) {
        return ResourceKey.create(Registries.RECIPE, MysticalAgricultureAPI.resource(name));
    }

    /** Builds MA's creative tab, and gives whether it or the search tab has the Tinkering Table. */
    private static boolean creativeTabHasTable(GameTestHelper helper) {
        var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(MysticalAgricultureAPI.resource("creative_tab"));
        var level = helper.getLevel();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), true, level.registryAccess()));
        var table = ModBlocks.TINKERING_TABLE.get().asItem();
        var inTab = tab.getDisplayItems().stream().anyMatch(stack -> stack.is(table));
        var inSearch = tab.getSearchTabDisplayItems().stream().anyMatch(stack -> stack.is(table));
        helper.assertTrue(inTab == inSearch, "the tab and the search tab disagree on the Tinkering Table");
        return inTab;
    }

    /** A server's Tinkering Table menu for a player, with this item in the table. */
    private static TinkeringTableContainer menuWith(GameTestHelper helper, Item item) {
        var player = TestPlayers.at(helper, PLAYER);
        var menu = new TinkeringTableContainer(0, player.getInventory(), TinkeringTableTileEntity.createInventoryHandler(), helper.absolutePos(PLAYER));
        if (item != null)
            menu.getSlot(ITEM_SLOT).set(new ItemStack(item));
        return menu;
    }

    /** Shift-clicks one air essence from the player's inventory into the table, and gives how many are left there. */
    private static int shiftClickEssence(GameTestHelper helper, TinkeringTableContainer menu) {
        var slot = inventorySlot(helper, menu);
        slot.set(new ItemStack(ModCrops.AIR.getEssenceItem()));
        menu.quickMoveStack(((Inventory) slot.container).player, menu.slots.indexOf(slot));
        for (int i = FIRST_ESSENCE_SLOT + 1; i <= LAST_ESSENCE_SLOT; i++)
            helper.assertFalse(menu.getSlot(i).hasItem(), "air essence went into another essence slot");
        return slot.getItem().getCount();
    }

    private static Slot inventorySlot(GameTestHelper helper, TinkeringTableContainer menu) {
        for (var slot : menu.slots)
            if (slot.container instanceof Inventory && slot.getContainerSlot() == INVENTORY_SLOT)
                return slot;
        throw helper.assertionException(Component.literal("the menu has no player inventory slot " + INVENTORY_SLOT));
    }
}
