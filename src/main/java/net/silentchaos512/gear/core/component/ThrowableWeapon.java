package net.silentchaos512.gear.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Lets a damageable item be thrown a number of times without leaving the player's inventory. Each throw is spent until
 * the player picks up the projectile, or the item is repaired. Works on any item with durability, not just gear. Every
 * field is optional, so {@code minecraft:iron_axe[silentgear:throwable={}]} is a complete throwing axe.
 *
 * @param maxThrows          How many throws can be spent at once
 * @param chargeTime         Ticks to charge a throw to full damage and speed. Divided by draw speed for gear
 * @param speed              Speed of a fully charged throw, in blocks per tick. Multiplied by projectile speed for gear
 * @param inaccuracy         Random spread, where 1 matches bows and tridents. Divided by projectile accuracy for gear
 * @param damageMultiplier   Multiplies the item's damage when thrown
 * @param damageBonus        Damage added after the multiplier
 * @param headshotMultiplier Multiplies damage when hitting a target in the head. 1 turns off headshots
 * @param durabilityCost     Durability used by each throw
 * @param spin               Degrees the projectile turns each tick while flying
 */
public record ThrowableWeapon(
        int maxThrows,
        int chargeTime,
        float speed,
        float inaccuracy,
        float damageMultiplier,
        float damageBonus,
        float headshotMultiplier,
        int durabilityCost,
        float spin
) {
    public static final ThrowableWeapon DEFAULT = new ThrowableWeapon(4, 14, 2f, 1f, 1f, 0f, 2f, 3, 45f);

    public static final Codec<ThrowableWeapon> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 64).optionalFieldOf("max_throws", DEFAULT.maxThrows).forGetter(ThrowableWeapon::maxThrows),
            Codec.intRange(1, 1200).optionalFieldOf("charge_time", DEFAULT.chargeTime).forGetter(ThrowableWeapon::chargeTime),
            Codec.floatRange(0.1f, 4f).optionalFieldOf("speed", DEFAULT.speed).forGetter(ThrowableWeapon::speed),
            Codec.floatRange(0f, 100f).optionalFieldOf("inaccuracy", DEFAULT.inaccuracy).forGetter(ThrowableWeapon::inaccuracy),
            Codec.floatRange(0f, 1000f).optionalFieldOf("damage_multiplier", DEFAULT.damageMultiplier).forGetter(ThrowableWeapon::damageMultiplier),
            Codec.floatRange(-1000f, 1000f).optionalFieldOf("damage_bonus", DEFAULT.damageBonus).forGetter(ThrowableWeapon::damageBonus),
            Codec.floatRange(0f, 100f).optionalFieldOf("headshot_multiplier", DEFAULT.headshotMultiplier).forGetter(ThrowableWeapon::headshotMultiplier),
            Codec.intRange(0, 10000).optionalFieldOf("durability_cost", DEFAULT.durabilityCost).forGetter(ThrowableWeapon::durabilityCost),
            Codec.floatRange(-180f, 180f).optionalFieldOf("spin", DEFAULT.spin).forGetter(ThrowableWeapon::spin)
    ).apply(instance, ThrowableWeapon::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ThrowableWeapon> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);
}
