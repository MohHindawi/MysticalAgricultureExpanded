# Mystical Agriculture: Expanded

An unofficial addon for [Mystical Agriculture](https://github.com/BlakeBr0/MysticalAgriculture) adding new features
and enhancements. Every feature can be turned off or tuned in the config. Section titles link to their docs.

- Minecraft **26.1.2**, NeoForge **26.1.2.x**
- Requires: Mystical Agriculture 9.0.12+, Cucumber 9.0.8+
- Optional: JEI, Mystical Automation 2.0.8+ (its machines get redstone control)

## Features

### [Dense Growth Accelerators](docs/dense-growth-accelerators.md)

Nine Growth Accelerators of one tier packed into a single block, from Inferium to Awakened Supremium. Each gives the
plant above it 9× the boost of a normal accelerator, with 1/9 of the range, so a farm column needs a ninth of the
blocks. They light up while a plant is in range.

![The six Dense Growth Accelerators, Inferium to Awakened Supremium, lit, with ranges 1 to 6](docs/images/dense-showcase.png)

### [Augmenting Table](docs/augmenting-table.md)

Puts augments on tools and armor and takes them off, like MA's Tinkering Table without the elemental essence. It
takes only equipment with augment slots, and augments. Crafted from three Prudentium Ingots over two Soulium Dust and
four Stone.

![The Augmenting Table as an item: large, its green top with a grid of light green lines on a stone stand with dark wooden corners, and small in an inventory slot with its name, Augmenting Table, in a tooltip](docs/images/augmenting-table-item.png)

The screen shows the equipment large and turning, over a shadow in its tier's colour, the name of each augment on it
in its tier's colour, and a padlock on the slots it doesn't have.

![The Augmenting Table's screen with a Supremium Pickaxe. The pickaxe shows large on the left, turned a little, over a red shadow. Right of it, the Equipment slot holds the pickaxe, with "Tier 5" in red under the heading. Under it, Augment I holds Mining AOE III, its name in Imperium blue, and Augment II is padlocked, "Locked" in faint grey, since a Supremium Pickaxe has one augment slot. The player's inventory is below](docs/images/augmenting-table.png)

A slot no augment can usefully fill, because none fits the equipment or none would add anything to the augments
already on it, is red, and its tooltip says why.

![The screen with an Awakened Supremium Bow. Both augment slots are red with "None exist" under them, and the tooltip over Augment I reads "No augment exists for this slot" in red, then "No augment goes on this item"](docs/images/augmenting-table-no-augment.png)

An augment that does nothing, because another of its kind on the item doesn't stack with it, is amber, and its
tooltip says which one it clashes with and why.

![The screen with an Awakened Supremium Sword holding Strength I in Augment I and Strength III in Augment II. Augment I is amber, and its tooltip, after the augment's own lines, reads "Doesn't stack with Strength III in Augment II", then "Only the higher tier augment applies"](docs/images/augmenting-table-non-stacking.png)

Hovering over an empty augment slot lists the augments applicable to the equipment.

![The screen with an Awakened Supremium Sword holding Strength II in Augment I. The tooltip over the empty Augment II reads "Applicable Augments:", then "Attack AOE I, II, III" and "Strength III", then "2 more fit but won't stack with equipped augments" in grey](docs/images/augmenting-table-applicable.png)

The equipment and its augments lie on the table's top, the equipment's top pointing away from where you stood when
you placed it.

![A placed Augmenting Table seen from above at an angle, a Supremium Sword lying flat across its green top and a Strength III augment beside it](docs/images/augmenting-table-placed.png)

## [Performance and behavior changes](docs/performance-and-behavior-changes.md)

Changes to existing blocks of Mystical Agriculture and Mystical Automation. Each one has its own config option.

| Change | Type | Blocks |
|---|---|---|
| [Light when active](#growth-accelerators) | Behavior | Growth Accelerators |
| [Grouped runs](#growth-accelerators) | Performance | Growth Accelerators |
| [No ticks for grown plants](#growth-accelerators) | Performance | Growth Accelerators |
| [Redstone control](#redstone-control) | Behavior | 13 machines of MA and Mystical Automation |
| [Show working area](#show-working-area) | Behavior | Harvester, Soulium Spawner, Fertilizer |
| [Upgrade effects](#upgrade-effects) | Behavior | Machine upgrades, in the 13 machines that take one |
| [Machine sides](#machine-sides) | Behavior | 13 machines of MA and Mystical Automation |
| [Auto-input and auto-output](#auto-input-and-auto-output) | Behavior | 13 machines of MA and Mystical Automation |
| [Screen layout](#screen-layout) | Behavior | Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser, Soulium Spawner, Harvester, Enchanter, Tinkering Table, and Mystical Automation's Farmer, Fertilizer, Infuser, Crafter, Infusion Altarnator, Awakening Altarnator, Enchanternator |
| [No per-tick client updates](#performance) | Performance | Harvester, Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser, Soulium Spawner |
| [Cached redstone signal](#performance) | Performance | Machines whose work depends on redstone |
| [Tinkering Table](#tinkering-table) | Behavior | Tinkering Table |
| [Awakened Supremium color](#awakened-supremium-color) | Behavior | Awakened Supremium items and blocks |
| [Tooltip full stops](#tooltip-full-stops) | Behavior | Tooltips of MA, Agradditions and Automation items |
| [Augment stacking](#augment-stacking) | Behavior | MA's augments |
| [Higher augment works](#higher-augment-works) | Behavior | MA's Strength and Absorption augments |
| [Watering cans](#watering-cans) | Behavior | MA's watering cans |
| [Detailed armor](#detailed-armor) | Behavior (off by default) | MA's Awakened Supremium armor |

### [Growth Accelerators](docs/growth-accelerator-changes.md)

Dense Growth Accelerators get the same changes. Plants grow exactly as fast as before. An accelerator gives its plant a
random tick once per cycle, about every 10 seconds (MA's `growthAcceleratorCooldown`).

- **Light when active**: an accelerator glows while it has a plant in range.

  ![Mystical Agriculture's six Growth Accelerators glowing along the seam of their texture](docs/images/accelerators-lit.png)

- **Grouped runs**: an unbroken column is ticked as one unit by its top block, which searches the column once per
  accelerator cycle instead of once per block. The blocks below only check in every 10 minutes.

  ![Six Inferium Growth Accelerators under farmland with a growing Inferium crop. In Mystical Agriculture each block ticks and runs its own search line up to the plant: 6 ticks, 6 searches. In MA: Expanded only the top block, the head, ticks and searches, giving the plant all 6 random ticks at once, while the 5 below it sleep: 1 tick, 1 search](docs/images/grouped-runs.png)

- **No ticks for grown plants**: a fully grown plant gets no more random ticks, which did nothing. Plants that still
  use random ticks once grown keep getting them.

  ![One Inferium Growth Accelerator under farmland with a fully grown Inferium crop. In Mystical Agriculture green +1s float around the plant: it still gets a random tick every 10 seconds. In MA: Expanded the accelerator is lit and the plant sleeps, Zzz: no random ticks until it is replanted](docs/images/grown-plants.png)

- **Result**, for a full column under a crux: 92% fewer blocks checked while the plant grows, 96% fewer once it's
  grown.

  ![Work per accelerator cycle for one full column: Mystical Agriculture checks 1593 blocks; MA: Expanded, 120 while the plant grows and 67 once it's grown; 6 Dense Growth Accelerators, 65 and 12. Scheduled ticks drop from 54 to about 2, or 1 with dense ones. Random ticks while growing stay at 54; once grown, Mystical Agriculture still gives 54 and MA: Expanded none](docs/images/accelerator-comparison.png)

### [Machines](docs/performance-and-behavior-changes.md#machines)

#### [Redstone control](docs/performance-and-behavior-changes.md#redstone-control)

- **A redstone mode per machine**: a tab on top of the machine's screen picks Ignore Redstone, Pause When
  Powered (the default), Run When Powered, Pulse (one operation per redstone pulse) or Always Off. Click for the next mode, right-click or Shift-click for the previous one.
- **Kept until broken**: machines nobody picked a mode for follow `defaultRedstoneMode`; a picked mode stays until the
  machine is broken.
- **Covers 13 machines**:
  - Mystical Agriculture: Harvester, Soulium Spawner, Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser
  - Mystical Automation: Fertilizer, Farmer, Infuser, Crafter, Infusion Altarnator, Awakening Altarnator,
    Enchanternator
- **Basic redstone control**: with `fullRedstoneControl` off, all 13 pause while powered and there's no tab. With
  both off, machines react to redstone as in their own mods.
- **While stopped**: the machine shows its off face, keeps burning fuel into its energy and keeps its progress.

![The Essence Furnace's rearranged screen with the redstone mode tab on top, showing a redstone torch, and its tooltip: "Redstone: Pause When Powered", then "Works until it gets a redstone signal" and "Left-click: next mode, right-click: previous". Beside it, whether the machine works unpowered and powered in each mode: Ignore Redstone yes and yes, Pause When Powered yes and no, Run When Powered no and yes, Pulse no and once per pulse, Always Off no and no](docs/images/full-redstone-control.png)

![Basic redstone control: an Essence Furnace next to a redstone block. In Mystical Agriculture it keeps working; in MA: Expanded it shows its off face and pauses. Below, a table of the machines that pause on a signal: the Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser, Farmer, Infuser, Crafter, Infusion Altarnator, Awakening Altarnator and Enchanternator go from No to Yes; the Harvester, Soulium Spawner and Fertilizer already did](docs/images/machine-redstone.png)

#### [Show working area](docs/performance-and-behavior-changes.md#show-working-area)

![The top of the Harvester's screen with the Show Working Area tab forward, showing an Eye of Ender, left of the redstone mode tab, and its tooltip: "Show Working Area: On", then "Shows the blocks this machine works on in white" and "The block it works on next is green" Below, a Harvester facing a 5 by 5 field of Inferium crops, with a white see-through box over the field and a green box over the next block it checks; the crops before it are harvested and replanted. Beside the field, the tab while off, showing a spyglass](docs/images/working-area.png)

- **See what a machine covers**: a tab on top of the Harvester's, Soulium Spawner's and Fertilizer's screens
  shows the blocks the machine works on as a white see-through box in the world. The tab shows an Eye of Ender while
  on and a spyglass while off. It stays on after the screen is closed, until it's clicked again, and only the player
  who turned it on sees it.
- **Next block**: the Harvester and Fertilizer go through their area one block at a time; the one they work on next
  is green. The Soulium Spawner picks a random spot, so it has none.
- **Follows upgrades**: the box grows with the machine's range (the Harvester's from 3×3 to 15×15), and follows it if
  it's turned.

#### [Upgrade effects](docs/performance-and-behavior-changes.md#upgrade-effects)

![A Supremium Machine Upgrade's tooltip, holding Shift in a machine's screen. In Mystical Agriculture it only shows the multipliers: Operation Speed 40x, Fuel Usage 48x, Fuel Capacity 6x, Area +5. In MA: Expanded each stat also shows its value on the open machine before and after the upgrade](docs/images/upgrade-effects.png)

- **What an upgrade does here**: while a machine's screen is open, a machine upgrade's tooltip (with Shift) shows
  each stat on that machine before and after: `Operation Speed: 40x (200 → 5 ticks)`, `Fuel Usage: 48x (20 → 960 FE/t)`,
  `Fuel Capacity: 6x (80,000 → 480,000 FE)`, `Area: +5 (3×3 → 13×13)`.
- **Energy per operation**: a new line, the fuel usage per tick times the ticks per operation, since faster upgrades
  raise the fuel usage more than they cut the time.
- **Unused stats**: the area is struck out on machines that have none.
- **Base stats**: hovering the empty upgrade slot shows the machine's stats without an upgrade.

#### [Machine sides](docs/performance-and-behavior-changes.md#machine-sides)

![The Essence Furnace's screen with its Sides tab, a hopper, left of the redstone mode tab, open. Above the inventory and hotbar, the machine's slots give way to a Sides panel: a grid of the furnace's six sides unfolded around its front, with Top above the front, Left and Right beside it, and Bottom and Back below. The top is blue with an I for Input, the left yellow with an F for Fuel and the right orange with an O for Output. Right of the grid, the two centred together, are the Auto-Input and Auto-Output switches side by side, both on: one a hopper with a light blue arrow going into it, the other a hopper with a light orange arrow coming out of it. A Reset button is right under them. Beside the screen, the six modes and what each does: Default, untinted; Input, blue, I; Fuel, yellow, F; Output, orange, O; Input/Output, purple, IO; and None, grey
](docs/images/machine-sides.png)

- **Choose what each side does**: a Sides tab on top of the 13 fuel-powered machines' screens swaps the machine's
  slots for a grid of its six sides, keeping the inventory below. Left-click a square for its next mode, right-click
  for the previous one: Input (blue, I), Fuel (yellow, F), Output (orange, O), Input/Output (purple, IO) or None
  (grey, pipes and cables don't connect). Sides left on Default work as in the machine's own mod, and modes a
  machine can't use are skipped.
- **Fuel apart from inputs**: an item that is both fuel and a recipe input goes into the input slots through an Input
  side and into the fuel slot through a Fuel side.
- **Turns with the machine**: sides are set relative to its front; hovering one shows its compass direction, like
  `Left (East)`.

#### [Auto-input and auto-output](docs/performance-and-behavior-changes.md#auto-input-and-auto-output)

![A working Essence Furnace seen from the front, with a chest on three of its sides and what each holds in an inventory slot above it. The chest on its left (west), an Input side, holds 47 raw iron, and a blue arrow points from it into the furnace. The chest on top, a Fuel side, holds 23 coal, and a yellow arrow points down from it into the furnace. The chest on its right (east), an Output side, holds 17 iron ingots, and an orange arrow points from the furnace into it. Auto-Input and Auto-Output are on](docs/images/auto-transfer.png)

- **No cables needed**: with Auto-Input on, the machine pulls inputs and fuel from the blocks next to its Input and
  Fuel sides; with Auto-Output on, it pushes what it made into the blocks next to its Output sides. A chest on the
  left set to Input, one on top set to Fuel and one on the right set to Output is a whole setup.
- **Keeps up with upgrades**: 16 items in and 32 out per side each second, times how much faster the upgrade makes
  the machine: 640 in and 1,280 out for a Supremium Essence Furnace.
- **Cheap**: machines move items on different ticks, skip sides with nothing to do, wait longer while idle, and
  between two machines only the one pushing moves the items.

#### [Screen layout](docs/performance-and-behavior-changes.md#screen-layout)

![The Essence Furnace screen before and after. Mystical Agriculture: 176 by 194, a tall energy bar on the left, the fuel slot under a flame, the slots low in the middle. MA: Expanded: 16 rows shorter, a shorter energy bar above an empty fuel slot with a coal outline, the slots, arrow and output centred and moved up under the title, the inventory moved up with them](docs/images/screen-layout.png)

- **Tidier screens** for the Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser, Soulium Spawner and
  Harvester, and for Mystical Automation's machines: energy bar and fuel slot in a column on the left, the
  machine's slots centred and moved up, so the screens are shorter and fit small windows with the tabs on top. No
  burn flame.
- **Infuser**: the selected essence is green, and without Mystical Agradditions the unusable Insanium slot is left out.

  ![The Infuser's essence row before and after, without Mystical Agradditions and with Imperium selected. Mystical Automation: six essence slots, Inferium to Supremium and an empty Insanium slot it can't use, with the selected essence's button in black. MA: Expanded: the row ends at Supremium, with the selected essence's button in green](docs/images/infuser-screen.png)

- **Empty fuel slot**: shows a coal outline, and the fuel left on hover while something is burning.
- **Matching titles**: the Enchanter and Tinkering Table titles line up with the machines'.

#### [Performance](docs/performance-and-behavior-changes.md#machines)

- **No per-tick client updates**: the Harvester, Essence Furnace, Seed Reprocessor, Soul Extractor and Ore Infuser
  no longer send their whole contents to nearby players every tick while they run. Nothing on the client used them.
  They still send it when the chunk loads and when the machine starts or stops.
- **Soulium Spawner**: sends an update only when its mob changes, holding just the mob, so clients no longer
  rebuild the mob 20 times a second. Like vanilla spawners, the mob only spins while a player is within 16 blocks.
- **Cached redstone signal**: machines whose work depends on redstone check the signal only when a block next to
  them changes, instead of every tick.
- **Unchanged**: speed, range, fuel use and recipes.

![Work one running machine does per second: client updates sent drop from 20 to 0 for the Harvester, Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser and Soulium Spawner; the Soulium Spawner's mob rebuilt on clients from 20 to 0; and blocks read for redstone from 120-840 to 0 for the 13 machines that pause on redstone](docs/images/machine-performance.png)

### [Tinkering Table](docs/performance-and-behavior-changes.md#tinkering-table)

> **Off by default.** This mod is replacing the Tinkering Table with two tables of its own, so the table has no
> recipe and is left out of the creative tab and JEI. Placed tables still work. To bring it back, set
> `hideTable = false` under `[TinkeringTable]`; the changes below then apply to it.

![The Tinkering Table's screen. In Mystical Agriculture, an Awakened Supremium Sword sits in the middle, with the four padlocked elemental essence slots in a column on the left, the two augment slots on the right, and an arrow pointing at the sword from each side. In MA: Expanded the item is on the left in its box, its two augment slots side by side right of it at the top under the heading Augments, and the four essence slots in a row under them under the heading Essences (WIP); there are no arrows. An Inferium Staff opens all four essence slots and the first augment slot, the second padlocked; the Awakened Supremium Sword opens both augment slots, the essence slots padlocked](docs/images/tinkering-table.png)

- **New layout**: the item on the left, its augment slots side by side at the top right under Augments, the essence
  slots in a row under them, no arrows. Padlocked slots still show.
- **No hidden essence**: shift-clicked essence no longer goes into padlocked slots, out of sight.
- **No useless items**: items with no augment slots that take no essence can't be put in the table.

### [Awakened Supremium color](docs/performance-and-behavior-changes.md#awakened-supremium-color)

![The Awakened Supremium Sickle's tooltip before and after. Its tier, 5, is red in both, since Awakened Supremium is still tier 5. Its area, 17x17, is red like Supremium Essence in Mystical Agriculture and orange like Awakened Supremium Essence in MA: Expanded](docs/images/awakened-supremium-color.png)

- **Orange, not red**: ranges and upgrade stats in the tooltips of Awakened Supremium items and blocks are shown in
  Awakened Supremium's orange instead of Supremium's red: the ranges of the Growth Accelerator, Watering Can and
  Scythe, the machine upgrade's stats and the Dense Awakened Supremium Growth Accelerator's values. Tiers stay red,
  since Awakened Supremium is still tier 5. The color can be changed in the config.

### [Tooltip full stops](docs/performance-and-behavior-changes.md#tooltip-full-stops)

- **No full stop at the end**: MA's tooltip lines lose the full stop at their end, as this mod's have none:
  "Grants Strength I", not "Grants Strength I.". Full stops inside a line stay. Mystical Agradditions' and Mystical
  Automation's items too, and other mods can be added in the config.

### [Augment stacking](docs/performance-and-behavior-changes.md#augment-stacking)

![The tooltips of three augments, each ending in a new line. Health Boost V: "Doesn't stack: one across all your armor is enough", in amber. Strength III: "Doesn't stack: one per tool is enough", in amber. Speed III: "Stacks: each one adds more", in green](docs/images/augment-stacking.png)

- **Says whether it stacks**: each augment's tooltip says whether more than one of its kind does anything, so you
  don't craft four Health Boosts to find that one across all your armor was enough. MA has no setting to make them
  stack.

### [Higher augment works](docs/performance-and-behavior-changes.md#higher-augment-works)

![Strength I and III on an Awakened Supremium Sword, its tooltip side by side. Both show the sword's own 29 Attack Damage and 1.6 Attack Speed. Mystical Agriculture adds Strength I's "+5 Attack Damage": only the first one works, 34 a hit. MA: Expanded adds Strength III's "+20 Attack Damage": the higher one works, 49 a hit](docs/images/higher-augment-wins.png)

Of two Strengths on one tool, or two Absorptions across your armor, MA only uses the one in the first slot (or on the
first armor piece), even if it's the lower. Now the higher one works, wherever it is, whichever table put it on.

### [Watering cans](docs/performance-and-behavior-changes.md#watering-cans)

![MA's seven watering cans, from the basic one to Awakened Supremium, empty and filled in inventory slots. In Mystical Agriculture a filled can looks empty. In MA: Expanded a filled can shows a blue line of water along the top of its body](docs/images/watering-cans-filled.png)

- **Filled cans look filled**: water shows along the top of the can, in the inventory, the hotbar and the hand.
- **Sparkles on ticked plants**: each plant a can gives a growth tick gets a few small sparkles, a smaller bone
  meal's in the pink of MA's Fertilized Essence, so you can see which plants it reaches.

  ![A young and a grown Inferium crop on moist farmland, watered, twice. In Mystical Agriculture nothing shows which crop grew. In MA: Expanded the young crop, the one that grew, has 2 small pink sparkles on it and the grown one none](docs/images/watering-can-sparkles.png)

- **Softer sound**: half MA's volume, a little deeper, and fading in, for long watering sessions.
- **Empty-can message**: using an empty can says to fill it at a water source first. MA says nothing.

  ![The hotbar with an empty Watering Can selected, after right-clicking a crop with it, twice. In Mystical Agriculture nothing happens. In MA: Expanded it says what to do: "Fill the Watering Can at a water source first" shows above the hearts and food, where the game shows such messages](docs/images/watering-can-empty.png)

### [Detailed armor](docs/performance-and-behavior-changes.md#detailed-armor)

> **Off by default.** This changes how MA's armor looks, so it stays off until you turn it on: set `enabled = true`
> under `[DetailedArmor]`. Each piece can then be turned off on its own.

![MA's Awakened Supremium helmet, chestplate, leggings and boots, top to bottom. In Mystical Agriculture they are plain boxes, as on any armor. In MA: Expanded they are built up from small parts: a ringed helm with twisted horns, a mail shirt with layered shoulder plates, plated leggings with knee and shin guards, and ringed boots with a flared cuff and a toe cap](docs/images/detailed-armor-pieces.png)

![Steve in the whole Awakened Supremium set, from the front and the back. In Mystical Agriculture it is plain boxes, as on any armor. In MA: Expanded it is the ringed helm with its horns, the mail shirt with its shoulder plates, the plated leggings and the ringed boots](docs/images/detailed-armor-set.png)

The Awakened Supremium armor gets models as detailed as its items: the helmet is a ringed helm with twisted horns,
the chestplate a mail shirt with layered shoulder plates, the leggings plate with knee and shin guards, and the boots
ringed, with a flared cuff and a toe cap. They show on players, mobs and armor stands. Only the look changes, so each
player's config decides.

## [Bug fixes](docs/performance-and-behavior-changes.md#bug-fixes)

Fixes to bugs in Mystical Agriculture. Each one has its own config option.

| Fix | Block |
|---|---|
| [Item duplication](#harvester-item-duplication) | Harvester |
| [Progress arrow overflow](#progress-arrow-overflow) | Machines with a progress arrow or bar |

### [Harvester item duplication](docs/performance-and-behavior-changes.md#item-duplication-fix)

- **Bug**: a drop split between a partly filled slot and an empty one created extra items.
- **Fix**: the empty slot only gets what's left of the drop.

![62 wheat in the Harvester's first slot and a harvest drop of 3. Mystical Agriculture ends with 64 and 3, 67 wheat, 2 created; MA: Expanded with 64 and 1, 65 wheat, none created](docs/images/harvester-duplication.png)

### [Progress arrow overflow](docs/performance-and-behavior-changes.md#progress-arrow-overflow-fix)

- **Bug**: a machine given a faster upgrade while stopped part way through an operation drew its progress arrow far
  past its end, across the screen.
- **Fix**: the arrow stops at its full length.

## [Configuration](docs/configuration.md)

`config/mysticalagricultureexpanded-common.toml` (restart to apply):

```toml
[General]
	onlyEnable = []                   # e.g. ["Machines", "WateringCans"]: only those sections, the rest off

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
	pauseFarSpawnerAnimation = true   # Soulium Spawner mob still with no player near
	spawnerAnimationRange = 16
	fixHarvesterItemDuplication = true
	fixProgressOverflow = true
	rearrangeScreens = true           # tidier machine screens
	hideUnusableInsaniumSlot = true   # no Insanium slot on the Infuser without Agradditions
	fullRedstoneControl = true        # a redstone mode per machine
	defaultRedstoneMode = "PAUSE_WHEN_POWERED"
	basicRedstoneControl = true       # when full is off: every machine pauses while powered
	cacheRedstoneSignal = true
	showWorkingArea = true            # tab that shows a machine's area in the world
	showUpgradeEffects = true         # upgrade tooltips show what they do on the open machine
	sideConfiguration = true          # Sides tab: what each side lets in and out
	autoTransfer = true               # Auto-Input and Auto-Output switches
	autoTransferInterval = 20         # ticks between item moves
	autoInputItems = 16               # per input side per move, without an upgrade
	autoOutputItems = 32              # per output side per move, without an upgrade
	autoTransferScalesWithUpgrades = true

[TinkeringTable]
	enabled = true                    # all changes on/off
	lockedSlotsTakeNoEssence = true   # no shift-clicked essence in padlocked slots
	rejectItemsWithoutSlots = true    # no items the table can do nothing with
	hideTable = true                  # no recipe, not in the creative tab or JEI
	rearrangeScreen = true            # item left, slots in rows, no arrows

[AugmentingTable]
	enabled = true                    # the table on/off
	warnUnfillableSlots = true        # red slots no augment can usefully fill
	warnNonStackingAugments = true    # amber slots whose augment does nothing
	listAugments = true               # empty augment slots list applicable augments
	listAugmentsThatDoNothing = false # and those that won't stack

[AwakenedSupremiumColor]
	enabled = true                    # orange values in Awakened Supremium tooltips
	color = "#E28400"

[TooltipFullStops]
	enabled = true                    # no full stop at the end of MA's tooltip lines
	mods = ["mysticalagriculture", "mysticalagradditions", "mysticalautomation"]

[AugmentStacking]
	enabled = true                    # augment tooltips say whether they stack
	highestWins = true                # the higher Strength or Absorption works, not the first

[WateringCans]
	enabled = true                    # all changes on/off
	showFilled = true                 # filled cans show their water
	growthParticles = true            # sparkles on the plants a can ticks
	particlesOnlyOnGrowingPlants = true
	particlesPerPlant = 2
	particleSize = 0.5                # of bone meal's
	particleColor = "#E564D4"         # Fertilized Essence pink
	softerSound = true
	soundVolume = 0.25                # MA: 0.5
	soundPitch = 0.9                  # MA: 1.0
	soundFadeInTicks = 10
	emptyCanMessage = true            # "fill it first" when an empty can is used

[DetailedArmor]
	enabled = false                   # all changes on/off; off by default
	awakenedSupremiumShoulderPlates = true
	awakenedSupremiumHorns = true
	awakenedSupremiumRingedHelmet = true
	awakenedSupremiumChainmailChestplate = true
	awakenedSupremiumPlatedLeggings = true
	awakenedSupremiumRingedBoots = true
```

Disabled features lose their recipes and are hidden from the creative tab and JEI; placed blocks stay but stop
working.

## Docs

**Features**

- [Dense Growth Accelerators](docs/dense-growth-accelerators.md)
- [Augmenting Table](docs/augmenting-table.md)

**Performance and behavior changes**

- [Overview](docs/performance-and-behavior-changes.md): every change to existing blocks of Mystical Agriculture and
  Mystical Automation, including the machine changes
- [Growth Accelerator changes](docs/growth-accelerator-changes.md): grouped runs, no ticks for grown plants, light
  when active

**Reference**

- [Configuration](docs/configuration.md)
- [Development](docs/development.md)

## Credits

The Dense Growth Accelerator textures and the Growth Accelerator glow textures are built from Mystical Agriculture's
Growth Accelerator textures by BlakeBr0, used under the
[MIT License](https://github.com/BlakeBr0/MysticalAgriculture/blob/26.1/LICENSE) (Copyright (c) 2018 BlakeBr0).

The images in `docs/images/` also show Mystical Agriculture's Growth Accelerator, machine, crop, Inferium flower,
Awakened Supremium Sickle, Supremium and Awakened Supremium tool, augment, Tinkering Table, essence and Infusion Crystal
textures and Essence Furnace screen, Cucumber's energy bar, Mystical
Agradditions' Nether Star Crux texture and Mystical Automation's machine textures and Infuser screen by BlakeBr0 (MIT License), and
Minecraft's farmland, wheat, dirt, redstone block, gunpowder, redstone torch, redstone dust, repeater, barrier, clock, Eye of Ender,
hopper, raw iron, iron ingot and chest textures, font, tooltip, button, inventory slot style and creative inventory tab
(Mojang Studios).

## License

[MIT](LICENSE). Third-party notices, including Mystical Agriculture's for the derived textures, are in [NOTICE](NOTICE).
