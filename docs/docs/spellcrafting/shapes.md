---
title: "Shapes"
sidebar_position: 3
description: "Every spell shape: how it targets, its Occulus tier and mana multiplier."
sidebar_image: "/img/large/spell_projectile_large.png"
---

Shapes decide **how a spell finds its targets**: a projectile you throw, a beam you hold, a rune you leave on the ground. Every spell needs at least one shape, and each shape can appear only once per spell. Shapes multiply the mana cost of the components that follow them, shown below as the mana multiplier.

Some shapes are **principum** shapes: they have no targeting of their own and must be followed by another shape (contingencies, Rune, Glyph). **Terminus** shapes end the chain, so any shapes after them are ignored. See [Creating spells](/spellcrafting/creating-spells) for how shapes, components and modifiers fit together.

| | Name | Tier | Tree | Mana | Affinity |
|---|---|---|---|---|---|
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_binding.png" alt="Binding"/> | [Binding](/spellcrafting/shapes#binding) | <span class="am-tag am-tier-blue">Blue</span> | Utility | ×1 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_projectile.png" alt="Projectile"/> | [Projectile](/spellcrafting/shapes#projectile) | <span class="am-tag am-tier-blue">Blue</span> | Offense | ×1.25 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_self.png" alt="Self"/> | [Self](/spellcrafting/shapes#self) | <span class="am-tag am-tier-blue">Blue</span> | Defense | ×0.5 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_touch.png" alt="Touch"/> | [Touch](/spellcrafting/shapes#touch) | <span class="am-tag am-tier-blue">Blue</span> | Utility | ×1 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_aoe.png" alt="AoE"/> | [AoE](/spellcrafting/shapes#aoe) | <span class="am-tag am-tier-green">Green</span> | Offense | ×2 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_channel.png" alt="Channel"/> | [Channel](/spellcrafting/shapes#channel) | <span class="am-tag am-tier-green">Green</span> | Utility | ×1 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_damage.png" alt="Contingency: Damage"/> | [Contingency: Damage](/spellcrafting/shapes#contingency-damage) | <span class="am-tag am-tier-green">Green</span> | Defense | ×10 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_fall.png" alt="Contingency: Fall"/> | [Contingency: Fall](/spellcrafting/shapes#contingency-fall) | <span class="am-tag am-tier-green">Green</span> | Defense | ×10 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_fire.png" alt="Contingency: Fire"/> | [Contingency: Fire](/spellcrafting/shapes#contingency-fire) | <span class="am-tag am-tier-green">Green</span> | Offense | ×10 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_glyph.png" alt="Glyph"/> | [Glyph](/spellcrafting/shapes#glyph) | <span class="am-tag am-tier-green">Green</span> | Defense | ×1.25 |  |
|  | [Rune](/spellcrafting/shapes#rune) | <span class="am-tag am-tier-green">Green</span> | Defense | ×1.8 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_wall.png" alt="Wall"/> | [Wall](/spellcrafting/shapes#wall) | <span class="am-tag am-tier-green">Green</span> | Defense | ×2.5 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_beam.png" alt="Beam"/> | [Beam](/spellcrafting/shapes#beam) | <span class="am-tag am-tier-red">Red</span> | Offense | ×0.2 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_chain.png" alt="Chain"/> | [Chain](/spellcrafting/shapes#chain) | <span class="am-tag am-tier-red">Red</span> | Utility | ×1.5 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_cone.png" alt="Cone"/> | [Cone](/spellcrafting/shapes#cone) | <span class="am-tag am-tier-red">Red</span> | Offense | ×0.4 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_death.png" alt="Contingency: Death"/> | [Contingency: Death](/spellcrafting/shapes#contingency-death) | <span class="am-tag am-tier-red">Red</span> | Utility | ×10 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_health.png" alt="Contingency: Health"/> | [Contingency: Health](/spellcrafting/shapes#contingency-health) | <span class="am-tag am-tier-red">Red</span> | Defense | ×10 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_orbs.png" alt="Orbs"/> | [Orbs](/spellcrafting/shapes#orbs) | <span class="am-tag am-tier-red">Red</span> | Defense | ×1.5 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_puddle.png" alt="Puddle"/> | [Puddle](/spellcrafting/shapes#puddle) | <span class="am-tag am-tier-red">Red</span> | Defense | ×3 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_thorns.png" alt="Thorns"/> | [Thorns](/spellcrafting/shapes#thorns) | <span class="am-tag am-tier-red">Red</span> | Defense | ×6 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_toggle.png" alt="Toggle"/> | [Toggle](/spellcrafting/shapes#toggle) | <span class="am-tag am-tier-red">Red</span> | Utility | ×0.7 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_wave.png" alt="Wave"/> | [Wave](/spellcrafting/shapes#wave) | <span class="am-tag am-tier-red">Red</span> | Offense | ×3 |  |
| <img class="am-icon-sm am-spell-icon" src="/ArsMagica2/img/icons/spell_zone.png" alt="Zone"/> | [Zone](/spellcrafting/shapes#zone) | <span class="am-tag am-tier-red">Red</span> | Defense | ×4.5 |  |

## Binding

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_binding.png" alt="Binding"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Utility tree, <span class="am-tag am-tier-blue">Blue</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-utility#light">Light</a></td></tr><tr><th>Mana multiplier</th><td>×1</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

You can create solid objects out of nothing! The binding shape allows you to bind tools to yourself, which drain constant mana while bound, and burst mana when used instead of durability. Dropping the item with the drop hotkey (default 'q') will instead unbind it.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/chimerite.png" alt="Chimerite"/>Chimerite</li><li>Wooden Sword</li><li>Stone Shovel</li><li>Iron Hoe</li><li>Golden Axe</li><li>Diamond Pickaxe</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/binding_catalyst.png" alt="Any Binding Catalyst"/>Any Binding Catalyst</li></ul>

## Projectile

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_projectile.png" alt="Projectile"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Offense tree, <span class="am-tag am-tier-blue">Blue</span></td></tr><tr><th>Mana multiplier</th><td>×1.25</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#gravity">Gravity</a>, <a href="/ArsMagica2/spellcrafting/modifiers#duration">Duration</a>, <a href="/ArsMagica2/spellcrafting/modifiers#colour">Colour</a>, <a href="/ArsMagica2/spellcrafting/modifiers#homing">Homing</a>, <a href="/ArsMagica2/spellcrafting/modifiers#barrage">Barrage</a>, <a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a>, <a href="/ArsMagica2/spellcrafting/modifiers#speed">Speed</a>, <a href="/ArsMagica2/spellcrafting/modifiers#bounce">Bounce</a>, <a href="/ArsMagica2/spellcrafting/modifiers#piercing">Piercing</a>, <a href="/ArsMagica2/spellcrafting/modifiers#gravitate">Gravitate</a></td></tr></tbody></table>

You are able to focus your will into a concentrated ball, which you can propel forwards away from you. The projectile will last for 5 seconds of flight, or until it strikes something. It will by default pass through water and non-collidable blocks unless you modify it with target non-solid blocks.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/vinteum_dust.png" alt="Vinteum Dust"/>Vinteum Dust</li><li>Arrow</li><li>Snowball</li></ul>

## Self

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_self.png" alt="Self"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-blue">Blue</span></td></tr><tr><th>Mana multiplier</th><td>×0.5</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

One of the simplest forms of magic application is applying the magic to yourself. The distance is low, and the target is willing. You only hope you don't accidentally light yourself on fire.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/aum.png" alt="Aum"/>Aum</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/vinteum_dust.png" alt="Vinteum Dust"/>Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/lesser_focus.png" alt="Lesser Focus"/>Lesser Focus</li><li>500 neutral etherium</li></ul>

## Touch

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_touch.png" alt="Touch"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Utility tree, <span class="am-tag am-tier-blue">Blue</span></td></tr><tr><th>Mana multiplier</th><td>×1</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a></td></tr></tbody></table>

Simply wrap your hand in magic, and reach out. Touch is a very short range shape; it does not follow the block highlighting. You need to be almost bumping into a block for touch to apply its effect.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/vinteum_dust.png" alt="Vinteum Dust"/>Vinteum Dust</li><li>Feather</li><li>Raw Fish</li><li>Clay Ball</li></ul>

## AoE

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_aoe.png" alt="AoE"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Offense tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-offense#frost-damage">Frost Damage</a>, <a href="/ArsMagica2/spellcrafting/components-offense#physical-damage">Physical Damage</a>, <a href="/ArsMagica2/spellcrafting/components-offense#fire-damage">Fire Damage</a>, <a href="/ArsMagica2/spellcrafting/components-offense#lightning-damage">Lightning Damage</a>, <a href="/ArsMagica2/spellcrafting/components-offense#magic-damage">Magic Damage</a></td></tr><tr><th>Mana multiplier</th><td>×2</td></tr><tr><th>Type</th><td>Terminus (shapes after it are ignored)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#radius">Radius</a>, <a href="/ArsMagica2/spellcrafting/modifiers#gravity">Gravity</a></td></tr></tbody></table>

After charging your spell, you can shape it into a blast that radiates outwards from the spell's origin. If gravity is applied, AoE will search downwards for blocks to apply to. This is useful for lowering a hill without changing its natural shape, and many other things. An AoE spell will not affect the caster.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/moonstone.png" alt="Moonstone"/>Moonstone</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_air.png" alt="Air Essence"/>Air Essence</li><li>1000 light or neutral or dark etherium</li><li>Tnt</li></ul>

## Channel

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_channel.png" alt="Channel"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Utility tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-utility#attract">Attract</a>, <a href="/ArsMagica2/spellcrafting/components-utility#telekinesis">Telekinesis</a></td></tr><tr><th>Mana multiplier</th><td>×1</td></tr><tr><th>Type</th><td>Terminus (shapes after it are ignored); Channeled (hold to cast)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

Through intense concentration, a mage can maintain a flow of magic on themselves. This is useful for things like Telekinesis, Healing, Attract, and Storm.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/arcane_ash.png" alt="Arcane Ash"/>Arcane Ash</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_arcane.png" alt="Arcane Essence"/>Arcane Essence</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li>500 any etherium</li></ul>

## Contingency: Damage

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_damage.png" alt="Contingency: Damage"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/modifiers#healing">Healing</a></td></tr><tr><th>Mana multiplier</th><td>×10</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

You have managed to create a spell that triggers only when you get hurt.

Let's play shot for shot.

You can only have one contingency active at a time.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li>Clock</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_lightning.png" alt="Lightning Essence"/>Lightning Essence</li><li>Diamond Sword</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/moonstone.png" alt="Moonstone"/>Moonstone</li><li>5000 any etherium</li></ul>

## Contingency: Fall

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_fall.png" alt="Contingency: Fall"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-defense#gravity-well">Gravity Well</a></td></tr><tr><th>Mana multiplier</th><td>×10</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

You have figured out a spell shape that triggers when falling the instant before you hit the ground.

Oh gravity, thou art a heartless...

You can only have one contingency active at a time.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li>Clock</li><li>Feather</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/purified_vinteum_dust.png" alt="Purified Vinteum Dust"/>Purified Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_air.png" alt="Air Essence"/>Air Essence</li><li>5000 any etherium</li></ul>

## Contingency: Fire

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_fire.png" alt="Contingency: Fire"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Offense tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-offense#ignition">Ignition</a></td></tr><tr><th>Mana multiplier</th><td>×10</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

You've decided you really don't like being on fire anymore. To that end, you made a spell that will light up when the flames do.

You can only have one contingency active at a time.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li>Clock</li><li>Magma Cream</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_fire.png" alt="Fire Essence"/>Fire Essence</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/sunstone.png" alt="Sunstone"/>Sunstone</li><li>5000 any etherium</li></ul>

## Glyph

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_glyph.png" alt="Glyph"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/shapes#rune">Rune</a></td></tr><tr><th>Mana multiplier</th><td>×1.25</td></tr><tr><th>Type</th><td>Principum (needs another shape after it); Terminus (shapes after it are ignored)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

Glyph lets you cast now and set the spell off later. **Sneak-cast** to place a glyph on the block or creature you are looking at (up to 8 blocks away); the rest of the spell after Glyph is stored in it. Cast again **without sneaking** to detonate the stored spell from the glyph's position, for free. A glyph placed on a creature follows it. Only one glyph can be stored at a time.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_white.png" alt="White Rune"/>White Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_black.png" alt="Black Rune"/>Black Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/chimerite.png" alt="Chimerite"/>Chimerite</li><li>Feather</li><li>Eye of Ender</li></ul>

## Rune

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-defense#accelerate">Accelerate</a>, <a href="/ArsMagica2/spellcrafting/components-defense#entangle">Entangle</a></td></tr><tr><th>Mana multiplier</th><td>×1.8</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a>, <a href="/ArsMagica2/spellcrafting/modifiers#rune-procs">Rune Procs</a></td></tr></tbody></table>

You can create a magically-infused rune on the ground that when triggered can apply powerful buffs...or deadly traps.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_blue.png" alt="Blue Rune"/>Blue Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_red.png" alt="Red Rune"/>Red Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_white.png" alt="White Rune"/>White Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_black.png" alt="Black Rune"/>Black Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_orange.png" alt="Orange Rune"/>Orange Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_purple.png" alt="Purple Rune"/>Purple Rune</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/rune_yellow.png" alt="Yellow Rune"/>Yellow Rune</li></ul>

## Wall

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_wall.png" alt="Wall"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-green">Green</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-defense#repel">Repel</a></td></tr><tr><th>Mana multiplier</th><td>×2.5</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#radius">Radius</a>, <a href="/ArsMagica2/spellcrafting/modifiers#gravity">Gravity</a>, <a href="/ArsMagica2/spellcrafting/modifiers#duration">Duration</a>, <a href="/ArsMagica2/spellcrafting/modifiers#colour">Colour</a>, <a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a></td></tr></tbody></table>

You can manifest a wall in front of you. The wall will run perpendicular to your current direction. Walls function similarly to zones, but with a different form factor. Walls also apply their effects more rapidly.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/vinteum_dust.png" alt="Vinteum Dust"/>Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/magic_wall.png" alt="Magic Wall"/>Magic Wall</li><li>Cobblestone Wall</li><li>Oak Fence</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/magic_wall.png" alt="Magic Wall"/>Magic Wall</li><li>2500 any etherium</li></ul>

## Beam

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_beam.png" alt="Beam"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Offense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/shapes#aoe">AoE</a></td></tr><tr><th>Mana multiplier</th><td>×0.2</td></tr><tr><th>Type</th><td>Channeled (hold to cast)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#range">Range</a>, <a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a></td></tr></tbody></table>

It isn't much of a mental shift to switch from a channeled spell to a beam. The amount of strain, however, is another story. A beam is a much more controlled version of a channeled spell.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/standard_focus.png" alt="Standard Focus"/>Standard Focus</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/blue_topaz.png" alt="Blue Topaz"/>Blue Topaz</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/blue_topaz.png" alt="Blue Topaz"/>Blue Topaz</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/purified_vinteum_dust.png" alt="Purified Vinteum Dust"/>Purified Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/aum.png" alt="Aum"/>Aum</li><li>500 neutral etherium</li></ul>

## Chain

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_chain.png" alt="Chain"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Utility tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-utility#grow">Grow</a></td></tr><tr><th>Mana multiplier</th><td>×1.5</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#range">Range</a>, <a href="/ArsMagica2/spellcrafting/modifiers#rune-procs">Rune Procs</a></td></tr></tbody></table>

You can shape your magic into a blast that jumps from one target to the next. Chain by default contains an 8-block built in touch-like component (with an extended range - 8 blocks or so), so there is no need to add additional stages; though you can if you like, projectile for example to start the chain somewhere else. A chain spell cannot affect the caster. Chain jump range can be extended by using the **Range** modifier, and the number of jumps can be increased by using **Procs**

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/sunstone.png" alt="Sunstone"/>Sunstone</li><li>Lead</li><li>Iron Ingot</li><li>Tripwire Hook</li><li>String</li></ul>

## Cone

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_cone.png" alt="Cone"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Offense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/modifiers#damage">Damage</a></td></tr><tr><th>Mana multiplier</th><td>×0.4</td></tr><tr><th>Type</th><td>Channeled (hold to cast)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#range">Range</a>, <a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a></td></tr></tbody></table>

Through careful focus, you can channel your magic into a wide cone in front of you, blasting everything in its path. This channeled shape hits both entities and blocks caught in the cone's area, making it effective for clearing groups of enemies or applying effects across a broad area. The cone's reach can be extended with the **Range** modifier.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/standard_focus.png" alt="Standard Focus"/>Standard Focus</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/arcane_compound.png" alt="Arcane Compound"/>Arcane Compound</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/arcane_compound.png" alt="Arcane Compound"/>Arcane Compound</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/purified_vinteum_dust.png" alt="Purified Vinteum Dust"/>Purified Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/aum.png" alt="Aum"/>Aum</li><li>750 neutral etherium</li></ul>

## Contingency: Death

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_death.png" alt="Contingency: Death"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Utility tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-utility#ender-intervention">Ender Intervention</a></td></tr><tr><th>Mana multiplier</th><td>×10</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

You may get me, but in those few seconds it takes you, I will have all the time I need to ensure you come along for the ride.

You can only have one contingency active at a time.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li>Clock</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_ender.png" alt="Ender Essence"/>Ender Essence</li><li>Stone</li><li>Stone Slab</li><li>Stone Slab</li><li>Stone Slab</li><li>Blaze Powder</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/arcane_ash.png" alt="Arcane Ash"/>Arcane Ash</li><li>5000 dark etherium</li></ul>

## Contingency: Health

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_contingency_health.png" alt="Contingency: Health"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-defense#shield">Shield</a></td></tr><tr><th>Mana multiplier</th><td>×10</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

No matter how subtle the wizard, a knife between the shoulder blades will seriously cramp his style. You think you have found a way to make them regret trying that. Or need two knives.

This contingency procs when your health is less than or equal to 25% of maximum.

You can only have one contingency active at a time.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li>Clock</li><li>Potion of Healing</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/blue_topaz.png" alt="Blue Topaz"/>Blue Topaz</li><li>5000 any etherium</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_life.png" alt="Life Essence"/>Life Essence</li></ul>

## Orbs

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_orbs.png" alt="Orbs"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/shapes#zone">Zone</a></td></tr><tr><th>Mana multiplier</th><td>×1.5</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#duration">Duration</a>, <a href="/ArsMagica2/spellcrafting/modifiers#colour">Colour</a>, <a href="/ArsMagica2/spellcrafting/modifiers#buff-power">Buff Power</a></td></tr></tbody></table>

You can conjure orbiting spheres of magic that circle around you, striking anything that comes too close. Orbs will automatically seek out nearby enemies and apply their effects on contact. The number of orbs can be increased with the **Power** modifier, and the orb lifetime can be extended with the **Duration** modifier.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/vinteum_dust.png" alt="Vinteum Dust"/>Vinteum Dust</li><li>Ender Pearl</li><li>Snowball</li><li>Slimeball</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/moonstone.png" alt="Moonstone"/>Moonstone</li></ul>

## Puddle

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_puddle.png" alt="Puddle"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/shapes#zone">Zone</a></td></tr><tr><th>Mana multiplier</th><td>×3</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#radius">Radius</a>, <a href="/ArsMagica2/spellcrafting/modifiers#duration">Duration</a>, <a href="/ArsMagica2/spellcrafting/modifiers#colour">Colour</a>, <a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a></td></tr></tbody></table>

You have learned to shape your magic into a lingering pool of energy that lies flat on the ground. The puddle will apply its effects to any creature that walks through it. Unlike a Zone, the Puddle clings to the floor and has a flat, distinct footprint - aim at the ground where you wish to place it. If no surface is found, the puddle forms at your feet.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/vinteum_dust.png" alt="Vinteum Dust"/>Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/blue_topaz.png" alt="Blue Topaz"/>Blue Topaz</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/moonstone.png" alt="Moonstone"/>Moonstone</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li>250 neutral etherium</li></ul>

## Thorns

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_thorns.png" alt="Thorns"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/shapes#contingency-damage">Contingency: Damage</a></td></tr><tr><th>Mana multiplier</th><td>×6</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#duration">Duration</a></td></tr></tbody></table>

For a while after casting, whenever a creature hurts you, the rest of the spell is cast back at it. Follow Thorns with a shape that takes a target, such as [Touch](/spellcrafting/shapes#touch): Thorns, Touch, Fire Damage burns whoever strikes you.

- A retaliation deals only **30%** of the spell's damage, including damage from projectiles, runes and other shapes that hit later. Effects that aren't damage, such as slows and knockback, keep their full strength.
- Thorns retaliates at most **once a second**. This cooldown is shared by all attackers, so a crowd hitting you still gets one retaliation per second.
- Damage dealt by a retaliation never sets off another Thorns, so two wizards with Thorns can't bounce a spell back and forth.
- It only answers creatures: falling, fire and other damage with no attacker do nothing. Blocked hits that deal no damage don't count either.
- While it lasts you carry the **Thorns** effect, which shows the time left: **30 seconds**, longer with [Duration](/spellcrafting/modifiers#duration). It costs mana once, when cast; retaliations are free.
- Drinking milk or being hit by [Dispel](/spellcrafting/components-defense#dispel) removes the effect and ends Thorns early. Recasting it replaces the active Thorns, and dying ends it.

Unlike [Contingency: Damage](/spellcrafting/shapes#contingency-damage), which fires once and is gone, Thorns keeps answering every attack until it runs out. It is not a contingency, so you can have both active at once.

The damage share, cooldown and base duration can be changed in the config (`thorns_damage_multiplier`, `thorns_cooldown`, `thorns_default_duration`).

**Crafting Altar ingredients:**

<ul class="am-reagents"><li>Cactus</li><li>Iron Sword</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/essence_nature.png" alt="Nature Essence"/>Nature Essence</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/moonstone.png" alt="Moonstone"/>Moonstone</li></ul>

## Toggle

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_toggle.png" alt="Toggle"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Utility tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/shapes#channel">Channel</a></td></tr><tr><th>Mana multiplier</th><td>×0.7</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td>Class</td></tr></tbody></table>

Rather than applying its effects once and ending, a Toggle spell persists until cast again. The first cast activates the spell, setting it running in the background; a second cast of the same spell deactivates it. This makes Toggle ideal for ongoing buffs or auras you want to switch on and off at will. Because the spell only needs to be initiated rather than sustained, it costs only 70% of the normal mana.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li>Lever</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/purified_vinteum_dust.png" alt="Purified Vinteum Dust"/>Purified Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/greater_focus.png" alt="Greater Focus"/>Greater Focus</li></ul>

## Wave

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_wave.png" alt="Wave"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Offense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/shapes#beam">Beam</a>, <a href="/ArsMagica2/spellcrafting/components-offense#fling">Fling</a></td></tr><tr><th>Mana multiplier</th><td>×3</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#radius">Radius</a>, <a href="/ArsMagica2/spellcrafting/modifiers#gravity">Gravity</a>, <a href="/ArsMagica2/spellcrafting/modifiers#duration">Duration</a>, <a href="/ArsMagica2/spellcrafting/modifiers#colour">Colour</a>, <a href="/ArsMagica2/spellcrafting/modifiers#speed">Speed</a>, <a href="/ArsMagica2/spellcrafting/modifiers#piercing">Piercing</a>, <a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a></td></tr></tbody></table>

Project a wave of magic in front of you that rolls forward, applying its effect to everything in its path.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/vinteum_dust.png" alt="Vinteum Dust"/>Vinteum Dust</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/magic_wall.png" alt="Magic Wall"/>Magic Wall</li><li>25000 any etherium</li></ul>

## Zone

<img class="am-entry-icon am-spell-icon" src="/ArsMagica2/img/icons/spell_zone.png" alt="Zone"/>

<table class="am-facts"><tbody><tr><th>Occulus</th><td>Defense tree, <span class="am-tag am-tier-red">Red</span></td></tr><tr><th>Requires</th><td><a href="/ArsMagica2/spellcrafting/components-defense#dispel">Dispel</a></td></tr><tr><th>Mana multiplier</th><td>×4.5</td></tr><tr><th>Type</th><td>Principum (needs another shape after it)</td></tr><tr><th>Modified by</th><td><a href="/ArsMagica2/spellcrafting/modifiers#radius">Radius</a>, <a href="/ArsMagica2/spellcrafting/modifiers#gravity">Gravity</a>, <a href="/ArsMagica2/spellcrafting/modifiers#duration">Duration</a>, <a href="/ArsMagica2/spellcrafting/modifiers#colour">Colour</a>, <a href="/ArsMagica2/spellcrafting/modifiers#target-non-solid-blocks">Target Non-Solid Blocks</a>, <a href="/ArsMagica2/spellcrafting/modifiers#tether">Tether</a></td></tr></tbody></table>

You have learned to focus your will into an area effect that will persist for a time. With [Tether](/spellcrafting/modifiers#tether), the zone follows you instead of staying where you cast it.

**Crafting Altar ingredients:**

<ul class="am-reagents"><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/tarma_root.png" alt="Tarma Root"/>Tarma Root</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/moonstone.png" alt="Moonstone"/>Moonstone</li><li><img class="am-icon-sm" src="/ArsMagica2/img/icons/sunstone.png" alt="Sunstone"/>Sunstone</li><li>Diamond</li></ul>
