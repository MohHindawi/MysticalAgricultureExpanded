# Augmenting Table

Puts augments on tools and armor, and takes them off. It works like Mystical Agriculture's Tinkering Table, without
the elemental essence.

## Crafting

| | | |
|---|---|---|
| Prudentium Ingot | Prudentium Ingot | Prudentium Ingot |
| Soulium Dust | Stone | Soulium Dust |
| Stone | Stone | Stone |

## What it takes

- **Equipment slot**: any tool or armor piece that has at least one augment slot, which is every tool and armor piece
  of Mystical Agriculture and Mystical Agradditions. Other items, elemental essence included, stay out.
- **Augment slots**: augments only, and only those the equipment can take. A slot the equipment doesn't have stays
  padlocked.

Putting an augment in a slot puts it on the equipment, and taking it out takes it off. The equipment keeps its augments
when it is taken out of the table. Breaking the table drops the equipment with its augments on it.

## The screen

- The equipment shows large on the left and floats over a shadow in its tier's colour. While the table is empty, a
  greyed-out Inferium Pickaxe shows there instead, and in the equipment slot.
- Right of it are the equipment slot, under the heading Equipment, and the two augment slots, under Augment I and
  Augment II, with the same padlock and augment placeholders as Mystical Agriculture's table.
- Under each heading:
  - Equipment: "Put one here", or the equipment's tier, in its tier's colour.
  - Augment I and II: "Locked", "Empty", or the name of the augment in the slot, in the augment's tier
    colour. A long name wraps onto a second line; one too long for two lines is drawn smaller. Names are never cut
    short.

## On the table

The equipment lies flat on the table's green top, with its augments in a column on its right, as on the screen:
Augment I further from you, Augment II nearer. Its top points away from where you stood when you placed the table.

## Config

`AugmentingTable.enabled` turns the table on or off. When it's off, the table has no recipe, it's hidden from the
creative tab and JEI, and placed tables don't open. Whatever is in one stays in it. See
[Configuration](configuration.md).
