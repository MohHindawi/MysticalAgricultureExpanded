package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.HarvesterScreen;
import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestLevel;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MachineTabEventsTest {
    private final MachineTabEvents events = new MachineTabEvents();

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @AfterEach
    void reset() {
        TestLevel.leave();
        ServerMachineSettings.clear();
        WatchedWorkingAreas.clear();
    }

    @Test
    void addsTheMachinesTabsOnTopOfItsScreen() {
        ServerMachineSettings.set(true, RedstoneMode.IGNORE, true, true, true);
        TestLevel.enter(MachineTabTest.harvester());
        var screen = TestScreens.build(HarvesterScreen.class);
        screen.init(TestScreens.WINDOW_WIDTH, TestScreens.WINDOW_HEIGHT);

        var added = this.init(screen);

        assertEquals(List.of(RedstoneModeTab.class, WorkingAreaTab.class, SidesTab.class), added.stream().map(Object::getClass).toList());
        var first = (MachineTab) added.getFirst();
        assertEquals(screen.getLeftPos() + screen.getImageWidth(), first.getRight());
        assertEquals(screen.getTopPos(), first.getBottom());
    }

    @Test
    void addsNothingWithoutTheMachine() {
        ServerMachineSettings.set(true, RedstoneMode.IGNORE, true, true, true);
        var screen = TestScreens.build(EssenceFurnaceScreen.class);
        assertEquals(List.of(), this.init(screen), "no level");

        TestLevel.enter();
        assertEquals(List.of(), this.init(screen), "nothing at its position");

        TestLevel.enter(SideSquareTest.furnace(Direction.NORTH));
        assertEquals(2, this.init(screen).size());
    }

    @Test
    void forgetsTheServerOnLoggingOut() {
        ServerMachineSettings.set(true, RedstoneMode.OFF, true, true, true);
        WatchedWorkingAreas.start(BlockPos.ZERO);

        this.events.onLoggingOut(new ClientPlayerNetworkEvent.LoggingOut(null, null, null));

        assertFalse(WatchedWorkingAreas.isWatching(BlockPos.ZERO));
        assertFalse(ServerMachineSettings.hasFullRedstoneControl());
        assertEquals(RedstoneMode.PAUSE_WHEN_POWERED, ServerMachineSettings.defaultRedstoneMode(), "the default, with no server");
    }

    private List<GuiEventListener> init(net.minecraft.client.gui.screens.Screen screen) {
        var added = new ArrayList<GuiEventListener>();
        this.events.onScreenInit(new ScreenEvent.Init.Post(screen, new ArrayList<>(), added::add, removed -> { }));
        return added;
    }
}
