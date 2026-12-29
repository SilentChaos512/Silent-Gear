# Changelog

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.20.1-3.6.11] - 2026-12-29
### Fixed
- The anvil using up a misc upgrade that the gear can't use or already has. It now gives no result
- Adding a misc upgrade in an anvil deleting any other misc upgrades on the gear
- Holding gear converted from vanilla items lowering the frame rate, mostly in large modpacks. Finding its name searched every item that matches its materials, such as all planks, each time [#724]

## [1.20.1-3.6.10] - 2026-12-27
### Changed
- Osmium, refined obsidian, and refined glowstone armor now has the same armor, toughness, knockback resistance, and durability as Mekanism's own armor [#667]
- Prospector hammers can now prospect up and down, by using them on the bottom or top of a block. If the hammer has a trait that places blocks, like Refractive, the trait is used instead [#598]

### Fixed
- The player's cape showing through Silent Gear elytra [#859]
- Enchanted elytra glowing with `allowEnchantedEffect` turned off in the config [#859]
- Elytra being invisible in the Curios back slot. They are not drawn if the slot is hidden [#859]
- Fishing rods being held backwards, and not changing when cast [#859]
- Tridents pointing the wrong way in the hand when about to be thrown. They are now held like vanilla's [#859]
- Spears pointing at the ground in third person. They now point forward [#859]
- Gear items, parts, and custom materials lowering the frame rate while they are on screen, more so with more of them. Their colors were looked up many times per frame, and holding a melee weapon also repeated the search for a target in reach [#724]
- Blueprint books losing changes if the player quits, is disconnected, or the server stops while the book is open. Blueprints are now stored right away [#651]
- Blueprint books changing their own NBT when looked at, which can confuse storage mods [#651]
- Crash when pressing the offhand swap key over a slot in the blueprint book's screen
- Ctrl+clicking a blueprint in your inventory while the blueprint book is open selecting the book's last slot, which is usually empty

## [1.20.1-3.6.9] - 2026-12-16
### Changed
- Faster world loading and joining with many materials: finding the material or part for an item no longer tests every material and part [#682] (thanks mibac138)
- `MaterialManager.getValues()` and `PartManager.getValues()` return a list that cannot be modified, instead of a new copy on every call
### Fixed
- Broken prospector hammers still finding ores [#1019]
- The Road Maker trait (excavator path upgrade) turning grass into a path under solid blocks, which vanilla doesn't allow [#1018]
- Cyan and gray terracotta materials using white terracotta's color

## [1.20.1-3.6.8] - 2026-12-07
### Changed
- The spear uses Better Combat's one-handed trident preset [#654]
- `/sgear_parts dump` writes its file on the client, like the other dump commands, no longer writes the first part on the header line, and lists each part's own name instead of "Air" [#638]
- Vanilla gear converted to Silent Gear gear has as many materials as crafting it with blueprints, so salvaging gives them back [#643]
### Fixed
- Crash when filling a repair kit with more than one material alongside mods that recalculate the crafting result (such as Client Crafting) [#953]
- Arrows, fishing rods, and elytra not accepting a new rod, cord, or binding when swapping parts [#669, #639]
- Elytra accepting a coating, and blueprint tooltips listing coating for the elytra or cord twice [#639, #669]
- Silent Gear elytra being invisible when worn [#675]
- Two traits adding the same enchantment applying whichever came first instead of the higher level [#923]
- Ignite not placing fire [#844]
- Dispensers spitting out Silent Gear shears instead of using them [#938]
- Identical rings or bracelets not stacking their bonuses, with removing one removing both [#786, #676]
- Curios always staying on the player on death. They now follow Curios' normal drop rules, so they drop or go to corpse mods [#1015]
- Hammers and excavators mining around the block the player's eyes were looking at instead of the block being mined. This broke the wrong blocks in VR, and blocks broken by other mods' area mining (like Ensorcellation's Excavation) started new areas, which recursed until the game crashed [#650]
- Salvager needing every output slot to be empty before salvaging the next item. Results now stack with matching items, and it waits for room instead of destroying results that don't fit [#612]
- Salvaging parts giving back materials that can't be salvaged (`can_salvage` set to false) [#931]
- Gear with a red card stopping at 1 durability and never counting as broken, so it kept working at full strength forever. It now breaks like a vanilla item [#966]
- Salvaging gear giving back its red card. The red card is now used up [#966]
- Gear repaired from a broken state by other mods (anvils, mending) staying without its traits until it was changed again. Shields and shears now also update when they break or are repaired
- Attribute modifiers from different traits on the same attribute replacing each other instead of stacking [#876]
- One invalid material, part, or trait file failing the whole datapack, which stopped worlds from loading. Invalid files are now skipped, logged, and listed in chat on login [#978]
- ConcurrentModificationException when traits or parts are reloaded while another thread reads them [#926]
- Gear being destroyed instead of breaking when a trait such as brittle added damage, or when it was damaged while using it (such as sickles cutting plants), even with `breaks_permanently` turned off [#962, #964, #666]

## [1.20.1-3.6.7] - 2025-08-28
### Fixed
- Items loses Apotheosis affixes when crafted into gear items (RogeVenham) [#825]
- CME in StatGearKey (Kevok93) [#833]

## [1.20.1-3.6.4] - 2024-06-18
### Fixed
- Possible fix for ConcurrentModificationException in PartGearKey

## [1.20.1-3.6.3] - 2024-03-20
### Fixed
- The patch from last version sometimes crashing, specifically if a file with a missing harvest tier has the old harvest level stat given as a JSON object. [#660]
  - Again, this patch will be removed no later than Minecraft 1.21, at which point harvest tiers _must_ be used.

## [1.20.1-3.6.2] - 2024-03-19
### Added
- A temporary compatibility patch to make pre-3.6.0 material JSON files load. This should allow most mods and data packs to function like they did before. A "material has no harvest tier" warning will be logged for each material that has a "guessed" harvest tier.
  - This will be removed no later than Minecraft 1.21

## [1.20.1-3.6.1] - 2024-03-17
Please read the changes for 3.6.0 as well!
### Changed
- Added resource ID and pack name to error messages related to loading of materials, parts, and traits. This should help track down mods and data packs that are not updated for 3.6.0.

## [1.20.1-3.6.0] - 2024-03-16
MAJOR BREAKING CHANGE! Please read...
### Changed
- BREAKING: Replaced the harvest level stat with a harvest tier property. This is a **breaking change** for mods and data packs! This change should fix compatibility with mods that add their own `Tier`s for block harvest checks.
  - To fix material JSON files, simply add a `harvest_tier` property to the root of the file (same level as `type` and `simple`). The value is a string, which is the name of the Tier, such as `minecraft:iron`.
### Fixed
- Added a proper texture and localized name for Coating Smithing Template

## [1.20.1-3.5.4] - 2024-02-24
### Added
- Some missing item descriptions in JEI (msueberkrueb) [#648]
### Fixed
- Netherwood saplings not growing. They can now be grown on dirt or netherrack. (gamehunt) [#657, fixes #636]

## [1.20.1-3.5.3] - 2023-12-25
### Fixed
- Salvagers checking recipes even with no input items, causing lag [#641]
- No animations on bows and slingshots [#613]
- Saw model held strangely in third person

## [1.20.1-3.5.2] - 2023-11-14
### Fixed
- Silent Gear loot not generating in chests or dropping from mobs [#637, #625]
- Crossbow model positioning (LuXeZs) [#634]
- Dummy tool/armor tier configs resetting on load (medsal15) [#635]

## [1.20.1-3.5.1] - 2023-09-03
### Fixed
- Elytra being equipped to curios back slot crashing the game [#616, #611]
- Broken elytra still allowing flight [#511]

## [1.20.1-3.5.0] - 2023-06-19
- Updated for Minecraft 1.20.1. Incomplete, but playable.
- Armor trims are not working. More research is required...
### Changed
- Applying a coating now requires a Coating Smithing Template in the smithing table

## [3.4.1] - 2023-06-09
### Changed
- Added a color cache for gear item models, which should improve performance [#566, #599, #602]

## [3.4.0] - 2023-05-18
- Updated for Minecraft 1.19.4

## [3.3.0] - 2023-03-21
- Updated for Minecraft 1.19.3

## [3.2.5] - 2023-02-15
### Fixed
- Set EMPTY stack size crash [#584]

## [3.2.4] - 2023-02-05
### Added
- Turkish translation (vemamr)
### Fixed
- Not being able to throw tridents when playing on a server [#575]
- Mattocks not being effective on crimson/warped stems and netherwood [#526]
- Tridents not losing durability when thrown

## [3.2.3] - 2023-01-29
### Fixed
- Bonemeal on grass blocks creating wild flax instead of flowers [#540]

## [3.2.2] - 2023-01-28
### Added
- Hoes! They're just hoes. They till dirt and stuff. Enjoy.
- Compound materials now display their synergy value
### Changed
- Paxels can now strip logs and perform all axe tool actions [#227]
- Vanilla netherite items can now be converted into equivalent gear items like other tools and armor
### Fixed
- Fragments now have a temporary model [#551]

## [3.2.1] - 2023-01-23
### Fixed
- Not being able to join servers due to changes made in 3.2.0 [#581]

## [3.2.0] - 2023-01-21
### Fixed
- Curios (rings, bracelets) with the Brilliant trait not warding off piglins
- The `silentgear:set_parts` loot function has been updated. It can now be used to set materials, even with modifiers (grade, starcharged).

## [3.1.5] - 2023-01-01
### Fixed
- Possible error when a gear item determines which model to use [#572]

## [3.1.4] - 2022-12-30
### Added
- Metal Alloyer recipes for blaze gold ingots and crimson steel ingots (they're cheaper!)
### Changed
- Elytra blueprint and template recipes no longer require netherite ingots (they use gold ingots instead)
### Fixed
- Compounder recipes with less than 4 ingredients not showing up in JEI (dimerald, etc.) [#570, #562, #552]
- Add colors to gear part models. Removed "TEMP MDL" layer even though the models are still temporary.

## [3.1.3] - 2022-12-24
### Changed
- Most tools can now display tip upgrades and grips on their models
- Materials using "lc" main textures should now display properly for most tools
### Fixed
- Tooltip cycle keys (Z/C) not working correctly [#567]
- Missing translation for potted netherwood sapling (ochotonida) [#536]
- Gear models not displaying their coating color
- Yet another attempt at working around DataResource crashes...

## [3.1.2] - 2022-12-22
### Fixed
- Another attempt at working around DataResource crashes

## [3.1.1] - 2022-12-17
### Fixed
- More block transparency issues [#537, #565]
- Add deprecated version of DataResource to fix compatibility issues with other mods

## [3.1.0] - 2022-12-09
### Changed
- Refactored some API classes

## [3.0.8] - 2022-12-06
### Fixed
- Potential fix for crash on login [#558]
- Add missing translation for Bending trait

## [3.0.7] - 2022-11-19
### Added
- Back slot for Curios
### Changed
- Replaced the new temporary shield model with the 1.18 model
### Fixed
- Caelus integration [#542]

## [3.0.6] - 2022-11-06
### Fixed
- Bort ores being impossible to find (new generation settings only affect new chunks) [#541]

## [3.0.5] - 2022-10-28
### Added
- Config options to set the dummy item tier and armor material for gear items. This can be used to work around mod compatibility bugs in some cases. [from 2.10.16 for MC 1.18.2]
### Fixed
- Possible fix for "unknown trait" error for existing traits [#545]

## [3.0.4] - 2022-10-05
### Changed
- Improved the temporary models for gear items [#538]
- Example gear items in creative menu are now made with specific materials, instead of random ones

## [3.0.3] - 2022-09-28
### Added
- The `/sgear_grade command` added in 2.10.15
- `silentgear:material` recipe ingredient improvements from 2.10.15
### Fixed
- Transparency issues with some blocks [#537]

## [3.0.2] - 2022-09-25
### Changed
- Replaced gear-damaging recipes with temporary substitutes
### Fixed
- Some issues with JEI plugin

## [3.0.1] - 2022-09-22
### Changed
- Tweaking material stats and traits. Notably, rods and other upgrade parts no longer get durability modifiers.
- Temp models for gear items now match the color of the main part

## [3.0.0] - 2022-09-20
Minecraft 1.19.2 port. Beginning of a compatibility-breaking overhaul.
### Added
- Blackstone crimson iron ore (behaves just like crimson iron ore, but spawns exclusively in blackstone)
- Bending trait
### Removed
- Long rod
- Some pointless and outdated advancements
### Changed
- Ore generation is now handled with data files. World generation config settings removed.
- "Enchantability" and "chargeability" stats renamed to "enchantment value" and "charging value"
