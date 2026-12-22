# Development

## Building and running

```sh
./gradlew build        # jar -> build/libs/
./gradlew runClient    # dev client (JEI, Patchouli included)
./gradlew runServer
./gradlew runData      # datagen -> src/generated/resources
```

Mod name, id, version and dependency versions live in `gradle.properties`. Mystical Automation is
`compileOnly`: the mod builds against it but runs without it. Only classes in `compat/automation/` may reference it,
and those are only loaded when Automation is installed. It's also on the dev runtime classpath, so the dev client and
server have it.

## Live testing

The client/server runs load a small dev-only Java agent (`src/hotswap/`, never shipped in the jar) that watches
`build/classes/java/main` and hot-swaps recompiled classes into the running game.

1. Start the game with `./gradlew runClient`.
2. Edit, then recompile with `./gradlew classes` (or your IDE's build).
3. The game console prints `[HotSwap] Reloaded N class(es)` when the change is live.

| Change | How to see it |
|---|---|
| Code inside an existing method | Live, automatically |
| Textures, models, lang (`assets/`) | Press **F3+T** in game |
| Recipes, loot tables, tags (`data/`) | `/reload` in game |
| New/removed methods, fields or lambdas, changed signatures | Restart. The console prints `[HotSwap] RESTART NEEDED for ...` |
| New blocks/items/crops/augments, registry or config changes | Restart (registration only happens at startup) |

Breakpoints: start with `./gradlew runClient -PdebugPort=5005`, then attach a Java debugger to port 5005.

## Layout

Paths are under `src/main/java/com/mysticalagricultureexpanded/`.

| Path | Purpose |
|---|---|
| `MysticalAgricultureExpanded.java` | Entrypoint: registers DeferredRegisters, config, client handlers |
| `init/` | Vanilla/NeoForge registries: blocks (+ auto block items), items, block entities, menus, recipe types/serializers, data components, attachment types (`ModAttachmentTypes`: a machine's redstone mode), creative tab |
| `block/` | Block classes |
| `lib/ModCorePlugin.java` | `@MysticalAgriculturePlugin`, our hook into the MA API |
| `lib/ModCrops`, `ModCropTiers`, `ModAugments`, `ModMobSoulTypes` | Content registered *through MA* (MA owns the resulting seeds/essence/augment items, in the `mysticalagriculture` namespace) |
| `config/ModConfigs.java` | STARTUP config, see [configuration](configuration.md) |
| `config/FeatureGated.java` | Marks blocks/items that a config switch can turn off (creative tab + JEI hide them) |
| `config/ModFeatureFlags.java` | Cucumber feature flags: config toggles usable in creative tabs and recipe conditions (`cucumber:feature_flag`) |
| `mixin/` | Mixins into Mystical Agriculture and Cucumber: `GrowthAcceleratorBlockMixin` ([changes to MA's Growth Accelerators](growth-accelerator-changes.md)) and `GrowthAcceleratorBlockAccessor` (reads a block's range); `HarvesterTileEntityMixin` (Harvester duplication fix) and `HarvesterTileEntityAccessor` (the block it checked last, for its working area); `BaseTileEntityMixin` (Cucumber's `BaseTileEntity`) and `SouliumSpawnerTileEntityMixin` ([machine client sync](performance-and-behavior-changes.md#machines)); `MachineRedstoneControlMixin` (pauses MA's fuel machines on redstone through their `energy >= fuel usage` check, a MixinExtras `@Expression`), `MachineRedstoneSignalMixin` (Harvester and Soulium Spawner read the cached signal), `BaseTileEntityRedstoneMixin` (the cache on every Cucumber block entity) and `BaseTileEntityBlockMixin` (adds `neighborChanged` to Cucumber's `BaseTileEntityBlock` to drop it) ([redstone control](performance-and-behavior-changes.md#redstone-control)) |
| `lib/MachineClientSync`, `RecipeSyncTracker` | Which of MA's machines skip their per-tick client updates, and how the Soulium Spawner tells its recipe changed |
| `lib/redstone/` | [Redstone control](performance-and-behavior-changes.md#redstone-control): `RedstoneControl` (full, basic or native, from the config), `RedstoneMode` (a machine's mode under full control), `MachineRedstone` (the check shared by all machine mixins, and setting a machine's mode), `RedstoneSignalCache` (the cached signal), `RedstoneMachines` (the machines with redstone control) |
| `lib/workingarea/` | [Show working area](performance-and-behavior-changes.md#show-working-area): `WorkingArea` (the area and next block), `ScanSquare` (the Harvester's and Fertilizer's square), `WorkingAreaMachines` (the machines with a working area), `WorkingAreaWatchers` (server: which players watch which machines, sends changed areas each tick), `WatchedWorkingAreas` (client: the areas the player turned on) |
| `lib/upgrade/` | [Upgrade effects](performance-and-behavior-changes.md#upgrade-effects): `UpgradeTiming` (how a machine turns its operation time and fuel usage into ticks and energy per operation), `UpgradeProfile` (a machine's stats without and with an upgrade), `UpgradeProfiles` (each machine's profile) |
| `lib/ServerMachineSettings` | The server's machine settings as the client knows them (redstone control, default mode, working area) |
| `network/` | `ModNetwork` registers the payloads: `SetRedstoneModePayload` and `WatchWorkingAreaPayload` (client to server, from the tabs, checked on the server), `MachineSettingsPayload` (server to client on login, sent by `MachineSettingsSync`) and `WorkingAreaPayload` (server to client, a watched machine's area when it changes) |
| `lib/AcceleratorRun`, `AcceleratorLight`, `NormalAcceleratorKind`, `DenseAcceleratorKind` | Accelerator cycle of a run of accelerators and their light, shared by MA's and the dense ones |
| `client/` | Client-only handlers: `ModClientEvents` (mod bus: screens, renderers), `MachineTabs` (the tabs on top of machine screens: `RedstoneModeTab` and `WorkingAreaTab`, both `MachineTab`s drawn with the creative inventory's tab sprites), `MachineTabEvents` (game bus: adds the tabs, forgets the server's settings and watched areas on logout), `WorkingAreaRenderer` (game bus: draws the watched areas as gizmos), `UpgradeTooltips` (game bus: upgrade tooltips and the empty upgrade slot's stats on machine screens), `MachineScreens` (the machine behind a screen) and `AwakenedSupremiumTooltips` (game bus: Awakened Supremium tooltip values in orange) |
| `compat/JeiCompat.java` | JEI plugin, including a GUI handler that keeps JEI's item list clear of the machine tabs |
| `compat/automation/` | Mystical Automation: `AutomationRedstoneMachines` (its machines with redstone control), `AutomationWorkingAreas` (the Fertilizer's working area), `AutomationUpgradeProfiles` (its machines' upgrade profiles) and `mixin/` (`AutomationRedstoneControlMixin`, `FertilizerTileEntityMixin`, `FertilizerTileEntityAccessor`). These mixins are in their own config, `mysticalagricultureexpanded.automation.mixins.json`, which `neoforge.mods.toml` only applies when Automation is installed (`requiredMods`) |
| `data/` | Datagen |

Asset notes: `assets/mysticalagriculture/blockstates/<tier>_growth_accelerator.json` override MA's blockstates (this
mod loads after MA) to add the glow layer to MA's unchanged models; the glow textures and models are in our own
namespace.

For MA-API crops: blockstates/models/textures for `<name>_crop`, `<name>_seeds`, and `<name>_essence` go
under `assets/mysticalagriculture/`, and the display name goes in our lang file as
`crop.mysticalagricultureexpanded.<name>`.
