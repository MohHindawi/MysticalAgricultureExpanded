package com.mysticalagricultureexpanded.feature.armor.mixin.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/** A renderer's layers, which vanilla keeps protected; for {@code ArmorPieceLayer}, to find the armor layer. */
@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererAccessor {
    @Accessor("layers")
    List<RenderLayer<?, ?>> mysticalagricultureexpanded$getLayers();
}
