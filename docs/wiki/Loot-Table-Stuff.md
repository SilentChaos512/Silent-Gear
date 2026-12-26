> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). Older formats are under [Older versions](#older-versions).

Silent Gear adds a loot condition and a loot function you can use in loot tables. For example, you can change the drops of a block if the tool being used has a certain trait, or put gear with specific parts in a chest.

## Important Note

Loot tables can load before materials, parts and traits. This means Silent Gear can't warn you if a material, part or trait ID you entered doesn't exist. Double-check your IDs.

## Where to Find IDs?

* Materials
    * The `/sgear mats list` or `/sgear mats dump` commands (see [Commands](Commands))
    * Type `#material` in the JEI search box
* Parts
    * The `/sgear parts list` command
* Traits
    * The `/sgear traits list` and `/sgear traits dump_md` commands
    * The [Trait List](Trait-List)

# Conditions

## `silentgear:has_trait`

Checks if the tool being used has a particular trait, and optionally its level. Evaluates to false if the trait doesn't exist.

### Format

* `trait` - The trait ID
* `level` - The level to match: a number for one exact level, or an object for a range:
    * `min` - The smallest level to match (defaults to 1)
    * `max` - The highest level to match (defaults to no limit)

To match any level, use `"level": {}`.

### Example

```json
{
    "condition": "silentgear:has_trait",
    "trait": "silentgear:magmatic",
    "level": 1
}
```

# Functions

## `silentgear:set_parts`

Sets the parts of a gear item, including the materials of each part and modifiers such as grade and starcharged. Use it on a Silent Gear item in a loot table, such as a chest. Remember that grades only apply to materials on main parts.

### Format

* `parts` (list) - The parts of the item.
  * `part` - The part ID. If the part doesn't exist, it is ignored.
  * `item` - The part item, in the same format as a `/give` item: an `id`, plus `components` with the part's materials in `silentgear:material_list`.
    * Each material has a `material` ID and an optional list of `modifiers`. Each modifier has a `type` (`silentgear:grade` with a `grade`, or `silentgear:starcharged` with a `level`).

### Example

A hammer with an S-grade, starcharged diamond and emerald head, blaze gold rod, redstone tip and netherite coating:

```json
{
  "function": "silentgear:set_parts",
  "parts": [
    {
      "part": "silentgear:hammer_head",
      "item": {
        "id": "silentgear:hammer_head",
        "components": {
          "silentgear:material_list": [
            { "material": "silentgear:diamond", "modifiers": [ { "type": "silentgear:grade", "grade": "S" }, { "type": "silentgear:starcharged", "level": 1 } ] },
            { "material": "silentgear:diamond", "modifiers": [ { "type": "silentgear:grade", "grade": "S" }, { "type": "silentgear:starcharged", "level": 1 } ] },
            { "material": "silentgear:diamond", "modifiers": [ { "type": "silentgear:grade", "grade": "S" }, { "type": "silentgear:starcharged", "level": 1 } ] },
            { "material": "silentgear:diamond", "modifiers": [ { "type": "silentgear:grade", "grade": "S" }, { "type": "silentgear:starcharged", "level": 1 } ] },
            { "material": "silentgear:emerald", "modifiers": [ { "type": "silentgear:grade", "grade": "S" }, { "type": "silentgear:starcharged", "level": 1 } ] },
            { "material": "silentgear:emerald", "modifiers": [ { "type": "silentgear:grade", "grade": "S" }, { "type": "silentgear:starcharged", "level": 1 } ] }
          ]
        }
      }
    },
    {
      "part": "silentgear:rod",
      "item": { "id": "silentgear:rod", "components": { "silentgear:material_list": [ { "material": "silentgear:blaze_gold" } ] } }
    },
    {
      "part": "silentgear:tip",
      "item": { "id": "silentgear:tip", "components": { "silentgear:material_list": [ { "material": "silentgear:redstone" } ] } }
    },
    {
      "part": "silentgear:coating",
      "item": { "id": "silentgear:coating", "components": { "silentgear:material_list": [ { "material": "silentgear:netherite" } ] } }
    }
  ]
}
```

The [conversion recipes](https://github.com/SilentChaos512/Silent-Gear/tree/451519dbf6db1b53dea0aefe74600c5d6a58f001/src/generated/resources/data/silentgear/recipe/gear/convert) use the same part format, if you want more examples.

# Older versions

## `select_tier` (removed)

Before Silent Gear 4, the `silentgear:select_tier` function randomized a gear item's parts, with main parts of a given tier (`"tier": 3`, default 2). Material tiers no longer exist, so this function was removed.

## `set_parts` in Silent Gear 3

From 3.2.0 (MC 1.19.2) until Silent Gear 4, each part listed `part`, `item` (the item ID as a string) and `materials` (a list of material IDs, or objects with `material` and `modifiers`) directly, instead of an item with components:

```json
{
  "part": "silentgear:rod",
  "item": "silentgear:rod",
  "materials": [ "silentgear:blaze_gold" ]
}
```

## `has_trait` level

In older versions, `level` could be left out to match level 1 and higher. In Silent Gear 4, `level` is required.
