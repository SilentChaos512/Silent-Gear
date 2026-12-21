package net.silentchaos512.gear.crafting.recipe.modkit;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.CommonHooks;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.item.ModKitItem;
import net.silentchaos512.gear.setup.SgRecipes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.lib.collection.StackList;

public class ModKitRemovePartRecipe extends ModKitRecipe {
    public static final ModKitRemovePartRecipe INSTANCE = new ModKitRemovePartRecipe();

    @Override
    public boolean isActionSupported(PartType partType) {
        return partType.isRemovable();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        StackList list = StackList.from(input);
        ItemStack gear = list.uniqueOfType(GearItem.class);
        ItemStack modKit = list.uniqueOfType(ModKitItem.class);
        if (gear.isEmpty() || modKit.isEmpty()) return ItemStack.EMPTY;

        // One item only: crafting consumes one from each slot, so copying a stack of arrows would duplicate them (#1009)
        ItemStack result = gear.copyWithCount(1);
        PartType type = ModKitItem.getSelectedType(modKit);

        if (GearData.removeFirstPartOfType(result, type)) {
            GearData.recalculateGearData(result, CommonHooks.getCraftingPlayer());
        }
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        NonNullList<ItemStack> list = NonNullList.withSize(inv.size(), ItemStack.EMPTY);
        ItemStack gear = StackList.from(inv).uniqueOfType(GearItem.class);
        ItemStack modKit = StackList.from(inv).uniqueOfType(ModKitItem.class);
        PartType type = ModKitItem.getSelectedType(modKit);
        PartInstance part = GearData.getConstruction(gear).getPartOfType(type);
        // One set of parts makes a whole batch of arrows, so returning a part for each arrow would duplicate parts
        boolean returnPart = part != null && gear.getMaxStackSize() == 1;

        for (int i = 0; i < list.size(); ++i) {
            ItemStack stack = inv.getItem(i);

            if (GearHelper.isGear(stack)) {
                list.set(i, returnPart ? part.copyItem() : ItemStack.EMPTY);
            } else {
                var craftingRemainder = stack.getCraftingRemainder();
                if (craftingRemainder != null) {
                    list.set(i, craftingRemainder.create());
                }
            }
        }

        return list;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SgRecipes.MOD_KIT_REMOVE_PART.get();
    }
}
