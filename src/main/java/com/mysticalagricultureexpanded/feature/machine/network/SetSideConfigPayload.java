package com.mysticalagricultureexpanded.feature.machine.network;

import com.blakebr0.cucumber.container.BaseContainerMenu;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.machine.sides.MachineSides;
import com.mysticalagricultureexpanded.feature.machine.sides.SideConfig;
import com.mysticalagricultureexpanded.feature.machine.sides.SidedMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Sent when a player changes a machine's sides or auto-input/auto-output on its Sides screen. */
public record SetSideConfigPayload(BlockPos pos, SideConfig config) implements CustomPacketPayload {
    public static final Type<SetSideConfigPayload> TYPE = new Type<>(MysticalAgricultureExpanded.resource("set_side_config"));

    public static final StreamCodec<FriendlyByteBuf, SetSideConfigPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SetSideConfigPayload::pos,
            SideConfig.STREAM_CODEC, SetSideConfigPayload::config,
            SetSideConfigPayload::new
    );

    @Override
    public Type<SetSideConfigPayload> type() {
        return TYPE;
    }

    /**
     * Only accepted from a player who has this machine's screen open and is still in reach of it. Modes the machine
     * can't use go back to default, and the auto switches stay as they were while the server has auto-transfer off.
     */
    static void handleServer(SetSideConfigPayload payload, IPayloadContext context) {
        var player = context.player();

        if (!ModConfigs.machinesSideConfiguration())
            return;

        if (!(player.containerMenu instanceof BaseContainerMenu menu) || !menu.getBlockPos().equals(payload.pos()) || !menu.stillValid(player))
            return;

        var tile = player.level().getBlockEntity(payload.pos());
        var slots = tile == null ? null : SidedMachines.slotsOf(tile);
        if (slots == null)
            return;

        var config = payload.config().validFor(slots);
        if (!ModConfigs.machinesAutoTransfer()) {
            var current = MachineSides.config(tile);
            config = config.withAutoInput(current.autoInput()).withAutoOutput(current.autoOutput());
        }

        MachineSides.setConfig(tile, config);
    }
}
