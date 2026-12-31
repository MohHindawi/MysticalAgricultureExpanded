package com.mysticalagricultureexpanded.feature.machine.sides;

import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.machine.redstone.RedstoneMachines;
import com.mysticalagricultureexpanded.feature.machine.mixin.BlockCapabilityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Puts each configured side of a machine between it and the pipes and cables next to it. Once every mod has
 * registered its item providers, each machine's providers are replaced by one {@link SidedProvider} that asks them
 * itself: for sides left on {@link SideMode#DEFAULT} it gives what they give, so those work exactly as before.
 */
public final class MachineSideCapabilities {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        if (!ModConfigs.machinesSideConfiguration())
            return;

        Set<Class<? extends Block>> machines = RedstoneMachines.all().stream()
                .map(RedstoneMachines.Machine::block)
                .collect(Collectors.toUnmodifiableSet());

        var providers = ((BlockCapabilityAccessor) (Object) Capabilities.Item.BLOCK).mysticalagricultureexpanded$providers();
        providers.forEach((block, blockProviders) -> {
            if (machines.contains(block.getClass()) && !blockProviders.isEmpty()) {
                var sided = new SidedProvider(List.copyOf(blockProviders));
                blockProviders.clear();
                blockProviders.add(sided);
            }
        });
    }

    private record SidedProvider(List<IBlockCapabilityProvider<ResourceHandler<ItemResource>, @Nullable Direction>> originals)
            implements IBlockCapabilityProvider<ResourceHandler<ItemResource>, @Nullable Direction> {
        @Override
        public @Nullable ResourceHandler<ItemResource> getCapability(Level level, BlockPos pos, BlockState state,
                                                                     @Nullable BlockEntity tile, @Nullable Direction side) {
            if (side == null || !(tile instanceof BaseInventoryTileEntity machine))
                return this.original(level, pos, state, tile, side);

            var slots = SidedMachines.slotsOf(tile);
            if (slots == null)
                return this.original(level, pos, state, tile, side);

            var mode = MachineSides.config(tile).mode(RelativeSide.of(side, MachineSides.facing(state)));
            return switch (mode) {
                case DEFAULT -> this.original(level, pos, state, tile, side);
                case NONE -> null;
                default -> MachineSides.state(tile).handler(mode, () -> new SideItemHandler(tile, machine.getInventory(), slots, mode,
                        this.original(level, pos, state, tile, Direction.UP), this.original(level, pos, state, tile, Direction.NORTH)));
            };
        }

        private @Nullable ResourceHandler<ItemResource> original(Level level, BlockPos pos, BlockState state,
                                                                 @Nullable BlockEntity tile, @Nullable Direction side) {
            for (var provider : this.originals) {
                var handler = provider.getCapability(level, pos, state, tile, side);
                if (handler != null)
                    return handler;
            }

            return null;
        }
    }
}
