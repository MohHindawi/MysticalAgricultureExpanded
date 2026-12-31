# Configuration

Everything is in `config/mysticalagricultureexpanded-common.toml`. It's a NeoForge STARTUP config: it's read once at
launch, before registration, so changes need a restart. Each side (client, server) uses its own copy, so give a server
and its players the same file. Every value is commented and range-checked in the file itself.

## Options

| Key | Default | What it does |
|---|---|---|
| `General.onlyEnable` | `[]` | Leave empty to turn each feature on or off with its own section's `enabled` switch. To have only a few features, list their sections, e.g. `["Machines", "WateringCans"]`: every section not listed is then off, including ones a later version adds. A listed section still follows its own switches, so `DetailedArmor` also needs `DetailedArmor.enabled`. Names are case-sensitive; one that isn't a section is logged as a warning at launch. Sections: `GrowthAccelerators`, `DenseGrowthAccelerators`, `Machines`, `TinkeringTable`, `AugmentingTable`, `AugmentStacking`, `AwakenedSupremiumColor`, `TooltipFullStops`, `WateringCans`, `DetailedArmor` |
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
| `Machines.enabled` | `true` | Master switch for the [changes to MA's and Mystical Automation's machines](performance-and-behavior-changes.md#machines). Off = they work exactly as in their own mods |
| `Machines.skipUnusedClientSync` | `true` | Stops the Harvester, Essence Furnace, Soul Extractor, Seed Reprocessor and Ore Infuser sending their whole contents to nearby players every tick while they run; the Soulium Spawner only sends when its recipe changes, and then only the recipe |
| `Machines.pauseFarSpawnerAnimation` | `true` | The mob in the Soulium Spawner's cage stops spinning, and its flame particles stop, while no player is within `spawnerAnimationRange` blocks, like vanilla spawners. Spawning isn't affected; only changes what players see |
| `Machines.spawnerAnimationRange` | `16` (1–64) | How near a player has to be for the Soulium Spawner to animate, with `pauseFarSpawnerAnimation`. Vanilla spawners use 16 |
| `Machines.fixHarvesterItemDuplication` | `true` | Stops the Harvester creating extra items when a drop is split between a partly filled slot and an empty one |
| `Machines.fixProgressOverflow` | `true` | Keeps the progress arrows and bars of MA's and Mystical Automation's machine screens inside their frame when a machine has more progress than its operation time, which happens when it gets a faster upgrade while stopped part way through. Only changes how the screens look. [Progress arrow overflow fix](performance-and-behavior-changes.md#progress-arrow-overflow-fix) |
| `Machines.rearrangeScreens` | `true` | Rearranges the screens of MA's Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser, Soulium Spawner and Harvester, and of Mystical Automation's Farmer, Fertilizer, Infuser, Crafter, Infusion Altarnator, Awakening Altarnator and Enchanternator: energy bar and fuel slot in a column on the left, the machine's slots centred and moved up so the screen is shorter, no burn flame. The Infuser's selected essence is green. The Enchanter's and Tinkering Table's titles are lowered to match. Only changes how the screens look, so a server and its players can differ. [Screen layout](performance-and-behavior-changes.md#screen-layout) |
| `Machines.hideUnusableInsaniumSlot` | `true` | Only with `rearrangeScreens`: without Mystical Agradditions, leaves the Insanium slot, its progress bar and its selection button off Mystical Automation's Infuser screen, since the Infuser can't make Insanium essence without it. Only changes how the screen looks. [Screen layout](performance-and-behavior-changes.md#screen-layout) |
| `Machines.fullRedstoneControl` | `true` | Each fuel-powered machine of MA and Mystical Automation gets its own redstone mode, picked from a tab on top of its screen: ignore redstone, pause when powered, run when powered, one operation per redstone pulse, or always off. Off = `basicRedstoneControl` applies, and the modes already picked are kept for when it is turned back on. [Full redstone control](performance-and-behavior-changes.md#full-redstone-control) |
| `Machines.defaultRedstoneMode` | `PAUSE_WHEN_POWERED` (`IGNORE`, `PAUSE_WHEN_POWERED`, `RUN_WHEN_POWERED`, `PULSE`, `OFF`) | With `fullRedstoneControl`, the mode of machines nobody has picked one for. Changing it also changes those machines |
| `Machines.basicRedstoneControl` | `true` | Only when `fullRedstoneControl` is off: the Essence Furnace, Seed Reprocessor, Soul Extractor and Ore Infuser, and Mystical Automation's Farmer, Infuser, Crafter, Infusion Altarnator, Awakening Altarnator and Enchanternator pause while they get a redstone signal, like the Harvester, Soulium Spawner and Fertilizer already do. With both off, every machine reacts to redstone as in its own mod. [Basic redstone control](performance-and-behavior-changes.md#basic-redstone-control) |
| `Machines.cacheRedstoneSignal` | `true` | Machines whose work depends on a redstone signal remember the signal and only check it again when a block next to them changes, instead of every tick |
| `Machines.showWorkingArea` | `true` | Adds a Show Working Area tab to the screens of MA's Harvester and Soulium Spawner and Mystical Automation's Fertilizer. While on, the player sees the blocks the machine works on as a white see-through box in the world, and the next block the Harvester or Fertilizer works on in green, even with the screen closed. Only that player sees it. The server's setting decides whether the tab shows. [Show working area](performance-and-behavior-changes.md#show-working-area) |
| `Machines.showUpgradeEffects` | `true` | While a machine's screen is open, machine upgrade tooltips (with Shift) show what each stat comes to on that machine: ticks per operation, fuel usage, energy per operation, fuel capacity and area, without an upgrade and with it. The area is struck out on machines without one. Hovering the empty upgrade slot shows the machine's stats without an upgrade. Only changes how tooltips look, so a server and its players can differ. [Upgrade effects](performance-and-behavior-changes.md#upgrade-effects) |
| `Machines.sideConfiguration` | `true` | Adds a Sides tab to the screens of the 13 fuel-powered machines of MA and Mystical Automation, which swaps the machine's slots for a grid of its six sides, keeping the inventory below. Clicking a square sets what it lets in and out: Input, Fuel, Output, Input/Output or None (pipes and cables don't connect). Sides left on Default work as in the machine's own mod, and sides turn with the machine. Off = every side works as in its own mod; sides already set are kept for when it's back on. The server's setting decides whether the tab shows. [Machine sides](performance-and-behavior-changes.md#machine-sides) |
| `Machines.autoTransfer` | `true` | Only with `sideConfiguration`: adds Auto-Input and Auto-Output switches to the Sides tab. With them on, the machine pulls its inputs and fuel from the blocks next to its input and fuel sides, and pushes what it made into the blocks next to its output sides. A machine paused by redstone keeps moving items. [Auto-input and auto-output](performance-and-behavior-changes.md#auto-input-and-auto-output) |
| `Machines.autoTransferInterval` | `20` (1–200) | Ticks between a machine's item moves. A machine with nothing to move waits longer, up to 8 times this, until a block next to it is placed or broken |
| `Machines.autoInputItems` | `16` (1–1024) | Items a machine pulls in through each input side per move, without an upgrade. Fuel sides pull as many times more as the upgrade multiplies the machine's fuel usage |
| `Machines.autoOutputItems` | `32` (1–1024) | Items a machine pushes out through each output side per move, without an upgrade |
| `Machines.autoTransferScalesWithUpgrades` | `true` | Multiplies `autoInputItems` and `autoOutputItems` by how much faster the machine's upgrade makes it, so a fast machine is kept fed and emptied |
| `TinkeringTable.enabled` | `true` | Master switch for the [changes to MA's Tinkering Table](performance-and-behavior-changes.md#tinkering-table). Off = it works exactly as in MA |
| `TinkeringTable.lockedSlotsTakeNoEssence` | `true` | Keeps shift-clicked elemental essence out of the padlocked essence slots. MA puts it in them while the item in the table doesn't take essence, or with no item in it, where it can't be seen. The server's config decides |
| `TinkeringTable.rejectItemsWithoutSlots` | `true` | Keeps items out of the table that have no augment slots and don't take elemental essence. Every tool and armor piece of MA and Mystical Agradditions has at least one, so this is for other mods' items. The server's config decides |
| `TinkeringTable.rearrangeScreen` | `true` | Lays out the screen anew: the item on the left, its augment slots side by side right of it at the top under an Augments heading, and the four elemental essence slots in a row under them. The arrows go. Only changes how the screen looks, so each player's config decides |
| `TinkeringTable.hideTable` | `true` | Takes the Tinkering Table out of the game: its recipe goes, and it leaves the creative tab and JEI. This mod is replacing it with two tables of its own. Tables already placed still work, so nothing in them is lost. Set to `false` to keep it. The server's config decides the recipe, each player's the creative tab and JEI |
| `AugmentingTable.enabled` | `true` | The [Augmenting Table](augmenting-table.md), which puts augments on tools and armor and takes them off. Off = it has no recipe and is gone from the creative tab and JEI, and placed tables don't open. Whatever is in one stays in it |
| `AugmentingTable.warnUnfillableSlots` | `true` | Shows an empty augment slot in red, with "None exist" under its heading and a tooltip saying why, when no augment can usefully go in it: none that is turned on fits the equipment at its tier, or every one that fits doesn't stack with the augments already on it or in the slots before it. [Slots no augment exists for](augmenting-table.md#slots-no-augment-exists-for). Only changes how the screen looks, so each player's config decides |
| `AugmentingTable.warnNonStackingAugments` | `true` | Shows an augment slot and its heading in amber, with a tooltip saying why, when the augment in it does nothing because another of its kind is on the equipment and the two don't stack: two Health Boosts, or the lower of two Strengths. Speed and Attack AOE add up, so they're never amber. [Augments that do nothing](augmenting-table.md#augments-that-do-nothing). Only changes how the screen looks, so each player's config decides |
| `AugmentingTable.listAugments` | `true` | Hovering over an empty augment slot, with nothing carried, lists the augments applicable to the equipment, one line per kind, and counts those that fit but won't stack with its equipped augments and those turned off. A red slot keeps its warning instead. [Applicable augments](augmenting-table.md#applicable-augments). Only changes how the screen looks, so each player's config decides |
| `AugmentingTable.listAugmentsThatDoNothing` | `false` | Needs `listAugments`. Lists the augments that fit but won't stack with the equipment's equipped augments under the applicable ones, instead of only counting them. Each player's config decides |
| `AwakenedSupremiumColor.enabled` | `true` | Values in the tooltips of Awakened Supremium items and blocks (growth accelerator, watering can, sickle and scythe ranges, machine upgrade stats, Dense Growth Accelerator) are orange instead of Supremium's red. Tiers stay red, since Awakened Supremium is still tier 5. Only changes how tooltips look, so a server and its players can differ. [Awakened Supremium color](performance-and-behavior-changes.md#awakened-supremium-color) |
| `AwakenedSupremiumColor.color` | `"#E28400"` (`#RRGGBB`) | The orange, by default the brightest orange of Awakened Supremium Essence |
| `TooltipFullStops.enabled` | `true` | Takes the full stop off the end of each tooltip line of the listed mods' items, so MA's "Grants Strength I." reads "Grants Strength I", as this mod writes its own lines. Full stops inside a line and an ellipsis at its end stay. Only changes how tooltips look, so a server and its players can differ. [Tooltip full stops](performance-and-behavior-changes.md#tooltip-full-stops) |
| `TooltipFullStops.mods` | `["mysticalagriculture", "mysticalagradditions", "mysticalautomation"]` | The mods, by id, whose items' tooltip lines lose their full stop |
| `AugmentStacking.enabled` | `true` | Each of MA's augments says in its tooltip whether more than one of its kind does anything: armor augments that don't stack count once across all the armor a player wears, tool augments once per tool, and Speed and Attack AOE add up. [Augment stacking](performance-and-behavior-changes.md#augment-stacking). Only changes how tooltips look, so a server and its players can differ |
| `AugmentStacking.highestWins` | `true` | Of two Strength augments on one tool, or two Absorption augments across a player's armor, the higher one works, wherever it is. Off = MA's behaviour: the one in the earlier slot (or on the armor piece ticked first) works, even if lower. The server's setting decides what works; the Augmenting Table's amber warning follows the player's, so set it the same on both. [Higher augment works](performance-and-behavior-changes.md#higher-augment-works) |
| `WateringCans.enabled` | `true` | Master switch for the [changes to MA's watering cans](performance-and-behavior-changes.md#watering-cans), the basic one and the six essence ones. Off = they work and look exactly as in MA |
| `WateringCans.showFilled` | `true` | A filled can shows water along its top, in the inventory, the hotbar and the hand; an empty one looks as in MA. Only changes how the can looks, so each player's config decides |
| `WateringCans.growthParticles` | `true` | Small pink sparkles, a smaller and sparser bone meal's, on each plant a can gives a growth tick to, so players can see which plants it reaches. The server's config decides, apart from `particleSize` and `particleColor` |
| `WateringCans.particlesOnlyOnGrowingPlants` | `true` | Sparkles only on plants still growing (crops, saplings, stems, berry bushes, chorus flowers...). Off = also on fully grown crops and on grass, moss, nylium and mycelium, which the can ticks too |
| `WateringCans.particlesPerPlant` | `2` (1–15) | Sparkles on each plant per growth tick. Bone meal shows 15 |
| `WateringCans.particleSize` | `0.5` (0.1–1.0) | Size of the sparkles, as a fraction of bone meal's. Each player's config decides |
| `WateringCans.particleColor` | `"#E564D4"` | Colour of the sparkles, as `#RRGGBB`. The default is the pink of MA's Fertilized Essence; bone meal's green is `#00E696`. Each player's config decides |
| `WateringCans.softerSound` | `true` | Plays the watering sound at `soundVolume` and `soundPitch`, fading in over `soundFadeInTicks` each time it starts, so it's easier on the ears when a can is used a lot. Off = it plays as in MA. Each player's config decides |
| `WateringCans.soundVolume` | `0.25` (0–1) | Volume of the watering sound. MA plays it at 0.5; 0 mutes it |
| `WateringCans.soundPitch` | `0.9` (0.5–2.0) | Pitch of the watering sound. MA plays it at 1.0; lower is deeper and duller |
| `WateringCans.soundFadeInTicks` | `10` (0–40) | Ticks the sound takes to fade in when it starts (20 ticks = 1 second). 0 starts it at full volume, as in MA |
| `WateringCans.emptyCanMessage` | `true` | Using an empty can, on a plant, a block or the air, says "Fill the <can> at a water source first" above the hotbar. MA says nothing. The server's config decides |
| `DetailedArmor.enabled` | `false` | Master switch for [detailed armor](performance-and-behavior-changes.md#detailed-armor), more detailed models for MA's armor as worn. Off by default: worn armor looks exactly as in MA. Turn it on to get every option below that is on. Only changes how armor looks, so each player's config decides |
| `DetailedArmor.awakenedSupremiumShoulderPlates` | `true` | The worn Awakened Supremium chestplate gets raised, layered shoulder plates, as on its item, on players, mannequins, armor stands and mobs. Not on babies or small armor stands. Off = it looks as in MA. Each player's config decides |
| `DetailedArmor.awakenedSupremiumHorns` | `true` | The worn Awakened Supremium helmet gets a twisted, ringed horn rising from each temple and sweeping back, with a smaller horn branching back from under it, as on its item, on players, mannequins, armor stands and mobs. Not on babies or small armor stands. Off = it looks as in MA. Each player's config decides |
| `DetailedArmor.awakenedSupremiumRingedHelmet` | `true` | The worn Awakened Supremium helmet is reshaped into a ringed helm, with a stepped top, raised rings, a ridged crest, a nose guard, cheek guards and a banded neck guard, in place of MA's box, on players, mannequins, armor stands and mobs. Not on babies or small armor stands. Its armor trim doesn't show. Off = it looks as in MA. Each player's config decides |
| `DetailedArmor.awakenedSupremiumChainmailChestplate` | `true` | The worn Awakened Supremium chestplate is reshaped into a mail shirt over the torso and arms, with a raised collar, a belt, a ringed hem, a ridged keel down the front and back, elbow rings and flared cuffs, in place of MA's boxes, on players, mannequins, armor stands and mobs. Not on babies or small armor stands. Its armor trim doesn't show. Off = it looks as in MA. Each player's config decides |
| `DetailedArmor.awakenedSupremiumPlatedLeggings` | `true` | The worn Awakened Supremium leggings are reshaped into plate over the legs, with three lames round each thigh, a raised knee ring with a ridged plate and a fan, a ridged shin plate and a hem inside the boots, and a belted waist (left out under the reshaped chestplate, whose hem covers it), in place of MA's boxes, on players, mannequins, armor stands and mobs. Not on babies or small armor stands. Its armor trim doesn't show. Off = they look as in MA. Each player's config decides |
| `DetailedArmor.awakenedSupremiumRingedBoots` | `true` | The worn Awakened Supremium boots are reshaped, with walls with cut corners under a flared cuff, two raised rings down the shin, a fan with a boss over the outside of the ankle, a ridged toe cap, a sole standing out round the foot and a heel, holding the leggings' shins (MA's or the reshaped ones), in place of MA's boxes, on players, mannequins, armor stands and mobs. Not on babies or small armor stands. Its armor trim doesn't show. Off = they look as in MA. Each player's config decides |

## Turning features off

Turning a feature or tier off:

- removes its crafting recipe;
- hides it from the creative tab and JEI;
- makes placed blocks inert and unlit. They stay in the world (nothing is deleted), and turning the feature on again
  brings them back to life.

The "uncraft into 9" recipes always stay, so players can get their accelerators back.

A feature that's off also leaves MA's and Mystical Automation's code alone: its mixins aren't applied, so it can't clash
with another mod changing the same code. Each side does this from its own file at launch. A mixin is only left out
when everything it serves is off, so this changes nothing in how the game plays. A few are always applied, as they do
nothing on their own: the block states MA's Growth Accelerators get for their glow (a server and its players need the
same ones), the machine screens' tabs and JEI's click areas, which follow the server's settings, and the fields other
code reads.

The `GrowthAccelerators`, `Machines`, `TinkeringTable`, `AwakenedSupremiumColor`, `TooltipFullStops`, `AugmentStacking` and `WateringCans` options only change how existing blocks and items of MA and Mystical Automation behave,
so they have no recipes or feature flags of their own, apart from `TinkeringTable.hideTable`, which gates the Tinkering Table's recipe.
What each one does is in [Performance and behavior changes](performance-and-behavior-changes.md).

## Feature flags (for datapacks and other mods)

Switches are exposed as Cucumber feature flags. Each tier has the flag
`mysticalagricultureexpanded:dense_<tier>_growth_accelerator`, which is on only when both the master switch and the
tier are enabled. Datapacks can use it as a recipe condition:

```json
"neoforge:conditions": [
  { "type": "cucumber:feature_flag", "flag": "mysticalagricultureexpanded:dense_inferium_growth_accelerator" }
]
```

`mysticalagricultureexpanded:tinkering_table` is on while MA's Tinkering Table is kept, that is while
`TinkeringTable.enabled` or `TinkeringTable.hideTable` is off. This mod overrides MA's recipe for the table
(`data/mysticalagriculture/recipe/tinkering_table.json`) with a copy gated on it.

`mysticalagricultureexpanded:augmenting_table` is on while `AugmentingTable.enabled` is, and gates the Augmenting
Table's recipe.

## Recipes and loot

Recipes and loot tables are plain datapack JSON (`data/mysticalagricultureexpanded/`), so packs can change them with a
datapack, KubeJS or CraftTweaker.
