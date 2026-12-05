package net.silentchaos512.gear.block.salvager;

import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.silentchaos512.gear.Config;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.block.SgContainerBlockEntity;
import net.silentchaos512.gear.crafting.recipe.salvage.SalvagingRecipe;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.SgBlockEntities;
import net.silentchaos512.gear.setup.SgRecipes;
import net.silentchaos512.lib.util.MathUtils;
import net.silentchaos512.lib.util.TimeUtils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.IntStream;

public class SalvagerBlockEntity extends SgContainerBlockEntity {
    static final int BASE_WORK_TIME = TimeUtils.ticksFromSeconds(SilentGear.isDevBuild() ? 2 : 10);
    private static final int INPUT_SLOT = 0;
    private static final int[] SLOTS_INPUT = {INPUT_SLOT};
    private static final int[] SLOTS_OUTPUT = IntStream.rangeClosed(1, 18).toArray();
    private static final int[] SLOTS_ALL = IntStream.rangeClosed(0, 18).toArray();
    public static final int INVENTORY_SIZE = SLOTS_INPUT.length + SLOTS_OUTPUT.length;

    private final RecipeManager.CachedCheck<SingleRecipeInput, SalvagingRecipe> quickCheck;

    int progress = 0;

    private final ContainerData fields = new ContainerData() {
        @Override
        public int get(int index) {
            return progress;
        }

        @Override
        public void set(int index, int value) {
            progress = value;
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public SalvagerBlockEntity(BlockPos pos, BlockState state) {
        super(SgBlockEntities.SALVAGER.get(), pos, state, INVENTORY_SIZE);
        this.quickCheck = RecipeManager.createCheck(SgRecipes.SALVAGING_TYPE.get());
    }

    @Override
    public ItemStackHandler createItemHandler() {
        return new ItemStackHandler(INVENTORY_SIZE) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot == INPUT_SLOT && !stack.isEmpty();
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (slot == INPUT_SLOT) return ItemStack.EMPTY;
                return super.extractItem(slot, amount, simulate);
            }
        };
    }

    @Nullable
    private SalvagingRecipe getRecipe(ItemStack input) {
        if (level == null || input.isEmpty()) return null;
        var holder = quickCheck.getRecipeFor(new SingleRecipeInput(getInputItem()), level).orElse(null);
        if (holder != null) {
            return holder.value();
        }
        return null;
    }

    public ItemStack getInputItem() {
        return this.items.getStackInSlot(INPUT_SLOT);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SalvagerBlockEntity blockEntity) {
        if (blockEntity.haveWorkInputsChanged(INPUT_SLOT)) {
            blockEntity.progress = 0;
        }

        ItemStack input = blockEntity.getItem(INPUT_SLOT);
        SalvagingRecipe recipe = blockEntity.getRecipe(input);
        if (recipe != null) {
            if (blockEntity.progress < BASE_WORK_TIME) {
                ++blockEntity.progress;
            }

            // Wait until every possible result fits, so nothing is lost when the output is nearly full
            if (blockEntity.progress >= BASE_WORK_TIME && blockEntity.canFitInOutput(recipe.getPossibleResults(blockEntity))) {
                for (ItemStack stack : blockEntity.getSalvagedPartsWithChance(recipe, input)) {
                    blockEntity.insertIntoOutput(stack);
                }

                blockEntity.progress = 0;
                input.shrink(1);
                if (input.isEmpty()) {
                    blockEntity.setItem(INPUT_SLOT, ItemStack.EMPTY);
                }
                blockEntity.setChanged();
            }
        } else {
            blockEntity.progress = 0;
        }
    }

    private Collection<ItemStack> getSalvagedPartsWithChance(SalvagingRecipe recipe, ItemStack stack) {
        double lossRate = getLossRate(stack);
        SilentGear.LOGGER.debug("Loss rate for '{}': {}", stack, lossRate);
        ImmutableList.Builder<ItemStack> builder = ImmutableList.builder();

        for (ItemStack part : recipe.getPossibleResults(this)) {
            ItemStack copy = part.copy();
            int count = copy.getCount();
            PartInstance partData = PartInstance.from(part);
            double partLossRate = partData != null && partData.isValid()
                    ? partData.get().getSalvageLossRate(partData, stack, lossRate)
                    : lossRate;

            for (int i = 0; i < count; ++i) {
                if (MathUtils.tryPercentage(SilentGear.RANDOM, partLossRate)) {
                    copy.shrink(1);
                }
            }

            if (!copy.isEmpty()) {
                builder.add(copy);
            }
        }
        return builder.build();
    }

    private static double getLossRate(ItemStack stack) {
        int maxDamage = stack.getMaxDamage();
        double min = Config.Common.salvagerMinLossRate.get();
        if (maxDamage == 0) {
            return min;
        }
        double ratio = (double) stack.getDamageValue() / maxDamage;
        return min + ratio * (Config.Common.salvagerMaxLossRate.get() - min);
    }

    private boolean canFitInOutput(Collection<ItemStack> results) {
        List<ItemStack> outputs = new ArrayList<>(SLOTS_OUTPUT.length);
        for (int slot : SLOTS_OUTPUT) {
            outputs.add(getItem(slot).copy());
        }
        for (ItemStack result : results) {
            ItemStack remainder = mergeIntoStacks(outputs, result);
            if (!remainder.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Adds the stack to the output slots, stacking it with matching items before using empty slots (#612). Callers
     * must check {@link #canFitInOutput(Collection)} first.
     */
    private void insertIntoOutput(ItemStack stack) {
        List<ItemStack> outputs = new ArrayList<>(SLOTS_OUTPUT.length);
        for (int slot : SLOTS_OUTPUT) {
            outputs.add(getItem(slot).copy());
        }
        ItemStack remainder = mergeIntoStacks(outputs, stack);
        for (int i = 0; i < SLOTS_OUTPUT.length; ++i) {
            setItem(SLOTS_OUTPUT[i], outputs.get(i));
        }
        if (!remainder.isEmpty()) {
            SilentGear.LOGGER.warn("Item lost in salvager: {}", remainder);
        }
    }

    /**
     * Merges the stack into the list, first onto matching stacks, then into empty entries.
     *
     * @return Whatever did not fit
     */
    private static ItemStack mergeIntoStacks(List<ItemStack> stacks, ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (ItemStack existing : stacks) {
            if (remaining.isEmpty()) break;
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)) {
                int toAdd = Math.min(remaining.getCount(), existing.getMaxStackSize() - existing.getCount());
                if (toAdd > 0) {
                    existing.grow(toAdd);
                    remaining.shrink(toAdd);
                }
            }
        }
        for (int i = 0; i < stacks.size() && !remaining.isEmpty(); ++i) {
            if (stacks.get(i).isEmpty()) {
                int toAdd = Math.min(remaining.getCount(), remaining.getMaxStackSize());
                stacks.set(i, remaining.split(toAdd));
            }
        }
        return remaining;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        CompoundTag tags = super.getUpdateTag(provider);
        tags.putInt("Progress", this.progress);
        return tags;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (stack.isEmpty() || isOutputSlot(index)) {
            return false;
        }

        ItemStack current = getItem(index);
        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(stack, current)) {
            return false;
        }

        return isInputSlot(index) || super.canPlaceItem(index, stack);
    }

    private static boolean isInputSlot(int index) {
        for (int k : SLOTS_INPUT) {
            if (index == k) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOutputSlot(int index) {
        for (int k : SLOTS_OUTPUT) {
            if (index == k) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.silentgear.salvager");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory playerInventory) {
        return new SalvagerContainer(id, playerInventory, this, fields);
    }

}
