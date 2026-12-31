package com.mysticalagricultureexpanded.feature.machine;

import com.mysticalagricultureexpanded.config.ConfigSections;
import com.mysticalagricultureexpanded.config.FeatureMixinPlugin;
import com.mysticalagricultureexpanded.config.MixinGate;

import java.util.Map;

import static com.mysticalagricultureexpanded.config.MixinGate.ALWAYS;

/**
 * The gates of the machine mixins, MA's and Mystical Automation's. Always applied: the mixins that add the redstone
 * signal and side state to block entities, since other code casts to them; the machine screens' tabs
 * ({@code AbstractContainerScreenMixin}) and JEI's click areas, which the server decides.
 */
public final class MachineMixinPlugin extends FeatureMixinPlugin {
    private static final MixinGate REDSTONE = MixinGate.when(machines("enabled"))
            .andAnyOf(machines("fullRedstoneControl"), machines("basicRedstoneControl"), machines("cacheRedstoneSignal"));
    private static final MixinGate PULSES = MixinGate.when(machines("enabled"), machines("fullRedstoneControl"));
    private static final MixinGate HARVESTER = MixinGate.when(machines("enabled"))
            .andAnyOf(machines("fixHarvesterItemDuplication"), machines("fullRedstoneControl"));
    private static final MixinGate CLIENT_SYNC = MixinGate.when(machines("enabled"), machines("skipUnusedClientSync"));
    private static final MixinGate SOULIUM_SPAWNER = MixinGate.when(machines("enabled"))
            .andAnyOf(machines("skipUnusedClientSync"), machines("pauseFarSpawnerAnimation"));
    private static final MixinGate SIDES = MixinGate.when(machines("enabled"), machines("sideConfiguration"));
    private static final MixinGate AUTO_TRANSFER = MixinGate.when(machines("enabled"), machines("sideConfiguration"), machines("autoTransfer"));
    private static final MixinGate SCREENS = MixinGate.when(machines("enabled"), machines("rearrangeScreens"));
    private static final MixinGate INSANIUM_SLOT = MixinGate.when(machines("enabled"), machines("rearrangeScreens"), machines("hideUnusableInsaniumSlot"));
    private static final MixinGate PROGRESS = MixinGate.when(machines("enabled"), machines("fixProgressOverflow"));

    private static final Map<String, MixinGate> GATES = Map.ofEntries(
            // mysticalagricultureexpanded.machine.mixins.json
            Map.entry("BaseTileEntityBlockMixin", REDSTONE),
            Map.entry("BaseTileEntityMixin", CLIENT_SYNC),
            Map.entry("BaseTileEntityRedstoneMixin", ALWAYS),
            Map.entry("BaseTileEntitySidesMixin", ALWAYS),
            Map.entry("BlockCapabilityAccessor", ALWAYS),
            Map.entry("BlockEntitySidesMixin", SIDES),
            Map.entry("HarvesterTileEntityAccessor", ALWAYS),
            Map.entry("HarvesterTileEntityMixin", HARVESTER),
            Map.entry("MachineAutoTransferMixin", AUTO_TRANSFER),
            Map.entry("MachinePulseMixin", PULSES),
            Map.entry("MachineRedstoneControlMixin", REDSTONE),
            Map.entry("MachineRedstoneSignalMixin", REDSTONE),
            Map.entry("SouliumSpawnerTileEntityMixin", SOULIUM_SPAWNER),
            Map.entry("AbstractContainerScreenAccessor", ALWAYS),
            Map.entry("AbstractContainerScreenMixin", ALWAYS),
            Map.entry("BaseContainerScreenMixin", SCREENS),
            Map.entry("MachineScreenMixin", SCREENS),
            Map.entry("MachineScreenProgressMixin", SCREENS),
            Map.entry("ProgressArrowWidgetMixin", PROGRESS),
            Map.entry("ProgressScaleMixin", PROGRESS),
            Map.entry("SouliumSpawnerScreenMixin", SCREENS),
            Map.entry("StationScreenTitleMixin", SCREENS),
            // mysticalagricultureexpanded.machine.automation.mixins.json
            Map.entry("AutomationAutoTransferMixin", AUTO_TRANSFER),
            Map.entry("AutomationPulseMixin", PULSES),
            Map.entry("AutomationRedstoneControlMixin", REDSTONE),
            Map.entry("FertilizerTileEntityAccessor", ALWAYS),
            Map.entry("FertilizerTileEntityMixin", REDSTONE),
            Map.entry("InfuserTileEntityMixin", PULSES),
            Map.entry("AutomationMachineScreenMixin", SCREENS),
            Map.entry("InfuserScreenMixin", INSANIUM_SLOT),
            Map.entry("InfuserProgressWidgetMixin", PROGRESS),
            Map.entry("InfuserSelectedWidgetMixin", SCREENS)
    );

    @Override
    protected Map<String, MixinGate> gates() {
        return GATES;
    }

    private static String machines(String key) {
        return MixinGate.path(ConfigSections.MACHINES, key);
    }
}
