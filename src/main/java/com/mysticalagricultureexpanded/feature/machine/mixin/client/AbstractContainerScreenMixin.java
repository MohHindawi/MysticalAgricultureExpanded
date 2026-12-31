package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.feature.machine.client.MachineTabs;
import com.mysticalagricultureexpanded.feature.machine.client.SidesPanel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Moves a machine screen with {@link MachineTabs} down so the tabs fit in the window too, and keeps the machine's
 * slots and tooltips out of its {@link SidesPanel} while that's open.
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

    /** At the end of vanilla's part of {@code init}, before the screen's own part places its widgets. */
    @Inject(method = "init", at = @At("TAIL"))
    private void mysticalagricultureexpanded$makeRoomForTabs(CallbackInfo ci) {
        if (MachineTabs.appliesTo((AbstractContainerScreen<?>) (Object) this))
            this.topPos = MachineTabs.topPosWithRoom(this.height, this.imageHeight, this.topPos);
    }

    /** Slots under the Sides panel are neither drawn nor hovered, so they can't be clicked either. */
    @WrapOperation(method = {"extractSlots", "getHoveredSlot(DD)Lnet/minecraft/world/inventory/Slot;"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;isActive()Z"))
    private boolean mysticalagricultureexpanded$hideSlotsUnderSides(Slot slot, Operation<Boolean> original) {
        return original.call(slot) && !SidesPanel.hides((AbstractContainerScreen<?>) (Object) this, slot);
    }

    /** Nor does what the screen shows over its machine half when hovered (the fuel left, say). */
    @WrapWithCondition(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractTooltip(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private boolean mysticalagricultureexpanded$hideTooltipsUnderSides(AbstractContainerScreen<?> screen, GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        return !SidesPanel.covers(screen, mouseX, mouseY);
    }
}
