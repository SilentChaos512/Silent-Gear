package net.silentchaos512.gear.item.gear;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.core.BuiltinMaterials;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.ProjectileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Shoots darts as soon as it is used, then goes on a short cooldown. Only the tube (main part) is required. The
 * cooldown is the draw delay other ranged weapons have, so it depends on draw speed.
 */
public class GearBlowgunItem extends GearBowItem {
    private static final Supplier<Collection<PartType>> REQUIRED_PARTS = Suppliers.memoize(() -> ImmutableList.of(
            PartTypes.MAIN.get()
    ));

    private static final float BASE_COOLDOWN = 16f;
    private static final float SHOT_POWER = 2.5f;

    /**
     * Replaces the normal swing when shooting. The type has no movement of its own, the client raises the blowgun to
     * the player's mouth instead. Attacks still use the normal swing.
     */
    private static final SwingAnimation SHOOT_ANIMATION = new SwingAnimation(SwingAnimationType.NONE, 10);

    public GearBlowgunItem(Supplier<GearType> gearType, Item.Properties properties) {
        super(gearType, properties);
    }

    @Override
    public Collection<PartType> getRequiredParts() {
        return REQUIRED_PARTS.get();
    }

    @Override
    public boolean supportsPart(ItemStack gear, PartInstance part) {
        // Rods and cords work on other ranged weapons, but a blowgun has no place for them
        return part.getType() != PartTypes.ROD.get()
                && part.getType() != PartTypes.CORD.get()
                && super.supportsPart(gear, part);
    }

    @Override
    public float getBaseDrawDelay(ItemStack stack) {
        return BASE_COOLDOWN;
    }

    public int getCooldownTicks(ItemStack stack) {
        return Mth.ceil(getDrawDelay(stack));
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
        return stack -> stack.getItem() instanceof GearDartItem;
    }

    @Override
    public ItemStack getDefaultCreativeAmmo(@Nullable Player player, ItemStack weapon) {
        return GearItemSets.DART.constructBasicItem(BuiltinMaterials.FLINT);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (GearHelper.isBroken(stack)) {
            return InteractionResult.PASS;
        }
        ItemStack ammo = player.getProjectile(stack);
        if (ammo.isEmpty()) {
            return InteractionResult.FAIL;
        }

        // Before shooting, since the shot may break the blowgun and change its stats
        int cooldown = getCooldownTicks(stack);
        List<ItemStack> darts = draw(stack, ammo, player);
        if (darts.isEmpty()) {
            return InteractionResult.FAIL;
        }
        player.getCooldowns().addCooldown(stack, cooldown);
        if (level instanceof ServerLevel serverLevel) {
            this.shoot(serverLevel, player, hand, stack, darts, SHOT_POWER, 1f, false, null);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LLAMA_SPIT, SoundSource.PLAYERS,
                0.5f, 1.4f + level.getRandom().nextFloat() * 0.2f);
        player.awardStat(Stats.ITEM_USED.get(this));
        // Other players are told about the swing by the server. CONSUME prevents the normal swing.
        player.swing(hand, SHOOT_ANIMATION, false);
        return InteractionResult.CONSUME;
    }

    /**
     * Whether the swing is the animation for shooting a blowgun held in the given hand
     */
    public static boolean isShootAnimation(LivingEntity.@Nullable SwingDescription swing, InteractionHand hand) {
        return swing != null && swing.hand() == hand && swing.animation().equals(SHOOT_ANIMATION);
    }

    /**
     * There is nothing to charge or release
     */
    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        return false;
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        var projectile = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        if (projectile instanceof AbstractArrow arrow) {
            double damage = getArrowDamage(ammo) + ProjectileHelper.getWeaponDamageBonus(weapon);
            arrow.setBaseDamage(Math.max(0, ProjectileHelper.DART_DAMAGE_MULTIPLIER * damage));
        }
        return projectile;
    }
}
