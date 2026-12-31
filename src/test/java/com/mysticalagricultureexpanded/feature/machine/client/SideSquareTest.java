package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SideSquareTest {
    private static final int X = 10;
    private static final int Y = 20;

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @ParameterizedTest
    @EnumSource(SideMode.class)
    void staysInsideItsSlot(SideMode mode) {
        var square = square(mode, Direction.NORTH, RelativeSide.LEFT);
        assertEquals(List.of(), TestGui.draw(square, 0, 0).outside(square.getRectangle()));
    }

    @Test
    void looksLikeASlot() {
        var fills = TestGui.draw(square(SideMode.DEFAULT, Direction.NORTH, RelativeSide.LEFT), 0, 0).fills();

        assertEquals(3, fills.size(), "a frame and the face, with nothing over a side left as it is");
        assertFill(fills.get(0), X, Y, X + 17, Y + 17, 0xFF373737);
        assertFill(fills.get(1), X + 1, Y + 1, X + 18, Y + 18, 0xFFFFFFFF);
        assertFill(fills.get(2), X + 1, Y + 1, X + 17, Y + 17, 0xFF8B8B8B);
    }

    @ParameterizedTest
    @EnumSource(value = SideMode.class, names = { "INPUT", "FUEL", "OUTPUT", "INPUT_OUTPUT", "NONE" })
    void paintsTheFaceInTheModesColor(SideMode mode) {
        var fills = TestGui.draw(square(mode, Direction.NORTH, RelativeSide.LEFT), 0, 0).fills();

        assertEquals(4, fills.size());
        var paint = fills.get(3);
        assertFill(paint, X + 1, Y + 1, X + 17, Y + 17, ARGB.color(0xC8, mode.color()));
    }

    @ParameterizedTest
    @EnumSource(value = SideMode.class, names = { "INPUT", "FUEL", "OUTPUT", "INPUT_OUTPUT" })
    void centersTheModesLetterInTheFace(SideMode mode) {
        var texts = TestGui.draw(square(mode, Direction.NORTH, RelativeSide.LEFT), 0, 0).texts();

        assertEquals(1, texts.size());
        var letter = texts.getFirst();
        assertEquals(mode.letter(), TestGui.Drawn.string(letter));
        var bounds = letter.bounds();
        int left = bounds.left() - (X + 1);
        int right = X + 17 - bounds.right();
        assertTrue(Math.abs(left - right) <= 1, "centered across: " + left + " and " + right + " pixels to spare");
        int top = bounds.top() - (Y + 1);
        int bottom = Y + 17 - bounds.bottom();
        assertTrue(Math.abs(top - bottom) <= 1, "centered down: " + top + " and " + bottom + " pixels to spare");
        assertEquals(0xFFFFFFFF, letter.color);
    }

    @ParameterizedTest
    @EnumSource(value = SideMode.class, names = { "DEFAULT", "NONE" })
    void hasNoLetterForModesWithout(SideMode mode) {
        assertEquals(List.of(), TestGui.draw(square(mode, Direction.NORTH, RelativeSide.LEFT), 0, 0).strings());
    }

    @Test
    void namesTheSideAndWhereItFacesOnHover() {
        var square = square(SideMode.INPUT_OUTPUT, Direction.NORTH, RelativeSide.LEFT);
        var tooltip = TestGui.draw(square, X + 5, Y + 5).tooltip();

        assertEquals(List.of("Left (East): Input/Output", "Takes the machine's inputs and gives out what it made.",
                "Left-click: next mode, right-click: previous"), tooltip);
    }

    @Test
    void namesTheSideFromWhereTheMachineFaces() {
        var square = square(SideMode.DEFAULT, Direction.EAST, RelativeSide.LEFT);
        assertEquals("Left (South): Default", TestGui.draw(square, X + 5, Y + 5).tooltip().getFirst());
    }

    @Test
    void hasNoTooltipUnlessHovered() {
        var square = square(SideMode.INPUT, Direction.NORTH, RelativeSide.LEFT);
        assertEquals(List.of(), TestGui.draw(square, X + 18, Y + 5).tooltip());
    }

    @Test
    void cyclesForwardOnLeftClickAndBackOnRightClick() {
        var sides = new Recorder(SideMode.INPUT);
        var square = new SideSquare(X, Y, furnace(Direction.NORTH), RelativeSide.TOP, sides);

        assertTrue(TestGui.click(square, 0));
        assertTrue(TestGui.click(square, 1));
        assertFalse(TestGui.click(square, 2), "the middle button does nothing");
        assertEquals(List.of("TOP forward", "TOP back"), sides.cycles);
    }

    @Test
    void narratesTheSideItsModeAndHowToChangeIt() {
        var narration = TestGui.narration(square(SideMode.FUEL, Direction.NORTH, RelativeSide.BACK));

        assertEquals("Back (South): Fuel", narration.get(NarratedElementType.TITLE));
        assertEquals("Left-click: next mode, right-click: previous", narration.get(NarratedElementType.USAGE));
    }

    private static void assertFill(ColoredRectangleRenderState fill, int x0, int y0, int x1, int y1, int color) {
        assertEquals(List.of(x0, y0, x1, y1), List.of(fill.bounds().left(), fill.bounds().top(), fill.bounds().right(), fill.bounds().bottom()), "where");
        assertEquals(Integer.toHexString(color), Integer.toHexString(fill.col1()), "color");
    }

    private static SideSquare square(SideMode mode, Direction facing, RelativeSide side) {
        return new SideSquare(X, Y, furnace(facing), side, new Recorder(mode));
    }

    static EssenceFurnaceTileEntity furnace(Direction facing) {
        var state = ModBlocks.FURNACE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
        return new EssenceFurnaceTileEntity(BlockPos.ZERO, state);
    }

    static final class Recorder implements SideSquare.Sides {
        final List<String> cycles = new ArrayList<>();
        final SideMode mode;

        Recorder(SideMode mode) {
            this.mode = mode;
        }

        @Override
        public SideMode mode(RelativeSide side) {
            return this.mode;
        }

        @Override
        public void cycle(RelativeSide side, boolean back) {
            this.cycles.add(side + (back ? " back" : " forward"));
        }
    }
}
