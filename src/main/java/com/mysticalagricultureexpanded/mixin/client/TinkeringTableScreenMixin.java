package com.mysticalagricultureexpanded.mixin.client;

import com.blakebr0.mysticalagriculture.client.screen.TinkeringTableScreen;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.mysticalagricultureexpanded.client.TinkeringTableCovers;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hides the Tinkering Table's slots that the item in it can't use (see {@link TinkeringTableCovers}). */
@Mixin(TinkeringTableScreen.class)
public abstract class TinkeringTableScreenMixin extends AbstractContainerScreen<TinkeringTableContainer> {
    private TinkeringTableScreenMixin() {
        super(null, null, null);
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void mysticalagricultureexpanded$hideUnusableSlots(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a, CallbackInfo ci) {
        TinkeringTableCovers.extract(gfx, this.leftPos, this.topPos, this.menu.slots);
    }
}
