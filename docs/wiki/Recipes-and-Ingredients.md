> **Not yet reviewed for Silent Gear 4.** Last updated August 2020; some details may be out of date.

Silent Gear expands the crafting system a bit with some new ingredient and recipe types.

# Ingredient Types

This is an incomplete list of available ingredients. I have included only the ones that are useful for data packs.

## Blueprints - `silentgear:blueprint`

Matches a blueprint, template, or a blueprint book with a matching blueprint selected. There are also tags for blueprints/templates, but they will not match blueprint books. This ingredient requires either a [part type](https://github.com/SilentChaos512/Silent-Gear/wiki/Part-Types) (for part blueprints), or a [gear type](https://github.com/SilentChaos512/Silent-Gear/wiki/Gear-Types) (for gear blueprints).

Note that part types are namespaced and gear types are not. If you omit the namespace, it will assume it's `silentgear`.

```json
{
  "type": "silentgear:blueprint",
  "part_type": "silentgear:rod"
}
```

```json
{
  "type": "silentgear:blueprint",
  "gear_type": "pickaxe"
}
```

## Material - `silentgear:material`

Matches a material that supports a given [part type](https://github.com/SilentChaos512/Silent-Gear/wiki/Part-Types) and [gear type](https://github.com/SilentChaos512/Silent-Gear/wiki/Gear-Types). Gear type is optional and defaults to "tool", which matches everything but armor.

Material that supports part type "main" for tools (everything but armor):

```json
{
  "type": "silentgear:material",
  "part_type": "silentgear:main"
}
```

Material that supports armor:

```json
{
  "type": "silentgear:material",
  "part_type": "silentgear:main",
  "gear_type": "armor"
}
```

## Part Type - `silentgear:part_type`

Matches any item that corresponds to a part of the given type. You will find these in the recipes that create gear items. Using this ingredient type, you can modify recipes to require parts of any type. A list of part types can be found [here](https://github.com/SilentChaos512/Silent-Gear/wiki/Part-Types).

Note that if that namespace is omitted, it defaults to `silentgear` instead of `minecraft`.

```json
{
  "type": "silentgear:part_type",
  "part_type": "silentgear:rod"
}
```

## Exclusion - `silentgear:exclusion`

Exclusion ingredients are used to match a tag, but excluding given items. This is useful for materials with child materials, like wood.

_This ingredient may move to Silent Lib sometime in the future._

```json
{
  "type": "silentgear:exclusion",
  "value": {
    "tag": "minecraft:planks"
  },
  "exclusions": [
    "minecraft:acacia_planks",
    "minecraft:birch_planks",
    "minecraft:dark_oak_planks",
    "minecraft:jungle_planks",
    "minecraft:oak_planks",
    "minecraft:spruce_planks",
    "silentgear:netherwood_planks",
    "minecraft:crimson_planks",
    "minecraft:warped_planks"
  ]
}
```

# Recipe Types

## Shapeless Gear Crafting - `silentgear:gear_crafting`

The recipe type used by most built-in gear recipes. The format is identical to vanilla shapeless recipes. Should be used with `silentgear:part_type` and `silentgear:material` ingredients, but other ingredient types can be used in addition to that.

Examples can be found [here](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/recipes/gear)

## Shaped Gear Crafting - `silentgear:shaped_gear_crafting`

The recipe type used by rough tool recipes, but could be used for normal gear recipes if you want to do so. The format is identical to vanilla shaped recipes. Should be used with `silentgear:material` ingredients, but other ingredient types can be used in addition to that.

Examples can be found [here](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/recipes/gear/rough)
