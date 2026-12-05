package net.silentchaos512.gear.gametest;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.traits.TraitActionContext;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.core.component.GearConstructionData;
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

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.silentchaos512.gear.gear.trait.TraitManager;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Smoke tests run by {@code ./gradlew runGameTestServer}. Only registered in dev environments where NeoForge enables
 * game tests, so nothing here runs in production. Tests use the empty {@code silentgear:empty} structure.
 */
@GameTestHolder(SilentGear.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SgGameTests {
    private static final String EMPTY = "empty";

    private SgGameTests() {}

    public static void register(IEventBus modEventBus) {
        if (!GameTestHooks.isGametestEnabled()) return;

        modEventBus.addListener(RegisterGameTestsEvent.class, event -> event.register(SgGameTests.class));
    }

    /**
     * #876: two different traits adding a modifier to the same attribute must both apply. They used to share a
     * modifier ID, so one replaced the other.
     */
    @GameTest(template = EMPTY)
    public static void attributeModifiersFromDifferentTraitsStack(GameTestHelper helper) {
        Trait traitA = SgRegistries.TRAIT.get(SilentGear.getId("mighty"));
        Trait traitB = SgRegistries.TRAIT.get(SilentGear.getId("malleable"));
        if (traitA == null || traitB == null) {
            throw new GameTestAssertException("Test traits are not loaded (mighty: " + traitA + ", malleable: " + traitB + ")");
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
            throw new GameTestAssertException("Expected max health " + expected
                    + " (both traits' modifiers applied), but got " + maxHealth.getValue());
        }
        helper.succeed();
    }

    /**
     * Gear repaired from a broken state (for example by other mods) must be recalculated, so it gets its tool
     * component back. Breaking removes the tool component.
     */
    @GameTest(template = EMPTY)
    public static void repairedGearIsRecalculated(GameTestHelper helper) {
        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem());
        if (GearHelper.isBroken(pickaxe) || !pickaxe.has(DataComponents.TOOL)) {
            throw new GameTestAssertException("New pickaxe should be unbroken and have a tool component");
        }

        pickaxe.setDamageValue(pickaxe.getMaxDamage());
        if (!GearHelper.isBroken(pickaxe) || pickaxe.has(DataComponents.TOOL)) {
            throw new GameTestAssertException("Broken pickaxe should not have a tool component (damage "
                    + pickaxe.getDamageValue() + " / " + pickaxe.getMaxDamage() + ")");
        }

        pickaxe.setDamageValue(0);
        if (GearHelper.isBroken(pickaxe) || !pickaxe.has(DataComponents.TOOL)) {
            throw new GameTestAssertException("Repaired pickaxe should have its tool component back");
        }
        helper.succeed();
    }

    /**
     * #963: swapping a part on one gear item must not change the part on a copy of that item. Copies share their part
     * instances, so the returned part item must be a copy, not the part's own stack.
     */
    @GameTest(template = EMPTY)
    public static void swappingPartsDoesNotChangeCopies(GameTestHelper helper) {
        ItemStack original = createGear(GearItemSets.SWORD.gearItem());
        ItemStack copy = original.copy();
        PartInstance originalRod = GearData.getConstruction(original).getPartOfType(PartTypes.ROD.get());
        if (originalRod == null || originalRod.getItem().isEmpty()) {
            throw new GameTestAssertException("Sword should have a rod part with an item");
        }

        ItemStack newRod = PartTypes.ROD.get().getCompoundPartItem(GearTypes.SWORD.get())
                .orElseThrow()
                .create(MaterialInstance.of(Const.Materials.IRON));
        CraftingInput input = CraftingInput.of(2, 1, List.of(copy, newRod));
        GearPartSwapRecipe recipe = new GearPartSwapRecipe(CraftingBookCategory.EQUIPMENT);
        if (!recipe.matches(input, helper.getLevel())) {
            throw new GameTestAssertException("Swapping the rod should match the part swap recipe");
        }
        recipe.assemble(input, helper.getLevel().registryAccess());

        // The old rod is returned in the crafting grid. The player taking it empties that stack.
        ItemStack returnedRod = recipe.getRemainingItems(input).get(1);
        if (returnedRod.isEmpty()) {
            throw new GameTestAssertException("The old rod should be returned (is destroySwappedParts enabled?)");
        }
        returnedRod.setCount(0);

        PartInstance rodAfter = GearData.getConstruction(original).getPartOfType(PartTypes.ROD.get());
        if (rodAfter == null || rodAfter.getItem().isEmpty()) {
            throw new GameTestAssertException("The original sword's rod lost its item after swapping the rod on a copy");
        }
        helper.succeed();
    }

    /**
     * #1009, #975: adding a tip to a stack of arrows in the crafting grid consumes one arrow, so it must make one
     * tipped arrow, not a whole stack.
     */
    @GameTest(template = EMPTY)
    public static void upgradingArrowsDoesNotDuplicate(GameTestHelper helper) {
        ItemStack arrows = createGear(GearItemSets.ARROW.gearItem());
        arrows.setCount(16);
        ItemStack tip = PartTypes.TIP.get().getCompoundPartItem(GearTypes.ARROW.get())
                .orElseThrow(() -> new GameTestAssertException("No tip part item for arrows"))
                .create(MaterialInstance.of(Const.Materials.IRON));

        CraftingInput input = CraftingInput.of(2, 1, List.of(arrows, tip));
        GearPartSwapRecipe recipe = new GearPartSwapRecipe(CraftingBookCategory.EQUIPMENT);
        if (!recipe.matches(input, helper.getLevel())) {
            throw new GameTestAssertException("Adding a tip to arrows should match the part swap recipe");
        }
        ItemStack result = recipe.assemble(input, helper.getLevel().registryAccess());
        if (result.getCount() != 1) {
            throw new GameTestAssertException("Tipping arrows should make 1 arrow per craft, but made " + result.getCount());
        }
        helper.succeed();
    }

    /**
     * #977: an alloy must only repair gear made from an alloy of the same materials. All crude alloys share one
     * material ID, so any crude alloy used to repair any crude alloy gear.
     */
    @GameTest(template = EMPTY)
    public static void alloysRepairOnlyTheSameAlloy(GameTestHelper helper) {
        MaterialInstance ironGold = crudeAlloy(Const.Materials.IRON, Const.Materials.GOLD);
        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem(), ironGold);
        pickaxe.setDamageValue(pickaxe.getMaxDamage() / 2);

        // Same materials in a different order (different alloy maker slots)
        MaterialInstance goldIron = crudeAlloy(Const.Materials.GOLD, Const.Materials.IRON);
        if (!goldIron.canRepair(pickaxe)) {
            throw new GameTestAssertException("An iron and gold crude alloy should repair an iron and gold crude alloy pickaxe");
        }

        MaterialInstance ironDiamond = crudeAlloy(Const.Materials.IRON, Const.Materials.DIAMOND);
        if (ironDiamond.canRepair(pickaxe) || ironDiamond.getRepairValue(pickaxe) > 0) {
            throw new GameTestAssertException("An iron and diamond crude alloy should not repair an iron and gold crude alloy pickaxe");
        }
        helper.succeed();
    }

    /**
     * Gear whose main part can't be resolved (for example, while data is missing) must keep its properties when
     * recalculated. Recalculating used to replace them with empty ones, leaving the gear unusable.
     */
    @GameTest(template = EMPTY)
    public static void gearWithUnknownMainPartKeepsItsProperties(GameTestHelper helper) {
        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem());
        var propertiesBefore = pickaxe.get(SgDataComponents.GEAR_PROPERTIES);
        if (propertiesBefore == null || !pickaxe.has(DataComponents.TOOL)) {
            throw new GameTestAssertException("New pickaxe should have properties and a tool component");
        }

        List<PartInstance> parts = new ArrayList<>(GearData.getConstruction(pickaxe).parts());
        parts.removeIf(part -> part.getType() == PartTypes.MAIN.get());
        parts.add(PartInstance.of(DataResource.part("unknown_main_part_for_testing")));
        GearData.writeConstructionParts(pickaxe, parts);
        GearData.recalculateGearData(pickaxe, null);

        if (!propertiesBefore.equals(pickaxe.get(SgDataComponents.GEAR_PROPERTIES)) || !pickaxe.has(DataComponents.TOOL)) {
            throw new GameTestAssertException("Recalculating a pickaxe with an unknown main part changed its properties");
        }
        helper.succeed();
    }

    /**
     * #943, #1004: loading gear must keep parts that can't be resolved yet (for example, when the client decodes
     * an item before part data is synced). They used to be dropped, which made the gear invalid.
     */
    @GameTest(template = EMPTY)
    public static void loadingGearKeepsUnresolvedParts(GameTestHelper helper) {
        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem());
        List<PartInstance> parts = new ArrayList<>(GearData.getConstruction(pickaxe).parts());
        parts.removeIf(part -> part.getType() == PartTypes.ROD.get());
        parts.add(PartInstance.of(DataResource.part("unknown_rod_for_testing")));
        GearData.writeConstructionParts(pickaxe, parts);

        var saved = GearConstructionData.CODEC.encodeStart(NbtOps.INSTANCE, GearData.getConstruction(pickaxe)).getOrThrow();
        var loaded = GearConstructionData.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        if (loaded.parts().size() != parts.size()) {
            throw new GameTestAssertException("Loading gear dropped unresolved parts: had " + parts.size()
                    + ", loaded " + loaded.parts().size());
        }
        helper.succeed();
    }

    /**
     * Gear must stop in its broken state (one durability left) instead of being destroyed, when the config does not
     * allow it to break permanently. Damage of more than one point at a time (sickles cutting many plants, heavy hits
     * on armor, shields blocking) used to go past it and destroy the item (#962, #964, #666).
     */
    @GameTest(template = EMPTY)
    public static void gearBreaksInsteadOfBeingDestroyed(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        for (GearItem item : List.of(GearItemSets.SICKLE.gearItem(), GearItemSets.HELMET.gearItem(), GearItemSets.SHIELD.gearItem())) {
            // One heavy hit from above the broken state
            checkBreaksWithoutBeingDestroyed(helper, item, failures, 3, 10);
            // Single points of damage, continuing after it is broken. Ten hits, since the flexible trait (from iron and
            // wood) sometimes cancels one, and three hits were occasionally all cancelled.
            checkBreaksWithoutBeingDestroyed(helper, item, failures, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static void checkBreaksWithoutBeingDestroyed(GameTestHelper helper, GearItem item, List<String> failures, int durabilityLeft, int... hits) {
        ItemStack gear = createGear(item);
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
    @GameTest(template = EMPTY)
    public static void invalidDataFileIsSkipped(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var validId = SilentGear.getId("bastion");
        var invalidId = SilentGear.getId("invalid_trait_for_testing");
        String original = readResource(server.getResourceManager(), SilentGear.getId("silentgear_traits/bastion.json"));
        // The last "values" is the attribute modifier's (the first is in the conditions)
        int index = original.lastIndexOf("\"values\"");
        if (index < 0) {
            throw new GameTestAssertException("Could not break the test trait file:\n" + original);
        }
        String json = original.substring(0, index) + "\"value\"" + original.substring(index + "\"values\"".length());
        var resourceManager = withExtraResource(server.getResourceManager(), SilentGear.getId("silentgear_traits/invalid_trait_for_testing.json"), json);

        var manager = new TraitManager();
        try {
            manager.onResourceManagerReload(resourceManager);
        } catch (Exception ex) {
            throw new GameTestAssertException("One invalid trait failed the whole reload: " + ex);
        }

        if (manager.get(invalidId) != null) {
            throw new GameTestAssertException("The invalid trait should not have loaded");
        }
        if (manager.get(validId) == null) {
            throw new GameTestAssertException("Valid traits should still load, but " + validId + " is missing");
        }
        if (manager.getErrorMessages(null).isEmpty()) {
            throw new GameTestAssertException("The invalid trait should be reported to players");
        }
        helper.succeed();
    }

    /**
     * Reloading or syncing data while another thread iterates over it must not throw a ConcurrentModificationException
     * (#926). The reload happens on the same thread here, between two steps of the iteration, so the test is
     * deterministic.
     */
    @GameTest(template = EMPTY)
    public static void dataCanBeIteratedDuringReload(GameTestHelper helper) {
        var resourceManager = helper.getLevel().getServer().getResourceManager();
        var manager = new TraitManager();
        manager.onResourceManagerReload(resourceManager);

        var iterator = manager.iterator();
        if (!iterator.hasNext()) {
            throw new GameTestAssertException("No traits loaded");
        }
        iterator.next();
        manager.onResourceManagerReload(resourceManager);
        try {
            while (iterator.hasNext()) {
                iterator.next();
            }
        } catch (ConcurrentModificationException ex) {
            throw new GameTestAssertException("Iterating traits during a reload threw " + ex);
        }
        if (manager.stream().findAny().isEmpty()) {
            throw new GameTestAssertException("Traits should be loaded after the second reload");
        }
        helper.succeed();
    }

    private static String readResource(ResourceManager resourceManager, ResourceLocation id) {
        try (var reader = resourceManager.openAsReader(id)) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (IOException ex) {
            throw new GameTestAssertException("Could not read " + id + ": " + ex);
        }
    }

    /**
     * Wraps a resource manager so that it also lists one extra JSON file, as if a datapack added it.
     */
    private static ResourceManager withExtraResource(ResourceManager base, ResourceLocation id, String content) {
        var source = base.listPacks().findFirst().orElseThrow();
        var extra = new Resource(source, () -> new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
        return new ResourceManager() {
            @Override
            public Set<String> getNamespaces() {
                return base.getNamespaces();
            }

            @Override
            public List<Resource> getResourceStack(ResourceLocation location) {
                return location.equals(id) ? List.of(extra) : base.getResourceStack(location);
            }

            @Override
            public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
                Map<ResourceLocation, Resource> map = new LinkedHashMap<>(base.listResources(path, filter));
                if (id.getPath().startsWith(path + "/") && filter.test(id)) {
                    map.put(id, extra);
                }
                return map;
            }

            @Override
            public Map<ResourceLocation, List<Resource>> listResourceStacks(String path, Predicate<ResourceLocation> filter) {
                return base.listResourceStacks(path, filter);
            }

            @Override
            public Stream<PackResources> listPacks() {
                return base.listPacks();
            }

            @Override
            public Optional<Resource> getResource(ResourceLocation location) {
                return location.equals(id) ? Optional.of(extra) : base.getResource(location);
            }
        };
    }

    @SafeVarargs
    private static MaterialInstance crudeAlloy(DataResource<Material>... materials) {
        ItemStack stack = SgItems.CRUDE_ALLOY.get().create(Arrays.stream(materials).map(MaterialInstance::of).toList());
        MaterialInstance alloy = MaterialInstance.from(stack);
        if (alloy == null) {
            throw new GameTestAssertException("Crude alloy item is not a material: " + stack);
        }
        return alloy;
    }

    private static ItemStack createGear(GearItem item) {
        return createGear(item, MaterialInstance.of(Const.Materials.IRON));
    }

    /**
     * Builds gear with the given main material, feather fletching, and wood for every other required part, so tests
     * don't depend on random materials.
     */
    private static ItemStack createGear(GearItem item, MaterialInstance mainMaterial) {
        List<PartInstance> parts = new ArrayList<>();
        for (PartType partType : item.getRequiredParts()) {
            var material = partType == PartTypes.MAIN.get() ? mainMaterial
                    : partType == PartTypes.FLETCHING.get() ? MaterialInstance.of(Const.Materials.FEATHER)
                    : MaterialInstance.of(Const.Materials.WOOD);
            var partItem = partType.getCompoundPartItem(item.getGearType())
                    .orElseThrow(() -> new GameTestAssertException("No part item for " + partType));
            PartInstance part = PartInstance.from(partItem.create(material));
            if (part == null) {
                throw new GameTestAssertException("Could not create " + partType + " part from " + material.getId());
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
