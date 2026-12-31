package com.mysticalagricultureexpanded.feature.machine.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sends each joining player the server's machine settings ({@link MachineSettingsPayload}). Game bus. */
public final class MachineSettingsSync {
    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            PacketDistributor.sendToPlayer(player, MachineSettingsPayload.current());
    }
}
