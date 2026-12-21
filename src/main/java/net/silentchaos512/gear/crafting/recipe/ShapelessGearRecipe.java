package net.silentchaos512.gear.crafting.recipe;

import com.google.gson.JsonParseException;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.Lazy;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.part.PartList;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.SgRecipes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.lib.crafting.recipe.ExtendedShapelessRecipe;

import java.util.Collection;
import java.util.List;

public final class ShapelessGearRecipe extends ExtendedShapelessRecipe implements IGearRecipe {
    private final ItemLike item;
    private final GearType gearType;
    private final Lazy<ItemStack> exampleOutput;

    public ShapelessGearRecipe(CommonInfo commonInfo, CraftingBookInfo bookInfo, ItemStackTemplate result, List<Ingredient> ingredients, GearType gearType) {
        super(commonInfo, bookInfo, result, ingredients);

        this.item = result.item().value();
        this.gearType = gearType;

        this.exampleOutput = Lazy.of(() -> {
            // Create an example item, so we're not just showing a broken item
            var exampleParts = GearHelper.getExamplePartsFromRecipe(gearType, this.ingredients);
            ItemStack exampleItem = GearData.construct(null, this.item, gearType, exampleParts);
            GearData.setExampleTag(exampleItem, true);
            return exampleItem;
        });
    }

    @Override
    public RecipeSerializer<? extends ShapelessGearRecipe> getSerializer() {
        return SgRecipes.SHAPELESS_GEAR.get();
    }

    @Override
    public boolean matches(CraftingInput input, Level worldIn) {
        // Upgrades are optional, so match the recipe without them
        var baseInput = withoutExtraUpgrades(input, this.ingredients);
        if (baseInput.isEmpty() || !super.matches(baseInput.get(), worldIn)) return false;

        GearType gearType = this.gearType;
        Collection<PartInstance> parts = getParts(input);

        if (parts.isEmpty()) return false;

        for (PartInstance part : parts) {
            if (!part.isCraftingAllowed(gearType, input)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return GearData.construct(CommonHooks.getCraftingPlayer(), this.item, this.gearType, getParts(input));
    }

    @Override
    public ItemStackTemplate getResultForDisplay() {
        return ItemStackTemplate.fromNonEmptyStack(this.exampleOutput.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public GearType getGearType() {
        return this.gearType;
    }
}
