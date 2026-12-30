package net.silentchaos512.gear.entity.projectile;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.setup.SgEntities;
import net.silentchaos512.gear.util.ProjectileHelper;

import javax.annotation.Nullable;

/**
 * A dart shot from a blowgun. Darts may break when they hit something, less often if made of a durable material.
 * Those that don't break can be picked up again, even after hitting a mob.
 */
public class GearDartEntity extends GearArrowEntity {
    public GearDartEntity(EntityType<? extends GearDartEntity> entityType, Level level) {
        super(entityType, level);
    }

    public GearDartEntity(Level level, double x, double y, double z, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(SgEntities.DART.get(), level, x, y, z, pickupItemStack, firedFromWeapon);
    }

    public GearDartEntity(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(SgEntities.DART.get(), level, owner, pickupItemStack, firedFromWeapon);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(GearItemSets.DART.gearItem());
    }

    /**
     * Darts have no rod part. The whole needle is made from the main material.
     */
    @Override
    public int getRodColor() {
        return this.getTipColor();
    }

    /**
     * Called after a hit that dealt damage. The dart entity is always removed after this (unless it is piercing), so
     * drop the item if it survived.
     */
    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        ProjectileHelper.removeStuckArrow(this, target);
        if (this.level() instanceof ServerLevel level && this.getPierceLevel() <= 0 && !breaksOnImpact() && this.pickup == Pickup.ALLOWED) {
            this.spawnAtLocation(level, this.getPickupItem(), 0.1f);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        if (!this.level().isClientSide() && breaksOnImpact()) {
            this.discard();
        }
    }

    private boolean breaksOnImpact() {
        if (this.random.nextFloat() >= ProjectileHelper.getDartBreakChance(this.getPickupItemStackOrigin())) {
            return false;
        }
        this.playSound(SoundEvents.ITEM_BREAK.value(), 0.4f, 1.6f);
        return true;
    }
}
