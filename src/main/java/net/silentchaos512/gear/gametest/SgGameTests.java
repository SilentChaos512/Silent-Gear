package net.silentchaos512.gear.gametest;

import net.silentchaos512.gear.crafting.recipe.modkit.ModKitRemovePartRecipe;
import net.silentchaos512.gear.api.item.GearType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.silentchaos512.lib.util.NameUtils;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.Item;
import net.minecraft.server.level.ServerLevel;
import net.silentchaos512.gear.util.ProjectileHelper;
import net.silentchaos512.gear.item.gear.GearCrossbowItem;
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
import net.silentchaos512.gear.util.TraitHelper;
import net.silentchaos512.gear.core.component.TraitAddedEnchantments;
import net.silentchaos512.gear.entity.projectile.GearTridentProjectile;
import net.silentchaos512.gear.gear.trait.effect.EnchantmentTraitEffect;
import net.silentchaos512.gear.crafting.recipe.salvage.GearSalvagingRecipe;
import net.silentchaos512.gear.item.CraftingItems;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.SimpleContainer;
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
import net.silentchaos512.gear.crafting.recipe.ShapedGearRecipe;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.api.util.PropertyKey;
import net.silentchaos512.gear.api.part.GearPart;
import net.silentchaos512.gear.gear.material.MaterialManager;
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
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.silentchaos512.gear.crafting.recipe.QuickRepairRecipe;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.silentchaos512.gear.setup.gear.GearProperties;
import javax.annotation.Nullable;
import net.minecraft.world.level.GameType;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.neoforged.neoforge.common.CommonHooks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceKey;
import java.util.LinkedHashMap;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.silentchaos512.gear.Config;
import net.silentchaos512.gear.api.part.MaterialGrade;
import net.silentchaos512.gear.block.alloymaker.AlloyMakerBlockEntity;
import net.silentchaos512.gear.block.alloymaker.entity.AlloyForgeBlockEntity;
import net.silentchaos512.gear.block.grader.GraderBlockEntity;
import net.silentchaos512.gear.block.salvager.SalvagerBlockEntity;
import net.silentchaos512.gear.crafting.recipe.salvage.SalvagingRecipe;
import net.silentchaos512.gear.setup.SgBlocks;
import net.silentchaos512.gear.setup.gear.MaterialModifiers;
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
     * #652: indestructible gear must keep the damage it had when it got the trait. Setting its damage used to repair it
     * fully. It must take no more damage, but can still be repaired.
     */
    @GameTest(template = EMPTY)
    public static void indestructibleGearKeepsItsDamage(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        for (GearItem item : List.of(GearItemSets.PICKAXE.gearItem(), GearItemSets.HELMET.gearItem(), GearItemSets.SHIELD.gearItem())) {
            ItemStack gear = createGear(item);
            gear.setDamageValue(20);
            gear.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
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
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Broken armor must give no protection, including knockback resistance, and get it back when repaired.
     */
    @GameTest(template = EMPTY)
    public static void brokenArmorGivesNoProtection(GameTestHelper helper) {
        GearItem item = GearItemSets.CHESTPLATE.gearItem();
        ItemStack chestplate = createGear(item);
        // A netherite coating gives knockback resistance, which iron does not have
        var coatingItem = PartTypes.COATING.get().getCompoundPartItem(item.getGearType())
                .orElseThrow(() -> new GameTestAssertException("No coating part item for chestplates"));
        GearData.addOrReplacePart(chestplate, Objects.requireNonNull(PartInstance.from(coatingItem.create(MaterialInstance.of(Const.Materials.NETHERITE)))));
        GearData.recalculateGearData(chestplate, null);
        double fullArmor = chestplate.getAttributeModifiers().compute(0.0, EquipmentSlot.CHEST);
        if (chestplate.getAttributeModifiers().modifiers().stream().noneMatch(entry -> entry.attribute().equals(Attributes.KNOCKBACK_RESISTANCE)) || fullArmor <= 0) {
            throw new GameTestAssertException("New chestplate should have armor and knockback resistance");
        }

        chestplate.setDamageValue(chestplate.getMaxDamage());
        double brokenArmor = chestplate.getAttributeModifiers().compute(0.0, EquipmentSlot.CHEST);
        if (!GearHelper.isBroken(chestplate) || brokenArmor != 0) {
            throw new GameTestAssertException("Broken chestplate should give no protection, but its modifiers add up to "
                    + brokenArmor + " (broken: " + GearHelper.isBroken(chestplate) + ")");
        }

        chestplate.setDamageValue(0);
        double repairedArmor = chestplate.getAttributeModifiers().compute(0.0, EquipmentSlot.CHEST);
        if (repairedArmor != fullArmor) {
            throw new GameTestAssertException("Repaired chestplate should have modifiers of " + fullArmor + " again, but has " + repairedArmor);
        }
        helper.succeed();
    }

    /**
     * When the config allows repairs without a repair kit, the recipe must give the repaired gear. It used to match, but
     * give nothing. Gear alone in the grid is not a repair.
     */
    @GameTest(template = EMPTY)
    public static void repairsWithoutKitFollowConfig(GameTestHelper helper) {
        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem());
        int damage = pickaxe.getMaxDamage() - 10;
        pickaxe.setDamageValue(damage);
        CraftingInput withMaterial = CraftingInput.of(2, 1, List.of(pickaxe, new ItemStack(Items.IRON_INGOT)));
        CraftingInput gearOnly = CraftingInput.of(1, 1, List.of(pickaxe));
        var recipe = new QuickRepairRecipe(CraftingBookCategory.MISC);
        var registries = helper.getLevel().registryAccess();

        double oldConfig = Config.Common.missingRepairKitEfficiency.get();
        try {
            Config.Common.missingRepairKitEfficiency.set(0.0);
            if (recipe.matches(withMaterial, helper.getLevel()) || !recipe.assemble(withMaterial, registries).isEmpty()) {
                throw new GameTestAssertException("Repairs should need a repair kit when the efficiency without one is zero");
            }

            Config.Common.missingRepairKitEfficiency.set(0.5);
            if (!recipe.matches(withMaterial, helper.getLevel())) {
                throw new GameTestAssertException("Pickaxe and iron ingot should match when repair kits are optional");
            }
            ItemStack result = recipe.assemble(withMaterial, registries);
            if (!result.is(pickaxe.getItem()) || result.getDamageValue() >= damage) {
                throw new GameTestAssertException("Repairing without a kit should give a pickaxe with less than " + damage
                        + " damage, but gave " + result + " with " + result.getDamageValue());
            }
            if (recipe.matches(gearOnly, helper.getLevel())) {
                throw new GameTestAssertException("A pickaxe alone should not match the repair recipe");
            }
        } finally {
            Config.Common.missingRepairKitEfficiency.set(oldConfig);
        }
        helper.succeed();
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
     * #643: vanilla gear converted to Silent Gear gear must have as many materials as crafting it with blueprints.
     */
    @GameTest(template = EMPTY)
    public static void convertedVanillaGearHasFullMaterialCounts(GameTestHelper helper) {
        assertConvertedMaterialCounts(helper, Items.IRON_PICKAXE, 3, 2);
        assertConvertedMaterialCounts(helper, Items.IRON_SWORD, 2, 2);
        assertConvertedMaterialCounts(helper, Items.DIAMOND_CHESTPLATE, 8, 0);
        helper.succeed();
    }

    private static void assertConvertedMaterialCounts(GameTestHelper helper, Item vanillaItem, int mainCount, int rodCount) {
        String name = NameUtils.fromItem(vanillaItem).getPath();
        var holder = helper.getLevel().getRecipeManager().byKey(SilentGear.getId("gear/convert/" + name))
                .orElseThrow(() -> new GameTestAssertException("No conversion recipe for " + name));
        CraftingInput input = CraftingInput.of(1, 1, List.of(new ItemStack(vanillaItem)));
        ItemStack gear = ((CraftingRecipe) holder.value()).assemble(input, helper.getLevel().registryAccess());
        var parts = GearData.getConstruction(gear).parts();
        assertMaterialCount(parts.getMains(), mainCount, name + " main");
        if (rodCount > 0) {
            assertMaterialCount(parts.getRods(), rodCount, name + " rod");
        }
    }

    private static void assertMaterialCount(List<PartInstance> parts, int expected, String what) {
        if (parts.size() != 1) {
            throw new GameTestAssertException("Converted " + what + " should be one part, found " + parts.size());
        }
        int count = parts.get(0).getMaterials().size();
        if (count != expected) {
            throw new GameTestAssertException("Converted " + what + " should have " + expected + " materials, has " + count);
        }
    }

    /**
     * Arrows made from the same parts must stack, no matter which grid slots the parts were in.
     */
    @GameTest(template = EMPTY)
    public static void arrowsStackRegardlessOfPartOrder(GameTestHelper helper) {
        if (!(helper.getLevel().getRecipeManager().byKey(SilentGear.getId("gear/arrow"))
                .map(RecipeHolder::value).orElse(null) instanceof CraftingRecipe recipe)) {
            throw new GameTestAssertException("Arrow recipe is not loaded");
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
                throw new GameTestAssertException("Arrow recipe should match " + grid);
            }
            ItemStack arrows = recipe.assemble(input, helper.getLevel().registryAccess());
            if (expected.isEmpty()) {
                expected = arrows;
            } else if (!ItemStack.isSameItemSameComponents(expected, arrows)) {
                throw new GameTestAssertException("Arrows crafted with the parts in a different order should stack: " + grid);
            }
        }
        helper.succeed();
    }

    /**
     * One set of parts makes a whole batch of arrows, so swapping or removing a part must not give a full part back for
     * each arrow. Other gear still gives its old parts back.
     */
    @GameTest(template = EMPTY)
    public static void arrowsDoNotReturnParts(GameTestHelper helper) {
        ItemStack arrows = createGear(GearItemSets.ARROW.gearItem());
        for (ItemStack newPart : List.of(
                arrowPart(helper, PartTypes.MAIN.get(), Const.Materials.DIAMOND),
                arrowPart(helper, PartTypes.ROD.get(), Const.Materials.IRON),
                arrowPart(helper, PartTypes.FLETCHING.get(), Const.Materials.FEATHER)
        )) {
            if (partSwapReturnsPart(helper, arrows, newPart)) {
                throw new GameTestAssertException("Swapping a part of an arrow should not return the old part: " + newPart);
            }
        }
        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem());
        if (!partSwapReturnsPart(helper, pickaxe, arrowPart(helper, PartTypes.ROD.get(), Const.Materials.IRON))) {
            throw new GameTestAssertException("Swapping the rod of a pickaxe should return the old rod");
        }

        ItemStack tip = arrowPart(helper, PartTypes.TIP.get(), Const.Materials.DIAMOND);
        if (modKitReturnsTip(helper, arrows, tip)) {
            throw new GameTestAssertException("Removing the tip of an arrow should not return the tip");
        }
        if (!modKitReturnsTip(helper, pickaxe, tip)) {
            throw new GameTestAssertException("Removing the tip of a pickaxe should return the tip");
        }
        helper.succeed();
    }

    private static boolean partSwapReturnsPart(GameTestHelper helper, ItemStack gear, ItemStack newPart) {
        CraftingInput input = CraftingInput.of(2, 1, List.of(gear.copy(), newPart));
        var recipe = new GearPartSwapRecipe(CraftingBookCategory.EQUIPMENT);
        if (!recipe.matches(input, helper.getLevel())) {
            throw new GameTestAssertException("Part swap recipe should match " + gear + " and " + newPart);
        }
        return recipe.getRemainingItems(input).stream().anyMatch(stack -> !stack.isEmpty());
    }

    private static boolean modKitReturnsTip(GameTestHelper helper, ItemStack gear, ItemStack tip) {
        ItemStack tipped = gear.copy();
        GearData.addPart(tipped, Objects.requireNonNull(PartInstance.from(tip)));
        ItemStack modKit = SgItems.MOD_KIT.toStack();
        modKit.set(SgDataComponents.PART_TYPE, PartTypes.TIP.get());

        CraftingInput input = CraftingInput.of(2, 1, List.of(tipped, modKit));
        var recipe = new ModKitRemovePartRecipe(CraftingBookCategory.EQUIPMENT);
        if (!recipe.matches(input, helper.getLevel())) {
            throw new GameTestAssertException("Mod kit should be able to remove the tip of " + gear);
        }
        var remaining = recipe.getRemainingItems(input);
        if (remaining.stream().noneMatch(stack -> stack.is(SgItems.MOD_KIT.get()))) {
            throw new GameTestAssertException("The mod kit should not be used up");
        }
        return remaining.stream().anyMatch(stack -> stack.is(tip.getItem()));
    }

    private static ItemStack arrowPart(GameTestHelper helper, PartType partType, DataResource<Material> material) {
        // Rods are only made for the tool gear type
        GearType gearType = partType == PartTypes.ROD.get() ? GearTypes.TOOL.get() : GearTypes.ARROW.get();
        return craftingPart(helper, partType, gearType, material);
    }

    /**
     * Upgrade parts (tips, coatings, grips, etc.) can be added to any gear crafting recipe, without the recipe listing
     * them. One part covers a whole batch of arrows.
     */
    @GameTest(template = EMPTY)
    public static void gearCraftedWithUpgrades(GameTestHelper helper) {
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
                    throw new GameTestAssertException("Expected at least " + plainCount + " arrows with " + upgrades + ", but got " + count);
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
                throw new GameTestAssertException("A pickaxe should not be craftable with " + upgrades + ", but got " + result);
            }
        }

        // Shaped recipes, only used by data packs
        var shaped = new ShapedGearRecipe("", CraftingBookCategory.EQUIPMENT, ShapedRecipePattern.of(
                Map.of('#', Ingredient.of(pickaxeHead.getItem()), '/', Ingredient.of(rod.getItem())), "#", "/"), new ItemStack(GearItemSets.PICKAXE.gearItem()), true);
        for (List<ItemStack> grid : List.of(
                List.of(pickaxeHead, ItemStack.EMPTY, rod, ItemStack.EMPTY),
                List.of(pickaxeHead, tip, rod, coating)
        )) {
            CraftingInput input = CraftingInput.of(2, 2, grid);
            int partCount = (int) grid.stream().filter(stack -> !stack.isEmpty()).count();
            if (!shaped.matches(input, helper.getLevel())
                    || GearData.getConstruction(shaped.assemble(input, helper.getLevel().registryAccess())).parts().size() != partCount) {
                throw new GameTestAssertException("Shaped gear recipe should use all parts from " + grid);
            }
        }
        CraftingInput wrongShape = CraftingInput.of(2, 2, List.of(rod, tip, pickaxeHead, ItemStack.EMPTY));
        if (shaped.matches(wrongShape, helper.getLevel())) {
            throw new GameTestAssertException("Shaped gear recipe should still check its pattern");
        }
        helper.succeed();
    }

    private static ItemStack craftingPart(GameTestHelper helper, PartType partType, GearType gearType, DataResource<Material> material) {
        return partType.getCompoundPartItem(gearType)
                .orElseThrow(() -> new GameTestAssertException("No " + partType + " part item for " + gearType))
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
            throw new GameTestAssertException("Should craft " + item + " from " + grid + ", but got " + result);
        }
        var parts = GearData.getConstruction(result).parts();
        if (parts.size() != basePartCount + upgrades.size()) {
            throw new GameTestAssertException(item + " should have all parts from " + grid + ", but has " + parts);
        }
        for (ItemStack upgrade : upgrades) {
            PartType type = Objects.requireNonNull(PartInstance.from(upgrade)).getType();
            if (parts.getPartsOfType(type).size() != 1) {
                throw new GameTestAssertException(item + " is missing an upgrade from " + grid);
            }
        }
        return result;
    }

    private static ItemStack craft(GameTestHelper helper, List<ItemStack> items) {
        List<ItemStack> grid = new ArrayList<>(items);
        while (grid.size() < 9) grid.add(ItemStack.EMPTY);
        CraftingInput input = CraftingInput.of(3, 3, grid);
        return helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel())
                .map(recipe -> recipe.value().assemble(input, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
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

    /**
     * #976: pipes and other mods must be able to insert into machine inputs and extract from machine outputs, but not
     * extract from inputs or insert into outputs.
     */
    @GameTest(template = EMPTY)
    public static void machinesWorkWithPipes(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, salvager.getBlockPos(), Direction.UP);
        if (handler == null) {
            throw new GameTestAssertException("Salvager has no item handler for pipes");
        }

        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem());
        if (handler.insertItem(1, pickaxe.copy(), false).isEmpty()) {
            throw new GameTestAssertException("Pipes should not insert into salvager output slots");
        }
        if (!handler.insertItem(0, pickaxe.copy(), false).isEmpty()) {
            throw new GameTestAssertException("Pipes should insert gear into the salvager input slot");
        }
        if (salvager.getItem(0).isEmpty()) {
            throw new GameTestAssertException("Inserted gear did not reach the salvager input slot");
        }

        salvager.setItem(1, new ItemStack(Items.IRON_INGOT, 3));
        if (!handler.extractItem(0, 1, false).isEmpty()) {
            throw new GameTestAssertException("Pipes should not extract from the salvager input slot");
        }
        if (handler.extractItem(1, 3, false).getCount() != 3) {
            throw new GameTestAssertException("Pipes should extract from salvager output slots");
        }
        helper.succeed();
    }

    /**
     * #969: machines restarted their work whenever their contents changed in any way, so a hopper or pipe moving items
     * (or a player topping up an input) kept resetting the progress bar.
     */
    @GameTest(template = EMPTY)
    public static void machineProgressSurvivesAutomation(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        salvager.setItem(0, createGear(GearItemSets.PICKAXE.gearItem()));

        boolean done = false;
        for (int tick = 0; tick < 2000 && !done; ++tick) {
            SalvagerBlockEntity.tick(helper.getLevel(), salvager.getBlockPos(), salvager.getBlockState(), salvager);
            done = salvager.getItem(0).isEmpty();
            if (tick % 5 == 0) {
                // What hoppers and container menus do after moving items
                salvager.setChanged();
            }
        }
        if (!done) {
            throw new GameTestAssertException("Salvager never finished while items were being moved in and out of it");
        }
        helper.succeed();
    }

    /**
     * #612, #976: salvaged items must stack with matching items in the output, and the salvager must wait for room
     * instead of destroying results that don't fit.
     */
    @GameTest(template = EMPTY)
    public static void salvagerStacksOutputWithoutLoss(GameTestHelper helper) {
        SalvagerBlockEntity salvager = placeMachine(helper, SgBlocks.SALVAGER.get(), SalvagerBlockEntity.class);
        int outputSlots = salvager.getContainerSize() - 1;

        for (int i = 0; i < 2; ++i) {
            salvager.setItem(0, createGear(GearItemSets.PICKAXE.gearItem()));
            runSalvager(helper, salvager, 2000);
            if (!salvager.getItem(0).isEmpty()) {
                throw new GameTestAssertException("Salvager did not salvage pickaxe " + (i + 1));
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
                    throw new GameTestAssertException("Salvaging two pickaxes put " + a.getItem() + " in separate slots instead of stacking them");
                }
            }
        }
        if (outputs.size() < 2) {
            throw new GameTestAssertException("Expected a pickaxe to salvage into at least two kinds of items, got " + outputs);
        }

        // Leave a single free output slot, too few for a pickaxe's results
        for (int slot = 1; slot <= outputSlots; ++slot) {
            salvager.setItem(slot, slot < outputSlots ? new ItemStack(Items.DIRT) : ItemStack.EMPTY);
        }
        salvager.setItem(0, createGear(GearItemSets.PICKAXE.gearItem()));
        runSalvager(helper, salvager, 2000);
        if (salvager.getItem(0).isEmpty()) {
            throw new GameTestAssertException("Salvager salvaged a pickaxe without room for its results, destroying some of them");
        }
        for (int slot = 1; slot < outputSlots; ++slot) {
            salvager.setItem(slot, ItemStack.EMPTY);
        }
        runSalvager(helper, salvager, 2000);
        if (!salvager.getItem(0).isEmpty()) {
            throw new GameTestAssertException("Salvager did not continue once its output had room");
        }
        helper.succeed();
    }

    private static void runSalvager(GameTestHelper helper, SalvagerBlockEntity salvager, int maxTicks) {
        for (int tick = 0; tick < maxTicks && !salvager.getItem(0).isEmpty(); ++tick) {
            SalvagerBlockEntity.tick(helper.getLevel(), salvager.getBlockPos(), salvager.getBlockState(), salvager);
        }
    }

    /**
     * Machine outputs must keep stacking until their inputs run out.
     */
    @GameTest(template = EMPTY)
    public static void alloyForgeOutputStacks(GameTestHelper helper) {
        AlloyForgeBlockEntity forge = placeMachine(helper, SgBlocks.ALLOY_FORGE.get(), AlloyForgeBlockEntity.class);
        forge.setItem(0, new ItemStack(Items.IRON_INGOT, 4));
        forge.setItem(1, new ItemStack(Items.GOLD_INGOT, 4));

        for (int tick = 0; tick < 4000 && !forge.getItem(0).isEmpty(); ++tick) {
            AlloyMakerBlockEntity.tick(helper.getLevel(), forge.getBlockPos(), forge.getBlockState(), forge);
        }
        ItemStack output = forge.getItem(forge.getOutputSlotIndex());
        if (!forge.getItem(0).isEmpty() || !forge.getItem(1).isEmpty()) {
            throw new GameTestAssertException("Alloy forge stopped with " + output + " in its output and "
                    + forge.getItem(0) + ", " + forge.getItem(1) + " left in its inputs");
        }
        helper.succeed();
    }

    /**
     * #830: grading a part must only raise the grade of its lowest graded material, never lower any grades.
     */
    @GameTest(template = EMPTY)
    public static void graderDoesNotLowerPartGrades(GameTestHelper helper) {
        boolean oldConfig = Config.Common.graderCanGradeParts.get();
        Config.Common.graderCanGradeParts.set(true);
        try {
            GraderBlockEntity grader = placeMachine(helper, SgBlocks.MATERIAL_GRADER.get(), GraderBlockEntity.class);
            List<MaterialGrade> startGrades = List.of(MaterialGrade.MAX, MaterialGrade.MAX, MaterialGrade.C);
            var partItem = PartTypes.MAIN.get().getCompoundPartItem(GearTypes.PICKAXE.get())
                    .orElseThrow(() -> new GameTestAssertException("No pickaxe main part item"));
            ItemStack part = partItem.create(startGrades.stream()
                    .map(grade -> MaterialInstance.of(Const.Materials.IRON, grade.copyWithGrade(new ItemStack(Items.IRON_INGOT))))
                    .toList());
            List<MaterialGrade> before = sortedGrades(part);
            List<MaterialGrade> beforeItems = itemGrades(part);

            for (int attempt = 0; attempt < 20; ++attempt) {
                grader.setItem(0, part.copy());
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
                if (!sortedGrades(part).equals(before) || !itemGrades(part).equals(beforeItems)) {
                    // #830: grading wrote the new grade into the material shared by every copy of the part. Once that
                    // material looked like a MAX one, grading removed a real MAX material instead.
                    throw new GameTestAssertException("Grading a copy of a part changed the grades of the original to " + sortedGrades(part) + ", items " + itemGrades(part));
                }
                if (graded.isEmpty()) {
                    // Rolled a grade no higher than the current one, so nothing changed
                    grader.setItem(0, ItemStack.EMPTY);
                    continue;
                }
                List<MaterialGrade> after = sortedGrades(graded);
                for (int i = 0; i < before.size(); ++i) {
                    if (after.size() != before.size() || after.get(i).ordinal() < before.get(i).ordinal()) {
                        throw new GameTestAssertException("Grading a part with grades " + before + " changed them to " + after);
                    }
                }
            }
        } finally {
            Config.Common.graderCanGradeParts.set(oldConfig);
        }
        helper.succeed();
    }

    /**
     * Charging a part in the starlight charger must not charge the materials of the part it was copied from. Those are
     * shared with the parts left in the input slot, which came back starcharged for free after a reload.
     */
    @GameTest(template = EMPTY)
    public static void chargerDoesNotChargeTheOriginalPart(GameTestHelper helper) {
        var partItem = PartTypes.MAIN.get().getCompoundPartItem(GearTypes.PICKAXE.get())
                .orElseThrow(() -> new GameTestAssertException("No pickaxe main part item"));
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
            throw new GameTestAssertException("Charging a part should charge one of its materials, but " + countStarchargedItems(charged) + " are charged");
        }
        if (countStarchargedItems(part) != 0) {
            throw new GameTestAssertException("Charging a copy of a part also charged " + countStarchargedItems(part) + " of the original part's materials");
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

    private static List<MaterialGrade> itemGrades(ItemStack part) {
        List<MaterialInstance> materials = part.getOrDefault(SgDataComponents.MATERIAL_LIST, List.of());
        return materials.stream()
                .map(m -> m.getItem().getOrDefault(SgDataComponents.MATERIAL_GRADE, MaterialGrade.NONE))
                .toList();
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

    /**
     * #931: materials with {@code can_salvage} set to false (such as barrier) must not be returned when salvaging a
     * part, while the part's other materials still are.
     */
    @GameTest(template = EMPTY)
    public static void unsalvageableMaterialsAreNotReturned(GameTestHelper helper) {
        var partItem = PartTypes.MAIN.get().getCompoundPartItem(GearTypes.PICKAXE.get())
                .orElseThrow(() -> new GameTestAssertException("No pickaxe main part item"));
        ItemStack partStack = partItem.create(List.of(
                MaterialInstance.of(Const.Materials.IRON, new ItemStack(Items.IRON_INGOT)),
                MaterialInstance.of(DataResource.material("barrier"), new ItemStack(Items.BARRIER))));
        PartInstance part = PartInstance.from(partStack);
        if (part == null) {
            throw new GameTestAssertException("Could not create an iron and barrier pickaxe head");
        }

        List<String> results = SalvagingRecipe.salvagePart(part).stream()
                .map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
                .toList();
        if (results.contains("minecraft:barrier")) {
            throw new GameTestAssertException("Salvaging a part gave back barrier, which has can_salvage set to false: " + results);
        }
        if (!results.contains("minecraft:iron_ingot")) {
            throw new GameTestAssertException("Salvaging an iron and barrier part should still give back iron: " + results);
        }
        helper.succeed();
    }

    private static <T extends BlockEntity> T placeMachine(GameTestHelper helper, Block block, Class<T> type) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block);
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(pos));
        if (!type.isInstance(blockEntity)) {
            throw new GameTestAssertException("Expected " + type.getSimpleName() + " at " + pos + ", found " + blockEntity);
        }
        return type.cast(blockEntity);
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
     * #966: gear with the red card upgrade must break like vanilla items when it runs out of durability, instead of
     * stopping at one durability (where it wasn't even counted as broken, so it kept working). Salvaging it must use
     * up the red card instead of giving it back.
     */
    @GameTest(template = EMPTY)
    public static void redCardGearBreaksPermanently(GameTestHelper helper) {
        ItemStack pickaxe = createGear(GearItemSets.PICKAXE.gearItem());
        CraftingInput input = CraftingInput.of(2, 1, List.of(pickaxe, new ItemStack(CraftingItems.RED_CARD_UPGRADE)));
        GearPartSwapRecipe recipe = new GearPartSwapRecipe(CraftingBookCategory.EQUIPMENT);
        if (!recipe.matches(input, helper.getLevel())) {
            throw new GameTestAssertException("Adding a red card to a pickaxe should match the part swap recipe");
        }
        ItemStack carded = recipe.assemble(input, helper.getLevel().registryAccess());
        if (!TraitHelper.hasTrait(carded, Const.Traits.RED_CARD)) {
            throw new GameTestAssertException("Pickaxe with a red card should have the red card trait");
        }

        List<String> salvaged = new GearSalvagingRecipe(Ingredient.of(carded.getItem()))
                .getPossibleResults(new SimpleContainer(carded.copy())).stream()
                .map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
                .toList();
        if (salvaged.contains(BuiltInRegistries.ITEM.getKey(CraftingItems.RED_CARD_UPGRADE.asItem()).toString())) {
            throw new GameTestAssertException("Salvaging a pickaxe should use up its red card, but gave back " + salvaged);
        }

        int maxDamage = carded.getMaxDamage();
        carded.setDamageValue(maxDamage - 3);
        // Malleable and flexible cancel some of the damage at random, so allow far more hits than needed
        for (int i = 0; i < 1000 && !carded.isEmpty(); ++i) {
            carded.hurtAndBreak(1, helper.getLevel(), (LivingEntity) null, broken -> {});
        }
        if (!carded.isEmpty()) {
            throw new GameTestAssertException(String.format("Pickaxe with a red card should be destroyed when out of durability, but has damage %d of %d (broken: %s)",
                    carded.getDamageValue(), maxDamage, GearHelper.isBroken(carded)));
        }
        helper.succeed();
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

    /**
     * #682: materials and parts are found from an item through a lookup instead of testing every one. The result must be
     * the same as testing each in load order, for every item and for every item a material or part lists, including
     * the custom alloy items that differ only by data components.
     */
    @GameTest(template = EMPTY)
    public static void itemLookupMatchesTestingEachInOrder(GameTestHelper helper) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            stacks.add(new ItemStack(item));
        }
        SgRegistries.MATERIAL.forEach(material -> Collections.addAll(stacks, material.getIngredient().getItems()));
        SgRegistries.PART.forEach(part -> Collections.addAll(stacks, part.getIngredient().getItems()));

        List<String> failures = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;

            // The old way: test every material, and prefer a child material when there is more than one match
            List<Material> materialMatches = new ArrayList<>();
            for (Material material : SgRegistries.MATERIAL) {
                if (material.getIngredient().test(stack)) {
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
                if (part.getIngredient().test(stack)) {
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
            throw new GameTestAssertException(String.join("; ", failures));
        }
        if (SgRegistries.MATERIAL.fromItem(new ItemStack(Items.IRON_INGOT)) == null) {
            throw new GameTestAssertException("Iron ingots should be a material");
        }
        helper.succeed();
    }

    /**
     * #682: the item lookup is cached, so it must be rebuilt when materials are reloaded.
     */
    @GameTest(template = EMPTY)
    public static void itemLookupSeesReloadedMaterials(GameTestHelper helper) {
        var base = helper.getLevel().getServer().getResourceManager();
        var id = SilentGear.getId("bedrock_material_for_testing");
        String flint = readResource(base, SilentGear.getId("silentgear_materials/flint.json"));
        String json = flint.replace("\"minecraft:flint\"", "\"minecraft:bedrock\"");
        if (json.equals(flint)) {
            throw new GameTestAssertException("Could not change the test material's ingredient:\n" + flint);
        }
        var bedrock = new ItemStack(Items.BEDROCK);

        var manager = new MaterialManager();
        manager.onResourceManagerReload(base);
        if (manager.fromItem(bedrock) != null) {
            throw new GameTestAssertException("Bedrock should not be a material before the reload");
        }
        manager.onResourceManagerReload(withExtraResource(base, SilentGear.getId("silentgear_materials/" + id.getPath() + ".json"), json));
        var material = manager.fromItem(bedrock);
        if (material == null || !id.equals(manager.getKey(material))) {
            throw new GameTestAssertException("Bedrock should be " + id + " after the reload, got " + material);
        }
        manager.onResourceManagerReload(base);
        if (manager.fromItem(bedrock) != null) {
            throw new GameTestAssertException("Bedrock should not be a material after reloading without it");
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

    /**
     * Fires real shots from vanilla and Silent Gear bows and crossbows and checks ranged stats and damage balance:
     * Power works on Silent Gear arrows (#1011), bows and crossbows use their projectile speed (#1012), crossbows use
     * the arrow's speed (#925), speed changes range but not damage, flint arrows match vanilla arrows, and the best
     * gear stays near twice vanilla damage. Also logs a table of every combination.
     */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void rangedWeaponStatsAndDamage(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var target = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, 1, 2, 1);
        var power = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.POWER);

        Map<String, ItemStack> weapons = new LinkedHashMap<>();
        weapons.put("vanilla bow", new ItemStack(Items.BOW));
        weapons.put("vanilla crossbow", new ItemStack(Items.CROSSBOW));
        for (var main : List.of(Const.Materials.WOOD, Const.Materials.IRON, Const.Materials.DIAMOND, Const.Materials.AZURE_ELECTRUM)) {
            weapons.put("SG bow " + main.getId().getPath(), buildGear(GearItemSets.BOW.gearItem(), Map.of(
                    PartTypes.MAIN.get(), main, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING)));
            weapons.put("SG crossbow " + main.getId().getPath(), buildGear(GearItemSets.CROSSBOW.gearItem(), Map.of(
                    PartTypes.MAIN.get(), main, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING)));
        }
        Map<String, ItemStack> ammo = new LinkedHashMap<>();
        ammo.put("vanilla arrow", new ItemStack(Items.ARROW));
        for (var head : List.of(DataResource.<Material>material("flint"), Const.Materials.IRON, Const.Materials.DIAMOND, Const.Materials.AZURE_ELECTRUM)) {
            ammo.put("SG arrow " + head.getId().getPath(), buildGear(GearItemSets.ARROW.gearItem(), Map.of(
                    PartTypes.MAIN.get(), head, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.FLETCHING.get(), Const.Materials.FEATHER)));
        }

        // Results by "weapon|ammo|power"
        Map<String, ShotResult> results = new LinkedHashMap<>();
        List<String> lines = new ArrayList<>();
        lines.add("weapon | ammo | power | speed | base damage | damage dealt (no crit)");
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
                        throw new GameTestAssertException(weaponName + " did not fire " + ammoName);
                    }
                    double speed = arrow.getDeltaMovement().length();
                    float dealt = hitWithArrow(level, target, player, arrow);
                    results.put(weaponName + "|" + ammoName + "|" + powerLevel, new ShotResult(speed, arrow.getBaseDamage(), dealt));
                    lines.add(String.format("%s | %s | %d | %.2f | %.2f | %.2f",
                            weaponName, ammoName, powerLevel, speed, arrow.getBaseDamage(), dealt));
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
        // Speed changes range, not damage, including Power: each shot does what it would at normal speed
        weapons.forEach((weaponName, weapon) -> ammo.forEach((ammoName, arrowStack) -> {
            for (int powerLevel : new int[]{0, 5}) {
                var shot = results.get(weaponName + "|" + ammoName + "|" + powerLevel);
                double normalSpeed = weapon.getItem() instanceof CrossbowItem ? 3.15 : 3.0;
                double expectedBase = (arrowStack.getItem() instanceof GearItem ? ProjectileHelper.getArrowBaseDamage(arrowStack) : 2.0)
                        + (weapon.getItem() instanceof GearItem ? ProjectileHelper.getWeaponDamageBonus(weapon) : 0.0)
                        + (powerLevel > 0 ? 0.5 * powerLevel : 0.0);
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
        var goldBow = buildGear(GearItemSets.BOW.gearItem(), Map.of(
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
        var goldCrossbow = buildGear(GearItemSets.CROSSBOW.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.GOLD, PartTypes.ROD.get(), Const.Materials.WOOD, PartTypes.CORD.get(), Const.Materials.STRING));
        int chargeTime = GearCrossbowItem.getChargeTime(goldCrossbow, player);
        if (chargeTime >= CrossbowItem.getChargeDuration(goldCrossbow, player)) {
            failures.add("A gold crossbow should load faster than vanilla, but takes " + chargeTime + " ticks");
        } else {
            player.setItemInHand(InteractionHand.MAIN_HAND, goldCrossbow);
            player.getInventory().add(new ItemStack(Items.ARROW));
            goldCrossbow.releaseUsing(level, player, goldCrossbow.getUseDuration(player) - chargeTime);
            if (!CrossbowItem.isCharged(goldCrossbow)) {
                failures.add("A gold crossbow released after its charge time (" + chargeTime + " ticks) should be loaded");
            }
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private record ShotResult(double speed, double baseDamage, float dealt) {}

    /**
     * Hits the target with the arrow the way {@code AbstractArrow.onHitEntity} does (without critical hits), and
     * returns the damage dealt, after damage events.
     */
    private static float hitWithArrow(ServerLevel level, LivingEntity target, Player owner, AbstractArrow arrow) {
        var source = level.damageSources().arrow(arrow, owner);
        float damage = (float) arrow.getBaseDamage();
        if (arrow.getWeaponItem() != null) {
            damage = EnchantmentHelper.modifyDamage(level, arrow.getWeaponItem(), target, source, damage);
        }
        int amount = Mth.ceil(Mth.clamp(arrow.getDeltaMovement().length() * damage, 0.0, Integer.MAX_VALUE));
        target.setHealth(target.getMaxHealth());
        target.invulnerableTime = 0;
        float before = target.getHealth();
        target.hurt(source, amount);
        float dealt = before - target.getHealth();
        target.setHealth(target.getMaxHealth());
        target.invulnerableTime = 0;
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
        weapon.releaseUsing(level, player, weapon.getUseDuration(player) - chargeTicks);
        if (weapon.getItem() instanceof CrossbowItem crossbow) {
            if (!CrossbowItem.isCharged(weapon)) return null;
            crossbow.performShooting(level, player, InteractionHand.MAIN_HAND, weapon, 3.15f, 1.0f, null);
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
    @GameTest(template = EMPTY)
    public static void traitEnchantmentsKeepTheHighestLevel(GameTestHelper helper) {
        var looting = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        List<String> failures = new ArrayList<>();

        for (int[] order : new int[][]{{2, 1}, {1, 2}}) {
            ItemStack sword = createGear(GearItemSets.SWORD.gearItem());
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

        ItemStack sword = createGear(GearItemSets.SWORD.gearItem());
        sword.enchant(looting, 3);
        sword.set(SgDataComponents.TRAIT_ENCHANTMENTS, TraitAddedEnchantments.EMPTY.toMutable().set(Enchantments.LOOTING, 1).toImmutable());
        int level = sword.getEnchantmentLevel(looting);
        if (level != 3) {
            failures.add("A sword enchanted with Looting 3 and a Looting 1 trait has Looting " + level + ", expected 3");
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #867: a Silky tool has Silk Touch for any mod that asks for its enchantment level, not just in loot tables.
     * Apotheosis checks the level itself when a spawner is mined.
     */
    @GameTest(template = EMPTY)
    public static void silkyToolsHaveSilkTouch(GameTestHelper helper) {
        var silkTouch = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        ItemStack plain = buildGear(GearItemSets.PICKAXE.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.DIAMOND, PartTypes.ROD.get(), Const.Materials.IRON));
        ItemStack silky = buildGear(GearItemSets.PICKAXE.gearItem(), Map.of(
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
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #844: Ignite places fire on the clicked face.
     */
    @GameTest(template = EMPTY)
    public static void ignitePlacesFire(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, createGear(GearItemSets.PICKAXE.gearItem()));
        BlockPos stone = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(stone.above(), Blocks.AIR.defaultBlockState());

        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(stone).add(0, 0.5, 0), Direction.UP, stone, false);
        var result = Const.Traits.IGNITE.get().onItemUse(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit), 1);

        if (!level.getBlockState(stone.above()).is(Blocks.FIRE)) {
            throw new GameTestAssertException("Ignite did not place fire (result " + result + ", found "
                    + level.getBlockState(stone.above()) + ")");
        }
        helper.succeed();
    }

    /**
     * #724: colors are found once per layer and frame, not once per quad, and changes to an item show on the next frame.
     */
    @GameTest(template = EMPTY)
    public static void gearColorsAreFoundOncePerLayer(GameTestHelper helper) {
        ItemStack stack = new ItemStack(Items.STICK);
        ItemStack other = new ItemStack(Items.STICK);
        int[] calls = new int[1];
        var cache = new net.silentchaos512.gear.client.util.LayerColorCache((s, layer) -> {
            ++calls[0];
            return s.getCount() * 10 + layer;
        });
        List<Integer> colors = new ArrayList<>();
        for (int layer = 0; layer < 2; ++layer) {
            for (int quad = 0; quad < 50; ++quad) {
                colors.add(cache.getColor(stack, layer));
            }
        }
        if (calls[0] != 2 || colors.get(49) != 10 || colors.get(99) != 11) {
            throw new GameTestAssertException("Expected 2 lookups for 2 layers, but got " + calls[0] + " with colors " + colors);
        }
        other.setCount(2);
        if (cache.getColor(other, 1) != 21) {
            throw new GameTestAssertException("A different item got the last item's color");
        }
        cache.getColor(stack, 1);
        stack.setCount(3);
        net.silentchaos512.gear.client.util.LayerColorCache.nextFrame();
        if (cache.getColor(stack, 1) != 31) {
            throw new GameTestAssertException("The color did not change after the item did");
        }
        helper.succeed();
    }

    /**
     * #598: a prospector hammer scans away from the clicked face in every direction, including up and down. Traits that
     * work on the top and bottom of blocks, like Refractive, still do.
     */
    @GameTest(template = EMPTY)
    public static void prospectorHammerWorksInEveryDirection(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack hammer = createGear(GearItemSets.PROSPECTOR_HAMMER.gearItem());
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

            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(center), face, center, false);
            var context = new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit);
            var found = hammerItem.getTargetedBlocks(context, 5, face).stream().map(state -> state.getBlock()).collect(java.util.stream.Collectors.toSet());
            if (!found.equals(java.util.Set.of(Blocks.IRON_ORE, Blocks.GOLD_ORE))) {
                failures.add("scanning " + scan + " found " + found);
            }
            var result = hammer.useOn(context);
            // Clicks that do nothing return PASS
            if (result != net.minecraft.world.InteractionResult.SUCCESS) {
                failures.add("using the hammer on the " + face + " face returned " + result);
            }
            // Other tests use this spot too
            blocks.keySet().forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
        }

        ItemStack refractiveHammer = createGear(GearItemSets.PROSPECTOR_HAMMER.gearItem(), MaterialInstance.of(DataResource.material("lumium")));
        player.setItemInHand(InteractionHand.MAIN_HAND, refractiveHammer);
        level.setBlockAndUpdate(center, Blocks.STONE.defaultBlockState());
        refractiveHammer.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(center).add(0, 0.5, 0), Direction.UP, center, false)));
        if (!level.getBlockState(center.above()).is(SgBlocks.PHANTOM_LIGHT.get())) {
            failures.add("a hammer with Refractive placed " + level.getBlockState(center.above()) + " instead of a phantom light");
        }
        level.setBlockAndUpdate(center.above(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(center, Blocks.AIR.defaultBlockState());

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #1019: a broken prospector hammer must not prospect (or take more damage).
     */
    @GameTest(template = EMPTY)
    public static void brokenProspectorHammerDoesNothing(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack hammer = createGear(GearItemSets.PROSPECTOR_HAMMER.gearItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);
        BlockPos stone = helper.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(stone).add(0.5, 0, 0), Direction.EAST, stone, false);

        var working = hammer.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (working != net.minecraft.world.InteractionResult.SUCCESS) {
            throw new GameTestAssertException("Prospector hammer should prospect when not broken, but returned " + working);
        }

        hammer.setDamageValue(hammer.getMaxDamage());
        if (!GearHelper.isBroken(hammer)) {
            throw new GameTestAssertException("Prospector hammer should be broken at damage "
                    + hammer.getDamageValue() + " / " + hammer.getMaxDamage());
        }
        var broken = hammer.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (broken != net.minecraft.world.InteractionResult.PASS) {
            throw new GameTestAssertException("Broken prospector hammer should do nothing, but returned " + broken);
        }
        helper.succeed();
    }

    /**
     * #1018: Road Maker must not turn grass into a path under a solid block, which vanilla never allows.
     */
    @GameTest(template = EMPTY)
    public static void roadMakerSkipsCoveredGrass(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, createGear(GearItemSets.EXCAVATOR.gearItem()));
        BlockPos open = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos covered = open.east();
        for (BlockPos pos : List.of(open, covered)) {
            level.setBlockAndUpdate(pos, Blocks.GRASS_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
        }
        level.setBlockAndUpdate(covered.above(), Blocks.STONE.defaultBlockState());

        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(open).add(0, 0.5, 0), Direction.UP, open, false);
        var result = Const.Traits.ROAD_MAKER.get().onItemUse(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, hit), 1);

        if (!level.getBlockState(open).is(Blocks.DIRT_PATH)) {
            throw new GameTestAssertException("Road Maker should make a path on open grass (result " + result
                    + ", found " + level.getBlockState(open) + ")");
        }
        if (!level.getBlockState(covered).is(Blocks.GRASS_BLOCK)) {
            throw new GameTestAssertException("Road Maker should leave grass under stone alone, but found "
                    + level.getBlockState(covered));
        }
        helper.succeed();
    }

    /**
     * #854: boots with the Snow Walker trait let players walk on powder snow.
     */
    @GameTest(template = EMPTY)
    public static void snowWalkerBootsWalkOnPowderSnow(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack woolBoots = buildGear(GearItemSets.BOOTS.gearItem(), Map.of(PartTypes.MAIN.get(), Const.Materials.WOOL));
        ItemStack ironBoots = buildGear(GearItemSets.BOOTS.gearItem(), Map.of(PartTypes.MAIN.get(), Const.Materials.IRON));
        if (!TraitHelper.hasTrait(woolBoots, Const.Traits.SNOW_WALKER)) {
            throw new GameTestAssertException("Wool boots should have Snow Walker");
        }

        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, woolBoots);
        if (!net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(player)) {
            throw new GameTestAssertException("A player wearing Snow Walker boots sinks in powder snow");
        }
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, ironBoots);
        if (net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(player)) {
            throw new GameTestAssertException("A player wearing iron boots can walk on powder snow");
        }
        helper.succeed();
    }

    private static int explosionCount = 0;
    private static boolean explosionCounterRegistered = false;

    /**
     * #840: Wind Blast goes off when the holder hits something, with the weapon or with a Silent Gear arrow or trident
     * that has it, but not when the holder is hit.
     */
    @GameTest(template = EMPTY)
    public static void windBlastTriggersOnHitsOnly(GameTestHelper helper) {
        if (!explosionCounterRegistered) {
            explosionCounterRegistered = true;
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ExplosionEvent.Start event) -> ++explosionCount);
        }
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)));
        DataResource<Material> breezeRod = DataResource.material("breeze_rod");
        ItemStack sword = buildGear(GearItemSets.SWORD.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.ROD.get(), breezeRod));
        ItemStack trident = buildGear(GearItemSets.TRIDENT.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.ROD.get(), breezeRod));
        ItemStack arrow = buildGear(GearItemSets.ARROW.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.ROD.get(), breezeRod, PartTypes.FLETCHING.get(), Const.Materials.FEATHER));
        List<String> failures = new ArrayList<>();
        for (var gear : Map.of("sword", sword, "trident", trident, "arrow", arrow).entrySet()) {
            if (!TraitHelper.hasTrait(gear.getValue(), Const.Traits.WIND_BLAST)) {
                failures.add("The " + gear.getKey() + " with a breeze rod should have Wind Blast");
            }
        }

        // The holder hits a zombie
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 1));
        int before = explosionCount;
        zombie.hurt(level.damageSources().playerAttack(player), 2f);
        if (explosionCount == before) failures.add("Hitting a zombie with the sword did not trigger Wind Blast");

        // A zombie hits the holder
        before = explosionCount;
        player.hurt(level.damageSources().mobAttack(zombie), 2f);
        if (explosionCount != before) failures.add("Being hit by a zombie triggered Wind Blast");

        // A thrown trident hits
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var thrown = new GearTridentProjectile(level, player, trident);
        thrown.setDeltaMovement(new net.minecraft.world.phys.Vec3(2.5, 0, 0));
        before = explosionCount;
        if (hitWithArrow(level, zombie, player, thrown) <= 0) failures.add("The thrown trident did no damage");
        else if (explosionCount == before) failures.add("A thrown trident did not trigger Wind Blast");
        thrown.discard();

        // An arrow shot from a vanilla bow hits
        var shot = shoot(helper, player, new ItemStack(Items.BOW), arrow.copyWithCount(1), fullChargeTicks(new ItemStack(Items.BOW), player));
        if (shot == null) {
            failures.add("The bow did not fire the arrow");
        } else {
            before = explosionCount;
            if (hitWithArrow(level, zombie, player, shot) <= 0) failures.add("The arrow did no damage");
            else if (explosionCount == before) failures.add("An arrow did not trigger Wind Blast");
            shot.discard();
        }
        zombie.discard();

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #835, #685: a saw must chop down every kind of tree, including ones with wide diagonal branches (cherry) and
     * huge fungi and mushrooms, but not a pillar of logs a player built.
     */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void sawChopsDownWholeTrees(GameTestHelper helper) {
        var level = helper.getLevel();
        var features = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        var generator = level.getChunkSource().getGenerator();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        // Grow trees well above the test area, so they don't reach into other tests
        BlockPos origin = helper.absolutePos(new BlockPos(1, 2, 1)).above(48);

        Map<String, Block> trees = new LinkedHashMap<>();
        for (String name : List.of("oak", "fancy_oak", "birch", "super_birch_bees", "spruce", "pine", "mega_spruce",
                "jungle_tree", "mega_jungle_tree", "acacia", "dark_oak", "cherry", "mangrove",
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
                var feature = features.getHolderOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.withDefaultNamespace(entry.getKey())));
                if (!feature.value().place(level, generator, net.minecraft.util.RandomSource.create(seed), origin)) {
                    failures.add(entry.getKey() + "#" + seed + " (did not grow)");
                    continue;
                }
                int before = countTrunkBlocks(level, origin);
                BlockPos start = origin;
                while (!isTrunk(level.getBlockState(start)) && start.getY() < origin.getY() + 8) start = start.above();
                ItemStack saw = createGear(GearItemSets.SAW.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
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
        ItemStack saw = createGear(GearItemSets.SAW.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
        player.setItemInHand(InteractionHand.MAIN_HAND, saw);
        GearItemSets.SAW.gearItem().onBlockBreakEvent(saw, player, level, origin, level.getBlockState(origin));
        level.removeBlock(origin, false);
        int pillarLeft = countTrunkBlocks(level, origin);
        if (pillarLeft != 4) {
            failures.add("log pillar without leaves (" + pillarLeft + "/5 left, should be 4)");
        }
        clearTreeArea(level, origin);

        if (!failures.isEmpty()) {
            throw new GameTestAssertException("Saw did not chop down: " + String.join(", ", failures));
        }
        helper.succeed();
    }

    /**
     * #650, #875: a hammer must break the 3x3 area around the block being mined, on the face the player mined it from.
     * It used to center the area on whatever block the player's eyes were looking at, so blocks broken by other mods
     * (like Excavation, which recursed until the game crashed) or by players in VR (where you mine with your hand, not
     * your eyes) broke the wrong blocks.
     */
    @GameTest(template = EMPTY)
    public static void hammerBreaksAroundTheMinedBlock(GameTestHelper helper) {
        var level = helper.getLevel();
        // Not added to the player list (Curios would try to sync to the fake connection), but able to receive packets
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(), connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        ItemStack hammer = createGear(GearItemSets.HAMMER.gearItem(), MaterialInstance.of(Const.Materials.DIAMOND));
        player.setItemInHand(InteractionHand.MAIN_HAND, hammer);

        // Two 3x3 stone walls facing north, high above the test area. The player looks at the center of wall A.
        BlockPos base = helper.absolutePos(new BlockPos(1, 2, 1)).above(48);
        BlockPos centerA = base.offset(1, 1, 4);
        BlockPos centerB = base.offset(7, 1, 4);
        player.moveTo(centerA.getX() + 0.5, centerA.getY() + 0.5 - player.getEyeHeight(), base.getZ() + 0.5, 0f, 0f);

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
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException("Hammer broke the wrong blocks: " + String.join("; ", failures));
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

    private static ItemStack buildGear(GearItem item, Map<PartType, DataResource<Material>> materials) {
        List<PartInstance> parts = new ArrayList<>();
        materials.forEach((partType, material) -> {
            var partItem = partType.getCompoundPartItem(item.getGearType())
                    .orElseThrow(() -> new GameTestAssertException("No " + partType + " part item for " + item));
            PartInstance part = PartInstance.from(partItem.create(MaterialInstance.of(material)));
            if (part == null) {
                throw new GameTestAssertException("Could not create " + partType + " part from " + material.getId());
            }
            parts.add(part);
        });
        ItemStack gear = new ItemStack(item);
        GearData.writeConstructionParts(gear, parts);
        GearData.recalculateGearData(gear, null);
        return gear;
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

    /**
     * #1003: traits that add attributes (Bastion adds armor) must apply when a bracelet is worn in its Curios slot.
     * Game tests run on a dedicated server, which is where the report said the armor was missing.
     */
    @GameTest(template = EMPTY)
    public static void curioAttributesApplyWhenWorn(GameTestHelper helper) {
        ItemStack bracelet = buildBastionBracelet();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        double baseArmor = player.getAttributeValue(Attributes.ARMOR);

        var curios = CuriosApi.getCuriosInventory(player)
                .orElseThrow(() -> new GameTestAssertException("Players should have a Curios inventory"));
        curios.setEquippedCurio("bracelet", 0, bracelet);
        NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(player));

        double armor = player.getAttributeValue(Attributes.ARMOR);
        if (armor <= baseArmor) {
            throw new GameTestAssertException("A worn Bastion bracelet should add armor, but armor stayed at " + armor);
        }
        helper.succeed();
    }

    /**
     * #786, #676: two identical curios in different slots must both add their attributes. Silent Gear ignored the
     * slot ID Curios passes in, so both used the same modifier IDs and only one counted. Removing one then removed
     * the bonus of the other too.
     */
    @GameTest(template = EMPTY)
    public static void identicalCuriosStackTheirAttributes(GameTestHelper helper) {
        ItemStack bracelet = buildBastionBracelet();
        ICurio curio = CuriosApi.getCurio(bracelet)
                .orElseThrow(() -> new GameTestAssertException("Bracelets should be curios"));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        AttributeInstance armor = player.getAttribute(Attributes.ARMOR);
        if (armor == null) throw new GameTestAssertException("Player has no armor attribute");
        double baseArmor = armor.getValue();

        for (int index = 0; index < 2; ++index) {
            SlotContext slot = new SlotContext("bracelet", player, index, false, true);
            curio.getAttributeModifiers(slot, CuriosApi.getSlotId(slot)).forEach((attribute, modifier) -> {
                if (attribute.is(Attributes.ARMOR)) {
                    armor.addOrUpdateTransientModifier(modifier);
                }
            });
        }

        // Armor from one bracelet, to compare with the total
        SlotContext first = new SlotContext("bracelet", player, 0, false, true);
        double oneBracelet = 0;
        for (var modifier : curio.getAttributeModifiers(first, CuriosApi.getSlotId(first)).get(Attributes.ARMOR)) {
            oneBracelet += modifier.amount();
        }
        if (oneBracelet <= 0) {
            throw new GameTestAssertException("A Bastion bracelet should add armor");
        }
        double expected = baseArmor + 2 * oneBracelet;
        if (Math.abs(armor.getValue() - expected) > 1e-6) {
            throw new GameTestAssertException("Two Bastion bracelets should give " + expected + " armor, but gave " + armor.getValue());
        }
        helper.succeed();
    }

    /**
     * #1015: Silent Gear curios must follow Curios' normal drop rules (drop on death, or go to a corpse mod) instead
     * of always staying on the player.
     */
    @GameTest(template = EMPTY)
    public static void curiosUseTheDefaultDropRule(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (GearItem item : List.of(GearItemSets.BRACELET.gearItem(), GearItemSets.RING.gearItem(), GearItemSets.NECKLACE.gearItem())) {
            ItemStack stack = buildGear(item, Map.of(PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.SETTING.get(), Const.Materials.DIAMOND));
            ICurio curio = CuriosApi.getCurio(stack)
                    .orElseThrow(() -> new GameTestAssertException(item + " should be a curio"));
            var rule = curio.getDropRule(new SlotContext("ring", player, 0, false, true), helper.getLevel().damageSources().generic(), true);
            if (rule != ICurio.DropRule.DEFAULT) {
                throw new GameTestAssertException(item + " should use the default drop rule, but uses " + rule);
            }
        }
        helper.succeed();
    }

    private static ItemStack buildBastionBracelet() {
        // A diamond setting adds Bastion, which adds armor to curios
        ItemStack bracelet = buildGear(GearItemSets.BRACELET.gearItem(), Map.of(
                PartTypes.MAIN.get(), Const.Materials.IRON, PartTypes.SETTING.get(), Const.Materials.DIAMOND));
        if (TraitHelper.getTraitLevel(bracelet, Const.Traits.BASTION) <= 0) {
            throw new GameTestAssertException("A bracelet with a diamond setting should have Bastion");
        }
        return bracelet;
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

    /**
     * A part with no crafting item, as /sgear_parts dump builds them, must still give its name, materials, and
     * properties (#979).
     */
    @GameTest(template = EMPTY)
    public static void partsWithoutItemDescribeSafely(GameTestHelper helper) {
        String emptyItemName = ItemStack.EMPTY.getHoverName().getString();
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
                throw new GameTestAssertException("Part " + partId + " threw " + e);
            }
            if (name.isEmpty() || name.equals(emptyItemName)) {
                throw new GameTestAssertException("Part " + partId + " has no proper name without an item: '" + name + "'");
            }
            ++count;
        }
        if (count == 0) {
            throw new GameTestAssertException("No parts are registered");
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
        return new net.minecraft.world.level.ChunkPos(origin).getMiddleBlockPosition(origin.getY() + 16);
    }

    /**
     * #981: cows, pigs, and sheep killed by a player sometimes drop sinew (20% each), and other mobs never do.
     */
    @GameTest(template = EMPTY)
    public static void animalsDropSinew(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos spot = middleOfOwnChunk(helper);
        var box = new net.minecraft.world.phys.AABB(spot).inflate(3);
        List<String> failures = new ArrayList<>();
        for (var type : List.of(EntityType.COW, EntityType.PIG, EntityType.SHEEP, EntityType.ZOMBIE)) {
            for (var old : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
                old.discard();
            }
            for (int i = 0; i < 40; ++i) {
                var animal = helper.spawnWithNoFreeWill(type, spot.subtract(helper.absolutePos(BlockPos.ZERO)));
                animal.hurt(level.damageSources().playerAttack(player), 1000f);
            }
            int sinew = 0;
            for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
                if (item.getItem().is(CraftingItems.SINEW.asItem())) sinew += item.getItem().getCount();
            }
            boolean shouldDrop = type != EntityType.ZOMBIE;
            if (shouldDrop && sinew == 0) {
                failures.add("40 " + BuiltInRegistries.ENTITY_TYPE.getKey(type) + " killed by a player dropped no sinew");
            } else if (!shouldDrop && sinew > 0) {
                failures.add("40 " + BuiltInRegistries.ENTITY_TYPE.getKey(type) + " dropped " + sinew + " sinew");
            }
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #938: a dispenser shears a sheep with Silent Gear shears and keeps them, like vanilla shears. Broken shears stay
     * in the dispenser and do nothing.
     */
    @GameTest(template = EMPTY)
    public static void dispensersUseGearShears(GameTestHelper helper) {
        ItemStack shears = createGear(GearItemSets.SHEARS.gearItem());
        ItemStack brokenShears = shears.copy();
        brokenShears.setDamageValue(brokenShears.getMaxDamage() - 1);
        if (!GearHelper.isBroken(brokenShears)) {
            throw new GameTestAssertException("Could not make broken shears for the test");
        }

        var working = setUpShearingDispenser(helper, 0, shears);
        var broken = setUpShearingDispenser(helper, 3, brokenShears);
        helper.succeedWhen(() -> {
            if (!working.sheep().isSheared()) {
                throw new GameTestAssertException("The dispenser did not shear the sheep with Silent Gear shears");
            }
            if (!working.dispenser().getItem(0).is(GearItemSets.SHEARS.gearItem())) {
                throw new GameTestAssertException("The dispenser lost its Silent Gear shears");
            }
            if (broken.sheep().isSheared()) {
                throw new GameTestAssertException("Broken shears in a dispenser sheared a sheep");
            }
            if (!broken.dispenser().getItem(0).is(GearItemSets.SHEARS.gearItem())) {
                throw new GameTestAssertException("The dispenser spat out its broken shears");
            }
        });
    }

    private record ShearingSetup(net.minecraft.world.level.block.entity.DispenserBlockEntity dispenser, net.minecraft.world.entity.animal.Sheep sheep) {}

    private static ShearingSetup setUpShearingDispenser(GameTestHelper helper, int z, ItemStack shears) {
        for (int x = 0; x < 3; ++x) {
            helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        }
        BlockPos dispenserPos = new BlockPos(0, 1, z);
        helper.setBlock(dispenserPos, Blocks.DISPENSER.defaultBlockState().setValue(net.minecraft.world.level.block.DispenserBlock.FACING, helper.getTestRotation().rotate(Direction.EAST)));
        var dispenser = (net.minecraft.world.level.block.entity.DispenserBlockEntity) helper.getBlockEntity(dispenserPos);
        dispenser.setItem(0, shears);
        var sheep = helper.spawnWithNoFreeWill(EntityType.SHEEP, new BlockPos(1, 1, z));
        helper.setBlock(dispenserPos.above(), Blocks.REDSTONE_BLOCK);
        return new ShearingSetup(dispenser, sheep);
    }

    /**
     * #893: leaves broken with Silent Gear shears drop the leaf block, as with vanilla shears.
     */
    @GameTest(template = EMPTY)
    public static void gearShearsHarvestLeaves(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack shears = createGear(GearItemSets.SHEARS.gearItem());
        BlockPos pos = middleOfOwnChunk(helper);
        List<String> failures = new ArrayList<>();
        for (Block leaves : List.of(Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES)) {
            var drops = Block.getDrops(leaves.defaultBlockState(), level, pos, null, player, shears);
            if (drops.stream().noneMatch(stack -> stack.is(leaves.asItem()))) {
                failures.add(BuiltInRegistries.BLOCK.getKey(leaves) + " dropped " + drops);
            }
        }

        // Mined by a player, the way the game breaks blocks
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), false);
        ServerPlayer miner = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(), connection, miner, cookie);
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
            throw new GameTestAssertException("Leaves broken with Silent Gear shears: " + String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #788: daggers and knives accept melee weapon enchantments, and get Sharpness from the enchanting table.
     */
    @GameTest(template = EMPTY)
    public static void daggersTakeWeaponEnchantments(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        List<String> failures = new ArrayList<>();
        for (GearItem item : List.of(GearItemSets.DAGGER.gearItem(), GearItemSets.KNIFE.gearItem())) {
            ItemStack weapon = createGear(item);
            for (var key : List.of(Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.LOOTING, Enchantments.FIRE_ASPECT, Enchantments.KNOCKBACK)) {
                if (!enchantments.getHolderOrThrow(key).value().canEnchant(weapon)) {
                    failures.add(BuiltInRegistries.ITEM.getKey(weapon.getItem()) + " can't take " + key.location());
                }
            }
            if (!enchantments.getHolderOrThrow(Enchantments.SHARPNESS).value().isPrimaryItem(weapon)) {
                failures.add(BuiltInRegistries.ITEM.getKey(weapon.getItem()) + " can't get Sharpness from an enchanting table");
            }
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * #870: gear counts as repairable, so other mods' repair items (like ProjectE's Talisman of Repair) work on it,
     * but the crafting grid repair recipe and the grindstone still won't combine two gear items.
     */
    @GameTest(template = EMPTY)
    public static void gearIsRepairableButNotCombinable(GameTestHelper helper) {
        ItemStack first = createGear(GearItemSets.PICKAXE.gearItem());
        first.setDamageValue(first.getMaxDamage() / 2);
        ItemStack second = first.copy();
        List<String> failures = new ArrayList<>();
        if (!first.isRepairable()) {
            failures.add("Gear does not count as repairable, so other mods can't repair it");
        }

        var recipe = new net.minecraft.world.item.crafting.RepairItemRecipe(CraftingBookCategory.EQUIPMENT);
        if (recipe.matches(CraftingInput.of(2, 1, List.of(first.copy(), second.copy())), helper.getLevel())) {
            failures.add("The crafting grid repair recipe combines two pickaxes");
        }
        var vanillaPickaxe = new ItemStack(Items.IRON_PICKAXE);
        vanillaPickaxe.setDamageValue(100);
        if (!recipe.matches(CraftingInput.of(2, 1, List.of(vanillaPickaxe.copy(), vanillaPickaxe.copy())), helper.getLevel())) {
            failures.add("The crafting grid repair recipe no longer combines vanilla pickaxes");
        }

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var grindstone = new net.minecraft.world.inventory.GrindstoneMenu(0, player.getInventory());
        grindstone.getSlot(0).set(first.copy());
        grindstone.getSlot(1).set(second.copy());
        if (!grindstone.getSlot(2).getItem().isEmpty()) {
            failures.add("The grindstone combines two pickaxes into " + grindstone.getSlot(2).getItem());
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Daggers and knives get less extra damage from enchantments, set by the enchantment_damage property.
     */
    @GameTest(template = EMPTY)
    public static void fastWeaponsScaleEnchantmentDamage(GameTestHelper helper) {
        var level = helper.getLevel();
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(), connection, player, cookie);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 2));
        java.lang.reflect.Method getEnchantedDamage;
        try {
            getEnchantedDamage = ServerPlayer.class.getDeclaredMethod("getEnchantedDamage", net.minecraft.world.entity.Entity.class, float.class, net.minecraft.world.damagesource.DamageSource.class);
            getEnchantedDamage.setAccessible(true);
        } catch (NoSuchMethodException e) {
            throw new GameTestAssertException("ServerPlayer#getEnchantedDamage not found: " + e);
        }

        // weapon, enchantment, target, expected bonus over 4 damage
        record Case(ItemStack weapon, net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> enchantment, net.minecraft.world.entity.LivingEntity target, float expectedBonus) {}
        List<Case> cases = List.of(
                new Case(new ItemStack(Items.IRON_SWORD), Enchantments.SHARPNESS, pig, 3f),
                new Case(createGear(GearItemSets.SWORD.gearItem()), Enchantments.SHARPNESS, pig, 3f),
                new Case(createGear(GearItemSets.DAGGER.gearItem()), Enchantments.SHARPNESS, pig, 3f * 0.57f),
                new Case(createGear(GearItemSets.KNIFE.gearItem()), Enchantments.SHARPNESS, pig, 3f * 0.67f),
                new Case(createGear(GearItemSets.KATANA.gearItem()), Enchantments.SHARPNESS, pig, 3f * 1.25f),
                new Case(createGear(GearItemSets.KATANA.gearItem()), Enchantments.SMITE, zombie, 12.5f * 1.25f),
                new Case(createGear(GearItemSets.MACHETE.gearItem()), Enchantments.SHARPNESS, pig, 3f * 0.75f),
                new Case(createGear(GearItemSets.MACHETE.gearItem()), Enchantments.SMITE, zombie, 12.5f * 0.75f),
                new Case(createGear(GearItemSets.DAGGER.gearItem()), Enchantments.SMITE, zombie, 12.5f * 0.57f),
                new Case(createGear(GearItemSets.DAGGER.gearItem()), Enchantments.SMITE, pig, 0f)
        );
        List<String> failures = new ArrayList<>();
        for (Case c : cases) {
            c.weapon().enchant(enchantments.getHolderOrThrow(c.enchantment()), 5);
            player.setItemInHand(InteractionHand.MAIN_HAND, c.weapon());
            float damage;
            try {
                damage = (float) getEnchantedDamage.invoke(player, c.target(), 4f, player.damageSources().playerAttack(player));
            } catch (ReflectiveOperationException e) {
                throw new GameTestAssertException("Couldn't call getEnchantedDamage: " + e);
            }
            float bonus = damage - 4f;
            if (Math.abs(bonus - c.expectedBonus()) > 0.01f) {
                failures.add(String.format("%s with %s V against %s: bonus %.2f, expected %.2f",
                        BuiltInRegistries.ITEM.getKey(c.weapon().getItem()), c.enchantment().location().getPath(),
                        c.target().getType().toShortString(), bonus, c.expectedBonus()));
            }
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }
    /**
     * Storage mods like Refined Storage find an item by comparing the stack the client sends back with the stored one
     * (#889). A material with a plain text name (like a data pack's {"text": "Realmite"}) gave gear a name with a text
     * component argument, which the network turns into a plain string, so the copies no longer matched.
     */
    @GameTest(template = EMPTY)
    public static void gearNamesSurviveNetworkSync(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        // A missing material is named with literal text, like data pack materials with a "text" name
        var literalNamed = MaterialInstance.of(DataResource.material("literal_name_for_testing"));
        for (var material : List.of(MaterialInstance.of(Const.Materials.IRON), literalNamed)) {
            ItemStack gear = createGear(GearItemSets.SWORD.gearItem(), material);
            ItemStack synced = syncedCopy(helper, gear);
            if (!ItemStack.isSameItemSameComponents(gear, synced)) {
                failures.add(String.format("%s sword changed after sync: name %s became %s", material.getId(),
                        gear.get(DataComponents.ITEM_NAME), synced.get(DataComponents.ITEM_NAME)));
            }
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    private static ItemStack syncedCopy(GameTestHelper helper, ItemStack stack) {
        var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),
                helper.getLevel().registryAccess(), net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE);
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
    @GameTest(template = EMPTY)
    public static void elytraTakesDamageWhileGliding(GameTestHelper helper) {
        ItemStack elytra = buildGear(GearItemSets.ELYTRA.gearItem(), Map.of(
                PartTypes.MAIN.get(), DataResource.material("paper"),
                // Vine has no traits; string's Flexible randomly cancels durability damage
                PartTypes.BINDING.get(), DataResource.material("vine")));
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, elytra);
        player.setOnGround(false);
        player.startFallFlying();

        int seconds = 3;
        try {
            java.lang.reflect.Field fallFlyTicks = LivingEntity.class.getDeclaredField("fallFlyTicks");
            fallFlyTicks.setAccessible(true);
            java.lang.reflect.Method updateFallFlying = LivingEntity.class.getDeclaredMethod("updateFallFlying");
            updateFallFlying.setAccessible(true);
            for (int tick = 0; tick < seconds * 20; tick++) {
                fallFlyTicks.setInt(player, tick);
                updateFallFlying.invoke(player);
            }
        } catch (ReflectiveOperationException ex) {
            throw new GameTestAssertException("Could not simulate gliding: " + ex);
        }

        ItemStack worn = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        if (worn.getDamageValue() != seconds) {
            throw new GameTestAssertException(String.format("Elytra took %d damage after gliding for %d seconds, expected %d (still gliding: %s)",
                    worn.getDamageValue(), seconds, seconds, player.isFallFlying()));
        }
        helper.succeed();
    }
    /**
     * #738: the trait list on material and part tooltips showed a lone trait at double its level (wool's Flexible II
     * as Flexible IV), because combining a list with a single trait divided its level by 0.5.
     */
    @GameTest(template = EMPTY)
    public static void singleTraitsKeepTheirLevel(GameTestHelper helper) {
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
            throw new GameTestAssertException(String.join("; ", failures));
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
     * #651: a full blueprint book used in a crafting table must keep all of its blueprints, however often it is cycled
     * and crafted with.
     */
    @GameTest(template = EMPTY)
    public static void blueprintBookSurvivesCyclingAndCrafting(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var cookie = net.minecraft.server.network.CommonListenerCookie.createInitial(new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "test-mock-player"), false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        new io.netty.channel.embedded.EmbeddedChannel(connection);
        new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(), connection, player, cookie);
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
                menu.clicked(0, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, player);
                player.getInventory().clearContent();
                ++crafts;
            }
            int count = countBlueprints(menu.getSlot(1).getItem());
            if (count != expected) {
                throw new GameTestAssertException(String.format("Book has %d of %d blueprints after cycling %d times and crafting %d times", count, expected, i + 1, crafts));
            }
        }
        if (crafts == 0) {
            throw new GameTestAssertException("Nothing was crafted with the blueprint book");
        }
        helper.succeed();
    }

    /**
     * #651: blueprints put into the book must be stored in it right away, not when its screen closes. The player is
     * saved before that when they quit or the server stops. Blueprints added to a stack in the book must not vanish.
     */
    @GameTest(template = EMPTY)
    public static void blueprintBookStoresBlueprintsRightAway(GameTestHelper helper) {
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
        menu.clicked(0, 1, net.minecraft.world.inventory.ClickType.PICKUP, player);
        int left = expected - menu.getCarried().getCount();
        if (countBlueprints(player.getMainHandItem()) != left) {
            failures.add(String.format("Book has %d blueprints after taking some out, expected %d", countBlueprints(player.getMainHandItem()), left));
        }
        menu.removed(player);
        if (countBlueprints(player.getMainHandItem()) != left) {
            failures.add(String.format("Book has %d blueprints after closing it, expected %d", countBlueprints(player.getMainHandItem()), left));
        }
        if (!failures.isEmpty()) {
            throw new GameTestAssertException(String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Pressing the offhand swap key in the blueprint book's screen used to crash. It must move the blueprint, and never
     * put a book into a book.
     */
    @GameTest(template = EMPTY)
    public static void blueprintBookAllowsOffhandSwap(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack book = new ItemStack(SgItems.BLUEPRINT_BOOK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, book);
        player.getInventory().setItem(9, new ItemStack(SgItems.ROD_BLUEPRINT.get()));
        var menu = new net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainerMenu(1, player.getInventory(), book);
        menu.quickMoveStack(player, SgItems.BLUEPRINT_BOOK.get().getInventorySize(book));

        menu.clicked(0, 40, net.minecraft.world.inventory.ClickType.SWAP, player);
        if (!player.getOffhandItem().is(SgItems.ROD_BLUEPRINT.get()) || countBlueprints(book) != 0) {
            throw new GameTestAssertException("Blueprint was not moved to the offhand, which has " + player.getOffhandItem());
        }

        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(SgItems.BLUEPRINT_BOOK.get()));
        menu.clicked(0, 40, net.minecraft.world.inventory.ClickType.SWAP, player);
        if (!player.getOffhandItem().is(SgItems.BLUEPRINT_BOOK.get())) {
            throw new GameTestAssertException("A blueprint book was moved into a blueprint book");
        }
        helper.succeed();
    }

    /**
     * Like the smithing table, the anvil must not take an upgrade that the gear can't use or already has. It used to
     * charge levels and take the upgrade for nothing.
     */
    @GameTest(template = EMPTY)
    public static void anvilRefusesUpgradesThatDoNotFit(GameTestHelper helper) {
        ItemStack sword = createGear(GearItemSets.SWORD.gearItem());
        ItemStack hammer = createGear(GearItemSets.HAMMER.gearItem());
        ItemStack upgrade = new ItemStack(CraftingItems.MAGNETIC_UPGRADE);
        ItemStack widePlate = new ItemStack(CraftingItems.WIDE_PLATE_UPGRADE);
        List<String> failures = new ArrayList<>();

        ItemStack upgraded = getAnvilResult(helper, sword, upgrade);
        if (GearData.getPartOfType(upgraded, PartTypes.MISC_UPGRADE.get()) == null) {
            failures.add("did not put a magnetic upgrade on a sword");
        }
        if (GearData.getPartOfType(getAnvilResult(helper, hammer, widePlate), PartTypes.MISC_UPGRADE.get()) == null) {
            failures.add("did not put a wide plate upgrade on a hammer");
        }
        if (!getAnvilResult(helper, upgraded, upgrade).isEmpty()) {
            failures.add("took a magnetic upgrade for a sword that has one");
        }
        if (!getAnvilResult(helper, sword, widePlate).isEmpty()) {
            failures.add("took a wide plate upgrade for a sword");
        }

        if (!failures.isEmpty()) {
            throw new GameTestAssertException("The anvil " + String.join("; ", failures));
        }
        helper.succeed();
    }

    /**
     * Gear can have any number of different misc upgrades, so adding another one in an anvil must keep the old ones.
     */
    @GameTest(template = EMPTY)
    public static void anvilKeepsExistingUpgrades(GameTestHelper helper) {
        ItemStack gear = createGear(GearItemSets.HAMMER.gearItem());
        int partCount = GearData.getConstruction(gear).parts().size();
        var upgrades = List.of(CraftingItems.MAGNETIC_UPGRADE, CraftingItems.WIDE_PLATE_UPGRADE);
        for (var upgrade : upgrades) {
            gear = getAnvilResult(helper, gear, new ItemStack(upgrade));
        }

        var parts = GearData.getConstruction(gear).parts();
        long upgradeCount = parts.stream().filter(part -> part.getType() == PartTypes.MISC_UPGRADE.get()).count();
        if (upgradeCount != upgrades.size() || parts.size() != partCount + upgrades.size()) {
            throw new GameTestAssertException(String.format("Hammer should have %d upgrades and %d parts in total, but has %d and %d",
                    upgrades.size(), partCount + upgrades.size(), upgradeCount, parts.size()));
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

    private static int countBlueprints(ItemStack book) {
        var inventory = SgItems.BLUEPRINT_BOOK.get().getInventory(book);
        int count = 0;
        for (int i = 0; i < inventory.getSlots(); ++i) {
            count += inventory.getStackInSlot(i).getCount();
        }
        return count;
    }
}
