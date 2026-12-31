package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The tabs on top of machine screens: where they go, and how a tab is drawn. */
class MachineTabTest {
    private static final int X = 100;
    private static final int Y = 40;
    private static final int SPRITE_HEIGHT = 32;
    private static final Identifier BACK = Identifier.withDefaultNamespace("container/creative_inventory/tab_top_unselected_7");
    private static final Identifier FORWARD = Identifier.withDefaultNamespace("container/creative_inventory/tab_top_selected_7");

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @AfterEach
    void reset() {
        ServerMachineSettings.clear();
        TestClient.setField(Minecraft.class, Minecraft.getInstance(), "lastInputType", InputType.MOUSE);
    }

    @Test
    void isAsTallAsItIsWideWithTheScreensTopEdge() {
        var tab = new Plain(false);
        assertEquals(26, tab.getWidth());
        assertEquals(26, tab.getHeight() + 3);
        var area = tab.area();
        assertEquals(List.of(X, Y, 26, 23), List.of(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
    }

    @Test
    void sitsBehindTheScreensTopEdgeWhenBack() {
        var tab = new Plain(false);
        var drawn = TestGui.draw(tab, 0, 0);

        assertEquals(List.of(), drawn.outside(tab.getRectangle()));
        var blits = drawn.blits();
        assertEquals(1, blits.size());
        assertEquals(BACK, TestGui.Drawn.texture(blits.getFirst()));
        assertEquals(new ScreenRectangle(X, Y, 26, 23), blits.getFirst().bounds());
        assertEquals(List.of(2, 25), rows(blits.getFirst()), "without the rows that make vanilla's tab rise");
    }

    @Test
    void comesForwardOverTheScreensTopEdgeWhileHovered() {
        this.assertForward(TestGui.draw(new Plain(false), X + 5, Y + 5));
    }

    @Test
    void staysForwardWhileOn() {
        this.assertForward(TestGui.draw(new Plain(true), 0, 0));
    }

    @Test
    void comesForwardWithKeyboardFocus() {
        var tab = new Plain(false);
        tab.setFocused(true);
        assertEquals(BACK, TestGui.Drawn.texture(TestGui.draw(tab, 0, 0).blits().getFirst()), "focus left over from a click");

        TestClient.setField(Minecraft.class, Minecraft.getInstance(), "lastInputType", InputType.KEYBOARD_TAB);
        this.assertForward(TestGui.draw(tab, 0, 0));
    }

    /** Four rows over the screen's top edge, without the forward sprite's plain middle rows, its top edge where it was. */
    private void assertForward(TestGui.Drawn drawn) {
        var blits = drawn.blits();
        assertEquals(2, blits.size());
        assertTrue(blits.stream().allMatch(blit -> FORWARD.equals(TestGui.Drawn.texture(blit))));
        assertEquals(new ScreenRectangle(X, Y, 26, 12), blits.get(0).bounds());
        assertEquals(List.of(0, 12), rows(blits.get(0)));
        assertEquals(new ScreenRectangle(X, Y + 12, 26, 15), blits.get(1).bounds());
        assertEquals(List.of(17, 32), rows(blits.get(1)), "down to the sprite's bottom");
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void drawsItsIconInsideItsBorder(boolean on) {
        var items = TestGui.draw(new Plain(on), 0, 0).items();
        assertEquals(1, items.size());
        assertEquals(Items.DIAMOND, TestGui.Drawn.item(items.getFirst()));
        assertEquals(new ScreenRectangle(X + 5, Y + 5, 16, 16), items.getFirst().bounds());
    }

    @Test
    void showsItsTooltipOnlyWhileHovered() {
        assertEquals(List.of("Plain", "A tab"), TestGui.draw(new Plain(false), X + 5, Y + 5).tooltip());
        assertEquals(List.of(), TestGui.draw(new Plain(false), X + 5, Y + 23).tooltip(), "on the screen under it");
    }

    @Test
    void movesTheScreenDownForTheTabsWhenTheWindowHasRoom() {
        int imageHeight = 178;
        for (int window = 100; window <= 400; window++) {
            int vanilla = (window - imageHeight) / 2;
            int top = MachineTabs.topPosWithRoom(window, imageHeight, vanilla);
            int room = window - imageHeight;

            if (room <= 0) {
                assertEquals(vanilla, top, "a window too short: as vanilla");
                continue;
            }
            assertTrue(top >= vanilla, "never higher than vanilla: " + window);
            assertTrue(top + imageHeight <= window, "never past the window's bottom: " + window);
            if (room >= MachineTab.HEIGHT) {
                int above = top - MachineTab.HEIGHT;
                int below = window - top - imageHeight;
                assertTrue(Math.abs(above - below) <= 1, "the tabs and the screen centred together: " + window + ", " + above + " and " + below);
            } else {
                assertEquals(room, top, "as far down as it goes: " + window);
            }
        }
    }

    @Test
    void rightAlignsTheTabsOnTheScreensTopEdge() {
        ServerMachineSettings.set(true, RedstoneMode.IGNORE, true, true, true);
        var tabs = MachineTabs.create(152, 46, 176, harvester());

        assertEquals(List.of(RedstoneModeTab.class, WorkingAreaTab.class, SidesTab.class), tabs.stream().map(Object::getClass).toList());
        assertEquals(152 + 176, tabs.get(0).getRight());
        for (int i = 0; i < tabs.size(); i++) {
            assertEquals(46, tabs.get(i).getBottom(), "on the screen's top edge");
            if (i > 0)
                assertEquals(tabs.get(i - 1).getX() - 1, tabs.get(i).getRight(), "a pixel between them");
        }
    }

    @Test
    void givesAMachineOnlyTheTabsItHas() {
        ServerMachineSettings.set(true, RedstoneMode.IGNORE, true, true, true);
        var tabs = MachineTabs.create(152, 46, 176, SideSquareTest.furnace(Direction.NORTH));

        assertEquals(List.of(RedstoneModeTab.class, SidesTab.class), tabs.stream().map(Object::getClass).toList());
        assertEquals(tabs.get(0).getX() - 1, tabs.get(1).getRight(), "no gap where the missing tab would be");
        assertEquals(List.of(), MachineTabs.create(152, 46, 176, new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState())));
    }

    @Test
    void givesNoTabsTheServerTurnedOff() {
        ServerMachineSettings.set(false, RedstoneMode.IGNORE, false, false, true);
        assertEquals(List.of(), MachineTabs.create(152, 46, 176, harvester()));
    }

    static HarvesterTileEntity harvester() {
        return new HarvesterTileEntity(BlockPos.ZERO, ModBlocks.HARVESTER.get().defaultBlockState());
    }

    /** The rows of its sprite a blit drew, from the top. */
    private static List<Integer> rows(BlitRenderState blit) {
        return List.of(Math.round(blit.v0() * SPRITE_HEIGHT), Math.round(blit.v1() * SPRITE_HEIGHT));
    }

    private static final class Plain extends MachineTab {
        private final boolean on;

        Plain(boolean on) {
            super(X, Y, Component.literal("Plain"));
            this.on = on;
        }

        @Override
        protected boolean isOn() {
            return this.on;
        }

        @Override
        protected ItemStack icon() {
            return new ItemStack(Items.DIAMOND);
        }

        @Override
        protected List<Component> tooltip() {
            return List.of(Component.literal("Plain"), Component.literal("A tab"));
        }

        @Override
        public void onPress(net.minecraft.client.input.InputWithModifiers input) { }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) { }
    }
}
