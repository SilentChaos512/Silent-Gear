package net.silentchaos512.gear.entity.projectile;

import net.silentchaos512.gear.util.ProjectileHelper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.setup.SgEntities;

import javax.annotation.Nullable;

public class SlingshotProjectile extends AbstractArrow implements ItemSupplier {
    // The ammo to draw. Clients don't know the pickup item, so it is sent separately
    private static final EntityDataAccessor<ItemStack> ID_ITEM = SynchedEntityData.defineId(SlingshotProjectile.class, EntityDataSerializers.ITEM_STACK);

    public SlingshotProjectile(LivingEntity pOwner, Level pLevel, ItemStack pPickupItemStack, @Nullable ItemStack firedWeapon) {
        super(SgEntities.SLINGSHOT_PROJECTILE.get(), pOwner, pLevel, pPickupItemStack, firedWeapon);
        this.entityData.set(ID_ITEM, pPickupItemStack.copyWithCount(1));
    }

    public SlingshotProjectile(EntityType<SlingshotProjectile> slingshotProjectileEntityType, Level level) {
        super(slingshotProjectileEntityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID_ITEM, ItemStack.EMPTY);
    }

    @Override
    protected void setPickupItemStack(ItemStack pickupItemStack) {
        super.setPickupItemStack(pickupItemStack);
        this.entityData.set(ID_ITEM, pickupItemStack.copyWithCount(1));
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        ProjectileHelper.removeStuckArrow(this, target);
    }

    @Override
    public void tick() {
        super.tick();
        if (isInGround()) {
            this.discard();
        }
    }

    @Override
    public ItemStack getItem() {
        return this.entityData.get(ID_ITEM);
    }
}
