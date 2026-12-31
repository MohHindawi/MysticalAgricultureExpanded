package com.mysticalagricultureexpanded.feature.wateringcan.client;

import com.blakebr0.cucumber.item.BaseWateringCanItem;
import com.mojang.serialization.MapCodec;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Item model condition {@code mysticalagricultureexpanded:watering_can_filled}: whether a watering can is filled and
 * {@code WateringCans.showFilled} is on. This mod's item models of MA's watering cans
 * ({@code assets/mysticalagriculture/items}) show MA's model when it's false, and the same model with water along the
 * top of the can when it's true.
 */
public record WateringCanFilled() implements ConditionalItemModelProperty {
    public static final Identifier ID = MysticalAgricultureExpanded.resource("watering_can_filled");
    public static final MapCodec<WateringCanFilled> MAP_CODEC = MapCodec.unit(new WateringCanFilled());

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
        return ModConfigs.wateringCansShowFilled() && BaseWateringCanItem.isFilled(stack);
    }

    @Override
    public MapCodec<WateringCanFilled> type() {
        return MAP_CODEC;
    }
}
