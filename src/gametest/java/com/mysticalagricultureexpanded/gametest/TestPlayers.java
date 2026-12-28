package com.mysticalagricultureexpanded.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.world.MenuProvider;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.payload.ConfigFilePayload;
import net.neoforged.neoforge.network.registration.ChannelAttributes;

import java.util.ArrayList;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Players for GameTests that talk to the server like a client would. Unlike vanilla's mock player, the connection
 * accepts every payload, and keeps everything sent to it for {@link #received}.
 */
public final class TestPlayers {
    /**
     * Takes any payload: the client has every mod the server has. All but the config sync, which follows up on a
     * configuration phase the test player skipped.
     */
    private static final Set<Identifier> EVERY_CHANNEL = new AbstractSet<>() {
        @Override
        public boolean contains(Object id) {
            return !ConfigFilePayload.TYPE.id().equals(id);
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

    /** The players logged in by {@link #at} and not logged out yet. */
    private static final List<ServerPlayer> LOGGED_IN = new ArrayList<>();

    private TestPlayers() { }

    /** A player logged in and standing at {@code pos}, with every mod the server has. */
    public static ServerPlayer at(GameTestHelper helper, BlockPos pos) {
        var level = helper.getLevel();
        var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-player"), false);
        var player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        connection.channel().attr(ChannelAttributes.ADHOC_CHANNELS).set(EVERY_CHANNEL);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        var feet = helper.absolutePos(pos).getBottomCenter();
        player.teleportTo(feet.x, feet.y, feet.z);
        LOGGED_IN.add(player);
        return player;
    }

    /** Opens the menu of the block entity at {@code pos} for the player, like right-clicking it. */
    public static void openMenu(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
        var absolute = helper.absolutePos(pos);
        player.openMenu((MenuProvider) helper.getLevel().getBlockEntity(absolute), absolute);
    }

    /** The payloads sent to the player since this or {@link #packets} was last called. */
    public static List<CustomPacketPayload> received(ServerPlayer player) {
        var payloads = new ArrayList<CustomPacketPayload>();
        for (var packet : packets(player))
            if (packet instanceof ClientboundCustomPayloadPacket(var payload))
                payloads.add(payload);
        return payloads;
    }

    /** The packets sent to the player since this or {@link #received} was last called, bundles unpacked. */
    public static List<Packet<?>> packets(ServerPlayer player) {
        var channel = (EmbeddedChannel) player.connection.getConnection().channel();
        var packets = new ArrayList<Packet<?>>();
        Object message;
        while ((message = channel.readOutbound()) != null) {
            if (message instanceof ClientboundBundlePacket bundle)
                bundle.subPackets().forEach(packets::add);
            else if (message instanceof Packet<?> packet)
                packets.add(packet);
        }
        return packets;
    }

    /** Logs the player out. */
    public static void remove(ServerPlayer player) {
        LOGGED_IN.remove(player);
        player.level().getServer().getPlayerList().remove(player);
    }

    /** Logs out every player still logged in, so none is left standing near the tests that come after. */
    public static void removeAll() {
        for (var player : List.copyOf(LOGGED_IN))
            remove(player);
    }

    /** What a payload handler gets for a payload the player sent. */
    public static IPayloadContext context(ServerPlayer player) {
        return new IPayloadContext() {
            @Override
            public ICommonPacketListener listener() {
                return player.connection;
            }

            @Override
            public ServerPlayer player() {
                return player;
            }

            @Override
            public CompletableFuture<Void> enqueueWork(Runnable task) {
                task.run();
                return CompletableFuture.completedFuture(null);
            }

            @Override
            public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
                return CompletableFuture.completedFuture(task.get());
            }

            @Override
            public PacketFlow flow() {
                return PacketFlow.SERVERBOUND;
            }

            @Override
            public void handle(CustomPacketPayload payload) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void finishCurrentTask(ConfigurationTask.Type type) {
                throw new UnsupportedOperationException();
            }
        };
    }
}
