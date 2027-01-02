> **Applies to:** Silent Gear 4 (MC 1.21.1 and later). Some descriptions date from November 2022; version-specific changes are noted.

# Harvest Tools

Most tools require only a **tool head** and a **tool rod** to function, but support many upgrade parts like tip upgrades, bindings, and grips, among others.

In versions after 4.5.1 (MC 26.4) and 4.2.7 (MC 1.21.1), upgrade parts can be added while crafting any gear item they work on. Just put them in the crafting grid with the other parts. Before that, only linings and settings could be added this way; the rest had to go on finished items.

- **Axe** - Works just like vanilla axes. Can chop wood strip bark. Should be compatible with most other mods.
- **Excavator** - A shovel which mines a 3x3 block area. Can make paths in a 3x3 with the Road Maker upgrade/trait.
- **Hammer** - Mines most of what a pickaxe can in a 3x3 block area. Some blocks in the 3x3 area may be skipped depending on what block is targeted (center block) and the config settings. For example, ores may only be mined if an ore is targeted.
- **Mattock** - A hoe which can also mine anything a shovel or an axe can mine, but doesn't make paths or strip logs. Has extra durability, but reduced harvest speed. After 4.5.3, it is in the `#minecraft:hoes` item tag, so it works in recipes that need any hoe.
- **Paxel** - A tool which can mine anything a pickaxe, a shovel, or an axe can mine. Can strip logs and, after 4.5.3, make paths. Has extra durability, but reduced harvest speed.
- **Pickaxe** - Works mostly like a vanilla pickaxe, but is effective on some additional materials like glass. With the Spoon upgrade/trait, it can also mine anything a shovel can.
- **Prospector Hammer** - It can mine stone and ores like a pickaxe and be used in any recipe that requires a hammer. Using (right-clicking) on a block will scan for blocks of interest (mostly ores, but also ancient debris) in that direction. This works in every direction, including up and down. Traits that place blocks, like Refractive, are used instead on the top and bottom of blocks. 16 blocks is the default range, so it scans a 3x3x16 block area. The blocks to search for are defined in the `silentgear:prospector_hammer_targets` block tag.
- **Saw** - An axe which will try to cut down entire trees by breaking one block. After 4.5.3, it also breaks the leaves, without using durability. Before that, they were left to decay. Leaves placed by players are ignored.
- **Shovel** - Works just like vanilla shovels. Can mine soil and make grass paths.
- **Sickle** - Breaking a plant also breaks others in a 9x9 area, if they are the same kind and at the same growth stage. Right-clicking harvests fully grown crops and sweet berries in a 5x5 area. Crops are replanted with one of the seeds they drop. Up to 4.5.3, harvesting used up all of the seeds of crops like wheat and beetroot. Does not harvest nether wart.

# Melee Weapons

Like harvest tools, these require a head (blade, etc.) and a rod to function. Upgrade support is also very similar to harvest tools.

- **Dagger** - Low damage, very high attack speed. Reduces the invincibility time of the target. Since 4.4.3, gets 43% less extra damage from enchantments like Sharpness, so its fast attacks don't multiply the bonus.
- **Katana** - Slightly slower but stronger than swords. Since 4.5.0, gets 15% more damage from its main material and 25% more from enchantments like Sharpness, so it out-damages swords at every tier. (In early versions, katanas were faster and weaker.)
- **Knife** - Similar to daggers. Has higher durability, but less damage and speed. Since 4.4.3, gets 33% less extra damage from enchantments like Sharpness.
- **Machete** - Slightly faster and weaker than swords. Since 4.5.0, gets 20% less damage from its main material and 25% less from enchantments like Sharpness. (In early versions, machetes were slower and stronger.) Can chop wood like an axe, but slower. Can clear small areas of plants, similar to sickles, but with a smaller area of effect (5x5). Can't harvest crops by right-clicking.
- **Mace** - Works like the vanilla mace, including the smash attack.
- **Spear** - Works like vanilla spears since 4.1.0 (MC 1.21.11). On MC 1.21.1, spears are weaker than swords but have a longer attack reach. Spearheads were called spear tips before 4.1.0.
- **Sword** - Just like vanilla swords, with similar damage and speed.
- **Trident** - Works like the vanilla trident and can be thrown. Thrown damage, charge time and speed come from its ranged weapon and projectile properties.

# Ranged Weapons

Ranged weapons require a **tool head** (bow limbs, etc.), a **tool rod**, and a **cord** (formerly called a bowstring) to function. Upgrade support is similar to other tools.

- **Bow** - Similar to vanilla bows. Since 4.4.2 (MC 26.3), the best bows and arrows do about twice the damage of vanilla ones; before that, up to four times.
- **Crossbow** - Similar to vanilla crossbows.
- **Slingshot** - Fast draw speed, low damage. After 4.5.3, doesn't do critical hits when fully drawn, unlike bows. After 4.5.3, can have bow enchantments except Infinity, but gets 30% less extra damage from them. Shoots pebbles and, after 4.5.3, bullets and nuggets of any metal that is a material. An item tagged `#c:nuggets/example` counts if an item tagged `#c:ingots/example` is a material, so nuggets from other mods and data packs work too. Nuggets do the same base damage as an arrow with a head of that material, but never less than a pebble. Bullets are used first, then pebbles, then nuggets, but ammo in the off hand comes before all others. Shot pebbles and nuggets can't be picked up again.
- **Blowgun** - Added after 4.5.3 (MC 26.4). Shoots a dart as soon as it is used, then has a short cooldown, which is shorter with more draw speed. Weaker than a fully drawn bow. Can have bow enchantments except Infinity, but gets 40% less extra damage from them.
  - Crafting requires only a **blowgun tube** (the main part). Grips, bindings, and other upgrades are optional.

# Projectiles

- **Arrow** - Works with bows and crossbows. ([Issue #270](https://github.com/SilentChaos512/Silent-Gear/issues/270), where vanilla crossbows destroyed Silent Gear arrows, is closed.)
  - Crafting requires an **arrow head** (the "main part" or "head" of the arrows), a **tool rod**, and a **fletching part**.
  - Upgrades added while crafting cover the whole batch. Upgrading finished arrows only affects one arrow at a time.
- **Dart** - Added after 4.5.3 (MC 26.4). Only works with blowguns.
  - Crafting requires the blueprint and one main material. Darts take no other parts.
  - Darts can break when they hit something, less often if the material has more durability. The others can be picked up again, even after hitting a mob.
- **Slingshot Bullet** - Added after 4.5.3 (MC 26.4). Only works with slingshots.
  - Crafting requires the blueprint and one main material. Durable materials make more bullets, but always at least 4. Bullets take no other parts, and can't be dipped.
  - Bullets do the same base damage as a nugget of the same material, but also have the material's traits, projectile speed, and projectile accuracy.
  - Bullets bounce off blocks up to twice, losing 30% of their speed and damage each time. They don't hit the shooter, and can't be picked up again.

# Dipping

> Added after 4.5.3 (MC 26.4).

Craft gear with a potion to dip it. The gear then applies the potion's effects to targets it hits, for 1/8 of the potion's duration, like tipped arrows. You get the empty bottle back. The tooltip shows the effects and the hits left.

- **Tools and weapons** are dipped one at a time and get 3 hits. This can be changed with `dipping_hits` in `silentgear-common.toml`.
- **Arrows and darts** get one hit each. One potion dips up to 8, one for each slot of the crafting grid. Those that miss are still dipped when you pick them up. Darts recovered from a mob are not.
- **Bows, crossbows, slingshots, and blowguns** use a hit when their ammo hits a target. If the ammo is dipped (or is a vanilla tipped arrow), only the ammo's potion is used.
- Armor, shields, curios, and slingshot bullets can't be dipped. A dipped slingshot applies its potion with bullets, like with any other ammo.

Instant effects, like Harming, are added to the hit. Unlike with tipped arrows, Harming does its full damage no matter how much the hit did.

Only hits that deal damage count. Each target hit uses one, so a sweep attack that hits three mobs uses three, and affects all of them. If there are more targets than hits left, the rest are not affected. Tools and weapons don't lose hits in creative mode. Dipping again replaces the old potion. Only regular potions work, not splash or lingering ones.

Dipping is not related to the [coating](Parts) part. The potion is stored in the `silentgear:dip` data component, separate from the gear's parts: `{potion: "minecraft:poison", hits: 3}`.

# Other Tools

- **Shears** - Works mostly like vanilla shears.
- **Shield** - Blocks attacks like vanilla shields. Durability is based on the armor durability stat. Does not support banners or custom models at this time.

# Armor

Armor calculates its durability based on the **armor durability** stat. Only materials that have armor durability above zero can be used for crafting and repairs. The final durability is a multiple of the armor durability, which is similar to how vanilla handles armor max damage.

- **Helmet**, **Chestplate**, **Leggings**, **Boots** - Can equip in normal armor slots.
  - Armor is crafted by first making **armor plates** using a blueprint. The plates can then be placed into a crafted grid (either alone, or with an armor lining) to craft the armor item.
- **Elytra** - Flies like vanilla elytra. On MC 1.21.1, the Caelus API mod is needed to fly; newer versions don't need it. With Curios installed, it can also be worn in the back slot.
  - Crafting requires **elytra wings** (1) and a **binding**. Elytra wings can only be crafted with main materials that have armor durability and have the "cloth" category (ie, wool, leather, and phantom membranes). Durability is balanced around phantom membranes, with wool and leather being worse than vanilla elytra.

# Curios

Rings, bracelets and necklaces. They require only a **main part** (ring shank, bracelet band or necklace chain) made from **metal** materials, and get most of their benefits from a **jewelry setting**. The Curios mod is needed to equip them; Silent Gear adds one ring, one bracelet and one necklace slot (other mods may add more). See [Curios](Curios).

Before Silent Gear 4, jewelry settings were called adornments, and Silent Gear added two ring and two bracelet slots.
