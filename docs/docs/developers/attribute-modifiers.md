---
title: "Attribute modifiers"
sidebar_position: 1
description: "Custom Forge entity attributes other mods can use to change spell damage, mana cost, burnout, XP and more."
---

Ars Magica 2 registers several custom Forge **entity attributes** on every `EntityLivingBase`. Other mods, items, potion effects or systems (such as birthsigns) can change them with ordinary Forge `AttributeModifier`s, and Ars Magica will respect them. All of them are exposed as fields on `am2.api.ArsMagicaAPI`.

| Field | Attribute name | Base | Kind of bonus | Effect |
|---|---|---|---|---|
| `ArsMagicaAPI.maxSummons` | `am2.maxSummons` | 0.0 | Additive (+1.0 = one more summon) | More creatures summoned at once. Stacks with the Extra Summon talent. |
| `ArsMagicaAPI.spellDamageMultiplier` | `am2.spellDamageMultiplier` | 1.0 | Multiplicative (+0.5 = +50%) | Multiplies the final damage or healing of cast spells. |
| `ArsMagicaAPI.manaCostMultiplier` | `am2.manaCostMultiplier` | 1.0 | Multiplicative (-0.2 = -20%) | Multiplies the mana cost of spells. |
| `ArsMagicaAPI.burnoutGenerationMultiplier` | `am2.burnoutGenerationMultiplier` | 1.0 | Multiplicative (-0.5 = -50%) | Multiplies the burnout a spell generates. |
| `ArsMagicaAPI.affinityGainModifier` | `am2.affinityGainModifier` | 1.0 | Multiplicative (+0.5 = +50%) | Multiplies affinity gained from casting. A modifier of -1.0 stops gains entirely. |
| `ArsMagicaAPI.maxManaBonus` | `am2.maxManaBonus` | 0.0 | Additive | Adds a flat amount to maximum mana. |
| `ArsMagicaAPI.maxBurnoutBonus` | `am2.maxBurnoutBonus` | 0.0 | Additive | Adds a flat amount to maximum burnout. |
| `ArsMagicaAPI.xpGainModifier` | `am2.xpMultiplier` | 1.0 | Multiplicative (1.1 = +10%) | Multiplies magic XP earned. |
| `ArsMagicaAPI.manaRegenTimeModifier` | `am2.manaRegenModifier` | 1.0 | Multiplicative (0.5 = 50% faster) | Multiplies how long mana takes to regenerate. |
| `ArsMagicaAPI.burnoutReductionRate` | `am2.burnoutReduction` | 1.0 | Multiplicative (1.5 = 50% faster) | Multiplies how fast burnout drains away. |

## Example

```java
import am2.api.ArsMagicaAPI;
import net.minecraft.entity.ai.attributes.AttributeModifier;

UUID id = UUID.fromString("c0ffee00-0000-4000-8000-000000000001");
// 20% cheaper spells: operation 1 adds (amount × base) to the value.
player.getEntityAttribute(ArsMagicaAPI.manaCostMultiplier)
      .applyModifier(new AttributeModifier(id, "My ring", -0.2, 1));
```

## Events

Ars Magica fires its own `SpellCastEvent` on the Forge event bus. With Electroblob's Wizardry installed, both mods' spell cast events are fired for each cast, so a listener for either one sees spells from both.
