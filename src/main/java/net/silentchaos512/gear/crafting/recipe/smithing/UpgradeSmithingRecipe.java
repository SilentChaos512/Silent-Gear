package net.silentchaos512.gear.crafting.recipe.smithing;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;

import javax.annotation.Nullable;
import java.util.Optional;

/** @noinspection OptionalUsedAsFieldOrParameterType*/
public class UpgradeSmithingRecipe extends GearSmithingRecipe {
    public static final RecipeSerializer<UpgradeSmithingRecipe> SERIALIZER = createSerializer(UpgradeSmithingRecipe::new);

    public UpgradeSmithingRecipe(Ingredient gearItem, Optional<Ingredient> template, Optional<Ingredient> addition) {
        super(gearItem, template, addition);
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        // Must not match if the upgrade can't be applied, or it would be used up for nothing
        return super.matches(input, level) && canApplyUpgrade(input.base(), PartInstance.from(input.addition()));
    }

    private static boolean canApplyUpgrade(ItemStack gear, @Nullable PartInstance part) {
        if (part == null || !part.isValid()) return false;
        GearType gearType = GearHelper.getType(gear);
        return gearType.isGear() && part.get().canAddToGear(gear, part) && !GearData.hasPart(gear, part.get());
    }

    @Override
    protected void applyUpgrade(ItemStack stackToModify, ItemStack upgradeItem) {
        PartInstance part = PartInstance.from(upgradeItem);
        if (canApplyUpgrade(stackToModify, part)) {
            // stackToModify is already a copy of the base input (see GearSmithingRecipe#assemble)
            GearData.addPart(stackToModify, part);
            GearData.recalculateGearData(stackToModify, CommonHooks.getCraftingPlayer());
        }
    }

    @Override
    public RecipeSerializer<UpgradeSmithingRecipe> getSerializer() {
        return SERIALIZER;
    }
}
