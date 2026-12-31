package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.blakebr0.cucumber.client.screen.widget.EnergyBarWidget;
import com.blakebr0.cucumber.client.screen.widget.FuelWidget;
import com.blakebr0.mysticalautomation.client.screen.AwakeningAltarnatorScreen;
import com.blakebr0.mysticalautomation.client.screen.CrafterScreen;
import com.blakebr0.mysticalautomation.client.screen.EnchanternatorScreen;
import com.blakebr0.mysticalautomation.client.screen.FarmerScreen;
import com.blakebr0.mysticalautomation.client.screen.FertilizerScreen;
import com.blakebr0.mysticalautomation.client.screen.InfuserScreen;
import com.blakebr0.mysticalautomation.client.screen.InfusionAltarnatorScreen;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.feature.machine.client.CompactEnergyBarWidget;
import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout;
import com.mysticalagricultureexpanded.feature.machine.client.RearrangedScreen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.IntSupplier;

/**
 * Lays out Mystical Automation's machine screens as {@link MachineScreenLayout} says, with
 * {@code Machines.rearrangeScreens}, on top of what {@code BaseContainerScreenMixin} does for every machine screen:
 * swaps the energy bar for a shorter one, lowers the title, swaps the flame for the fuel tooltip over the fuel slot, and
 * moves the screen's other widgets (progress arrows and bars, the Infuser's and Enchanternator's buttons) with the work
 * area. All seven screens are built the same way; if Automation changes one, the injections fail loudly at startup
 * (defaultRequire = 1). Only applied when Mystical Automation is installed.
 */
@Mixin({FarmerScreen.class, FertilizerScreen.class, InfuserScreen.class, CrafterScreen.class, InfusionAltarnatorScreen.class,
        AwakeningAltarnatorScreen.class, EnchanternatorScreen.class})
public abstract class AutomationMachineScreenMixin extends BaseContainerScreen<AbstractContainerMenu> {
    /** The fuel left from the item burning, as the screen gives it to its flame. */
    @Unique
    private @Nullable IntSupplier mysticalagricultureexpanded$fuelLeft;

    private AutomationMachineScreenMixin() {
        super(null, null, null, null, 0, 0);
    }

    @WrapOperation(method = "init", at = @At(value = "NEW", target = "com/blakebr0/cucumber/client/screen/widget/EnergyBarWidget"))
    private EnergyBarWidget mysticalagricultureexpanded$energyBar(int x, int y, IntSupplier energy, IntSupplier capacity, Operation<EnergyBarWidget> original) {
        var layout = MachineScreenLayout.of(this);
        return layout != null
                ? layout.energyBar(this.leftPos, this.topPos, energy, capacity)
                : original.call(x, y, energy, capacity);
    }

    @WrapOperation(method = "init", at = @At(value = "NEW", target = "com/blakebr0/cucumber/client/screen/widget/FuelWidget"))
    private FuelWidget mysticalagricultureexpanded$captureFuelLeft(int x, int y, IntSupplier fuelValue, IntSupplier fuelLeft, Operation<FuelWidget> original) {
        this.mysticalagricultureexpanded$fuelLeft = fuelLeft;
        return original.call(x, y, fuelValue, fuelLeft);
    }

    /** The flame goes, its tooltip moves to the fuel slot, and the widgets in the work area go with it. */
    @Inject(method = "init", at = @At("TAIL"))
    private void mysticalagricultureexpanded$arrangeWidgets(CallbackInfo ci) {
        var layout = MachineScreenLayout.of(this);
        if (layout == null)
            return;

        for (var child : List.copyOf(this.children())) {
            if (child instanceof FuelWidget flame) {
                this.removeWidget(flame);
                if (this.mysticalagricultureexpanded$fuelLeft != null) {
                    var fuel = ((RearrangedScreen) this).mysticalagricultureexpanded$fuelSlot();
                    this.addRenderableWidget(layout.fuelTooltip(this.leftPos, this.topPos, fuel, this.mysticalagricultureexpanded$fuelLeft));
                }
            } else if (child instanceof AbstractWidget widget && !(widget instanceof CompactEnergyBarWidget)) {
                layout.moveWidget(widget, this.leftPos, this.topPos);
            }
        }
    }

    @ModifyArg(method = "extractLabels", index = 3, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private int mysticalagricultureexpanded$titleY(int y) {
        return MachineScreenLayout.of(this) != null ? MachineScreenLayout.TITLE_Y : y;
    }
}
