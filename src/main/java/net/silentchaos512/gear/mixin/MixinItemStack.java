package net.silentchaos512.gear.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.silentchaos512.gear.util.ThrowingHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets items with the throwable component be charged like a trident. NeoForge has events for using items, but clients
 * also read these two from the item directly, for poses and other players' animations.
 */
@Mixin(ItemStack.class)
public abstract class MixinItemStack {
    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void silentgear$getThrowableUseDuration(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (entity instanceof Player && ThrowingHelper.isThrowable((ItemStack) (Object) this)) {
            cir.setReturnValue(ThrowingHelper.USE_DURATION);
        }
    }

    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void silentgear$getThrowableUseAnimation(CallbackInfoReturnable<ItemUseAnimation> cir) {
        if (ThrowingHelper.isThrowable((ItemStack) (Object) this)) {
            cir.setReturnValue(ItemUseAnimation.TRIDENT);
        }
    }
}
