package net.silentchaos512.gear.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.core.component.GearDip;
import net.silentchaos512.gear.crafting.recipe.DippingRecipe;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.lib.util.NameUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shows dipping in JEI. The real recipe has no fixed ingredients, so there is one example for each type of gear.
 */
class DippingExampleRecipe extends DippingRecipe {
    private static final int MAX_PROJECTILES = 8;

    private final ItemStack gear;

    private DippingExampleRecipe(ItemStack gear) {
        this.gear = gear;
    }

    static List<RecipeHolder<CraftingRecipe>> createAll() {
        List<RecipeHolder<CraftingRecipe>> list = new ArrayList<>();
        for (Item item : SgItems.getItems(item -> GearDip.canDip(new ItemStack(item)))) {
            list.add(new RecipeHolder<>(
                    ResourceKey.create(Registries.RECIPE, SilentGear.getId("jei/dipping/" + NameUtils.fromItem(item).getPath())),
                    new DippingExampleRecipe(createExampleGear((GearItem) item))
            ));
        }
        return list;
    }

    private static ItemStack createExampleGear(GearItem item) {
        List<PartInstance> parts = new ArrayList<>();
        for (PartType type : item.getRequiredParts()) {
            type.makeCompoundPart(item.getGearType(), Const.Materials.EXAMPLE).ifPresent(parts::add);
        }
        return item.construct(parts).copyWithCount(1);
    }

    static class Extension implements ICraftingCategoryExtension<DippingExampleRecipe> {
        @Override
        public List<SlotDisplay> getIngredients(RecipeHolder<DippingExampleRecipe> recipe) {
            ItemStack gear = recipe.value().gear;
            List<SlotDisplay> list = new ArrayList<>(Collections.nCopies(getGearCount(gear), new SlotDisplay.ItemSlotDisplay(gear.getItem())));
            list.add(new SlotDisplay.ItemSlotDisplay(Items.POTION));
            return list;
        }

        @Override
        public void setRecipe(RecipeHolder<DippingExampleRecipe> recipe, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
            ItemStack gear = recipe.value().gear;
            int gearCount = getGearCount(gear);

            // Each potion has a result at the same index
            List<ItemStack> potions = new ArrayList<>();
            List<ItemStack> results = new ArrayList<>();
            BuiltInRegistries.POTION.listElements().forEach(potion -> {
                PotionContents contents = new PotionContents(potion);
                if (contents.hasEffects()) {
                    ItemStack stack = new ItemStack(Items.POTION);
                    stack.set(DataComponents.POTION_CONTENTS, contents);
                    potions.add(stack);
                    ItemStack result = gear.copyWithCount(gearCount);
                    GearDip.set(result, new GearDip(contents, GearDip.getMaxHits(gear)));
                    results.add(result);
                }
            });

            List<List<ItemStack>> inputs = new ArrayList<>(Collections.nCopies(gearCount, List.of(gear)));
            // In the middle, if the grid is full
            int potionIndex = gearCount / 2 + gearCount % 2;
            inputs.add(potionIndex, potions);

            var output = craftingGridHelper.createAndSetOutputs(builder, results);
            int size = gearCount > 1 ? 3 : 2;
            var inputSlots = craftingGridHelper.createAndSetInputs(builder, inputs, size, size);
            builder.setShapeless();
            // Show the result of the visible potion
            builder.createFocusLink(inputSlots.get(craftingGridHelper.getCraftingIndex(potionIndex, size, size)), output);
        }

        private static int getGearCount(ItemStack gear) {
            return GearDip.isProjectile(gear) ? MAX_PROJECTILES : 1;
        }
    }
}
