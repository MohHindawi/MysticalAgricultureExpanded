package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.List;

/**
 * Takes MA's Tinkering Table out of the creative tabs and JEI while {@link ModConfigs#tinkeringTableHidden()} is on.
 * Its recipe is overridden by one gated on {@code ModFeatureFlags.TINKERING_TABLE}. Placed tables keep working.
 */
public final class HiddenTinkeringTable {
    /** Listens on the mod bus while {@link ModConfigs#tinkeringTableHidden()} is on. */
    public static void register(IEventBus bus) {
        if (ModConfigs.tinkeringTableHidden())
            bus.register(new HiddenTinkeringTable());
    }

    /** Whether the stack is a Tinkering Table that should be hidden. */
    public static boolean hides(ItemStack stack) {
        return ModConfigs.tinkeringTableHidden() && stack.is(ModBlocks.TINKERING_TABLE.get().asItem());
    }

    /** The stacks JEI should leave out: the table while it's hidden, else none. */
    public static List<ItemStack> hiddenStacks() {
        return ModConfigs.tinkeringTableHidden() ? List.of(new ItemStack(ModBlocks.TINKERING_TABLE.get())) : List.of();
    }

    @SubscribeEvent
    public void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        event.removeIf(HiddenTinkeringTable::hides, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }
}
