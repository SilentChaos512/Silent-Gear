package net.silentchaos512.gear.client.renderer.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.item.gear.GearBlowgunItem;
import org.jspecify.annotations.Nullable;

/**
 * Whether the item is a blowgun held to its owner's mouth, just after a shot
 */
public record BlowgunShootingProperty() implements ConditionalItemModelProperty {
    public static final BlowgunShootingProperty INSTANCE = new BlowgunShootingProperty();
    public static final MapCodec<BlowgunShootingProperty> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        if (owner == null || owner.getCurrentSwing() == null) {
            return false;
        }
        InteractionHand hand = displayContext.leftHand() == (owner.getMainArm() == HumanoidArm.LEFT)
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        return GearBlowgunItem.isShootAnimation(owner.getCurrentSwing(), hand);
    }

    @Override
    public MapCodec<BlowgunShootingProperty> type() {
        return MAP_CODEC;
    }
}
