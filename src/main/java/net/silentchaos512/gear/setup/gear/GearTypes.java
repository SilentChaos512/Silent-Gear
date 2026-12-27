package net.silentchaos512.gear.setup.gear;

import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.property.GearPropertyGroups;
import net.silentchaos512.gear.item.gear.GearArrowItem;
import net.silentchaos512.gear.setup.SgRegistries;

public class GearTypes {
    public static final DeferredRegister<GearType> REGISTRAR = DeferredRegister.create(SgRegistries.GEAR_TYPE.key(), SilentGear.MOD_ID);

    public static final DeferredHolder<GearType, GearType> NONE = REGISTRAR.register("none",
            () -> GearType.Builder.of()
                    .setNoRepairs()
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> ALL = REGISTRAR.register("all",
            () -> GearType.Builder.of()
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL
                    )
                    .requiredParts(PartTypes.MAIN)
                    .build()
    );

    // Common parents
    public static final DeferredHolder<GearType, GearType> TOOL = REGISTRAR.register("tool",
            () -> GearType.Builder.of(ALL)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL,
                            GearPropertyGroups.HARVEST,
                            GearPropertyGroups.ATTACK
                    )
                    .requiredParts(PartTypes.MAIN, PartTypes.ROD)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> CORDED_TOOL = REGISTRAR.register("corded_tool",
            () -> GearType.Builder.of(TOOL)
                    .requiredParts(PartTypes.MAIN, PartTypes.ROD, PartTypes.CORD)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> WEAPON = REGISTRAR.register("weapon",
            () -> GearType.Builder.of(TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> ARMOR = REGISTRAR.register("armor",
            () -> GearType.Builder.of(ALL)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL,
                            GearPropertyGroups.ARMOR
                    )
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> HARVEST_TOOL = REGISTRAR.register("harvest_tool",
            () -> GearType.Builder.of(TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> MELEE_WEAPON = REGISTRAR.register("melee_weapon",
            () -> GearType.Builder.of(WEAPON)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> RANGED_WEAPON = REGISTRAR.register("ranged_weapon",
            () -> GearType.Builder.of(WEAPON)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL,
                            GearPropertyGroups.PROJECTILE
                    )
                    .requiredParts(PartTypes.MAIN, PartTypes.ROD, PartTypes.CORD)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> HYBRID_WEAPON = REGISTRAR.register("hybrid_weapon",
            () -> GearType.Builder.of(WEAPON)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL,
                            GearPropertyGroups.ATTACK,
                            GearPropertyGroups.PROJECTILE
                    )
                    .build()

    );
    public static final DeferredHolder<GearType, GearType> CURIO = REGISTRAR.register("curio",
            () -> GearType.Builder.of(ALL)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL
                    )
                    .requiredParts(PartTypes.MAIN, PartTypes.SETTING)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> PROJECTILE = REGISTRAR.register("projectile",
            () -> GearType.Builder.of(ALL)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL,
                            GearPropertyGroups.PROJECTILE
                    )
                    .build()
    );

    // Standard harvest tools
    public static final DeferredHolder<GearType, GearType> PICKAXE = REGISTRAR.register("pickaxe",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> SHOVEL = REGISTRAR.register("shovel",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> AXE = REGISTRAR.register("axe",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> HOE = REGISTRAR.register("hoe",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> SHEARS = REGISTRAR.register("shears",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .toolActions(ItemAbilities.DEFAULT_SHEARS_ACTIONS)
                    .build()
    );
    // Big harvest tool
    public static final DeferredHolder<GearType, GearType> HAMMER = REGISTRAR.register("hammer",
            () -> GearType.Builder.of(PICKAXE)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> EXCAVATOR = REGISTRAR.register("excavator",
            () -> GearType.Builder.of(SHOVEL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> SAW = REGISTRAR.register("saw",
            () -> GearType.Builder.of(AXE)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> SICKLE = REGISTRAR.register("sickle",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .build()
    );
    // Specialty harvest tools
    public static final DeferredHolder<GearType, GearType> MATTOCK = REGISTRAR.register("mattock",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> PAXEL = REGISTRAR.register("paxel",
            () -> GearType.Builder.of(HARVEST_TOOL)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> PROSPECTOR_HAMMER = REGISTRAR.register("prospector_hammer",
            () -> GearType.Builder.of(PICKAXE)
                    .build()
    );

    // Melee weapons
    public static final DeferredHolder<GearType, GearType> SWORD = REGISTRAR.register("sword",
            () -> GearType.Builder.of(MELEE_WEAPON)
                    .toolActions(ItemAbilities.SWORD_SWEEP)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> KATANA = REGISTRAR.register("katana",
            () -> GearType.Builder.of(MELEE_WEAPON)
                    .toolActions(ItemAbilities.SWORD_SWEEP)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> MACHETE = REGISTRAR.register("machete",
            () -> GearType.Builder.of(MELEE_WEAPON)
                    .toolActions(ItemAbilities.SWORD_SWEEP)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> SPEAR = REGISTRAR.register("spear",
            () -> GearType.Builder.of(MELEE_WEAPON)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL,
                            GearPropertyGroups.ATTACK
                    )
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> MACE = REGISTRAR.register("mace",
            () -> GearType.Builder.of(MELEE_WEAPON)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> DAGGER = REGISTRAR.register("dagger",
            () -> GearType.Builder.of(MELEE_WEAPON)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> KNIFE = REGISTRAR.register("knife",
            () -> GearType.Builder.of(MELEE_WEAPON)
                    .build()
    );

    // Ranged weapons
    public static final DeferredHolder<GearType, GearType> BOW = REGISTRAR.register("bow",
            () -> GearType.Builder.of(RANGED_WEAPON)
                    .animationFrames(4)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> CROSSBOW = REGISTRAR.register("crossbow",
            () -> GearType.Builder.of(RANGED_WEAPON)
                    .animationFrames(4)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> SLINGSHOT = REGISTRAR.register("slingshot",
            () -> GearType.Builder.of(RANGED_WEAPON)
                    .animationFrames(4)
                    .build()
    );

    //Hybrid weapons
    public static final DeferredHolder<GearType, GearType> TRIDENT = REGISTRAR.register("trident",
            () -> GearType.Builder.of(HYBRID_WEAPON)
                    .toolActions(ItemAbilities.DEFAULT_TRIDENT_ACTIONS)
                    .build()
    );

    // Other tools
    public static final DeferredHolder<GearType, GearType> FISHING_ROD = REGISTRAR.register("fishing_rod",
            () -> GearType.Builder.of(CORDED_TOOL)
                    .toolActions(ItemAbilities.DEFAULT_FISHING_ROD_ACTIONS)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL
                    )
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> SHIELD = REGISTRAR.register("shield",
            () -> GearType.Builder.of(TOOL)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(337f / 15f)
                    .relevantPropertyGroups(
                            GearPropertyGroups.SPECIAL,
                            GearPropertyGroups.GENERAL
                    )
                    .build()
    );

    // Armor
    public static final DeferredHolder<GearType, GearType> HELMET = REGISTRAR.register("helmet",
            () -> GearType.Builder.of(ARMOR)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(11)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> CHESTPLATE = REGISTRAR.register("chestplate",
            () -> GearType.Builder.of(ARMOR)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(16)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> LEGGINGS = REGISTRAR.register("leggings",
            () -> GearType.Builder.of(ARMOR)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(15)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> BOOTS = REGISTRAR.register("boots",
            () -> GearType.Builder.of(ARMOR)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(13)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> ELYTRA = REGISTRAR.register("elytra",
            () -> GearType.Builder.of(ARMOR)
                    .requiredParts(PartTypes.MAIN, PartTypes.BINDING)
                    .durabilityStat(GearProperties.ARMOR_DURABILITY)
                    .armorDurabilityMultiplier(25)
                    .build()
    );

    // Projectiles
    public static final DeferredHolder<GearType, GearType> ARROW = REGISTRAR.register("arrow",
            () -> GearType.Builder.of(PROJECTILE)
                    .requiredParts(PartTypes.MAIN, PartTypes.ROD, PartTypes.FLETCHING)
                    .excludedParts(PartTypes.BINDING, PartTypes.MISC_UPGRADE)
                    .craftedStackCount(GearArrowItem::getStackCount)
                    .setNoRepairs()
                    .build()
    );

    // Curios
    public static final DeferredHolder<GearType, GearType> BRACELET = REGISTRAR.register("bracelet",
            () -> GearType.Builder.of(CURIO)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> NECKLACE = REGISTRAR.register("necklace",
            () -> GearType.Builder.of(CURIO)
                    .build()
    );
    public static final DeferredHolder<GearType, GearType> RING = REGISTRAR.register("ring",
            () -> GearType.Builder.of(CURIO)
                    .build()
    );
}
