package net.silentchaos512.gear.crafting.recipe.modkit;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.CommonHooks;
import net.silentchaos512.gear.api.part.PartList;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.block.paintmixer.PaintUtils;
import net.silentchaos512.gear.item.ModKitItem;
import net.silentchaos512.gear.setup.SgRecipes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;

/**
 * Removes paint from all parts of the mod kit's selected type. Requires a gear item, a mod kit,
 * and a water bucket (which is returned as an empty bucket).
 */
public class ModKitRemovePaintRecipe extends ModKitRecipe {
    public static final ModKitRemovePaintRecipe INSTANCE = new ModKitRemovePaintRecipe();

    public ModKitRemovePaintRecipe() {
        super();
    }

    @Override
    public boolean isActionSupported(PartType partType) {
        return partType.canPaint();
    }

    private static boolean isWater(ItemStack stack) {
        return stack.is(Items.WATER_BUCKET);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.size() < 3) return false;

        ItemStack gearItem = ItemStack.EMPTY;
        PartType partType = PartTypes.NONE.get();
        boolean foundModKit = false;
        boolean foundWater = false;

        for (int i = 0; i < input.size(); ++i) {
            var stack = input.getItem(i);
            if (stack.isEmpty()) continue;

            if (!foundWater && isWater(stack)) {
                foundWater = true;
            } else if (!foundModKit && isModKit(stack)) {
                partType = ModKitItem.getSelectedType(stack);
                if (!isActionSupported(partType)) {
                    return false;
                }
                foundModKit = true;
            } else if (gearItem.isEmpty() && GearHelper.isGear(stack)) {
                gearItem = stack;
            } else {
                return false;
            }
        }

        if (!foundWater || !foundModKit || gearItem.isEmpty()) {
            return false;
        }

        // Only match if there is paint to remove from the selected part type
        for (var part : GearData.getConstruction(gearItem).parts().getPartsOfType(partType)) {
            if (PaintUtils.isPainted(part)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack gearItem = ItemStack.EMPTY;
        ItemStack modKit = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); ++i) {
            var stack = input.getItem(i);
            if (GearHelper.isGear(stack)) {
                gearItem = stack;
            } else if (isModKit(stack)) {
                modKit = stack;
            }
        }

        if (gearItem.isEmpty() || modKit.isEmpty()) {
            return ItemStack.EMPTY;
        }

        PartType partType = ModKitItem.getSelectedType(modKit);
        var newPartList = PartList.mutable();
        for (var part : GearData.getConstruction(gearItem).parts()) {
            if (part.getType().equals(partType)) {
                newPartList.add(PaintUtils.unpaint(part));
            } else {
                newPartList.add(part);
            }
        }

        // One item only: crafting consumes one from each slot, so copying a stack of arrows would duplicate them (#1009)
        var result = gearItem.copyWithCount(1);
        GearData.writeConstructionParts(result, newPartList);
        GearData.recalculateGearData(result, CommonHooks.getCraftingPlayer());
        return result;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SgRecipes.MOD_KIT_REMOVE_PAINT.get();
    }
}
