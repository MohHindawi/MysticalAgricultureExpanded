package com.mysticalagricultureexpanded.feature.tinkering.mixin.client;

import com.blakebr0.mysticalagriculture.client.screen.TinkeringTableScreen;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.mysticalagricultureexpanded.feature.tinkering.client.TinkeringTableLayout;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lays out the Tinkering Table's screen anew (see {@link TinkeringTableLayout}). */
@Mixin(TinkeringTableScreen.class)
public abstract class TinkeringTableScreenMixin extends AbstractContainerScreen<TinkeringTableContainer> {
    private TinkeringTableScreenMixin() {
        super(null, null, null);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mysticalagricultureexpanded$arrange(TinkeringTableContainer container, Inventory inventory, Component title, CallbackInfo ci) {
        TinkeringTableLayout.arrange(this.menu);
    }

    /** After MA's texture and before its plain slots, which it draws where the slots now are. */
    @Inject(method = "extractBackground", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcom/blakebr0/cucumber/client/screen/BaseContainerScreen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void mysticalagricultureexpanded$redraw(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a, CallbackInfo ci) {
        TinkeringTableLayout.extractBackground(gfx, this.leftPos, this.topPos, this.menu.slots);
    }

    @Inject(method = "extractLabels", at = @At("TAIL"))
    private void mysticalagricultureexpanded$headings(GuiGraphicsExtractor gfx, int mouseX, int mouseY, CallbackInfo ci) {
        TinkeringTableLayout.extractLabels(gfx, this.font);
    }
}
