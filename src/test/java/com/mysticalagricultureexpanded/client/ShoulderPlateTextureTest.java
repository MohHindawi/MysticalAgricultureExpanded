package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.testing.DocCanvas;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shipped shoulder plate texture is {@link ShoulderPlateTexture#paint()}'s, so it fits the model's boxes. After a
 * change to the shape, repaint it with {@code TEXTURES=true ./gradlew test --tests '*ShoulderPlateTextureTest' --rerun}.
 */
class ShoulderPlateTextureTest {
    private static final String SHIPPED = "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_shoulder_plates.png";

    @Test
    void shippedTextureIsThePaintedOne() throws IOException {
        var painted = ShoulderPlateTexture.paint();
        if ("true".equals(System.getenv("TEXTURES")))
            ImageIO.write(painted, "png", source());
        var shipped = "true".equals(System.getenv("TEXTURES")) ? ImageIO.read(source()) : DocCanvas.image(SHIPPED);
        assertNotNull(shipped, "no " + SHIPPED);
        assertEquals(painted.getWidth(), shipped.getWidth());
        assertEquals(painted.getHeight(), shipped.getHeight());
        for (int y = 0; y < painted.getHeight(); y++)
            for (int x = 0; x < painted.getWidth(); x++)
                assertEquals(painted.getRGB(x, y), shipped.getRGB(x, y), "at " + x + ", " + y);
    }

    @Test
    void everyBoxIsPaintedOpaqueInShadesOfMasArmor() {
        var painted = ShoulderPlateTexture.paint();
        var ramp = ShoulderPlateTexture.ramp(DocCanvas.texture(ShoulderPlateTexture.ARMOR));
        for (var box : ShoulderPlateShape.get().boxes())
            for (int j = 0; j < box.textureHeight(); j++)
                for (int i = 0; i < box.textureWidth(); i++) {
                    int argb = painted.getRGB(box.u() + i, box.v() + j);
                    assertEquals(0xFF, argb >>> 24, box + " at " + i + ", " + j);
                    assertTrue(contains(ramp, argb & 0xFFFFFF), box + " at " + i + ", " + j);
                }
    }

    @Test
    void rampRunsDarkToLightOverMasColours() {
        var ramp = ShoulderPlateTexture.ramp(DocCanvas.texture(ShoulderPlateTexture.ARMOR));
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

    private static File source() {
        var dir = new File("").getAbsoluteFile();
        while (dir != null && !new File(dir, "settings.gradle").exists())
            dir = dir.getParentFile();
        if (dir == null)
            throw new IllegalStateException("no project folder above " + new File("").getAbsolutePath());
        var file = new File(dir, "src/main/resources/" + SHIPPED);
        file.getParentFile().mkdirs();
        return file;
    }
}
