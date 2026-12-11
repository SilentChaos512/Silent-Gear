package net.silentchaos512.gear.loot.function;

import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.silentchaos512.gear.api.item.GearItem;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.util.GearData;

import java.util.List;
import java.util.Optional;

public final class SetPartsFunction extends LootItemConditionalFunction {
    public static final MapCodec<SetPartsFunction> CODEC = RecordCodecBuilder.mapCodec(
            instance -> commonFields(instance)
                    .and(
                            Codec.list(PartInstance.CODEC).fieldOf("parts").forGetter(f -> f.parts)
                    )
                    .apply(instance, SetPartsFunction::new)
    );

    private final List<PartInstance> parts;

    private SetPartsFunction(Optional<Holder<LootItemCondition>> condition, List<PartInstance> parts) {
        super(condition);
        this.parts = parts;
    }

    @Override
    protected void validateCustom(ValidationContext context) {
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        if (!(stack.getItem() instanceof GearItem)) return stack;
        ItemStack result = stack.copy();
        GearData.writeConstructionParts(result, this.parts);
        GearData.recalculateGearData(result, null);
        parts.forEach(p -> p.onAddToGear(result));
        return result;
    }

    public static LootItemConditionalFunction.Builder<?> builder(List<PartInstance> parts) {
        return simpleBuilder(conditions -> new SetPartsFunction(conditions, parts));
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }
}
