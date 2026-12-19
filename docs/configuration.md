# Configuration

Everything is in `config/mysticalagricultureexpanded-common.toml`. It's a NeoForge STARTUP config: it's read once at
launch, before registration, so changes need a restart. Each side (client, server) uses its own copy, so give a server
and its players the same file. Every value is commented and range-checked in the file itself.

## Options

| Key | Default | What it does |
|---|---|---|
| `General.debugLogging` | `false` | Extra logging |
| `GrowthAccelerators.enabled` | `true` | Master switch for the [changes to MA's Growth Accelerators](growth-accelerator-changes.md). Off = they tick exactly as in MA, apart from `overrideNormalAccelerators` |
| `GrowthAccelerators.groupRuns` | `true` | An unbroken run is ticked as one unit by its top block |
| `GrowthAccelerators.skipGrownPlants` | `true` | No random ticks for fully grown plants |
| `GrowthAccelerators.glowWhenActive` | `true` | Glow while a plant is in range |
| `GrowthAccelerators.sleepCheckSeconds` | `600` (30–3600) | How often the blocks under the top of a run check in, so they pick up again if grouping is turned off or the mod is removed |
| `DenseGrowthAccelerators.enabled` | `true` | Master switch for all tiers |
| `DenseGrowthAccelerators.randomTicksPerCycle` | `9` (1–64) | Random ticks each block gives its plant per cycle |
| `DenseGrowthAccelerators.overrideNormalAccelerators` | `true` | MA's accelerators skip plants a dense one boosts |
| `DenseGrowthAccelerators.glowWhenActive` | `true` | Glowing vents while a plant is in range |
| `DenseGrowthAccelerators.<tier>.enabled` | `true` | Per-tier switch (`inferium` … `awakened_supremium`) |
| `DenseGrowthAccelerators.<tier>.range` | `1`–`6` (1–32) | Slots below the soil this tier reaches |

## Turning features off

Turning a feature or tier off:

- removes its crafting recipe;
- hides it from the creative tab and JEI;
- makes placed blocks inert and unlit. They stay in the world (nothing is deleted), and turning the feature on again
  brings them back to life.

The "uncraft into 9" recipes always stay, so players can get their accelerators back.

The `GrowthAccelerators` options only change how MA's existing blocks behave, so they have no recipes or feature flags.

## Feature flags (for datapacks and other mods)

Switches are exposed as Cucumber feature flags. Each tier has the flag
`mysticalagricultureexpanded:dense_<tier>_growth_accelerator`, which is on only when both the master switch and the
tier are enabled. Datapacks can use it as a recipe condition:

```json
"neoforge:conditions": [
  { "type": "cucumber:feature_flag", "flag": "mysticalagricultureexpanded:dense_inferium_growth_accelerator" }
]
```

## Recipes and loot

Recipes and loot tables are plain datapack JSON (`data/mysticalagricultureexpanded/`), so packs can change them with a
datapack, KubeJS or CraftTweaker.
