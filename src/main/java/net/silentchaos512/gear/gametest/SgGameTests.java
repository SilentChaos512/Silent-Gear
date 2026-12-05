package net.silentchaos512.gear.gametest;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityTypes;
import org.jetbrains.annotations.Nullable;
import net.silentchaos512.gear.util.ProjectileHelper;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.item.gear.GearCrossbowItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.traits.TraitActionContext;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.core.DataResourceManager;
import net.silentchaos512.gear.crafting.ingredient.OptionalTagIngredient;
import net.silentchaos512.gear.crafting.recipe.GearPartSwapRecipe;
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

    static {
        TEST_FUNCTIONS.register(ATTRIBUTE_MODIFIERS_STACK, () -> SgGameTests::attributeModifiersFromDifferentTraitsStack);
        TEST_FUNCTIONS.register(BROKEN_TOOLS_MINE_SLOWLY, () -> SgGameTests::brokenToolsMineSlowly);
        TEST_FUNCTIONS.register(UPGRADING_ARROWS_DOES_NOT_DUPLICATE, () -> SgGameTests::upgradingArrowsDoesNotDuplicate);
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
        for (int i = 0; i < 10 && !carded.isEmpty(); ++i) {
            carded.hurtAndBreak(1, helper.getLevel(), (LivingEntity) null, broken -> {});
        }
        if (!carded.isEmpty()) {
            throw helper.assertionException("Pickaxe with a red card should be destroyed when out of durability, but has damage %s of %s (broken: %s)",
                    carded.getDamageValue(), maxDamage, GearHelper.isBroken(carded));
        }
        helper.succeed();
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
        // Inside the test area, so its chunk is loaded
        player.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 1.5)), 0f, 0f);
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
     * Puts a fresh iron golem in the arrow's path and lets the arrow fly into it (without a critical hit). Returns the
     * damage dealt, after damage events.
     */
    private static float hitWithArrow(GameTestHelper helper, AbstractArrow arrow) {
        arrow.setCritArrow(false);
        var direction = arrow.getDeltaMovement().normalize();
        // The arrow's path goes through the middle of the golem, 2 blocks ahead
        var golemPos = arrow.position().add(direction.scale(2)).subtract(0, 1.3, 0);
        var golem = helper.spawnWithNoFreeWill(EntityTypes.IRON_GOLEM, helper.relativeVec(golemPos));
        golem.snapTo(golemPos);
        float before = golem.getHealth();
        for (int i = 0; i < 5 && !arrow.isRemoved() && golem.getHealth() == before; ++i) {
            arrow.tick();
        }
        float dealt = before - golem.getHealth();
        golem.discard();
        return dealt;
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
     * Builds gear from one material per part type.
     */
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
}
