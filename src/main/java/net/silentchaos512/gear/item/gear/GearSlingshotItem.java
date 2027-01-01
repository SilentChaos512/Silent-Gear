package net.silentchaos512.gear.item.gear;

import net.minecraft.world.item.ArrowItem;
import net.silentchaos512.gear.util.ProjectileHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.item.ISlingshotAmmo;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.setup.SgItems;
import net.silentchaos512.gear.setup.SgRegistries;
import org.jetbrains.annotations.Nullable;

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
        return GearSlingshotItem::isAmmo;
    }

    /**
     * The default is a vanilla arrow
     */
    @Override
    public ItemStack getDefaultCreativeAmmo(@Nullable Player player, ItemStack weapon) {
        return new ItemStack(SgItems.PEBBLE.get());
    }

    /**
     * @return True for bullets, pebbles, and nuggets of any metal that is a material
     */
    public static boolean isAmmo(ItemStack stack) {
        return stack.getItem() instanceof ISlingshotAmmo || SgRegistries.MATERIAL.fromNugget(stack) != null;
    }

    /**
     * Nuggets do as much damage as an arrow with a head of the same material, but never less than a pebble
     */
    @Override
    public double getArrowDamage(ItemStack ammo) {
        if (ammo.getItem() instanceof GearBulletItem) {
            return ProjectileHelper.getBulletBaseDamage(ammo);
        }
        Material material = SgRegistries.MATERIAL.fromNugget(ammo);
        return material != null ? ProjectileHelper.getNuggetBaseDamage(material) : super.getArrowDamage(ammo);
    }

    /**
     * Unlike bows, fully drawn slingshots don't do critical hits. They draw faster, so they would do more damage over
     * time than bows.
     */
    @Override
    protected Projectile createProjectile(Level pLevel, LivingEntity pShooter, ItemStack pWeapon, ItemStack pAmmo, boolean pIsCrit) {
        // Nuggets and ammo from other mods use the same projectile as pebbles
        ArrowItem item = pAmmo.getItem() instanceof ArrowItem arrowItem ? arrowItem : SgItems.PEBBLE.get();
        AbstractArrow projectile = item.createArrow(pLevel, pAmmo, pShooter, pWeapon);
        projectile.setBaseDamage(Math.max(0, getArrowDamage(pAmmo) + ProjectileHelper.getWeaponDamageBonus(pWeapon)));

        return customArrow(projectile, pAmmo, pWeapon);
    }
}
