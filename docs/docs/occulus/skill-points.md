---
title: "Skill Points"
sidebar_position: 1
description: "How to earn blue, green and red skill points, Infinity Orbs, silver skills and respeccing."
sidebar_image: /img/large/infinity_orb_blue.png
---

You learn spell parts and talents at the **[Occulus](/blocks/spellcrafting-blocks#occulus)** by spending **skill points**. Each skill costs one point of a specific colour, and you must already know every skill it requires. When you hover over a skill in the Occulus, its text shows in the colour of the point it needs. See [Skill Trees](/occulus/skill-trees) for every skill.

## Point colours

| Point | Unlocks | Earned from levelling (defaults) |
|---|---|---|
| <span class="am-tag am-tier-blue">Blue</span> | Basic shapes, components and talents | One every magic level |
| <span class="am-tag am-tier-green">Green</span> | Intermediate skills | One every 2 levels from level 20 |
| <span class="am-tag am-tier-red">Red</span> | Advanced skills | One every 2 levels from level 30 |
| <span class="am-tag am-tier-silver">Silver</span> | Secret skills | Never from levelling; see [Silver skills](#silver-skills) |

You start with **three blue points**. How often each colour is earned can be changed with the `skill_point_*_min_level` and `skill_point_*_levels_per_point` options in [am2.cfg](/configuration/am2-cfg). Add-ons can enable three extra colours (yellow, magenta and cyan) with their own options there.

## Other sources of points

- **Infinity Orbs**: right-click to gain one skill point of the orb's colour. You need the Arcane Compendium before an orb works. Orbs turn up in dungeon, mineshaft and stronghold chests, and in the chests of Ars Magica's own **Gateway Ruins** and **Lost Archives**.
- **Guardians**: every [Guardian](/bosses/guardians) drops an Infinity Orb on a player kill.
- With [Electroblob's Wizardry](/integrations/electroblobs-wizardry), evil wizards can drop a blue Infinity Orb.

## Silver skills

Silver skills are hidden in each skill tree and can't be bought. To unlock one you have to craft and cast the right spell. The rules:

1. Every part needed is in the **same tree** as the silver skill.
2. It takes **2 to 4 components and/or modifiers**.
3. **Shapes don't matter**; any shape works.
4. **Order doesn't matter**.
5. All the parts must be in the **same stage** of the spell.
6. The combination **makes sense** for the silver skill. A fire storm won't need Drown.
7. The unlocking spell may not be practical for everyday use.

Silver skills include Blizzard, Starstrike, Fire Rain, Mana Blast, Dismembering, Mana Link, Mana Shield, Buff Power, Daylight, Moonrise and Prosperity, plus the Shield Overload talent.

## Respec

The `/respec [player]` command (or `/am respec`) returns every spent skill point and unlearns the skills. It needs operator permission, so on a server ask an admin.

## Secondary trees

`secondary_skill_tree_tier_cap` in [am2.cfg](/configuration/am2-cfg) can limit how far a player may go into trees other than their main one. It is 99 (no limit) by default.
