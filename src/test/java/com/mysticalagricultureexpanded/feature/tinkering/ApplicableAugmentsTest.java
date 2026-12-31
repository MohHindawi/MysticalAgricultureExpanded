package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Which augments fit in an augment slot, and which of them would do something there. */
class ApplicableAugmentsTest {
    private static final List<Augment> STRENGTHS = List.of(ModAugments.STRENGTH_I, ModAugments.STRENGTH_II, ModAugments.STRENGTH_III);
    private static final List<Augment> ATTACK_AOES = List.of(ModAugments.ATTACK_AOE_I, ModAugments.ATTACK_AOE_II, ModAugments.ATTACK_AOE_III);

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void anEmptySwordTakesEveryStrengthAndAttackAoeInEitherSlot() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        for (int slot = 0; slot < 2; slot++) {
            var fits = ApplicableAugments.find(sword, slot, registry());
            assertEquals(List.of(ModAugments.STRENGTH_I, ModAugments.ATTACK_AOE_I, ModAugments.STRENGTH_II, ModAugments.ATTACK_AOE_II,
                    ModAugments.STRENGTH_III, ModAugments.ATTACK_AOE_III), fits.working(), "in registry order");
            assertEquals(List.of(), fits.idle());
            assertEquals(0, fits.turnedOff());
        }
    }

    @Test
    void theEquipmentsTierLimitsWhatFits() {
        var tertium = ApplicableAugments.find(new ItemStack(ModItems.TERTIUM_SWORD.get()), 0, registry());
        assertEquals(List.of(ModAugments.STRENGTH_I, ModAugments.ATTACK_AOE_I), tertium.working());

        var inferium = ApplicableAugments.find(new ItemStack(ModItems.INFERIUM_SWORD.get()), 0, registry());
        assertEquals(ApplicableAugments.Applicable.NONE, inferium, "its augments start at tier 3");
    }

    @Test
    void nextToAStrengthOnlyAHigherOneWorksAndAttackAoesStillAddUp() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.STRENGTH_II, 0);

        var fits = ApplicableAugments.find(sword, 1, registry());
        assertEquals(List.of(ModAugments.ATTACK_AOE_I, ModAugments.ATTACK_AOE_II, ModAugments.STRENGTH_III, ModAugments.ATTACK_AOE_III), fits.working());
        assertEquals(List.of(ModAugments.STRENGTH_I, ModAugments.STRENGTH_II), fits.idle(), "the same or lower does nothing");
    }

    @Test
    void withoutHighestWinsAStrengthAfterAnotherDoesNothingButOneBeforeItWorks() {
        TestConfig.with(ModConfigs.AUGMENT_HIGHEST_WINS, false, () -> {
            var after = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
            AugmentUtils.addAugment(after, ModAugments.STRENGTH_I, 0);
            assertEquals(STRENGTHS, ApplicableAugments.find(after, 1, registry()).idle(), "only the first slot's counts");

            var before = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
            AugmentUtils.addAugment(before, ModAugments.STRENGTH_III, 1);
            var fits = ApplicableAugments.find(before, 0, registry());
            assertEquals(List.of(), fits.idle(), "the first slot's counts, even if lower");
            assertEquals(6, fits.working().size());
        });
    }

    @Test
    void twoOfTheSameDoNothingUnlessTheirKindAddsUp() {
        var helmet = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        AugmentUtils.addAugment(helmet, ModAugments.NIGHT_VISION, 0);
        var helmetFits = ApplicableAugments.find(helmet, 1, registry());
        assertEquals(List.of(ModAugments.NIGHT_VISION), helmetFits.idle());

        var leggings = new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get());
        AugmentUtils.addAugment(leggings, ModAugments.SPEED_III, 0);
        var leggingsFits = ApplicableAugments.find(leggings, 1, registry());
        assertEquals(List.of(), leggingsFits.idle());
        assertEquals(List.of(ModAugments.SPEED_I, ModAugments.SPEED_II, ModAugments.SPEED_III),
                leggingsFits.working().stream().filter(augment -> AugmentKind.of(augment).equals(AugmentKind.of(ModAugments.SPEED_I))).toList());
    }

    @Test
    void turnedOffAugmentsDontFitButAreCounted() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        try {
            ATTACK_AOES.forEach(augment -> augment.setEnabled(false));
            var fits = ApplicableAugments.find(sword, 0, registry());
            assertEquals(STRENGTHS, fits.working());
            assertEquals(3, fits.turnedOff());
        } finally {
            ATTACK_AOES.forEach(augment -> augment.setEnabled(true));
        }
    }

    @Test
    void aSlotTheEquipmentHasntOrEquipmentThatTakesNoAugmentsHasNone() {
        var pickaxe = new ItemStack(ModItems.SUPREMIUM_PICKAXE.get());
        assertEquals(List.of(ModAugments.MINING_AOE_I, ModAugments.MINING_AOE_II, ModAugments.MINING_AOE_III, ModAugments.MINING_AOE_IV),
                ApplicableAugments.find(pickaxe, 0, registry()).working());
        assertEquals(ApplicableAugments.Applicable.NONE, ApplicableAugments.find(pickaxe, 1, registry()), "it has one slot");
        assertEquals(ApplicableAugments.Applicable.NONE, ApplicableAugments.find(pickaxe, -1, registry()));
        assertEquals(ApplicableAugments.Applicable.NONE, ApplicableAugments.find(new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOW.get()), 0, registry()));
        assertEquals(ApplicableAugments.Applicable.NONE, ApplicableAugments.find(new ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD), 0, registry()));
        assertEquals(ApplicableAugments.Applicable.NONE, ApplicableAugments.find(ItemStack.EMPTY, 0, registry()));
    }

    @Test
    void findingThemLeavesTheEquipmentAsItWas() {
        var sword = new ItemStack(ModItems.AWAKENED_SUPREMIUM_SWORD.get());
        AugmentUtils.addAugment(sword, ModAugments.STRENGTH_II, 0);
        var before = sword.copy();
        ApplicableAugments.find(sword, 1, registry());
        assertEquals(true, ItemStack.matches(before, sword));
        assertEquals(null, AugmentUtils.getAugment(sword, 1));
    }

    private static Collection<Augment> registry() {
        return MysticalAgricultureAPI.getAugmentRegistry().getAugments();
    }
}
