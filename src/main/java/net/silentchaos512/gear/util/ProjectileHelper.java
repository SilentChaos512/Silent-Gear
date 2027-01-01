package net.silentchaos512.gear.util;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.LivingEntity;
import net.silentchaos512.gear.item.gear.GearBulletItem;
import net.silentchaos512.gear.item.gear.GearSlingshotItem;
import net.silentchaos512.gear.api.item.ISlingshotAmmo;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.util.PropertyKey;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.setup.gear.GearProperties;

import javax.annotation.Nullable;

/**
 * Damage, speed, and accuracy of projectiles fired from or made of Silent Gear items.
 * <p>
 * A hit does (arrow speed &times; damage) damage, like vanilla. Projectile speed stats change how fast an arrow
 * flies, and the damage of each hit is divided by the same multiplier, so they only change range and trajectory, not
 * damage. Damage comes only from ranged damage stats and enchantments like Power.
 */
@EventBusSubscriber
public final class ProjectileHelper {
    private static final String SPEED_MULTIPLIER_KEY = "silentgear.ProjectileSpeedMultiplier";

    /**
     * Base damage of a vanilla arrow. An arrow head with 1 ranged damage (flint) matches it.
     */
    public static final float VANILLA_ARROW_DAMAGE = 2f;
    /**
     * How much each point of an arrow's ranged damage above 1 adds to its base damage.
     */
    public static final float ARROW_DAMAGE_WEIGHT = 0.75f;
    /**
     * How much each point of a bow's or crossbow's ranged damage above 1 adds to the base damage of arrows it fires.
     */
    public static final float WEAPON_DAMAGE_WEIGHT = 0.4f;
    /**
     * Base damage of darts, relative to arrows with the same stats. Blowguns shoot without being drawn first.
     */
    public static final float DART_DAMAGE_MULTIPLIER = 0.6f;

    private ProjectileHelper() {}

    /**
     * @param arrow A Silent Gear arrow item
     * @return The base damage of the arrow, before the weapon it is fired from is considered
     */
    public static double getArrowBaseDamage(ItemStack arrow) {
        return getArrowBaseDamage(GearData.getProperties(arrow).getNumber(GearProperties.RANGED_DAMAGE));
    }

    /**
     * @param bullet A Silent Gear slingshot bullet item
     * @return The base damage of the bullet, before the slingshot is considered. The same as a nugget's
     */
    public static double getBulletBaseDamage(ItemStack bullet) {
        return Math.max(VANILLA_ARROW_DAMAGE, getArrowBaseDamage(bullet));
    }

    private static double getArrowBaseDamage(float rangedDamage) {
        return Math.max(0.5, VANILLA_ARROW_DAMAGE + ARROW_DAMAGE_WEIGHT * (rangedDamage - 1));
    }

    /**
     * @param material The material of a nugget shot from a slingshot
     * @return The base damage of the nugget, before the slingshot is considered. Never less than a pebble's, which is
     * the same as a vanilla arrow's
     */
    public static double getNuggetBaseDamage(Material material) {
        float rangedDamage = MaterialInstance.of(material).getProperty(PartTypes.MAIN, PropertyKey.of(GearProperties.RANGED_DAMAGE, GearTypes.PROJECTILE));
        return Math.max(VANILLA_ARROW_DAMAGE, getArrowBaseDamage(rangedDamage));
    }

    /**
     * @param weapon A Silent Gear bow or crossbow
     * @return Base damage the weapon adds to (or removes from) arrows it fires
     */
    public static double getWeaponDamageBonus(ItemStack weapon) {
        float rangedDamage = GearData.getProperties(weapon).getNumber(GearProperties.RANGED_DAMAGE);
        return WEAPON_DAMAGE_WEIGHT * (rangedDamage - 1);
    }

    /**
     * @param dart A Silent Gear dart item
     * @return The chance, from 0 to 1, that the dart breaks when it hits something. Lower for durable materials
     */
    public static float getDartBreakChance(ItemStack dart) {
        float durability = GearData.getProperties(dart).getNumber(GearProperties.DURABILITY);
        return 100f / (100f + Math.max(0f, durability));
    }

    /**
     * @param stack A Silent Gear weapon or arrow, or any other item (which has no multiplier)
     * @return The projectile speed multiplier of the item
     */
    public static float getSpeedMultiplier(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !GearHelper.isGear(stack)) return 1f;
        float speed = GearData.getProperties(stack).getNumber(GearProperties.PROJECTILE_SPEED);
        return speed > 0 ? speed : 1f;
    }

    /**
     * @param stack       A Silent Gear weapon or arrow, or any other item (which does not change accuracy)
     * @param inaccuracy  The inaccuracy the projectile would be fired with
     * @return The inaccuracy, divided by the item's projectile accuracy
     */
    public static float getInaccuracy(@Nullable ItemStack stack, float inaccuracy) {
        if (stack == null || stack.isEmpty() || !GearHelper.isGear(stack)) return inaccuracy;
        float accuracy = GearData.getProperties(stack).getNumber(GearProperties.PROJECTILE_ACCURACY);
        return accuracy > 0 ? inaccuracy / accuracy : inaccuracy;
    }

    /**
     * Records a speed multiplier about to be applied to a projectile, so that {@link #onLivingIncomingDamage} can
     * remove its effect on damage. Multipliers from the weapon and the arrow multiply together.
     */
    public static void recordSpeedMultiplier(Projectile projectile, float speedMultiplier) {
        if (speedMultiplier > 0 && speedMultiplier != 1f) {
            CompoundTag data = projectile.getPersistentData();
            data.putFloat(SPEED_MULTIPLIER_KEY, getSpeedMultiplierOf(projectile) * speedMultiplier);
        }
    }

    /**
     * @return The speed multipliers recorded for the projectile, or 1 if there are none
     */
    public static float getSpeedMultiplierOf(Entity projectile) {
        float value = projectile.getPersistentData().getFloatOr(SPEED_MULTIPLIER_KEY, 1f);
        return value > 0 ? value : 1f;
    }

    /**
     * Arrows that hit a mob add to the vanilla arrows drawn sticking out of it. Call this from {@code
     * doPostHurtEffects} for projectiles that don't look like arrows, to undo that.
     */
    public static void removeStuckArrow(AbstractArrow projectile, LivingEntity target) {
        if (!projectile.level().isClientSide() && projectile.getPierceLevel() <= 0 && target.getArrowCount() > 0) {
            target.setArrowCount(target.getArrowCount() - 1);
        }
    }

    /**
     * Slingshots use up bullets first, then pebbles, then nuggets, so that players don't shoot valuable nuggets they
     * are only carrying. Ammo in either hand still comes before all others.
     */
    @SubscribeEvent
    public static void onGetProjectile(LivingGetProjectileEvent event) {
        ItemStack ammo = event.getProjectileItemStack();
        if (!(event.getProjectileWeaponItemStack().getItem() instanceof GearSlingshotItem)
                || !(event.getEntity() instanceof Player player)
                || ammo.isEmpty()
                || ammo == player.getOffhandItem()
                || ammo == player.getMainHandItem()) {
            return;
        }
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); ++i) {
            ItemStack stack = inventory.getItem(i);
            if (getSlingshotAmmoPriority(stack) > getSlingshotAmmoPriority(ammo)) {
                ammo = stack;
            }
        }
        event.setProjectileItemStack(ammo);
    }

    private static int getSlingshotAmmoPriority(ItemStack stack) {
        if (stack.getItem() instanceof GearBulletItem) return 2;
        if (stack.getItem() instanceof ISlingshotAmmo) return 1;
        // Nuggets, or not ammo at all
        return 0;
    }

    /**
     * Arrow damage scales with speed, so divides the damage of projectiles made faster (or slower) by Silent Gear
     * stats by the same multiplier. Done on hit rather than to base damage, so that bonuses added on hit (Power,
     * critical hits, other mods) don't scale with speed either. Runs before other handlers, like traits.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof Projectile) {
            float speedMultiplier = getSpeedMultiplierOf(direct);
            if (speedMultiplier != 1f) {
                event.setAmount(event.getAmount() / speedMultiplier);
            }
        }
    }
}
