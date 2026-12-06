package net.silentchaos512.gear.client.renderer.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.gear.util.GearHelper;
import org.jspecify.annotations.Nullable;

/**
 * Whether gear is broken, the way Silent Gear decides it ({@link GearHelper#isBroken}). Vanilla's {@code broken}
 * property only checks durability, so it would also be true for gear that breaks permanently (like with the Red Card)
 * when it has one durability left.
 */
public record GearBrokenProperty() implements ConditionalItemModelProperty {
    public static final GearBrokenProperty INSTANCE = new GearBrokenProperty();
    public static final MapCodec<GearBrokenProperty> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        return GearHelper.isBroken(stack);
    }

    @Override
    public MapCodec<GearBrokenProperty> type() {
        return MAP_CODEC;
    }
}
