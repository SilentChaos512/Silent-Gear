package net.silentchaos512.gear.api.item;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.property.GearProperty;
import net.silentchaos512.gear.api.property.GearPropertyGroup;
import net.silentchaos512.gear.api.property.NumberProperty;
import net.silentchaos512.gear.core.component.GearPropertiesData;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import net.silentchaos512.gear.util.CodecUtils;
import net.silentchaos512.gear.util.GearHelper;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public record GearType(
        @Nullable Supplier<GearType> parent,
        int animationFrames,
        List<Supplier<PartType>> requiredParts,
        List<Supplier<PartType>> excludedParts,
        Set<ItemAbility> itemAbilities,
        float armorDurabilityMultiplier,
        float repairModifier,
        Supplier<NumberProperty> durabilityStat,
        Set<GearPropertyGroup> relevantPropertyGroups,
        Function<ItemInstance, Integer> craftedStackCount
) {
    public static final Codec<GearType> CODEC = CodecUtils.byModNameCodec(SgRegistries.GEAR_TYPE);
    public static final StreamCodec<RegistryFriendlyByteBuf, GearType> STREAM_CODEC = ByteBufCodecs.registry(SgRegistries.GEAR_TYPE_KEY);

    // FIXME: Maybe keep the item cache, but change it to Item instead?
    private static final Map<GearType, GearItem> ITEMS = new HashMap<>();

    public GearType(
            @Nullable Supplier<GearType> parent,
            int animationFrames,
            List<Supplier<PartType>> requiredParts,
            List<Supplier<PartType>> excludedParts,
            Set<ItemAbility> itemAbilities,
            float armorDurabilityMultiplier,
            float repairModifier,
            Supplier<NumberProperty> durabilityStat,
            Set<GearPropertyGroup> relevantPropertyGroups,
            Function<ItemInstance, Integer> craftedStackCount
    ) {
        this.parent = parent;
        this.animationFrames = animationFrames;
        this.requiredParts = ImmutableList.copyOf(requiredParts);
        this.excludedParts = ImmutableList.copyOf(excludedParts);
        this.itemAbilities = itemAbilities;
        this.armorDurabilityMultiplier = armorDurabilityMultiplier;
        this.repairModifier = repairModifier;
        this.durabilityStat = durabilityStat;
        this.relevantPropertyGroups = ImmutableSet.copyOf(relevantPropertyGroups);
        this.craftedStackCount = craftedStackCount;

        validate();
    }

    private void validate() {
        if (this.repairModifier < 0f) {
            throw new IllegalArgumentException("Repair modifier cannot be negative. Was it not set?");
        }
        if (this.parent != null && this.getRequiredParts().isEmpty()) {
            throw new IllegalStateException("Required parts are not defined in this type or its parents");
        }
    }

    // FIXME: Maybe keep the item cache, but change it to Item instead?
    @Nullable
    public static GearItem getItem(GearType type) {
        return ITEMS.computeIfAbsent(type, gt -> {
            for (var item : BuiltInRegistries.ITEM) {
                if (item instanceof GearItem gearItem && gearItem.getGearType() == type) {
                    return gearItem;
                }
            }
            return null;
        });
    }

    public boolean canPerformAction(ItemAbility action) {
        return itemAbilities.contains(action);
    }

    public boolean matches(GearType type) {
        return matches(type, true);
    }

    /**
     * Check if this type equals the given type, or if its parent type does. The type {@code ALL} will match anything
     * if {@code includeAll} is true.
     *
     * @param type       The string representation of the type
     * @param includeAll Whether to consider the ALL type. This should be false if trying to match more specific types.
     * @return True if this type is equal to {@code type}, or if its parent matches (recursive)
     */
    public boolean matches(GearType type, boolean includeAll) {
        return (includeAll && GearTypes.ALL.get().equals(type))
                || this.equals(type)
                || (parent != null && parent.get().matches(type, includeAll));
    }

    public boolean isGear() {
        return matches(GearTypes.ALL.get(), false);
    }

    public boolean isArmor() {
        return matches(GearTypes.ARMOR.get(), false);
    }

    public Component getDisplayName() {
        var name = SgRegistries.GEAR_TYPE.getKey(this);
        if (name == null) {
            return Component.literal("Unknown Gear Type");
        }
        return Component.translatable("gearType." + name.getNamespace() + "." + name.getPath());
    }

    public GearTypeMatcher getMatcher(boolean matchParents) {
        return new GearTypeMatcher(matchParents, this);
    }

    @Nullable
    public Supplier<GearType> parent() {
        return parent;
    }

    public int getBaseDurability(GearPropertiesData baseProperties) {
        float baseValue = baseProperties.getNumber(this.durabilityStat);
        if (this.durabilityStat.get() == GearProperties.ARMOR_DURABILITY.get()) {
            return Math.round(this.armorDurabilityMultiplier * baseValue);
        }
        return Math.round(baseValue);
    }

    @Override
    public Set<GearPropertyGroup> relevantPropertyGroups() {
        if (relevantPropertyGroups.isEmpty() && this.parent != null) {
            return parent.get().relevantPropertyGroups();
        }
        return relevantPropertyGroups;
    }

    public Iterable<GearProperty<?, ?>> getRelevantProperties() {
        return relevantPropertyGroups().stream()
                .flatMap(group -> group.getProperties().stream())
                .toList();
    }

    public int getCraftedStackCount(ItemStack gear) {
        return this.craftedStackCount.apply(gear);
    }

    public List<Supplier<PartType>> getRequiredParts() {
        if (this.requiredParts.isEmpty() && this.parent != null) {
            return this.parent.get().getRequiredParts();
        }
        return this.requiredParts;
    }

    public List<Supplier<PartType>> getExcludedParts() {
        if (this.excludedParts.isEmpty() && this.parent != null) {
            return this.parent.get().getExcludedParts();
        }
        return this.excludedParts;
    }

    public boolean requiresPart(Supplier<PartType> type) {
        return this.getRequiredParts().contains(type);
    }

    public boolean requiresPart(PartType type) {
        for (var supplier : getRequiredParts()) {
            var requiredType = supplier.get();
            if (requiredType.equals(type)) {
                return true;
            }
        }
        return false;
    }

    public boolean excludesPart(Supplier<PartType> type) {
        return this.getExcludedParts().contains(type);
    }

    public boolean excludesPart(PartType part) {
        for (var supplier : this.getExcludedParts()) {
            var type = supplier.get();
            if (type.equals(part)) {
                return true;
            }
        }
        return false;
    }

    public boolean supportsPart(PartInstance part) {
        if (!part.isValid()) {
            return false;
        }
        PartType type = part.getType();
        if (excludesPart(type)) {
            return false;
        }
        return part.get().canAddToGear(this) || (type != PartTypes.MAIN.get() && requiresPart(type));
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var thisKey = Objects.requireNonNull(SgRegistries.GEAR_TYPE.getKey(this));
        var thatKey = Objects.requireNonNull(SgRegistries.GEAR_TYPE.getKey((GearType) obj));
        return thisKey.equals(thatKey);
    }

    @Override
    public int hashCode() {
        var key = Objects.requireNonNull(SgRegistries.GEAR_TYPE.getKey(this));
        return key.hashCode();
    }

    @Override
    public String toString() {
        return getDisplayName().getString();
    }

    public static class Builder {
        @Nullable
        private final Supplier<GearType> parent;
        private int animationFrames = 1;
        private List<Supplier<PartType>> requiredParts = ImmutableList.of();
        private List<Supplier<PartType>> excludedParts = ImmutableList.of();
        private Supplier<NumberProperty> durabilityStat = GearProperties.DURABILITY;
        private float armorDurabilityMultiplier = 1f;
        private float repairModifier = -1f;
        private Set<ItemAbility> toolActions = Collections.emptySet();
        private final Set<GearPropertyGroup> relevantPropertyGroups = new LinkedHashSet<>();
        private Function<ItemInstance, Integer> craftedStackCount = stack -> 1;

        private Builder(@Nullable Supplier<GearType> parent) {
            this.parent = parent;
        }

        public static Builder of() {
            return of(null);
        }

        public static Builder of(@Nullable Supplier<GearType> parent) {
            return new Builder(parent);
        }

        public GearType build() {
            return new GearType(parent,
                    animationFrames,
                    requiredParts,
                    excludedParts,
                    toolActions,
                    armorDurabilityMultiplier,
                    repairModifier < 0f ? 1f : repairModifier,
                    durabilityStat,
                    relevantPropertyGroups,
                    craftedStackCount
            );
        }

        public Builder animationFrames(int animationFrames) {
            this.animationFrames = animationFrames;
            return this;
        }

        public Builder durabilityStat(Supplier<NumberProperty> durabilityStat) {
            this.durabilityStat = durabilityStat;
            return this;
        }

        public Builder armorDurabilityMultiplier(float amount) {
            this.armorDurabilityMultiplier = amount;
            if (this.repairModifier < 0f) {
                this.repairModifier = amount;
            }
            return this;
        }

        public Builder toolActions(ItemAbility... actions) {
            this.toolActions = GearHelper.makeItemAbilitySet(actions);
            return this;
        }

        public Builder toolActions(Set<ItemAbility> actions) {
            this.toolActions = Collections.unmodifiableSet(actions);
            return this;
        }

        public Builder relevantPropertyGroups(GearPropertyGroup... propertyGroups) {
            return relevantPropertyGroups(Arrays.asList(propertyGroups));
        }

        public Builder relevantPropertyGroups(Collection<GearPropertyGroup> propertyGroups) {
            this.relevantPropertyGroups.addAll(propertyGroups);
            return this;
        }

        public Builder craftedStackCount(Function<ItemInstance, Integer> craftedStackCount) {
            this.craftedStackCount = craftedStackCount;
            return this;
        }

        /**
         * Sets the default repair modifier. In most cases, you don't need to call this. Most tools should be 1.0, armor
         * is automatically set to the armor durability multiplier.
         */
        public Builder repairModifier(float amount) {
            this.repairModifier = amount;
            return this;
        }

        public Builder setNoRepairs() {
            return repairModifier(0f);
        }

        @SafeVarargs
        public final Builder requiredParts(Supplier<PartType>... parts) {
            this.requiredParts = List.of(parts);
            return this;
        }

        @SafeVarargs
        public final Builder excludedParts(Supplier<PartType>... parts) {
            this.excludedParts = List.of(parts);
            return this;
        }
    }
}
