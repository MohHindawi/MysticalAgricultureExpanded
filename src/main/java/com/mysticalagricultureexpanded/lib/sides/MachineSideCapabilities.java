package com.mysticalagricultureexpanded.lib.sides;

import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMachines;
import com.mysticalagricultureexpanded.mixin.BlockCapabilityAccessor;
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
 * <p>
 * With {@code Machines.spreadInputs}, the handlers of machines whose recipes can need the same item in several slots
 * are wrapped in a {@link SpreadInputHandler}, configured sides or not.
 */
public final class MachineSideCapabilities {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        if (!ModConfigs.machinesSideConfiguration() && !ModConfigs.machinesSpreadInputs())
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
            var slots = tile == null ? null : SidedMachines.slotsOf(tile);
            if (slots == null || !(tile instanceof BaseInventoryTileEntity machine))
                return this.original(level, pos, state, tile, side);

            if (side == null || !ModConfigs.machinesSideConfiguration())
                return spread(this.original(level, pos, state, tile, side), slots);

            var mode = MachineSides.config(tile).mode(RelativeSide.of(side, MachineSides.facing(state)));
            return switch (mode) {
                case DEFAULT -> spread(this.original(level, pos, state, tile, side), slots);
                case NONE -> null;
                default -> MachineSides.state(tile).handler(mode, () -> new SideItemHandler(tile, machine.getInventory(), slots, mode,
                        spread(this.original(level, pos, state, tile, Direction.UP), slots),
                        spread(this.original(level, pos, state, tile, Direction.NORTH), slots)));
            };
        }

        private static @Nullable ResourceHandler<ItemResource> spread(@Nullable ResourceHandler<ItemResource> handler, MachineSlots slots) {
            return handler != null && slots.spreadsInputs() && ModConfigs.machinesSpreadInputs() ? new SpreadInputHandler(handler, slots) : handler;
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
