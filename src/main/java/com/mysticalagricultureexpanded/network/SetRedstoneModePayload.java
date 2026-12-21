package com.mysticalagricultureexpanded.network;

import com.blakebr0.cucumber.container.BaseContainerMenu;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.redstone.MachineRedstone;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneControl;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMachines;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent when a player picks a redstone mode on a machine's screen. */
public record SetRedstoneModePayload(BlockPos pos, RedstoneMode mode) implements CustomPacketPayload {
    public static final Type<SetRedstoneModePayload> TYPE = new Type<>(MysticalAgricultureExpanded.resource("set_redstone_mode"));

    public static final StreamCodec<FriendlyByteBuf, SetRedstoneModePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SetRedstoneModePayload::pos,
            RedstoneMode.STREAM_CODEC, SetRedstoneModePayload::mode,
            SetRedstoneModePayload::new
    );

    @Override
    public Type<SetRedstoneModePayload> type() {
        return TYPE;
    }

    /** Only accepted from a player who has this machine's screen open and is still in reach of it. */
    static void handleServer(SetRedstoneModePayload payload, IPayloadContext context) {
        var player = context.player();

        if (ModConfigs.redstoneControl() != RedstoneControl.FULL)
            return;

        if (!(player.containerMenu instanceof BaseContainerMenu menu) || !menu.getBlockPos().equals(payload.pos()) || !menu.stillValid(player))
            return;

        var tile = player.level().getBlockEntity(payload.pos());

        if (tile != null && RedstoneMachines.byTile(tile) != null)
            MachineRedstone.setMode(tile, payload.mode());
    }
}
