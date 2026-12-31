package com.mysticalagricultureexpanded.config;

import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTables;
import com.mysticalagricultureexpanded.feature.accelerator.AcceleratorBlocks;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.mysticalagricultureexpanded.testing.TestConfig.with;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The flags that hide a feature's items from the creative tab and JEI, and gate its recipes. */
class ModFeatureFlagsTest {
    @BeforeAll
    static void bindItems() {
        TestItems.bind();
    }

    @ParameterizedTest
    @EnumSource(DenseAcceleratorTier.class)
    void denseAcceleratorItemNeedsItsTiersFlag(DenseAcceleratorTier tier) {
        var item = AcceleratorBlocks.DENSE_GROWTH_ACCELERATORS.get(tier).get().asItem();
        assertArrayEquals(new Object[] { ModFeatureFlags.denseAccelerator(tier) }, ModFeatureFlags.forItem(item));
    }

    @Test
    void otherItemsNeedNoFlag() {
        assertEquals(0, ModFeatureFlags.forItem(Items.STICK).length);
        assertEquals(0, ModFeatureFlags.forItem(Items.STONE).length, "a block that isn't one of ours");
    }

    @Test
    void denseAcceleratorFlagFollowsTheConfig() {
        var flag = ModFeatureFlags.denseAccelerator(DenseAcceleratorTier.PRUDENTIUM);
        assertEquals("mysticalagricultureexpanded:dense_prudentium_growth_accelerator", flag.getId().toString());
        assertTrue(flag.isEnabled());
        with(ModConfigs.denseAccelerator(DenseAcceleratorTier.PRUDENTIUM).enabled(), false, () -> assertFalse(flag.isEnabled()));
        with(ModConfigs.DENSE_ACCELERATORS_ENABLED, false, () -> assertFalse(flag.isEnabled()));
    }

    @Test
    void tinkeringTableFlagIsOffWhileTheTableIsHidden() {
        var flag = ModFeatureFlags.TINKERING_TABLE;
        assertEquals("mysticalagricultureexpanded:tinkering_table", flag.getId().toString());
        assertFalse(flag.isEnabled(), "hidden by default");
        with(ModConfigs.TINKERING_TABLE_HIDE_TABLE, false, () -> assertTrue(flag.isEnabled()));
        with(ModConfigs.TINKERING_TABLE_CHANGES_ENABLED, false, () -> assertTrue(flag.isEnabled()));
    }

    @Test
    void augmentingTableFlagFollowsTheConfig() {
        var flag = ModFeatureFlags.AUGMENTING_TABLE;
        assertEquals("mysticalagricultureexpanded:augmenting_table", flag.getId().toString());
        assertTrue(flag.isEnabled());
        with(ModConfigs.AUGMENTING_TABLE_ENABLED, false, () -> assertFalse(flag.isEnabled()));
    }

    @Test
    void augmentingTableItemNeedsItsFlag() {
        assertArrayEquals(new Object[] { ModFeatureFlags.AUGMENTING_TABLE }, ModFeatureFlags.forItem(AugmentingTables.BLOCK.get().asItem()));
    }
}
