package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.mysticalagricultureexpanded.feature.machine.MachineAttachments;
import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.network.SetRedstoneModePayload;
import com.mysticalagricultureexpanded.testing.TestConnection;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.lwjgl.glfw.GLFW;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedstoneModeTabTest {
    private static final int X = 100;
    private static final int Y = 40;

    private EssenceFurnaceTileEntity tile;
    private RedstoneModeTab tab;

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestConnection.connect();
    }

    @BeforeEach
    void newTab() {
        ServerMachineSettings.set(true, RedstoneMode.PAUSE_WHEN_POWERED, true, true, true);
        this.tile = SideSquareTest.furnace(Direction.NORTH);
        this.tab = new RedstoneModeTab(X, Y, this.tile);
        TestConnection.sent();
    }

    @AfterEach
    void clearSettings() {
        ServerMachineSettings.clear();
    }

    @ParameterizedTest
    @CsvSource({ "IGNORE, gunpowder", "PAUSE_WHEN_POWERED, redstone_torch", "RUN_WHEN_POWERED, redstone", "PULSE, repeater", "OFF, barrier" })
    void showsTheModeAsItsIcon(RedstoneMode mode, String item) {
        this.tile.setData(MachineAttachments.REDSTONE_MODE, mode);
        assertEquals(item, icon(this.tab).builtInRegistryHolder().key().identifier().getPath());
    }

    @Test
    void showsTheServersDefaultForAMachineNeverSet() {
        assertEquals(Items.REDSTONE_TORCH, icon(this.tab));
        ServerMachineSettings.set(true, RedstoneMode.OFF, true, true, true);
        assertEquals(Items.BARRIER, icon(this.tab));
    }

    @Test
    void namesAndDescribesTheModeOnHover() {
        assertEquals(List.of("Redstone: Pause When Powered", "Works until it gets a redstone signal.",
                "Left-click: next mode, right-click: previous"), TestGui.draw(this.tab, X + 5, Y + 5).tooltip());
    }

    @Test
    void narratesTheMode() {
        var narration = TestGui.narration(this.tab);
        assertEquals("Redstone: Pause When Powered", narration.get(NarratedElementType.TITLE));
        assertEquals("Works until it gets a redstone signal.", narration.get(NarratedElementType.USAGE));
    }

    @Test
    void picksTheNextModeOnLeftClickAndShowsItBeforeTheServerAnswers() {
        assertTrue(TestGui.click(this.tab, 0));

        assertEquals(List.of(new SetRedstoneModePayload(BlockPos.ZERO, RedstoneMode.RUN_WHEN_POWERED)), TestConnection.sent());
        assertEquals(Items.REDSTONE, icon(this.tab));
    }

    @Test
    void picksThePreviousModeOnRightClickFromThePickedOne() {
        TestGui.click(this.tab, 0);
        TestGui.click(this.tab, 1);
        TestGui.click(this.tab, 1);

        assertEquals(List.of(RedstoneMode.RUN_WHEN_POWERED, RedstoneMode.PAUSE_WHEN_POWERED, RedstoneMode.IGNORE), sentModes());
    }

    @Test
    void ignoresTheMiddleButton() {
        assertFalse(TestGui.click(this.tab, 2));
        assertEquals(List.of(), TestConnection.sent());
    }

    @Test
    void picksWithTheKeyboardBackWithShift() {
        assertTrue(this.tab.keyPressed(new KeyEvent(GLFW.GLFW_KEY_ENTER, 0, 0)));
        assertTrue(this.tab.keyPressed(new KeyEvent(GLFW.GLFW_KEY_SPACE, 0, GLFW.GLFW_MOD_SHIFT)));

        assertEquals(List.of(RedstoneMode.RUN_WHEN_POWERED, RedstoneMode.PAUSE_WHEN_POWERED), sentModes());
    }

    @Test
    void followsTheServerOnceItCatchesUp() {
        TestGui.click(this.tab, 0);
        this.tile.setData(MachineAttachments.REDSTONE_MODE, RedstoneMode.RUN_WHEN_POWERED);
        assertEquals(Items.REDSTONE, icon(this.tab));

        this.tile.setData(MachineAttachments.REDSTONE_MODE, RedstoneMode.PULSE);
        assertEquals(Items.REPEATER, icon(this.tab), "the server's mode from then on");
    }

    @Test
    void goesBackToTheServersModeIfItNeverAnswers() throws InterruptedException {
        TestGui.click(this.tab, 0);
        assertEquals(Items.REDSTONE, icon(this.tab));

        Thread.sleep(1100);
        assertEquals(Items.REDSTONE_TORCH, icon(this.tab));
    }

    @Test
    void isOnlyOnRedstoneMachinesUnderFullControl() {
        assertTrue(RedstoneModeTab.appliesTo(this.tile));
        assertFalse(RedstoneModeTab.appliesTo(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState())));

        ServerMachineSettings.set(false, RedstoneMode.PAUSE_WHEN_POWERED, true, true, true);
        assertFalse(RedstoneModeTab.appliesTo(this.tile));
    }

    private static Item icon(RedstoneModeTab tab) {
        return TestGui.Drawn.item(TestGui.draw(tab, 0, 0).items().getFirst());
    }

    private static List<RedstoneMode> sentModes() {
        return TestConnection.sent().stream().map(payload -> ((SetRedstoneModePayload) payload).mode()).toList();
    }
}
