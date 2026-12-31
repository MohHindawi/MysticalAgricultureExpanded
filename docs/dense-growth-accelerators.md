# Dense Growth Accelerators

Six tiers, Inferium to Awakened Supremium, one for each of Mystical Agriculture's Growth Accelerators.

## Crafting

- 9 Growth Accelerators of one tier in a 3x3 grid make 1 Dense Growth Accelerator of that tier.
- 1 Dense Growth Accelerator crafts back into 9. This recipe stays available even when the tier is disabled in the
  config, so players can always get their accelerators back.

## How they work

Each block gives the plant above it **9 random ticks per accelerator cycle** instead of 1, with **1/9 of the range**:

| Tier | MA range | Dense range |
|---|---|---|
| Inferium | 9 | 1 |
| Prudentium | 18 | 2 |
| Tertium | 27 | 3 |
| Imperium | 36 | 4 |
| Supremium | 45 | 5 |
| Awakened Supremium | 54 | 6 |

The accelerator cycle is MA's own (`growthAcceleratorCooldown` in MA's config), so one dense block matches nine normal ones.
Ticks per cycle and ranges can be changed in the [config](configuration.md).

![Three columns of Tertium Dense Growth Accelerators under farmland with wheat, all lit: one with a growing plant, one with a fully grown plant, and one mixing Inferium, Prudentium and Tertium](images/dense-active.png)

A dense accelerator does nothing and stays unlit when there's no plant in range, or when its tier is turned off in the
config:

![Three unlit columns of Tertium Dense Growth Accelerators: one with nothing above, one under empty farmland, and one under wheat with the tier disabled](images/dense-inactive.png)

### Finding the plant

Each dense accelerator finds its plant the same way MA's do: the first plant from 2 to range + 2 blocks above it,
looking through anything in between (other accelerators, gaps, a crux). Range is then counted in **slots** below the
plant's soil:

- The block directly under the soil is the first slot if it's a dense accelerator. If it's a crux or a gap, it doesn't
  count as a slot, and the first slot is the one below it.
- A dense accelerator with range R boosts the plant if it's in the first R slots.

So a full column gives exactly 9 × R ticks per cycle, with or without a crux. MA's normal accelerators get one extra
slot when there's no crux; dense ones don't, since one slot is worth 9 ticks to them. Gaps in a column are fine: any
block that can see the plant within its range counts.

Blocks below their range stay unlit and give nothing:

![Out of range: five Tertium with only the top three lit, three Inferium with only the top one lit, and a mixed column where an Awakened Supremium four slots down is still lit](images/dense-out-of-range.png)

A crux under the soil doesn't cost a slot, so the same blocks reach the plant with or without one:

![Three Tertium with and without a Nether Star Crux under the farmland, all lit, and a fourth Tertium below a crux that is out of range](images/dense-crux.png)

Gaps work the same way: one directly under the soil doesn't count as a slot, one anywhere lower uses one up:

![A gap under the soil with all three Tertium below it lit, and a gap inside a column that pushes the bottom Tertium out of range](images/dense-gaps.png)

### Cheapest full setup

With the default ranges, no tier reaches past slot 5, so a column has at most 6 useful blocks: **54 random ticks per
cycle**, the most one plant can get. Each slot only needs the cheapest tier that reaches it, so a full column is one
block of each tier, Inferium at the top and Awakened Supremium at the bottom:

| Slot | Tier | Range |
|---|---|---|
| 0 (just under the soil, or under the crux) | Inferium | 1 |
| 1 | Prudentium | 2 |
| 2 | Tertium | 3 |
| 3 | Imperium | 4 |
| 4 | Supremium | 5 |
| 5 | Awakened Supremium | 6 |

![A full column with one Dense Growth Accelerator of each tier, Inferium at the top, all lit; the same column under a crux; and the same boost from six Awakened Supremium](images/dense-full-setup.png)

Six Awakened Supremium give exactly the same boost, but take 54 Awakened Supremium Growth Accelerators instead of 9 of
each tier.

Compared with the cheapest full column of Mystical Agriculture's own accelerators, both drawn to scale:

![To scale: a 54-block column of Mystical Agriculture's Growth Accelerators, 9 of each tier, next to a 6-block column of Dense Growth Accelerators, one of each tier, both under a crux, farmland and wheat](images/dense-vs-normal.png)

Without a crux, Mystical Agriculture's column reaches one slot further, so a 10th Inferium accelerator adds 1 more
tick per cycle (55).

The images are renders made from the game's textures, not in-game screenshots. Which blocks are lit or in range is
worked out with each mod's own rule and the default ranges.

### Mixing with normal accelerators

Normal Growth Accelerators stop affecting any plant a dense accelerator is boosting, so the two can't be stacked on
the same plant. This can be turned off with `overrideNormalAccelerators`. This and the other changes to MA's own
blocks are listed in [Performance and behavior changes](performance-and-behavior-changes.md).

### Light

A block that had a plant in range on its last cycle, fully grown or not, lights up: its vent slits glow, and a bright
band rises slit by slit up the stack. Can be turned off with `glowWhenActive`.

### Fully grown plants

Once its plant is fully grown, a dense accelerator stops giving it random ticks (they would do nothing) but stays lit,
and starts again when it's replanted. MA's own accelerators do the same with this mod, see
[Growth Accelerator changes](growth-accelerator-changes.md).

## Implementation notes

- Code, in `feature/accelerator/`: `DenseGrowthAcceleratorBlock`, `AcceleratorBlocks` (registers one per tier),
  `DenseAcceleratorStack` (plant and slot rules), `DenseAcceleratorKind` (the dense rules for `AcceleratorRun`, which
  ticks a run and is shared with MA's accelerators), `AcceleratorLight` (the light block states), `GrowthAccelerators`
  (other shared rules) and `mixin/GrowthAcceleratorBlockMixin` (makes MA's accelerators skip boosted plants). The
  tier list, `DenseAcceleratorTier`, is in `config/`, since the config has an option per tier.
- An unbroken run of dense accelerators is ticked as one unit. Only the top one (the head) has a scheduled tick. Once
  per cycle it searches the column once for the whole run, then gives the plant the random ticks of every block
  that reaches it, all at once. The blocks below have no scheduled tick until the block above them changes. Runs
  separated by gaps each have their own head. Growth is the same as if each block ran on its own, mixed tiers
  included.
- Lighting uses the `active` block state and `light_phase` (y mod 3), which picks which third of the band's path a
  block shows so the animation flows from block to block. The glow is a separate full-bright model layer
  (`light_emission`) that the blockstate adds only while active.
- Textures are MA's accelerator textures with a recessed panel and three vent slits.
- Known limit: a dense accelerator that becomes the top of a stack through an edit that sends no block updates
  (e.g. `/setblock ... strict`, some WorldEdit modes) stays dormant until the block above it changes again.
