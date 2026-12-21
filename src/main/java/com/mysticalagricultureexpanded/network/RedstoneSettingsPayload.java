package com.mysticalagricultureexpanded.network;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneControl;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMode;
import com.mysticalagricultureexpanded.lib.redstone.ServerRedstoneSettings;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * The server's redstone settings, sent to each player when they join. The client's own config may differ from a
 * dedicated server's, and machine screens need the server's to know whether to show the mode tab and which mode an
 * untouched machine is in.
 */
public record RedstoneSettingsPayload(boolean fullControl, RedstoneMode defaultMode) implements CustomPacketPayload {
    public static final Type<RedstoneSettingsPayload> TYPE = new Type<>(MysticalAgricultureExpanded.resource("redstone_settings"));

    public static final StreamCodec<FriendlyByteBuf, RedstoneSettingsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, RedstoneSettingsPayload::fullControl,
            RedstoneMode.STREAM_CODEC, RedstoneSettingsPayload::defaultMode,
            RedstoneSettingsPayload::new
    );

    /** This server's settings. */
    static RedstoneSettingsPayload current() {
        return new RedstoneSettingsPayload(ModConfigs.redstoneControl() == RedstoneControl.FULL, ModConfigs.defaultRedstoneMode());
    }

    @Override
    public Type<RedstoneSettingsPayload> type() {
        return TYPE;
    }

    static void handleClient(RedstoneSettingsPayload payload, IPayloadContext context) {
        ServerRedstoneSettings.set(payload.fullControl(), payload.defaultMode());
    }
}
