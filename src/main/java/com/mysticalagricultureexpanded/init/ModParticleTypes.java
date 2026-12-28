package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Particle type registry. Providers are bound in {@link com.mysticalagricultureexpanded.client.ModClientEvents}. */
public final class ModParticleTypes {
    public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(Registries.PARTICLE_TYPE, MysticalAgricultureExpanded.MOD_ID);

    /** The sparkle a watering can shows on a plant it gave a growth tick to: bone meal's, smaller. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WATERING_CAN_GROWTH = REGISTRY.register("watering_can_growth",
            () -> new SimpleParticleType(false));

    private ModParticleTypes() { }
}
