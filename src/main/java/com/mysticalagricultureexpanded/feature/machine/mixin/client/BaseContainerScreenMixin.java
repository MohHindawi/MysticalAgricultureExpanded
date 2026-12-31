package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout;
import com.mysticalagricultureexpanded.feature.machine.client.RearrangedScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The parts of {@link MachineScreenLayout} every machine screen shares, MA's and Mystical Automation's, all built on
 * Cucumber's screen: makes the screen shorter and moves its slots once it's built, redraws its background, and moves
 * the ghost items Automation's screens draw in their recipe slots. What differs between the mods is in
 * {@code MachineScreenMixin} and Automation's {@code AutomationMachineScreenMixin}.
 */
@Mixin(BaseContainerScreen.class)
public abstract class BaseContainerScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> implements RearrangedScreen {
    @Shadow protected Identifier bgTexture;
    @Shadow protected int bgHeight;

    @Unique
    private @Nullable Slot mysticalagricultureexpanded$fuelSlot;

    private BaseContainerScreenMixin() {
        super(null, null, null);
    }

    /** Once per screen, which gets a new menu each time it opens. The other constructor ends up in this one. */
    @Inject(method = "<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;Lnet/minecraft/resources/Identifier;IIII)V",
            at = @At("TAIL"))
    private void mysticalagricultureexpanded$arrangeSlots(CallbackInfo ci) {
        var layout = MachineScreenLayout.of(this);
        if (layout != null) {
            ((AbstractContainerScreenAccessor) this).mysticalagricultureexpanded$setImageHeight(layout.shortHeight());
            this.bgHeight = layout.shortHeight();
            this.mysticalagricultureexpanded$fuelSlot = layout.arrange(this.menu);
        }
    }

    /** Right after the texture, before what the screen draws over it. */
    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void mysticalagricultureexpanded$redrawBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a, CallbackInfo ci) {
        var layout = MachineScreenLayout.of(this);
        if (layout != null) {
            var fuel = this.mysticalagricultureexpanded$fuelSlot;
            layout.extractBackground(gfx, this.bgTexture, this.leftPos, this.topPos, fuel == null || !fuel.hasItem());
        }
    }

    /**
     * A ghost item is faded with the part of the texture under it, so it's drawn where the screen puts it and moved
     * from there, keeping the texture it's faded with that of its slot.
     */
    @WrapMethod(method = "extractGhostItem")
    private void mysticalagricultureexpanded$moveGhostItem(GuiGraphicsExtractor gfx, int x, int y, ItemStack stack, Operation<Void> original) {
        var layout = MachineScreenLayout.of(this);
        if (layout == null) {
            original.call(gfx, x, y, stack);
            return;
        }

        int relativeX = x - this.leftPos;
        int relativeY = y - this.topPos;

        gfx.pose().pushMatrix();
        gfx.pose().translate(layout.moveX(relativeX, relativeY) - relativeX, layout.moveY(relativeY) - relativeY);
        original.call(gfx, x, y, stack);
        gfx.pose().popMatrix();
    }

    @Override
    public @Nullable Slot mysticalagricultureexpanded$fuelSlot() {
        return this.mysticalagricultureexpanded$fuelSlot;
    }
}
