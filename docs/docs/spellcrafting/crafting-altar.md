---
title: "Crafting Altar"
sidebar_position: 2
description: "Building the Crafting Altar multiblock and choosing materials for its power."
sidebar_image: /img/large/blank_rune.png
---

The **Crafting Altar** is the multiblock structure where every spell is made. You place a spell recipe on its lectern, throw in a Blank Rune and the ingredients, and it assembles the spell. See [Creating Spells](/spellcrafting/creating-spells) for the crafting steps.

:::tip
The Arcane Compendium's Crafting Altar entry shows a 3D preview of the structure you can rotate. If you right-click an incomplete altar, it lists the blocks that are still missing and any that face the wrong way.
:::

## Structure

The structure is 5 blocks tall with the **Crafting Altar** block at the top centre. It is built from two materials:

- a **main material**: a block and its matching stairs (for example Stone Bricks and Stone Brick Stairs),
- a **cap material**: five identical blocks.

From the top layer down, with the altar at the centre of a 5×5 area:

| Layer | Contents |
|---|---|
| Top | The **Crafting Altar** in the middle, with a main block in front of and behind it. Stairs ring this row of three, and a **cap** block sits at each of the four corners of the 3×5 top. |
| 2nd | Four pillars of main blocks continue down from the cap corners, with a column of **Magic Wall** between each pair at the two ends. Upside-down stairs sit under the inner stairs. |
| 3rd | Pillars and Magic Walls continue. A **lever** is attached to the outside of each corner. |
| 4th | Pillars and Magic Walls continue. A **Lectern** stands at each outside corner, facing in. |
| Bottom | A full 5×5 floor of the main material with a **cap** block in the centre. |

The whole structure can also be rotated 90°. The creative-only **Instant Altar Placer** builds a working altar in one click (`register_instant_altar_placer` in the config).

## Altar power

Both materials add to the altar's power: how many effects a spell crafted on it may have. The total is the main material's value plus the cap material's value.

### Main materials

| Material (block + stairs) | Power |
|---|---|
| Any wooden planks | +1 |
| Stone Bricks | +1 |
| Sandstone | +1 |
| Bricks | +2 |
| Red Sandstone | +2 |
| Nether Bricks | +3 |
| Quartz | +3 |
| Witchwood Planks | +3 |
| Purpur | +4 |

### Cap materials

| Cap block | Power |
|---|---|
| Glass | +1 |
| Block of Coal | +2 |
| Block of Redstone | +3 |
| Block of Iron | +4 |
| Lapis Lazuli Block | +5 |
| Block of Gold | +6 |
| Block of Diamond | +7 |
| Block of Emerald | +8 |
| Moonstone Block | +9 |
| Sunstone Block | +10 |

So wooden planks with glass caps allow 2 effects, while purpur with sunstone caps allow 14. Pack makers can add more materials with `extra_altar_main` and `extra_altar_caps` in [am2.cfg](/configuration/am2-cfg).

## Etherium

The altar stores up to 500 etherium by default (`capacity_crafting_altar`). Link it to an [Obelisk](/etherium/structures#obelisk), Celestial Prism or Black Aurem with a [Crystal Wrench](/items/tools-and-equipment#crystal-wrench) so it can draw etherium when a recipe needs it.

## Other uses

With [Electroblob's Wizardry](/integrations/electroblobs-wizardry) installed, the altar can also **transcribe** Wizardry spell books into Ars Magica spell bindings and run the **Spell Discovery Ritual**.
