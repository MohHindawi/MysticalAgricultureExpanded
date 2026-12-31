package com.mysticalagricultureexpanded.feature.armor.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * Which of MA's worn armor pieces this mod draws reshaped, in their place, so the armor layer leaves them out: the
 * Awakened Supremium helmet when {@link RingedHelmetLayer} draws it, the chestplate when {@link ChainmailChestplateLayer}
 * does, the leggings when {@link PlatedLeggingsLayer} does, and the boots when {@link RingedBootsLayer} does. Their
 * trims go with them.
 */
public final class ReshapedArmor {
    private ReshapedArmor() { }

    /** Whether the armor layer should leave out what this wearer has on in {@code slot}, as it's drawn reshaped. */
    public static boolean replaces(HumanoidRenderState state, EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> RingedHelmetLayer.shows(state);
            case CHEST -> ChainmailChestplateLayer.shows(state);
            case LEGS -> PlatedLeggingsLayer.shows(state);
            case FEET -> RingedBootsLayer.shows(state);
            default -> false;
        };
    }
}
