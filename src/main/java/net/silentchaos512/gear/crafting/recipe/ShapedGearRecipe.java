package net.silentchaos512.gear.crafting.recipe;

import com.google.gson.JsonParseException;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.Lazy;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.SgRecipes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.lib.crafting.recipe.ExtendedShapedRecipe;

import java.util.Collection;
import java.util.Optional;

public final class ShapedGearRecipe extends ExtendedShapedRecipe implements IGearRecipe {
    private final ItemLike item;
    private final Lazy<ItemStack> exampleOutput;

    public ShapedGearRecipe(CommonInfo commonInfo, CraftingBookInfo bookInfo, ShapedRecipePattern pattern, ItemStackTemplate result) {
        super(commonInfo, bookInfo, pattern, result);

        this.item = result.item().value();
        // Validates the result: fails the recipe if it has no gear type
        IGearRecipe.validateResult(result);

        this.exampleOutput = Lazy.of(() -> {
            // Create an example item, so we're not just showing a broken item
            var ingredients = this.pattern.ingredients().stream()
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toList());
            var exampleParts = GearHelper.getExamplePartsFromRecipe(getGearType(), ingredients);
            ItemStack exampleItem = GearData.construct(null, this.item, getGearType(), exampleParts);
            GearData.setExampleTag(exampleItem, true);
            return exampleItem;
        });
    }

    private List<Ingredient> getPresentIngredients() {
        return this.pattern.ingredients().stream().flatMap(Optional::stream).toList();
    }

    @Override
    public RecipeSerializer<? extends ShapedGearRecipe> getSerializer() {
        return SgRecipes.SHAPED_GEAR.get();
    }

    @Override
    public boolean matches(CraftingInput input, Level worldIn) {
        // Upgrades are optional, so match the recipe without them
        var baseInput = withoutExtraUpgrades(input, getPresentIngredients());
        if (baseInput.isEmpty() || !super.matches(baseInput.get(), worldIn)) return false;

        GearType gearType = getGearType();
        for (PartInstance part : getParts(input)) {
            if (!part.isCraftingAllowed(gearType, input)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return GearData.construct(CommonHooks.getCraftingPlayer(), this.item, getGearType(), getParts(input));
    }

    @Override
    public ItemStackTemplate getResultForDisplay() {
        return ItemStackTemplate.fromNonEmptyStack(exampleOutput.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public GearType getGearType() {
        return IGearRecipe.gearTypeFromResult(this.result);
    }
}
