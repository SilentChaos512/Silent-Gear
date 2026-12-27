package net.silentchaos512.gear.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.silentchaos512.gear.SilentGear;
import net.silentchaos512.gear.compat.curios.CuriosCompat;
import net.silentchaos512.gear.item.gear.GearElytraItem;

/**
 * Draws Silent Gear elytra worn in a Curios slot. Vanilla's layer only draws the item in the chest slot (#859). Only
 * registered if Curios is installed.
 */
public class CurioElytraLayer<M extends EntityModel<AvatarRenderState>> extends WingsLayer<AvatarRenderState, M> {
    private static final ContextKey<WornElytra> WORN_ELYTRA = new ContextKey<>(SilentGear.getId("curio_elytra"));

    /**
     * @param stack    The elytra
     * @param showCape Whether the player has their cape turned on, which also decides if the elytra use its texture
     */
    private record WornElytra(ItemStack stack, boolean showCape) {}

    public CurioElytraLayer(RenderLayerParent<AvatarRenderState, M> renderer, EntityModelSet modelSet, EquipmentLayerRenderer equipmentRenderer) {
        super(renderer, modelSet, equipmentRenderer);
    }

    public static void registerEventHandlers(IEventBus modEventBus) {
        modEventBus.addListener(EntityRenderersEvent.AddLayers.class, CurioElytraLayer::addLayers);
        modEventBus.addListener(RegisterRenderStateModifiersEvent.class, CurioElytraLayer::registerRenderStateModifiers);
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) {
                renderer.addLayer(new CurioElytraLayer<>(renderer, event.getEntityModels(), event.getContext().getEquipmentRenderer()));
            }
        }
    }

    private static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                // Don't draw a second pair over elytra in the chest slot
                ItemStack chest = state.chestEquipment;
                if (chest.has(DataComponents.GLIDER) || chest.getItem() instanceof GearElytraItem) {
                    return;
                }
                ItemStack elytra = CuriosCompat.getVisibleElytra(avatar);
                if (!elytra.isEmpty()) {
                    state.setRenderData(WORN_ELYTRA, new WornElytra(elytra.copy(), state.showCape));
                    // Elytra replace the cape, same as in the chest slot
                    state.showCape = false;
                }
            }
        });
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        WornElytra elytra = state.getRenderData(WORN_ELYTRA);
        if (elytra == null) {
            return;
        }

        // Vanilla's layer reads the elytra from the chest slot
        ItemStack chest = state.chestEquipment;
        boolean showCape = state.showCape;
        state.chestEquipment = elytra.stack();
        state.showCape = elytra.showCape();
        super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
        state.chestEquipment = chest;
        state.showCape = showCape;
    }
}
