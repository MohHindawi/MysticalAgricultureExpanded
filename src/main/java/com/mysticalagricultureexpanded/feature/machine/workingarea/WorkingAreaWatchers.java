package com.mysticalagricultureexpanded.feature.machine.workingarea;

import com.mysticalagricultureexpanded.feature.machine.network.WorkingAreaPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The machines whose working area each player has turned on, on the server. Every tick it works out their areas and
 * sends each player the ones that changed ({@link WorkingAreaPayload}). A machine that's gone, or a player who leaves
 * its dimension, stops it; one in an unloaded chunk is skipped until it's loaded again. Game bus, registered as a class.
 */
public final class WorkingAreaWatchers {
    /** A player's machines, all in one dimension, with the area last sent for each (empty until the first). */
    private record Watch(ResourceKey<Level> dimension, Map<BlockPos, Optional<WorkingArea>> sent) { }

    private static final Map<UUID, Watch> WATCHES = new HashMap<>();

    private WorkingAreaWatchers() { }

    /** Starts sending the player this machine's area. Sends it again if they already had it, in case it was lost. */
    public static void watch(ServerPlayer player, BlockPos pos) {
        var dimension = player.level().dimension();
        var watch = WATCHES.get(player.getUUID());

        if (watch == null || watch.dimension() != dimension) {
            if (watch != null)
                stopAll(player, watch);

            watch = new Watch(dimension, new HashMap<>());
            WATCHES.put(player.getUUID(), watch);
        }

        watch.sent().put(pos.immutable(), Optional.empty());
    }

    public static void unwatch(ServerPlayer player, BlockPos pos) {
        var watch = WATCHES.get(player.getUUID());

        if (watch != null && watch.sent().remove(pos) != null && watch.sent().isEmpty())
            WATCHES.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (WATCHES.isEmpty())
            return;

        var players = event.getServer().getPlayerList();
        var it = WATCHES.entrySet().iterator();

        while (it.hasNext()) {
            var entry = it.next();
            var player = players.getPlayer(entry.getKey());
            var watch = entry.getValue();

            if (player == null) {
                it.remove();
            } else if (player.level().dimension() != watch.dimension()) {
                stopAll(player, watch);
                it.remove();
            } else {
                update(player, watch);

                if (watch.sent().isEmpty())
                    it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        WATCHES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        WATCHES.clear();
    }

    private static void update(ServerPlayer player, Watch watch) {
        var level = player.level();
        var it = watch.sent().entrySet().iterator();

        while (it.hasNext()) {
            var entry = it.next();
            var pos = entry.getKey();

            if (!level.isLoaded(pos))
                continue;

            var tile = level.getBlockEntity(pos);
            var area = tile != null ? WorkingAreaMachines.of(tile) : null;

            if (area == null) {
                it.remove();
                PacketDistributor.sendToPlayer(player, WorkingAreaPayload.stop(pos));
            } else if (!entry.getValue().equals(Optional.of(area))) {
                entry.setValue(Optional.of(area));
                PacketDistributor.sendToPlayer(player, WorkingAreaPayload.show(pos, area));
            }
        }
    }

    private static void stopAll(ServerPlayer player, Watch watch) {
        watch.sent().keySet().forEach(pos -> PacketDistributor.sendToPlayer(player, WorkingAreaPayload.stop(pos)));
    }
}
