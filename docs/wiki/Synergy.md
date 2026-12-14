> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). Synergy worked differently before; see [Older versions](#older-versions).

Synergy measures how well the materials in a [compound material](Compound-Materials) (alloy) work together. It is shown as a percentage in the compound's tooltip. Above 100%, it raises some of the compound's [properties](Properties); below 100%, it lowers them. The Properties page lists which properties synergy affects.

In Silent Gear 4, synergy only applies to compound materials. Gear and parts made from a single material have no synergy.

## How synergy is calculated

1. **Number of different materials.** More unique materials give a higher starting value, with diminishing returns:

   | Unique materials | Starting synergy |
   | --- | --- |
   | 2 | 119% |
   | 3 | 128% |
   | 4 | 134% |
   | 6 | 141% |
   | 8 | 144% |

2. **Shared categories.** If the materials don't all share at least one category (such as metal or gem), synergy drops by 20 points. Each category shared by two or more materials adds a small bonus.
3. **Rarity.** Synergy drops by 0.1 points for each point of [rarity](Properties#general) difference between each material and the first one.
4. **Traits.** Some traits raise or lower synergy. Search the [Trait List](Trait-List) for `silentgear:synergy_multiplier`.

The result is limited to between 10% and 200%.

In short: **mix several different materials** that **share a category** and have **similar rarity**.

## How synergy changes a property

A synergy of 120% raises each affected property by 20% of its value, and 80% lowers it by 20%. For example, an average durability of 500 becomes 600 at 120% synergy.

## Older versions

> This section describes Silent Gear 2–3 (last updated November 2020).

In older versions, synergy applied to gear parts, and before that to the final gear item based on its main parts. The parts contributed whatever stats they had to the final item, after synergy was applied.

Synergy was first based on the **number of unique materials**, with diminishing returns. It was then _reduced_ based on the **differences in tier and rarity**, compared to the highest tier and rarity in the gear. With poorly matched parts, synergy could drop below 100%, weakening the crafted part. Rarity differences counted five times as much as they do now.
