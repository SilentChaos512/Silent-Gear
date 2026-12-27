package net.silentchaos512.gear.client;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.client.util.GearColorUtils;
import net.silentchaos512.gear.client.util.LayerColorCache;
import net.silentchaos512.gear.item.CompoundPartItem;
import net.silentchaos512.gear.item.IColoredMaterialItem;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.setup.gear.PartTypes;

public final class ColorHandlers {
    private ColorHandlers() {
    }

    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        ItemColors itemColors = event.getItemColors();
        if (itemColors == null) {
            SilentGear.LOGGER.error("ItemColors is null?", new IllegalStateException("wat?"));
            return;
        }

        // Tools, armor, shields, etc.
        BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof GearItem)
                .map(item -> (GearItem) item)
                .forEach(item -> register(event, item.getItemColors(), item));

        // Gear parts
        BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof CompoundPartItem)
                .map(item -> (CompoundPartItem) item)
                .forEach(item -> register(event, item::getColor, item));

        // Compound/custom materials
        SgItems.getItems(item -> item instanceof IColoredMaterialItem).forEach(item -> {
            IColoredMaterialItem coloredMaterialItem = (IColoredMaterialItem) item;
            register(event, coloredMaterialItem::getColor, item);
        });

        event.register((stack, tintIndex) -> {
            if (tintIndex == 0) {
                return stack.getOrDefault(SgDataComponents.PAINT_COLOR, -1);
            }
            return -1;
        }, SgItems.PAINT);
    }

    private static void register(RegisterColorHandlersEvent.Item event, ItemColor colors, ItemLike item) {
        LayerColorCache cache = new LayerColorCache(colors::getColor);
        event.register(cache::getColor, item);
    }

    /**
     * Standard colors for shields
     *
     * @param stack     The item
     * @param tintIndex The tint index
     * @return The color of the layer
     */
    public static int getShieldColor(ItemStack stack, int tintIndex) {
        return switch (tintIndex) {
            case 0 -> GearColorUtils.getBlendedColorForPartInGear(stack, PartTypes.ROD.get());
            case 1 -> GearColorUtils.getBlendedColorForPartInGear(stack, PartTypes.MAIN.get());
            default -> 0xFFFFFFFF;
        };
    }
}
