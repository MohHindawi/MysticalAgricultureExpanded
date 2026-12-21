package com.mysticalagricultureexpanded.lib.redstone;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** Whether redstone lets a machine work, and if not, why. Shown by the Jade integration. */
public enum RedstoneStatus implements StringRepresentable {
    /** Redstone doesn't stop it. */
    ALLOWED("allowed"),
    /** It pauses while powered and has a signal. */
    DISABLED_BY_SIGNAL("disabled_by_signal"),
    /** It runs only while powered and has no signal. */
    WAITING_FOR_SIGNAL("waiting_for_signal"),
    /** Its mode is {@link RedstoneMode#OFF}. */
    TURNED_OFF("turned_off");

    private final String name;

    RedstoneStatus(String name) {
        this.name = name;
    }

    /** The status of a machine in this mode with this signal. */
    public static RedstoneStatus of(RedstoneMode mode, boolean powered) {
        if (mode.allowsWork(powered))
            return ALLOWED;

        return switch (mode) {
            case OFF -> TURNED_OFF;
            case RUN_WHEN_POWERED -> WAITING_FOR_SIGNAL;
            default -> DISABLED_BY_SIGNAL;
        };
    }

    public static RedstoneStatus byName(String name) {
        for (var status : values()) {
            if (status.name.equals(name))
                return status;
        }

        return ALLOWED;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public Component displayName() {
        return Component.translatable("redstone_status.mysticalagricultureexpanded." + this.name);
    }
}
