package com.mysticalagricultureexpanded.client;

import com.blakebr0.cucumber.item.BaseWateringCanItem;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.testing.DocCanvas;
import com.mysticalagricultureexpanded.testing.DocModels;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Draws the docs' picture of MA's watering cans empty and filled into {@code docs/images}, from the cans' own textures
 * and this mod's water layer. Only run when asked, with {@code DOC_IMAGES=true ./gradlew test --tests
 * '*WateringCanImages' --rerun}, since the picture is checked in.
 */
@EnabledIfEnvironmentVariable(named = "DOC_IMAGES", matches = "true")
class WateringCanImages {
    private static final int SLOT = 18;
    private static final int ROW_GAP = 4;
    private static final int LABEL_GAP = 6;
    /** MA's cans from the basic one up, in the order of their upgrades. */
    private static final List<String> ORDER = List.of("watering_can", "inferium", "prudentium", "tertium", "imperium", "supremium", "awakened_supremium");

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @Test
    void emptyAndFilled() {
        var cans = cans();
        assertEquals(7, cans.size());
        var water = DocCanvas.texture(MysticalAgricultureExpanded.resource("item/watering_can_water"));

        var rows = List.of("Empty", "Filled in MA", "Filled here");
        int label = rows.stream().mapToInt(DocCanvas::width).max().orElseThrow();
        int w = label + LABEL_GAP + cans.size() * SLOT, h = rows.size() * SLOT + (rows.size() - 1) * ROW_GAP;
        var panel = DocCanvas.panel("Mystical Agriculture's watering cans", "Filled ones drip water from the spout; in MA they look empty", w, h);
        var canvas = panel.canvas();

        for (int row = 0; row < rows.size(); row++) {
            int y = panel.y() + row * (SLOT + ROW_GAP);
            canvas.text(rows.get(row), panel.x(), y + 5, 0xFFFFFFFF, true);
            for (int i = 0; i < cans.size(); i++) {
                int x = panel.x() + label + LABEL_GAP + i * SLOT;
                slot(canvas, x, y);
                var sprite = DocModels.sprite(cans.get(i));
                canvas.blit(row == 2 ? filled(sprite, water) : sprite, x + 1, y + 1, 16, 16);
            }
        }
        canvas.save(output("watering-cans-filled.png"));
    }

    /** The can's sprite with the water layer over it, as the filled model has it. */
    private static BufferedImage filled(BufferedImage can, BufferedImage water) {
        var image = new BufferedImage(can.getWidth(), can.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int changed = 0;
        for (int y = 0; y < can.getHeight(); y++)
            for (int x = 0; x < can.getWidth(); x++) {
                int over = water.getRGB(x * water.getWidth() / can.getWidth(), y * water.getHeight() / can.getHeight());
                boolean drawn = ARGB.alpha(over) > 0;
                image.setRGB(x, y, drawn ? over : can.getRGB(x, y));
                if (drawn && over != can.getRGB(x, y))
                    changed++;
            }
        assertTrue(changed > 0, "the water doesn't show on the can");
        return image;
    }

    private static List<Item> cans() {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof BaseWateringCanItem)
                .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("mysticalagriculture"))
                .sorted(Comparator.comparingInt(WateringCanImages::tier))
                .toList();
    }

    private static int tier(Item can) {
        var path = BuiltInRegistries.ITEM.getKey(can).getPath();
        for (int i = ORDER.size() - 1; i > 0; i--)
            if (path.startsWith(ORDER.get(i)))
                return i;
        return 0;
    }

    private static void slot(DocCanvas canvas, int x, int y) {
        canvas.fill(x, y, 18, 18, 0xFF8B8B8B);
        canvas.fill(x, y, 17, 1, 0xFF373737);
        canvas.fill(x, y, 1, 17, 0xFF373737);
        canvas.fill(x + 1, y + 17, 17, 1, 0xFFFFFFFF);
        canvas.fill(x + 17, y + 1, 1, 17, 0xFFFFFFFF);
    }

    private static File output(String name) {
        var dir = new File("").getAbsoluteFile();
        while (dir != null && !new File(dir, "settings.gradle").exists())
            dir = dir.getParentFile();
        if (dir == null)
            throw new IllegalStateException("no project folder above " + new File("").getAbsolutePath());
        return new File(dir, "docs/images/" + name);
    }
}
