package com.mysticalagricultureexpanded.lib.redstone;

import org.jspecify.annotations.Nullable;

/**
 * The redstone settings of the server the client is playing on, as the server sent them when the player joined
 * ({@code RedstoneSettingsPayload}). Used by machine screens. Empty while not connected.
 */
public final class ServerRedstoneSettings {
    private static volatile @Nullable Settings current;

    private record Settings(boolean fullControl, RedstoneMode defaultMode) { }

    private ServerRedstoneSettings() { }

    public static void set(boolean fullControl, RedstoneMode defaultMode) {
        current = new Settings(fullControl, defaultMode);
    }

    public static void clear() {
        current = null;
    }

    /** Whether the server gives machines a redstone mode each. */
    public static boolean hasFullControl() {
        var settings = current;
        return settings != null && settings.fullControl();
    }

    /** The mode of machines nobody has set one for on the server. */
    public static RedstoneMode defaultMode() {
        var settings = current;
        return settings != null ? settings.defaultMode() : RedstoneMode.PAUSE_WHEN_POWERED;
    }
}
