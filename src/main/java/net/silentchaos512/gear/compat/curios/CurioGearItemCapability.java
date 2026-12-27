package net.silentchaos512.gear.compat.curios;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.setup.GearItemSets;
import net.silentchaos512.gear.util.Const;
import net.silentchaos512.gear.util.GearHelper;
import net.silentchaos512.gear.util.TraitHelper;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.api.type.capability.ICurio;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.Consumer;

public class CurioGearItemCapability {
    private static final AttributeModifier ELYTRA_FLIGHT = new AttributeModifier(
            SilentGear.getId("elytra_flight"),
            1,
            AttributeModifier.Operation.ADD_VALUE
    );

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new GearCurio(stack, multimap -> {}),
                GearItemSets.BRACELET.gearItem(),
                GearItemSets.RING.gearItem(),
                GearItemSets.NECKLACE.gearItem()
        );
        event.registerItem(
                CuriosCapability.ITEM,
                (stack, context) -> new GearCurio(stack, builder -> {}) {
                    @Override
                    protected void addAttributeModifiers(CurioAttributeModifiers.Builder builder, String slot) {
                        super.addAttributeModifiers(builder, slot);
                        // NeoForge only lets elytra glide in the chest slot, so allow it here
                        if (canGlideWith(stack)) {
                            builder.addModifier(NeoForgeMod.GLIDING_FLIGHT, ELYTRA_FLIGHT, slot);
                        }
                    }

                    @Override
                    public void curioTick(SlotContext context) {
                        if (context.entity().level().isClientSide() || !canGlideWith(stack)) {
                            return;
                        }
                        int ticksFlying = context.entity().getFallFlyingTicks();

                        if ((ticksFlying + 1) % 20 == 0) {
                            stack.hurtAndBreak(1, context.entity(), EquipmentSlot.BODY);
                        }
                    }
                },
                GearItemSets.ELYTRA.gearItem()
        );
    }

    private static boolean canGlideWith(ItemStack stack) {
        return stack.has(DataComponents.GLIDER) && stack.has(DataComponents.EQUIPPABLE) && !stack.nextDamageWillBreak();
    }

    public static class GearCurio implements ICurio {
        private final ItemStack stack;
        private final Consumer<ItemAttributeModifiers.Builder> extraAttributes;

        private GearCurio() {
            this(ItemStack.EMPTY, multimap -> {});
        }

        private GearCurio(ItemStack stack, Consumer<ItemAttributeModifiers.Builder> extraAttributes) {
            this.stack = stack;
            this.extraAttributes = extraAttributes;
        }

        @Override
        public ItemStack getStack() {
            return stack;
        }

        @Override
        public void curioTick(SlotContext slotContext) {
            if (slotContext.entity().level() instanceof ServerLevel serverLevel) {
                GearHelper.inventoryTick(stack, serverLevel, slotContext.entity(), true);
            }
        }

        @Override
        public CurioAttributeModifiers getDefaultCurioAttributeModifiers() {
            Map<String, ISlotType> slots = CuriosSlotTypes.getItemSlotTypes(this.getStack(), true);
            CurioAttributeModifiers.Builder builder = CurioAttributeModifiers.builder();

            for (String slot : slots.keySet()) {
                addAttributeModifiers(builder, slot);
            }
            return builder.build();
        }

        protected void addAttributeModifiers(CurioAttributeModifiers.Builder builder, String slot) {
            TraitHelper.addAttributeModifiersFromTraits(this.stack, (attribute, modifier) -> builder.addModifier(attribute, modifier, slot));
        }

        @Override
        public boolean makesPiglinsNeutral(SlotContext slotContext) {
            return TraitHelper.hasTrait(stack, Const.Traits.BRILLIANT);
        }

        @Override
        public int getFortuneLevel(SlotContext slotContext, @Nullable LootContext lootContext) {
            // TODO: Add trait
            return 0;
        }

        @Override
        public int getLootingLevel(SlotContext slotContext, @Nullable LootContext lootContext) {
            // TODO: Add trait
            return 0;
        }

        @Override
        public boolean canEquipFromUse(SlotContext slotContext) {
            return true;
        }

        @Nonnull
        @Override
        public SoundInfo getEquipSound(SlotContext slotContext) {
            return new SoundInfo(SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.0f, 1.0f);
        }
    }
}
