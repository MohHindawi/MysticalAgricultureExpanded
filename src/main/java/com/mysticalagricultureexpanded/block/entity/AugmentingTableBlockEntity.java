package com.mysticalagricultureexpanded.block.entity;

import com.blakebr0.cucumber.inventory.CItemStacksHandler;
import com.blakebr0.cucumber.inventory.OnContentsChangedFunction;
import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.blakebr0.mysticalagriculture.api.tinkering.IAugmentProvider;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.mysticalagricultureexpanded.init.ModBlockEntities;
import com.mysticalagricultureexpanded.menu.AugmentingTableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The Augmenting Table's inventory: the equipment in slot {@link #EQUIPMENT}, and its two augment slots. The augment
 * slots mirror the augments on the equipment (see {@link AugmentingTableMenu}), so only the equipment is dropped when
 * the table is broken: the augments go with it, on it.
 */
public class AugmentingTableBlockEntity extends BaseInventoryTileEntity implements MenuProvider {
    public static final int EQUIPMENT = 0;
    public static final int FIRST_AUGMENT = 1;
    public static final int AUGMENT_SLOTS = 2;
    public static final int SIZE = FIRST_AUGMENT + AUGMENT_SLOTS;

    private final CItemStacksHandler inventory;

    public AugmentingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUGMENTING_TABLE.get(), pos, state);
        this.inventory = createInventory((_, _) -> this.setChangedAndDispatch());
    }

    @Override
    public CItemStacksHandler getInventory() {
        return this.inventory;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.mysticalagricultureexpanded.augmenting_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player player) {
        return new AugmentingTableMenu(windowId, playerInventory, this.inventory, this.getBlockPos());
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null) {
            var equipment = this.inventory.getStacks().get(EQUIPMENT);
            Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), equipment.copy());
        }
    }

    /** The table's inventory, as the server keeps it ({@code onChanged} set) or as a client's menu shows it (null). */
    public static CItemStacksHandler createInventory(@Nullable OnContentsChangedFunction onChanged) {
        return CItemStacksHandler.create(SIZE, onChanged, builder -> {
            builder.setDefaultSlotLimit(1);
            builder.setCanInsert((slot, stack) -> slot == EQUIPMENT ? takesEquipment(stack.getItem()) : takesAugment(stack.getItem()));
        });
    }

    /** Whether the table takes this item as its equipment: anything with an augment slot. */
    public static boolean takesEquipment(Item item) {
        return item instanceof ITinkerable tinkerable && tinkerable.getAugmentSlots() > 0;
    }

    /** Whether the table takes this item in an augment slot: an augment. */
    public static boolean takesAugment(Item item) {
        return item instanceof IAugmentProvider;
    }

    /** The equipment in the table, or empty. */
    public ItemStack getEquipment() {
        return this.inventory.getStacks().get(EQUIPMENT);
    }
}
