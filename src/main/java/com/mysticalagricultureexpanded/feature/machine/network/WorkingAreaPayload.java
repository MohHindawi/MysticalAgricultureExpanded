package com.mysticalagricultureexpanded.feature.machine.network;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingArea;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/** A machine's working area, sent to a player who turned it on whenever it changes, or empty once it's no longer shown. */
public record WorkingAreaPayload(BlockPos pos, Optional<WorkingArea> area) implements CustomPacketPayload {
    public static final Type<WorkingAreaPayload> TYPE = new Type<>(MysticalAgricultureExpanded.resource("working_area"));

    public static final StreamCodec<FriendlyByteBuf, WorkingAreaPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, WorkingAreaPayload::pos,
            ByteBufCodecs.optional(WorkingArea.STREAM_CODEC), WorkingAreaPayload::area,
            WorkingAreaPayload::new
    );

    public static WorkingAreaPayload show(BlockPos pos, WorkingArea area) {
        return new WorkingAreaPayload(pos, Optional.of(area));
    }

    public static WorkingAreaPayload stop(BlockPos pos) {
        return new WorkingAreaPayload(pos, Optional.empty());
    }

    @Override
    public Type<WorkingAreaPayload> type() {
        return TYPE;
    }

    static void handleClient(WorkingAreaPayload payload, IPayloadContext context) {
        WatchedWorkingAreas.update(payload.pos(), payload.area());
    }
}
