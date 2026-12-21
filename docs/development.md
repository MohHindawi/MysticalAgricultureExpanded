# Development

## Building and running

```sh
./gradlew build        # jar -> build/libs/
./gradlew runClient    # dev client (JEI, Jade, Patchouli included)
./gradlew runServer
./gradlew runData      # datagen -> src/generated/resources
```

Mod name, id, version and dependency versions live in `gradle.properties`. Jade and Mystical Automation are
`compileOnly`: the mod builds against them but runs without them. Only classes in `compat/jade/` and
`compat/automation/` may reference them, and those are only loaded when the mod is installed. Automation is also on
the dev runtime classpath, so the dev client and server have it.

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
| `mixin/` | Mixins into Mystical Agriculture and Cucumber: `GrowthAcceleratorBlockMixin` ([changes to MA's Growth Accelerators](growth-accelerator-changes.md)) and `GrowthAcceleratorBlockAccessor` (reads a block's range); `HarvesterTileEntityMixin` (Harvester duplication fix); `BaseTileEntityMixin` (Cucumber's `BaseTileEntity`) and `SouliumSpawnerTileEntityMixin` ([machine client sync](performance-and-behavior-changes.md#machines)); `MachineRedstoneControlMixin` (pauses MA's fuel machines on redstone through their `energy >= fuel usage` check, a MixinExtras `@Expression`), `MachineRedstoneSignalMixin` (Harvester and Soulium Spawner read the cached signal), `BaseTileEntityRedstoneMixin` (the cache on every Cucumber block entity) and `BaseTileEntityBlockMixin` (adds `neighborChanged` to Cucumber's `BaseTileEntityBlock` to drop it) ([redstone control](performance-and-behavior-changes.md#redstone-control)) |
| `lib/MachineClientSync`, `RecipeSyncTracker` | Which of MA's machines skip their per-tick client updates, and how the Soulium Spawner tells its recipe changed |
| `lib/redstone/` | [Redstone control](performance-and-behavior-changes.md#redstone-control): `RedstoneControl` (full, basic or native, from the config), `RedstoneMode` (a machine's mode under full control), `RedstoneStatus` (why redstone stops a machine), `MachineRedstone` (the check shared by all machine mixins, and reading/setting a machine's mode), `RedstoneSignalCache` (the cached signal), `RedstoneMachines` (the machines with redstone control), `ServerRedstoneSettings` (the server's redstone settings as the client knows them) |
| `network/` | `ModNetwork` registers the payloads: `SetRedstoneModePayload` (client to server, a new mode from the tab, checked on the server) and `RedstoneSettingsPayload` (server to client on login, sent by `RedstoneSettingsSync`) |
| `lib/AcceleratorRun`, `AcceleratorLight`, `NormalAcceleratorKind`, `DenseAcceleratorKind` | Growth cycle of a run of accelerators and their light, shared by MA's and the dense ones |
| `client/` | Client-only handlers: `ModClientEvents` (mod bus: screens, renderers), `RedstoneModeTab` (the redstone mode tab on machine screens, drawn from `textures/gui/redstone_tab.png`) and `RedstoneModeTabEvents` (game bus: adds the tab, forgets the server's settings on logout) |
| `compat/JeiCompat.java` | JEI plugin, including a GUI handler that keeps JEI's item list clear of the redstone mode tab |
| `compat/jade/` | Jade plugin: the machine's redstone mode and why redstone stops it. `RedstoneDataProvider` runs on the server, `RedstoneComponentProvider` on the client |
| `compat/automation/` | Mystical Automation: `AutomationRedstoneMachines` (its machines with redstone control) and `mixin/` (`AutomationRedstoneControlMixin`, `FertilizerTileEntityMixin`). These mixins are in their own config, `mysticalagricultureexpanded.automation.mixins.json`, which `neoforge.mods.toml` only applies when Automation is installed (`requiredMods`) |
| `data/` | Datagen |

Asset notes: `assets/mysticalagriculture/blockstates/<tier>_growth_accelerator.json` override MA's blockstates (this
mod loads after MA) to add the glow layer to MA's unchanged models; the glow textures and models are in our own
namespace.

For MA-API crops: blockstates/models/textures for `<name>_crop`, `<name>_seeds`, and `<name>_essence` go
under `assets/mysticalagriculture/`, and the display name goes in our lang file as
`crop.mysticalagricultureexpanded.<name>`.
