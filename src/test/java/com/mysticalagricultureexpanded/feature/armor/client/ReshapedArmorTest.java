package com.mysticalagricultureexpanded.feature.armor.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.DetailedArmorOn;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which of MA's worn armor pieces the armor layer leaves out, because a reshaped one is drawn in its place. */
@ExtendWith(DetailedArmorOn.class)
class ReshapedArmorTest {
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void everyPieceIsReplacedOnAFullSet() {
        var state = fullSet();
        for (var slot : SLOTS)
            assertTrue(ReshapedArmor.replaces(state, slot), slot.toString());
        assertFalse(ReshapedArmor.replaces(state, EquipmentSlot.MAINHAND));
    }

    @Test
    void eachIsDrawnAsInMaWhenItsSwitchOrAllWornArmorChangesAreOff() {
        var state = fullSet();
        Map<EquipmentSlot, ModConfigSpec.BooleanValue> switches = Map.of(EquipmentSlot.HEAD, ModConfigs.DETAILED_ARMOR_RINGED_HELMET,
                EquipmentSlot.CHEST, ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE, EquipmentSlot.LEGS, ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS,
                EquipmentSlot.FEET, ModConfigs.DETAILED_ARMOR_RINGED_BOOTS);
        switches.forEach((off, option) -> TestConfig.with(option, false, () -> {
            for (var slot : SLOTS)
                assertEquals(slot != off, ReshapedArmor.replaces(state, slot), option.getPath() + ", " + slot);
        }));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> {
            for (var slot : SLOTS)
                assertFalse(ReshapedArmor.replaces(state, slot), slot.toString());
        });
    }

    @Test
    void otherArmorAndBabiesAreDrawnAsInMa() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.SUPREMIUM_HELMET.get());
        state.chestEquipment = new ItemStack(ModItems.SUPREMIUM_CHESTPLATE.get());
        state.legsEquipment = new ItemStack(ModItems.SUPREMIUM_LEGGINGS.get());
        state.feetEquipment = new ItemStack(ModItems.SUPREMIUM_BOOTS.get());
        var baby = fullSet();
        baby.isBaby = true;
        for (var slot : SLOTS) {
            assertFalse(ReshapedArmor.replaces(state, slot), slot.toString());
            assertFalse(ReshapedArmor.replaces(new HumanoidRenderState(), slot), slot.toString());
            assertFalse(ReshapedArmor.replaces(baby, slot), slot.toString());
        }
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
