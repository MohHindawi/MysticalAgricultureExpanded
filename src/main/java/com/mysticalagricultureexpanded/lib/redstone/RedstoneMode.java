package com.mysticalagricultureexpanded.lib.redstone;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jspecify.annotations.Nullable;

/** How a machine reacts to redstone under full redstone control ({@link RedstoneControl#FULL}). */
public enum RedstoneMode implements StringRepresentable {
    /** Works with or without a signal. */
    IGNORE("ignore"),
    /** Works until it gets a signal. What basic redstone control does for every machine. */
    PAUSE_WHEN_POWERED("pause_when_powered"),
    /** Works only while it gets a signal. */
    RUN_WHEN_POWERED("run_when_powered"),
    /** Never works. */
    OFF("off");

    public static final Codec<RedstoneMode> CODEC = StringRepresentable.fromEnum(RedstoneMode::values);
    public static final StreamCodec<FriendlyByteBuf, RedstoneMode> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(RedstoneMode.class);

    private static final RedstoneMode[] VALUES = values();

    private final String name;

    RedstoneMode(String name) {
        this.name = name;
    }

    /** The mode with this serialized name, or {@code null} if there's none. */
    public static @Nullable RedstoneMode byName(String name) {
        for (var mode : VALUES) {
            if (mode.name.equals(name))
                return mode;
        }

        return null;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    /** Whether the machine's work depends on the signal, so it has to be checked at all. */
    public boolean readsSignal() {
        return this == PAUSE_WHEN_POWERED || this == RUN_WHEN_POWERED;
    }

    /** Whether the machine may work with this signal. */
    public boolean allowsWork(boolean powered) {
        return switch (this) {
            case IGNORE -> true;
            case PAUSE_WHEN_POWERED -> !powered;
            case RUN_WHEN_POWERED -> powered;
            case OFF -> false;
        };
    }

    public RedstoneMode next() {
        return VALUES[(this.ordinal() + 1) % VALUES.length];
    }

    public RedstoneMode previous() {
        return VALUES[(this.ordinal() + VALUES.length - 1) % VALUES.length];
    }

    public Component displayName() {
        return Component.translatable("redstone_mode.mysticalagricultureexpanded." + this.name);
    }

    public Component description() {
        return Component.translatable("redstone_mode.mysticalagricultureexpanded." + this.name + ".desc");
    }
}
