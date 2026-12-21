package net.silentchaos512.gear.core.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearTypes;

public record GearTypeRef(ResourceKey<GearType> gearType) {
    public static final Codec<GearTypeRef> CODEC =
            ResourceKey.codec(SgRegistries.GEAR_TYPE_KEY)
                    .xmap(GearTypeRef::new, GearTypeRef::gearType);

    public static final StreamCodec<ByteBuf, GearTypeRef> STREAM_CODEC =
            ResourceKey.streamCodec(SgRegistries.GEAR_TYPE_KEY)
                    .map(GearTypeRef::new, GearTypeRef::gearType);

    public static GearTypeRef of(GearType gearType) {
        var key = SgRegistries.GEAR_TYPE.getResourceKey(gearType)
                .orElseThrow(() -> new IllegalArgumentException("Unregistered gear type: " + gearType));
        return new GearTypeRef(key);
    }

    public GearType resolve() {
        return resolveOrElse(GearTypes.NONE.get());
    }

    public GearType resolveOrElse(GearType defaultType) {
        return SgRegistries.GEAR_TYPE
                .get(this.gearType)
                .map(Holder.Reference::value)
                .orElseGet(() -> defaultType);
    }
}
