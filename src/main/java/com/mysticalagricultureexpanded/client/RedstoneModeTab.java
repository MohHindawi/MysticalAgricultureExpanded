package com.mysticalagricultureexpanded.client;

import com.blakebr0.cucumber.container.BaseContainerMenu;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.init.ModAttachmentTypes;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMachines;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMode;
import com.mysticalagricultureexpanded.lib.redstone.ServerRedstoneSettings;
import com.mysticalagricultureexpanded.network.SetRedstoneModePayload;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * The redstone mode tab on the right edge of a machine's screen, under full redstone control. It's drawn in MA's
 * (vanilla's) panel style and joins the screen's border; the icon is an item, and hovering it highlights it the way a
 * slot is highlighted. Left-click (or Enter/Space) picks the next mode, right-click or Shift the previous one.
 */
public final class RedstoneModeTab extends AbstractButton {
    private static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/gui/redstone_tab.png");
    private static final Identifier HIGHLIGHT_BACK = Identifier.withDefaultNamespace("container/slot_highlight_back");
    private static final Identifier HIGHLIGHT_FRONT = Identifier.withDefaultNamespace("container/slot_highlight_front");
    private static final int SIZE = 24;
    private static final int TEXTURE_SIZE = 32;
    /** Columns of the tab drawn over the screen's right border, so it joins the panel. */
    private static final int OVERLAP = 3;
    /** Rows between the top of the screen and the tab, so it sits next to the screen's first row of slots. */
    private static final int TOP = 4;
    private static final int ICON_OFFSET = 4;
    /** How long a picked mode is shown before the server's answer, if it never comes. */
    private static final long PENDING_MILLIS = 1000;

    private static final Component TITLE = Component.translatable("gui.mysticalagricultureexpanded.redstone_mode");
    private static final Component HINT = Component.translatable("gui.mysticalagricultureexpanded.redstone_mode.hint")
            .withStyle(ChatFormatting.DARK_GRAY);

    private final BlockEntity tile;
    /** The mode just picked, shown until the server's copy catches up so the click feels instant. */
    private @Nullable RedstoneMode pending;
    private long pendingUntil;

    private RedstoneModeTab(int x, int y, BlockEntity tile) {
        super(x, y, SIZE - OVERLAP, SIZE, TITLE);
        this.tile = tile;
    }

    /** The tab for this screen, or {@code null} if it isn't a redstone machine's or the server has no full control. */
    public static @Nullable RedstoneModeTab forScreen(AbstractContainerScreen<?> screen) {
        if (!ServerRedstoneSettings.hasFullControl() || !(screen.getMenu() instanceof BaseContainerMenu menu))
            return null;

        var level = Minecraft.getInstance().level;
        var tile = level == null ? null : level.getBlockEntity(menu.getBlockPos());

        if (tile == null || RedstoneMachines.byTile(tile) == null)
            return null;

        // The button starts after the overlap: clicks on the screen's own border still go to the screen
        return new RedstoneModeTab(screen.getLeftPos() + screen.getImageWidth(), screen.getTopPos() + TOP, tile);
    }

    /** The area the tab covers, for JEI to keep its overlays out of. */
    public Rect2i area() {
        return new Rect2i(this.getX(), this.getY(), this.getWidth(), this.getHeight());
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
        var mode = this.tile.getExistingDataOrNull(ModAttachmentTypes.REDSTONE_MODE);
        return mode != null ? mode : ServerRedstoneSettings.defaultMode();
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
    protected void extractContents(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        int x = this.getX() - OVERLAP;
        int y = this.getY();
        int iconX = x + ICON_OFFSET;
        int iconY = y + ICON_OFFSET;
        var mode = this.mode();
        var highlighted = this.isHoveredOrFocused();

        gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, SIZE, SIZE, TEXTURE_SIZE, TEXTURE_SIZE);

        if (highlighted)
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, HIGHLIGHT_BACK, iconX - 4, iconY - 4, 24, 24);

        gfx.fakeItem(icon(mode), iconX, iconY);

        if (highlighted)
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, HIGHLIGHT_FRONT, iconX - 4, iconY - 4, 24, 24);

        if (this.isHovered()) {
            var font = Minecraft.getInstance().font;
            var lines = List.of(
                    TITLE.copy().append(": ").append(mode.displayName().copy().withStyle(ChatFormatting.RED)),
                    mode.description().copy().withStyle(ChatFormatting.GRAY),
                    HINT
            );
            gfx.setTooltipForNextFrame(font, lines, Optional.empty(), mouseX, mouseY);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        var mode = this.mode();
        output.add(NarratedElementType.TITLE, TITLE.copy().append(": ").append(mode.displayName()));
        output.add(NarratedElementType.USAGE, mode.description());
    }

    private static ItemStack icon(RedstoneMode mode) {
        return new ItemStack(switch (mode) {
            case IGNORE -> Items.GUNPOWDER;
            case PAUSE_WHEN_POWERED -> Items.REDSTONE_TORCH;
            case RUN_WHEN_POWERED -> Items.REDSTONE;
            case OFF -> Items.BARRIER;
        });
    }
}
