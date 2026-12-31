# Growth Accelerator changes

Performance and quality-of-life changes to Mystical Agriculture's own Growth Accelerators. Dense Growth Accelerators
work the same way. **Growth speed doesn't change**: every plant gets exactly the random ticks it got before, mixed
tiers included. Each change can be turned off in the `GrowthAccelerators` section of the [config](configuration.md).
For an overview of every change this mod makes to existing blocks, see
[Performance and behavior changes](performance-and-behavior-changes.md).

An accelerator works in cycles: about every 10 seconds (`growthAcceleratorCooldown` in MA's config, give or take
10%) it gives a random tick to the plant above it. In Mystical Agriculture that happens whether or not the plant can
still grow.

## Light when active

![Mystical Agriculture's six Growth Accelerators, Inferium to Awakened Supremium, glowing along the seam of their texture](images/accelerators-lit.png)

An accelerator glows while it has a plant in range, whether the plant is growing or fully grown. It goes dark on the
next accelerator cycle after the plant is gone or out of reach. A light band runs along the seam of the texture and rises
from block to block up the column, so you can see which blocks reach the plant. The glow is full-bright but doesn't
light up the area around it.

Option: `glowWhenActive`.

## Grouped runs

![Six Inferium Growth Accelerators under farmland with a growing Inferium crop. In Mystical Agriculture each block ticks and runs its own search line up to the plant: 6 ticks, 6 searches. With this mod only the top block, the head, ticks and searches, giving the plant all 6 random ticks at once, while the 5 below it sleep: 1 tick, 1 search](images/grouped-runs.png)

In Mystical Agriculture every accelerator ticks on its own: each one, once per accelerator cycle, reads every block between
itself and the plant. A 54-block column reads more than 1,500 blocks per cycle for a single plant.

With this mod, an unbroken vertical run of accelerators is ticked as one unit by its top block (the head):

- Once per cycle the head reads the run and the few blocks up to the plant, then gives the plant the random ticks of
  every block in the run that reaches it, all at once. Mixed tiers work as before: each block still uses its own
  range.
- The blocks below the head do nothing. They only check in every `sleepCheckSeconds` (10 minutes by default), so
  they pick up on their own if grouping is turned off or this mod is removed.
- Breaking the head makes the block below it the new head right away. Placing an accelerator on top makes it the new
  head, and the old head stops at its next cycle.
- A gap splits a column into separate runs, each with its own head.

Dense Growth Accelerators always work this way. The blocks under their head have no scheduled tick at all.

Options: `groupRuns`, `sleepCheckSeconds`.

## No ticks for grown plants

![One Inferium Growth Accelerator under farmland with a fully grown Inferium crop. In Mystical Agriculture green +1s float around the plant: it still gets a random tick every 10 seconds. With this mod the accelerator is lit and the plant sleeps, Zzz: no random ticks until it is replanted](images/grown-plants.png)

Mystical Agriculture keeps giving random ticks to a fully grown plant, where they do nothing. Accelerators now stop as
soon as the plant no longer takes random ticks, and start again when it's replanted. Plants that keep taking random
ticks when grown still get them. Dense Growth Accelerators always do this.

Option: `skipGrownPlants`.

## How much work it saves

![Work per accelerator cycle for one full column under a crux: Mystical Agriculture's 54 accelerators schedule 54 ticks and check 1593 blocks; with MA: Expanded they schedule about 2 ticks and check 120 blocks while the plant grows and 67 once it's grown; 6 Dense Growth Accelerators schedule 1 tick and check 65 and 12 blocks. All three give 54 random ticks while the plant grows; once it's grown, Mystical Agriculture still gives 54 and MA: Expanded none](images/accelerator-comparison.png)

Counted per accelerator cycle for the cheapest full column under a crux (54 accelerators, 9 of each tier, or 6 dense
ones) boosting one plant, with the default config. "Blocks checked" counts every block state the accelerators read.
The "MA: Expanded" column includes the check-ins of the 53 blocks under the head, spread over the cycles between
them.

## Turning it off

`GrowthAccelerators.enabled = false` turns all of these off, and MA's accelerators tick exactly as in Mystical
Agriculture again. The one exception is `DenseGrowthAccelerators.overrideNormalAccelerators`, which still makes them
skip plants a dense accelerator is boosting. Blocks that were lit go dark on their next cycle, and sleeping blocks
start ticking again at their next check-in.

## Implementation notes

- Code, in `feature/accelerator/`: `mixin/GrowthAcceleratorBlockMixin` (MA's block), `AcceleratorRun` (one cycle of a
  run, shared with the dense accelerators), `NormalAcceleratorKind` and `DenseAcceleratorKind` (what differs between
  the two), `AcceleratorLight` (the light block states).
- MA's accelerators get two block state properties, `active` and `light_phase` (y mod 3), whatever the config, so
  block state IDs match on every side. The glow is a separate full-bright model layer that this mod's override of
  MA's blockstate files adds only while active, on top of MA's unchanged model. Resource packs that retexture MA's
  model still work; one that replaces the blockstate file drops the glow.
- When the head is removed, the block below it gets its sleep check-in replaced with an accelerator cycle tick, since the
  game ignores a second tick scheduled for the same block.
- Known limit: an accelerator that becomes the top of a run through an edit that sends no block updates (e.g.
  `/setblock ... strict`, some WorldEdit modes) waits for its next check-in before taking over.
