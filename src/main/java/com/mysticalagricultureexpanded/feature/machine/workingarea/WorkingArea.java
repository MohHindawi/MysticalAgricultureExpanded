package com.mysticalagricultureexpanded.feature.machine.workingarea;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

/**
 * The blocks a machine works on, from {@code from} to {@code to} (both included), and the one it works on next, for
 * machines that go through their area in order.
 */
public record WorkingArea(BlockPos from, BlockPos to, Optional<BlockPos> next) {
    public static final StreamCodec<FriendlyByteBuf, WorkingArea> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, WorkingArea::from,
            BlockPos.STREAM_CODEC, WorkingArea::to,
            ByteBufCodecs.optional(BlockPos.STREAM_CODEC), WorkingArea::next,
            WorkingArea::new
    );
}
