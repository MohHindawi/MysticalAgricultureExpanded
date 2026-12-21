package com.mysticalagricultureexpanded.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Sends each joining player the server's redstone settings ({@link RedstoneSettingsPayload}). Game bus. */
public final class RedstoneSettingsSync {
    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            PacketDistributor.sendToPlayer(player, RedstoneSettingsPayload.current());
    }
}
