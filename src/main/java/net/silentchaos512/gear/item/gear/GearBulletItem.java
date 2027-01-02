package net.silentchaos512.gear.item.gear;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.item.ISlingshotAmmo;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.entity.projectile.GearBulletEntity;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.ProjectileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * Slingshot ammo, made of a single material and no other parts. Not in the arrows tag, so bows can't shoot them.
 */
public class GearBulletItem extends GearArrowItem implements ISlingshotAmmo {
    private static final Supplier<Collection<PartType>> REQUIRED_PARTS = Suppliers.memoize(() -> ImmutableList.of(
            PartTypes.MAIN.get()
    ));

    public GearBulletItem(Supplier<GearType> gearType, Item.Properties properties) {
        super(gearType, properties);
    }

    @Override
    public Collection<PartType> getRequiredParts() {
        return REQUIRED_PARTS.get();
    }

    @Override
    public boolean supportsPart(ItemStack gear, PartInstance part) {
        return part.getType() == PartTypes.MAIN.get() && super.supportsPart(gear, part);
    }

    /**
     * Otherwise, one gold ingot would only make one bullet, but nine nuggets which do the same damage
     */
    @Override
    protected int getMinCraftedCount() {
        return 4;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        GearBulletEntity bullet = new GearBulletEntity(level, shooter, ammo.copyWithCount(1), weapon);
        bullet.setBaseDamage(ProjectileHelper.getBulletBaseDamage(ammo));
        return bullet;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        GearBulletEntity bullet = new GearBulletEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        bullet.setBaseDamage(ProjectileHelper.getBulletBaseDamage(stack));
        return bullet;
    }
}
