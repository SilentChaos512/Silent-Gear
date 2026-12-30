package net.silentchaos512.gear.item.gear;

import net.silentchaos512.gear.util.ProjectileHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.item.ISlingshotAmmo;
import net.silentchaos512.gear.item.SlingshotAmmoItem;
import net.silentchaos512.gear.setup.SgItems;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class GearSlingshotItem extends GearBowItem {
    public GearSlingshotItem(Supplier<GearType> gearType, Item.Properties properties) {
        super(gearType, properties);
    }

    /**
     * Infinity only works with vanilla arrows, which this can't shoot
     */
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.INFINITY) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return stack -> stack.getItem() instanceof ISlingshotAmmo;
    }

    @Override
    protected Projectile createProjectile(Level pLevel, LivingEntity pShooter, ItemStack pWeapon, ItemStack pAmmo, boolean pIsCrit) {
        SlingshotAmmoItem item = pAmmo.getItem() instanceof SlingshotAmmoItem slingshotAmmoItem ? slingshotAmmoItem : SgItems.PEBBLE.get();
        AbstractArrow projectile = item.createArrow(pLevel, pAmmo, pShooter, pWeapon);
        if (pIsCrit) {
            projectile.setCritArrow(true);
            projectile.setBaseDamage(Math.max(0, getArrowDamage(pAmmo) + ProjectileHelper.getWeaponDamageBonus(pWeapon)));
        }

        return customArrow(projectile, pAmmo, pWeapon);
    }
}
