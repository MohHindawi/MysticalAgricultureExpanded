package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.client.AutoTransferSwitch.Kind;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutoTransferSwitchTest {
    private static final int X = 40;
    private static final int Y = 60;
    private static final Identifier HOPPER = Identifier.withDefaultNamespace("item/hopper");

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @ParameterizedTest
    @CsvSource({ "AUTO_INPUT, true", "AUTO_INPUT, false", "AUTO_OUTPUT, true", "AUTO_OUTPUT, false" })
    void staysInsideTheButton(Kind kind, boolean on) {
        var button = button(kind, on);
        assertEquals(List.of(), TestGui.draw(button, 0, 0).outside(button.getRectangle()));
    }

    @Test
    void isAButtonThatLightsUpOnHover() {
        assertEquals(Identifier.withDefaultNamespace("widget/button"), background(TestGui.draw(button(Kind.AUTO_INPUT, true), 0, 0)));
        assertEquals(Identifier.withDefaultNamespace("widget/button_highlighted"), background(TestGui.draw(button(Kind.AUTO_INPUT, true), X + 1, Y + 1)));
    }

    @ParameterizedTest
    @EnumSource(Kind.class)
    void centersTheHopperDown(Kind kind) {
        var hopper = hopper(TestGui.draw(button(kind, true), 0, 0));
        assertEquals(16, hopper.bounds().width());
        assertEquals(16, hopper.bounds().height());
        assertEquals(Y + 2, hopper.bounds().top());
    }

    @Test
    void autoInputsArrowGoesIntoTheHopperOnItsRight() {
        var drawn = TestGui.draw(button(Kind.AUTO_INPUT, true), 0, 0);
        var hopper = hopper(drawn).bounds();
        var arrow = arrow(drawn, 0xFF5E94EB);

        assertEquals(X + 31 - 3, hopper.right(), "the hopper keeps the button's margin");
        assertEquals(hopper.left() - 1, arrow.right(), "the arrow's tip is a pixel from the hopper");
        assertEquals(X + 4, arrow.left());
    }

    @Test
    void autoOutputsArrowComesOutOfTheHopperOnItsLeft() {
        var drawn = TestGui.draw(button(Kind.AUTO_OUTPUT, true), 0, 0);
        var hopper = hopper(drawn).bounds();
        var arrow = arrow(drawn, 0xFFD77730);

        assertEquals(X + 3, hopper.left(), "the hopper keeps the button's margin");
        assertEquals(hopper.right() + 1, arrow.left(), "the arrow starts a pixel from the hopper");
    }

    @ParameterizedTest
    @EnumSource(Kind.class)
    void isBrightWithAShadowWhileOn(Kind kind) {
        int color = kind == Kind.AUTO_INPUT ? 0xFF5E94EB : 0xFFD77730;
        var drawn = TestGui.draw(button(kind, true), 0, 0);

        assertEquals(0xFF, ARGB.alpha(hopper(drawn).color()), "the hopper is opaque");
        var arrow = arrow(drawn, color);
        var shadow = arrow(drawn, ARGB.scaleRGB(color, 0.25F));
        assertEquals(arrow.left() + 1, shadow.left());
        assertEquals(arrow.top() + 1, shadow.top());
        assertEquals(List.of(shadow, arrow), List.of(arrowDrawn(drawn, 0), arrowDrawn(drawn, 1)), "the shadow is drawn first");
    }

    @ParameterizedTest
    @EnumSource(Kind.class)
    void isFaintAndGreyWhileOff(Kind kind) {
        var drawn = TestGui.draw(button(kind, false), 0, 0);

        assertEquals(0x7F, ARGB.alpha(hopper(drawn).color()), "the hopper is half faded");
        var colors = fills(drawn).stream().map(ColoredRectangleRenderState::col1).distinct().toList();
        assertEquals(1, colors.size(), "one arrow, no shadow");
        int color = colors.getFirst();
        assertEquals(0x90, ARGB.alpha(color));
        assertTrue(ARGB.red(color) == ARGB.green(color) && ARGB.green(color) == ARGB.blue(color), "grey: " + Integer.toHexString(color));
    }

    @ParameterizedTest
    @CsvSource({ "AUTO_INPUT, true, Auto-Input: ON", "AUTO_INPUT, false, Auto-Input: OFF", "AUTO_OUTPUT, true, Auto-Output: ON" })
    void tellsWhetherItsOnAndWhatItDoesOnHover(Kind kind, boolean on, String status) {
        var tooltip = TestGui.drawResting(button(kind, on), X + 5, Y + 5).tooltip();

        assertEquals(status, tooltip.getFirst());
        var description = kind == Kind.AUTO_INPUT ? "Pulls inputs and fuel from the blocks next to the sides that take them."
                : "Pushes what the machine made into the blocks next to the sides that give it.";
        assertEquals(description, String.join(" ", tooltip.subList(1, tooltip.size())));
    }

    @Test
    void updatesItsTooltipAndNarrationWhenSwitched() {
        var on = new AtomicBoolean(false);
        var button = new AutoTransferSwitch(X, Y, Kind.AUTO_INPUT, on::get, on::set);
        TestGui.draw(button, 0, 0);

        assertTrue(TestGui.click(button, 0));
        assertTrue(on.get());
        assertEquals("Auto-Input: ON", TestGui.drawResting(button, X + 5, Y + 5).tooltip().getFirst());
        assertEquals("Auto-Input: ON button", TestGui.narration(button).get(NarratedElementType.TITLE));

        TestGui.click(button, 0);
        TestGui.draw(button, 0, 0);
        assertEquals("Auto-Input: OFF button", TestGui.narration(button).get(NarratedElementType.TITLE));
    }

    @Test
    void togglesOnPress() {
        var values = new ArrayList<Boolean>();
        var button = new AutoTransferSwitch(X, Y, Kind.AUTO_OUTPUT, () -> true, values::add);

        TestGui.click(button, 0);
        assertEquals(List.of(false), values);
    }

    private static AutoTransferSwitch button(Kind kind, boolean on) {
        return new AutoTransferSwitch(X, Y, kind, () -> on, value -> { });
    }

    private static Identifier background(TestGui.Drawn drawn) {
        return TestGui.Drawn.texture(drawn.blits().getFirst());
    }

    private static BlitRenderState hopper(TestGui.Drawn drawn) {
        var hoppers = drawn.blits().stream().filter(blit -> HOPPER.equals(TestGui.Drawn.texture(blit))).toList();
        assertEquals(1, hoppers.size(), "one hopper");
        return hoppers.getFirst();
    }

    private static List<ColoredRectangleRenderState> fills(TestGui.Drawn drawn) {
        return drawn.fills();
    }

    /** Where the arrow drawn in this color is. */
    private static ScreenRectangle arrow(TestGui.Drawn drawn, int color) {
        var parts = fills(drawn).stream().filter(fill -> fill.col1() == color).map(ColoredRectangleRenderState::bounds).toList();
        assertEquals(4, parts.size(), "an arrow is four fills: " + Integer.toHexString(color));
        int left = parts.stream().mapToInt(ScreenRectangle::left).min().orElseThrow();
        int top = parts.stream().mapToInt(ScreenRectangle::top).min().orElseThrow();
        int right = parts.stream().mapToInt(ScreenRectangle::right).max().orElseThrow();
        int bottom = parts.stream().mapToInt(ScreenRectangle::bottom).max().orElseThrow();
        assertEquals(7, right - left, "seven wide");
        assertEquals(5, bottom - top, "five high");
        return new ScreenRectangle(left, top, right - left, bottom - top);
    }

    /** The {@code index}th arrow drawn, in any color. */
    private static ScreenRectangle arrowDrawn(TestGui.Drawn drawn, int index) {
        var colors = fills(drawn).stream().map(ColoredRectangleRenderState::col1).distinct().toList();
        return arrow(drawn, colors.get(index));
    }
}
