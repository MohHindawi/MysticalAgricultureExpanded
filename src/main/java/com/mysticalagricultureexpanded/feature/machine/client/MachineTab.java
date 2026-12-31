package com.mysticalagricultureexpanded.feature.machine.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * A tab on top of a machine's screen ({@link MachineTabs}), drawn with the creative inventory's tab sprites but square
 * (the screen's top edge making its bottom border) and without their rise: it sits behind the screen's top edge and
 * comes forward over it while the mouse is over it (or it has keyboard focus) or it's switched on, with its top edge
 * staying put. The icon is an item.
 */
public abstract class MachineTab extends AbstractButton {
    private static final Identifier SPRITE = Identifier.withDefaultNamespace("container/creative_inventory/tab_top_unselected_7");
    private static final Identifier SPRITE_FORWARD = Identifier.withDefaultNamespace("container/creative_inventory/tab_top_selected_7");
    public static final int WIDTH = 26;
    private static final int SPRITE_HEIGHT = 32;
    /** Rows of the tab above the screen; with the screen's 3-row top edge under them it's as tall as it's wide. */
    public static final int HEIGHT = WIDTH - 3;
    /** Rows over the screen's top edge when forward. */
    private static final int OVERLAP = 4;
    /** Empty rows at the top of the unselected sprite, which make vanilla's selected tab rise; left out. */
    private static final int SPRITE_TOP = 2;
    /** The forward sprite is drawn without these rows of its plain middle, starting this many rows from its top. */
    private static final int CUT_ROWS = SPRITE_HEIGHT - OVERLAP - HEIGHT;
    private static final int CUT_FROM = 12;
    /** 2 pixels inside the tab's 3-pixel border on the top and sides, and 2 above the screen's top edge. */
    private static final int ICON_X = 5;
    private static final int ICON_Y = 5;

    protected MachineTab(int x, int y, Component title) {
        super(x, y, WIDTH, HEIGHT, title);
    }

    /** The area the tab covers, for JEI to keep its overlays out of. */
    public Rect2i area() {
        return new Rect2i(this.getX(), this.getY(), this.getWidth(), this.getHeight());
    }

    protected abstract ItemStack icon();

    protected abstract List<Component> tooltip();

    /** Whether it's switched on, which keeps it forward. */
    protected boolean isOn() {
        return false;
    }

    @Override
    protected final void extractContents(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        int x = this.getX();
        int y = this.getY();

        // Forward it comes over the screen's top edge; otherwise only the rows above the screen show, as if the rest
        // were behind it
        if (this.isOn() || this.isHighlighted()) {
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE_FORWARD, WIDTH, SPRITE_HEIGHT, 0, 0, x, y, WIDTH, CUT_FROM);
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE_FORWARD, WIDTH, SPRITE_HEIGHT, 0, CUT_FROM + CUT_ROWS,
                    x, y + CUT_FROM, WIDTH, HEIGHT + OVERLAP - CUT_FROM);
        } else {
            gfx.blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE, WIDTH, SPRITE_HEIGHT, 0, SPRITE_TOP, x, y, WIDTH, HEIGHT);
        }

        gfx.fakeItem(this.icon(), x + ICON_X, y + ICON_Y);

        if (this.isHovered())
            gfx.setTooltipForNextFrame(Minecraft.getInstance().font, this.tooltip(), Optional.empty(), mouseX, mouseY);
    }

    /** Hovered, or focused by keyboard; focus left over from a click doesn't count. */
    private boolean isHighlighted() {
        return this.isHovered() || this.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard();
    }
}
