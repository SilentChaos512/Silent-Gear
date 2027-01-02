package net.silentchaos512.gear.entity.projectile;

import net.silentchaos512.gear.util.ProjectileHelper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.setup.SgEntities;

import javax.annotation.Nullable;

/**
 * A bullet shot from a slingshot. Bounces off blocks a couple of times, then disappears. Each bounce makes it slower,
 * and since damage depends on speed, weaker. Can't be picked up.
 */
public class GearBulletEntity extends GearArrowEntity implements ItemSupplier {
    public static final int MAX_BOUNCES = 2;
    public static final double BOUNCE_SPEED = 0.7;
    private static final String BOUNCES_KEY = "Bounces";

    // The bullet to draw. Clients don't know the pickup item, so it is sent separately
    private static final EntityDataAccessor<ItemStack> ID_ITEM = SynchedEntityData.defineId(GearBulletEntity.class, EntityDataSerializers.ITEM_STACK);

    private int bounces = 0;

    public GearBulletEntity(EntityType<? extends GearBulletEntity> entityType, Level level) {
        super(entityType, level);
    }

    public GearBulletEntity(Level level, double x, double y, double z, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(SgEntities.BULLET.get(), level, x, y, z, pickupItemStack, firedFromWeapon);
        this.entityData.set(ID_ITEM, pickupItemStack.copyWithCount(1));
    }

    public GearBulletEntity(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(SgEntities.BULLET.get(), level, owner, pickupItemStack, firedFromWeapon);
        this.entityData.set(ID_ITEM, pickupItemStack.copyWithCount(1));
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
    public ItemStack getItem() {
        return this.entityData.get(ID_ITEM);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(GearItemSets.BULLET.gearItem());
    }

    @Override
    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(BOUNCES_KEY, this.bounces);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.bounces = input.getIntOr(BOUNCES_KEY, 0);
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        ProjectileHelper.removeStuckArrow(this, target);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isInGround() && !this.level().isClientSide()) {
            this.discard();
        }
    }

    /**
     * Bullets that bounce back don't hit the shooter
     */
    @Override
    protected boolean canHitEntity(Entity entity) {
        return entity != this.getOwner() && super.canHitEntity(entity);
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        if (this.bounces >= MAX_BOUNCES || hitResult.isInside()) {
            super.onHitBlock(hitResult);
            return;
        }
        ++this.bounces;

        // Buttons, target blocks, etc. react to every bounce
        var state = this.level().getBlockState(hitResult.getBlockPos());
        state.onProjectileHit(this.level(), state, hitResult, this);

        Vec3 normal = hitResult.getDirection().getUnitVec3();
        Vec3 movement = this.getDeltaMovement();
        this.setDeltaMovement(movement.subtract(normal.scale(2 * movement.dot(normal))).scale(BOUNCE_SPEED));
        // Move out of the block, or the next tick would count as being stuck in it
        this.setPos(hitResult.getLocation().add(normal.scale(0.05)));
        this.playSound(this.getHitGroundSoundEvent(), 0.6f, 1.6f + this.random.nextFloat() * 0.2f);
    }
}
