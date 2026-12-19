package com.mysticalagricultureexpanded.lib;

import com.blakebr0.mysticalagriculture.api.registry.IAugmentRegistry;

/**
 * Augments (Tinkering Table upgrades for MA tools/armor) added through the MA API. Extend
 * {@code com.blakebr0.mysticalagriculture.api.tinkering.Augment} and override its hooks (onPlayerTick,
 * onHitEntity, onBlockBreak, getAttributeModifiers, ...). MA registers the augment item itself as
 * {@code mysticalagriculture:<name>_augment}.
 * <p>
 * Example:
 * <pre>{@code
 * public static final Augment EXAMPLE = new ExampleAugment(MysticalAgricultureExpanded.resource("example"), 3);
 * }</pre>
 */
public final class ModAugments {
    public static void onRegisterAugments(IAugmentRegistry registry) {
        // registry.register(EXAMPLE);
    }

    public static void onPostRegisterAugments(IAugmentRegistry registry) {
    }
}
