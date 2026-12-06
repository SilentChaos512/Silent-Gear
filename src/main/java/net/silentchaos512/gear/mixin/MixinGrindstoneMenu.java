package net.silentchaos512.gear.mixin;

import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.api.item.GearItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public class MixinGrindstoneMenu {
    @Inject(at = @At("HEAD"), method = "mergeItems(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", cancellable = true)
    private void mergeItems(ItemStack inputItem, ItemStack additionalItem, CallbackInfoReturnable<ItemStack> callback) {
        // Merging would mix durability between gear with different parts and overwrite its max damage. Gear items are
        // still repairable, so other mods' repair items (such as ProjectE's Talisman of Repair) work on them (#870).
        if (inputItem.getItem() instanceof GearItem) {
            callback.setReturnValue(ItemStack.EMPTY);
        }
    }
}
