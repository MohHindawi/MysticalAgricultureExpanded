package com.mysticalagricultureexpanded.menu;

import com.blakebr0.cucumber.container.BaseContainerMenu;
import com.blakebr0.cucumber.inventory.CItemStacksHandler;
import com.blakebr0.mysticalagriculture.api.tinkering.IAugmentProvider;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.container.slot.AugmentSlot;
import com.blakebr0.mysticalagriculture.container.slot.TinkerableSlot;
import com.mysticalagricultureexpanded.block.entity.AugmentingTableBlockEntity;
import com.mysticalagricultureexpanded.init.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import static com.mysticalagricultureexpanded.block.entity.AugmentingTableBlockEntity.AUGMENT_SLOTS;
import static com.mysticalagricultureexpanded.block.entity.AugmentingTableBlockEntity.EQUIPMENT;
import static com.mysticalagricultureexpanded.block.entity.AugmentingTableBlockEntity.FIRST_AUGMENT;
import static com.mysticalagricultureexpanded.block.entity.AugmentingTableBlockEntity.SIZE;

/**
 * The Augmenting Table's menu: MA's Tinkering Table without the elemental essence slots. Putting equipment in fills the
 * augment slots with copies of its augments; putting an augment in a slot puts it on the equipment, and taking it out
 * takes it off. Taking the equipment out empties the augment slots, as its augments go with it.
 */
public class AugmentingTableMenu extends BaseContainerMenu {
    /** Where the slots are, as the item's top left on the screen. */
    public static final int EQUIPMENT_X = 77;
    public static final int EQUIPMENT_Y = 20;
    public static final int AUGMENT_X = 77;
    public static final int FIRST_AUGMENT_Y = 47;
    public static final int AUGMENT_SPACING = 26;
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 111;
    public static final int HOTBAR_Y = 169;

    private static final int FIRST_PLAYER_SLOT = SIZE;
    private static final int PLAYER_SLOTS = 36;

    private final CItemStacksHandler inventory;

    public AugmentingTableMenu(int id, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(id, playerInventory, AugmentingTableBlockEntity.createInventory(null), buffer.readBlockPos());
    }

    public AugmentingTableMenu(int id, Inventory playerInventory, CItemStacksHandler inventory, BlockPos pos) {
        super(ModMenuTypes.AUGMENTING_TABLE.get(), id, pos);
        this.inventory = inventory;

        this.addSlot(new TinkerableSlot(this, inventory, EQUIPMENT, EQUIPMENT_X, EQUIPMENT_Y));
        for (int i = 0; i < AUGMENT_SLOTS; i++)
            this.addSlot(new AugmentSlot(this, inventory, FIRST_AUGMENT + i, AUGMENT_X, FIRST_AUGMENT_Y + i * AUGMENT_SPACING, i));

        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, INVENTORY_X + column * 18, INVENTORY_Y + row * 18));
        for (int column = 0; column < 9; column++)
            this.addSlot(new Slot(playerInventory, column, INVENTORY_X + column * 18, HOTBAR_Y));
    }

    /** Puts each augment in the augment slots on the equipment, and takes off those taken out, as MA's table does. */
    @Override
    public void slotsChanged(@Nullable Container container) {
        var equipment = this.inventory.getResource(EQUIPMENT);

        if (!equipment.isEmpty()) {
            for (int i = 0; i < AUGMENT_SLOTS; i++) {
                var stack = this.inventory.getResource(FIRST_AUGMENT + i);
                var onEquipment = AugmentUtils.getAugment(equipment, i);

                if (!stack.isEmpty() && stack.getItem() instanceof IAugmentProvider provider) {
                    var augment = provider.getAugment();
                    if (augment != onEquipment)
                        this.inventory.set(EQUIPMENT, AugmentUtils.addAugment(equipment, augment, i), 1);
                } else if (onEquipment != null) {
                    this.inventory.set(EQUIPMENT, AugmentUtils.removeAugment(equipment, i), 1);
                }
                equipment = this.inventory.getResource(EQUIPMENT);
            }
        }

        super.slotsChanged(container);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        var slot = this.slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;

        var stack = slot.getItem();
        var moved = stack.copy();
        int playerEnd = FIRST_PLAYER_SLOT + PLAYER_SLOTS;

        if (index < FIRST_PLAYER_SLOT) {
            if (!this.moveItemStackTo(stack, FIRST_PLAYER_SLOT, playerEnd, true))
                return ItemStack.EMPTY;
            if (index == EQUIPMENT)
                slot.onQuickCraft(stack, moved);
        } else if (!this.moveItemStackTo(stack, EQUIPMENT, FIRST_PLAYER_SLOT, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty())
            slot.set(ItemStack.EMPTY);
        else
            slot.setChanged();

        if (stack.getCount() == moved.getCount())
            return ItemStack.EMPTY;

        slot.onTake(player, stack);
        return moved;
    }
}
