package com.mysticalagricultureexpanded.mixin.client;

import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.mysticalagricultureexpanded.client.MachineScreenLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Moves the mob the Soulium Spawner's screen shows in its output box, and the box's hover highlight and tooltip, with
 * its work area ({@link MachineScreenLayout}). The mob is drawn in screen coordinates, so it has to be moved by hand.
 */
@Mixin(SouliumSpawnerScreen.class)
public abstract class SouliumSpawnerScreenMixin {
    @ModifyArg(method = {"extractTooltip", "extractEntityPreview"}, index = 0, at = @At(value = "INVOKE", target = "isHoveringSlot(IIII)Z"))
    private int mysticalagricultureexpanded$moveHoverCheck(int x) {
        return x + MachineScreenLayout.workOffset(this);
    }

    @ModifyArg(method = "extractEntityPreview", index = 1, at = {
            @At(value = "INVOKE", target = "extractSlotHighlightBack(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"),
            @At(value = "INVOKE", target = "extractSlotHighlightFront(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V")
    })
    private int mysticalagricultureexpanded$moveHighlight(int x) {
        return x + MachineScreenLayout.workOffset(this);
    }

    @ModifyArg(method = "extractEntityPreview", index = 5, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3f;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;IIII)V"))
    private int mysticalagricultureexpanded$moveMobLeft(int x0) {
        return x0 + MachineScreenLayout.workOffset(this);
    }

    @ModifyArg(method = "extractEntityPreview", index = 7, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3f;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;IIII)V"))
    private int mysticalagricultureexpanded$moveMobRight(int x1) {
        return x1 + MachineScreenLayout.workOffset(this);
    }
}
