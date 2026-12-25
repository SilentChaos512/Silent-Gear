> **Applies to:** Silent Gear 4 (MC 1.21.1 and later), except where noted.

Parts are used to craft and upgrade gear items. Some parts are required for certain gear items, and some are optional.

_This section was written for Silent Gear 2.8.3 (Minecraft 1.18.x) and has not yet been checked against Silent Gear 4. Check JEI for recipes when in doubt._

## Required Parts

These parts are always required to craft a gear item (assuming the recipes are not changed with data packs).

- **Main**
  - Main parts include tool heads, blades, and armor plates
  - Required by every gear type.
- **Rod**
  - Tool rods crafted by blueprint, or a substitute item like a stick or blaze rod
  - Required by every gear type except armor and elytra
- **Cord** (formerly called Bowstring)
  - Crafted with a blueprint, like all parts. There are no substitute items by default.
  - Required by ranged weapons and fishing rods
- **Fletching**
  - Required by arrows

### Special Cases

These parts are required for specific items, but are optional for others.

- **Binding**
  - Required only by elytra

## Optional Parts (Upgrade Parts)

These are parts that can be added to an existing gear item (one you have already crafted.) Simply craft the part, then craft it with the gear item by placing them together in a crafting grid. Note that coatings can also be applied in a vanilla smithing table without crafting the coating part first.

In versions after 4.5.1 (MC 26.4) and 4.2.7 (MC 1.21.1), you can also add these parts while crafting the gear item. Just put them in the crafting grid with the other parts. For arrows, one upgrade part covers the whole batch, while upgrading finished arrows only affects one arrow at a time.

The purpose of optional parts is to enhance gear items with stat bonuses and new traits.

- **Binding**
  - Can be added to most tools and weapons. Required by elytra.
  - Usually, the stat bonuses are fairly minor
- **Coating**
  - Can be added to most items, excluding elytra.
  - Coatings usually apply very large stat bonuses and useful traits.
  - You can craft a coating item with a blueprint, or just apply the coating material directly with a vanilla smithing table (the recipes are visible in JEI).
  - Completely covers the main part (tool head), replacing its texture.
  - Coatings were introduced because of netherite. A netherite-coated diamond gear pickaxe will have the same stats as a vanilla netherite pickaxe.
- **Grip**
  - Can be added to most tools and weapons.
  - These generally provide very small bonuses, but may be useful in the early game.
- **Lining**
  - Can be added to armor.
- **Tip Upgrade**
  - Can be added to tools and weapons.
  - Applies useful traits and usually some good stat bonuses too.
  - Often increases harvest level. Iron- and Diamond-Tipped pickaxes can be used to skip iron and diamond pickaxes in the early game, saving on resources.
  - Trivia: One of the oldest upgrade parts. Tip upgrades date all the way back to earlier versions of Silent's Gems

- **Jewelry Setting**
  - Can be added to rings, bracelets and necklaces. See [Curios](Curios).
  - Usually adds a single trait.

### Misc upgrades

These upgrade items each add a special ability. Add one to a gear item in a crafting grid, or while crafting the item, like other upgrades. They can be removed with a [mod kit](Mod-Kit).

- **Magnetic Upgrade** - Adds the Magnetic trait (level 5), which pulls nearby items toward you.
- **Red Card** - Lets tools and armor break permanently like vanilla items, instead of becoming a "broken" item that can be repaired. A red card can't be recovered by [salvaging](Salvager).
- **Road Maker Upgrade** - Lets excavators make dirt paths in 3x3 patches.
- **Spoon Upgrade** - Lets pickaxes work as shovels.
- **Wide Plate Upgrade** - Increases the area of hammers and excavators by 1 block in each direction (not stackable).

## Part Types

Updated for Silent Gear 4.1.7 (MC 26.1).

All parts will fall under a particular _part type_. Part types are used to determine what can be used to craft or upgrade gear items.

Like with many other things in Silent Gear, part types can be added by other mods. Part Types _cannot be added by data packs, only mods_.

This is a list of all part types added by Silent Gear. These are used in some JSON files. The Silent Gear part types are part of the `silentgear` namespace, implied if omitted.
* Silent Gear
    * `silentgear:binding` - Only required by elytras, but all tools support bindings as an upgrade
    * `silentgear:cord` (formerly `bowstring`) - Required by ranged weapons (bows, crossbows, slingshot) and fishing rods
    * `silentgear:coating` - Optional upgrade for most items
    * `silentgear:grip` - Optional upgrade for all tools and weapons
    * `silentgear:lining` - Optional upgrade for armor
    * `silentgear:main` - Tool heads, blades, bow limbs, armor body, etc. Every item requires at least a main part.
    * `silentgear:fletching` - Required by arrows
    * `silentgear:setting` - Optional upgrade for curios (jewelry settings). Called `adornment` before Silent Gear 4
    * `silentgear:misc_upgrade` - Special upgrades such as the red card and spoon upgrade
    * `silentgear:rod` - Required by all tools and weapons
    * `silentgear:tip` - Optional upgrade for tools and weapons

### Adding New Part Types

(1.21.x and beyond) Part Types are registered via a registry, `SgRegistries#PART_TYPE`. Simply create a `DeferredRegister<PartType>` as you would to register any other registry object. Refer to `net.silentchaos512.gear.setup.gear.PartTypes` for examples.

## Older versions

### Removed part types

These part types are no longer supported in recent versions

* Silent's Gems
    * `silentgems:gear_soul` - Gear souls
* Super Multi-Drills
    * `supermultidrills:battery` - Drill batteries
    * `supermultidrills:chassis` - Drill chassis
    * `supermultidrills:motor` - Drill motors

### Adding part types before Silent Gear 4

Mods can add additional part types if needed. Simply call `PartType#create` as soon as your mod begins constructing. Be sure to give it a supplier of the compound part item (if applicable). You may also need to create a serializer in some cases.
