package net.silentchaos512.gear.data.recipes;

import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.crafting.recipe.ConversionRecipe;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.lib.data.recipe.ExtendedShapelessRecipeBuilder;

import java.util.List;

public class ShapelessConversionBuilder extends ExtendedShapelessRecipeBuilder<ConversionRecipe> {
    private final ItemLike resultItem;
    private final List<PartInstance> parts;
    private final GearType gearType;

    public ShapelessConversionBuilder(HolderGetter<Item> items, RecipeCategory category, ItemLike result, List<PartInstance> parts, GearType gearType) {
        super(items, category, result);
        this.resultItem = result;
        this.parts = parts;
        this.gearType = gearType;
    }

    @Override
    public ConversionRecipe createRecipe(ResourceKey<Recipe<?>> id) {
        return new ConversionRecipe(
                this.commonInfo,
                this.bookInfo,
                new ConversionRecipe.Result(
                        this.resultItem.asItem(),
                        this.parts,
                        this.gearType
                ),
                this.ingredients
        );
    }
}
