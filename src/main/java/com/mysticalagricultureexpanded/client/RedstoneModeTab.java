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
 * The redstone mode tab on top of a machine's screen, under full redstone control, drawn with the creative inventory's
 * tab sprites but square (the screen's top edge making its bottom border) and without their rise: it sits behind the
 * screen's top edge and comes forward over it while the mouse is over it (or it has keyboard focus), with its top edge
 * staying put, so a click doesn't leave it highlighted. The screen moves down to make room for it when the window has
 * the room. The icon is an item. Left-click (or Enter/Space) picks the next mode, right-click or Shift the previous one.
 */
public final class RedstoneModeTab extends AbstractButton {
    private static final Identifier SPRITE = Identifier.withDefaultNamespace("container/creative_inventory/tab_top_unselected_7");
    private static final Identifier SPRITE_HIGHLIGHTED = Identifier.withDefaultNamespace("container/creative_inventory/tab_top_selected_7");
    private static final int WIDTH = 26;
    private static final int SPRITE_HEIGHT = 32;
    /** Rows of the tab above the screen; with the screen's 3-row top edge under them it's as tall as it's wide. */
    private static final int HEIGHT = WIDTH - 3;
    /** Rows over the screen's top edge when highlighted. */
    private static final int OVERLAP = 4;
    /** Empty rows at the top of the unhighlighted sprite, which make vanilla's highlighted tab rise; left out. */
    private static final int SPRITE_TOP = 2;
    /** The highlighted sprite is drawn without these rows of its plain middle, starting this many rows from its top. */
    private static final int CUT_ROWS = SPRITE_HEIGHT - OVERLAP - HEIGHT;
    private static final int CUT_FROM = 12;
    /** 2 pixels inside the tab's 3-pixel border on the top and sides, and 2 above the screen's top edge. */
    private static final int ICON_X = 5;
    private static final int ICON_Y = 5;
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
        super(x, y, WIDTH, HEIGHT, TITLE);
        this.tile = tile;
    }

    /** Whether this screen gets a tab: it's a redstone machine's and the server has full control. */
    public static boolean appliesTo(AbstractContainerScreen<?> screen) {
        return machineOf(screen) != null;
    }

    /**
     * Where the top of a screen with a tab goes: the tab and the screen centred together, as far as the window lets
     * the screen move down without going past its bottom.
     *
     * @param windowHeight the window's height, in GUI pixels
     * @param imageHeight  the screen's height
     * @param topPos       where vanilla puts it, centred on its own
     */
    public static int topPosWithRoom(int windowHeight, int imageHeight, int topPos) {
        int room = windowHeight - imageHeight;
        return room > 0 ? Math.max(topPos, Math.min((room + HEIGHT) / 2, room)) : topPos;
    }

    /** The tab for this screen, or {@code null} if it doesn't get one ({@link #appliesTo}). */
    public static @Nullable RedstoneModeTab forScreen(AbstractContainerScreen<?> screen) {
        var tile = machineOf(screen);
        if (tile == null)
            return null;

        // Right-aligned like the creative inventory's last tab; the button ends at the screen, so clicks on the screen
        // still go to it
        var x = screen.getLeftPos() + screen.getImageWidth() - WIDTH;
        return new RedstoneModeTab(x, screen.getTopPos() - HEIGHT, tile);
    }

    private static @Nullable BlockEntity machineOf(AbstractContainerScreen<?> screen) {
        if (!ServerRedstoneSettings.hasFullControl() || !(screen.getMenu() instanceof BaseContainerMenu menu))
            return null;

        var level = Minecraft.getInstance().level;
        var tile = level == null ? null : level.getBlockEntity(menu.getBlockPos());
        return tile != null && RedstoneMachines.byTile(tile) != null ? tile : null;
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
        int x = this.getX();
        int y = this.getY();
        var mode = this.mode();

        // Highlighted it comes over the screen's top edge; otherwise only the rows above the screen show, as if the rest
        // were behind it
        if (this.isHighlighted()) {
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE_HIGHLIGHTED, WIDTH, SPRITE_HEIGHT, 0, 0, x, y, WIDTH, CUT_FROM);
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE_HIGHLIGHTED, WIDTH, SPRITE_HEIGHT, 0, CUT_FROM + CUT_ROWS,
                    x, y + CUT_FROM, WIDTH, HEIGHT + OVERLAP - CUT_FROM);
        } else {
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE, WIDTH, SPRITE_HEIGHT, 0, SPRITE_TOP, x, y, WIDTH, HEIGHT);
        }

        gfx.fakeItem(icon(mode), x + ICON_X, y + ICON_Y);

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

    /** Hovered, or focused by keyboard; focus left over from a click doesn't count. */
    private boolean isHighlighted() {
        return this.isHovered() || this.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard();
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
            case PULSE -> Items.REPEATER;
            case OFF -> Items.BARRIER;
        });
    }
}
