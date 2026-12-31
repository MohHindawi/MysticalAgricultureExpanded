package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import com.mysticalagricultureexpanded.feature.machine.network.WatchWorkingAreaPayload;
import com.mysticalagricultureexpanded.testing.TestConnection;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkingAreaTabTest {
    private static final int X = 100;
    private static final int Y = 40;
    private static final String DESCRIPTION = "Shows the blocks this machine works on in white.";

    private WorkingAreaTab tab;

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestConnection.connect();
    }

    @BeforeEach
    void newTab() {
        ServerMachineSettings.set(true, RedstoneMode.IGNORE, true, true, true);
        this.tab = new WorkingAreaTab(X, Y, MachineTabTest.harvester());
        TestConnection.sent();
    }

    @AfterEach
    void stopWatching() {
        WatchedWorkingAreas.clear();
        ServerMachineSettings.clear();
    }

    @Test
    void isOffAtFirst() {
        var drawn = TestGui.draw(this.tab, X + 5, Y + 5);
        assertEquals(Items.SPYGLASS, TestGui.Drawn.item(drawn.items().getFirst()));
        assertEquals(List.of("Show Working Area: Off", DESCRIPTION, "The block it works on next is green."), drawn.tooltip());
        assertEquals("Show Working Area: Off", TestGui.narration(this.tab).get(NarratedElementType.TITLE));
    }

    @Test
    void turnsOnWhenClickedAndTellsTheServer() {
        TestGui.click(this.tab, 0);

        assertTrue(WatchedWorkingAreas.isWatching(BlockPos.ZERO));
        assertEquals(List.of(new WatchWorkingAreaPayload(BlockPos.ZERO, true)), TestConnection.sent());
        var drawn = TestGui.draw(this.tab, 0, 0);
        assertEquals(Items.ENDER_EYE, TestGui.Drawn.item(drawn.items().getFirst()));
        assertEquals(2, drawn.blits().size(), "forward while on");
        assertEquals("Show Working Area: On", TestGui.narration(this.tab).get(NarratedElementType.TITLE));
        assertEquals(DESCRIPTION, TestGui.narration(this.tab).get(NarratedElementType.USAGE));
    }

    @Test
    void turnsOffWhenClickedAgain() {
        TestGui.click(this.tab, 0);
        TestGui.click(this.tab, 0);

        assertFalse(WatchedWorkingAreas.isWatching(BlockPos.ZERO));
        assertEquals(List.of(new WatchWorkingAreaPayload(BlockPos.ZERO, true), new WatchWorkingAreaPayload(BlockPos.ZERO, false)), TestConnection.sent());
    }

    @Test
    void saysNothingOfANextBlockForAMachineWithout() {
        var spawner = new SouliumSpawnerTileEntity(BlockPos.ZERO, ModBlocks.SOULIUM_SPAWNER.get().defaultBlockState());
        var tooltip = TestGui.draw(new WorkingAreaTab(X, Y, spawner), X + 5, Y + 5).tooltip();
        assertEquals(List.of("Show Working Area: Off", DESCRIPTION), tooltip);
    }

    @Test
    void isOnlyOnMachinesWithAnAreaTheServerShows() {
        assertTrue(WorkingAreaTab.appliesTo(MachineTabTest.harvester()));
        assertFalse(WorkingAreaTab.appliesTo(SideSquareTest.furnace(Direction.NORTH)));

        ServerMachineSettings.set(true, RedstoneMode.IGNORE, false, true, true);
        assertFalse(WorkingAreaTab.appliesTo(MachineTabTest.harvester()));
    }
}
