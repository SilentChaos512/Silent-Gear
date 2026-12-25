> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). Older rules are under [Older versions](#older-versions).

Gear can be repaired in one of two ways, with **repair kits** or an **anvil**. Anvil repairs will get more durability out of the materials, but at the cost of XP. Repair kits have no XP cost and are easier to use, but are slightly less efficient with materials.

# Repair Efficiency and Repair Value

Repair kits and some gear items and parts have a "repair efficiency" multiplier. When performing repairs, the repair efficiency of all involved items is multiplied by the durability of the repair material. Some materials also have a repair value property, which their durability is multiplied by. See [Properties](Properties). This makes some materials more or less effective at repairing items.

# Selecting Repair Materials

Gear can only be repaired with **the same material as its main part's primary material**. For example, a pickaxe with an iron head is repaired with iron, even if its rod or upgrades are made of something else. Compound materials (alloys) must also be made from the same materials as the one on the gear.

The relevant durability property (armor durability for armor and shields, durability for everything else) of the repair material is used when making repairs. Some materials may also have a repair efficiency modifier which affects how well they work as a repair material.

# Repair Kits

There are several tiers of repair kits. The more expensive kits can store more materials and are **more efficient** with repairs and have **higher capacities**.

Repair kits, from worst to best:

* Very Crude Repair Kit
* Crude Repair Kit
* Sturdy Repair Kit
* Crimson Repair Kit
* Azure Repair Kit

## How to Use

You can optionally fill a repair kit with materials. Place one repair kit with one or more materials in a crafting grid to fill.

![](https://imgur.com/5p8HpwR.png)

Craft a filled repair kit with a gear item to repair it. You can also **add additional materials into the crafting grid** here if you don't want to fill the repair kit.

![](https://imgur.com/lj3xCsP.png)

Repair kits can **use partial units of material**. For example, if it only takes half an ingot to repair an item, the other half is left in the repair kit. Any extra materials added into the crafting grid during repairs will be completely consumed instead, even if they exceed the item's durability.

### Emptying Repair Kits

If for some reason you wish to **empty a repair kit**, just craft it with a stick (or any wooden rod). All stored materials will be deleted and you get an empty repair kit back. The stored materials are **not** returned.

## Repair Kit Configs

Repair kit capacity and repair efficiency can be changed for each repair kit tier, in the `repair_kits` section of `silentgear-common.toml`. The defaults:

| Repair kit | Capacity (materials) | Efficiency |
| --- | --- | --- |
| Very Crude | 8 | 30% |
| Crude | 16 | 35% |
| Sturdy | 32 | 40% |
| Crimson | 48 | 45% |
| Azure | 64 | 50% |

By default, repairing in a crafting grid needs a repair kit. An empty kit works if you add loose materials to the grid.

To make repair kits optional, set `missing` in `item.repair_kits.efficiency` to a value above 0. Gear can then be repaired with just loose materials in the crafting grid, and `missing` is the efficiency used. The default is 0, which means a kit is needed. This option does not work in 26.4-4.5.1, 1.21.1-4.2.7, or older versions.

# Anvil Repairs

Works like vanilla. Place the gear item in the left slot and a stack of one or more compatible materials in the right slot. By default, anvil repairs have 50% repair efficiency, same as the azure repair kit. Change it with `repairs.anvil_effectiveness` in the config; 0 turns anvil repairs off.

# Older versions

Before Silent Gear 4, any material of the **same tier or higher** than the gear item's tier could repair it.
