package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModCrops;
import com.blakebr0.mysticalagriculture.tileentity.TinkeringTableTileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Which slots of MA's Tinkering Table take items: no essence in the padlocked essence slots, no item with no use there. */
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
