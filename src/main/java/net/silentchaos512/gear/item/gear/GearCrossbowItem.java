package net.silentchaos512.gear.item.gear;

import net.silentchaos512.lib.util.MathUtils;
import net.silentchaos512.gear.util.ProjectileHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.api.item.GearRangedWeapon;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.client.util.GearClientHelper;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class GearCrossbowItem extends CrossbowItem implements GearRangedWeapon {
    private static final int MIN_CHARGE_TIME = 5;
    private static final int MAX_CHARGE_TIME = 50;

    private final Supplier<GearType> gearType;

    public GearCrossbowItem(Supplier<GearType> gearType, Item.Properties properties) {
        super(properties);
        this.gearType = gearType;
    }

    @Override
    public GearType getGearType() {
        return this.gearType.get();
    }

    @Override
    protected Projectile createProjectile(Level pLevel, LivingEntity pShooter, ItemStack pWeapon, ItemStack pAmmo, boolean pIsCrit) {
        var projectile = super.createProjectile(pLevel, pShooter, pWeapon, pAmmo, pIsCrit);
        if (projectile instanceof AbstractArrow arrow) {
            arrow.setBaseDamage(Math.max(0, getArrowDamage(pAmmo) + ProjectileHelper.getWeaponDamageBonus(pWeapon)));
        }
        return projectile;
    }

    /**
     * Applies the crossbow's projectile speed and accuracy (#1012, #1013). Speed does not change damage.
     */
    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float power, float uncertainty, float angle, @Nullable LivingEntity target) {
        if (projectile instanceof AbstractArrow arrow) {
            ItemStack weapon = arrow.getWeaponItem();
            float speed = ProjectileHelper.getSpeedMultiplier(weapon);
            ProjectileHelper.recordSpeedMultiplier(arrow, speed);
            super.shootProjectile(shooter, projectile, index, power * speed, ProjectileHelper.getInaccuracy(weapon, uncertainty), angle, target);
        } else {
            super.shootProjectile(shooter, projectile, index, power, uncertainty, angle, target);
        }
    }

    //region Crossbow stuff

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (GearHelper.isBroken(itemstack)) {
            return InteractionResult.PASS;
        }
        return super.use(level, player, hand);
    }

    /**
     * The time to load this crossbow: vanilla's charge duration (which includes Quick Charge), divided by the
     * crossbow's draw speed (#358). Use this instead of {@link CrossbowItem#getChargeDuration}, which is static and
     * can't be overridden.
     */
    public static int getChargeTime(ItemStack stack, LivingEntity entity) {
        int vanilla = CrossbowItem.getChargeDuration(stack, entity);
        float drawSpeed = GearData.getProperties(stack).getNumber(GearProperties.DRAW_SPEED);
        if (drawSpeed <= 0) {
            return vanilla;
        }
        return MathUtils.clamp(Math.round(vanilla / drawSpeed), Math.min(vanilla, MIN_CHARGE_TIME), MAX_CHARGE_TIME);
    }

    /**
     * Converts the time this crossbow has been held to the time vanilla expects, since vanilla uses its own charge
     * duration to decide when the crossbow is loaded.
     */
    private int toVanillaRemainingTime(ItemStack stack, LivingEntity entity, int remainingTime) {
        int useDuration = getUseDuration(stack, entity);
        int timeHeld = useDuration - remainingTime;
        int vanillaTimeHeld = Math.round(timeHeld * (float) CrossbowItem.getChargeDuration(stack, entity) / getChargeTime(stack, entity));
        return useDuration - vanillaTimeHeld;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int ticksRemaining) {
        super.onUseTick(level, entity, stack, toVanillaRemainingTime(stack, entity, ticksRemaining));
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        return super.releaseUsing(stack, level, entity, toVanillaRemainingTime(stack, entity, remainingTime));
    }

    //endregion

    //region Standard tool overrides

    @Override
    public void setDamage(ItemStack stack, int damage) {
        GearHelper.setDamage(stack, damage, super::setDamage);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return GearData.getProperties(stack).getNumberInt(GearProperties.DURABILITY);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<ItemStack> onBroken) {
        return GearHelper.damageItem(stack, amount, entity, onBroken);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return GearClientHelper.hasEffect(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        GearHelper.inventoryTick(stack, level, entity, slot);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return GearClientHelper.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return GearHelper.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return GearHelper.getBarColor(stack);
    }

    //endregion
}
