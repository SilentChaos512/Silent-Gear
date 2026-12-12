> **Applies to:** versions before Silent Gear 4 (last updated January 2021), with several add-on mods installed. For Silent Gear 4, see [Traits (1.21.x)](Traits-(1.21.x)).

# Traits

Generated in-game by `sgear_traits dump_md` command on 2021/01/09 20:31:48

This data may or may not be accurate depending on the mod pack you are playing and the mods or data packs installed.

## Data Sources

The following mods and data packs have added traits to the output. Running the dump command yourself may produce different results.

- Silent Gear (silentgear)
- Silent's Gems 3 (silentgems)
- DragonGear (iafgear)
- Mana Gear (managear)

## Trait Types

These are trait serializers. You can define custom instances of these types using data packs.
Code for traits and their serializers can be found in `net.silentchaos512.gear.gear.trait`.

Note that "simple" traits are often used where custom code is required.
They are not especially useful when just defined by a data pack.

- `silentgear:bonus_drops` _(net.silentchaos512.gear.gear.trait.BonusDropsTrait)_
- `silentgear:stat_modifier_trait` _(net.silentchaos512.gear.gear.trait.StatModifierTrait)_
- `iafgear:defense_trait` _(info.partonetrain.iafgear.trait.DefenseTrait)_
- `silentgems:runic` _(net.silentchaos512.gems.trait.RunicTrait)_
- `silentgear:nbt_trait` _(net.silentchaos512.gear.gear.trait.NBTTrait)_
- `silentgear:target_effect` _(net.silentchaos512.gear.gear.trait.TargetEffectTrait)_
- `managear:mana` _(info.partonetrain.managear.trait.ManaTrait)_
- `iafgear:dragon_damage_trait` _(info.partonetrain.iafgear.trait.DragonDamageTrait)_
- `silentgear:attribute_trait` _(net.silentchaos512.gear.gear.trait.AttributeTrait)_
- `managear:manaburst` _(info.partonetrain.managear.trait.ManaBurstTrait)_
- `iafgear:myrmex_damage_trait` _(info.partonetrain.iafgear.trait.MyrmexDamageTrait)_
- `silentgear:cancel_effects` _(net.silentchaos512.gear.gear.trait.CancelEffectsTrait)_
- `silentgear:damage_type_trait` _(net.silentchaos512.gear.gear.trait.DamageTypeTrait)_
- `silentgear:potion_effect_trait` _(net.silentchaos512.gear.gear.trait.PotionEffectTrait)_
- `silentgear:block_filler` _(net.silentchaos512.gear.gear.trait.BlockFillerTrait)_
- `silentgear:synergy` _(net.silentchaos512.gear.gear.trait.SynergyTrait)_
- `iafgear:phantasmal_trait` _(info.partonetrain.iafgear.trait.PhantasmalTrait)_
- `silentgems:persistence` _(net.silentchaos512.gems.trait.PersistenceTrait)_
- `silentgear:durability_trait` _(net.silentchaos512.gear.gear.trait.DurabilityTrait)_
- `iafgear:tide_guardian_trait` _(info.partonetrain.iafgear.trait.TideGuardianTrait)_
- `silentgear:enchantment_trait` _(net.silentchaos512.gear.gear.trait.EnchantmentTrait)_
- `silentgear:simple_trait` _(net.silentchaos512.gear.gear.trait.SimpleTrait)_
- `silentgear:block_placer` _(net.silentchaos512.gear.gear.trait.BlockPlacerTrait)_

## List of Traits
### [Accelerate](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/accelerate.json)
- Gains harvest speed, attack speed, and ranged speed as damaged
- Found On:
  - Materials: **Azure Electrum** _(Main, Tool Rod)_
- ID: `silentgear:accelerate`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Extra Info:
  - Ranged Speed: 0.01 * level * damage
  - Attack Speed: 0.01 * level * damage
  - Harvest Speed: 2.0 * level * damage

### [Adamant](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/adamant.json)
- Armor increases damage resistance, tools deal more damage to mobs with a base health of more than 10 hearts
- Found On:
  - Materials: **Adamantium** _(Main)_, **Tanzanite** _(Main)_
- ID: `silentgear:adamant`
- Type: `silentgear:potion_effect_trait`
- Max Level: 5
- Extra Info:
  - armor
    - Resistance: [1, 1, 1, 2] (by armor piece count)

### Aerial
- Reduces mining speed penalty when airborne
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/aerial`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Ancient](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/ancient.json)
- Increases XP dropped by blocks and mobs
- Found On:
  - Materials: **Ammolite** _(Main)_, **Coral** _(Main)_, **End Stone** _(Main, Tool Rod)_, **Phantom Membrane** _(Grip)_, **Stone** _(Main)_
- ID: `silentgear:ancient`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Aquatic](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/aquatic.json)
- Full set of armor gives water breathing, deals more damage to aquatic mobs
- Found On:
  - Materials: **Aquamarine** _(Main)_, **Prismarine** _(Coating)_
- ID: `silentgear:aquatic`
- Type: `silentgear:potion_effect_trait`
- Max Level: 5
- Extra Info:
  - armor
    - Water Breathing: [1] (requires full set of armor)

### Aquatic
- Reduces mining speed penalty when underwater
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/aquatic`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Bastion](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/bastion.json)
- Provides bonus armor
- Found On:
  - Materials: **Diamond** _(Adornment)_
- ID: `silentgear:bastion`
- Type: `silentgear:attribute_trait`
- Max Level: 5
- Extra Info:
  - all
    - minecraft:generic.armor: ADDITION [1.0, 2.0, 3.0, 4.0, 5.0]

### [Brilliant](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/brilliant.json)
- Shiny! Piglin like.
- Found On:
  - Materials: **Blaze Gold** _(Main)_, **material.silentgems.chaos_gold** _(Main)_, **Gold** _(Main)_, **Mythril** _(Main)_, **Terrasteel** _(Main)_
- ID: `silentgear:brilliant`
- Type: `silentgear:simple_trait`
- Max Level: 1

### [Brittle](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/brittle.json)
- Gear sometimes takes extra damage (cancels with Malleable)
- Found On:
  - Materials: **Agate** _(Main)_, **Alexandrite** _(Main)_, **Amber** _(Main)_, **Amethyst** _(Main)_, **Ametrine** _(Main)_, **Ammolite** _(Main)_, **Apatite** _(Main)_, **Aquamarine** _(Main)_, **Basalt** _(Main, Tool Rod)_, **Benitoite** _(Main)_, **Black Diamond** _(Main)_, **Blackstone** _(Main, Tool Rod)_, **Carnelian** _(Main)_, **Cat's Eye** _(Main)_, **Chrysoprase** _(Main)_, **Citrine** _(Main)_, **Coral** _(Main)_, **Diamond** _(Main, Tool Rod, Tip Upgrade)_, **Emerald** _(Main, Tool Rod, Tip Upgrade)_, **Euclase** _(Main)_, **Flint** _(Tool Rod)_, **Fluorite** _(Main)_, **Garnet** _(Main)_, **Green Sapphire** _(Main)_, **Heliodor** _(Main)_, **Iolite** _(Main)_, **Jade** _(Main)_, **Jasper** _(Main)_, **Kunzite** _(Main)_, **Kyanite** _(Main)_, **Lepidolite** _(Main)_, **Malachite** _(Main)_, **Moldavite** _(Main)_, **Moonstone** _(Main)_, **Morganite** _(Main)_, **Obsidian** _(Tool Rod)_, **Onyx** _(Main)_, **Onyx** _(Main)_, **Opal** _(Main)_, **Pearl** _(Main)_, **Peridot** _(Main)_, **Phosphophyllite** _(Main)_, **Pyrope** _(Main)_, **Quartz** _(Tool Rod)_, **Rose Quartz** _(Main)_, **Ruby** _(Main)_, **Sapphire** _(Main)_, **Sodalite** _(Main)_, **Spinel** _(Main)_, **Stone** _(Tool Rod)_, **Sunstone** _(Main)_, **Tanzanite** _(Main)_, **Tektite** _(Main)_, **Terracotta** _(Main, Tool Rod)_, **Topaz** _(Main)_, **Turquoise** _(Main)_, **Yellow Diamond** _(Main)_, **Zircon** _(Main)_
- ID: `silentgear:brittle`
- Type: `silentgear:durability_trait`
- Max Level: 5
- Cancels With: `silentgear:malleable`
- Extra Info:
  - 1.0 damage with a 10% chance per level

### [Bulky](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/bulky.json)
- TODO, not tested
- Found On:
  - Materials: Nothing
- ID: `silentgear:bulky`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Extra Info:
  - Attack Speed: -0.075 * level * damage

### Chaotic
- Generates chaos when used
- Found On:
  - Materials: **material.silentgems.chaos_gold** _(Main)_, **Chaos Iron** _(Main)_, **material.silentgems.chaos_silver** _(Main)_, **Onyx** _(Main)_
- ID: `silentgems:chaotic`
- Type: `silentgear:simple_trait`
- Max Level: 5

### Chill
- trait.silentgems.chill.desc
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/chill`
- Type: `silentgear:simple_trait`
- Max Level: 3

### [Chilled](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/chilled.json)
- Deals more damage to Nether and fire-immune mobs
- Found On:
  - Materials: **Sodalite** _(Main)_, **Turquoise** _(Main)_
- ID: `silentgear:chilled`
- Type: `silentgear:damage_type_trait`
- Max Level: 5

### [Chipping](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/chipping.json)
- Reduces armor or increases harvest speed as gear is damaged
- Found On:
  - Materials: **Basalt** _(Main, Tool Rod)_, **Benitoite** _(Main)_, **Bone** _(Main)_, **Dragon Bone** _(Main)_, **Hardened End Stone** _(Main)_, **Hardened Netherrack** _(Main)_, **Hardened Stone** _(Main)_, **Heliodor** _(Main)_, **Morganite** _(Main)_, **Obsidian** _(Tool Rod)_, **Onyx** _(Main)_, **Quartz** _(Tip Upgrade)_, **Rose Quartz** _(Main)_, **Terracotta** _(Main)_
- ID: `silentgear:chipping`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Extra Info:
  - Armor: -0.075 * level * damage * value
  - Harvest Speed: 0.25 * level * damage * value

### [Confetti!](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/confetti.json)
- I like big boom boom
- Found On:
  - Materials: Nothing
- ID: `silentgear:confetti`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Crackler](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/crackler.json)
- Creates and places basalt at the cost of durability
- Found On:
  - Materials: Nothing
- ID: `silentgear:crackler`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: minecraft:basalt
  - Durability Cost: 3

### Critical
- Adds a chance of regular attacks being critical hits
- Found On:
  - Materials: **Ametrine** _(Main)_, **Malachite** _(Main)_, **Opal** _(Main)_
- ID: `silentgems:critical`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Crude](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/crude.json)
- Reduces synergy (cancels with Synergy Boost)
- Found On:
  - Materials: **Rough Wood** _(Tool Rod)_
- ID: `silentgear:crude`
- Type: `silentgear:synergy`
- Max Level: 5
- Cancels With: `silentgear:synergistic`, `silentgear:rustic`
- Extra Info:
  - Please read [this page](https://github.com/SilentChaos512/Silent-Gear/wiki/Synergy) for more information on synergy
  - -0.04 synergy if greater than 0%

### [Crushing](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/crushing.json)
- Increases armor or decreases attack damage as gear is damaged
- Found On:
  - Materials: **Black Diamond** _(Main)_, **Jade** _(Main)_, **Obsidian** _(Main)_, **Quartz** _(Main)_, **Spinel** _(Main)_, **Stone** _(Tool Rod)_, **Terracotta** _(Tool Rod)_
- ID: `silentgear:crushing`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Extra Info:
  - Armor: 0.05 * level * damage * value
  - Attack Damage: -0.1667 * level * damage * value

### [Cure Poison](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/cure_poison.json)
- Removes poison effect when equipped
- Found On:
  - Materials: Nothing
- ID: `silentgear:cure_poison`
- Type: `silentgear:cancel_effects`
- Max Level: 1
- Extra Info:
  - Cancels these effects: `minecraft:poison`

### [Cure Wither](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/cure_wither.json)
- Removes wither effect when equipped
- Found On:
  - Materials: Nothing
- ID: `silentgear:cure_wither`
- Type: `silentgear:cancel_effects`
- Max Level: 1
- Extra Info:
  - Cancels these effects: `minecraft:wither`

### [Cursed](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/cursed.json)
- Reduces luck, how unfortunate
- Found On:
  - Materials: Nothing
- ID: `silentgear:cursed`
- Type: `silentgear:attribute_trait`
- Max Level: 7
- Cancels With: `silentgear:lucky`
- Extra Info:
  - Please see the extra info on the Lucky trait and this wiki page: https://minecraft.gamepedia.com/Luck
  - all/mainhand
    - minecraft:generic.luck: ADDITION [-0.5, -1.0, -1.5, -2.0, -3.0, -4.0, -5.0]
  - all/offhand
    - minecraft:generic.luck: ADDITION [-0.5, -1.0, -1.5, -2.0, -3.0, -4.0, -5.0]

### Diver
- Grants Water Breathing
- Found On:
  - Materials: **Serpent Scales** _(Main)_
- ID: `iafgear:diver`
- Type: `silentgear:potion_effect_trait`
- Max Level: 1
- Extra Info:
  - armor
    - Water Breathing: [1] (by trait level)

### Dragonfire
- Deals more damage to Ice Dragons
- Found On:
  - Materials: **Fire Blood** _(Coating)_
- ID: `iafgear:dragondamage_fire`
- Type: `iafgear:dragon_damage_trait`
- Max Level: 1
- Cancels With: `iafgear:dragondamage_ice`, `iafgear:dragondamage_lightning`
- Extra Info:
Sets fire to target for 15 seconds and deals 13.5 damage to Ice Dragons

### Dragonfreeze
- Deals more damage to Fire Dragons
- Found On:
  - Materials: **Ice Blood** _(Coating)_
- ID: `iafgear:dragondamage_ice`
- Type: `iafgear:dragon_damage_trait`
- Max Level: 1
- Cancels With: `iafgear:dragondamage_lightning`, `iafgear:dragondamage_fire`
- Extra Info:
Freezes target for 300 seconds and deals 13.5 damage to Fire Dragons

### Dragonlightning
- Deals more damage to both Ice Dragons and Fire Dragons
- Found On:
  - Materials: **Lightning Blood** _(Coating)_
- ID: `iafgear:dragondamage_lightning`
- Type: `iafgear:dragon_damage_trait`
- Max Level: 1
- Cancels With: `iafgear:dragondamage_ice`, `iafgear:dragondamage_fire`
- Extra Info:
Strikes target with lightning and deals 9.5 damage to Fire or Ice Dragons

### Entropy
- Increases block breaking speed based on chaos levels
- Found On:
  - Materials: **Chaos Iron** _(Main)_, **Citrine** _(Main)_
- ID: `silentgems:entropy`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Eroded](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/eroded.json)
- Increases harvest speed and reduces attack damage as gear is damaged
- Found On:
  - Materials: **Netherrack** _(Main, Tool Rod)_, **Onyx** _(Main)_, **Spinel** _(Main)_
- ID: `silentgear:eroded`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Cancels With: `silentgear:jagged`
- Extra Info:
  - Harvest Speed: 0.15 * level * damage * value
  - Attack Damage: -0.15 * level * damage * value

### [Fiery](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/fiery.json)
- Adds Fire Aspect or Flame to appropriate gear
- Found On:
  - Materials: **Blaze Gold** _(Tip Upgrade)_, **Carnelian** _(Main)_, **Crimson Iron** _(Tip Upgrade)_, **Garnet** _(Main)_
- ID: `silentgear:fiery`
- Type: `silentgear:enchantment_trait`
- Max Level: 2
- Extra Info:
  - ranged_weapon
    - minecraft:flame: [1]
  - melee_weapon
    - minecraft:fire_aspect: [1, 2]

### Flame Aura
- Armor gives fire resistance (full set)
- Found On:
  - Materials: Nothing
- ID: `silentgems:flame_aura`
- Type: `silentgear:potion_effect_trait`
- Max Level: 1
- Extra Info:
  - armor
    - Fire Resistance: [1] (requires full set of armor)

### [Flame Ward](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/flame_ward.json)
- Gives fire resistance on armor (full set only)
- Found On:
  - Materials: **Crimson Steel** _(Main)_, **Pyrope** _(Main)_
- ID: `silentgear:flame_ward`
- Type: `silentgear:potion_effect_trait`
- Max Level: 1
- Extra Info:
  - armor
    - Fire Resistance: [1] (requires full set of armor)

### [Flammable](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/flammable.json)
- Takes damage when on fire and can be used as fuel
- Found On:
  - Materials: **Wooden** _(Main)_
- ID: `silentgear:flammable`
- Type: `silentgear:simple_trait`
- Max Level: 1

### [Flexible](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/flexible.json)
- Gear occasionally takes less damage (cancels with Brittle)
- Found On:
  - Materials: **Azure Electrum** _(Tool Rod)_, **Azure Silver** _(Tool Rod)_, **Blaze Gold** _(Tool Rod)_, **Bone** _(Tool Rod)_, **Deathworm Chitin** _(Main)_, **Flax** _(Binding)_, **material.silentgems.gilded_string** _(Bowstring, Binding)_, **Leather** _(Grip, Lining)_, **Netherrack** _(Main, Tool Rod)_, **Netherwood** _(Main, Tool Rod)_, **Sinew** _(Bowstring, Binding)_, **String** _(Binding)_, **Witherbone** _(Tool Rod)_, **Wooden** _(Main, Tool Rod)_, **Wool** _(Grip, Lining)_
- ID: `silentgear:flexible`
- Type: `silentgear:durability_trait`
- Max Level: 5
- Cancels With: `silentgear:brittle`
- Extra Info:
  - -1.0 damage with a 5% chance per level

### [Floatstoner](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/floatstoner.json)
- Creates and places end stone at the cost of durability
- Found On:
  - Materials: Nothing
- ID: `silentgear:floatstoner`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: minecraft:end_stone
  - Durability Cost: 3

### Focus
- Increases magic damage by 5% per level
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/magic_damage`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 10
- Extra Info:
  - Magic Damage: 0.05 * level * value

### [Gold Digger](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/gold_digger.json)
- Sometimes increases nugget drops when mining
- Found On:
  - Materials: Nothing
- ID: `silentgear:gold_digger`
- Type: `silentgear:bonus_drops`
- Max Level: 5
- Extra Info:
  - 15% chance per level of dropping 50% more of `forge:nuggets` (tag)

### [Hard](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/hard.json)
- Increases harvest speed or decreases ranged damage as item is damaged (cancels with Soft)
- Found On:
  - Materials: **Blackstone** _(Main, Tool Rod)_, **Crimson Iron** _(Main)_, **Crimson Steel** _(Main)_
- ID: `silentgear:hard`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Cancels With: `silentgear:soft`
- Extra Info:
  - Ranged Damage: -0.1 * level * damage * value
  - Harvest Speed: 0.05 * level * damage * value

### Harden
- Increases armor by 5% per level
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/armor`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 10
- Extra Info:
  - Armor: 0.05 * level * value

### [Heavy](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/heavy.json)
- Armor decreases movement speed
- Found On:
  - Materials: **Adamantium** _(Main)_
- ID: `silentgear:heavy`
- Type: `silentgear:attribute_trait`
- Max Level: 5
- Cancels With: `silentgear:light`
- Extra Info:
  - armor/head
    - minecraft:generic.movement_speed: MULTIPLY_BASE [-0.01, -0.02, -0.03, -0.04, -0.05]
  - armor/feet
    - minecraft:generic.movement_speed: MULTIPLY_BASE [-0.01, -0.02, -0.03, -0.04, -0.05]
  - armor/legs
    - minecraft:generic.movement_speed: MULTIPLY_BASE [-0.01, -0.02, -0.03, -0.04, -0.05]
  - armor/chest
    - minecraft:generic.movement_speed: MULTIPLY_BASE [-0.01, -0.02, -0.03, -0.04, -0.05]

### [Holy](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/holy.json)
- Deals extra damage to the undead
- Found On:
  - Materials: **Lapis Lazuli** _(Tip Upgrade)_
- ID: `silentgear:holy`
- Type: `silentgear:damage_type_trait`
- Max Level: 5

### Ice Aura
- Armor gives insulated effect (full set)
- Found On:
  - Materials: Nothing
- ID: `silentgems:ice_aura`
- Type: `silentgear:potion_effect_trait`
- Max Level: 1
- Extra Info:
  - armor
    - Insulated: [1] (requires full set of armor)

### Icy
- Enchants weapons with Ice Aspect
- Found On:
  - Materials: **Fluorite** _(Main)_
- ID: `silentgems:icy`
- Type: `silentgear:enchantment_trait`
- Max Level: 2
- Extra Info:
  - melee_weapon
    - silentgems:ice_aspect: [1, 2]

### [Ignite](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/ignite.json)
- Lights blocks on fire at a small durability cost
- Found On:
  - Materials: Nothing
- ID: `silentgear:ignite`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: minecraft:fire
  - Durability Cost: 1

### [Imperial](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/imperial.json)
- Sometimes increases gem drops when mining
- Found On:
  - Materials: Nothing
- ID: `silentgear:imperial`
- Type: `silentgear:bonus_drops`
- Max Level: 5
- Extra Info:
  - 8% chance per level of dropping 100% more of `forge:gems` (tag)

### Imperial
- Increases gem drops when mining
- Found On:
  - Materials: **Alexandrite** _(Main)_, **Amethyst** _(Main)_, **Apatite** _(Main)_, **Ruby** _(Main)_, **Sapphire** _(Main)_
- ID: `silentgems:imperial`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Indestructible](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/indestructible.json)
- Prevents durability loss
- Found On:
  - Materials: Nothing
- ID: `silentgear:indestructible`
- Type: `silentgear:simple_trait`
- Max Level: 1

### Ironclad
- Armor gives damage resistance effect (full set)
- Found On:
  - Materials: **Pearl** _(Main)_
- ID: `silentgems:ironclad`
- Type: `silentgear:potion_effect_trait`
- Max Level: 1
- Extra Info:
  - armor
    - Resistance: [1] (requires full set of armor)

### [Jabberwocky](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/jabberwocky.json)
- ’Twas brillig, and the slithy toves / Did gyre and gimble in the wabe
- Found On:
  - Materials: Nothing
- ID: `silentgear:jabberwocky`
- Type: `silentgear:simple_trait`
- Max Level: 1

### [Jagged](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/jagged.json)
- Increases attack damage or decreased ranged damage as item is damaged
- Found On:
  - Materials: **Blackstone** _(Main, Tool Rod)_, **End Stone** _(Main, Tool Rod)_, **Flint** _(Main, Tool Rod)_, **Jade** _(Main)_, **Netherwood** _(Main)_, **Obsidian** _(Main)_, **Onyx** _(Main)_, **Quartz** _(Main, Tip Upgrade)_, **Tektite** _(Main)_, **Wooden** _(Main)_
- ID: `silentgear:jagged`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Cancels With: `silentgear:eroded`
- Extra Info:
  - Ranged Damage: -0.1667 * level * damage * value
  - Attack Damage: 0.1667 * level * damage * value

### [Kitty Vision](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/kitty_vision.json)
- Gives night vision on helmets
- Found On:
  - Materials: Nothing
- ID: `silentgear:kitty_vision`
- Type: `silentgear:potion_effect_trait`
- Max Level: 1
- Extra Info:
  - helmet
    - Night Vision: [1] (by trait level)

### [Light](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/light.json)
- Armor increases movement speed
- Found On:
  - Materials: **Azure Electrum** _(Main)_, **Mythril** _(Main)_, **Phantom Membrane** _(Lining)_
- ID: `silentgear:light`
- Type: `silentgear:attribute_trait`
- Max Level: 5
- Cancels With: `silentgear:heavy`
- Extra Info:
  - armor/head
    - minecraft:generic.movement_speed: MULTIPLY_BASE [0.01, 0.02, 0.03, 0.04, 0.05]
  - armor/feet
    - minecraft:generic.movement_speed: MULTIPLY_BASE [0.01, 0.02, 0.03, 0.04, 0.05]
  - armor/legs
    - minecraft:generic.movement_speed: MULTIPLY_BASE [0.01, 0.02, 0.03, 0.04, 0.05]
  - armor/chest
    - minecraft:generic.movement_speed: MULTIPLY_BASE [0.01, 0.02, 0.03, 0.04, 0.05]

### Lighten
- Increases mining speed by 5% per level
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/harvest_speed`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 10
- Extra Info:
  - Harvest Speed: 0.05 * level * value

### Lightning Aura
- Armor gives grounded effect (full set)
- Found On:
  - Materials: **Yellow Diamond** _(Main)_
- ID: `silentgems:lightning_aura`
- Type: `silentgear:potion_effect_trait`
- Max Level: 1
- Extra Info:
  - armor
    - Grounded: [1] (requires full set of armor)

### [Lucky](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/lucky.json)
- Adds luck when held (this is not Fortune)
- Found On:
  - Materials: **Amethyst** _(Main)_, **Lapis Lazuli** _(Adornment, Tip Upgrade)_, **Morganite** _(Main)_
- ID: `silentgear:lucky`
- Type: `silentgear:attribute_trait`
- Max Level: 7
- Cancels With: `silentgear:cursed`
- Extra Info:
  - **Luck has nothing to do with the Fortune enchantment!** It affects loot from some loot tables, but not most. It does not increase drops from normal ores. Please read here for more information: https://minecraft.gamepedia.com/Luck
  - all/mainhand
    - minecraft:generic.luck: ADDITION [0.5, 1.0, 1.5, 2.0, 3.0, 4.0, 5.0]
  - all/offhand
    - minecraft:generic.luck: ADDITION [0.5, 1.0, 1.5, 2.0, 3.0, 4.0, 5.0]

### Luna
- Attacks sometimes deal more damage during the night
- Found On:
  - Materials: **Cat's Eye** _(Main)_, **Moonstone** _(Main)_
- ID: `silentgems:luna`
- Type: `silentgear:simple_trait`
- Max Level: 5
- Cancels With: `silentgems:sol`

### [Lustrous](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/lustrous.json)
- Tools gain a large harvest speed boost when in light
- Found On:
  - Materials: **Diamond** _(Main, Tool Rod, Tip Upgrade)_, **Glowstone** _(Tip Upgrade)_, **Rose Quartz** _(Main)_, **Sunstone** _(Main)_, **Topaz** _(Main)_
- ID: `silentgear:lustrous`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Magmatic](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/magmatic.json)
- Auto-smelting
- Found On:
  - Materials: **Crimson Steel** _(Tip Upgrade)_
- ID: `silentgear:magmatic`
- Type: `silentgear:simple_trait`
- Max Level: 1

### [Magnetic](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/magnetic.json)
- Pulls in nearby items
- Found On:
  - Materials: **Iron** _(Main, Tool Rod)_
- ID: `silentgear:magnetic`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Malleable](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/malleable.json)
- Gear sometimes takes less damage (cancels with Brittle)
- Found On:
  - Materials: **Azure Electrum** _(Main, Tip Upgrade)_, **Azure Silver** _(Main, Tip Upgrade)_, **Blaze Gold** _(Main)_, **material.silentgems.chaos_gold** _(Main)_, **Chaos Iron** _(Main)_, **material.silentgems.chaos_silver** _(Main)_, **Copper** _(Main)_, **Crimson Iron** _(Main, Tool Rod)_, **Crimson Steel** _(Main, Tool Rod)_, **Elementium** _(Main)_, **Gold** _(Main, Tool Rod, Tip Upgrade)_, **Iron** _(Main, Tip Upgrade)_, **Manasteel** _(Main)_, **Mythril** _(Main)_, **Silver** _(Main, Tool Rod)_, **Terrasteel** _(Main)_, **Tin** _(Main, Tool Rod)_
- ID: `silentgear:malleable`
- Type: `silentgear:durability_trait`
- Max Level: 5
- Cancels With: `silentgear:brittle`
- Extra Info:
  - -1.0 damage with a 10% chance per level

### Mana
- Repairs gear with mana (higher levels use more mana)
- Found On:
  - Materials: **Elementium** _(Main)_, **Manasteel** _(Main, Tip Upgrade)_, **Terrasteel** _(Main)_
- ID: `managear:mana`
- Type: `managear:mana`
- Max Level: 2
- Extra Info:
Mana I uses 60 mana per repair.
Mana II uses 100 mana per repair.

### Mana Burst
- Fires Mana Bursts on swing
- Found On:
  - Materials: **Terrasteel** _(Main, Tip Upgrade)_
- ID: `managear:manaburst`
- Type: `managear:manaburst`
- Max Level: 1
- Extra Info:
The Mana Burst is identical to that of a default, unenchanted Terra Blade. Uses 100 mana per burst.

### [Mighty](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/mighty.json)
- Gives strength and/or haste on tools based on trait level
- Found On:
  - Materials: **Quartz** _(Adornment)_
- ID: `silentgear:mighty`
- Type: `silentgear:potion_effect_trait`
- Max Level: 5
- Extra Info:
  - tool
    - Strength: [0, 0, 1, 1, 2] (by trait level)
    - Haste: [1, 1, 1, 2, 3] (by trait level)
  - curio
    - Haste: [1, 1, 2, 2, 3] (by trait level)

### [Moonwalker](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/moonwalker.json)
- I don't believe in gravity!
- Found On:
  - Materials: **Azure Silver** _(Main)_
- ID: `silentgear:moonwalker`
- Type: `silentgear:attribute_trait`
- Max Level: 5
- Extra Info:
  - boots/feet
    - forge:entity_gravity: MULTIPLY_BASE [-0.15, -0.3, -0.45000002, -0.6, -0.75]

### [Multi-break](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/multi_break.json)
- TODO, not coded
- Found On:
  - Materials: Nothing
- ID: `silentgear:multi_break`
- Type: `silentgear:simple_trait`
- Max Level: 5

### Myrmexian
- +4 damage against non-arthropods and deathworms
- Found On:
  - Materials: **Myrmex Chitin** _(Main)_
- ID: `iafgear:myrmex_damage`
- Type: `iafgear:myrmex_damage_trait`
- Max Level: 1

### [Organic](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/organic.json)
- Gains enchantability, but loses magic damage as the item is damaged
- Found On:
  - Materials: **String** _(Bowstring)_
- ID: `silentgear:organic`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Cancels With: `silentgear:eroded`
- Extra Info:
  - Magic Damage: -0.15 * level * damage * value
  - Enchantability: 0.1 * level * damage * value

### Persistence
- The item will slowly repair itself
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/persistence`
- Type: `silentgems:persistence`
- Max Level: 5

### Phantasmal
- Fires a spinning sword that travels through blocks
- Found On:
  - Materials: **Phantasmal Ingot** _(Coating)_
- ID: `iafgear:phantasmal`
- Type: `iafgear:phantasmal_trait`
- Max Level: 1
- Extra Info:
The projectile is identical to that of a default, unenchanted Phantasmal Sword.

### Pixilate
- Pixies may spawn when you are damaged
- Found On:
  - Materials: **Elementium** _(Main, Tip Upgrade)_
- ID: `managear:pixie`
- Type: `silentgear:attribute_trait`
- Max Level: 1
- Extra Info:
  - armor/head
    - botania:pixie_spawn_chance: ADDITION [0.11]
  - armor/feet
    - botania:pixie_spawn_chance: ADDITION [0.09]
  - tool/offhand
    - botania:pixie_spawn_chance: ADDITION [0.025]
  - armor/legs
    - botania:pixie_spawn_chance: ADDITION [0.15]
  - tool/mainhand
    - botania:pixie_spawn_chance: ADDITION [0.05]
  - armor/chest
    - botania:pixie_spawn_chance: ADDITION [0.17]

### Projectile Defense
- Increased protection from projectiles
- Found On:
  - Materials: **Troll Leather** _(Main)_
- ID: `iafgear:projectile_defense`
- Type: `iafgear:defense_trait`
- Max Level: 1
- Extra Info:
Prevents % amount of damage for the given damage type. Head: 10%, Chest: 30%, Legs: 20%, Feet: 10%

### [Racker](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/racker.json)
- Places netherrack at the cost of durability
- Found On:
  - Materials: **Jasper** _(Main)_
- ID: `silentgear:racker`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: minecraft:netherrack
  - Durability Cost: 3

### Racker
- Places netherrack at the cost of durability
- Found On:
  - Materials: Nothing
- ID: `silentgems:racker`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: minecraft:netherrack
  - Durability Cost: 1

### [Reach](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/reach.json)
- Increases block reach distance
- Found On:
  - Materials: **Emerald** _(Adornment)_
- ID: `silentgear:reach`
- Type: `silentgear:attribute_trait`
- Max Level: 5
- Extra Info:
  - all
    - forge:reach_distance: ADDITION [0.5, 1.0, 1.5, 2.0, 3.0]

### [Refractive](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/refractive.json)
- Place phantom lights when used
- Found On:
  - Materials: **Glowstone** _(Tip Upgrade)_, **Topaz** _(Main)_
- ID: `silentgear:refractive`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: silentgear:phantom_light
  - Durability Cost: 5

### Reinforce
- Increases max durability by 5% per level
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/durability`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 10
- Extra Info:
  - Armor Durability: 0.05 * level * value
  - Durability: 0.05 * level * value

### [Road Maker](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/road_maker.json)
- Turns dirt-like blocks into grass paths
- Found On:
  - Materials: Nothing
  - Parts: **Road Maker Upgrade**
- ID: `silentgear:road_maker`
- Type: `silentgear:block_filler`
- Max Level: 1
- Extra Info:
  - Fills with: minecraft:grass_path
  - Replaces
    - Block: minecraft:grass_block
    - Does not replace tile entities
  - Fill Area
    - X: 3 (+1)
    - Y: 1 (+0)
    - Z: 3 (+1)
    - On sneak: PASS
  - Durability Cost: 0.5

### Runic
- Deals additional magic damage, base on magic damage stat
- Found On:
  - Materials: **Amber** _(Main)_, **Lepidolite** _(Main)_
- ID: `silentgems:runic`
- Type: `silentgems:runic`
- Max Level: 1

### [Rustic](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/rustic.json)
- Increases synergy if it's 100% or less
- Found On:
  - Materials: **Tanzanite** _(Main)_, **Terracotta** _(Main, Tool Rod)_
- ID: `silentgear:rustic`
- Type: `silentgear:synergy`
- Max Level: 5
- Cancels With: `silentgear:synergistic`
- Extra Info:
  - Please read [this page](https://github.com/SilentChaos512/Silent-Gear/wiki/Synergy) for more information on synergy
  - +0.05 synergy if between 74% and 100%

### [Sharp](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/sharp.json)
- Gain harvest speed and attack damage as durability is lost
- Found On:
  - Materials: Nothing
- ID: `silentgear:sharp`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Extra Info:
  - Harvest Speed: 0.125 * level * damage * value
  - Attack Damage: 0.125 * level * damage * value

### Sharpen
- Increases attack damage by 5% per level
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/melee_damage`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 10
- Extra Info:
  - Attack Damage: 0.05 * level * value

### [Silky](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/silky.json)
- Adds Silk Touch to harvest tools
- Found On:
  - Materials: **Agate** _(Main)_, **Kunzite** _(Main)_
- ID: `silentgear:silky`
- Type: `silentgear:enchantment_trait`
- Max Level: 1
- Extra Info:
  - harvest_tool
    - minecraft:silk_touch: [1]

### Skull Collector
- trait.silentgems.skull_collector.desc
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/skull_collector`
- Type: `silentgear:simple_trait`
- Max Level: 5

### [Soft](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/soft.json)
- Reduces harvest speed as tool is damaged (cancels with Hard)
- Found On:
  - Materials: **Azure Silver** _(Main, Tip Upgrade)_, **Blaze Gold** _(Main, Tip Upgrade)_, **material.silentgems.chaos_gold** _(Main)_, **material.silentgems.chaos_silver** _(Main)_, **Copper** _(Main, Tool Rod)_, **Gold** _(Main, Tip Upgrade)_, **Mythril** _(Main, Tool Rod)_, **Silver** _(Main, Tool Rod)_, **Tin** _(Main, Tool Rod)_
- ID: `silentgear:soft`
- Type: `silentgear:stat_modifier_trait`
- Max Level: 5
- Cancels With: `silentgear:hard`
- Extra Info:
  - Harvest Speed: -0.15 * level * damage * value

### Sol
- Attacks sometimes deal more damage during the day
- Found On:
  - Materials: **Carnelian** _(Main)_, **Moldavite** _(Main)_, **Sunstone** _(Main)_
- ID: `silentgems:sol`
- Type: `silentgear:simple_trait`
- Max Level: 5
- Cancels With: `silentgems:luna`

### Sparking
- Enchants weapons with Lightning Aspect
- Found On:
  - Materials: **Zircon** _(Main)_
- ID: `silentgems:sparking`
- Type: `silentgear:enchantment_trait`
- Max Level: 2
- Extra Info:
  - melee_weapon
    - silentgems:lightning_aspect: [1, 2]

### [Spoon](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/spoon.json)
- Pickaxes can mine soil
- Found On:
  - Materials: Nothing
  - Parts: **Spoon Upgrade**
- ID: `silentgear:spoon`
- Type: `silentgear:simple_trait`
- Max Level: 1

### [Stellar](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/stellar.json)
- Armor gives speed and jump boost, items slowly repair themselves
- Found On:
  - Materials: **Iolite** _(Main)_, **Kyanite** _(Main)_
- ID: `silentgear:stellar`
- Type: `silentgear:potion_effect_trait`
- Max Level: 5
- Extra Info:
  - armor
    - Speed: [0, 1, 2, 3] (by armor piece count)
    - Jump Boost: [1, 2, 3, 4] (by armor piece count)

### Stinger
- Poisons the target for 10 seconds on hit
- Found On:
  - Materials: **Myrmex Stinger** _(Tip Upgrade)_
- ID: `iafgear:stinger`
- Type: `silentgear:target_effect`
- Max Level: 1
- Extra Info:
  - tool
    - Level 1:
      - effect.minecraft.poison x 2, Duration: 200

### [Swift Swim](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/swift_swim.json)
- Increases swim speed
- Found On:
  - Materials: **Prismarine** _(Adornment)_
- ID: `silentgear:swift_swim`
- Type: `silentgear:attribute_trait`
- Max Level: 5
- Extra Info:
  - all
    - forge:swim_speed: ADDITION [0.2, 0.4, 0.6, 0.8, 1.0]

### [Synergistic](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/synergistic.json)
- Gear gets a synergy bonus (if base value is more than 100%)
- Found On:
  - Materials: **Blaze Gold** _(Tool Rod)_, **Emerald** _(Main, Tool Rod, Tip Upgrade)_, **Flax** _(Bowstring)_, **Hardened End Stone** _(Main)_, **Hardened Netherrack** _(Main)_, **Hardened Stone** _(Main)_, **Phosphophyllite** _(Main)_, **Terrasteel** _(Main)_
- ID: `silentgear:synergistic`
- Type: `silentgear:synergy`
- Max Level: 5
- Cancels With: `silentgear:crude`
- Extra Info:
  - Please read [this page](https://github.com/SilentChaos512/Silent-Gear/wiki/Synergy) for more information on synergy
  - +0.04 synergy if greater than 100%

### [Terminus](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/terminus.json)
- Creates and places stone blocks when used
- Found On:
  - Materials: **Chrysoprase** _(Main)_, **Peridot** _(Main)_
- ID: `silentgear:terminus`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: minecraft:stone
  - Durability Cost: 3

### Tide Guardian
- Grants Strength when wet
- Found On:
  - Materials: **Serpent Scales** _(Main)_
- ID: `iafgear:tide_guardian`
- Type: `iafgear:tide_guardian_trait`
- Max Level: 1
- Extra Info:
When wet, gives 1 level of Strength for every gear with this trait equipped.

### [Turtle](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/turtle.json)
- Hold your breath for longer
- Found On:
  - Materials: **Turtle** _(Main)_
- ID: `silentgear:turtle`
- Type: `silentgear:simple_trait`
- Max Level: 1

### [Venom](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/venom.json)
- Poisons the target when attacked
- Found On:
  - Materials: Nothing
- ID: `silentgear:venom`
- Type: `silentgear:target_effect`
- Max Level: 5
- Extra Info:
  - tool
    - Level 1:
      - effect.minecraft.poison, Duration: 80
    - Level 2:
      - effect.minecraft.poison, Duration: 160
    - Level 3:
      - effect.minecraft.poison, Duration: 240
    - Level 4:
      - effect.minecraft.poison, Duration: 320
    - Level 5:
      - effect.minecraft.poison, Duration: 400

### [Vulcan](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/vulcan.json)
- Places obsidian at a high durability cost
- Found On:
  - Materials: Nothing
- ID: `silentgear:vulcan`
- Type: `silentgear:block_placer`
- Max Level: 1
- Extra Info:
  - Places: minecraft:obsidian
  - Durability Cost: 20
  - Cooldown: 100

### Warm
- trait.silentgems.warm.desc
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/warm`
- Type: `silentgear:simple_trait`
- Max Level: 3

### trait.iafgear.dragonprotection
- trait.iafgear.dragonprotection.desc
- Found On:
  - Materials: **Dragon Scales** _(Main)_
- ID: `iafgear:dragon_defense`
- Type: `iafgear:defense_trait`
- Max Level: 1
- Extra Info:
Prevents % amount of damage for the given damage type. Head: 10%, Chest: 30%, Legs: 20%, Feet: 10%

### [trait.silentgear.nc_radiation_protection](https://github.com/SilentChaos512/Silent-Gear/tree/1.16.x/src/generated/resources/data/silentgear/silentgear_traits/nc_radiation_protection.json)
- trait.silentgear.nc_radiation_protection.desc
- Found On:
  - Materials: Nothing
- ID: `silentgear:nc_radiation_protection`
- Type: `silentgear:nbt_trait`
- Max Level: 5

### trait.silentgems.coffee_pot
- trait.silentgems.coffee_pot.desc
- Found On:
  - Materials: Nothing
- ID: `silentgems:soul/coffee_pot`
- Type: `silentgear:simple_trait`
- Max Level: 1

