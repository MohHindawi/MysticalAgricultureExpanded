package com.mysticalagricultureexpanded.feature.wateringcan.mixin.client;

import com.blakebr0.cucumber.client.sound.WateringCanSound;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.wateringcan.WateringCanSoundLevels;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cucumber's looping watering sound, which every watering can of MA plays while it waters: softer with
 * {@code WateringCans.softerSound} ({@link WateringCanSoundLevels}). The game reads a ticking sound's volume and pitch
 * again after each tick, so the fade-in takes effect while it plays.
 */
@Mixin(WateringCanSound.class)
public abstract class WateringCanSoundMixin extends AbstractTickableSoundInstance {
    /** Ticks since the sound started. */
    @Unique
    private int mysticalagricultureexpanded$ticks;

    private WateringCanSoundMixin(SoundEvent event, SoundSource source, RandomSource random) {
        super(event, source, random);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mysticalagricultureexpanded$startSofter(Player player, CallbackInfo ci) {
        if (!ModConfigs.wateringCansSofterSound())
            return;

        this.volume = WateringCanSoundLevels.volume(0);
        this.pitch = WateringCanSoundLevels.pitch();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void mysticalagricultureexpanded$fadeIn(CallbackInfo ci) {
        if (!ModConfigs.wateringCansSofterSound())
            return;

        this.volume = WateringCanSoundLevels.volume(++this.mysticalagricultureexpanded$ticks);
    }
}
