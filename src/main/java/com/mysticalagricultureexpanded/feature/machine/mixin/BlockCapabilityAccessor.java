package com.mysticalagricultureexpanded.feature.machine.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Map;

/**
 * The providers registered for a block capability, so {@code MachineSideCapabilities} can put its own in front of
 * the machines' item providers. Only used on {@code Capabilities.Item.BLOCK}, hence the types.
 */
@Mixin(BlockCapability.class)
public interface BlockCapabilityAccessor {
    @Accessor("providers")
    Map<Block, List<IBlockCapabilityProvider<ResourceHandler<ItemResource>, @Nullable Direction>>> mysticalagricultureexpanded$providers();
}
