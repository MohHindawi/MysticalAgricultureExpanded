package com.mysticalagricultureexpanded.feature.tooltipfullstops.client;

import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;

/**
 * With {@code TooltipFullStops.enabled}, takes the full stop off the end of each tooltip line of the items of the mods
 * in {@code TooltipFullStops.mods}, so Mystical Agriculture's lines ("Grants Strength I.") read like this mod's
 * ("Only the higher tier augment applies"). Full stops inside a line and an ellipsis at its end stay. Runs after every
 * other tooltip handler, so they still see the lines as their mod wrote them.
 */
public final class TrailingFullStops {
    private final Set<String> mods;

    private TrailingFullStops(Set<String> mods) {
        this.mods = mods;
    }

    /** Registers the handler on the game event bus, unless the option is off or names no mod. */
    public static void register(IEventBus bus) {
        var mods = ModConfigs.tooltipFullStopMods();
        if (!mods.isEmpty())
            bus.register(new TrailingFullStops(mods));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onItemTooltip(ItemTooltipEvent event) {
        var id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        if (this.mods.contains(id.getNamespace()))
            event.getToolTip().replaceAll(TrailingFullStops::strip);
    }

    /** The line without the full stop at its end, in the same styles, or the same line when it doesn't end in one. */
    static Component strip(Component line) {
        var text = line.getString();
        if (!text.endsWith(".") || text.endsWith(".."))
            return line;

        var pieces = new ArrayList<Piece>();
        line.visit((style, piece) -> {
            if (!piece.isEmpty())
                pieces.add(new Piece(style, piece));
            return Optional.empty();
        }, Style.EMPTY);

        var last = pieces.removeLast();
        pieces.add(new Piece(last.style(), last.text().substring(0, last.text().length() - 1)));
        MutableComponent stripped = Component.empty();
        for (var piece : pieces)
            if (!piece.text().isEmpty())
                stripped.append(Component.literal(piece.text()).setStyle(piece.style()));
        return stripped;
    }

    /** A run of a line's text in one style. */
    private record Piece(Style style, String text) { }
}
