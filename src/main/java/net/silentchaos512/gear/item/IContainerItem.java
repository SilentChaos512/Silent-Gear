package net.silentchaos512.gear.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nonnull;

public interface IContainerItem {
    int getInventorySize(ItemStack stack);

    boolean canStore(ItemStack stack);

    default IItemHandler getInventory(ItemStack stack) {
        ItemStackHandler stackHandler = new ItemStackHandler(getInventorySize(stack)) {
            @Override
            public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
                return canStore(stack);
            }
        };
        CompoundTag nbt = stack.getTagElement("Inventory");
        if (nbt != null) {
            // Reading must not change the stack. Storage mods lose track of items which change by themselves.
            CompoundTag copy = nbt.copy();
            // Allow older blueprint books to update to new size
            copy.remove("Size");
            stackHandler.deserializeNBT(copy);
        }
        return stackHandler;
    }

    default void saveInventory(ItemStack stack, IItemHandler itemHandler) {
        if (itemHandler instanceof ItemStackHandler) {
            CompoundTag nbt = ((ItemStackHandler) itemHandler).serializeNBT();
            // Ignored when reading
            nbt.remove("Size");
            stack.getOrCreateTag().put("Inventory", nbt);
        }
    }

    default int getInventoryRows(ItemStack stack) {
        return getInventorySize(stack) / 9;
    }
}
