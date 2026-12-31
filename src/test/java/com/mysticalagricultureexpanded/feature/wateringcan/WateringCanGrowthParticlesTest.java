package com.mysticalagricultureexpanded.feature.wateringcan;

import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;

import static com.mysticalagricultureexpanded.testing.TestConfig.with;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Which blocks a watering can's growth tick puts sparkles on. */
class WateringCanGrowthParticlesTest {
    private static final BlockState YOUNG_WHEAT = Blocks.WHEAT.defaultBlockState();
    private static final BlockState GROWN_WHEAT = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);

    @Test
    void growingPlantsGetSparkles() {
        assertTrue(WateringCanGrowthParticles.shows(YOUNG_WHEAT), "young wheat");
        assertTrue(WateringCanGrowthParticles.shows(Blocks.OAK_SAPLING.defaultBlockState()), "sapling");
        assertTrue(WateringCanGrowthParticles.shows(Blocks.PUMPKIN_STEM.defaultBlockState()), "stem");
        assertTrue(WateringCanGrowthParticles.shows(Blocks.CHORUS_FLOWER.defaultBlockState()), "chorus flower");
    }

    @Test
    void grownPlantsAndGroundGetNone() {
        assertFalse(WateringCanGrowthParticles.shows(GROWN_WHEAT), "grown wheat");
        assertFalse(WateringCanGrowthParticles.shows(Blocks.CHORUS_FLOWER.defaultBlockState().setValue(ChorusFlowerBlock.AGE, 5)), "dead chorus flower");
        assertFalse(WateringCanGrowthParticles.shows(Blocks.GRASS_BLOCK.defaultBlockState()), "grass");
        assertFalse(WateringCanGrowthParticles.shows(Blocks.MOSS_BLOCK.defaultBlockState()), "moss");
        assertFalse(WateringCanGrowthParticles.shows(Blocks.MYCELIUM.defaultBlockState()), "mycelium");
    }

    @Test
    void withoutOnlyGrowingPlantsEveryTickedBlockGetsThem() {
        with(ModConfigs.WATERING_CAN_PARTICLES_ONLY_GROWING, false, () -> {
            assertTrue(WateringCanGrowthParticles.shows(GROWN_WHEAT), "grown wheat");
            assertTrue(WateringCanGrowthParticles.shows(Blocks.GRASS_BLOCK.defaultBlockState()), "grass");
            assertTrue(WateringCanGrowthParticles.shows(Blocks.MYCELIUM.defaultBlockState()), "mycelium");
        });
    }

    @Test
    void offNothingGetsThem() {
        with(ModConfigs.WATERING_CAN_GROWTH_PARTICLES, false, () -> assertFalse(WateringCanGrowthParticles.shows(YOUNG_WHEAT)));
        with(ModConfigs.WATERING_CAN_CHANGES_ENABLED, false, () -> assertFalse(WateringCanGrowthParticles.shows(YOUNG_WHEAT)));
        with(ModConfigs.WATERING_CAN_PARTICLES_ONLY_GROWING, false, () ->
                with(ModConfigs.WATERING_CAN_GROWTH_PARTICLES, false, () -> assertFalse(WateringCanGrowthParticles.shows(GROWN_WHEAT))));
    }
}
