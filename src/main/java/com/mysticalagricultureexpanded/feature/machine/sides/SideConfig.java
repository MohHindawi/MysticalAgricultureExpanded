package com.mysticalagricultureexpanded.feature.machine.sides;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

/**
 * A machine's side configuration: a {@link SideMode} for each {@link RelativeSide}, and whether it moves items in and
 * out of its configured sides by itself. Immutable.
 */
public final class SideConfig {
    private static final int SIDES = RelativeSide.values().length;

    public static final SideConfig DEFAULT = new SideConfig(filled(SideMode.DEFAULT), false, false);

    public static final MapCodec<SideConfig> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.unboundedMap(RelativeSide.CODEC, SideMode.CODEC).optionalFieldOf("sides", Map.of()).forGetter(SideConfig::changedModes),
            Codec.BOOL.optionalFieldOf("auto_input", false).forGetter(SideConfig::autoInput),
            Codec.BOOL.optionalFieldOf("auto_output", false).forGetter(SideConfig::autoOutput)
    ).apply(instance, SideConfig::of));

    public static final StreamCodec<ByteBuf, SideConfig> STREAM_CODEC = StreamCodec.of(SideConfig::write, SideConfig::read);

    private final SideMode[] modes;
    private final boolean autoInput;
    private final boolean autoOutput;

    private SideConfig(SideMode[] modes, boolean autoInput, boolean autoOutput) {
        this.modes = modes;
        this.autoInput = autoInput;
        this.autoOutput = autoOutput;
    }

    public SideMode mode(RelativeSide side) {
        return this.modes[side.ordinal()];
    }

    /** Whether the machine pulls items in through its sides that take them. */
    public boolean autoInput() {
        return this.autoInput;
    }

    /** Whether the machine pushes what it made out through its sides that give it. */
    public boolean autoOutput() {
        return this.autoOutput;
    }

    /** Whether every side is {@link SideMode#DEFAULT}, so the machine's own rules apply on all of them. */
    public boolean allDefault() {
        return Arrays.stream(this.modes).allMatch(mode -> mode == SideMode.DEFAULT);
    }

    public boolean isDefault() {
        return this.equals(DEFAULT);
    }

    public SideConfig withMode(RelativeSide side, SideMode mode) {
        var modes = this.modes.clone();
        modes[side.ordinal()] = mode;
        return new SideConfig(modes, this.autoInput, this.autoOutput);
    }

    public SideConfig withAutoInput(boolean autoInput) {
        return new SideConfig(this.modes, autoInput, this.autoOutput);
    }

    public SideConfig withAutoOutput(boolean autoOutput) {
        return new SideConfig(this.modes, this.autoInput, autoOutput);
    }

    /** The same configuration with modes this machine can't use (left from an older version, say) back to default. */
    public SideConfig validFor(MachineSlots slots) {
        var modes = this.modes.clone();
        for (int i = 0; i < SIDES; i++) {
            if (!slots.supports(modes[i]))
                modes[i] = SideMode.DEFAULT;
        }

        return new SideConfig(modes, this.autoInput, this.autoOutput);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SideConfig config && Arrays.equals(this.modes, config.modes)
                && this.autoInput == config.autoInput && this.autoOutput == config.autoOutput;
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(this.modes) + (this.autoInput ? 2 : 0) + (this.autoOutput ? 1 : 0);
    }

    @Override
    public String toString() {
        return "SideConfig" + Arrays.toString(this.modes) + "[autoInput=" + this.autoInput + ", autoOutput=" + this.autoOutput + "]";
    }

    private Map<RelativeSide, SideMode> changedModes() {
        var changed = new EnumMap<RelativeSide, SideMode>(RelativeSide.class);
        for (var side : RelativeSide.values()) {
            if (this.mode(side) != SideMode.DEFAULT)
                changed.put(side, this.mode(side));
        }

        return changed;
    }

    private static SideConfig of(Map<RelativeSide, SideMode> changed, boolean autoInput, boolean autoOutput) {
        var modes = filled(SideMode.DEFAULT);
        changed.forEach((side, mode) -> modes[side.ordinal()] = mode);
        return new SideConfig(modes, autoInput, autoOutput);
    }

    private static void write(ByteBuf buf, SideConfig config) {
        for (var mode : config.modes)
            buf.writeByte(mode.ordinal());

        buf.writeBoolean(config.autoInput);
        buf.writeBoolean(config.autoOutput);
    }

    private static SideConfig read(ByteBuf buf) {
        var modes = new SideMode[SIDES];
        for (int i = 0; i < SIDES; i++)
            modes[i] = SideMode.byIndex(buf.readByte());

        return new SideConfig(modes, buf.readBoolean(), buf.readBoolean());
    }

    private static SideMode[] filled(SideMode mode) {
        var modes = new SideMode[SIDES];
        Arrays.fill(modes, mode);
        return modes;
    }
}
