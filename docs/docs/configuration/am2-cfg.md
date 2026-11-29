---
title: "am2.cfg reference"
sidebar_position: 1
description: "Every option in am2.cfg with its default value."
---

All main options live in `config/arsmagica2/am2.cfg`. Most of them can also be changed from the in-game **Mods → Ars Magica 2 → Config** screen, and changes there apply immediately. This page lists every option with its default value, grouped by section; the HUD layout options (`guis`) are left out because `/amuicfg` edits them for you.

Two more files sit next to it: `skills.cfg` turns individual spell parts on or off, and `spell_parts.cfg` overrides spell recipes, mana costs and reagents. See [Spell part configs](/configuration/spell-part-configs).

## Affinity abilities

Affinity ability activation thresholds and effect magnitudes. Adjust these to rebalance passive affinity bonuses.

| Option | Default | Description |
|---|---|---|
| `affinity_agile_jump_boost` | `0.2` | Jump boost factor multiplied by air affinity depth. Default: 0.2 (down from 0.35, now that Agile also grants mid-air jumps) |
| `affinity_agile_min_depth` | `0.4` | Minimum air affinity depth to activate Agile (jump boost, fall reduction, and mid-air jumps). Default: 0.4 |
| `affinity_clearcaster_cooldown` | `200` | Cooldown in ticks between Clarity procs from Clear Caster (Arcane affinity), so a lucky roll can't chain into another right away. Default: 200 (10s) |
| `affinity_cold_blooded_min_depth` | `0.5` | Minimum ice affinity depth for Cold Blooded tiered effects (slowness/freeze). The speed penalty activates at depth 0.1. Default: 0.5 |
| `affinity_eye_of_the_storm_cooldown` | `1800` | Cooldown in ticks between Eye of the Storm procs. Default: 1800 (90s) |
| `affinity_eye_of_the_storm_health_threshold` | `0.2` | Eye of the Storm triggers when a hit would leave you at or below this fraction of max HP. Default: 0.2 (20%) |
| `affinity_eye_of_the_storm_knockback` | `1.4` | Knockback velocity applied to nearby mobs when Eye of the Storm triggers. Default: 1.4 |
| `affinity_eye_of_the_storm_min_depth` | `0.9` | Minimum air affinity depth for Eye of the Storm (reactive panic-button gust at critical health). Default: 0.9 |
| `affinity_eye_of_the_storm_radius` | `6.0` | Horizontal radius, in blocks, of Eye of the Storm's knockback and fire-extinguish burst. Default: 6.0 |
| `affinity_fulmination_lightning_chance` | `0.05` | Chance (0.0-1.0) per tick for creeper supercharge at fulmination depth. Default: 0.05 (5%) |
| `affinity_fulmination_min_depth` | `0.7` | Minimum lightning affinity depth for creeper supercharge chance. Default: 0.7 |
| `affinity_gale_fist_cooldown` | `10` | Cooldown in ticks between Gale Fist knockback procs (the gust particle still shows on every hit). Default: 10 (0.5s) |
| `affinity_gale_fist_knockback` | `0.9` | Knockback velocity dealt to a Gale Fist target at 100% air depth; scales linearly down to 0 at the minimum depth. Default: 0.9 |
| `affinity_gale_fist_min_depth` | `0.5` | Minimum air affinity depth for Gale Fist (melee hits gust and knock back). Default: 0.5 |
| `affinity_hardening_max_bonus_multiplier` | `1.25` | Multiplier over stone tool efficiency that Hardening's bare-hand mining speed reaches at 100% earth depth, ramping linearly from 1.0x at affinity\_hardening\_stone\_depth. Default: 1.25 (25% faster than a stone tool) |
| `affinity_hardening_min_depth` | `0.6` | Minimum earth affinity depth for Hardening (bare-hand mining speed against stone and wood). Bare-hand speed ramps linearly from vanilla (1.0) at this depth up to stone tool efficiency at affinity\_hardening\_stone\_depth. Default: 0.6 |
| `affinity_hardening_stone_depth` | `0.8` | Earth affinity depth at which Hardening's bare-hand mining speed against stone and wood reaches stone pickaxe/axe efficiency. Ramps further to affinity\_hardening\_max\_bonus\_multiplier times that efficiency at 100% depth. Default: 0.8 |
| `affinity_heal_cooldown_full` | `40` | Cooldown ticks for affinity heal when placed on full cooldown. Default: 40 |
| `affinity_heal_cooldown_partial` | `20` | Cooldown ticks for affinity heal when placed on partial cooldown. Default: 20 |
| `affinity_immovable_max_resistance` | `1.0` | Knockback resistance at 100% earth depth, ramping linearly from 0 at the minimum depth. Vanilla's knockback resistance is a per-hit chance to fully negate knockback rather than a smooth reduction, so 1.0 here means guaranteed negation at full depth. Default: 1.0 |
| `affinity_immovable_min_depth` | `0.3` | Minimum earth affinity depth for Immovable (knockback resistance). Default: 0.3 |
| `affinity_reflexes_min_depth` | `0.5` | Minimum lightning affinity depth to start gaining the Reflexes movement speed bonus. Default: 0.5 |
| `affinity_reflexes_speed_bonus` | `0.7` | Movement speed bonus (multiplicative, same scale as vanilla Speed potions at 0.2 per level) at 100% lightning depth. Ramps linearly from 0 at the minimum depth up to this value. Default: 0.7 (+70%) |
| `affinity_rimeguard_calm_ticks` | `300` | Ticks without taking damage before Rimeguard starts building its shield. Default: 300 (15s) |
| `affinity_rimeguard_max_shield_fraction` | `0.4` | Maximum Rimeguard shield size, as a fraction of max HP, at 100% ice depth. Ramps linearly from 0 at the minimum depth up to this value. Default: 0.4 (40%) |
| `affinity_rimeguard_min_depth` | `0.6` | Minimum ice affinity depth to start building a Rimeguard frost shield. Default: 0.6 |
| `affinity_rimeguard_shatter_damage` | `4.0` | Frost damage dealt to nearby mobs when the Rimeguard shield fully breaks. Default: 4.0 |
| `affinity_rimeguard_shatter_radius` | `3.0` | Radius, in blocks, of the shatter damage burst when the Rimeguard shield fully breaks. Default: 3.0 |
| `affinity_rimeguard_ticks_per_heart` | `100` | Ticks it takes Rimeguard to build one extra heart (2 HP) of shield once past the calm-ticks grace period. Default: 100 (5s) |
| `affinity_short_circuit_chance` | `0.02` | Chance (0.0-1.0) per tick to short-circuit while wet, once off cooldown. Default: 0.02 (2%, down from a hardcoded 4%) |
| `affinity_short_circuit_cooldown` | `60` | Cooldown in ticks between short-circuit procs, so it can no longer drain mana on consecutive ticks. Default: 60 (3s) |
| `affinity_short_circuit_mana_drain` | `40.0` | Mana drained per short-circuit proc. Default: 40 (down from a hardcoded 100) |
| `affinity_tailwind_base_fuel_ticks` | `40` | Flight reserve at the minimum qualifying depth. Scales up with depth beyond that, up to affinity\_tailwind\_max\_duration\_multiplier times this amount at 100% depth. Default: 40 (2s, reaching 6s at 100% depth with the default 3x multiplier) |
| `affinity_tailwind_flight_drain_per_tick` | `1.0` | Flight reserve spent per tick of actual powered flight (double-jump). Default: 1.0 |
| `affinity_tailwind_flight_speed` | `0.03` | Movement speed while flying with Tailwind (vanilla creative flight's own speed is 0.05). Default: 0.03 (25% lower than the original Tailwind speed) |
| `affinity_tailwind_fuel_regen_per_tick` | `0.5` | Flight reserve regained per tick while Tailwind is toggled on but not actively flying. Default: 0.5 (full refill in ~10s) |
| `affinity_tailwind_full_depletion_regen_delay` | `60` | Ticks before the flight reserve starts regenerating after being fully drained to zero. Once it starts regenerating, any amount above zero is immediately usable again — this only delays when regen begins, not how much is needed. Default: 60 (3s) |
| `affinity_tailwind_max_duration_multiplier` | `3.0` | How many times the base reserve (affinity\_tailwind\_base\_fuel\_ticks) you get at 100% air depth, ramping linearly from 1x at the minimum depth. Default: 3.0 |
| `affinity_tailwind_min_depth` | `0.6` | Minimum air affinity depth for Tailwind (toggleable real flight); also where the flight reserve starts scaling up from its base amount. Default: 0.6 |
| `affinity_tailwind_partial_regen_delay` | `20` | Ticks before the flight reserve starts regenerating after flight ends with some reserve still left (i.e. not fully drained). Default: 20 (1s) |
| `affinity_thorns_damage_1` | `1` | Thorns damage at tier 1 (depth &gt;= min). Default: 1 |
| `affinity_thorns_damage_2` | `2` | Thorns damage at tier 2 (depth &gt;= 0.75). Default: 2 |
| `affinity_thorns_damage_3` | `3` | Thorns damage at tier 3 (depth == 1.0). Default: 3 |
| `affinity_thorns_min_depth` | `0.5` | Minimum nature affinity depth for Thorns tier 1. Tier 2 at 0.75, tier 3 at 1.0. Default: 0.5 |
| `affinity_windswept_knockback` | `1.0` | Extra shove velocity added away from the attacker when hurt, at the minimum qualifying depth. Tapers linearly down to 0 at the maximum depth. Default: 1.0 |
| `affinity_windswept_max_depth` | `0.95` | Maximum air affinity depth for Windswept; the knockback penalty tapers linearly to zero as depth approaches this value, reaching none at all here. Default: 0.95 |
| `affinity_windswept_min_depth` | `0.05` | Minimum air affinity depth for Windswept (bonus knockback taken from combat hits). Default: 0.05 |

## Beta

This applies to those who have beta auras unlocked only

| Option | Default | Description |
|---|---|---|
| `aura_alpha` | `2` |  |
| `aura_behaviour` | `0` |  |
| `aura_color` | `16777215` |  |
| `aura_color_default` | `true` |  |
| `aura_color_randomize` | `false` |  |
| `aura_delay` | `5` |  |
| `aura_quantity` | `1` |  |
| `aura_scale` | `50` |  |
| `aura_speed` | `0.02` |  |
| `aura_type` | `15` |  |

## Bosses

Stats and balance settings for AM2 boss guardians. Set max\_health to 0 to use the hardcoded default.

| Option | Default | Description |
|---|---|---|
| `air_guardian_armor` | `14.0` | Air Guardian armor value. Default: 14 |
| `air_guardian_max_health` | `220.0` | Air Guardian max HP. Default: 220 |
| `arcane_guardian_armor` | `9.0` | Arcane Guardian armor value. Default: 9 |
| `arcane_guardian_max_health` | `115.0` | Arcane Guardian max HP. Default: 115 |
| `boss_hurt_resistant_time` | `40` | Invulnerability ticks after a boss takes a hit. Lower = can be hit more frequently. Default: 40 (2 seconds) |
| `boss_max_damage_per_hit` | `7.0` | Maximum damage a single hit can deal to any AM2 boss. Set to 0 to disable the cap. Default: 7 |
| `boss_potion_immunities` | `ebwizardry:mind_trick`<br/>`ebwizardry:mind_control` | Potion immunities for AM2 guardian bosses. Use potion\_id for all AM2 bosses, or potion\_id=entity\_id for only the named boss. Both IDs use modid:registry\_name. Example: ebwizardry:mind\_control=arsmagica2:nature\_guardian. Empty list disables these additional immunities; built-in Silence immunity remains. |
| `earth_guardian_armor` | `23.0` | Earth Guardian armor value. Default: 23 |
| `earth_guardian_max_health` | `140.0` | Earth Guardian max HP. Default: 140 |
| `ender_guardian_armor` | `16.0` | Ender Guardian armor value. Default: 16 |
| `ender_guardian_max_health` | `490.0` | Ender Guardian max HP. Default: 490 |
| `fire_guardian_armor` | `17.0` | Fire Guardian armor value. Default: 17 |
| `fire_guardian_max_health` | `250.0` | Fire Guardian max HP. Default: 250 |
| `life_guardian_armor` | `0.0` | Life Guardian armor value. Default: 0 |
| `life_guardian_max_health` | `200.0` | Life Guardian max HP. Default: 200 |
| `lightning_guardian_armor` | `18.0` | Lightning Guardian armor value. Default: 18 |
| `lightning_guardian_max_health` | `250.0` | Lightning Guardian max HP. Default: 250 |
| `nature_guardian_armor` | `20.0` | Nature Guardian armor value. Default: 20 |
| `nature_guardian_max_health` | `500.0` | Nature Guardian max HP. Default: 500 |
| `water_guardian_armor` | `10.0` | Water Guardian armor value. Default: 10 |
| `water_guardian_max_health` | `75.0` | Water Guardian max HP per clone. Default: 75 |
| `winter_guardian_armor` | `23.0` | Winter Guardian armor value. Default: 23 |
| `winter_guardian_max_health` | `290.0` | Winter Guardian max HP. Default: 290 |

## Druid trades

Trade values for everything a Druid buys and sells, plus how many uses each offer gets before it needs to restock. Offers are generated by matching a sell item's value (times how many are sold) against a buy item's value to work out the price, so changing a value here reprices every offer that uses that item.

| Option | Default | Description |
|---|---|---|
| `druid_buy_value_bread` | `2` | Trade value of one Bread when a druid buys it. Default: 2 |
| `druid_buy_value_mana_potion` | `7` | Trade value of one Standard Mana Potion when a druid buys it. Default: 7 |
| `druid_buy_value_moonstone` | `18` | Trade value of one Moonstone when a druid buys it - the most expensive currency a druid accepts. Default: 18 |
| `druid_buy_value_mushroom_stew` | `4` | Trade value of one Mushroom Stew when a druid buys it. Default: 4 |
| `druid_buy_value_vinteum_dust` | `1` | Trade value of one Vinteum Dust when a druid buys it. Default: 1 |
| `druid_sell_value_aum` | `12` | Trade value of one Aum when a druid sells it. Aum is rare: always sold 1 at a time, on the slow (rare) restock schedule, and never accepted as payment. Default: 12 |
| `druid_sell_value_cerublossom` | `4` | Trade value of one Cerublossom when a druid sells it. Default: 4 |
| `druid_sell_value_desert_nova` | `6` | Trade value of one Desert Nova when a druid sells it. Default: 6 |
| `druid_sell_value_nature_essence` | `25` | Trade value of one Nature Essence when a druid sells it. Treated as rare like Aum: sold 1 at a time on the slow restock schedule. Default: 25 |
| `druid_sell_value_tarma_root` | `7` | Trade value of one Tarma Root when a druid sells it. Default: 7 |
| `druid_sell_value_wakebloom` | `6` | Trade value of one Wakebloom when a druid sells it. Default: 6 |
| `druid_trade_common_sell_qty_max` | `2` | Maximum quantity sold per offer for common (non-rare) sell items. Default: 2 |
| `druid_trade_common_sell_qty_min` | `1` | Minimum quantity sold per offer for common (non-rare) sell items. Default: 1 |
| `druid_trade_ordinary_uses_max` | `6` | Maximum uses per restock for ordinary (non-rare) offers. Default: 6 |
| `druid_trade_ordinary_uses_min` | `3` | Minimum uses per restock for ordinary (non-rare) offers. Default: 3 |
| `druid_trade_rare_uses_max` | `2` | Maximum uses per restock for rare offers (Aum, Nature Essence). Default: 2 |
| `druid_trade_rare_uses_min` | `1` | Minimum uses per restock for rare offers (Aum, Nature Essence). Default: 1 |

## Flicker generation

Spawn weights for flicker affinities in the Flicker Lure. Higher weight = more common.

| Option | Default | Description |
|---|---|---|
| `flicker_weight_air` | `50` | Spawn weight for Air flickers. Default: 50 |
| `flicker_weight_arcane` | `25` | Spawn weight for Arcane flickers. Default: 25 |
| `flicker_weight_earth` | `50` | Spawn weight for Earth flickers. Default: 50 |
| `flicker_weight_ender` | `5` | Spawn weight for Ender flickers. Default: 5 |
| `flicker_weight_fire` | `50` | Spawn weight for Fire flickers. Default: 50 |
| `flicker_weight_ice` | `25` | Spawn weight for Ice flickers. Default: 25 |
| `flicker_weight_life` | `5` | Spawn weight for Life flickers. Default: 5 |
| `flicker_weight_lightning` | `25` | Spawn weight for Lightning flickers. Default: 25 |
| `flicker_weight_nature` | `25` | Spawn weight for Nature flickers. Default: 25 |
| `flicker_weight_water` | `50` | Spawn weight for Water flickers. Default: 50 |

## Integration

Settings for compatibility and integration with other mods.

| Option | Default | Description |
|---|---|---|
| `EBWiz_Affinity_Gain_Amount` | `0.03` | Flat affinity depth gain per EBWiz spell cast (before weight normalisation). Default: 0.03 |
| `EBWiz_Affinity_Gain_Enabled` | `true` | If true, casting EBWiz spells grants AM2 affinity depth gains based on the spell's element. |
| `EBWiz_Artefact_Potency_Ratio` | `0.5` | How much of the EBWiz artefact potency bonus (above 1.0) carries over as AM2 spell damage. For example, ring\_battlemage gives 1.1x EBWiz potency; with ratio 0.5 that becomes a 1.05x AM2 spell damage bonus. Set to 0 to disable. Default: 0.5. |
| `EBWiz_Compat_Enabled` | `true` | If true, ArsMagica 2 will integrate with Electroblob's Wizardry. If false, all integration features are disabled. |
| `EBWiz_Condenser_Mana_Regen_Bonus_Per_Level` | `0.08` | AM2 mana regen speed bonus per Condenser upgrade level on the held wand (stacks additively). 0.08 means each level makes regen 8% faster; a fully upgraded wand (3 levels) gives 24% faster regen. Valid range: 0.0–1.0. |
| `EBWiz_Condenser_Mana_Regen_Enabled` | `true` | If true, holding an EBWiz wand with a Condenser upgrade in either hand slightly increases AM2 mana regeneration rate. |
| `EBWiz_Disable_Wand_Mana` | `false` | If true, EBWiz wand mana is always zeroed when a spell is cast – the wand never consumes its own mana charge. AM2 mana is still deducted as normal when the caster has sufficient mana. |
| `EBWiz_Discipline_Cost_Reduction_Per_Level` | `0.5` | Percentage of EBWiz spell cost reduced per discipline level for the matching element. At 0.5 and level 20, Fire spells cost 10% less mana. Set to 0 to disable. Default: 0.5. |
| `EBWiz_Discipline_Potency_Bonus_Per_Level` | `0.3` | Percentage of EBWiz spell potency gained per discipline level for the matching element. At 0.3 and level 20, Fire spells are 6% more potent. Set to 0 to disable. Default: 0.3. |
| `EBWiz_Discovery_Element_Items` | `minecraft:coal:1=1`<br/>`minecraft:snowball=2`<br/>`minecraft:redstone=3`<br/>`minecraft:bone=4`<br/>`minecraft:stone:1=5`<br/>`arsmagica2:cerublossom=6`<br/>`arsmagica2:aum=7` | Maps items to EBWiz element ordinals for the Discovery Ritual. Format: modid:item=ordinal or modid:item:meta=ordinal. Element ordinals: 1=FIRE, 2=ICE, 3=LIGHTNING, 4=NECROMANCY, 5=EARTH, 6=SORCERY, 7=HEALING. |
| `EBWiz_Discovery_Enabled` | `true` | If true, players can discover new EBWiz spells at the Crafting Altar by placing a writable book on the lectern and throwing a blank rune, an element item, a tier catalyst, and additional ingredients. The altar picks a random undiscovered spell of the chosen element and tier. |
| `EBWiz_Discovery_Power_Costs` | `1000`<br/>`1500`<br/>`2000`<br/>`3000` | Neutral etherium costs for each Discovery Ritual tier, in order: Novice, Apprentice, Advanced, Master. |
| `EBWiz_Discovery_Tier_Catalysts` | `ebwizardry:magic_crystal:0=0`<br/>`arsmagica2:lesser_focus=1`<br/>`arsmagica2:standard_focus=2`<br/>`arsmagica2:greater_focus=3` | Maps items to EBWiz tier ordinals for the Discovery Ritual. Format: modid:item=ordinal or modid:item:meta=ordinal. Tier ordinals: 0=NOVICE, 1=APPRENTICE, 2=ADVANCED, 3=MASTER. |
| `EBWiz_Element_Affinity_Map` | `FIRE=fire:100`<br/>`ICE=ice:100`<br/>`LIGHTNING=lightning:100`<br/>`MAGIC=arcane:100`<br/>`EARTH=earth:80\|water:20`<br/>`SORCERY=arcane:50\|ender:50`<br/>`NECROMANCY=ender:50\|ice:25\|arcane:25`<br/>`HEALING=life:70\|water:15\|nature:15` | Maps EBWiz element names to weighted AM2 affinity gains. Format: ELEMENT=affinityName:weight\|affinityName:weight Weights are relative and do not need to sum to 100. |
| `EBWiz_Elemental_Crystal_Drops` | `true` | If true and Electroblob's Wizardry is loaded, AM2 Earth Elementals have a chance to drop a Verdant Crystal and Fire Elementals have a chance to drop a Fiery Crystal. |
| `EBWiz_Evil_Wizard_Orb_Drop` | `true` | If true and Electroblob's Wizardry is loaded, evil wizards have a rare chance to drop a blue Infinity Orb. |
| `EBWiz_Hide_Wand_Mana_Tooltip` | `false` | If true, the Mana and Durability lines are removed from EBWiz wand tooltips. Useful together with EBWiz\_Disable\_Wand\_Mana to avoid showing misleading wand charge info. |
| `EBWiz_Magic_XP_Multiplier` | `0.01` | Scales the AM2 magic XP granted per EBWiz spell cast. XP is computed as log(am2ManaCost) \* this value. Default: 0.01 (much lower than direct AM2 spells because EBWiz spells can be cast far more frequently). |
| `EBWiz_Mana_Cost_Multiplier` | `10.0` | Multiplier applied to an EBWiz spell's base mana cost when paying with AM2 mana. Default: 3.0 |
| `EBWiz_Preserve_Spell_Book` | `true` | If true, in EBWiz mode the inscription table shows a second slot for the writable book. When the spell is created, the original EBWiz spell book in the first slot is preserved and the writable book in the second slot becomes the spell recipe written book instead. |
| `EBWiz_Scroll_Requires_Mana` | `true` | If true (default), casting EBWiz spells from scrolls always requires AM2 mana; the cast is cancelled if the caster does not have enough mana (and the scroll is not consumed). Set to false to allow scrolls to be used freely without AM2 mana. |
| `EBWiz_Spell_Affinity_Overrides` | (empty) | Per-spell affinity-gain overrides (takes precedence over the element map). Format: ebwizardry:spell\_registry\_name=affinityName:weight\|affinityName:weight Example: ebwizardry:blink=arcane:50\|ender:50 |
| `EBWiz_Spells_In_SpellBook` | `true` | If true and Electroblob's Wizardry is installed, EBWiz spell books can be placed into AM2 spell book slots and cast using AM2 mana. |
| `EBWiz_Transcription_Cost_Base` | `500` | Base neutral etherium cost for transcribing an EBWiz spell book at the Crafting Altar, before the per-tier increment is added. Default: 500. |
| `EBWiz_Transcription_Cost_Per_Tier` | `500` | Additional neutral etherium cost multiplied by the spell's tier level (Novice=1, Apprentice=2, Advanced=3, Master=4). Total cost = Base + (tierLevel \* PerTier). Defaults give: Novice 1000, Apprentice 1500, Advanced 2000, Master 2500. |
| `EBWiz_Transcription_Enabled` | `true` | If true, EBWiz spell books can be transcribed into AM2 spell bindings at the Crafting Altar by placing the book on the lectern and throwing a blank rune while the altar has enough neutral etherium. |
| `lectern_book_colors` | `thaumcraft:thaumonomicon=8B5A2E,4A2E17,FFD23F,F0E2C0`<br/>`botania:lexicon=2D6B3A,163D1F,6EE05C,E8F0DE`<br/>`antiqueatlas:antique_atlas:-1=8B5A2B,4A3018,6B4423,E8D5A3`<br/>`ancientspellcraft:ancient_spell_book:-1=bdc1bf,4A3018,D4AF37,E8D5A3`<br/>`ancientspellcraft:ancient_spellcraft_spell_book:-1=2E3340,1F2330,5C6780,D7DCE3`<br/>`ancientspellcraft:mystic_spell_book:-1=16191C,0E4B4D,39C5C9`<br/>`ancientspellcraft:forbidden_tome:-1=3B2A1E,2A1D12,8B6B3D,8C7355`<br/>`ebwizardry:wizard_handbook=1B2A4A,C9A227,FFD966,E8D9B0`<br/>`arsmagica2:arcane_compendium=4B2E75,331C54,D4AF37,E5DCF0` | Recolors the floating book model shown on the Lectern (the same animated book used by vanilla's Enchanting Table) for specific books, so different mods' books look distinct instead of all sharing the same vanilla brown. Format: modid:item\[:meta\]=coverHex,frameHex,pixelsHex\[,paperHex\] (hex with or without a leading '#'). coverHex recolors the book's main cover panels, frameHex recolors the darker seams/edges around and between them, and pixelsHex recolors the small corner studs. paperHex is optional and tints the pages, preserving their shading (so it looks like colored/aged paper rather than a flat color); omit it, or use white (FFFFFF), to keep plain vanilla pages. Items with no entry here keep the vanilla look. Pick colors with real brightness, not just hue: the model is lit in-world (block light plus per-face shading) on top of whatever you set here, so a color sampled from flat/unlit icon art (or anything with perceived brightness much below vanilla frameHex 774E22's) will commonly read as solid black once placed. |
| `lectern_books` | (empty) | Additional books that can be placed onto Lectern. Format: modid:item. Example: minecraft:book |
| `lectern_gui_handlers` | `thaumcraft:thaumonomicon=12`<br/>`botania:lexicon=0,vazkii.botania.common.Botania#proxy.setLexiconStack`<br/>`antiqueatlas:antique_atlas:-1=hunternif.mc.atlas.AntiqueAtlasMod#proxy.openAtlasGUI`<br/>`ancientspellcraft:ancient_spell_book:-1=com.windanesz.ancientspellcraft.client.gui.GuiAncientElementSpellBook`<br/>`ancientspellcraft:ancient_spellcraft_spell_book:-1=com.windanesz.ancientspellcraft.client.gui.GuiAncientElementSpellBook`<br/>`ancientspellcraft:mystic_spell_book:-1=com.windanesz.ancientspellcraft.client.gui.GuiSageSpellBook`<br/>`ancientspellcraft:forbidden_tome:-1=com.windanesz.ancientspellcraft.client.gui.GuiWarlockSpellBook`<br/>`patchouli:guide_book:-1=client:vazkii.patchouli.api.PatchouliAPI#instance.openBookGUI(nbt_resource:patchouli:book)`<br/>`abyssalcraft:necronomicon=com.shinoow.abyssalcraft.client.gui.necronomicon.GuiNecronomicon#currentNecro` | Books that, like lectern\_books, can be placed onto the Lectern, but which ALSO open their own mod's GUI when read there instead of doing nothing (no separate lectern\_books entry is needed for these - placement is implied). Alright, here be dragons! Format: modid:item\[:meta\]=token\[,token\]. Each token is a plain integer (a Forge IGuiHandler gui id, opened via player.openGui(...)), a fully.qualified.Class#staticField.instanceMethod reflective call (invoked with the stack being read), a client:-prefixed reflective call, a reflective call with an argument selector such as (nbt\_string:key) or (nbt\_resource:key), a bare fully.qualified.GuiScreenClass name with an (ItemStack) constructor, shown directly via Minecraft.displayGuiScreen(...), or a fully.qualified.Class#staticField with no trailing .method, whose value is a ready-to-show GuiScreen singleton shown as-is - order doesn't matter, and a mod only needs the token(s) it actually requires: a gui id alone (Thaumcraft's Thaumonomicon) opens directly with no stack-specific state; a call alone (Antique Atlas) is invoked with no gui id involved at all; both together (Botania's Lexicon) invoke the call first - to prime the target mod's proxy with the exact stack being read - then open the gui id; a GuiScreen class alone (AncientSpellcraft's spell books) is instantiated with the stack and shown with no gui id or call involved at all; a bare static field alone (AbyssalCraft's Necronomicon) is read and shown as-is, with no stack, gui id, or method call involved at all. Entries for mods that aren't installed, or whose internals don't match, are skipped automatically - the item just won't be lectern-enabled. |
| `magic_resist_extra_damage_types` | (empty) | Additional damage-type strings (from DamageSource.getDamageType()) that the Magic Resist enchantment should protect against, beyond sources that already call setMagicDamage(). Use this to cover mods that add spell damage without flagging it as magic. Example entry: "taint" for Thaumcraft taint damage. |

## Mobs

Spawn control and base stats for different AM mobs.

| Option | Default | Description |
|---|---|---|
| `air_elemental_armor` | `4.0` | Air Elemental armor value. Default: 4 |
| `air_elemental_attack_damage` | `3.0` | Air Elemental attack damage. Default: 3 |
| `air_elemental_max_health` | `16.0` | Air Elemental max HP. Default: 16 |
| `air_elemental_spawn_rate` | `20` |  |
| `can_druids_despawn` | `true` | Set this to false if you don't want druids to despawn. |
| `can_dryads_despawn` | `true` | Set this to false if you don't want dryads to despawn. |
| `dark_mage_armor` | `5.0` | Dark Mage armor value. Default: 5 |
| `dark_mage_max_health` | `20.0` | Dark Mage max HP. Default: 20 |
| `darkling_max_health` | `7.0` | Darkling max HP. Default: 7 |
| `darkling_spawn_rate` | `5` |  |
| `disable_mana_elemental_particles` | `false` | Set this to true to disable the particle effects on Mana Elementals, which may improve performance. |
| `druid_defend_radius` | `16` | How far (in blocks) a druid watches for dryads under attack. Default: 16 |
| `druid_guard_chance` | `35` | Percentage chance (0-100) that a freshly-spawned dryad group gets an escorting druid. Default: 35 |
| `druid_guard_search_radius` | `24` | If a druid already exists within this many blocks of a new dryad group, skip spawning another one. Default: 24 |
| `druid_max_health` | `24.0` | Druid max HP. Default: 24 |
| `dryad_bonemeal_enabled` | `true` |  |
| `dryad_crop_growth_enabled` | `true` |  |
| `dryad_max_health` | `20.0` | Dryad max HP. Default: 20 |
| `dryad_plant_growth_rate` | `300` |  |
| `dryad_spawn_rate` | `15` |  |
| `earth_elemental_armor` | `18.0` | Earth Elemental armor value. Default: 18 |
| `earth_elemental_attack_damage` | `4.0` | Earth Elemental attack damage. Default: 4 |
| `earth_elemental_max_health` | `25.0` | Earth Elemental max HP. Default: 25 |
| `earth_elemental_spawn_rate` | `20` |  |
| `earth_elemental_spawn_underground` | `true` |  |
| `earth_elemental_variant_attack_damage` | `6.0` | Earth Elemental boss variant (stone golem) attack damage. Default: 6 |
| `earth_elemental_variant_max_health` | `40.0` | Earth Elemental boss variant (stone golem) max HP. Default: 40 |
| `fire_elemental_armor` | `5.0` | Fire Elemental armor value. Default: 5 |
| `fire_elemental_attack_damage` | `5.0` | Fire Elemental attack damage. Default: 5 |
| `fire_elemental_max_health` | `30.0` | Fire Elemental max HP. Default: 30 |
| `fire_elemental_spawn_rate` | `20` |  |
| `flicker_max_per_player` | `6` | Maximum number of flickers allowed per online player. Default: 6 |
| `flicker_spawn_chance` | `10` | Percentage chance (1-100) that a flicker spawn attempt succeeds. Default: 10 |
| `flicker_spawn_rate` | `1` |  |
| `hecate_armor` | `5.0` | Hecate armor value. Default: 5 |
| `hecate_attack_damage` | `5.0` | Hecate attack damage. Default: 5 |
| `hecate_max_health` | `12.0` | Hecate max HP. Default: 12 |
| `hecate_spawn_rate` | `2` |  |
| `hell_cow_armor` | `15.0` | Hell Cow armor value. Default: 15 |
| `hell_cow_attack_damage` | `10.0` | Hell Cow attack damage. Default: 10 |
| `hell_cow_max_health` | `50.0` | Hell Cow max HP. Default: 50 |
| `ice_elemental_armor` | `12.0` | Ice Elemental armor value. Default: 12 |
| `ice_elemental_attack_damage` | `4.0` | Ice Elemental attack damage. Default: 4 |
| `ice_elemental_max_health` | `25.0` | Ice Elemental max HP. Default: 25 |
| `ice_elemental_spawn_rate` | `20` |  |
| `light_mage_armor` | `1.0` | Light Mage armor value. Default: 1 |
| `light_mage_max_health` | `22.0` | Light Mage max HP. Default: 22 |
| `lightning_elemental_armor` | `8.0` | Lightning Elemental armor value. Default: 8 |
| `lightning_elemental_attack_damage` | `4.0` | Lightning Elemental attack damage. Default: 4 |
| `lightning_elemental_max_health` | `25.0` | Lightning Elemental max HP. Default: 25 |
| `lightning_elemental_spawn_rate` | `20` |  |
| `mage_spawn_rate` | `1` |  |
| `mana_creeper_max_health` | `20.0` | Mana Creeper max HP. Default: 20 |
| `mana_creeper_spawn_rate` | `3` |  |
| `mana_elemental_armor` | `12.0` | Mana Elemental armor value. Default: 12 |
| `mana_elemental_max_health` | `20.0` | Mana Elemental max HP. Default: 20 |
| `mana_elemental_spawn_rate` | `20` |  |
| `nature_elemental_armor` | `4.0` | Nature Elemental armor value. Default: 4 |
| `nature_elemental_attack_damage` | `8.0` | Nature Elemental regular headbutt damage. Default: 8 |
| `nature_elemental_charge_damage_multiplier` | `1.75` | Nature Elemental charge damage multiplier applied to its attack damage. Default: 1.75 (14 damage with the default 8 attack damage) |
| `nature_elemental_max_health` | `30.0` | Nature Elemental max HP. Default: 30 |
| `nature_elemental_spawn_rate` | `20` |  |
| `water_elemental_max_health` | `20.0` | Water Elemental max HP. Default: 20 |
| `water_elemental_spawn_rate` | `20` |  |
| `witchwood_daylight_spawn_cap` | `3` | Daylight spawns in a Witchwood Forest stop while this many Witches and Dark Mages are already within 128 blocks of the nearest player. Default: 3 |
| `witchwood_daylight_spawns` | `true` | Witches and Dark Mages can spawn in Witchwood Forests in daylight, not only in the dark. Default: true |

## Power (Etherium)

Power system parameters: search radii, type multipliers, and astral barrier costs.

| Option | Default | Description |
|---|---|---|
| `astral_barrier_cost_per_radius` | `0.35` | Etherium cost per tick per block of radius for the Astral Barrier. Default: 0.35 |
| `astral_barrier_dark_cost` | `50.0` | Dark etherium cost for the Astral Barrier to damage a blocked entity. Default: 50 |
| `capacity_arcane_deconstructor` | `500` | Etherium storage capacity for the Arcane Deconstructor. Default: 500 |
| `capacity_arcane_reconstructor` | `500` | Etherium storage capacity for the Arcane Reconstructor. Default: 500 |
| `capacity_astral_barrier` | `250` | Etherium storage capacity for the Astral Barrier. Default: 250 |
| `capacity_black_aurem` | `10000` | Etherium storage capacity for the Black Aurem. Default: 10000 |
| `capacity_calefactor` | `100` | Etherium storage capacity for the Calefactor. Default: 100 |
| `capacity_celestial_prism` | `2500` | Etherium storage capacity for the Celestial Prism. Default: 2500 |
| `capacity_crafting_altar` | `500` | Etherium storage capacity for the Crafting Altar. Default: 500 |
| `capacity_essence_refiner` | `1000` | Etherium storage capacity for the Essence Refiner. Default: 1000 |
| `capacity_flicker_lure` | `200` | Etherium storage capacity for the Flicker Lure. Default: 200 |
| `capacity_inert_spawner` | `500` | Etherium storage capacity for the Inert Spawner. Default: 500 |
| `capacity_keystone_receptacle` | `250000` | Etherium storage capacity for the Keystone Receptacle. Default: 250000 |
| `capacity_mana_battery` | `250000` | Etherium storage capacity for the Mana Battery. Default: 250000 |
| `capacity_mana_drain` | `10000` | Etherium storage capacity for the Mana Drain. Default: 10000 |
| `capacity_obelisk` | `5000` | Etherium storage capacity for the Obelisk. Default: 5000 |
| `capacity_otherworld_aura` | `200` | Etherium storage capacity for the Otherworld Aura. Default: 200 |
| `capacity_seer_stone` | `100` | Etherium storage capacity for the Seer Stone. Default: 100 |
| `capacity_slipstream_generator` | `100` | Etherium storage capacity for the Slipstream Generator. Default: 100 |
| `capacity_summoner` | `2500` | Etherium storage capacity for the Summoner. Default: 2500 |
| `dark_input_cost_multiplier` | `0.75` | Input cost multiplier for Dark etherium. Default: 0.75 |
| `deconstructor_power_cost` | `1.25` | Etherium cost per tick for the Arcane Deconstructor. Default: 1.25 |
| `deconstructor_time` | `200` | Ticks to deconstruct an item in the Arcane Deconstructor. Default: 200 |
| `light_input_cost_multiplier` | `1.25` | Input cost multiplier for Light etherium. Higher values mean power generators produce less effective etherium. Default: 1.25 |
| `max_power_search_radius` | `100` | The maximum distance in blocks that two power nodes can be linked. Default: 100 |
| `neutral_input_cost_multiplier` | `1.0` | Input cost multiplier for Neutral etherium. Default: 1.0 |
| `power_search_radius` | `10` | The search radius in blocks for finding nearby power nodes. Default: 10 |
| `reconstructor_repair_cost` | `250.0` | Etherium cost per damage point for the Arcane Reconstructor (before focus discounts). Default: 250 |

## Spell balance

Spell shape defaults, modifier values, buff durations, and inscription table limits. Tweak these to rebalance spell mechanics.

| Option | Default | Description |
|---|---|---|
| `beam_block_tick_rate` | `5` | Beam/Cone block effect is applied every N ticks. Default: 5 |
| `beam_entity_tick_rate` | `10` | Beam/Cone entity effect is applied every N ticks. Default: 10 |
| `buff_power_duration_bonus` | `3600` | Duration bonus (ticks) per Buff Power modifier level when a ritual is active. Default: 3600 (3 minutes) |
| `channel_tick_rate` | `10` | Channel self-effect is applied every N ticks. Default: 10 |
| `cone_angle` | `10` | Half-angle in degrees for the Cone spell shape (total width = angle \* 2). Default: 10 |
| `default_buff_duration` | `600` | Base duration (ticks) for buff spell components before modifiers. Default: 600 (30 seconds) |
| `duration_modifier_value` | `2.2` | Value returned by the Duration modifier per application. Default: 2.2 |
| `gravity_modifier_value` | `-0.06` | Value returned by the Gravity modifier per application (negative = upward). Default: -0.06 |
| `grow_immune_blocks` | (empty) | Block registry names (e.g. minecraft:wheat, or minecraft:nether\_wart) that the Grow spell can NOT accelerate. One per line. |
| `heal_cooldown` | `60` | Cooldown (ticks) between non-channeled heal applications on the same target. Default: 60 (3 seconds) |
| `healing_modifier_value` | `2.0` | Value returned by the Healing modifier per application. Default: 2.0 |
| `lunar_damage_base` | `3.0` | Base damage bonus returned by the Lunar modifier at peak. Default: 3.0 (+30% of base ~10 damage) |
| `lunar_duration_base` | `1.3` | Duration multiplier returned by the Lunar modifier at peak. Default: 1.3 (1.3x duration) |
| `lunar_healing_base` | `1.3` | Healing multiplier returned by the Lunar modifier at peak. Default: 1.3 (1.3x healing) |
| `lunar_mana_cost_multiplier` | `1.4` | Mana cost multiplier per Lunar modifier stack. Default: 1.4 |
| `lunar_range_base` | `3.0` | Base range/radius bonus returned by the Lunar modifier at peak. Default: 3.0 (+3.0 range/radius) |
| `max_recipe_size` | `16` | Maximum number of spell parts in a single spell recipe. Default: 16 |
| `max_stage_groups` | `5` | Maximum number of shape groups (spell stages) on the Inscription Table. Default: 5 |
| `piercing_modifier_value` | `2` | Number of extra pierces granted per Piercing modifier. Default: 2 |
| `puddle_default_duration` | `180` | Base duration (ticks) of the Puddle spell shape before modifiers. Default: 180 |
| `puddle_default_radius` | `2` | Base radius of the Puddle spell shape before modifiers. Default: 2 |
| `puddle_default_range` | `10.0` | Maximum raytrace range for placing a Puddle when cast directly. Default: 10 |
| `range_modifier_value` | `4.0` | Value returned by the Range modifier per application. Default: 4.0 |
| `solar_damage_base` | `3.0` | Base damage bonus returned by the Solar modifier at peak. Default: 3.0 (+30% of base ~10 damage) |
| `solar_duration_base` | `1.3` | Duration multiplier returned by the Solar modifier at peak. Default: 1.3 (1.3x duration) |
| `solar_healing_base` | `1.3` | Healing multiplier returned by the Solar modifier at peak. Default: 1.3 (1.3x healing) |
| `solar_mana_cost_multiplier` | `1.4` | Mana cost multiplier per Solar modifier stack. Default: 1.4 |
| `solar_range_base` | `3.0` | Base range/radius bonus returned by the Solar modifier at peak. Default: 3.0 (+3.0 range/radius) |
| `speed_modifier_value` | `2.6` | Value returned by the Speed modifier per application. Default: 2.6 |
| `wall_default_duration` | `100` | Base duration (ticks) of the Wall spell shape before modifiers. Default: 100 |
| `wall_default_radius` | `3` | Base radius of the Wall spell shape before modifiers. Default: 3 |
| `wave_default_duration` | `20` | Base duration (ticks) of the Wave spell shape before modifiers. Default: 20 |
| `wave_default_radius` | `1` | Base radius of the Wave spell shape before modifiers. Default: 1 |
| `wave_gravity_per_modifier` | `0.5` | Gravity added per gravity modifier on the Wave shape. Default: 0.5 |
| `wave_speed_multiplier` | `0.5` | Multiplier applied to the Wave's speed modifier value. Default: 0.5 |
| `zone_default_duration` | `100` | Base duration (ticks) of the Zone spell shape before modifiers. Default: 100 |
| `zone_default_radius` | `2` | Base radius of the Zone spell shape before modifiers. Default: 2 |

## Spell damage

Base damage values for spell damage components. Additive components use these as the starting damage; multiplicative components use these as the base multiplier.

| Option | Default | Description |
|---|---|---|
| `blizzard_damage_multiplier` | `1.0` | Base damage multiplier for the Blizzard component (multiplicative). Default: 1 |
| `disarm_damage_multiplier` | `1.0` | Base damage multiplier for the Disarm component (multiplicative). Default: 1 |
| `drown_damage_base` | `10.0` | Base damage applied by the Drown component (additive). Default: 10 |
| `falling_star_damage_multiplier` | `15.0` | Base damage multiplier for the Falling Star component (multiplicative). Default: 15 |
| `fire_damage_base` | `6.0` | Base fire damage applied by the Fire Damage component (additive). Default: 6 |
| `fire_rain_damage_multiplier` | `1.0` | Base damage multiplier for the Fire Rain component (multiplicative). Default: 1 |
| `frost_damage_base` | `10.0` | Base frost damage applied by the Frost Damage component (additive). Default: 10 |
| `life_drain_base` | `4.0` | Base magnitude of the Life Drain component (additive). Default: 4 |
| `life_tap_damage_multiplier` | `2.0` | Base damage multiplier for the Life Tap component (multiplicative). Default: 2 |
| `lightning_damage_base` | `10.0` | Base lightning damage applied by the Lightning Damage component (additive). Default: 10 |
| `magic_damage_base` | `6.0` | Base magic damage applied by the Magic Damage component (additive). Default: 6 |
| `mana_drain_base` | `250.0` | Base mana stolen by the Mana Drain component (additive). Default: 250 |
| `physical_damage_base` | `8.0` | Base physical damage applied by the Physical Damage component (additive). Default: 8 |

## World generation

Controls ore, plant, and structure generation in the world.

| Option | Default | Description |
|---|---|---|
| `blue_topaz_frequency` | `5` | The number of blue topaz veins generated per chunk. Default: 5. |
| `blue_topaz_max_height` | `80` | The maximum height for blue topaz to generate. Default: 80. |
| `blue_topaz_min_height` | `10` | The minimum height for blue topaz to generate. Default: 10. |
| `blue_topaz_vein_size` | `5` | The number of blocks in a vein of blue topaz. Default: 5. |
| `cerublossom_frequency` | `5` | How rare cerublossom is. Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 5. |
| `chimerite_frequency` | `8` | The number of chimerite veins generated per chunk. Default: 8. |
| `chimerite_max_height` | `80` | The maximum height for chimerite to generate. Default: 80. |
| `chimerite_min_height` | `10` | The minimum height for chimerite to generate. Default: 10. |
| `chimerite_vein_size` | `6` | The number of blocks in a vein of chimerite. Default: 6. |
| `desert_nova_frequency` | `5` | How rare desert nova is in desert biomes. Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 5. |
| `enable_witchwood_forest` | `true` | Disable this if you prefer the witchwood forest to not generate |
| `essence_lake_frequency` | `28` | How rare underground essence lakes are. Higher values = rarer. A value of N means roughly 1-in-N chance per chunk in magical/forest biomes. Default: 28. |
| `essence_puddle_frequency` | `67` | How rare surface essence puddles (2x2 pools) are. Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 67. |
| `fairy_ring_mushroom_blocks` | `minecraft:brown_mushroom:0`<br/>`minecraft:red_mushroom:0` | Blocks that can be placed as mushrooms in fairy rings, as modid:registryname:meta entries. |
| `gateway_ruin_biome_blacklist` | `NETHER`<br/>`END` | Blacklist of BiomeDictionary type names where gateway ruins will NOT spawn. |
| `gateway_ruin_biomes` | (empty) | Whitelist of BiomeDictionary type names (e.g. PLAINS, FOREST, DESERT) where gateway ruins can spawn. Empty = all biomes allowed. |
| `gateway_ruin_chest` | `true` | If true, gateway ruins will generate with a loot chest. Set to false to disable the chest. |
| `gateway_ruin_enabled` | `true` | Enable or disable the spawning of ruined gateway structures in the world. |
| `gateway_ruin_frequency` | `400` | How rare ruined gateways are. Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 400. |
| `lost_archive_biome_blacklist` | `NETHER`<br/>`END` | Blacklist of BiomeDictionary type names where Lost Archives will NOT spawn. |
| `lost_archive_enabled` | `true` | Enable or disable the spawning of Lost Archive structures underground. |
| `lost_archive_frequency` | `300` | How rare Lost Archives are. Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 300. |
| `retroactive_worldgen` | `false` | Set this to true to enable retroactive worldgen for Ars Magica structures and ores.  \*WARNING\* This may break your save!  Do a backup first!  Note: This will automatically turn off after running the game once. |
| `sunstone_frequency` | `20` | The number of sunstone veins generated per chunk (overworld and nether). Default: 20. |
| `sunstone_max_height` | `120` | The maximum height for sunstone to generate. Default: 120. |
| `sunstone_min_height` | `5` | The minimum height for sunstone to generate. Default: 5. |
| `sunstone_vein_size` | `3` | The number of blocks in a vein of sunstone. Default: 3. |
| `tarma_root_frequency` | `10` | How rare tarma root is. Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 3. |
| `vinteum_frequency` | `6` | The number of vinteum veins generated per chunk. Default: 6. |
| `vinteum_max_height` | `45` | The maximum height for vinteum to generate. Default: 45. |
| `vinteum_min_height` | `10` | The minimum height for vinteum to generate. Default: 10. |
| `vinteum_vein_size` | `4` | The number of blocks in a vein of vinteum. Default: 4. |
| `wakebloom_frequency` | `3` | How rare wakebloom is in eligible biomes (beach, swamp, jungle, plains, water). Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 3. |
| `witchwood_forest_biome_id` | `-1` | Sets the biome ID that Witchwood Forest will use. Default: -1 (automatic)) |
| `witchwood_forest_biome_rarity` | `6` | Sets how rare witchwood forests are.  Lower is more rare. |
| `witchwood_frequency` | `105` | How rare witchwood trees are. Higher values = rarer. A value of N means a 1-in-N chance per chunk. Default: 105. |
| `worldgen_blacklist` | `-27,-28,-29` | Comma-separated list of dimension IDs that AM should \*not\* do worldgen in. |
