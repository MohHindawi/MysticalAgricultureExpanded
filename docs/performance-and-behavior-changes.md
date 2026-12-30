# Performance and behavior changes

Besides adding new content, this mod changes how some existing blocks of Mystical Agriculture and Mystical Automation
work. This page lists every such change, what it affects and how to turn it off. None of them change how fast plants
grow or are harvested.

| Change | Type | Applies to | Config | Details |
|---|---|---|---|---|
| Grouped runs | Performance | MA's Growth Accelerators, Dense Growth Accelerators (always) | `GrowthAccelerators.groupRuns`, `sleepCheckSeconds` | [Grouped runs](growth-accelerator-changes.md#grouped-runs) |
| No ticks for grown plants | Performance | MA's Growth Accelerators, Dense Growth Accelerators (always) | `GrowthAccelerators.skipGrownPlants` | [No ticks for grown plants](growth-accelerator-changes.md#no-ticks-for-grown-plants) |
| Light when active | Behavior | MA's Growth Accelerators, Dense Growth Accelerators | `GrowthAccelerators.glowWhenActive`, `DenseGrowthAccelerators.glowWhenActive` | [Light when active](growth-accelerator-changes.md#light-when-active), [dense light](dense-growth-accelerators.md#light) |
| Dense accelerators take over | Behavior | MA's Growth Accelerators | `DenseGrowthAccelerators.overrideNormalAccelerators` | [Mixing with normal accelerators](dense-growth-accelerators.md#mixing-with-normal-accelerators) |
| No zero-delay cycles | Behavior | MA's Growth Accelerators, Dense Growth Accelerators | none, see below | [Below](#no-zero-delay-cycles) |
| No per-tick client sync | Performance | MA's Harvester, Essence Furnace, Soul Extractor, Seed Reprocessor, Ore Infuser and Soulium Spawner | `Machines.skipUnusedClientSync` | [Below](#machines) |
| Spawner animation pause | Performance | MA's Soulium Spawner | `Machines.pauseFarSpawnerAnimation`, `spawnerAnimationRange` | [Below](#soulium-spawner-animation) |
| Item duplication fix | Bug fix | MA's Harvester | `Machines.fixHarvesterItemDuplication` | [Below](#item-duplication-fix) |
| Progress arrow overflow fix | Bug fix | MA's Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser and Soulium Spawner; Mystical Automation's machines | `Machines.fixProgressOverflow` | [Below](#progress-arrow-overflow-fix) |
| Screen layout | Behavior | MA's Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser, Soulium Spawner and Harvester (and the Enchanter's and Tinkering Table's titles), and Mystical Automation's machines | `Machines.rearrangeScreens`, `Machines.hideUnusableInsaniumSlot` | [Below](#screen-layout) |
| Cached redstone signal | Performance | Machines whose work depends on a redstone signal | `Machines.cacheRedstoneSignal` | [Below](#cached-redstone-signal) |
| Redstone control | Behavior | MA's Harvester, Soulium Spawner, Essence Furnace, Seed Reprocessor, Soul Extractor and Ore Infuser; Mystical Automation's Fertilizer, Farmer, Infuser, Crafter, Infusion Altarnator, Awakening Altarnator and Enchanternator | `Machines.fullRedstoneControl`, `defaultRedstoneMode`, `basicRedstoneControl` | [Below](#redstone-control) |
| Show working area | Behavior | MA's Harvester and Soulium Spawner; Mystical Automation's Fertilizer | `Machines.showWorkingArea` | [Below](#show-working-area) |
| Upgrade effects | Behavior | Machine upgrades, in the screens of the 13 machines that take one | `Machines.showUpgradeEffects` | [Below](#upgrade-effects) |
| Machine sides | Behavior | The 13 fuel-powered machines of MA and Mystical Automation | `Machines.sideConfiguration` | [Below](#machine-sides) |
| Auto-input and auto-output | Behavior | The 13 fuel-powered machines of MA and Mystical Automation | `Machines.autoTransfer`, `autoTransferInterval`, `autoInputItems`, `autoOutputItems`, `autoTransferScalesWithUpgrades` | [Below](#auto-input-and-auto-output) |
| Tinkering Table | Behavior | MA's Tinkering Table | `TinkeringTable.enabled`, `hideTable`, `rearrangeScreen`, `lockedSlotsTakeNoEssence`, `rejectItemsWithoutSlots` | [Below](#tinkering-table) |
| Awakened Supremium color | Behavior | MA's Awakened Supremium items and blocks, and the Dense Awakened Supremium Growth Accelerator | `AwakenedSupremiumColor.enabled`, `color` | [Below](#awakened-supremium-color) |
| Augment stacking | Behavior | MA's augments | `AugmentStacking.enabled` | [Below](#augment-stacking) |
| Higher augment works | Behavior | MA's Strength and Absorption augments | `AugmentStacking.highestWins` | [Below](#higher-augment-works) |
| Watering cans | Behavior | MA's seven watering cans | `WateringCans.enabled`, `showFilled`, `growthParticles`, `particlesOnlyOnGrowingPlants`, `particlesPerPlant`, `particleSize`, `particleColor`, `softerSound`, `soundVolume`, `soundPitch`, `soundFadeInTicks`, `emptyCanMessage` | [Below](#watering-cans) |
| Detailed armor | Behavior (off by default) | MA's Awakened Supremium chestplate, helmet, leggings and boots, worn | `DetailedArmor.enabled`, `awakenedSupremiumChainmailChestplate`, `awakenedSupremiumRingedHelmet`, `awakenedSupremiumPlatedLeggings`, `awakenedSupremiumRingedBoots`, `awakenedSupremiumShoulderPlates`, `awakenedSupremiumHorns` | [Below](#detailed-armor) |

The `GrowthAccelerators` options sit under one master switch, `GrowthAccelerators.enabled`, and the `Machines` ones
under `Machines.enabled`, the `TinkeringTable` ones under `TinkeringTable.enabled`, the `WateringCans` ones under `WateringCans.enabled`, and the `DetailedArmor` ones under `DetailedArmor.enabled`, which is off by default. See [Configuration](configuration.md) for every option and its range.

## Performance optimizations

### Growth Accelerators

In Mystical Agriculture each Growth Accelerator ticks on its own and reads every block between itself and its plant,
once per accelerator cycle. A full column checks more than 1,500 blocks per cycle for one plant, and keeps giving the
plant random ticks after it's fully grown.

With this mod, an unbroken column is ticked as one unit by its top block, which searches the column once, and fully
grown plants stop getting random ticks. For a full column under a crux that's 92% fewer blocks checked while the plant
grows, 96% fewer once it's grown, and about 2 scheduled ticks per cycle instead of 54:

![Work per accelerator cycle for one full column: Mystical Agriculture checks 1593 blocks; MA: Expanded, 120 while the plant grows and 67 once it's grown; 6 Dense Growth Accelerators, 65 and 12. Scheduled ticks drop from 54 to about 2, or 1 with dense ones. Random ticks while growing stay at 54; once grown, Mystical Agriculture still gives 54 and MA: Expanded none](images/accelerator-comparison.png)

How it works, how the numbers are counted and the edge cases: [Growth Accelerator changes](growth-accelerator-changes.md).

### Dense Growth Accelerators

A [Dense Growth Accelerator](dense-growth-accelerators.md) does the work of nine normal ones, so a full column is 6
blocks instead of 54: fewer blocks to tick, load and save, on top of the savings above. Dense columns always use
grouped runs and skip grown plants, and the blocks under the top one have no scheduled tick at all.

### Machines

While MA's Harvester, Essence Furnace, Soul Extractor, Seed Reprocessor, Ore Infuser and Soulium Spawner run or burn
fuel, they mark themselves changed on every tick. So every tick each one saves its whole contents (items, energy,
progress, upgrade) into a packet and sends it to every player within 64 blocks. The packet is built even when no
player is near.

That packet exists to keep the block's copy on the client up to date, which matters for blocks that draw their
contents in the world, such as the Infusion Altar and pedestals. For these machines:

- **Harvester, Essence Furnace, Soul Extractor, Seed Reprocessor, Ore Infuser**: nothing on the client reads that
  copy. Their screens get items, energy and progress through the menu, only while open, and whether they're running is
  a block state. With this mod they skip the packet.
- **Soulium Spawner**: the client only uses its recipe, to show the mob spinning in its cage and in its screen. Each
  packet also made the client create that mob again, 20 times a second. With this mod it only sends when the recipe
  changes, and the packet holds only the recipe, as vanilla spawners leave out what their client doesn't draw. Its
  redstone mode and sides reach the client on their own, as for every machine.

The machines still save with the chunk as before, and the client still gets their data when the chunk loads and
when they start or stop running. The altars, pedestals, Enchanter, Tinkering Table and Essence Vessel already only
send when their contents change, and their renderers need it, so they're unchanged. Mystical Automation's machines
never sent these packets.

![Work one running machine does per second: client updates sent drop from 20 to 0 for the Harvester, Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser and Soulium Spawner; the Soulium Spawner's mob rebuilt on clients from 20 to 0; and blocks read for redstone from 120-840 to 0 for the 13 machines that pause on redstone](images/machine-performance.png)

Option: `Machines.skipUnusedClientSync`.

#### Soulium Spawner animation

MA spins the mob in every Soulium Spawner's cage, and adds flame particles while it runs, on every client tick for
every spawner the client has loaded, near or not. Vanilla spawners only do that while a player is within 16 blocks.
With this mod the Soulium Spawner does the same: with nobody near, the mob holds still where it was and the particles
stop. It keeps spawning as before.

Options: `Machines.pauseFarSpawnerAnimation`, `Machines.spawnerAnimationRange`.

### Cached redstone signal

Machines that pause on redstone check for a signal every tick, and each check reads the 6 blocks around the machine
plus the 6 around any solid one among them: 6 to 42 block reads per machine per tick. With this mod the machine
remembers the result and only checks again when a block next to it changes. Redstone always tells the blocks it
powers when it turns on or off, which is also how redstone lamps and pistons react, so the machine still pauses and
resumes on the same tick as before.

This applies to every machine whose redstone mode reads the signal (Pause When Powered or Run When Powered, see
[Redstone control](#redstone-control)); machines set to Ignore Redstone or Always Off don't check it at all, and
machines set to Pulse only check it when a block next to them changes, whatever this option says.

Option: `Machines.cacheRedstoneSignal`.

## Behavior changes

### Redstone control

In Mystical Agriculture the Harvester and Soulium Spawner, and Mystical Automation's Fertilizer, pause while they get
a redstone signal. The other machines with a fuel slot ignore redstone. This mod changes that in one of two ways,
depending on the config:

| `fullRedstoneControl` | `basicRedstoneControl` | What machines do |
|---|---|---|
| `true` (default) | any | Each machine has its own [redstone mode](#full-redstone-control) |
| `false` | `true` (default) | Every machine [pauses while powered](#basic-redstone-control) |
| `false` | `false` | As in their own mods |

Both cover these machines:

- **Mystical Agriculture**: Harvester, Soulium Spawner, Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser
- **Mystical Automation**: Fertilizer, Farmer, Infuser, Crafter, Infusion Altarnator, Awakening Altarnator,
  Enchanternator

A machine stopped by redstone acts as if it had run out of energy: it shows its off face, keeps burning fuel into its
energy buffer and keeps its progress, and carries on where it stopped once redstone lets it. Any redstone signal
works, from a lever or redstone block next to it to a repeater powering a block next to it.

#### Full redstone control

Each machine's screen gets a tab on top, like the creative inventory's tabs, showing the machine's current mode.
Click it for the next mode, or right-click (or Shift-click) for the previous one. Hovering it shows the mode and what
it does.

| Mode | Icon | The machine works |
|---|---|---|
| Ignore Redstone | Gunpowder | With or without a signal |
| Pause When Powered (default) | Redstone Torch | Until it gets a signal |
| Run When Powered | Redstone Dust | Only while it gets a signal |
| Pulse | Redstone Repeater | One operation for each redstone pulse |
| Always Off | Barrier | Never |

In Pulse mode a signal that turns on after being off charges the machine, and it does one operation (smelts one item,
spawns one mob, harvests one plant and so on) as soon as it can, then waits for the next pulse. Pulses that come in
before the charge is used are not counted, and a signal that is already on when the mode is picked doesn't count as
one.

Machines nobody has picked a mode for use `defaultRedstoneMode`, so changing that option changes all of them.
Breaking a machine resets its mode. The server only accepts a change from a player who has that machine's screen
open, and the tab only shows when the server has full redstone control on, whatever the client's own config says.

![The Essence Furnace's rearranged screen with the redstone mode tab on top, showing a redstone torch, and its tooltip: "Redstone: Pause When Powered. Works until it gets a redstone signal. Left-click: next mode, right-click: previous". Beside it, whether the machine works unpowered and powered in each mode: Ignore Redstone yes and yes, Pause When Powered yes and no, Run When Powered no and yes, Pulse no and once per pulse, Always Off no and no](images/full-redstone-control.png)

#### Basic redstone control

With `fullRedstoneControl` off, every machine above pauses while it gets a signal, as the Harvester does in Mystical
Agriculture. There's no tab. Modes picked earlier are kept, and come back if full redstone control is turned on
again.

![Basic redstone control: an Essence Furnace next to a redstone block. In Mystical Agriculture it keeps working; in MA: Expanded it shows its off face and pauses. Below, the machines that pause on a signal in Mystical Agriculture and in MA: Expanded](images/machine-redstone.png)

Options: `Machines.fullRedstoneControl`, `Machines.defaultRedstoneMode`, `Machines.basicRedstoneControl`.

### Show working area

The Harvester, Soulium Spawner and Fertilizer work on the blocks around them, so their screens get a Show Working Area
tab, a spyglass, left of the redstone mode tab if there is one. Clicking it shows the blocks the machine works on as a white
see-through box in the world; clicking it again hides it. The tab comes forward and turns into an Eye of Ender while
it's on. It stays on after the screen is closed, so the box can be checked against the farm, and goes away when the
machine is broken or the player leaves its dimension or the server. Each player turns it on for themselves, and only
they see it. The box can't be clicked or walked into, and is hidden behind blocks like any other.

| Machine | Area | Green block |
|---|---|---|
| Harvester | The square in front of it, level with it: 3 by 3, 5 by 5 with an Inferium upgrade, up to 15 by 15 with Awakened Supremium | The next block it checks for a grown crop |
| Fertilizer | The square in front of it, level with it, as for the Harvester | The next block it tries to fertilize |
| Soulium Spawner | The 7 by 7 square around it, level with it, where its mobs appear | None: each mob appears at a random spot |

The Harvester and Fertilizer go through their square one block per operation, row by row, so the green block moves
along as they work. The box follows the machine's upgrade and the way it faces. The other machines only work on what
is in their slots, so they have no tab.

The server works out the area, since only it knows the machine's upgrade for sure, and sends a player an update only
when it changes. The tab only shows when the server has this option on, whatever the client's own config says.

![The top of the Harvester's screen with the Show Working Area tab forward, showing an Eye of Ender, left of the redstone mode tab, and its tooltip: "Show Working Area: On. Shows the blocks this machine works on in white. The block it works on next is green." Below, a Harvester facing a 5 by 5 field of Inferium crops, with a white see-through box over the field and a green box over the next block it checks; the crops before it are harvested and replanted. Beside the field, the tab while off, showing a spyglass](images/working-area.png)

Option: `Machines.showWorkingArea`.

### Upgrade effects

MA's machine upgrade tooltip (with Shift) shows the same four multipliers on every machine, though only the Harvester
and Fertilizer have an area to grow, and each machine rounds its operation time in its own way. While a machine's
screen is open, an upgrade's tooltip (in the upgrade slot, the player's inventory or JEI's list) also shows what each
stat comes to on that machine, without an upgrade and with this one. The values with the upgrade are in its color.

- **Operation Speed**: the ticks per operation, like `Operation Speed: 40x (200 → 5 ticks)`. The Farmer's times
  are per growth stage; it takes one more stage's time to harvest the crop.
- **Fuel Usage**: the FE the machine takes from its energy buffer, per tick while it works, or per operation for the
  Harvester and Fertilizer, which use it for each block they work on rather than each tick. The buffer fills the same
  way from burning fuel or from energy piped in by another mod, so it doesn't matter where the FE comes from.
- **Energy per Operation**: a line of its own on the machines that use fuel each tick: the fuel usage times the ticks
  per operation, per growth stage for the Farmer. Faster upgrades raise the fuel usage more than they cut the time, so
  each operation costs more: 4,000 FE on the Essence Furnace without an upgrade, 4,800 FE with Supremium and 19,200 FE
  with Awakened Supremium.
- **Fuel Capacity**: in FE.
- **Area**: the side of the square, like `Area: +5 (3×3 → 13×13)`, on the Harvester and Fertilizer. On every other
  machine it's greyed out and struck through.

Hovering the empty upgrade slot shows the machine's stats without an upgrade.

On some machines the ticks come to a different speed from the upgrade's, because of how they round and time their
operations (the other machines match it, give or take rounding):

| Machine | Without an upgrade | Imperium (8x) | Supremium (40x) | Awakened Supremium (200x) |
|---|---|---|---|---|
| Harvester, Infuser | 101 ticks | 13 ticks, 7.8x | 3 ticks, 33.7x | 1 tick, 101x |
| Soul Extractor | 100 ticks | 12 ticks, 8.3x | 2 ticks, 50x | 1 tick, 100x |

The Harvester waits a tick past its operation time, and so does the Infuser, which finishes on a tick of its own that
uses no fuel. With Awakened Supremium, the Infuser's operation time rounds down to 0, so it uses no energy at all.
The Harvester's fuel usage is for harvesting a grown crop; checking one that isn't grown yet takes 10 FE and any other
block nothing. The Fertilizer's is for fertilizing a crop; any other block, or a
failed try, takes 10 FE.

The Essence Furnace takes its time from the smelting recipe; its tooltips show the times for one that takes 200 ticks,
a vanilla furnace's.

Only the client's config matters, so players can turn it off for themselves.

![A Supremium Machine Upgrade's tooltip, holding Shift in a machine's screen. In Mystical Agriculture it only shows the multipliers: Operation Speed 40x, Fuel Usage 48x, Fuel Capacity 6x, Area +5. In MA: Expanded each stat also shows its value on the open machine before and after the upgrade](images/upgrade-effects.png)

Option: `Machines.showUpgradeEffects`.

### Machine sides

The 13 fuel-powered machines of MA and Mystical Automation get a Sides tab on top of their screens, a hopper, left of
the other tabs. It swaps the machine's part of the screen for a Sides panel, keeping the inventory and hotbar below,
where each side can be set to let in and out only some of what the machine takes and makes. Pipes and cables of any
mod see the side as set.

![The Essence Furnace's screen with its Sides tab, a hopper, left of the redstone mode tab, open. Above the inventory and hotbar, the machine's slots give way to a Sides panel: a grid of the furnace's six sides unfolded around its front, with Top above the front, Left and Right beside it, and Bottom and Back below. The top is blue with an I for Input, the left yellow with an F for Fuel and the right orange with an O for Output. Right of the grid, the two centred together, are the Auto-Input and Auto-Output switches side by side, both on: one a hopper with a light blue arrow going into it, the other a hopper with a light orange arrow coming out of it. A Reset button is right under them. Beside the screen, the six modes and what each does: Default, untinted; Input, blue, I; Fuel, yellow, F; Output, orange, O; Input/Output, purple, IO; and None, grey
](images/machine-sides.png)

- **The grid**: one square per side, showing that side of the machine as it looks in the world, laid out as if the
  machine were unfolded around its front: Top above the front, Left and Right beside it, Bottom below it and Back
  beside Bottom.
- **Pick a mode**: left-click a square for its next mode, right-click for the previous one. Modes a machine can't use
  are skipped.
- **Colors and letters**: each square turns its mode's color and shows its letter, so modes don't depend on color
  alone.
- **Names**: hovering a side shows its name, its mode and what it does. Front, Back, Left and Right have their compass
  direction in brackets, like `Left (East)`; Left and Right are as seen standing in front of the machine.
- **Reset**: puts every side back to Default.
- **Back**: the Sides tab brings the machine's slots back. The inventory stays usable while the panel is open.
- **New machines**: every side starts on Default, so a machine works exactly as in its own mod until a side is set.
- **Turns with the machine**: sides are set relative to its front, so they turn with it, and pipes and cables on it
  pick up the change straight away. Breaking the machine forgets them.

| Mode | Color | Letter | What the side does |
|---|---|---|---|
| Default | Untinted | | Works as in the machine's own mod |
| Input | Blue | I | Takes the machine's inputs, never its fuel |
| Fuel | Yellow | F | Takes fuel only |
| Output | Orange | O | Gives out what the machine made, and empty buckets left in its fuel slot |
| Input/Output | Purple | IO | Takes inputs and gives out what the machine made |
| None | Grey | | Lets nothing in or out, so pipes and cables don't connect |

Fuel has a mode of its own so an item that is both fuel and a recipe input, like coal in a Crafter recipe, goes where
it's meant to: into the input slots through an Input side, into the fuel slot through a Fuel side. Items still only go
into slots the machine accepts them in, so an Input side of the Essence Furnace only takes items that can be smelted.

| Machine | Inputs | Fuel | Outputs |
|---|---|---|---|
| Essence Furnace, Seed Reprocessor | 1 slot | Yes | 1 slot |
| Soul Extractor | The item and empty Soul Jars | Yes | Filled Soul Jars |
| Ore Infuser | 2 slots | Yes | 1 slot |
| Soulium Spawner | 1 slot | Yes | None |
| Harvester | None | Yes | 15 slots |
| Farmer | 3 slots | Yes | 9 slots |
| Fertilizer | 8 slots | Yes | None |
| Infuser | 7 slots | Yes | 1 slot |
| Crafter, Infusion Altarnator, Awakening Altarnator | 9 slots | Yes | 1 slot |
| Enchanternator | 3 slots | Yes | 1 slot |

The tab only shows when the server has this option on, whatever the client's own config says.

Option: `Machines.sideConfiguration`.

### Auto-input and auto-output

The Sides panel has two switches per machine, so cables aren't needed between a machine and a chest next to it. Each
is a button with a hopper on it, with an arrow going into it for Auto-Input and coming out of it for Auto-Output; a
switch that's off shows them faint. Hovering one shows its name, whether it's on and what it does.

- **Auto-Input**: every Input, Fuel and Input/Output side pulls from the block next to it: a chest, a barrel, another
  machine, anything with an inventory pipes can use.
- **Auto-Output**: every Output and Input/Output side pushes what the machine made into the block next to it.

![A working Essence Furnace seen from the front, with a chest on three of its sides and what each holds in an inventory slot above it. The chest on its left (west), an Input side, holds 47 raw iron, and a blue arrow points from it into the furnace. The chest on top, a Fuel side, holds 23 coal, and a yellow arrow points down from it into the furnace. The chest on its right (east), an Output side, holds 17 iron ingots, and an orange arrow points from the furnace into it. Auto-Input and Auto-Output are on](images/auto-transfer.png)

For example, with a chest on the left set to Input, one on top set to Fuel, one on the right set to Output and both
switches on, filling the left and top chests is enough: what the machine makes ends up in the right chest. A machine paused by redstone keeps moving
items, so it can be filled while it waits.

Every `autoTransferInterval` ticks (a second by default), each input side pulls up to `autoInputItems` items (16) and
each output side pushes up to `autoOutputItems` (32). An upgrade multiplies both by how much faster it makes the
machine, so a Supremium Essence Furnace, 40 times faster, pulls 640 items a second and pushes 1,280. Fuel sides follow
the upgrade's fuel usage instead.

It's kept cheap, so it can replace cables rather than add to their lag:

- **Spread out**: machines move items on different ticks, by position, not all on the same one.
- **Nothing to do**: a side is skipped when the machine has no room for it, or nothing to give.
- **Waiting**: a machine that moved nothing waits up to 8 times longer before trying again (8 seconds by default),
  and tries again right away when a block next to it is placed or broken, or its sides are set.
- **Big inventories**: only 64 slots of the block next to it are looked through per move, going on from there the
  next time.
- **Machines next to each other**: when one pushes into the other, the other doesn't also pull from it, so items
  only move once. A machine never pulls from another's side that gives nothing.
- **Untouched machines**: sides on Default and switches left off cost next to nothing.

The switches only show when the server has this option on.

Options: `Machines.autoTransfer`, `autoTransferInterval`, `autoInputItems`, `autoOutputItems`,
`autoTransferScalesWithUpgrades`.

### Screen layout

![The Essence Furnace screen before and after. Mystical Agriculture: 176 by 194, a tall energy bar on the left, the fuel slot under a flame, the slots low in the middle. With this mod: 16 rows shorter, a shorter energy bar above an empty fuel slot with a coal outline, the slots, arrow and output centred and moved up under the title, the inventory moved up with them](images/screen-layout.png)

The screens of MA's Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser, Soulium Spawner and Harvester
are rearranged: the energy bar is shorter and sits above the fuel slot in a column on the left, the title lines up
with the top of the bar, and the machine's own slots, progress arrow and output are centred in the space left and
moved up under the title. The screens get 16 rows shorter (the Harvester's 19), and the player's inventory moves up
with them. The burn flame is left out; an empty fuel slot shows a coal outline instead, and hovering it shows the fuel left while
something is burning, as the flame did. JEI's recipe click areas move with the arrows. The upgrade slot stays where it was.

With Mystical Automation installed, its Farmer, Fertilizer, Infuser, Crafter, Infusion Altarnator, Awakening
Altarnator and Enchanternator get the same layout. Their progress bars, the Infuser's essence selection and the
Enchanternator's level buttons move with the slots, and so do the faded items in empty recipe slots. The Crafter's and
altarnators' buffer row stays above the player's inventory. The screens get 7 to 20 rows shorter, depending on how
much space their slots leave under the title. The altarnators' input ring already starts just under the title, so
those two screens keep their height. The Infuser's selected essence button is green instead of black. Without Mystical
Agradditions, the Infuser can't make Insanium essence, so its Insanium slot, progress bar and button are left out and
the essence row ends at Supremium (`hideUnusableInsaniumSlot`).

![The Infuser's essence row before and after, without Mystical Agradditions and with Imperium selected. Mystical Automation: six essence slots, Inferium to Supremium and an empty Insanium slot it can't use, with the selected essence's button in black. MA: Expanded: the row ends at Supremium, with the selected essence's button in green](images/infuser-screen.png)

The Enchanter's and Tinkering Table's titles are lowered to the same height, so all of MA's screens match.

The tabs on top of a screen (redstone mode, show working area) are square, and stay in place when hovered instead of
rising like the creative inventory's tabs. A screen with tabs moves down so they fit in the window too, as far as the
window's height allows.

Only the client's config matters, so players can turn it off for themselves.

Options: `Machines.rearrangeScreens`, `Machines.hideUnusableInsaniumSlot`.

### Tinkering Table

![The Tinkering Table's screen. In Mystical Agriculture, an Awakened Supremium Sword sits in the middle, with the four padlocked elemental essence slots in a column on the left, the two augment slots on the right, and an arrow pointing at the sword from each side. In MA: Expanded the item is on the left in its box, its two augment slots side by side right of it at the top under the heading Augments, and the four essence slots in a row under them under the heading Essences (WIP); there are no arrows. An Inferium Staff opens all four essence slots and the first augment slot, the second padlocked; the Awakened Supremium Sword opens both augment slots, the essence slots padlocked](images/tinkering-table.png)

**The Tinkering Table is off by default.** This mod is replacing it with two tables of its own, so its recipe is
gone and it's left out of the creative tab and JEI. Tables already placed still work, so nothing in them is lost. To
keep the table, set `TinkeringTable.hideTable = false`; the changes below then apply to it.

MA's Tinkering Table has its item in the middle, the four elemental essence slots in a column on the left and the two
augment slots on the right, with an arrow pointing at the item from each side. Now the screen is laid out anew: the
item is on the left in its box, its two augment slots are side by side right of it at the top under an Augments
heading, and the four essence slots are in a row under them, headed "Essences (WIP)". The arrows are gone. Every slot
still shows, padlocked as in MA when the item in the table can't use it. The layout only changes how the screen looks,
so each player's config decides it.

Shift-clicking elemental essence into the table used to put it in the padlocked essence slots, where it can't be seen,
while the item in the table doesn't take essence or with no item in it. Now it only goes in while they're open.

Items that have no augment slots and don't take elemental essence can't be put in the table, since nothing can be done
with them there. Every tool and armor piece of MA and Mystical Agradditions has at least one augment slot, so this is
for other mods' items. What the slots take is up to the server's config.

Options: `TinkeringTable.enabled`, `TinkeringTable.hideTable`, `TinkeringTable.rearrangeScreen`,
`TinkeringTable.lockedSlotsTakeNoEssence`, `TinkeringTable.rejectItemsWithoutSlots`.

### Awakened Supremium color

![The Awakened Supremium Sickle's tooltip before and after. Its tier, 5, is red in both, since Awakened Supremium is still tier 5. Its area, 17x17, is red like Supremium Essence in Mystical Agriculture and orange like Awakened Supremium Essence with this mod](images/awakened-supremium-color.png)

MA shows the values in the tooltips of its Awakened Supremium items and blocks in Supremium's red, since they share
Supremium's tier. They're orange instead, the color of Awakened Supremium itself: the range of the Growth
Accelerator, Watering Can, Sickle and Scythe, the machine upgrade's stats, and the Dense Awakened Supremium Growth
Accelerator's boost and range. Tiers stay red, on gear and farmland alike, since Awakened Supremium is still tier 5.
Lines that are red as a whole, like a disabled warning, stay red too. Items of other mods whose id contains `awakened_supremium` get the same change.

Only the client's config matters, so players can turn it off for themselves.

Options: `AwakenedSupremiumColor.enabled`, `AwakenedSupremiumColor.color`.

### Augment stacking

![The tooltips of three augments, each ending in a new line. Health Boost V: "Doesn't stack: one across all your armor is enough", in amber. Strength III: "Doesn't stack: one per tool is enough", in amber. Speed III: "Stacks: each one adds more", in green](images/augment-stacking.png)

Each of MA's augments says in its tooltip, in the inventory and in JEI, whether more than one of its kind does
anything, so players don't craft four or eight to find out they needed one. MA has no setting to make them stack, and
Mystical Customization can only turn augments on or off.

- **"Doesn't stack: one across all your armor is enough"**, on every armor augment but Speed. A Health Boost V on the
  helmet and another on the chestplate give 10 hearts, not 20: they share one health modifier, and only the highest
  counts. The same goes for Step Assist and Flight (one shared modifier each), Absorption (one shared timer, set by the
  highest), the potion effects (the highest level wins) and the resistances and No Fall Damage (doing it twice changes
  nothing).
- **"Doesn't stack: one per tool is enough"**, on Strength and the Mining, Tilling and Pathing AOEs. Two on one tool
  do no more than one; each tool has its own.
- **"Stacks: each one adds more"**, on Speed and Attack AOE. Each pushes the player, or hits around the target, on its
  own.

Augments of other mods get no line, since how they behave isn't known. Only the client's config matters.

Option: `AugmentStacking.enabled`.

### Higher augment works

![Strength I and III on an Awakened Supremium Sword, its tooltip side by side. Both show the sword's own 29 Attack Damage and 1.6 Attack Speed. Mystical Agriculture adds Strength I's "+5 Attack Damage": only the first one works, 34 a hit. MA: Expanded adds Strength III's "+20 Attack Damage": the higher one works, 49 a hit](images/higher-augment-wins.png)

In MA, of two Strengths on one tool the one in the earlier slot works, even if it's the lower: every Strength is the
same attribute modifier, and only the first is added. Of two Absorptions across the armor, the one on the piece ticked
first sets their shared timer. Now the higher one works in both cases, wherever it is, whether it was put on in the
Tinkering Table or the Augmenting Table.

The server's setting decides which works. The Augmenting Table's amber warning follows the player's, so set it the
same on both.

Option: `AugmentStacking.highestWins`.

### Watering cans

![MA's seven watering cans, from the basic one to Awakened Supremium, empty and filled in inventory slots. In Mystical Agriculture a filled can looks empty. In MA: Expanded a filled can shows a blue line of water along the top of its body](images/watering-cans-filled.png)

Four changes to MA's seven watering cans, under `WateringCans.enabled`:

- **Filled cans look filled.** In MA a can looks the same filled or empty; only its tooltip says which. Now a filled
  one shows water along the top, in the inventory, the hotbar and the hand. Each player's config decides.
- **Sparkles on the plants a can ticks.** A filled can in use gives every plant around the block it points at a
  random tick now and then (a quarter to half of its uses, by tier), with nothing to show which. Now each plant it
  ticks gets two small sparkles: bone meal's, at half the size, a seventh of the number and in the pink of MA's
  Fertilized Essence (#E564D4) instead of green, so the two aren't confused. MA's fertilizers have no look of their
  own: they play bone meal's effect, and in this version of Minecraft it shows no sparkles at all, only the sound. By
  default only plants still growing get them, not grown crops or grass. The server's config decides where they show
  and how many; each player's how big and what colour. The cans' auto mode shows them too.

  ![A young and a grown Inferium crop on moist farmland, watered, twice. In Mystical Agriculture nothing shows which crop grew. In MA: Expanded the young crop, the one that grew, has 2 small pink sparkles on it and the grown one none](images/watering-can-sparkles.png)

- **A softer watering sound.** MA plays it at volume 0.5, at full volume from the first tick. Now it plays at 0.25,
  a little deeper (pitch 0.9), and fades in over half a second each time it starts, so starting and stopping a can
  over and over doesn't click in loud. Each player's config decides.
- **A message for an empty can.** In MA an empty can does nothing and says nothing when used, on a crop or in the
  air. Now it says "Fill the Watering Can at a water source first" above the hotbar. Filling it, at a water
  source, says nothing. Machines using a can (fake players) get no message. The server's config decides.

  ![The hotbar with an empty Watering Can selected, after right-clicking a crop with it, twice. In Mystical Agriculture nothing happens. In MA: Expanded it says what to do: "Fill the Watering Can at a water source first" shows above the hearts and food, where the game shows such messages](images/watering-can-empty.png)

Filled cans already work in every upgrade recipe, the Awakening Altar's included, and the upgraded can comes out
filled, so nothing changes there.

Options: `WateringCans.enabled`, `showFilled`, `growthParticles`, `particlesOnlyOnGrowingPlants`,
`particlesPerPlant`, `particleSize`, `particleColor`, `softerSound`, `soundVolume`, `soundPitch`,
`soundFadeInTicks`, `emptyCanMessage`.

### Detailed armor

![An Awakened Supremium chestplate worn by Steve, from the front and from below. In Mystical Agriculture it is plain boxes, as on any armor. In MA: Expanded it is an orange mail shirt, rows of links over the torso and arms, with a raised collar, a belt, a ringed hem, a ridged keel down the front, elbow rings and flared cuffs, under the shoulder plates](images/awakened-supremium-chestplate.png)

![An Awakened Supremium helmet worn by Steve, from the front, the side and behind. In Mystical Agriculture it is a plain box, as on any armor. In MA: Expanded it is a ringed orange helm: walls with cut corners under a stepped top, raised rings, a ridged crest from brow to back, a nose guard, cheek guards and a banded neck guard, with the twisted horns rising from it](images/awakened-supremium-helmet.png)

![Awakened Supremium leggings worn by Steve, from the front and the side. In Mystical Agriculture they are plain boxes, as on any armor. In MA: Expanded they are orange plate: three lames round each thigh, each tucked under the one above, a raised knee ring with a ridged plate and a fan over its outside, a ridged shin plate, a hem, and a belted waist](images/awakened-supremium-leggings.png)

![Awakened Supremium boots worn by Steve, from the front and the side. In Mystical Agriculture they are plain boxes, as on any armor. In MA: Expanded they are ringed orange boots: walls with cut corners under a flared cuff, two raised rings down the shin, a fan with a boss over the outside of the ankle, a ridged toe cap, a sole standing out round the foot, and a heel](images/awakened-supremium-boots.png)

![An Awakened Supremium chestplate worn by Steve, from the front and from below. In Mystical Agriculture its shoulders are plain, as on any armor. In MA: Expanded layered orange plates rise over each shoulder, curving down the outside of the arm, as on the chestplate's item](images/awakened-supremium-shoulder-plates.png)

![An Awakened Supremium helmet worn by Steve, from the front, the side and behind. In Mystical Agriculture it is a plain helmet, as on any armor. In MA: Expanded a twisted, ringed orange horn rises from each temple and sweeps back, a smaller horn branching back from under each, as on the helmet's item](images/awakened-supremium-horns.png)

Detailed armor is off by default; turn it on with `DetailedArmor.enabled`. MA's armor items each have a look of their own, but worn they look like any vanilla armor, the Awakened Supremium
chestplate's raised shoulders included. Now the worn chestplate has them too: layered plates over each shoulder, each
strip curving down the outside of the arm, in the shades of MA's own armor texture. They follow the arms, so they swing
with a player's arms, rise with a zombie's and take an armor stand's pose, and they shine with the chestplate's
enchantment glint. They also show on the armor stand in the Augmenting Table.

The worn helmet gets the horns of its item: from each temple a flat root on the helmet's side rises over the top
corner into a round horn, upright from the front, as the item's points are, and sweeping up and back from the side.
Each horn twists, a ridge winding one and a half times round it, with raised rings along it, and a smaller horn
branches back from under it. They follow the head and shine with the helmet's glint, on the Augmenting Table's
armor stand too.

The worn chestplate, helmet, leggings and boots themselves are reshaped too, built up from small parts as the plates and
horns are, in place of MA's boxes. The chestplate is a mail shirt: rows of links over the torso and arms, every other
row standing further out, with a raised collar, a belt, a ringed hem, a ridged keel down the front and back, a ring at
each elbow and flared cuffs at the wrists. The helmet is a ringed helm: walls with cut corners under a stepped top,
raised rings at the brow, the middle and the top, a ridged crest from the brow over the top to the back, a nose guard,
cheek guards with rolled edges and a neck guard of three flaring bands, the face left open. The leggings are plate: a
narrower top up into the hips, three lames round each thigh, each tucked under the one above with a rolled edge, a
raised ring at the knee with a ridged plate over its front and a fan over its outside, a ridged plate down the shin and
a hem, both inside the boots, and a belted waist with a buckle, left out under the reshaped chestplate, whose hem
covers it. The boots are ringed: walls with cut corners from under the knee, a flared cuff of two raised layers, two
raised rings down the shin, a fan with a boss over the outside of the ankle, a toe cap with a rolled top edge and a
ridge down the middle, a sole standing out round the foot and on under the toe, and a heel. The plates and horns sit
on them as on MA's pieces.

All six are drawn on every entity that wears armor the vanilla way: players, mannequins, armor stands, zombies,
skeletons, piglins and the like, and other mods' mobs that use the vanilla armor layer. Not on babies or small armor
stands, whose armor is drawn smaller: they get MA's pieces. Armor trims don't show on the reshaped chestplate, helmet,
leggings and boots, nor on the plates and horns; turn a piece's reshape off to see its trim. Only the look changes, so each
player's config decides. The textures are `textures/entity/awakened_supremium_chestplate.png`,
`awakened_supremium_helmet.png`, `awakened_supremium_leggings.png`, `awakened_supremium_boots.png`,
`awakened_supremium_shoulder_plates.png` and `awakened_supremium_horns.png`, which a resource pack can replace.

Options: `DetailedArmor.enabled` (off by default), `awakenedSupremiumChainmailChestplate`, `awakenedSupremiumRingedHelmet`,
`awakenedSupremiumPlatedLeggings`, `awakenedSupremiumRingedBoots`, `awakenedSupremiumShoulderPlates`,
`awakenedSupremiumHorns`.

### Light when active

Growth Accelerators, MA's and dense ones, glow while they have a plant in range, so you can see which blocks of a
column reach it. The glow is only visual: it doesn't light up the area.
[Light when active](growth-accelerator-changes.md#light-when-active)

### Dense accelerators take over

MA's Growth Accelerators skip any plant a Dense Growth Accelerator is boosting, so the two can't be stacked on the same
plant. [Mixing with normal accelerators](dense-growth-accelerators.md#mixing-with-normal-accelerators)

### No zero-delay cycles

Accelerators use MA's accelerator cycle length (`growthAcceleratorCooldown` in MA's config, with its ±10% variance). With
the cooldown set to 1 second, MA can schedule the next cycle with no delay at all; with this mod it's always at least
one game tick later. MA's accelerators only keep MA's timing when `GrowthAccelerators.enabled` and
`overrideNormalAccelerators` are both off, since their own tick then runs unchanged.

## Bug fixes

### Item duplication fix

When a harvest drop didn't fit in a slot already holding that item, MA's Harvester topped that slot up and then put
the drop's full count, not what was left, into the next empty slot. The part already added was created twice: 62 wheat
in a slot plus a drop of 3 became 64 + 3. Now the empty slot only gets what's left.

![62 wheat in the Harvester's first slot and a harvest drop of 3. Mystical Agriculture ends with 64 and 3, 67 wheat, 2 created; MA: Expanded with 64 and 1, 65 wheat, none created](images/harvester-duplication.png)

Option: `Machines.fixHarvesterItemDuplication`.

### Progress arrow overflow fix

A machine's progress counts up to its operation time. Give a machine a faster upgrade while it's stopped part way
through an operation, for example out of fuel, and its progress can be many times its new operation time: 12 ticks
into an operation that now takes 1, with Awakened Supremium. Until the machine ran again, its screen drew the progress
arrow that many times longer, as a strip across the rest of the screen and past it. Now the arrow stops at its full
length. The machine itself works as before: it finishes the operation on the next tick it runs.

Option: `Machines.fixProgressOverflow`.

## What stays the same

- Growth speed: every plant gets the same random ticks per cycle as before, mixed tiers included.
- Ranges, MA's cycle length and its config, and which blocks count as plants.
- How a crux works with MA's accelerators.
- How MA's and Mystical Automation's machines work: their speed, range, fuel use and recipes, and how the Harvester
  checks its area. The only differences are how they [react to redstone](#redstone-control), [how their screens look](#screen-layout)
  and the [working area](#show-working-area) they can show.

## Adding or removing the mod

- **Adding it to an existing world**: MA's accelerators switch over on their next accelerator cycle. The blocks under the
  top of a column go to sleep, and lights turn on once a cycle finds a plant.
- **Removing it**: MA's accelerators lose the light block states and go back to MA's behavior. Sleeping blocks pick up
  again at their next check-in, within `sleepCheckSeconds` (10 minutes by default). Dense Growth Accelerators are
  removed with the mod, so uncraft them first to keep the accelerators.
- **Servers**: the mod is needed on both the server and the clients, since it changes MA's block states. The machine
  fixes only run on the server.

## Related docs

- [Growth Accelerator changes](growth-accelerator-changes.md): the changes to MA's Growth Accelerators in detail
- [Dense Growth Accelerators](dense-growth-accelerators.md): the dense blocks and their rules
- [Configuration](configuration.md): every option
- [Development](development.md): code layout, including the mixins and shared accelerator code
