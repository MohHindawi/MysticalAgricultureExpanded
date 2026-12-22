package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.init.ModAttachmentTypes;
import com.mysticalagricultureexpanded.lib.ServerMachineSettings;
import com.mysticalagricultureexpanded.lib.sides.MachineSlots;
import com.mysticalagricultureexpanded.lib.sides.RelativeSide;
import com.mysticalagricultureexpanded.lib.sides.SideConfig;
import com.mysticalagricultureexpanded.lib.sides.SideMode;
import com.mysticalagricultureexpanded.network.SetSideConfigPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

/**
 * A machine's Sides screen, opened from its {@link SidesTab}: the machine in 3D ({@link MachineCubeView}) to pick what
 * each side lets in and out, the Auto-Input and Auto-Output switches, and a button to put every side back to default.
 * <p>
 * It takes the machine screen's place and size, with the same tabs on top, while the machine's menu stays open; Esc,
 * the inventory key or the Sides tab go back to it.
 */
final class SidesScreen extends Screen {
    /** How long a change is shown before the server's answer, if it never comes. */
    private static final long PENDING_MILLIS = 1000;
    private static final int PADDING = 8;
    private static final int TITLE_Y = 6;
    private static final int TITLE_COLOR = 0xFF404040;
    private static final int RESET_WIDTH = 50;
    private static final int RESET_HEIGHT = 14;
    private static final int VIEW_TOP = 22;
    private static final int SWITCH_HEIGHT = 16;
    private static final int SWITCH_SPACING = 2;

    private static final int PANEL_COLOR = 0xFFC6C6C6;
    private static final int BORDER_COLOR = 0xFF000000;
    private static final int LIGHT_EDGE = 0xFFFFFFFF;
    private static final int DARK_EDGE = 0xFF555555;
    private static final int WELL_COLOR = 0xFF8B8B8B;
    private static final int WELL_DARK_EDGE = 0xFF373737;

    private static final Component TITLE = Component.translatable("gui.mysticalagricultureexpanded.sides");
    private static final Component RESET = Component.translatable("gui.mysticalagricultureexpanded.sides.reset");
    private static final Component RESET_TOOLTIP = Component.translatable("gui.mysticalagricultureexpanded.sides.reset.desc");
    private static final Component AUTO_INPUT = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_input");
    private static final Component AUTO_INPUT_TOOLTIP = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_input.desc");
    private static final Component AUTO_OUTPUT = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_output");
    private static final Component AUTO_OUTPUT_TOOLTIP = Component.translatable("gui.mysticalagricultureexpanded.sides.auto_output.desc");

    private final AbstractContainerScreen<?> parent;
    private final BlockEntity tile;
    private final MachineSlots slots;

    /** The configuration just sent, shown until the server's copy catches up so clicks feel instant. */
    private @Nullable SideConfig pending;
    private long pendingUntil;

    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int viewBottom;

    SidesScreen(AbstractContainerScreen<?> parent, BlockEntity tile, MachineSlots slots) {
        super(TITLE);
        this.parent = parent;
        this.tile = tile;
        this.slots = slots;
    }

    @Override
    protected void init() {
        this.left = this.parent.getLeftPos();
        this.top = this.parent.getTopPos();
        this.panelWidth = this.parent.getImageWidth();
        this.panelHeight = this.parent.getImageHeight();

        MachineTabs.create(this.left, this.top, this.panelWidth, this.tile).forEach(this::addRenderableWidget);

        var right = this.left + this.panelWidth - PADDING;
        this.addRenderableWidget(Button.builder(RESET, _ -> this.change(config -> SideConfig.DEFAULT
                        .withAutoInput(config.autoInput()).withAutoOutput(config.autoOutput())))
                .bounds(right - RESET_WIDTH, this.top + (VIEW_TOP - RESET_HEIGHT) / 2, RESET_WIDTH, RESET_HEIGHT)
                .tooltip(Tooltip.create(RESET_TOOLTIP))
                .build());

        var bottom = this.top + this.panelHeight - PADDING;
        if (ServerMachineSettings.hasAutoTransfer()) {
            var config = this.config();
            var outputY = bottom - SWITCH_HEIGHT;
            var inputY = outputY - SWITCH_SPACING - SWITCH_HEIGHT;
            var width = this.panelWidth - PADDING * 2;

            this.addRenderableWidget(CycleButton.onOffBuilder(config.autoInput())
                    .withTooltip(_ -> Tooltip.create(AUTO_INPUT_TOOLTIP))
                    .create(this.left + PADDING, inputY, width, SWITCH_HEIGHT, AUTO_INPUT,
                            (_, value) -> this.change(current -> current.withAutoInput(value))));
            this.addRenderableWidget(CycleButton.onOffBuilder(config.autoOutput())
                    .withTooltip(_ -> Tooltip.create(AUTO_OUTPUT_TOOLTIP))
                    .create(this.left + PADDING, outputY, width, SWITCH_HEIGHT, AUTO_OUTPUT,
                            (_, value) -> this.change(current -> current.withAutoOutput(value))));

            bottom = inputY - SWITCH_SPACING * 2;
        }

        this.viewBottom = bottom;
        this.addRenderableWidget(new MachineCubeView(this.left + PADDING + 1, this.top + VIEW_TOP + 1, this.panelWidth - PADDING * 2 - 2,
                bottom - this.top - VIEW_TOP - 2, this.tile, new MachineCubeView.Sides() {
            @Override
            public SideMode mode(RelativeSide side) {
                return SidesScreen.this.config().mode(side);
            }

            @Override
            public void cycle(RelativeSide side, boolean back) {
                SidesScreen.this.change(config -> {
                    var mode = config.mode(side);
                    return config.withMode(side, back ? mode.previous(SidesScreen.this.slots) : mode.next(SidesScreen.this.slots));
                });
            }
        }));
    }

    @Override
    public void resize(int width, int height) {
        this.parent.resize(width, height);
        super.resize(width, height);
    }

    @Override
    public void tick() {
        var player = this.minecraft.player;
        if (player != null && (!player.isAlive() || this.tile.isRemoved()))
            player.closeContainer();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.minecraft.options.keyInventory.matches(event)) {
            this.onClose();
            return true;
        }

        return super.keyPressed(event);
    }

    /** Back to the machine's screen, its menu still open. */
    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        super.extractBackground(gfx, mouseX, mouseY, a);

        var right = this.left + this.panelWidth;
        var bottom = this.top + this.panelHeight;
        drawPanel(gfx, this.left, this.top, right, bottom);
        drawWell(gfx, this.left + PADDING, this.top + VIEW_TOP, right - PADDING, this.viewBottom);
        gfx.text(this.font, this.title, this.left + PADDING, this.top + TITLE_Y, TITLE_COLOR, false);
    }

    /** The machine's configuration as the player last set it, or as the server has it. */
    private SideConfig config() {
        if (this.pending != null) {
            if (this.pending.equals(this.syncedConfig()) || System.currentTimeMillis() > this.pendingUntil)
                this.pending = null;
            else
                return this.pending;
        }

        return this.syncedConfig();
    }

    private SideConfig syncedConfig() {
        var config = this.tile.getExistingDataOrNull(ModAttachmentTypes.SIDE_CONFIG);
        return config != null ? config : SideConfig.DEFAULT;
    }

    private void change(UnaryOperator<SideConfig> change) {
        var config = change.apply(this.config());

        this.pending = config;
        this.pendingUntil = System.currentTimeMillis() + PENDING_MILLIS;
        ClientPacketDistributor.sendToServer(new SetSideConfigPayload(this.tile.getBlockPos(), config));
    }

    /** A plain container screen's background: light grey with a black outline, lit from the top left. */
    private static void drawPanel(GuiGraphicsExtractor gfx, int left, int top, int right, int bottom) {
        gfx.fill(left + 1, top, right - 1, bottom, BORDER_COLOR);
        gfx.fill(left, top + 1, right, bottom - 1, BORDER_COLOR);
        gfx.fill(left + 1, top + 1, right - 1, bottom - 1, PANEL_COLOR);
        gfx.fill(left + 1, top + 1, right - 3, top + 3, LIGHT_EDGE);
        gfx.fill(left + 1, top + 1, left + 3, bottom - 3, LIGHT_EDGE);
        gfx.fill(left + 3, bottom - 3, right - 1, bottom - 1, DARK_EDGE);
        gfx.fill(right - 3, top + 3, right - 1, bottom - 1, DARK_EDGE);
    }

    /** A sunken area, like a slot's, for the machine to sit in. */
    private static void drawWell(GuiGraphicsExtractor gfx, int left, int top, int right, int bottom) {
        gfx.fill(left, top, right, bottom, WELL_COLOR);
        gfx.fill(left, top, right - 1, top + 1, WELL_DARK_EDGE);
        gfx.fill(left, top, left + 1, bottom - 1, WELL_DARK_EDGE);
        gfx.fill(left + 1, bottom - 1, right, bottom, LIGHT_EDGE);
        gfx.fill(right - 1, top + 1, right, bottom, LIGHT_EDGE);
    }
}
