package net.silentchaos512.gear.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

public abstract class SgContainerBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    protected final NonNullList<ItemStack> items;
    private final int inventorySize;
    private int[] allSlots = null;
    @Nullable private List<ItemStack> workInputs = null;

    protected SgContainerBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState, int inventorySize) {
        super(pType, pPos, pBlockState);
        this.inventorySize = inventorySize;
        this.items = createInternalItemList();
    }

    /**
     * This constructor is provided for cases where additional parameters in the block entity's constructor are required
     * to create the item handler. In such cases, {@link #createInternalItemList()} will not work.
     */
    protected SgContainerBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState, int inventorySize, Supplier<NonNullList<ItemStack>> itemListFactory) {
        super(pType, pPos, pBlockState);
        this.inventorySize = inventorySize;
        this.items = itemListFactory.get();
    }

    /**
     * Creates an item handler for the block entity's inventory. This is called in the default constructor. If you
     * require information from fields in your block entity, use the
     * {@link #SgContainerBlockEntity(BlockEntityType, BlockPos, BlockState, int, Supplier)} constructor instead.
     *
     * @return The newly created item handler, which is stored in {@link #items}
     */
    public abstract NonNullList<ItemStack> createInternalItemList();

    @Override
    public abstract boolean canPlaceItem(int slot, ItemStack stack);

    /**
     * Whether hoppers, pipes, and other automation can take items out of the slot. Players can still take items from
     * any slot their container menu allows.
     *
     * @param slot The slot index
     * @return True if automation may extract from the slot
     */
    public boolean canExtractItem(int slot) {
        return true;
    }

    /**
     * Returns an item handler to be used for capabilities. Automation can only insert where {@link #canPlaceItem}
     * allows and only extract where {@link #canExtractItem} allows (#976).
     *
     * @param side The side being accessed, or null if unknown
     * @return The item handler
     */
    public ResourceHandler<ItemResource> getItemHandler(@Nullable Direction side) {
        // The wrapper skips extraction checks for a null side, so always pass a side
        return new WorldlyContainerWrapper(this, side != null ? side : Direction.UP);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (this.allSlots == null || this.allSlots.length != getContainerSize()) {
            this.allSlots = IntStream.range(0, getContainerSize()).toArray();
        }
        return this.allSlots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return canExtractItem(slot);
    }

    /**
     * Checks whether the items in the given slots are different from the last time this was called. Stack sizes are
     * ignored, so topping up an input stack or taking items out of an output slot does not count as a change. Machines
     * use this to restart their work only when the items they are working on change (#969).
     * <p>
     * The first call after the block entity is created or loaded returns false, so saved progress is kept.
     *
     * @param slots The input slots to check
     * @return True if the items in the slots changed since the last call
     */
    protected boolean haveWorkInputsChanged(int... slots) {
        boolean changed = false;
        if (this.workInputs != null && this.workInputs.size() == slots.length) {
            for (int i = 0; i < slots.length; ++i) {
                if (!ItemStack.isSameItemSameComponents(this.workInputs.get(i), getItem(slots[i]))) {
                    changed = true;
                    break;
                }
            }
            if (!changed) {
                return false;
            }
        } else {
            changed = this.workInputs != null;
        }

        List<ItemStack> list = new ArrayList<>(slots.length);
        for (int slot : slots) {
            list.add(getItem(slot).copyWithCount(1));
        }
        this.workInputs = list;
        return changed;
    }

    @Deprecated
    @Override
    protected NonNullList<ItemStack> getItems() {
        NonNullList<ItemStack> result = NonNullList.withSize(this.items.size(), ItemStack.EMPTY);
        for (int i = 0; i < this.items.size(); ++i) {
            result.set(i, this.items.get(i));
        }
        return result;
    }

    @Deprecated
    @Override
    protected void setItems(NonNullList<ItemStack> pItems) {
        for (int i = 0; i < this.items.size() && i < pItems.size(); ++i) {
            this.items.set(i, pItems.get(i));
        }
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public ItemStack getItem(int pSlot) {
        return this.items.get(pSlot);
    }

    @Override
    public void setItem(int pSlot, ItemStack pStack) {
        ItemStack itemstack = this.items.get(pSlot);
        boolean itemsIdentical = !pStack.isEmpty() && ItemStack.isSameItemSameComponents(itemstack, pStack);
        this.items.set(pSlot, pStack);
        if (pStack.getCount() > this.getMaxStackSize()) {
            pStack.setCount(this.getMaxStackSize());
        }

        if (pSlot < getContainerSize() - 1 && !itemsIdentical) {
            this.setChanged();
        }
    }

    /**
     * Used by NeoForge's item handler wrappers (pipes, hoppers). The default implementation writes to
     * {@link #getItems()}, which returns a copy here, so inserted items would be lost.
     */
    @Override
    public void setItem(int slot, ItemStack stack, boolean insideTransaction) {
        if (!insideTransaction) {
            setItem(slot, stack);
            return;
        }
        this.items.set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
    }

    @Override
    public ItemStack removeItem(int pSlot, int pAmount) {
        if (pSlot >= 0 && pSlot < this.items.size() && !this.items.get(pSlot).isEmpty() && pAmount > 0) {
            var stackInSlot = this.items.get(pSlot);
            this.items.set(pSlot, stackInSlot.copyWithCount(stackInSlot.getCount() - pAmount));
            return stackInSlot.copyWithCount(pAmount);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int pSlot) {
        if (pSlot >= 0 && pSlot < this.items.size()) {
            ItemStack stack = this.items.get(pSlot);
            this.items.set(pSlot, ItemStack.EMPTY);
            return stack;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null) {
            if (this instanceof IDroppableInventory droppableInventory) {
                var itemsToDrop = droppableInventory.getItemsToDrop();
                Containers.dropContents(level, pos, itemsToDrop);
            } else {
                Containers.dropContents(level, pos, this);
            }
        }
    }
}
