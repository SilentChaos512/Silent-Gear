package net.silentchaos512.gear.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    @Accessor("lastHurt")
    float silentgear$getLastHurt();

    @Accessor("lastHurt")
    void silentgear$setLastHurt(float value);
}
