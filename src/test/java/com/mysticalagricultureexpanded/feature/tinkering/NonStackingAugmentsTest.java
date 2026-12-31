package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Which augments on an equipment piece do nothing, since another of their kind is on it and the two don't stack. */
class NonStackingAugmentsTest {
    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void twoHealthBoostVsAreOneHealthBoostV() {
        var found = find(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), ModAugments.HEALTH_BOOST_V, ModAugments.HEALTH_BOOST_V);
        assertEquals(Map.of(1, new NonStackingAugments.Idle(NonStackingAugments.Reason.SAME, ModAugments.HEALTH_BOOST_V, 0)), found);
    }

    @Test
    void ofTwoLevelsOnlyTheHigherCountsInEitherSlot() {
        assertEquals(Map.of(0, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.HEALTH_BOOST_V, 1)),
                find(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), ModAugments.HEALTH_BOOST_III, ModAugments.HEALTH_BOOST_V));
        assertEquals(Map.of(1, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.HEALTH_BOOST_V, 0)),
                find(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), ModAugments.HEALTH_BOOST_V, ModAugments.HEALTH_BOOST_III));
        assertEquals(Map.of(0, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.MINING_AOE_IV, 1)),
                find(ModItems.AWAKENED_SUPREMIUM_AXE.get(), ModAugments.MINING_AOE_II, ModAugments.MINING_AOE_IV));
        assertEquals(Map.of(1, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.HASTE_III, 0)),
                find(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get(), ModAugments.HASTE_III, ModAugments.HASTE_I));
    }

    @Test
    void forStrengthAndAbsorptionTheHigherCountsWhereverItIs() {
        assertEquals(Map.of(0, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.STRENGTH_III, 1)),
                find(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModAugments.STRENGTH_I, ModAugments.STRENGTH_III));
        assertEquals(Map.of(1, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.STRENGTH_III, 0)),
                find(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModAugments.STRENGTH_III, ModAugments.STRENGTH_I));
        assertEquals(Map.of(0, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.ABSORPTION_V, 1)),
                find(ModItems.AWAKENED_SUPREMIUM_BOOTS.get(), ModAugments.ABSORPTION_II, ModAugments.ABSORPTION_V));
    }

    @Test
    void withoutHighestWinsTheFirstSlotCountsForStrengthAndAbsorptionEvenIfLower() {
        TestConfig.with(ModConfigs.AUGMENT_HIGHEST_WINS, false, () -> {
            assertEquals(Map.of(1, new NonStackingAugments.Idle(NonStackingAugments.Reason.NOT_FIRST, ModAugments.STRENGTH_I, 0)),
                    find(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModAugments.STRENGTH_I, ModAugments.STRENGTH_III));
            assertEquals(Map.of(1, new NonStackingAugments.Idle(NonStackingAugments.Reason.LOWER, ModAugments.STRENGTH_III, 0)),
                    find(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModAugments.STRENGTH_III, ModAugments.STRENGTH_I));
            assertEquals(Map.of(1, new NonStackingAugments.Idle(NonStackingAugments.Reason.NOT_FIRST, ModAugments.ABSORPTION_II, 0)),
                    find(ModItems.AWAKENED_SUPREMIUM_BOOTS.get(), ModAugments.ABSORPTION_II, ModAugments.ABSORPTION_V));
        });
    }

    @Test
    void speedsAndAttackAoesAddUpAndDifferentKindsDontClash() {
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get(), ModAugments.SPEED_III, ModAugments.SPEED_III));
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModAugments.ATTACK_AOE_I, ModAugments.ATTACK_AOE_III));
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_SWORD.get(), ModAugments.STRENGTH_III, ModAugments.ATTACK_AOE_III));
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), ModAugments.HEALTH_BOOST_V, ModAugments.ABSORPTION_V));
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), ModAugments.NIGHT_VISION, ModAugments.WATER_BREATHING));
    }

    @Test
    void oneOrNoAugmentOrNoEquipmentHasNothingToWarnAbout() {
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), ModAugments.HEALTH_BOOST_V, null));
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_HELMET.get(), null, null));
        assertEquals(Map.of(), NonStackingAugments.find(new ItemStack(Items.DIAMOND_HELMET)));
        assertEquals(Map.of(), NonStackingAugments.find(ItemStack.EMPTY));
    }

    private static Map<Integer, NonStackingAugments.Idle> find(Item item, Augment first, Augment second) {
        var stack = new ItemStack(item);
        if (first != null)
            AugmentUtils.addAugment(stack, first, 0);
        if (second != null)
            AugmentUtils.addAugment(stack, second, 1);
        return NonStackingAugments.find(stack);
    }
}
