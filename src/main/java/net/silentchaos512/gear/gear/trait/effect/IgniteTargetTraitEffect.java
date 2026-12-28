package net.silentchaos512.gear.gear.trait.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.silentchaos512.gear.api.traits.TraitActionContext;
import net.silentchaos512.gear.api.traits.TraitEffect;
import net.silentchaos512.gear.api.traits.TraitEffectType;
import net.silentchaos512.gear.setup.gear.TraitEffectTypes;

import java.util.Collection;
import java.util.List;

/**
 * Sets attacked entities on fire. Unlike the Fire Aspect and Flame enchantments, this works the same way on melee
 * weapons, ranged weapons, and projectiles.
 */
public class IgniteTargetTraitEffect extends TraitEffect {
    public static final MapCodec<IgniteTargetTraitEffect> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.FLOAT.fieldOf("seconds_per_level").forGetter(e -> e.secondsPerLevel)
            ).apply(instance, IgniteTargetTraitEffect::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, IgniteTargetTraitEffect> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, e -> e.secondsPerLevel,
            IgniteTargetTraitEffect::new
    );

    private final float secondsPerLevel;

    public IgniteTargetTraitEffect(float secondsPerLevel) {
        this.secondsPerLevel = secondsPerLevel;
    }

    @Override
    public TraitEffectType<?> type() {
        return TraitEffectTypes.IGNITE_TARGET.get();
    }

    @Override
    public float onAttackEntity(TraitActionContext context, LivingEntity target, float baseValue) {
        target.igniteForSeconds(this.secondsPerLevel * context.traitLevel());
        return super.onAttackEntity(context, target, baseValue);
    }

    @Override
    public Collection<String> getExtraWikiLines() {
        return List.of("  - Sets targets on fire for " + this.secondsPerLevel + " seconds per level");
    }
}
