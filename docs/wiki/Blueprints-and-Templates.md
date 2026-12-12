> **Not yet reviewed for Silent Gear 4.** Sections last updated between February 2019 and November 2022; some details may be out of date.

A blueprint is used to craft gear items. Most [gear type](Gear-Types)s and [part type](Parts#part-types)s have an associated blueprint.

## Templates

The difference between a blueprint and a template is simple: **templates can only be used once**. A template is consumed when used in a recipe. A blueprint lasts forever.

Otherwise, blueprints and templates are completely interchangeable. The rest of the page discusses blueprints, but the same information applies to templates as well.

## What Do They Craft?

Blueprints are always used to craft **gear parts**. Some recipes may allow you to skip a step and craft the full item in one go. Use JEI to check recipes (check the "Gear Crafting" tab, not the vanilla crafting tab!)

**Please install JEI!**

There are blueprints not just for main parts like tool heads and sword blades, but other parts such as rods, grips, tip upgrades, and more.

## Why Do Blueprints Exist?

Blueprints are a lot more necessary than you may expect...

One of the primary reasons is to _prevent recipe conflicts_. If gear items were crafted in the same way as vanilla items, the recipes would conflict with other mods and vanilla, potentially making some items unobtainable. Handling rods that way would also be tricky.

Second, it allows gear recipes to be shapeless. There is no need to remember a pattern. Just grab the blueprint and the right number of materials, and you are done.

Blueprints are also a convenient way to only mod pack developers a way to control when certain gear items become available. The blueprint is the key to crafting items of a given type, so changing its recipe can lock out crafting the gear item until certain items have been obtained, or the blueprint is found in a loot chest (or whatever route the mod pack developer chooses to go...)

And if you think storing all the extra items you use only for crafting is a pain, check out the [blueprint book](#blueprint-book). You're welcome.

## Blueprint Package

The blueprint package is an item which is consumed when used and gives the player items from a loot table. It is given to players when they first join a world, unless disabled in the config. By default, this gives the player a **pickaxe, shovel, and axe blueprint, as well as a random sword blueprint**. You can change this by modifying the loot table. It is not restricted to just blueprints and templates, you can make it give the player whatever you like.

### Loot Table

The default loot table is located at `data/silentgear/loot_tables/starter_blueprints.json`.

#### Customize Individual Items

You can also change the loot table on a specific blueprint package item by setting it in NBT, creating custom blueprint packages. Create a compound tag named `silentlib.LootContainer`, then a string tag inside that named `LootTable`. You probably do not want to do this, but it is an option.

Example using `give` command:

`/give @p silentgear:blueprint_package{"silentlib.LootContainer": {"LootTable": "namespace:loot_table_name"}}`

The default loot table would be `silentgear:starter_blueprints` for the LootTable tag.

#### Additional Info

When advanced tooltip info is enabled (F3 + H), the loot table is listed in the tooltip.

## Blueprint Book

The blueprint book can store blueprints, but not templates. A single blueprint from the book can be selected and used for crafting. Simply select the blueprint, then put the book in the crafting grid in place of the blueprint.

_If you modified recipes before blueprint books were added, you will need to update your data pack!_

### How to Open

Hold the blueprint book in either hand and use it (right-click). This will open a GUI which lets you add or remove blueprints from the book. It can only store blueprints, not templates.

### Selecting Blueprints

There are two ways to select a blueprint, using the GUI or using the **cycle keys**

#### Cycle Keys

**Hover over the blueprint book** in any inventory and **use the cycle back/next keys** to cycle through the stored blueprints in order. It will skip any empty slots. The cycle keys are Z and C by default (you can customize these keybindings to your liking).

#### In the GUI

Open the blueprint book (right-click), then Ctrl+click the blueprint to select (while holding the Ctrl key, left-click on blueprint to select).
