package com.mysticalagricultureexpanded.init;

import com.blakebr0.cucumber.item.BaseBlockItem;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.block.AugmentingTableBlock;
import com.mysticalagricultureexpanded.block.DenseGrowthAcceleratorBlock;
import com.mysticalagricultureexpanded.lib.DenseAcceleratorTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Block registry. Blocks registered with {@link #register} automatically get a {@link BaseBlockItem};
 * {@link ModItems} registers those items in its static initializer.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<Block, Block> EXAMPLE_BLOCK =
 *         register("example_block", id -> new BaseBlock(id, SoundType.STONE, 4.0F, 6.0F));
 * }</pre>
 */
public final class ModBlocks {
    public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(Registries.BLOCK, MysticalAgricultureExpanded.MOD_ID);
    public static final Map<String, Function<Identifier, BlockItem>> BLOCK_ITEMS = new LinkedHashMap<>();

    /** One Dense Growth Accelerator per tier, e.g. {@code mysticalagricultureexpanded:dense_inferium_growth_accelerator}. */
    public static final Map<DenseAcceleratorTier, DeferredHolder<Block, Block>> DENSE_GROWTH_ACCELERATORS = registerDenseGrowthAccelerators();

    public static final DeferredHolder<Block, Block> AUGMENTING_TABLE = register("augmenting_table", AugmentingTableBlock::new);

    private static DeferredHolder<Block, Block> register(String name, Function<Identifier, Block> block) {
        return register(name, block, b -> id -> new BaseBlockItem(id, b.get()));
    }

    private static DeferredHolder<Block, Block> register(String name, Function<Identifier, Block> block, Function<DeferredHolder<Block, Block>, Function<Identifier, BlockItem>> item) {
        var reg = REGISTRY.register(name, block);
        BLOCK_ITEMS.put(name, id -> item.apply(reg).apply(id));
        return reg;
    }

    private static Map<DenseAcceleratorTier, DeferredHolder<Block, Block>> registerDenseGrowthAccelerators() {
        var blocks = new EnumMap<DenseAcceleratorTier, DeferredHolder<Block, Block>>(DenseAcceleratorTier.class);
        for (var tier : DenseAcceleratorTier.values()) {
            blocks.put(tier, register(tier.getBlockName(), id -> new DenseGrowthAcceleratorBlock(id, tier)));
        }
        return Collections.unmodifiableMap(blocks);
    }

    private static DeferredHolder<Block, Block> registerNoItem(String name, Function<Identifier, Block> block) {
        return REGISTRY.register(name, block);
    }
}
