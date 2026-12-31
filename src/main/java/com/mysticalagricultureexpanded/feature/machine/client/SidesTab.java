package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.feature.machine.sides.SidedMachines;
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

/** The Sides tab of a machine's screen, which opens and closes its {@link SidesPanel}. */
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
        return SidesPanel.isOpenOn(Minecraft.getInstance().screen);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        var slots = SidedMachines.slotsOf(this.tile);
        if (Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen && slots != null)
            SidesPanel.toggle(screen, this.tile, slots);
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
