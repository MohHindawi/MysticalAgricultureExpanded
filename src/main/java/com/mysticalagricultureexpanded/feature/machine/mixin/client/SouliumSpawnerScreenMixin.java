package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Moves the mob the Soulium Spawner's screen shows in its output box, and the box's hover highlight and tooltip, with
 * its work area ({@link MachineScreenLayout}). The mob is drawn in screen coordinates, so it has to be moved by hand.
 */
@Mixin(SouliumSpawnerScreen.class)
public abstract class SouliumSpawnerScreenMixin {
    private static final String ENTITY = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;entity(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FLorg/joml/Vector3f;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;IIII)V";
    private static final String HIGHLIGHT_BACK = "extractSlotHighlightBack(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V";
    private static final String HIGHLIGHT_FRONT = "extractSlotHighlightFront(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V";

    @ModifyArg(method = {"extractTooltip", "extractEntityPreview"}, index = 0, at = @At(value = "INVOKE", target = "isHoveringSlot(IIII)Z"))
    private int mysticalagricultureexpanded$moveHoverCheckX(int x) {
        return MachineScreenLayout.workX(this.getClass(), x);
    }

    @ModifyArg(method = {"extractTooltip", "extractEntityPreview"}, index = 1, at = @At(value = "INVOKE", target = "isHoveringSlot(IIII)Z"))
    private int mysticalagricultureexpanded$moveHoverCheckY(int y) {
        return MachineScreenLayout.workY(this.getClass(), y);
    }

    @ModifyArg(method = "extractEntityPreview", index = 1, at = {
            @At(value = "INVOKE", target = HIGHLIGHT_BACK), @At(value = "INVOKE", target = HIGHLIGHT_FRONT)})
    private int mysticalagricultureexpanded$moveHighlightX(int x) {
        return MachineScreenLayout.workX(this.getClass(), x);
    }

    @ModifyArg(method = "extractEntityPreview", index = 2, at = {
            @At(value = "INVOKE", target = HIGHLIGHT_BACK), @At(value = "INVOKE", target = HIGHLIGHT_FRONT)})
    private int mysticalagricultureexpanded$moveHighlightY(int y) {
        return MachineScreenLayout.workY(this.getClass(), y);
    }

    @ModifyArg(method = "extractEntityPreview", index = 5, at = @At(value = "INVOKE", target = ENTITY))
    private int mysticalagricultureexpanded$moveMobLeft(int x0) {
        return MachineScreenLayout.workX(this.getClass(), x0);
    }

    @ModifyArg(method = "extractEntityPreview", index = 6, at = @At(value = "INVOKE", target = ENTITY))
    private int mysticalagricultureexpanded$moveMobTop(int y0) {
        return MachineScreenLayout.workY(this.getClass(), y0);
    }

    @ModifyArg(method = "extractEntityPreview", index = 7, at = @At(value = "INVOKE", target = ENTITY))
    private int mysticalagricultureexpanded$moveMobRight(int x1) {
        return MachineScreenLayout.workX(this.getClass(), x1);
    }

    @ModifyArg(method = "extractEntityPreview", index = 8, at = @At(value = "INVOKE", target = ENTITY))
    private int mysticalagricultureexpanded$moveMobBottom(int y1) {
        return MachineScreenLayout.workY(this.getClass(), y1);
    }
}
