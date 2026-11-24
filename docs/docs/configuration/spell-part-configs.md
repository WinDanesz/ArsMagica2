---
title: "Spell part configs"
sidebar_position: 2
description: "skills.cfg and spell_parts.cfg: disable spell parts and override their recipes, mana costs and reagents."
---

Two config files next to `am2.cfg` in `config/arsmagica2/` control individual spell parts. Both are created with every registered part on the first launch, including parts added by [integrations](/integrations/electroblobs-wizardry).

## skills.cfg: turn spell parts on or off

Every spell part has a true/false switch in the `enabled_spell_part` section:

```
enabled_spell_part {
    B:absorption=true
    B:accelerate=true
    ...
}
```

Set a part to `false` to remove it from the game. Changes need a world restart.

## spell_parts.cfg: recipes, mana costs and reagents

`spell_parts.cfg` has four sections. Each entry is keyed by the part's full registry name, such as `arsmagica2:fire_damage`, and starts out filled with the built-in default.

| Section | What it overrides |
|---|---|
| `crafting_recipes` | The ingredients the [Crafting Altar](/spellcrafting/crafting-altar) asks for when crafting a spell with this part. |
| `mana_costs` | The base mana cost per cast of a component. |
| `mana_cost_multipliers` | The mana multiplier of a shape. |
| `reagents` | Items consumed from the caster's inventory on every cast. |

### Ingredient formats

| Format | Meaning |
|---|---|
| `modid:item` | An item, metadata 0 |
| `modid:item:meta` | An item with a specific metadata |
| `modid:item:*` | An item with any metadata |
| `modid:item:meta:{nbt}` | An item with metadata and JSON NBT, e.g. `minecraft:splash_potion:0:{Potion:"minecraft:weakness"}` |
| `ore:oreDictName` | An ore dictionary entry |
| `E:type:amount` | Etherium. Type `*` is any, `1` neutral, `2` light, `4` dark; combine with `\|`, e.g. `E:1\|2:1000` |

Example:

```
crafting_recipes {
    S:"arsmagica2:aoe" <
        arsmagica2:moonstone:0
        arsmagica2:essence_air:0
        E:1|2|4:1000
        minecraft:tnt:0
     >
}
```

### Resetting

- Delete a single entry (the key, not only its value) to restore that part's default the next time the game starts.
- Leaving an entry empty also falls back to the built-in default.
- Delete the whole file to regenerate every default.

Changes take effect on the next game start.

:::note
When Electroblob's Wizardry is installed, the generated defaults for many recipes use Wizardry's Magic Crystals instead of coloured runes. The recipes listed on this wiki are the defaults without Wizardry.
:::
