package com.mysticalagricultureexpanded.feature.wateringcan;

import com.mysticalagricultureexpanded.init.ModParticleTypes;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The watering cans' particles. */
public final class WateringCanParticles {
    /** The sparkle a watering can shows on a plant it gave a growth tick to: bone meal's, smaller. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GROWTH = ModParticleTypes.REGISTRY.register("watering_can_growth",
            () -> new SimpleParticleType(false));

    private WateringCanParticles() { }

    /** Loads this class, which adds its particles to the register. Call it before the registry events. */
    public static void init() { }
}
