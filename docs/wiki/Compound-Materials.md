> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). The crude mixer was added in 4.0.30.

A compound material (or alloy) is a new material made by mixing two or more materials in a machine. It combines the properties and traits of everything that went into it, so you can, for example, mix a durable metal with a fast one. Compounds are crafted into parts like any other material.

There are five machines that make compounds. They work the same way and differ in which materials they accept and how many slots they have.

| Machine | Makes | Accepts | Input slots |
| --- | --- | --- | --- |
| Alloy Forge | Metal alloy ingots | Metals and dusts | 6 |
| Recrystallizer | Hybrid gems | Gems and dusts | 6 |
| Refabricator | Mixed fabric | Cloths, fibers and slimes | 6 |
| Crude Mixer | Crude alloy | Any material, with a penalty (see below) | 4 |
| Super Mixer | Super alloy | Any material | 8 |

Check JEI (or REI, EMI) for each machine's recipe. The crude mixer is cheap (stone, planks and flax string) and meant for the early game. The alloy forge needs crimson steel, the recrystallizer azure electrum, and the super mixer blocks of tyrian steel, a beacon and a dimerald.

## Using a compound machine

1. Put at least two **different** materials in the input slots. Every material must be accepted by the machine, and they must share at least one part type that they can all be used for.
2. The output slot shows what will be made. After 10 seconds, the machine uses one item from each filled input slot and makes one compound item for each item used.
3. The button in the machine's screen pauses and resumes work.

Compounds can only be made from simple materials, not from other compounds. Hoppers and other mods can move items in and out.

## Properties of compounds

A compound's properties are the average of its materials' properties, adjusted by [synergy](Synergy). Its traits come from its materials. The tooltip lists the materials it was made from.

- **Crude alloys** have their properties multiplied by 0.8 (a 20% penalty) on top of that. Pack makers can change this with the `compounds.crude_mixer.property_multiplier` config option.
- **Super alloys** have no penalty.
- **Additive materials** (such as crushed shulker shell) can't be crafted into parts by themselves, only mixed into compounds. See `additive` on [Properties](Properties).

A compound can only repair gear made from the same compound, with the same materials (since 4.4.1).

## Fixed alloy recipes

The alloy forge and recrystallizer also have fixed recipes that make specific materials instead of a mixed compound. These take priority over mixing.

| Machine | Inputs | Result |
| --- | --- | --- |
| Alloy Forge | Gold ingot, 2 blaze powder | Blaze gold ingot |
| Alloy Forge | Block of crimson iron, 2 blaze rods, magma cream | 3 crimson steel ingots |
| Alloy Forge | Block of azure silver, 2 gold ingots, ender pearl | 3 azure electrum ingots |
| Alloy Forge | Crimson steel ingot, azure electrum ingot, crushed shulker shell, netherite scrap | 4 tyrian steel ingots |
| Alloy Forge | Iron ingot, 3 coal or charcoal | High carbon steel (example custom compound) |
| Recrystallizer | Diamond, emerald | Dimerald (example custom compound) |

Blaze gold, crimson steel and azure electrum can also be crafted in a crafting table, but the alloy forge gives more for the same inputs. Tyrian steel can only be made in the alloy forge.

## For pack makers

Fixed recipes use the recipe types `silentgear:alloy_making/metal`, `silentgear:alloy_making/gem`, `silentgear:alloy_making/fabric`, `silentgear:alloy_making/crude` and `silentgear:alloy_making/super`. The built-in ones are in [data/silentgear/recipe/alloying](https://github.com/SilentChaos512/Silent-Gear/tree/85ace2ceb391f75a06650e31c178bb3af98576bc/src/generated/resources/data/silentgear/recipe/alloying). The categories a material belongs to are set in its `crafting.categories` list; see [Materials](Materials).

## Older versions

Before Silent Gear 4, materials could also be mixed in a crafting grid ("legacy mixing"). This was removed in 4.0.0, and the super mixer and crude mixer took its place.
