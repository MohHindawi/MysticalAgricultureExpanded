package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * The Auto-Input or Auto-Output switch on a machine's {@link SidesPanel}: a button showing a hopper with an arrow going
 * into it (Auto-Input) or coming out of it (Auto-Output), in a lighter shade of its side mode's colour with a shadow like
 * a button's label. Off, the hopper and the arrow are faint. Its name, whether it's on and what it does are in its
 * tooltip.
 */
final class AutoTransferSwitch extends AbstractButton {
    /** Which switch it is: its name, description, arrow and colours. */
    enum Kind {
        AUTO_INPUT("auto_input", SideMode.INPUT, 0xFF5E94EB),
        AUTO_OUTPUT("auto_output", SideMode.OUTPUT, 0xFFD77730);

        private final Component name;
        private final Component description;
        /** The arrow's colour while on: its side mode's colour, a little lighter so it stands out from the button. */
        private final int onColor;
        /** The arrow's colour while off: its side mode's colour in grey, faded. */
        private final int offColor;

        Kind(String key, SideMode mode, int onColor) {
            this.name = Component.translatable("gui.mysticalagricultureexpanded.sides." + key);
            this.description = Component.translatable("gui.mysticalagricultureexpanded.sides." + key + ".desc");
            this.onColor = onColor;
            this.offColor = ARGB.color(OFF_ARROW_ALPHA, ARGB.greyscale(mode.color()));
        }
    }

    static final int WIDTH = 31;
    static final int HEIGHT = 20;
    private static final int ICON_SIZE = 16;
    private static final int ARROW_WIDTH = 7;
    private static final int ARROW_HEIGHT = 5;
    /** From the button's side to the icon or arrow next to it, and between the two. */
    private static final int MARGIN = 3;
    private static final int OFF_ARROW_ALPHA = 0x90;
    private static final float OFF_HOPPER_ALPHA = 0.5F;
    private static final Identifier HOPPER = Identifier.withDefaultNamespace("item/hopper");

    private final Kind kind;
    private final BooleanSupplier value;
    private final Consumer<Boolean> set;
    /** What the label and tooltip were last made for, so they're made again once it changes. */
    private @Nullable Boolean shown;

    AutoTransferSwitch(int x, int y, Kind kind, BooleanSupplier value, Consumer<Boolean> set) {
        super(x, y, WIDTH, HEIGHT, kind.name);
        this.kind = kind;
        this.value = value;
        this.set = set;
        this.refresh(value.getAsBoolean());
    }

    @Override
    public void onPress(InputWithModifiers input) {
        this.set.accept(!this.value.getAsBoolean());
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        boolean on = this.value.getAsBoolean();
        this.refresh(on);
        this.extractDefaultSprite(gfx);

        boolean output = this.kind == Kind.AUTO_OUTPUT;
        int x = this.getX();
        int y = this.getY();
        int hopperX = output ? x + MARGIN : x + WIDTH - MARGIN - ICON_SIZE;
        int arrowX = output ? hopperX + ICON_SIZE + 1 : hopperX - 1 - ARROW_WIDTH;
        int arrowY = y + (HEIGHT - ARROW_HEIGHT) / 2;

        var hopper = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.ITEMS).getSprite(HOPPER);
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, hopper, hopperX, y + (HEIGHT - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE,
                ARGB.white(on ? this.alpha : this.alpha * OFF_HOPPER_ALPHA));

        if (on) {
            arrow(gfx, arrowX + 1, arrowY + 1, ARGB.scaleRGB(this.kind.onColor, 0.25F));
            arrow(gfx, arrowX, arrowY, this.kind.onColor);
        } else {
            arrow(gfx, arrowX, arrowY, this.kind.offColor);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    /** Makes the label, which only narration reads, and the tooltip for the switch being on or off. */
    private void refresh(boolean on) {
        if (this.shown != null && this.shown == on)
            return;

        var status = CommonComponents.optionNameValue(this.kind.name, CommonComponents.optionStatus(on));
        this.setMessage(status);
        this.setTooltip(Tooltip.create(Component.empty().append(status).append("\n")
                .append(this.kind.description.copy().withStyle(ChatFormatting.GRAY))));
        this.shown = on;
    }

    /** An arrow pointing right, {@value #ARROW_WIDTH} by {@value #ARROW_HEIGHT}, its top left at ({@code x}, {@code y}). */
    private static void arrow(GuiGraphicsExtractor gfx, int x, int y, int color) {
        gfx.fill(x, y + 2, x + 5, y + 3, color);
        gfx.fill(x + 4, y, x + 5, y + 5, color);
        gfx.fill(x + 5, y + 1, x + 6, y + 4, color);
        gfx.fill(x + 6, y + 2, x + 7, y + 3, color);
    }
}
