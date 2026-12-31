package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaMachines;
import com.mysticalagricultureexpanded.feature.machine.network.WatchWorkingAreaPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.List;

/**
 * The Show Working Area tab of a machine that works on the blocks around it. Clicking it turns the machine's area in
 * the world ({@link WorkingAreaRenderer}) on or off for this player; it stays on after the screen is closed.
 */
public final class WorkingAreaTab extends MachineTab {
    private static final Component TITLE = Component.translatable("gui.mysticalagricultureexpanded.working_area");
    private static final Component ON = Component.translatable("gui.mysticalagricultureexpanded.working_area.on");
    private static final Component OFF = Component.translatable("gui.mysticalagricultureexpanded.working_area.off");
    private static final Component DESCRIPTION = Component.translatable("gui.mysticalagricultureexpanded.working_area.desc")
            .withStyle(ChatFormatting.GRAY);
    private static final Component NEXT = Component.translatable("gui.mysticalagricultureexpanded.working_area.next")
            .withStyle(ChatFormatting.GRAY);

    private final BlockEntity tile;
    /** Whether the machine goes through its area in order, so the next block is shown in green. */
    private final boolean showsNext;

    WorkingAreaTab(int x, int y, BlockEntity tile) {
        super(x, y, TITLE);
        this.tile = tile;
        this.showsNext = WorkingAreaMachines.showsNext(tile);
    }

    /** Whether this machine's screen gets the tab: the machine works on blocks around it and the server allows it. */
    static boolean appliesTo(BlockEntity tile) {
        return ServerMachineSettings.showsWorkingArea() && WorkingAreaMachines.has(tile);
    }

    @Override
    protected boolean isOn() {
        return WatchedWorkingAreas.isWatching(this.tile.getBlockPos());
    }

    @Override
    public void onPress(InputWithModifiers input) {
        var pos = this.tile.getBlockPos();
        var watch = !this.isOn();

        if (watch)
            WatchedWorkingAreas.start(pos);
        else
            WatchedWorkingAreas.stop(pos);

        ClientPacketDistributor.sendToServer(new WatchWorkingAreaPayload(pos, watch));
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(this.isOn() ? Items.ENDER_EYE : Items.SPYGLASS);
    }

    @Override
    protected List<Component> tooltip() {
        var state = this.isOn() ? ON.copy().withStyle(ChatFormatting.GREEN) : OFF.copy().withStyle(ChatFormatting.RED);
        var title = TITLE.copy().append(": ").append(state);
        return this.showsNext ? List.of(title, DESCRIPTION, NEXT) : List.of(title, DESCRIPTION);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, TITLE.copy().append(": ").append(this.isOn() ? ON : OFF));
        output.add(NarratedElementType.USAGE, DESCRIPTION);
    }
}
