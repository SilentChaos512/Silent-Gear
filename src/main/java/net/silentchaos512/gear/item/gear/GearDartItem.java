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
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.entity.projectile.GearDartEntity;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.ProjectileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * Blowgun ammo, made of a single material and no other parts. Not in the arrows tag, so bows can't shoot them.
 */
public class GearDartItem extends GearArrowItem {
    private static final Supplier<Collection<PartType>> REQUIRED_PARTS = Suppliers.memoize(() -> ImmutableList.of(
            PartTypes.MAIN.get()
    ));

    public GearDartItem(Supplier<GearType> gearType, Item.Properties properties) {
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

    @Override
    protected float getDurabilityPerItem() {
        return 16f;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        GearDartEntity dart = new GearDartEntity(level, shooter, ammo.copyWithCount(1), weapon);
        dart.setBaseDamage(getBaseDamage(ammo));
        return dart;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        GearDartEntity dart = new GearDartEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        dart.setBaseDamage(getBaseDamage(stack));
        dart.pickup = AbstractArrow.Pickup.ALLOWED;
        return dart;
    }

    private static double getBaseDamage(ItemStack dart) {
        return ProjectileHelper.DART_DAMAGE_MULTIPLIER * ProjectileHelper.getArrowBaseDamage(dart);
    }
}
