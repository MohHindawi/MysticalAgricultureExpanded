package com.mysticalagricultureexpanded.feature.machine.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Registers the machine packets (mod bus). Handlers run on the main thread, NeoForge's default. */
public final class MachineNetwork {
    private static final String VERSION = "3";

    @SubscribeEvent
    public void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(VERSION);

        registrar.playToServer(SetRedstoneModePayload.TYPE, SetRedstoneModePayload.STREAM_CODEC, SetRedstoneModePayload::handleServer);
        registrar.playToServer(SetSideConfigPayload.TYPE, SetSideConfigPayload.STREAM_CODEC, SetSideConfigPayload::handleServer);
        registrar.playToServer(WatchWorkingAreaPayload.TYPE, WatchWorkingAreaPayload.STREAM_CODEC, WatchWorkingAreaPayload::handleServer);
        registrar.playToClient(MachineSettingsPayload.TYPE, MachineSettingsPayload.STREAM_CODEC, MachineSettingsPayload::handleClient);
        registrar.playToClient(WorkingAreaPayload.TYPE, WorkingAreaPayload.STREAM_CODEC, WorkingAreaPayload::handleClient);
    }
}
