package com.mysticalagricultureexpanded.feature.machine.sides;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** What a side of a machine lets in and out. Cycled in the order declared, skipping modes the machine can't use. */
public enum SideMode implements StringRepresentable {
    /** What the machine's own mod does on that side. */
    DEFAULT("default", 0, ""),
    /** Takes the machine's inputs, never its fuel. */
    INPUT("input", 0xFF3D7BE0, "I"),
    /** Takes fuel only. */
    FUEL("fuel", 0xFFE8C330, "F"),
    /** Gives out what the machine made. */
    OUTPUT("output", 0xFFC2560E, "O"),
    /** Takes inputs and gives out what the machine made. */
    INPUT_OUTPUT("input_output", 0xFF9A55D6, "IO"),
    /** Neither, so pipes and cables don't connect to it. */
    NONE("none", 0xFF6E6E6E, "");

    public static final Codec<SideMode> CODEC = StringRepresentable.fromEnum(SideMode::values);

    private static final SideMode[] VALUES = values();

    private final String name;
    private final int color;
    private final String letter;

    SideMode(String name, int color, String letter) {
        this.name = name;
        this.color = color;
        this.letter = letter;
    }

    public static SideMode byIndex(int index) {
        return index >= 0 && index < VALUES.length ? VALUES[index] : DEFAULT;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    /** Whether the machine's inputs go in on this side. */
    public boolean takesInputs() {
        return this == INPUT || this == INPUT_OUTPUT;
    }

    /** Whether fuel goes in on this side. */
    public boolean takesFuel() {
        return this == FUEL;
    }

    /** Whether anything goes in on this side, so auto-input pulls from it. */
    public boolean takesItems() {
        return this.takesInputs() || this.takesFuel();
    }

    /** Whether what the machine made comes out on this side, so auto-output pushes to it. */
    public boolean givesOutputs() {
        return this == OUTPUT || this == INPUT_OUTPUT;
    }

    /** The side's color in the side configuration, ARGB, or 0 to show the machine as it is. */
    public int color() {
        return this.color;
    }

    /** The letter shown on the side, so modes don't depend on color alone. */
    public String letter() {
        return this.letter;
    }

    /** The next mode the machine can use. */
    public SideMode next(MachineSlots slots) {
        return this.step(slots, 1);
    }

    /** The previous mode the machine can use. */
    public SideMode previous(MachineSlots slots) {
        return this.step(slots, VALUES.length - 1);
    }

    public Component displayName() {
        return Component.translatable("side_mode.mysticalagricultureexpanded." + this.name);
    }

    public Component description() {
        return Component.translatable("side_mode.mysticalagricultureexpanded." + this.name + ".desc");
    }

    private SideMode step(MachineSlots slots, int offset) {
        var mode = this;
        do {
            mode = VALUES[(mode.ordinal() + offset) % VALUES.length];
        } while (!slots.supports(mode));

        return mode;
    }
}
