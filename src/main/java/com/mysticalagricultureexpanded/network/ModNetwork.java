package com.mysticalagricultureexpanded.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Registers this mod's packets (mod bus). Handlers run on the main thread, NeoForge's default. */
public final class ModNetwork {
    private static final String VERSION = "1";

    @SubscribeEvent
    public void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(VERSION);

        registrar.playToServer(SetRedstoneModePayload.TYPE, SetRedstoneModePayload.STREAM_CODEC, SetRedstoneModePayload::handleServer);
        registrar.playToClient(RedstoneSettingsPayload.TYPE, RedstoneSettingsPayload.STREAM_CODEC, RedstoneSettingsPayload::handleClient);
    }
}
