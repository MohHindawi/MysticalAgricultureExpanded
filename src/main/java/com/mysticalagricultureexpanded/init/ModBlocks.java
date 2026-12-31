package com.mysticalagricultureexpanded.init;

import com.blakebr0.cucumber.item.BaseBlockItem;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

/**
 * Block registry. Features register their blocks here with {@link #register}, which also registers the block's item
 * in {@link ModItems}, so items show up in the creative tab in the order the features register their blocks.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<Block, Block> EXAMPLE_BLOCK =
 *         ModBlocks.register("example_block", id -> new BaseBlock(id, SoundType.STONE, 4.0F, 6.0F));
 * }</pre>
 */
public final class ModBlocks {
    public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(Registries.BLOCK, MysticalAgricultureExpanded.MOD_ID);

    private ModBlocks() { }

    /** Registers a block with a {@link BaseBlockItem}. */
    public static DeferredHolder<Block, Block> register(String name, Function<Identifier, Block> block) {
        return register(name, block, b -> id -> new BaseBlockItem(id, b.get()));
    }

    /** Registers a block with the item this makes for it. */
    public static DeferredHolder<Block, Block> register(String name, Function<Identifier, Block> block,
            Function<DeferredHolder<Block, Block>, Function<Identifier, BlockItem>> item) {
        var reg = REGISTRY.register(name, block);
        ModItems.REGISTRY.register(name, item.apply(reg));
        return reg;
    }
}
