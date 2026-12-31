package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.client.WornFraming;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Frames the pieces this feature reshapes or adds to, in previews of them worn: a helmet with horns lower and smaller,
 * so they fit too, and the reshaped helmet a little smaller, for its neck guard; a chestplate with shoulder plates
 * higher and smaller, so they fit as it turns; the reshaped leggings larger, as they stop above the feet; the reshaped
 * boots lower, as they stop lower on the shin.
 */
public enum DetailedArmorFraming implements WornFraming.Framer {
    INSTANCE;

    @Override
    public @Nullable WornFraming frame(ItemStack stack, EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> HelmetHornLayer.shows(stack) ? new WornFraming(1.875F, 46.0F)
                    : RingedHelmetLayer.shows(stack) ? new WornFraming(1.8125F, 47.0F) : null;
            case CHEST -> ShoulderPlateLayer.shows(stack) ? new WornFraming(1.22F, 33.0F) : null;
            case LEGS -> PlatedLeggingsLayer.shows(stack) ? new WornFraming(0.5F, 58.0F) : null;
            case FEET -> RingedBootsLayer.shows(stack) ? new WornFraming(0.16F, 62.0F) : null;
            default -> null;
        };
    }
}
