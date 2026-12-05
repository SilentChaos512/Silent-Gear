package net.silentchaos512.gear.crafting.ingredient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.silentchaos512.gear.setup.SgIngredientTypes;

import java.util.stream.Stream;

public class OptionalTagIngredient implements ICustomIngredient {
    public static final MapCodec<OptionalTagIngredient> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.xmap(
                                    str -> {
                                        String trim = str.replace("#", "");
                                        Identifier location = Identifier.parse(trim);
                                        return TagKey.create(Registries.ITEM, location);
                                    },
                                    tag -> {
                                        return "#" + tag.location();
                                    }
                            )
                            .fieldOf("tag")
                            .forGetter(ing -> ing.tag)
            ).apply(instance, tag -> new OptionalTagIngredient(BuiltInRegistries.ITEM, tag))
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, OptionalTagIngredient> STREAM_CODEC = StreamCodec.composite(
            TagKey.streamCodec(Registries.ITEM), ing -> ing.tag,
            tag -> new OptionalTagIngredient(BuiltInRegistries.ITEM, tag)
    );

    private final HolderGetter<Item> itemGetter;
    private final TagKey<Item> tag;

    public OptionalTagIngredient(HolderGetter<Item> items, TagKey<Item> tag) {
        // Tags are looked up when needed, not here. Materials are decoded during a data reload, before the new tags
        // are applied, so a tag read now would be missing or out of date for as long as the material is loaded.
        this.itemGetter = items;
        this.tag = tag;
    }

    public static Ingredient create(HolderGetter<Item> items, TagKey<Item> tag) {
        return new OptionalTagIngredient(items, tag).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(this.tag);
    }

    @Override
    public Stream<Holder<Item>> items() {
        // The tag may not exist at all (no mod adds it), which is the point of this ingredient type
        try {
            return this.itemGetter.get(this.tag)
                    .map(HolderSet::stream)
                    .orElseGet(Stream::empty);
        } catch (IllegalStateException | UnsupportedOperationException ex) {
            // Tags are not bound yet
            return Stream.empty();
        }
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public IngredientType<?> getType() {
        return SgIngredientTypes.OPTIONAL_TAG.get();
    }
}
