package net.silentchaos512.gear.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.silentchaos512.gear.api.item.GearItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RepairItemRecipe.class)
public class MixinRepairItemRecipe {
    @Inject(at = @At("HEAD"), method = "canCombine(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z", cancellable = true)
    private static void canCombine(ItemStack stack1, ItemStack stack2, CallbackInfoReturnable<Boolean> callback) {
        // The crafting grid repair recipe builds a new stack, which would throw away the gear's parts. Gear items are
        // still repairable, so other mods' repair items (such as ProjectE's Talisman of Repair) work on them (#870).
        if (stack1.getItem() instanceof GearItem || stack2.getItem() instanceof GearItem) {
            callback.setReturnValue(false);
        }
    }
}
