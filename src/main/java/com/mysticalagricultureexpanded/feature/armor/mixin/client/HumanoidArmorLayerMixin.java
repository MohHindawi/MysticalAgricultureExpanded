package com.mysticalagricultureexpanded.feature.armor.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticalagricultureexpanded.feature.armor.client.ReshapedArmor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Leaves out the armor pieces this mod draws reshaped in their place (see {@link ReshapedArmor}). */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @Inject(method = "renderArmorPiece", at = @At("HEAD"), cancellable = true)
    private void mysticalagricultureexpanded$leaveOutReshaped(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack, EquipmentSlot slot,
                                                              int lightCoords, HumanoidRenderState state, CallbackInfo ci) {
        if (ReshapedArmor.replaces(state, slot))
            ci.cancel();
    }
}
