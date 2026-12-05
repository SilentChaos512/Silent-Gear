package net.silentchaos512.gear.item.gear;

import net.silentchaos512.gear.util.ProjectileHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.item.GearRangedWeapon;
import net.silentchaos512.gear.client.util.GearClientHelper;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class GearCrossbowItem extends CrossbowItem implements GearRangedWeapon {
    private static final int MIN_CHARGE_TIME = 5;
    private static final int MAX_CHARGE_TIME = 50;

    private boolean startSoundPlayed = false;
    private boolean midLoadSoundPlayed = false;

    private final Supplier<GearType> gearType;

    public GearCrossbowItem(Supplier<GearType> gearType) {
        super(GearHelper.getBaseItemProperties());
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
            arrow.setBaseDamage(Math.max(0, arrow.getBaseDamage() + ProjectileHelper.getWeaponDamageBonus(pWeapon)));
        }
        return projectile;
    }

    /**
     * Applies the crossbow's projectile speed and accuracy (#1012, #1013). Speed does not change damage.
     */
    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, @Nullable LivingEntity target) {
        if (projectile instanceof AbstractArrow arrow) {
            ItemStack weapon = arrow.getWeaponItem();
            float speed = ProjectileHelper.getSpeedMultiplier(weapon);
            ProjectileHelper.recordSpeedMultiplier(arrow, speed);
            super.shootProjectile(shooter, projectile, index, velocity * speed, ProjectileHelper.getInaccuracy(weapon, inaccuracy), angle, target);
        } else {
            super.shootProjectile(shooter, projectile, index, velocity, inaccuracy, angle, target);
        }
    }

    //region Crossbow stuff

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (GearHelper.isBroken(itemstack)) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemstack);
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
        return Mth.clamp(Math.round(vanilla / drawSpeed), Math.min(vanilla, MIN_CHARGE_TIME), MAX_CHARGE_TIME);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return getChargeTime(stack, entity) + 3;
    }

    /**
     * Vanilla decides whether the crossbow is loaded from its own charge duration. Scales the charge time so this
     * crossbow is loaded after {@link #getChargeTime} instead.
     */
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        // Vanilla works out the charge from getUseDuration, which is overridden here
        int useDuration = getUseDuration(stack, entity);
        int charge = useDuration - timeLeft;
        int vanillaCharge = Math.round(charge * (float) CrossbowItem.getChargeDuration(stack, entity) / getChargeTime(stack, entity));
        super.releaseUsing(stack, level, entity, useDuration - vanillaCharge);
    }

    //endregion

    //region Standard tool overrides

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, tooltipContext, tooltip, flagIn);
        GearClientHelper.addInformation(stack, tooltipContext, tooltip, flagIn);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        var builder = ItemAttributeModifiers.builder();
        GearHelper.addAttributeModifiers(stack, builder, false);
        return builder.build();
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return GearHelper.getIsRepairable(toRepair, repair);
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return GearHelper.getEnchantmentValue(stack);
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        GearHelper.setDamage(stack, damage, super::setDamage);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return GearData.getProperties(stack).getNumberInt(GearProperties.DURABILITY);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        return GearHelper.damageItem(stack, amount, entity, onBroken);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return GearClientHelper.hasEffect(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        GearHelper.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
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
