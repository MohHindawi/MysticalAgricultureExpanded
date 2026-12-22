package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.lib.ServerMachineSettings;
import com.mysticalagricultureexpanded.lib.sides.MachineSides;
import com.mysticalagricultureexpanded.lib.sides.MachineSlots;
import com.mysticalagricultureexpanded.lib.sides.RelativeSide;
import com.mysticalagricultureexpanded.lib.sides.SideConfig;
import com.mysticalagricultureexpanded.lib.sides.SideMode;
import com.mysticalagricultureexpanded.network.SetSideConfigPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * A machine's Sides panel, opened from its {@link SidesTab}: shown in the machine screen's machine half in place of
 * the machine, with the player's inventory staying below it. The machine's sides are squares in a grid, as if the
 * machine were unfolded around its front ({@link SideSquare}). Next to it are the Auto-Input and Auto-Output switches,
 * each a label written like the title with a small ON/OFF button, and a small button that puts every side back to
 * default. All of it but the title is drawn one GUI scale step smaller ({@link SmallerScale}).
 * <p>
 * While it's open the machine's slots, widgets and tooltips in the machine half are hidden: the slots by
 * {@code AbstractContainerScreenMixin}, the widgets here, and what the screen draws itself is painted over. Opening and
 * closing it builds the screen's widgets again, which brings back the machine's. Game bus.
 */
public final class SidesPanel {
    /** How long a change is shown before the server's answer, if it never comes. */
    private static final long PENDING_MILLIS = 1000;
    private static final int TITLE_COLOR = 0xFF404040;
    /** From the title to the grid. */
    private static final int TITLE_GAP = 3;
    /** Between the grid and the switches. */
    private static final int COLUMN_GAP = 10;
    /** From one square to the next; the switches and Reset, a little shorter, are in the squares' rows. */
    private static final int CELL = SideSquare.SIZE + 2;
    private static final int GRID_SIZE = CELL * 2 + SideSquare.SIZE;
    /** Where the switches' and Reset's column starts, in the panel's {@link SmallerScale}: right of the grid. */
    private static final int COLUMN_LEFT = GRID_SIZE + COLUMN_GAP;
    private static final int BUTTON_HEIGHT = 16;
    /** An ON/OFF button's width. */
    private static final int SWITCH_WIDTH = 26;
    /** At least this much between a switch's label and its button. */
    private static final int LABEL_GAP = 6;
    /** Either side of Reset's label. */
    private static final int BUTTON_TEXT_PADDING = 6;

    /** Where each side is in the grid: the front in the middle, the back in the bottom right corner. */
    private record Cell(RelativeSide side, int column, int row) { }

    private static final List<Cell> CELLS = List.of(
            new Cell(RelativeSide.TOP, 1, 0),
            new Cell(RelativeSide.LEFT, 0, 1),
            new Cell(RelativeSide.FRONT, 1, 1),
            new Cell(RelativeSide.RIGHT, 2, 1),
            new Cell(RelativeSide.BOTTOM, 1, 2),
            new Cell(RelativeSide.BACK, 2, 2)
    );

    private static final Component TITLE = Component.translatable("gui.mysticalagricultureexpanded.sides");
    private static final Component RESET = Component.translatable("gui.mysticalagricultureexpanded.sides.reset");
    private static final Component RESET_TOOLTIP = Component.translatable("gui.mysticalagricultureexpanded.sides.reset.desc");
    private static final Component AUTO_INPUT = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_input");
    private static final Component AUTO_INPUT_TOOLTIP = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_input.desc");
    private static final Component AUTO_OUTPUT = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_output");
    private static final Component AUTO_OUTPUT_TOOLTIP = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_output.desc");

    /** The panel open on the current screen, if any; only one screen is open at a time. */
    private static @Nullable SidesPanel open;

    private final AbstractContainerScreen<?> screen;
    private final BlockEntity tile;
    private final MachineSlots slots;

    /** The configuration just sent, shown until the server's copy catches up so clicks feel instant. */
    private @Nullable SideConfig pending;
    private long pendingUntil;

    private SidesPanel(AbstractContainerScreen<?> screen, BlockEntity tile, MachineSlots slots) {
        this.screen = screen;
        this.tile = tile;
        this.slots = slots;
    }

    /** Whether the panel is open on this screen. */
    public static boolean isOpenOn(Screen screen) {
        return open != null && open.screen == screen;
    }

    /** Opens the panel on this machine's screen, or closes it if it's open. */
    static void toggle(AbstractContainerScreen<?> screen, BlockEntity tile, MachineSlots slots) {
        var minecraft = Minecraft.getInstance();

        // Once the click that asked for it is done with the screen's widgets, which are built again
        minecraft.schedule(() -> {
            if (minecraft.screen != screen)
                return;

            open = isOpenOn(screen) ? null : new SidesPanel(screen, tile, slots);
            screen.resize(screen.width, screen.height);
        });
    }

    /** Whether this slot of the screen is hidden under the panel: any slot but the player's, with the panel open. */
    public static boolean hides(AbstractContainerScreen<?> screen, Slot slot) {
        return isOpenOn(screen) && !(slot.container instanceof Inventory);
    }

    /** Whether the panel is open on this screen and covers this point, in screen coordinates. */
    public static boolean covers(AbstractContainerScreen<?> screen, int mouseX, int mouseY) {
        if (!isOpenOn(screen))
            return false;

        int left = screen.getLeftPos();
        int top = screen.getTopPos();
        return mouseX >= left && mouseX < left + screen.getImageWidth() && mouseY >= top && mouseY < top + bottom(screen);
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (open != null && open.screen == event.getScreen())
            open.init(event::addListener);
    }

    /** Paints over the machine half, with what the screen drew there, before its widgets. */
    @SubscribeEvent
    public static void onScreenBackground(ScreenEvent.Render.Background event) {
        if (open == null || open.screen != event.getScreen())
            return;

        var screen = open.screen;
        int left = screen.getLeftPos();
        int top = screen.getTopPos();
        int border = MachineScreenLayout.BORDER;

        event.getGuiGraphics().fill(left + border, top + border, left + screen.getImageWidth() - border, top + bottom(screen),
                MachineScreenLayout.BACKGROUND_COLOR);
    }

    /** Puts the panel's title over the machine's, which the screen draws after its widgets, and the switches' labels. */
    @SubscribeEvent
    public static void onScreenForeground(ScreenEvent.Render.Foreground event) {
        if (open == null || open.screen != event.getScreen())
            return;

        var screen = open.screen;
        var gfx = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int left = screen.getLeftPos();
        int top = screen.getTopPos();
        int border = MachineScreenLayout.BORDER;
        int width = screen.getImageWidth();

        gfx.fill(left + border, top + border, left + width - border, top + contentTop(screen) - 1, MachineScreenLayout.BACKGROUND_COLOR);
        gfx.text(font, TITLE, left + (width - font.width(TITLE)) / 2, top + MachineScreenLayout.titleY(screen), TITLE_COLOR, false);

        if (ServerMachineSettings.hasAutoTransfer()) {
            var scale = scale(screen);
            int labelTop = (SideSquare.SIZE - font.lineHeight) / 2 + 1;
            scale.push(gfx);
            gfx.text(font, AUTO_INPUT, COLUMN_LEFT, labelTop, TITLE_COLOR, false);
            gfx.text(font, AUTO_OUTPUT, COLUMN_LEFT, labelTop + CELL, TITLE_COLOR, false);
            scale.pop(gfx);
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        if (open != null && open.screen == event.getScreen())
            open = null;
    }

    /** Hides the machine's widgets in the machine half and adds the panel's, each time the screen's widgets are built. */
    private void init(Consumer<GuiEventListener> add) {
        int left = this.screen.getLeftPos();
        int top = this.screen.getTopPos();
        int bottom = top + bottom(this.screen);

        for (var child : this.screen.children()) {
            if (child instanceof AbstractWidget widget && !(child instanceof MachineTab)
                    && widget.getRight() > left && widget.getX() < left + this.screen.getImageWidth()
                    && widget.getBottom() > top && widget.getY() < bottom)
                widget.visible = false;
        }

        this.widgets().forEach(add);
    }

    /** The panel's widgets, in its {@link SmallerScale}: the grid at its top left, the switches and Reset right of it. */
    private List<AbstractWidget> widgets() {
        var scale = scale(this.screen);
        var widgets = new ArrayList<AbstractWidget>();

        var sides = new SideSquare.Sides() {
            @Override
            public SideMode mode(RelativeSide side) {
                return SidesPanel.this.config().mode(side);
            }

            @Override
            public void cycle(RelativeSide side, boolean back) {
                SidesPanel.this.change(config -> {
                    var mode = config.mode(side);
                    return config.withMode(side, back ? mode.previous(SidesPanel.this.slots) : mode.next(SidesPanel.this.slots));
                });
            }
        };

        for (var cell : CELLS)
            widgets.add(new SideSquare(scale, cell.column() * CELL, cell.row() * CELL, this.tile, cell.side(), sides));

        // The switches' labels are drawn with the title; their buttons and Reset sit at the column's right
        int right = COLUMN_LEFT + columnWidth();
        int buttonTop = (SideSquare.SIZE - BUTTON_HEIGHT) / 2;

        if (ServerMachineSettings.hasAutoTransfer()) {
            widgets.add(PanelButton.onOff(scale, right - SWITCH_WIDTH, buttonTop, SWITCH_WIDTH, BUTTON_HEIGHT, AUTO_INPUT,
                    AUTO_INPUT_TOOLTIP, () -> this.config().autoInput(), value -> this.change(current -> current.withAutoInput(value))));
            widgets.add(PanelButton.onOff(scale, right - SWITCH_WIDTH, buttonTop + CELL, SWITCH_WIDTH, BUTTON_HEIGHT, AUTO_OUTPUT,
                    AUTO_OUTPUT_TOOLTIP, () -> this.config().autoOutput(), value -> this.change(current -> current.withAutoOutput(value))));
            buttonTop += CELL * 2;
        }

        int resetWidth = resetWidth();
        widgets.add(PanelButton.action(scale, right - resetWidth, buttonTop, resetWidth, BUTTON_HEIGHT, RESET, RESET_TOOLTIP,
                () -> this.change(current -> SideConfig.DEFAULT.withAutoInput(current.autoInput()).withAutoOutput(current.autoOutput()))));

        return widgets;
    }

    /** The machine's configuration as the player last set it, or as the server has it. */
    private SideConfig config() {
        if (this.pending != null) {
            if (this.pending.equals(MachineSides.config(this.tile)) || System.currentTimeMillis() > this.pendingUntil)
                this.pending = null;
            else
                return this.pending;
        }

        return MachineSides.config(this.tile);
    }

    private void change(UnaryOperator<SideConfig> change) {
        var config = change.apply(this.config());

        this.pending = config;
        this.pendingUntil = System.currentTimeMillis() + PENDING_MILLIS;
        ClientPacketDistributor.sendToServer(new SetSideConfigPayload(this.tile.getBlockPos(), config));
    }

    /** Where the panel ends, relative to the screen: the machine half's bottom. */
    private static int bottom(AbstractContainerScreen<?> screen) {
        return MachineScreenLayout.machineHalfBottom(screen.getImageHeight());
    }

    /** Where the title ends and the grid's room starts, relative to the screen. */
    private static int contentTop(AbstractContainerScreen<?> screen) {
        return MachineScreenLayout.titleY(screen) + Minecraft.getInstance().font.lineHeight + TITLE_GAP;
    }

    /**
     * Where the grid, the switches and Reset are drawn, one GUI scale step smaller than the screen: in the middle of the
     * room under the title.
     */
    private static SmallerScale scale(AbstractContainerScreen<?> screen) {
        float factor = SmallerScale.currentFactor();
        int width = Math.round((COLUMN_LEFT + columnWidth()) * factor);
        int height = Math.round(GRID_SIZE * factor);
        int top = contentTop(screen);
        int room = bottom(screen) - MachineScreenLayout.BORDER - top;

        return new SmallerScale(screen.getLeftPos() + (screen.getImageWidth() - width) / 2,
                screen.getTopPos() + top + Math.max(0, (room - height) / 2), factor);
    }

    /** The width of the switches' and Reset's column: the longer label, its gap and its switch, or Reset. */
    private static int columnWidth() {
        if (!ServerMachineSettings.hasAutoTransfer())
            return resetWidth();

        var font = Minecraft.getInstance().font;
        int labels = Math.max(font.width(AUTO_INPUT), font.width(AUTO_OUTPUT));
        return Math.max(resetWidth(), labels + LABEL_GAP + SWITCH_WIDTH);
    }

    private static int resetWidth() {
        return Minecraft.getInstance().font.width(RESET) + BUTTON_TEXT_PADDING * 2;
    }
}
