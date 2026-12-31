package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Changes a screen's height, which vanilla keeps final; for {@code MachineScreenLayout}, which makes screens shorter. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Mutable
    @Accessor("imageHeight")
    void mysticalagricultureexpanded$setImageHeight(int imageHeight);
}
