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

## Configuration

`config/mysticalagricultureexpanded-common.toml` (restart to apply):

```toml
[DenseGrowthAccelerators]
	enabled = true                    # all tiers on/off
	randomTicksPerCycle = 9           # boost per block
	overrideNormalAccelerators = true # MA's accelerators skip plants a dense one boosts
	glowWhenActive = true
	[DenseGrowthAccelerators.inferium]
		enabled = true
		range = 1
	# ... one section per tier
```

Disabled features lose their recipes and are hidden from the creative tab and JEI; placed blocks stay but stop
working. [All options](docs/configuration.md)

## Docs

- [Dense Growth Accelerators](docs/dense-growth-accelerators.md)
- [Configuration](docs/configuration.md)
- [Development](docs/development.md)

## Credits

The Dense Growth Accelerator textures are built from Mystical Agriculture's Growth Accelerator textures by BlakeBr0,
used under the [MIT License](https://github.com/BlakeBr0/MysticalAgriculture/blob/26.1/LICENSE) (Copyright (c) 2018 BlakeBr0).

The example images in `docs/images/` also show Mystical Agriculture's Growth Accelerator textures, Minecraft's
farmland and wheat textures (Mojang Studios), and Mystical Agradditions' Nether Star Crux texture by BlakeBr0 (MIT
License).

## License

[MIT](LICENSE). Third-party notices, including Mystical Agriculture's for the derived textures, are in [NOTICE](NOTICE).
