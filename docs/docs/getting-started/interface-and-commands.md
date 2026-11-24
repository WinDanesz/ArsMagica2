---
title: "Interface, Keys & Commands"
sidebar_position: 3
description: "The Ars Magica HUD, default key bindings and every command."
---

## The HUD

Once you have the Arcane Compendium, the Ars Magica HUD shows:

- **Mana** (blue) and **burnout** (red), as bars or orbs,
- your **magic level** and magic XP,
- your **affinity** chart,
- your active contingency, and the durability of Ars Magica armor.

Type `/amuicfg` to open a drag-and-drop editor for the HUD. Move elements where you want them, toggle numeric values or the orb style, then press **Esc** to save. The positions are stored in the `guis` section of `am2.cfg`.

Press **O** in your inventory to show or hide your mana there (`DisplayManaInInventory` in the config).

## Key bindings

All of these can be changed in **Options → Controls → Ars Magica 2**.

| Default key | Action |
|---|---|
| **C** | Cycle the spell's shape group |
| **Z** / **X** | Previous / next spell in a [Spell Book](/items/tools-and-equipment#spell-book) (or sneak + mouse wheel) |
| **V** | Cast the spell in your charm slot (Baubles) |
| **I** | Toggle Frozen Footsteps (ice bridge), [Ice affinity](/affinities/ice) |
| **N** | Relocation (ender teleport), [Ender affinity](/affinities/ender) |
| **L** | Toggle Dark Vision, [Ender affinity](/affinities/ender) |
| **K** | Toggle wall climbing, [Nature affinity](/affinities/nature) |
| **G** | Toggle Tailwind, [Air affinity](/affinities/air) |

## Commands

| Command | Permission | What it does |
|---|---|---|
| `/amuicfg` | everyone | Opens the HUD layout editor (client side). |
| `/am magiclevel <level> [target]` | operator | Sets the magic level (and mana) of you or a target. `/am2` works too. |
| `/am setmana <amount> [target]` | operator | Sets current mana, capped at the maximum. |
| `/am infusexp <amount>` | operator | Adds infused XP to the armor piece in your main hand (for [imbuements](/mechanics/armor-and-imbuements)). |
| `/am unlockcompendium <all\|entryId> [player]` | operator | Unlocks Arcane Compendium entries. |
| `/am respec [player]` | operator | Returns all spent Occulus skill points and unlearns the skills. |
| `/am forcesync` | operator | Re-sends your mana, affinity, skill and compendium data to the client. |
| `/am updatespells` | operator | Updates the spell items in your inventory to the current spell format. |
| `/respec [player]` | operator | Same as `/am respec`; aliases `/amrespec` and `/am2respec`. |
