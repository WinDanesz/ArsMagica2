---
title: "Other Mods"
sidebar_position: 2
description: "Optional support for Baubles, Ancient Spellcraft, PotionCore, Hwyla and other mods' books on the Lectern."
---

Besides [Electroblob's Wizardry](/integrations/electroblobs-wizardry), Ars Magica has smaller optional integrations. Each one only turns on when the other mod is installed.

## Baubles

With [Baubles](https://www.curseforge.com/minecraft/mc-mods/baubles), several items can be worn in bauble slots:

| Item | Slot |
|---|---|
| [Spell Book](/items/tools-and-equipment#spell-book) and Arcane Spellbook | Charm (cast with **V**) |
| [Journal](/items/tools-and-equipment#journal) | Charm |
| [Fire Antenna](/items/guardian-drops#fire-antenna) | Head |
| [Life Ward](/items/guardian-drops#life-ward) | Body |
| [Lightning Charm](/items/guardian-drops#lightning-charm) | Amulet |
| [Water Orbs](/items/guardian-drops#water-orbs) | Belt |

Without Baubles these items still work from your inventory or armor slots as in the original mod.

## Ancient Spellcraft

With [Ancient Spellcraft](https://www.curseforge.com/minecraft/mc-mods/ancient-spellcraft) and ArtemisLib installed, two silver Offense components are added:

- [Shrinkage](/spellcrafting/components-offense#shrinkage): shrinks the target.
- [Growth](/spellcrafting/components-offense#growth): enlarges the target.

## PotionCore

With [PotionCore](https://www.curseforge.com/minecraft/mc-mods/potioncore), the silver Offense component [Corrosion](/spellcrafting/components-offense#corrosion) is added.

## Hwyla

With [Hwyla](https://www.curseforge.com/minecraft/mc-mods/hwyla), looking at a Lectern shows the book that sits on it.

## Other mods' books on the Lectern

The Ars Magica [Lectern](/blocks/spellcrafting-blocks#lectern) can hold other mods' guide books, and opens their own GUI when you read them there. Supported out of the box: Thaumcraft's Thaumonomicon, Botania's Lexica Botania, Antique Atlas, Ancient Spellcraft's spell books, Patchouli guide books, AbyssalCraft's Necronomicon and Electroblob's Wizardry's books. Each gets its own colours on the lectern.

Pack makers can add books with `lectern_books`, `lectern_gui_handlers` and `lectern_book_colors` in the `integration` section of [am2.cfg](/configuration/am2-cfg#integration).

## Magic resistance for other mods' damage

The **Magic Resistance** [enchantment](/mechanics/enchantments) protects against any damage flagged as magic. If a mod's spell damage isn't flagged that way, add its damage type to `magic_resist_extra_damage_types`.
