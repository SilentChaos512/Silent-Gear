package net.silentchaos512.gear.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.silentchaos512.gear.core.component.ThrowableWeapon;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.SgEntities;
import net.silentchaos512.gear.setup.SgTags;
import net.silentchaos512.gear.util.ThrowingHelper;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * A weapon in flight, or stuck in the ground. Used for every item with the throwable component. See
 * {@link ThrowingHelper}.
 * <p>
 * The item in here is a copy of one that is still in the thrower's inventory, so it must never be given to a player or
 * dropped.
 */
public class ThrownWeapon extends AbstractArrow {
    private static final EntityDataAccessor<ItemStack> ID_ITEM = SynchedEntityData.defineId(ThrownWeapon.class, EntityDataSerializers.ITEM_STACK);

    private static final int DESPAWN_TICKS = 6000;
    private static final float GLASS_SLOWDOWN = 0.7f;
    private static final double PASS_THROUGH_STEP = 0.25;
    private static final double PASS_THROUGH_MAX_DISTANCE = 16;

    private float damage;
    private boolean dealtDamage;
    private int life;
    // Only used for rendering
    private float spin = 270f;
    private float oldSpin = 270f;

    public ThrownWeapon(EntityType<? extends ThrownWeapon> entityType, Level level) {
        super(entityType, level);
    }

    /**
     * @param weapon The weapon being thrown, which is copied
     * @param damage The damage to deal, before enchantments, headshots, and traits
     */
    public ThrownWeapon(Level level, LivingEntity thrower, ItemStack weapon, float damage) {
        super(SgEntities.THROWN_WEAPON.get(), thrower, level, weapon.copyWithCount(1), null);
        this.damage = damage;
        this.entityData.set(ID_ITEM, weapon.copyWithCount(1));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ID_ITEM, ItemStack.EMPTY);
    }

    /**
     * @return The thrown item, for rendering
     */
    public ItemStack getItem() {
        return this.entityData.get(ID_ITEM);
    }

    public float getSpin(float partialTick) {
        return Mth.lerp(partialTick, this.oldSpin, this.spin);
    }

    private ThrowableWeapon getThrowable() {
        return this.getItem().getOrDefault(SgDataComponents.THROWABLE.get(), ThrowableWeapon.DEFAULT);
    }

    @Override
    public void tick() {
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }
        this.oldSpin = this.spin;
        if (this.level().isClientSide() && !this.isInGround()) {
            this.spin += this.getThrowable().spin();
        }
        super.tick();
    }

    //region Hitting entities

    @Nullable
    @Override
    protected EntityHitResult findHitEntity(Vec3 startVec, Vec3 endVec) {
        return this.dealtDamage ? null : super.findHitEntity(startVec, endVec);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        @Nullable Entity owner = this.getOwner();
        DamageSource source = this.damageSources().trident(this, owner == null ? this : owner);
        boolean headshot = this.isHeadshot(target);
        float amount = headshot ? this.damage * this.getThrowable().headshotMultiplier() : this.damage;
        if (this.level() instanceof ServerLevel serverLevel) {
            amount = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), target, source, amount);
        }

        this.dealtDamage = true;
        if (target.hurtOrSimulate(source, amount)) {
            // Endermen teleport away from projectiles
            if (target.getType() == BuiltInRegistries.ENTITY_TYPE.get(Identifier.withDefaultNamespace("enderman")).orElseThrow().value()) {
                return;
            }

            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, target, source, this.getWeaponItem());
            }
            if (target instanceof LivingEntity livingTarget) {
                this.doKnockback(livingTarget, source);
                this.doPostHurtEffects(livingTarget);
            }
            if (headshot) {
                this.level().playSound(null, this, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.75f, 1f);
                if (owner instanceof Player player) {
                    player.crit(target);
                }
            }
        }

        // Drop to the ground
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
        this.playSound(SoundEvents.TRIDENT_HIT, 1f, 1f);
    }

    private boolean isHeadshot(Entity target) {
        if (!(target instanceof LivingEntity) || this.getThrowable().headshotMultiplier() == 1f) return false;

        // Where the flight path enters the target
        Vec3 motion = this.getDeltaMovement();
        double hitY = target.getBoundingBox()
                .clip(this.position().subtract(motion), this.position().add(motion))
                .map(Vec3::y)
                .orElse(this.getY());
        return hitY > target.getEyeY() - target.getBbHeight() / 7.0;
    }

    @Override
    public ItemStack getWeaponItem() {
        return this.getPickupItemStackOrigin();
    }

    //endregion

    //region Hitting blocks

    @Override
    protected void onHitBlock(BlockHitResult result) {
        BlockPos pos = result.getBlockPos();
        BlockState state = this.level().getBlockState(pos);
        if (state.is(SgTags.Blocks.THROWN_WEAPONS_PASS_THROUGH)) {
            this.passThroughBlocks();
            return;
        }
        if (state.is(SgTags.Blocks.THROWN_WEAPONS_BREAK) && !this.dealtDamage) {
            // Clients wait for the server to break the block, or to say that the weapon is stuck in it
            if (!(this.level() instanceof ServerLevel serverLevel)) return;

            if (this.mayInteract(serverLevel, pos) && this.mayBreak(serverLevel, pos)) {
                serverLevel.destroyBlock(pos, false, this);
                this.setDeltaMovement(this.getDeltaMovement().scale(GLASS_SLOWDOWN));
                this.needsSync = true;
                return;
            }
        }
        super.onHitBlock(result);
    }

    /**
     * Moves to the other side of the blocks. This has to be done all at once, because arrows lose their speed if they
     * start a tick inside a block. If the blocks go on for too long, the weapon gets stuck in them.
     */
    private void passThroughBlocks() {
        Vec3 step = this.getDeltaMovement().normalize().scale(PASS_THROUGH_STEP);
        if (step.equals(Vec3.ZERO)) return;

        Vec3 pos = this.position();
        for (double moved = 0; moved < PASS_THROUGH_MAX_DISTANCE; moved += PASS_THROUGH_STEP) {
            pos = pos.add(step);
            if (!this.level().getBlockState(BlockPos.containing(pos)).is(SgTags.Blocks.THROWN_WEAPONS_PASS_THROUGH)) break;
        }
        this.setPos(pos);
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    //endregion

    //region Picking up

    /**
     * Gives a throw back to the weapon this came from, if the player has it. This does not call super, which would give
     * the player the copy of the item.
     */
    @Override
    public void playerTouch(Player player) {
        if (this.level().isClientSide() || !(this.isInGround() || this.isNoPhysics()) || this.shakeTime > 0) return;

        if (this.pickup == Pickup.ALLOWED) {
            @Nullable UUID id = this.getPickupItemStackOrigin().get(SgDataComponents.THROWABLE_ID.get());
            if (id == null || !ThrowingHelper.returnThrow(player, id)) return;
        } else if (this.pickup != Pickup.CREATIVE_ONLY || !player.hasInfiniteMaterials()) {
            return;
        }
        player.take(this, 1);
        this.discard();
    }

    @Override
    protected boolean tryPickup(Player player) {
        return false;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return ItemStack.EMPTY;
    }

    //endregion

    @Override
    public void tickDespawn() {
        if (++this.life > DESPAWN_TICKS) {
            this.discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("ThrownDamage", this.damage);
        output.putBoolean("DealtDamage", this.dealtDamage);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.damage = input.getFloatOr("ThrownDamage", 0f);
        this.dealtDamage = input.getBooleanOr("DealtDamage", false);
        this.entityData.set(ID_ITEM, this.getPickupItemStackOrigin().copy());
    }
}
