> **Applies to:** Silent Gear 4 (MC 1.21.1 and later).

The salvager breaks items down into the parts and materials they were made from. Use it on old gear you no longer need, or on vanilla tools and armor to get some of their materials back.

It needs crimson iron and a piston to craft; check JEI for the recipe. No fuel is needed.

## How it works

Put an item in the input slot. After 10 seconds, the salvager breaks it down into its 18 output slots. Output stacks with matching items, and the salvager waits if there isn't enough room instead of destroying anything. Hoppers can insert and extract items.

What it can salvage:

- **Silent Gear gear** gives back its parts. Parts can then be salvaged again into their materials.
- **Silent Gear parts** give back the materials used to craft them. Rods can't be salvaged into materials.
- **Vanilla tools, armor and some other items** (bows, crossbows, shears, fishing rods, compasses, clocks, horse armor, saddles, minecarts and minecarts with chests) give back some of their crafting materials. JEI lists every salvaging recipe.

Materials with `can_salvage` set to `false` in their material file are never returned. For example, a [Red Card](Parts#misc-upgrades) is used up instead of coming back.

## Losses

Some items are lost, depending on how damaged the input is. An undamaged item loses nothing by default, and a completely worn-out item loses about half. Each item in the result is checked separately, so results vary.

## Config options

These are in the `salvager` section of `silentgear-common.toml`:

| Option | Default | What it does |
| --- | --- | --- |
| `part_loss_rate.min` | 0.0 | Chance of losing each item when the input is undamaged (0 = no loss, 1 = complete loss) |
| `part_loss_rate.max` | 0.5 | Chance of losing each item when the input is fully damaged |
| `break_down_parts_with_gear` | false | Break gear straight down into materials instead of returning its parts |

## For pack makers

Salvaging recipes use the `silentgear:salvaging` recipe type: an `ingredient` and a list of `results`. See the built-in ones in [data/silentgear/recipe/salvaging](https://github.com/SilentChaos512/Silent-Gear/tree/85ace2ceb391f75a06650e31c178bb3af98576bc/src/generated/resources/data/silentgear/recipe/salvaging).
