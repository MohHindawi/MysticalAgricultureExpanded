package com.mysticalagricultureexpanded.mixin.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.blakebr0.cucumber.client.screen.widget.EnergyBarWidget;
import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.HarvesterScreen;
import com.blakebr0.mysticalagriculture.client.screen.OreInfuserScreen;
import com.blakebr0.mysticalagriculture.client.screen.ReprocessorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SoulExtractorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mysticalagricultureexpanded.client.MachineScreenLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.IntSupplier;

/**
 * Lays out MA's machine screens as {@link MachineScreenLayout} says, with {@code Machines.rearrangeScreens}: moves the
 * slots, makes the screen shorter, swaps the energy bar for a shorter one, lowers the title, redraws the background,
 * drops the burn flame and moves the fuel tooltip to the fuel slot. The progress arrow and the Soulium Spawner's mob
 * are moved by {@code MachineScreenProgressMixin} and {@code SouliumSpawnerScreenMixin}. All six screens are built the
 * same way; if MA changes one, the injections fail loudly at startup (defaultRequire = 1).
 */
@Mixin({EssenceFurnaceScreen.class, ReprocessorScreen.class, SoulExtractorScreen.class, OreInfuserScreen.class,
        SouliumSpawnerScreen.class, HarvesterScreen.class})
public abstract class MachineScreenMixin extends BaseContainerScreen<AbstractContainerMenu> {
    @Unique
    private @Nullable Slot mysticalagricultureexpanded$fuelSlot;

    private MachineScreenMixin() {
        super(null, null, null, null, 0, 0);
    }

    /** Once per screen, which gets a new menu each time it opens. */
    @Inject(method = "<init>", at = @At("TAIL"))
    private void mysticalagricultureexpanded$arrangeSlots(CallbackInfo ci) {
        var layout = MachineScreenLayout.of(this);
        if (layout != null) {
            ((AbstractContainerScreenAccessor) this).mysticalagricultureexpanded$setImageHeight(layout.height());
            this.bgHeight = layout.height();
            this.mysticalagricultureexpanded$fuelSlot = layout.arrange(this.menu);
        }
    }

    @WrapOperation(method = "init", at = @At(value = "NEW", target = "com/blakebr0/cucumber/client/screen/widget/EnergyBarWidget"))
    private EnergyBarWidget mysticalagricultureexpanded$energyBar(int x, int y, IntSupplier energy, IntSupplier capacity, Operation<EnergyBarWidget> original) {
        var layout = MachineScreenLayout.of(this);
        return layout != null
                ? layout.energyBar(this.leftPos, this.topPos, energy, capacity)
                : original.call(x, y, energy, capacity);
    }

    @ModifyArg(method = "extractLabels", index = 3, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private int mysticalagricultureexpanded$titleY(int y) {
        return MachineScreenLayout.of(this) != null ? MachineScreenLayout.TITLE_Y : y;
    }

    @Inject(method = "extractBackground", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcom/blakebr0/cucumber/client/screen/BaseContainerScreen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void mysticalagricultureexpanded$redrawBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a, CallbackInfo ci) {
        var layout = MachineScreenLayout.of(this);
        if (layout != null) {
            var fuel = this.mysticalagricultureexpanded$fuelSlot;
            layout.extractBackground(gfx, this.bgTexture, this.leftPos, this.topPos, fuel == null || !fuel.hasItem());
        }
    }

    /** The burn flame, MA's first blit after the background. */
    @WrapWithCondition(method = "extractBackground", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private boolean mysticalagricultureexpanded$keepFlame(GuiGraphicsExtractor gfx, RenderPipeline pipeline, Identifier texture,
            int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        return MachineScreenLayout.of(this) == null;
    }

    // The fuel tooltip: MA checks the mouse against the flame's bounds, written as these four numbers

    @ModifyExpressionValue(method = "extractTooltip", at = @At(value = "CONSTANT", args = "intValue=30"))
    private int mysticalagricultureexpanded$fuelTooltipLeft(int left) {
        return MachineScreenLayout.of(this) != null ? MachineScreenLayout.FUEL_HOVER_LEFT : left;
    }

    @ModifyExpressionValue(method = "extractTooltip", at = @At(value = "CONSTANT", args = "intValue=45"))
    private int mysticalagricultureexpanded$fuelTooltipRight(int right) {
        return MachineScreenLayout.of(this) != null ? MachineScreenLayout.FUEL_HOVER_RIGHT : right;
    }

    @ModifyExpressionValue(method = "extractTooltip", at = @At(value = "CONSTANT", args = "intValue=39"))
    private int mysticalagricultureexpanded$fuelTooltipTop(int top) {
        var layout = MachineScreenLayout.of(this);
        return layout != null ? layout.fuelHoverTop() : top;
    }

    @ModifyExpressionValue(method = "extractTooltip", at = @At(value = "CONSTANT", args = "intValue=53"))
    private int mysticalagricultureexpanded$fuelTooltipBottom(int bottom) {
        var layout = MachineScreenLayout.of(this);
        return layout != null ? layout.fuelHoverBottom() : bottom;
    }

    /** Over the fuel slot, an item in it shows its own tooltip instead. */
    @WrapWithCondition(method = "extractTooltip", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;II)V"))
    private boolean mysticalagricultureexpanded$showFuelTooltip(GuiGraphicsExtractor gfx, Font font, Component text, int x, int y) {
        var fuel = this.mysticalagricultureexpanded$fuelSlot;
        return MachineScreenLayout.of(this) == null || fuel == null || !fuel.hasItem();
    }
}
