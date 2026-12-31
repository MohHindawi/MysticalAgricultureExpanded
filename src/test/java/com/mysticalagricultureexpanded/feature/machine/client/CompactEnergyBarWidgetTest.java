package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompactEnergyBarWidgetTest {
    private static final int X = 10;
    private static final int Y = 20;
    private static final int HEIGHT = 40;
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("cucumber", "textures/gui/widgets.png");

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @Test
    void isCucumbersBarCutToItsHeight() {
        var bar = bar(0, 100);
        assertEquals(14, bar.getWidth());
        assertEquals(HEIGHT, bar.getHeight());

        var blits = TestGui.draw(bar, 0, 0).blits();
        assertEquals(2, blits.size(), "nothing filled");
        assertBlit(blits.get(0), new ScreenRectangle(X, Y, 14, HEIGHT - 1), 0, 0, HEIGHT - 1);
        assertBlit(blits.get(1), new ScreenRectangle(X, Y + HEIGHT - 1, 14, 1), 0, 77, 78);
    }

    @ParameterizedTest
    @CsvSource({
            "50, 100, 20", "1, 100, 0", "3, 100, 1", "99, 100, 39", "100, 100, 39", "250, 100, 39",
            "100000000, 200000000, 20", "2147483647, 2147483647, 39", "0, 100, 0", "-5, 100, 0", "50, 0, 0"
    })
    void fillsFromTheBottomUpToItsTopEdge(int energy, int capacity, int rows) {
        var blits = TestGui.draw(bar(energy, capacity), 0, 0).blits();

        if (rows == 0) {
            assertEquals(2, blits.size());
            return;
        }
        assertEquals(3, blits.size());
        assertBlit(blits.get(2), new ScreenRectangle(X, Y + HEIGHT - rows, 14, rows), 14, 78 - rows, 78);
    }

    @Test
    void showsTheEnergyOnHover() {
        assertEquals(List.of("1,500 / 80,000 FE"), TestGui.draw(bar(1500, 80000), X + 2, Y + 2).tooltip());
        assertEquals(List.of(), TestGui.draw(bar(1500, 80000), X + 2, Y + HEIGHT).tooltip(), "below it");
    }

    private static CompactEnergyBarWidget bar(int energy, int capacity) {
        return new CompactEnergyBarWidget(X, Y, HEIGHT, () -> energy, () -> capacity);
    }

    private static void assertBlit(BlitRenderState blit, ScreenRectangle where, int u, int vTop, int vBottom) {
        assertEquals(TEXTURE, TestGui.Drawn.texture(blit));
        assertEquals(where, blit.bounds(), "where");
        assertEquals(List.of(u, u + 14, vTop, vBottom), List.of(Math.round(blit.u0() * 256), Math.round(blit.u1() * 256),
                Math.round(blit.v0() * 256), Math.round(blit.v1() * 256)), "from where in the texture");
    }
}
