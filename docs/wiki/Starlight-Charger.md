> **Applies to:** Silent Gear 4 (MC 1.21.1 and later).

# Introduction

The starlight charger can enhance materials substantially by applying the Star Charged enhancement to them. It also requires a pseudo multi-block structure with four pillars, but only cares about the caps of the pillars.

## Charge

The starlight charger gains energy during the nighttime, but only when exposed to the sky. The stored charge is used when charging a material. The amount of charge used depends on the charge tier (determined by the catalyst and pillar caps) and the tier of the material.

## Charging Value

Charging value (the `charging_value` [property](Properties)) determines how well a material **responds to starcharging**, much like enchantment value does for enchanting. Older versions called it "chargeability". How exactly this affects different properties varies, but most multiply the starcharged level by charging value and do something with that. Some properties will ignore charging value. Some properties (like durability and armor durability) have exponential increases.

## Catalysts

Charging requires a catalyst item in addition to a properly set up starlight charger. The available catalysts can be controlled with item tags. The defaults are listed in addition to the tags.

The tags are found in `data/silentgear/tags/item/starlight_charger_catalysts/` (`tags/items` before MC 1.21). Simply override the tag JSON's with a data pack if you want to change/add catalysts.

- `tier1.json` - blaze gold dust
- `tier2.json` - azure silver dust
- `tier3.json` - starmetal dust, crafted from azure electrum dust, 2 azure silver dust, blaze gold dust and a nether star fragment

Refer to the [Minecraft Wiki](https://minecraft.wiki/w/Tag_(Java_Edition)) if you are not familiar with tags.

## Implementation Details

Charging adds a **material modifier** to the item (or an enchantment in earlier versions of the mod), which you can only get through the charger block/structure. It is _not transferred to crafted gear_ and has no effect on them, but the materials used to craft gear parts save their original item data for property recalculations, which Silent Gear does occasionally.

### Enchanted Books

In earlier versions of Minecraft, you may encounter enchanted books with a "Star Charged" enchantment on them. These are not meant to be obtained and have no use.

# Setup

## Pillars

Four (4) pillars must be built around the starlight charger, with the pillars being at the corners of a 7x7 square area and the charger in the center. The blocks used for the floor do not matter, nor does line of sight.

The pillars must be three (3) blocks high. Only the topmost block matters, the other two can be any block you wish.

**NOTE:** _After you finish the pillars, give the starlight charger up to 15 seconds to detect them._

### Pillar Caps

The pillar caps determine the maximum charge level that can be applied. You can still charge to lower levels by using a catalyst of that level.

- Tier 1: crimson steel block
- Tier 2: azure electrum block
- Tier 3: tyrian steel block

### Pillar example images

![](https://imgur.com/mMpH9rp.png)

![](https://imgur.com/H0nzqm0.png)

# Config options

These are in the `starlight_charger` section of `silentgear-common.toml`:

| Option | Default | What it does |
| --- | --- | --- |
| `charge_rate` | 100 | Energy gathered each tick while working |
| `max_charge` | 1000000 | Maximum stored energy |
| `work_time` | NIGHTTIME | When the charger gathers energy: `NIGHTTIME`, `DAYTIME` or `ANYTIME` |
| `requires_view_of_sky` | true | Only work with a clear view of the sky |
| `can_charge_parts` | false | Allow charging the materials inside a crafted part |
