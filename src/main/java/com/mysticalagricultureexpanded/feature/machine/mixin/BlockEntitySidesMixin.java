package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.mysticalagricultureexpanded.feature.machine.sides.MachineSides;
import com.mysticalagricultureexpanded.feature.machine.sides.SideStateHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells {@link MachineSides} when a machine's block changes to another state of itself, such as when it turns. */
@Mixin(BlockEntity.class)
public abstract class BlockEntitySidesMixin {
    @Shadow
    public abstract BlockState getBlockState();

    @Inject(method = "setBlockState", at = @At("HEAD"))
    private void mysticalagricultureexpanded$blockStateChanged(BlockState state, CallbackInfo ci) {
        if (this instanceof SideStateHolder)
            MachineSides.blockStateChanged((BlockEntity) (Object) this, this.getBlockState(), state);
    }
}
