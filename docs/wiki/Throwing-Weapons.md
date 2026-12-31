> **Applies to:** Silent Gear versions after 4.5.3 (MC 26.4 and later).

Throwing weapons can be thrown several times without leaving your inventory. The **tomahawk** is the first one. Data packs, commands, and other mods can make any item with durability work the same way.

# Using throwing weapons

Hold the use button to charge a throw, and let go to throw. A full charge does the most damage and flies the farthest. The number on the item's icon is how many throws are left.

- **Getting throws back:** Walk over a landed weapon while the item it came from is in your inventory. This gives a throw back, not an item, so other players can't pick up your throws.
- **Lost throws:** Landed weapons disappear after 5 minutes. Repairing the item gives back one throw for each material used, or all of them if you combine two items in an anvil.
- **Damage:** For gear, thrown damage comes from attack damage and ranged damage. For other items, it is their attack damage. Headshots do double. On animals, spiders, and other wide mobs, only hits near the face count as headshots.
- **Durability:** Each throw uses 3 durability. Broken gear can't be thrown, and neither can other items if the throw would destroy them.
- **Blocks:** Thrown weapons break glass and fly through leaves.

For gear, draw speed, projectile speed, and projectile accuracy also apply.

# The throwable component

Any item with durability can be thrown if it has the `silentgear:throwable` data component. Throwing replaces what the item normally does when used in the air. All fields are optional, so this is a complete throwing axe:

```
/give @s minecraft:iron_axe[silentgear:throwable={}]
```

| Field | Default | Meaning |
| --- | --- | --- |
| `max_throws` | 4 | How many throws can be used before getting some back |
| `charge_time` | 14 | Ticks to fully charge a throw |
| `speed` | 2.0 | Speed of a fully charged throw, in blocks per tick (up to 4) |
| `inaccuracy` | 1.0 | Random spread. Bows and tridents have 1 |
| `damage_multiplier` | 1.0 | Multiplies the item's damage |
| `damage_bonus` | 0.0 | Damage added after the multiplier |
| `headshot_multiplier` | 2.0 | Damage multiplier for headshots. 1 turns them off |
| `durability_cost` | 3 | Durability used by each throw |
| `spin` | 45.0 | Degrees the weapon turns each tick while flying |

The game also sets `silentgear:throws_used` and `silentgear:throwable_id` on items that have been thrown.

# Tags

- `silentgear:thrown_weapons_break` - Blocks that thrown weapons break. Glass by default.
- `silentgear:thrown_weapons_pass_through` - Blocks that thrown weapons fly through. Leaves by default.
- `silentgear:no_headshots` (entity types) - Mobs that can't be hit in the head. Slimes and magma cubes by default.
