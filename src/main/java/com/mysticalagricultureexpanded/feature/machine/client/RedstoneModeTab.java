package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.MachineAttachments;
import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.feature.machine.redstone.RedstoneMachines;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.network.SetRedstoneModePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The redstone mode tab of a machine's screen, under full redstone control. Left-click (or Enter/Space) picks the next
 * mode, right-click or Shift the previous one.
 */
public final class RedstoneModeTab extends MachineTab {
    /** How long a picked mode is shown before the server's answer, if it never comes. */
    private static final long PENDING_MILLIS = 1000;

    private static final Component TITLE = Component.translatable("gui.mysticalagricultureexpanded.redstone_mode");
    private static final Component HINT = Component.translatable("gui.mysticalagricultureexpanded.redstone_mode.hint")
            .withStyle(ChatFormatting.DARK_GRAY);

    private final BlockEntity tile;
    /** The mode just picked, shown until the server's copy catches up so the click feels instant. */
    private @Nullable RedstoneMode pending;
    private long pendingUntil;

    RedstoneModeTab(int x, int y, BlockEntity tile) {
        super(x, y, TITLE);
        this.tile = tile;
    }

    /** Whether this machine's screen gets the tab: it's a redstone machine's and the server has full control. */
    static boolean appliesTo(BlockEntity tile) {
        return ServerMachineSettings.hasFullRedstoneControl() && RedstoneMachines.byTile(tile) != null;
    }

    private RedstoneMode mode() {
        if (this.pending != null) {
            var synced = this.syncedMode();

            if (synced == this.pending || System.currentTimeMillis() > this.pendingUntil)
                this.pending = null;
            else
                return this.pending;
        }

        return this.syncedMode();
    }

    private RedstoneMode syncedMode() {
        var mode = this.tile.getExistingDataOrNull(MachineAttachments.REDSTONE_MODE);
        return mode != null ? mode : ServerMachineSettings.defaultRedstoneMode();
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return buttonInfo.button() == 0 || buttonInfo.button() == 1;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        var back = input.hasShiftDown() || input instanceof MouseButtonEvent event && event.button() == 1;
        var mode = back ? this.mode().previous() : this.mode().next();

        this.pending = mode;
        this.pendingUntil = System.currentTimeMillis() + PENDING_MILLIS;
        ClientPacketDistributor.sendToServer(new SetRedstoneModePayload(this.tile.getBlockPos(), mode));
    }

    @Override
    protected ItemStack icon() {
        return new ItemStack(switch (this.mode()) {
            case IGNORE -> Items.GUNPOWDER;
            case PAUSE_WHEN_POWERED -> Items.REDSTONE_TORCH;
            case RUN_WHEN_POWERED -> Items.REDSTONE;
            case PULSE -> Items.REPEATER;
            case OFF -> Items.BARRIER;
        });
    }

    @Override
    protected List<Component> tooltip() {
        var mode = this.mode();
        return List.of(
                TITLE.copy().append(": ").append(mode.displayName().copy().withStyle(ChatFormatting.RED)),
                mode.description().copy().withStyle(ChatFormatting.GRAY),
                HINT
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        var mode = this.mode();
        output.add(NarratedElementType.TITLE, TITLE.copy().append(": ").append(mode.displayName()));
        output.add(NarratedElementType.USAGE, mode.description());
    }
}
