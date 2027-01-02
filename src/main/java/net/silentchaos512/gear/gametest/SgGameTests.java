package net.silentchaos512.gear.gametest;

import net.silentchaos512.gear.entity.projectile.GearBulletEntity;
import java.util.LinkedHashMap;
import net.minecraft.world.level.ItemLike;
import net.silentchaos512.gear.entity.projectile.SlingshotProjectile;
import net.silentchaos512.gear.crafting.recipe.modkit.ModKitRemovePartRecipe;
import net.silentchaos512.gear.api.item.GearType;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityTypes;
import org.jetbrains.annotations.Nullable;
import net.silentchaos512.gear.util.ProjectileHelper;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.item.gear.GearBlowgunItem;
import net.silentchaos512.gear.item.gear.GearSlingshotItem;
import net.silentchaos512.gear.item.gear.GearCrossbowItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.neoforged.neoforge.common.CommonHooks;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.util.Mth;
import net.silentchaos512.gear.crafting.recipe.QuickRepairRecipe;
import net.minecraft.util.Unit;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.connection.ConnectionType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.entity.EquipmentSlot;
import net.silentchaos512.gear.util.TraitHelper;
import net.silentchaos512.gear.crafting.recipe.salvage.GearSalvagingRecipe;
import net.silentchaos512.gear.item.CraftingItems;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.Config;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.core.component.GearDip;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potions;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.part.GearPart;
import net.silentchaos512.gear.gear.material.MaterialManager;
import net.silentchaos512.gear.gear.material.CustomCompoundMaterial;
import net.silentchaos512.gear.item.CustomMaterialItem;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.util.PropertyKey;
import net.silentchaos512.gear.api.traits.TraitActionContext;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.lib.resource.DataResourceManager;
import net.silentchaos512.gear.crafting.ingredient.OptionalTagIngredient;
import net.silentchaos512.gear.crafting.recipe.GearPartSwapRecipe;
import net.silentchaos512.gear.crafting.recipe.ShapedGearRecipe;
import net.silentchaos512.gear.gear.material.MaterialGroup;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.material.MaterialSerializers;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.gear.trait.Trait;
import net.silentchaos512.gear.gear.trait.effect.AttributeTraitEffect;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;

import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.silentchaos512.gear.gear.trait.TraitManager;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.silentchaos512.gear.core.component.TraitAddedEnchantments;
import net.silentchaos512.gear.entity.projectile.GearThrownTrident;
import net.silentchaos512.gear.gear.trait.effect.EnchantmentTraitEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.silentchaos512.gear.Config;
import net.silentchaos512.gear.api.part.MaterialGrade;
import net.silentchaos512.gear.block.SgContainerBlockEntity;
import net.silentchaos512.gear.block.alloymaker.AlloyMakerBlockEntity;
import net.silentchaos512.gear.block.grader.GraderBlockEntity;
import net.silentchaos512.gear.block.salvager.SalvagerBlockEntity;
import net.silentchaos512.gear.crafting.recipe.alloy.MetalAlloyRecipe;
import net.silentchaos512.gear.crafting.recipe.salvage.SalvagingRecipe;
import net.silentchaos512.gear.setup.SgBlocks;
import net.silentchaos512.gear.setup.gear.MaterialModifiers;

/**
 * Smoke tests run by {@code ./gradlew runGameTestServer}. Only registered in dev environments where NeoForge enables
 * game tests, so nothing here is loaded in production.
 */
public final class SgGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, SilentGear.MOD_ID);

    private static final String ATTRIBUTE_MODIFIERS_STACK = "attribute_modifiers_from_different_traits_stack";
    private static final String BROKEN_TOOLS_MINE_SLOWLY = "broken_tools_mine_slowly";
    private static final String UPGRADING_ARROWS_DOES_NOT_DUPLICATE = "upgrading_arrows_does_not_duplicate";
    private static final String ARROWS_STACK_REGARDLESS_OF_PART_ORDER = "arrows_stack_regardless_of_part_order";
    private static final String ARROWS_DO_NOT_RETURN_PARTS = "arrows_do_not_return_parts";
    private static final String BLOWGUN_AND_DART_CRAFTING = "blowgun_and_dart_crafting";
    private static final String BLOWGUN_SHOOTS_DARTS = "blowgun_shoots_darts";
    private static final String DARTS_MAY_BREAK_ON_IMPACT = "darts_may_break_on_impact";
    private static final String GEAR_CAN_BE_DIPPED = "gear_can_be_dipped";
    private static final String DIPPED_HARMING_ADDS_DAMAGE = "dipped_harming_adds_damage";
    private static final String DIP_LASTS_FOR_A_FEW_HITS = "dip_lasts_for_a_few_hits";
    private static final String DIPPED_PROJECTILES_AND_RANGED_WEAPONS = "dipped_projectiles_and_ranged_weapons";
    private static final String GEAR_CRAFTED_WITH_UPGRADES = "gear_crafted_with_upgrades";
    private static final String INGREDIENT_ITEMS_HAVE_KEYS = "ingredient_items_have_keys";
    private static final String SMITHING_TABLE_APPLIES_COATING = "smithing_table_applies_coating";
    private static final String CONVERTED_VANILLA_GEAR_MATERIAL_COUNTS = "converted_vanilla_gear_has_full_material_counts";
    private static final String CONVERTED_VANILLA_GEAR_COMPONENTS = "converted_vanilla_gear_matches_constructed_gear";
    private static final String ALLOYS_REPAIR_ONLY_THE_SAME_ALLOY = "alloys_repair_only_the_same_alloy";
    private static final String UNKNOWN_MAIN_PART_KEEPS_PROPERTIES = "gear_with_unknown_main_part_keeps_its_properties";
    private static final String MATERIAL_TAG_INGREDIENTS_RESOLVE = "material_tag_ingredients_resolve";
    private static final String MATERIAL_WITH_MISSING_TAG_DECODES = "material_with_missing_tag_decodes";
    private static final String OPTIONAL_TAGS_RESOLVE_AFTER_RELOAD = "optional_tags_resolve_after_reload";
    private static final String GEAR_BREAKS_INSTEAD_OF_BEING_DESTROYED = "gear_breaks_instead_of_being_destroyed";
    private static final String INVALID_DATA_FILE_IS_SKIPPED = "invalid_data_file_is_skipped";
    private static final String DATA_CAN_BE_ITERATED_DURING_RELOAD = "data_can_be_iterated_during_reload";
    private static final String RANGED_WEAPON_STATS_AND_DAMAGE = "ranged_weapon_stats_and_damage";
    private static final String RED_CARD_GEAR_BREAKS_PERMANENTLY = "red_card_gear_breaks_permanently";
    private static final String MACHINES_WORK_WITH_PIPES = "machines_work_with_pipes";
    private static final String MACHINE_PROGRESS_SURVIVES_AUTOMATION = "machine_progress_survives_automation";
    private static final String SALVAGER_STACKS_OUTPUT_WITHOUT_LOSS = "salvager_stacks_output_without_loss";
    private static final String ALLOY_FORGE_OUTPUT_STACKS = "alloy_forge_output_stacks";
    private static final String GRADER_DOES_NOT_LOWER_PART_GRADES = "grader_does_not_lower_part_grades";
    private static final String UNSALVAGEABLE_MATERIALS_ARE_NOT_RETURNED = "unsalvageable_materials_are_not_returned";
    private static final String SAW_CHOPS_DOWN_WHOLE_TREES = "saw_chops_down_whole_trees";
    private static final String SAW_BREAKS_LEAVES_OF_ONE_TREE = "saw_breaks_leaves_of_one_tree";
    private static final String SICKLE_HARVEST_USES_ONE_SEED = "sickle_harvest_uses_one_seed";
    private static final String PAXEL_STRIPS_LOGS_AND_MAKES_PATHS = "paxel_strips_logs_and_makes_paths";
    private static final String HAMMER_BREAKS_AROUND_THE_MINED_BLOCK = "hammer_breaks_around_the_mined_block";
    private static final String TRAIT_ENCHANTMENTS_KEEP_HIGHEST_LEVEL = "trait_enchantments_keep_the_highest_level";
    private static final String SILKY_TOOLS_HAVE_SILK_TOUCH = "silky_tools_have_silk_touch";
    private static final String IGNITE_PLACES_FIRE = "ignite_places_fire";
    private static final String SNOW_WALKER_BOOTS_WALK_ON_POWDER_SNOW = "snow_walker_boots_walk_on_powder_snow";
    private static final String WIND_BLAST_TRIGGERS_ON_HITS_ONLY = "wind_blast_triggers_on_hits_only";
    private static final String PARTS_WITHOUT_ITEM_DESCRIBE_SAFELY = "parts_without_item_describe_safely";
    private static final String ANIMALS_DROP_SINEW = "animals_drop_sinew";
    private static final String DISPENSERS_SHOOT_ARROWS_AND_DARTS = "dispensers_shoot_arrows_and_darts";
    private static final String SLINGSHOT_DAMAGE_WITHOUT_FULL_DRAW = "slingshot_damage_without_full_draw";
    private static final String SLINGSHOTS_SHOOT_NUGGETS = "slingshots_shoot_nuggets";
    private static final String SLINGSHOT_BULLET_CRAFTING_AND_DAMAGE = "slingshot_bullet_crafting_and_damage";
    private static final String SLINGSHOT_BULLETS_BOUNCE = "slingshot_bullets_bounce";
    private static final String DISPENSERS_SHOOT_BULLETS = "dispensers_shoot_bullets";
    private static final String DIPPED_SLINGSHOT_AND_STUCK_ARROWS = "dipped_slingshot_and_stuck_arrows";
    private static final String LIGHT_RANGED_WEAPON_ENCHANTMENTS = "light_ranged_weapon_enchantments";
    private static final String DISPENSERS_USE_GEAR_SHEARS = "dispensers_use_gear_shears";
    private static final String GEAR_SHEARS_HARVEST_LEAVES = "gear_shears_harvest_leaves";
    private static final String DAGGERS_TAKE_WEAPON_ENCHANTMENTS = "daggers_take_weapon_enchantments";
    private static final String FAST_WEAPONS_SCALE_ENCHANTMENT_DAMAGE = "fast_weapons_scale_enchantment_damage";
    private static final String GEAR_NAMES_SURVIVE_NETWORK_SYNC = "gear_names_survive_network_sync";
    private static final String ELYTRA_TAKES_DAMAGE_WHILE_GLIDING = "elytra_takes_damage_while_gliding";
    private static final String SINGLE_TRAITS_KEEP_THEIR_LEVEL = "single_traits_keep_their_level";
    private static final String TRAIT_TAG_INGREDIENTS_RESOLVE = "trait_tag_ingredients_resolve";
    private static final String BLENDED_ARMOR_USES_COMPOUND_ASSET = "blended_armor_uses_compound_asset";
    private static final String MATERIAL_VARIANTS_ARE_GROUPED = "material_variants_are_grouped";
    private static final String ALLOY_GEAR_NAMES_INCLUDE_MATERIAL = "alloy_gear_names_include_material";
    private static final String CHARGER_DOES_NOT_CHARGE_THE_ORIGINAL_PART = "charger_does_not_charge_the_original_part";
    private static final String DATA_RESOURCES_COMPARE_BY_ID_AND_KIND = "data_resources_compare_by_id_and_kind";
    private static final String BROKEN_PROSPECTOR_HAMMER_DOES_NOTHING = "broken_prospector_hammer_does_nothing";
    private static final String GEAR_COLORS_FOLLOW_PARTS = "gear_colors_follow_parts";
    private static final String PROSPECTOR_HAMMER_WORKS_IN_EVERY_DIRECTION = "prospector_hammer_works_in_every_direction";
    private static final String ROAD_MAKER_SKIPS_COVERED_GRASS = "road_maker_skips_covered_grass";
    private static final String ITEM_LOOKUP_MATCHES_TESTING_EACH_IN_ORDER = "item_lookup_matches_testing_each_in_order";
    private static final String ITEM_LOOKUP_SEES_RELOADED_MATERIALS = "item_lookup_sees_reloaded_materials";
    private static final String INDESTRUCTIBLE_GEAR_KEEPS_ITS_DAMAGE = "indestructible_gear_keeps_its_damage";
    private static final String BROKEN_ARMOR_GIVES_NO_PROTECTION = "broken_armor_gives_no_protection";
    private static final String REPAIRS_WITHOUT_KIT_FOLLOW_CONFIG = "repairs_without_kit_follow_config";
    private static final String BLUEPRINT_BOOK_SURVIVES_CYCLING_AND_CRAFTING = "blueprint_book_survives_cycling_and_crafting";
    private static final String BLUEPRINT_BOOK_STORES_BLUEPRINTS_RIGHT_AWAY = "blueprint_book_stores_blueprints_right_away";
    private static final String BLUEPRINT_BOOK_ALLOWS_OFFHAND_SWAP = "blueprint_book_allows_offhand_swap";
    private static final String SMITHING_REFUSES_UPGRADES_THAT_DO_NOT_FIT = "smithing_refuses_upgrades_that_do_not_fit";
    private static final String ANVIL_REFUSES_UPGRADES_THAT_DO_NOT_FIT = "anvil_refuses_upgrades_that_do_not_fit";
    private static final String ANVIL_KEEPS_EXISTING_UPGRADES = "anvil_keeps_existing_upgrades";
    private static final String TRIDENTS_ARE_MELEE_WEAPONS = "tridents_are_melee_weapons";

    static {
        TEST_FUNCTIONS.register(ATTRIBUTE_MODIFIERS_STACK, () -> SgGameTests::attributeModifiersFromDifferentTraitsStack);
        TEST_FUNCTIONS.register(BROKEN_TOOLS_MINE_SLOWLY, () -> SgGameTests::brokenToolsMineSlowly);
        TEST_FUNCTIONS.register(UPGRADING_ARROWS_DOES_NOT_DUPLICATE, () -> SgGameTests::upgradingArrowsDoesNotDuplicate);
        TEST_FUNCTIONS.register(ARROWS_STACK_REGARDLESS_OF_PART_ORDER, () -> SgGameTests::arrowsStackRegardlessOfPartOrder);
        TEST_FUNCTIONS.register(ARROWS_DO_NOT_RETURN_PARTS, () -> SgGameTests::arrowsDoNotReturnParts);
        TEST_FUNCTIONS.register(BLOWGUN_AND_DART_CRAFTING, () -> SgGameTests::blowgunAndDartCrafting);
        TEST_FUNCTIONS.register(BLOWGUN_SHOOTS_DARTS, () -> SgGameTests::blowgunShootsDarts);
        TEST_FUNCTIONS.register(DARTS_MAY_BREAK_ON_IMPACT, () -> SgGameTests::dartsMayBreakOnImpact);
        TEST_FUNCTIONS.register(GEAR_CAN_BE_DIPPED, () -> SgGameTests::gearCanBeDipped);
        TEST_FUNCTIONS.register(DIPPED_HARMING_ADDS_DAMAGE, () -> SgGameTests::dippedHarmingAddsDamage);
        TEST_FUNCTIONS.register(DIP_LASTS_FOR_A_FEW_HITS, () -> SgGameTests::dipLastsForAFewHits);
        TEST_FUNCTIONS.register(DIPPED_PROJECTILES_AND_RANGED_WEAPONS, () -> SgGameTests::dippedProjectilesAndRangedWeapons);
        TEST_FUNCTIONS.register(GEAR_CRAFTED_WITH_UPGRADES, () -> SgGameTests::gearCraftedWithUpgrades);
        TEST_FUNCTIONS.register(INGREDIENT_ITEMS_HAVE_KEYS, () -> SgGameTests::ingredientItemsHaveKeys);
        TEST_FUNCTIONS.register(SMITHING_TABLE_APPLIES_COATING, () -> SgGameTests::smithingTableAppliesCoating);
        TEST_FUNCTIONS.register(CONVERTED_VANILLA_GEAR_MATERIAL_COUNTS, () -> SgGameTests::convertedVanillaGearHasFullMaterialCounts);
        TEST_FUNCTIONS.register(CONVERTED_VANILLA_GEAR_COMPONENTS, () -> SgGameTests::convertedVanillaGearMatchesConstructedGear);
        TEST_FUNCTIONS.register(ALLOYS_REPAIR_ONLY_THE_SAME_ALLOY, () -> SgGameTests::alloysRepairOnlyTheSameAlloy);
        TEST_FUNCTIONS.register(UNKNOWN_MAIN_PART_KEEPS_PROPERTIES, () -> SgGameTests::gearWithUnknownMainPartKeepsItsProperties);
        TEST_FUNCTIONS.register(MATERIAL_TAG_INGREDIENTS_RESOLVE, () -> SgGameTests::materialTagIngredientsResolve);
        TEST_FUNCTIONS.register(MATERIAL_WITH_MISSING_TAG_DECODES, () -> SgGameTests::materialWithMissingTagDecodes);
        TEST_FUNCTIONS.register(OPTIONAL_TAGS_RESOLVE_AFTER_RELOAD, () -> SgGameTests::optionalTagsResolveAfterReload);
        TEST_FUNCTIONS.register(GEAR_BREAKS_INSTEAD_OF_BEING_DESTROYED, () -> SgGameTests::gearBreaksInsteadOfBeingDestroyed);
        TEST_FUNCTIONS.register(INVALID_DATA_FILE_IS_SKIPPED, () -> SgGameTests::invalidDataFileIsSkipped);
        TEST_FUNCTIONS.register(DATA_CAN_BE_ITERATED_DURING_RELOAD, () -> SgGameTests::dataCanBeIteratedDuringReload);
        TEST_FUNCTIONS.register(RANGED_WEAPON_STATS_AND_DAMAGE, () -> SgGameTests::rangedWeaponStatsAndDamage);
        TEST_FUNCTIONS.register(RED_CARD_GEAR_BREAKS_PERMANENTLY, () -> SgGameTests::redCardGearBreaksPermanently);
        TEST_FUNCTIONS.register(MACHINES_WORK_WITH_PIPES, () -> SgGameTests::machinesWorkWithPipes);
        TEST_FUNCTIONS.register(MACHINE_PROGRESS_SURVIVES_AUTOMATION, () -> SgGameTests::machineProgressSurvivesAutomation);
        TEST_FUNCTIONS.register(SALVAGER_STACKS_OUTPUT_WITHOUT_LOSS, () -> SgGameTests::salvagerStacksOutputWithoutLoss);
        TEST_FUNCTIONS.register(ALLOY_FORGE_OUTPUT_STACKS, () -> SgGameTests::alloyForgeOutputStacks);
        TEST_FUNCTIONS.register(GRADER_DOES_NOT_LOWER_PART_GRADES, () -> SgGameTests::graderDoesNotLowerPartGrades);
        TEST_FUNCTIONS.register(UNSALVAGEABLE_MATERIALS_ARE_NOT_RETURNED, () -> SgGameTests::unsalvageableMaterialsAreNotReturned);
        TEST_FUNCTIONS.register(SAW_CHOPS_DOWN_WHOLE_TREES, () -> SgGameTests::sawChopsDownWholeTrees);
        TEST_FUNCTIONS.register(SAW_BREAKS_LEAVES_OF_ONE_TREE, () -> SgGameTests::sawBreaksLeavesOfOneTree);
        TEST_FUNCTIONS.register(SICKLE_HARVEST_USES_ONE_SEED, () -> SgGameTests::sickleHarvestUsesOneSeed);
        TEST_FUNCTIONS.register(PAXEL_STRIPS_LOGS_AND_MAKES_PATHS, () -> SgGameTests::paxelStripsLogsAndMakesPaths);
        TEST_FUNCTIONS.register(HAMMER_BREAKS_AROUND_THE_MINED_BLOCK, () -> SgGameTests::hammerBreaksAroundTheMinedBlock);
        TEST_FUNCTIONS.register(TRAIT_ENCHANTMENTS_KEEP_HIGHEST_LEVEL, () -> SgGameTests::traitEnchantmentsKeepTheHighestLevel);
        TEST_FUNCTIONS.register(SILKY_TOOLS_HAVE_SILK_TOUCH, () -> SgGameTests::silkyToolsHaveSilkTouch);
        TEST_FUNCTIONS.register(IGNITE_PLACES_FIRE, () -> SgGameTests::ignitePlacesFire);
        TEST_FUNCTIONS.register(SNOW_WALKER_BOOTS_WALK_ON_POWDER_SNOW, () -> SgGameTests::snowWalkerBootsWalkOnPowderSnow);
        TEST_FUNCTIONS.register(WIND_BLAST_TRIGGERS_ON_HITS_ONLY, () -> SgGameTests::windBlastTriggersOnHitsOnly);
        TEST_FUNCTIONS.register(PARTS_WITHOUT_ITEM_DESCRIBE_SAFELY, () -> SgGameTests::partsWithoutItemDescribeSafely);
        TEST_FUNCTIONS.register(ANIMALS_DROP_SINEW, () -> SgGameTests::animalsDropSinew);
        TEST_FUNCTIONS.register(DISPENSERS_SHOOT_ARROWS_AND_DARTS, () -> SgGameTests::dispensersShootArrowsAndDarts);
        TEST_FUNCTIONS.register(SLINGSHOT_DAMAGE_WITHOUT_FULL_DRAW, () -> SgGameTests::slingshotDamageWithoutFullDraw);
        TEST_FUNCTIONS.register(SLINGSHOTS_SHOOT_NUGGETS, () -> SgGameTests::slingshotsShootNuggets);
        TEST_FUNCTIONS.register(SLINGSHOT_BULLET_CRAFTING_AND_DAMAGE, () -> SgGameTests::slingshotBulletCraftingAndDamage);
        TEST_FUNCTIONS.register(SLINGSHOT_BULLETS_BOUNCE, () -> SgGameTests::slingshotBulletsBounce);
        TEST_FUNCTIONS.register(DISPENSERS_SHOOT_BULLETS, () -> SgGameTests::dispensersShootBullets);
        TEST_FUNCTIONS.register(DIPPED_SLINGSHOT_AND_STUCK_ARROWS, () -> SgGameTests::dippedSlingshotAndStuckArrows);
        TEST_FUNCTIONS.register(LIGHT_RANGED_WEAPON_ENCHANTMENTS, () -> SgGameTests::lightRangedWeaponEnchantments);
        TEST_FUNCTIONS.register(DISPENSERS_USE_GEAR_SHEARS, () -> SgGameTests::dispensersUseGearShears);
        TEST_FUNCTIONS.register(GEAR_SHEARS_HARVEST_LEAVES, () -> SgGameTests::gearShearsHarvestLeaves);
        TEST_FUNCTIONS.register(DAGGERS_TAKE_WEAPON_ENCHANTMENTS, () -> SgGameTests::daggersTakeWeaponEnchantments);
        TEST_FUNCTIONS.register(FAST_WEAPONS_SCALE_ENCHANTMENT_DAMAGE, () -> SgGameTests::fastWeaponsScaleEnchantmentDamage);
        TEST_FUNCTIONS.register(GEAR_NAMES_SURVIVE_NETWORK_SYNC, () -> SgGameTests::gearNamesSurviveNetworkSync);
        TEST_FUNCTIONS.register(ELYTRA_TAKES_DAMAGE_WHILE_GLIDING, () -> SgGameTests::elytraTakesDamageWhileGliding);
        TEST_FUNCTIONS.register(SINGLE_TRAITS_KEEP_THEIR_LEVEL, () -> SgGameTests::singleTraitsKeepTheirLevel);
        TEST_FUNCTIONS.register(TRAIT_TAG_INGREDIENTS_RESOLVE, () -> SgGameTests::traitTagIngredientsResolve);
        TEST_FUNCTIONS.register(BLENDED_ARMOR_USES_COMPOUND_ASSET, () -> SgGameTests::blendedArmorUsesCompoundAsset);
        TEST_FUNCTIONS.register(MATERIAL_VARIANTS_ARE_GROUPED, () -> SgGameTests::materialVariantsAreGrouped);
        TEST_FUNCTIONS.register(ALLOY_GEAR_NAMES_INCLUDE_MATERIAL, () -> SgGameTests::alloyGearNamesIncludeMaterial);
        TEST_FUNCTIONS.register(CHARGER_DOES_NOT_CHARGE_THE_ORIGINAL_PART, () -> SgGameTests::chargerDoesNotChargeTheOriginalPart);
        TEST_FUNCTIONS.register(DATA_RESOURCES_COMPARE_BY_ID_AND_KIND, () -> SgGameTests::dataResourcesCompareByIdAndKind);
        TEST_FUNCTIONS.register(BROKEN_PROSPECTOR_HAMMER_DOES_NOTHING, () -> SgGameTests::brokenProspectorHammerDoesNothing);
        TEST_FUNCTIONS.register(GEAR_COLORS_FOLLOW_PARTS, () -> SgGameTests::gearColorsFollowParts);
        TEST_FUNCTIONS.register(PROSPECTOR_HAMMER_WORKS_IN_EVERY_DIRECTION, () -> SgGameTests::prospectorHammerWorksInEveryDirection);
        TEST_FUNCTIONS.register(ROAD_MAKER_SKIPS_COVERED_GRASS, () -> SgGameTests::roadMakerSkipsCoveredGrass);
        TEST_FUNCTIONS.register(ITEM_LOOKUP_MATCHES_TESTING_EACH_IN_ORDER, () -> SgGameTests::itemLookupMatchesTestingEachInOrder);
        TEST_FUNCTIONS.register(ITEM_LOOKUP_SEES_RELOADED_MATERIALS, () -> SgGameTests::itemLookupSeesReloadedMaterials);
        TEST_FUNCTIONS.register(INDESTRUCTIBLE_GEAR_KEEPS_ITS_DAMAGE, () -> SgGameTests::indestructibleGearKeepsItsDamage);
        TEST_FUNCTIONS.register(BROKEN_ARMOR_GIVES_NO_PROTECTION, () -> SgGameTests::brokenArmorGivesNoProtection);
        TEST_FUNCTIONS.register(REPAIRS_WITHOUT_KIT_FOLLOW_CONFIG, () -> SgGameTests::repairsWithoutKitFollowConfig);
        TEST_FUNCTIONS.register(BLUEPRINT_BOOK_SURVIVES_CYCLING_AND_CRAFTING, () -> SgGameTests::blueprintBookSurvivesCyclingAndCrafting);
        TEST_FUNCTIONS.register(BLUEPRINT_BOOK_STORES_BLUEPRINTS_RIGHT_AWAY, () -> SgGameTests::blueprintBookStoresBlueprintsRightAway);
        TEST_FUNCTIONS.register(BLUEPRINT_BOOK_ALLOWS_OFFHAND_SWAP, () -> SgGameTests::blueprintBookAllowsOffhandSwap);
        TEST_FUNCTIONS.register(SMITHING_REFUSES_UPGRADES_THAT_DO_NOT_FIT, () -> SgGameTests::smithingRefusesUpgradesThatDoNotFit);
        TEST_FUNCTIONS.register(ANVIL_REFUSES_UPGRADES_THAT_DO_NOT_FIT, () -> SgGameTests::anvilRefusesUpgradesThatDoNotFit);
        TEST_FUNCTIONS.register(ANVIL_KEEPS_EXISTING_UPGRADES, () -> SgGameTests::anvilKeepsExistingUpgrades);
        TEST_FUNCTIONS.register(TRIDENTS_ARE_MELEE_WEAPONS, () -> SgGameTests::tridentsAreMeleeWeapons);
    }

    private SgGameTests() {}

    public static void register(IEventBus modEventBus) {
        if (!GameTestHooks.isGametestEnabled()) return;

        TEST_FUNCTIONS.register(modEventBus);
        modEventBus.addListener(SgGameTests::onRegisterGameTests);
    }

    private static void onRegisterGameTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                SilentGear.getId("default"),
                new TestEnvironmentDefinition.AllOf(List.of())
        );
        registerFunctionTest(event, environment, ATTRIBUTE_MODIFIERS_STACK);
        registerFunctionTest(event, environment, BROKEN_TOOLS_MINE_SLOWLY);
        registerFunctionTest(event, environment, UPGRADING_ARROWS_DOES_NOT_DUPLICATE);
        registerFunctionTest(event, environment, ARROWS_STACK_REGARDLESS_OF_PART_ORDER);
        registerFunctionTest(event, environment, ARROWS_DO_NOT_RETURN_PARTS);
        registerFunctionTest(event, environment, BLOWGUN_AND_DART_CRAFTING);
        registerFunctionTest(event, environment, BLOWGUN_SHOOTS_DARTS);
        registerFunctionTest(event, environment, DARTS_MAY_BREAK_ON_IMPACT);
        registerFunctionTest(event, environment, GEAR_CAN_BE_DIPPED);
        registerFunctionTest(event, environment, DIPPED_HARMING_ADDS_DAMAGE);
        registerFunctionTest(event, environment, DIP_LASTS_FOR_A_FEW_HITS);
        registerFunctionTest(event, environment, DIPPED_PROJECTILES_AND_RANGED_WEAPONS);
        registerFunctionTest(event, environment, GEAR_CRAFTED_WITH_UPGRADES);
        registerFunctionTest(event, environment, INGREDIENT_ITEMS_HAVE_KEYS);
        registerFunctionTest(event, environment, SMITHING_TABLE_APPLIES_COATING);
        registerFunctionTest(event, environment, CONVERTED_VANILLA_GEAR_MATERIAL_COUNTS);
        registerFunctionTest(event, environment, CONVERTED_VANILLA_GEAR_COMPONENTS);
        registerFunctionTest(event, environment, ALLOYS_REPAIR_ONLY_THE_SAME_ALLOY);
        registerFunctionTest(event, environment, UNKNOWN_MAIN_PART_KEEPS_PROPERTIES);
        registerFunctionTest(event, environment, MATERIAL_TAG_INGREDIENTS_RESOLVE);
        registerFunctionTest(event, environment, MATERIAL_WITH_MISSING_TAG_DECODES);
        registerFunctionTest(event, environment, OPTIONAL_TAGS_RESOLVE_AFTER_RELOAD);
        registerFunctionTest(event, environment, GEAR_BREAKS_INSTEAD_OF_BEING_DESTROYED);
        registerFunctionTest(event, environment, INVALID_DATA_FILE_IS_SKIPPED);
        registerFunctionTest(event, environment, DATA_CAN_BE_ITERATED_DURING_RELOAD);
        registerFunctionTest(event, environment, RANGED_WEAPON_STATS_AND_DAMAGE);
        registerFunctionTest(event, environment, RED_CARD_GEAR_BREAKS_PERMANENTLY);
        registerFunctionTest(event, environment, MACHINES_WORK_WITH_PIPES);
        registerFunctionTest(event, environment, MACHINE_PROGRESS_SURVIVES_AUTOMATION);
        registerFunctionTest(event, environment, SALVAGER_STACKS_OUTPUT_WITHOUT_LOSS);
        registerFunctionTest(event, environment, ALLOY_FORGE_OUTPUT_STACKS);
        registerFunctionTest(event, environment, GRADER_DOES_NOT_LOWER_PART_GRADES);
        registerFunctionTest(event, environment, UNSALVAGEABLE_MATERIALS_ARE_NOT_RETURNED);
        registerFunctionTest(event, environment, SAW_CHOPS_DOWN_WHOLE_TREES);
        registerFunctionTest(event, environment, SAW_BREAKS_LEAVES_OF_ONE_TREE);
        registerFunctionTest(event, environment, SICKLE_HARVEST_USES_ONE_SEED);
        registerFunctionTest(event, environment, PAXEL_STRIPS_LOGS_AND_MAKES_PATHS);
        registerFunctionTest(event, environment, HAMMER_BREAKS_AROUND_THE_MINED_BLOCK);
        registerFunctionTest(event, environment, TRAIT_ENCHANTMENTS_KEEP_HIGHEST_LEVEL);
        registerFunctionTest(event, environment, SILKY_TOOLS_HAVE_SILK_TOUCH);
        registerFunctionTest(event, environment, IGNITE_PLACES_FIRE);
        registerFunctionTest(event, environment, SNOW_WALKER_BOOTS_WALK_ON_POWDER_SNOW);
        registerFunctionTest(event, environment, WIND_BLAST_TRIGGERS_ON_HITS_ONLY);
        registerFunctionTest(event, environment, PARTS_WITHOUT_ITEM_DESCRIBE_SAFELY);
        registerFunctionTest(event, environment, ANIMALS_DROP_SINEW);
        registerFunctionTest(event, environment, DISPENSERS_SHOOT_ARROWS_AND_DARTS);
        registerFunctionTest(event, environment, SLINGSHOT_DAMAGE_WITHOUT_FULL_DRAW);
        registerFunctionTest(event, environment, SLINGSHOTS_SHOOT_NUGGETS);
        registerFunctionTest(event, environment, SLINGSHOT_BULLET_CRAFTING_AND_DAMAGE);
        registerFunctionTest(event, environment, SLINGSHOT_BULLETS_BOUNCE);
        registerFunctionTest(event, environment, DISPENSERS_SHOOT_BULLETS);
        registerFunctionTest(event, environment, DIPPED_SLINGSHOT_AND_STUCK_ARROWS);
        registerFunctionTest(event, environment, LIGHT_RANGED_WEAPON_ENCHANTMENTS);
        registerFunctionTest(event, environment, DISPENSERS_USE_GEAR_SHEARS);
        registerFunctionTest(event, environment, GEAR_SHEARS_HARVEST_LEAVES);
        registerFunctionTest(event, environment, DAGGERS_TAKE_WEAPON_ENCHANTMENTS);
        registerFunctionTest(event, environment, FAST_WEAPONS_SCALE_ENCHANTMENT_DAMAGE);
        registerFunctionTest(event, environment, GEAR_NAMES_SURVIVE_NETWORK_SYNC);
        registerFunctionTest(event, environment, ELYTRA_TAKES_DAMAGE_WHILE_GLIDING);
        registerFunctionTest(event, environment, SINGLE_TRAITS_KEEP_THEIR_LEVEL);
        registerFunctionTest(event, environment, TRAIT_TAG_INGREDIENTS_RESOLVE);
        registerFunctionTest(event, environment, BLENDED_ARMOR_USES_COMPOUND_ASSET);
        registerFunctionTest(event, environment, MATERIAL_VARIANTS_ARE_GROUPED);
        registerFunctionTest(event, environment, ALLOY_GEAR_NAMES_INCLUDE_MATERIAL);
        registerFunctionTest(event, environment, CHARGER_DOES_NOT_CHARGE_THE_ORIGINAL_PART);
        registerFunctionTest(event, environment, DATA_RESOURCES_COMPARE_BY_ID_AND_KIND);
        registerFunctionTest(event, environment, BROKEN_PROSPECTOR_HAMMER_DOES_NOTHING);
        registerFunctionTest(event, environment, GEAR_COLORS_FOLLOW_PARTS);
        registerFunctionTest(event, environment, PROSPECTOR_HAMMER_WORKS_IN_EVERY_DIRECTION);
        registerFunctionTest(event, environment, ROAD_MAKER_SKIPS_COVERED_GRASS);
        registerFunctionTest(event, environment, ITEM_LOOKUP_MATCHES_TESTING_EACH_IN_ORDER);
        registerFunctionTest(event, environment, ITEM_LOOKUP_SEES_RELOADED_MATERIALS);
        registerFunctionTest(event, environment, INDESTRUCTIBLE_GEAR_KEEPS_ITS_DAMAGE);
        registerFunctionTest(event, environment, BROKEN_ARMOR_GIVES_NO_PROTECTION);
        registerFunctionTest(event, environment, REPAIRS_WITHOUT_KIT_FOLLOW_CONFIG);
        registerFunctionTest(event, environment, BLUEPRINT_BOOK_SURVIVES_CYCLING_AND_CRAFTING);
        registerFunctionTest(event, environment, BLUEPRINT_BOOK_STORES_BLUEPRINTS_RIGHT_AWAY);
        registerFunctionTest(event, environment, BLUEPRINT_BOOK_ALLOWS_OFFHAND_SWAP);
        registerFunctionTest(event, environment, SMITHING_REFUSES_UPGRADES_THAT_DO_NOT_FIT);
        registerFunctionTest(event, environment, ANVIL_REFUSES_UPGRADES_THAT_DO_NOT_FIT);
        registerFunctionTest(event, environment, ANVIL_KEEPS_EXISTING_UPGRADES);
        registerFunctionTest(event, environment, TRIDENTS_ARE_MELEE_WEAPONS);
    }

    private static void registerFunctionTest(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment, String name) {
        Identifier id = SilentGear.getId(name);
        event.registerTest(id, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 0, true)
        ));
    }

    /**
     * #876: two different traits adding a modifier to the same attribute must both apply. They used to share a
     * modifier ID, so one replaced the other.
     */
    private static void attributeModifiersFromDifferentTraitsStack(GameTestHelper helper) {
        Trait traitA = SgRegistries.TRAIT.get(SilentGear.getId("mighty"));
        Trait traitB = SgRegistries.TRAIT.get(SilentGear.getId("malleable"));
        if (traitA == null || traitB == null) {
            throw helper.assertionException("Test traits are not loaded (mighty: %s, malleable: %s)", traitA, traitB);
        }

        ItemStack gear = new ItemStack(GearItemSets.SWORD.gearItem());
        AttributeTraitEffect effect = AttributeTraitEffect.builder()
                .addAnySlot(GearTypes.ALL, Attributes.MAX_HEALTH, AttributeModifier.Operation.ADD_VALUE, 2f)
                .build();

        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        effect.onGetAttributeModifiers(new TraitActionContext(null, traitA, 1, gear), builder);
        effect.onGetAttributeModifiers(new TraitActionContext(null, traitB, 1, gear), builder);
        // Gear collects trait modifiers more than once; the same trait must not count twice.
        effect.onGetAttributeModifiers(new TraitActionContext(null, traitA, 1, gear), builder);

        // Apply modifiers the way equipment does (add or replace by ID)
        AttributeInstance maxHealth = new AttributeInstance(Attributes.MAX_HEALTH, instance -> {});
        for (ItemAttributeModifiers.Entry entry : builder.build().modifiers()) {
            if (entry.attribute().equals(Attributes.MAX_HEALTH)) {
                maxHealth.removeModifier(entry.modifier().id());
                maxHealth.addTransientModifier(entry.modifier());
            }
        }

        double expected = Attributes.MAX_HEALTH.value().getDefaultValue() + 2 + 2;
        if (Math.abs(maxHealth.getValue() - expected) > 1e-6) {
            throw helper.assertionException(
                    "Expected max health %s (both traits' modifiers applied), but got %s",
                    expected, maxHealth.getValue()
            );
        }
        helper.succeed();
    }

    /**
     * #985: broken pickaxes (and other tools that get mining speed only from the tool component) must mine at the
     * broken speed, and get their full speed back when repaired.
     */
    private static void brokenToolsMineSlowly(GameTestHelper helper) {
        ItemStack pickaxe = createGear(helper, GearItemSets.PICKAXE.gearItem());
        BlockState stone = Blocks.STONE.defaultBlockState();

        float fullSpeed = pickaxe.getDestroySpeed(stone);
        if (GearHelper.isBroken(pickaxe) || fullSpeed <= 1f) {
            throw helper.assertionException("New iron pickaxe should mine stone fast, but speed is %s (broken: %s)",
                    fullSpeed, GearHelper.isBroken(pickaxe));
        }

        pickaxe.setDamageValue(pickaxe.getMaxDamage());
        if (!GearHelper.isBroken(pickaxe)) {
            throw helper.assertionException("Pickaxe should be broken at damage %s / %s",
                    pickaxe.getDamageValue(), pickaxe.getMaxDamage());
        }
        float brokenSpeed = pickaxe.getDestroySpeed(stone);
        if (brokenSpeed != GearHelper.getDestroySpeed(pickaxe, stone)) {
            throw helper.assertionException("Broken pickaxe should mine stone at the broken speed %s, but speed is %s",
                    GearHelper.getDestroySpeed(pickaxe, stone), brokenSpeed);
        }

        pickaxe.setDamageValue(0);
        float repairedSpeed = pickaxe.getDestroySpeed(stone);
        if (repairedSpeed != fullSpeed) {
            throw helper.assertionException("Repaired pickaxe should mine stone at %s again, but speed is %s",
                    fullSpeed, repairedSpeed);
        }

        // #1000: broken weapons must not keep their full attack damage either
        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        double fullDamage = sword.getAttributeModifiers().compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);
        sword.setDamageValue(sword.getMaxDamage());
        double brokenDamage = sword.getAttributeModifiers().compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);
        if (!GearHelper.isBroken(sword) || brokenDamage > 2.0 || brokenDamage >= fullDamage) {
            throw helper.assertionException("Broken iron sword should do about 2 attack damage, but does %s (%s when not broken, broken: %s)",
                    brokenDamage, fullDamage, GearHelper.isBroken(sword));
        }
        helper.succeed();
    }

    /**
     * #652: indestructible gear must keep the damage it had when it got the trait. Setting its damage used to repair it
     * fully. It must take no more damage, but can still be repaired.
     */
    private static void indestructibleGearKeepsItsDamage(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        for (GearItem item : List.of(GearItemSets.PICKAXE.gearItem(), GearItemSets.HELMET.gearItem(), GearItemSets.SHIELD.gearItem())) {
            ItemStack gear = createGear(helper, item);
            gear.setDamageValue(20);
            gear.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
            String name = BuiltInRegistries.ITEM.getKey(gear.getItem()).getPath();

            gear.setDamageValue(21);
            if (gear.getDamageValue() != 20) {
                failures.add(name + " should stay at 20 damage when damaged, but has " + gear.getDamageValue());
            }
            gear.setDamageValue(5);
            if (gear.getDamageValue() != 5) {
                failures.add(name + " should be repaired to 5 damage, but has " + gear.getDamageValue());
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Broken armor must give no protection, and get it back when repaired.
     */
    private static void brokenArmorGivesNoProtection(GameTestHelper helper) {
        ItemStack chestplate = createGear(helper, GearItemSets.CHESTPLATE.gearItem());
        double fullArmor = chestplate.getAttributeModifiers().compute(Attributes.ARMOR, 0.0, EquipmentSlot.CHEST);
        if (fullArmor <= 0) {
            throw helper.assertionException("New iron chestplate should have armor, but has %s", fullArmor);
        }

        chestplate.setDamageValue(chestplate.getMaxDamage());
        double brokenArmor = chestplate.getAttributeModifiers().compute(Attributes.ARMOR, 0.0, EquipmentSlot.CHEST);
        if (!GearHelper.isBroken(chestplate) || brokenArmor != 0) {
            throw helper.assertionException("Broken iron chestplate should have no armor, but has %s (broken: %s)",
                    brokenArmor, GearHelper.isBroken(chestplate));
        }

        chestplate.setDamageValue(0);
        double repairedArmor = chestplate.getAttributeModifiers().compute(Attributes.ARMOR, 0.0, EquipmentSlot.CHEST);
        if (repairedArmor != fullArmor) {
            throw helper.assertionException("Repaired iron chestplate should have %s armor again, but has %s", fullArmor, repairedArmor);
        }
        helper.succeed();
    }

    /**
     * When the config allows repairs without a repair kit, the recipe must give the repaired gear. It used to match, but
     * give nothing. Gear alone in the grid is not a repair.
     */
    private static void repairsWithoutKitFollowConfig(GameTestHelper helper) {
        ItemStack pickaxe = createGear(helper, GearItemSets.PICKAXE.gearItem());
        int damage = pickaxe.getMaxDamage() - 10;
        pickaxe.setDamageValue(damage);
        CraftingInput withMaterial = CraftingInput.of(2, 1, List.of(pickaxe, new ItemStack(Items.IRON_INGOT)));
        CraftingInput gearOnly = CraftingInput.of(1, 1, List.of(pickaxe));

        double oldConfig = Config.Common.missingRepairKitEfficiency.get();
        try {
            Config.Common.missingRepairKitEfficiency.set(0.0);
            if (QuickRepairRecipe.INSTANCE.matches(withMaterial, helper.getLevel())
                    || !QuickRepairRecipe.INSTANCE.assemble(withMaterial).isEmpty()) {
                throw helper.assertionException("Repairs should need a repair kit when the efficiency without one is zero");
            }

            Config.Common.missingRepairKitEfficiency.set(0.5);
            if (!QuickRepairRecipe.INSTANCE.matches(withMaterial, helper.getLevel())) {
                throw helper.assertionException("Pickaxe and iron ingot should match when repair kits are optional");
            }
            ItemStack result = QuickRepairRecipe.INSTANCE.assemble(withMaterial);
            if (!result.is(pickaxe.getItem()) || result.getDamageValue() >= damage) {
                throw helper.assertionException("Repairing without a kit should give a pickaxe with less than %s damage, but gave %s with %s",
                        damage, result, result.getDamageValue());
            }
            if (QuickRepairRecipe.INSTANCE.matches(gearOnly, helper.getLevel())) {
                throw helper.assertionException("A pickaxe alone should not match the repair recipe");
            }
        } finally {
            Config.Common.missingRepairKitEfficiency.set(oldConfig);
        }
        helper.succeed();
    }

    /**
     * Arrows made from the same parts must stack, no matter which grid slots the parts were in.
     */
    private static void arrowsStackRegardlessOfPartOrder(GameTestHelper helper) {
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, SilentGear.getId("gear/arrow"));
        if (!(helper.getLevel().getServer().getRecipeManager().byKey(key)
                .map(RecipeHolder::value).orElse(null) instanceof CraftingRecipe recipe)) {
            throw helper.assertionException("Arrow recipe is not loaded");
        }
        ItemStack heads = arrowPart(helper, PartTypes.MAIN.get(), Const.Materials.IRON);
        ItemStack rod = arrowPart(helper, PartTypes.ROD.get(), Const.Materials.WOOD);
        ItemStack fletching = arrowPart(helper, PartTypes.FLETCHING.get(), Const.Materials.FEATHER);

        ItemStack expected = ItemStack.EMPTY;
        for (List<ItemStack> grid : List.of(
                List.of(heads, rod, fletching),
                List.of(heads, fletching, rod),
                List.of(rod, heads, fletching),
                List.of(rod, fletching, heads),
                List.of(fletching, heads, rod),
                List.of(fletching, rod, heads)
        )) {
            CraftingInput input = CraftingInput.of(3, 1, grid);
            if (!recipe.matches(input, helper.getLevel())) {
                throw helper.assertionException("Arrow recipe should match " + grid);
            }
            ItemStack arrows = recipe.assemble(input);
            if (expected.isEmpty()) {
                expected = arrows;
            } else if (!ItemStack.isSameItemSameComponents(expected, arrows)) {
                throw helper.assertionException("Arrows crafted with the parts in a different order should stack: " + grid);
            }
        }
        helper.succeed();
    }

    /**
     * One set of parts makes a whole batch of arrows, so swapping or removing a part must not give a full part back for
     * each arrow. Other gear still gives its old parts back.
     */
    private static void arrowsDoNotReturnParts(GameTestHelper helper) {
        ItemStack arrows = createGear(helper, GearItemSets.ARROW.gearItem());
        for (ItemStack newPart : List.of(
                arrowPart(helper, PartTypes.MAIN.get(), Const.Materials.DIAMOND),
                arrowPart(helper, PartTypes.ROD.get(), Const.Materials.IRON),
                arrowPart(helper, PartTypes.FLETCHING.get(), Const.Materials.FEATHER)
        )) {
            if (partSwapReturnsPart(helper, arrows, newPart)) {
                throw helper.assertionException("Swapping a part of an arrow should not return the old part: " + newPart);
            }
        }
        ItemStack pickaxe = createGear(helper, GearItemSets.PICKAXE.gearItem());
        if (!partSwapReturnsPart(helper, pickaxe, arrowPart(helper, PartTypes.ROD.get(), Const.Materials.IRON))) {
            throw helper.assertionException("Swapping the rod of a pickaxe should return the old rod");
        }

        ItemStack tip = arrowPart(helper, PartTypes.TIP.get(), Const.Materials.DIAMOND);
        if (modKitReturnsTip(helper, arrows, tip)) {
            throw helper.assertionException("Removing the tip of an arrow should not return the tip");
        }
        if (!modKitReturnsTip(helper, pickaxe, tip)) {
            throw helper.assertionException("Removing the tip of a pickaxe should return the tip");
        }
        helper.succeed();
    }

    private static boolean partSwapReturnsPart(GameTestHelper helper, ItemStack gear, ItemStack newPart) {
        CraftingInput input = CraftingInput.of(2, 1, List.of(gear.copy(), newPart));
        var recipe = GearPartSwapRecipe.INSTANCE;
        if (!recipe.matches(input, helper.getLevel())) {
            throw helper.assertionException("Part swap recipe should match " + gear + " and " + newPart);
        }
        return recipe.getRemainingItems(input).stream().anyMatch(stack -> !stack.isEmpty());
    }

    private static boolean modKitReturnsTip(GameTestHelper helper, ItemStack gear, ItemStack tip) {
        ItemStack tipped = gear.copy();
        GearData.addPart(tipped, Objects.requireNonNull(PartInstance.from(tip)));
        ItemStack modKit = SgItems.MOD_KIT.toStack();
        modKit.set(SgDataComponents.PART_TYPE, PartTypes.TIP.get());

        CraftingInput input = CraftingInput.of(2, 1, List.of(tipped, modKit));
        var recipe = ModKitRemovePartRecipe.INSTANCE;
        if (!recipe.matches(input, helper.getLevel())) {
            throw helper.assertionException("Mod kit should be able to remove the tip of " + gear);
        }
        var remaining = recipe.getRemainingItems(input);
        if (remaining.stream().noneMatch(stack -> stack.is(SgItems.MOD_KIT.get()))) {
            throw helper.assertionException("The mod kit should not be used up");
        }
        return remaining.stream().anyMatch(stack -> stack.is(tip.getItem()));
    }

    private static ItemStack arrowPart(GameTestHelper helper, PartType partType, DataResource<Material> material) {
        // Rods are only made for the tool gear type
        GearType gearType = partType == PartTypes.ROD.get() ? GearTypes.TOOL.get() : GearTypes.ARROW.get();
        return craftingPart(helper, partType, gearType, material);
    }

    /**
     * Ingredients must list registered item holders. Recipe viewers make stacks from them, and looking up the mod that
     * added a stack with a direct holder crashes the game.
     */
    private static void ingredientItemsHaveKeys(GameTestHelper helper) {
        Set<String> failures = new TreeSet<>();
        for (RecipeHolder<?> recipe : helper.getLevel().getServer().getRecipeManager().getRecipes()) {
            for (Ingredient ingredient : recipe.value().placementInfo().ingredients()) {
                if (ingredient.items().anyMatch(item -> item.unwrapKey().isEmpty())) {
                    var custom = ingredient.getCustomIngredient();
                    failures.add(custom != null ? custom.getClass().getSimpleName() : recipe.id().toString());
                }
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException("Ingredients list items without registry keys: " + failures);
        }
        helper.succeed();
    }

    /**
     * Upgrade parts (tips, coatings, grips, etc.) can be added to any gear crafting recipe, without the recipe listing
     * them. One part covers a whole batch of arrows.
     */
    private static void gearCraftedWithUpgrades(GameTestHelper helper) {
        ItemStack rod = craftingPart(helper, PartTypes.ROD.get(), GearTypes.TOOL.get(), Const.Materials.IRON);
        ItemStack tip = craftingPart(helper, PartTypes.TIP.get(), GearTypes.TOOL.get(), Const.Materials.DIAMOND);
        ItemStack coating = craftingPart(helper, PartTypes.COATING.get(), GearTypes.TOOL.get(), Const.Materials.NETHERITE);
        ItemStack binding = craftingPart(helper, PartTypes.BINDING.get(), GearTypes.TOOL.get(), Const.Materials.STRING);
        ItemStack grip = craftingPart(helper, PartTypes.GRIP.get(), GearTypes.TOOL.get(), Const.Materials.LEATHER);
        ItemStack lining = craftingPart(helper, PartTypes.LINING.get(), GearTypes.ARMOR.get(), Const.Materials.WOOL);
        ItemStack fletching = craftingPart(helper, PartTypes.FLETCHING.get(), GearTypes.ARROW.get(), Const.Materials.FEATHER);
        ItemStack redCard = new ItemStack(CraftingItems.RED_CARD_UPGRADE);

        // Arrows, from heads and with the blueprint
        for (List<ItemStack> base : List.of(
                List.of(craftingPart(helper, PartTypes.MAIN.get(), GearTypes.ARROW.get(), Const.Materials.DIAMOND), rod, fletching),
                List.of(new ItemStack(GearItemSets.ARROW.blueprint()), new ItemStack(Items.DIAMOND), rod, fletching)
        )) {
            int plainCount = craftGear(helper, GearItemSets.ARROW.gearItem(), 3, base, List.of()).getCount();
            for (List<ItemStack> upgrades : List.of(List.of(tip), List.of(coating), List.of(tip, coating))) {
                int count = craftGear(helper, GearItemSets.ARROW.gearItem(), 3, base, upgrades).getCount();
                if (count < plainCount) {
                    throw helper.assertionException("Expected at least " + plainCount + " arrows with " + upgrades + ", but got " + count);
                }
            }
        }

        // Tools
        ItemStack pickaxeHead = craftingPart(helper, PartTypes.MAIN.get(), GearTypes.PICKAXE.get(), Const.Materials.IRON);
        craftGear(helper, GearItemSets.PICKAXE.gearItem(), 2, List.of(pickaxeHead, rod), List.of());
        craftGear(helper, GearItemSets.PICKAXE.gearItem(), 2, List.of(pickaxeHead, rod), List.of(tip, binding, coating, grip, redCard));

        // Armor, where one recipe lists the lining and the other does not
        ItemStack plates = craftingPart(helper, PartTypes.MAIN.get(), GearTypes.CHESTPLATE.get(), Const.Materials.IRON);
        craftGear(helper, GearItemSets.CHESTPLATE.gearItem(), 1, List.of(plates), List.of(lining, coating));

        // Unsupported and duplicate upgrades are rejected
        for (List<ItemStack> upgrades : List.of(List.of(lining), List.of(tip, tip), List.of(fletching))) {
            List<ItemStack> grid = new ArrayList<>(List.of(pickaxeHead, rod));
            grid.addAll(upgrades);
            ItemStack result = craft(helper, grid);
            if (!result.isEmpty()) {
                throw helper.assertionException("A pickaxe should not be craftable with " + upgrades + ", but got " + result);
            }
        }

        // Shaped recipes, only used by data packs
        var shaped = new ShapedGearRecipe(new Recipe.CommonInfo(false), new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.EQUIPMENT, ""), ShapedRecipePattern.of(
                Map.of('#', Ingredient.of(pickaxeHead.getItem()), '/', Ingredient.of(rod.getItem())), "#", "/"), new ItemStackTemplate(GearItemSets.PICKAXE.gearItem().asItem()));
        for (List<ItemStack> grid : List.of(
                List.of(pickaxeHead, ItemStack.EMPTY, rod, ItemStack.EMPTY),
                List.of(pickaxeHead, tip, rod, coating)
        )) {
            CraftingInput input = CraftingInput.of(2, 2, grid);
            int partCount = (int) grid.stream().filter(stack -> !stack.isEmpty()).count();
            if (!shaped.matches(input, helper.getLevel())
                    || GearData.getConstruction(shaped.assemble(input)).parts().size() != partCount) {
                throw helper.assertionException("Shaped gear recipe should use all parts from " + grid);
            }
        }
        CraftingInput wrongShape = CraftingInput.of(2, 2, List.of(rod, tip, pickaxeHead, ItemStack.EMPTY));
        if (shaped.matches(wrongShape, helper.getLevel())) {
            throw helper.assertionException("Shaped gear recipe should still check its pattern");
        }
        helper.succeed();
    }

    private static ItemStack craftingPart(GameTestHelper helper, PartType partType, GearType gearType, DataResource<Material> material) {
        return partType.getCompoundPartItem(gearType)
                .orElseThrow(() -> helper.assertionException("No " + partType + " part item for " + gearType))
                .create(MaterialInstance.of(material));
    }

    /**
     * Crafts gear with the server's recipes, and checks that every upgrade ended up on it.
     */
    private static ItemStack craftGear(GameTestHelper helper, GearItem item, int basePartCount, List<ItemStack> base, List<ItemStack> upgrades) {
        List<ItemStack> grid = new ArrayList<>(base);
        grid.addAll(upgrades);
        ItemStack result = craft(helper, grid);
        if (!result.is(item.asItem())) {
            throw helper.assertionException("Should craft " + item + " from " + grid + ", but got " + result);
        }
        var parts = GearData.getConstruction(result).parts();
        if (parts.size() != basePartCount + upgrades.size()) {
            throw helper.assertionException(item + " should have all parts from " + grid + ", but has " + parts);
        }
        for (ItemStack upgrade : upgrades) {
            PartType type = Objects.requireNonNull(PartInstance.from(upgrade)).getType();
            if (parts.getPartsOfType(type).size() != 1) {
                throw helper.assertionException(item + " is missing an upgrade from " + grid);
            }
        }
        return result;
    }

    private static ItemStack craft(GameTestHelper helper, List<ItemStack> items) {
        List<ItemStack> grid = new ArrayList<>(items);
        while (grid.size() < 9) grid.add(ItemStack.EMPTY);
        CraftingInput input = CraftingInput.of(3, 3, grid);
        return helper.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    /**
     * #1009, #975: adding a tip to a stack of arrows in the crafting grid consumes one arrow, so it must make one
     * tipped arrow, not a whole stack.
     */
    private static void upgradingArrowsDoesNotDuplicate(GameTestHelper helper) {
        ItemStack arrows = createGear(helper, GearItemSets.ARROW.gearItem());
        arrows.setCount(16);
        ItemStack tip = PartTypes.TIP.get().getCompoundPartItem(GearTypes.ARROW.get())
                .orElseThrow(() -> helper.assertionException("No tip part item for arrows"))
                .create(MaterialInstance.of(Const.Materials.IRON));

        CraftingInput input = CraftingInput.of(2, 1, List.of(arrows, tip));
        if (!GearPartSwapRecipe.INSTANCE.matches(input, helper.getLevel())) {
            throw helper.assertionException("Adding a tip to arrows should match the part swap recipe");
        }
        ItemStack result = GearPartSwapRecipe.INSTANCE.assemble(input);
        if (result.getCount() != 1) {
            throw helper.assertionException("Tipping arrows should make 1 arrow per craft, but made %s", result.getCount());
        }
        helper.succeed();
    }

    /**
     * The smithing table only accepts items that are listed by its recipes' ingredients, so coating materials must be
     * listed there. The coating recipe must also put the coating on the result, not on a throwaway copy.
     */
    private static void smithingTableAppliesCoating(GameTestHelper helper) {
        ItemStack template = SgItems.COATING_SMITHING_TEMPLATE.toStack();
        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        ItemStack gold = new ItemStack(Items.GOLD_INGOT);

        var recipeManager = helper.getLevel().getServer().getRecipeManager();
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, SilentGear.getId("smithing/coating/sword"));
        if (!(recipeManager.byKey(key).map(RecipeHolder::value).orElse(null) instanceof SmithingRecipe coatingRecipe)) {
            throw helper.assertionException("Sword coating smithing recipe is not loaded");
        }
        Ingredient addition = coatingRecipe.additionIngredient()
                .orElseThrow(() -> helper.assertionException("Coating recipe has no addition ingredient"));
        if (addition.items().noneMatch(item -> item.value() == Items.GOLD_INGOT)) {
            throw helper.assertionException("Coating ingredient should list gold ingots, or the smithing table won't accept them");
        }
        if (!recipeManager.propertySet(RecipePropertySet.SMITHING_ADDITION).test(gold)) {
            throw helper.assertionException("The smithing table should accept gold ingots in its addition slot");
        }

        var input = new SmithingRecipeInput(template, sword, gold);
        var recipe = recipeManager.getRecipeFor(RecipeType.SMITHING, input, helper.getLevel())
                .orElseThrow(() -> helper.assertionException("No smithing recipe matches template + sword + gold"));
        ItemStack result = recipe.value().assemble(input);

        PartInstance coating = GearData.getPartOfType(result, PartTypes.COATING.get());
        if (coating == null) {
            throw helper.assertionException("Smithing a coating onto a sword should add a coating part");
        }
        if (!coating.getMaterials().stream().allMatch(m -> m.getId().equals(Const.Materials.GOLD.getId()))) {
            throw helper.assertionException("The coating should be gold, but is %s", coating.getMaterials());
        }
        if (GearData.getPartOfType(sword, PartTypes.COATING.get()) != null) {
            throw helper.assertionException("Smithing should not change the input sword");
        }
        helper.succeed();
    }

    /**
     * The smithing table must not take an upgrade that the gear can't use or already has. It used to give the gear back
     * unchanged, and the upgrade was lost.
     */
    private static void smithingRefusesUpgradesThatDoNotFit(GameTestHelper helper) {
        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        ItemStack magnetic = new ItemStack(CraftingItems.MAGNETIC_UPGRADE);
        ItemStack widePlate = new ItemStack(CraftingItems.WIDE_PLATE_UPGRADE);

        ItemStack upgraded = smithUpgrade(helper, sword, magnetic);
        if (GearData.getPartOfType(upgraded, PartTypes.MISC_UPGRADE.get()) == null) {
            throw helper.assertionException("Smithing should put a magnetic upgrade on a sword, got %s", upgraded);
        }
        if (!smithUpgrade(helper, upgraded, magnetic).isEmpty()) {
            throw helper.assertionException("Smithing should not take a magnetic upgrade for a sword that has one");
        }
        if (!smithUpgrade(helper, sword, widePlate).isEmpty()) {
            throw helper.assertionException("Smithing should not take a wide plate upgrade for a sword");
        }
        ItemStack hammer = createGear(helper, GearItemSets.HAMMER.gearItem());
        if (GearData.getPartOfType(smithUpgrade(helper, hammer, widePlate), PartTypes.MISC_UPGRADE.get()) == null) {
            throw helper.assertionException("Smithing should put a wide plate upgrade on a hammer");
        }
        helper.succeed();
    }

    /**
     * Like the smithing table, the anvil must not take an upgrade that the gear can't use or already has. It used to
     * charge levels and take the upgrade for nothing.
     */
    private static void anvilRefusesUpgradesThatDoNotFit(GameTestHelper helper) {
        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        ItemStack hammer = createGear(helper, GearItemSets.HAMMER.gearItem());
        ItemStack magnetic = new ItemStack(CraftingItems.MAGNETIC_UPGRADE);
        ItemStack widePlate = new ItemStack(CraftingItems.WIDE_PLATE_UPGRADE);
        List<String> failures = new ArrayList<>();

        ItemStack upgraded = getAnvilResult(helper, sword, magnetic);
        if (GearData.getPartOfType(upgraded, PartTypes.MISC_UPGRADE.get()) == null) {
            failures.add("did not put a magnetic upgrade on a sword");
        }
        if (GearData.getPartOfType(getAnvilResult(helper, hammer, widePlate), PartTypes.MISC_UPGRADE.get()) == null) {
            failures.add("did not put a wide plate upgrade on a hammer");
        }
        if (!getAnvilResult(helper, upgraded, magnetic).isEmpty()) {
            failures.add("took a magnetic upgrade for a sword that has one");
        }
        if (!getAnvilResult(helper, sword, widePlate).isEmpty()) {
            failures.add("took a wide plate upgrade for a sword");
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException("The anvil %s", String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Gear can have any number of different misc upgrades, so adding another one in an anvil must keep the old ones.
     */
    private static void anvilKeepsExistingUpgrades(GameTestHelper helper) {
        ItemStack gear = createGear(helper, GearItemSets.HAMMER.gearItem());
        int partCount = GearData.getConstruction(gear).parts().size();
        var upgrades = List.of(CraftingItems.MAGNETIC_UPGRADE, CraftingItems.WIDE_PLATE_UPGRADE);
        for (var upgrade : upgrades) {
            gear = getAnvilResult(helper, gear, new ItemStack(upgrade));
        }

        var parts = GearData.getConstruction(gear).parts();
        int upgradeCount = parts.getPartsOfType(PartTypes.MISC_UPGRADE.get()).size();
        if (upgradeCount != upgrades.size() || parts.size() != partCount + upgrades.size()) {
            throw helper.assertionException("Hammer should have %s upgrades and %s parts in total, but has %s and %s",
                    upgrades.size(), partCount + upgrades.size(), upgradeCount, parts.size());
        }
        helper.succeed();
    }

    /**
     * Tridents are hybrid weapons, not melee weapons, but must still use their attack damage and speed when held.
     */
    private static void tridentsAreMeleeWeapons(GameTestHelper helper) {
        for (GearItem item : List.of(GearItemSets.TRIDENT.gearItem(), GearItemSets.SWORD.gearItem())) {
            ItemStack weapon = createGear(helper, item);
            var properties = GearData.getProperties(weapon);
            var modifiers = weapon.getAttributeModifiers();
            // Players have 1 attack damage and 4 attack speed without a weapon
            double damage = modifiers.compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);
            double speed = modifiers.compute(Attributes.ATTACK_SPEED, 4.0, EquipmentSlot.MAINHAND);
            double expectedDamage = 1.0 + properties.getNumber(GearProperties.ATTACK_DAMAGE);
            double expectedSpeed = properties.getNumber(GearProperties.ATTACK_SPEED);
            SilentGear.LOGGER.info("Melee {}: damage {}, speed {}", weapon.getItem(), damage, speed);
            if (expectedDamage < 5 || Math.abs(damage - expectedDamage) > 0.01 || Math.abs(speed - expectedSpeed) > 0.01) {
                throw helper.assertionException("%s should have %s attack damage and %s attack speed, but has %s and %s",
                        weapon.getItem(), expectedDamage, expectedSpeed, damage, speed);
            }
        }
        helper.succeed();
    }

    private static ItemStack getAnvilResult(GameTestHelper helper, ItemStack left, ItemStack right) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        AnvilMenu menu = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(left.copy());
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(right.copy());
        menu.createResult();
        return menu.getSlot(AnvilMenu.RESULT_SLOT).getItem();
    }

    private static ItemStack smithUpgrade(GameTestHelper helper, ItemStack gear, ItemStack upgrade) {
        var input = new SmithingRecipeInput(ItemStack.EMPTY, gear, upgrade);
        return helper.getLevel().getServer().getRecipeManager()
                .getRecipeFor(RecipeType.SMITHING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    /**
     * #643: vanilla gear converted to Silent Gear gear must have as many materials as crafting it with blueprints.
     */
    private static void convertedVanillaGearHasFullMaterialCounts(GameTestHelper helper) {
        assertConvertedMaterialCounts(helper, Items.IRON_PICKAXE, 3, 2);
        assertConvertedMaterialCounts(helper, Items.IRON_SWORD, 2, 2);
        assertConvertedMaterialCounts(helper, Items.DIAMOND_CHESTPLATE, 8, 0);
        helper.succeed();
    }

    /**
     * Converted gear must not take over the vanilla item's own components, like its model and attributes, but must keep
     * its enchantments, damage, and name.
     */
    private static void convertedVanillaGearMatchesConstructedGear(GameTestHelper helper) {
        var unbreaking = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING);
        for (Item vanillaItem : List.of(Items.IRON_PICKAXE, Items.IRON_SWORD, Items.DIAMOND_CHESTPLATE)) {
            ItemStack converted = convertVanillaGear(helper, new ItemStack(vanillaItem));
            ItemStack expected = ((GearItem) converted.getItem()).construct(GearData.getConstruction(converted).parts());
            if (!ItemStack.isSameItemSameComponents(converted, expected)) {
                throw helper.assertionException("Converted %s should have the components %s, has %s", vanillaItem, expected.getComponentsPatch(), converted.getComponentsPatch());
            }

            ItemStack original = new ItemStack(vanillaItem);
            original.enchant(unbreaking, 2);
            original.setDamageValue(10);
            original.set(DataComponents.CUSTOM_NAME, Component.literal("Test"));
            ItemStack changed = convertVanillaGear(helper, original);
            if (changed.getEnchantments().getLevel(unbreaking) != 2 || changed.getDamageValue() != 10
                    || !"Test".equals(changed.getHoverName().getString())) {
                throw helper.assertionException("Converted %s should keep its enchantments, damage, and name, has %s", vanillaItem, changed.getComponentsPatch());
            }
        }
        helper.succeed();
    }

    private static ItemStack convertVanillaGear(GameTestHelper helper, ItemStack original) {
        String name = BuiltInRegistries.ITEM.getKey(original.getItem()).getPath();
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, SilentGear.getId("gear/convert/" + name));
        var holder = helper.getLevel().getServer().getRecipeManager().byKey(key)
                .orElseThrow(() -> helper.assertionException("No conversion recipe for %s", name));
        return ((CraftingRecipe) holder.value()).assemble(CraftingInput.of(1, 1, List.of(original)));
    }

    private static void assertConvertedMaterialCounts(GameTestHelper helper, Item vanillaItem, int mainCount, int rodCount) {
        String name = BuiltInRegistries.ITEM.getKey(vanillaItem).getPath();
        ItemStack gear = convertVanillaGear(helper, new ItemStack(vanillaItem));
        var parts = GearData.getConstruction(gear).parts();
        assertMaterialCount(helper, parts.getMains(), mainCount, name + " main");
        if (rodCount > 0) {
            assertMaterialCount(helper, parts.getRods(), rodCount, name + " rod");
        }
    }

    private static void assertMaterialCount(GameTestHelper helper, List<PartInstance> parts, int expected, String what) {
        if (parts.size() != 1) {
            throw helper.assertionException("Converted %s should be one part, found %s", what, parts.size());
        }
        int count = parts.get(0).getMaterials().size();
        if (count != expected) {
            throw helper.assertionException("Converted %s should have %s materials, has %s", what, expected, count);
        }
    }

    /**
     * #977: an alloy must only repair gear made from an alloy of the same materials. All crude alloys share one
     * material ID, so any crude alloy used to repair any crude alloy gear.
     */
    private static void alloysRepairOnlyTheSameAlloy(GameTestHelper helper) {
        MaterialInstance ironGold = crudeAlloy(helper, Const.Materials.IRON, Const.Materials.GOLD);
        ItemStack pickaxe = createGear(helper, GearItemSets.PICKAXE.gearItem(), ironGold);
        pickaxe.setDamageValue(pickaxe.getMaxDamage() / 2);

        // Same materials in a different order (different alloy maker slots)
        MaterialInstance goldIron = crudeAlloy(helper, Const.Materials.GOLD, Const.Materials.IRON);
        if (!goldIron.canRepair(pickaxe)) {
            throw helper.assertionException("An iron and gold crude alloy should repair an iron and gold crude alloy pickaxe");
        }

        MaterialInstance ironCopper = crudeAlloy(helper, Const.Materials.IRON, Const.Materials.COPPER);
        if (ironCopper.canRepair(pickaxe) || ironCopper.getRepairValue(pickaxe) > 0) {
            throw helper.assertionException("An iron and copper crude alloy should not repair an iron and gold crude alloy pickaxe");
        }
        helper.succeed();
    }

    /**
     * Gear whose main part can't be resolved (for example, while data is missing) must keep its properties when
     * recalculated, instead of having them replaced with empty ones (#948).
     */
    private static void gearWithUnknownMainPartKeepsItsProperties(GameTestHelper helper) {
        ItemStack pickaxe = createGear(helper, GearItemSets.PICKAXE.gearItem());
        var propertiesBefore = pickaxe.get(SgDataComponents.GEAR_PROPERTIES);
        if (propertiesBefore == null || !pickaxe.has(DataComponents.TOOL)) {
            throw helper.assertionException("New pickaxe should have properties and a tool component");
        }

        List<PartInstance> parts = new ArrayList<>(GearData.getConstruction(pickaxe).parts());
        parts.removeIf(part -> part.getType() == PartTypes.MAIN.get());
        parts.add(PartInstance.of(DataResource.part("unknown_main_part_for_testing")));
        GearData.writeConstructionParts(pickaxe, parts);
        GearData.recalculateGearData(pickaxe, null);

        if (!propertiesBefore.equals(pickaxe.get(SgDataComponents.GEAR_PROPERTIES)) || !pickaxe.has(DataComponents.TOOL)) {
            throw helper.assertionException("Recalculating a pickaxe with an unknown main part changed its properties");
        }
        helper.succeed();
    }

    /**
     * Materials loaded by the server must have tag ingredients that can list their items. They used to be decoded
     * with a lookup whose tags are never bound, so on dedicated servers anything reading them (like the salvager)
     * crashed, or found no items (#957, #980). In singleplayer the client's synced copy hid the problem.
     */
    private static void materialTagIngredientsResolve(GameTestHelper helper) {
        Material iron = Const.Materials.IRON.get();
        if (iron == null) {
            throw helper.assertionException("Iron material is not loaded");
        }
        var ingredient = iron.getIngredient()
                .orElseThrow(() -> helper.assertionException("Iron material has no ingredient"));
        try {
            if (ingredient.items().findAny().isEmpty()) {
                throw helper.assertionException("Iron material ingredient matches no items");
            }
        } catch (UnsupportedOperationException ex) {
            throw helper.assertionException("Iron material ingredient can't list its items: %s", ex.getMessage());
        }
        if (MaterialInstance.of(Const.Materials.IRON).getSalvageItem(PartTypes.MAIN.get()) == null) {
            throw helper.assertionException("Iron material has no salvage item");
        }
        helper.succeed();
    }

    /**
     * A material whose ingredient is a plain tag that no mod adds must still decode, so it can be removed and reported
     * by sync validation instead of failing the entire data reload.
     */
    private static void materialWithMissingTagDecodes(GameTestHelper helper) {
        Identifier file = SilentGear.getId("silentgear_materials/iron.json");
        JsonObject json;
        try (var reader = helper.getLevel().getServer().getResourceManager().openAsReader(file)) {
            json = JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException ex) {
            throw helper.assertionException("Could not read %s: %s", file, ex);
        }
        json.getAsJsonObject("crafting").addProperty("ingredient", "#c:not_a_real_tag_for_testing");

        var registries = helper.getLevel().registryAccess();
        if (MaterialSerializers.DISPATCH_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), json).isSuccess()) {
            throw helper.assertionException("Expected a missing tag to fail to decode without allowMissingTags");
        }
        var ops = RegistryOps.create(JsonOps.INSTANCE, DataResourceManager.allowMissingTags(registries));
        var result = MaterialSerializers.DISPATCH_CODEC.parse(ops, json);
        if (result.isError()) {
            throw helper.assertionException("Material with a missing tag failed to decode: %s",
                    result.error().map(e -> e.message()).orElse(""));
        }
        helper.succeed();
    }

    /**
     * Optional tag ingredients are decoded during a data reload, before the new tags are applied. They must still list
     * the tag's items once tags are applied, instead of keeping whatever (usually nothing) was there while decoding.
     * Otherwise materials like steel and tin salvaged into nothing on dedicated servers.
     */
    @SuppressWarnings("deprecation")
    private static void optionalTagsResolveAfterReload(GameTestHelper helper) {
        AtomicBoolean tagsApplied = new AtomicBoolean(false);
        HolderGetter<Item> items = new HolderGetter<>() {
            @Override
            public Optional<Holder.Reference<Item>> get(ResourceKey<Item> id) {
                return BuiltInRegistries.ITEM.get(id);
            }

            @Override
            public Optional<HolderSet.Named<Item>> get(TagKey<Item> id) {
                // While reloading, tags exist but can't be read until they are applied
                return tagsApplied.get() ? BuiltInRegistries.ITEM.get(id) : Optional.of(HolderSet.emptyNamed(this, id));
            }
        };

        Ingredient ingredient = OptionalTagIngredient.create(items, ItemTags.PLANKS);
        tagsApplied.set(true);
        if (ingredient.items().findAny().isEmpty()) {
            throw helper.assertionException("Optional tag ingredient lists no items after tags were applied");
        }
        helper.succeed();
    }

    /**
     * Gear must stop in its broken state (one durability left) instead of being destroyed, when the config does not
     * allow it to break permanently. Damage of more than one point at a time (sickles cutting many plants, heavy hits
     * on armor, shields blocking) used to go past it and destroy the item (#962, #964, #666).
     */
    private static void gearBreaksInsteadOfBeingDestroyed(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        for (GearItem item : List.of(GearItemSets.SICKLE.gearItem(), GearItemSets.HELMET.gearItem(), GearItemSets.SHIELD.gearItem())) {
            // One heavy hit from above the broken state
            checkBreaksWithoutBeingDestroyed(helper, item, failures, 3, 10);
            // Single points of damage, continuing after it is broken. Ten hits, since the flexible trait (from iron and
            // wood) sometimes cancels one, and three hits were occasionally all cancelled.
            checkBreaksWithoutBeingDestroyed(helper, item, failures, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #966: gear with the red card upgrade must break like vanilla items when it runs out of durability, instead of
     * stopping at one durability (where it wasn't even counted as broken, so it kept working). Salvaging it must use
     * up the red card instead of giving it back.
     */
    private static void redCardGearBreaksPermanently(GameTestHelper helper) {
        ItemStack pickaxe = createGear(helper, GearItemSets.PICKAXE.gearItem());
        CraftingInput input = CraftingInput.of(2, 1, List.of(pickaxe, new ItemStack(CraftingItems.RED_CARD_UPGRADE)));
        if (!GearPartSwapRecipe.INSTANCE.matches(input, helper.getLevel())) {
            throw helper.assertionException("Adding a red card to a pickaxe should match the part swap recipe");
        }
        ItemStack carded = GearPartSwapRecipe.INSTANCE.assemble(input);
        if (!TraitHelper.hasTrait(carded, Const.Traits.RED_CARD)) {
            throw helper.assertionException("Pickaxe with a red card should have the red card trait");
        }

        List<String> salvaged = new GearSalvagingRecipe(Ingredient.of(carded.getItem()))
                .getPossibleResults(new SimpleContainer(carded.copy())).stream()
                .map(template -> BuiltInRegistries.ITEM.getKey(template.item().value()).toString())
                .toList();
        if (salvaged.contains(BuiltInRegistries.ITEM.getKey(CraftingItems.RED_CARD_UPGRADE.asItem()).toString())) {
            throw helper.assertionException("Salvaging a pickaxe should use up its red card, but gave back %s", salvaged);
        }

        int maxDamage = carded.getMaxDamage();
        carded.setDamageValue(maxDamage - 3);
        // Malleable and flexible cancel some of the damage at random, so allow far more hits than needed
        for (int i = 0; i < 1000 && !carded.isEmpty(); ++i) {
            carded.hurtAndBreak(1, helper.getLevel(), (LivingEntity) null, broken -> {});
        }
        if (!carded.isEmpty()) {
            throw helper.assertionException("Pickaxe with a red card should be destroyed when out of durability, but has damage %s of %s (broken: %s)",
                    carded.getDamageValue(), maxDamage, GearHelper.isBroken(carded));
        }
        helper.succeed();
    }

    /**
     * #976: pipes and other mods must be able to insert into machine inputs and extract from machine outputs, but not
     * extract from inputs or insert into outputs.
     */
    private static void machinesWorkWithPipes(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        var handler = helper.getLevel().getCapability(Capabilities.Item.BLOCK, salvager.getBlockPos(), Direction.UP);
        if (handler == null) {
            throw helper.assertionException("Salvager has no item handler for pipes");
        }

        ItemResource pickaxe = ItemResource.of(createGear(helper, GearItemSets.PICKAXE.gearItem()));
        try (var tx = Transaction.openRoot()) {
            if (handler.insert(1, pickaxe, 1, tx) != 0) {
                throw helper.assertionException("Pipes should not insert into salvager output slots");
            }
            if (handler.insert(0, pickaxe, 1, tx) != 1) {
                throw helper.assertionException("Pipes should insert gear into the salvager input slot");
            }
            tx.commit();
        }
        if (salvager.getItem(0).isEmpty()) {
            throw helper.assertionException("Inserted gear did not reach the salvager input slot");
        }

        salvager.setItem(1, new ItemStack(Items.IRON_INGOT, 3));
        try (var tx = Transaction.openRoot()) {
            if (handler.extract(0, pickaxe, 1, tx) != 0) {
                throw helper.assertionException("Pipes should not extract from the salvager input slot");
            }
            if (handler.extract(1, ItemResource.of(Items.IRON_INGOT), 3, tx) != 3) {
                throw helper.assertionException("Pipes should extract from salvager output slots");
            }
            tx.commit();
        }
        if (!salvager.getItem(1).isEmpty()) {
            throw helper.assertionException("Extracted items are still in the salvager output slot");
        }
        helper.succeed();
    }

    /**
     * #969: machines restarted their work whenever their contents changed in any way, so a hopper or pipe moving items
     * (or a player topping up an input) kept resetting the progress bar.
     */
    private static void machineProgressSurvivesAutomation(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        salvager.setItem(0, createGear(helper, GearItemSets.PICKAXE.gearItem()));

        boolean done = false;
        for (int tick = 0; tick < 2000 && !done; ++tick) {
            SalvagerBlockEntity.tick(helper.getLevel(), salvager.getBlockPos(), salvager.getBlockState(), salvager);
            done = salvager.getItem(0).isEmpty();
            if (tick % 5 == 0) {
                // What hoppers and pipes do after moving items
                salvager.setChanged();
            }
        }
        if (!done) {
            throw helper.assertionException("Salvager never finished while items were being moved in and out of it");
        }
        helper.succeed();
    }

    /**
     * #612, #976: salvaged items must stack with matching items in the output, and the salvager must wait for room
     * instead of destroying results that don't fit.
     */
    private static void salvagerStacksOutputWithoutLoss(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        int outputSlots = salvager.getContainerSize() - 1;

        for (int i = 0; i < 2; ++i) {
            salvager.setItem(0, createGear(helper, GearItemSets.PICKAXE.gearItem()));
            runSalvager(helper, salvager, 2000);
            if (!salvager.getItem(0).isEmpty()) {
                throw helper.assertionException("Salvager did not salvage pickaxe %s", i + 1);
            }
        }
        List<ItemStack> outputs = new ArrayList<>();
        for (int slot = 1; slot <= outputSlots; ++slot) {
            if (!salvager.getItem(slot).isEmpty()) {
                outputs.add(salvager.getItem(slot));
            }
        }
        for (int i = 0; i < outputs.size(); ++i) {
            for (int j = i + 1; j < outputs.size(); ++j) {
                ItemStack a = outputs.get(i);
                if (ItemStack.isSameItemSameComponents(a, outputs.get(j)) && a.getCount() < a.getMaxStackSize()) {
                    throw helper.assertionException("Salvaging two pickaxes put %s in separate slots instead of stacking them", a.getItem());
                }
            }
        }
        if (outputs.size() < 2) {
            throw helper.assertionException("Expected a pickaxe to salvage into at least two kinds of items, got %s", outputs);
        }

        // Leave a single free output slot, too few for a pickaxe's results
        for (int slot = 1; slot <= outputSlots; ++slot) {
            salvager.setItem(slot, slot < outputSlots ? new ItemStack(Items.DIRT) : ItemStack.EMPTY);
        }
        salvager.setItem(0, createGear(helper, GearItemSets.PICKAXE.gearItem()));
        runSalvager(helper, salvager, 2000);
        if (salvager.getItem(0).isEmpty()) {
            throw helper.assertionException("Salvager salvaged a pickaxe without room for its results, destroying some of them");
        }
        for (int slot = 1; slot < outputSlots; ++slot) {
            salvager.setItem(slot, ItemStack.EMPTY);
        }
        runSalvager(helper, salvager, 2000);
        if (!salvager.getItem(0).isEmpty()) {
            throw helper.assertionException("Salvager did not continue once its output had room");
        }
        helper.succeed();
    }

    /**
     * #931: materials with {@code can_salvage} set to false (such as barrier) must not be returned when salvaging a
     * part, while the part's other materials still are.
     */
    private static void unsalvageableMaterialsAreNotReturned(GameTestHelper helper) {
        var partItem = PartTypes.MAIN.get().getCompoundPartItem(GearTypes.PICKAXE.get())
                .orElseThrow(() -> helper.assertionException("No pickaxe main part item"));
        ItemStack partStack = partItem.create(List.of(
                MaterialInstance.of(Const.Materials.IRON, new ItemStack(Items.IRON_INGOT)),
                MaterialInstance.of(DataResource.material("barrier"), new ItemStack(Items.BARRIER))));
        PartInstance part = PartInstance.from(partStack);
        if (part == null) {
            throw helper.assertionException("Could not create an iron and barrier pickaxe head");
        }

        List<String> results = SalvagingRecipe.salvagePart(part).stream()
                .map(template -> BuiltInRegistries.ITEM.getKey(template.item().value()).toString())
                .toList();
        if (results.contains("minecraft:barrier")) {
            throw helper.assertionException("Salvaging a part gave back barrier, which has can_salvage set to false: %s", results);
        }
        if (!results.contains("minecraft:iron_ingot")) {
            throw helper.assertionException("Salvaging an iron and barrier part should still give back iron: %s", results);
        }
        helper.succeed();
    }

    private static void runSalvager(GameTestHelper helper, SalvagerBlockEntity salvager, int maxTicks) {
        for (int tick = 0; tick < maxTicks && !salvager.getItem(0).isEmpty(); ++tick) {
            SalvagerBlockEntity.tick(helper.getLevel(), salvager.getBlockPos(), salvager.getBlockState(), salvager);
        }
    }

    /**
     * Machine outputs must stack. On 26.x machines compared stack sizes when checking whether the output matched, so
     * the alloy forge (and metal press and paint mixer) stopped once two items were in the output slot.
     */
    @SuppressWarnings("unchecked")
    private static void alloyForgeOutputStacks(GameTestHelper helper) {
        AlloyMakerBlockEntity<MetalAlloyRecipe> forge = placeMachine(helper, SgBlocks.ALLOY_FORGE.get(), AlloyMakerBlockEntity.class);
        forge.setItem(0, new ItemStack(Items.IRON_INGOT, 4));
        forge.setItem(1, new ItemStack(Items.GOLD_INGOT, 4));

        for (int tick = 0; tick < 4000 && !forge.getItem(0).isEmpty(); ++tick) {
            AlloyMakerBlockEntity.tick(helper.getLevel(), forge.getBlockPos(), forge.getBlockState(), forge);
        }
        ItemStack output = forge.getItem(forge.getOutputSlotIndex());
        if (!forge.getItem(0).isEmpty() || !forge.getItem(1).isEmpty()) {
            throw helper.assertionException("Alloy forge stopped with %s in its output and %s, %s left in its inputs",
                    output, forge.getItem(0), forge.getItem(1));
        }
        if (output.getCount() < 4) {
            throw helper.assertionException("Alloy forge should have made 4 or more alloy items, but made %s", output);
        }
        helper.succeed();
    }

    /**
     * Charging a part in the starlight charger must not charge the materials of the part it was copied from. On 1.21.1
     * those were shared with the parts left in the input slot, which came back starcharged for free after a reload.
     */
    /**
     * DataResources are created fresh by their factory methods and by codecs, so they must be compared by ID and kind,
     * not identity. Material and part resources with the same ID are different things.
     */
    private static void dataResourcesCompareByIdAndKind(GameTestHelper helper) {
        if (!DataResource.material("iron").equals(DataResource.material("iron"))) {
            throw helper.assertionException("Material resources with the same ID should be equal");
        }
        if (DataResource.material("iron").equals(DataResource.part("iron"))) {
            throw helper.assertionException("A material resource should not equal a part resource with the same ID");
        }
        if (DataResource.material("iron").hashCode() != DataResource.material("iron").hashCode()) {
            throw helper.assertionException("Equal material resources should have the same hash code");
        }

        var oak = MaterialInstance.of(DataResource.material("wood/oak"));
        if (!oak.is(DataResource.material("wood/oak"))) {
            throw helper.assertionException("MaterialInstance.is should match a new resource with the same ID");
        }
        if (oak.is(DataResource.material("iron"))) {
            throw helper.assertionException("MaterialInstance.is should not match a different material");
        }
        if (!oak.parentIs(Const.Materials.WOOD)) {
            throw helper.assertionException("Oak's parent should be wood");
        }
        if (MaterialInstance.of(Const.Materials.IRON).parentIs(Const.Materials.WOOD)) {
            throw helper.assertionException("Iron's parent should not be wood");
        }
        helper.succeed();
    }

    private static void chargerDoesNotChargeTheOriginalPart(GameTestHelper helper) {
        var partItem = PartTypes.MAIN.get().getCompoundPartItem(GearTypes.PICKAXE.get())
                .orElseThrow(() -> helper.assertionException("No pickaxe main part item"));
        ItemStack part = partItem.create(List.of(
                MaterialInstance.of(Const.Materials.IRON, new ItemStack(Items.IRON_INGOT)),
                MaterialInstance.of(Const.Materials.IRON, new ItemStack(Items.IRON_INGOT))));
        var charger = new net.silentchaos512.gear.block.charger.ChargerBlockEntity<net.silentchaos512.gear.gear.material.modifier.StarchargedMaterialModifier>(
                net.silentchaos512.gear.setup.SgBlockEntities.STARLIGHT_CHARGER.get(),
                net.silentchaos512.gear.setup.gear.MaterialModifiers.STARCHARGED.get(),
                helper.absolutePos(BlockPos.ZERO),
                SgBlocks.STARLIGHT_CHARGER.get().defaultBlockState()) {
            void chargeForTest(ItemStack stack) {
                chargeMaterial(stack, 3);
            }
        };

        ItemStack charged = part.copy();
        charger.chargeForTest(charged);
        if (countStarchargedItems(charged) != 1) {
            throw helper.assertionException("Charging a part should charge one of its materials, but " + countStarchargedItems(charged) + " are charged");
        }
        if (countStarchargedItems(part) != 0) {
            throw helper.assertionException("Charging a copy of a part also charged " + countStarchargedItems(part) + " of the original part's materials");
        }
        helper.succeed();
    }

    /**
     * Counts the part's materials whose items are starcharged, reading them again like a reload would.
     */
    private static long countStarchargedItems(ItemStack part) {
        List<MaterialInstance> materials = part.getOrDefault(SgDataComponents.MATERIAL_LIST, List.of());
        return materials.stream()
                .map(m -> MaterialInstance.of(m.get(), m.getItem()))
                .filter(m -> m.getModifier(net.silentchaos512.gear.setup.gear.MaterialModifiers.STARCHARGED.get()) != null)
                .count();
    }

    /**
     * #830: grading a part must only raise the grade of its lowest graded material, never lower any grades.
     */
    private static void graderDoesNotLowerPartGrades(GameTestHelper helper) {
        boolean oldConfig = Config.Common.graderCanGradeParts.get();
        Config.Common.graderCanGradeParts.set(true);
        try {
            GraderBlockEntity grader = placeMachine(helper, SgBlocks.MATERIAL_GRADER.get(), GraderBlockEntity.class);
            List<MaterialGrade> startGrades = List.of(MaterialGrade.MAX, MaterialGrade.MAX, MaterialGrade.C);
            var partItem = PartTypes.MAIN.get().getCompoundPartItem(GearTypes.PICKAXE.get())
                    .orElseThrow(() -> helper.assertionException("No pickaxe main part item"));
            ItemStack part = partItem.create(startGrades.stream()
                    .map(grade -> MaterialInstance.of(Const.Materials.IRON, grade.copyWithGrade(new ItemStack(Items.IRON_INGOT))))
                    .toList());

            for (int attempt = 0; attempt < 20; ++attempt) {
                ItemStack input = part.copy();
                grader.setItem(0, input);
                grader.setItem(1, new ItemStack(CraftingItems.GLOWING_DUST, 64));
                for (int slot = 2; slot < grader.getContainerSize(); ++slot) {
                    grader.setItem(slot, ItemStack.EMPTY);
                }
                for (int tick = 0; tick < 2000 && !grader.getItem(0).isEmpty(); ++tick) {
                    GraderBlockEntity.tick(helper.getLevel(), grader.getBlockPos(), grader.getBlockState(), grader);
                }

                ItemStack graded = ItemStack.EMPTY;
                for (int slot = 2; slot < grader.getContainerSize(); ++slot) {
                    if (!grader.getItem(slot).isEmpty()) {
                        graded = grader.getItem(slot);
                    }
                }
                if (graded.isEmpty()) {
                    // Rolled a grade no higher than the current one, so nothing changed
                    grader.setItem(0, ItemStack.EMPTY);
                    continue;
                }
                List<MaterialGrade> before = sortedGrades(part);
                List<MaterialGrade> after = sortedGrades(graded);
                for (int i = 0; i < before.size(); ++i) {
                    if (after.size() != before.size() || after.get(i).ordinal() < before.get(i).ordinal()) {
                        throw helper.assertionException("Grading a part with grades %s changed them to %s", before, after);
                    }
                }
                if (!sortedGrades(part).equals(before)) {
                    throw helper.assertionException("Grading a copy of a part changed the grades of the original");
                }
            }
        } finally {
            Config.Common.graderCanGradeParts.set(oldConfig);
        }
        helper.succeed();
    }

    private static List<MaterialGrade> sortedGrades(ItemStack part) {
        List<MaterialInstance> materials = part.getOrDefault(SgDataComponents.MATERIAL_LIST, List.of());
        return materials.stream()
                .map(m -> {
                    var mod = m.getModifier(MaterialModifiers.GRADE.get());
                    return mod != null ? mod.grade() : MaterialGrade.NONE;
                })
                .sorted(Comparator.comparingInt(MaterialGrade::ordinal).reversed())
                .toList();
    }

    private static <T extends SgContainerBlockEntity> T placeMachine(GameTestHelper helper, Block block, Class<? super T> type) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block);
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        if (!type.isInstance(blockEntity)) {
            throw helper.assertionException("Expected %s at %s, found %s", type.getSimpleName(), pos, blockEntity);
        }
        @SuppressWarnings("unchecked") T result = (T) blockEntity;
        return result;
    }

    private static void checkBreaksWithoutBeingDestroyed(GameTestHelper helper, GearItem item, List<String> failures, int durabilityLeft, int... hits) {
        ItemStack gear = createGear(helper, item);
        int maxDamage = gear.getMaxDamage();
        gear.setDamageValue(maxDamage - durabilityLeft);
        for (int amount : hits) {
            gear.hurtAndBreak(amount, helper.getLevel(), (LivingEntity) null, broken -> {});
        }
        String name = BuiltInRegistries.ITEM.getKey(item.asItem()).toString();
        if (gear.isEmpty()) {
            failures.add(String.format("%s was destroyed by %s damage with %d durability left", name, Arrays.toString(hits), durabilityLeft));
        } else if (gear.getDamageValue() != maxDamage - 1 || !GearHelper.isBroken(gear)) {
            failures.add(String.format("%s should be broken after %s damage, but has damage %d of %d",
                    name, Arrays.toString(hits), gear.getDamageValue(), maxDamage));
        }
    }

    /**
     * One trait file that fails to decode (here, the mistake from #978: "value" instead of "values") must be skipped
     * and reported, not fail the whole reload.
     */
    private static void invalidDataFileIsSkipped(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var validId = SilentGear.getId("bastion");
        var invalidId = SilentGear.getId("invalid_trait_for_testing");
        String original = readResource(helper, server.getResourceManager(), SilentGear.getId("silentgear_traits/bastion.json"));
        // The last "values" is the attribute modifier's (the first is in the conditions)
        int index = original.lastIndexOf("\"values\"");
        if (index < 0) {
            throw helper.assertionException("Could not break the test trait file:\n" + original);
        }
        String json = original.substring(0, index) + "\"value\"" + original.substring(index + "\"values\"".length());
        var resourceManager = withExtraResource(server.getResourceManager(), SilentGear.getId("silentgear_traits/invalid_trait_for_testing.json"), json);

        var manager = new TraitManager();
        manager.injectContext(ICondition.IContext.EMPTY, server.registryAccess());
        try {
            manager.onResourceManagerReload(resourceManager);
        } catch (Exception ex) {
            throw helper.assertionException("One invalid trait failed the whole reload: " + ex);
        }

        if (manager.get(invalidId) != null) {
            throw helper.assertionException("The invalid trait should not have loaded");
        }
        if (manager.get(validId) == null) {
            throw helper.assertionException("Valid traits should still load, but " + validId + " is missing");
        }
        if (manager.getErrorMessages(null).isEmpty()) {
            throw helper.assertionException("The invalid trait should be reported to players");
        }
        helper.succeed();
    }

    /**
     * Reloading or syncing data while another thread iterates over it must not throw a ConcurrentModificationException
     * (#926). The reload happens on the same thread here, between two steps of the iteration, so the test is
     * deterministic.
     */
    private static void dataCanBeIteratedDuringReload(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var resourceManager = server.getResourceManager();
        var manager = new TraitManager();
        manager.injectContext(ICondition.IContext.EMPTY, server.registryAccess());
        manager.onResourceManagerReload(resourceManager);

        var iterator = manager.iterator();
        if (!iterator.hasNext()) {
            throw helper.assertionException("No traits loaded");
        }
        iterator.next();
        manager.onResourceManagerReload(resourceManager);
        try {
            while (iterator.hasNext()) {
                iterator.next();
            }
        } catch (ConcurrentModificationException ex) {
            throw helper.assertionException("Iterating traits during a reload threw " + ex);
        }
        if (manager.stream().findAny().isEmpty()) {
            throw helper.assertionException("Traits should be loaded after the second reload");
        }
        helper.succeed();
    }

    /**
     * #682: materials and parts are found from an item through a lookup instead of testing every one. The result must be
     * the same as testing each in load order, for every item and for every item a material or part lists, including
     * the custom alloy items that differ only by data components.
     */
    private static void itemLookupMatchesTestingEachInOrder(GameTestHelper helper) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            stacks.add(new ItemStack(item));
        }
        for (Material material : SgRegistries.MATERIAL) {
            material.getIngredient().ifPresent(ingredient -> ingredient.items().forEach(item -> stacks.add(new ItemStack(item))));
            if (material instanceof CustomCompoundMaterial) {
                for (Item item : BuiltInRegistries.ITEM) {
                    if (item instanceof CustomMaterialItem customItem) {
                        stacks.add(customItem.create(MaterialInstance.of(material)));
                    }
                }
            }
        }
        for (GearPart part : SgRegistries.PART) {
            part.getIngredient().ifPresent(ingredient -> ingredient.items().forEach(item -> stacks.add(new ItemStack(item))));
        }

        List<String> failures = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;

            // The old way: test every material, and prefer a child material when there is more than one match
            List<Material> materialMatches = new ArrayList<>();
            for (Material material : SgRegistries.MATERIAL) {
                var ingredient = material.getIngredient();
                if (ingredient.isPresent() && ingredient.get().test(stack)) {
                    materialMatches.add(material);
                }
            }
            Material expectedMaterial = materialMatches.isEmpty() ? null : materialMatches.getFirst();
            if (materialMatches.size() > 1) {
                for (Material material : materialMatches) {
                    if (material.getParent() != null) {
                        expectedMaterial = material;
                        break;
                    }
                }
            }
            Material material = SgRegistries.MATERIAL.fromItem(stack);
            if (material != expectedMaterial && failures.size() < 10) {
                failures.add(stack + " " + stack.getComponentsPatch() + ": material " + material + ", expected " + expectedMaterial);
            }

            GearPart expectedPart = null;
            for (GearPart part : SgRegistries.PART) {
                var ingredient = part.getIngredient();
                if (ingredient.isPresent() && ingredient.get().test(stack)) {
                    expectedPart = part;
                    break;
                }
            }
            GearPart part = SgRegistries.PART.fromItem(stack);
            if (part != expectedPart && failures.size() < 10) {
                failures.add(stack + " " + stack.getComponentsPatch() + ": part " + part + ", expected " + expectedPart);
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        if (SgRegistries.MATERIAL.fromItem(new ItemStack(Items.IRON_INGOT)) == null) {
            throw helper.assertionException("Iron ingots should be a material");
        }
        helper.succeed();
    }

    /**
     * #682: the item lookup is cached, so it must be rebuilt when materials are reloaded.
     */
    private static void itemLookupSeesReloadedMaterials(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var base = server.getResourceManager();
        var id = SilentGear.getId("bedrock_material_for_testing");
        String flint = readResource(helper, base, SilentGear.getId("silentgear_materials/flint.json"));
        String json = flint.replace("\"minecraft:flint\"", "\"minecraft:bedrock\"");
        if (json.equals(flint)) {
            throw helper.assertionException("Could not change the test material's ingredient:\n" + flint);
        }
        var bedrock = new ItemStack(Items.BEDROCK);

        var manager = new MaterialManager();
        manager.injectContext(ICondition.IContext.EMPTY, server.registryAccess());
        manager.onResourceManagerReload(base);
        if (manager.fromItem(bedrock) != null) {
            throw helper.assertionException("Bedrock should not be a material before the reload");
        }
        manager.onResourceManagerReload(withExtraResource(base, SilentGear.getId("silentgear_materials/" + id.getPath() + ".json"), json));
        var material = manager.fromItem(bedrock);
        if (material == null || !id.equals(manager.getKey(material))) {
            throw helper.assertionException("Bedrock should be " + id + " after the reload, got " + material);
        }
        manager.onResourceManagerReload(base);
        if (manager.fromItem(bedrock) != null) {
            throw helper.assertionException("Bedrock should not be a material after reloading without it");
        }
        helper.succeed();
    }

    private static String readResource(GameTestHelper helper, ResourceManager resourceManager, Identifier id) {
        try (var reader = resourceManager.openAsReader(id)) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (IOException ex) {
            throw helper.assertionException("Could not read " + id + ": " + ex);
        }
    }

    /**
     * Wraps a resource manager so that it also lists one extra JSON file, as if a datapack added it.
     */
    private static ResourceManager withExtraResource(ResourceManager base, Identifier id, String content) {
        var source = base.listPacks().findFirst().orElseThrow();
        var extra = new Resource(source, () -> new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
        return new ResourceManager() {
            @Override
            public Set<String> getNamespaces() {
                return base.getNamespaces();
            }

            @Override
            public List<Resource> getResourceStack(Identifier location) {
                return location.equals(id) ? List.of(extra) : base.getResourceStack(location);
            }

            @Override
            public Map<Identifier, Resource> listResources(String path, ResourceManager.Selector filter) {
                Map<Identifier, Resource> map = new LinkedHashMap<>(base.listResources(path, filter));
                if (id.getPath().startsWith(path + "/") && filter.isIncluded(id)) {
                    map.put(id, extra);
                }
                return map;
            }

            @Override
            public Map<Identifier, List<Resource>> listResourceStacks(String path, ResourceManager.Selector filter) {
                return base.listResourceStacks(path, filter);
            }

            @Override
            public Stream<PackResources> listPacks() {
                return base.listPacks();
            }

            @Override
            public Optional<Resource> getResource(Identifier location) {
                return location.equals(id) ? Optional.of(extra) : base.getResource(location);
            }
        };
    }

    /**
     * Fires real shots from vanilla and Silent Gear bows and crossbows and checks ranged stats and damage balance:
     * Power works on Silent Gear arrows (#1011), bows and crossbows use their projectile speed (#1012), crossbows use
     * the arrow's speed (#925), speed changes range but not damage, flint arrows match vanilla arrows, and the best
     * gear stays near twice vanilla damage. Also logs a table of every combination.
     */
    private static void rangedWeaponStatsAndDamage(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        var power = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.POWER);

        Map<String, ItemStack> weapons = new LinkedHashMap<>();
        weapons.put("vanilla bow", new ItemStack(Items.BOW));
        weapons.put("vanilla crossbow", new ItemStack(Items.CROSSBOW));
        for (var main : List.of(Const.Materials.WOOD, Const.Materials.IRON, Const.Materials.DIAMOND, Const.Materials.AZURE_ELECTRUM)) {
            weapons.put("SG bow " + main.getId().getPath(), buildGear(helper, GearItemSets.BOW.gearItem(), Map.of(
                    PartTypes.MAIN.get(), main, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING)));
            weapons.put("SG crossbow " + main.getId().getPath(), buildGear(helper, GearItemSets.CROSSBOW.gearItem(), Map.of(
                    PartTypes.MAIN.get(), main, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING)));
        }
        Map<String, ItemStack> ammo = new LinkedHashMap<>();
        ammo.put("vanilla arrow", new ItemStack(Items.ARROW));
        for (var head : List.of(DataResource.<Material>material("flint"), Const.Materials.IRON, Const.Materials.DIAMOND, Const.Materials.AZURE_ELECTRUM)) {
            ammo.put("SG arrow " + head.getId().getPath(), buildGear(helper, GearItemSets.ARROW.gearItem(), Map.of(
                    PartTypes.MAIN.get(), head, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.FLETCHING.get(), Const.Materials.FEATHER)));
        }

        // Results by "weapon|ammo|power"
        Map<String, ShotResult> results = new LinkedHashMap<>();
        List<String> lines = new ArrayList<>();
        lines.add("weapon | ammo | power | speed | damage dealt (no crit)");
        weapons.forEach((weaponName, weaponTemplate) -> {
            if (weaponTemplate.getItem() instanceof GearItem) {
                var props = GearData.getProperties(weaponTemplate);
                lines.add(String.format("  %s stats: ranged_damage=%.2f draw_speed=%.2f projectile_speed=%.2f accuracy=%.2f",
                        weaponName, props.getNumber(GearProperties.RANGED_DAMAGE), props.getNumber(GearProperties.DRAW_SPEED),
                        props.getNumber(GearProperties.PROJECTILE_SPEED), props.getNumber(GearProperties.PROJECTILE_ACCURACY)));
            }
            ammo.forEach((ammoName, ammoTemplate) -> {
                for (int powerLevel : new int[]{0, 5}) {
                    ItemStack weapon = weaponTemplate.copy();
                    if (powerLevel > 0) weapon.enchant(power, powerLevel);
                    var arrow = shoot(helper, player, weapon, ammoTemplate.copyWithCount(1), fullChargeTicks(weapon, player));
                    if (arrow == null) {
                        throw helper.assertionException(weaponName + " did not fire " + ammoName);
                    }
                    double speed = arrow.getDeltaMovement().length();
                    float dealt = hitWithArrow(helper, arrow);
                    results.put(weaponName + "|" + ammoName + "|" + powerLevel, new ShotResult(speed, dealt));
                    lines.add(String.format("%s | %s | %d | %.2f | %.2f",
                            weaponName, ammoName, powerLevel, speed, dealt));
                    arrow.discard();
                }
            });
        });
        SilentGear.LOGGER.info("Ranged damage table:\n{}", String.join("\n", lines));

        List<String> failures = new ArrayList<>();
        // #1011: Power V adds 2.5 base damage, for Silent Gear arrows too
        for (String weaponName : List.of("vanilla bow", "SG bow wood")) {
            var without = results.get(weaponName + "|SG arrow iron|0");
            var with = results.get(weaponName + "|SG arrow iron|5");
            // 2.5 base damage at normal speed (3)
            if (with.dealt() - without.dealt() < 6.5) {
                failures.add(String.format("Power V should add about 7.5 damage to iron arrows from a %s, but added %.2f",
                        weaponName, with.dealt() - without.dealt()));
            }
        }
        // Flint arrows match vanilla arrows, iron arrows are better
        var vanillaArrow = results.get("vanilla bow|vanilla arrow|0");
        var flintArrow = results.get("vanilla bow|SG arrow flint|0");
        var ironArrow = results.get("vanilla bow|SG arrow iron|0");
        if (Math.abs(flintArrow.dealt() - vanillaArrow.dealt()) > 1) {
            failures.add(String.format("Flint arrows should do about as much as vanilla arrows (%.1f), but did %.1f", vanillaArrow.dealt(), flintArrow.dealt()));
        }
        if (ironArrow.dealt() <= flintArrow.dealt()) {
            failures.add(String.format("Iron arrows (%.1f) should do more damage than flint arrows (%.1f)", ironArrow.dealt(), flintArrow.dealt()));
        }
        // #925: crossbows use the arrow's speed
        var crossbowSlow = results.get("SG crossbow wood|SG arrow flint|0");
        var crossbowFast = results.get("SG crossbow wood|SG arrow azure_electrum|0");
        if (crossbowFast.speed() < crossbowSlow.speed() * 1.3) {
            failures.add(String.format("Azure electrum arrows (speed %.2f) should fly faster than flint arrows (%.2f) from a crossbow",
                    crossbowFast.speed(), crossbowSlow.speed()));
        }
        // #1012: bows and crossbows use their own projectile speed
        for (String type : List.of("bow", "crossbow")) {
            var slowWeapon = results.get("SG " + type + " wood|vanilla arrow|0");
            var fastWeapon = results.get("SG " + type + " azure_electrum|vanilla arrow|0");
            if (fastWeapon.speed() < slowWeapon.speed() * 1.5) {
                failures.add(String.format("An azure electrum %s (speed %.2f) should shoot faster than a wood one (%.2f)",
                        type, fastWeapon.speed(), slowWeapon.speed()));
            }
        }
        // Speed changes range, not damage, including Power: each shot does what it would at normal speed. Power adds
        // 1 base damage, plus 0.5 per level above the first (vanilla's power.json).
        double powerBonus = 1.0 + 0.5 * (5 - 1);
        weapons.forEach((weaponName, weapon) -> ammo.forEach((ammoName, arrowStack) -> {
            for (int powerLevel : new int[]{0, 5}) {
                var shot = results.get(weaponName + "|" + ammoName + "|" + powerLevel);
                double normalSpeed = weapon.getItem() instanceof CrossbowItem ? 3.15 : 3.0;
                double expectedBase = (arrowStack.getItem() instanceof GearItem ? ProjectileHelper.getArrowBaseDamage(arrowStack) : 2.0)
                        + (weapon.getItem() instanceof GearItem ? ProjectileHelper.getWeaponDamageBonus(weapon) : 0.0)
                        + (powerLevel > 0 ? powerBonus : 0.0);
                double expected = normalSpeed * expectedBase;
                // Vanilla rounds the damage up before it is divided by the speed multiplier
                if (Math.abs(shot.dealt() - expected) > 1.0 + expected * 0.06) {
                    failures.add(String.format("%s with %s, Power %d (speed %.2f) should hit for about %.1f, as at normal speed, but hit for %.1f",
                            weaponName, ammoName, powerLevel, shot.speed(), expected, shot.dealt()));
                }
            }
        }));
        // The best gear stays near twice vanilla damage
        for (String type : List.of("bow", "crossbow")) {
            var best = results.get("SG " + type + " azure_electrum|SG arrow azure_electrum|0");
            if (best.dealt() > (type.equals("bow") ? 15 : 17)) {
                failures.add(String.format("An azure electrum %s with azure electrum arrows should do at most about 2x vanilla damage, but did %.1f", type, best.dealt()));
            }
        }

        // #357, #358: draw speed. A gold bow or crossbow (fast draw) is fully charged sooner than vanilla's 20 or 25 ticks.
        var goldBow = buildGear(helper, GearItemSets.BOW.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.GOLD, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING));
        float drawDelay = GearItemSets.BOW.gearItem().getDrawDelay(goldBow);
        if (drawDelay >= 19) {
            failures.add("A gold bow should draw faster than vanilla, but its draw delay is " + drawDelay);
        } else {
            var quick = shoot(helper, player, goldBow.copy(), new ItemStack(Items.ARROW), Mth.ceil(drawDelay));
            if (quick == null || quick.getDeltaMovement().length() < 2.9) {
                failures.add(String.format("A gold bow released after its draw delay (%.1f ticks) should shoot at full speed, but shot at %.2f",
                        drawDelay, quick != null ? quick.getDeltaMovement().length() : 0));
            }
            if (quick != null) quick.discard();
        }
        var goldCrossbow = buildGear(helper, GearItemSets.CROSSBOW.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.GOLD, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING));
        int chargeTime = GearCrossbowItem.getChargeTime(goldCrossbow, player);
        if (chargeTime >= CrossbowItem.getChargeDuration(goldCrossbow, player)) {
            failures.add("A gold crossbow should load faster than vanilla, but takes " + chargeTime + " ticks");
        } else {
            player.setItemInHand(InteractionHand.MAIN_HAND, goldCrossbow);
            player.getInventory().add(new ItemStack(Items.ARROW));
            goldCrossbow.onUseTick(level, player, goldCrossbow.getUseDuration(player) - chargeTime);
            if (!CrossbowItem.isCharged(goldCrossbow)) {
                failures.add("A gold crossbow released after its charge time (" + chargeTime + " ticks) should be loaded");
            }
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private record ShotResult(double speed, float dealt) {}

    /**
     * Blowguns are a tube with optional upgrades, and darts are made directly from one material with the blueprint.
     */
    private static void blowgunAndDartCrafting(GameTestHelper helper) {
        ItemStack tube = craft(helper, List.of(new ItemStack(GearItemSets.BLOWGUN.blueprint()), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_INGOT)));
        if (!tube.is(GearItemSets.BLOWGUN.mainPart())) {
            throw helper.assertionException("Blueprint and iron should make a blowgun tube, but made " + tube);
        }
        ItemStack binding = craftingPart(helper, PartTypes.BINDING.get(), GearTypes.TOOL.get(), Const.Materials.STRING);
        ItemStack grip = craftingPart(helper, PartTypes.GRIP.get(), GearTypes.TOOL.get(), Const.Materials.LEATHER);
        ItemStack rod = craftingPart(helper, PartTypes.ROD.get(), GearTypes.TOOL.get(), Const.Materials.IRON);
        ItemStack cord = craftingPart(helper, PartTypes.CORD.get(), GearTypes.BOW.get(), Const.Materials.STRING);
        craftGear(helper, GearItemSets.BLOWGUN.gearItem(), 1, List.of(tube), List.of());
        craftGear(helper, GearItemSets.BLOWGUN.gearItem(), 1, List.of(tube), List.of(grip, binding));

        int flint = craftGear(helper, GearItemSets.DART.gearItem(), 1,
                List.of(new ItemStack(GearItemSets.DART.blueprint()), new ItemStack(Items.FLINT)), List.of()).getCount();
        int diamond = craftGear(helper, GearItemSets.DART.gearItem(), 1,
                List.of(new ItemStack(GearItemSets.DART.blueprint()), new ItemStack(Items.DIAMOND)), List.of()).getCount();
        if (flint < 2 || diamond <= flint) {
            throw helper.assertionException("Diamond should make more darts than flint, but they made " + diamond + " and " + flint);
        }

        ItemStack blowgun = createGear(helper, GearItemSets.BLOWGUN.gearItem());
        ItemStack dart = createGear(helper, GearItemSets.DART.gearItem());
        for (ItemStack part : List.of(rod, cord)) {
            if (GearItemSets.BLOWGUN.gearItem().supportsPart(blowgun, Objects.requireNonNull(PartInstance.from(part)))) {
                throw helper.assertionException("Blowguns should not support " + part);
            }
        }
        for (ItemStack part : List.of(rod, grip, binding)) {
            if (GearItemSets.DART.gearItem().supportsPart(dart, Objects.requireNonNull(PartInstance.from(part)))) {
                throw helper.assertionException("Darts should not support " + part);
            }
        }
        helper.succeed();
    }

    /**
     * Using a blowgun shoots one dart right away, uses one durability, and starts a cooldown that depends on the tube's
     * draw speed. The dart's material decides most of the damage. Bows can't shoot darts.
     */
    private static void blowgunShootsDarts(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        // Flint has no trait that changes durability use
        ItemStack blowgun = createGear(helper, GearItemSets.BLOWGUN.gearItem(), MaterialInstance.of(DataResource.material("flint")));

        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, blowgun);
        player.getInventory().add(new ItemStack(Items.ARROW));
        if (blowgun.use(helper.getLevel(), player, InteractionHand.MAIN_HAND) != InteractionResult.FAIL) {
            throw helper.assertionException("A blowgun should not shoot arrows");
        }

        List<Float> damage = new ArrayList<>();
        for (var material : List.of(DataResource.<Material>material("flint"), Const.Materials.DIAMOND)) {
            ItemStack weapon = blowgun.copy();
            ItemStack darts = createGear(helper, GearItemSets.DART.gearItem(), MaterialInstance.of(material));
            darts.setCount(5);
            var dart = shootBlowgun(helper, player, weapon, darts);
            int left = player.getInventory().countItem(GearItemSets.DART.gearItem());
            if (left != 4) {
                throw helper.assertionException("A shot should use 1 of 5 darts, but " + left + " are left");
            }
            if (weapon.getDamageValue() != 1) {
                throw helper.assertionException("A shot should use 1 durability, but used " + weapon.getDamageValue());
            }
            if (!player.getCooldowns().isOnCooldown(weapon)) {
                throw helper.assertionException("The blowgun should be on cooldown after a shot");
            }
            if (!GearBlowgunItem.isShootAnimation(player.getCurrentSwing(), InteractionHand.MAIN_HAND)) {
                throw helper.assertionException("Shooting should play the blowgun's own animation, but the swing is " + player.getCurrentSwing());
            }
            damage.add(hitWithArrow(helper, dart));
            dart.discard();
            // The dart may have dropped, and tests in the same chunk shoot from the same spot
            helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(6),
                    e -> e.getItem().is(GearItemSets.DART.gearItem())).forEach(net.minecraft.world.entity.Entity::discard);
        }
        SilentGear.LOGGER.info("Flint blowgun damage with flint and diamond darts: {}", damage);
        // A fully drawn vanilla bow does 6, without critical hits
        if (damage.get(0) < 2 || damage.get(0) >= 6 || damage.get(1) <= damage.get(0)) {
            throw helper.assertionException("Flint darts should be weaker than vanilla arrows and diamond darts, but flint and diamond did " + damage);
        }

        var item = GearItemSets.BLOWGUN.gearItem();
        int slow = item.getCooldownTicks(createGear(helper, item, MaterialInstance.of(DataResource.material("flint"))));
        int fast = item.getCooldownTicks(createGear(helper, item, MaterialInstance.of(Const.Materials.GOLD)));
        if (fast >= slow) {
            throw helper.assertionException("A gold blowgun should have a shorter cooldown (" + fast + ") than a flint one (" + slow + ")");
        }

        if (((net.minecraft.world.item.ProjectileWeaponItem) Items.BOW).getAllSupportedProjectiles().test(new ItemStack(GearItemSets.DART.gearItem()))) {
            throw helper.assertionException("Bows should not shoot darts");
        }
        helper.succeed();
    }

    /**
     * Darts break on impact sometimes, more often when made of weak materials. The rest can be picked up, from blocks
     * and from mobs they hit.
     */
    private static void dartsMayBreakOnImpact(GameTestHelper helper) {
        ItemStack gold = createGear(helper, GearItemSets.DART.gearItem(), MaterialInstance.of(Const.Materials.GOLD));
        ItemStack diamond = createGear(helper, GearItemSets.DART.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
        float goldChance = ProjectileHelper.getDartBreakChance(gold);
        float diamondChance = ProjectileHelper.getDartBreakChance(diamond);
        if (!(diamondChance > 0 && diamondChance < 0.2f && goldChance > 0.5f && goldChance < 1)) {
            throw helper.assertionException("Diamond darts should rarely break and gold darts often, but the chances are " + diamondChance + " and " + goldChance);
        }

        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        ItemStack blowgun = createGear(helper, GearItemSets.BLOWGUN.gearItem());

        // Hitting a mob: diamond darts nearly always drop
        int dropped = 0;
        for (int i = 0; i < 10; ++i) {
            var dart = shootBlowgun(helper, player, blowgun.copy(), diamond.copy());
            if (hitWithArrow(helper, dart) <= 0 || !dart.isRemoved()) {
                throw helper.assertionException("The dart should hit the target and be removed");
            }
            var box = player.getBoundingBox().inflate(6);
            for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box, e -> e.getItem().is(GearItemSets.DART.gearItem()))) {
                if (!ItemStack.isSameItemSameComponents(item.getItem(), diamond)) {
                    throw helper.assertionException("Recovered darts should stack with unused ones: " + item.getItem());
                }
                dropped += item.getItem().getCount();
                item.discard();
            }
        }
        if (dropped == 0 || dropped > 10) {
            throw helper.assertionException("Most of 10 diamond darts should drop from mobs, but " + dropped + " did");
        }

        // Hitting a block: some gold darts stick, most break
        // Close enough that the darts fly into it instead of stopping exactly on its surface
        BlockPos wall = BlockPos.containing(player.getEyePosition().add(0, 0, 2));
        var oldState = level.getBlockState(wall);
        level.setBlockAndUpdate(wall, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        int broken = 0;
        final int shots = 60;
        for (int i = 0; i < shots; ++i) {
            var dart = shootBlowgun(helper, player, blowgun.copy(), gold.copy());
            // Straight at the block, without the blowgun's inaccuracy
            dart.setDeltaMovement(0, 0, 2.5);
            for (int t = 0; t < 3 && !dart.isRemoved(); ++t) dart.tick();
            if (dart.isRemoved()) {
                ++broken;
            } else if (dart.getDeltaMovement().lengthSqr() > 0) {
                throw helper.assertionException("The dart should have hit the block");
            }
            dart.discard();
        }
        level.setBlockAndUpdate(wall, oldState);
        if (broken == 0 || broken == shots) {
            throw helper.assertionException("Some gold darts should break and some should not, but " + broken + " of " + shots + " broke");
        }
        helper.succeed();
    }

    private static ItemStack potion(Holder<net.minecraft.world.item.alchemy.Potion> potion) {
        return net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, potion);
    }

    private static ItemStack dip(ItemStack gear, Holder<net.minecraft.world.item.alchemy.Potion> potion) {
        ItemStack result = gear.copy();
        GearDip.set(result, new GearDip(new net.minecraft.world.item.alchemy.PotionContents(potion), GearDip.getMaxHits(gear)));
        return result;
    }

    private static int dipHits(ItemStack stack) {
        GearDip dip = GearDip.get(stack);
        return dip == null ? 0 : dip.hits();
    }

    /**
     * One potion dips one tool or weapon, or up to 8 projectiles, and leaves a bottle. The dip is separate from the
     * item's parts and properties.
     */
    private static void gearCanBeDipped(GameTestHelper helper) {
        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        ItemStack poison = potion(Potions.POISON);

        ItemStack dipped = craft(helper, List.of(sword, poison));
        if (!dipped.is(sword.getItem()) || dipHits(dipped) != Config.Common.dippingHits.get()) {
            throw helper.assertionException("Sword and potion should make a dipped sword, but made " + dipped);
        }
        if (!Objects.equals(sword.get(SgDataComponents.GEAR_CONSTRUCTION), dipped.get(SgDataComponents.GEAR_CONSTRUCTION))
                || !Objects.equals(sword.get(SgDataComponents.GEAR_PROPERTIES), dipped.get(SgDataComponents.GEAR_PROPERTIES))) {
            throw helper.assertionException("Dipping should not change parts or properties");
        }
        if (dipped.getHoverName().equals(sword.getHoverName())) {
            throw helper.assertionException("Dipping should change the name, but it is " + dipped.getHoverName());
        }
        ItemStack recalculated = dipped.copy();
        GearData.recalculateGearData(recalculated, null);
        if (!ItemStack.isSameItemSameComponents(dipped, recalculated)) {
            throw helper.assertionException("Recalculating should not change a dipped item");
        }
        var ops = RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess());
        ItemStack reloaded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, dipped).getOrThrow()).getOrThrow();
        if (!Objects.equals(GearDip.get(dipped), GearDip.get(reloaded))) {
            throw helper.assertionException("The dip should be saved, but loaded " + GearDip.get(reloaded));
        }

        var remaining = net.silentchaos512.gear.crafting.recipe.DippingRecipe.INSTANCE.getRemainingItems(CraftingInput.of(2, 1, List.of(sword, poison)));
        if (!remaining.get(0).isEmpty() || !remaining.get(1).is(Items.GLASS_BOTTLE)) {
            throw helper.assertionException("Dipping should only leave a bottle, but left " + remaining);
        }

        // A second potion replaces the first, but is not wasted on an item that has a full dip of the same kind
        if (!craft(helper, List.of(dipped, poison)).isEmpty()) {
            throw helper.assertionException("Dipping again in the same potion should do nothing");
        }
        ItemStack redipped = craft(helper, List.of(dipped, potion(Potions.SLOWNESS)));
        if (!ItemStack.isSameItemSameComponents(redipped, dip(sword, Potions.SLOWNESS))) {
            throw helper.assertionException("A new potion should replace the old one, but made " + redipped);
        }
        ItemStack used = dipped.copy();
        GearDip.useHit(used);
        if (!ItemStack.isSameItemSameComponents(craft(helper, List.of(used, poison)), dipped)) {
            throw helper.assertionException("Dipping again should refill the hits");
        }

        for (var item : List.of(GearItemSets.DART.gearItem(), GearItemSets.ARROW.gearItem())) {
            ItemStack ammo = createGear(helper, item);
            // Crafting uses one from each slot, so stacks must not be copied
            ammo.setCount(16);
            List<ItemStack> grid = new ArrayList<>(Collections.nCopies(8, ammo));
            grid.add(poison);
            ItemStack result = craft(helper, grid);
            if (result.getCount() != 8 || dipHits(result) != 1) {
                throw helper.assertionException("8 slots of ammo should make 8 with 1 hit, but made " + result);
            }
            if (craft(helper, List.of(ammo, poison)).getCount() != 1) {
                throw helper.assertionException("1 slot of ammo should make 1");
            }
        }

        ItemStack ironDart = createGear(helper, GearItemSets.DART.gearItem());
        ItemStack goldDart = createGear(helper, GearItemSets.DART.gearItem(), MaterialInstance.of(Const.Materials.GOLD));
        for (var grid : List.of(
                List.of(sword, sword, poison),
                List.of(sword, poison, poison),
                List.of(sword, potion(Potions.WATER)),
                List.of(ironDart, goldDart, poison),
                List.of(createGear(helper, GearItemSets.CHESTPLATE.gearItem()), poison),
                List.of(createGear(helper, GearItemSets.SHIELD.gearItem()), poison),
                List.of(createGear(helper, GearItemSets.RING.gearItem()), poison))) {
            ItemStack result = craft(helper, grid);
            if (!result.isEmpty()) {
                throw helper.assertionException(grid + " should not make anything, but made " + result);
            }
        }
        helper.succeed();
    }

    /**
     * Each melee hit that deals damage uses one hit of the dip and applies the potion for 1/8 of its duration. Then the
     * item is the same as before it was dipped.
     */
    private static void dipLastsForAFewHits(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(0, 1, 0));
        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        ItemStack dipped = dip(sword, Potions.SLOWNESS);
        player.setItemInHand(InteractionHand.MAIN_HAND, dipped);

        // Damage that doesn't come from the sword
        cow.hurtServer(level, level.damageSources().thorns(player), 1);
        // No damage
        cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.RESISTANCE, 100, 4));
        hitCow(level, player, cow);
        cow.removeEffect(MobEffects.RESISTANCE);
        final int max = Config.Common.dippingHits.get();
        if (dipHits(dipped) != max || cow.hasEffect(MobEffects.SLOWNESS)) {
            throw helper.assertionException("Only hits with the sword that deal damage should count");
        }

        int fullDuration = Potions.SLOWNESS.value().getEffects().getFirst().getDuration();
        for (int i = 1; i <= max; ++i) {
            cow.removeAllEffects();
            hitCow(level, player, cow);
            var effect = cow.getEffect(MobEffects.SLOWNESS);
            if (effect == null || effect.getDuration() != fullDuration / 8) {
                throw helper.assertionException("Hit " + i + " should slow the target for 1/8 of " + fullDuration + " ticks, but the effect is " + effect);
            }
            if (dipHits(dipped) != max - i) {
                throw helper.assertionException("Hit " + i + " of " + max + " should leave " + (max - i) + " but left " + dipHits(dipped));
            }
        }
        cow.removeAllEffects();
        hitCow(level, player, cow);
        if (cow.hasEffect(MobEffects.SLOWNESS)) {
            throw helper.assertionException("The dip should have run out");
        }
        if (!ItemStack.isSameItemSameComponents(dipped, sword)) {
            throw helper.assertionException("The sword should be the same as before it was dipped");
        }

        // Punching with ammo
        ItemStack dart = dip(createGear(helper, GearItemSets.DART.gearItem()), Potions.SLOWNESS);
        player.setItemInHand(InteractionHand.MAIN_HAND, dart);
        hitCow(level, player, cow);
        if (dipHits(dart) != 1 || cow.hasEffect(MobEffects.SLOWNESS)) {
            throw helper.assertionException("Punching with a dart should not use its dip");
        }

        // Creative mode
        var creative = helper.makeMockPlayer(GameType.CREATIVE);
        creative.getAbilities().instabuild = true;
        moveToShootingSpot(helper, creative);
        dipped = dip(sword, Potions.SLOWNESS);
        creative.setItemInHand(InteractionHand.MAIN_HAND, dipped);
        hitCow(level, creative, cow);
        if (dipHits(dipped) != max || !cow.hasEffect(MobEffects.SLOWNESS)) {
            throw helper.assertionException("In creative mode, a dipped sword should slow the target and keep all " + max + " hits, but has " + dipHits(dipped));
        }
        ItemStack blowgun = dip(createGear(helper, GearItemSets.BLOWGUN.gearItem()), Potions.SLOWNESS);
        var shot = shootBlowgun(helper, creative, blowgun, createGear(helper, GearItemSets.DART.gearItem()).copyWithCount(1));
        hitWithArrow(helper, shot, golem -> {
            if (!golem.hasEffect(MobEffects.SLOWNESS)) {
                throw helper.assertionException("In creative mode, a dipped blowgun should slow the target");
            }
        });
        shot.discard();
        if (dipHits(blowgun) != max) {
            throw helper.assertionException("In creative mode, a dipped blowgun should keep all " + max + " hits, but has " + dipHits(blowgun));
        }
        cow.discard();
        helper.succeed();
    }

    /**
     * Harming adds its full damage to hits that are stronger and weaker than it, once per hit, without letting other
     * hits through the damage cooldown.
     */
    private static void dippedHarmingAddsDamage(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        // Has no armor and lots of health
        var golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, new BlockPos(0, 1, 0));
        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        final int max = Config.Common.dippingHits.get();
        for (float weaponDamage : new float[]{1, 20}) {
            ItemStack dipped = dip(sword, Potions.HARMING);
            player.setItemInHand(InteractionHand.MAIN_HAND, dipped);
            golem.setHealth(golem.getMaxHealth());
            golem.damageCooldownTime = 0;
            golem.hurtServer(level, level.damageSources().playerAttack(player), weaponDamage);
            float dealt = golem.getMaxHealth() - golem.getHealth();
            if (Math.abs(dealt - weaponDamage - 6) > 0.01f || dipHits(dipped) != max - 1) {
                throw helper.assertionException("A " + weaponDamage + " damage hit with Harming should do 6 more and use 1 of " + max + " hits, but did " + dealt + " and left " + dipHits(dipped));
            }
            // Same hit again during the cooldown. Harming's damage counts as the last hit if it was the strongest.
            float before = golem.getHealth();
            golem.hurtServer(level, level.damageSources().playerAttack(player), weaponDamage);
            if (golem.getHealth() != before || dipHits(dipped) != max - 1) {
                throw helper.assertionException("Harming should not reset the damage cooldown");
            }
        }

        // The weapon's traits only activate for the hit, not again for Harming. Adamant adds damage against golems.
        ItemStack adamant = createGear(helper, GearItemSets.SWORD.gearItem(), MaterialInstance.of(DataResource.material("barrier")));
        float[] traitDamage = new float[2];
        for (int i = 0; i < 2; ++i) {
            player.setItemInHand(InteractionHand.MAIN_HAND, i == 0 ? adamant.copy() : dip(adamant, Potions.HARMING));
            golem.setHealth(golem.getMaxHealth());
            golem.damageCooldownTime = 0;
            golem.hurtServer(level, level.damageSources().playerAttack(player), 1);
            traitDamage[i] = golem.getMaxHealth() - golem.getHealth();
        }
        if (traitDamage[0] <= 1 || Math.abs(traitDamage[1] - traitDamage[0] - 6) > 0.01f) {
            throw helper.assertionException("Harming should add 6 to a hit with a damage trait, but it did " + traitDamage[1] + " instead of " + traitDamage[0]);
        }

        // Kills belong to the attacker
        player.setItemInHand(InteractionHand.MAIN_HAND, dip(sword, Potions.HARMING));
        golem.setHealth(3);
        golem.damageCooldownTime = 0;
        golem.hurtServer(level, level.damageSources().playerAttack(player), 1);
        if (!golem.isDeadOrDying() || golem.getLastDamageSource() == null || golem.getLastDamageSource().getEntity() != player) {
            throw helper.assertionException("The player should kill the target with Harming, but the last damage was " + golem.getLastDamageSource());
        }
        golem.discard();

        // Projectiles, which must not count Harming as another hit
        ItemStack trident = dip(createGear(helper, GearItemSets.TRIDENT.gearItem()), Potions.HARMING);
        float[] damage = new float[2];
        for (int i = 0; i < 2; ++i) {
            ItemStack stack = i == 0 ? createGear(helper, GearItemSets.TRIDENT.gearItem()) : trident;
            var thrown = new net.silentchaos512.gear.entity.projectile.GearThrownTrident(level, player, stack);
            thrown.shootFromRotation(player, 0, 0, 0, 2.5f, 0);
            damage[i] = hitWithArrow(helper, thrown);
            if (i == 1 && dipHits(thrown.getPickupItemStackOrigin()) != max - 1) {
                throw helper.assertionException("The trident should lose 1 of " + max + " hits, but has " + dipHits(thrown.getPickupItemStackOrigin()));
            }
            thrown.discard();
        }
        if (damage[0] <= 0 || Math.abs(damage[1] - damage[0] - 6) > 0.01f) {
            throw helper.assertionException("Harming should add 6 damage to a trident, but it did " + damage[1] + " instead of " + damage[0]);
        }
        helper.succeed();
    }

    private static void hitCow(ServerLevel level, Player player, LivingEntity cow) {
        cow.setHealth(cow.getMaxHealth());
        cow.damageCooldownTime = 0;
        cow.hurtServer(level, level.damageSources().playerAttack(player), 1);
    }

    /**
     * Dipped ammo is used before a dipped weapon. Weapons lose a hit when their projectile hits something, not when they
     * shoot. Darts that are recovered from mobs are not dipped anymore.
     */
    private static void dippedProjectilesAndRangedWeapons(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        ItemStack blowgun = createGear(helper, GearItemSets.BLOWGUN.gearItem());
        ItemStack dart = createGear(helper, GearItemSets.DART.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
        ItemStack dippedDart = dip(dart, Potions.SLOWNESS);
        final int max = Config.Common.dippingHits.get();
        Set<Holder<net.minecraft.world.effect.MobEffect>> effects = new HashSet<>();
        var golemEffects = (java.util.function.Consumer<LivingEntity>) golem -> {
            effects.clear();
            golem.getActiveEffects().forEach(e -> effects.add(e.getEffect()));
        };

        // Weapon only
        ItemStack weapon = dip(blowgun, Potions.WEAKNESS);
        var shot = shootBlowgun(helper, player, weapon, dart.copy());
        if (dipHits(weapon) != max) {
            throw helper.assertionException("Shooting should not use the dip before the dart hits");
        }
        // Still counts if the shooter switches items
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(20, weapon);
        hitWithArrow(helper, shot, golemEffects);
        if (dipHits(player.getInventory().getItem(20)) != max - 1 || !effects.equals(Set.of(MobEffects.WEAKNESS))) {
            throw helper.assertionException("The blowgun should lose 1 of " + max + " hits and cause weakness, but has " + dipHits(player.getInventory().getItem(20)) + " and caused " + effects);
        }

        // Both
        weapon = dip(blowgun, Potions.WEAKNESS);
        shot = shootBlowgun(helper, player, weapon, dippedDart.copy());
        hitWithArrow(helper, shot, golemEffects);
        if (dipHits(weapon) != max || !effects.equals(Set.of(MobEffects.SLOWNESS))) {
            throw helper.assertionException("Only the dart's dip should be used, but the blowgun has " + dipHits(weapon) + " hits and the shot caused " + effects);
        }
        if (!ItemStack.isSameItemSameComponents(shot.getPickupItemStackOrigin(), dart)) {
            throw helper.assertionException("A dart that hit a mob should be the same as one that was never dipped");
        }

        // Miss
        BlockPos wall = BlockPos.containing(player.getEyePosition().add(0, 0, 2));
        var oldState = helper.getLevel().getBlockState(wall);
        helper.getLevel().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        shot = shootBlowgun(helper, player, weapon, dippedDart.copy());
        shot.setDeltaMovement(0, 0, 2.5);
        for (int t = 0; t < 3 && !shot.isRemoved(); ++t) shot.tick();
        helper.getLevel().setBlockAndUpdate(wall, oldState);
        if (dipHits(shot.getPickupItemStackOrigin()) != 1 || dipHits(weapon) != max) {
            throw helper.assertionException("Missing should not use any dip");
        }
        shot.discard();

        // Thrown tridents use their own dip
        ItemStack trident = dip(createGear(helper, GearItemSets.TRIDENT.gearItem()), Potions.SLOWNESS);
        var thrown = new net.silentchaos512.gear.entity.projectile.GearThrownTrident(helper.getLevel(), player, trident);
        thrown.shootFromRotation(player, 0, 0, 0, 2.5f, 0);
        hitWithArrow(helper, thrown, golemEffects);
        if (dipHits(thrown.getPickupItemStackOrigin()) != max - 1 || !effects.equals(Set.of(MobEffects.SLOWNESS))) {
            throw helper.assertionException("The trident should lose 1 of " + max + " hits and cause slowness, but has " + dipHits(thrown.getPickupItemStackOrigin()) + " and caused " + effects);
        }
        thrown.discard();

        // Darts may have dropped, and tests in the same chunk shoot from the same spot
        helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(6),
                e -> e.getItem().is(GearItemSets.DART.gearItem())).forEach(net.minecraft.world.entity.Entity::discard);
        helper.succeed();
    }

    private static AbstractArrow shootBlowgun(GameTestHelper helper, Player player, ItemStack blowgun, ItemStack darts) {
        var level = helper.getLevel();
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, blowgun);
        player.getInventory().add(darts);
        var box = player.getBoundingBox().inflate(4);
        Set<AbstractArrow> before = new HashSet<>(level.getEntitiesOfClass(AbstractArrow.class, box));
        if (!blowgun.use(level, player, InteractionHand.MAIN_HAND).consumesAction()) {
            throw helper.assertionException("The blowgun did not shoot");
        }
        return level.getEntitiesOfClass(net.silentchaos512.gear.entity.projectile.GearDartEntity.class, box).stream()
                .filter(a -> !before.contains(a))
                .findFirst()
                .orElseThrow(() -> helper.assertionException("The blowgun did not spawn a dart"));
    }

    /**
     * Moves a mock player to the middle of the test's own chunk, facing south, so their shots and targets stay inside
     * that chunk.
     * <p>
     * Game tests run at a random spot, and only the test's own chunk is sure to tick entities. An entity in the next
     * chunk is invisible to arrows. The spot is above the test area, away from the blocks of other tests that share the
     * chunk.
     */
    private static void moveToShootingSpot(GameTestHelper helper, Player player) {
        player.snapTo(Vec3.atBottomCenterOf(middleOfOwnChunk(helper)), 0f, 0f);
        // Players start with a random head rotation, and crossbows shoot where the head points
        player.setYHeadRot(0f);
    }

    /**
     * Puts a fresh iron golem in the arrow's path and lets the arrow fly into it (without a critical hit). Returns the
     * damage dealt, after damage events. The arrow must come from a player at the
     * {@linkplain #moveToShootingSpot shooting spot}.
     */
    private static float hitWithArrow(GameTestHelper helper, AbstractArrow arrow) {
        return hitWithArrow(helper, arrow, golem -> {});
    }

    private static float hitWithArrow(GameTestHelper helper, AbstractArrow arrow, java.util.function.Consumer<LivingEntity> afterHit) {
        arrow.setCritArrow(false);
        // The arrow's path goes through the middle of the golem, 2 blocks ahead
        var golemPos = arrow.position().add(arrow.getDeltaMovement().normalize().scale(2)).subtract(0, 1.3, 0);
        if (!isEntityTicking(helper.getLevel(), EntityTypes.IRON_GOLEM.getDimensions().makeBoundingBox(golemPos).inflate(0.5))) {
            throw helper.assertionException("The target is not in an entity-ticking chunk, for the arrow at " + arrow.position());
        }
        var golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, helper.relativeVec(golemPos));
        golem.snapTo(golemPos);
        float before = golem.getHealth();
        for (int i = 0; i < 5 && !arrow.isRemoved() && golem.getHealth() == before; ++i) {
            arrow.tick();
        }
        float dealt = before - golem.getHealth();
        afterHit.accept(golem);
        golem.discard();
        return dealt;
    }

    private static boolean isEntityTicking(ServerLevel level, net.minecraft.world.phys.AABB box) {
        for (double x : new double[]{box.minX, box.maxX}) {
            for (double z : new double[]{box.minZ, box.maxZ}) {
                if (!level.isPositionEntityTicking(BlockPos.containing(x, box.minY, z))) return false;
            }
        }
        return true;
    }

    private static int fullChargeTicks(ItemStack weapon, Player player) {
        if (weapon.getItem() instanceof GearCrossbowItem) return GearCrossbowItem.getChargeTime(weapon, player);
        if (weapon.getItem() instanceof CrossbowItem) return CrossbowItem.getChargeDuration(weapon, player);
        return 100;
    }

    /**
     * Fires one shot from a mock player, charged for the given number of ticks, and returns the arrow.
     */
    @Nullable
    private static AbstractArrow shoot(GameTestHelper helper, Player player, ItemStack weapon, ItemStack ammo, int chargeTicks) {
        var level = helper.getLevel();
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        player.getInventory().add(ammo);
        var box = player.getBoundingBox().inflate(4);
        Set<AbstractArrow> before = new HashSet<>(level.getEntitiesOfClass(AbstractArrow.class, box));
        if (weapon.getItem() instanceof CrossbowItem crossbow) {
            // Crossbows load while being used
            weapon.onUseTick(level, player, weapon.getUseDuration(player) - chargeTicks);
            if (!CrossbowItem.isCharged(weapon)) return null;
            crossbow.performShooting(level, player, InteractionHand.MAIN_HAND, weapon, 3.15f, 1.0f, null);
        } else {
            weapon.releaseUsing(level, player, weapon.getUseDuration(player) - chargeTicks);
        }
        return level.getEntitiesOfClass(AbstractArrow.class, box).stream()
                .filter(a -> !before.contains(a))
                .findFirst()
                .orElse(null);
    }


    /**
     * #923: when two traits add the same enchantment, the higher level wins, and a trait never lowers an enchantment
     * the item already has.
     */
    private static void traitEnchantmentsKeepTheHighestLevel(GameTestHelper helper) {
        var looting = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        List<String> failures = new ArrayList<>();

        for (int[] order : new int[][]{{2, 1}, {1, 2}}) {
            ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
            sword.remove(SgDataComponents.TRAIT_ENCHANTMENTS);
            for (int level : order) {
                EnchantmentTraitEffect.single(Enchantments.LOOTING, level).onRecalculatePost(sword, 1);
            }
            int added = sword.getOrDefault(SgDataComponents.TRAIT_ENCHANTMENTS, TraitAddedEnchantments.EMPTY)
                    .enchantments().getOrDefault(Enchantments.LOOTING, 0);
            if (added != 2) {
                failures.add("Looting " + order[0] + " then " + order[1] + " from traits gave Looting " + added + ", expected 2");
            }
        }

        ItemStack sword = createGear(helper, GearItemSets.SWORD.gearItem());
        sword.enchant(looting, 3);
        sword.set(SgDataComponents.TRAIT_ENCHANTMENTS, TraitAddedEnchantments.EMPTY.toMutable().set(Enchantments.LOOTING, 1).toImmutable());
        int level = sword.getEnchantmentLevel(looting);
        if (level != 3) {
            failures.add("A sword enchanted with Looting 3 and a Looting 1 trait has Looting " + level + ", expected 3");
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #867: a Silky tool has Silk Touch for any mod that asks for its enchantment level, not just in loot tables.
     * Apotheosis checks the level itself when a spawner is mined.
     */
    private static void silkyToolsHaveSilkTouch(GameTestHelper helper) {
        var silkTouch = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        ItemStack plain = buildGear(helper, GearItemSets.PICKAXE.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.DIAMOND, PartTypes.ROD.get(), Const.Materials.IRON));
        ItemStack silky = buildGear(helper, GearItemSets.PICKAXE.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.DIAMOND, PartTypes.ROD.get(), Const.Materials.IRON,
                PartTypes.TIP.get(), DataResource.material("amethyst")));
        List<String> failures = new ArrayList<>();

        if (plain.getEnchantmentLevel(silkTouch) != 0) {
            failures.add("A pickaxe without Silky has Silk Touch " + plain.getEnchantmentLevel(silkTouch));
        }
        if (silky.getEnchantmentLevel(silkTouch) != 1) {
            failures.add("A pickaxe with an amethyst tip has Silk Touch " + silky.getEnchantmentLevel(silkTouch) + ", expected 1");
        }

        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockState stone = Blocks.STONE.defaultBlockState();
        var plainDrops = Block.getDrops(stone, helper.getLevel(), pos, null, null, plain);
        if (plainDrops.size() != 1 || !plainDrops.getFirst().is(Items.COBBLESTONE)) {
            failures.add("Stone mined without Silky dropped " + plainDrops + ", expected cobblestone");
        }
        var silkyDrops = Block.getDrops(stone, helper.getLevel(), pos, null, null, silky);
        if (silkyDrops.size() != 1 || !silkyDrops.getFirst().is(Items.STONE)) {
            failures.add("Stone mined with Silky dropped " + silkyDrops + ", expected stone");
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #844: Ignite places fire on the clicked face.
     */
    private static void ignitePlacesFire(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, createGear(helper, GearItemSets.PICKAXE.gearItem()));
        BlockPos stone = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(stone.above(), Blocks.AIR.defaultBlockState());

        var hit = new BlockHitResult(Vec3.atCenterOf(stone).add(0, 0.5, 0), Direction.UP, stone, false);
        var result = Const.Traits.IGNITE.get().onItemUse(new UseOnContext(player, InteractionHand.MAIN_HAND, hit), 1);

        if (!level.getBlockState(stone.above()).is(Blocks.FIRE)) {
            throw helper.assertionException("Ignite did not place fire (result " + result + ", found "
                    + level.getBlockState(stone.above()) + ")");
        }
        helper.succeed();
    }

    /**
     * #724: cached gear colors match the parts, including after a part is swapped on the same stack.
     */
    private static void gearColorsFollowParts(GameTestHelper helper) {
        PartType main = PartTypes.MAIN.get();
        ItemStack gold = createGear(helper, GearItemSets.PICKAXE.gearItem(), MaterialInstance.of(Const.Materials.GOLD));
        ItemStack stack = createGear(helper, GearItemSets.PICKAXE.gearItem());
        int ironColor = net.silentchaos512.gear.client.util.GearColorUtils.getBlendedColorForPartInGear(stack, main);
        int goldColor = net.silentchaos512.gear.client.util.GearColorUtils.getBlendedColorForPartInGear(gold, main);
        if (ironColor == goldColor) {
            throw helper.assertionException("Iron and gold pickaxes both have the color %s", Integer.toHexString(ironColor));
        }
        for (PartType type : List.of(main, PartTypes.ROD.get())) {
            int expected = GearData.getConstruction(stack).parts().getPartsOfType(type).getFirst().getColor(stack.getItem() instanceof GearItem item ? item.getGearType() : null, 0, 0);
            // The second call uses the cache
            for (int i = 0; i < 2; ++i) {
                int color = net.silentchaos512.gear.client.util.GearColorUtils.getBlendedColorForPartInGear(stack, type);
                if (color != expected) {
                    throw helper.assertionException("Color should be %s, but was %s", Integer.toHexString(expected), Integer.toHexString(color));
                }
            }
        }
        GearData.addOrReplacePart(stack, GearData.getConstruction(gold).parts().getPartsOfType(main).getFirst());
        int newColor = net.silentchaos512.gear.client.util.GearColorUtils.getBlendedColorForPartInGear(stack, main);
        if (newColor != goldColor) {
            throw helper.assertionException("The color should be %s after swapping the head, but was %s", Integer.toHexString(goldColor), Integer.toHexString(newColor));
        }
        helper.succeed();
    }

    /**
     * #598: a prospector hammer scans away from the clicked face in every direction, including up and down. Traits that
     * work on the top and bottom of blocks, like Refractive, still do.
     */
    private static void prospectorHammerWorksInEveryDirection(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack hammer = createGear(helper, GearItemSets.PROSPECTOR_HAMMER.gearItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
        var hammerItem = (net.silentchaos512.gear.item.gear.GearProspectorHammerItem) hammer.getItem();
        BlockPos center = middleOfOwnChunk(helper);
        List<String> failures = new ArrayList<>();
        for (Direction face : Direction.values()) {
            Direction scan = face.getOpposite();
            // The other two axes
            Direction side1 = Direction.fromAxisAndDirection(scan.getAxis() == Direction.Axis.X ? Direction.Axis.Y : Direction.Axis.X, Direction.AxisDirection.POSITIVE);
            Direction side2 = Direction.fromAxisAndDirection(scan.getAxis() == Direction.Axis.Z ? Direction.Axis.Y : Direction.Axis.Z, Direction.AxisDirection.POSITIVE);
            // Ores in two corners of the 3x3 area, and others just outside of it: too far to the side, too deep, and behind
            Map<BlockPos, Block> blocks = Map.of(
                    center, Blocks.STONE,
                    center.relative(scan, 4).relative(side1).relative(side2), Blocks.IRON_ORE,
                    center.relative(scan, 2).relative(side1, -1).relative(side2, -1), Blocks.GOLD_ORE,
                    center.relative(scan, 2).relative(side1, 2), Blocks.COAL_ORE,
                    center.relative(scan, 2).relative(side2, 2), Blocks.LAPIS_ORE,
                    center.relative(scan, 5), Blocks.DIAMOND_ORE,
                    center.relative(face, 1), Blocks.EMERALD_ORE);
            blocks.forEach((pos, block) -> level.setBlockAndUpdate(pos, block.defaultBlockState()));

            var hit = new BlockHitResult(Vec3.atCenterOf(center), face, center, false);
            var context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
            var found = hammerItem.getTargetedBlocks(context, 5, face).stream().map(state -> state.getBlock()).collect(java.util.stream.Collectors.toSet());
            if (!found.equals(java.util.Set.of(Blocks.IRON_ORE, Blocks.GOLD_ORE))) {
                failures.add("scanning " + scan + " found " + found);
            }
            var result = hammer.useOn(context);
            // Clicks that do nothing return PASS
            if (result != InteractionResult.SUCCESS) {
                failures.add("using the hammer on the " + face + " face returned " + result);
            }
            // Other tests use this spot too
            blocks.keySet().forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        }

        ItemStack refractiveHammer = createGear(helper, GearItemSets.PROSPECTOR_HAMMER.gearItem(), MaterialInstance.of(DataResource.material("lumium")));
        player.setItemInHand(InteractionHand.MAIN_HAND, refractiveHammer);
        level.setBlockAndUpdate(center, Blocks.STONE.defaultBlockState());
        refractiveHammer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(center).add(0, 0.5, 0), Direction.UP, center, false)));
        if (!level.getBlockState(center.above()).is(SgBlocks.PHANTOM_LIGHT.get())) {
            failures.add("a hammer with Refractive placed " + level.getBlockState(center.above()) + " instead of a phantom light");
        }
        level.setBlockAndUpdate(center.above(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(center, Blocks.AIR.defaultBlockState());

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #1019: a broken prospector hammer must not prospect (or take more damage).
     */
    private static void brokenProspectorHammerDoesNothing(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack hammer = createGear(helper, GearItemSets.PROSPECTOR_HAMMER.gearItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
        BlockPos stone = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
        var hit = new BlockHitResult(Vec3.atCenterOf(stone).add(0.5, 0, 0), Direction.EAST, stone, false);

        var working = hammer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (working != InteractionResult.SUCCESS) {
            throw helper.assertionException("Prospector hammer should prospect when not broken, but returned %s", working);
        }

        hammer.setDamageValue(hammer.getMaxDamage());
        if (!GearHelper.isBroken(hammer)) {
            throw helper.assertionException("Prospector hammer should be broken at damage %s / %s",
                    hammer.getDamageValue(), hammer.getMaxDamage());
        }
        var broken = hammer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (broken != InteractionResult.PASS) {
            throw helper.assertionException("Broken prospector hammer should do nothing, but returned %s", broken);
        }
        helper.succeed();
    }

    /**
     * #1018: Road Maker must not turn grass into a path under a solid block, which vanilla never allows.
     */
    private static void roadMakerSkipsCoveredGrass(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, createGear(helper, GearItemSets.EXCAVATOR.gearItem()));
        BlockPos open = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos covered = open.east();
        for (BlockPos pos : List.of(open, covered)) {
            level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
        }
        level.setBlockAndUpdate(covered.above(), Blocks.STONE.defaultBlockState());

        var hit = new BlockHitResult(Vec3.atCenterOf(open).add(0, 0.5, 0), Direction.UP, open, false);
        var result = Const.Traits.ROAD_MAKER.get().onItemUse(new UseOnContext(player, InteractionHand.MAIN_HAND, hit), 1);

        if (!level.getBlockState(open).is(Blocks.DIRT_PATH)) {
            throw helper.assertionException("Road Maker should make a path on open grass (result %s, found %s)",
                    result, level.getBlockState(open));
        }
        if (!level.getBlockState(covered).is(Blocks.GRASS_BLOCK)) {
            throw helper.assertionException("Road Maker should leave grass under stone alone, but found %s",
                    level.getBlockState(covered));
        }
        helper.succeed();
    }

    /**
     * #854: boots with the Snow Walker trait let players walk on powder snow.
     */
    private static void snowWalkerBootsWalkOnPowderSnow(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack woolBoots = buildGear(helper, GearItemSets.BOOTS.gearItem(), Map.of(PartTypes.MAIN.get(), Const.Materials.WOOL));
        ItemStack ironBoots = buildGear(helper, GearItemSets.BOOTS.gearItem(), Map.of(PartTypes.MAIN.get(), Const.Materials.IRON));
        if (!TraitHelper.hasTrait(woolBoots, Const.Traits.SNOW_WALKER)) {
            throw helper.assertionException("Wool boots should have Snow Walker");
        }

        player.setItemSlot(EquipmentSlot.FEET, woolBoots);
        if (!PowderSnowBlock.canEntityWalkOnPowderSnow(player)) {
            throw helper.assertionException("A player wearing Snow Walker boots sinks in powder snow");
        }
        player.setItemSlot(EquipmentSlot.FEET, ironBoots);
        if (PowderSnowBlock.canEntityWalkOnPowderSnow(player)) {
            throw helper.assertionException("A player wearing iron boots can walk on powder snow");
        }
        helper.succeed();
    }

    private static int explosionCount = 0;
    private static boolean explosionCounterRegistered = false;

    /**
     * #840: Wind Blast goes off when the holder hits something, with the weapon or with a Silent Gear arrow or trident
     * that has it, but not when the holder is hit.
     */
    private static void windBlastTriggersOnHitsOnly(GameTestHelper helper) {
        if (!explosionCounterRegistered) {
            explosionCounterRegistered = true;
            NeoForge.EVENT_BUS.addListener((ExplosionEvent.Start event) -> ++explosionCount);
        }
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        DataResource<Material> breezeRod = DataResource.material("breeze_rod");
        ItemStack sword = buildGear(helper, GearItemSets.SWORD.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.ROD.get(), breezeRod));
        ItemStack trident = buildGear(helper, GearItemSets.TRIDENT.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.ROD.get(), breezeRod));
        ItemStack arrow = buildGear(helper, GearItemSets.ARROW.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.ROD.get(), breezeRod, PartTypes.FLETCHING.get(), Const.Materials.FEATHER));
        List<String> failures = new ArrayList<>();
        for (var gear : Map.of("sword", sword, "trident", trident, "arrow", arrow).entrySet()) {
            if (!TraitHelper.hasTrait(gear.getValue(), Const.Traits.WIND_BLAST)) {
                failures.add("The " + gear.getKey() + " with a breeze rod should have Wind Blast");
            }
        }

        // The holder hits a zombie
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 1));
        int before = explosionCount;
        zombie.hurtServer(level, level.damageSources().playerAttack(player), 2f);
        if (explosionCount == before) failures.add("Hitting a zombie with the sword did not trigger Wind Blast");

        // A zombie hits the holder
        before = explosionCount;
        player.hurtServer(level, level.damageSources().mobAttack(zombie), 2f);
        if (explosionCount != before) failures.add("Being hit by a zombie triggered Wind Blast");
        zombie.discard();

        // A thrown trident hits
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var thrown = new GearThrownTrident(level, player, trident);
        thrown.setDeltaMovement(new Vec3(1, 0, 0).scale(2.5));
        before = explosionCount;
        float dealt = hitWithArrow(helper, thrown);
        if (dealt <= 0) failures.add("The thrown trident missed");
        else if (explosionCount == before) failures.add("A thrown trident did not trigger Wind Blast");
        thrown.discard();

        // An arrow shot from a vanilla bow hits
        var shot = shoot(helper, player, new ItemStack(Items.BOW), arrow.copyWithCount(1), fullChargeTicks(new ItemStack(Items.BOW), player));
        if (shot == null) {
            failures.add("The bow did not fire the arrow");
        } else {
            before = explosionCount;
            dealt = hitWithArrow(helper, shot);
            if (dealt <= 0) failures.add("The arrow missed");
            else if (explosionCount == before) failures.add("An arrow did not trigger Wind Blast");
            shot.discard();
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #835, #685: a saw must chop down every kind of tree, including ones with wide diagonal branches (cherry) and
     * huge fungi and mushrooms, but not a pillar of logs a player built.
     */
    private static void sawChopsDownWholeTrees(GameTestHelper helper) {
        var level = helper.getLevel();
        var features = level.registryAccess().lookupOrThrow(Registries.FEATURE);
        var generator = level.getChunkSource().getGenerator();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        // Grow trees well above the test area, so they don't reach into other tests
        BlockPos origin = helper.absolutePos(new BlockPos(1, 2, 1)).above(48);

        Map<String, Block> trees = new LinkedHashMap<>();
        for (String name : List.of("oak", "fancy_oak", "birch", "super_birch_bees", "spruce", "pine", "mega_spruce",
                "jungle_tree", "mega_jungle_tree", "acacia", "dark_oak", "pale_oak", "cherry", "mangrove",
                "tall_mangrove", "azalea_tree", "swamp_oak")) {
            trees.put(name, Blocks.DIRT);
        }
        trees.put("crimson_fungus", Blocks.CRIMSON_NYLIUM);
        trees.put("warped_fungus", Blocks.WARPED_NYLIUM);
        trees.put("huge_red_mushroom", Blocks.DIRT);
        trees.put("huge_brown_mushroom", Blocks.DIRT);

        List<String> failures = new ArrayList<>();
        for (var entry : trees.entrySet()) {
            for (int seed = 0; seed < 4; ++seed) {
                clearTreeArea(level, origin);
                for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -1, -8), origin.offset(8, -1, 8))) {
                    level.setBlock(pos, entry.getValue().defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                var feature = features.getOrThrow(ResourceKey.create(Registries.FEATURE, Identifier.withDefaultNamespace(entry.getKey())));
                if (!feature.value().place(level, generator, net.minecraft.util.RandomSource.create(seed), origin)) {
                    failures.add(entry.getKey() + "#" + seed + " (did not grow)");
                    continue;
                }
                int before = countTrunkBlocks(level, origin);
                BlockPos start = origin;
                while (!isTrunk(level.getBlockState(start)) && start.getY() < origin.getY() + 8) start = start.above();
                ItemStack saw = createGear(helper, GearItemSets.SAW.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
                player.setItemInHand(InteractionHand.MAIN_HAND, saw);
                var state = level.getBlockState(start);
                GearItemSets.SAW.gearItem().onBlockBreakEvent(saw, player, level, start, state);
                level.removeBlock(start, false);
                int after = countTrunkBlocks(level, origin);
                SilentGear.LOGGER.info("Saw test: {}#{} trunk blocks {} -> {}", entry.getKey(), seed, before, after);
                if (after > 0) {
                    failures.add(entry.getKey() + "#" + seed + " (" + after + "/" + before + " left)");
                }
            }
        }
        // A player-built pillar of logs (no leaves) is not a tree, so only the broken log should go
        clearTreeArea(level, origin);
        for (int y = 0; y < 5; ++y) {
            level.setBlock(origin.above(y), Blocks.OAK_LOG.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        ItemStack saw = createGear(helper, GearItemSets.SAW.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
        player.setItemInHand(InteractionHand.MAIN_HAND, saw);
        GearItemSets.SAW.gearItem().onBlockBreakEvent(saw, player, level, origin, level.getBlockState(origin));
        level.removeBlock(origin, false);
        int pillarLeft = countTrunkBlocks(level, origin);
        if (pillarLeft != 4) {
            failures.add("log pillar without leaves (" + pillarLeft + "/5 left, should be 4)");
        }
        clearTreeArea(level, origin);

        if (!failures.isEmpty()) {
            throw helper.assertionException("Saw did not chop down: %s", String.join(", ", failures));
        }
        helper.succeed();
    }

    /**
     * #650, #875: a hammer must break the 3x3 area around the block being mined, on the face the player mined it from.
     * It used to center the area on whatever block the player's eyes were looking at, so blocks broken by other mods
     * (like Excavation, which recursed until the game crashed) or by players in VR (where you mine with your hand, not
     * your eyes) broke the wrong blocks.
     */
    private static void hammerBreaksAroundTheMinedBlock(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = makePlayerInLevel(helper);
        player.setGameMode(GameType.SURVIVAL);
        ItemStack hammer = createGear(helper, GearItemSets.HAMMER.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);

        // Two 3x3 stone walls facing north, high above the test area. The player looks at the center of wall A.
        BlockPos base = helper.absolutePos(new BlockPos(1, 2, 1)).above(48);
        BlockPos centerA = base.offset(1, 1, 4);
        BlockPos centerB = base.offset(7, 1, 4);
        player.snapTo(centerA.getX() + 0.5, centerA.getY() + 0.5 - player.getEyeHeight(), base.getZ() + 0.5, 0f, 0f);

        List<String> failures = new ArrayList<>();
        try {
            // Mined normally: the area around the block being looked at
            buildWalls(level, centerA, centerB);
            CommonHooks.onLeftClickBlock(player, centerA, Direction.NORTH, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
            player.gameMode.destroyBlock(centerA);
            checkWall(level, centerA, 0, "wall A after mining its center", failures);
            checkWall(level, centerB, 9, "wall B after mining the center of wall A", failures);

            // Broken by another mod, without the player mining it: only that block
            buildWalls(level, centerA, centerB);
            player.gameMode.destroyBlock(centerB);
            checkWall(level, centerA, 9, "wall A after another mod broke the center of wall B", failures);
            checkWall(level, centerB, 8, "wall B after another mod broke its center", failures);

            // Mined while looking somewhere else (VR): the area around the block being mined
            buildWalls(level, centerA, centerB);
            CommonHooks.onLeftClickBlock(player, centerB, Direction.NORTH, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
            player.gameMode.destroyBlock(centerB);
            checkWall(level, centerA, 9, "wall A after mining the center of wall B", failures);
            checkWall(level, centerB, 0, "wall B after mining its center", failures);
        } finally {
            for (BlockPos pos : BlockPos.betweenClosed(base.offset(-1, -1, 0), base.offset(10, 4, 6))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            level.getServer().getPlayerList().remove(player);
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException("Hammer broke the wrong blocks: %s", String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void buildWalls(ServerLevel level, BlockPos... centers) {
        for (BlockPos center : centers) {
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, 0), center.offset(1, 1, 0))) {
                level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void checkWall(ServerLevel level, BlockPos center, int expectedStone, String what, List<String> failures) {
        int stone = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, 0), center.offset(1, 1, 0))) {
            if (level.getBlockState(pos).is(Blocks.STONE)) ++stone;
        }
        if (stone != expectedStone) {
            failures.add(what + ": " + stone + " stone left, expected " + expectedStone);
        }
    }

    /**
     * Harvesting a crop with a sickle uses up one seed to replant it. It used to use up all of them, because loot
     * tables put the seeds in a single stack.
     */
    private static void sickleHarvestUsesOneSeed(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = makePlayerInLevel(helper);
        player.setGameMode(GameType.SURVIVAL);
        // High above the test area, so other tests don't drop items here
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1)).above(100);
        Map<CropBlock, Item> crops = Map.of(
                (CropBlock) Blocks.WHEAT, Items.WHEAT_SEEDS,
                (CropBlock) Blocks.BEETROOTS, Items.BEETROOT_SEEDS,
                SgBlocks.FLAX_PLANT.get(), SgItems.FLAX_SEEDS.get()
        );

        List<String> failures = new ArrayList<>();
        try {
            level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_CLIENTS);
            crops.forEach((crop, seed) -> {
                // One at a time. Crops next to each other check the light level, which may not be up to date yet.
                int seeds = 0;
                for (int i = 0; i < 25; ++i) {
                    level.setBlock(pos, crop.getStateForAge(crop.getMaxAge()), Block.UPDATE_CLIENTS);
                    useOnTop(player, createGear(helper, GearItemSets.SICKLE.gearItem()), pos);
                    if (!level.getBlockState(pos).equals(crop.defaultBlockState())) {
                        failures.add(crop + " was not replanted, found " + level.getBlockState(pos));
                        break;
                    }
                }
                for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4))) {
                    if (drop.getItem().is(seed)) seeds += drop.getItem().getCount();
                    drop.discard();
                }
                // Each crop drops 1 to 4 seeds, 2.7 on average, before one is used up
                if (seeds < 10 || seeds > 75) {
                    failures.add(seeds + " of " + seed + " dropped, expected about 43");
                }
            });
        } finally {
            clearBlocks(level, pos.below(), pos);
            level.getServer().getPlayerList().remove(player);
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Paxels strip logs like an axe and make paths like a shovel
     */
    private static void paxelStripsLogsAndMakesPaths(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = makePlayerInLevel(helper);
        player.setGameMode(GameType.SURVIVAL);
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        List<String> failures = new ArrayList<>();
        try {
            Map.of(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG, Blocks.GRASS_BLOCK, Blocks.DIRT_PATH).forEach((before, after) -> {
                level.setBlock(pos, before.defaultBlockState(), Block.UPDATE_CLIENTS);
                useOnTop(player, createGear(helper, GearItemSets.PAXEL.gearItem()), pos);
                if (!level.getBlockState(pos).is(after)) {
                    failures.add("Using a paxel on " + before + " made " + level.getBlockState(pos).getBlock());
                }
            });
        } finally {
            clearBlocks(level, pos, pos);
            level.getServer().getPlayerList().remove(player);
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * A saw breaks the leaves of the tree without using durability, but leaves a tree next to it alone, even if their
     * leaves touch.
     */
    private static void sawBreaksLeavesOfOneTree(GameTestHelper helper) {
        var level = helper.getLevel();
        ServerPlayer player = makePlayerInLevel(helper);
        player.setGameMode(GameType.SURVIVAL);
        var oak = level.registryAccess().lookupOrThrow(Registries.FEATURE)
                .getOrThrow(ResourceKey.create(Registries.FEATURE, Identifier.withDefaultNamespace("oak"))).value();
        var generator = level.getChunkSource().getGenerator();
        BlockPos origin = helper.absolutePos(new BlockPos(1, 2, 1)).above(140);
        BlockPos otherOrigin = origin.east(4);
        BlockPos min = origin.offset(-8, -1, -8);
        BlockPos max = origin.offset(12, 12, 8);

        List<String> failures = new ArrayList<>();
        try {
            clearBlocks(level, min, max);
            for (BlockPos pos : BlockPos.betweenClosed(min, new BlockPos(max.getX(), min.getY(), max.getZ()))) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            if (!oak.place(level, generator, net.minecraft.util.RandomSource.create(1), origin)
                    || !oak.place(level, generator, net.minecraft.util.RandomSource.create(2), otherOrigin)) {
                throw helper.assertionException("The trees did not grow");
            }
            int logs = countColumn(level, origin);
            int otherLogs = countColumn(level, otherOrigin);

            ItemStack saw = createGear(helper, GearItemSets.SAW.gearItem());
            player.setItemInHand(InteractionHand.MAIN_HAND, saw);
            player.gameMode.destroyBlock(origin);

            if (countColumn(level, origin) != 0) failures.add("The tree still has logs");
            if (countColumn(level, otherOrigin) != otherLogs) failures.add("The other tree lost logs");
            // The log the player breaks counts twice, as part of the tree and as the block being mined. Traits can
            // randomly cancel durability use.
            if (saw.getDamageValue() > logs + 1) {
                failures.add("Chopping down " + logs + " logs did " + saw.getDamageValue() + " damage to the saw");
            }
            int leaves = 0;
            int otherLeaves = 0;
            for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
                if (!level.getBlockState(pos).is(BlockTags.LEAVES)) continue;
                // The trees are 4 blocks apart, so leaves on the far sides can only belong to one of them
                if (pos.getX() <= origin.getX()) ++leaves;
                if (pos.getX() >= otherOrigin.getX()) ++otherLeaves;
            }
            if (leaves != 0) failures.add(leaves + " leaves of the tree are left");
            if (otherLeaves < 20) failures.add("The other tree only has " + otherLeaves + " leaves left on its far side");
        } finally {
            clearBlocks(level, min, max);
            for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, new AABB(origin).inflate(16))) {
                drop.discard();
            }
            level.getServer().getPlayerList().remove(player);
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static int countColumn(ServerLevel level, BlockPos bottom) {
        int count = 0;
        for (int y = 0; y < 12; ++y) {
            if (level.getBlockState(bottom.above(y)).is(BlockTags.LOGS)) ++count;
        }
        return count;
    }

    private static void useOnTop(ServerPlayer player, ItemStack tool, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        tool.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
    }

    private static void clearBlocks(ServerLevel level, BlockPos from, BlockPos to) {
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private static boolean isTrunk(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(Blocks.MUSHROOM_STEM);
    }

    private static int countTrunkBlocks(ServerLevel level, BlockPos origin) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-12, 0, -12), origin.offset(12, 40, 12))) {
            if (isTrunk(level.getBlockState(pos))) ++count;
        }
        return count;
    }

    private static void clearTreeArea(ServerLevel level, BlockPos origin) {
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-12, -1, -12), origin.offset(12, 40, 12))) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
    }

    private static ItemStack buildGear(GameTestHelper helper, GearItem item, Map<PartType, DataResource<Material>> materials) {
        List<PartInstance> parts = new ArrayList<>();
        materials.forEach((partType, material) -> {
            var partItem = partType.getCompoundPartItem(item.getGearType())
                    .orElseThrow(() -> helper.assertionException("No " + partType + " part item for " + item));
            PartInstance part = PartInstance.from(partItem.create(MaterialInstance.of(material)));
            if (part == null) {
                throw helper.assertionException("Could not create " + partType + " part from " + material.getId());
            }
            parts.add(part);
        });
        ItemStack gear = new ItemStack(item);
        GearData.writeConstructionParts(gear, parts);
        GearData.recalculateGearData(gear, null);
        return gear;
    }

    @SafeVarargs
    private static MaterialInstance crudeAlloy(GameTestHelper helper, DataResource<Material>... materials) {
        ItemStack stack = SgItems.CRUDE_ALLOY.get().create(Arrays.stream(materials).map(MaterialInstance::of).toList());
        MaterialInstance alloy = MaterialInstance.from(stack);
        if (alloy == null) {
            throw helper.assertionException("Crude alloy item is not a material: %s", stack);
        }
        return alloy;
    }

    private static ItemStack createGear(GameTestHelper helper, GearItem item) {
        return createGear(helper, item, MaterialInstance.of(Const.Materials.IRON));
    }

    /**
     * Builds gear with the given main material, feather fletching, and wood for every other required part, so tests
     * don't depend on random materials.
     */
    private static ItemStack createGear(GameTestHelper helper, GearItem item, MaterialInstance mainMaterial) {
        List<PartInstance> parts = new ArrayList<>();
        for (PartType partType : item.getRequiredParts()) {
            var material = partType == PartTypes.MAIN.get() ? mainMaterial
                    : partType == PartTypes.FLETCHING.get() ? MaterialInstance.of(Const.Materials.FEATHER)
                    : MaterialInstance.of(Const.Materials.WOOD);
            var partItem = partType.getCompoundPartItem(item.getGearType())
                    .orElseThrow(() -> helper.assertionException("No part item for %s", partType));
            PartInstance part = PartInstance.from(partItem.create(material));
            if (part == null) {
                throw helper.assertionException("Could not create %s part from %s", partType, material.getId());
            }
            parts.add(part);
        }

        ItemStack gear = new ItemStack(item);
        GearData.writeConstructionParts(gear, parts);
        GearData.recalculateGearData(gear, null);
        parts.forEach(part -> part.onAddToGear(gear));
        return gear;
    }

    /**
     * A part with no crafting item, as /sgear_parts dump builds them, must still give its name, materials, and
     * properties instead of crashing (#979).
     */
    public static void partsWithoutItemDescribeSafely(GameTestHelper helper) {
        int count = 0;
        for (GearPart part : SgRegistries.PART) {
            PartInstance instance = PartInstance.of(part);
            var partId = SgRegistries.PART.getKey(part);
            String name;
            try {
                name = part.getDisplayName(instance, part.getType()).getString();
                part.getMaterials(instance);
                for (var property : SgRegistries.GEAR_PROPERTY) {
                    part.getPropertyModifiers(instance, part.getType(), PropertyKey.of(property, GearTypes.ALL.get()));
                }
            } catch (RuntimeException e) {
                throw helper.assertionException("Part %s threw %s", partId, e);
            }
            if (name.isEmpty()) {
                throw helper.assertionException("Part %s has an empty name without an item", partId);
            }
            ++count;
        }
        if (count == 0) {
            throw helper.assertionException("No parts are registered");
        }
        helper.succeed();
    }

    /**
     * A position in the middle of the test's own chunk, above the blocks of other tests that share the chunk.
     * <p>
     * Game tests run at a random spot, and the next chunk may not be loaded yet. Entities there, like dropped items,
     * can't be found.
     */
    private static BlockPos middleOfOwnChunk(GameTestHelper helper) {
        BlockPos origin = helper.absolutePos(BlockPos.ZERO);
        return ChunkPos.containing(origin).getMiddleBlockPosition(origin.getY() + 16);
    }

    /**
     * #981: cows, pigs, and sheep killed by a player sometimes drop sinew (20% each), and other mobs never do.
     */
    private static void animalsDropSinew(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos spot = middleOfOwnChunk(helper);
        var box = new net.minecraft.world.phys.AABB(spot).inflate(3);
        List<String> failures = new ArrayList<>();
        for (var type : List.of(EntityTypes.COW, EntityTypes.PIG, EntityTypes.SHEEP, EntityTypes.ZOMBIE)) {
            for (var old : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
                old.discard();
            }
            int sinew = 0;
            for (int i = 0; i < 40; ++i) {
                var animal = helper.spawnWithNoFreeWill(type, spot.subtract(helper.absolutePos(BlockPos.ZERO)));
                animal.hurtServer(level, level.damageSources().playerAttack(player), 1000f);
            }
            for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
                if (item.getItem().is(CraftingItems.SINEW.asItem())) sinew += item.getItem().getCount();
            }
            boolean shouldDrop = type != EntityTypes.ZOMBIE;
            if (shouldDrop && sinew == 0) {
                failures.add("40 " + BuiltInRegistries.ENTITY_TYPE.getKey(type) + " killed by a player dropped no sinew");
            } else if (!shouldDrop && sinew > 0) {
                failures.add("40 " + BuiltInRegistries.ENTITY_TYPE.getKey(type) + " dropped " + sinew + " sinew");
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Dispensers shoot Silent Gear arrows and darts instead of dropping them, and dipped ones still apply their potion.
     */
    private static void dispensersShootArrowsAndDarts(GameTestHelper helper) {
        var arrowTarget = shootCowWithDispenser(helper, dip(createGear(helper, GearItemSets.ARROW.gearItem()), Potions.WEAKNESS), 0);
        var dartTarget = shootCowWithDispenser(helper, dip(createGear(helper, GearItemSets.DART.gearItem()), Potions.WEAKNESS), 3);
        helper.succeedWhen(() -> {
            if (!arrowTarget.hasEffect(MobEffects.WEAKNESS) || !dartTarget.hasEffect(MobEffects.WEAKNESS)) {
                throw helper.assertionException("Dispensers did not hit the cows with a dipped arrow and dart");
            }
        });
    }

    private static void dispensersShootBullets(GameTestHelper helper) {
        var target = shootCowWithDispenser(helper, createGear(helper, GearItemSets.BULLET.gearItem()), -3);
        helper.succeedWhen(() -> {
            if (target.getHealth() >= target.getMaxHealth()) {
                throw helper.assertionException("The dispenser did not hit the cow with its bullet");
            }
        });
    }

    /**
     * Places a dispenser with one of the item, powers it, and spawns a cow in front of it. This is in the middle of the
     * test's own chunk, since projectiles and cows in the next chunk may not tick. It is above the spot other tests use.
     *
     * @param z Offset from the middle of the chunk. Tests can share a chunk, so each dispenser needs a different one
     */
    private static LivingEntity shootCowWithDispenser(GameTestHelper helper, ItemStack ammo, int z) {
        BlockPos base = middleOfOwnChunk(helper).subtract(helper.absolutePos(BlockPos.ZERO)).offset(-1, 16, z);
        for (int x = 0; x < 3; ++x) {
            helper.setBlock(base.offset(x, 0, 0), Blocks.STONE);
            helper.setBlock(base.offset(x, 1, 0), Blocks.AIR);
            helper.setBlock(base.offset(x, 2, 0), Blocks.AIR);
        }
        BlockPos dispenserPos = base.above();
        helper.setBlock(dispenserPos, Blocks.DISPENSER, helper.getTestRotation().rotate(Direction.EAST));
        helper.getBlockEntity(dispenserPos, net.minecraft.world.level.block.entity.DispenserBlockEntity.class).setItem(0, ammo.copyWithCount(1));
        var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, base.offset(2, 1, 0));
        helper.setBlock(dispenserPos.above(), Blocks.REDSTONE_BLOCK);
        return cow;
    }

    /**
     * A dipped slingshot applies its potion with every kind of ammo, and uses one hit for each. Only arrows leave
     * arrows sticking out of the target.
     */
    private static void dippedSlingshotAndStuckArrows(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        List<String> failures = new ArrayList<>();
        ItemStack slingshot = createGear(helper, GearItemSets.SLINGSHOT.gearItem());
        final int max = Config.Common.dippingHits.get();
        for (ItemStack ammo : List.of(createGear(helper, GearItemSets.BULLET.gearItem()), new ItemStack(SgItems.PEBBLE.get()), new ItemStack(Items.IRON_NUGGET))) {
            String name = ammo.toString();
            ItemStack weapon = dip(slingshot, Potions.WEAKNESS);
            var shot = Objects.requireNonNull(shoot(helper, player, weapon, ammo.copyWithCount(1), 100));
            hitWithArrow(helper, shot, golem -> {
                if (!golem.hasEffect(MobEffects.WEAKNESS)) failures.add(name + " did not apply the slingshot's potion");
                if (golem.getArrowCount() != 0) failures.add(name + " left an arrow in the target");
            });
            shot.discard();
            if (dipHits(weapon) != max - 1) {
                failures.add(name + " should use 1 of " + max + " hits, but left " + dipHits(weapon));
            }
        }

        var dart = shootBlowgun(helper, player, createGear(helper, GearItemSets.BLOWGUN.gearItem()), createGear(helper, GearItemSets.DART.gearItem()).copyWithCount(1));
        hitWithArrow(helper, dart, golem -> {
            if (golem.getArrowCount() != 0) failures.add("A dart left an arrow in the target");
        });
        dart.discard();
        var arrow = Objects.requireNonNull(shoot(helper, player, createGear(helper, GearItemSets.BOW.gearItem()), createGear(helper, GearItemSets.ARROW.gearItem()).copyWithCount(1), 100));
        hitWithArrow(helper, arrow, golem -> {
            if (golem.getArrowCount() != 1) failures.add("An arrow should stick in the target, but it has " + golem.getArrowCount());
        });
        arrow.discard();
        // The dart may have dropped, and tests in the same chunk shoot from the same spot
        helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, player.getBoundingBox().inflate(6),
                e -> e.getItem().is(GearItemSets.DART.gearItem())).forEach(net.minecraft.world.entity.Entity::discard);

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * A slingshot's ranged damage counts for every shot, like with bows. It used to only count for fully drawn ones.
     */
    private static void slingshotDamageWithoutFullDraw(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        List<String> failures = new ArrayList<>();
        for (var material : List.of(Const.Materials.WOOD, Const.Materials.AZURE_ELECTRUM)) {
            ItemStack slingshot = buildGear(helper, GearItemSets.SLINGSHOT.gearItem(), Map.of(
                    PartTypes.MAIN.get(), material, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING));
            double baseDamage = ProjectileHelper.VANILLA_ARROW_DAMAGE + ProjectileHelper.getWeaponDamageBonus(slingshot);
            int fullCharge = Math.round(((GearSlingshotItem) slingshot.getItem()).getDrawDelay(slingshot));
            for (int charge : new int[]{fullCharge * 3 / 4, fullCharge}) {
                var pebble = Objects.requireNonNull(shoot(helper, player, slingshot.copy(), new ItemStack(SgItems.PEBBLE.get()), charge));
                double actual = getBaseDamage(helper, pebble);
                if (pebble.isCritArrow()) {
                    failures.add("Slingshots should not do critical hits, but did when drawn for " + charge + " of " + fullCharge + " ticks");
                }
                pebble.discard();
                String result = String.format("%s slingshot drawn for %d of %d ticks has %.2f base damage, expected %.2f",
                        material.getId().getPath(), charge, fullCharge, actual, baseDamage);
                SilentGear.LOGGER.info(result);
                if (Math.abs(actual - baseDamage) > 0.01) {
                    failures.add(result);
                }
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Slingshots shoot nuggets if the ingot of the same metal is a material, with damage based on that material. The
     * projectile must know its item, or it is invisible.
     */
    private static void slingshotsShootNuggets(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        ItemStack slingshot = createGear(helper, GearItemSets.SLINGSHOT.gearItem());
        double bonus = ProjectileHelper.getWeaponDamageBonus(slingshot);
        List<String> failures = new ArrayList<>();

        // Base damage of each ammo. Gold's ranged damage is lower than a pebble's, so it does the same as a pebble
        Map<ItemLike, Double> ammoDamage = new LinkedHashMap<>();
        ammoDamage.put(SgItems.PEBBLE.get(), 2.0);
        ammoDamage.put(Items.GOLD_NUGGET, 2.0);
        ammoDamage.put(Items.IRON_NUGGET, 2.375);
        ammoDamage.put(CraftingItems.CRIMSON_IRON_NUGGET, 2.75);
        ammoDamage.put(CraftingItems.TYRIAN_STEEL_NUGGET, 4.25);
        ammoDamage.forEach((item, expected) -> {
            ItemStack ammo = new ItemStack(item, 5);
            var projectile = shoot(helper, player, slingshot.copy(), ammo, 100);
            if (projectile == null) {
                failures.add(ammo + " was not shot");
                return;
            }
            double actual = getBaseDamage(helper, projectile) - bonus;
            if (Math.abs(actual - expected) > 0.01) {
                failures.add(String.format("%s has %.3f base damage, expected %.3f", ammo, actual, expected));
            }
            if (!(projectile instanceof SlingshotProjectile shot) || !shot.getItem().is(item.asItem())) {
                failures.add(ammo + " is not drawn as itself in flight");
            }
            int left = player.getInventory().countItem(item.asItem());
            if (left != 4) {
                failures.add("Shooting one of 5 " + ammo + " left " + left);
            }
            projectile.discard();
        });

        // Pebbles are used before nuggets, wherever they are, unless the nuggets are in the off hand
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, slingshot);
        player.getInventory().add(new ItemStack(Items.IRON_NUGGET));
        player.getInventory().add(new ItemStack(Items.STICK));
        player.getInventory().add(new ItemStack(SgItems.PEBBLE.get()));
        if (!player.getProjectile(slingshot).is(SgItems.PEBBLE.get())) {
            failures.add("Pebbles should be used before nuggets, but got " + player.getProjectile(slingshot));
        }
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.GOLD_NUGGET));
        if (!player.getProjectile(slingshot).is(Items.GOLD_NUGGET)) {
            failures.add("Nuggets in the off hand should be used first, but got " + player.getProjectile(slingshot));
        }

        // Creative players without ammo shoot pebbles, not vanilla arrows
        var creative = helper.makeMockPlayer(GameType.CREATIVE);
        creative.getAbilities().instabuild = true;
        moveToShootingSpot(helper, creative);
        var creativeShot = shoot(helper, creative, slingshot.copy(), ItemStack.EMPTY, 100);
        if (!(creativeShot instanceof SlingshotProjectile shot) || !shot.getItem().is(SgItems.PEBBLE.get())) {
            failures.add("Creative players without ammo should shoot a pebble, but shot " + creativeShot);
        }
        if (creativeShot != null) creativeShot.discard();

        // Diamond shards are tagged as nuggets, but there are no diamond ingots
        for (ItemLike item : List.of(CraftingItems.DIAMOND_SHARD, Items.IRON_INGOT, Items.ARROW)) {
            if (GearSlingshotItem.isAmmo(new ItemStack(item))) {
                failures.add(item.asItem() + " should not be slingshot ammo");
            }
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Bullets are made of one material, do the same damage as its nuggets, and are used before other slingshot ammo.
     * They use their material's projectile speed, but can't be dipped, and don't work in bows.
     */
    private static void slingshotBulletCraftingAndDamage(GameTestHelper helper) {
        var bulletItem = GearItemSets.BULLET.gearItem();
        ItemStack crafted = craftGear(helper, bulletItem, 1,
                List.of(new ItemStack(GearItemSets.BULLET.blueprint()), new ItemStack(Items.IRON_INGOT)), List.of());
        List<String> failures = new ArrayList<>();
        int goldCount = craftGear(helper, bulletItem, 1,
                List.of(new ItemStack(GearItemSets.BULLET.blueprint()), new ItemStack(Items.GOLD_INGOT)), List.of()).getCount();
        if (goldCount != 4 || crafted.getCount() <= goldCount) {
            failures.add("A gold ingot should make 4 bullets, and iron should make more, but they made " + goldCount + " and " + crafted.getCount());
        }
        if (GearDip.canDip(crafted)) {
            failures.add("Bullets should not be dippable");
        }
        if (GearItemSets.BOW.gearItem().getAllSupportedProjectiles().test(crafted) || GearItemSets.BLOWGUN.gearItem().getAllSupportedProjectiles().test(crafted)) {
            failures.add("Only slingshots should shoot bullets");
        }

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);
        ItemStack slingshot = createGear(helper, GearItemSets.SLINGSHOT.gearItem());
        double bonus = ProjectileHelper.getWeaponDamageBonus(slingshot);
        Map<DataResource<Material>, Double> damage = Map.of(Const.Materials.GOLD, 2.0, Const.Materials.IRON, 2.375, Const.Materials.TYRIAN_STEEL, 4.25);
        damage.forEach((material, expected) -> {
            ItemStack ammo = createGear(helper, bulletItem, MaterialInstance.of(material)).copyWithCount(5);
            // Shooting empties the stack
            float speed = ProjectileHelper.getSpeedMultiplier(ammo) * ProjectileHelper.getSpeedMultiplier(slingshot);
            var projectile = shoot(helper, player, slingshot.copy(), ammo, 100);
            if (!(projectile instanceof GearBulletEntity bullet)) {
                failures.add(material.getId() + " bullet was not shot, got " + projectile);
                return;
            }
            double actual = getBaseDamage(helper, bullet) - bonus;
            if (Math.abs(actual - expected) > 0.01) {
                failures.add(String.format("%s bullet has %.3f base damage, expected %.3f", material.getId(), actual, expected));
            }
            if (Math.abs(ProjectileHelper.getSpeedMultiplierOf(bullet) - speed) > 0.01) {
                failures.add(material.getId() + " bullet does not use its projectile speed");
            }
            if (!bullet.getItem().is(bulletItem) || player.getInventory().countItem(bulletItem) != 4) {
                failures.add(material.getId() + " bullet is not drawn as itself, or did not use one item");
            }
            bullet.discard();
        });

        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, slingshot);
        for (ItemStack ammo : List.of(new ItemStack(Items.IRON_NUGGET), new ItemStack(SgItems.PEBBLE.get()), crafted.copyWithCount(1))) {
            player.getInventory().add(ammo.copy());
            if (!player.getProjectile(slingshot).is(ammo.getItem())) {
                failures.add(ammo + " should be used before the ammo before it, but got " + player.getProjectile(slingshot));
            }
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Bullets bounce off blocks twice, slower each time, and disappear on the third hit. They can hit a mob after
     * bouncing, but not the shooter. A dispenser shoots them too.
     */
    private static void slingshotBulletsBounce(GameTestHelper helper) {
        for (int x = 0; x < 3; ++x) {
            for (int y = 1; y < 4; ++y) {
                helper.setBlock(new BlockPos(x, y, 1), x == 1 ? Blocks.AIR : Blocks.STONE);
            }
        }
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack ammo = createGear(helper, GearItemSets.BULLET.gearItem()).copyWithCount(1);
        Vec3 middle = helper.absoluteVec(new Vec3(1.5, 2.5, 1.5));
        Vec3 east = helper.absoluteVec(new Vec3(2.5, 2.5, 1.5)).subtract(middle);
        player.snapTo(middle.subtract(0, 1, 0));

        var bullet = (GearBulletEntity) GearItemSets.BULLET.gearItem().createArrow(level, ammo, player, null);
        bullet.setPos(middle);
        bullet.setNoGravity(true);
        bullet.setDeltaMovement(east);
        List<Double> speeds = new ArrayList<>();
        double last = 1;
        for (int i = 0; i < 40 && !bullet.isRemoved(); ++i) {
            bullet.tick();
            double speed = bullet.getDeltaMovement().dot(east);
            if (speed * last < 0) {
                speeds.add(speed);
            }
            if (speed != 0) last = speed;
        }
        if (speeds.size() != GearBulletEntity.MAX_BOUNCES || !bullet.isRemoved()) {
            throw helper.assertionException("A bullet should bounce twice, then disappear, but bounced at speeds " + speeds + ", removed: " + bullet.isRemoved());
        }
        if (Math.abs(speeds.getFirst() + GearBulletEntity.BOUNCE_SPEED) > 0.05 || Math.abs(speeds.getLast()) >= Math.abs(speeds.getFirst())) {
            throw helper.assertionException("A bullet should lose speed with each bounce, but bounced at speeds " + speeds);
        }
        if (player.getHealth() < player.getMaxHealth()) {
            throw helper.assertionException("A bullet should not hit the shooter after bouncing");
        }

        var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new Vec3(1.5, 2, 1.5));
        cow.setNoGravity(true);
        var second = (GearBulletEntity) GearItemSets.BULLET.gearItem().createArrow(level, ammo, player, null);
        // Starts between the cow and the wall, moving away from the cow
        second.setPos(middle.add(east.scale(0.47)));
        second.setNoGravity(true);
        second.setDeltaMovement(east);
        for (int i = 0; i < 5 && !second.isRemoved(); ++i) {
            second.tick();
        }
        if (cow.getHealth() >= cow.getMaxHealth()) {
            throw helper.assertionException("A bullet should hit a mob after bouncing");
        }
        if (!(GearItemSets.BULLET.gearItem().asProjectile(level, middle, ammo, Direction.EAST) instanceof GearBulletEntity)
                || !ammo.has(net.minecraft.core.component.DataComponents.DISPENSE_BEHAVIOR)) {
            throw helper.assertionException("Dispensers should shoot bullets");
        }
        helper.succeed();
    }

    /**
     * Arrows have no getter for this, but they save it. Differences between materials are too small to measure with
     * hits, which are rounded up.
     */
    private static double getBaseDamage(GameTestHelper helper, AbstractArrow arrow) {
        var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        arrow.saveWithoutId(output);
        return output.buildResult().getDoubleOr("damage", -1);
    }

    /**
     * Blowguns and slingshots take bow enchantments, except Infinity, but get less extra damage from them than bows.
     */
    private static void lightRangedWeaponEnchantments(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        moveToShootingSpot(helper, player);

        // Normally, Power V adds 3 base damage, and Flame burns for 5 seconds
        record Case(ItemStack weapon, ItemStack ammo, double speed, float scale) {}
        List<String> failures = new ArrayList<>();
        for (Case c : List.of(
                new Case(createGear(helper, GearItemSets.BLOWGUN.gearItem()), createGear(helper, GearItemSets.DART.gearItem()), 2.5, 0.6f),
                new Case(createGear(helper, GearItemSets.SLINGSHOT.gearItem()), new ItemStack(SgItems.PEBBLE.get()), 3, 0.7f)
        )) {
            String name = BuiltInRegistries.ITEM.getKey(c.weapon().getItem()).getPath();
            for (var key : List.of(Enchantments.POWER, Enchantments.PUNCH, Enchantments.FLAME)) {
                var enchantment = enchantments.getOrThrow(key);
                if (!c.weapon().supportsEnchantment(enchantment) || !c.weapon().isPrimaryItemFor(enchantment)) {
                    failures.add(name + " can't take " + key.identifier());
                }
            }
            var infinity = enchantments.getOrThrow(Enchantments.INFINITY);
            if (c.weapon().supportsEnchantment(infinity) || c.weapon().isPrimaryItemFor(infinity)) {
                failures.add(name + " should not take Infinity");
            }

            float[] damage = new float[2];
            int[] fireTicks = new int[1];
            for (int i = 0; i < 2; ++i) {
                ItemStack weapon = c.weapon().copy();
                if (i == 1) {
                    weapon.enchant(enchantments.getOrThrow(Enchantments.POWER), 5);
                    weapon.enchant(enchantments.getOrThrow(Enchantments.FLAME), 1);
                }
                AbstractArrow projectile = weapon.getItem() instanceof GearBlowgunItem
                        ? shootBlowgun(helper, player, weapon, c.ammo().copyWithCount(1))
                        : shoot(helper, player, weapon, c.ammo().copyWithCount(1), fullChargeTicks(weapon, player));
                damage[i] = hitWithArrow(helper, Objects.requireNonNull(projectile), golem -> fireTicks[0] = golem.getRemainingFireTicks());
                projectile.discard();
            }
            float bonus = damage[1] - damage[0];
            SilentGear.LOGGER.info("{} damage: {}, with Power V: {}, burns for {} ticks", name, damage[0], damage[1], fireTicks[0]);
            // Damage is rounded up
            if (Math.abs(bonus - 3 * c.scale() * c.speed()) > 1.1) {
                failures.add(String.format("Power V on a %s should add about %.1f damage, but added %.1f", name, 3 * c.scale() * c.speed(), bonus));
            }
            if (Math.abs(fireTicks[0] - 100 * c.scale()) > 2) {
                failures.add(String.format("Flame on a %s should burn for about %.0f ticks, but did for %d", name, 100 * c.scale(), fireTicks[0]));
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #938: a dispenser shears a sheep with Silent Gear shears and keeps them, like vanilla shears. Broken shears stay
     * in the dispenser and do nothing.
     */
    private static void dispensersUseGearShears(GameTestHelper helper) {
        ItemStack shears = createGear(helper, GearItemSets.SHEARS.gearItem());
        ItemStack brokenShears = shears.copy();
        brokenShears.setDamageValue(brokenShears.getMaxDamage() - 1);
        if (!GearHelper.isBroken(brokenShears)) {
            throw helper.assertionException("Could not make broken shears for the test");
        }

        var working = setUpShearingDispenser(helper, 0, shears);
        var broken = setUpShearingDispenser(helper, 3, brokenShears);
        helper.succeedWhen(() -> {
            if (!working.sheep().isSheared()) {
                throw helper.assertionException("The dispenser did not shear the sheep with Silent Gear shears");
            }
            if (!working.dispenser().getItem(0).is(GearItemSets.SHEARS.gearItem())) {
                throw helper.assertionException("The dispenser lost its Silent Gear shears");
            }
            if (broken.sheep().isSheared()) {
                throw helper.assertionException("Broken shears in a dispenser sheared a sheep");
            }
            if (!broken.dispenser().getItem(0).is(GearItemSets.SHEARS.gearItem())) {
                throw helper.assertionException("The dispenser spat out its broken shears");
            }
        });
    }

    private record ShearingSetup(net.minecraft.world.level.block.entity.DispenserBlockEntity dispenser, net.minecraft.world.entity.animal.sheep.Sheep sheep) {}

    private static ShearingSetup setUpShearingDispenser(GameTestHelper helper, int z, ItemStack shears) {
        for (int x = 0; x < 3; ++x) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        }
        BlockPos dispenserPos = new BlockPos(0, 1, z);
        helper.setBlock(dispenserPos, Blocks.DISPENSER, helper.getTestRotation().rotate(Direction.EAST));
        var dispenser = helper.getBlockEntity(dispenserPos, net.minecraft.world.level.block.entity.DispenserBlockEntity.class);
        dispenser.setItem(0, shears);
        var sheep = helper.spawnWithNoFreeWill(EntityTypes.SHEEP, new BlockPos(1, 1, z));
        helper.setBlock(dispenserPos.above(), Blocks.REDSTONE_BLOCK);
        return new ShearingSetup(dispenser, sheep);
    }

    /**
     * #893: leaves broken with Silent Gear shears drop the leaf block, as with vanilla shears.
     */
    private static void gearShearsHarvestLeaves(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack shears = createGear(helper, GearItemSets.SHEARS.gearItem());
        BlockPos pos = middleOfOwnChunk(helper);
        List<String> failures = new ArrayList<>();
        for (Block leaves : List.of(Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES)) {
            var drops = Block.getDrops(leaves.defaultBlockState(), level, pos, null, player, shears);
            if (drops.stream().noneMatch(stack -> stack.is(leaves.asItem()))) {
                failures.add(BuiltInRegistries.BLOCK.getKey(leaves) + " dropped " + drops);
            }
        }

        // Mined by a player, the way the game breaks blocks
        ServerPlayer miner = makePlayerInLevel(helper);
        miner.setGameMode(GameType.SURVIVAL);
        miner.setItemInHand(InteractionHand.MAIN_HAND, shears.copy());
        var box = new net.minecraft.world.phys.AABB(pos).inflate(3);
        for (var old : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
            old.discard();
        }
        level.setBlockAndUpdate(pos, Blocks.OAK_LEAVES.defaultBlockState());
        miner.gameMode.destroyBlock(pos);
        var mined = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box).stream()
                .map(net.minecraft.world.entity.item.ItemEntity::getItem)
                .toList();
        if (mined.stream().noneMatch(stack -> stack.is(Items.OAK_LEAVES))) {
            failures.add("oak leaves mined by a player dropped " + mined + " (block is now " + level.getBlockState(pos) + ")");
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException("Leaves broken with Silent Gear shears: " + String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #788: daggers and knives accept melee weapon enchantments, and get Sharpness from the enchanting table.
     */
    private static void daggersTakeWeaponEnchantments(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        List<String> failures = new ArrayList<>();
        for (GearItem item : List.of(GearItemSets.DAGGER.gearItem(), GearItemSets.KNIFE.gearItem())) {
            ItemStack weapon = createGear(helper, item);
            for (var key : List.of(Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.LOOTING, Enchantments.FIRE_ASPECT, Enchantments.KNOCKBACK)) {
                if (!enchantments.getOrThrow(key).value().canEnchant(weapon)) {
                    failures.add(BuiltInRegistries.ITEM.getKey(weapon.getItem()) + " can't take " + key.identifier());
                }
            }
            if (!enchantments.getOrThrow(Enchantments.SHARPNESS).value().isPrimaryItem(weapon)) {
                failures.add(BuiltInRegistries.ITEM.getKey(weapon.getItem()) + " can't get Sharpness from an enchanting table");
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void fastWeaponsScaleEnchantmentDamage(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ServerPlayer player = makePlayerInLevel(helper);
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(1, 1, 1));
        var zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(1, 1, 2));
        java.lang.reflect.Method getEnchantedDamage;
        try {
            getEnchantedDamage = ServerPlayer.class.getDeclaredMethod("getEnchantedDamage", net.minecraft.world.entity.Entity.class, float.class, net.minecraft.world.damagesource.DamageSource.class);
            getEnchantedDamage.setAccessible(true);
        } catch (NoSuchMethodException e) {
            throw helper.assertionException("ServerPlayer#getEnchantedDamage not found: " + e);
        }

        // weapon, enchantment, target, expected bonus over 4 damage
        record Case(ItemStack weapon, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> enchantment, net.minecraft.world.entity.LivingEntity target, float expectedBonus) {}
        List<Case> cases = List.of(
                new Case(new ItemStack(Items.IRON_SWORD), Enchantments.SHARPNESS, pig, 3f),
                new Case(createGear(helper, GearItemSets.SWORD.gearItem()), Enchantments.SHARPNESS, pig, 3f),
                new Case(createGear(helper, GearItemSets.DAGGER.gearItem()), Enchantments.SHARPNESS, pig, 3f * 0.57f),
                new Case(createGear(helper, GearItemSets.KNIFE.gearItem()), Enchantments.SHARPNESS, pig, 3f * 0.67f),
                new Case(createGear(helper, GearItemSets.KATANA.gearItem()), Enchantments.SHARPNESS, pig, 3f * 1.25f),
                new Case(createGear(helper, GearItemSets.KATANA.gearItem()), Enchantments.SMITE, zombie, 12.5f * 1.25f),
                new Case(createGear(helper, GearItemSets.MACHETE.gearItem()), Enchantments.SHARPNESS, pig, 3f * 0.75f),
                new Case(createGear(helper, GearItemSets.MACHETE.gearItem()), Enchantments.SMITE, zombie, 12.5f * 0.75f),
                new Case(createGear(helper, GearItemSets.DAGGER.gearItem()), Enchantments.SMITE, zombie, 12.5f * 0.57f),
                new Case(createGear(helper, GearItemSets.DAGGER.gearItem()), Enchantments.SMITE, pig, 0f)
        );
        List<String> failures = new ArrayList<>();
        for (Case c : cases) {
            c.weapon().enchant(enchantments.getOrThrow(c.enchantment()), 5);
            player.setItemInHand(InteractionHand.MAIN_HAND, c.weapon());
            float damage;
            try {
                damage = (float) getEnchantedDamage.invoke(player, c.target(), 4f, player.damageSources().playerAttack(player));
            } catch (ReflectiveOperationException e) {
                throw helper.assertionException("Couldn't call getEnchantedDamage: " + e);
            }
            float bonus = damage - 4f;
            if (Math.abs(bonus - c.expectedBonus()) > 0.01f) {
                failures.add(String.format("%s with %s V against %s: bonus %.2f, expected %.2f",
                        BuiltInRegistries.ITEM.getKey(c.weapon().getItem()), c.enchantment().identifier().getPath(),
                        c.target().getType().toShortString(), bonus, c.expectedBonus()));
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }
    /**
     * Storage mods like Refined Storage find an item by comparing the stack the client sends back with the stored one
     * (#889). A material with a plain text name (like a data pack's {"text": "Realmite"}) gave gear a name with a text
     * component argument, which the network turns into a plain string, so the copies no longer matched.
     */
    private static void gearNamesSurviveNetworkSync(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        // A missing material is named with literal text, like data pack materials with a "text" name
        var literalNamed = MaterialInstance.of(DataResource.material("literal_name_for_testing"));
        for (var material : List.of(MaterialInstance.of(Const.Materials.IRON), literalNamed)) {
            ItemStack gear = createGear(helper, GearItemSets.SWORD.gearItem(), material);
            ItemStack synced = syncedCopy(helper, gear);
            if (!ItemStack.isSameItemSameComponents(gear, synced)) {
                failures.add(String.format("%s sword changed after sync: name %s became %s", material.getId(),
                        gear.get(DataComponents.ITEM_NAME), synced.get(DataComponents.ITEM_NAME)));
            }
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static ItemStack syncedCopy(GameTestHelper helper, ItemStack stack) {
        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE);
        try {
            ItemStack.STREAM_CODEC.encode(buf, stack);
            return ItemStack.STREAM_CODEC.decode(buf);
        } finally {
            buf.release();
        }
    }
    /**
     * #1007: Silent Gear elytra lose durability while gliding, like vanilla elytra (1 durability per second).
     */
    private static void elytraTakesDamageWhileGliding(GameTestHelper helper) {
        ItemStack elytra = buildGear(helper, GearItemSets.ELYTRA.gearItem(), Map.of(
                PartTypes.MAIN.get(), DataResource.material("paper"),
                // Vine has no traits; string's Flexible randomly cancels durability damage
                PartTypes.BINDING.get(), DataResource.material("vine")));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.CHEST, elytra);
        // Mock players don't tick, so apply the worn item's attributes (including gliding flight) by hand
        elytra.forEachModifier(EquipmentSlot.CHEST, (attribute, modifier) -> {
            var instance = player.getAttribute(attribute);
            if (instance != null) instance.addOrUpdateTransientModifier(modifier);
        });
        player.setOnGround(false);
        player.startFallFlying();

        int seconds = 3;
        try {
            Field fallFlyTicks = LivingEntity.class.getDeclaredField("fallFlyTicks");
            fallFlyTicks.setAccessible(true);
            Method updateFallFlying = LivingEntity.class.getDeclaredMethod("updateFallFlying");
            updateFallFlying.setAccessible(true);
            for (int tick = 0; tick < seconds * 20; tick++) {
                fallFlyTicks.setInt(player, tick);
                updateFallFlying.invoke(player);
            }
        } catch (ReflectiveOperationException ex) {
            throw helper.assertionException("Could not simulate gliding: %s", ex);
        }

        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        if (worn.getDamageValue() != seconds) {
            throw helper.assertionException("Elytra took %d damage after gliding for %d seconds, expected %d (still gliding: %s)",
                    worn.getDamageValue(), seconds, seconds, player.isFallFlying());
        }
        helper.succeed();
    }
    /**
     * #738: the trait list on material and part tooltips showed a lone trait at double its level (wool's Flexible II
     * as Flexible IV), because combining a list with a single trait divided its level by 0.5.
     */
    private static void singleTraitsKeepTheirLevel(GameTestHelper helper) {
        var traits = net.silentchaos512.gear.setup.gear.GearProperties.TRAITS.get();
        var all = net.silentchaos512.gear.setup.gear.GearTypes.ALL.get();
        var context = net.silentchaos512.gear.api.property.ComputeContext.empty();
        List<String> failures = new ArrayList<>();

        var woolLining = MaterialInstance.of(Const.Materials.WOOL)
                .getPropertyModifiers(PartTypes.LINING.get(), net.silentchaos512.gear.api.util.PropertyKey.of(traits, all));
        checkTraitLevel(traits.compute(context, List.of(), false, all, woolLining), Const.Traits.FLEXIBLE, 2, "Wool lining", failures);

        var single = List.of(net.silentchaos512.gear.api.property.TraitListPropertyValue.single(Const.Traits.FLEXIBLE, 3));
        checkTraitLevel(traits.compute(context, List.of(), false, all, single), Const.Traits.FLEXIBLE, 3, "A single Flexible III", failures);

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void checkTraitLevel(List<net.silentchaos512.gear.api.traits.TraitInstance> result, DataResource<net.silentchaos512.gear.gear.trait.Trait> trait,
                                        int expected, String what, List<String> failures) {
        var level = result.stream().filter(t -> t.getTrait() == trait.get()).mapToInt(net.silentchaos512.gear.api.traits.TraitInstance::getLevel).findFirst().orElse(0);
        if (level != expected) {
            failures.add(String.format("%s gives %s level %d, expected %d", what, trait.getId(), level, expected));
        }
    }
    /**
     * #932: the Greedy trait's item tag couldn't be read on dedicated servers ("can't be dereferenced during
     * construction"), crashing the player tick. Traits are loaded by the same manager as materials (#957, #980).
     */
    private static void traitTagIngredientsResolve(GameTestHelper helper) {
        var magnet = Const.Traits.GREEDY.get().getEffects().stream()
                .filter(e -> e instanceof net.silentchaos512.gear.gear.trait.effect.ItemMagnetTraitEffect)
                .findFirst()
                .orElseThrow(() -> helper.assertionException("Greedy has no item magnet effect"));
        Optional<?> affectedItems;
        try {
            Field field = magnet.getClass().getDeclaredField("affectedItems");
            field.setAccessible(true);
            affectedItems = (Optional<?>) field.get(magnet);
        } catch (ReflectiveOperationException ex) {
            throw helper.assertionException("Could not read Greedy's item filter: %s", ex);
        }
        if (affectedItems.isEmpty() || !(affectedItems.get() instanceof Ingredient ingredient)) {
            throw helper.assertionException("Greedy has no item filter");
        }
        try {
            // Reading the tag's contents is what crashed (HolderSet.size)
            ingredient.items().count();
            ingredient.test(new ItemStack(Items.IRON_INGOT));
        } catch (RuntimeException ex) {
            throw helper.assertionException("Greedy's item filter can't be read: %s", ex.getMessage());
        }
        helper.succeed();
    }
    /**
     * #933: crimson steel armor has its own untinted look. Armor blended from crimson steel and other materials uses
     * the material's tinted compound asset instead, so it shows the blended color.
     */
    /**
     * Gear made from an alloy is named after the alloy item's full name, like "Crude Crimson Steel Alloy Helmet",
     * not its bare translation key with no argument ("%s Alloy Helmet").
     */
    private static void alloyGearNamesIncludeMaterial(GameTestHelper helper) {
        MaterialInstance alloy = crudeAlloy(helper, Const.Materials.CRIMSON_STEEL, Const.Materials.IRON);
        ItemStack helmet = createGear(helper, GearItemSets.HELMET.gearItem(), alloy);
        var name = helmet.get(DataComponents.ITEM_NAME);
        if (name == null) {
            throw helper.assertionException("Alloy helmet has no name");
        }
        var alloyName = findTranslation(name, SgItems.CRUDE_ALLOY.get().getDescriptionId());
        if (alloyName == null) {
            throw helper.assertionException("Alloy helmet name does not mention the alloy: " + name);
        }
        if (alloyName.getArgs().length == 0) {
            throw helper.assertionException("Alloy helmet name is missing the alloy's material: " + name);
        }
        helper.succeed();
    }

    private static @Nullable TranslatableContents findTranslation(Object text, String key) {
        if (text instanceof Component component) {
            if (component.getContents() instanceof TranslatableContents translatable) {
                if (translatable.getKey().equals(key)) {
                    return translatable;
                }
                for (Object arg : translatable.getArgs()) {
                    var found = findTranslation(arg, key);
                    if (found != null) return found;
                }
            }
            for (Component sibling : component.getSiblings()) {
                var found = findTranslation(sibling, key);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * #1020: the material book groups materials which are only recolors with their parent, but must not hide those with
     * different properties, such as netherwood.
     */
    private static void materialVariantsAreGrouped(GameTestHelper helper) {
        var materials = SgRegistries.MATERIAL.getValues(true);
        var groups = new HashMap<String, Set<String>>();
        List<String> listed = new ArrayList<>();
        for (MaterialGroup group : MaterialGroup.group(materials)) {
            var variants = group.variants().stream().map(SgGameTests::materialPath).collect(Collectors.toSet());
            groups.put(materialPath(group.material()), variants);
            listed.add(materialPath(group.material()));
            listed.addAll(variants);
        }

        List<String> failures = new ArrayList<>();
        if (listed.size() != materials.size() || new HashSet<>(listed).size() != materials.size()) {
            failures.add(String.format("%d materials became %d entries", materials.size(), listed.size()));
        }
        checkVariants(groups, "wood", Set.of("wood/acacia", "wood/birch", "wood/cherry", "wood/dark_oak", "wood/jungle",
                "wood/mangrove", "wood/oak", "wood/pale_oak", "wood/poplar", "wood/spruce"), failures);
        checkVariants(groups, "stone", Set.of("stone/andesite", "stone/diorite", "stone/granite"), failures);
        checkVariants(groups, "sandstone", Set.of("sandstone/red"), failures);
        for (String name : List.of("netherwood", "wood/crimson", "wood/warped")) {
            checkVariants(groups, name, Set.of(), failures);
        }
        for (String name : List.of("wool", "terracotta")) {
            int count = groups.getOrDefault(name, Set.of()).size();
            if (count != 16) failures.add(name + " has " + count + " variants, expected 16");
        }

        // A variant is still listed if its parent is not
        var withoutParent = materials.stream().filter(m -> materialPath(m).startsWith("stone/")).toList();
        if (MaterialGroup.group(withoutParent).size() != 3) {
            failures.add("Stone variants without their parent should be listed separately");
        }

        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * A creative mode player with a network connection, for tests that mine blocks. Vanilla deprecated this helper with
     * no replacement; {@code makeMockServerPlayer} has no connection, which breaking blocks needs.
     */
    @SuppressWarnings("removal")
    private static ServerPlayer makePlayerInLevel(GameTestHelper helper) {
        return helper.makeMockServerPlayerInLevel();
    }

    private static String materialPath(Material material) {
        return Objects.requireNonNull(SgRegistries.MATERIAL.getKey(material)).getPath();
    }

    private static void checkVariants(Map<String, Set<String>> groups, String name, Set<String> expected, List<String> failures) {
        if (!expected.equals(groups.get(name))) {
            failures.add(String.format("Variants of %s are %s, expected %s", name, groups.get(name), expected));
        }
    }

    private static void blendedArmorUsesCompoundAsset(GameTestHelper helper) {
        var crimsonSteel = MaterialInstance.of(Const.Materials.CRIMSON_STEEL);
        var iron = MaterialInstance.of(Const.Materials.IRON);
        List<String> failures = new ArrayList<>();
        checkArmorAsset(helper, List.of(crimsonSteel), net.silentchaos512.gear.item.equipment.SgEquipmentAssets.CRIMSON_STEEL, "Crimson steel helmet", failures);
        checkArmorAsset(helper, List.of(crimsonSteel, iron), net.silentchaos512.gear.item.equipment.SgEquipmentAssets.GENERIC_NETHERITE, "Crimson steel and iron helmet", failures);
        checkArmorAsset(helper, List.of(iron), net.silentchaos512.gear.item.equipment.SgEquipmentAssets.GENERIC_SHINY, "Iron helmet", failures);
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void checkArmorAsset(GameTestHelper helper, List<MaterialInstance> mainMaterials,
                                        net.minecraft.resources.ResourceKey<net.minecraft.world.item.equipment.EquipmentAsset> expected,
                                        String what, List<String> failures) {
        var item = GearItemSets.HELMET.gearItem();
        var partItem = PartTypes.MAIN.get().getCompoundPartItem(item.getGearType())
                .orElseThrow(() -> helper.assertionException("No main part item for helmets"));
        PartInstance main = PartInstance.from(partItem.create(mainMaterials));
        if (main == null) {
            throw helper.assertionException("Could not create a helmet main part from %s", mainMaterials);
        }
        ItemStack helmet = new ItemStack(item);
        GearData.writeConstructionParts(helmet, List.of(main));
        GearData.recalculateGearData(helmet, null);
        var equippable = helmet.get(DataComponents.EQUIPPABLE);
        var asset = equippable != null ? equippable.assetId().orElse(null) : null;
        if (!expected.equals(asset)) {
            failures.add(String.format("%s uses %s, expected %s", what, asset, expected.identifier()));
        }
    }

    /**
     * #651: a full blueprint book used in a crafting table must keep all of its blueprints, however often it is cycled
     * and crafted with.
     */
    private static void blueprintBookSurvivesCyclingAndCrafting(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = makePlayerInLevel(helper);
        var item = SgItems.BLUEPRINT_BOOK.get();
        ItemStack book = item.createdFullyLoadedBook();
        int expected = countBlueprints(book);
        var menu = new net.minecraft.world.inventory.CraftingMenu(1, player.getInventory(),
                net.minecraft.world.inventory.ContainerLevelAccess.create(level, helper.absolutePos(BlockPos.ZERO)));
        player.containerMenu = menu;
        menu.getSlot(1).set(book);

        int crafts = 0;
        for (int i = 0; i < 3 * expected; ++i) {
            menu.getSlot(2).set(new ItemStack(Items.OAK_PLANKS, 8));
            menu.getSlot(3).set(new ItemStack(Items.OAK_PLANKS, 8));
            // What the server does when the cycle key is pressed
            item.onCycleKeyPress(menu.getSlot(1).getItem(), net.silentchaos512.gear.item.ICycleItem.Direction.NEXT);
            menu.slotsChanged(menu.getSlot(1).container);
            menu.broadcastChanges();
            if (menu.getSlot(0).hasItem()) {
                menu.clicked(0, 0, net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, player);
                player.getInventory().clearContent();
                ++crafts;
            }
            int count = countBlueprints(menu.getSlot(1).getItem());
            if (count != expected) {
                throw helper.assertionException(String.format("Book has %d of %d blueprints after cycling %d times and crafting %d times", count, expected, i + 1, crafts));
            }
        }
        if (crafts == 0) {
            throw helper.assertionException("Nothing was crafted with the blueprint book");
        }
        helper.succeed();
    }

    /**
     * #651: blueprints put into the book must be stored in it right away, not when its screen closes. The player is
     * saved before that when they quit or the server stops. Blueprints added to a stack in the book must not vanish.
     */
    private static void blueprintBookStoresBlueprintsRightAway(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack book = new ItemStack(SgItems.BLUEPRINT_BOOK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        var menu = new net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainerMenu(1, player.getInventory(), book);
        int firstPlayerSlot = SgItems.BLUEPRINT_BOOK.get().getInventorySize(book);

        // Shift-click one stack in, then another that joins it
        int expected = 0;
        for (int size : new int[]{2, 1}) {
            player.getInventory().setItem(9, new ItemStack(SgItems.ROD_BLUEPRINT.get(), size));
            menu.quickMoveStack(player, firstPlayerSlot);
            expected += size;
            int count = countBlueprints(player.getMainHandItem());
            if (count != expected) {
                failures.add(String.format("Book has %d blueprints after shift-clicking %d in", count, expected));
            }
        }
        // Take one out with the mouse
        menu.clicked(0, 1, net.minecraft.world.inventory.ContainerInput.PICKUP, player);
        int left = expected - menu.getCarried().getCount();
        if (countBlueprints(player.getMainHandItem()) != left) {
            failures.add(String.format("Book has %d blueprints after taking some out, expected %d", countBlueprints(player.getMainHandItem()), left));
        }
        menu.removed(player);
        if (countBlueprints(player.getMainHandItem()) != left) {
            failures.add(String.format("Book has %d blueprints after closing it, expected %d", countBlueprints(player.getMainHandItem()), left));
        }
        if (!failures.isEmpty()) {
            throw helper.assertionException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Pressing the offhand swap key in the blueprint book's screen used to crash. It must move the blueprint, and never
     * put a book into a book.
     */
    private static void blueprintBookAllowsOffhandSwap(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack book = new ItemStack(SgItems.BLUEPRINT_BOOK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        player.getInventory().setItem(9, new ItemStack(SgItems.ROD_BLUEPRINT.get()));
        var menu = new net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainerMenu(1, player.getInventory(), book);
        menu.quickMoveStack(player, SgItems.BLUEPRINT_BOOK.get().getInventorySize(book));

        menu.clicked(0, 40, net.minecraft.world.inventory.ContainerInput.SWAP, player);
        if (!player.getOffhandItem().is(SgItems.ROD_BLUEPRINT.get()) || countBlueprints(book) != 0) {
            throw helper.assertionException("Blueprint was not moved to the offhand, which has " + player.getOffhandItem());
        }

        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(SgItems.BLUEPRINT_BOOK.get()));
        menu.clicked(0, 40, net.minecraft.world.inventory.ContainerInput.SWAP, player);
        if (!player.getOffhandItem().is(SgItems.BLUEPRINT_BOOK.get())) {
            throw helper.assertionException("A blueprint book was moved into a blueprint book");
        }
        helper.succeed();
    }

    private static int countBlueprints(ItemStack book) {
        var inventory = SgItems.BLUEPRINT_BOOK.get().getInventory(book);
        int count = 0;
        for (int i = 0; i < inventory.size(); ++i) {
            count += inventory.getStackInSlot(i).getCount();
        }
        return count;
    }
}
