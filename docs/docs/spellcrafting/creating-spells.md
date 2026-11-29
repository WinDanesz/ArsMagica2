---
title: "Creating Spells"
sidebar_position: 1
description: "How spells are built from shapes, components and modifiers, and how to write and craft them."
sidebar_image: /img/large/spell_parchment.png
---

Every Ars Magica spell is a recipe you design yourself. You learn spell parts at the [Occulus](/occulus/skill-points), lay out a spell at the **Inscription Table**, and craft it at the **[Crafting Altar](/spellcrafting/crafting-altar)**.

## Spell parts

| Part | What it does | Rules |
|---|---|---|
| [Shapes](/spellcrafting/shapes) | **How** the spell finds targets: projectile, beam, touch, self, rune, zone… | Each shape can appear only once per spell. |
| Components ([Offense](/spellcrafting/components-offense), [Defense](/spellcrafting/components-defense), [Utility](/spellcrafting/components-utility)) | **What** the spell does to its targets: damage, heal, dig, teleport… | Each component can be added once per stage. |
| [Modifiers](/spellcrafting/modifiers) | **How much**: damage, duration, radius, range, speed… | One aspect can be boosted up to three times per stage. |

### Stages

Shapes can be chained to make **stages**. *Projectile → AoE → Fire Damage* throws a projectile that bursts into an area of fire where it lands. Each shape starts a new stage, and components and modifiers belong to the stage of the shape before them.

Some shapes change how chaining works:

- **Principum** shapes (the contingencies, Thorns, Rune, Glyph) need another shape after them, since they only decide *when* the rest of the spell fires.
- **Terminus** shapes end the chain; any shapes after them are ignored.
  A shape carrying the [Barrage](/spellcrafting/modifiers#barrage) modifier counts as Terminus too, and the Inscription Table won't write shapes after it.

Some components only work while channeled. [Mend](/spellcrafting/components-utility#mend) needs the spell to start with a channeled shape ([Channel](/spellcrafting/shapes#channel), [Beam](/spellcrafting/shapes#beam) or [Cone](/spellcrafting/shapes#cone)), and the Inscription Table won't write the spell otherwise.

### Shape groups

A spell can carry several **shape groups**: alternative ways to target with the same effect. For example, one group with *Projectile* and another with *Self* lets a single healing spell heal either a friend or you. Press **C** (default) to cycle between a spell's shape groups.

Shape groups hold only shapes and modifiers, up to four parts each. The Inscription Table starts with a few shape group slots; [Inscription Table Upgrades](/items/foci-and-catalysts#inscription-table-upgrades) unlock more (up to `max_stage_groups`, 5 by default). A recipe can hold up to 16 parts by default (`max_recipe_size`).

## Writing the recipe

1. Put a **Book and Quill** into the [Inscription Table](/blocks/spellcrafting-blocks#inscription-table).
2. The **source region** at the top shows every spell part you know.
3. Drag shapes and modifiers into the brown **shape group** squares if you want shape groups.
4. Drag the parts of the spell, in order, into the **spell grammar** row at the bottom. It can hold shapes, components and modifiers.
5. Name the spell and write it. The book becomes a **spell recipe**.

Taking the recipe out leaves the spell's parts and name on the table, so you can write a similar spell straight away. Press **Clear**, to the right of the spell grammar row, to remove every part.

Read the recipe book: it recaps the spell, lists every ingredient and the etherium it needs, and shows the spell's affinity breakdown.

## Crafting the spell

1. Place the recipe on the lectern of a complete [Crafting Altar](/spellcrafting/crafting-altar).
2. Throw a **Blank Rune** into the middle of the altar to start.
3. Throw in each ingredient as the lectern asks for it. Each spell part has its own ingredients, listed on its wiki entry under *Crafting Altar ingredients*.
4. When the recipe calls for **etherium**, make sure an [Obelisk](/etherium/structures#obelisk) or other generator is linked to the altar. Use a [Crystal Wrench](/items/tools-and-equipment#crystal-wrench) to change which etherium type is drawn, then flip the altar's lever. It draws what it needs and turns the lever off.
5. The finished spell drops out. Right-click it to name it and choose an icon; after that it casts normally.

A Crafting Altar can only handle spells up to a certain power, set by its building materials. Too much power and bad things can happen; see [Crafting Altar](/spellcrafting/crafting-altar#altar-power).

## Mana cost and reagents

A spell's mana cost is the sum of its components' base costs, multiplied by its shapes (see the multipliers on [Shapes](/spellcrafting/shapes)) and raised by modifiers. Components of your own [affinity](/affinities/overview) cost less; opposing ones cost more. Your current [burnout](/getting-started/mana-and-burnout#burnout) raises the cost too.

A few components also consume **reagents** from your inventory on every cast (for example Banish Rain uses Water Essence). Deep affinity can waive these for matching components, and opposing affinity can add more.

## Carrying spells

- Put spells in a [Spell Book](/items/tools-and-equipment#spell-book) to carry many in one slot, and scroll with **Z** / **X**.
- The **Arcane Spellbook** from the Arcane Guardian is a better spell book.
- With Baubles installed, a spell in your charm slot casts with **V**.

## Silver skills

Silver skills can't be bought with points; you unlock them by casting a secret combination of parts. See [Silver skills](/occulus/skill-points#silver-skills).
