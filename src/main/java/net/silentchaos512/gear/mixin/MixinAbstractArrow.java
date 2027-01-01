package net.silentchaos512.gear.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.util.GearHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractArrow.class)
public abstract class MixinAbstractArrow {
    // Scale the enchantment part of projectile damage (Power) by the enchantment damage scale of the weapon that fired it
    @WrapOperation(
            method = "onHitEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDamage(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F")
    )
    private float silentgear$scaleEnchantedDamage(ServerLevel level, ItemStack weapon, Entity victim, DamageSource source, float damage, Operation<Float> original) {
        return GearHelper.scaleEnchantedDamage(weapon, damage, original.call(level, weapon, victim, source, damage));
    }

    // Burning targets (Flame) take damage over time, so scale how long they burn
    @ModifyArg(
            method = "onHitEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;igniteForSeconds(F)V")
    )
    private float silentgear$scaleBurnTime(float seconds) {
        ItemStack weapon = ((AbstractArrow) (Object) this).getWeaponItem();
        return weapon != null ? GearHelper.scaleEnchantedDamage(weapon, 0f, seconds) : seconds;
    }
}
