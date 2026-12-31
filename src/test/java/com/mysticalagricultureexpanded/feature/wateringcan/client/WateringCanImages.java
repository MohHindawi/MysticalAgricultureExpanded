package com.mysticalagricultureexpanded.feature.wateringcan.client;

import com.blakebr0.cucumber.item.BaseWateringCanItem;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.wateringcan.EmptyWateringCanMessage;
import com.mysticalagricultureexpanded.feature.wateringcan.WateringCanGrowthParticles;
import com.mysticalagricultureexpanded.testing.DocCanvas;
import com.mysticalagricultureexpanded.testing.DocModels;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Comparator;
import java.util.List;

import static com.mysticalagricultureexpanded.testing.DocCanvas.SCALE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Draws the docs' pictures of MA's watering cans into {@code docs/images}: the cans empty and filled, from their own
 * textures and this mod's water layer; the sparkles on the plants a can ticks; and the message an empty can gives. Only run when asked, with {@code DOC_IMAGES=true ./gradlew test --tests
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

        var rows = List.of("Empty", "Filled");
        int label = rows.stream().mapToInt(DocCanvas::width).max().orElseThrow();
        int w = label + LABEL_GAP + cans.size() * SLOT, h = rows.size() * SLOT + (rows.size() - 1) * ROW_GAP;
        var picture = DocCanvas.comparison("Mystical Agriculture's watering cans", "All seven, empty and filled",
                new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture", "A filled can looks empty"),
                new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded", "A filled can shows water at the top"), w, h);
        var canvas = picture.canvas();

        for (int side = 0; side < 2; side++)
            for (int row = 0; row < rows.size(); row++) {
                int y = picture.y() + row * (SLOT + ROW_GAP);
                canvas.text(rows.get(row), picture.x(side), y + 5, 0xFFFFFFFF, true);
                for (int i = 0; i < cans.size(); i++) {
                    int x = picture.x(side) + label + LABEL_GAP + i * SLOT;
                    slot(canvas, x, y);
                    var sprite = DocModels.sprite(cans.get(i));
                    canvas.blit(side == 1 && row == 1 ? filled(sprite, water) : sprite, x + 1, y + 1, 16, 16);
                }
            }
        canvas.save(output("watering-cans-filled.png"));
    }

    @Test
    void sparklesOnTickedPlants() {
        var plants = List.of(
                new Plant(crop("mysticalagriculture:inferium_crop", 3), Identifier.parse("mysticalagriculture:block/mystical_resource_crop_3")),
                new Plant(crop("mysticalagriculture:inferium_crop", 7), Identifier.parse("mysticalagriculture:block/inferium_crop")));
        assertEquals(List.of(true, false), plants.stream().map(plant -> WateringCanGrowthParticles.shows(plant.state())).toList(),
                "the young crop gets sparkles, the grown one none");
        int count = ModConfigs.wateringCanParticleCount();
        assertEquals(2, count, "sparkles a plant gets a tick");
        assertEquals(0xE564D4, ModConfigs.wateringCanParticleColor());

        // the same two crops on moist farmland both sides, seen from the front, above and a little left
        var models = new DocModels();
        for (int i = 0; i < plants.size(); i++) {
            models.block(Identifier.parse("minecraft:block/farmland_moist"), new Matrix4f().translate(i, 0, 0).scale(1 / 16F));
            models.block(plants.get(i).model(), new Matrix4f().translate(i, 15 / 16F, 0).scale(1 / 16F));
        }
        int scene = 205, w = scene * SCALE;
        float perBlock = w / 2.45F;
        var view = new Matrix4f().rotateX(rad(25)).rotateY(rad(-20)).translate(-1.0F, -0.95F, -0.5F);
        var whole = models.render(w, w, view, perBlock, DocModels.Shading.WORLD);
        int[] rows = drawnRows(whole);
        var picture = whole.getSubimage(0, rows[0], w, rows[1] - rows[0] + 1);

        var comparison = DocCanvas.comparison("Watering can sparkles", "Watering a young and a grown Inferium crop",
                new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture", "Nothing shows which crop grew"),
                new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded", count + " pink sparkles on the crop that grew"),
                scene, picture.getHeight() / SCALE + 1);
        var canvas = comparison.canvas();
        var sprite = DocCanvas.texture(MysticalAgricultureExpanded.resource("particle/watering_can_growth"));
        var sparkle = WateringCanGrowthParticleTest.sparkle();
        assertEquals(0xE564D4, sparkle.color());
        // the particle is a square twice its size across, in blocks; its size is random, so take the middle one
        double across = 2 * medianSize() * perBlock / SCALE;
        var random = new java.util.Random(7);
        for (int side = 0; side < 2; side++) {
            int x = comparison.x(side), y = comparison.y();
            canvas.picture(picture, x, y);
            if (side == 0)
                continue;

            for (int i = 0; i < plants.size(); i++) {
                var state = plants.get(i).state();
                if (!WateringCanGrowthParticles.shows(state))
                    continue;
                double height = WateringCanGrowthParticles.height(state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
                for (int n = 0; n < count; n++) {
                    // where the client puts each of the server's sparkles: the centre, spread by a gaussian times the spread
                    var at = view.transformPosition(new Vector3f(
                            (float) (i + 0.5 + random.nextGaussian() * WateringCanGrowthParticles.SPREAD),
                            (float) (15 / 16.0 + height / 2 + random.nextGaussian() * height / 4),
                            (float) (0.5 + random.nextGaussian() * WateringCanGrowthParticles.SPREAD)));
                    double cx = x + (w / 2.0 + at.x * perBlock) / SCALE, cy = y + (w / 2.0 - at.y * perBlock - rows[0]) / SCALE;
                    canvas.blit(sprite, 0, 0, sprite.getWidth(), sprite.getHeight(), cx - across / 2, cy - across / 2, across, across, 0xFF000000 | sparkle.color());
                }
            }
        }
        canvas.save(output("watering-can-sparkles.png"));
    }

    /** The middle size of many sparkles, rounded so the picture comes out the same each time. */
    private static double medianSize() {
        var sizes = java.util.stream.IntStream.range(0, 2001).mapToDouble(i -> WateringCanGrowthParticleTest.sparkle().size()).sorted().toArray();
        return Math.round(sizes[sizes.length / 2] * 100) / 100.0;
    }

    /** The first and last rows of the picture anything is drawn in. */
    private static int[] drawnRows(BufferedImage picture) {
        int first = -1, last = -1;
        for (int y = 0; y < picture.getHeight(); y++)
            for (int x = 0; x < picture.getWidth(); x++)
                if (ARGB.alpha(picture.getRGB(x, y)) > 0) {
                    if (first < 0)
                        first = y;
                    last = y;
                    break;
                }
        assertTrue(first >= 0, "nothing drawn");
        return new int[] { first, last };
    }

    @Test
    void emptyCanMessage() {
        var can = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("mysticalagriculture:watering_can")));
        var message = EmptyWateringCanMessage.message(can);
        assertEquals("Fill the Watering Can at a water source first", message.getString());

        // the bottom of the screen as vanilla's Gui lays it out, from the bottom (y = HUD) up
        int width = Math.max(182, DocCanvas.width(message)) + 8;
        var picture = DocCanvas.comparison("Using an empty watering can", "Right-clicking a crop with an empty Watering Can",
                new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture", "Nothing happens"),
                new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded", "It says what to do"), width, HUD);
        var canvas = picture.canvas();
        for (int side = 0; side < 2; side++) {
            int centre = picture.x(side) + width / 2, bottom = picture.y() + HUD;
            hud(canvas, centre, bottom, can);
            if (side == 1)
                // Gui.extractOverlayMessage: centred, 68 up from the bottom, in white with a shadow
                canvas.text(message, centre - DocCanvas.width(message) / 2, bottom - 68 - 4, 0xFFFFFFFF, true);
        }
        canvas.save(output("watering-can-empty.png"));
    }

    /** Height of the bottom of the screen the HUD picture shows, enough for the overlay message. */
    private static final int HUD = 74;

    /** Vanilla's hotbar with the can in the first slot, selected, an empty XP bar and full health and food. */
    private static void hud(DocCanvas canvas, int centre, int bottom, ItemStack can) {
        canvas.blit(hudSprite("hotbar"), centre - 91, bottom - 22, 182, 22);
        canvas.blit(hudSprite("hotbar_selection"), centre - 91 - 1, bottom - 22 - 1, 24, 23);
        canvas.blit(DocModels.sprite(can.getItem()), centre - 90 + 2, bottom - 16 - 3, 16, 16);
        canvas.blit(hudSprite("experience_bar_background"), centre - 91, bottom - 24 - 5, 182, 5);
        for (int i = 0; i < 10; i++) {
            canvas.blit(hudSprite("heart/container"), centre - 91 + i * 8, bottom - 39, 9, 9);
            canvas.blit(hudSprite("heart/full"), centre - 91 + i * 8, bottom - 39, 9, 9);
            canvas.blit(hudSprite("food_empty"), centre + 91 - i * 8 - 9, bottom - 39, 9, 9);
            canvas.blit(hudSprite("food_full"), centre + 91 - i * 8 - 9, bottom - 39, 9, 9);
        }
    }

    private static BufferedImage hudSprite(String name) {
        return DocCanvas.texture(Identifier.withDefaultNamespace("gui/sprites/hud/" + name));
    }

    private record Plant(BlockState state, Identifier model) { }

    private static BlockState crop(String block, int age) {
        var state = BuiltInRegistries.BLOCK.getValue(Identifier.parse(block)).defaultBlockState();
        return state.setValue(CropBlock.AGE, age);
    }

    private static float rad(double degrees) {
        return (float) Math.toRadians(degrees);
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
