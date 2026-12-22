> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). For older versions, see [Legacy: Commands (SG1–2)](Legacy-Commands-(SG1-2)).

All Silent Gear commands start with `/sgear`. Run `/sgear help` in game for a summary, or `/sgear <command> help` for the details of one command.

Anyone can use the `mats`, `parts` and `traits` commands. The others need operator permissions (permission level 2), and most of them act on the item in your main hand.

## Summary

| Command | Who can use it | What it does |
| --- | --- | --- |
| `/sgear mats list \| describe \| dump` | Everyone | List, describe or export materials |
| `/sgear parts list \| describe \| dump` | Everyone | List, describe or export parts |
| `/sgear traits list \| describe \| dump_md` | Everyone | List, describe or export traits |
| `/sgear grade list \| set` | Operators | List grades, or set the grade of the held material |
| `/sgear starcharged list \| set` | Operators | List starcharged levels, or set the level on the held material |
| `/sgear damage <amount> \| max` | Operators | Set damage on the held gear |
| `/sgear properties info \| recalculate` | Operators | Show where a gear item's properties come from, or recalculate them |
| `/sgear random <players> <item> [tier]` | Operators | Give random gear to players |

## Materials

- **`/sgear mats list`** lists the IDs of all loaded materials.
- **`/sgear mats describe <materialID>`** shows one material: its ID, parent material, type, categories, the part types it can be used for, and its traits for each part type.
- **`/sgear mats dump [includeChildren]`** writes every material to `output/silentgear/material_export.tsv` in your game folder. The file opens in any spreadsheet program, and the path in chat can be clicked to open it. If `includeChildren` is `false`, child materials (such as most wood and wool variants) are left out. It defaults to `true`.

## Parts

- **`/sgear parts list`** lists the IDs of all loaded parts.
- **`/sgear parts describe <partID>`** shows one part: its ID, part type, gear type, whether it is visible, its materials and its traits.
- **`/sgear parts dump`** writes every part to `output/silentgear/part_export.tsv`.

## Traits

- **`/sgear traits list`** lists the IDs of all loaded traits.
- **`/sgear traits describe <traitID>`** shows one trait and describes its effects.
- **`/sgear traits dump_md`** writes every trait, with its effects and materials, to `output/silentgear/traits_list.md`. The [Trait List](Trait-List) page is generated from the mod's data files instead; use this command to list traits from other mods and data packs too.

## Grades

- **`/sgear grade list`** lists the grades: NONE, E, D, C, B, A, S, SS, SSS and MAX.
- **`/sgear grade set <grade>`** sets the grade of the material in your main hand. `NONE` removes the grade. See [Grades](Grades).

## Starcharged

- **`/sgear starcharged list`** lists the starcharged levels, from 0 to the number of [Starlight Charger](Starlight-Charger) tiers.
- **`/sgear starcharged set <level>`** sets the starcharged level of the material in your main hand.

## Damage

- **`/sgear damage <amount>`** sets the damage of the item in your main hand to `amount`, between 0 and its maximum.
- **`/sgear damage max`** sets it to its maximum damage. Silent Gear items are left with 1 durability.

This works on any item that can be damaged, not only Silent Gear items. Silent Gear items recalculate their properties afterwards, so traits that depend on durability update at once.

## Properties

- **`/sgear properties info [player]`** lists each property of the gear in the player's main hand (yours if no player is given), with the modifiers from each part that add up to its value.
- **`/sgear properties recalculate <players>`** recalculates the properties of all gear in the players' inventories, for example if an item shows outdated values.

## Random gear

- **`/sgear random <players> <item> [tier]`** gives each player a gear item of type `item` with random parts, for example `/sgear random @p silentgear:pickaxe`. The `tier` argument is accepted, but does not change the result in current versions.

## Old command names

Each command can also be run by its older name.

| Old name | Same as |
| --- | --- |
| `/sgear_mats` | `/sgear mats` |
| `/sgear_parts` | `/sgear parts` |
| `/sgear_traits` | `/sgear traits` |
| `/sgear_grade` | `/sgear grade` |
| `/sgear_starcharged` | `/sgear starcharged` |
| `/set_damage` | `/sgear damage` |
| `/sgear_properties` | `/sgear properties` |
| `/sgear_random_gear` | `/sgear random` |
