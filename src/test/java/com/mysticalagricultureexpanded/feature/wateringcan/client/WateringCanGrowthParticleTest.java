package com.mysticalagricultureexpanded.feature.wateringcan.client;

import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.DocCanvas;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static com.mysticalagricultureexpanded.testing.TestConfig.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The colour and size of the sparkle a watering can shows on the plants it ticks. */
class WateringCanGrowthParticleTest {
    /** The pink of MA's Fertilized Essence, its most used colour. */
    private static final int FERTILIZED_ESSENCE_PINK = 0xE564D4;

    @Test
    void pinkLikeFertilizedEssenceByDefault() {
        assertEquals(FERTILIZED_ESSENCE_PINK, ModConfigs.wateringCanParticleColor());
        assertEquals(FERTILIZED_ESSENCE_PINK, sparkle().color());
    }

    @Test
    void tintedTheConfiguredColour() {
        with(ModConfigs.WATERING_CAN_PARTICLE_COLOR, "#00e696", () -> assertEquals(0x00E696, sparkle().color()));
    }

    @Test
    void scaledByTheConfiguredSize() {
        float full = 0, half = 0;
        for (int i = 0; i < 200; i++) {
            full = Math.max(full, sparkleAtSize(1.0).size());
            half = Math.max(half, sparkleAtSize(0.5).size());
        }
        assertEquals(full / 2, half, full * 0.05, "the largest of 200 at half size");
    }

    /** The sprite is grey, so the tint alone decides its colour; brightest in the middle, as bone meal's is. */
    @Test
    void spriteIsGreyWithAWhiteCentre() {
        var sprite = DocCanvas.texture(MysticalAgricultureExpanded.resource("particle/watering_can_growth"));
        int drawn = 0;
        for (int y = 0; y < sprite.getHeight(); y++)
            for (int x = 0; x < sprite.getWidth(); x++) {
                int argb = sprite.getRGB(x, y);
                if (ARGB.alpha(argb) == 0)
                    continue;
                drawn++;
                assertTrue(ARGB.red(argb) == ARGB.green(argb) && ARGB.green(argb) == ARGB.blue(argb), "pixel " + x + "," + y + " isn't grey");
            }
        assertEquals(17, drawn, "pixels in the sparkle");
        assertEquals(0xFFFFFFFF, sprite.getRGB(3, 3), "the centre");
    }

    private static WateringCanGrowthParticle sparkleAtSize(double size) {
        var made = new WateringCanGrowthParticle[1];
        with(ModConfigs.WATERING_CAN_PARTICLE_SIZE, size, () -> made[0] = sparkle());
        return made[0];
    }

    static WateringCanGrowthParticle sparkle() {
        SpriteSet none = new SpriteSet() {
            public TextureAtlasSprite get(int index, int max) { return null; }
            public TextureAtlasSprite get(RandomSource random) { return null; }
            public TextureAtlasSprite first() { return null; }
        };
        return (WateringCanGrowthParticle) new WateringCanGrowthParticle.Provider(none)
                .createParticle(ParticleTypes.HAPPY_VILLAGER, null, 0, 0, 0, 0, 0, 0, RandomSource.create());
    }
}
