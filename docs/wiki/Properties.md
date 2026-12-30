> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). Silent Gear 2–3 called these "stats"; see [Legacy: Stats (SG2)](Legacy-Stats-(SG2)).

Properties are the numbers and values that make each gear item different: durability, harvest speed, attack damage, armor, and so on. Every part of a gear item adds to its properties, depending on the part's materials. A material's or part's tooltip shows what it adds.

Most of this page is for pack makers creating materials, but the list below is worth a skim for anyone.

## How properties are combined

Each material gives modifiers for the part types it can be used in, listed under `properties` in its JSON file. When a gear item is crafted, the modifiers from all its parts are combined into one value per property. Most number properties take the **average** of the main parts' values, and upgrade parts usually **add** to or **multiply** that result.

Two things can raise the result further:

- **[Grades](Grades)** multiply some properties of a graded main material.
- **[Synergy](Synergy)** raises or lowers some properties when materials are mixed.

The list below says which properties each of these affects. To see exactly where a value comes from, an operator can hold the gear and run `/sgear properties info` (see [Commands](Commands)).

Gear recalculates its properties when it is crafted or changed. `/sgear properties recalculate <players>` forces a recalculation.

## Properties for a single gear type

A modifier can apply to only one gear type by adding the type after a slash. For example, diamond gives `"attack_speed": 0.0` to most gear but `"attack_speed/hoe": 1.0` to hoes, and different `armor` values to each armor piece (`armor/helmet`, `armor/chestplate`, ...). See [Materials](Materials) for the full file format and [Gear Types](Gear-Types) for the type names.

## List of properties

IDs are in the `silentgear` namespace. "Grades" and "Synergy" say whether those affect the property. Limits are listed only where they matter.

### General

| Property | ID | Grades | Synergy | What it does |
| --- | --- | --- | --- | --- |
| Durability | `durability` | Yes | Yes | Maximum durability of tools and weapons (not armor) |
| Armor Durability | `armor_durability` | Yes | Yes | Durability multiplier for armor. Each armor piece multiplies it by its own base value, as in vanilla (iron is 15, diamond 33) |
| Repair Efficiency | `repair_efficiency` | No | No | Multiplier for durability restored when the gear is repaired. Defaults to 100%. See [Repairing Gear](Repairing-Gear) |
| Repair Bonus | `repair_value` | No | No | Multiplier for how much durability a material restores when used for repairs. Defaults to 100% |
| Enchantment Value | `enchantment_value` | Yes | Yes | How well the item enchants in an enchanting table, as in vanilla. Formerly called enchantability. Hidden if enchanting is turned off in the config |
| Enchantment Damage | `enchantment_damage` | No | No | Changes extra damage from enchantments like Sharpness, as a fraction: -0.25 is 25% less. After 4.5.3, also affects Power, and how long Flame burns targets. Not shown on gear tooltips |
| Charging Value | `charging_value` | No | No | How strongly a material responds to [starcharging](Starlight-Charger). Main parts only |
| Rarity | `rarity` | No | No | Affects [synergy](Synergy) (materials with similar rarity mix better) and the color of the item's name |

### Harvesting

| Property | ID | Grades | Synergy | What it does |
| --- | --- | --- | --- | --- |
| Harvest Tier | `harvest_tier` | No | No | Which blocks the tool can mine. Unlike numbers, it is an object naming a tier and a block tag (see below) |
| Harvest Speed | `harvest_speed` | Yes | Yes | Mining speed on blocks the tool is effective on, as in vanilla |
| Block Reach | `block_reach` | No | No | Extra block reach, in blocks, while holding the item (-100 to 100) |

`harvest_tier` example, from diamond:

```json
"harvest_tier": {
  "name": "diamond",
  "incorrect_blocks_for_tool": "silentgear:incorrect_for_diamond_tools",
  "level_hint": "3"
}
```

### Attacking

| Property | ID | Grades | Synergy | What it does |
| --- | --- | --- | --- | --- |
| Attack Damage | `attack_damage` | Yes | Yes | Melee attack damage |
| Attack Speed | `attack_speed` | No | No | Added to the gear type's base attack speed. Keep material values within a few tenths of zero (-3.9 to 4.0) |
| Magic Damage | `magic_damage` | Yes | Yes | Kept for materials and starcharging; has no effect on attacks in current versions |
| Attack Reach | `attack_reach` | No | No | Registered, but has no effect in current versions |
| Swing Animation | `swing_animation` | No | No | Swing animation for spears. Not shown on tooltips |
| Kinetic Weapon | `kinetic_weapon` | No | No | Charge-attack settings for spears. Not shown on tooltips |

### Ranged weapons

| Property | ID | Grades | Synergy | What it does |
| --- | --- | --- | --- | --- |
| Ranged Damage | `ranged_damage` | Yes | Yes | Damage multiplier for arrows and other projectiles |
| Draw Speed | `draw_speed` | No | No | How quickly bows and crossbows draw (-10 to 10) |
| Projectile Speed | `projectile_speed` | No | Yes | Speed multiplier for fired projectiles. Defaults to 1 |
| Projectile Accuracy | `projectile_accuracy` | No | No | Accuracy of fired projectiles: spread is divided by this value, so higher means less spread. Defaults to 100% |

### Armor

| Property | ID | Grades | Synergy | What it does |
| --- | --- | --- | --- | --- |
| Armor | `armor` | Yes | Yes | Armor points, as in vanilla. Usually set per piece with `armor/helmet` and so on |
| Armor Toughness | `armor_toughness` | Yes | Yes | Armor toughness, as in vanilla |
| Knockback Resistance | `knockback_resistance` | Yes | Yes | Knockback resistance. The value is divided by 10, so 1 gives vanilla netherite's 0.1 per piece |
| Magic Armor | `magic_armor` | Yes | Yes | Reduces magic damage (such as Harming potions). Each point reduces it by 3%, up to 60% at 20 points; above 20, each point adds 1.5% |

### Special

| Property | ID | What it does |
| --- | --- | --- |
| Traits | `traits` | The material's [traits](Traits), with levels and conditions |
| Additive | `additive` | Materials only. An additive cannot be crafted into parts by itself, only mixed into [compound materials](Compound-Materials) with at least one other material |

## Older versions

Silent Gear 4 renamed "stats" to "properties", and the `stats` object in material files to `properties`. Some IDs changed:

| Silent Gear 2–3 | Silent Gear 4 |
| --- | --- |
| `harvest_level` (a number) | `harvest_tier` (an object) |
| `melee_damage` | `attack_damage` |
| `enchantability` | `enchantment_value` |
| `reach_distance` | `block_reach` |

The `/sgear_stats lock` command and "locked stats" no longer exist. For the full Silent Gear 2 list, see [Legacy: Stats (SG2)](Legacy-Stats-(SG2)).
