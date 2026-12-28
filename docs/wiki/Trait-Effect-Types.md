> **Applies to:** Silent Gear 4 (MC 1.21.1 and later).

Each [trait](Traits) is a JSON file with a list of `effects`. Every effect has a `type`, which decides the rest of its fields. These are the effect types built into Silent Gear. The [Trait List](Trait-List) shows which built-in traits use each one.

Built-in traits are in [data/silentgear/silentgear_traits](https://github.com/SilentChaos512/Silent-Gear/tree/451519dbf6db1b53dea0aefe74600c5d6a58f001/src/generated/resources/data/silentgear/silentgear_traits) and are the best examples. The examples on this page are from the MC 26.x versions. Some values differ on MC 1.21.1, such as attribute and component names, so check the [MC 1.21.1 traits](https://github.com/SilentChaos512/Silent-Gear/tree/0b8f5d2321531ab797f473fc2bf14b31cd174eca/src/generated/resources/data/silentgear/silentgear_traits) for that version.

# List of Effect Types

## `silentgear:attach_data_components`

Applies a custom data component patch to gear items.

- `components` - a map of data component IDs to their values, as in a `/give` item. For example, the Yummy trait makes gear edible with `minecraft:food` and `minecraft:consumable`.

Example, from the Yummy trait:

```json
{
  "type": "silentgear:attach_data_components",
  "components": {
    "minecraft:consumable": {
      "sound": "minecraft:entity.generic.eat"
    },
    "minecraft:food": {
      "can_always_eat": true,
      "nutrition": 10,
      "saturation": 1.0
    },
    "minecraft:use_remainder": {
      "id": "minecraft:stick"
    }
  }
}
```

## `silentgear:attribute`

Gives the gear item additional attribute modifiers.

- `attribute_modifiers` - a map from a key to a list of modifiers. The key is a gear type, optionally with an equipment slot group after a slash (for example `armor/feet`, or `all/any` for every item and slot).
- Each modifier has an `attribute` ID, an `operation` (`add_value`, `add_multiplied_base` or `add_multiplied_total`) and `values`, one per trait level.

Example, from the Bastion trait:

```json
{
  "type": "silentgear:attribute",
  "attribute_modifiers": {
    "all/any": [
      {
        "attribute": "minecraft:armor",
        "operation": "add_value",
        "values": [
          1.0,
          2.0,
          3.0,
          4.0,
          5.0
        ]
      }
    ]
  }
}
```

## `silentgear:block_filler`

Allows tools to replace specific blocks with another block.

- `target` - the block to replace: a `block` or a block `tag`.
- `fill_properties` - `block` to place, `range_x`, `range_y` and `range_z` (blocks in each direction from the target), `facing_plane_only` and `replace_block_entities`.
- `use_properties` - `damage_per_block`, `sneak_mode` (what happens when sneaking: `pass`, `constrain` or `ignore`) and an optional `cooldown` in ticks.
- `sound` - the sound to play.

Example, from the Road Maker trait:

```json
{
  "type": "silentgear:block_filler",
  "fill_properties": {
    "block": "minecraft:dirt_path",
    "facing_plane_only": false,
    "range_x": 1,
    "range_y": 0,
    "range_z": 1,
    "replace_block_entities": false
  },
  "sound": {
    "pitch": 1.0,
    "pitch_deviation": 0.1,
    "sound": "minecraft:block.grass.break",
    "volume": 1.0
  },
  "target": {
    "block": "minecraft:grass_block"
  },
  "use_properties": {
    "damage_per_block": 0.5,
    "sneak_mode": "pass"
  }
}
```

## `silentgear:block_mining_speed`

Changes mining speed on blocks in a given tag.

- `block_tag` - the blocks affected.
- `speed_modifier` - the mining speed change per level, as a fraction (0.2 is +20%).

Example, from the Greedy trait:

```json
{
  "type": "silentgear:block_mining_speed",
  "block_tag": "c:ores",
  "speed_modifier": 0.2
}
```

## `silentgear:block_placer`

Allows tools to create and place a specific block with a durability cost.

- `block` - the block to place.
- `damage_on_use` - durability used per block placed.
- `cooldown` - ticks before it can be used again.
- `sound` - optional sound to play.

Example, from the Terminus trait:

```json
{
  "type": "silentgear:block_placer",
  "block": "minecraft:stone",
  "cooldown": 0,
  "damage_on_use": 3,
  "sound": {
    "pitch": 1.0,
    "pitch_deviation": 0.2,
    "sound": "minecraft:block.stone.place",
    "volume": 1.0
  }
}
```

## `silentgear:bonus_drops`

Multiplies drops for given items.

- `base_chance` - chance per level to drop more.
- `bonus_multiplier` - how much more, as a fraction.
- `ingredient` - which drops are affected.
- `matched_items_text_for_wiki` - optional, describes the matched items for the [Trait List](Trait-List).

Example, from the Imperial trait:

```json
{
  "type": "silentgear:bonus_drops",
  "base_chance": 0.15,
  "bonus_multiplier": 0.5,
  "ingredient": "#silentgear:imperial_drops",
  "matched_items_text_for_wiki": "gems"
}
```

## `silentgear:cancel_effects`

Cancels certain effects applied to the player.

- `cleared_effects` - a list of mob effect IDs to remove from the wearer.

Example, from the Cure Poison trait:

```json
{
  "type": "silentgear:cancel_effects",
  "cleared_effects": [
    "minecraft:poison"
  ]
}
```

## `silentgear:durability`

Adds a chance of either canceling durability loss or losing extra durability.

- `activation_chance` - chance per level for the effect to happen when the item takes damage.
- `effect_scale` - durability added to the damage taken: positive values make the item lose extra durability (like Brittle), negative values cancel some (like Sturdy).

Example, from the Brittle trait:

```json
{
  "type": "silentgear:durability",
  "activation_chance": 0.1,
  "effect_scale": 1
}
```

## `silentgear:enchantment`

Adds enchantments to an item without conflicting with traditional enchantments.

- `enchantments` - a map from enchantment ID to a list of enchantment levels, one per trait level. These don't conflict with normal enchantments.

Example, from the Silky trait:

```json
{
  "type": "silentgear:enchantment",
  "enchantments": {
    "minecraft:silk_touch": [
      1
    ]
  }
}
```

## `silentgear:extra_damage`

Deals extra damage when attacking certain types of mobs.

- `bonus_damage_per_level` - extra damage per trait level.
- `affected_type` - which mobs: `all`, `tagged`, `high_health` (more than 21 max health), `fire_immune` or `aquatic`.
- `affected_entities_tag` - the entity tag, when `affected_type` is `tagged`.

Example, from the Aquatic trait:

```json
{
  "type": "silentgear:extra_damage",
  "affected_type": "aquatic",
  "bonus_damage_per_level": 2.0
}
```

## `silentgear:fireproof`

Prevents items from being destroyed when dropped in fire or lava.

- No fields. The item can't be destroyed by fire or lava.

## `silentgear:ignite_target`

Sets attacked entities on fire. _Added in Silent Gear 4.5.4 for Minecraft 26.4._

- `seconds_per_level` - how long the target burns, in seconds per trait level.

Example, from the Incendiary trait:

```json
{
  "type": "silentgear:ignite_target",
  "seconds_per_level": 4.0
}
```

## `silentgear:item_magnet`

Attracts certain items to the player.

- `pull_strength` - how strongly items are pulled.
- `effect_range` - range in blocks (higher trait levels add more).
- `affected_items` - optional ingredient; leave it out to pull all items.
- `affected_items_text_for_wiki` - describes the affected items for the [Trait List](Trait-List).

Example, from the Magnetic trait:

```json
{
  "type": "silentgear:item_magnet",
  "affected_items_text_for_wiki": "all items",
  "effect_range": 3.0,
  "pull_strength": 0.06
}
```

## `silentgear:negate_damage`

Armor reduces damage taken from certain sources.

- `damage_type_tag` - the damage types reduced.
- `negated_damage_scale` - reduction per level per armor piece, as a fraction.

Example, from the Heat Resistant trait:

```json
{
  "type": "silentgear:negate_damage",
  "damage_type_tag": "minecraft:is_fire",
  "negated_damage_scale": 0.04
}
```

## `silentgear:number_property_modifier`

Applies modifiers to numerical properties, usually scaled by durability lost.

- `property_modifiers` - a map from [property](Properties) ID to a modifier.
- Each modifier has `base_multiplier` (per trait level), `multiply_damage_ratio` (scale by how damaged the item is) and `multiply_original_value` (scale by the property's own value).

Example, from the Soft trait:

```json
{
  "type": "silentgear:number_property_modifier",
  "property_modifiers": {
    "silentgear:harvest_speed": {
      "base_multiplier": -0.15,
      "multiply_damage_ratio": true,
      "multiply_original_value": true
    }
  }
}
```

## `silentgear:oxidation`

Gradually changes items that go unused in the player's inventory. Not available on MC 1.21.1.

- `counter_times_per_stage` - how many seconds the item must go unused in an inventory for each stage, one entry per stage. Gear with a coating doesn't oxidize.
- `next_oxidation_trait` - optional trait that replaces this one after its last stage.

Example, from the Oxidized trait:

```json
{
  "type": "silentgear:oxidation",
  "counter_times_per_stage": [
    600,
    600,
    600
  ]
}
```

## `silentgear:self_repair`

Items randomly repair themselves over time.

- `activation_chance` - chance per level, each second, to repair.
- `repair_amount` - durability restored per level; negative values damage the item instead. Only works when equipped or in a player's inventory.

Example, from the Stellar trait:

```json
{
  "type": "silentgear:self_repair",
  "activation_chance": 0.02,
  "repair_amount": 1
}
```

## `silentgear:synergy_multiplier`

Raises or lowers the synergy of compound materials.

- `multiplier` - synergy added per level (negative lowers it).
- `range_min`, `range_max` - optional; only apply when synergy is within this range. See [Synergy](Synergy).

Example, from the Crude trait:

```json
{
  "type": "silentgear:synergy_multiplier",
  "multiplier": -0.04
}
```

## `silentgear:target_effect`

Applies potion effects to an attacked entity.

- `effects_by_level` - a map from gear type to a map from trait level to a list of mob effects, in the vanilla format (`id`, `duration` in ticks, and optional `amplifier` and `show_icon`).

## `silentgear:wielder_effect`

Applies potion effects to the entity equipped with the item.

- `potion_effects` - a map from gear type to a list of effects.
- Each has an `effect` ID, a `duration` in ticks, `levels` (the effect level for each step) and a `type`: `trait_level`, `piece_count` (armor pieces worn) or `full_set_only`.

Example, from the Aquatic trait:

```json
{
  "type": "silentgear:wielder_effect",
  "potion_effects": {
    "silentgear:armor": [
      {
        "type": "full_set_only",
        "duration": 38,
        "effect": "minecraft:water_breathing",
        "levels": [
          1
        ]
      }
    ]
  }
}
```

## `silentgear:wind_blast`

Creates an explosion similar to a wind charge on attack.

- No fields. Creates an explosion like a wind charge on attack.
