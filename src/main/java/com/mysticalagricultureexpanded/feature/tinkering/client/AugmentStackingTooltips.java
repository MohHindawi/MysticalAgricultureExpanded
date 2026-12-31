package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.tinkering.AugmentType;
import com.blakebr0.mysticalagriculture.api.tinkering.IAugmentProvider;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentKind;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;

/**
 * With {@code AugmentStacking.enabled}, a Mystical Agriculture augment's tooltip says whether more than one of its kind
 * does anything, so players don't craft several to find out. Armor augments of a kind that doesn't stack count once
 * across all the armor a player wears: they share one attribute modifier, one ability, one timer or one potion effect,
 * whichever pieces they're on. Augments of another mod are left alone, since how they behave isn't known.
 */
public final class AugmentStackingTooltips {
    private static final Set<AugmentType> ARMOR = EnumSet.of(AugmentType.ARMOR, AugmentType.HELMET, AugmentType.CHESTPLATE,
            AugmentType.LEGGINGS, AugmentType.BOOTS);
    private static final String KEY = "tooltip.mysticalagricultureexpanded.augment_stacking.";

    private AugmentStackingTooltips() { }

    /** Registers the handler on the game event bus, unless the option is off. */
    public static void register(IEventBus bus) {
        if (ModConfigs.augmentStackingTooltipsEnabled())
            bus.register(AugmentStackingTooltips.class);
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().getItem() instanceof IAugmentProvider provider) {
            var line = line(provider.getAugment());
            if (line != null)
                event.getToolTip().add(line);
        }
    }

    /** Whether more than one of the augment's kind does anything, or nothing for an augment of another mod. */
    static @Nullable Component line(Augment augment) {
        var kind = AugmentKind.of(augment);
        if (!kind.fromMysticalAgriculture())
            return null;
        if (kind.stacks())
            return Component.translatable(KEY + "stacks").withStyle(ChatFormatting.GREEN);
        boolean armor = augment.getAugmentTypes().stream().anyMatch(ARMOR::contains);
        return Component.translatable(KEY + (armor ? "armor" : "tool")).withStyle(ChatFormatting.GOLD);
    }
}
