package com.mysticalagricultureexpanded.feature.machine.redstone;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mysticalagricultureexpanded.config.RedstoneMode;

/**
 * What a machine in {@link RedstoneMode#PULSE} remembers between ticks.
 *
 * @param charged whether a pulse came in that the machine hasn't used for an operation yet. Pulses that come in while
 *                it's still charged are not counted.
 * @param powered whether it got a signal when a block next to it last changed, to tell when a new pulse starts
 */
public record PulseState(boolean charged, boolean powered) {
    public static final PulseState NONE = new PulseState(false, false);

    public static final MapCodec<PulseState> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("charged").forGetter(PulseState::charged),
            Codec.BOOL.fieldOf("powered").forGetter(PulseState::powered)
    ).apply(instance, PulseState::new));

    /** After the signal is read again: a signal that wasn't there before charges the machine. */
    public PulseState withSignal(boolean powered) {
        return new PulseState(this.charged || powered && !this.powered, powered);
    }

    /** After an operation used the charge. */
    public PulseState discharged() {
        return new PulseState(false, this.powered);
    }
}
