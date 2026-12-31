# Augmenting Table

Puts augments on tools and armor, and takes them off. It works like Mystical Agriculture's Tinkering Table, without
the elemental essence.

## Crafting

| | | |
|---|---|---|
| Prudentium Ingot | Prudentium Ingot | Prudentium Ingot |
| Soulium Dust | Stone | Soulium Dust |
| Stone | Stone | Stone |

![The Augmenting Table as an item: large, its green top with a grid of light green lines on a stone stand with dark wooden corners, and small in an inventory slot with its name in a tooltip](images/augmenting-table-item.png)

## What it takes

- **Equipment slot**: any tool or armor piece that has at least one augment slot, which is every tool and armor piece
  of Mystical Agriculture and Mystical Agradditions. Other items, elemental essence included, stay out.
- **Augment slots**: augments only, and only those the equipment can take. A slot the equipment doesn't have stays
  padlocked.

Putting an augment in a slot puts it on the equipment, and taking it out takes it off. The equipment keeps its augments
when it is taken out of the table. Breaking the table drops the equipment with its augments on it.

## The screen

![The screen with a Supremium Pickaxe: the pickaxe large on the left over a red shadow; the Equipment slot with "Tier 5" in red; Augment I holding Mining AOE III, its name in Imperium blue; Augment II padlocked, "Locked" in faint grey](images/augmenting-table.png)

- The equipment shows large on the left, turning slowly over a shadow in its tier's colour. Armor shows as it
  looks worn, with no one wearing it, framed to fit. Anything else, tools and weapons, shows in 3D as it looks in the
  world. Both turn the same way.
  While the table is empty, a still grey pickaxe shows there instead, and in the equipment slot, in no tier's colour.
- Right of it are the equipment slot, under the heading Equipment, and the two augment slots, under Augment I and
  Augment II, with the same padlock and augment placeholders as Mystical Agriculture's table.
- The headings and the text under them are drawn a step smaller than the title, each label centred on its slot. The
  text is dark enough to read well on the light grey (a contrast of at least 4.5 to 1): tier colours are darkened only
  as far as that takes, so each keeps its hue. Locked slots are left faint on purpose.
- Under each heading:
  - Equipment: "Add tool or armor", or the equipment's tier, in its tier's colour.
  - Augment I and II: "Locked", "Empty", or the name of the augment in the slot, in the augment's tier
    colour. A long name wraps onto a second line; one too long for two lines is drawn smaller still. Names are
    never cut short.

A tier's colour is its essence's, as Mystical Agriculture colours them: Inferium yellow-green, Prudentium green,
Tertium orange, Imperium blue, Supremium red.

## Slots no augment exists for

An empty augment slot that no augment can usefully fill is red, with "None exist" under its heading. This is about
every augment in the game (or the modpack), not just the ones you carry, so there's no point crafting more to try.
Hovering over it says "No augment exists for this slot", and why:

![An Awakened Supremium Bow in the table: both augment slots red with "None exist" under them, and the tooltip over Augment I: "No augment exists for this slot", then "No augment goes on this item."](images/augmenting-table-no-augment.png)

- **No augment goes on this item.** No augment that is turned on is for this kind of equipment. In Mystical
  Agriculture that's bows, crossbows, spears, shears, fishing rods, sickles, scythes and staffs.
- **Its augments start at tier N.** Augments go on this kind of equipment, but none at its tier. An Inferium Sword
  can't take Strength or Attack AOE, which start at tier 3.
- **Its augments don't stack with each other.** Every augment that fits is of one kind, and two of a kind don't add
  up, so the slots after the first can't add anything. The tooltip lists what the item takes. An Awakened Supremium
  Pickaxe, Axe or Hoe only takes Mining AOE (or Tilling AOE), so its second slot is red.
- **Its other augments don't stack with these.** Every augment that fits is of the kind of an augment already on, and
  lists those.

If a modpack turns augments off (with Mystical Customization), they don't count, and the tooltip says how many more
would have fit. A red slot still takes an augment: it's a warning, not a lock.

What counts as one kind: the same augment at different levels, like Mining AOE I to IV, or Health Boost I to V.
Mystical Agriculture lets one item take two of a kind, but only one of them does anything: the larger area or the
higher level. Two Speeds and two Attack AOEs do add up,
so a slot is never red for those. An augment from another mod is a kind of its own.

The client works this out from its own list of augments, so if a player's Mystical Customization config turns on
other augments than the server's, the warning follows the player's.

## Augments that can go here

Hovering over an empty augment slot, with nothing carried, lists the augments that would do something in it: those
that fit the equipment at its tier, are turned on, and stack with the augments already on it. Each kind gets one line,
its levels in their tiers' colours.

![An Awakened Supremium Sword with Strength II in Augment I, hovering the empty Augment II: "Augments that can go here:", then "Attack AOE I, II, III" and "Strength III", then "2 more fit but don't stack with those on."](images/augmenting-table-applicable.png)

- Augments that fit but would do nothing, like Strength I and II next to a Strength II, are only counted. With
  `AugmentingTable.listAugmentsThatDoNothing` on, they're listed under the others instead.
- Augments turned off in the modpack are counted at the end.
- A red slot keeps its warning instead. With the red slots turned off, its tooltip says "None that would do anything".

As with the red slots, the client works this out from its own list of augments.

## Augments that do nothing

An augment that does nothing, because another of its kind is on the item and the two don't stack, has an amber slot
and an amber heading. Hovering over it adds to its tooltip which augment it doesn't stack with, in which slot, and why:

- **Two of the same**, like two Health Boost Vs: the second slot's does nothing.
- **Two levels**, like Health Boost III and V: only the higher does anything, in whichever slot it is.
- **Strength and Absorption** work the same way: only the higher does anything, in whichever slot it is. In
  Mystical Agriculture the one in the earlier slot wins even if it is the lower; this mod makes the higher win
  instead (`AugmentStacking.highestWins`). With that off, a higher one after a lower one is amber, and its tooltip
  says to swap them.

![An Awakened Supremium Sword with Strength I in Augment I and Strength III in Augment II: Augment I is amber, and its tooltip ends "Doesn't stack with Strength III in Augment II. Only the higher tier augment applies."](images/augmenting-table-non-stacking.png)

Speed and Attack AOE add up, so two of them are never amber. Augments of different kinds never clash. Nothing stops
you putting the second one in: it's a warning, not a lock.

The table only sees the one item. A Health Boost on the helmet and another on the chestplate don't stack either,
which [each augment's tooltip](performance-and-behavior-changes.md#augment-stacking) says.

## On the table

The equipment lies flat on the table's green top, with its augments in a column on its right, as on the screen:
Augment I further from you, Augment II nearer. Its top points away from where you stood when you placed the table.

![A placed Augmenting Table seen from above at an angle, a Supremium Sword lying flat across its green top and a Strength III augment beside it](images/augmenting-table-placed.png)

## Config

`AugmentingTable.enabled` turns the table on or off. When it's off, the table has no recipe, it's hidden from the
creative tab and JEI, and placed tables don't open. Whatever is in one stays in it.
`AugmentingTable.warnUnfillableSlots` turns the red slots off. `AugmentingTable.warnNonStackingAugments` turns the amber
slots off. `AugmentingTable.listAugments` turns off the list of augments that can go in a slot. See
[Configuration](configuration.md).
