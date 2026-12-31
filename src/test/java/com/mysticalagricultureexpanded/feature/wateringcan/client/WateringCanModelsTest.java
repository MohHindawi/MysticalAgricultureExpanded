package com.mysticalagricultureexpanded.feature.wateringcan.client;

import com.blakebr0.cucumber.item.BaseWateringCanItem;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static com.mysticalagricultureexpanded.testing.TestConfig.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The filled and empty looks of MA's watering cans: this mod's item models of them show MA's model when empty and the
 * same model with water along the top when filled.
 */
class WateringCanModelsTest {
    private static final String WATER = "mysticalagricultureexpanded:item/watering_can_water";

    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void theConditionIsWhetherTheCanIsFilled() {
        var can = new ItemStack(ModItems.INFERIUM_WATERING_CAN.get());
        assertFalse(filled(can), "empty");
        BaseWateringCanItem.setFilled(can, true);
        assertTrue(filled(can), "filled");
    }

    @Test
    void offAFilledCanLooksEmpty() {
        var can = new ItemStack(ModItems.WATERING_CAN.get());
        BaseWateringCanItem.setFilled(can, true);
        with(ModConfigs.WATERING_CAN_SHOW_FILLED, false, () -> assertFalse(filled(can), "showFilled off"));
        with(ModConfigs.WATERING_CAN_CHANGES_ENABLED, false, () -> assertFalse(filled(can), "watering can changes off"));
    }

    @Test
    void everyMaCanEmptyLooksAsInMaAndFilledAddsTheWater() {
        var cans = BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof BaseWateringCanItem)
                .map(BuiltInRegistries.ITEM::getKey)
                .filter(id -> id.getNamespace().equals("mysticalagriculture"))
                .toList();
        assertEquals(7, cans.size(), "MA's cans: " + cans);

        for (var id : cans) {
            var ours = ours("assets/mysticalagriculture/items/" + id.getPath() + ".json").getAsJsonObject("model");
            var ma = ma("assets/mysticalagriculture/items/" + id.getPath() + ".json").getAsJsonObject("model");
            assertEquals("minecraft:condition", ours.get("type").getAsString(), id.toString());
            assertEquals(WateringCanFilled.ID.toString(), ours.get("property").getAsString(), id.toString());
            assertEquals(ma, ours.getAsJsonObject("on_false"), id + " empty is MA's model");

            var onTrue = ours.getAsJsonObject("on_true");
            assertEquals("minecraft:model", onTrue.get("type").getAsString(), id.toString());
            var filledId = Identifier.parse(onTrue.get("model").getAsString());
            var filled = ours("assets/" + filledId.getNamespace() + "/models/" + filledId.getPath() + ".json");
            assertEquals(ma.get("model").getAsString(), filled.get("parent").getAsString(), id + " filled is MA's model");
            assertEquals(WATER, filled.getAsJsonObject("textures").get("layer1").getAsString(), id + " adds the water");

            var maModel = Identifier.parse(ma.get("model").getAsString());
            var maTextures = ma("assets/" + maModel.getNamespace() + "/models/" + maModel.getPath() + ".json").getAsJsonObject("textures");
            assertNull(maTextures.get("layer1"), id + ": MA's model has no layer the water would replace");
        }
        assertNotNull(WateringCanModelsTest.class.getClassLoader().getResource("assets/mysticalagricultureexpanded/textures/item/watering_can_water.png"));
    }

    private static boolean filled(ItemStack can) {
        return new WateringCanFilled().get(can, null, null, 0, ItemDisplayContext.GUI);
    }

    /** This mod's copy of a resource that MA has too. */
    private static JsonObject ours(String path) {
        return json(copies(path).stream().filter(url -> !fromMa(url)).findFirst().orElseThrow(() -> new AssertionError("ours not found: " + path)));
    }

    /** MA's own copy of a resource. */
    private static JsonObject ma(String path) {
        return json(copies(path).stream().filter(WateringCanModelsTest::fromMa).findFirst().orElseThrow(() -> new AssertionError("MA's not found: " + path)));
    }

    private static boolean fromMa(URL url) {
        return url.toString().contains("mystical-agriculture");
    }

    private static List<URL> copies(String path) {
        try {
            return Collections.list(WateringCanModelsTest.class.getClassLoader().getResources(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static JsonObject json(URL url) {
        try (var reader = new InputStreamReader(url.openStream(), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
