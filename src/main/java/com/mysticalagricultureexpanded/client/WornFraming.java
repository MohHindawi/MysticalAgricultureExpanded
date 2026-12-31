package com.mysticalagricultureexpanded.client;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * How an armor piece is framed in a preview of it worn, as the Augmenting Table's showcase: the point of the body
 * centred in it, in blocks above the feet, and the size, in pixels to the block, that keeps the piece inside it as it
 * turns. A feature that changes how pieces look worn {@linkplain #addFramer adds a framer} for them.
 */
public record WornFraming(float focus, float scale) {
    private static final List<Framer> FRAMERS = new CopyOnWriteArrayList<>();

    /** Adds a framer, if it isn't already. */
    public static void addFramer(Framer framer) {
        ((CopyOnWriteArrayList<Framer>) FRAMERS).addIfAbsent(framer);
    }

    /** The framing the first framer that frames this piece, worn in this slot, gives it. */
    public static Optional<WornFraming> framed(ItemStack stack, EquipmentSlot slot) {
        for (var framer : FRAMERS) {
            var framing = framer.frame(stack, slot);
            if (framing != null)
                return Optional.of(framing);
        }
        return Optional.empty();
    }

    /** Frames the pieces a feature changes. */
    @FunctionalInterface
    public interface Framer {
        /** This piece's framing, worn in this slot, or nothing if it looks as it does without the feature. */
        @Nullable WornFraming frame(ItemStack stack, EquipmentSlot slot);
    }
}
