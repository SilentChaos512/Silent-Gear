package net.silentchaos512.gear.gear.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.property.GearPropertyMap;

import java.util.Map;

/**
 * Properties to add to a material that another mod or data pack defines, without overriding the material's file.
 *
 * @param target     The ID of the material to add to
 * @param priority   Additions with a higher priority are applied later. Ties are applied in order of ID.
 * @param replace    If true, properties the material already has are replaced. Otherwise, trait lists are combined and
 *                   other properties are kept as they are.
 * @param properties The properties to add, in the same format as in a material
 */
public record MaterialAddition(
        Identifier target,
        int priority,
        boolean replace,
        Map<PartType, GearPropertyMap> properties
) {
    public static final Codec<MaterialAddition> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Identifier.CODEC.fieldOf("target").forGetter(MaterialAddition::target),
                    Codec.INT.optionalFieldOf("priority", 0).forGetter(MaterialAddition::priority),
                    Codec.BOOL.optionalFieldOf("replace", false).forGetter(MaterialAddition::replace),
                    Codec.unboundedMap(PartType.CODEC, GearPropertyMap.CODEC).fieldOf("properties").forGetter(MaterialAddition::properties)
            ).apply(instance, MaterialAddition::new)
    );
}
