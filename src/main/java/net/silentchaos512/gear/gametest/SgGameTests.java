package net.silentchaos512.gear.gametest;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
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
import net.silentchaos512.gear.crafting.recipe.GearPartSwapRecipe;
import net.silentchaos512.gear.gear.material.MaterialInstance;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

    static {
        TEST_FUNCTIONS.register(ATTRIBUTE_MODIFIERS_STACK, () -> SgGameTests::attributeModifiersFromDifferentTraitsStack);
        TEST_FUNCTIONS.register(BROKEN_TOOLS_MINE_SLOWLY, () -> SgGameTests::brokenToolsMineSlowly);
        TEST_FUNCTIONS.register(UPGRADING_ARROWS_DOES_NOT_DUPLICATE, () -> SgGameTests::upgradingArrowsDoesNotDuplicate);
        TEST_FUNCTIONS.register(ALLOYS_REPAIR_ONLY_THE_SAME_ALLOY, () -> SgGameTests::alloysRepairOnlyTheSameAlloy);
        TEST_FUNCTIONS.register(UNKNOWN_MAIN_PART_KEEPS_PROPERTIES, () -> SgGameTests::gearWithUnknownMainPartKeepsItsProperties);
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
