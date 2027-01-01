package net.silentchaos512.gear.setup;

import net.silentchaos512.gear.entity.projectile.GearBulletEntity;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.client.renderer.BlowgunClientExtensions;
import net.silentchaos512.gear.client.renderer.GearShieldClientExtensions;
import net.silentchaos512.gear.client.renderer.SgClientItemExtensions;
import net.silentchaos512.gear.entity.GearFishingHook;
import net.silentchaos512.gear.entity.projectile.GearArrowEntity;
import net.silentchaos512.gear.entity.projectile.GearDartEntity;
import net.silentchaos512.gear.entity.projectile.GearThrownTrident;
import net.silentchaos512.gear.entity.projectile.SlingshotProjectile;
import net.silentchaos512.gear.item.gear.GearArmorItem;

public final class SgEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, SilentGear.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<GearArrowEntity>> ARROW = register("arrow",
            GearArrowEntity::new,
            MobCategory.MISC
    );
    public static final DeferredHolder<EntityType<?>, EntityType<GearBulletEntity>> BULLET = register("bullet",
            GearBulletEntity::new,
            MobCategory.MISC
    );
    public static final DeferredHolder<EntityType<?>, EntityType<GearDartEntity>> DART = register("dart",
            GearDartEntity::new,
            MobCategory.MISC
    );
    public static final DeferredHolder<EntityType<?>, EntityType<GearFishingHook>> FISHING_HOOK = register("fishing_hook",
            GearFishingHook::new,
            MobCategory.MISC
    );
    public static final DeferredHolder<EntityType<?>, EntityType<SlingshotProjectile>> SLINGSHOT_PROJECTILE = register("slingshot_projectile",
            SlingshotProjectile::new,
            MobCategory.MISC
    );

    public static final DeferredHolder<EntityType<?>, EntityType<GearThrownTrident>> TRIDENT_PROJECTILE = ENTITIES.register(
            "thrown_trident",
            () -> EntityType.Builder.<GearThrownTrident>of(GearThrownTrident::new, MobCategory.MISC)
                    .eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, SilentGear.getId("thrown_trident")))
    );


    private SgEntities() {
        throw new IllegalAccessError("Utility class");
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.EntityFactory<T> factory, MobCategory type) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, type)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, SilentGear.getId(name))));
    }

    @EventBusSubscriber(value = Dist.CLIENT, modid = SilentGear.MOD_ID)
    public static class Events {
        @SubscribeEvent
        public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
            // Register special model rendering for trident
            event.registerItem(
                    new SgClientItemExtensions(),
                    GearItemSets.TRIDENT.gearItem()
            );
            // First-person blocking without the sword-blocking rotation
            event.registerItem(
                    new GearShieldClientExtensions(),
                    GearItemSets.SHIELD.gearItem()
            );
            // Raise the blowgun to the mouth when shooting
            event.registerItem(
                    new BlowgunClientExtensions(),
                    GearItemSets.BLOWGUN.gearItem()
            );
            // Equipped armor colors
            event.registerItem(
                    new IClientItemExtensions() {
                        @Override
                        public int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int layerIdx, int fallbackColor) {
                            if (layerIdx == 0) {
                                return GearArmorItem.getArmorColor(stack);
                            }
                            return -1;
                        }
                    },
                    GearItemSets.HELMET.gearItem(),
                    GearItemSets.CHESTPLATE.gearItem(),
                    GearItemSets.LEGGINGS.gearItem(),
                    GearItemSets.BOOTS.gearItem(),
                    GearItemSets.ELYTRA.gearItem()
            );
        }
    }
}
