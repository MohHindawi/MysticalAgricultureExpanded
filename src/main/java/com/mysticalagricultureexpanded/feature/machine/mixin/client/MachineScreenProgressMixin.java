package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.OreInfuserScreen;
import com.blakebr0.mysticalagriculture.client.screen.ReprocessorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SoulExtractorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Moves the progress arrow of MA's machine screens that have one with their work area ({@link MachineScreenLayout}).
 * It's MA's second blit after the background, after the burn flame.
 */
@Mixin({EssenceFurnaceScreen.class, ReprocessorScreen.class, SoulExtractorScreen.class, OreInfuserScreen.class,
        SouliumSpawnerScreen.class})
public abstract class MachineScreenProgressMixin {
    @ModifyArg(method = "extractBackground", index = 2, at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private int mysticalagricultureexpanded$moveArrowX(int x) {
        return MachineScreenLayout.workX(this.getClass(), x);
    }

    @ModifyArg(method = "extractBackground", index = 3, at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private int mysticalagricultureexpanded$moveArrowY(int y) {
        return MachineScreenLayout.workY(this.getClass(), y);
    }
}
