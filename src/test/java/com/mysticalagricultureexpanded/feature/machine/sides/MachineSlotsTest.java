package com.mysticalagricultureexpanded.feature.machine.sides;

import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MachineSlotsTest {
    @Test
    void eachSlotHasItsRoles() {
        // Like the Soul Extractor: slot 2 is an input and the output
        var slots = MachineSlots.builder(4).inputs(0, 2).fuel(3).output(2).build();
        assertEquals(4, slots.size());
        assertTrue(slots.isInput(0) && slots.isInput(1) && slots.isInput(2));
        assertTrue(slots.isOutput(2));
        assertFalse(slots.isOutput(1));
        assertTrue(slots.isFuel(3));
        assertFalse(slots.isFuel(0));
    }

    @Test
    void slotsOutsideTheMachineHaveNoRole() {
        var slots = MachineSlots.builder(2).input(0).output(1).build();
        assertFalse(slots.isInput(-1));
        assertFalse(slots.isOutput(2));
    }

    @Test
    void supportsOnlyModesItHasSlotsFor() {
        var noInputs = MachineSlots.builder(3).fuel(0).outputs(1, 2).build();
        assertFalse(noInputs.hasInputs());
        assertTrue(noInputs.hasFuel());
        assertTrue(noInputs.hasOutputs());
        assertTrue(noInputs.supports(SideMode.DEFAULT));
        assertTrue(noInputs.supports(SideMode.NONE));
        assertFalse(noInputs.supports(SideMode.INPUT));
        assertFalse(noInputs.supports(SideMode.INPUT_OUTPUT));
        assertTrue(noInputs.supports(SideMode.FUEL));
        assertTrue(noInputs.supports(SideMode.OUTPUT));

        var noOutputs = MachineSlots.builder(2).input(0).fuel(1).build();
        assertTrue(noOutputs.supports(SideMode.INPUT));
        assertFalse(noOutputs.supports(SideMode.INPUT_OUTPUT));
        assertFalse(noOutputs.supports(SideMode.OUTPUT));
        assertFalse(MachineSlots.builder(1).output(0).build().supports(SideMode.FUEL));
    }

    @Test
    void theInputFilterDecidesWhatGoesIn() {
        // Items have no components in unit tests, so only the empty stack can be made
        var any = MachineSlots.builder(1).input(0).build();
        assertTrue(any.acceptsInput(ItemStack.EMPTY));
        var none = MachineSlots.builder(1).input(0).inputFilter(stack -> false).build();
        assertFalse(none.acceptsInput(ItemStack.EMPTY));
        var empty = MachineSlots.builder(1).input(0).inputFilter(ItemStack::isEmpty).build();
        assertTrue(empty.acceptsInput(ItemStack.EMPTY));
    }

    @Test
    void theBuilderCanBeReusedAfterBuilding() {
        var builder = MachineSlots.builder(2).input(0);
        var built = builder.build();
        builder.output(1);
        assertFalse(built.isOutput(1));
        assertTrue(builder.build().isOutput(1));
    }
}
