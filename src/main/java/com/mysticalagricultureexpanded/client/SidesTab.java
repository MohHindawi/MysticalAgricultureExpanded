package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.lib.ServerMachineSettings;
import com.mysticalagricultureexpanded.lib.sides.SidedMachines;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/** The Sides tab of a machine's screen, which opens its {@link SidesScreen} and, on that screen, goes back. */
public final class SidesTab extends MachineTab {
    private static final Component TITLE = Component.translatable("gui.mysticalagricultureexpanded.sides");
    private static final Component DESCRIPTION = Component.translatable("gui.mysticalagricultureexpanded.sides.desc")
            .withStyle(ChatFormatting.GRAY);

    private final BlockEntity tile;

    SidesTab(int x, int y, BlockEntity tile) {
        super(x, y, TITLE);
        this.tile = tile;
    }

    /** Whether this machine's screen gets the tab: the machine has sides to configure and the server allows it. */
    static boolean appliesTo(BlockEntity tile) {
        return ServerMachineSettings.hasSideConfiguration() && SidedMachines.slotsOf(tile) != null;
    }

    @Override
    protected boolean isOn() {
        return Minecraft.getInstance().screen instanceof SidesScreen;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        var minecraft = Minecraft.getInstance();
        var slots = SidedMachines.slotsOf(this.tile);

        if (minecraft.screen instanceof SidesScreen screen)
            screen.onClose();
        else if (minecraft.screen instanceof AbstractContainerScreen<?> parent && slots != null)
            minecraft.setScreen(new SidesScreen(parent, this.tile, slots));
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(Items.HOPPER);
    }

    @Override
    protected List<Component> tooltip() {
        return List.of(TITLE, DESCRIPTION);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, TITLE);
        output.add(NarratedElementType.USAGE, DESCRIPTION);
    }
}
