package com.mysticalagricultureexpanded.feature.machine.sides;

import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SideModeTest {
    /** Like the Harvester: fuel and outputs, no inputs. */
    private static final MachineSlots NO_INPUTS = MachineSlots.builder(3).fuel(0).outputs(1, 2).build();
    private static final MachineSlots ALL = MachineSlots.builder(3).input(0).fuel(1).output(2).build();

    @Test
    void anUnknownIndexIsDefault() {
        assertEquals(SideMode.DEFAULT, SideMode.byIndex(-1));
        assertEquals(SideMode.DEFAULT, SideMode.byIndex(SideMode.values().length));
        for (var mode : SideMode.values())
            assertEquals(mode, SideMode.byIndex(mode.ordinal()));
    }

    @Test
    void nextGoesThroughEveryModeTheMachineCanUse() {
        assertEquals(List.of(SideMode.values()), cycle(ALL, true));
        assertEquals(List.of(SideMode.DEFAULT, SideMode.FUEL, SideMode.OUTPUT, SideMode.NONE), cycle(NO_INPUTS, true));
    }

    @Test
    void previousGoesBackTheSameWay() {
        assertEquals(List.of(SideMode.DEFAULT, SideMode.NONE, SideMode.OUTPUT, SideMode.FUEL), cycle(NO_INPUTS, false));
        for (var mode : SideMode.values())
            assertEquals(mode, mode.next(ALL).previous(ALL), mode::toString);
    }

    @ParameterizedTest
    @EnumSource(SideMode.class)
    void whatEachModeTakesAndGives(SideMode mode) {
        var inputs = mode == SideMode.INPUT || mode == SideMode.INPUT_OUTPUT;
        var outputs = mode == SideMode.OUTPUT || mode == SideMode.INPUT_OUTPUT;
        assertEquals(inputs, mode.takesInputs());
        assertEquals(mode == SideMode.FUEL, mode.takesFuel());
        assertEquals(inputs || mode == SideMode.FUEL, mode.takesItems());
        assertEquals(outputs, mode.givesOutputs());
    }

    @ParameterizedTest
    @EnumSource(SideMode.class)
    void savesByName(SideMode mode) {
        var saved = SideMode.CODEC.encodeStart(JsonOps.INSTANCE, mode).getOrThrow();
        assertEquals(mode.getSerializedName(), saved.getAsString());
        assertEquals(mode, SideMode.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
    }

    @Test
    void onlyModesThatShowSomethingHaveALetterAndColor() {
        assertEquals("", SideMode.DEFAULT.letter());
        assertEquals(0, SideMode.DEFAULT.color());
        assertEquals("IO", SideMode.INPUT_OUTPUT.letter());
        assertEquals("side_mode.mysticalagricultureexpanded.fuel", key(SideMode.FUEL.displayName()));
        assertEquals("side_mode.mysticalagricultureexpanded.input_output.desc", key(SideMode.INPUT_OUTPUT.description()));
    }

    private static String key(Component component) {
        return ((TranslatableContents) component.getContents()).getKey();
    }

    private static List<SideMode> cycle(MachineSlots slots, boolean forward) {
        var modes = new ArrayList<SideMode>();
        var mode = SideMode.DEFAULT;
        do {
            modes.add(mode);
            mode = forward ? mode.next(slots) : mode.previous(slots);
        } while (mode != SideMode.DEFAULT);
        return modes;
    }
}
