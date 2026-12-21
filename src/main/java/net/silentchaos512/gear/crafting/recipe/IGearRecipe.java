package net.silentchaos512.gear.crafting.recipe;

import com.google.gson.JsonParseException;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.part.PartList;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;

import java.util.*;

interface IGearRecipe {
    GearType getGearType();

    /**
     * Reads the gear type from the result's {@code silentgear:gear_type} component. Gear items have it as a default,
     * and a recipe can also set it in the result's components.
     */
    static GearType gearTypeFromResult(ItemStackTemplate result) {
        var gearType = result.get(SgDataComponents.GEAR_TYPE);
        if (gearType == null) {
            throw new JsonParseException("result is not a gear item: " + result);
        }
        return gearType.resolveOrElse(GearTypes.NONE.get());
    }

    /**
     * Fails the recipe if its result has no gear type. Skipped while item components are not bound yet, which is the
     * case during data generation.
     */
    static void validateResult(ItemStackTemplate result) {
        if (result.item().areComponentsBound()) {
            gearTypeFromResult(result);
        }
    }

    default PartList getParts(CraftingInput inv) {
        List<MaterialInstance> materials = new ArrayList<>();
        Material first = null;
        List<PartInstance> parts = new ArrayList<>();

        for (int i = 0; i < inv.size(); ++i) {
            ItemStack stack = inv.getItem(i);

            if (!stack.isEmpty()) {
                MaterialInstance mat = MaterialInstance.from(stack);

                if (mat != null) {
                    // Classic mixing is no more, all materials must be the same
                    if (first == null) {
                        first = mat.get();
                    } else if (first != mat.get()) {
                        return PartList.empty();
                    }

                    materials.add(mat);
                } else {
                    PartInstance part = PartInstance.from(stack);
                    if (part != null) {
                        parts.add(part);
                    }
                }
            }
        }

        if (!materials.isEmpty()) {
            // Construct a tool head
            createToolHead(this.getGearType(), materials).ifPresent(parts::addFirst);
        }

        return PartList.immutable(parts);
    }

    /**
     * Removes upgrade parts that the recipe does not list, so that any gear recipe can also take optional parts like tips
     * and coatings. The removed parts are still picked up by {@link #getParts(CraftingInput)}.
     *
     * @return The crafting grid without the extra upgrades, or empty if the gear cannot take one of them
     */
    default Optional<CraftingInput> withoutExtraUpgrades(CraftingInput input, Collection<Ingredient> ingredients) {
        ItemStack gear = new ItemStack(getOutputItem());
        List<ItemStack> remaining = new ArrayList<>(input.items());
        Map<PartType, Integer> typeCounts = new HashMap<>();

        for (int i = 0; i < remaining.size(); ++i) {
            ItemStack stack = remaining.get(i);
            PartInstance part = PartInstance.from(stack);
            if (part == null || !part.getType().isRemovable() || ingredients.stream().anyMatch(ingredient -> ingredient.test(stack))) {
                continue;
            }
            if (!getOutputItem().supportsPart(gear, part) || typeCounts.merge(part.getType(), 1, Integer::sum) > part.getType().maxPerItem()) {
                return Optional.empty();
            }
            remaining.set(i, ItemStack.EMPTY);
        }

        return Optional.of(typeCounts.isEmpty() ? input : CraftingInput.of(input.width(), input.height(), remaining));
    }

    static Optional<PartInstance> createToolHead(GearType gearType, List<MaterialInstance> materials) {
        return createCompoundPart(gearType, PartTypes.MAIN.get(), materials);
    }

    static Optional<PartInstance> createCompoundPart(GearType gearType, PartType partType, List<MaterialInstance> materials) {
        return partType.getCompoundPartItem(gearType).map(item -> {
            ItemStack stack = item.create(materials);
            return PartInstance.from(stack);
        });
    }
}
