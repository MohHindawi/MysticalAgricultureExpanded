package com.mysticalagricultureexpanded.feature.machine.redstone;

import com.mysticalagricultureexpanded.feature.machine.MachineAttachments;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/**
 * Which redstone control the machines have, chosen by the config ({@link ModConfigs#redstoneControl()}). Each level
 * decides the {@link RedstoneMode} a machine works by.
 */
public enum RedstoneControl {
    /** Every machine has its own mode, set from a tab on its screen; untouched ones use the configured default. */
    FULL {
        @Override
        public RedstoneMode modeOf(@Nullable BlockEntity tile, boolean ownControl) {
            var mode = tile == null ? null : tile.getExistingDataOrNull(MachineAttachments.REDSTONE_MODE);
            return mode != null ? mode : ModConfigs.defaultRedstoneMode();
        }
    },
    /** Every machine pauses while it gets a signal. */
    BASIC {
        @Override
        public RedstoneMode modeOf(@Nullable BlockEntity tile, boolean ownControl) {
            return RedstoneMode.PAUSE_WHEN_POWERED;
        }
    },
    /** As in their own mods: only the machines that already paused on a signal do. */
    NATIVE {
        @Override
        public RedstoneMode modeOf(@Nullable BlockEntity tile, boolean ownControl) {
            return ownControl ? RedstoneMode.PAUSE_WHEN_POWERED : RedstoneMode.IGNORE;
        }
    };

    /** The redstone control the config gives the machines. */
    public static RedstoneControl current() {
        if (ModConfigs.machinesFullRedstoneControl())
            return FULL;
        return ModConfigs.machinesBasicRedstoneControl() ? BASIC : NATIVE;
    }

    /**
     * The mode this machine works by.
     *
     * @param ownControl whether the machine pauses on redstone in its own mod
     */
    public abstract RedstoneMode modeOf(@Nullable BlockEntity tile, boolean ownControl);
}
