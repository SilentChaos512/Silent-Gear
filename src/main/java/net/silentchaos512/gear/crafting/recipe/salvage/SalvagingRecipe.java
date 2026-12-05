package net.silentchaos512.gear.crafting.recipe.salvage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.part.CoreGearPart;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.item.CompoundPartItem;
import net.silentchaos512.gear.setup.SgRecipes;

import java.util.ArrayList;
import java.util.List;

public class SalvagingRecipe implements Recipe<SingleRecipeInput> {
    protected final Ingredient ingredient;
    private final List<ItemStack> results = new ArrayList<>();

    public SalvagingRecipe(Ingredient ingredient, List<ItemStack> results) {
        this.ingredient = ingredient;
        this.results.addAll(results);
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public List<ItemStack> getPossibleResults(Container inv) {
        return new ArrayList<>(results);
    }

    public List<ItemStack> getPossibleResultsForDisplay() {
        return getPossibleResults(new SimpleContainer(1));
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level worldIn) {
        return ingredient.test(input.getItem(0));
    }

    @Deprecated
    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registryAccess) {
        // DO NOT USE
        return getResultItem(registryAccess);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Deprecated
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registryAccess) {
        // DO NOT USE
        return !results.isEmpty() ? results.getFirst() : ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SgRecipes.SALVAGING.get();
    }

    @Override
    public RecipeType<?> getType() {
        return SgRecipes.SALVAGING_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    /**
     * Salvages parts into their respective material items. This may not necessarily give back the original item used
     * for the material, but an item that matches it.
     *
     * @param part The part
     * @return The list of items to return
     */
    public static List<ItemStack> salvagePart(PartInstance part) {
        ItemStack partStack = part.getSalvageItem();
        if (canSalvagePart(part, partStack)) {
            List<MaterialInstance> materialsInPart = part.getMaterials();
            if (materialsInPart.isEmpty()) {
                SilentGear.LOGGER.warn("Compound part contains no materials? {}", partStack);
                return List.of(partStack);
            }

            List<ItemStack> result = new ArrayList<>();
            for (var material : materialsInPart) {
                if (!material.get().canSalvage()) {
                    // Material has can_salvage set to false (#931)
                    continue;
                }
                var salvagedMaterial = material.onSalvage();
                result.add(salvagedMaterial.getItem().copy());
            }
            return result;
        }
        return List.of(partStack);
    }

    private static boolean canSalvagePart(PartInstance part, ItemStack partStack) {
        return part.isValid()
                && part.get() instanceof CoreGearPart
                && partStack.getItem() instanceof CompoundPartItem
                && part.getItem().getMaxStackSize() == 1;
    }

    public static class Serializer implements RecipeSerializer<SalvagingRecipe> {
        public static final MapCodec<SalvagingRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                        Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(r -> r.ingredient),
                        Codec.list(ItemStack.CODEC).fieldOf("results").forGetter(r -> r.results)
                ).apply(instance, SalvagingRecipe::new)
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, SalvagingRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, r -> r.ingredient,
                ItemStack.LIST_STREAM_CODEC, r -> r.results,
                SalvagingRecipe::new
        );

        @Override
        public MapCodec<SalvagingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SalvagingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
