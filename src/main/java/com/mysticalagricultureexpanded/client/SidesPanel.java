package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.lib.ServerMachineSettings;
import com.mysticalagricultureexpanded.lib.sides.MachineSides;
import com.mysticalagricultureexpanded.lib.sides.MachineSlots;
import com.mysticalagricultureexpanded.lib.sides.RelativeSide;
import com.mysticalagricultureexpanded.lib.sides.SideConfig;
import com.mysticalagricultureexpanded.lib.sides.SideMode;
import com.mysticalagricultureexpanded.network.SetSideConfigPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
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
 * default.
 * <p>
 * While it's open the machine's slots, widgets and tooltips in the machine half are hidden: the slots by
 * {@code AbstractContainerScreenMixin}, the widgets here, and what the screen draws itself is painted over. Opening and
 * closing it builds the screen's widgets again, which brings back the machine's. Game bus.
 */
public final class SidesPanel {
    /** How long a change is shown before the server's answer, if it never comes. */
    private static final long PENDING_MILLIS = 1000;
    private static final int TITLE_COLOR = 0xFF404040;
    /** From the screen's sides to the grid and the buttons. */
    private static final int PADDING = 8;
    /** From the title to the grid. */
    private static final int TITLE_GAP = 3;
    /** Between the grid and the switches. */
    private static final int COLUMN_GAP = 10;
    /** From one square to the next; the switches and Reset, a little shorter, are in the squares' rows. */
    private static final int CELL = SideSquare.SIZE + 2;
    private static final int GRID_SIZE = CELL * 2 + SideSquare.SIZE;
    private static final int BUTTON_HEIGHT = 16;
    /** An ON/OFF button's width. */
    private static final int SWITCH_WIDTH = 26;
    /** Either side of Reset's label. */
    private static final int BUTTON_TEXT_PADDING = 6;
    /** How big the switches' labels are next to the title, so they read as part of the panel rather than headings. */
    private static final float LABEL_SCALE = 0.8F;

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
            int labelLeft = left + columnLeft();
            int rowTop = top + gridTop(screen);
            label(gfx, AUTO_INPUT, labelLeft, rowTop);
            label(gfx, AUTO_OUTPUT, labelLeft, rowTop + CELL);
        }
    }

    /** A switch's label, a little smaller than the title, in the middle of the row starting at {@code rowTop}. */
    private static void label(GuiGraphicsExtractor gfx, Component text, int x, int rowTop) {
        var font = Minecraft.getInstance().font;
        // The letters, without the line's gap under them, centred in the row
        float textHeight = (font.lineHeight - 1) * LABEL_SCALE;

        gfx.pose().pushMatrix();
        gfx.pose().translate(x, rowTop + (SideSquare.SIZE - textHeight) / 2);
        gfx.pose().scale(LABEL_SCALE);
        gfx.text(font, text, 0, 0, TITLE_COLOR, false);
        gfx.pose().popMatrix();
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

        this.widgets(left, top).forEach(add);
    }

    private List<AbstractWidget> widgets(int left, int top) {
        int gridTop = top + gridTop(this.screen);
        int gridLeft = left + PADDING;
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
            widgets.add(new SideSquare(gridLeft + cell.column() * CELL, gridTop + cell.row() * CELL, this.tile, cell.side(), sides));

        // The switches' labels are drawn with the title; their buttons and Reset sit at the screen's right
        int right = left + this.screen.getImageWidth() - PADDING;
        int buttonTop = gridTop + (SideSquare.SIZE - BUTTON_HEIGHT) / 2;
        var config = this.config();

        if (ServerMachineSettings.hasAutoTransfer()) {
            widgets.add(CycleButton.onOffBuilder(config.autoInput())
                    .displayOnlyValue()
                    .withTooltip(_ -> Tooltip.create(AUTO_INPUT_TOOLTIP))
                    .create(right - SWITCH_WIDTH, buttonTop, SWITCH_WIDTH, BUTTON_HEIGHT, AUTO_INPUT,
                            (_, value) -> this.change(current -> current.withAutoInput(value))));
            widgets.add(CycleButton.onOffBuilder(config.autoOutput())
                    .displayOnlyValue()
                    .withTooltip(_ -> Tooltip.create(AUTO_OUTPUT_TOOLTIP))
                    .create(right - SWITCH_WIDTH, buttonTop + CELL, SWITCH_WIDTH, BUTTON_HEIGHT, AUTO_OUTPUT,
                            (_, value) -> this.change(current -> current.withAutoOutput(value))));
            buttonTop += CELL * 2;
        }

        int resetWidth = Minecraft.getInstance().font.width(RESET) + BUTTON_TEXT_PADDING * 2;
        widgets.add(Button.builder(RESET, _ -> this.change(current -> SideConfig.DEFAULT
                        .withAutoInput(current.autoInput()).withAutoOutput(current.autoOutput())))
                .bounds(right - resetWidth, buttonTop, resetWidth, BUTTON_HEIGHT)
                .tooltip(Tooltip.create(RESET_TOOLTIP))
                .build());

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

    /** Where the switches' labels start, relative to the screen: right of the grid. */
    private static int columnLeft() {
        return PADDING + GRID_SIZE + COLUMN_GAP;
    }

    /** The grid's top, relative to the screen: in the middle of the room under the title. */
    private static int gridTop(AbstractContainerScreen<?> screen) {
        int top = contentTop(screen);
        int room = bottom(screen) - MachineScreenLayout.BORDER - top;
        return top + Math.max(0, (room - GRID_SIZE) / 2);
    }
}
