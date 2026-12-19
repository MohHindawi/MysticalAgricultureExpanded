package com.mysticalagricultureexpanded.lib;

import com.blakebr0.mysticalagriculture.api.registry.IMobSoulTypeRegistry;

/**
 * Mob soul types (which mobs fill Soul Jars, used to craft mob seeds) added through the MA API.
 * These callbacks run very early, from MA's mod constructor, before any registry events.
 * <p>
 * Example:
 * <pre>{@code
 * public static final MobSoulType BREEZE = new MobSoulType(MysticalAgricultureExpanded.resource("breeze"),
 *         Identifier.withDefaultNamespace("breeze"), 8, 0xA9B6E0);
 * }</pre>
 * Use {@code registry.addEntityTo(type, entityId)} in the post hook to add extra mobs to an existing soul type.
 */
public final class ModMobSoulTypes {
    public static void onRegisterMobSoulTypes(IMobSoulTypeRegistry registry) {
        // registry.register(BREEZE);
    }

    public static void onPostRegisterMobSoulTypes(IMobSoulTypeRegistry registry) {
    }
}
