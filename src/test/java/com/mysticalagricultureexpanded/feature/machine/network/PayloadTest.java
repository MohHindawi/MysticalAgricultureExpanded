package com.mysticalagricultureexpanded.feature.machine.network;

import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideConfig;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingArea;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayloadTest {
    private static final BlockPos POS = new BlockPos(-5, 70, 12);
    private static final WorkingArea AREA = new WorkingArea(new BlockPos(-6, 70, 13), new BlockPos(-4, 70, 15), Optional.of(new BlockPos(-5, 70, 14)));

    @AfterEach
    void clear() {
        ServerMachineSettings.clear();
        WatchedWorkingAreas.clear();
    }

    @Test
    void everyPayloadArrivesAsSent() {
        roundTrip(MachineSettingsPayload.STREAM_CODEC, new MachineSettingsPayload(true, RedstoneMode.PULSE, false, true, false));
        roundTrip(MachineSettingsPayload.STREAM_CODEC, new MachineSettingsPayload(false, RedstoneMode.IGNORE, true, false, true));
        roundTrip(SetRedstoneModePayload.STREAM_CODEC, new SetRedstoneModePayload(POS, RedstoneMode.RUN_WHEN_POWERED));
        roundTrip(SetSideConfigPayload.STREAM_CODEC, new SetSideConfigPayload(POS,
                SideConfig.DEFAULT.withMode(RelativeSide.BOTTOM, SideMode.FUEL).withAutoInput(true)));
        roundTrip(WatchWorkingAreaPayload.STREAM_CODEC, new WatchWorkingAreaPayload(POS, true));
        roundTrip(WatchWorkingAreaPayload.STREAM_CODEC, new WatchWorkingAreaPayload(POS, false));
        roundTrip(WorkingAreaPayload.STREAM_CODEC, WorkingAreaPayload.show(POS, AREA));
        roundTrip(WorkingAreaPayload.STREAM_CODEC, WorkingAreaPayload.stop(POS));
        roundTrip(WorkingAreaPayload.STREAM_CODEC, WorkingAreaPayload.show(POS, new WorkingArea(POS, POS, Optional.empty())));
    }

    @Test
    void eachPayloadHasItsOwnType() {
        var ids = java.util.Set.of(MachineSettingsPayload.TYPE.id(), SetRedstoneModePayload.TYPE.id(), SetSideConfigPayload.TYPE.id(),
                WatchWorkingAreaPayload.TYPE.id(), WorkingAreaPayload.TYPE.id());
        assertEquals(5, ids.size());
        assertEquals(MachineSettingsPayload.TYPE, new MachineSettingsPayload(true, RedstoneMode.OFF, true, true, true).type());
        assertEquals(SetRedstoneModePayload.TYPE, new SetRedstoneModePayload(POS, RedstoneMode.OFF).type());
        assertEquals(SetSideConfigPayload.TYPE, new SetSideConfigPayload(POS, SideConfig.DEFAULT).type());
        assertEquals(WatchWorkingAreaPayload.TYPE, new WatchWorkingAreaPayload(POS, true).type());
        assertEquals(WorkingAreaPayload.TYPE, WorkingAreaPayload.stop(POS).type());
    }

    @Test
    void theClientKeepsTheServersSettings() {
        MachineSettingsPayload.handleClient(new MachineSettingsPayload(true, RedstoneMode.RUN_WHEN_POWERED, true, false, true), null);
        assertTrue(ServerMachineSettings.hasFullRedstoneControl());
        assertEquals(RedstoneMode.RUN_WHEN_POWERED, ServerMachineSettings.defaultRedstoneMode());
        assertTrue(ServerMachineSettings.showsWorkingArea());
        assertEquals(false, ServerMachineSettings.hasSideConfiguration());
        assertTrue(ServerMachineSettings.hasAutoTransfer());
    }

    @Test
    void theClientShowsTheAreasItWatches() {
        WatchedWorkingAreas.start(POS);
        WorkingAreaPayload.handleClient(WorkingAreaPayload.show(POS, AREA), null);
        WorkingAreaPayload.handleClient(WorkingAreaPayload.show(POS.above(), AREA), null);
        var shown = new HashMap<BlockPos, WorkingArea>();
        WatchedWorkingAreas.forEach(shown::put);
        assertEquals(Map.of(POS, AREA), shown);
        WorkingAreaPayload.handleClient(WorkingAreaPayload.stop(POS), null);
        assertEquals(false, WatchedWorkingAreas.isWatching(POS));
    }

    private static <T> void roundTrip(StreamCodec<FriendlyByteBuf, T> codec, T payload) {
        var buf = new FriendlyByteBuf(Unpooled.buffer());
        codec.encode(buf, payload);
        assertEquals(payload, codec.decode(buf));
        assertEquals(0, buf.readableBytes(), () -> "bytes left after " + payload);
    }
}
