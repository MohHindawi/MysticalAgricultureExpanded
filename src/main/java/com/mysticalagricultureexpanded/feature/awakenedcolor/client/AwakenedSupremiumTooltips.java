package com.mysticalagricultureexpanded.feature.awakenedcolor.client;

import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;

/**
 * With {@code AwakenedSupremiumColor}, shows the values Mystical Agriculture colors in Supremium's red in the tooltips
 * of Awakened Supremium items and blocks (any item whose id contains {@code awakened_supremium}) in Awakened
 * Supremium's orange instead: ranges, machine upgrade stats. Tiers stay red, since Awakened Supremium is still tier 5.
 * Whole lines in red, like a disabled warning, stay red; only values inside a line change.
 */
public final class AwakenedSupremiumTooltips {
    private static final String ITEM_ID_PART = "awakened_supremium";
    /** MA's "Tier: %s" line, on gear and farmland. */
    private static final String TIER_KEY = "tooltip.mysticalagriculture.tier";
    private static final int RED = ChatFormatting.RED.getColor();

    private final TextColor color;

    private AwakenedSupremiumTooltips(int rgb) {
        this.color = TextColor.fromRgb(rgb);
    }

    /** Registers the handler on the game event bus, unless the option is off. */
    public static void register(IEventBus bus) {
        ModConfigs.awakenedSupremiumTooltipColor().ifPresent(rgb -> bus.register(new AwakenedSupremiumTooltips(rgb)));
    }

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        var id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (!id.getPath().contains(ITEM_ID_PART))
            return;

        event.getToolTip().replaceAll(line -> isTierLine(line) ? line : this.recolor(line, false));
    }

    /** The component with its red parts in orange, or the same component when it has none. */
    private Component recolor(Component component, boolean recolorSelf) {
        var contents = component.getContents();
        var newContents = contents instanceof TranslatableContents translatable ? this.recolorArgs(translatable) : contents;

        var style = component.getStyle();
        var newStyle = recolorSelf && this.isRed(style) ? style.withColor(this.color) : style;

        var siblings = component.getSiblings();
        var newSiblings = new ArrayList<Component>(siblings.size());
        boolean siblingChanged = false;
        for (var sibling : siblings) {
            var newSibling = this.recolor(sibling, true);
            newSiblings.add(newSibling);
            siblingChanged |= newSibling != sibling;
        }

        if (newContents == contents && newStyle == style && !siblingChanged)
            return component;

        var copy = MutableComponent.create(newContents).setStyle(newStyle);
        newSiblings.forEach(copy::append);
        return copy;
    }

    private TranslatableContents recolorArgs(TranslatableContents contents) {
        var args = contents.getArgs();
        var newArgs = args.clone();
        boolean changed = false;
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof Component arg) {
                newArgs[i] = this.recolor(arg, true);
                changed |= newArgs[i] != arg;
            }
        }

        return changed ? new TranslatableContents(contents.getKey(), contents.getFallback(), newArgs) : contents;
    }

    private static boolean isTierLine(Component line) {
        return line.getContents() instanceof TranslatableContents translatable && TIER_KEY.equals(translatable.getKey());
    }

    private boolean isRed(Style style) {
        var color = style.getColor();
        return color != null && color.getValue() == RED;
    }
}
