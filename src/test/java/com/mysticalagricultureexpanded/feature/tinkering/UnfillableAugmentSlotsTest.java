package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which empty augment slots no augment can usefully fill, and why. */
class UnfillableAugmentSlotsTest {
    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void anAxeTakesOnlyMiningAoesSoItsSecondSlotCantBeFilled() {
        var unfillable = find(ModItems.AWAKENED_SUPREMIUM_AXE.get());

        assertEquals(Set.of(1), unfillable.keySet());
        var why = unfillable.get(1);
        assertEquals(UnfillableAugmentSlots.Reason.ONE_EACH, why.reason());
        assertEquals(List.of(ModAugments.MINING_AOE_I, ModAugments.MINING_AOE_II, ModAugments.MINING_AOE_III, ModAugments.MINING_AOE_IV), why.augments());
        assertEquals(0, why.turnedOff());
    }

    @Test
    void aMiningAoeOnAnAxeClashesWithEveryOtherAugmentItTakesInEitherSlot() {
        for (int slot = 0; slot < 2; slot++) {
            var axe = new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get());
            AugmentUtils.addAugment(axe, ModAugments.MINING_AOE_II, slot);
            var unfillable = UnfillableAugmentSlots.find(axe, registry());

            int other = 1 - slot;
            assertEquals(Set.of(other), unfillable.keySet());
            assertEquals(UnfillableAugmentSlots.Reason.CLASHES, unfillable.get(other).reason());
            assertEquals(List.of(ModAugments.MINING_AOE_II), unfillable.get(other).augments());
        }
    }

    @Test
    void anAugmentOfAnotherKindLeavesRoomForAMiningAoe() {
        // MA lets any augment be put on with a command or another mod; a Night Vision on an axe doesn't clash
        var axe = new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get());
        AugmentUtils.addAugment(axe, ModAugments.NIGHT_VISION, 0);

        assertEquals(Map.of(), UnfillableAugmentSlots.find(axe, registry()));
    }

    @Test
    void equipmentWithTwoKindsOfAugmentsHasRoomInBothSlots() {
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_SHOVEL.get()), "Mining and Pathing AOE");
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_SWORD.get()), "Strength and Attack AOE");
        assertEquals(Map.of(), find(ModItems.AWAKENED_SUPREMIUM_HELMET.get()));
    }

    @Test
    void aStrengthOnASwordLeavesRoomForAnAttackAoeButNotAnotherStrength() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.STRENGTH_III, 0);
        assertEquals(Map.of(), UnfillableAugmentSlots.find(sword, registry()));

        var strengthOnly = registry().stream().filter(augment -> augment != ModAugments.ATTACK_AOE_I
                && augment != ModAugments.ATTACK_AOE_II && augment != ModAugments.ATTACK_AOE_III).toList();
        assertEquals(Set.of(1), UnfillableAugmentSlots.find(sword, strengthOnly).keySet());
    }

    @Test
    void speedsAndAttackAoesAddUpSoASecondOneIsUseful() {
        var leggings = new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get());
        assertEquals(Map.of(), UnfillableAugmentSlots.find(leggings, List.of(ModAugments.SPEED_III)), "two Speed IIIs in two empty slots");
        AugmentUtils.addAugment(leggings, ModAugments.SPEED_III, 0);
        assertEquals(Map.of(), UnfillableAugmentSlots.find(leggings, List.of(ModAugments.SPEED_I, ModAugments.SPEED_III)));

        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.ATTACK_AOE_III, 1);
        assertEquals(Map.of(), UnfillableAugmentSlots.find(sword, List.of(ModAugments.ATTACK_AOE_III)));
    }

    @Test
    void equipmentNoAugmentGoesOnHasNoFillableSlot() {
        for (var item : List.of(ModItems.AWAKENED_SUPREMIUM_BOW.get(), ModItems.AWAKENED_SUPREMIUM_CROSSBOW.get(), ModItems.AWAKENED_SUPREMIUM_SPEAR.get(),
                ModItems.AWAKENED_SUPREMIUM_SHEARS.get(), ModItems.AWAKENED_SUPREMIUM_FISHING_ROD.get(), ModItems.AWAKENED_SUPREMIUM_SICKLE.get(),
                ModItems.AWAKENED_SUPREMIUM_SCYTHE.get())) {
            var unfillable = find(item);
            assertEquals(Set.of(0, 1), unfillable.keySet(), item.toString());
            assertEquals(UnfillableAugmentSlots.Reason.NO_AUGMENT, unfillable.get(0).reason(), item.toString());
        }
        assertEquals(Set.of(0), find(ModItems.AWAKENED_SUPREMIUM_STAFF.get()).keySet(), "the staff has one slot");
    }

    @Test
    void aLowTierSwordIsToldWhichTierItsAugmentsStartAt() {
        var unfillable = find(ModItems.INFERIUM_SWORD.get());

        assertEquals(Set.of(0), unfillable.keySet());
        assertEquals(UnfillableAugmentSlots.Reason.TIER_TOO_LOW, unfillable.get(0).reason());
        assertEquals(3, unfillable.get(0).lowestTier());
        assertEquals(Map.of(), find(ModItems.TERTIUM_SWORD.get()));
    }

    @Test
    void turnedOffAugmentsDontFitButAreCounted() {
        var miningAoes = List.of(ModAugments.MINING_AOE_I, ModAugments.MINING_AOE_II, ModAugments.MINING_AOE_III, ModAugments.MINING_AOE_IV);
        var pick = ModItems.AWAKENED_SUPREMIUM_PICKAXE.get();
        try {
            ModAugments.MINING_AOE_I.setEnabled(false);
            var some = find(pick).get(1);
            assertEquals(miningAoes.subList(1, 4), some.augments());
            assertEquals(1, some.turnedOff());

            miningAoes.forEach(augment -> augment.setEnabled(false));
            var none = find(pick);
            assertEquals(Set.of(0, 1), none.keySet());
            assertEquals(UnfillableAugmentSlots.Reason.NO_AUGMENT, none.get(0).reason());
            assertEquals(4, none.get(0).turnedOff());
        } finally {
            miningAoes.forEach(augment -> augment.setEnabled(true));
        }
    }

    @Test
    void anAugmentFromAnotherModIsAKindOfItsOwn() {
        var other = new Augment(net.minecraft.resources.Identifier.fromNamespaceAndPath("othermod", "mining_aoe_v"), 5,
                java.util.EnumSet.of(com.blakebr0.mysticalagriculture.api.tinkering.AugmentType.PICKAXE), 0, 0) { };
        assertNotEquals(AugmentKind.of(ModAugments.MINING_AOE_I), AugmentKind.of(other));
        assertFalse(AugmentKind.of(other).stacks());

        var pick = new ItemStack(ModItems.AWAKENED_SUPREMIUM_PICKAXE.get());
        AugmentUtils.addAugment(pick, ModAugments.MINING_AOE_IV, 0);
        assertEquals(Map.of(), UnfillableAugmentSlots.find(pick, List.of(ModAugments.MINING_AOE_I, other)));
        AugmentUtils.addAugment(pick, other, 0);
        assertEquals(Set.of(1), UnfillableAugmentSlots.find(pick, List.of(other)).keySet(), "it clashes with itself");
    }

    @Test
    void aFullOrNonTinkerableItemHasNothingToWarnAbout() {
        var axe = new ItemStack(ModItems.AWAKENED_SUPREMIUM_AXE.get());
        AugmentUtils.addAugment(axe, ModAugments.MINING_AOE_I, 0);
        AugmentUtils.addAugment(axe, ModAugments.MINING_AOE_IV, 1);
        assertEquals(Map.of(), UnfillableAugmentSlots.find(axe, registry()));
        assertEquals(Map.of(), UnfillableAugmentSlots.find(new ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE), registry()));
        assertEquals(Map.of(), UnfillableAugmentSlots.find(ItemStack.EMPTY, registry()));
    }

    @Test
    void sameKindIsSameTierlessAugmentAndOnlySpeedAndAttackAoeStack() {
        assertEquals(AugmentKind.of(ModAugments.HEALTH_BOOST_I), AugmentKind.of(ModAugments.HEALTH_BOOST_V));
        assertNotEquals(AugmentKind.of(ModAugments.HEALTH_BOOST_I), AugmentKind.of(ModAugments.ABSORPTION_I));
        assertNotEquals(AugmentKind.of(ModAugments.NIGHT_VISION), AugmentKind.of(ModAugments.WATER_BREATHING));
        var stacking = registry().stream().filter(augment -> AugmentKind.of(augment).stacks()).toList();
        assertEquals(List.of(ModAugments.SPEED_I, ModAugments.SPEED_II, ModAugments.ATTACK_AOE_I, ModAugments.SPEED_III,
                ModAugments.ATTACK_AOE_II, ModAugments.ATTACK_AOE_III), stacking);
        assertTrue(AugmentKind.of(ModAugments.SPEED_I).goesWith(AugmentKind.of(ModAugments.SPEED_III)));
        assertFalse(AugmentKind.of(ModAugments.LUCK_I).goesWith(AugmentKind.of(ModAugments.LUCK_III)));
    }

    private static Map<Integer, UnfillableAugmentSlots.Unfillable> find(Item item) {
        return UnfillableAugmentSlots.find(new ItemStack(item), registry());
    }

    private static Collection<Augment> registry() {
        return MysticalAgricultureAPI.getAugmentRegistry().getAugments();
    }
}
