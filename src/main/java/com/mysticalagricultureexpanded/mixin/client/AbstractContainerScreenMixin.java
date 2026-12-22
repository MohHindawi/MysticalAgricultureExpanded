package com.mysticalagricultureexpanded.mixin.client;

import com.mysticalagricultureexpanded.client.MachineTabs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Moves a machine screen with {@link MachineTabs} down so the tabs fit in the window too. Runs at the end of
 * vanilla's part of {@code init}, before the screen's own part places its widgets.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
    @Shadow
    @Final
    protected int imageHeight;
    @Shadow
    protected int topPos;

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void mysticalagricultureexpanded$makeRoomForTabs(CallbackInfo ci) {
        if (MachineTabs.appliesTo((AbstractContainerScreen<?>) (Object) this))
            this.topPos = MachineTabs.topPosWithRoom(this.height, this.imageHeight, this.topPos);
    }
}
