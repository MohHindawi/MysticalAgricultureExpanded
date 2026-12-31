package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.testing.DocCanvas;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Each shipped armor piece texture is {@link ArmorPieceTexture#paint()}'s, so it fits its model's boxes. After a change
 * to a shape, repaint them with {@code TEXTURES=true ./gradlew test --tests '*ArmorPieceTextureTest' --rerun}.
 */
class ArmorPieceTextureTest {
    @ParameterizedTest
    @EnumSource(ArmorPieceTexture.class)
    void shippedTextureIsThePaintedOne(ArmorPieceTexture texture) throws IOException {
        var painted = texture.paint();
        boolean repaint = "true".equals(System.getenv("TEXTURES"));
        if (repaint)
            ImageIO.write(painted, "png", source(texture));
        var shipped = repaint ? ImageIO.read(source(texture)) : DocCanvas.image(texture.shipped);
        assertNotNull(shipped, "no " + texture.shipped);
        assertEquals(painted.getWidth(), shipped.getWidth());
        assertEquals(painted.getHeight(), shipped.getHeight());
        for (int y = 0; y < painted.getHeight(); y++)
            for (int x = 0; x < painted.getWidth(); x++)
                assertEquals(painted.getRGB(x, y), shipped.getRGB(x, y), "at " + x + ", " + y);
    }

    @ParameterizedTest
    @EnumSource(ArmorPieceTexture.class)
    void everyBoxIsPaintedOpaqueInShadesOfMasArmor(ArmorPieceTexture texture) {
        var painted = texture.paint();
        var ramp = ArmorPieceTexture.ramp(DocCanvas.texture(ArmorPieceTexture.ARMOR));
        int scale = texture.shape.texelsPerPixel();
        assertEquals(texture.shape.textureWidth() * scale, painted.getWidth());
        assertEquals(texture.shape.textureHeight() * scale, painted.getHeight());
        for (var box : texture.shape.boxes())
            for (int j = 0; j < box.textureHeight() * scale; j++)
                for (int i = 0; i < box.textureWidth() * scale; i++) {
                    int argb = painted.getRGB(box.u() * scale + i, box.v() * scale + j);
                    assertEquals(0xFF, argb >>> 24, box + " at " + i + ", " + j);
                    assertTrue(contains(ramp, argb & 0xFFFFFF), box + " at " + i + ", " + j);
                }
    }

    @ParameterizedTest
    @EnumSource(ArmorPieceTexture.class)
    void texturePatchesFitAndDontOverlap(ArmorPieceTexture texture) {
        var shape = texture.shape;
        var boxes = shape.boxes();
        for (int i = 0; i < boxes.size(); i++) {
            var a = boxes.get(i);
            assertTrue(a.u() >= 0 && a.u() + a.textureWidth() <= shape.textureWidth(), a.toString());
            assertTrue(a.v() >= 0 && a.v() + a.textureHeight() <= shape.textureHeight(), a.toString());
            for (int j = i + 1; j < boxes.size(); j++) {
                var b = boxes.get(j);
                boolean apart = a.u() + a.textureWidth() <= b.u() || b.u() + b.textureWidth() <= a.u()
                        || a.v() + a.textureHeight() <= b.v() || b.v() + b.textureHeight() <= a.v();
                assertTrue(apart, a + " overlaps " + b);
            }
        }
        assertEquals(Integer.highestOneBit(shape.textureHeight()), shape.textureHeight(), "a power of two");
    }

    @Test
    void theChestplatesMailRowsArePaintedAsLinksWithDarkGaps() {
        var texture = ArmorPieceTexture.CHESTPLATE;
        var painted = texture.paint();
        var dark = ArmorPieceTexture.ramp(DocCanvas.texture(ArmorPieceTexture.ARMOR))[0];
        int scale = texture.shape.texelsPerPixel();
        assertEquals(4, scale);
        var rows = texture.shape.linkRows();
        assertTrue(rows.size() > 100, "rows " + rows.size());
        assertTrue(rows.containsValue(0.0) && rows.containsValue(0.5), "every other row shifted half a link");
        rows.forEach((box, shift) -> {
            int offset = (int) Math.round(shift * scale);
            for (int j = 0; j < box.textureHeight() * scale; j++)
                for (int i = 0; i < box.textureWidth() * scale; i++) {
                    boolean gap = (i + offset) % scale == scale - 1;
                    int rgb = painted.getRGB(box.u() * scale + i, box.v() * scale + j) & 0xFFFFFF;
                    assertEquals(gap, rgb == dark, box + " at " + i + ", " + j);
                }
        });
        // and the rest a pixel at a time, as the other pieces are
        for (var box : texture.shape.boxes())
            if (!rows.containsKey(box))
                for (int j = 0; j < box.textureHeight() * scale; j++)
                    for (int i = 0; i < box.textureWidth() * scale; i++)
                        assertEquals(painted.getRGB(box.u() * scale + i / scale * scale, box.v() * scale + j / scale * scale),
                                painted.getRGB(box.u() * scale + i, box.v() * scale + j), box + " at " + i + ", " + j);
    }

    @Test
    void rampRunsDarkToLightOverMasColours() {
        var ramp = ArmorPieceTexture.ramp(DocCanvas.texture(ArmorPieceTexture.ARMOR));
        assertEquals(7, ramp.length);
        for (int i = 1; i < ramp.length; i++)
            assertTrue(luma(ramp[i]) >= luma(ramp[i - 1]), "shade " + i);
        assertTrue(luma(ramp[6]) > luma(ramp[0]));
    }

    private static boolean contains(int[] ramp, int rgb) {
        for (int c : ramp)
            if (c == rgb)
                return true;
        return false;
    }

    private static double luma(int c) {
        return 0.299 * (c >> 16 & 255) + 0.587 * (c >> 8 & 255) + 0.114 * (c & 255);
    }

    private static File source(ArmorPieceTexture texture) {
        var dir = new File("").getAbsoluteFile();
        while (dir != null && !new File(dir, "settings.gradle").exists())
            dir = dir.getParentFile();
        if (dir == null)
            throw new IllegalStateException("no project folder above " + new File("").getAbsolutePath());
        var file = new File(dir, "src/main/resources/" + texture.shipped);
        file.getParentFile().mkdirs();
        return file;
    }
}
