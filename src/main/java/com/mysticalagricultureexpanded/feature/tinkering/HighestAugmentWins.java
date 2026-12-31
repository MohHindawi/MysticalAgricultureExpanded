package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.AugmentAttributeModifier;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import com.blakebr0.mysticalagriculture.augment.AbsorptionAugment;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.tinkering.mixin.AbsorptionAugmentAccessor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * With {@code AugmentStacking.highestWins}, the higher of two Strength or two Absorption augments is the one that
 * works, as for every other augment of MA that doesn't stack. In MA it's the earlier one: Strength's share one
 * attribute modifier id, so of two on a tool only the first slot's is added; Absorption's share one timer, so the
 * first to tick sets it.
 */
public final class HighestAugmentWins {
    /** Listens on the game bus while {@link ModConfigs#highestAugmentWins()} is on. */
    public static void register(IEventBus bus) {
        if (ModConfigs.highestAugmentWins())
            bus.register(new HighestAugmentWins());
    }

    /**
     * Swaps the attribute modifier MA added for an item's augments, where two of its augments give one with the same
     * id, for the largest of them. Runs after MA's handler has added them, in slot order.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        var stack = event.getItemStack();
        if (!ModConfigs.highestAugmentWins() || !(stack.getItem() instanceof ITinkerable))
            return;

        var byId = new LinkedHashMap<Object, List<AugmentAttributeModifier>>();
        for (var augment : AugmentUtils.getAugments(stack)) {
            if (!AugmentKind.of(augment).fromMysticalAgriculture())
                continue;
            for (var modifier : augment.getAttributeModifiers())
                byId.computeIfAbsent(List.of(modifier.attribute(), modifier.modifier().id()), key -> new ArrayList<>()).add(modifier);
        }
        for (var modifiers : byId.values()) {
            if (modifiers.size() < 2)
                continue;
            var largest = modifiers.stream().max(Comparator.comparingDouble(modifier -> modifier.modifier().amount())).orElseThrow();
            if (largest != modifiers.getFirst())
                event.replaceModifier(largest.attribute(), largest.modifier(), largest.slot());
        }
    }

    /** Whether the player wears an Absorption augment of a higher level than {@code augment}, which then gives way. */
    public static boolean outranked(AbsorptionAugment augment, Player player) {
        if (!ModConfigs.highestAugmentWins())
            return false;
        int level = amplifier(augment);
        return AugmentUtils.getArmorAugments(player).stream()
                .anyMatch(other -> other instanceof AbsorptionAugment absorption && amplifier(absorption) > level);
    }

    private static int amplifier(AbsorptionAugment augment) {
        return ((AbsorptionAugmentAccessor) augment).mysticalagricultureexpanded$amplifier();
    }
}
