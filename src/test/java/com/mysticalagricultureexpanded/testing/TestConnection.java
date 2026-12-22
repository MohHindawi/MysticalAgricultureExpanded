package com.mysticalagricultureexpanded.testing;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.registration.ChannelAttributes;

import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * A connection from the client of {@link TestClient} to a server that isn't there: what the client sends to the
 * server, through {@code ClientPacketDistributor} or otherwise, is kept for {@link #sent}. The client's player is
 * there only to hold the connection.
 */
public final class TestConnection {
    /** The server takes any payload: it has every mod the client has. */
    private static final Set<Identifier> EVERY_CHANNEL = new AbstractSet<>() {
        @Override
        public boolean contains(Object id) {
            return true;
        }

        @Override
        public Iterator<Identifier> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }
    };

    private static @org.jspecify.annotations.Nullable EmbeddedChannel channel;

    private TestConnection() { }

    /** Connects the client, unless it is already. */
    public static synchronized void connect() {
        TestClient.install();
        if (channel != null)
            return;

        var minecraft = Minecraft.getInstance();
        var connection = new Connection(PacketFlow.CLIENTBOUND);
        channel = new EmbeddedChannel(connection);
        channel.attr(ChannelAttributes.ADHOC_CHANNELS).set(EVERY_CHANNEL);

        var listener = TestClient.allocate(ClientPacketListener.class);
        TestClient.setField(ClientCommonPacketListenerImpl.class, listener, "connection", connection);
        TestClient.setField(ClientCommonPacketListenerImpl.class, listener, "minecraft", minecraft);
        var player = TestClient.allocate(LocalPlayer.class);
        TestClient.setField(LocalPlayer.class, player, "connection", listener);
        minecraft.player = player;
    }

    /** The payloads the client sent since this was last called. */
    public static synchronized List<CustomPacketPayload> sent() {
        var payloads = new ArrayList<CustomPacketPayload>();
        if (channel == null)
            return payloads;

        Object message;
        while ((message = channel.readOutbound()) != null) {
            if (message instanceof ServerboundCustomPayloadPacket(var payload))
                payloads.add(payload);
        }
        return payloads;
    }
}
