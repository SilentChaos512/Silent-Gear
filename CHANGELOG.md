# Changelog

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]
### Fixed
- The anvil using up a misc upgrade that the gear can't use or already has. It now gives no result
- Adding a misc upgrade in an anvil deleting any other misc upgrades on the gear

## [1.21.1-4.2.9] - 2026-12-27
### Changed
- Osmium, refined obsidian, and refined glowstone armor now has the same armor, toughness, knockback resistance, and durability as Mekanism's own armor [#667]
- Prospector hammers can now prospect up and down, by using them on the bottom or top of a block. If the hammer has a trait that places blocks, like Refractive, the trait is used instead [#598]

### Fixed
- The player's cape showing through Silent Gear elytra [#859]
- Enchanted elytra glowing with `allow_enchanted_effect` turned off in the config [#859]
- Elytra being invisible in the Curios back slot. They are not drawn if the slot is hidden [#859]
- Gear items lowering the frame rate while they are on screen, more so with more of them. Their colors were looked up many times per frame [#724]
- Armor durability sometimes being slightly low because of a rounding error, such as 464 instead of 480 for an osmium chestplate
- Blueprints vanishing when shift-clicked into a blueprint book that already has the same blueprint [#651]
- Crash when pressing the offhand swap key over a slot in the blueprint book's screen
- Ctrl+clicking a blueprint in your inventory while the blueprint book is open selecting the book's last slot, which is usually empty

## [1.21.1-4.2.8] - 2026-12-25
### Added
- Upgrade parts (tips, coatings, bindings, grips, linings, settings, and misc upgrades) can now be added while crafting any gear item they work on. Before, only linings and settings could. For arrows, one part covers the whole batch

### Fixed
- Arrows made from the same parts not stacking if the parts were in different crafting grid slots. Arrows crafted before this update may still not stack with new ones
- Part duplication when swapping parts on arrows, or removing them with a mod kit. One set of parts makes a whole batch of arrows, but each arrow gave back a full part. Arrows no longer give parts back
- The Indestructible trait (and vanilla's unbreakable component) fully repairing damaged gear. The gear now keeps the damage it had, and can still be repaired [#652]
- Broken armor keeping its knockback resistance
- Repairing gear with loose materials and no repair kit giving nothing when `item.repair_kits.efficiency.missing` is above zero in the config
- The Kitty Vision trait's description mentioning helmets. Only jewelry settings have the trait [#480]

## [1.21.1-4.2.7] - 2026-12-16
### Changed
- Katanas now get 15% more damage from their main material and 25% more from enchantments like Sharpness, so they out-damage swords at every tier
- Machetes now get 20% less damage from their main material and 25% less from enchantments like Sharpness. They are utility tools first, but could out-damage swords when enchanted
- Faster world loading and joining with many materials: finding the material or part for an item no longer tests every material and part [#682] (thanks mibac138)

### Fixed
- The Aquatic trait dealing extra damage to mobs that can drown instead of to aquatic mobs. It now uses the `minecraft:aquatic` entity tag
- Silent Gear elytra being invisible when worn. They are drawn in the chest slot, tinted with the wings' material [#675]
- `/sgear_parts dump` writing its file on the server instead of the client, unlike the other dump commands [#638]
- Vanilla tools converted to Silent Gear tools having one material in their rod instead of two, like a crafted rod [#643]
- Broken prospector hammers still finding ores [#1019]
- The Road Maker trait (excavator path upgrade) turning grass into a path under solid blocks, which vanilla doesn't allow [#1018]
- Missing names and descriptions for the Dulling and Flutter traits, and missing JEI descriptions for the trident and mace [#1021] (thanks MikeFTV)
- Cyan and gray terracotta materials using white terracotta's color

## [1.21.1-4.2.6] - 2026-12-06
### Fixed
- Silent Gear elytra not taking damage while gliding, in the chest slot or a Curios back slot [#1007]
- Refined Storage and other storage mods not giving back gear made from materials with a plain text name, like many data pack materials [#889]
- A material or part with only one trait showing it at double its level in tooltips (like wool's Flexible II as Flexible IV), and gear with just one trait getting double its level [#738]
- The material book sticking to the top of the screen instead of being centered [#896]
- Charging a part in the starlight charger also charging the other parts in the input slot, which showed up after a reload

## [1.21.1-4.2.5] - 2026-12-06
### Changed
- Daggers and knives get less extra damage from enchantments like Sharpness and Smite (43% less for daggers, 33% for knives), so their faster attacks don't multiply the flat bonus. This is the new `enchantment_damage` gear property, which parts can set
- Rings, bracelets, and necklaces in Curios slots now drop on death like other curios, instead of always staying on the player [#1015]
- The salvager now stacks its output with matching items, and waits for enough output space instead of destroying items that do not fit [#612, #976]
- The saw can now chop down huge red and brown mushrooms [#685]
- The saw no longer uses recursion to break trees, so very large trees can't cause a stack overflow
- Hammers and excavators now outline every block they will break, not only the targeted block
- Wind Blast now goes off when a Silent Gear arrow or thrown trident with it hits something, and arrows can now have it [#840]
- With Better Combat, the spear is now a one-handed weapon that attacks like the trident [#709, #654]
### Fixed
- Wearing more than one of the same ring or bracelet not stacking their attribute bonuses, and taking one off removing the bonus of the others [#786, #676]
- Machines (alloy forge, salvager, grader, starlight charger, and others) restarting their work whenever items were moved in or out of them, such as by hoppers or by adding more input [#969]
- Materials with `can_salvage` set to false (such as barrier) still being returned by the salvager [#931]
- The saw only breaking one block of some trees, like cherry trees with wide branches. It now follows every log connected to the one you break, including diagonally [#835]
- Hammers and excavators breaking blocks around whatever the player was looking at instead of the block being mined. This broke the wrong blocks in VR (Vivecraft), and blocks broken by other mods' area mining started new 3x3 areas, which could crash the game [#875, #650]
- The material grader sometimes lowering a part's grades when grading parts was enabled. Grading changed the materials shared by every copy of the part, so a later grade could replace a MAX material instead of the lowest one [#830]
- Two traits adding the same enchantment could give the lower level, and trait enchantments could lower an enchantment the item already had [#923]
- Ignite not placing fire [#844]
- Snow Walker not letting the player walk on powder snow. Silent Gear's mixins were not being loaded at all [#854]
- Repair kit crafting recipes not showing in EMI when JEI is also installed [#714]
- `/sgear_parts dump` writing its first part on the header line, and reporting success after failing to write the file [#979]
- The order of effect cures in generated trait files changing between datagen runs [#914]
- Dispensers spitting out Silent Gear shears instead of shearing with them. Broken shears stay in the dispenser [#938]
- Daggers and knives only accepting Unbreaking and Mending. They now take sword enchantments like Sharpness, Looting, and Fire Aspect [#788]
- Other mods' repair items, like ProjectE's Talisman of Repair, not repairing Silent Gear gear. The crafting grid and grindstone still can't combine two gear items [#870]

## [1.21.1-4.2.4] - 2026-12-05
### Changed
- Rebalanced bow and crossbow damage, which was up to four times vanilla. The best bows and arrows now do about twice the damage of vanilla ones
  - Projectile speed now changes range and trajectory, but no longer damage (including Power and critical hits)
  - A bow's or crossbow's ranged damage counts for less, and an arrow's ranged damage counts for a bit less
  - Flint arrows now do the same damage as vanilla arrows, and iron arrows a bit more (iron ranged damage 1.0 -> 1.5)
### Fixed
- Power and other enchantments for arrows not affecting Silent Gear arrows [#1011]
- Bows and crossbows ignoring their own projectile speed and accuracy [#1012, #1013]
- Crossbows ignoring the projectile speed and accuracy of arrows [#925]
- Bow draw speed and crossbow charge time having no effect. Draw and reload animations now match them [#357, #358]
- Silent Gear arrows fired from dispensers always doing the default damage
- Gear with a Red Card stopping at 1 durability and still working, instead of breaking permanently [#966]
- Salvaging gear giving back its Red Card. The card is now used up, as parts with `can_salvage` set to false are no longer returned [#966]
- Gear being destroyed instead of breaking when it took more damage than its remaining durability at once, such as sickles cutting plants, heavy hits on armor, and shields blocking [#962, #964, #666]
- Armor sometimes counting as broken without actually breaking, when a trait cancelled the damage
- One invalid material, part, or trait file stopping the whole datapack from loading. Invalid files are now skipped, logged, and listed in chat when joining a world [#978]
- Rare ConcurrentModificationException in Silent Gear's data (such as `PartManager.fromItem`) when reloading or joining a world [#926]

## [1.21.1-4.2.3] - 2026-12-05
### Fixed
- Attribute modifiers from different traits on the same attribute replacing each other instead of stacking [#876]
- Gear repaired from a broken state by other mods not updating its properties, model, and tool behavior
- Swapping or removing a part on one gear item stripping that part from copies of the item, which could crash the game when rendering them [#963]
- Arrow duplication when adding upgrades (such as tips) to a stack of arrows, or using mod kits or quick repair on one [#1009, #975]
- Any alloy (or other compound or processed material) could repair any gear made from that kind of alloy, whatever it was made from. It must now be made from the same materials [#977]
- Gear losing parts (showing as white or "invalid parts") when loaded before part data was available, such as on a client joining a server (Voided24) [#943, #1004, #1005]
- Recalculating gear whose main part could not be found replacing its properties with empty ones, leaving it unusable until recalculated again [#965]

## [1.21.1-4.2.2] - 2026-12-03
### Changed
- Knife textures (nepst_t) [#1014]
- Updated some item textures (unweeked)
### Fixed
- Opening the material book on a LAN world also opening it for the host [#960]
- Crash on item tooltips when applying upgrade parts (ForAnything47) [#887, #886]
- Unobtainable materials being shown in the material book
- Woodcutter and Bonsai Trees compat recipes logging errors when those mods are not installed

## [1.21.1-4.2.1] - 2026-05-14
### Added
- Events that fire when recalculating gear data, `GearRecaculateEvent.Pre`/`Post` (Jishuna) [#946]
### Changed
- Updated pt_br localization (PrincessStellar) [#927]
- Quick paint recipe (paint + gear) will now paint the coating instead of the main part if present
### Fixed
- Crash when rendering gear items in some cases [#942]
- Log spam issue (Jishuna) [#955, #940]
- Missing binding textures for many gear types [#945, #941]
- Arrows only crafting one at a time [#929]
- Arrows not allowing rod swaps and fishing rods not allowing cord swaps

## [1.21.1-4.2.0] - 2026-04-30
### Added
- New models for all gear items, which allows for unlimited layers again. Big thanks to Auseawesome for this! [#915]
  - Currently, there are no changes to the JSON formats and custom textures are not yet allowed.
  - Some parts that were previously invisible will now render, but for the most part everything will look very similar.
  - This will not be ported directly to 26.1.x just yet.
- The paint mixer and paint
  - The paint mixer makes paint from dyes, gear materials, and other paints. Mix and match!
  - Paint and dyes can be used to customize the colors of gear items, with each part being colored separately.
    - Craft a gear item with paint or dyes to color the main part
    - Craft a gear item with a mod kit and paint or dyes to color a specific part
    - Craft a part with paint or dyes to color the part
### Changed
- Color mixing is now done with a new algorithm that produces more vibrant and realistic colors. This applies to alloys and paint.
### Fixed
- Blueprint book and mod kit items not cycling correcting with Z/C keys in many cases [#936]

## [1.21.1-4.1.6.1] - 2026-04-16
### Fixed
- Gear items breaking permanently when they shouldn't

## [1.21.1-4.1.6] - 2026-04-12
### Fixed
- Alloy makers rejecting valid inputs from custom recipes (moostoet) [#920, #919]
- Conversion recipes not being disabled by the config option [#918]
- Server crash with "Tree Harvester" mod [#912]
- Materials not returned when salvaging parts from converted vanilla tools [#862]
- Crash when connecting hoppers or pipes to alloy makers
- Smithing table recipe error caused my immutable part list

## [1.21.1-4.1.5] - 2026-04-03
### Changed
- Super Mixer now has 8 input slots (up from 4)
- Alloy Forge, Recrystallizer, and Refabricator now have 6 input slots (up from 4)
### Fixed
- Some inconsistent crashes with repair gear and chopping trees (likely mod interaction) [#912]
- `c:ores_in_ground/end_stone` containing azure silver block instead of ore [#911]
- Part types (and probably gear types) not accepting namespaces other than Silent Gear [#908]
- Fixed duplication bug with alloy makers [#907, #609]
- Crude mixer not applying the "Crude" penalty modifier [#905]
- Armor durability modifier on quartz tip upgrade changed to +4 [#898]
- Minor blueprint book tooltip text error [#897]
- Add additional null check for [#895]
- Shears breaking blocks normally when broken [#864]
- Synergy of alloys increasing based on number of materials used, rather than unique materials with shared categories. Duplicate materials will no longer increase or decrease synergy.
- The "Fully-Loaded Blueprint Book" not showing in the creative menu

## [1.21.1-4.1.4] - 2026-03-29
### Added
- Enchantment trait effects. These now add enchantments without actually tampering with item data, so the enchantments will not show up in the tooltip, but should work correctly in most cases.
  - Fortunate and Silky now apply Fortune or Silk Touch. Fiery applies Fire Aspect or Flame. 
  - Also fixes [#885]
### Fixed
- Traits with gear type conditions being filtered out of alloys [#903]
- Possible fix for null parts in parts lists [#895]

## [1.21.1-4.1.3.1] - 2026-03-18
### Fixed
- Crash on servers when recalculating gear caused when checking for simple material names (ForAnything47) [#901, #900]

## [1.21.1-4.1.3] - 2026-03-08
### Changed
- Simple material names ("gold" as opposed to "golden") are now used wherever it makes sense grammatically
- Repair kit now colors the names of materials for easier identification
### Fixed
- Repair kits not storing some materials correctly (such as alloys) [#793]
  - Existing repair kits should retain any simple materials and will save their contents using a new codec
  - "Unknown Alloys" may still appear until overwritten; they cannot be retrieved
- Smithing tables erroneously modifying the input gear item [#894, #878]
- Server connection issue relating to null parts when constructing creative tab [#895]
- Possible crash when filling repair kits [#892]
- Property visibility fixed; gear no longer stores irrelevant properties
- Corrected tier hint for gold to "0"
- Harvest tiers equivalent to wood/gold now transfer to alloys correctly

## [1.21.1-4.1.2] - 2026-03-03
- (Technical) Various method signature changes, mostly related to computing gear property values. This may cause incompatibilities with some add-on mods.
### Added
- More detailed tooltips for traits on materials when a bound key (default Shift) is held
### Changed
- Removed the armor type condition from Flame Ward, so other items can benefit from the fireproof effect (not being destroyed when dropped in lava)
- (Technical) added/fixed some `toString` overrides to aid with debugging
### Fixed
- Some traits with conditions attached being lost from the final gear item [#890, #885]

## [1.21.1-4.1.1] - 2026-02-18
### Added
- Config option to disable spawning with a material book
### Changed
- Expanded traits information in material book, add explanation of trait conditions (the asterisk) [#882]
- Trait condition English localizations changed to read like plain English
### Fixed
- Material list in Material Book now clips text too long for the page (such as missing translations) [#882]
- Material book will now show icons for materials with only part substitutes (such as blaze rod, etc.) [#882]

## [1.21.1-4.1.0.2] - 2026-02-16
### Fixed
- Crash with Forgified Fabric API [#882]

## [1.21.1-4.1.0.1] - 2026-02-15
### Fixed
- Crash on servers [#881]

## [1.21.1-4.1.0] - 2026-02-15
### Added
- A material book, which will list all materials and their properties. The list can be sorted by name, ID, or numerical property.
  - The material book is currently given for free when you join/rejoin the world, or it can be crafted with a book and a blueprint paper.
  - This may eventually change into a full guide book if time allows me to do so, but I consider this sufficient for now
### Changed
- Updated command system (HMRich) [#872]
- (Internal) large refactoring of material tooltip code; should have no visible effects in-game
### Fixed
- Crude/Super Mixers causing an X-ray effect (added an appropriate collision shape to fix the issue) [#866]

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