---
title: "Mana, Burnout & Magic Level"
sidebar_position: 2
description: "How mana, burnout, magic XP and magic levels work."
sidebar_image: /img/large/standard_mana_potion.png
---

Three numbers rule your spellcasting: your **mana** (what you spend), your **burnout** (how strained you are) and your **magic level** (how big both pools are).

## Mana

Mana is your magical energy, shown as the blue bar or orb on the HUD. Every spell costs mana: the base cost of its components, multiplied by its shapes and raised by modifiers. Components that share your [affinity](/affinities/overview) cost less, and opposing ones cost more.

Mana regenerates over time. You can speed it up by:

- eating a [Mana Cake](/items/potions-and-food#mana-cake),
- standing near an Obelisk, Celestial Prism or Black Aurem that holds more than 10% charge,
- learning the **Mana Regen** [talents](/occulus/talents),
- wearing a full set of [Mage Armor](/items/armor) or using the Mana Regeneration [imbuement](/mechanics/armor-and-imbuements#imbuements).

For an instant refill, drink a [Mana Potion](/items/potions-and-food#mana-potions) or use a Mana Potion Bundle.

## Burnout

Burnout is the strain of casting, shown as the red bar or orb. Every cast adds burnout, more for more powerful spells, and it drains away over time. The higher your burnout, the more mana each spell costs, so casting powerful spells back to back gets expensive fast. When burnout is full you are completely fatigued.

## Magic level

Your magic level is the number on the HUD. Higher levels mean bigger mana and burnout pools, and every level gives [skill points](/occulus/skill-points).

You gain magic XP by casting spells **successfully**: the spell has to actually do something. Casting a fire bolt at a wall won't level you, there are diminishing returns if you spam the same spell, and components with rarer valid targets give more XP. The level cap is 99 by default (`magic_level_cap` in [am2.cfg](/configuration/am2-cfg)).

Use `/amuicfg` to show exact numbers for mana, burnout and XP, or to switch between the bar and orb style. See [Interface & Commands](/getting-started/interface-and-commands).

## Changing the numbers

Pack makers can tune all of this in [am2.cfg](/configuration/am2-cfg) (base mana, mana cap, regen, burnout). Other mods can change them per player through [attribute modifiers](/developers/attribute-modifiers) such as `am2.maxManaBonus`, `am2.manaCostMultiplier` and `am2.burnoutReduction`.
