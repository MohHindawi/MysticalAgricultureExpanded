package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.lib.redstone.PulseState;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMode;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** NeoForge data attachments: extra data this mod stores on other mods' block entities. */
public final class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> REGISTRY = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MysticalAgricultureExpanded.MOD_ID);

    /**
     * A machine's redstone mode under full redstone control. Only set once a player picks one, so machines nobody
     * changed follow {@code Machines.defaultRedstoneMode}. Saved with the machine and sent to clients for its screen.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RedstoneMode>> REDSTONE_MODE = REGISTRY.register("redstone_mode",
            () -> AttachmentType.builder(() -> RedstoneMode.PAUSE_WHEN_POWERED)
                    .serialize(RedstoneMode.CODEC.fieldOf("mode"))
                    .sync(RedstoneMode.STREAM_CODEC)
                    .build());

    /** A machine's pulse charge in {@link RedstoneMode#PULSE}. Saved with the machine; clients don't need it. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PulseState>> PULSE_STATE = REGISTRY.register("pulse_state",
            () -> AttachmentType.builder(() -> PulseState.NONE)
                    .serialize(PulseState.CODEC)
                    .build());

    private ModAttachmentTypes() { }
}
