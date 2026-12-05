package net.silentchaos512.gear.client.renderer.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.api.item.GearRangedWeapon;
import net.silentchaos512.gear.item.gear.GearCrossbowItem;
import org.jspecify.annotations.Nullable;

/**
 * How far a gear bow, slingshot, or crossbow has been drawn, from 0 to 1 (or more when held longer). Like vanilla's
 * {@code use_duration} and {@code crossbow/pull} properties, but follows the item's own draw delay or charge time, so
 * the animation matches when the shot is actually ready.
 */
public record GearPullProperty() implements RangeSelectItemModelProperty {
    public static final GearPullProperty INSTANCE = new GearPullProperty();
    public static final MapCodec<GearPullProperty> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        LivingEntity entity = owner == null ? null : owner.asLivingEntity();
        if (entity == null || entity.getUseItem() != stack) {
            return 0f;
        }

        int timeHeld = UseDuration.useDuration(stack, entity);
        if (stack.getItem() instanceof GearCrossbowItem) {
            if (CrossbowItem.isCharged(stack)) {
                return 0f;
            }
            return (float) timeHeld / GearCrossbowItem.getChargeTime(stack, entity);
        }
        if (stack.getItem() instanceof GearRangedWeapon weapon) {
            return timeHeld / weapon.getDrawDelay(stack);
        }
        return 0f;
    }

    @Override
    public MapCodec<GearPullProperty> type() {
        return MAP_CODEC;
    }
}
