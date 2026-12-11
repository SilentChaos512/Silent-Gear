package net.silentchaos512.gear.gear.material;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.material.IMaterialCategory;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.material.TextureType;
import net.silentchaos512.gear.api.material.modifier.IMaterialModifier;
import net.silentchaos512.gear.api.material.modifier.IMaterialModifierType;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.property.ComputeContext;
import net.silentchaos512.gear.api.property.GearPropertyValue;
import net.silentchaos512.gear.api.traits.TraitInstance;
import net.silentchaos512.gear.api.util.DataResource;
import net.silentchaos512.gear.api.util.GearComponentInstance;
import net.silentchaos512.gear.api.util.PartGearKey;
import net.silentchaos512.gear.api.util.PropertyKey;
import net.silentchaos512.gear.gear.part.RepairContext;
import net.silentchaos512.gear.setup.SgDataComponents;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.setup.gear.MaterialModifiers;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.ItemHelper;
import net.silentchaos512.lib.util.Color;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Supplier;

public final class MaterialInstance implements GearComponentInstance<Material> {
    public static final Codec<MaterialInstance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    DataResource.MATERIAL_CODEC.fieldOf("material").forGetter(m -> m.material),
                    ItemStackTemplate.CODEC.optionalFieldOf("item").forGetter(m -> Optional.ofNullable(m.item)),
                    Codec.list(MaterialModifiers.CODEC).optionalFieldOf("modifiers", List.of()).forGetter(m -> m.modifiers)
            ).apply(instance, MaterialInstance::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, MaterialInstance> STREAM_CODEC = StreamCodec.composite(
            DataResource.MATERIAL_STREAM_CODEC, m -> m.material,
            ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), m -> Optional.ofNullable(m.item),
            MaterialModifiers.STREAM_CODEC.apply(ByteBufCodecs.list()), m -> m.modifiers,
            MaterialInstance::new
    );

    private static final Map<Identifier, MaterialInstance> QUICK_CACHE = new HashMap<>();

    private final DataResource<Material> material;
    @Nullable
    private final ItemStackTemplate item;
    private final List<IMaterialModifier> modifiers;

    private MaterialInstance(DataResource<Material> material) {
        this(material, null);
    }

    private MaterialInstance(DataResource<Material> material, @Nullable ItemStackTemplate craftingItem) {
        this(material, craftingItem, getMaterialModifiersFromItem(craftingItem));
    }

    private MaterialInstance(DataResource<Material> material, @Nullable ItemStackTemplate craftingItem, List<IMaterialModifier> modifiers) {
        this.material = material;
        this.item = craftingItem != null ? craftingItem.withCount(1) : null;
        this.modifiers = modifiers;
    }

    /**
     * @noinspection OptionalUsedAsFieldOrParameterType
     */
    private MaterialInstance(DataResource<Material> material, Optional<ItemStackTemplate> craftingItem, List<IMaterialModifier> modifiers) {
        this(material, craftingItem.orElse(null), modifiers);
    }

    public static MaterialInstance of(DataResource<Material> material) {
        return QUICK_CACHE.computeIfAbsent(material.getId(), id -> new MaterialInstance(material));
    }

    public static MaterialInstance of(Material material) {
        return of(DataResource.material(SgRegistries.MATERIAL.getKey(material)));
    }

    public static MaterialInstance of(DataResource<Material> material, @Nullable ItemInstance craftingItem) {
        return new MaterialInstance(material, ItemHelper.toTemplate(craftingItem));
    }

    public static MaterialInstance of(Material material, @Nullable ItemInstance craftingItem) {
        return of(DataResource.material(SgRegistries.MATERIAL.getKey(material)), ItemHelper.toTemplate(craftingItem));
    }

    @Nullable
    public static MaterialInstance from(ItemStack stack) {
        Material material = SgRegistries.MATERIAL.fromItem(stack);
        if (material != null && !stack.isEmpty()) {
            return of(material, ItemStackTemplate.fromNonEmptyStack(stack));
        }
        return null;
    }

    private static List<IMaterialModifier> getMaterialModifiersFromItem(@Nullable ItemInstance instance) {
        var list = new ArrayList<IMaterialModifier>();
        if (instance != null) {
            for (IMaterialModifierType<?> type : SgRegistries.MATERIAL_MODIFIER_TYPE) {
                type.readModifier(instance).ifPresent(list::add);
            }
        }
        return List.copyOf(list);
    }

    public Identifier getId() {
        return material.getId();
    }

    @Nonnull
    public Material get() {
        return material.get();
    }

    @Nullable
    public Material getNullable() {
        return material.getNullable();
    }

    public boolean isValid() {
        return material.isPresent();
    }

    public Collection<IMaterialModifier> getModifiers() {
        return this.modifiers;
    }

    @Nullable
    public <T extends IMaterialModifier> T getModifier(IMaterialModifierType<T> modifierType) {
        for (var modifier : getModifiers()) {
            if (modifier.getType() == modifierType) {
                //noinspection unchecked
                return (T) modifier;
            }
        }
        return null;
    }

    @Override
    public @Nullable ItemStackTemplate getItem() {
        return item;
    }

    @Override
    public @Nullable ItemStackTemplate getSalvageItem(PartType partType) {
        if (getItem() == null) {
            // Item is missing. Try to get an item associated with this part.
            var ingredient = this.getIngredient();
            if (ingredient.isPresent()) {
                return ItemHelper.getAnyMatchingItem(ingredient.get());
            } else {
                var partSubstitute = this.getPartSubstitute(partType);
                if (partSubstitute.isPresent()) {
                    return ItemHelper.getAnyMatchingItem(partSubstitute.get());
                }
            }
        }
        return GearComponentInstance.super.getSalvageItem(partType);
    }

    public Collection<IMaterialCategory> getCategories() {
        var mat = getNullable();
        return mat != null ? mat.getCategories(this) : Collections.emptySet();
    }

    public Optional<Ingredient> getIngredient() {
        var mat = getNullable();
        return mat != null ? mat.getIngredient() : Optional.empty();
    }

    public Optional<Ingredient> getPartSubstitute(PartType partType) {
        var mat = getNullable();
        return mat != null ? mat.getPartSubstitute(partType) : Optional.empty();
    }

    public boolean canRepair(ItemInstance gear) {
        if (!material.isPresent() || !material.get().isAllowedInPart(this, PartTypes.MAIN.get()) || !GearHelper.isGear(gear)) {
            return false;
        }

        var gearConstructionData = GearData.getConstruction(gear);
        var primaryPart = gearConstructionData.getPrimaryPart();
        if (primaryPart != null) {
            var partMaterial = primaryPart.getPrimaryMaterial();
            if (partMaterial != null) {
                return this.material.get().canRepair(partMaterial) && hasSameIngredients(this, partMaterial);
            }
        }

        return false;
    }

    /**
     * Compound and processed materials (alloys, crystals, sheets, ...) share one material ID whatever they were made
     * from, so a matching ID is not enough to repair with them (#977). Compare the materials they were made from as
     * well. Order (slot used) and grades or charges are ignored.
     */
    private static boolean hasSameIngredients(MaterialInstance a, MaterialInstance b) {
        return getIngredientKey(a).equals(getIngredientKey(b));
    }

    private static String getIngredientKey(MaterialInstance material) {
        StringBuilder key = new StringBuilder(material.getId().toString());
        var base = material.getItemData(SgDataComponents.MATERIAL_SINGLE);
        if (base != null) {
            key.append('(').append(getIngredientKey(base)).append(')');
        }
        var subMaterials = material.getItemData(SgDataComponents.MATERIAL_LIST);
        if (subMaterials != null && !subMaterials.isEmpty()) {
            key.append('[');
            key.append(String.join(",", subMaterials.stream()
                    .map(MaterialInstance::getIngredientKey)
                    .sorted()
                    .toList()));
            key.append(']');
        }
        return key.toString();
    }

    public int getRepairValue(ItemInstance instance) {
        return this.getRepairValue(instance, RepairContext.Type.QUICK);
    }

    public int getRepairValue(ItemInstance gear, RepairContext.Type type) {
        if (this.canRepair(gear)) {
            float durability = getProperty(PartTypes.MAIN.get(), GearHelper.getDurabilityProperty(gear));
            float repairValueMulti = 1 + getProperty(PartTypes.MAIN.get(), GearProperties.REPAIR_VALUE.get());
            float itemRepairModifier = GearHelper.getRepairModifier(gear);
            float typeBonus = 1f + type.getBonusEfficiency();
            return Math.round(durability * repairValueMulti * itemRepairModifier * typeBonus) + 1;
        }
        return 0;
    }

    public int getColor(GearType gearType, PartType partType) {
        var mat = getNullable();
        return mat != null ? mat.getColor(this, partType, gearType) : Color.VALUE_WHITE;
    }

    public int getColor(Supplier<GearType> gearType, Supplier<PartType> partType) {
        return getColor(gearType.get(), partType.get());
    }

    public TextureType getMainTextureType() {
        var mat = getNullable();
        return mat != null ? mat.getMainTextureType(this) : TextureType.LOW_CONTRAST;
    }

    @Override
    public Component getDisplayName(PartType partType, ItemStack gear) {
        var mat = getNullable();
        return mat != null ? mat.getDisplayName(this, partType) : Component.literal(getId().toString());
    }

    public Component getSimpleName() {
        var mat = getNullable();
        return mat != null ? mat.getSimpleName(this) : Component.literal(getId().toString());
    }

    @Override
    public int getNameColor(PartType partType, GearType gearType) {
        var mat = getNullable();
        return mat != null ? mat.getNameColor(this, partType, gearType) : Color.VALUE_WHITE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MaterialInstance that = (MaterialInstance) o;
        return this.getId().equals(that.getId()) &&
                ItemHelper.equals(item, that.item);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(new int[]{
                this.material.getId().hashCode(),
                ItemHelper.hashItemAndComponents(this.item)
        });
    }

    @Override
    public String toString() {
        return "MaterialInstance{" + this.material.getId() + "}";
    }

    public boolean hasAnyCategory(Collection<IMaterialCategory> others) {
        for (IMaterialCategory cat1 : this.getCategories()) {
            for (IMaterialCategory cat2 : others) {
                if (cat1.matches(cat2)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isSimple() {
        Material mat = getNullable();
        return mat != null && mat.isSimple();
    }

    @Override
    public <T, V extends GearPropertyValue<T>> T getProperty(PartType partType, PropertyKey<T, V> key) {
        Material material = getNullable();
        if (material != null) {
            return material.getProperty(this, partType, key);
        }
        return key.property().getDefaultValue();
    }

    public Set<PartType> getPartTypes() {
        Material material = getNullable();
        if (material != null) {
            return material.getPartTypes(this);
        }
        return Collections.emptySet();
    }

    @Override
    public <T, V extends GearPropertyValue<T>> Collection<V> getPropertyModifiers(PartType partType, PropertyKey<T, V> key) {
        Material material = getNullable();
        if (material == null) {
            return Collections.emptyList();
        }
        Collection<V> propertyModifiers = material.getPropertyModifiers(this, partType, key);
        for (var modifier : this.modifiers) {
            propertyModifiers = modifier.modifyProperties(this, partType, key, propertyModifiers);
        }
        return propertyModifiers;
    }

    @Override
    public Collection<TraitInstance> getTraits(PartGearKey key) {
        var property = GearProperties.TRAITS.get();
        var mods = getPropertyModifiers(key.partType(), PropertyKey.of(property, key.gearType()));
        return property.compute(ComputeContext.material(this, key.partType()), List.of(), false, key.gearType(), key.gearType(), mods);
    }

    public MutableComponent getDisplayNameWithModifiers(PartType partType, ItemStack gear) {
        MutableComponent name = getDisplayName(partType, gear).copy();
        for (IMaterialModifier modifier : getModifiers()) {
            name = modifier.modifyMaterialName(name);
        }
        return name;
    }

    public MutableComponent getSimpleNameWithModifiers() {
        MutableComponent name = getSimpleName().copy();
        for (IMaterialModifier modifier : getModifiers()) {
            name = modifier.modifyMaterialName(name);
        }
        return name;
    }

    public Component getDisplayNamePrefix(PartType partType) {
        var material = getNullable();
        return material != null ? material.getDisplayNamePrefix(partType) : Component.empty();
    }

    public boolean allowedInPart(PartType partType) {
        Material material = getNullable();
        return material != null && material.isAllowedInPart(this, partType);
    }

    public boolean isCraftingAllowed(PartType partType, GearType gearType) {
        Material material = getNullable();
        return material != null && material.isCraftingAllowed(this, partType, gearType);
    }

    public MaterialInstance onSalvage(PartType partType) {
        Material material = getNullable();
        return material != null ? material.onSalvage(this, partType) : this;
    }

    @Override
    public boolean is(DataResource<Material> material) {
        return this.material.equals(material);
    }

    public boolean parentIs(DataResource<Material> material) {
        @Nullable var parent = get().getParent();
        return parent != null && parent == material.getNullable();
    }
}
