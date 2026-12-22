package com.mysticalagricultureexpanded.network;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.ServerMachineSettings;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneControl;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * The server's machine settings, sent to each player when they join. The client's own config may differ from a
 * dedicated server's, and machine screens need the server's to know which tabs and switches to show and which redstone
 * mode an untouched machine is in.
 */
public record MachineSettingsPayload(boolean fullRedstoneControl, RedstoneMode defaultRedstoneMode, boolean showWorkingArea,
                                     boolean sideConfiguration, boolean autoTransfer)
        implements CustomPacketPayload {
    public static final Type<MachineSettingsPayload> TYPE = new Type<>(MysticalAgricultureExpanded.resource("machine_settings"));

    public static final StreamCodec<FriendlyByteBuf, MachineSettingsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, MachineSettingsPayload::fullRedstoneControl,
            RedstoneMode.STREAM_CODEC, MachineSettingsPayload::defaultRedstoneMode,
            ByteBufCodecs.BOOL, MachineSettingsPayload::showWorkingArea,
            ByteBufCodecs.BOOL, MachineSettingsPayload::sideConfiguration,
            ByteBufCodecs.BOOL, MachineSettingsPayload::autoTransfer,
            MachineSettingsPayload::new
    );

    /** This server's settings. */
    static MachineSettingsPayload current() {
        return new MachineSettingsPayload(ModConfigs.redstoneControl() == RedstoneControl.FULL, ModConfigs.defaultRedstoneMode(),
                ModConfigs.machinesShowWorkingArea(), ModConfigs.machinesSideConfiguration(), ModConfigs.machinesAutoTransfer());
    }

    @Override
    public Type<MachineSettingsPayload> type() {
        return TYPE;
    }

    static void handleClient(MachineSettingsPayload payload, IPayloadContext context) {
        ServerMachineSettings.set(payload.fullRedstoneControl(), payload.defaultRedstoneMode(), payload.showWorkingArea(),
                payload.sideConfiguration(), payload.autoTransfer());
    }
}
