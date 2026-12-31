package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.AugmentType;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which items the Tinkering Table's item and elemental essence slots take. */
class TinkeringTableRulesTest {
    private static final int ITEM_SLOT = 0;
    private static final int FIRST_ESSENCE_SLOT = 3;

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void itemsWithAnAugmentSlotOrThatTakeEssenceHaveUses() {
        assertTrue(TinkeringTableRules.hasUses(ModItems.INFERIUM_SWORD.get()), "one augment slot");
        assertTrue(TinkeringTableRules.hasUses(ModItems.AWAKENED_SUPREMIUM_SWORD.get()), "two augment slots");
        assertTrue(TinkeringTableRules.hasUses(ModItems.INFERIUM_STAFF.get()), "takes essence");
    }

    @Test
    void aTinkerableWithNoAugmentSlotsThatTakesNoEssenceHasNone() {
        assertFalse(TinkeringTableRules.hasUses(TestClient.allocate(NoSlots.class)));
    }

    @Test
    void theItemSlotKeepsOutItemsWithNoUses() {
        assertFalse(TinkeringTableRules.itemSlotTakes(TestClient.allocate(NoSlots.class)));
        assertTrue(TinkeringTableRules.itemSlotTakes(ModItems.INFERIUM_SWORD.get()));
        assertTrue(TinkeringTableRules.itemSlotTakes(ModItems.INFERIUM_STAFF.get()));
    }

    @Test
    void theItemSlotTakesItemsWithNoUsesWithTheOptionOrTheChangesOff() {
        var noSlots = TestClient.allocate(NoSlots.class);

        TestConfig.with(ModConfigs.TINKERING_TABLE_REJECT_ITEMS_WITHOUT_SLOTS, false, () ->
                assertTrue(TinkeringTableRules.itemSlotTakes(noSlots)));
        TestConfig.with(ModConfigs.TINKERING_TABLE_CHANGES_ENABLED, false, () ->
                assertTrue(TinkeringTableRules.itemSlotTakes(noSlots)));
    }

    @Test
    void essenceSlotsOnlyTakeEssenceWhileOpen() {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        var essenceSlot = menu.getSlot(FIRST_ESSENCE_SLOT);

        menu.getSlot(ITEM_SLOT).set(new ItemStack(ModItems.INFERIUM_SWORD.get()));
        assertFalse(TinkeringTableRules.essenceSlotTakes(essenceSlot), "padlocked under a sword");

        menu.getSlot(ITEM_SLOT).set(new ItemStack(ModItems.INFERIUM_STAFF.get()));
        assertTrue(TinkeringTableRules.essenceSlotTakes(essenceSlot), "open under a staff");

        menu.getSlot(ITEM_SLOT).set(ItemStack.EMPTY);
        assertFalse(TinkeringTableRules.essenceSlotTakes(essenceSlot), "padlocked with nothing in the table");
    }

    @Test
    void essenceSlotsTakeEssenceAsInMaWithTheOptionOrTheChangesOff() {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        var essenceSlot = menu.getSlot(FIRST_ESSENCE_SLOT);
        menu.getSlot(ITEM_SLOT).set(new ItemStack(ModItems.INFERIUM_SWORD.get()));

        TestConfig.with(ModConfigs.TINKERING_TABLE_LOCKED_SLOTS_TAKE_NO_ESSENCE, false, () ->
                assertTrue(TinkeringTableRules.essenceSlotTakes(essenceSlot)));
        TestConfig.with(ModConfigs.TINKERING_TABLE_CHANGES_ENABLED, false, () ->
                assertTrue(TinkeringTableRules.essenceSlotTakes(essenceSlot)));
    }

    /** Another mod's tinkerable, with no augment slots, which doesn't take essence. */
    static final class NoSlots extends Item implements ITinkerable {
        private NoSlots() {
            super(null);
        }

        @Override
        public int getAugmentSlots() {
            return 0;
        }

        @Override
        public EnumSet<AugmentType> getAugmentTypes() {
            return EnumSet.noneOf(AugmentType.class);
        }

        @Override
        public int getTinkerableTier() {
            return 1;
        }
    }
}
