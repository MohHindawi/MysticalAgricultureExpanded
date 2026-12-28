package com.mysticalagricultureexpanded.client;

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
 * The sparkle a watering can shows on a plant it gave a growth tick to: bone meal's green sparkle (vanilla's happy
 * villager particle, which MA's fertilizers use too), shrunk by {@code WateringCans.particleSize} so the two aren't
 * mistaken for each other.
 */
public class WateringCanGrowthParticle extends SuspendedTownParticle {
    WateringCanGrowthParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, TextureAtlasSprite sprite, float size) {
        super(level, x, y, z, xa, ya, za, sprite);
        this.setColor(1.0F, 1.0F, 1.0F);
        this.quadSize *= size;
    }

    /** The size it's drawn at. */
    public float size() {
        return this.quadSize;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z,
                                       double xa, double ya, double za, RandomSource random) {
            return new WateringCanGrowthParticle(level, x, y, z, xa, ya, za, this.sprites.get(random), ModConfigs.wateringCanParticleSize());
        }
    }
}
