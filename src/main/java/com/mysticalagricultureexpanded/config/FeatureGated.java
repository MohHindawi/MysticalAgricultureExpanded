package com.mysticalagricultureexpanded.config;

import com.blakebr0.cucumber.util.FeatureFlag;

/**
 * Implemented by our blocks and items that belong to a feature that can be turned off in the config. Used to hide them
 * from the creative tab and JEI while their feature is off.
 */
public interface FeatureGated {
    FeatureFlag getFeatureFlag();
}
