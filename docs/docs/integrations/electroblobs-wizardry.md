---
title: "Electroblob's Wizardry"
sidebar_position: 1
description: "How Ars Magica 2 and Electroblob's Wizardry share mana, spells, affinities and progression."
sidebar_image: /img/large/spellbook.png
---

When both **Ars Magica 2** and **[Electroblob's Wizardry](https://www.curseforge.com/minecraft/mc-mods/electroblobs-wizardry)** are installed, the two mods join into one magic system: a single mana pool, shared casting, shared affinities and levelling, and ways to move spells between them. All of it is on by default and can be switched off as a whole with `EBWiz_Compat_Enabled`, or piece by piece, in the `integration` section of [am2.cfg](/configuration/am2-cfg#integration).

> *Mages weave spells from raw components, shaping something new with every creation. Wizards walk a different road: through study and discipline they rely on spells that have proven their worth over time. Yet the two traditions are not sealed from one another.* (Arcane Compendium)

## One mana pool

- **Wands draw on your Ars Magica mana.** When you cast a Wizardry spell from a wand and have enough AM mana, the cost comes out of your mana pool instead of the wand's charge. The AM cost is the spell's Wizardry cost × `EBWiz_Mana_Cost_Multiplier` (10 by default).
- `EBWiz_Disable_Wand_Mana` makes wands never use their own charge at all; `EBWiz_Hide_Wand_Mana_Tooltip` hides the now-misleading mana and durability lines on wands.
- **Scrolls** need AM mana too (`EBWiz_Scroll_Requires_Mana`). Without enough mana the cast is cancelled and the scroll isn't used up.
- A wand with **Condenser upgrades** held in either hand speeds up your AM mana regeneration by 8% per upgrade level (24% when fully upgraded).

## Shared progression

- **Affinity**: casting Wizardry spells shifts your [affinity](/affinities/overview) based on the spell's element. The default mapping:

  | Wizardry element | Ars Magica affinities |
  |---|---|
  | Fire | Fire |
  | Ice | Ice |
  | Lightning | Lightning |
  | Magic | Arcane |
  | Earth | Earth 80%, Water 20% |
  | Sorcery | Arcane 50%, Ender 50% |
  | Necromancy | Ender 50%, Ice 25%, Arcane 25% |
  | Healing | Life 70%, Water 15%, Nature 15% |

  Change it with `EBWiz_Element_Affinity_Map`, or override single spells with `EBWiz_Spell_Affinity_Overrides` (for example `ebwizardry:blink=arcane:50|ender:50`).
- **Magic XP**: Wizardry casts give a small amount of AM magic XP (`EBWiz_Magic_XP_Multiplier`), much less than AM spells since Wizardry spells can be cast far more often.
- **Artefacts**: Wizardry rings and charms that raise spell potency also raise the damage of your Ars Magica spells, at half strength by default (`EBWiz_Artefact_Potency_Ratio`). A ring giving ×1.1 potency gives AM spells ×1.05 damage.
- **Wizard armour**: Wizardry armour lowers the AM mana cost of Ars Magica spells whose affinity matches the armour's element. Its tooltip lists the affinities it helps.

## Wizardry spells as Ars Magica spells

A wizard's spell book holds one fixed spell. You can translate it into something a mage can use:

1. Put the Wizardry **spell book** into the [Inscription Table](/blocks/spellcrafting-blocks#inscription-table) and copy it into a **spell recipe book**. With `EBWiz_Preserve_Spell_Book` on (the default), the table shows a second slot for a Book and Quill, and your original spell book is kept.
2. Place the recipe on a [Crafting Altar](/spellcrafting/crafting-altar)'s lectern, throw in a Blank Rune and the ingredients it asks for.
3. The altar needs **neutral etherium** from a linked Obelisk: 500 + 500 per tier, so 1000 (Novice), 1500 (Apprentice), 2000 (Advanced) or 2500 (Master).

The result is a **spell binding** you cast with AM mana like any other spell, and it can sit in an AM [Spell Book](/items/tools-and-equipment#spell-book). In this mode the Inscription Table also acts as a **Scribing Desk**: it can add Ars Magica modifiers to a Wizardry spell binding, including the Wizardry-only **[Arcane Blast](/spellcrafting/modifiers#arcane-blast)** modifier, which widens the blast radius of Wizardry spells.

With `EBWiz_Spells_In_SpellBook` on, Wizardry spell books can be placed straight into AM spell book slots and cast with AM mana.

## Elemental Disciplines

The [Occulus](/occulus/skill-trees) gets a fifth tab, **Elemental Disciplines** (Wizard Mastery), while Wizardry is installed. It has seven disciplines, one per Wizardry element: **Fire, Ice, Lightning, Earth, Sorcery, Healing and Necromancy**.

- Pick a discipline and spend a skill point to raise its level, up to **100**.
- Levels 0–29 cost <span class="am-tag am-tier-blue">Blue</span> points, 30–59 <span class="am-tag am-tier-green">Green</span> and 60–100 <span class="am-tag am-tier-red">Red</span>: the same points you spend on spell parts, so disciplines and the rest of the Occulus compete for them.
- Each level makes Wizardry spells of that element **cheaper** (0.5% per level) and **stronger** (0.3% per level). At level 20, Fire spells cost 10% less and are 6% more potent.
- Each level also banks one **Discovery Point** for that element, spent on the Spell Discovery Ritual.

## Spell Discovery Ritual

The Crafting Altar can channel a random Wizardry spell you haven't discovered yet into a new spell book.

1. Put a **Book and Quill** on the altar's lectern and throw in a **Blank Rune**.
2. **Choose the element** by throwing in its token:

   | Item | Element |
   |---|---|
   | Charcoal | Fire |
   | Snowball | Ice |
   | Redstone Dust | Lightning |
   | Bone | Necromancy |
   | Granite | Earth |
   | Cerublossom | Sorcery |
   | Aum | Healing |

3. **Choose the tier** with a catalyst: a Wizardry **Magic Crystal** (Novice), **Lesser Focus** (Apprentice), **Standard Focus** (Advanced) or **Greater Focus** (Master).
4. **Feed the altar** the ingredients the lectern asks for:
   - Novice: Vinteum Dust, Spell Parchment
   - Apprentice: Vinteum Dust, Magic Crystal of the element, Spell Parchment
   - Advanced: Vinteum Dust, Magic Crystal of the element, 4 Spectral Dust of the element, Elemental Essence, Arcane Ash, Spell Parchment
   - Master: as Advanced, plus an Astral Diamond
5. **Channel etherium**: the altar draws neutral etherium from a linked Obelisk: 1000, 1500, 2000 or 3000 by tier.

The book is consumed and a Wizardry spell book with a random undiscovered spell of that element and tier appears. You need a Discovery Point in the matching discipline to run the ritual. If you already know every spell of that element and tier, the ritual still uses up the ingredients and etherium but gives nothing.

The element items, tier catalysts and costs can be changed with the `EBWiz_Discovery_*` options.

## Wizardry-only spell parts

These spell parts exist only while Wizardry is installed:

| Part | Type | What it does |
|---|---|---|
| [Ice Statue](/spellcrafting/components-offense#ice-statue) | Component | Encases a creature in ice for a while. |
| [Metamorphosis](/spellcrafting/components-offense#metamorphosis) | Component | Turns a creature into a related variant (skeleton to stray, pig to zombie pigman…); sneak-cast to reverse. |
| [Cobweb](/spellcrafting/components-defense#cobweb) | Component | Places a vanishing cobweb that slows anything passing through. |
| [Arcane Blast](/spellcrafting/modifiers#arcane-blast) | Modifier | Widens the blast of Wizardry spell bindings at the Scribing Desk. No effect on normal AM spells. |

When Wizardry is installed, many Crafting Altar recipes swap coloured runes for Wizardry's elemental **Magic Crystals**. The exact ingredients for your setup are listed in `spell_parts.cfg` (see [Spell part configs](/configuration/spell-part-configs)), and the Inscription Table upgrades get their own Wizardry recipes.

## Extra drops

| Mob | Extra drop |
|---|---|
| Dark Mage, Light Mage | 50% chance of a Wizardry Arcane Tome |
| Earth, Fire, Ice, Lightning Elemental | 10% chance of a Magic Crystal (Earth: Verdant, Fire: Fiery…) |
| Mana Elemental | 20% chance of a Magic Crystal |
| Wizardry evil wizards | 1 in 16 chance of a blue Infinity Orb |

## Smaller touches

- Ars Magica's Arcane Compendium and Evil Book fit in Wizardry bookshelves.
- With Wizardry present, Cone and some Ice spells use Wizardry's ice particles.
- The Ars Magica [Lectern](/blocks/spellcrafting-blocks#lectern) can hold and open Wizardry's spell books and Wizard's Handbook.
