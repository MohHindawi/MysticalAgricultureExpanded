package com.mysticalagricultureexpanded.feature.wateringcan;

import com.mysticalagricultureexpanded.config.ModConfigs;
import org.junit.jupiter.api.Test;

import static com.mysticalagricultureexpanded.testing.TestConfig.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The softer watering sound: quieter, a little deeper, fading in. */
class WateringCanSoundLevelsTest {
    private static final float DELTA = 1e-6f;

    @Test
    void fadesInOverTheConfiguredTicksThenHolds() {
        // Defaults: volume 0.25 (MA plays it at 0.5), fading in over 10 ticks.
        assertEquals(0.25f / 11, WateringCanSoundLevels.volume(0), DELTA, "starts quiet but not silent");
        assertEquals(0.25f * 6 / 11, WateringCanSoundLevels.volume(5), DELTA, "halfway");
        assertEquals(0.25f * 10 / 11, WateringCanSoundLevels.volume(9), DELTA, "last tick of the fade");
        assertEquals(0.25f, WateringCanSoundLevels.volume(10), DELTA, "full");
        assertEquals(0.25f, WateringCanSoundLevels.volume(1000), DELTA, "stays full");
    }

    @Test
    void neverGetsQuieterWhileFading() {
        for (int tick = 0; tick < 20; tick++)
            assertTrue(WateringCanSoundLevels.volume(tick) <= WateringCanSoundLevels.volume(tick + 1), "tick " + tick);
    }

    @Test
    void noFadeStartsAtFullVolume() {
        with(ModConfigs.WATERING_CAN_SOUND_FADE_IN_TICKS, 0, () -> assertEquals(0.25f, WateringCanSoundLevels.volume(0), DELTA));
    }

    @Test
    void followsTheConfiguredVolumeAndPitch() {
        assertEquals(0.9f, WateringCanSoundLevels.pitch(), DELTA, "default pitch");
        with(ModConfigs.WATERING_CAN_SOUND_VOLUME, 0.5, () -> assertEquals(0.5f, WateringCanSoundLevels.volume(10), DELTA));
        with(ModConfigs.WATERING_CAN_SOUND_VOLUME, 0.0, () -> assertEquals(0f, WateringCanSoundLevels.volume(0), DELTA));
        with(ModConfigs.WATERING_CAN_SOUND_PITCH, 1.5, () -> assertEquals(1.5f, WateringCanSoundLevels.pitch(), DELTA));
    }
}
