package net.silentchaos512.gear.item.gear;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.silentchaos512.gear.api.item.GearArmor;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.core.component.GearPropertiesData;
import net.silentchaos512.gear.setup.SgAttributes;
import net.silentchaos512.gear.setup.gear.GearProperties;
import net.silentchaos512.gear.gear.part.PartInstance;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.gear.util.GearData;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.TraitHelper;
import net.silentchaos512.lib.util.Color;

import javax.annotation.Nullable;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class GearArmorItem extends BasicGearItem implements GearArmor {
    private final Supplier<GearType> gearType;
    private final ArmorType armorType;

    public GearArmorItem(Supplier<GearType> gearType, ArmorType armorType, Item.Properties properties) {
        super(properties);
        this.gearType = gearType;
        this.armorType = armorType;
    }

    @Override
    public GearType getGearType() {
        return this.gearType.get();
    }

    @Override
    public void onRecalculatePost(ItemStack gear, @Nullable Player player, GearPropertiesData finalProperties) {
        super.onRecalculatePost(gear, player, finalProperties);
        // Set equippable data
        var construction = GearData.getConstruction(gear);
        var primaryMaterial = construction.getMainTextureMaterialOrPlaceholder();
        if (primaryMaterial.isValid()) {
            var equippableInfo = primaryMaterial.get().getEquippableInfo();
            // A material's own asset may have its colors baked in (like crimson steel). Parts blended from several
            // materials use its compound asset instead, which is tinted with the blended color (#933).
            boolean blended = isBlended(construction.getCoatingOrMainPart());
            gear.set(
                    DataComponents.EQUIPPABLE,
                    Equippable.builder(this.armorType.getSlot())
                            .setEquipSound(equippableInfo.equipSound())
                            .setAsset(blended ? equippableInfo.compoundAssetId() : equippableInfo.assetId())
                            .build()
            );

            if (blended || equippableInfo.alwaysUseTint()) {
                int color = GearArmorItem.getArmorColor(gear);
                gear.set(
                        DataComponents.DYED_COLOR,
                        new DyedItemColor(color)
                );
            } else {
                gear.remove(DataComponents.DYED_COLOR);
            }
        }
    }

    private static boolean isBlended(@Nullable PartInstance part) {
        return part != null && part.getMaterials().stream().map(MaterialInstance::getId).distinct().count() > 1;
    }

    @Override
    public void buildAttributes(ItemStack gear, ItemAttributeModifiers.Builder builder) {
        if (GearHelper.isBroken(gear)) {
            // Broken armor gives no protection
            super.buildAttributes(gear, builder);
            return;
        }

        var properties = GearData.getProperties(gear);
        float armor = properties.getNumber(GearProperties.ARMOR);
        // The property is the total for a full set
        float toughness = properties.getNumber(GearProperties.ARMOR_TOUGHNESS) / 4f;
        float knockbackResistance = properties.getNumber(GearProperties.KNOCKBACK_RESISTANCE) / 10f;
        float magicArmor = properties.getNumber(GearProperties.MAGIC_ARMOR);
        EquipmentSlotGroup equipmentSlotGroup = EquipmentSlotGroup.bySlot(this.armorType.getSlot());
        Identifier id = Identifier.withDefaultNamespace("armor." + this.armorType.getName());
        builder.add(Attributes.ARMOR, new AttributeModifier(id, armor, AttributeModifier.Operation.ADD_VALUE), equipmentSlotGroup);
        builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, toughness, AttributeModifier.Operation.ADD_VALUE), equipmentSlotGroup);
        if (knockbackResistance > 0f) {
            builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, knockbackResistance, AttributeModifier.Operation.ADD_VALUE), equipmentSlotGroup);
        }
        if (magicArmor > 0f) {
            builder.add(SgAttributes.MAGIC_ARMOR, new AttributeModifier(id, magicArmor, AttributeModifier.Operation.ADD_VALUE), equipmentSlotGroup);
        }

        super.buildAttributes(gear, builder);
    }

    //region Stats and attributes

    @Override
    public float getRepairModifier(ItemInstance instance) {
        return getGearType().armorDurabilityMultiplier();
    }

    //endregion

    //region Item overrides

    @Override
    public int getMaxDamage(ItemStack stack) {
        var durability = GearData.getProperties(stack).getNumber(getDurabilityStat());
        return Math.round(getGearType().armorDurabilityMultiplier() * durability);
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        GearHelper.setDamage(stack, damage, super::setDamage);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<ItemStack> onBroken) {
        return GearHelper.damageItem(stack, amount, entity, item -> {
            GearHelper.onBroken(stack, entity instanceof Player ? (Player) entity : null, this.armorType.getSlot());
            onBroken.accept(item);
        });
    }

    @Override
    public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
        return TraitHelper.hasTrait(stack, Const.Traits.BRILLIANT);
    }

    @Override
    public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
        var equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == EquipmentSlot.FEET && TraitHelper.hasTrait(stack, Const.Traits.SNOW_WALKER);
    }

    //endregion

    //region Client-side methods and rendering horrors

    public static int getArmorColor(ItemStack stack) {
        // Gets the outermost (coating or main) part and compute its color
        var data = GearData.getConstruction(stack);
        var part = data.getCoatingOrMainPart();
        if (part != null) {
            return part.getColor(stack);
        }
        return Color.VALUE_WHITE;
    }

    //endregion
}
