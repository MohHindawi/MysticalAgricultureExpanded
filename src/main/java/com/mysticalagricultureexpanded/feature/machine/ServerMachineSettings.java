package com.mysticalagricultureexpanded.feature.machine;

import com.mysticalagricultureexpanded.config.RedstoneMode;
import org.jspecify.annotations.Nullable;

/**
 * The machine settings of the server the client is playing on, as the server sent them when the player joined
 * ({@code MachineSettingsPayload}). Used by machine screens. Empty while not connected.
 */
public final class ServerMachineSettings {
    private static volatile @Nullable Settings current;

    private record Settings(boolean fullRedstoneControl, RedstoneMode defaultRedstoneMode, boolean showWorkingArea,
                            boolean sideConfiguration, boolean autoTransfer) { }

    private ServerMachineSettings() { }

    public static void set(boolean fullRedstoneControl, RedstoneMode defaultRedstoneMode, boolean showWorkingArea,
                           boolean sideConfiguration, boolean autoTransfer) {
        current = new Settings(fullRedstoneControl, defaultRedstoneMode, showWorkingArea, sideConfiguration, autoTransfer);
    }

    public static void clear() {
        current = null;
    }

    /** Whether the server gives machines a redstone mode each. */
    public static boolean hasFullRedstoneControl() {
        var settings = current;
        return settings != null && settings.fullRedstoneControl();
    }

    /** The mode of machines nobody has set one for on the server. */
    public static RedstoneMode defaultRedstoneMode() {
        var settings = current;
        return settings != null ? settings.defaultRedstoneMode() : RedstoneMode.PAUSE_WHEN_POWERED;
    }

    /** Whether the server shows players the working areas of machines. */
    public static boolean showsWorkingArea() {
        var settings = current;
        return settings != null && settings.showWorkingArea();
    }

    /** Whether the server lets players configure machines' sides. */
    public static boolean hasSideConfiguration() {
        var settings = current;
        return settings != null && settings.sideConfiguration();
    }

    /** Whether the server lets machines move items through their configured sides themselves. */
    public static boolean hasAutoTransfer() {
        var settings = current;
        return settings != null && settings.autoTransfer();
    }
}
