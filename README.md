# Mystical Agriculture: Expanded

An unofficial addon for [Mystical Agriculture](https://github.com/BlakeBr0/MysticalAgriculture) adding new features
and enhancements. Every feature can be turned off or tuned in the config.

- Minecraft **26.1.2**, NeoForge **26.1.2.x**
- Requires: Mystical Agriculture 9.0.12+, Cucumber 9.0.8+
- Optional: JEI

## Features

**Dense Growth Accelerators**: nine Growth Accelerators of one tier packed into a single block, from Inferium to
Awakened Supremium. Each gives the plant above it 9× the boost of a normal accelerator, with 1/9 of the range, so a
farm column needs a ninth of the blocks. They light up while a plant is in range.
[Details](docs/dense-growth-accelerators.md)

![The six Dense Growth Accelerators, Inferium to Awakened Supremium, lit, with ranges 1 to 6](docs/images/dense-showcase.png)

## Performance and behavior changes

Changes to Mystical Agriculture's own blocks.

**Growth Accelerators**: lighter on the server and easier to read, without changing how fast plants grow. Dense Growth
Accelerators work the same way.
[Overview](docs/performance-and-behavior-changes.md), [details](docs/growth-accelerator-changes.md)

- **Light when active**: an accelerator glows while it has a plant in range, so you can see at a glance which blocks
  of a column reach the plant.

  ![Mystical Agriculture's six Growth Accelerators glowing along the seam of their texture](docs/images/accelerators-lit.png)

- **Grouped runs**: an unbroken column of accelerators is ticked as one unit by its top block, which searches the
  column once per growth cycle instead of once per block. The blocks below it only check in every 10 minutes.
- **No ticks for grown plants**: accelerators stop giving random ticks to a fully grown plant, where they did nothing.

For a full column under a crux, that's about 92% fewer blocks checked while the plant grows and 96% fewer once it's
grown, with the same growth:

![Work per growth cycle for one full column: Mystical Agriculture checks 1593 blocks; with this mod, 120 while the plant grows and 67 once it's grown; 6 Dense Growth Accelerators, 65 and 12. Scheduled ticks drop from 54 to about 2, or 1 with dense ones. Random ticks while growing stay at 54; once grown, Mystical Agriculture still gives 54 and this mod none](docs/images/accelerator-comparison.png)

**Machines**: the Harvester, Essence Furnace, Soul Extractor, Seed Reprocessor and Ore Infuser no longer send their
whole contents to nearby players every tick while they run, which nothing on the client used, and the Soulium Spawner
only does when its mob changes. The Harvester no longer creates extra items when a drop is split between two slots.
How the machines work is unchanged. [Details](docs/performance-and-behavior-changes.md#machines)

## Configuration

`config/mysticalagricultureexpanded-common.toml` (restart to apply):

```toml
[GrowthAccelerators]
	enabled = true                    # all behavior changes on/off
	groupRuns = true
	skipGrownPlants = true
	glowWhenActive = true
	sleepCheckSeconds = 600           # how often the blocks under the top of a run check in

[DenseGrowthAccelerators]
	enabled = true                    # all tiers on/off
	randomTicksPerCycle = 9           # boost per block
	overrideNormalAccelerators = true # MA's accelerators skip plants a dense one boosts
	glowWhenActive = true
	[DenseGrowthAccelerators.inferium]
		enabled = true
		range = 1
	# ... one section per tier

[Machines]
	enabled = true                    # all fixes on/off
	skipUnusedClientSync = true
	fixHarvesterItemDuplication = true
```

Disabled features lose their recipes and are hidden from the creative tab and JEI; placed blocks stay but stop
working. [All options](docs/configuration.md)

## Docs

**Features**

- [Dense Growth Accelerators](docs/dense-growth-accelerators.md)

**Performance and behavior changes**

- [Overview](docs/performance-and-behavior-changes.md): every change to Mystical Agriculture's existing blocks,
  including the machine fixes
- [Growth Accelerator changes](docs/growth-accelerator-changes.md): grouped runs, no ticks for grown plants, light
  when active

**Reference**

- [Configuration](docs/configuration.md)
- [Development](docs/development.md)

## Credits

The Dense Growth Accelerator textures and the Growth Accelerator glow textures are built from Mystical Agriculture's
Growth Accelerator textures by BlakeBr0, used under the
[MIT License](https://github.com/BlakeBr0/MysticalAgriculture/blob/26.1/LICENSE) (Copyright (c) 2018 BlakeBr0).

The images in `docs/images/` also show Mystical Agriculture's Growth Accelerator textures, Mystical Agradditions'
Nether Star Crux texture by BlakeBr0 (MIT License), and Minecraft's farmland, wheat and dirt textures, font and
tooltip style (Mojang Studios).

## License

[MIT](LICENSE). Third-party notices, including Mystical Agriculture's for the derived textures, are in [NOTICE](NOTICE).
