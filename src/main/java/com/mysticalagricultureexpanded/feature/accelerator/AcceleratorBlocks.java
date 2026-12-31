package com.mysticalagricultureexpanded.feature.accelerator;

import com.mysticalagricultureexpanded.config.DenseAcceleratorTier;
import com.mysticalagricultureexpanded.init.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** The Dense Growth Accelerators' blocks and items. */
public final class AcceleratorBlocks {
    /** One Dense Growth Accelerator per tier, e.g. {@code mysticalagricultureexpanded:dense_inferium_growth_accelerator}. */
    public static final Map<DenseAcceleratorTier, DeferredHolder<Block, Block>> DENSE_GROWTH_ACCELERATORS = registerDenseGrowthAccelerators();

    private AcceleratorBlocks() { }

    /** Loads this class, which adds its blocks to the registers. Call it before the registry events. */
    public static void init() { }

    private static Map<DenseAcceleratorTier, DeferredHolder<Block, Block>> registerDenseGrowthAccelerators() {
        var blocks = new EnumMap<DenseAcceleratorTier, DeferredHolder<Block, Block>>(DenseAcceleratorTier.class);
        for (var tier : DenseAcceleratorTier.values()) {
            blocks.put(tier, ModBlocks.register(tier.getBlockName(), id -> new DenseGrowthAcceleratorBlock(id, tier)));
        }
        return Collections.unmodifiableMap(blocks);
    }
}
