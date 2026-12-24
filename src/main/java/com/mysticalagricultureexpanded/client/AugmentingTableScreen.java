package com.mysticalagricultureexpanded.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.mysticalagricultureexpanded.menu.AugmentingTableMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;

/** The Augmenting Table's screen; {@link AugmentingTableView} draws it. */
public class AugmentingTableScreen extends BaseContainerScreen<AugmentingTableMenu> {
    public AugmentingTableScreen(AugmentingTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, AugmentingTableView.TEXTURE, AugmentingTableView.WIDTH, AugmentingTableView.HEIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        AugmentingTableView.extractLabels(gfx, this.font, this.title, this.playerInventoryTitle, this.menu);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        super.extractTooltip(gfx, mouseX, mouseY);
        AugmentingTableView.extractTooltip(gfx, this.font, this.menu, this.hoveredSlot, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        super.extractBackground(gfx, mouseX, mouseY, a);
        AugmentingTableView.extractBackground(gfx, this.getLeftPos(), this.getTopPos(), this.menu, Util.getMillis());
    }
}
