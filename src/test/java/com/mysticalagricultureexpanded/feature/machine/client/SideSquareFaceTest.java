package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.block.EssenceFurnaceBlock;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestLevel;
import com.mysticalagricultureexpanded.testing.TestModels;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/** The machine's own face on a {@link SideSquare}, as its block model has it. */
class SideSquareFaceTest {
    private static final int X = 10;
    private static final int Y = 20;

    @BeforeAll
    static void setUp() {
        TestModels.install();
    }

    @AfterEach
    void leaveLevel() {
        TestLevel.leave();
    }

    @ParameterizedTest
    @CsvSource({
            "NORTH, FRONT, NORTH", "NORTH, BACK, SOUTH", "NORTH, LEFT, EAST", "NORTH, RIGHT, WEST", "NORTH, TOP, UP", "NORTH, BOTTOM, DOWN",
            "EAST, FRONT, EAST", "EAST, LEFT, SOUTH", "SOUTH, LEFT, WEST", "WEST, LEFT, NORTH"
    })
    void drawsThatSideOfTheMachinesModelOverItsFace(Direction facing, RelativeSide side, Direction face) {
        var tile = SideSquareTest.furnace(facing);
        TestLevel.enter(tile);
        var state = tile.getBlockState();

        var blits = TestGui.draw(new SideSquare(X, Y, tile, side, new SideSquareTest.Recorder(SideMode.DEFAULT)), 0, 0).blits();

        assertEquals(List.of(TestModels.face(state, face), TestModels.overlay(state, face)), textures(blits), "bottom layer first");
        for (var blit : blits)
            assertEquals(new ScreenRectangle(X + 1, Y + 1, 16, 16), blit.bounds());
    }

    @Test
    void drawsTheFaceOverTheSlotAndUnderTheModesPaint() {
        var tile = SideSquareTest.furnace(Direction.NORTH);
        TestLevel.enter(tile);

        var elements = TestGui.draw(new SideSquare(X, Y, tile, RelativeSide.LEFT, new SideSquareTest.Recorder(SideMode.INPUT)), 0, 0).elements();

        assertEquals(List.of(ColoredRectangleRenderState.class, ColoredRectangleRenderState.class, ColoredRectangleRenderState.class,
                BlitRenderState.class, BlitRenderState.class, ColoredRectangleRenderState.class),
                elements.stream().limit(6).<Class<?>>map(Object::getClass).toList());
    }

    @Test
    void looksTheModelUpAgainOnlyWhenTheMachinesStateChanges() {
        var tile = SideSquareTest.furnace(Direction.NORTH);
        TestLevel.enter(tile);
        var square = new SideSquare(X, Y, tile, RelativeSide.FRONT, new SideSquareTest.Recorder(SideMode.DEFAULT));

        TestGui.draw(square, 0, 0);
        int lookups = TestModels.lookups();
        TestGui.draw(square, 0, 0);
        assertEquals(lookups, TestModels.lookups(), "the same state's sprites kept");

        var lit = tile.getBlockState().setValue(EssenceFurnaceBlock.RUNNING, true);
        tile.setBlockState(lit);
        var blits = TestGui.draw(square, 0, 0).blits();
        assertEquals(lookups + 1, TestModels.lookups());
        assertEquals(List.of(TestModels.face(lit, Direction.NORTH), TestModels.overlay(lit, Direction.NORTH)), textures(blits), "it lit up");
    }

    @Test
    void drawsOnlyTheSlotOutsideALevel() {
        var tile = SideSquareTest.furnace(Direction.NORTH);
        var drawn = TestGui.draw(new SideSquare(X, Y, tile, RelativeSide.FRONT, new SideSquareTest.Recorder(SideMode.DEFAULT)), 0, 0);

        assertEquals(List.of(), drawn.blits());
        assertInstanceOf(ColoredRectangleRenderState.class, drawn.elements().getLast());
    }

    @Test
    void picksUpTheFaceOnceInALevel() {
        var tile = SideSquareTest.furnace(Direction.NORTH);
        var square = new SideSquare(X, Y, tile, RelativeSide.FRONT, new SideSquareTest.Recorder(SideMode.DEFAULT));
        TestGui.draw(square, 0, 0);

        TestLevel.enter(tile);
        assertEquals(2, TestGui.draw(square, 0, 0).blits().size());
    }

    private static List<Identifier> textures(List<BlitRenderState> blits) {
        return blits.stream().map(TestGui.Drawn::texture).toList();
    }
}
