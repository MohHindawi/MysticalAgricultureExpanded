package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.mysticalagricultureexpanded.feature.machine.sides.MachineSides;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

/** Helpers for GameTests with machines in them. */
final class Machines {
    private Machines() { }

    /** Places a machine facing {@code facing} and gives its block entity. */
    static BaseInventoryTileEntity place(GameTestHelper helper, BlockPos pos, Block block, Direction facing) {
        helper.setBlock(pos, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing));
        return helper.getBlockEntity(pos, BaseInventoryTileEntity.class);
    }

    /** Sets the mode of one side of a machine, and its auto-input and auto-output. */
    static void setSide(BlockEntity tile, RelativeSide side, SideMode mode, boolean autoInput, boolean autoOutput) {
        MachineSides.setConfig(tile, MachineSides.config(tile).withMode(side, mode).withAutoInput(autoInput).withAutoOutput(autoOutput));
    }

    static void setSide(BlockEntity tile, RelativeSide side, SideMode mode) {
        setSide(tile, side, mode, false, false);
    }

    /** What a pipe on the machine's {@code side} (a world direction) gets. */
    static @Nullable ResourceHandler<ItemResource> handler(GameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(pos), side);
    }

    /** How many of {@code stack} a pipe could put in, all of it or none. */
    static int insert(@Nullable ResourceHandler<ItemResource> handler, ItemStack stack) {
        return ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), null);
    }

    /** How many items a pipe could take out of the slot. */
    static int extract(@Nullable ResourceHandler<ItemResource> handler, int index, int amount) {
        if (handler == null || handler.getResource(index).isEmpty())
            return 0;

        try (var transaction = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
            return handler.extract(index, handler.getResource(index), amount, transaction);
        }
    }

    static void set(BaseInventoryTileEntity tile, int slot, ItemStack stack) {
        tile.getInventory().set(slot, ItemResource.of(stack), stack.getCount());
    }

    static ItemStack get(BaseInventoryTileEntity tile, int slot) {
        var inventory = tile.getInventory();
        return inventory.getResource(slot).toStack(inventory.getAmountAsInt(slot));
    }

    /** How many of {@code item} the block's inventory holds, through its unsided handler. */
    static int count(GameTestHelper helper, BlockPos pos, Item item) {
        var handler = helper.getLevel().getCapability(Capabilities.Item.BLOCK, helper.absolutePos(pos), null);
        var count = 0;
        for (int i = 0; handler != null && i < handler.size(); i++) {
            if (handler.getResource(i).is(item))
                count += handler.getAmountAsInt(i);
        }
        return count;
    }
}
