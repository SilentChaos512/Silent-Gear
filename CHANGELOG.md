# Changelog

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [26.4-4.5.4] - 2027-01-02
### Added
- Blowguns, a ranged weapon that shoots darts as soon as it is used, with a short cooldown. The blueprint and two main materials make a blowgun tube, which makes a blowgun on its own. Grips, bindings, and other upgrades are optional. The tube's draw speed sets the cooldown. Credit to Henka for the texture.
- Darts, ammo for blowguns, made from the blueprint and one main material. Darts may break when they hit something, but durable materials break less often. The others can be picked up again, even after hitting a mob
- Dipping gear in potions. Craft a tool or weapon with a potion, and its next 3 hits that deal damage apply the effects for 1/8 of the potion's duration, like tipped arrows. Every mob hit by a sweep attack uses one of the hits. Hits are not used up in creative mode. Instant effects like Harming always add their full damage to the hit. The number of hits can be changed in the config (`dipping_hits`). One potion also dips up to 8 arrows or darts, which get one hit each. Bows and other ranged weapons use their own dip for ammo that isn't dipped. Armor, shields, and curios can't be dipped
- Power, Punch, and Flame can now be put on slingshots, and on blowguns too. They get less from Power and Flame than bows do: 40% less for blowguns and 30% less for slingshots
- Advancements for crafting a blowgun and a slingshot
- Slingshots can shoot nuggets of any metal that is a material, including those from other mods. Nuggets of better materials do more damage. Pebbles are used first, unless the nuggets are in the off hand
- Slingshot bullets, made from the blueprint and one main material. Durable materials make more, but always at least 4. They do the same damage as nuggets, but have their material's traits, projectile speed, and accuracy. They bounce off blocks up to twice, losing 30% of their speed and damage each time. Slingshots use them before other ammo. They can't be dipped or picked up again
- Saddles, vanilla fishing rods, minecarts, and minecarts with chests can now be salvaged (AlekAlek0) [#861]

### Changed
- Slingshots now keep 50% of their main material's ranged damage instead of 25%, so better materials make more of a difference
- Fully drawn slingshots no longer do critical hits. They draw faster than bows, so they would do more damage over time with the new ammo

### Fixed
- Pebbles being invisible in flight, and leaving vanilla arrows sticking out of mobs they hit
- Traits of the held weapon activating when a potion the player threw does damage
- Outdated JEI descriptions of several tools and weapons, and the fishing rod's not being shown. Shields, elytra, and arrows now have one too
- Sickles using up all of a crop's seeds when harvesting, such as with wheat, beetroot, and flax. Each crop now uses up one seed to replant it
- Saws leaving a tree's leaves to decay. They now break them, without using durability. Leaves of other trees are not broken. The caps of huge mushrooms no longer use durability either
- Paxels not making paths
- Mattocks missing from the `minecraft:hoes` item tag, so they didn't work in recipes that need any hoe
- Slingshots ignoring their ranged damage unless fully drawn. Damage now works the same as with bows
- Dispensers dropping Silent Gear arrows instead of shooting them. They also shoot darts
- Silent Gear arrows being held like tools. They are now held like vanilla arrows
- Arrows in flight not showing their materials' colors, and missing their fletching
- Elytra being invisible in the Curios back slot, and not letting the player glide. They are not drawn if the slot is hidden [#859]
- The smithing table and anvil using up a misc upgrade that the gear can't use or already has. They now give no result
- Adding a misc upgrade in an anvil deleting any other misc upgrades on the gear
- Vanilla gear converted to Silent Gear keeping the vanilla item's model and stats until the gear was next updated
- Tridents only doing 1 melee damage and ignoring their attack speed. Thrown damage was not affected

## [26.4-4.5.3] - 2026-12-27
### Changed
- Tested on Minecraft 26.4.1. The same file works on both 26.4 and 26.4.1
- Osmium, refined obsidian, and refined glowstone armor now has the same armor, toughness, knockback resistance, and durability as Mekanism's own armor [#667]
- Prospector hammers can now prospect up and down, by using them on the bottom or top of a block. If the hammer has a trait that places blocks, like Refractive, the trait is used instead [#598]

### Fixed
- Gear items lowering the frame rate while they are on screen, more so with more of them. Finding their colors took longer than it should [#724]
- Each armor piece giving the toughness of a full set, four times what it should. This was fixed before in [#742], but came back in the update to Minecraft 1.21.5
- Armor durability sometimes being slightly low because of a rounding error, such as 464 instead of 480 for an osmium chestplate
- Crash when pressing the offhand swap key over a slot in the blueprint book's screen
- Ctrl+clicking a blueprint in your inventory while the blueprint book is open selecting the book's last slot, which is usually empty

## [26.4-4.5.2] - 2026-12-25
### Added
- Upgrade parts (tips, coatings, bindings, grips, linings, settings, and misc upgrades) can now be added while crafting any gear item they work on. Before, only linings and settings could. For arrows, one part covers the whole batch

### Fixed
- Arrows made from the same parts not stacking if the parts were in different crafting grid slots. Arrows crafted before this update may still not stack with new ones
- Part duplication when swapping parts on arrows, or removing them with a mod kit. One set of parts makes a whole batch of arrows, but each arrow gave back a full part. Arrows no longer give parts back
- Crash when hovering over a blueprint or custom alloy in a JEI recipe
- A ghost repair kit staying on the cursor after moving a kit holding more than one material, on dedicated servers [#1033] (thanks ForAnything47)
- The Indestructible trait (and vanilla's unbreakable component) fully repairing damaged gear. The gear now keeps the damage it had, and can still be repaired [#652]
- Broken armor and elytra keeping their armor, toughness, knockback resistance, and magic armor
- Repairing gear with loose materials and no repair kit giving nothing when `item.repair_kits.efficiency.missing` is above zero in the config
- The Kitty Vision trait's description mentioning helmets. Only jewelry settings have the trait [#480]

## [26.4-4.5.1] - 2026-12-16
### Changed
- Improved knife textures: new highlights, cleaner splotches, and new broken-state textures and tips [#1017] (thanks 12lewisFTW)
- Faster world loading and joining with many materials: finding the material or part for an item no longer tests every material and part [#682] (thanks mibac138)
### Fixed
- Smithing table recipes not working. Coating materials could not be placed in the smithing table, and coating or upgrading gear there gave back the item unchanged
- Broken prospector hammers still finding ores [#1019]
- The Road Maker trait (excavator path upgrade) turning grass into a path under solid blocks, which vanilla doesn't allow [#1018]
- Missing names and descriptions for the Dulling and Flutter traits, and missing JEI descriptions for the trident and mace [#1021] (thanks MikeFTV)
- Cyan and gray terracotta materials using white terracotta's color

## [26.4-4.5.0] - 2026-12-13
### Added
- Missing wood variant materials
### Changed
- Updated to Minecraft 26.4 (NeoForge 26.4.0.28-beta or later). Requires Silent Lib 14.0.0 or later
- Material, part, and trait loading now uses Silent Lib's `DataResourceManager`. Silent Gear's own `DataResourceManager` and `DataResourcesPayload` are removed (addons should use the ones in `net.silentchaos512.lib.resource`)
- `MaterialsProviderBase`, `PartsProviderBase`, and `TraitsProviderBase` take a `PackOutput` instead of a `DataGenerator`, following NeoForge's data generation changes
- The "Decoding ..." log line for each material, part, and trait file is now logged at debug level
- Katanas now get 15% more damage from their main material and 25% more from enchantments like Sharpness, so they out-damage swords at every tier
- Machetes now get 20% less damage from their main material and 25% less from enchantments like Sharpness. They are utility tools first, but could out-damage swords when enchanted
- The material book now lists materials that are only recolors, such as wool colors and most wood types, under their base material instead of separately. Their names are on a "Variants" page in the base material's entry [#1020]
### Fixed
- The Aquatic trait dealing extra damage to mobs that can drown instead of to aquatic mobs. It now uses the `minecraft:aquatic` entity tag
- `/sgear parts dump` writing its file on the server instead of the client, unlike the other dump commands [#638]
- Vanilla tools converted to Silent Gear tools having one material in their rod instead of two, like a crafted rod [#643]
- Compound materials not displaying a name in the material book
- Wooden spears using the metal spear attack sound instead of the wooden one
- The advancement for crafting a tool with a rough rod not triggering
- `DataResource` equality: a material and a part (or trait) with the same ID were equal. `MaterialInstance.is` and `parentIs` now compare by ID instead of by object identity, which made them almost always false

## [26.3-4.4.4] - 2026-12-06
### Changed
- Broken tools, weapons, and armor now look broken, like broken elytra. Tridents and spears show it on their icon only
- Enchanted gear now has the enchantment glint by default, for everyone. The client config option is now `enchanted_glint` (it replaces `allow_enchanted_effect`) and can still turn the glint off [#89]

### Fixed
- Refined Storage and other storage mods not giving back gear made from materials with a plain text name, like many data pack materials [#889]
- A material or part with only one trait showing it at double its level in tooltips (like wool's Flexible II as Flexible IV), and gear with just one trait getting double its level [#738]
- Fishing rods not changing when cast, broken elytra not showing torn wings, and shields not raising when blocking [#970]
- Shields turning sideways in first person while blocking
- Thrown Silent Gear tridents being invisible [#970, #1002]
- The material book sticking to the top of the screen instead of being centered [#896]
- Armor blended from crimson steel and other materials looking like pure crimson steel instead of showing the blended color [#933]
- Gear made from alloys being named like "%s Alloy Helmet" instead of using the alloy's full name


## [26.3-4.4.3] - 2026-12-06
### Changed
- The salvager now stacks its output with matching items, and waits for enough output space instead of destroying items that do not fit [#612, #976]
- Hoppers and pipes can no longer take items out of machine input slots
- Rings, bracelets, and necklaces in Curios slots now drop on death like other curios, instead of always staying on the player [#1015]
- The saw can now chop down huge red and brown mushrooms [#685]
- The saw no longer uses recursion to break trees, so very large trees can't cause a stack overflow
- Hammers and excavators now outline every block they will break, not only the targeted block
- Wind Blast now goes off when a Silent Gear arrow or thrown trident with it hits something, and arrows can now have it [#840]
- With Better Combat, the spear is now a one-handed weapon that attacks like the trident [#709, #654]
- Daggers and knives get less extra damage from enchantments like Sharpness and Smite (43% less for daggers, 33% for knives), so their faster attacks don't multiply the flat bonus. This is the new `enchantment_damage` gear property, which parts can set
### Fixed
- Hoppers, pipes, and other mods not being able to insert into or extract from Silent Gear machines [#976]
- Machines (alloy forge, salvager, grader, starlight charger, and others) restarting their work whenever items were moved in or out of them, such as by hoppers or by adding more input [#969]
- The alloy forge, mixers, metal press, and paint mixer stopping once their output slot held two or more items
- Materials with `can_salvage` set to false (such as barrier) still being returned by the salvager [#931]
- The saw only breaking one block of some trees, like cherry trees with wide branches. It now follows every log connected to the one you break, including diagonally [#835]
- Hammers and excavators breaking blocks around whatever the player was looking at instead of the block being mined. This broke the wrong blocks in VR (Vivecraft), and blocks broken by other mods' area mining started new 3x3 areas, which could crash the game [#875, #650]
- Two traits adding the same enchantment could give the lower level, and trait enchantments could lower an enchantment the item already had [#923]
- Ignite not placing fire [#844]
- Snow Walker boots not letting the player walk on powder snow [#854]
- Repair kit crafting recipes not showing in EMI when JEI is also installed [#714]
- `/sgear_parts dump` throwing an error after writing the file, and its first part being written on the header line [#979]
- Sheep not dropping sinew [#981]
- Dispensers spitting out Silent Gear shears instead of shearing with them. Broken shears stay in the dispenser [#938]
- Daggers and knives only accepting Unbreaking and Mending. They now take melee weapon enchantments like Sharpness, Looting, and Fire Aspect [#788]

## [26.3-4.4.2] - 2026-12-05
### Changed
- Rebalanced bow and crossbow damage, which was up to four times vanilla. The best bows and arrows now do about twice the damage of vanilla ones
  - Projectile speed now changes range and trajectory, but no longer damage (including Power and critical hits)
  - A bow's or crossbow's ranged damage counts for less, and an arrow's ranged damage counts for a bit less
  - Flint arrows now do the same damage as vanilla arrows, and iron arrows a bit more (iron ranged damage 1.0 -> 1.5)
### Fixed
- Power and other enchantments for arrows not affecting Silent Gear arrows [#1011]
- Bows and crossbows ignoring their own projectile speed and accuracy [#1012, #1013]
- Crossbows ignoring the projectile speed and accuracy of arrows [#925]
- Bow draw speed and crossbow charge time having no effect [#357, #358]
- Bows, crossbows, and slingshots having no draw animation, and loaded crossbows not showing their arrow or firework. The animation follows the item's draw speed or charge time
- Silent Gear arrows fired from dispensers always doing the default damage
- Gear with a Red Card stopping at 1 durability and still working, instead of breaking permanently [#966]
- Salvaging gear giving back its Red Card. The card is now used up, as parts with `can_salvage` set to false are no longer returned [#966]
- Gear being destroyed instead of breaking when it took more damage than its remaining durability at once, such as sickles cutting plants, heavy hits on armor, and shields blocking. Shields could also be destroyed by normal use [#962, #964, #666]
- Armor sometimes counting as broken without actually breaking, when a trait cancelled the damage
- One invalid material, part, or trait file stopping the whole datapack from loading. Invalid files are now skipped, logged, and listed in chat when joining a world [#978]
- Rare ConcurrentModificationException in Silent Gear's data (such as `PartManager.fromItem`) when reloading or joining a world [#926]
- Salvaging parts on dedicated servers giving nothing back for many materials, such as iron and steel. Tags in material, part, and trait files were never readable on dedicated servers, which caused salvager crashes before 4.2.2 [#957, #980]

## [26.3-4.4.1] - 2026-12-05
### Added
- Paint can now be removed from gear and parts
  - Use a painted gear item or part on a water cauldron to wash off all its paint (uses one level of water)
  - Craft a gear item with a mod kit and a water bucket to remove paint from the mod kit's selected part type
### Changed
- Knife textures (nepst_t) [#1014]
### Fixed
- Attribute modifiers from different traits on the same attribute replacing each other instead of stacking [#876]
- Broken pickaxes, hoes, sickles, shears, swords, and machetes mining at full speed [#985]
- Gear repaired from a broken state by other mods not updating its properties and mining speed
- Arrow duplication when adding upgrades (such as tips) to a stack of arrows, or using mod kits or quick repair on one [#1009, #975]
- Any alloy (or other compound or processed material) could repair any gear made from that kind of alloy, whatever it was made from. It must now be made from the same materials [#977]

## [26.3-4.4.0] - 2026-11-26
### Changed
- Ported to Minecraft 26.3 and NeoForge 26.3 (requires Silent Lib 13.0.0+)
- Compostable and furnace fuel values are now item components instead of data maps
  - Netherwood charcoal and its block use the new `silentgear:cooking/time_netherwood_charcoal` and `silentgear:cooking/time_netherwood_charcoal_block` burn time providers, which datapacks can override
  - Flammable gear gets a fuel component when its properties are calculated (the old fuel event was removed). Its burn time comes from `silentgear:cooking/time_flammable_gear`, using the new `silentgear:item_max_durability` number provider
- Flax flowers are now compostable
- Netherwood log stripping is defined by the `neoforge:transformables` data map
- Gear axes, shovels, hoes, paxels, and mattocks use vanilla's block transformers for stripping, path making, and tilling
- Gear hoes now work like other gear tools: they do nothing when broken, and breaking from use is handled the same way. Crouching while using a hoe skips its traits but still tills the block
- Gear shovels, excavators, and paxels are tagged `minecraft:douses_campfires`, which is now how campfire dousing is checked
- Worldgen features moved from `worldgen/configured_feature` to `worldgen/feature` (new 26.3 format)
- The common config is registered as a "local" config (FML renamed the type), but still uses `silentgear-common.toml`

## [26.2-4.3.1] - 2026-11-22
### Changed
- Wild flax and wild fluffy plants are now tagged as small flowers (`minecraft:small_flowers` and `c:flowers/small`) for better mod compatibility (request from NeoForged Project Discord server)
- Materials that cannot be synced to clients (such as ingredients using tags that do not exist) are now removed and reported in the log and chat, instead of disconnecting players with a vague error
  - Use the `silentgear:optional_tag` ingredient type for tags that might not exist
- Errors while syncing materials, parts, and traits to clients now name the entry that failed
### Fixed
- Opening the material book on a LAN world also opening it for the host [#960]
- Stone anvil not dropping the item on top of it when broken [#996]
- Phantom light breaking particles having a missing texture [#995]

## [26.2-4.3.0] - 2026-10-18
- Ported to 26.2 by Acidglow [#997]

## [26.1.2-4.2.3] - 2026-08-25
### Fixed
- Crash on join with recent NeoForge versions [#990]
- Removed invalid mod compat recipes [#989]
- Crash when crafting machetes (Remadon) [#988, #986]

## [26.1.2-4.2.2] - 2026-08-02
### Fixed
- JEI support has been updated
- Crash when salvaging some items on a server. An exception will be listed in the log and no items will be returned. [#980]
  - I believe this only affects spawned-in gear items and not those crafted normally

## [26.1.2-4.2.1] - 2026-05-14
### Added
- Events that fire when recalculating gear data, `GearRecaculateEvent.Pre`/`Post` (Jishuna) [#946]
- ### Changed
- Updated pt_br localization (PrincessStellar) [#928]
- Quick paint recipe (paint + gear) will now paint the coating instead of the main part if present
### Fixed
- Some items receiving invalid data components, causing serialization issues [#948]
- Arrows only crafting one at a time [#929]
- Seeds not having the correct localized name [#924]
- Arrows not allowing rod swaps and fishing rods not allowing cord swaps

## [26.1.2-4.2.0] - 2026-05-11
### Added
- The paint mixer and paint
  - The paint mixer makes paint from dyes, gear materials, and other paints. Mix and match!
  - Paint and dyes can be used to customize the colors of gear items, with each part being colored separately.
    - Craft a gear item with paint or dyes to color the main part
    - Craft a gear item with a mod kit and paint or dyes to color a specific part
    - Craft a part with paint or dyes to color the part
### Changed
- Color mixing is now done with a new algorithm that produces more vibrant and realistic colors. This applies to alloys and paint.
### Fixed
- Blueprint book and mod kit items not cycling correctly with Z/C keys in many cases [#936]

## [26.1.2-4.1.10.1] - 2026-04-17
### Fixed
- Crash on NeoForge 26.1.2.3-beta and higher [#930]
- Gear items breaking when they shouldn't

## [26.1-4.1.10] - 2026-04-12
- Ported recent fixes from 1.21.1 branch
### Fixed (not including ported fixes)
- Upgraded gear items being considered broken before running out of durability [#913]
- Gear item models not updating correctly [#910]
- Magnetic trait effects causing a server crash [#909]

## [26.1-4.1.9] - 2026-04-04
- Ported recent fixes from 1.21.1 branch

## [26.1-4.1.8] - 2026-03-29
### Added
- Enchantment trait effects. These now add enchantments without actually tampering with item data, so the enchantments will not show up in the tooltip, but should work correctly in most cases.
  - Fortunate and Silky now apply Fortune or Silk Touch. Fiery applies Fire Aspect or Flame.
  - Also fixes [#885]
### Fixed
- Traits with gear type conditions being filtered out of alloys [#903]
- Possible fix for null parts in parts lists [#895]
- Wild plants spawning only one per patch

## [26.1-4.1.7] - 2026-03-27
- Updated to NeoForge 26.1
- Note: JEI plugin is disabled until JEI updates and I can update the plugin

## [1.21.1-4.1.6.1] - 2026-03-18
### Fixed
- Crash on servers when recalculating gear caused when checking for simple material names (ForAnything47) [#901, #900]

## [1.21.11-4.1.6] - 2026-03-15
- Merge changes from the 1.21.1 branch, all changes detailed below
### Changed
- Simple material names ("gold" as opposed to "golden") are now used wherever it makes sense grammatically
- Repair kit now colors the names of materials for easier identification
### Fixed
- Blueprint package not giving any items
- Repair kits not storing some materials correctly (such as alloys) [#793]
  - Existing repair kits should retain any simple materials and will save their contents using a new codec
  - "Unknown Alloys" may still appear until overwritten; they cannot be retrieved
- Smithing tables erroneously modifying the input gear item [#894, #878]
- Server connection issue relating to null parts when constructing creative tab [#895]
- Possible crash when filling repair kits [#892]
- Property visibility fixed; gear no longer stores irrelevant properties
- Corrected tier hint for gold to "0"
- Harvest tiers equivalent to wood/gold now transfer to alloys correctly

## [1.21.11-4.1.5] - 2026-03-04
- Merge changes from the 1.21.1 branch (fix missing traits on gear items issue, show trait descriptions)
### Fixed
- Gear items showing irrelevant properties
- Armor colors (ForAnything47) [#891, #888]
- Armor missing texture on leggings [#888]
- Worn armor textures for low contrast materials (wood, stone, wool, etc.) is now a low contrast textures (item textures are still wrong)

## [1.21.11-4.1.4] - 2026-03-01
### Fixed
- Crash on item tooltips when applying upgrade parts (ForAnything47) [#887, #886]
- Plant block models (requires Silent Lib 11.1.1)

## [1.21.11-4.1.3.1] - 2026-02-20
### Fixed
- Players with enchanted gear items failing to connect to server [#883]

## [1.21.11-4.1.3] - 2026-02-19
### Added
- The material book, previously added in the recent 1.21.1 versions. It lists all available materials. The book contents are generated programmatically, so all materials from both mods and data packs will show up.

## [1.21.11-4.1.2] - 2026-02-06
### Fixed
- Swords and similar items crashing the game [#879]
- Armor receiving incorrect attribute modifiers [#877]

## [1.21.11-4.1.1] - 2026-01-23
### Added
- New traits, Polished and Oxidized, for copper (WIP, no visual effects currently)
### Changed
- Copper stats should match vanilla now
- Updated some item textures (unweeked)

## [1.21.11-4.1.0] - 2026-01-16
Port to 1.21.11! Not thoroughly tested yet. Expect issues.
### Changed
- Spears now work like vanilla spears
- Spear Tip renamed to Spearhead
- Netherite coating now adds 40 to rarity
### Known Issues
- Some item models are not working as intended.

## [1.21.1-4.0.30] - 2025-11-23
### Added
- The crude mixer, an early game alternative to the super mixer. It does that same thing (makes an alloy out of any two to four materials) but produces a weaker result.
  - The "Crude" penalty can be changed in the config (compounds.crude_mixer.property_multiplier). The default value of 0.8 gives a 20% penalty (affects all properties that synergy affects).
  - Has a recipe requiring stone, planks, and flax string
- A default super mixer recipe, which requires blocks of tyrian steel, a beacon, and a dimerald
- Models for crude mixer and super mixer by giok3r
### Changed
- Updated pt_br localization (PrincessStelllar) [#829]
- AOE tools (hammer, etc.) now mine 50% faster when targeting a single block by crouching
- Spears no longer perform a sweeping attack and Sweeping Edge does nothing for them
### Fixed
- AOE tools (hammer, etc.) mining blocks instantly while sneaking [#856]
- Snow golems not "damaging"/aggro-ing mobs  [#852]
- Armadillos not being damaged correctly (sigmusdewn) [#846, #847, #857]
- Spoon upgrade not working [#858]
- Correct entity interaction range for weapons (Electroely) [#845]

## [1.21.1-4.0.29] - 2025-09-23
### Added
- Alloy Forge recipe for Azure Electrum [#839]
### Fixed
- Remove unused data components ("base_properties" and "bonus_properties") to hopefully fix some compatibility issues [#842, #800, #777, #773]
- Arrow duplication with repair kit [#841]
- Glowstone attack speed modifier not working correctly [#836]
- Items with the Fireproof trait burning up in fire/lava [#832]

## [1.21.1-4.0.28.1] - 2025-08-30
### Added
- Check for null elements in `PartList` in order to create a more useful error message for [#834]

## [1.21.1-4.0.28] - 2025-08-21
### Added
- Breeze Rod material
- Wind Blast trait (found on breeze rod)
### Fixed
- Gear mod kit missing the "Tip Upgrade" option [#831]
- Crafted gear items showing as "example items" in the tooltip
  - If existing items have this bug, simply modify them in some way (add a grip or change the head, etc.) to clear the example flag

## [1.21.1-4.0.27.1] - 2025-08-17
### Fixed
- Crash when accessing the list of materials in some cases (caused by cached lists added in version 4.0.27) [#828, #827, #826]

## [1.21.1-4.0.27] - 2025-08-16
### Added
- JEI search aliases for materials. You can now search for "materials" or the category (such as "metal" or "advanced").
### Changed
- Cache lists of all materials to possibly fix [#826] and improve performance slightly
### Fixed
- Tridents not working with channeling [#816]
  - To fix this, I had to override the channeling.json file and added an entity type tag, `c:tridents`, to match compatible trident entities.
- Maces not working correctly (no smash attack or wind burst) [#805]
- Data-less items (in JEI, etc.) having an unintended gold coating (literally) and appearing yellow

## [1.21.1-4.0.26] - 2025-08-10
### Fixed
- Some parts and materials not displaying all properties [#822, #806]
- Block destroy speed on hammers and excavators now depends on all blocks being broken, not just the target [#820]
- Gear recipes not accepting materials with more specific gear type restrictions
- Add missing "shine" layer to tip upgrade model

## [1.21.1-4.0.25] - 2025-07-12
### Added
- A new trait effect, "silentgear:negates_damage". On armor, it reduces damage taken from specific damage types determined by a tag. [#821]
- Heat-Resistant trait, which reduces fire damage (fire, lava, magma, etc.) and prevents the item from being destroyed by fire when dropped. Added to crimson iron.
### Fixed
- Crash when logging in with items that have traits that no longer exist
- Bounce trait now actually bounces the player when they land after falling more than 3 blocks, as originally intended

## [1.21.1-4.0.24] - 2025-06-26
### Fixed
- Possible crash when mining a block with a missing loot table (seelderr) [#818]

## [1.21.1-4.0.23] - 2025-06-08
### Added
- New config options for the starlight charger
  - `work_time` - Sets the time of day energy can be gathered (daytime, nighttime, or anytime)
  - `requires_view_of_sky` - If disabled, energy can be gathered even with solid blocks above the starlight charger
- Starlight charger now displays the structure level in the menu screen
### Changed
- Cache gear item names in a data component
- Material dump command now displays the parent as a name instead of ID, pack name is now shown correctly
### Fixed
- Elytra not working in the curio back slot [#814, #804, #720]
- Crash when computing gear item names
- Attribute modifiers not updating in some cases [#813]

## [1.21.1-4.0.22] - 2025-05-25
### Changed
- Shield plates can now be crafted and used to craft shields. The old "quick" recipe still exists. [#810]
- Shield plate textures
### Fixed
- Void Ward not respecting the true lower world limit if mods change it [#787, #803]

## [1.21.1-4.0.21] - 2025-05-18
### Added
- Many materials now support rod substitutes using common rods (`c:rods/...`)
- Some missing tags including `c:tools/melee_weapon`
### Changed
- Vanilla items now retain all data components when converted to Silent Gear items. Theoretically, this should include Apotheosis modifiers. 

## [1.21.1-4.0.20] - 2025-04-21
### Fixed
- Revert materials with empty tags not being loaded. In many cases this would cause most materials to erroneously fail to load on the first time loading a world.
  - Instead, materials now have an `isValid` method which checks the tags. If the material is determined to be invalid, it will stay loaded but will not be displayed in most contexts.

## [1.21.1-4.0.19] - 2025-04-20
### Added
- Additive property for materials. Additive materials can be used to make compound materials, but cannot be used to craft gear directly.
- Boolean property type (used for additive property)
- Crushed shulker shell material (additive only)
- Option to allow starlight charger to charge the materials of a gear part (disabled by default) (JaisDK) [#797]
### Changed
- Shield blueprint/template now requires an iron ingot to craft
- Materials that have an empty tag as their crafting item will no longer be loaded. This can be changed in the config file.
### Fixed
- Gear using block interaction range for attack range (STS15) [#796]

### [1.21.1-4.0.18] - 2025-04-08
### Changed
- Traits are now displayed as a bulleted list under gear properties. A key (shift by default) can be held to display descriptions for the traits
- Removed all mentions of trait cancelling from the en_us translation file
- (API) `getTooltipLines` and `getTooltipLinesUnchecked` in `GearProperty` have been deprecated and are no longer called anywhere. Override `buildTooltip` instead.
### Fixed
- Grader not grading compound materials correctly (BerzinsU) [#799, #798]

## [1.21.1-4.0.17] - 2025-03-29
### Added
- Arrow entities now have custom colored models (Electroely) [#794]
- Fortunate trait, which makes the tool behave like it has Fortune (see the notes for Silky under "Fixed" below!)
  - Only works up to level 3 (might be possible to change with a data pack, but I did not test this)
  - Uses three loot modifier instances, `silentgear:fortune_trait_1`, `...2` and `...3`
### Changed
- Azure silver tip upgrades now have the Fortunate trait (level 3) instead of Soft
### Fixed
- Silky trait now works, but differently from earlier versions. Functionally, it is almost identical to Silk Touch. [#795, #697]
  - Enchantment traits still do not exist and are not currently planned
  - It uses a loot modifier (`silentgear:silk_touch_trait`) to completely override the block drops
  - XP drops are also cancelled during an event
  - Only applies when breaking blocks, not other contexts (it will not activate if a mod checks for Silk Touch in an entity loot table or whatever)

## [1.21.1-4.0.16] - 2025-03-22
### Added
- Custom models for thrown tridents (Electroely) [#790]
- Tridents now use ranged weapon and projectile stats to determine thrown damage, charge time, and speed (Electroely) [#790]
- Gear parts can now be placed in the material grader to make grading attempts on their individual materials (JaisDK) [#792]
  - Added a config option to enable this feature, disabled by default (SilentChaos512)
### Changed
- Updated Japanese localization (twister716) [#784]
### Fixed
- Some gear items breaking completely in some cases, especially with the Brittle trait (shields still break...) [#791, #707]
- Tridents not being throwable on server (Electroely) [#790, #770]
- Materials dump command not including categories [#670]
- Materials dump command listing parent ID as the child ID

## [1.21.1-4.0.15] - 2025-03-14
### Fixed
- Gear items not being equal on client and server in some cases, creating issues with Refined Storage 2 and probably others [#753]
  - This was caused by two separate bugs related to how traits are encoded on the items

## [1.21.1-4.0.14] - 2025-03-09
### Fixed
- Curio slots not appearing
- Invalid attributes modifiers on some items (armor, shields, arrows, shears, fishing rods, and curios) [#741]

## [1.21.1-4.0.13] - 2025-02-15
### Added
- PartMaterialIngredient can now exclude specific material categories (JaisDK) [#780]
- Config option to make the salvager automatically break down parts into materials
### Changed
- Updated Japanese translation (twister716) [#750]
- Rods can no longer be salvaged into materials, since they can't return an appropriate amount of material
### Fixed
- Unbound keys causing log spam [#782]
- Stackable gear items being salvageable [#779]
- Allow salvager to keep running even when output isn't empty (kylev) [#768]

## [1.21.1-4.0.12] - 2025-01-25
### Fixed
- Part names not translating in some cases (kylev) [#767]
- Compound materials (alloys) not retaining all properties [#747, #736]

## [1.21.1-4.0.11] - 2025-01-09
### Added
- Magnetic Upgrade, which is now the only way to obtain the Magnetic trait [#697, #726]
- Configuration screen, accessible from the Mods menu
- Config option to make crouching/sneaking disable item magnet effects (enabled by default)
### Removed
- Some of the unused config options
### Changed
- All traits that previously had the Magnetic trait have had it removed
### Fixed
- Possibly fixed `ConcurrentModificationException` crash with magnet pull trait effects [#762]
- Keybindings for tooltips not working in some situations [#761]
- Most blocks should now interact correctly with pipes and other item transfer methods from other mods [#735]
- Magnetic trait not working [#697, #726]
- Miscellaneous bugs with item magnet effects

## [1.21.1-4.0.10] - 2024-12-20
### Fixed
- Keybindings not being present in the Controls menu. They can now be reassigned again. [#761]
- Changed `c:ores_in_ground/endstone` tags to `c:ores_in_ground/end_stone` [#760]
- Rework `enchantables` tags so more items can be enchanted [#754]
- Arrows now behave more or less as intended. They now stack and no longer have a damage value. They can no longer be "repaired," you must craft more instead. [#730]

## [1.21.1-4.0.9] - 2024-11-24
### Added
- A few missing tags [#743, #715]
### Fixed
- Renew trait not functioning correctly (VintageGnu) [#745]
- Armor items having incorrect armor toughness value [#742]
- Shears having zero attack speed (not lifting onto screen when equipped) [#740]
- Smithing recipes placing nothing in the output slot, but recipes still modify the input gear item for some reason... [#718]

## [1.21.1-4.0.8] - 2024-10-25
### Changed
- Make the new `level_hint` field of HarvestTier optional [#731]
- Implement `equals` and `hashcCode` on GearProperty and the subclasses of GearPropertyValue

## [1.21.1-4.0.7] - 2024-10-24
### Fixed
- Mod Kit causing a crash when used [#729]
- Use correct mod_loaded condition in recipes [#717]
- Tip upgrades not increasing harvest tiers [#716]
- Netherite missing harvest tier boost [#712]
- Material name prefixes not including spaces before the material name (e.g. "NetheriteDiamond" now contains a space)

## [1.21.1-4.0.6] - 2024-10-20
### Added
- `silentgear:attach_data_components` trait effect type. Allows a components patch to be applied to an item.
  - Added the "Yummy" trait as an example
- JEI support for super mixer
### Changed
- Replaced one of the new "gear damaged" sounds with two that are based of the item breaking sound (like older versions of the mod)
### Fixed
- Some alloy recipes not outputting the correct number of items [#723]
- JEI plugin errors
- JEI showing no ingredients on fabric alloy making recipes
- JEI showing empty tag items and not all valid items on metal/gem alloy making recipes
- Added missing lang keys for the super mixer and super alloy

## [1.21.1-4.0.5] - 2024-10-15
### Added
- New sound effects for the stone anvil. The sound played is determined by the recipe.
### Fixed
- Deepslate bort ore making stone sounds [#722]
- Correct some tool-related tags, such as `c:tools/knife` (was "knives") [#711]
- Bows, crossbows, and slingshots dealing vanilla damage, ignoring the ranged damage property [#708]
- Bows and crossbows not being enchantable (going to add different enchantments for slingshots... eventually)

## [1.21.1-4.0.4] - 2024-10-10
### Added
- Better Combat support [#694]
- Tags for netherwood fence gates [#680]
- A new creative tab with sample gear items, mostly intended to aid with testing
### Changed
- Furnace fuel burn times are now handled by the NeoForge data map; netherwood charcoal burn time config option removed
### Fixed
- Alloy makers missing their last input slot [#705]
- All sickle behavior errors [#703]
- Sinew and flax mapping to the wrong material [#700]
- Netherwood sticks becoming regular sticks during tool crafting
- Stone torches not connecting to the top of walls [#678]
- Cannot use netherwood sticks as fuel [#672]
- Fishing rods render upside down [#671] and have zero attack speed

## [1.21.1-4.0.3] - 2024-10-08
### Added
- New sounds to replace the "gear item damage factor change" (kachink) sound. Removed the config option. A resource pack could be used to easily change or remove these. [Related: #704]
### Fixed
- Crimson iron and azure silver ores not generating correctly
- Blocks sometimes failed to be broken [#704]
- Crash when feeding a material grader through the side with a hopper [#701]
- Crash when looking at sheet metal with no material [#696]
- Being able to combine two gear items into an invalid item in the crafting grid [#695]

## [1.21.1-4.0.2] - 2024-10-04
### Added
- Crude Knife and Crude Hammer. These are very cheap to craft and can be used with stone anvil recipes.
- Advancements for the stone anvil and crude knife
- Super Mixer. Can make alloys from anything. Work in progress, no recipe yet.
  - This effectively replaces the "legacy mixing" option if you were to add an extremely cheap recipe for it...
### Changed
- Default loot table for the blueprint package changed to give blueprints for: rod, pickaxe, shovel, axe, hoe, and sword
### Fixed
- Wielder effect traits like Flame Ward not working correctly
- Saws crashing the game when used [#692]
- Boots and leggings conversion recipes producing invalid items [#693]
- Gear items with invalid parts crashing the game [#693]

## [1.21.1-4.0.1] - 2024-10-03
### Fixed
- Build against current version of Caelus

## [1.21.1-4.0.0] - 2024-10-03
NeoForge 1.21.1 (and 1.21) port! Lots of internal changes: expect bugs!
### Known Bugs/Issues
- Wielder effect traits requiring a full suit of armor (e.g. Flame Ward) do not work
- Lots of balancing needs to be done, especially with the new synergy calculations
### Added
- Maces
- Necklaces
### Removed
- Legacy mixing. A new mixer block will be added later to replace this feature.
- Materials and gear items no longer have a "tier" property. Repairs can currently be done only with an identical material, but I'm working on some options to allow more flexibility.
### Changed
- Stats have been replaced with "properties." Properties can store just about any type of value, not just numbers.
  - Most are still simple number properties
  - harvest_tier is a unique object now
  - Traits are now stored in a traits list property
- Traits now contain a list of "effects" which determine what the trait actually does. This allows one trait to have multiple functions.
- Synergy calculations have been changed. Material categories now have the biggest impact, with rarity having a small impact. Expect further tweaking/changes.
- Compound materials are officially called "alloys" now.
- Material JSON format has changed substantially. Old data packs are NOT compatible.
- Lots of code refactoring/renaming, with more to come