package net.silentchaos512.gear.event;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.silentchaos512.gear.core.component.GearDip;
import net.silentchaos512.gear.entity.projectile.GearThrownTrident;
import net.silentchaos512.gear.mixin.LivingEntityAccessor;
import net.silentchaos512.gear.setup.SgDataComponents;

import javax.annotation.Nullable;
import java.util.Objects;

/**
 * Applies the potions that gear is dipped in to the targets it hits. Every target hit uses up one of the dip's hits, so
 * a sweep attack that hits several mobs affects all of them (while the dip lasts) and uses a hit for each.
 */
@EventBusSubscriber
public final class DippingEvents {
    private DippingEvents() {}

    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        // Fully blocked hits don't count, but those that only remove absorption hearts do
        if (event.getInflictedDamage() <= 0 && event.getReduction(DamageContainer.Reduction.ABSORPTION) <= 0) return;

        ItemStack stack = getDippedItem(event.getSource());
        GearDip dip = GearDip.get(stack);
        if (dip == null) return;

        DamageSource source = event.getSource();
        // Weapons keep their dip in creative mode. Ammo doesn't, or piercing arrows would affect every target.
        boolean keepDip = source.getEntity() instanceof LivingEntity attacker && attacker.hasInfiniteMaterials() && !GearDip.isProjectile(stack);
        if (!keepDip) {
            GearDip.useHit(stack);
        }
        Entity effectSource = source.getEntity() != null ? source.getEntity() : source.getDirectEntity();
        dip.potion().forEachEffect(effect -> {
            // Instant damage from an earlier effect may have killed the target
            if (target.isDeadOrDying()) return;
            if (effect.getEffect().value().isInstantaneous()) {
                applyInstantEffect((ServerLevel) target.level(), target, effect, source.getEntity());
            } else {
                target.addEffect(effect, effectSource);
            }
        }, GearDip.DURATION_SCALE);
    }

    /**
     * Applies an instant effect, like Harming, as a part of the hit. Added normally, it would do its damage a tick
     * later, when the target only takes damage that is greater than the hit's. So dipped weapons that do more damage
     * than the potion would gain nothing from it.
     */
    private static void applyInstantEffect(ServerLevel level, LivingEntity target, MobEffectInstance effect, @Nullable Entity attacker) {
        if (!CommonHooks.canMobEffectBeApplied(target, effect, attacker)) return;

        var accessor = (LivingEntityAccessor) target;
        int cooldown = target.damageCooldownTime;
        float lastHurt = accessor.silentgear$getLastHurt();
        Vec3 movement = target.getDeltaMovement();

        target.damageCooldownTime = 0;
        // The attacker is the direct source too. Using the projectile would count this as another hit by it.
        effect.getEffect().value().applyInstantaneousEffect(level, attacker, attacker, target, effect.getAmplifier(), 1.0);

        // Later hits are resisted as if only the weapon had hit, and the target is not knocked back twice
        target.damageCooldownTime = cooldown;
        accessor.silentgear$setLastHurt(Math.max(lastHurt, accessor.silentgear$getLastHurt()));
        target.setDeltaMovement(movement);
    }

    /**
     * Finds the item whose dip a hit uses. This is the actual item, not a copy, so its dip can be used up.
     */
    private static ItemStack getDippedItem(DamageSource source) {
        if (source.getDirectEntity() instanceof AbstractArrow arrow) {
            ItemStack ammo = arrow.getPickupItemStackOrigin();
            if (arrow instanceof GearThrownTrident || GearDip.get(ammo) != null) {
                return ammo;
            }
            // Tipped arrows from vanilla or other mods. They already have a potion, so save the weapon's.
            if (ammo.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects()) {
                return ItemStack.EMPTY;
            }
            return findFiredWeapon(arrow.getOwner(), arrow.getWeaponItem());
        }

        // Entities also deal damage in ways that don't involve the item they hold, like thorns
        if (isMeleeAttack(source) && source.getDirectEntity() instanceof LivingEntity) {
            ItemStack weapon = source.getWeaponItem();
            if (weapon != null && !GearDip.isProjectile(weapon)) {
                return weapon;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isMeleeAttack(DamageSource source) {
        return source.is(DamageTypeTags.IS_PLAYER_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO);
    }

    /**
     * Projectiles only have a copy of the weapon that fired them, so finds the original in the shooter's hands or
     * inventory. If the weapon is gone or its dip was used up while the projectile was in the air, there is no effect.
     */
    private static ItemStack findFiredWeapon(@Nullable Entity shooter, @Nullable ItemStack firedFrom) {
        if (firedFrom == null || GearDip.get(firedFrom) == null || !(shooter instanceof LivingEntity living)) {
            return ItemStack.EMPTY;
        }
        if (isSameWeapon(living.getMainHandItem(), firedFrom)) return living.getMainHandItem();
        if (isSameWeapon(living.getOffhandItem(), firedFrom)) return living.getOffhandItem();
        if (living instanceof Player player) {
            for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
                ItemStack stack = player.getInventory().getItem(i);
                if (isSameWeapon(stack, firedFrom)) return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean isSameWeapon(ItemStack stack, ItemStack firedFrom) {
        // Damage and hits left may have changed since the shot
        GearDip dip = GearDip.get(stack);
        GearDip firedDip = GearDip.get(firedFrom);
        return dip != null && firedDip != null
                && ItemStack.isSameItem(stack, firedFrom)
                && dip.potion().equals(firedDip.potion())
                && Objects.equals(stack.get(SgDataComponents.GEAR_CONSTRUCTION), firedFrom.get(SgDataComponents.GEAR_CONSTRUCTION));
    }
}
