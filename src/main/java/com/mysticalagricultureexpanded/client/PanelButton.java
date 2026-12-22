package com.mysticalagricultureexpanded.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** A vanilla-looking button in a {@link SmallerScale} area: one that does something, or an ON/OFF switch. */
final class PanelButton extends ScaledWidget {
    private static final WidgetSprites SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/button"),
            Identifier.withDefaultNamespace("widget/button_disabled"),
            Identifier.withDefaultNamespace("widget/button_highlighted")
    );

    private final Supplier<Component> label;
    private final Supplier<Component> narration;
    private final Runnable press;

    private PanelButton(SmallerScale scale, int x, int y, int width, int height, Supplier<Component> label,
            Supplier<Component> narration, Component tooltip, Runnable press) {
        super(scale, x, y, width, height, label.get());
        this.label = label;
        this.narration = narration;
        this.press = press;
        this.setTooltip(Tooltip.create(tooltip));
    }

    /** A button that does {@code press}. */
    static PanelButton action(SmallerScale scale, int x, int y, int width, int height, Component label, Component tooltip,
            Runnable press) {
        return new PanelButton(scale, x, y, width, height, () -> label, () -> label, tooltip, press);
    }

    /** A switch showing ON or OFF, for the setting named {@code name}; pressing it sets the other value. */
    static PanelButton onOff(SmallerScale scale, int x, int y, int width, int height, Component name, Component tooltip,
            BooleanSupplier value, Consumer<Boolean> set) {
        Supplier<Component> label = () -> value.getAsBoolean() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        return new PanelButton(scale, x, y, width, height, label, () -> CommonComponents.optionNameValue(name, label.get()),
                tooltip, () -> set.accept(!value.getAsBoolean()));
    }

    @Override
    protected void extractScaled(GuiGraphicsExtractor gfx, int x, int y, int width, int height) {
        var font = Minecraft.getInstance().font;
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITES.get(this.active, this.isHoveredOrFocused()), x, y, width, height,
                ARGB.white(this.alpha));
        gfx.centeredText(font, this.label.get(), x + width / 2, y + (height - font.lineHeight) / 2 + 1, ARGB.white(this.alpha));
    }

    @Override
    protected void extractUnscaled(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        this.handleCursor(gfx);
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        this.press.run();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!this.isActive() || !event.isSelection())
            return false;

        this.playDownSound(Minecraft.getInstance().getSoundManager());
        this.press.run();
        return true;
    }

    @Override
    protected MutableComponent createNarrationMessage() {
        return wrapDefaultNarrationMessage(this.narration.get());
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }
}
