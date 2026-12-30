package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which of MA's worn armor pieces the armor layer leaves out, because a reshaped one is drawn in its place. */
class ReshapedArmorTest {
    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void theHelmetChestplateAndLeggingsAreReplacedOnAFullSet() {
        var state = fullSet();
        assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.HEAD));
        assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.CHEST));
        assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.LEGS));
        // the boots keep MA's look
        assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.FEET));
    }

    @Test
    void eachIsDrawnAsInMaWhenItsSwitchOrAllWornArmorChangesAreOff() {
        var state = fullSet();
        TestConfig.with(ModConfigs.WORN_ARMOR_RINGED_HELMET, false, () -> {
            assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.HEAD));
            assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.CHEST));
            assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.LEGS));
        });
        TestConfig.with(ModConfigs.WORN_ARMOR_CHAINMAIL_CHESTPLATE, false, () -> {
            assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.HEAD));
            assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.CHEST));
            assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.LEGS));
        });
        TestConfig.with(ModConfigs.WORN_ARMOR_PLATED_LEGGINGS, false, () -> {
            assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.HEAD));
            assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.CHEST));
            assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.LEGS));
        });
        TestConfig.with(ModConfigs.WORN_ARMOR_CHANGES_ENABLED, false, () -> {
            assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.HEAD));
            assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.CHEST));
            assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.LEGS));
        });
    }

    @Test
    void otherArmorAndBabiesAreDrawnAsInMa() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.SUPREMIUM_HELMET.get());
        state.chestEquipment = new ItemStack(ModItems.SUPREMIUM_CHESTPLATE.get());
        state.legsEquipment = new ItemStack(ModItems.SUPREMIUM_LEGGINGS.get());
        assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.HEAD));
        assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.CHEST));
        assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.LEGS));
        var empty = new HumanoidRenderState();
        assertFalse(ReshapedArmor.replaces(empty, EquipmentSlot.HEAD));
        assertFalse(ReshapedArmor.replaces(empty, EquipmentSlot.CHEST));
        assertFalse(ReshapedArmor.replaces(empty, EquipmentSlot.LEGS));
        var baby = fullSet();
        baby.isBaby = true;
        assertFalse(ReshapedArmor.replaces(baby, EquipmentSlot.HEAD));
        assertFalse(ReshapedArmor.replaces(baby, EquipmentSlot.CHEST));
        assertFalse(ReshapedArmor.replaces(baby, EquipmentSlot.LEGS));
    }

    private static HumanoidRenderState fullSet() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        state.chestEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get());
        state.legsEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get());
        state.feetEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOOTS.get());
        return state;
    }
}
