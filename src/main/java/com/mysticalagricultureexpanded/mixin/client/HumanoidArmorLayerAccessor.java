package com.mysticalagricultureexpanded.mixin.client;

import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The armor layer's adult models, which vanilla keeps private; for {@code ShoulderPlateLayer}, to pose its plates. */
@Mixin(HumanoidArmorLayer.class)
public interface HumanoidArmorLayerAccessor {
    @Accessor("modelSet")
    ArmorModelSet<?> mysticalagricultureexpanded$getModelSet();
}
