package net.silentchaos512.gear.crafting.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.core.component.GearDip;
import net.silentchaos512.gear.setup.SgRecipes;

/**
 * Dips gear in a potion: one tool or weapon, or any number of identical projectiles that fit in the grid.
 */
public class DippingRecipe extends CustomRecipe {
    public static final DippingRecipe INSTANCE = new DippingRecipe();

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !assemble(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        PotionContents potion = null;
        ItemStack first = ItemStack.EMPTY;
        int count = 0;

        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;

            if (stack.is(Items.POTION)) {
                PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                if (potion != null || !contents.hasEffects()) return ItemStack.EMPTY;
                potion = contents;
            } else if (GearDip.canDip(stack)) {
                if (count > 0 && !(GearDip.isProjectile(stack) && isSameWithoutDip(first, stack))) return ItemStack.EMPTY;
                if (count == 0) first = stack;
                ++count;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (potion == null || count == 0) return ItemStack.EMPTY;

        GearDip dip = new GearDip(potion, GearDip.getMaxHits(first));
        if (isAlreadyDipped(input, dip)) return ItemStack.EMPTY;

        // One from each slot, since that is what crafting uses up
        ItemStack result = first.copyWithCount(count);
        GearDip.set(result, dip);
        return result;
    }

    private static boolean isSameWithoutDip(ItemStack a, ItemStack b) {
        ItemStack copyA = a.copy();
        ItemStack copyB = b.copy();
        GearDip.set(copyA, null);
        GearDip.set(copyB, null);
        return ItemStack.isSameItemSameComponents(copyA, copyB);
    }

    /**
     * Prevents wasting the potion
     */
    private static boolean isAlreadyDipped(CraftingInput input, GearDip dip) {
        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (GearDip.canDip(stack) && !dip.equals(GearDip.get(stack))) return false;
        }
        return true;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> list = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < list.size(); ++i) {
            if (input.getItem(i).is(Items.POTION)) {
                list.set(i, new ItemStack(Items.GLASS_BOTTLE));
            }
        }
        return list;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SgRecipes.DIPPING.get();
    }
}
