package com.mysticalagricultureexpanded.data;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Data generation entrypoint, run with {@code ./gradlew runData}. Output goes to {@code src/generated/resources},
 * which is included in the built jar.
 */
public final class ModDataGenerators {
    @SubscribeEvent
    public void onGatherData(GatherDataEvent.Client event) {
        var generator = event.getGenerator();
        var packOutput = generator.getPackOutput();
        var lookupProvider = event.getLookupProvider();

        // event.addProvider(new ExampleRecipeProvider.Runner(packOutput, lookupProvider));
        // event.addProvider(new ExampleBlockTagsProvider(packOutput, lookupProvider, MysticalAgricultureExpanded.MOD_ID));
    }
}
