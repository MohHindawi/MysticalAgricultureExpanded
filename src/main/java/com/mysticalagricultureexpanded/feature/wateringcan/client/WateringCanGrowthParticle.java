package com.mysticalagricultureexpanded.feature.wateringcan.client;

import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.SuspendedTownParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * The sparkle a watering can shows on a plant it gave a growth tick to: bone meal's sparkle (vanilla's happy villager
 * particle) drawn in grey, tinted {@code WateringCans.particleColor} (Fertilized Essence's pink by default) and shrunk
 * by {@code WateringCans.particleSize}, so the two aren't mistaken for each other.
 */
public class WateringCanGrowthParticle extends SuspendedTownParticle {
    WateringCanGrowthParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za,
                              TextureAtlasSprite sprite, float size, int rgb) {
        super(level, x, y, z, xa, ya, za, sprite);
        this.setColor((rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F);
        this.quadSize *= size;
    }

    /** The size it's drawn at. */
    public float size() {
        return this.quadSize;
    }

    /** The colour it's tinted, as 0xRRGGBB. */
    public int color() {
        return Math.round(this.rCol * 255) << 16 | Math.round(this.gCol * 255) << 8 | Math.round(this.bCol * 255);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xa, double ya, double za, RandomSource random) {
            return new WateringCanGrowthParticle(level, x, y, z, xa, ya, za, this.sprites.get(random),
                    ModConfigs.wateringCanParticleSize(), ModConfigs.wateringCanParticleColor());
        }
    }
}
