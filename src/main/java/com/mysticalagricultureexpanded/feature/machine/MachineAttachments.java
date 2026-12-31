package com.mysticalagricultureexpanded.feature.machine;

import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.redstone.PulseState;
import com.mysticalagricultureexpanded.feature.machine.sides.SideConfig;
import com.mysticalagricultureexpanded.init.ModAttachmentTypes;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The data this mod stores on MA's and Mystical Automation's machines. */
public final class MachineAttachments {
    /**
     * A machine's redstone mode under full redstone control. Only set once a player picks one, so machines nobody
     * changed follow {@code Machines.defaultRedstoneMode}. Saved with the machine and sent to clients for its screen.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RedstoneMode>> REDSTONE_MODE = ModAttachmentTypes.REGISTRY.register("redstone_mode",
            () -> AttachmentType.builder(() -> RedstoneMode.PAUSE_WHEN_POWERED)
                    .serialize(RedstoneMode.CODEC.fieldOf("mode"))
                    .sync(RedstoneMode.STREAM_CODEC)
                    .build());

    /** A machine's pulse charge in {@link RedstoneMode#PULSE}. Saved with the machine; clients don't need it. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PulseState>> PULSE_STATE = ModAttachmentTypes.REGISTRY.register("pulse_state",
            () -> AttachmentType.builder(() -> PulseState.NONE)
                    .serialize(PulseState.CODEC)
                    .build());

    /**
     * A machine's side configuration. Only set once a player changes it, and not saved while it's back to the default,
     * so machines nobody configured work as in their own mods. Sent to clients for the Sides tab.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SideConfig>> SIDE_CONFIG = ModAttachmentTypes.REGISTRY.register("side_config",
            () -> AttachmentType.builder(() -> SideConfig.DEFAULT)
                    .serialize(SideConfig.CODEC, config -> !config.isDefault())
                    .sync(SideConfig.STREAM_CODEC)
                    .build());

    private MachineAttachments() { }

    /** Loads this class, which adds its attachments to the register. Call it before the registry events. */
    public static void init() { }
}
