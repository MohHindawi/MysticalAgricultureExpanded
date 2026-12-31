package com.mysticalagricultureexpanded.feature.machine.network;

import com.blakebr0.cucumber.container.BaseContainerMenu;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaMachines;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaWatchers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent when a player turns a machine's working area on or off on its screen. */
public record WatchWorkingAreaPayload(BlockPos pos, boolean watch) implements CustomPacketPayload {
    public static final Type<WatchWorkingAreaPayload> TYPE = new Type<>(MysticalAgricultureExpanded.resource("watch_working_area"));

    public static final StreamCodec<FriendlyByteBuf, WatchWorkingAreaPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, WatchWorkingAreaPayload::pos,
            ByteBufCodecs.BOOL, WatchWorkingAreaPayload::watch,
            WatchWorkingAreaPayload::new
    );

    @Override
    public Type<WatchWorkingAreaPayload> type() {
        return TYPE;
    }

    /** Turning it on is only accepted from a player who has this machine's screen open and is still in reach of it. */
    static void handleServer(WatchWorkingAreaPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player))
            return;

        if (!payload.watch()) {
            WorkingAreaWatchers.unwatch(player, payload.pos());
            return;
        }

        if (!ModConfigs.machinesShowWorkingArea())
            return;

        if (!(player.containerMenu instanceof BaseContainerMenu menu) || !menu.getBlockPos().equals(payload.pos()) || !menu.stillValid(player))
            return;

        var tile = player.level().getBlockEntity(payload.pos());

        if (tile != null && WorkingAreaMachines.has(tile))
            WorkingAreaWatchers.watch(player, payload.pos());
    }
}
