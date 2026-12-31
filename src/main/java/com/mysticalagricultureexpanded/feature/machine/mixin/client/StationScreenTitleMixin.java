package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import com.blakebr0.mysticalagriculture.client.screen.EnchanterScreen;
import com.blakebr0.mysticalagriculture.client.screen.TinkeringTableScreen;
import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout;
import com.mysticalagricultureexpanded.config.ModConfigs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * With {@code Machines.rearrangeScreens}, lowers the title of MA's Enchanter and Tinkering Table screens to where the
 * rearranged machine screens have theirs, so all of MA's screens match. Nothing else on them moves.
 */
@Mixin({EnchanterScreen.class, TinkeringTableScreen.class})
public abstract class StationScreenTitleMixin {
    @ModifyArg(method = "extractLabels", index = 3, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"))
    private int mysticalagricultureexpanded$titleY(int y) {
        return ModConfigs.machinesRearrangeScreens() ? MachineScreenLayout.TITLE_Y : y;
    }
}
