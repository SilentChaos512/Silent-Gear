package net.silentchaos512.gear.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.silentchaos512.gear.util.GearHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer {
    // Scale the enchantment part of melee damage (Sharpness, Smite, etc.) by the weapon's enchantment damage scale.
    // Covers normal attacks, sweeps and spear stabs.
    @Inject(method = "getEnchantedDamage", at = @At("RETURN"), cancellable = true)
    private void silentgear$scaleEnchantedDamage(Entity entity, float damage, DamageSource damageSource, CallbackInfoReturnable<Float> cir) {
        var player = (ServerPlayer) (Object) this;
        float scaled = GearHelper.scaleEnchantedDamage(player.getWeaponItem(), damage, cir.getReturnValueF());
        if (scaled != cir.getReturnValueF()) {
            cir.setReturnValue(scaled);
        }
    }
}
