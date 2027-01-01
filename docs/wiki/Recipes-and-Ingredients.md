> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). Older ingredient and recipe types are under [Older versions](#older-versions).

Silent Gear adds some ingredient and recipe types for data packs. The built-in recipes in [data/silentgear/recipe](https://github.com/SilentChaos512/Silent-Gear/tree/451519dbf6db1b53dea0aefe74600c5d6a58f001/src/generated/resources/data/silentgear/recipe) are the best examples of each.

# Ingredient Types

Custom ingredients use NeoForge's `neoforge:ingredient_type` field.

**On MC 1.21.1**, the format is different from the examples on this page:

- Custom ingredients use `type` instead of `neoforge:ingredient_type`.
- Plain items and tags are objects: `{ "item": "silentgear:saw_blade" }` instead of `"silentgear:saw_blade"`, and `{ "tag": "c:ingots/iron" }` instead of `"#c:ingots/iron"`.

For example, the saw recipe on MC 1.21.1:

```json
{
  "type": "silentgear:gear_crafting",
  "category": "equipment",
  "ingredients": [
    { "item": "silentgear:saw_blade" },
    { "type": "silentgear:part_type", "part_type": "silentgear:rod" }
  ],
  "result": { "id": "silentgear:saw" }
}
```

The [MC 1.21.1 recipes](https://github.com/SilentChaos512/Silent-Gear/tree/0b8f5d2321531ab797f473fc2bf14b31cd174eca/src/generated/resources/data/silentgear/recipe) have more examples.

## Blueprint - `silentgear:blueprint`

Matches a blueprint, template, or a blueprint book with a matching blueprint selected. There are also tags for blueprints and templates, but they will not match blueprint books. Takes a [part type](Parts#part-types) and a [gear type](Gear-Types); part blueprints use gear type `silentgear:none`.

```json
{
  "neoforge:ingredient_type": "silentgear:blueprint",
  "part_type": "silentgear:grip",
  "gear_type": "silentgear:none"
}
```

## Material - `silentgear:material`

Matches a material that can be used for a given part type, and optionally a gear type.

| Field | Required | What it does |
| --- | --- | --- |
| `part_type` | Yes | The part type the material must support, such as `silentgear:main` |
| `gear_type` | No | The gear type it must support, such as `silentgear:tool` or `silentgear:armor` |
| `material` | No | Only this material |
| `categories` | No | Only materials in at least one of these categories (such as `metal`) |
| `not_categories` | No | Exclude materials in these categories |
| `min_grade`, `max_grade` | No | Limit the [grade](Grades) of the material |

```json
{
  "neoforge:ingredient_type": "silentgear:material",
  "part_type": "silentgear:main",
  "gear_type": "silentgear:tool"
}
```

## Part Type - `silentgear:part_type`

Matches any part of the given type. Built-in gear recipes use it for rods and other non-main parts. See [Part Types](Parts#part-types).

```json
{
  "neoforge:ingredient_type": "silentgear:part_type",
  "part_type": "silentgear:rod"
}
```

## Gear Type - `silentgear:gear_type`

Matches any Silent Gear item of the given gear type (or a type that inherits from it).

```json
{
  "neoforge:ingredient_type": "silentgear:gear_type",
  "gear_type": "silentgear:pickaxe"
}
```

## Custom Compound - `silentgear:custom_compound`

Matches a custom compound item (such as dimerald or high carbon steel) made from one specific material. Takes the `item` and the `material`.

## Optional Tag - `silentgear:optional_tag`

Added in 4.3.1 (MC 26.2), so not available on MC 1.21.1. Matches a tag, but doesn't cause an error if the tag doesn't exist. Use it for tags from other mods. Takes a `tag`. See [Materials](Materials#tags-that-might-not-exist).

# Recipe Types

## Gear crafting - `silentgear:gear_crafting`

Crafts a gear item from its parts. The format is the same as vanilla shapeless recipes:

```json
{
  "type": "silentgear:gear_crafting",
  "category": "equipment",
  "ingredients": [
    "silentgear:saw_blade",
    { "neoforge:ingredient_type": "silentgear:part_type", "part_type": "silentgear:rod" }
  ],
  "result": { "id": "silentgear:saw" }
}
```

## Part crafting - `silentgear:compound_part`

Crafts a part from a blueprint and materials. The result keeps the materials used. Also shapeless:

```json
{
  "type": "silentgear:compound_part",
  "ingredients": [
    { "neoforge:ingredient_type": "silentgear:blueprint", "part_type": "silentgear:grip", "gear_type": "silentgear:none" },
    { "neoforge:ingredient_type": "silentgear:material", "part_type": "silentgear:grip", "gear_type": "silentgear:tool" }
  ],
  "result": { "id": "silentgear:grip" }
}
```

## Conversion - `silentgear:conversion`

Turns a non-Silent Gear item into a Silent Gear one with set parts. The built-in ones convert vanilla tools and armor, for example a golden shovel into a Silent Gear shovel with a gold head and wooden rod. See [data/silentgear/recipe/gear/convert](https://github.com/SilentChaos512/Silent-Gear/tree/451519dbf6db1b53dea0aefe74600c5d6a58f001/src/generated/resources/data/silentgear/recipe/gear/convert).

## Smithing - `silentgear:smithing/coating` and `silentgear:smithing/upgrade`

Smithing table recipes that add a coating or an upgrade part to an existing gear item. Each takes the `gear` item, an `addition` ingredient and, for coatings, a `template`. On MC 1.21.1, upgrades also need a `template` (the built-in recipes use a stick), and `gear` is an object, such as `{ "id": "silentgear:saw" }`. See [Blueprints and Templates](Blueprints-and-Templates#coating-smithing-template).

## Tool action - `silentgear:tool_action`

Uses a tool on an item to make something, costing the tool some durability. The built-in ones crush ingots into dust with a hammer:

```json
{
  "type": "silentgear:tool_action",
  "tool": "#c:tools/hammer",
  "damage_to_tool": 1,
  "ingredient": "#c:ingots/tyrian_steel",
  "result": { "id": "silentgear:tyrian_steel_dust" },
  "sound": {
    "sound": "silentgear:block.silentgear.stone_anvil.hammer",
    "volume": 1.0,
    "pitch": 1.0,
    "pitch_deviation": 0.1
  }
}
```

All of these fields are required.

## Machine recipes

| Type | Machine | Page |
| --- | --- | --- |
| `silentgear:alloy_making/metal`, `/gem`, `/fabric`, `/crude`, `/super` | Alloy forge, recrystallizer, refabricator, crude mixer, super mixer | [Compound Materials](Compound-Materials#for-pack-makers) |
| `silentgear:pressing/material` | Metal press | [Metal Press](Metal-Press) |
| `silentgear:salvaging`, `silentgear:salvaging/gear` | Salvager | [Salvager](Salvager#for-pack-makers) |

## Special recipes

These have no options; each exists once so the feature works in a crafting grid. Removing one turns its feature off.

| Type | Feature |
| --- | --- |
| `silentgear:dipping` | Dipping gear in potions ([Gear Classes](Gear-Classes#dipping)). Added after 4.5.3 (MC 26.4) |
| `silentgear:quick_repair` | Repairing gear with a repair kit ([Repairing Gear](Repairing-Gear)) |
| `silentgear:fill_repair_kit` | Filling a repair kit |
| `silentgear:quick_paint` | Painting with paint or dyes ([Paint Mixer and Paint](Paint-Mixer-and-Paint)) |
| `silentgear:mod_kit_remove_part`, `silentgear:mod_kit_paint_part`, `silentgear:mod_kit_remove_paint` | [Mod Kit](Mod-Kit) actions (`mod_kit_remove_paint` is not on MC 1.21.1) |
| `silentgear:swap_gear_part` | Adding a part to gear, or replacing one, by crafting them together (such as adding a tip upgrade) |

# Older versions

> From Silent Gear 2–3 (last updated August 2020).

- Ingredients used the `type` field, as on MC 1.21.1, and gear types in ingredients had no namespace (`"gear_type": "pickaxe"`).
- **`silentgear:exclusion`** matched a tag but excluded listed items. It no longer exists; use a plain list of items or a NeoForge ingredient instead.
- **`silentgear:shaped_gear_crafting`** was used by rough tool recipes. Gear crafting is now shapeless only.
- Gear recipes were in `data/silentgear/recipes/gear` (now `recipe`), for example on the [1.16.x branch](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/recipes/gear).
