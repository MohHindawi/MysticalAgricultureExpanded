package com.mysticalagricultureexpanded;

import com.mysticalagricultureexpanded.client.AwakenedSupremiumTooltips;
import com.mysticalagricultureexpanded.client.ModClientEvents;
import com.mysticalagricultureexpanded.client.MachineTabEvents;
import com.mysticalagricultureexpanded.client.SidesPanel;
import com.mysticalagricultureexpanded.client.AugmentStackingTooltips;
import com.mysticalagricultureexpanded.client.UpgradeTooltips;
import com.mysticalagricultureexpanded.client.WorkingAreaRenderer;
import com.mysticalagricultureexpanded.config.ConfigSections;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.data.ModDataGenerators;
import com.mysticalagricultureexpanded.init.ModAttachmentTypes;
import com.mysticalagricultureexpanded.init.ModBlockEntities;
import com.mysticalagricultureexpanded.init.ModBlocks;
import com.mysticalagricultureexpanded.init.ModCreativeModeTabs;
import com.mysticalagricultureexpanded.init.ModDataComponentTypes;
import com.mysticalagricultureexpanded.init.ModItems;
import com.mysticalagricultureexpanded.init.ModMenuTypes;
import com.mysticalagricultureexpanded.init.ModParticleTypes;
import com.mysticalagricultureexpanded.init.ModRecipeSerializers;
import com.mysticalagricultureexpanded.init.ModRecipeTypes;
import com.mysticalagricultureexpanded.network.ModNetwork;
import com.mysticalagricultureexpanded.lib.workingarea.WorkingAreaWatchers;
import com.mysticalagricultureexpanded.lib.sides.MachineSideCapabilities;
import com.mysticalagricultureexpanded.lib.HiddenTinkeringTable;
import com.mysticalagricultureexpanded.lib.HighestAugmentWins;
import com.mysticalagricultureexpanded.network.MachineSettingsSync;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mod entrypoint.
 * <p>
 * Mystical Agriculture content (crops, crop tiers, augments, mob soul types) is NOT registered here; it goes through
 * {@link com.mysticalagricultureexpanded.lib.ModCorePlugin}, which MA discovers via the {@code @MysticalAgriculturePlugin}
 * annotation and calls during its own construction.
 */
@Mod(MysticalAgricultureExpanded.MOD_ID)
public final class MysticalAgricultureExpanded {
    public static final String MOD_ID = "mysticalagricultureexpanded";
    public static final String NAME = "Mystical Agriculture: Expanded";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    public MysticalAgricultureExpanded(IEventBus bus, ModContainer mod) {
        // STARTUP configs are loaded immediately, so values are usable from here on, during registration and in plugin
        // callbacks
        mod.registerConfig(ModConfig.Type.STARTUP, ModConfigs.COMMON, ConfigSections.FILE_NAME);
        var unknown = ModConfigs.unknownOnlyEnableSections();
        if (!unknown.isEmpty())
            LOGGER.warn("General.onlyEnable lists sections that don't exist (misspelled?): {}", unknown);

        bus.register(this);
        bus.register(new ModDataGenerators());
        bus.register(new ModNetwork());
        bus.register(new MachineSideCapabilities());
        HiddenTinkeringTable.register(bus);
        HighestAugmentWins.register(NeoForge.EVENT_BUS);

        ModBlocks.REGISTRY.register(bus);
        ModItems.REGISTRY.register(bus);
        ModBlockEntities.REGISTRY.register(bus);
        ModMenuTypes.REGISTRY.register(bus);
        ModRecipeTypes.REGISTRY.register(bus);
        ModRecipeSerializers.REGISTRY.register(bus);
        ModDataComponentTypes.REGISTRY.register(bus);
        ModCreativeModeTabs.REGISTRY.register(bus);
        ModAttachmentTypes.REGISTRY.register(bus);
        ModParticleTypes.REGISTRY.register(bus);

        NeoForge.EVENT_BUS.register(new MachineSettingsSync());
        NeoForge.EVENT_BUS.register(WorkingAreaWatchers.class);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            bus.register(new ModClientEvents());
            NeoForge.EVENT_BUS.register(new MachineTabEvents());
            NeoForge.EVENT_BUS.register(SidesPanel.class);
            NeoForge.EVENT_BUS.register(new WorkingAreaRenderer());
            AwakenedSupremiumTooltips.register(NeoForge.EVENT_BUS);
            UpgradeTooltips.register(NeoForge.EVENT_BUS);
            AugmentStackingTooltips.register(NeoForge.EVENT_BUS);
        }
    }

    @SubscribeEvent
    public void onCommonSetup(FMLCommonSetupEvent event) {
        // Register game (NeoForge.EVENT_BUS) handlers here, e.g. NeoForge.EVENT_BUS.register(new SomeHandler());
        LOGGER.info("{} common setup complete", NAME);
    }

    public static Identifier resource(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
