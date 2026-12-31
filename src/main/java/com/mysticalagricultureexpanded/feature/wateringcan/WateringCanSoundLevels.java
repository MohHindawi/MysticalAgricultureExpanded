package com.mysticalagricultureexpanded.feature.wateringcan;

import com.mysticalagricultureexpanded.config.ModConfigs;

/**
 * Volume and pitch of the watering sound with {@code WateringCans.softerSound}: quieter and a little deeper than MA's,
 * fading in over {@code soundFadeInTicks} each time it starts, so starting and stopping a can over and over doesn't
 * click in at full volume. {@code WateringCanSoundMixin} applies them to Cucumber's {@code WateringCanSound}, which
 * MA plays at volume 0.5 and pitch 1 from the moment it starts.
 */
public final class WateringCanSoundLevels {
    private WateringCanSoundLevels() { }

    /**
     * The volume {@code ticks} ticks after the sound started (0 when it starts). It never starts at 0, as the game
     * doesn't start a sound that's silent.
     */
    public static float volume(int ticks) {
        float volume = ModConfigs.wateringCanSoundVolume();
        int fadeIn = ModConfigs.wateringCanSoundFadeInTicks();
        if (ticks >= fadeIn)
            return volume;

        return volume * (ticks + 1) / (fadeIn + 1);
    }

    public static float pitch() {
        return ModConfigs.wateringCanSoundPitch();
    }
}
