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

## Testing

```sh
./gradlew test                                   # unit tests (src/test), JUnit 5
./gradlew runGameTestServer                      # GameTests (src/gametest) on a headless server
./gradlew test runGameTestServer coverageReport  # both, then line and branch coverage
```

The coverage report is in `build/reports/jacoco/coverageReport/` (`index.html`, and `coverageReport.csv` for scripts).

**GameTests** check how things behave in a real world: machines, accelerators, redstone, sides and upgrades. A test is
a `public static void` method taking a `GameTestHelper`, annotated `@ModGameTest`, in a class listed in
`ModGameTests.SUITES`. `@ModGameTest(config = "Section.option=value")` runs it with those config values, so a feature
can also be tested switched off. `@ModGameTest(alone = true)` runs it in a batch of its own, for a test whose machines
reach past its area. The test server leaves finished tests standing, so such a test should also stop its machines
once it passes. Helpers in `src/gametest`:

| Helper | Use |
|---|---|
| `Machines` | Place a machine facing a way, put items in and read its slots |
| `Expect` | Assertions with readable failure messages |
| `CountingPlant` | A plant that grows a stage on every random tick and counts them, for accelerators |
| `TestPlayers` | Players that talk to the server like a client, and keep the payloads sent to them |
| `ConfigEnvironment` | Sets the config values a group of tests runs with, and changes them back afterwards |

**Unit tests** cover the logic and the client screens without a game window. The screens are built, laid out, drawn
and clicked for real, and the tests check what they draw: the rectangles, sprites, items, text and tooltips. Helpers
in `src/test/.../testing`:

| Helper | Use |
|---|---|
| `TestClient` | Enough of a `Minecraft` to build screens and their menus |
| `TestGui` | Draws a widget and gives back what it drew; clicks it; reads its narration; runs what it scheduled |
| `TestItems` | Gives items their default components, so a test can make item stacks |
| `TestConnection` | Records the payloads the client sends |
| `TestLevel` | A client level holding given block entities, for code that looks up the machine behind a screen |
| `TestModels` | Block models with a texture named after each state and face, so a test can tell which face was drawn |
| `TestConfig` | Runs a test with a config value changed, and changes it back afterwards |
| `DocCanvas` | Draws docs pictures: what `TestGui` drew, text in the game's font, tooltips, a framed panel, and `comparison`: the red and green before and after cards the README's pictures use |
| `DocModels` | Draws block models (following their parents and element rotations) and flat items in 3D, and baked entity models such as the player's and armor's, with no GPU, for docs pictures |

`MachineScreenLayoutTest` also saves a picture of each rearranged machine screen to `build/test-screens`, with its
slots outlined.

`AugmentingTableImages` draws the Augmenting Table, augment stacking and higher augment pictures in `docs/images` from the screen's
own layout and the block's own model. It only runs when asked, since the pictures are checked in:
`DOC_IMAGES=true ./gradlew test --tests '*AugmentingTableImages' --rerun`.

`WateringCanImages` and `DetailedArmorImages` draw the watering can and detailed armor pictures the same way.

`ArmorPieceTextureTest` checks that the reshaped chestplate's, helmet's, leggings' and boots', the shoulder plates'
and the helmet horns' textures are the ones `ArmorPieceTexture` paints for their models' boxes. The chestplate's is painted at
4 texels a pixel, so the gaps between its mail links can be a quarter of a pixel. After changing a shape, repaint them with
`TEXTURES=true ./gradlew test --tests '*ArmorPieceTextureTest' --rerun`.

The shape tests also fail when two faces of the pieces, or of a piece and the wearer, lie in one plane over the same
patch: the depth buffer can't tell which is in front, so they flicker in game. Keep such faces at least 0.02 px apart,
or turned off parallel.

Limits of the unit tests:

- They run as a dedicated server (FML's JUnit support), so client mixins aren't applied and client event handlers
  have to be registered by the test itself.
- Config values are their defaults unless a test changes them with `TestConfig`.
- They and the GameTests run with the system property `mysticalagricultureexpanded.applyAllMixins=true` (set in
  `build.gradle`), so every mixin is applied whatever the config file says, as they turn features on and off at
  runtime.
- To run one package, give `--tests` the package (`--tests 'com.mysticalagricultureexpanded.client.*'`). On Windows a
  pattern like `'*client*'` gets expanded to a file name.

Anything a test can't reach, such as real rendering, a dedicated server against a client, or other mods' pipes, still
needs checking in game.

## Layout

Paths are under `src/main/java/com/mysticalagricultureexpanded/`.

| Path | Purpose |
|---|---|
| `MysticalAgricultureExpanded.java` | Entrypoint: registers DeferredRegisters, config, client handlers |
| `init/` | Vanilla/NeoForge registries: blocks (+ auto block items), items, block entities, menus, recipe types/serializers, data components, attachment types (`ModAttachmentTypes`: a machine's redstone mode), particle types (`ModParticleTypes`: the watering can sparkle), creative tab |
| `block/` | Block classes |
| `lib/ModCorePlugin.java` | `@MysticalAgriculturePlugin`, our hook into the MA API |
| `lib/ModCrops`, `ModCropTiers`, `ModAugments`, `ModMobSoulTypes` | Content registered *through MA* (MA owns the resulting seeds/essence/augment items, in the `mysticalagriculture` namespace) |
| `config/ModConfigs.java` | STARTUP config, see [configuration](configuration.md) |
| `config/FeatureGated.java` | Marks blocks/items that a config switch can turn off (creative tab + JEI hide them) |
| `config/ModFeatureFlags.java` | Cucumber feature flags: config toggles usable in creative tabs and recipe conditions (`cucumber:feature_flag`) |
| `config/FeatureMixinPlugin`, `MixinGates`, `StartupConfigFile`, `ConfigSections` | Leaves out the mixins of features that are off. Mixins are applied before NeoForge loads the config, so `StartupConfigFile` reads the file itself; `MixinGates` says which switches each mixin serves. A mixin is left out only when the file sets one of its required switches false, or all its any-of switches, or `General.onlyEnable` doesn't list its section. Every new mixin needs an entry there (`MixinGatesTest` fails otherwise): gate it only on switches with which it does nothing, else use `ALWAYS` |
| `mixin/` | Mixins into Mystical Agriculture and Cucumber: `GrowthAcceleratorBlockMixin` ([changes to MA's Growth Accelerators](growth-accelerator-changes.md)) and `GrowthAcceleratorBlockAccessor` (reads a block's range); `HarvesterTileEntityMixin` (Harvester duplication fix) and `HarvesterTileEntityAccessor` (the block it checked last, for its working area); `BaseTileEntityMixin` (Cucumber's `BaseTileEntity`) and `SouliumSpawnerTileEntityMixin` ([machine client sync](performance-and-behavior-changes.md#machines), and pausing its [animation](performance-and-behavior-changes.md#soulium-spawner-animation)); `MachineRedstoneControlMixin` (pauses MA's fuel machines on redstone through their `energy >= fuel usage` check, a MixinExtras `@Expression`), `MachineRedstoneSignalMixin` (Harvester and Soulium Spawner read the cached signal), `BaseTileEntityRedstoneMixin` (the cache on every Cucumber block entity) and `BaseTileEntityBlockMixin` (adds `neighborChanged` to Cucumber's `BaseTileEntityBlock` to drop it) ([redstone control](performance-and-behavior-changes.md#redstone-control)) |
| `lib/MachineClientSync`, `RecipeSyncTracker` | Which of MA's machines skip their per-tick client updates, and how the Soulium Spawner tells its recipe changed |
| `lib/SpawnerAnimation` | Whether a Soulium Spawner animates: with a player near, or with the pause off |
| `lib/redstone/` | [Redstone control](performance-and-behavior-changes.md#redstone-control): `RedstoneControl` (full, basic or native, from the config), `RedstoneMode` (a machine's mode under full control), `MachineRedstone` (the check shared by all machine mixins, and setting a machine's mode), `RedstoneSignalCache` (the cached signal), `RedstoneMachines` (the machines with redstone control) |
| `lib/workingarea/` | [Show working area](performance-and-behavior-changes.md#show-working-area): `WorkingArea` (the area and next block), `ScanSquare` (the Harvester's and Fertilizer's square), `WorkingAreaMachines` (the machines with a working area), `WorkingAreaWatchers` (server: which players watch which machines, sends changed areas each tick), `WatchedWorkingAreas` (client: the areas the player turned on) |
| `lib/upgrade/` | [Upgrade effects](performance-and-behavior-changes.md#upgrade-effects): `UpgradeTiming` (how a machine turns its operation time and fuel usage into ticks and energy per operation), `UpgradeProfile` (a machine's stats without and with an upgrade), `UpgradeProfiles` (each machine's profile) |
| `lib/sides/` | [Machine sides](performance-and-behavior-changes.md#machine-sides) and [auto-input and auto-output](performance-and-behavior-changes.md#auto-input-and-auto-output): `SideConfig` (a machine's `SideMode` for each `RelativeSide`), `MachineSlots` and `SidedMachines` (what each machine's slots are for), `SideItemHandler` (what a configured side gives pipes), `MachineSideCapabilities` (puts the sides between the machine and its neighbors), `MachineSideState` (a loaded machine's handlers and neighbors), `MachineSides` (reads and changes the configuration), `AutoTransfer` (moves the items). Mixins: `BaseTileEntitySidesMixin` (the state on every Cucumber block entity), `BlockEntitySidesMixin` (tells pipes when a configured machine turns), `MachineAutoTransferMixin` (runs `AutoTransfer` each tick), `BlockCapabilityAccessor` (the machines' own item providers) |
| `lib/watering/` | [Watering cans](performance-and-behavior-changes.md#watering-cans): `EmptyWateringCanMessage` (the "fill it first" message), `WateringCanGrowthParticles` (which ticked blocks get sparkles, and sending them), `WateringCanSoundLevels` (the softer sound's volume, fade-in and pitch). Mixins: `BaseWateringCanItemMixin` (Cucumber's can: the message after `use`, and the sparkles around each growth tick in `doWater`), `EssenceWateringCanItemMixin` (MA's essence cans' own `use`), `client.WateringCanSoundMixin` (Cucumber's `WateringCanSound`). Particle type in `init/ModParticleTypes`; `client/WateringCanGrowthParticle` draws it, tinting its grey sprite (`textures/particle/watering_can_growth.png`) the configured colour, and `client/WateringCanFilled` is the item model condition |
| `lib/ServerMachineSettings` | The server's machine settings as the client knows them (redstone control, default mode, working area) |
| `network/` | `ModNetwork` registers the payloads: `SetRedstoneModePayload` and `WatchWorkingAreaPayload` (client to server, from the tabs, checked on the server), `MachineSettingsPayload` (server to client on login, sent by `MachineSettingsSync`) and `WorkingAreaPayload` (server to client, a watched machine's area when it changes) |
| `lib/AcceleratorRun`, `AcceleratorLight`, `NormalAcceleratorKind`, `DenseAcceleratorKind` | Accelerator cycle of a run of accelerators and their light, shared by MA's and the dense ones |
| `client/` | Client-only handlers: `ModClientEvents` (mod bus: screens, renderers), `MachineTabs` (the tabs on top of machine screens: `RedstoneModeTab`, `WorkingAreaTab` and `SidesTab`, all `MachineTab`s drawn with the creative inventory's tab sprites), `SidesPanel` (the sides panel the Sides tab opens, with a `SideSquare` per side and the `AutoTransferSwitch`es), `MachineScreenLayout` and `RearrangedScreen` (the rearranged machine screens, with `CompactEnergyBarWidget` and `FuelTooltipWidget`), `MachineTabEvents` (game bus: adds the tabs, forgets the server's settings and watched areas on logout), `WorkingAreaRenderer` (game bus: draws the watched areas as gizmos), `UpgradeTooltips` (game bus: upgrade tooltips and the empty upgrade slot's stats on machine screens), `MachineScreens` (the machine behind a screen) and `AwakenedSupremiumTooltips` (game bus: Awakened Supremium tooltip values in orange) |
| `compat/JeiCompat.java` | JEI plugin, including a GUI handler that keeps JEI's item list clear of the machine tabs |
| `compat/automation/` | Mystical Automation: `AutomationRedstoneMachines` (its machines with redstone control), `AutomationWorkingAreas` (the Fertilizer's working area), `AutomationUpgradeProfiles` (its machines' upgrade profiles) and `mixin/` (`AutomationRedstoneControlMixin`, `FertilizerTileEntityMixin`, `FertilizerTileEntityAccessor`). These mixins are in their own config, `mysticalagricultureexpanded.automation.mixins.json`, which `neoforge.mods.toml` only applies when Automation is installed (`requiredMods`) |
| `data/` | Datagen |

Asset notes: `assets/mysticalagriculture/blockstates/<tier>_growth_accelerator.json` override MA's blockstates (this
mod loads after MA) to add the glow layer to MA's unchanged models; the glow textures and models are in our own
namespace.
`assets/mysticalagriculture/items/<can>.json` override the item models of MA's seven watering cans the same way: a
`mysticalagricultureexpanded:watering_can_filled` condition picks MA's model when empty and our `<can>_filled` model
(MA's with `watering_can_water` as `layer1`) when filled.

For MA-API crops: blockstates/models/textures for `<name>_crop`, `<name>_seeds`, and `<name>_essence` go
under `assets/mysticalagriculture/`, and the display name goes in our lang file as
`crop.mysticalagricultureexpanded.<name>`.
