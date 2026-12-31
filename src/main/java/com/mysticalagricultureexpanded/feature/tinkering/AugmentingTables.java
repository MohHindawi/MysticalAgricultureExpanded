package com.mysticalagricultureexpanded.feature.tinkering;

import com.mysticalagricultureexpanded.init.ModBlockEntities;
import com.mysticalagricultureexpanded.init.ModBlocks;
import com.mysticalagricultureexpanded.init.ModMenuTypes;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The Augmenting Table's block, item, block entity and menu. */
public final class AugmentingTables {
    public static final DeferredHolder<Block, Block> BLOCK = ModBlocks.register("augmenting_table", AugmentingTableBlock::new);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AugmentingTableBlockEntity>> BLOCK_ENTITY =
            ModBlockEntities.register("augmenting_table", AugmentingTableBlockEntity::new, () -> new Block[] { BLOCK.get() });

    public static final DeferredHolder<MenuType<?>, MenuType<AugmentingTableMenu>> MENU = ModMenuTypes.REGISTRY.register("augmenting_table",
            () -> new MenuType<>((IContainerFactory<AugmentingTableMenu>) AugmentingTableMenu::new, FeatureFlagSet.of()));

    private AugmentingTables() { }

    /** Loads this class, which adds the table to the registers. Call it before the registry events. */
    public static void init() { }
}
