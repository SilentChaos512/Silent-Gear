package net.silentchaos512.gear.item.blueprint.book;

import net.silentchaos512.lib.util.MathUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.item.ContainerItemHandler;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.client.KeyTracker;
import net.silentchaos512.gear.item.IContainerItem;
import net.silentchaos512.gear.item.ICycleItem;
import net.silentchaos512.gear.item.ItemWithSubItems;
import net.silentchaos512.gear.item.blueprint.AbstractBlueprintItem;
import net.silentchaos512.gear.item.blueprint.IBlueprint;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.TextUtil;
import net.silentchaos512.lib.util.Color;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BlueprintBookItem extends Item implements IBlueprint, IContainerItem, ICycleItem, ItemWithSubItems {
    public static final int INVENTORY_SIZE = 6 * 9;

    public BlueprintBookItem(Properties properties) {
        super(properties);
    }

    private static int clampSelectedSlot(int slot) {
        return MathUtils.clamp(slot, 0, INVENTORY_SIZE - 1);
    }

    public static int getSelectedSlot(ItemInstance book) {
        return clampSelectedSlot(book.getOrDefault(SgDataComponents.SELECTED_SLOT, 0));
    }

    public static void setSelectedSlot(ItemStack book, int slot) {
        book.set(SgDataComponents.SELECTED_SLOT, clampSelectedSlot(slot));
    }

    private ItemStack getSelectedItem(ItemInstance book) {
        if (book instanceof ItemStack stack) {
            return getInventory(stack).getStackInSlot(getSelectedSlot(book));
        }
        return ItemStack.EMPTY;
    }

    @Override
    public PartType getPartType(ItemInstance instance) {
        ItemStack selected = getSelectedItem(instance);
        if (!selected.isEmpty() && canStore(selected)) {
            return ((AbstractBlueprintItem) selected.getItem()).getPartType(selected);
        }
        return PartTypes.MISC_UPGRADE.get();
    }

    @Override
    public GearType getGearType(ItemInstance instance) {
        ItemStack selected = getSelectedItem(instance);
        if (!selected.isEmpty() && canStore(selected)) {
            return ((AbstractBlueprintItem) selected.getItem()).getGearType(selected);
        }
        return GearTypes.NONE.get();
    }

    @Override
    public int getInventorySize(ItemInstance instance) {
        return INVENTORY_SIZE;
    }

    @Override
    public boolean canStore(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof AbstractBlueprintItem && !((AbstractBlueprintItem) item).isSingleUse();
    }

    public static void openContainer(ServerPlayer playerIn, ItemStack stack) {
        playerIn.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return Component.translatable("container.silentgear.blueprint_book");
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
                return new BlueprintBookContainerMenu(id, inv, stack);
            }

            @Override
            public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
                ItemStack.STREAM_CODEC.encode(buffer, stack);
            }
        });
    }

    @Override
    public void onCycleKeyPress(ItemStack stack, ICycleItem.Direction direction) {
        int current = getSelectedSlot(stack);
        ContainerItemHandler inventory = getInventory(stack);
        for (int i = 1; i <= inventory.size(); ++i) {
            int index = current + (i * direction.scale);
            if (index < 0) index += inventory.size();
            if (index >= inventory.size()) index -= inventory.size();

            ItemStack inSlot = inventory.getStackInSlot(index);
            if (!inSlot.isEmpty()) {
                setSelectedSlot(stack, index);
                return;
            }
        }

        // No blueprints stored?
        if (getSelectedItem(stack).isEmpty()) {
            setSelectedSlot(stack, 0);
        }
    }

    @Override
    public InteractionResult use(Level worldIn, Player playerIn, InteractionHand handIn) {
        ItemStack stack = playerIn.getItemInHand(handIn);
        if (!worldIn.isClientSide()) {
            openContainer((ServerPlayer) playerIn, stack);
        }
        return InteractionResult.SUCCESS;
    }

    public ItemStack createdFullyLoadedBook() {
        ItemStack filled = new ItemStack(this);
        ContainerItemHandler inventory = this.getInventory(filled);
        List<Item> blueprints = new ArrayList<>(SgItems.getItems(item -> this.canStore(new ItemStack(item))));
        for (int i = 0; i < blueprints.size() && i < getInventorySize(filled); i++) {
            inventory.insertItem(i, new ItemStack(blueprints.get(i)));
        }
        filled.set(DataComponents.CUSTOM_NAME, TextUtil.translate("item", "blueprint_book.fully_loaded"));
        return filled;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        ItemStack selected = getSelectedItem(stack);
        if (!selected.isEmpty()) {
            tooltipAdder.accept(TextUtil.withColor(TextUtil.translate("item", "blueprint_book.selected"), Color.SKYBLUE)
                    .append(selected.getHoverName().copy().withStyle(ChatFormatting.GRAY)));
        }

        tooltipAdder.accept(TextUtil.translate("item", "blueprint_book.keyHint",
                TextUtil.withColor(TextUtil.keyBinding(KeyTracker.CYCLE_BACK), Color.AQUAMARINE),
                TextUtil.withColor(TextUtil.keyBinding(KeyTracker.CYCLE_NEXT), Color.AQUAMARINE)));
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        if (instance instanceof ItemStackTemplate itemStackTemplate) {
            return itemStackTemplate;
        }
        return ItemStackTemplate.fromNonEmptyStack((ItemStack) instance);
    }

    @Override
    public void addSubItems(CreativeModeTab.Output output) {
        output.accept(this);
        output.accept(createdFullyLoadedBook());
    }
}
