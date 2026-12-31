package net.silentchaos512.gear.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.core.component.ThrowableWeapon;
import net.silentchaos512.gear.entity.projectile.ThrownWeapon;
import net.silentchaos512.gear.item.gear.GearTridentItem;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.gear.GearProperties;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Throwing for any item with the {@link SgDataComponents#THROWABLE} component. Nothing here needs the item to be gear,
 * but gear also uses its ranged weapon and projectile properties.
 * <p>
 * The item never leaves the player. A throw adds to {@link SgDataComponents#THROWS_USED} and sends out a
 * {@link ThrownWeapon} with a copy of the item, which is only for damage and looks. Picking the projectile up gives a
 * throw back to the item with the same {@link SgDataComponents#THROWABLE_ID}, and never gives an item.
 */
public final class ThrowingHelper {
    /**
     * Longest time a throw can be held. Same as bows and tridents.
     */
    public static final int USE_DURATION = 72000;
    /**
     * Letting go sooner than this does not throw, so that a quick click doesn't waste a throw.
     */
    public static final int MIN_CHARGE_TICKS = 4;
    /**
     * Clients lose track of projectiles that are faster than this.
     */
    private static final float MAX_SPEED = 4f;

    private ThrowingHelper() {}

    /**
     * @param stack The item
     * @return The item's throwing settings, or null if it can't be thrown. Only single items with durability can be
     */
    @Nullable
    public static ThrowableWeapon getThrowable(ItemStack stack) {
        ThrowableWeapon throwable = stack.get(SgDataComponents.THROWABLE.get());
        if (throwable == null || stack.getCount() != 1 || stack.getMaxDamage() <= 0) return null;
        return throwable;
    }

    public static boolean isThrowable(ItemStack stack) {
        return getThrowable(stack) != null;
    }

    public static int getThrowsLeft(ItemStack stack) {
        ThrowableWeapon throwable = getThrowable(stack);
        if (throwable == null) return 0;
        return Math.clamp(throwable.maxThrows() - getThrowsUsed(stack), 0, throwable.maxThrows());
    }

    private static int getThrowsUsed(ItemStack stack) {
        return stack.getOrDefault(SgDataComponents.THROWS_USED.get(), 0);
    }

    public static boolean canThrow(ItemStack stack, Player player) {
        if (!isThrowable(stack) || player.isSpectator() || player.getCooldowns().isOnCooldown(stack)) return false;
        // Gear that is broken still exists. Other items are gone once they break.
        if (GearHelper.isGear(stack) && GearHelper.isBroken(stack)) return false;
        return player.hasInfiniteMaterials() || getThrowsLeft(stack) > 0;
    }

    /**
     * Gives throws back to the item, up to its maximum.
     */
    public static void restoreThrows(ItemStack stack, int amount) {
        int used = getThrowsUsed(stack);
        if (used <= 0 || amount <= 0) return;

        if (amount >= used) {
            stack.remove(SgDataComponents.THROWS_USED.get());
        } else {
            stack.set(SgDataComponents.THROWS_USED.get(), used - amount);
        }
    }

    /**
     * Gives one throw back to the item that a projectile was thrown from, if the player has it.
     *
     * @param id The projectile's {@link SgDataComponents#THROWABLE_ID}
     * @return True if the player has the item, even if all of its throws were already restored by repairs
     */
    public static boolean returnThrow(Player player, UUID id) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            ItemStack stack = inventory.getItem(i);
            if (id.equals(stack.get(SgDataComponents.THROWABLE_ID.get()))) {
                restoreThrows(stack, 1);
                return true;
            }
        }
        return false;
    }

    /**
     * @return Ticks needed for a fully charged throw
     */
    public static float getChargeTime(ItemStack stack, ThrowableWeapon throwable) {
        float drawSpeed = GearHelper.isGear(stack) ? GearData.getProperties(stack).getNumber(GearProperties.DRAW_SPEED) : 1f;
        return throwable.chargeTime() / (drawSpeed > 0f ? drawSpeed : 1f);
    }

    /**
     * @return Damage of a fully charged throw, before enchantments, headshots, and traits
     */
    public static float getThrownDamage(ItemStack stack, ThrowableWeapon throwable) {
        // Gear made for throwing has ranged damage. Other gear works like items that aren't gear
        boolean hasRangedDamage = GearHelper.isGear(stack) && GearData.getProperties(stack).getNumber(GearProperties.RANGED_DAMAGE) > 0f;
        float damage = hasRangedDamage
                ? GearTridentItem.getProjectileAttackDamage(stack)
                : (float) stack.getAttributeModifiers().compute(Attributes.ATTACK_DAMAGE, 1.0, EquipmentSlot.MAINHAND);
        return Math.max(0f, damage * throwable.damageMultiplier() + throwable.damageBonus());
    }

    /**
     * Throws the item, if it can be thrown and was charged for long enough.
     *
     * @param chargeTicks How long the throw was charged
     * @return The projectile, or null if nothing was thrown
     */
    @Nullable
    public static ThrownWeapon throwWeapon(ServerLevel level, Player player, InteractionHand hand, ItemStack stack, int chargeTicks) {
        ThrowableWeapon throwable = getThrowable(stack);
        if (throwable == null || chargeTicks < MIN_CHARGE_TICKS || !canThrow(stack, player)) return null;

        boolean spendThrow = !player.hasInfiniteMaterials();
        if (spendThrow && !stack.has(SgDataComponents.THROWABLE_ID.get())) {
            stack.set(SgDataComponents.THROWABLE_ID.get(), UUID.randomUUID());
        }

        float charge = Math.min(1f, chargeTicks / getChargeTime(stack, throwable));
        var projectile = new ThrownWeapon(level, player, stack, getThrownDamage(stack, throwable) * charge);
        projectile.pickup = spendThrow ? AbstractArrow.Pickup.ALLOWED : AbstractArrow.Pickup.CREATIVE_ONLY;
        float speed = Math.min(MAX_SPEED, throwable.speed() * ProjectileHelper.getSpeedMultiplier(stack)) * charge;
        float inaccuracy = ProjectileHelper.getInaccuracy(stack, throwable.inaccuracy());
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, speed, inaccuracy);
        level.addFreshEntity(projectile);
        level.playSound(null, projectile, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1f, 1.2f);
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

        if (spendThrow) {
            stack.set(SgDataComponents.THROWS_USED.get(), getThrowsUsed(stack) + 1);
            // Last, since this can break the item
            stack.hurtAndBreak(throwable.durabilityCost(), player, hand);
        }
        return projectile;
    }
}
