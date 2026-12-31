package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.sides.SidedMachines;
import com.mysticalagricultureexpanded.testing.TestConnection;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SidesTabTest {
    private static final int X = 100;
    private static final int Y = 40;
    private static final String DESCRIPTION = "Choose what each side lets in and out, and whether the machine moves items itself.";

    private EssenceFurnaceTileEntity tile;
    private SidesTab tab;

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestConnection.connect();
        TestScreens.listen();
    }

    @BeforeEach
    void newTab() {
        ServerMachineSettings.set(true, RedstoneMode.IGNORE, true, true, true);
        this.tile = SideSquareTest.furnace(Direction.NORTH);
        this.tab = new SidesTab(X, Y, this.tile);
    }

    @AfterEach
    void closeScreen() {
        TestGui.clearScheduled();
        TestScreens.close();
        ServerMachineSettings.clear();
    }

    @Test
    void namesAndDescribesItself() {
        var drawn = TestGui.draw(this.tab, X + 5, Y + 5);
        assertEquals(Items.HOPPER, TestGui.Drawn.item(drawn.items().getFirst()));
        var tooltip = drawn.tooltip();
        assertEquals("Sides", tooltip.getFirst());
        assertEquals(DESCRIPTION, String.join(" ", tooltip.subList(1, tooltip.size())), "wrapped");
        var narration = TestGui.narration(this.tab);
        assertEquals("Sides", narration.get(NarratedElementType.TITLE));
        assertEquals(DESCRIPTION, narration.get(NarratedElementType.USAGE));
    }

    @Test
    void opensThePanelOnceTheClickIsDone() {
        var screen = TestScreens.show(EssenceFurnaceScreen.class);

        TestGui.click(this.tab, 0);
        assertFalse(SidesPanel.isOpenOn(screen), "not while the click still goes through the screen's widgets");

        TestGui.runScheduled();
        assertTrue(SidesPanel.isOpenOn(screen));
        assertEquals(2, TestGui.draw(this.tab, 0, 0).blits().size(), "forward while the panel is open");

        TestGui.click(this.tab, 0);
        TestGui.runScheduled();
        assertFalse(SidesPanel.isOpenOn(screen));
        assertEquals(1, TestGui.draw(this.tab, 0, 0).blits().size());
    }

    @Test
    void opensNothingIfTheScreenClosedFirst() {
        var screen = TestScreens.show(EssenceFurnaceScreen.class);
        TestGui.click(this.tab, 0);

        var other = TestScreens.show(EssenceFurnaceScreen.class);
        TestGui.runScheduled();
        assertFalse(SidesPanel.isOpenOn(screen));
        assertFalse(SidesPanel.isOpenOn(other));
    }

    @Test
    void doesNothingWithoutAMachineScreen() {
        TestGui.click(this.tab, 0);
        TestGui.runScheduled();
        assertFalse(SidesPanel.isOpenOn(Minecraft.getInstance().screen));
    }

    @Test
    void isOnlyOnMachinesWithSidesTheServerLetsConfigure() {
        assertTrue(SidesTab.appliesTo(this.tile));
        assertFalse(SidesTab.appliesTo(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState())));
        assertTrue(SidedMachines.slotsOf(this.tile) != null);

        ServerMachineSettings.set(true, RedstoneMode.IGNORE, true, false, true);
        assertFalse(SidesTab.appliesTo(this.tile));
    }
}
