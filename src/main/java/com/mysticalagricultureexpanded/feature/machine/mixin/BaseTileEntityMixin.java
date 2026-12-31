package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.cucumber.tileentity.BaseTileEntity;
import com.mysticalagricultureexpanded.feature.machine.MachineClientSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Skips the client updates of MA's machines that nothing on the client reads ({@link MachineClientSync}). */
@Mixin(BaseTileEntity.class)
public abstract class BaseTileEntityMixin {
    @Inject(method = "dispatchIfChanged", at = @At("HEAD"), cancellable = true)
    private void mysticalagricultureexpanded$skipUnreadDispatch(CallbackInfo ci) {
        if (!MachineClientSync.shouldDispatch((BaseTileEntity) (Object) this)) {
            ci.cancel();
        }
    }
}
